package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import com.example.data.StudioSettings
import com.example.engine.BitmapLoader
import com.example.engine.MotionPackTopicMatcher
import com.example.engine.NewsFrameRenderer
import com.example.engine.OfflineStoryboardEngine
import com.example.model.AnimatedStickerKind
import com.example.model.AutoContentStyle
import com.example.model.AutoVisualMode
import com.example.model.LowerThirdStyle
import com.example.model.NewsProject
import com.example.model.NewsTransition
import com.example.model.SubtitleCue
import com.example.viewmodel.NewsEditorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MotionPackAndGlobalSettingsTest {

    @Test
    fun `global broadcast settings enforce headline and breaking news box across all projects`() {
        val baseProject = NewsProject(
            title = "Economy Desk",
            headlineText = "বাজারে চালের দাম স্থিতিশীল",
            tickerText = "সারাদেশে সরবরাহ স্বাভাবিক রয়েছে",
            showLowerThird = true,
            showTicker = true,
            showLiveBadge = true,
            lowerThirdStyle = LowerThirdStyle.BREAKING_BAR
        )

        val disabledSettings = StudioSettings(
            globalHeadlineEnabled = false,
            globalBreakingNewsEnabled = false,
            globalHeadlineBoxStyle = LowerThirdStyle.NEWSPAPER_MASTHEAD
        )
        val hiddenProject = NewsEditorViewModel.applyGlobalBroadcastChrome(
            project = baseProject,
            settings = disabledSettings,
            applyStyleFromSettings = true
        )
        assertFalse(hiddenProject.showLowerThird)
        assertFalse(hiddenProject.showTicker)
        assertFalse(hiddenProject.showLiveBadge)
        assertEquals(LowerThirdStyle.NEWSPAPER_MASTHEAD, hiddenProject.lowerThirdStyle)

        val enabledSettings = StudioSettings(
            globalHeadlineEnabled = true,
            globalBreakingNewsEnabled = true,
            globalHeadlineBoxStyle = LowerThirdStyle.NEWSPAPER_MASTHEAD,
            globalDefaultHeadlineText = "প্রথম পাতার বিশেষ প্রতিবেদন",
            globalDefaultBreakingText = "ব্রেকিং নিউজ: নতুন অর্থনৈতিক প্যাকেজ ঘোষণা"
        )
        val activeProject = NewsEditorViewModel.applyGlobalBroadcastChrome(
            project = baseProject.copy(showLowerThird = false, showTicker = false, showLiveBadge = false),
            settings = enabledSettings,
            applyStyleFromSettings = true
        )
        assertTrue(activeProject.showLowerThird)
        assertTrue(activeProject.showTicker)
        assertTrue(activeProject.showLiveBadge)
        assertEquals(LowerThirdStyle.NEWSPAPER_MASTHEAD, activeProject.lowerThirdStyle)
        assertEquals("প্রথম পাতার বিশেষ প্রতিবেদন", activeProject.headlineText)
        assertEquals("ব্রেকিং নিউজ: নতুন অর্থনৈতিক প্যাকেজ ঘোষণা", activeProject.tickerText)
    }

    @Test
    fun `serious online news scripts block toy stickers and avoid back-to-back repeats`() {
        val cues = listOf(
            SubtitleCue(
                index = 1,
                startMs = 0L,
                endMs = 4800L,
                text = "আন্তর্জাতিক কূটনৈতিক সমঝোতার মাধ্যমে সীমান্ত এলাকায় যুদ্ধবিরতি কার্যকর করা হয়েছে।"
            ),
            SubtitleCue(
                index = 2,
                startMs = 4800L,
                endMs = 9600L,
                text = "নতুন অর্থনৈতিক সমীক্ষায় ৪১৩টি প্রতিষ্ঠানের রপ্তানি সূচক ২২ শতাংশ বৃদ্ধি পেয়েছে।"
            ),
            SubtitleCue(
                index = 3,
                startMs = 9600L,
                endMs = 14400L,
                text = "পুলিশ ও তদন্ত সংস্থা ঘটনাস্থল থেকে গুরুত্বপূর্ণ আলামত সংগ্রহ করে মামলা দায়ের করেছে।"
            ),
            SubtitleCue(
                index = 4,
                startMs = 14400L,
                endMs = 19200L,
                text = "জাতীয় সংসদে নতুন বাজেট ও মেট্রোরেল সম্প্রসারণ প্রকল্প নিয়ে বিশেষ আলোচনা অনুষ্ঠিত হয়।"
            )
        )

        val result = OfflineStoryboardEngine.generateStoryboard(
            cues = cues,
            transitionCycle = NewsTransition.entries,
            documentaryMode = true,
            contentStyle = AutoContentStyle.BREAKING_NEWS,
            visualMode = AutoVisualMode.ANIMATION_2D,
            includeEndCard = true
        )

        assertTrue("Expected dynamic pacing with >= 6 clips for 19s script", result.sceneClips.size >= 6)

        val blockedToyKinds = setOf(
            AnimatedStickerKind.REACTION_EMOJI,
            AnimatedStickerKind.COMIC_POP_TEXT,
            AnimatedStickerKind.CARTOON_HERO,
            AnimatedStickerKind.GHOST_SPOOKY,
            AnimatedStickerKind.CLOWN_EXPOSE_BADGE,
            AnimatedStickerKind.LAUGH_LOL_BURST,
            AnimatedStickerKind.CELEBRATION_CONFETTI
        )

        val sceneStickers = result.stickers
        assertTrue(sceneStickers.isNotEmpty())
        sceneStickers.forEach { st ->
            assertFalse("Toy sticker ${st.kind} must not appear on serious news", st.kind in blockedToyKinds)
        }

        // Verify consecutive motion layers do not repeat the exact same visual kind
        val primaryStickers = sceneStickers.filter { it.scale >= 1.1f }
        for (i in 1 until primaryStickers.size) {
            assertNotEquals(
                "Consecutive primary motion layers should vary",
                primaryStickers[i - 1].kind,
                primaryStickers[i].kind
            )
        }

        // Verify pacing beats stay brisk (no single visual clip lingering excessively) and backgrounds vary
        val nonEndClips = result.sceneClips.filter { it.sceneThemeId != "BG_STORY_END_CARD" }
        nonEndClips.forEach { clip ->
            assertTrue("Clip ${clip.title} held too long: ${clip.durationMs}ms", clip.durationMs <= 2550L)
        }
        for (i in 1 until nonEndClips.size) {
            assertNotEquals(
                "Consecutive scene backgrounds should vary",
                nonEndClips[i - 1].sceneThemeId,
                nonEndClips[i].sceneThemeId
            )
        }
    }

    @Test
    fun `motion pack topic matcher resolves distinct domain visuals without fallback spam`() {
        val diplomacy = MotionPackTopicMatcher.classifyTopicCluster(
            "দুই দেশের পররাষ্ট্রমন্ত্রীর দ্বিপাক্ষিক বৈঠকে যুদ্ধবিরতি চুক্তি সই হয়েছে।",
            AutoContentStyle.BREAKING_NEWS
        )
        assertEquals(MotionPackTopicMatcher.TopicCluster.DIPLOMACY_FOREIGN, diplomacy)

        val stats = MotionPackTopicMatcher.classifyTopicCluster(
            "সরকারি পরিসংখ্যান ও জরিপ প্রতিবেদন অনুযায়ী মাথাপিছু আয় ১২ শতাংশ বেড়েছে।",
            AutoContentStyle.INFORMATIVE
        )
        assertEquals(MotionPackTopicMatcher.TopicCluster.STATS_SURVEY_DATA, stats)

        val crime = MotionPackTopicMatcher.classifyTopicCluster(
            "গোপন সংবাদের ভিত্তিতে পুলিশি অভিযানে প্রতারণা চক্রের তিনজন গ্রেপ্তার।",
            AutoContentStyle.ACCIDENT_CRIME
        )
        assertEquals(MotionPackTopicMatcher.TopicCluster.CRIME_INVESTIGATION, crime)

        val selected = MotionPackTopicMatcher.pickMotionGraphicForBeat(
            beatText = "বন্দর থেকে রপ্তানি পণ্যবাহী জাহাজ ছেড়ে গেছে।",
            parentText = "চট্টগ্রাম বন্দর থেকে রপ্তানি আয় বৃদ্ধি",
            style = AutoContentStyle.BUSINESS,
            beatIndex = 0,
            lastPrimaryKind = null,
            recentKinds = emptyList(),
            hasNumberOrMetric = false
        )
        assertNotEquals(AnimatedStickerKind.DYNAMIC_KEYWORD_CARD, selected)
    }

    @Test
    fun `news frame renderer draws newspaper masthead box and breaking ticker cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val renderer = NewsFrameRenderer(context, BitmapLoader(context))
        val bmp = Bitmap.createBitmap(720, 1280, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val project = NewsProject(
            title = "Press Front",
            headlineText = "নতুন বাজেটে শিক্ষা ও প্রযুক্তিতে সর্বোচ্চ বরাদ্দ",
            subHeadlineText = "প্রথম পাতা • সংবাদ ডেস্ক",
            tickerText = "ব্রেকিং নিউজ: সারাদেশে মেট্রোরেল ও ডিজিটাল সেবা সম্প্রসারণের ঘোষণা",
            liveBadgeLabel = "ব্রেকিং",
            showLowerThird = true,
            showTicker = true,
            showLiveBadge = true,
            lowerThirdStyle = LowerThirdStyle.NEWSPAPER_MASTHEAD
        )

        renderer.renderFrame(
            canvas = canvas,
            width = 720,
            height = 1280,
            project = project,
            positionMs = 1200L,
            targetBitmapDim = 720,
            allowSyncBitmapDecode = true
        )

        // Check newsprint bright pixel exists in lower-third masthead band (y ~ 1080..1195 on 720x1280)
        var brightNewsprintPixels = 0
        for (y in 1060..1220 step 6) {
            for (x in 60..660 step 16) {
                val px = bmp.getPixel(x, y)
                val r = android.graphics.Color.red(px)
                val g = android.graphics.Color.green(px)
                val b = android.graphics.Color.blue(px)
                if (r > 220 && g > 215 && b > 205) {
                    brightNewsprintPixels++
                }
            }
        }
        assertTrue("Expected newsprint card pixels for NEWSPAPER_MASTHEAD", brightNewsprintPixels > 10)
        bmp.recycle()
    }
}
