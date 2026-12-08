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
import com.example.model.MotionCardStyle
import com.example.model.NewsProject
import com.example.model.NewsTemplateCatalog
import com.example.model.NewsTransition
import com.example.model.PhotoMotionPreset
import com.example.model.StickerCatalogRegistry
import com.example.model.StickerCategory
import com.example.model.SubtitleCue
import com.example.model.SubtitlePresetStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        val randomSentence = "আজকে ক্যাকটাস উদ্ভিদের জেরোফাইটিক রূপান্তর প্রক্রিয়া"
        val fallback = OfflineStoryboardEngine.matchVisualForSentence(randomSentence)
        assertEquals(1, fallback.size)
        assertEquals(AnimatedStickerKind.DYNAMIC_KEYWORD_CARD, fallback.first().first)
        assertTrue(fallback.first().second.isNotBlank())
    }

    @Test
    fun catalog_has_over_550_items_and_user_srt_produces_varied_multibeat_visuals() {
        val all = StickerCatalogRegistry.allEntries
        assertTrue("Expected 550+ stickers, got ${all.size}", all.size >= 550)
        assertEquals("Duplicate catalog IDs found", all.size, all.map { it.id }.distinct().size)
        assertTrue(all.any { it.category == StickerCategory.SOCIAL_BRANDS && it.id == "brand_facebook" })
        assertTrue(all.any { it.category == StickerCategory.SOCIAL_BRANDS && it.id == "brand_youtube" })
        assertTrue(all.any { it.category == StickerCategory.BACKGROUNDS })

        val bandarbanSrt = """
            1
            00:00:00,000 --> 00:00:10,520
            বান্দরবানের সীমান্তে সশস্ত্র গোষ্ঠী কুকি চিন ন্যাশনাল ফ্রন্টের সঙ্গে গোলাগুলিতে নিহত বিজিবি সদস্য সিপাহি রাজন চন্দ্র রায়ের মরদেহ শনিবার রাষ্ট্রীয় মর্যাদায় দাহ করা হয়েছে।

            2
            00:00:11,020 --> 00:00:18,980
            হেলিকপ্টারে করে তাঁর মরদেহ ময়মনসিংহের ঈশ্বরগঞ্জ উপজেলার কুমারুলী গ্রামের বাড়িতে নেওয়া হলে স্বজন ও এলাকাবাসী কান্নায় ভেঙে পড়েন।

            3
            00:00:19,480 --> 00:00:31,410
            গত বৃহস্পতিবার বিকেলে বান্দরবানের রুমা উপজেলার হাতিছড়া সীমান্ত এলাকায় সীমান্ত সড়ক নির্মাণ প্রকল্পের কাজের সময় কেএনএফের সঙ্গে গোলাগুলিতে এক সেনাসদস্য ও তিন বিজিবি সদস্য নিহত হন।

            4
            00:00:31,910 --> 00:00:42,480
            বিজিবির মহাপরিচালক মেজর জেনারেল মোহাম্মদ আশরাফুজ্জামান সিদ্দিকী জানিয়েছেন, এই হামলা পূর্বপরিকল্পিত এবং পার্বত্য চট্টগ্রামে অশান্তি সৃষ্টি করাই এর উদ্দেশ্য।

            5
            00:00:42,980 --> 00:00:50,600
            এই ঘটনায় এক বিজিবি সদস্য ও দুই বেসামরিক গাড়িচালক এখনো নিখোঁজ রয়েছেন এবং তাঁদের সন্ধানে উদ্ধার অভিযান চলছে।

            6
            00:00:51,100 --> 00:00:57,610
            সিপাহি রাজন চন্দ্র রায়ের স্ত্রী ও দুই শিশুসন্তানকে হারিয়ে পরিবারে নেমে এসেছে গভীর শোক ও অনিশ্চয়তা।

            7
            00:00:58,110 --> 00:01:07,840
            সীমান্তের নিরাপত্তায় নিয়োজিত সদস্যদের এমন আত্মত্যাগ ও পাহাড়ে সশস্ত্র হামলার ঘটনা দেশের নিরাপত্তা ও শান্তি নিয়ে নতুন করে প্রশ্ন তুলেছে।
        """.trimIndent()

        val cues = SrtParser.parse(bandarbanSrt)
        assertEquals(7, cues.size)

        val board = OfflineStoryboardEngine.generateStoryboard(
            cues = cues,
            transitionCycle = listOf(NewsTransition.FLASH_WHITE, NewsTransition.SLIDE_LEFT, NewsTransition.ZOOM_CUT)
        )

        // Long 7-12s cues must subdivide into >= 22 rapid dynamic visual beats (~2.1s each)
        assertTrue("Expected >= 22 beats, got ${board.sceneClips.size}", board.sceneClips.size >= 22)
        assertTrue("Expected >= 22 diverse stickers, got ${board.stickers.size}", board.stickers.size >= 22)

        // Ensure rich diversity of distinct sticker IDs across the 7 cues
        val distinctCatalogIds = board.stickers.map { it.catalogId }.distinct()
        assertTrue("Expected >= 14 distinct stickers, got $distinctCatalogIds", distinctCatalogIds.size >= 14)

        // Adjacent scene backdrops must not stay identical across beats
        val sameBgConsecutive = board.sceneClips.zipWithNext().count { (a, b) -> a.sceneThemeId == b.sceneThemeId }
        assertEquals(0, sameBgConsecutive)
    }

    @Test
    fun catalog_has_over_1650_items_and_audio_sync_covers_new_domains() {
        val all = StickerCatalogRegistry.allEntries
        assertTrue("Expected 1650+ stickers, got ${all.size}", all.size >= 1650)
        assertEquals("Duplicate catalog IDs found", all.size, all.map { it.id }.distinct().size)

        val domainChecks = listOf(
            "স্টার্টআপ ব্যবসা ও কোম্পানি বিনিয়োগ" to setOf(AnimatedStickerKind.BUSINESS_OFFICE, AnimatedStickerKind.HANDSHAKE, AnimatedStickerKind.MONEY_COIN, AnimatedStickerKind.CHART_UP, AnimatedStickerKind.GLOBE_TRADE),
            "কৃত্রিম বুদ্ধিমত্তা এআই ও সফটওয়্যার টেকনোলজি" to setOf(AnimatedStickerKind.AI_ROBOT, AnimatedStickerKind.LAPTOP_CODE, AnimatedStickerKind.TECH_CHIP),
            "বিশুদ্ধ পানি সরবরাহ ও বন্যা পরিস্থিতি" to setOf(AnimatedStickerKind.WATER_DROP, AnimatedStickerKind.FLOOD_SUBMERGE, AnimatedStickerKind.RIVER_WAVES),
            "নীল আকাশ মেঘ ও রাতের তারা" to setOf(AnimatedStickerKind.SKY_CLOUDS, AnimatedStickerKind.MOON_STARS, AnimatedStickerKind.RAINBOW_SKY),
            "সাধারণ মানুষ পরিবার ও নাগরিক" to setOf(AnimatedStickerKind.MAN_ANCHOR, AnimatedStickerKind.FAMILY_GROUP, AnimatedStickerKind.WOMAN_PERSON, AnimatedStickerKind.CROWD_PEOPLE),
            "চাকু ও ছুরি ধরে ছিনতাই ঘটনা" to setOf(AnimatedStickerKind.KNIFE_DAGGER),
            "রাস্তায় দুই পক্ষের মারামারি ও হাতাহাতি" to setOf(AnimatedStickerKind.PUNCH_BRAWL, AnimatedStickerKind.FIGHT_CLASH)
        )
        domainChecks.forEach { (sentence, expectedSet) ->
            val matched = OfflineStoryboardEngine.matchStickersForText(sentence)
            assertTrue("Expected any of $expectedSet for '$sentence', got $matched", matched.any { it in expectedSet })
        }

        // Plain script paired with 45s uploaded audio must span the full 45s duration cleanly
        val audioCues = OfflineStoryboardEngine.parseScriptToTimedCues(
            rawScript = "ব্যবসা ও টেকনোলজি এগিয়ে যাচ্ছে। পানির সংকট ও আকাশে মেঘ জমেছে। মানুষ চাকু ও মারামারি থেকে মুক্তি চায়।",
            totalAudioMs = 45_000L
        )
        assertEquals(45_000L, audioCues.last().endMs)
        val audioBoard = OfflineStoryboardEngine.generateStoryboard(
            cues = audioCues,
            transitionCycle = listOf(NewsTransition.FLASH_WHITE, NewsTransition.SLIDE_LEFT)
        )
        assertTrue("Expected >= 14 audio-synced visual beats for 45s audio, got ${audioBoard.sceneClips.size}", audioBoard.sceneClips.size >= 14)
        assertEquals(0, audioBoard.sceneClips.zipWithNext().count { (a, b) -> a.sceneThemeId == b.sceneThemeId })
    }

    @Test
    fun catalog_has_over_2200_items_and_matches_all_creative_and_news_elements() {
        val all = StickerCatalogRegistry.allEntries
        assertTrue("Expected 2200+ stickers, got ${all.size}", all.size >= 2200)
        assertEquals("Duplicate catalog IDs found", all.size, all.map { it.id }.distinct().size)

        val checks = listOf(
            "arrow pointer direction" to AnimatedStickerKind.ARROW_POINTER,
            "doodle scribble sketch" to AnimatedStickerKind.DOODLE_SCRIBBLE,
            "censored blur block" to AnimatedStickerKind.CENSORED_BAR,
            "reaction emoji expression" to AnimatedStickerKind.REACTION_EMOJI,
            "symbol badge icon" to AnimatedStickerKind.SYMBOL_BADGE,
            "countdown timer 321" to AnimatedStickerKind.COUNTDOWN_TIMER,
            "celebration party confetti" to AnimatedStickerKind.CELEBRATION_CONFETTI,
            "glitch vhs rgb distortion" to AnimatedStickerKind.GLITCH_VFX,
            "light flare spotlight glow" to AnimatedStickerKind.LIGHT_FLARE,
            "weird sound mysterious noise" to AnimatedStickerKind.WEIRD_SOUND_SFX,
            "ওয়াজ মাহফিলে হুজুর বক্তব্য দিয়েছেন" to AnimatedStickerKind.HUZUR_SCHOLAR,
            "রাতে বাড়িতে চোর ও ডাকাত হানা" to AnimatedStickerKind.THIEF_MASKED,
            "সন্ত্রাসী কর্মকাণ্ড চাঁদাবাজি ও টেন্ডারবাজি" to AnimatedStickerKind.TERROR_DANGER,
            "স্টুডিওতে নিউজ প্রেজেন্টার সংবাদ পাঠ করছেন" to AnimatedStickerKind.NEWS_PRESENTER,
            "সীমান্তে সেনাবাহিনী মোতায়েন করা হয়েছে" to AnimatedStickerKind.ARMY_TANK,
            "সমুদ্রে নৌবাহিনী যুদ্ধজাহাজ টহল" to AnimatedStickerKind.NAVY_WARSHIP,
            "আকাশ থেকে ড্রোন হামলা চালানো হয়েছে" to AnimatedStickerKind.DRONE_STRIKE,
            "রাতের অন্ধকারে ভুত দেখা গেছে" to AnimatedStickerKind.GHOST_SPOOKY,
            "অসহায়দের মাঝে দান কর্মসূচি শুরু" to AnimatedStickerKind.CHARITY_DONATE,
            "সরকারি জরুরি ঘোষণা প্রকাশ" to AnimatedStickerKind.ANNOUNCEMENT_HORN,
            "অবৈধ দখল উচ্ছেদ অভিযান" to AnimatedStickerKind.OCCUPATION_FLAG,
            "প্রতিদিন মাস ও বছর হিসাব" to AnimatedStickerKind.CALENDAR_YEAR,
            "টাইম মেশিন দিয়ে অতীতে যাত্রা" to AnimatedStickerKind.TIME_MACHINE,
            "মেশিন লার্নিং ও নিউরাল নেটওয়ার্ক" to AnimatedStickerKind.ML_NEURAL_NET
        )
        checks.forEach { (sentence, expectedKind) ->
            val matched = OfflineStoryboardEngine.matchStickersForText(sentence)
            assertTrue("Expected $expectedKind for '$sentence', got $matched", expectedKind in matched)
        }
    }

    @Test
    fun documentary_mode_has_2330_plus_catalog_negation_callout_and_doc_subtitle() {
        val all = StickerCatalogRegistry.allEntries
        assertTrue("Expected 2300+ stickers, got ${all.size}", all.size >= 2300)
        assertEquals("Duplicate catalog IDs found", all.size, all.map { it.id }.distinct().size)

        val docChecks = listOf(
            "বান্দরবান রুমা সীমান্ত ম্যাপ ও মানচিত্র রুট" to AnimatedStickerKind.MAP_PIN_ROUTE,
            "দীর্ঘ সময় অপেক্ষা বালিঘড়ি" to AnimatedStickerKind.HOURGLASS_SAND,
            "সুষ্ঠু তদন্ত ও ন্যায়বিচার দাবি" to AnimatedStickerKind.JUSTICE_SCALE,
            "নাকচ ও বাতিল ঘোষণা" to AnimatedStickerKind.STAMP_REJECT_X,
            "সীমান্ত সড়ক নির্মাণ প্রকল্পের কাজ" to AnimatedStickerKind.ROAD_EXCAVATOR,
            "রাষ্ট্রীয় মর্যাদায় পতাকা সালাম" to AnimatedStickerKind.SUMMIT_FLAG,
            "সশস্ত্র টহল ও কমান্ডো অভিযান" to AnimatedStickerKind.SOLDIER_PATROL,
            "অতর্কিত হামলা ছিল পূর্বপরিকল্পিত" to AnimatedStickerKind.AMBUSH_RADAR,
            "শহীদদের আত্মত্যাগ স্মরণে শ্রদ্ধা" to AnimatedStickerKind.MEMORIAL_STARS,
            "জনমত ও দর্শক মন্তব্য" to AnimatedStickerKind.COMMENT_ENGAGE
        )
        docChecks.forEach { (sentence, expectedKind) ->
            val matched = OfflineStoryboardEngine.matchStickersForText(sentence)
            assertTrue("Expected $expectedKind for '$sentence', got $matched", expectedKind in matched)
        }

        assertTrue(OfflineStoryboardEngine.detectNegation("হামলাকারীর পরিচয় এখনো জানা যায়নি"))
        assertFalse(OfflineStoryboardEngine.detectNegation("সীমান্তে সেনাবাহিনী ও বিজিবি টহল জোরদার করেছে"))

        val docCues = listOf(
            SubtitleCue(index = 1, startMs = 0L, endMs = 3000L, text = "হামলাকারীর পরিচয় এখনো জানা যায়নি"),
            SubtitleCue(index = 2, startMs = 3000L, endMs = 6000L, text = "বান্দরবান সীমান্তে সশস্ত্র টহল ও ম্যাপ রুট বিশ্লেষণ")
        )
        val board = OfflineStoryboardEngine.generateStoryboard(
            cues = docCues,
            transitionCycle = listOf(NewsTransition.FLASH_WHITE, NewsTransition.SLIDE_LEFT),
            documentaryMode = true
        )
        assertTrue(board.stickers.isNotEmpty())
        assertTrue(board.stickers.any { it.isNegated })
        assertTrue(board.stickers.any { it.calloutBadge.isNotBlank() })

        val docStyle = SubtitlePresetStyle.DOC_WORD_BOX
        assertEquals(0xFFFACC15L, docStyle.defaultHighlightArgb)
        assertEquals(0xFF0A0D14L, docStyle.defaultStrokeArgb)
    }

    @Test
    fun motionGraphics_pacing_and_antiRepeat_prevent_long_static_visuals() {
        val longScript = """
            1
            00:00:00,000 --> 00:00:12,000
            বাংলাদেশের বাজারে নিত্যপণ্যের দাম ও শেয়ার বাজার নিয়ে অর্থনীতিবিদদের নতুন বিশ্লেষণ ও সতর্কবার্তা।

            2
            00:00:12,000 --> 00:00:24,000
            সীমান্তে নিরাপত্তা বাহিনীর টহল, স্যাটেলাইট পর্যবেক্ষণ এবং প্রযুক্তিগত আধুনিকায়নের ফলে অপরাধ দমন সহজ হয়েছে।
        """.trimIndent()
        val cues = SrtParser.parse(longScript)
        val board = OfflineStoryboardEngine.generateStoryboard(
            cues = cues,
            transitionCycle = listOf(NewsTransition.FLASH_WHITE, NewsTransition.SLIDE_LEFT, NewsTransition.ZOOM_CUT),
            documentaryMode = false
        )

        // Two 12-second cues (24s total) must subdivide into >= 12 crisp ~1.75s beats (no long static hold)
        assertTrue("Expected >= 12 beats for 24s script, got ${board.sceneClips.size}", board.sceneClips.size >= 12)
        assertTrue("No scene should exceed 2500ms on long cues", board.sceneClips.all { it.durationMs <= 2500L })

        // Zero consecutive repeats for backgrounds and transitions
        assertEquals(0, board.sceneClips.zipWithNext().count { (a, b) -> a.sceneThemeId == b.sceneThemeId })
        assertEquals(0, board.sceneClips.zipWithNext().count { (a, b) -> a.transitionOut == b.transitionOut })

        // Motion Graphics Photo Cards must populate primary slots with varied card styles
        val primaryCards = board.stickers.filter { it.motionCardStyle != MotionCardStyle.NONE }
        assertTrue("Expected primary Motion Graphics Photo Cards on every beat", primaryCards.size >= board.sceneClips.size)
        assertTrue(primaryCards.all { it.cardSubtext.isNotBlank() && it.calloutBadge.isNotBlank() })
        assertEquals(0, primaryCards.zipWithNext().count { (a, b) -> a.motionCardStyle == b.motionCardStyle })
    }
}
