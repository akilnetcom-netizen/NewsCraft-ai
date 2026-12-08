package com.example.engine

import com.example.model.AnimatedStickerItem
import com.example.model.AnimatedStickerKind
import com.example.model.ClipType
import com.example.model.MediaClip
import com.example.model.MotionCardStyle
import com.example.model.NewsFilter
import com.example.model.NewsProject
import com.example.model.NewsTransition
import com.example.model.PhotoMotionPreset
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
    val text: String,
    val parentCueText: String
)

/**
 * 100% Offline Audio/SRT/Script -> Rapid Motion Graphics Photo-Card & Scene Engine.
 * - Slices any cue >3.05s into crisp ~1.75s audio-synced visual beats so no visual lingers too long.
 * - Enforces strict anti-repetition across sticker IDs (24-beat window), sticker kinds (10-beat window + usage decay),
 *   contextual scene backdrops (10-beat window), camera motions, transitions, and Motion Graphics Photo Card styles.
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
        "মতো", "হিসেবে", "দিকে", "সময়", "এমন", "করাই", "হলে", "হন", "রয়েছে", "রয়েছেন", "চলছে",
        "the", "and", "for", "with", "that", "this", "from", "into", "about", "after", "before",
        "over", "under", "been", "have", "has", "had", "were", "was", "are", "is", "will", "would",
        "could", "should", "they", "their", "them", "there", "here", "what", "when", "where", "which",
        "today", "yesterday", "said", "says", "news", "report", "update", "more", "some", "many"
    )

    private fun normalizeToken(token: String): String = StickerCatalogRegistry.normalizeForIndex(token)

    private val negationTokens = setOf(
        "না", "নয়", "নয়", "নেই", "যায়নি", "যায়নি", "হয়নি", "হয়নি", "মেলেনি",
        "বন্ধ", "নাকচ", "বাতিল", "অজ্ঞাত", "নিখোঁজ",
        "not", "no", "never", "deny", "denied", "cannot", "can't", "failed", "unknown"
    )
    private val negationPhrases = listOf(
        "জানা যায়নি", "জানা যায়নি", "পাওয়া যায়নি", "পাওয়া যায়নি",
        "খুঁজে পাওয়া যায়নি", "গ্রেপ্তার হয়নি", "শনাক্ত হয়নি", "পরিচয় মেলেনি"
    )

    fun detectNegation(text: String): Boolean {
        val lower = text.lowercase()
        if (negationPhrases.any { lower.contains(it) }) return true
        val tokens = lower.split(Regex("""[\s,।.!?;:'"()\[\]{}\-–—/]+"""))
        return tokens.any { it in negationTokens }
    }

    fun extractCalloutBadge(text: String, fallback: String): String {
        val words = text.trim()
            .split(Regex("""[\s,।.!?;:'"()\[\]{}\-–—/]+"""))
            .map { it.trim() }
            .filter { w ->
                val l = w.lowercase()
                w.length >= 2 && l !in stopWords && !l.all { it.isDigit() }
            }
        if (words.isEmpty()) return fallback.take(22)
        val picked = words.take(3).joinToString(" ")
        return if (picked.length > 24) words.take(2).joinToString(" ").take(24) else picked
    }

    /**
     * Public helper kept for direct sentence queries & tests.
     */
    fun matchVisualForSentence(text: String): List<Pair<AnimatedStickerKind, String>> {
        val picks = matchCatalogForBeat(
            text = text,
            recentIds = emptySet(),
            recentKinds = emptySet(),
            lastPrimaryKind = null,
            kindUsageCounts = emptyMap(),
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
        recentKinds: Collection<AnimatedStickerKind>,
        lastPrimaryKind: AnimatedStickerKind?,
        kindUsageCounts: Map<AnimatedStickerKind, Int>,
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
        if (stemmedTokens.isEmpty()) return emptyList()

        val index = StickerCatalogRegistry.keywordIndex
        val hitScores = HashMap<StickerCatalogEntry, Int>(64)

        for (rawTok in tokens) {
            val normTok = normalizeToken(rawTok)
            if (normTok.length < 2) continue

            val matchedSet = HashSet<StickerCatalogEntry>()
            index[rawTok]?.let { matchedSet.addAll(it) }
            if (normTok != rawTok) {
                index[normTok]?.let { matchedSet.addAll(it) }
            }
            for (entry in matchedSet) {
                val isPrimary = entry.keywords.any { kw ->
                    val lk = kw.lowercase().replace("য়", "য়").replace("ী", "ি").replace("ূ", "ু")
                    lk == rawTok || normalizeToken(lk) == normTok
                }
                hitScores[entry] = (hitScores[entry] ?: 0) + if (isPrimary) 6 else 2
            }
        }

        // Fast compound-word substring check only when direct index hits are sparse
        if (hitScores.size < 6) {
            for (entry in StickerCatalogRegistry.compoundFallbackEntries) {
                var subScore = 0
                for (kw in entry.keywords) {
                    val lowerKw = kw.lowercase()
                        .replace("য়", "য়")
                        .replace("ী", "ি")
                        .replace("ূ", "ু")
                    if (lowerKw.length >= 5 && rawLower.contains(lowerKw)) {
                        subScore += 3
                    } else {
                        val normKw = normalizeToken(lowerKw)
                        if (normKw.length >= 4 && stemmedTokens.any { it.startsWith(normKw) }) {
                            subScore += 2
                        }
                    }
                }
                if (subScore > 0) {
                    hitScores[entry] = (hitScores[entry] ?: 0) + subScore
                }
            }
        }

        if (hitScores.isEmpty()) return emptyList()

        val hasNonRepeatingKind = lastPrimaryKind != null && hitScores.entries.any { (e, hits) ->
            hits >= 2 && e.baseKind != lastPrimaryKind && e.id !in recentIds
        }

        val scored = hitScores.entries
            .map { (entry, rawHits) ->
                var adjusted = rawHits
                if (!entry.id.contains("_x_")) adjusted += 2
                if (entry.id in recentIds) adjusted -= 60
                if (entry.baseKind == lastPrimaryKind) {
                    adjusted -= if (hasNonRepeatingKind) 120 else 35
                }
                if (entry.baseKind in recentKinds) adjusted -= 26
                adjusted -= (kindUsageCounts[entry.baseKind] ?: 0) * 9
                if (lastCategory != null && entry.category == lastCategory) adjusted -= 4
                Triple(entry, rawHits, adjusted)
            }
            .sortedWith(
                compareByDescending<Triple<StickerCatalogEntry, Int, Int>> { it.third }
                    .thenByDescending { it.second }
                    .thenBy { it.first.id }
            )

        val first = scored.first().first
        // Pick a second distinct visual from a different baseKind only occasionally when fresh
        val second = scored.drop(1)
            .firstOrNull { (cand, rawHits, _) ->
                rawHits >= 4 &&
                    cand.baseKind != first.baseKind &&
                    cand.baseKind != lastPrimaryKind &&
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
                        SubtitleCue(index = explicitCues.size + 1, startMs = startMs, endMs = startMs + 2800L, text = body)
                    )
                }
            }
        }

        if (foundTimestamps && explicitCues.isNotEmpty()) {
            val sorted = explicitCues.sortedBy { it.startMs }.toMutableList()
            for (i in 0 until sorted.lastIndex) {
                val cur = sorted[i]
                val nextStart = sorted[i + 1].startMs
                if (cur.endMs > nextStart || cur.endMs == cur.startMs + 2800L) {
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
            sentences.size * 3000L
        }
        val totalChars = sentences.sumOf { it.length.coerceAtLeast(6) }.toDouble()
        var cursorMs = 0L

        return sentences.mapIndexed { idx, sentence ->
            val weight = sentence.length.coerceAtLeast(6) / totalChars
            val dur = if (idx == sentences.lastIndex) {
                (targetTotal - cursorMs).coerceAtLeast(1200L)
            } else {
                (targetTotal * weight).toLong().coerceAtLeast(1300L)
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
     * Slices any cue >3.05s into crisp ~1.75s visual sub-beats so motion-graphic cards and
     * animated backgrounds switch dynamically with narration and never feel static or repetitive!
     */
    private fun subdivideCueIntoVisualBeats(cue: SubtitleCue): List<VisualBeat> {
        val dur = (cue.endMs - cue.startMs).coerceAtLeast(1000L)
        val cleanText = cue.text.replace('\n', ' ').trim()
        val words = cleanText.split(Regex("""\s+""")).filter { it.isNotBlank() }

        if (dur <= 3050L || words.size < 2) {
            return listOf(VisualBeat(cue.startMs, cue.endMs, cleanText, cleanText))
        }

        val targetBeatMs = 1750L
        val beatCount = ((dur + 550L) / targetBeatMs).toInt().coerceIn(2, 12).coerceAtMost(words.size)
        val beats = mutableListOf<VisualBeat>()
        val perBeatDur = dur / beatCount

        for (b in 0 until beatCount) {
            val wStart = (words.size * b) / beatCount
            val wEnd = if (b == beatCount - 1) words.size else (words.size * (b + 1)) / beatCount
            val sliceText = words.subList(wStart, wEnd).joinToString(" ").ifBlank { cleanText }
            val bStart = cue.startMs + b * perBeatDur
            val bEnd = if (b == beatCount - 1) cue.endMs else cue.startMs + (b + 1) * perBeatDur
            beats.add(VisualBeat(bStart, bEnd, sliceText, cleanText))
        }
        return beats
    }

    fun generateStoryboard(
        cues: List<SubtitleCue>,
        transitionCycle: List<NewsTransition>,
        documentaryMode: Boolean = false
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
            PhotoMotionPreset.PAN_RIGHT,
            PhotoMotionPreset.PAN_LEFT,
            PhotoMotionPreset.TILT_DRIFT
        )
        val effectiveTransitions = if (transitionCycle.isNotEmpty()) {
            transitionCycle
        } else {
            listOf(NewsTransition.FLASH_WHITE, NewsTransition.SLIDE_LEFT, NewsTransition.ZOOM_CUT, NewsTransition.WIPE_BAR)
        }
        val cardStyleCycle = listOf(
            MotionCardStyle.GLASS_PHOTO_CARD,
            MotionCardStyle.EDITORIAL_FRAME,
            MotionCardStyle.SPLIT_SPOTLIGHT_CARD,
            MotionCardStyle.TACTICAL_HUD_CARD
        )

        val documentaryBgPool = listOf(
            "BG_MAP_TACTICAL",
            "BG_MOUNTAIN_NIGHT",
            "BG_HIGHWAY_CONVOY",
            "BG_JUSTICE_SCALE",
            "BG_PATRIOT_SUMMIT",
            "BG_AMBUSH_FOREST",
            "BG_MILITARY_GRID",
            "BG_HILLS_MIST",
            "BG_BORDER_RADAR",
            "BG_MEMORIAL_GOLD",
            "BG_STUDIO_DESK",
            "BG_TIME_VORTEX",
            "BG_CRIME_SIREN",
            "BG_BUSINESS_TOWER",
            "BG_TECH_CIRCUIT"
        )
        val standardBgPool = listOf(
            "BG_BREAKING_RED",
            "BG_BUSINESS_TOWER",
            "BG_TECH_CIRCUIT",
            "BG_WATER_OCEAN",
            "BG_SKY_DAYLIGHT",
            "BG_CRIME_SIREN",
            "BG_PEOPLE_COMMUNITY",
            "BG_BORDER_RADAR",
            "BG_HILLS_MIST",
            "BG_AI_MATRIX",
            "BG_SEARCHLIGHT",
            "BG_MEMORIAL_GOLD",
            "BG_MILITARY_GRID",
            "BG_PRESS_DESK",
            "BG_FLOOD_STORM",
            "BG_SKY_AURORA",
            "BG_BRAWL_IMPACT",
            "BG_MEDICAL_CLEAN",
            "BG_STOCK_MATRIX",
            "BG_HIGHWAY_NIGHT",
            "BG_VILLAGE_DAWN",
            "BG_SPORTS_ARENA",
            "BG_GLITCH_VHS",
            "BG_TIME_VORTEX",
            "BG_SPOOKY_HAUNTED",
            "BG_CELEBRATION_PARTY",
            "BG_ARMY_NAVY",
            "BG_COMIC_BURST",
            "BG_STUDIO_DESK",
            "BG_ML_NEURAL",
            "BG_MAP_TACTICAL",
            "BG_MOUNTAIN_NIGHT",
            "BG_HIGHWAY_CONVOY",
            "BG_JUSTICE_SCALE",
            "BG_PATRIOT_SUMMIT",
            "BG_AMBUSH_FOREST"
        )
        val bgRotationPool = if (documentaryMode) documentaryBgPool else standardBgPool

        val recentCatalogIds = ArrayDeque<String>()
        val recentKinds = ArrayDeque<AnimatedStickerKind>()
        val recentBgs = ArrayDeque<String>()
        val kindUsageCounts = HashMap<AnimatedStickerKind, Int>()
        val bgUsageCounts = HashMap<String, Int>()
        var lastPrimaryKind: AnimatedStickerKind? = null
        var lastCategory: StickerCategory? = null
        var lastTransition: NewsTransition? = null
        var lastCardStyle: MotionCardStyle? = null
        var timelineCursorMs = 0L

        beats.forEachIndexed { idx, beat ->
            val rawDur = (beat.endMs - beat.startMs).coerceAtLeast(1100L)
            val gapBefore = (beat.startMs - timelineCursorMs).coerceAtLeast(0L)
            val clipDur = rawDur + gapBefore

            var matchedEntries = matchCatalogForBeat(
                text = beat.text,
                recentIds = recentCatalogIds,
                recentKinds = recentKinds,
                lastPrimaryKind = lastPrimaryKind,
                kindUsageCounts = kindUsageCounts,
                lastCategory = lastCategory
            )
            // If sliced sub-beat had no direct keywords (e.g., verb tail), inspect parent cue with strict anti-repeat
            if (matchedEntries.isEmpty() && beat.parentCueText != beat.text) {
                matchedEntries = matchCatalogForBeat(
                    text = beat.parentCueText,
                    recentIds = recentCatalogIds,
                    recentKinds = recentKinds,
                    lastPrimaryKind = lastPrimaryKind,
                    kindUsageCounts = kindUsageCounts,
                    lastCategory = lastCategory
                )
            }

            val primaryEntry: StickerCatalogEntry? = matchedEntries.firstOrNull()
            val primaryCat = primaryEntry?.category ?: StickerCategory.ALERT_SOCIAL
            val candidateBgs = contextualBgsForCategory(primaryCat, primaryEntry?.sceneBgTheme)
            val lastBg = recentBgs.lastOrNull()
            val chosenBg = candidateBgs.firstOrNull { it != lastBg && it !in recentBgs }
                ?: bgRotationPool.filter { it != lastBg && it !in recentBgs }.minByOrNull { bgUsageCounts[it] ?: 0 }
                ?: candidateBgs.firstOrNull { it != lastBg }
                ?: bgRotationPool.filter { it != lastBg }.minByOrNull { bgUsageCounts[it] ?: 0 }
                ?: bgRotationPool.first { it != lastBg }

            recentBgs.addLast(chosenBg)
            while (recentBgs.size > 10) recentBgs.removeFirst()
            bgUsageCounts[chosenBg] = (bgUsageCounts[chosenBg] ?: 0) + 1

            val sceneTitle = if (primaryEntry != null) {
                "${primaryEntry.bnTitle} Scene"
            } else {
                "${extractFocusKeyword(beat.text)} Scene"
            }

            val transitionOut = effectiveTransitions
                .firstOrNull { it != lastTransition && effectiveTransitions.indexOf(it) >= (idx % effectiveTransitions.size) }
                ?: effectiveTransitions.firstOrNull { it != lastTransition }
                ?: effectiveTransitions[idx % effectiveTransitions.size]
            lastTransition = transitionOut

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
                    transitionOut = transitionOut,
                    filter = NewsFilter.BROADCAST_CRISP,
                    sceneThemeId = chosenBg
                )
            )
            timelineCursorMs += clipDur

            val beatNegated = detectNegation(beat.text)
            val cardStyle = pickMotionCardStyle(
                category = primaryCat,
                idx = idx,
                lastStyle = lastCardStyle,
                cycle = cardStyleCycle
            )
            lastCardStyle = cardStyle

            val subtextTag = categoryCardSubtext(primaryCat)

            if (matchedEntries.isNotEmpty()) {
                // Single focal Motion Graphics Photo Card when single entry, or pair card + floating accent
                matchedEntries.forEachIndexed { sIdx, entry ->
                    val isCardSlot = sIdx == 0
                    val xPos = when {
                        matchedEntries.size == 1 -> when (idx % 3) {
                            0 -> 0.50f
                            1 -> 0.46f
                            else -> 0.54f
                        }
                        sIdx == 0 -> 0.42f
                        else -> 0.72f
                    }
                    val yPos = when {
                        matchedEntries.size == 1 -> if (idx % 2 == 0) 0.38f else 0.42f
                        sIdx == 0 -> 0.39f
                        else -> 0.30f
                    }
                    val badge = if (isCardSlot) {
                        extractCalloutBadge(beat.text, entry.bnTitle)
                    } else {
                        ""
                    }
                    stickers.add(
                        AnimatedStickerItem(
                            kind = entry.baseKind,
                            catalogId = entry.id,
                            label = entry.bnTitle,
                            calloutBadge = badge,
                            cardSubtext = if (isCardSlot) subtextTag else "",
                            motionCardStyle = if (isCardSlot) cardStyle else MotionCardStyle.NONE,
                            isNegated = beatNegated && isCardSlot,
                            startMs = beat.startMs,
                            endMs = beat.endMs,
                            xNorm = xPos,
                            yNorm = yPos,
                            scale = if (isCardSlot) (if (documentaryMode) 1.04f else 1.08f) else 0.74f,
                            motion = entry.motion
                        )
                    )
                    recentCatalogIds.addLast(entry.id)
                    while (recentCatalogIds.size > 24) recentCatalogIds.removeFirst()
                    recentKinds.addLast(entry.baseKind)
                    while (recentKinds.size > 10) recentKinds.removeFirst()
                    kindUsageCounts[entry.baseKind] = (kindUsageCounts[entry.baseKind] ?: 0) + 1
                    if (isCardSlot) {
                        lastPrimaryKind = entry.baseKind
                    }
                }
                lastCategory = primaryEntry?.category
            } else {
                val focus = extractFocusKeyword(beat.text).ifBlank { "BREAKING" }
                val badge = extractCalloutBadge(beat.text, focus)
                stickers.add(
                    AnimatedStickerItem(
                        kind = AnimatedStickerKind.DYNAMIC_KEYWORD_CARD,
                        catalogId = "ui_dynamic_keyword",
                        label = focus,
                        calloutBadge = badge,
                        cardSubtext = subtextTag,
                        motionCardStyle = cardStyle,
                        isNegated = beatNegated,
                        startMs = beat.startMs,
                        endMs = beat.endMs,
                        xNorm = 0.50f,
                        yNorm = 0.40f,
                        scale = 1.08f,
                        motion = AnimatedStickerKind.DYNAMIC_KEYWORD_CARD.defaultMotion
                    )
                )
                lastPrimaryKind = AnimatedStickerKind.DYNAMIC_KEYWORD_CARD
                lastCategory = StickerCategory.ALERT_SOCIAL
            }
        }

        return GeneratedStoryboardResult(
            sceneClips = clips,
            stickers = stickers,
            cues = cues
        )
    }

    private fun pickMotionCardStyle(
        category: StickerCategory,
        idx: Int,
        lastStyle: MotionCardStyle?,
        cycle: List<MotionCardStyle>
    ): MotionCardStyle {
        val preferred = when (category) {
            StickerCategory.MILITARY_BORDER, StickerCategory.FORCES_DEFENSE, StickerCategory.WAR_FIGHT ->
                MotionCardStyle.TACTICAL_HUD_CARD
            StickerCategory.CRIME_CONFLICT, StickerCategory.ALERT_SOCIAL, StickerCategory.GOV_CARD ->
                MotionCardStyle.EDITORIAL_FRAME
            StickerCategory.TECH_MONEY, StickerCategory.BUSINESS_CORP, StickerCategory.ENERGY_INDUSTRY ->
                MotionCardStyle.GLASS_PHOTO_CARD
            else -> cycle[idx % cycle.size]
        }
        return if (preferred != lastStyle) {
            preferred
        } else {
            cycle.firstOrNull { it != lastStyle && cycle.indexOf(it) >= (idx % cycle.size) }
                ?: cycle.first { it != lastStyle }
        }
    }

    private fun categoryCardSubtext(category: StickerCategory): String = when (category) {
        StickerCategory.MILITARY_BORDER, StickerCategory.FORCES_DEFENSE -> "DEFENSE & BORDER"
        StickerCategory.WAR_FIGHT -> "CONFLICT REPORT"
        StickerCategory.CRIME_CONFLICT -> "CRIME & SECURITY"
        StickerCategory.HEALTH_RESCUE -> "MEDICAL & RESCUE"
        StickerCategory.FAMILY_LIFE -> "HUMAN STORY"
        StickerCategory.GOV_CARD -> "GOVERNMENT & LAW"
        StickerCategory.ENERGY_INDUSTRY -> "POWER & INDUSTRY"
        StickerCategory.BUSINESS_CORP -> "ECONOMY & TRADE"
        StickerCategory.TECH_MONEY -> "TECH & DATA"
        StickerCategory.ISLAMIC_CULTURE -> "CULTURE & FAITH"
        StickerCategory.RIVER_BOAT, StickerCategory.WATER_SKY -> "RIVER & WEATHER"
        StickerCategory.AIR_SKY -> "AVIATION & SKY"
        StickerCategory.CITY_ROAD -> "URBAN & TRANSIT"
        StickerCategory.HOUSE_NATURE, StickerCategory.ANIMALS -> "NATURE & REGION"
        StickerCategory.TIME_EVENT -> "TIMELINE & HISTORY"
        else -> "NEWS VISUAL CARD"
    }

    private fun contextualBgsForCategory(category: StickerCategory, preferredTheme: String?): List<String> {
        val list = mutableListOf<String>()
        if (!preferredTheme.isNullOrBlank()) list.add(preferredTheme)
        when (category) {
            StickerCategory.MILITARY_BORDER, StickerCategory.FORCES_DEFENSE ->
                list.addAll(listOf("BG_MILITARY_GRID", "BG_ARMY_NAVY", "BG_MAP_TACTICAL", "BG_PATRIOT_SUMMIT"))
            StickerCategory.WAR_FIGHT ->
                list.addAll(listOf("BG_AMBUSH_FOREST", "BG_BORDER_RADAR", "BG_CRIME_SIREN", "BG_BRAWL_IMPACT"))
            StickerCategory.CRIME_CONFLICT ->
                list.addAll(listOf("BG_CRIME_SIREN", "BG_BRAWL_IMPACT", "BG_JUSTICE_SCALE", "BG_BREAKING_RED"))
            StickerCategory.HEALTH_RESCUE ->
                list.addAll(listOf("BG_MEDICAL_CLEAN", "BG_SEARCHLIGHT", "BG_HOSPITAL_PULSE"))
            StickerCategory.FAMILY_LIFE ->
                list.addAll(listOf("BG_MEMORIAL_GOLD", "BG_PEOPLE_COMMUNITY", "BG_VILLAGE_DAWN"))
            StickerCategory.SOCIAL_BRANDS, StickerCategory.BACKGROUNDS ->
                list.addAll(listOf("BG_SOCIAL_NEON", "BG_STUDIO_DESK", "BG_PRESS_DESK"))
            StickerCategory.GOV_CARD ->
                list.addAll(listOf("BG_PARLIAMENT_GOLD", "BG_JUSTICE_SCALE", "BG_COURT_SLATE", "BG_STUDIO_DESK"))
            StickerCategory.ENERGY_INDUSTRY ->
                list.addAll(listOf("BG_POWER_GRID", "BG_CONSTRUCTION", "BG_HIGHWAY_CONVOY"))
            StickerCategory.BUSINESS_CORP ->
                list.addAll(listOf("BG_BUSINESS_TOWER", "BG_STOCK_MATRIX", "BG_TECH_CIRCUIT"))
            StickerCategory.WATER_SKY ->
                list.addAll(listOf("BG_WATER_OCEAN", "BG_FLOOD_STORM", "BG_SKY_AURORA"))
            StickerCategory.ISLAMIC_CULTURE ->
                list.addAll(listOf("BG_ISLAMIC_NIGHT", "BG_MEMORIAL_GOLD", "BG_VILLAGE_DAWN"))
            StickerCategory.SPORTS_EDU ->
                list.addAll(listOf("BG_SPORTS_ARENA", "BG_SKY_DAYLIGHT", "BG_PEOPLE_COMMUNITY"))
            StickerCategory.AIR_SKY ->
                list.addAll(listOf("BG_SKY_DAYLIGHT", "BG_SKY_AURORA", "BG_MOUNTAIN_NIGHT"))
            StickerCategory.RIVER_BOAT ->
                list.addAll(listOf("BG_RIVER_PADMA", "BG_WATER_OCEAN", "BG_FLOOD_STORM"))
            StickerCategory.CITY_ROAD ->
                list.addAll(listOf("BG_HIGHWAY_NIGHT", "BG_HIGHWAY_CONVOY", "BG_CITY_SUNSET", "BG_CONSTRUCTION"))
            StickerCategory.HOUSE_NATURE, StickerCategory.ANIMALS ->
                list.addAll(listOf("BG_HILLS_MIST", "BG_MOUNTAIN_NIGHT", "BG_VILLAGE_DAWN"))
            StickerCategory.PEOPLE_NEWS ->
                list.addAll(listOf("BG_PEOPLE_COMMUNITY", "BG_PRESS_DESK", "BG_STUDIO_DESK"))
            StickerCategory.TECH_MONEY ->
                list.addAll(listOf("BG_TECH_CIRCUIT", "BG_AI_MATRIX", "BG_STOCK_MATRIX", "BG_ML_NEURAL"))
            StickerCategory.DOODLE_VFX ->
                list.addAll(listOf("BG_COMIC_BURST", "BG_GLITCH_VHS", "BG_SOCIAL_NEON"))
            StickerCategory.CARTOON_SPOOKY ->
                list.addAll(listOf("BG_SPOOKY_HAUNTED", "BG_COMIC_BURST", "BG_CELEBRATION_PARTY"))
            StickerCategory.TIME_EVENT ->
                list.addAll(listOf("BG_TIME_VORTEX", "BG_MAP_TACTICAL", "BG_MEMORIAL_GOLD"))
            StickerCategory.ALERT_SOCIAL, StickerCategory.ALL ->
                list.addAll(listOf("BG_BREAKING_RED", "BG_PRESS_DESK", "BG_STUDIO_DESK", "BG_SEARCHLIGHT"))
        }
        return list.distinct()
    }

    private fun defaultBgForCategory(category: StickerCategory): String =
        contextualBgsForCategory(category, null).first()

    fun categoryAccentDescription(category: StickerCategory): String = when (category) {
        StickerCategory.SOCIAL_BRANDS -> "Social Media & Brand Backdrop"
        StickerCategory.BACKGROUNDS -> "Studio Motion Background"
        StickerCategory.MILITARY_BORDER -> "Border & Tactical Force Backdrop"
        StickerCategory.WAR_FIGHT -> "Conflict & Incident Backdrop"
        StickerCategory.CRIME_CONFLICT -> "Crime, Knife & Brawl Backdrop"
        StickerCategory.HEALTH_RESCUE -> "Search, Medical & Rescue Backdrop"
        StickerCategory.FAMILY_LIFE -> "Family, Memorial & Tribute Backdrop"
        StickerCategory.GOV_CARD -> "Government & Official Card Backdrop"
        StickerCategory.ENERGY_INDUSTRY -> "Power, Gas & Industry Backdrop"
        StickerCategory.BUSINESS_CORP -> "Business, Corporate & Trade Backdrop"
        StickerCategory.WATER_SKY -> "Water, Flood, Sky & Cosmos Backdrop"
        StickerCategory.ISLAMIC_CULTURE -> "Islamic & Cultural Backdrop"
        StickerCategory.SPORTS_EDU -> "Sports & Education Backdrop"
        StickerCategory.AIR_SKY -> "Aviation & Sky Backdrop"
        StickerCategory.RIVER_BOAT -> "River & Maritime Backdrop"
        StickerCategory.CITY_ROAD -> "Urban Metro & Road Backdrop"
        StickerCategory.HOUSE_NATURE -> "Hills, Nature & Township Backdrop"
        StickerCategory.PEOPLE_NEWS -> "People, Citizens & Press Backdrop"
        StickerCategory.ANIMALS -> "Wildlife & Nature Backdrop"
        StickerCategory.TECH_MONEY -> "Tech, AI, Market & Chart Backdrop"
        StickerCategory.FORCES_DEFENSE -> "Army, Navy & Drone Strike Backdrop"
        StickerCategory.DOODLE_VFX -> "Arrows, Doodle, Glitch & Light VFX Backdrop"
        StickerCategory.CARTOON_SPOOKY -> "Comic, Cartoon & Spooky Ghost Backdrop"
        StickerCategory.TIME_EVENT -> "Countdown, Calendar & Time Vortex Backdrop"
        StickerCategory.ALERT_SOCIAL, StickerCategory.ALL -> "Breaking News Backdrop"
    }
}
