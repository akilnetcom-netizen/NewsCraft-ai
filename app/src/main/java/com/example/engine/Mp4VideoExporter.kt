package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.Image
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
 * Frame-accurate H.264 + AAC MP4 exporter using deterministic YUV420 Buffer input so every
 * single frame, photo motion, and transition renders smoothly with exact PTS timestamps.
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
        val hasAudio = AudioMixEncoder.hasAnyAudio(project)

        try {
            onProgress(ExportProgress(0.02f, "Initializing encoder (${outW}x${outH} @ ${resolution.fps}fps)..."))
            encodeVideoTrackDeterministic(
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
                onProgress(ExportProgress(0.80f, "Mixing voiceover, BGM & transition SFX..."))
                val audioOk = AudioMixEncoder.exportMixedAudioMp4(
                    context = context,
                    project = project,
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
        // Round to multiple of 16 (or at least 2) for universal H.264 compatibility across SoCs
        val w = ((raw.first + 7) / 16) * 16
        val h = ((raw.second + 7) / 16) * 16
        return w.coerceAtLeast(320) to h.coerceAtLeast(320)
    }

    private suspend fun encodeVideoTrackDeterministic(
        project: NewsProject,
        width: Int,
        height: Int,
        fps: Int,
        bitrate: Int,
        totalDurationMs: Long,
        outputFile: File,
        onVideoProgress: (Float) -> Unit
    ) {
        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        val colorFormat = pickSupportedYuvColorFormat(encoder)

        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, colorFormat)
            setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }
        encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        encoder.start()

        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val muxerState = MuxerHolder()
        val bufferInfo = MediaCodec.BufferInfo()

        val totalFrames = ((totalDurationMs / 1000.0) * fps).toInt().coerceAtLeast(fps)
        val targetBitmapDim = maxOf(width, height)

        // Single reusable frame Bitmap + IntArray = minimal GC & safe on 1-2GB RAM devices
        val frameBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val frameCanvas = Canvas(frameBitmap)
        val argbPixels = IntArray(width * height)

        try {
            var frameIdx = 0
            var inputDone = false
            var outputDone = false

            while (!outputDone) {
                coroutineContext.ensureActive()

                if (!inputDone) {
                    val inIdx = encoder.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        if (frameIdx >= totalFrames) {
                            val eosPts = (totalFrames.toLong() * 1_000_000L) / fps
                            encoder.queueInputBuffer(inIdx, 0, 0, eosPts, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            val ptsUs = (frameIdx.toLong() * 1_000_000L) / fps
                            val positionMs = ptsUs / 1000L

                            renderer.renderFrame(
                                canvas = frameCanvas,
                                width = width,
                                height = height,
                                project = project,
                                positionMs = positionMs,
                                targetBitmapDim = targetBitmapDim
                            )
                            frameBitmap.getPixels(argbPixels, 0, width, 0, 0, width, height)

                            val byteSize = writeArgbFrameToCodecInput(
                                encoder = encoder,
                                inputIndex = inIdx,
                                colorFormat = colorFormat,
                                argb = argbPixels,
                                width = width,
                                height = height
                            )
                            encoder.queueInputBuffer(inIdx, 0, byteSize, ptsUs, 0)

                            frameIdx++
                            if (frameIdx % 4 == 0 || frameIdx == totalFrames) {
                                onVideoProgress(frameIdx.toFloat() / totalFrames.toFloat())
                            }
                        }
                    }
                }

                // Drain available encoded packets cleanly without losing muxer track index
                while (true) {
                    val outIdx = encoder.dequeueOutputBuffer(bufferInfo, if (inputDone) 10_000 else 0)
                    when {
                        outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                            break
                        }
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (!muxerState.started) {
                                muxerState.trackIndex = muxer.addTrack(encoder.outputFormat)
                                muxer.start()
                                muxerState.started = true
                            }
                        }
                        outIdx >= 0 -> {
                            val outBuf = encoder.getOutputBuffer(outIdx)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                                bufferInfo.size = 0
                            }
                            if (bufferInfo.size > 0 && muxerState.started && muxerState.trackIndex >= 0 && outBuf != null) {
                                outBuf.position(bufferInfo.offset)
                                outBuf.limit(bufferInfo.offset + bufferInfo.size)
                                muxer.writeSampleData(muxerState.trackIndex, outBuf, bufferInfo)
                            }
                            encoder.releaseOutputBuffer(outIdx, false)
                            if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                outputDone = true
                                break
                            }
                        }
                    }
                }
            }
        } finally {
            frameBitmap.recycle()
            runCatching { encoder.stop(); encoder.release() }
            runCatching { if (muxerState.started) muxer.stop(); muxer.release() }
        }
    }

    private class MuxerHolder(
        var trackIndex: Int = -1,
        var started: Boolean = false
    )

    @Suppress("DEPRECATION")
    private fun pickSupportedYuvColorFormat(encoder: MediaCodec): Int {
        val caps = runCatching {
            encoder.codecInfo.getCapabilitiesForType(MediaFormat.MIMETYPE_VIDEO_AVC)
        }.getOrNull()
        val formats = caps?.colorFormats ?: intArrayOf()
        return when {
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible in formats ->
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar in formats ->
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
            MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar in formats ->
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar
            else -> MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
        }
    }

    private fun writeArgbFrameToCodecInput(
        encoder: MediaCodec,
        inputIndex: Int,
        colorFormat: Int,
        argb: IntArray,
        width: Int,
        height: Int
    ): Int {
        val image = runCatching { encoder.getInputImage(inputIndex) }.getOrNull()
        if (image != null) {
            fillYuv420ImageFromArgb(image, argb, width, height)
            val cap = encoder.getInputBuffer(inputIndex)?.capacity() ?: (width * height * 3 / 2)
            image.close()
            return minOf(cap, width * height * 3 / 2).coerceAtLeast(1)
        }

        val buf = encoder.getInputBuffer(inputIndex) ?: return 0
        buf.clear()
        val semiPlanar = colorFormat == MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar
        YuvConverter.writeArgbToYuvBuffer(argb, width, height, buf, semiPlanar)
        return width * height * 3 / 2
    }

    private fun fillYuv420ImageFromArgb(image: Image, argb: IntArray, width: Int, height: Int) {
        val planes = image.planes
        val yBuf = planes[0].buffer
        val uBuf = planes[1].buffer
        val vBuf = planes[2].buffer

        val yRowStride = planes[0].rowStride
        val yPixStride = planes[0].pixelStride
        val uRowStride = planes[1].rowStride
        val uPixStride = planes[1].pixelStride
        val vRowStride = planes[2].rowStride
        val vPixStride = planes[2].pixelStride

        var argbIndex = 0
        for (j in 0 until height) {
            val yRowOffset = j * yRowStride
            val uvRowOffsetU = (j shr 1) * uRowStride
            val uvRowOffsetV = (j shr 1) * vRowStride

            for (i in 0 until width) {
                val pixel = argb[argbIndex++]
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                yBuf.put(yRowOffset + i * yPixStride, y.coerceIn(0, 255).toByte())

                if ((j and 1) == 0 && (i and 1) == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    val uvCol = i shr 1
                    uBuf.put(uvRowOffsetU + uvCol * uPixStride, u.coerceIn(0, 255).toByte())
                    vBuf.put(uvRowOffsetV + uvCol * vPixStride, v.coerceIn(0, 255).toByte())
                }
            }
        }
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

object YuvConverter {
    fun writeArgbToYuvBuffer(
        argb: IntArray,
        width: Int,
        height: Int,
        outBuffer: ByteBuffer,
        semiPlanar: Boolean
    ) {
        val frameSize = width * height
        var yIndex = 0
        var uvIndex = frameSize
        var uIndex = frameSize
        var vIndex = frameSize + frameSize / 4

        var idx = 0
        for (j in 0 until height) {
            for (i in 0 until width) {
                val pixel = argb[idx++]
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                outBuffer.put(yIndex++, y.coerceIn(0, 255).toByte())

                if ((j and 1) == 0 && (i and 1) == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    if (semiPlanar) {
                        outBuffer.put(uvIndex++, u.coerceIn(0, 255).toByte())
                        outBuffer.put(uvIndex++, v.coerceIn(0, 255).toByte())
                    } else {
                        outBuffer.put(uIndex++, u.coerceIn(0, 255).toByte())
                        outBuffer.put(vIndex++, v.coerceIn(0, 255).toByte())
                    }
                }
            }
        }
    }
}
