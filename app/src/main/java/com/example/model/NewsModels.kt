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
    FAST_480P("480p Turbo", "Fastest • 1-2GB RAM", 24, 2_000_000),
    HD_720P("720p HD", "Fast • Balanced", 24, 3_800_000),
    FULL_1080P("1080p Full HD", "Broadcast 30fps", 30, 7_500_000)
}

enum class ClipType {
    PHOTO,
    VIDEO
}

enum class FitMode(val label: String) {
    AUTO_FIT("Smart Fit"),
    BLUR_FIT("Blur BG"),
    CROP_FILL("Fill Crop")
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

enum class SubtitleLineMode(val label: String) {
    ALL("All"),
    MONOLINE("Monoline"),
    MULTILINE("Multiline")
}

enum class SubtitlePresetStyle(
    val label: String,
    val isMultilinePreferred: Boolean,
    val defaultTextArgb: Long,
    val defaultHighlightArgb: Long,
    val defaultStrokeArgb: Long
) {
    HIGHLIGHTER_PEN("Highlighter Pen", true, 0xFFFFFFFFL, 0xFFB81D9EL, 0xFF0A0D14L),
    RANDOM_SCALE("Random Scale", true, 0xFFFFFFFFL, 0xFFE11D48L, 0xFF0A0D14L),
    CHAT_BUBBLES("Chat Bubbles", false, 0xFFFFFFFFL, 0xFF7C3AEDL, 0xFF0A0D14L),
    GHOSTED("Ghosted", false, 0xFFFFFFFFL, 0xFF0F131AL, 0xFF0A0D14L),
    CLASSIC_REVEAL("Classic Reveal", true, 0xFFFACC15L, 0xFF000000L, 0xFF000000L),
    QUIET_HEADLINE("Quiet Headline", false, 0xFFFFFFFFL, 0xFF141820L, 0xFF000000L),
    HEAVY("Heavy", false, 0xFFFACC15L, 0xFF000000L, 0xFF05070BL),
    MINIMAL("Minimal", false, 0xFFFFFFFFL, 0xFF000000L, 0xFF05070BL)
}

enum class SubtitleFontOption(val label: String) {
    HIND_SILIGURI("Bangla Bold"),
    BARLOW_CONDENSED("News Condensed"),
    PLUS_JAKARTA("Clean Sans"),
    JETBRAINS_MONO("Broadcast Mono")
}

enum class SubtitleAnimation(val label: String) {
    NONE("Static"),
    POP_IN("Pop In"),
    WORD_HIGHLIGHT("Word Pulse"),
    TYPEWRITER("Typewriter"),
    SLIDE_UP("Slide Up"),
    FADE("Smooth Fade")
}

data class SubtitleCue(
    val id: String = UUID.randomUUID().toString(),
    val index: Int = 1,
    val startMs: Long,
    val endMs: Long,
    val text: String
)

data class SubtitleStyleConfig(
    val enabled: Boolean = true,
    val fileName: String = "",
    val preset: SubtitlePresetStyle = SubtitlePresetStyle.HIGHLIGHTER_PEN,
    val lineMode: SubtitleLineMode = SubtitleLineMode.MULTILINE,
    val font: SubtitleFontOption = SubtitleFontOption.HIND_SILIGURI,
    val animation: SubtitleAnimation = SubtitleAnimation.POP_IN,
    val textColorArgb: Long = 0xFFFFFFFFL,
    val highlightColorArgb: Long = 0xFFB81D9EL,
    val strokeColorArgb: Long = 0xFF0A0D14L,
    val fontSizeScale: Float = 1.0f,
    val yNorm: Float = 0.67f,
    val cues: List<SubtitleCue> = emptyList()
)

data class MediaClip(
    val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val type: ClipType,
    val title: String = "Clip",
    val durationMs: Long = 4000L,
    val sourceDurationMs: Long = 4000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 4000L,
    val fitMode: FitMode = FitMode.AUTO_FIT,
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
    val subtitles: SubtitleStyleConfig = SubtitleStyleConfig(),
    val audio: AudioConfig = AudioConfig(),
    val logo: LogoConfig = LogoConfig(),
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    val totalDurationMs: Long
        get() = clips.sumOf { (it.durationMs / it.speed).toLong().coerceAtLeast(800L) }
}
