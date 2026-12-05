package com.example.engine

import com.example.model.AnimatedStickerItem
import com.example.model.AnimatedStickerKind
import com.example.model.ClipType
import com.example.model.MediaClip
import com.example.model.NewsFilter
import com.example.model.NewsProject
import com.example.model.NewsTransition
import com.example.model.PhotoMotionPreset
import com.example.model.StickerBadgeStyle
import com.example.model.StickerCatalogEntry
import com.example.model.StickerCatalogRegistry
import com.example.model.StickerCategory
import com.example.model.SubtitleCue
import java.util.UUID

data class GeneratedStoryboardResult(
    val sceneClips: List<MediaClip>,
    val stickers: List<AnimatedStickerItem>,
    val cues: List<SubtitleCue>
)

private data class VisualBeat(
    val startMs: Long,
    val endMs: Long,
    val text: String
)

/**
 * 100% Offline Audio/SRT/Script -> Dynamic Multi-Beat Visual Storyboard Engine.
 * - Automatically slices long SRT cues (>4.2s) into 2.5s-3.5s rapid visual beats so frames never feel static.
 * - Matches 610+ offline stickers, social brand logos, and animated backdrops with diversity tracking
 *   so consecutive scenes never repeat the same boring visual.
 * - Extracts focus keywords into animated Dynamic Keyword Cards for any random unknown text.
 */
object OfflineStoryboardEngine {

    private val rangeRegex = Regex("""^\s*\[?(\d{1,2}):(\d{2})\]?\s*[-–—>]+\s*\[?(\d{1,2}):(\d{2})\]?\s*[:\-]?\s*(.+)$""")
    private val singleStampRegex = Regex("""^\s*\[?(\d{1,2}):(\d{2})\]?\s*[:\-]?\s*(.+)$""")

    private val stopWords = setOf(
        "এবং", "কিন্তু", "তবে", "আর", "ও", "বা", "যে", "যা", "যদি", "তাহলে", "কারণ", "জন্য", "জন্যে",
        "থেকে", "হতে", "দিয়ে", "নিয়ে", "সাথে", "সঙ্গে", "করে", "করা", "হয়েছে", "হবে", "হয়", "হচ্ছে",
        "করছে", "করেন", "বলেন", "বলেছেন", "জানান", "জানিয়েছেন", "জানা", "গেছে", "যায়", "পারে",
        "এই", "সেই", "ওই", "এক", "একটি", "কোনো", "কোন", "সব", "সকল", "অনেক", "কিছু", "বেশি", "কম",
        "আজ", "গত", "আগামী", "নতুন", "বড়", "ছোট", "ভালো", "খারাপ", "মধ্যে", "উপর", "নিচে", "পাশে",
        "তার", "তাদের", "তাঁর", "তাঁদের", "আমরা", "আমাদের", "আপনার", "তারা", "তিনি", "এখন", "তখন",
        "আবার", "আরও", "শুধু", "না", "নয়", "নেই", "ছিল", "ছিলেন", "থাকে", "থাকবে", "দেওয়া", "নেওয়া",
        "মতো", "হিসেবে", "দিকে", "সময়", "এমন", "নিয়ে", "করাই", "হলে", "হন", "রয়েছে", "রয়েছেন", "চলছে",
        "the", "and", "for", "with", "that", "this", "from", "into", "about", "after", "before",
        "over", "under", "been", "have", "has", "had", "were", "was", "are", "is", "will", "would",
        "could", "should", "they", "their", "them", "there", "here", "what", "when", "where", "which",
        "today", "yesterday", "said", "says", "news", "report", "update", "more", "some", "many"
    )

    private val bnSuffixRegex = Regex("(গুলোর|গুলি|গুলো|দেরকে|দের|গুলোয়|টিতে|টির|টিকে|য়|তে|কে|ের|র)$")

    private fun normalizeToken(token: String): String {
        val cleaned = token.lowercase().trim()
            .replace("য়", "য়")
            .replace("ী", "ি")
            .replace("ূ", "ু")
        return bnSuffixRegex.replace(cleaned, "")
    }

    /**
     * Public helper kept for direct sentence queries & tests.
     */
    fun matchVisualForSentence(text: String): List<Pair<AnimatedStickerKind, String>> {
        val picks = matchCatalogForBeat(
            text = text,
            recentIds = emptySet(),
            lastCategory = null
        )
        if (picks.isNotEmpty()) {
            return picks.map { entry ->
                if (entry.baseKind == AnimatedStickerKind.DYNAMIC_KEYWORD_CARD) {
                    entry.baseKind to extractFocusKeyword(text)
                } else {
                    entry.baseKind to entry.bnTitle
                }
            }
        }
        val focus = extractFocusKeyword(text)
        return listOf(AnimatedStickerKind.DYNAMIC_KEYWORD_CARD to focus.ifBlank { "BREAKING" })
    }

    fun matchStickersForText(text: String): List<AnimatedStickerKind> {
        return matchVisualForSentence(text).map { it.first }
    }

    private fun matchCatalogForBeat(
        text: String,
        recentIds: Collection<String>,
        lastCategory: StickerCategory?
    ): List<StickerCatalogEntry> {
        val rawLower = text.lowercase()
            .replace("য়", "য়")
            .replace("ী", "ি")
            .replace("ূ", "ু")

        val tokens = rawLower
            .split(Regex("""[\s,।.!?;:'"()\[\]{}\-–—/]+"""))
            .filter { it.isNotBlank() }
        val stemmedTokens = tokens.map { normalizeToken(it) }.filter { it.length >= 2 }

        val scored = StickerCatalogRegistry.allEntries
            .filter {
                it.baseKind != AnimatedStickerKind.DYNAMIC_KEYWORD_CARD &&
                    it.badgeStyle != StickerBadgeStyle.SCENE_BACKDROP_TILE
            }
            .mapNotNull { entry ->
                var rawHits = 0
                for (kw in entry.keywords) {
                    val lowerKw = kw.lowercase()
                        .replace("য়", "য়")
                        .replace("ী", "ি")
                        .replace("ূ", "ু")
                    val normKw = normalizeToken(lowerKw)

                    if (stemmedTokens.any { it == normKw || it == lowerKw }) {
                        rawHits += 6
                    } else if (
                        stemmedTokens.any { it.startsWith(normKw) && normKw.length >= 3 } ||
                        (lowerKw.length >= 5 && rawLower.contains(lowerKw))
                    ) {
                        rawHits += 3
                    }
                }
                if (rawHits <= 0) return@mapNotNull null

                var adjusted = rawHits
                if (entry.id in recentIds) {
                    adjusted -= 10
                }
                if (lastCategory != null && entry.category == lastCategory) {
                    adjusted -= 2
                }
                Triple(entry, rawHits, adjusted)
            }
            .sortedWith(compareByDescending<Triple<StickerCatalogEntry, Int, Int>> { it.third }.thenByDescending { it.second })

        if (scored.isEmpty()) return emptyList()

        val first = scored.first().first
        // Pick a second distinct visual from a different baseKind if available and strong
        val second = scored.drop(1)
            .firstOrNull { (cand, rawHits, _) ->
                rawHits >= 4 &&
                    cand.baseKind != first.baseKind &&
                    cand.id != first.id &&
                    cand.id !in recentIds
            }?.first

        return if (second != null) listOf(first, second) else listOf(first)
    }

    fun extractFocusKeyword(text: String): String {
        val words = text.trim()
            .split(Regex("""[\s,।.!?;:'"()\[\]{}\-–—/]+"""))
            .map { it.trim() }
            .filter { word ->
                val lower = word.lowercase()
                word.length >= 3 && lower !in stopWords && !lower.all { ch -> ch.isDigit() }
            }

        if (words.isEmpty()) return text.trim().take(18)

        val bestSingle = words.maxByOrNull { it.length } ?: words.first()
        val bestIdx = words.indexOf(bestSingle)
        val nextWord = words.getOrNull(bestIdx + 1)
        val combined = if (nextWord != null && (bestSingle.length + nextWord.length + 1) <= 20) {
            "$bestSingle $nextWord"
        } else {
            bestSingle
        }
        return combined.take(22)
    }

    fun buildCuesFromProject(project: NewsProject): List<SubtitleCue> {
        if (project.subtitles.cues.isNotEmpty()) {
            return project.subtitles.cues
        }

        val rawScript = project.scriptText.trim().ifBlank {
            "${project.headlineText}. ${project.subHeadlineText}"
        }
        val audioDur = project.audio.voiceoverDurationMs.takeIf { it > 1500L }
            ?: project.totalDurationMs.takeIf { it > 1500L }
            ?: 0L

        return parseScriptToTimedCues(rawScript, audioDur)
    }

    fun parseScriptToTimedCues(rawScript: String, totalAudioMs: Long = 0L): List<SubtitleCue> {
        val trimmed = rawScript.trim()
        if (trimmed.isEmpty()) return emptyList()

        if (trimmed.contains("-->")) {
            val srtCues = SrtParser.parse(trimmed)
            if (srtCues.isNotEmpty()) return srtCues
        }

        val lines = trimmed.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val explicitCues = mutableListOf<SubtitleCue>()
        var foundTimestamps = false

        for (i in lines.indices) {
            val line = lines[i]
            val rangeM = rangeRegex.find(line)
            if (rangeM != null) {
                foundTimestamps = true
                val startMs = (rangeM.groupValues[1].toLong() * 60L + rangeM.groupValues[2].toLong()) * 1000L
                val endMs = ((rangeM.groupValues[3].toLong() * 60L + rangeM.groupValues[4].toLong()) * 1000L)
                    .coerceAtLeast(startMs + 1200L)
                val body = rangeM.groupValues[5].trim()
                if (body.isNotEmpty()) {
                    explicitCues.add(
                        SubtitleCue(index = explicitCues.size + 1, startMs = startMs, endMs = endMs, text = body)
                    )
                }
                continue
            }

            val singleM = singleStampRegex.find(line)
            if (singleM != null) {
                foundTimestamps = true
                val startMs = (singleM.groupValues[1].toLong() * 60L + singleM.groupValues[2].toLong()) * 1000L
                val body = singleM.groupValues[3].trim()
                if (body.isNotEmpty()) {
                    explicitCues.add(
                        SubtitleCue(index = explicitCues.size + 1, startMs = startMs, endMs = startMs + 3200L, text = body)
                    )
                }
            }
        }

        if (foundTimestamps && explicitCues.isNotEmpty()) {
            val sorted = explicitCues.sortedBy { it.startMs }.toMutableList()
            for (i in 0 until sorted.lastIndex) {
                val cur = sorted[i]
                val nextStart = sorted[i + 1].startMs
                if (cur.endMs > nextStart || cur.endMs == cur.startMs + 3200L) {
                    sorted[i] = cur.copy(endMs = nextStart.coerceAtLeast(cur.startMs + 900L))
                }
            }
            if (totalAudioMs > sorted.last().startMs + 1000L) {
                val last = sorted.last()
                sorted[sorted.lastIndex] = last.copy(endMs = totalAudioMs)
            }
            return sorted
        }

        val sentences = trimmed.split(Regex("""[।.!?\n]+"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (sentences.isEmpty()) return emptyList()

        val targetTotal = if (totalAudioMs >= sentences.size * 1200L) {
            totalAudioMs
        } else {
            sentences.size * 3200L
        }
        val totalChars = sentences.sumOf { it.length.coerceAtLeast(6) }.toDouble()
        var cursorMs = 0L

        return sentences.mapIndexed { idx, sentence ->
            val weight = sentence.length.coerceAtLeast(6) / totalChars
            val dur = if (idx == sentences.lastIndex) {
                (targetTotal - cursorMs).coerceAtLeast(1200L)
            } else {
                (targetTotal * weight).toLong().coerceIn(1400L, 8000L)
            }
            val cue = SubtitleCue(
                index = idx + 1,
                startMs = cursorMs,
                endMs = cursorMs + dur,
                text = sentence
            )
            cursorMs += dur
            cue
        }
    }

    /**
     * Splits long cues (>4.2s) into crisp 2.5s-3.5s visual sub-beats so viewer attention stays locked!
     */
    private fun subdivideCueIntoVisualBeats(cue: SubtitleCue): List<VisualBeat> {
        val dur = (cue.endMs - cue.startMs).coerceAtLeast(1000L)
        val cleanText = cue.text.replace('\n', ' ').trim()
        val words = cleanText.split(Regex("""\s+""")).filter { it.isNotBlank() }

        if (dur <= 4200L || words.size < 6) {
            return listOf(VisualBeat(cue.startMs, cue.endMs, cleanText))
        }

        val beatCount = ((dur + 900L) / 3300L).toInt().coerceIn(2, 4).coerceAtMost(words.size / 2)
        val beats = mutableListOf<VisualBeat>()
        val perBeatDur = dur / beatCount

        for (b in 0 until beatCount) {
            val wStart = (words.size * b) / beatCount
            val wEnd = if (b == beatCount - 1) words.size else (words.size * (b + 1)) / beatCount
            val sliceText = words.subList(wStart, wEnd).joinToString(" ").ifBlank { cleanText }
            val bStart = cue.startMs + b * perBeatDur
            val bEnd = if (b == beatCount - 1) cue.endMs else cue.startMs + (b + 1) * perBeatDur
            beats.add(VisualBeat(bStart, bEnd, sliceText))
        }
        return beats
    }

    fun generateStoryboard(
        cues: List<SubtitleCue>,
        transitionCycle: List<NewsTransition>
    ): GeneratedStoryboardResult {
        if (cues.isEmpty()) {
            return GeneratedStoryboardResult(emptyList(), emptyList(), emptyList())
        }

        val beats = cues.flatMap { subdivideCueIntoVisualBeats(it) }
        val clips = mutableListOf<MediaClip>()
        val stickers = mutableListOf<AnimatedStickerItem>()

        val motionCycle = listOf(
            PhotoMotionPreset.ZOOM_IN,
            PhotoMotionPreset.DIAG_SWEEP,
            PhotoMotionPreset.POP_PUNCH,
            PhotoMotionPreset.ZOOM_OUT,
            PhotoMotionPreset.PAN_RIGHT
        )
        val bgRotationPool = listOf(
            "BG_BORDER_RADAR",
            "BG_HILLS_MIST",
            "BG_BREAKING_RED",
            "BG_SEARCHLIGHT",
            "BG_MEMORIAL_GOLD",
            "BG_MILITARY_GRID",
            "BG_PRESS_DESK",
            "BG_CYBER_BLUE",
            "BG_HIGHWAY_NIGHT",
            "BG_VILLAGE_DAWN"
        )

        val recentCatalogIds = ArrayDeque<String>()
        var lastCategory: StickerCategory? = null
        var lastBgTheme = ""
        var timelineCursorMs = 0L

        beats.forEachIndexed { idx, beat ->
            val rawDur = (beat.endMs - beat.startMs).coerceAtLeast(1200L)
            val gapBefore = (beat.startMs - timelineCursorMs).coerceAtLeast(0L)
            val clipDur = rawDur + gapBefore

            val matchedEntries = matchCatalogForBeat(
                text = beat.text,
                recentIds = recentCatalogIds,
                lastCategory = lastCategory
            )

            val primaryEntry: StickerCatalogEntry? = matchedEntries.firstOrNull()
            val chosenBg = if (primaryEntry != null && primaryEntry.sceneBgTheme.isNotBlank() && primaryEntry.sceneBgTheme != lastBgTheme) {
                primaryEntry.sceneBgTheme
            } else {
                val catFallback = defaultBgForCategory(primaryEntry?.category ?: StickerCategory.ALERT_SOCIAL)
                if (catFallback != lastBgTheme) catFallback else bgRotationPool.first { it != lastBgTheme }
            }
            lastBgTheme = chosenBg

            val sceneTitle = if (primaryEntry != null) {
                "${primaryEntry.bnTitle} Scene"
            } else {
                "${extractFocusKeyword(beat.text)} Scene"
            }

            clips.add(
                MediaClip(
                    id = UUID.randomUUID().toString(),
                    uri = "scene://$chosenBg",
                    type = ClipType.ANIMATED_SCENE,
                    title = sceneTitle,
                    durationMs = clipDur,
                    sourceDurationMs = clipDur,
                    trimStartMs = 0L,
                    trimEndMs = clipDur,
                    motionPreset = motionCycle[idx % motionCycle.size],
                    transitionOut = transitionCycle[idx % transitionCycle.size],
                    filter = NewsFilter.BROADCAST_CRISP,
                    sceneThemeId = chosenBg
                )
            )
            timelineCursorMs += clipDur

            if (matchedEntries.isNotEmpty()) {
                matchedEntries.forEachIndexed { sIdx, entry ->
                    val xPos = when {
                        matchedEntries.size == 1 -> when (idx % 3) {
                            0 -> 0.50f
                            1 -> 0.44f
                            else -> 0.56f
                        }
                        sIdx == 0 -> 0.34f
                        else -> 0.67f
                    }
                    val yPos = when {
                        matchedEntries.size == 1 -> if (idx % 2 == 0) 0.36f else 0.40f
                        sIdx == 0 -> 0.34f
                        else -> 0.43f
                    }
                    stickers.add(
                        AnimatedStickerItem(
                            kind = entry.baseKind,
                            catalogId = entry.id,
                            label = entry.bnTitle,
                            startMs = beat.startMs,
                            endMs = beat.endMs,
                            xNorm = xPos,
                            yNorm = yPos,
                            scale = if (matchedEntries.size == 1) 1.15f else 0.90f,
                            motion = entry.motion
                        )
                    )
                    recentCatalogIds.addLast(entry.id)
                    while (recentCatalogIds.size > 6) recentCatalogIds.removeFirst()
                }
                lastCategory = primaryEntry?.category
            } else {
                val focus = extractFocusKeyword(beat.text).ifBlank { "BREAKING" }
                stickers.add(
                    AnimatedStickerItem(
                        kind = AnimatedStickerKind.DYNAMIC_KEYWORD_CARD,
                        catalogId = "ui_dynamic_keyword",
                        label = focus,
                        startMs = beat.startMs,
                        endMs = beat.endMs,
                        xNorm = 0.50f,
                        yNorm = 0.38f,
                        scale = 1.18f,
                        motion = AnimatedStickerKind.DYNAMIC_KEYWORD_CARD.defaultMotion
                    )
                )
                lastCategory = StickerCategory.ALERT_SOCIAL
            }
        }

        return GeneratedStoryboardResult(
            sceneClips = clips,
            stickers = stickers,
            cues = cues
        )
    }

    private fun defaultBgForCategory(category: StickerCategory): String = when (category) {
        StickerCategory.MILITARY_BORDER -> "BG_MILITARY_GRID"
        StickerCategory.WAR_FIGHT -> "BG_BORDER_RADAR"
        StickerCategory.HEALTH_RESCUE -> "BG_SEARCHLIGHT"
        StickerCategory.FAMILY_LIFE -> "BG_MEMORIAL_GOLD"
        StickerCategory.SOCIAL_BRANDS, StickerCategory.BACKGROUNDS -> "BG_SOCIAL_NEON"
        StickerCategory.GOV_CARD -> "BG_PARLIAMENT_GOLD"
        StickerCategory.ENERGY_INDUSTRY -> "BG_POWER_GRID"
        StickerCategory.ISLAMIC_CULTURE -> "BG_ISLAMIC_NIGHT"
        StickerCategory.SPORTS_EDU -> "BG_PRESS_DESK"
        StickerCategory.AIR_SKY -> "BG_CYCLONE_EYE"
        StickerCategory.RIVER_BOAT -> "BG_RIVER_PADMA"
        StickerCategory.CITY_ROAD -> "BG_HIGHWAY_NIGHT"
        StickerCategory.HOUSE_NATURE, StickerCategory.ANIMALS -> "BG_HILLS_MIST"
        StickerCategory.PEOPLE_NEWS -> "BG_PRESS_DESK"
        StickerCategory.TECH_MONEY -> "BG_STOCK_MATRIX"
        StickerCategory.ALERT_SOCIAL, StickerCategory.ALL -> "BG_BREAKING_RED"
    }

    fun categoryAccentDescription(category: StickerCategory): String = when (category) {
        StickerCategory.SOCIAL_BRANDS -> "Social Media & Brand Backdrop"
        StickerCategory.BACKGROUNDS -> "Studio Motion Background"
        StickerCategory.MILITARY_BORDER -> "Border & Tactical Force Backdrop"
        StickerCategory.WAR_FIGHT -> "Conflict & Incident Backdrop"
        StickerCategory.HEALTH_RESCUE -> "Search, Medical & Rescue Backdrop"
        StickerCategory.FAMILY_LIFE -> "Family, Memorial & Tribute Backdrop"
        StickerCategory.GOV_CARD -> "Government & Official Card Backdrop"
        StickerCategory.ENERGY_INDUSTRY -> "Power, Gas & Industry Backdrop"
        StickerCategory.ISLAMIC_CULTURE -> "Islamic & Cultural Backdrop"
        StickerCategory.SPORTS_EDU -> "Sports & Education Backdrop"
        StickerCategory.AIR_SKY -> "Aviation & Sky Backdrop"
        StickerCategory.RIVER_BOAT -> "River & Maritime Backdrop"
        StickerCategory.CITY_ROAD -> "Urban Metro & Road Backdrop"
        StickerCategory.HOUSE_NATURE -> "Hills, Nature & Township Backdrop"
        StickerCategory.PEOPLE_NEWS -> "Studio & Press Desk Backdrop"
        StickerCategory.ANIMALS -> "Wildlife & Nature Backdrop"
        StickerCategory.TECH_MONEY -> "Market, Goods & Chart Backdrop"
        StickerCategory.ALERT_SOCIAL, StickerCategory.ALL -> "Breaking News Backdrop"
    }
}
