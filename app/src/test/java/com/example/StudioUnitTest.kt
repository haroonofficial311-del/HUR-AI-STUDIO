package com.example

import com.example.data.ai.SampleAiRepository
import com.example.media.SrtEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioUnitTest {

    @Test
    fun srtEngine_generatesAndParsesTimestampedCaptions() {
        val script = "Welcome to HUR Creator AI. Build Shorts faster on mobile. Subscribe now!"
        val cues = SrtEngine.generateFromText(script, totalDurationMs = 15_000L)
        assertEquals(3, cues.size)
        val srt = SrtEngine.toSrtString(cues)
        assertTrue(srt.contains("00:00:00,000 -->"))
        val parsed = SrtEngine.parseSrt(srt)
        assertEquals(3, parsed.size)
        assertEquals("Welcome to HUR Creator AI.", parsed.first().text)
    }

    @Test
    fun sampleAiRepository_returnsLabeledSampleModeOutputsAndNoLiveStats() = runBlocking {
        val ai = SampleAiRepository()
        assertFalse(ai.isCloudAiConnected)

        val script = ai.generateScript("Android Video Editing", "YouTube Shorts", "Educational", "English", 30)
        assertTrue(script.isSampleMode)
        assertTrue(script.fullScript.contains("Sample Mode"))

        val urduScript = ai.generateScript("موبائل ویڈیو", "TikTok", "Storytelling", "Urdu", 45)
        assertTrue(urduScript.isSampleMode)
        assertTrue(urduScript.hook.isNotBlank())

        val trends = ai.findRegionalTrends("USA", "Creator Tools")
        assertTrue(trends.isNotEmpty())
        assertEquals("USA", trends.first().region)

        val workflow = ai.prepareAutomationWorkflow("Edit Shorts on Phone", "YouTube Shorts", "English", "")
        assertTrue(workflow.isSampleMode)
        assertTrue(workflow.sceneDescriptions.isNotEmpty())
        assertTrue(workflow.imagePrompts.isNotEmpty())
        assertTrue(workflow.videoPrompts.isNotEmpty())
    }
}
