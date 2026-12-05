package com.example.model

import java.util.UUID

enum class AspectRatioOption(
    val label: String,
    val ratio: Float,
    val width720: Int,
    val height720: Int,
    val width480: Int,
    val height480: Int,
    val width1080: Int,
    val height1080: Int
) {
    RATIO_16_9("16:9", 16f / 9f, 1280, 720, 854, 480, 1920, 1080),
    RATIO_9_16("9:16", 9f / 16f, 720, 1280, 480, 854, 1080, 1920),
    RATIO_1_1("1:1", 1f, 720, 720, 480, 480, 1080, 1080)
}

enum class ExportResolution(val label: String, val badge: String, val fps: Int, val bitrate: Int) {
    FAST_480P("480p Fast", "1GB RAM Safe", 24, 2_200_000),
    HD_720P("720p HD", "Recommended", 30, 4_500_000),
    FULL_1080P("1080p Full HD", "Broadcast", 30, 8_000_000)
}

enum class ClipType {
    PHOTO,
    VIDEO
}

enum class FitMode(val label: String) {
    CROP_FILL("Fill Frame"),
    BLUR_FIT("Blur Backdrop")
}

/**
 * 10 automatic photo motion animations designed to keep news viewers engaged.
 */
enum class PhotoMotionPreset(val label: String, val shortTag: String) {
    ZOOM_IN("Zoom In", "Zoom+"),
    ZOOM_OUT("Zoom Out", "Zoom-"),
    PAN_LEFT("Pan Left", "Pan L"),
    PAN_RIGHT("Pan Right", "Pan R"),
    DIAG_SWEEP("Ken Burns Sweep", "Sweep"),
    FLASH_PULSE("Flash + Zoom", "Flash"),
    HEARTBEAT("Urgent Pulse", "Pulse"),
    TILT_DRIFT("Editorial Tilt", "Tilt"),
    POP_PUNCH("Punch Focus", "Punch"),
    STATIC("Still Frame", "Still")
}

/**
 * 10 automatic newsroom transitions between clips.
 */
enum class NewsTransition(val label: String, val durationMs: Long) {
    CROSSFADE("Crossfade", 450L),
    FLASH_WHITE("News Flash", 320L),
    SLIDE_LEFT("Slide Left", 420L),
    SLIDE_RIGHT("Slide Right", 420L),
    WIPE_BAR("Accent Wipe", 480L),
    ZOOM_CUT("Zoom Cut", 360L),
    SHUTTER_BLIND("Shutter", 440L),
    GLITCH_SCAN("Signal Cut", 300L),
    DIP_BLACK("Dip Black", 500L),
    HARD_CUT("Hard Cut", 0L)
}

enum class NewsFilter(val label: String) {
    NONE("Original"),
    BROADCAST_CRISP("Broadcast"),
    CINEMA_DRAMA("Drama"),
    COOL_TECH("Tech Blue"),
    WARM_ARCHIVE("Archive"),
    NOIR_DOC("Noir Doc")
}

enum class LowerThirdStyle(val label: String) {
    BREAKING_BAR("Breaking Deck"),
    MINIMAL_GLASS("Glass Slate"),
    BOLD_BANNER("Bold Banner"),
    TICKER_ONLY("Clean Ticker"),
    DUAL_DECK("Dual Broadcast"),
    DOCUMENTARY_SLATE("Doc Slate")
}

enum class LogoPosition(val label: String, val xNorm: Float, val yNorm: Float) {
    TOP_RIGHT("Top Right", 0.86f, 0.10f),
    TOP_LEFT("Top Left", 0.14f, 0.10f),
    BOTTOM_RIGHT("Bottom Right", 0.86f, 0.74f),
    BOTTOM_LEFT("Bottom Left", 0.14f, 0.74f)
}

enum class OverlayStyle(val label: String) {
    RED_PILL("Breaking Pill"),
    DARK_BOX("Studio Box"),
    CLEAN_SHADOW("Clean White"),
    AMBER_TAG("Alert Tag")
}

data class MediaClip(
    val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val type: ClipType,
    val title: String = "Clip",
    val durationMs: Long = 4000L,
    val sourceDurationMs: Long = 4000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 4000L,
    val fitMode: FitMode = FitMode.CROP_FILL,
    val motionPreset: PhotoMotionPreset = PhotoMotionPreset.ZOOM_IN,
    val transitionOut: NewsTransition = NewsTransition.FLASH_WHITE,
    val filter: NewsFilter = NewsFilter.BROADCAST_CRISP,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val volume: Float = 0.4f,
    val speed: Float = 1.0f
)

data class TextOverlayItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val startMs: Long = 0L,
    val endMs: Long = 5000L,
    val xNorm: Float = 0.5f,
    val yNorm: Float = 0.28f,
    val scale: Float = 1.0f,
    val style: OverlayStyle = OverlayStyle.RED_PILL,
    val textColorArgb: Long = 0xFFFFFFFFL
)

data class LogoConfig(
    val enabled: Boolean = true,
    val customUri: String? = null,
    val channelTag: String = "",
    val position: LogoPosition = LogoPosition.TOP_RIGHT,
    val sizePercent: Float = 0.13f,
    val opacity: Float = 0.92f,
    val animatedPulse: Boolean = true
)

data class AudioConfig(
    val voiceoverUri: String? = null,
    val voiceoverName: String = "",
    val voiceoverVolume: Float = 1.0f,
    val voiceoverDurationMs: Long = 0L,
    val voiceBoost: Boolean = true,
    val bgmUri: String? = null,
    val bgmName: String = "",
    val bgmPresetId: String? = null,
    val bgmVolume: Float = 0.28f,
    val autoDucking: Boolean = true,
    val sfxOnTransitions: Boolean = true
)

data class NewsTemplate(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val aspectRatio: AspectRatioOption,
    val primaryColorHex: Long,
    val accentColorHex: Long,
    val lowerThirdStyle: LowerThirdStyle,
    val defaultBadgeLabel: String,
    val defaultMotionCycle: List<PhotoMotionPreset>,
    val defaultTransitionCycle: List<NewsTransition>,
    val defaultClipDurationMs: Long,
    val defaultFilter: NewsFilter,
    val sampleHeadline: String,
    val sampleTicker: String,
    val defaultBgmPresetId: String
)

data class NewsProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled News Story",
    val templateId: String = "breaking_24",
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_16_9,
    val primaryColorHex: Long = 0xFFE11D48L,
    val accentColorHex: Long = 0xFFF59E0BL,
    val lowerThirdStyle: LowerThirdStyle = LowerThirdStyle.BREAKING_BAR,
    val showLiveBadge: Boolean = true,
    val liveBadgeLabel: String = "BREAKING",
    val headlineText: String = "BREAKING NEWS: MAJOR DEVELOPMENT REPORTED LIVE",
    val subHeadlineText: String = "Exclusive visual report • Field Desk",
    val tickerText: String = "STAY TUNED FOR FULL COVERAGE • REPORT COMPILED BY NEWS DESK • SUBSCRIBE FOR LIVE UPDATES • ",
    val sourceCredit: String = "",
    val scriptText: String = "",
    val showLowerThird: Boolean = true,
    val showTicker: Boolean = true,
    val clips: List<MediaClip> = emptyList(),
    val textOverlays: List<TextOverlayItem> = emptyList(),
    val audio: AudioConfig = AudioConfig(),
    val logo: LogoConfig = LogoConfig(),
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    val totalDurationMs: Long
        get() = clips.sumOf { (it.durationMs / it.speed).toLong().coerceAtLeast(800L) }
}
