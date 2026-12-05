package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.ClipType
import com.example.model.FitMode
import com.example.model.LowerThirdStyle
import com.example.model.MediaClip
import com.example.model.NewsFilter
import com.example.model.NewsProject
import com.example.model.NewsTransition
import com.example.model.OverlayStyle
import com.example.model.PhotoMotionPreset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Unified WYSIWYG broadcast frame renderer used by both the live Preview Canvas and
 * the deterministic MP4 exporter. Supports English + Bengali typography and multi-line wrapping.
 */
class NewsFrameRenderer(
    context: Context,
    private val bitmapLoader: BitmapLoader
) {
    private val headlineTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.barlow_condensed) ?: Typeface.DEFAULT_BOLD
    private val bodyTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
    private val monoTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
    private val bengaliTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.SANS_SERIF

    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val backdropPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val solidPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val matrix = Matrix()
    private val rectF = RectF()

    private fun resolveTypeface(text: String, preferred: Typeface): Typeface {
        val hasBengali = text.any { it in '\u0980'..'\u09FF' }
        return if (hasBengali) bengaliTypeface else preferred
    }

    private fun buildColorFilter(clip: MediaClip): ColorMatrixColorFilter? {
        val hasCustomTone = abs(clip.brightness) > 0.01f || abs(clip.contrast - 1f) > 0.01f
        if (clip.filter == NewsFilter.NONE && !hasCustomTone) return null

        val cm = ColorMatrix()
        when (clip.filter) {
            NewsFilter.NONE -> Unit
            NewsFilter.BROADCAST_CRISP -> cm.setSaturation(1.16f)
            NewsFilter.CINEMA_DRAMA -> cm.set(floatArrayOf(
                1.15f, 0f, 0f, 0f, -15f,
                0f, 1.08f, 0f, 0f, -10f,
                0f, 0f, 1.02f, 0f, -5f,
                0f, 0f, 0f, 1f, 0f
            ))
            NewsFilter.COOL_TECH -> cm.set(floatArrayOf(
                0.92f, 0f, 0f, 0f, 0f,
                0f, 1.02f, 0f, 0f, 4f,
                0f, 0f, 1.18f, 0f, 12f,
                0f, 0f, 0f, 1f, 0f
            ))
            NewsFilter.WARM_ARCHIVE -> cm.set(floatArrayOf(
                1.15f, 0.08f, 0f, 0f, 8f,
                0.05f, 1.05f, 0f, 0f, 4f,
                0f, 0f, 0.84f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))
            NewsFilter.NOIR_DOC -> cm.setSaturation(0.15f)
        }

        if (hasCustomTone) {
            val c = clip.contrast.coerceIn(0.6f, 1.5f)
            val b = (clip.brightness * 90f).coerceIn(-80f, 80f)
            val translate = (-0.5f * c + 0.5f) * 255f + b
            val tone = ColorMatrix(floatArrayOf(
                c, 0f, 0f, 0f, translate,
                0f, c, 0f, 0f, translate,
                0f, 0f, c, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            ))
            cm.postConcat(tone)
        }
        return ColorMatrixColorFilter(cm)
    }

    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        project: NewsProject,
        positionMs: Long,
        targetBitmapDim: Int = 720
    ) {
        canvas.drawColor(Color.rgb(9, 12, 18))

        val clips = project.clips
        if (clips.isEmpty()) {
            drawEmptyStage(canvas, width, height, project)
            drawBroadcastChrome(canvas, width, height, project, positionMs, targetBitmapDim)
            return
        }

        var cursorMs = 0L
        var activeIdx = clips.lastIndex
        var clipLocalMs = 0L
        var clipEffectiveDurMs = 4000L

        for (i in clips.indices) {
            val dur = effectiveDurationMs(clips[i])
            if (positionMs < cursorMs + dur || i == clips.lastIndex) {
                activeIdx = i
                clipLocalMs = (positionMs - cursorMs).coerceIn(0L, dur)
                clipEffectiveDurMs = dur
                break
            }
            cursorMs += dur
        }

        val currentClip = clips[activeIdx]
        val currentProgress = (clipLocalMs.toFloat() / clipEffectiveDurMs.coerceAtLeast(1L)).coerceIn(0f, 1f)

        val transition = currentClip.transitionOut
        val transDur = transition.durationMs.coerceAtMost(clipEffectiveDurMs / 2L)
        val hasNext = activeIdx < clips.lastIndex
        val inTransition = hasNext && transDur > 0L && clipLocalMs >= (clipEffectiveDurMs - transDur)

        if (!inTransition) {
            drawClipFrame(
                canvas = canvas,
                width = width,
                height = height,
                clip = currentClip,
                progress = currentProgress,
                localMs = clipLocalMs,
                targetDim = targetBitmapDim,
                alpha = 255
            )
        } else {
            val t = ((clipLocalMs - (clipEffectiveDurMs - transDur)).toFloat() / transDur.toFloat()).coerceIn(0f, 1f)
            val nextClip = clips[activeIdx + 1]
            renderTransitionPair(
                canvas = canvas,
                width = width,
                height = height,
                outgoing = currentClip,
                outProgress = currentProgress,
                outLocalMs = clipLocalMs,
                incoming = nextClip,
                transition = transition,
                t = t,
                primaryColor = project.primaryColorHex.toInt(),
                targetDim = targetBitmapDim
            )
        }

        drawBroadcastVignette(canvas, width, height)
        drawBroadcastChrome(canvas, width, height, project, positionMs, targetBitmapDim)
    }

    private fun effectiveDurationMs(clip: MediaClip): Long =
        (clip.durationMs / clip.speed.coerceAtLeast(0.25f)).toLong().coerceAtLeast(800L)

    private fun drawEmptyStage(canvas: Canvas, w: Int, h: Int, project: NewsProject) {
        solidPaint.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            Color.rgb(15, 22, 36),
            Color.rgb(9, 12, 18),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), solidPaint)
        solidPaint.shader = null

        textPaint.typeface = headlineTypeface
        textPaint.color = Color.argb(180, 226, 232, 240)
        textPaint.textSize = w * 0.045f
        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("ADD PHOTOS OR VIDEO CLIPS TO BEGIN", w / 2f, h * 0.44f, textPaint)

        textPaint.typeface = bodyTypeface
        textPaint.color = Color.argb(130, 148, 163, 184)
        textPaint.textSize = w * 0.025f
        canvas.drawText(
            "Auto-animations & ${project.liveBadgeLabel} graphics ready",
            w / 2f,
            h * 0.51f,
            textPaint
        )
    }

    private fun renderTransitionPair(
        canvas: Canvas,
        width: Int,
        height: Int,
        outgoing: MediaClip,
        outProgress: Float,
        outLocalMs: Long,
        incoming: MediaClip,
        transition: NewsTransition,
        t: Float,
        primaryColor: Int,
        targetDim: Int
    ) {
        val eased = easeInOut(t)
        when (transition) {
            NewsTransition.CROSSFADE -> {
                drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, 255)
                drawClipFrame(canvas, width, height, incoming, 0f, 0L, targetDim, (eased * 255).toInt())
            }
            NewsTransition.FLASH_WHITE -> {
                if (t < 0.5f) {
                    drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, 255)
                    val flashAlpha = ((t / 0.5f) * 235).toInt()
                    solidPaint.color = Color.argb(flashAlpha, 255, 255, 255)
                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), solidPaint)
                } else {
                    drawClipFrame(canvas, width, height, incoming, 0f, 0L, targetDim, 255)
                    val flashAlpha = (((1f - t) / 0.5f) * 235).toInt()
                    solidPaint.color = Color.argb(flashAlpha, 255, 255, 255)
                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), solidPaint)
                }
            }
            NewsTransition.SLIDE_LEFT -> {
                canvas.save()
                canvas.translate(-width * eased, 0f)
                drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, 255)
                canvas.restore()

                canvas.save()
                canvas.translate(width * (1f - eased), 0f)
                drawClipFrame(canvas, width, height, incoming, 0f, 0L, targetDim, 255)
                canvas.restore()
            }
            NewsTransition.SLIDE_RIGHT -> {
                canvas.save()
                canvas.translate(width * eased, 0f)
                drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, 255)
                canvas.restore()

                canvas.save()
                canvas.translate(-width * (1f - eased), 0f)
                drawClipFrame(canvas, width, height, incoming, 0f, 0L, targetDim, 255)
                canvas.restore()
            }
            NewsTransition.WIPE_BAR -> {
                drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, 255)
                val wipeX = width * eased
                canvas.save()
                canvas.clipRect(0f, 0f, wipeX, height.toFloat())
                drawClipFrame(canvas, width, height, incoming, 0f, 0L, targetDim, 255)
                canvas.restore()
                solidPaint.color = primaryColor
                val barW = width * 0.025f
                canvas.drawRect(wipeX - barW / 2f, 0f, wipeX + barW / 2f, height.toFloat(), solidPaint)
            }
            NewsTransition.ZOOM_CUT -> {
                if (t < 0.5f) {
                    val zoom = 1f + (t / 0.5f) * 0.25f
                    canvas.save()
                    canvas.scale(zoom, zoom, width / 2f, height / 2f)
                    drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, 255)
                    canvas.restore()
                } else {
                    val zoom = 1.2f - ((t - 0.5f) / 0.5f) * 0.2f
                    canvas.save()
                    canvas.scale(zoom, zoom, width / 2f, height / 2f)
                    drawClipFrame(canvas, width, height, incoming, 0f, 0L, targetDim, 255)
                    canvas.restore()
                }
            }
            NewsTransition.SHUTTER_BLIND -> {
                drawClipFrame(canvas, width, height, incoming, 0f, 0L, targetDim, 255)
                val split = (height / 2f) * eased
                canvas.save()
                canvas.clipRect(0f, 0f, width.toFloat(), (height / 2f) - split)
                drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, 255)
                canvas.restore()
                canvas.save()
                canvas.clipRect(0f, (height / 2f) + split, width.toFloat(), height.toFloat())
                drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, 255)
                canvas.restore()
            }
            NewsTransition.GLITCH_SCAN -> {
                val baseClip = if (t < 0.5f) outgoing else incoming
                val baseProg = if (t < 0.5f) outProgress else 0f
                val baseMs = if (t < 0.5f) outLocalMs else 0L
                drawClipFrame(canvas, width, height, baseClip, baseProg, baseMs, targetDim, 255)
                for (b in 0 until 5) {
                    val y = height * ((b * 0.19f + t * 0.7f) % 1f)
                    solidPaint.color = if (b % 2 == 0) Color.argb(130, 6, 182, 212) else Color.argb(130, 225, 29, 72)
                    canvas.drawRect(0f, y, width.toFloat(), y + height * 0.025f, solidPaint)
                }
            }
            NewsTransition.DIP_BLACK -> {
                if (t < 0.5f) {
                    val alpha = ((1f - (t / 0.5f)) * 255).toInt()
                    drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, alpha)
                } else {
                    val alpha = (((t - 0.5f) / 0.5f) * 255).toInt()
                    drawClipFrame(canvas, width, height, incoming, 0f, 0L, targetDim, alpha)
                }
            }
            NewsTransition.HARD_CUT -> {
                drawClipFrame(canvas, width, height, outgoing, outProgress, outLocalMs, targetDim, 255)
            }
        }
    }

    private fun drawClipFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        clip: MediaClip,
        progress: Float,
        localMs: Long,
        targetDim: Int,
        alpha: Int
    ) {
        val sampleTime = if (clip.type == ClipType.VIDEO) {
            clip.trimStartMs + (localMs * clip.speed).toLong()
        } else {
            0L
        }
        val bmp = bitmapLoader.loadBitmap(clip.uri, targetDim, sampleTime) ?: return

        val scaleX = width.toFloat() / bmp.width.toFloat()
        val scaleY = height.toFloat() / bmp.height.toFloat()

        // If Blur Fit mode is active, paint blurred darkened backdrop first, then fit whole media inside
        val baseScale = if (clip.fitMode == FitMode.BLUR_FIT) {
            val blurBmp = bitmapLoader.loadBlurredBackdrop(clip.uri, bmp)
            rectF.set(0f, 0f, width.toFloat(), height.toFloat())
            backdropPaint.alpha = alpha
            canvas.drawBitmap(blurBmp, null, rectF, backdropPaint)
            solidPaint.color = Color.argb((alpha * 0.45f).toInt(), 6, 9, 14)
            canvas.drawRect(rectF, solidPaint)
            minOf(scaleX, scaleY) * 0.94f
        } else {
            maxOf(scaleX, scaleY)
        }

        var motionScale = 1.0f
        var panX = 0f
        var panY = 0f
        var rotationDeg = 0f
        var flashBoost = 0f

        if (clip.type == ClipType.PHOTO) {
            val e = easeInOut(progress)
            when (clip.motionPreset) {
                PhotoMotionPreset.ZOOM_IN -> motionScale = 1.0f + 0.14f * e
                PhotoMotionPreset.ZOOM_OUT -> motionScale = 1.15f - 0.14f * e
                PhotoMotionPreset.PAN_LEFT -> {
                    motionScale = 1.14f
                    panX = width * (0.04f - 0.08f * e)
                }
                PhotoMotionPreset.PAN_RIGHT -> {
                    motionScale = 1.14f
                    panX = width * (-0.04f + 0.08f * e)
                }
                PhotoMotionPreset.DIAG_SWEEP -> {
                    motionScale = 1.12f + 0.06f * e
                    panX = width * (-0.03f + 0.06f * e)
                    panY = height * (0.025f - 0.05f * e)
                }
                PhotoMotionPreset.FLASH_PULSE -> {
                    motionScale = 1.04f + 0.10f * e
                    if (progress < 0.14f) {
                        flashBoost = 1f - (progress / 0.14f)
                    }
                }
                PhotoMotionPreset.HEARTBEAT -> {
                    val beat = abs(sin(progress * PI * 3.0)).toFloat()
                    motionScale = 1.03f + 0.06f * beat
                }
                PhotoMotionPreset.TILT_DRIFT -> {
                    motionScale = 1.14f
                    rotationDeg = -1.6f + 3.2f * e
                }
                PhotoMotionPreset.POP_PUNCH -> {
                    val punch = if (progress < 0.2f) (progress / 0.2f) else 1f
                    motionScale = 1.0f + 0.10f * easeInOut(punch)
                }
                PhotoMotionPreset.STATIC -> motionScale = 1.0f
            }
        }

        val finalScale = baseScale * motionScale
        matrix.reset()
        matrix.postTranslate(-bmp.width / 2f, -bmp.height / 2f)
        matrix.postScale(finalScale, finalScale)
        if (rotationDeg != 0f) {
            matrix.postRotate(rotationDeg)
        }
        matrix.postTranslate(width / 2f + panX, height / 2f + panY)

        bitmapPaint.alpha = alpha
        bitmapPaint.colorFilter = buildColorFilter(clip)
        canvas.drawBitmap(bmp, matrix, bitmapPaint)
        bitmapPaint.colorFilter = null
        bitmapPaint.alpha = 255

        if (flashBoost > 0.01f) {
            solidPaint.color = Color.argb((flashBoost * 185).toInt(), 255, 255, 255)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), solidPaint)
        }
    }

    private fun drawBroadcastVignette(canvas: Canvas, w: Int, h: Int) {
        solidPaint.shader = LinearGradient(
            0f, h * 0.55f, 0f, h.toFloat(),
            Color.TRANSPARENT,
            Color.argb(190, 5, 8, 14),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, h * 0.55f, w.toFloat(), h.toFloat(), solidPaint)
        solidPaint.shader = null
    }

    private fun drawBroadcastChrome(
        canvas: Canvas,
        w: Int,
        h: Int,
        project: NewsProject,
        positionMs: Long,
        targetBitmapDim: Int
    ) {
        val primary = project.primaryColorHex.toInt()
        val accent = project.accentColorHex.toInt()
        val minDim = minOf(w, h).toFloat()

        // 1. Custom Text Overlays
        project.textOverlays.forEach { item ->
            if (positionMs in item.startMs..item.endMs) {
                drawCustomOverlay(canvas, w, h, item, primary, accent)
            }
        }

        // 2. Top-Left LIVE / BREAKING Badge
        if (project.showLiveBadge && project.liveBadgeLabel.isNotBlank()) {
            val padX = w * 0.032f
            val padY = h * 0.042f
            val label = project.liveBadgeLabel.uppercase()
            textPaint.typeface = resolveTypeface(label, headlineTypeface)
            textPaint.textSize = (minDim * 0.040f).coerceAtLeast(15f)
            textPaint.textAlign = Paint.Align.LEFT
            val textW = textPaint.measureText(label)
            val dotSpace = minDim * 0.045f
            val boxW = textW + dotSpace + minDim * 0.055f
            val boxH = minDim * 0.072f

            rectF.set(padX, padY, padX + boxW, padY + boxH)
            solidPaint.color = primary
            canvas.drawRoundRect(rectF, boxH * 0.22f, boxH * 0.22f, solidPaint)

            val pulseAlpha = (140 + 115 * abs(sin(positionMs / 350.0))).toInt()
            solidPaint.color = Color.argb(pulseAlpha, 255, 255, 255)
            canvas.drawCircle(
                padX + minDim * 0.03f,
                padY + boxH / 2f,
                minDim * 0.012f,
                solidPaint
            )

            textPaint.color = Color.WHITE
            val textY = padY + boxH * 0.71f
            canvas.drawText(label, padX + dotSpace + minDim * 0.01f, textY, textPaint)
        }

        // 3. Persistent Channel Logo / Animated GIF + Optional Channel Tag
        if (project.logo.enabled) {
            drawChannelLogo(canvas, w, h, project, positionMs, targetBitmapDim)
        }

        // 4. Lower-Third Headline Deck & Scrolling News Ticker
        val tickerH = if (project.showTicker && project.tickerText.isNotBlank()) minDim * 0.078f else 0f

        // Optional Source Credit Pill right above lower-third
        if (project.sourceCredit.isNotBlank()) {
            val credit = project.sourceCredit.trim()
            textPaint.typeface = resolveTypeface(credit, bodyTypeface)
            textPaint.textSize = (minDim * 0.026f).coerceAtLeast(11f)
            textPaint.textAlign = Paint.Align.RIGHT
            val creditW = textPaint.measureText(credit) + minDim * 0.04f
            val creditH = minDim * 0.045f
            val baseBottom = h - tickerH - (if (project.showLowerThird) minDim * 0.22f else h * 0.03f)
            rectF.set(w - w * 0.035f - creditW, baseBottom - creditH, w - w * 0.035f, baseBottom)
            solidPaint.color = Color.argb(165, 10, 14, 22)
            canvas.drawRoundRect(rectF, creditH * 0.3f, creditH * 0.3f, solidPaint)
            textPaint.color = Color.argb(230, 226, 232, 240)
            canvas.drawText(credit, w - w * 0.035f - minDim * 0.02f, baseBottom - creditH * 0.28f, textPaint)
        }

        if (project.showLowerThird && project.headlineText.isNotBlank()) {
            drawLowerThird(canvas, w, h, project, primary, accent, tickerH)
        }
        if (tickerH > 0f) {
            drawScrollingTicker(canvas, w, h, project, primary, accent, tickerH, positionMs)
        }
    }

    private fun drawChannelLogo(
        canvas: Canvas,
        w: Int,
        h: Int,
        project: NewsProject,
        positionMs: Long,
        targetBitmapDim: Int
    ) {
        val logoCfg = project.logo
        val minDim = minOf(w, h).toFloat()
        val logoSize = minDim * logoCfg.sizePercent.coerceIn(0.07f, 0.28f)
        val cx = w * logoCfg.position.xNorm
        val cy = h * logoCfg.position.yNorm
        val left = (cx - logoSize / 2f).coerceIn(w * 0.025f, w - logoSize - w * 0.025f)
        val top = (cy - logoSize / 2f).coerceIn(h * 0.03f, h - logoSize - h * 0.20f)

        val pulseScale = if (logoCfg.animatedPulse) {
            1.0f + 0.025f * sin(positionMs / 500.0).toFloat()
        } else {
            1.0f
        }

        canvas.save()
        canvas.scale(pulseScale, pulseScale, left + logoSize / 2f, top + logoSize / 2f)

        val alphaInt = (logoCfg.opacity * 255).toInt().coerceIn(40, 255)
        val gifMovie = bitmapLoader.loadLogoMovieIfGif(logoCfg.customUri)
        if (gifMovie != null) {
            bitmapLoader.drawGifFrame(canvas, gifMovie, positionMs, left, top, logoSize, alphaInt)
        } else {
            val bmp: Bitmap? = bitmapLoader.loadDefaultLogoBitmap(
                customUri = logoCfg.customUri,
                targetSize = (targetBitmapDim / 3).coerceAtLeast(160)
            )
            if (bmp != null) {
                rectF.set(left, top, left + logoSize, top + logoSize)
                solidPaint.color = Color.argb((alphaInt * 0.5f).toInt(), 255, 255, 255)
                val corner = logoSize * 0.16f
                canvas.drawRoundRect(
                    left - 2f,
                    top - 2f,
                    left + logoSize + 2f,
                    top + logoSize + 2f,
                    corner,
                    corner,
                    solidPaint
                )
                bitmapPaint.alpha = alphaInt
                canvas.save()
                val clipPath = android.graphics.Path().apply {
                    addRoundRect(rectF, corner, corner, android.graphics.Path.Direction.CW)
                }
                canvas.clipPath(clipPath)
                canvas.drawBitmap(bmp, null, rectF, bitmapPaint)
                canvas.restore()
                bitmapPaint.alpha = 255
            }
        }

        if (logoCfg.channelTag.isNotBlank()) {
            val tag = logoCfg.channelTag.trim()
            textPaint.typeface = resolveTypeface(tag, headlineTypeface)
            textPaint.textSize = (minDim * 0.026f).coerceAtLeast(10f)
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = Color.argb(alphaInt, 255, 255, 255)
            canvas.drawText(tag, left + logoSize / 2f, top + logoSize + minDim * 0.032f, textPaint)
        }
        canvas.restore()
    }

    private fun drawLowerThird(
        canvas: Canvas,
        w: Int,
        h: Int,
        project: NewsProject,
        primary: Int,
        accent: Int,
        tickerHeight: Float
    ) {
        val minDim = minOf(w, h).toFloat()
        val marginX = w * 0.035f
        val bottomY = h - tickerHeight - h * 0.022f

        val headlineRaw = project.headlineText.trim()
        val headlineDisplay = if (headlineRaw.any { it in '\u0980'..'\u09FF' }) headlineRaw else headlineRaw.uppercase()
        val availTextW = (w - marginX * 2f - minDim * 0.09f).toInt().coerceAtLeast(80)

        textPaint.typeface = resolveTypeface(headlineDisplay, headlineTypeface)
        textPaint.textSize = (minDim * 0.050f).coerceIn(14f, 54f)
        textPaint.textAlign = Paint.Align.LEFT

        val layout = StaticLayout.Builder
            .obtain(headlineDisplay, 0, headlineDisplay.length, textPaint, availTextW)
            .setAlignment(
                if (project.lowerThirdStyle == LowerThirdStyle.BOLD_BANNER) {
                    Layout.Alignment.ALIGN_CENTER
                } else {
                    Layout.Alignment.ALIGN_NORMAL
                }
            )
            .setMaxLines(2)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()

        val hasSub = project.subHeadlineText.isNotBlank() &&
            (project.lowerThirdStyle == LowerThirdStyle.BREAKING_BAR || project.lowerThirdStyle == LowerThirdStyle.DUAL_DECK)
        val subH = if (hasSub) minDim * 0.048f else 0f
        val padV = minDim * 0.024f
        val cardH = subH + layout.height + padV * 2f
        val topY = bottomY - cardH

        when (project.lowerThirdStyle) {
            LowerThirdStyle.BREAKING_BAR, LowerThirdStyle.DUAL_DECK -> {
                rectF.set(marginX, topY, w - marginX, bottomY)
                solidPaint.color = Color.argb(232, 13, 18, 28)
                canvas.drawRoundRect(rectF, minDim * 0.015f, minDim * 0.015f, solidPaint)

                solidPaint.color = primary
                canvas.drawRect(marginX, topY, marginX + minDim * 0.018f, bottomY, solidPaint)

                if (hasSub) {
                    solidPaint.color = accent
                    canvas.drawRect(marginX + minDim * 0.018f, topY, w - marginX, topY + subH, solidPaint)
                    textPaint.typeface = resolveTypeface(project.subHeadlineText, bodyTypeface)
                    textPaint.color = Color.rgb(12, 15, 22)
                    textPaint.textSize = (subH * 0.60f).coerceAtLeast(10f)
                    textPaint.textAlign = Paint.Align.LEFT
                    canvas.drawText(
                        project.subHeadlineText.uppercase(),
                        marginX + minDim * 0.036f,
                        topY + subH * 0.72f,
                        textPaint
                    )
                }

                // Restore headline paint for StaticLayout draw
                textPaint.typeface = resolveTypeface(headlineDisplay, headlineTypeface)
                textPaint.textSize = (minDim * 0.050f).coerceIn(14f, 54f)
                textPaint.color = Color.WHITE
                canvas.save()
                canvas.translate(marginX + minDim * 0.040f, topY + subH + padV)
                layout.draw(canvas)
                canvas.restore()
            }
            LowerThirdStyle.MINIMAL_GLASS -> {
                rectF.set(marginX, topY, w - marginX, bottomY)
                solidPaint.color = Color.argb(198, 16, 23, 36)
                canvas.drawRoundRect(rectF, minDim * 0.025f, minDim * 0.025f, solidPaint)

                solidPaint.color = accent
                canvas.drawRect(marginX, bottomY - 4f, w - marginX, bottomY, solidPaint)

                textPaint.color = Color.WHITE
                canvas.save()
                canvas.translate(marginX + minDim * 0.035f, topY + padV)
                layout.draw(canvas)
                canvas.restore()
            }
            LowerThirdStyle.BOLD_BANNER -> {
                rectF.set(marginX, topY, w - marginX, bottomY)
                solidPaint.color = primary
                canvas.drawRoundRect(rectF, minDim * 0.018f, minDim * 0.018f, solidPaint)

                textPaint.color = Color.WHITE
                canvas.save()
                canvas.translate(marginX + minDim * 0.045f, topY + padV)
                layout.draw(canvas)
                canvas.restore()
            }
            LowerThirdStyle.DOCUMENTARY_SLATE -> {
                rectF.set(marginX, topY, w - marginX, bottomY)
                solidPaint.color = Color.argb(215, 20, 20, 24)
                canvas.drawRect(rectF, solidPaint)
                solidPaint.color = accent
                canvas.drawRect(marginX, topY, marginX + minDim * 0.012f, bottomY, solidPaint)

                textPaint.color = Color.WHITE
                canvas.save()
                canvas.translate(marginX + minDim * 0.035f, topY + padV)
                layout.draw(canvas)
                canvas.restore()
            }
            LowerThirdStyle.TICKER_ONLY -> {
                rectF.set(marginX, topY, w - marginX, bottomY)
                solidPaint.color = Color.argb(220, 10, 14, 22)
                canvas.drawRoundRect(rectF, minDim * 0.015f, minDim * 0.015f, solidPaint)

                textPaint.color = Color.WHITE
                canvas.save()
                canvas.translate(marginX + minDim * 0.035f, topY + padV)
                layout.draw(canvas)
                canvas.restore()
            }
        }
    }

    private fun drawScrollingTicker(
        canvas: Canvas,
        w: Int,
        h: Int,
        project: NewsProject,
        primary: Int,
        accent: Int,
        tickerHeight: Float,
        positionMs: Long
    ) {
        val top = h - tickerHeight
        solidPaint.color = Color.rgb(10, 13, 20)
        canvas.drawRect(0f, top, w.toFloat(), h.toFloat(), solidPaint)

        solidPaint.color = primary
        canvas.drawRect(0f, top, w.toFloat(), top + 3f, solidPaint)

        val badgeLabel = "LIVE"
        textPaint.typeface = monoTypeface
        textPaint.textSize = (tickerHeight * 0.45f).coerceAtLeast(10f)
        textPaint.textAlign = Paint.Align.CENTER
        val tagW = maxOf(w * 0.17f, textPaint.measureText(badgeLabel) + w * 0.05f)

        solidPaint.color = accent
        canvas.drawRect(0f, top, tagW, h.toFloat(), solidPaint)

        textPaint.color = Color.rgb(10, 13, 20)
        canvas.drawText(badgeLabel, tagW / 2f, top + tickerHeight * 0.67f, textPaint)

        val tickerStr = project.tickerText.ifBlank { "NEWS DESK LIVE COVERAGE • " }
        textPaint.typeface = resolveTypeface(tickerStr, bodyTypeface)
        textPaint.color = Color.WHITE
        textPaint.textSize = (tickerHeight * 0.46f).coerceAtLeast(11f)
        textPaint.textAlign = Paint.Align.LEFT

        val unitW = textPaint.measureText(tickerStr).coerceAtLeast(100f)
        val scrollPx = ((positionMs / 1000f) * (w * 0.18f)) % unitW

        canvas.save()
        canvas.clipRect(tagW, top, w.toFloat(), h.toFloat())
        var drawX = tagW + w * 0.04f - scrollPx
        while (drawX < w + unitW) {
            canvas.drawText(tickerStr, drawX, top + tickerHeight * 0.67f, textPaint)
            drawX += unitW
        }
        canvas.restore()
    }

    private fun drawCustomOverlay(
        canvas: Canvas,
        w: Int,
        h: Int,
        item: com.example.model.TextOverlayItem,
        primary: Int,
        accent: Int
    ) {
        val minDim = minOf(w, h).toFloat()
        textPaint.typeface = resolveTypeface(item.text, headlineTypeface)
        textPaint.textSize = (minDim * 0.052f * item.scale).coerceIn(14f, 84f)
        textPaint.textAlign = Paint.Align.CENTER

        val textW = textPaint.measureText(item.text)
        val padH = minDim * 0.032f
        val padV = minDim * 0.018f
        val cx = w * item.xNorm.coerceIn(0.12f, 0.88f)
        val cy = h * item.yNorm.coerceIn(0.12f, 0.80f)
        val boxW = textW + padH * 2f
        val boxH = textPaint.textSize + padV * 2f

        rectF.set(cx - boxW / 2f, cy - boxH / 2f, cx + boxW / 2f, cy + boxH / 2f)
        when (item.style) {
            OverlayStyle.RED_PILL -> {
                solidPaint.color = primary
                canvas.drawRoundRect(rectF, boxH * 0.35f, boxH * 0.35f, solidPaint)
            }
            OverlayStyle.DARK_BOX -> {
                solidPaint.color = Color.argb(210, 12, 16, 26)
                canvas.drawRoundRect(rectF, boxH * 0.2f, boxH * 0.2f, solidPaint)
            }
            OverlayStyle.AMBER_TAG -> {
                solidPaint.color = accent
                canvas.drawRoundRect(rectF, boxH * 0.2f, boxH * 0.2f, solidPaint)
            }
            OverlayStyle.CLEAN_SHADOW -> {
                textPaint.color = Color.argb(180, 0, 0, 0)
                canvas.drawText(item.text, cx + 2f, cy + textPaint.textSize * 0.35f + 2f, textPaint)
            }
        }

        textPaint.color = if (item.style == OverlayStyle.AMBER_TAG) Color.rgb(12, 15, 22) else item.textColorArgb.toInt()
        canvas.drawText(item.text, cx, cy + textPaint.textSize * 0.35f, textPaint)
    }

    private fun easeInOut(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }
}
