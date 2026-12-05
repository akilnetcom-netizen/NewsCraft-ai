package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.model.AspectRatioOption
import com.example.model.ExportResolution
import com.example.model.NewsProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import kotlin.coroutines.coroutineContext

data class ExportProgress(
    val progress: Float,
    val stage: String
)

data class ExportResult(
    val galleryUri: Uri?,
    val cacheFile: File,
    val fileName: String,
    val elapsedMs: Long
)

/**
 * Hardware-accelerated H.264 + AAC MP4 exporter designed for fast rendering and low-RAM safety.
 */
class Mp4VideoExporter(
    private val context: Context,
    private val bitmapLoader: BitmapLoader,
    private val renderer: NewsFrameRenderer
) {

    suspend fun export(
        project: NewsProject,
        resolution: ExportResolution,
        onProgress: (ExportProgress) -> Unit
    ): ExportResult = withContext(Dispatchers.Default) {
        val startTime = System.currentTimeMillis()
        val workDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val tempVideoFile = File(workDir, "tmp_v_${System.currentTimeMillis()}.mp4")
        val tempAudioFile = File(workDir, "tmp_a_${System.currentTimeMillis()}.mp4")
        val safeTitle = project.title.replace(Regex("[^A-Za-z0-9_\\-]"), "_").take(24).ifBlank { "NewsCut" }
        val fileName = "${safeTitle}_${System.currentTimeMillis() % 100000}.mp4"
        val finalCacheFile = File(workDir, fileName)

        val (outW, outH) = resolveDimensions(project.aspectRatio, resolution)
        val totalDurationMs = project.totalDurationMs.coerceAtLeast(2000L)
        val hasAudio = AudioMixEncoder.hasAnyAudio(project.audio)

        try {
            onProgress(ExportProgress(0.02f, "Initializing H.264 encoder (${outW}x${outH})..."))
            encodeVideoTrack(
                project = project,
                width = outW,
                height = outH,
                fps = resolution.fps,
                bitrate = resolution.bitrate,
                totalDurationMs = totalDurationMs,
                outputFile = tempVideoFile,
                onVideoProgress = { frac ->
                    val scaled = if (hasAudio) frac * 0.78f else frac * 0.92f
                    onProgress(ExportProgress(scaled, "Rendering news frames (${(frac * 100).toInt()}%)"))
                }
            )

            coroutineContext.ensureActive()

            if (hasAudio) {
                onProgress(ExportProgress(0.80f, "Mixing voiceover & background music..."))
                val audioOk = AudioMixEncoder.exportMixedAudioMp4(
                    context = context,
                    config = project.audio,
                    durationMs = totalDurationMs,
                    outputAudioMp4 = tempAudioFile,
                    workDir = workDir
                )
                if (audioOk && tempAudioFile.exists() && tempAudioFile.length() > 0L) {
                    onProgress(ExportProgress(0.90f, "Muxing video & audio..."))
                    muxVideoAndAudio(tempVideoFile, tempAudioFile, finalCacheFile)
                } else {
                    tempVideoFile.copyTo(finalCacheFile, overwrite = true)
                }
            } else {
                tempVideoFile.copyTo(finalCacheFile, overwrite = true)
            }

            onProgress(ExportProgress(0.95f, "Saving to Gallery..."))
            val galleryUri = saveToMediaStoreGallery(finalCacheFile, fileName)
            onProgress(ExportProgress(1.0f, "Export Complete"))

            ExportResult(
                galleryUri = galleryUri,
                cacheFile = finalCacheFile,
                fileName = fileName,
                elapsedMs = System.currentTimeMillis() - startTime
            )
        } finally {
            runCatching { tempVideoFile.delete() }
            runCatching { tempAudioFile.delete() }
            bitmapLoader.clearCache()
        }
    }

    private fun resolveDimensions(
        aspectRatio: AspectRatioOption,
        resolution: ExportResolution
    ): Pair<Int, Int> {
        val raw = when (resolution) {
            ExportResolution.FAST_480P -> aspectRatio.width480 to aspectRatio.height480
            ExportResolution.HD_720P -> aspectRatio.width720 to aspectRatio.height720
            ExportResolution.FULL_1080P -> aspectRatio.width1080 to aspectRatio.height1080
        }
        // MediaCodec H.264 requires even dimensions (multiples of 2, ideally 16/2)
        val w = (raw.first / 2) * 2
        val h = (raw.second / 2) * 2
        return w to h
    }

    private suspend fun encodeVideoTrack(
        project: NewsProject,
        width: Int,
        height: Int,
        fps: Int,
        bitrate: Int,
        totalDurationMs: Long,
        outputFile: File,
        onVideoProgress: (Float) -> Unit
    ) {
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        val inputSurface = encoder.createInputSurface()
        encoder.start()

        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var muxerTrack = -1
        var muxerStarted = false
        val bufferInfo = MediaCodec.BufferInfo()

        val totalFrames = ((totalDurationMs / 1000.0) * fps).toInt().coerceAtLeast(fps)
        val targetBitmapDim = maxOf(width, height)

        try {
            for (frameIdx in 0 until totalFrames) {
                coroutineContext.ensureActive()

                val ptsUs = (frameIdx.toLong() * 1_000_000L) / fps
                val positionMs = ptsUs / 1000L

                val canvas = inputSurface.lockCanvas(null)
                try {
                    renderer.renderFrame(
                        canvas = canvas,
                        width = width,
                        height = height,
                        project = project,
                        positionMs = positionMs,
                        targetBitmapDim = targetBitmapDim
                    )
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas)
                }

                drainEncoder(encoder, muxer, bufferInfo, endOfStream = false) { newTrack ->
                    muxerTrack = newTrack
                    muxerStarted = true
                }.also { startedTrack ->
                    if (startedTrack >= 0) {
                        muxerTrack = startedTrack
                        muxerStarted = true
                    }
                }

                if (frameIdx % 4 == 0 || frameIdx == totalFrames - 1) {
                    onVideoProgress((frameIdx + 1).toFloat() / totalFrames.toFloat())
                }
            }

            encoder.signalEndOfInputStream()
            drainEncoder(encoder, muxer, bufferInfo, endOfStream = true, existingTrack = muxerTrack) { newTrack ->
                muxerTrack = newTrack
                muxerStarted = true
            }
        } finally {
            runCatching { encoder.stop(); encoder.release() }
            runCatching { inputSurface.release() }
            runCatching { if (muxerStarted) muxer.stop(); muxer.release() }
        }
    }

    private fun drainEncoder(
        encoder: MediaCodec,
        muxer: MediaMuxer,
        bufferInfo: MediaCodec.BufferInfo,
        endOfStream: Boolean,
        existingTrack: Int = -1,
        onFormatChanged: (Int) -> Unit
    ): Int {
        var trackIndex = existingTrack
        while (true) {
            val outIdx = encoder.dequeueOutputBuffer(bufferInfo, if (endOfStream) 10_000 else 0)
            when {
                outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!endOfStream) break
                }
                outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    trackIndex = muxer.addTrack(encoder.outputFormat)
                    muxer.start()
                    onFormatChanged(trackIndex)
                }
                outIdx >= 0 -> {
                    val outBuf = encoder.getOutputBuffer(outIdx)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                        bufferInfo.size = 0
                    }
                    if (bufferInfo.size > 0 && trackIndex >= 0 && outBuf != null) {
                        outBuf.position(bufferInfo.offset)
                        outBuf.limit(bufferInfo.offset + bufferInfo.size)
                        muxer.writeSampleData(trackIndex, outBuf, bufferInfo)
                    }
                    encoder.releaseOutputBuffer(outIdx, false)
                    if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        break
                    }
                }
            }
        }
        return trackIndex
    }

    private fun muxVideoAndAudio(videoFile: File, audioFile: File, outFile: File) {
        val vExtractor = MediaExtractor()
        val aExtractor = MediaExtractor()
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

        try {
            vExtractor.setDataSource(videoFile.absolutePath)
            aExtractor.setDataSource(audioFile.absolutePath)

            vExtractor.selectTrack(0)
            aExtractor.selectTrack(0)

            val vTrack = muxer.addTrack(vExtractor.getTrackFormat(0))
            val aTrack = muxer.addTrack(aExtractor.getTrackFormat(0))
            muxer.start()

            val buf = ByteBuffer.allocate(512 * 1024)
            val info = MediaCodec.BufferInfo()

            // Copy video samples
            while (true) {
                val size = vExtractor.readSampleData(buf, 0)
                if (size < 0) break
                info.offset = 0
                info.size = size
                info.presentationTimeUs = vExtractor.sampleTime
                info.flags = vExtractor.sampleFlags
                muxer.writeSampleData(vTrack, buf, info)
                vExtractor.advance()
            }

            // Copy audio samples
            while (true) {
                val size = aExtractor.readSampleData(buf, 0)
                if (size < 0) break
                info.offset = 0
                info.size = size
                info.presentationTimeUs = aExtractor.sampleTime
                info.flags = aExtractor.sampleFlags
                muxer.writeSampleData(aTrack, buf, info)
                aExtractor.advance()
            }
        } finally {
            runCatching { vExtractor.release() }
            runCatching { aExtractor.release() }
            runCatching { muxer.stop(); muxer.release() }
        }
    }

    private fun saveToMediaStoreGallery(file: File, fileName: String): Uri? {
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/NewsCut")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: return null
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(file).use { input ->
                    input.copyTo(out, bufferSize = 32768)
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        }.getOrNull()
    }
}
