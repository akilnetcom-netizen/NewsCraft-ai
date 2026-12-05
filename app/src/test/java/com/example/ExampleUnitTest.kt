package com.example

import com.example.engine.AudioMixEncoder
import com.example.engine.OfflineStoryboardEngine
import com.example.engine.ProceduralBgmSynth
import com.example.engine.SrtParser
import com.example.engine.YuvConverter
import com.example.model.AnimatedStickerKind
import com.example.model.AudioConfig
import com.example.model.ClipType
import com.example.model.MediaClip
import com.example.model.NewsProject
import com.example.model.NewsTemplateCatalog
import com.example.model.NewsTransition
import com.example.model.PhotoMotionPreset
import com.example.model.StickerCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import kotlin.math.abs

class ExampleUnitTest {

    @Test
    fun templates_motions_and_transitions_are_complete() {
        assertTrue(NewsTemplateCatalog.templates.size >= 12)
        assertTrue(PhotoMotionPreset.entries.size >= 10)
        assertTrue(NewsTransition.entries.size >= 10)
    }

    @Test
    fun project_totalDuration_and_transition_offsets_are_exact() {
        val project = NewsProject(
            clips = listOf(
                MediaClip(uri = "drawable://img_sample_news_city", type = ClipType.PHOTO, durationMs = 3000L, speed = 1.0f),
                MediaClip(uri = "drawable://img_sample_news_tech", type = ClipType.PHOTO, durationMs = 4000L, speed = 2.0f),
                MediaClip(uri = "drawable://img_studio_hero", type = ClipType.PHOTO, durationMs = 3000L, speed = 1.0f)
            ),
            audio = AudioConfig(sfxOnTransitions = true)
        )
        assertEquals(8000L, project.totalDurationMs)
        val offsets = AudioMixEncoder.computeTransitionSampleIndices(project)
        assertEquals(2, offsets.size)
        assertEquals((3000L * 44100L) / 1000L, offsets[0])
        assertEquals((5000L * 44100L) / 1000L, offsets[1])
    }

    @Test
    fun yuvConverter_produces_valid_semiPlanar_and_planar_yuv420() {
        val w = 16
        val h = 16
        val argb = IntArray(w * h) { idx ->
            if (idx < (w * h) / 2) 0xFFE11D48.toInt() else 0xFF06B6D4.toInt()
        }
        val expectedSize = w * h * 3 / 2

        val semiBuf = ByteBuffer.allocate(expectedSize)
        YuvConverter.writeArgbToYuvBuffer(argb, w, h, semiBuf, semiPlanar = true)
        val topY = semiBuf.get(0).toInt() and 0xFF
        val bottomY = semiBuf.get(w * h - 1).toInt() and 0xFF
        assertTrue(topY != bottomY)

        val planarBuf = ByteBuffer.allocate(expectedSize)
        YuvConverter.writeArgbToYuvBuffer(argb, w, h, planarBuf, semiPlanar = false)
        assertTrue(planarBuf.get(w * h) != planarBuf.get(w * h + (w * h / 4)))
    }

    @Test
    fun procedural_bgm_and_transition_sfx_are_nonSilent() {
        val bed = ProceduralBgmSynth.generateLoopPcm("urgent_pulse")
        assertTrue(bed.any { abs(it.toInt()) > 500 })

        val sfx = ProceduralBgmSynth.generateTransitionSfxPcm()
        assertTrue(sfx.any { abs(it.toInt()) > 500 })
    }

    @Test
    fun srtParser_parses_bengali_and_english_cues_correctly() {
        val rawSrt = """
            |${'\uFEFF'}1
            |00:00:01,250 --> 00:00:04,500
            |<i>ঢাকার শাহজালাল</i>
            |আন্তর্জাতিক বিমানবন্দরে
            |
            |2
            |00:00:05.000 --> 00:00:08,100
            |Breaking News Update
        """.trimMargin()

        val cues = SrtParser.parse(rawSrt)
        assertEquals(2, cues.size)
        assertEquals(1250L, cues[0].startMs)
        assertEquals(4500L, cues[0].endMs)
        assertEquals("ঢাকার শাহজালাল\nআন্তর্জাতিক বিমানবন্দরে", cues[0].text)
        assertEquals(5000L, cues[1].startMs)
        assertEquals(8100L, cues[1].endMs)
        assertEquals("Breaking News Update", cues[1].text)
    }

    @Test
    fun offlineStoryboard_matches_az_keywords_and_builds_animated_scenes() {
        val script = """
            00:00 - 00:03 সীমান্তে যুদ্ধ ও গুলি বিনিময় শুরু
            00:03 - 00:06 পদ্মা নদীতে লঞ্চ ও নৌকা চলাচল করছে
            00:06 - 00:09 শহরের রাস্তায় গাড়ি ও গাছপালা দেখা যাচ্ছে
            00:09 - 00:12 আকাশে বিমান ও পাখি উড়ছে
        """.trimIndent()

        val cues = OfflineStoryboardEngine.parseScriptToTimedCues(script)
        assertEquals(4, cues.size)

        val warMatch = OfflineStoryboardEngine.matchStickersForText(cues[0].text)
        assertTrue(warMatch.any { it.category == StickerCategory.WAR_FIGHT })

        val riverMatch = OfflineStoryboardEngine.matchStickersForText(cues[1].text)
        assertTrue(riverMatch.any { it == AnimatedStickerKind.RIVER_LAUNCH || it == AnimatedStickerKind.RIVER_WAVES })

        val board = OfflineStoryboardEngine.generateStoryboard(
            cues = cues,
            transitionCycle = listOf(NewsTransition.FLASH_WHITE, NewsTransition.SLIDE_LEFT)
        )
        assertEquals(4, board.sceneClips.size)
        assertTrue(board.sceneClips.all { it.type == ClipType.ANIMATED_SCENE })
        assertTrue(board.stickers.size >= 4)
        assertTrue(AnimatedStickerKind.entries.size >= 60)
    }

    @Test
    fun offlineStoryboard_handles_news_domains_and_random_unknown_keywords() {
        val cases = listOf(
            "মহাসড়কে ভয়াবহ দুর্ঘটনায় এক্সিডেন্ট হয়েছে" to AnimatedStickerKind.ACCIDENT_CRASH,
            "হাসপাতালে অনেক মানুষ আহত অবস্থায় ভর্তি" to AnimatedStickerKind.INJURED_MEDICAL,
            "ঘটনাস্থলে তিনজন নিহত হয়েছেন" to AnimatedStickerKind.CASUALTY_TRIBUTE,
            "বিদ্যুতের লোডশেডিং বেড়ে গেছে" to AnimatedStickerKind.ELECTRIC_POWER,
            "রান্নার গ্যাস সিলিন্ডার সংকট" to AnimatedStickerKind.GAS_CYLINDER,
            "নিত্যপণ্যের বাজারে পণ্যের দাম ও চার্ট" to AnimatedStickerKind.GOODS_MARKET,
            "সরকারি চাকরি নিয়োগ বিজ্ঞপ্তি প্রকাশ" to AnimatedStickerKind.JOB_CAREER,
            "ইসলামিক জলসা ও মসজিদে নামাজ" to AnimatedStickerKind.MOSQUE_ISLAMIC,
            "সরকার সংসদে নতুন আইন পাস করেছে" to AnimatedStickerKind.GOVERNMENT_PARLIAMENT,
            "নতুন স্মার্ট কার্ড ও এনআইডি বিতরণ" to AnimatedStickerKind.ID_CARD_PASSPORT
        )
        cases.forEach { (sentence, expectedKind) ->
            val matched = OfflineStoryboardEngine.matchStickersForText(sentence)
            assertTrue("Expected $expectedKind for '$sentence' but got $matched", expectedKind in matched)
        }

        // Completely random unknown words should generate a DYNAMIC_KEYWORD_CARD with extracted keyword
        val randomSentence = "আজকে নক্ষত্রপুঞ্জের জ্যোতির্বিজ্ঞান ও ধূমকেতু পর্যবেক্ষণ"
        val fallback = OfflineStoryboardEngine.matchVisualForSentence(randomSentence)
        assertEquals(1, fallback.size)
        assertEquals(AnimatedStickerKind.DYNAMIC_KEYWORD_CARD, fallback.first().first)
        assertTrue(fallback.first().second.isNotBlank())
    }
}
