package com.example.engine

import com.example.model.AnimatedStickerItem
import com.example.model.AnimatedStickerKind
import com.example.model.ClipType
import com.example.model.MediaClip
import com.example.model.NewsFilter
import com.example.model.NewsProject
import com.example.model.NewsTransition
import com.example.model.PhotoMotionPreset
import com.example.model.StickerCategory
import com.example.model.SubtitleCue
import java.util.UUID

data class GeneratedStoryboardResult(
    val sceneClips: List<MediaClip>,
    val stickers: List<AnimatedStickerItem>,
    val cues: List<SubtitleCue>
)

/**
 * 100% Offline Audio/SRT/Script -> Animated Visual Storyboard Engine.
 * Matches Bengali & English keywords A-Z to animated vector sticker elements and animated scene backdrops.
 */
object OfflineStoryboardEngine {

    private val rangeRegex = Regex("""^\s*\[?(\d{1,2}):(\d{2})\]?\s*[-–—>]+\s*\[?(\d{1,2}):(\d{2})\]?\s*[:\-]?\s*(.+)$""")
    private val singleStampRegex = Regex("""^\s*\[?(\d{1,2}):(\d{2})\]?\s*[:\-]?\s*(.+)$""")

    private val stopWords = setOf(
        // Bengali common function/stop words
        "এবং", "কিন্তু", "তবে", "আর", "ও", "বা", "যে", "যা", "যদি", "তাহলে", "কারণ", "জন্য", "জন্যে",
        "থেকে", "হতে", "দিয়ে", "নিয়ে", "সাথে", "সঙ্গে", "করে", "করা", "হয়েছে", "হবে", "হয়", "হচ্ছে",
        "করছে", "করেন", "বলেন", "বলেছেন", "জানান", "জানিয়েছেন", "জানা", "গেছে", "যায়", "পারে",
        "এই", "সেই", "ওই", "এক", "একটি", "কোনো", "কোন", "সব", "সকল", "অনেক", "কিছু", "বেশি", "কম",
        "আজ", "গত", "আগামী", "নতুন", "বড়", "ছোট", "ভালো", "খারাপ", "মধ্যে", "উপর", "নিচে", "পাশে",
        "তার", "তাদের", "আমরা", "আমাদের", "আপনার", "তারা", "তিনি", "এখন", "তখন", "আবার", "আরও", "শুধু",
        "না", "নয়", "নেই", "ছিল", "ছিলেন", "থাকে", "থাকবে", "দেওয়া", "নেওয়া", "মতো", "হিসেবে", "দিকে",
        // English common stop words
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
     * Matches 1-2 animated stickers for any Bengali/English news sentence.
     * If no built-in icon matches a random keyword, falls back cleanly to DYNAMIC_KEYWORD_CARD
     * carrying the extracted focus keyword from the sentence!
     */
    fun matchVisualForSentence(text: String): List<Pair<AnimatedStickerKind, String>> {
        val rawLower = text.lowercase()
            .replace("য়", "য়")
            .replace("ী", "ি")
            .replace("ূ", "ু")

        val tokens = rawLower
            .split(Regex("""[\s,।.!?;:'"()\[\]{}\-–—/]+"""))
            .filter { it.isNotBlank() }
        val stemmedTokens = tokens.map { normalizeToken(it) }.filter { it.length >= 2 }

        val scored = AnimatedStickerKind.entries
            .filter { it != AnimatedStickerKind.DYNAMIC_KEYWORD_CARD }
            .mapNotNull { kind ->
                var score = 0
                for (kw in kind.keywords) {
                    val normKw = normalizeToken(kw)
                    val lowerKw = kw.lowercase()
                        .replace("য়", "য়")
                        .replace("ী", "ি")
                        .replace("ূ", "ু")

                    if (stemmedTokens.any { it == normKw || it == lowerKw }) {
                        score += 4
                    } else if (
                        stemmedTokens.any { it.startsWith(normKw) && normKw.length >= 3 } ||
                        (lowerKw.length >= 5 && rawLower.contains(lowerKw))
                    ) {
                        score += 2
                    }
                }
                if (score > 0) kind to score else null
            }
            .sortedByDescending { it.second }

        if (scored.isNotEmpty()) {
            return scored.take(2).map { (kind, _) -> kind to kind.bnTitle }
        }

        // Arbitrary/random keyword fallback: extract meaningful topic word -> Dynamic Kinetic Card
        val focusKeyword = extractFocusKeyword(text)
        if (focusKeyword.isNotBlank()) {
            return listOf(AnimatedStickerKind.DYNAMIC_KEYWORD_CARD to focusKeyword)
        }

        return if (rawLower.contains("!")) {
            listOf(AnimatedStickerKind.BREAKING_SIREN to AnimatedStickerKind.BREAKING_SIREN.bnTitle)
        } else {
            listOf(AnimatedStickerKind.MICROPHONE to AnimatedStickerKind.MICROPHONE.bnTitle)
        }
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

        // Pick top 1-2 meaningful content words (prefer longer specific nouns)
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

    fun matchStickersForText(text: String): List<AnimatedStickerKind> {
        return matchVisualForSentence(text).map { it.first }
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

        // If user pasted SRT directly into script box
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
            // Adjust single-timestamp endMs to next cue's startMs cleanly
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

        // Plain script: split by Bengali Dari (।), period, ?, !, or newline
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

    fun generateStoryboard(
        cues: List<SubtitleCue>,
        transitionCycle: List<NewsTransition>
    ): GeneratedStoryboardResult {
        if (cues.isEmpty()) {
            return GeneratedStoryboardResult(emptyList(), emptyList(), emptyList())
        }

        val clips = mutableListOf<MediaClip>()
        val stickers = mutableListOf<AnimatedStickerItem>()
        val motionCycle = listOf(
            PhotoMotionPreset.ZOOM_IN,
            PhotoMotionPreset.DIAG_SWEEP,
            PhotoMotionPreset.POP_PUNCH,
            PhotoMotionPreset.ZOOM_OUT
        )

        var timelineCursorMs = 0L
        cues.forEachIndexed { idx, cue ->
            // Ensure continuous scene clips without gaps
            val rawDur = (cue.endMs - cue.startMs).coerceAtLeast(1200L)
            val gapBefore = (cue.startMs - timelineCursorMs).coerceAtLeast(0L)
            val clipDur = rawDur + gapBefore

            val matched = matchVisualForSentence(cue.text)
            val (primaryKind, primaryLabel) = matched.first()

            clips.add(
                MediaClip(
                    id = UUID.randomUUID().toString(),
                    uri = "scene://${primaryKind.category.name}",
                    type = ClipType.ANIMATED_SCENE,
                    title = if (primaryKind == AnimatedStickerKind.DYNAMIC_KEYWORD_CARD) {
                        "$primaryLabel Scene"
                    } else {
                        "${primaryKind.bnTitle} Scene"
                    },
                    durationMs = clipDur,
                    sourceDurationMs = clipDur,
                    trimStartMs = 0L,
                    trimEndMs = clipDur,
                    motionPreset = motionCycle[idx % motionCycle.size],
                    transitionOut = transitionCycle[idx % transitionCycle.size],
                    filter = NewsFilter.BROADCAST_CRISP,
                    sceneThemeId = primaryKind.category.name
                )
            )
            timelineCursorMs += clipDur

            // Place 1 or 2 animated stickers cleanly in the main visual zone
            matched.forEachIndexed { sIdx, (kind, displayLabel) ->
                val xPos = when {
                    matched.size == 1 -> if (idx % 2 == 0) 0.50f else 0.54f
                    sIdx == 0 -> 0.34f
                    else -> 0.68f
                }
                val yPos = when {
                    matched.size == 1 -> 0.38f
                    sIdx == 0 -> 0.35f
                    else -> 0.44f
                }
                stickers.add(
                    AnimatedStickerItem(
                        kind = kind,
                        label = displayLabel,
                        startMs = cue.startMs,
                        endMs = cue.endMs,
                        xNorm = xPos,
                        yNorm = yPos,
                        scale = if (matched.size == 1) 1.15f else 0.92f,
                        motion = kind.defaultMotion
                    )
                )
            }
        }

        return GeneratedStoryboardResult(
            sceneClips = clips,
            stickers = stickers,
            cues = cues
        )
    }

    fun categoryAccentDescription(category: StickerCategory): String = when (category) {
        StickerCategory.WAR_FIGHT -> "Tactical Conflict & Rescue Backdrop"
        StickerCategory.GOV_CARD -> "Government & Official Card Backdrop"
        StickerCategory.ENERGY_INDUSTRY -> "Power, Gas & Industry Backdrop"
        StickerCategory.ISLAMIC_CULTURE -> "Islamic & Cultural Backdrop"
        StickerCategory.SPORTS_EDU -> "Sports & Education Backdrop"
        StickerCategory.AIR_SKY -> "Aviation & Sky Backdrop"
        StickerCategory.RIVER_BOAT -> "River & Maritime Backdrop"
        StickerCategory.CITY_ROAD -> "Urban Metro & Road Backdrop"
        StickerCategory.HOUSE_NATURE -> "Nature & Township Backdrop"
        StickerCategory.PEOPLE_NEWS -> "Studio & Job Desk Backdrop"
        StickerCategory.ANIMALS -> "Wildlife & Nature Backdrop"
        StickerCategory.TECH_MONEY -> "Market, Goods & Chart Backdrop"
        StickerCategory.ALERT_SOCIAL, StickerCategory.ALL -> "Breaking News Backdrop"
    }
}
