package com.example.model

enum class StickerBadgeStyle {
    CORE_VECTOR,
    SOCIAL_BRAND,
    HUD_EMBLEM,
    SCENE_BACKDROP_TILE
}

data class StickerCatalogEntry(
    val id: String,
    val title: String,
    val bnTitle: String,
    val category: StickerCategory,
    val baseKind: AnimatedStickerKind,
    val badgeStyle: StickerBadgeStyle = StickerBadgeStyle.HUD_EMBLEM,
    val emblem: String = "",
    val primaryArgb: Long = 0xFF06B6D4L,
    val accentArgb: Long = 0xFFE11D48L,
    val motion: StickerMotion = baseKind.defaultMotion,
    val sceneBgTheme: String = "",
    val keywords: List<String> = emptyList()
)

internal fun sEntry(
    id: String,
    title: String,
    bnTitle: String,
    category: StickerCategory,
    baseKind: AnimatedStickerKind,
    emblem: String = "",
    primaryArgb: Long = 0xFF06B6D4L,
    accentArgb: Long = 0xFFF59E0BL,
    motion: StickerMotion = baseKind.defaultMotion,
    sceneBgTheme: String = "",
    keywords: List<String> = emptyList()
): StickerCatalogEntry = StickerCatalogEntry(
    id = id,
    title = title,
    bnTitle = bnTitle,
    category = category,
    baseKind = baseKind,
    badgeStyle = if (emblem.isEmpty() && primaryArgb == 0xFF06B6D4L && accentArgb == 0xFFF59E0BL) {
        StickerBadgeStyle.CORE_VECTOR
    } else {
        StickerBadgeStyle.HUD_EMBLEM
    },
    emblem = emblem,
    primaryArgb = primaryArgb,
    accentArgb = accentArgb,
    motion = motion,
    sceneBgTheme = sceneBgTheme,
    keywords = keywords
)

internal fun brandEntry(
    id: String,
    title: String,
    bnTitle: String,
    emblem: String,
    primaryArgb: Long,
    accentArgb: Long = 0xFFFFFFFFL,
    motion: StickerMotion = StickerMotion.PULSE,
    keywords: List<String> = emptyList()
): StickerCatalogEntry = StickerCatalogEntry(
    id = id,
    title = title,
    bnTitle = bnTitle,
    category = StickerCategory.SOCIAL_BRANDS,
    baseKind = AnimatedStickerKind.SUBSCRIBE_CTA,
    badgeStyle = StickerBadgeStyle.SOCIAL_BRAND,
    emblem = emblem,
    primaryArgb = primaryArgb,
    accentArgb = accentArgb,
    motion = motion,
    sceneBgTheme = "BG_SOCIAL_NEON",
    keywords = keywords
)

internal fun bgEntry(
    id: String,
    title: String,
    bnTitle: String,
    baseKind: AnimatedStickerKind,
    themeId: String,
    primaryArgb: Long,
    accentArgb: Long,
    keywords: List<String> = emptyList()
): StickerCatalogEntry = StickerCatalogEntry(
    id = id,
    title = title,
    bnTitle = bnTitle,
    category = StickerCategory.BACKGROUNDS,
    baseKind = baseKind,
    badgeStyle = StickerBadgeStyle.SCENE_BACKDROP_TILE,
    emblem = "BG",
    primaryArgb = primaryArgb,
    accentArgb = accentArgb,
    motion = StickerMotion.FLOAT,
    sceneBgTheme = themeId,
    keywords = keywords
)

/**
 * Unified offline registry of 580+ animated newsroom stickers, social media brand logos,
 * military/border/rescue/family/market elements, and animated scene backgrounds.
 */
object StickerCatalogRegistry {
    val allEntries: List<StickerCatalogEntry> by lazy {
        StickerCatalogPart1.entries +
            StickerCatalogPart2.entries +
            StickerCatalogPart3.entries
    }

    private val byIdMap: Map<String, StickerCatalogEntry> by lazy {
        allEntries.associateBy { it.id }
    }

    fun findById(id: String): StickerCatalogEntry? = byIdMap[id]

    fun defaultForKind(kind: AnimatedStickerKind): StickerCatalogEntry {
        return allEntries.firstOrNull { it.baseKind == kind }
            ?: StickerCatalogEntry(
                id = "kind_${kind.name.lowercase()}",
                title = kind.title,
                bnTitle = kind.bnTitle,
                category = kind.category,
                baseKind = kind,
                badgeStyle = StickerBadgeStyle.CORE_VECTOR,
                keywords = kind.keywords
            )
    }
}
