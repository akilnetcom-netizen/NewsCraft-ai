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
 * Unified offline registry of 79,000+ animated newsroom stickers, flat-vector 2D explainers,
 * advanced analytical infographics, VFX/doodles, forces/defense, and animated scene backdrops.
 */
object StickerCatalogRegistry {
    val allEntries: List<StickerCatalogEntry> by lazy {
        ArrayList<StickerCatalogEntry>(82_000).apply {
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
            addAll(StickerCatalogPart46.entries)
            addAll(StickerCatalogPart47.entries)
            addAll(StickerCatalogPart48.entries)
            addAll(StickerCatalogPart49.entries)
            addAll(StickerCatalogPart50.entries)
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

    private fun fastFoldNoTrim(s: String): String {
        val len = s.length
        var needsFold = false
        for (i in 0 until len) {
            val c = s[i]
            if ((c in 'A'..'Z') || c == '\u09DF' || c == '\u09DC' || c == '\u09DD' ||
                c == '\u09C0' || c == '\u09C2' || (c > '\u007F' && Character.isUpperCase(c))
            ) {
                needsFold = true
                break
            }
        }
        if (!needsFold) return s
        val sb = StringBuilder(len + 2)
        for (i in 0 until len) {
            when (val c = s[i]) {
                in 'A'..'Z' -> sb.append((c.code + 32).toChar())
                '\u09DF' -> sb.append("য়")
                '\u09DC' -> sb.append("ড়")
                '\u09DD' -> sb.append("ঢ়")
                '\u09C0' -> sb.append('ি')
                '\u09C2' -> sb.append('ু')
                else -> if (c > '\u007F' && Character.isUpperCase(c)) {
                    sb.append(c.lowercaseChar())
                } else {
                    sb.append(c)
                }
            }
        }
        return sb.toString()
    }

    internal fun foldBengaliChars(s: String): String = fastFoldNoTrim(s.trim())

    private fun matchesPreFoldedTokens(entry: StickerCatalogEntry, foldedTokens: Array<String>): Boolean {
        val foldedTitle = fastFoldNoTrim(entry.title)
        val foldedBnTitle = fastFoldNoTrim(entry.bnTitle)
        for (i in foldedTokens.indices) {
            val tok = foldedTokens[i]
            if (foldedTitle.contains(tok) || foldedBnTitle.contains(tok)) continue
            if (entry.emblem.isNotEmpty() && fastFoldNoTrim(entry.emblem).contains(tok)) continue
            var kwHit = false
            val kws = entry.keywords
            for (k in kws.indices) {
                if (fastFoldNoTrim(kws[k]).contains(tok)) {
                    kwHit = true
                    break
                }
            }
            if (!kwHit) return false
        }
        return true
    }

    /** Fast low-allocation search matcher across title, bnTitle, emblem, and keywords. */
    fun matchesSearchTokens(entry: StickerCatalogEntry, tokens: List<String>): Boolean {
        if (tokens.isEmpty()) return true
        val folded = Array(tokens.size) { foldBengaliChars(tokens[it]) }
        return matchesPreFoldedTokens(entry, folded)
    }

    /** Batch-optimized search & favorite filter for large 79,000+ element lists off the main thread. */
    fun searchEntries(
        baseList: List<StickerCatalogEntry>,
        tokens: List<String>,
        favoriteIds: Set<String> = emptySet(),
        favoritesOnly: Boolean = false
    ): List<StickerCatalogEntry> {
        if (tokens.isEmpty() && !favoritesOnly) return baseList
        val folded = if (tokens.isEmpty()) emptyArray() else Array(tokens.size) { foldBengaliChars(tokens[it]) }
        val result = ArrayList<StickerCatalogEntry>(minOf(baseList.size, 512))
        for (i in baseList.indices) {
            val entry = baseList[i]
            if (favoritesOnly && entry.id !in favoriteIds) continue
            if (folded.isNotEmpty() && !matchesPreFoldedTokens(entry, folded)) continue
            result.add(entry)
        }
        return result
    }

    private val byIdMap: Map<String, StickerCatalogEntry> by lazy {
        HashMap<String, StickerCatalogEntry>(allEntries.size * 4 / 3 + 16).apply {
            for (e in allEntries) put(e.id, e)
        }
    }

    private val bnNormSuffix = Regex("(গুলোর|গুলি|গুলো|দেরকে|দের|গুলোয়|টিতে|টির|টিকে|য়|তে|কে|ের|র)$")

    private val splitPhraseSkipTokens: Set<String> by lazy {
        listOf(
            "এবং", "বনাম", "থেকে", "হতে", "নিয়ে", "দিয়ে", "জন্য", "জন্যে", "সাথে", "সঙ্গে",
            "পর্যন্ত", "শুরু", "শুরুর", "তথ্যমতে", "অনুযায়ী", "সাবেক", "বয়সী", "প্রাণ", "দলের",
            "হয়ে", "হচ্ছে", "হয়েছে", "করছে", "করেছে", "হন", "ছিলেন", "থাকেন", "সদস্য", "হাজার",
            "প্রক্রিয়া", "রূপান্তর", "ব্যবস্থা", "পদ্ধতি", "বিষয়", "অবস্থা", "কার্যক্রম", "ক্ষেত্রে",
            "পরিবর্তন", "ধাপ", "কার্ড", "ভেক্টর", "অ্যানিমেশন", "২ডি",
            "and", "for", "with", "from", "the", "flat", "vector", "2d"
        ).flatMap { raw ->
            val f = foldBengaliChars(raw)
            val n = bnNormSuffix.replace(f, "").let { if (it.length >= 4 && it.endsWith("ে")) it.dropLast(1) else it }
            listOf(raw, f, n)
        }.toSet()
    }

    internal fun normalizeForIndex(raw: String): String {
        val cleaned = foldBengaliChars(raw)
        val step1 = bnNormSuffix.replace(cleaned, "")
        return if (step1.length >= 4 && step1.endsWith("ে")) {
            step1.dropLast(1)
        } else {
            step1
        }
    }

    private fun addUniqueEntry(list: ArrayList<StickerCatalogEntry>, entry: StickerCatalogEntry) {
        val sz = list.size
        if (sz == 0) {
            list.add(entry)
            return
        }
        if (list[sz - 1] === entry) return
        if (sz >= 2 && list[sz - 2] === entry) return
        if (!list.contains(entry)) {
            list.add(entry)
        }
    }

    /**
     * Inverted keyword -> entries index built lazily once for O(1) storyboard matching across 79,000+ items.
     * Uses compact ArrayList buckets instead of LinkedHashSet to minimize heap overhead on 1-2GB RAM phones.
     */
    val keywordIndex: Map<String, List<StickerCatalogEntry>> by lazy {
        val map = HashMap<String, ArrayList<StickerCatalogEntry>>(24_576)
        for (entry in allEntries) {
            if (entry.baseKind == AnimatedStickerKind.DYNAMIC_KEYWORD_CARD ||
                entry.badgeStyle == StickerBadgeStyle.SCENE_BACKDROP_TILE
            ) continue
            for (kw in entry.keywords) {
                val lower = foldBengaliChars(kw)
                if (lower.isNotEmpty()) {
                    addUniqueEntry(map.getOrPut(lower) { ArrayList(4) }, entry)
                    val norm = normalizeForIndex(lower)
                    if (norm.length >= 2 && norm != lower) {
                        addUniqueEntry(map.getOrPut(norm) { ArrayList(4) }, entry)
                    }
                    if (' ' in lower) {
                        for (part in lower.split(' ')) {
                            val p = normalizeForIndex(part)
                            if (p.length >= 3 && p !in splitPhraseSkipTokens && part !in splitPhraseSkipTokens) {
                                addUniqueEntry(map.getOrPut(p) { ArrayList(4) }, entry)
                            }
                        }
                    }
                }
            }
        }
        map
    }

    /**
     * Canonical multi-character (>= 5 chars) fallback index capped to max 1 per (baseKind, firstKeyword)
     * and max 16 per AnimatedStickerKind (~1,800 canonical entries instead of 79,000+ variants).
     */
    val compoundFallbackEntries: List<StickerCatalogEntry> by lazy {
        val seenSeedKeys = HashSet<Pair<AnimatedStickerKind, String>>(2_400)
        val perKindCounts = HashMap<AnimatedStickerKind, Int>(256)
        val result = ArrayList<StickerCatalogEntry>(2_200)
        for (entry in allEntries) {
            if (entry.baseKind == AnimatedStickerKind.DYNAMIC_KEYWORD_CARD ||
                entry.badgeStyle == StickerBadgeStyle.SCENE_BACKDROP_TILE ||
                entry.keywords.none { it.length >= 5 }
            ) continue
            val kindCount = perKindCounts[entry.baseKind] ?: 0
            if (kindCount >= 16) continue
            val firstKw = foldBengaliChars(entry.keywords.firstOrNull().orEmpty())
            if (seenSeedKeys.add(entry.baseKind to firstKw)) {
                perKindCounts[entry.baseKind] = kindCount + 1
                result.add(entry)
            }
        }
        result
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
