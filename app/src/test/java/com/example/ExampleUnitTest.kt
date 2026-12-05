package com.example

import com.example.engine.AudioMixEncoder
import com.example.engine.ProceduralBgmSynth
import com.example.engine.SrtParser
import com.example.engine.YuvConverter
import com.example.model.AudioConfig
import com.example.model.ClipType
import com.example.model.MediaClip
import com.example.model.NewsProject
import com.example.model.NewsTemplateCatalog
import com.example.model.NewsTransition
import com.example.model.PhotoMotionPreset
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
}
