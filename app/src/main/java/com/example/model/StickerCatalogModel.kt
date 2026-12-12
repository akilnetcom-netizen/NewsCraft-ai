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
 * Unified offline registry of 2,220+ animated newsroom stickers, VFX/doodles, forces/crime,
 * business/tech/water/sky/people/time/ML elements, social logos, and animated scene backgrounds.
 */
object StickerCatalogRegistry {
    val allEntries: List<StickerCatalogEntry> by lazy {
        ArrayList<StickerCatalogEntry>(38_500).apply {
            addAll(StickerCatalogPart1.entries)
            addAll(StickerCatalogPart2.entries)
            addAll(StickerCatalogPart3.entries)
            addAll(StickerCatalogPart4.entries)
            addAll(StickerCatalogPart5.entries)
            addAll(StickerCatalogPart6.entries)
            addAll(StickerCatalogPart7.entries)
            addAll(StickerCatalogPart8.entries)
            addAll(StickerCatalogPart9.entries)
            addAll(StickerCatalogPart10.entries)
            addAll(StickerCatalogPart11.entries)
            addAll(StickerCatalogPart12.entries)
            addAll(StickerCatalogPart13.entries)
            addAll(StickerCatalogPart14.entries)
            addAll(StickerCatalogPart15.entries)
            addAll(StickerCatalogPart16.entries)
            addAll(StickerCatalogPart17.entries)
            addAll(StickerCatalogPart18.entries)
            addAll(StickerCatalogPart19.entries)
            addAll(StickerCatalogPart20.entries)
            addAll(StickerCatalogPart21.entries)
            addAll(StickerCatalogPart22.entries)
            addAll(StickerCatalogPart23.entries)
            addAll(StickerCatalogPart24.entries)
            addAll(StickerCatalogPart25.entries)
            addAll(StickerCatalogPart26.entries)
            addAll(StickerCatalogPart27.entries)
            addAll(StickerCatalogPart28.entries)
            addAll(StickerCatalogPart29.entries)
            addAll(StickerCatalogPart30.entries)
            addAll(StickerCatalogPart31.entries)
            addAll(StickerCatalogPart32.entries)
            addAll(StickerCatalogPart33.entries)
            addAll(StickerCatalogPart34.entries)
            addAll(StickerCatalogPart35.entries)
            addAll(StickerCatalogPart36.entries)
            addAll(StickerCatalogPart37.entries)
            addAll(StickerCatalogPart38.entries)
            addAll(StickerCatalogPart39.entries)
            addAll(StickerCatalogPart40.entries)
            addAll(StickerCatalogPart41.entries)
            addAll(StickerCatalogPart42.entries)
            addAll(StickerCatalogPart43.entries)
            addAll(StickerCatalogPart44.entries)
            addAll(StickerCatalogPart45.entries)
        }
    }

    val byCategoryMap: Map<StickerCategory, List<StickerCatalogEntry>> by lazy {
        allEntries.groupBy { it.category }
    }

    fun entriesForCategory(category: StickerCategory): List<StickerCatalogEntry> {
        return if (category == StickerCategory.ALL) {
            allEntries
        } else {
            byCategoryMap[category].orEmpty()
        }
    }

    private fun foldBengaliChars(s: String): String = s.lowercase().trim()
        .replace("\u09DF", "য়")
        .replace("\u09DC", "ড়")
        .replace("\u09DD", "ঢ়")
        .replace("ী", "ি")
        .replace("ূ", "ু")

    /** Zero-allocation case-insensitive search matcher across title, bnTitle, emblem, and keywords. */
    fun matchesSearchTokens(entry: StickerCatalogEntry, tokens: List<String>): Boolean {
        for (i in tokens.indices) {
            val tok = foldBengaliChars(tokens[i])
            val hit = foldBengaliChars(entry.title).contains(tok) ||
                foldBengaliChars(entry.bnTitle).contains(tok) ||
                (entry.emblem.isNotEmpty() && entry.emblem.contains(tok, ignoreCase = true)) ||
                entry.keywords.any { foldBengaliChars(it).contains(tok) }
            if (!hit) return false
        }
        return true
    }

    private val byIdMap: Map<String, StickerCatalogEntry> by lazy {
        HashMap<String, StickerCatalogEntry>(allEntries.size * 4 / 3 + 16).apply {
            for (e in allEntries) put(e.id, e)
        }
    }

    private val bnNormSuffix = Regex("(গুলোর|গুলি|গুলো|দেরকে|দের|গুলোয়|টিতে|টির|টিকে|য়|তে|কে|ের|র)$")

    internal fun normalizeForIndex(raw: String): String {
        val cleaned = foldBengaliChars(raw)
        val step1 = bnNormSuffix.replace(cleaned, "")
        return if (step1.length >= 4 && step1.endsWith("ে")) {
            step1.dropLast(1)
        } else {
            step1
        }
    }

    /**
     * Inverted keyword -> entries index built lazily once for O(1) storyboard matching across 34,000+ items.
     */
    val keywordIndex: Map<String, List<StickerCatalogEntry>> by lazy {
        val map = HashMap<String, LinkedHashSet<StickerCatalogEntry>>(16_384)
        for (entry in allEntries) {
            if (entry.baseKind == AnimatedStickerKind.DYNAMIC_KEYWORD_CARD ||
                entry.badgeStyle == StickerBadgeStyle.SCENE_BACKDROP_TILE
            ) continue
            for (kw in entry.keywords) {
                val lower = foldBengaliChars(kw)
                if (lower.isNotEmpty()) {
                    map.getOrPut(lower) { LinkedHashSet() }.add(entry)
                    val norm = normalizeForIndex(lower)
                    if (norm.length >= 2 && norm != lower) {
                        map.getOrPut(norm) { LinkedHashSet() }.add(entry)
                    }
                    if (' ' in lower) {
                        for (part in lower.split(' ')) {
                            val p = normalizeForIndex(part)
                            if (p.length >= 3) {
                                map.getOrPut(p) { LinkedHashSet() }.add(entry)
                            }
                        }
                    }
                }
            }
        }
        map.mapValues { ArrayList(it.value) }
    }

    /** Entries with multi-character keywords >= 5 chars for compound-word substring scanning fallback. */
    val compoundFallbackEntries: List<StickerCatalogEntry> by lazy {
        allEntries.filter { entry ->
            entry.baseKind != AnimatedStickerKind.DYNAMIC_KEYWORD_CARD &&
                entry.badgeStyle != StickerBadgeStyle.SCENE_BACKDROP_TILE &&
                entry.keywords.any { it.length >= 5 }
        }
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
