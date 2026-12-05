package com.example

import com.example.model.ClipType
import com.example.model.MediaClip
import com.example.model.NewsProject
import com.example.model.NewsTemplateCatalog
import com.example.model.NewsTransition
import com.example.model.PhotoMotionPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun templates_motions_and_transitions_are_complete() {
        assertTrue(NewsTemplateCatalog.templates.size >= 12)
        assertTrue(PhotoMotionPreset.entries.size >= 10)
        assertTrue(NewsTransition.entries.size >= 10)
    }

    @Test
    fun project_totalDuration_respects_clip_speed() {
        val project = NewsProject(
            clips = listOf(
                MediaClip(uri = "drawable://img_sample_news_city", type = ClipType.PHOTO, durationMs = 4000L, speed = 1.0f),
                MediaClip(uri = "drawable://img_sample_news_tech", type = ClipType.VIDEO, durationMs = 4000L, speed = 2.0f)
            )
        )
        assertEquals(6000L, project.totalDurationMs)
    }
}
