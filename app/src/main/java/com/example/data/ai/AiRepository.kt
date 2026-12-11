package com.example.data.ai

data class AiScriptResult(
    val title: String,
    val hook: String,
    val body: String,
    val ending: String,
    val callToAction: String,
    val fullScript: String,
    val isSampleMode: Boolean
)

data class AiLinkAnalysisResult(
    val summary: String,
    val keyPoints: List<String>,
    val topics: List<String>,
    val sceneDescriptions: List<String>,
    val originalScript: String,
    val isSampleMode: Boolean
)

data class ShortSegmentSuggestion(
    val title: String,
    val hookLine: String,
    val startMs: Long,
    val endMs: Long,
    val reason: String
)

data class RepurposePackageResult(
    val shortsScripts: List<String>,
    val youtubeTitle: String,
    val youtubeDescription: String,
    val tiktokCaption: String,
    val instagramCaption: String,
    val facebookPost: String,
    val hashtags: List<String>,
    val thumbnailIdeas: List<String>,
    val isSampleMode: Boolean
)

data class TrendConcept(
    val region: String,
    val topicTitle: String,
    val angle: String,
    val keywords: List<String>,
    val formatSuggestion: String,
    val sourceNote: String
)

data class StoryboardScene(
    val sceneNumber: Int,
    val durationSeconds: Int,
    val visualDescription: String,
    val imagePrompt: String,
    val videoPrompt: String,
    val narrationLine: String
)

data class AutomationPackage(
    val idea: String,
    val platform: String,
    val script: String,
    val sceneDescriptions: List<String>,
    val imagePrompts: List<String>,
    val videoPrompts: List<String>,
    val voiceoverText: String,
    val captionsPreview: String,
    val titles: List<String>,
    val hashtags: List<String>,
    val isSampleMode: Boolean
)

data class ImagePromptPackage(
    val refinedPrompt: String,
    val styleNotes: String,
    val providerNotice: String,
    val isSampleMode: Boolean
)

/**
 * Single AI boundary for all generative cloud features.
 * Backed by SampleAiRepository while Firebase AI Logic is disabled.
 */
interface AiRepository {
    val isCloudAiConnected: Boolean

    suspend fun generateScript(
        topic: String,
        platform: String,
        category: String,
        language: String,
        durationSeconds: Int
    ): AiScriptResult

    suspend fun buildImagePromptConcept(
        prompt: String,
        style: String,
        aspectRatio: String,
        characterPrefix: String,
        isVariation: Boolean = false,
        isEnhancement: Boolean = false
    ): ImagePromptPackage

    suspend fun analyzeVideoContext(
        title: String,
        sourceUrl: String,
        transcriptText: String
    ): AiLinkAnalysisResult

    suspend fun suggestShortSegments(
        transcriptText: String,
        totalDurationMs: Long,
        targetSeconds: Int
    ): List<ShortSegmentSuggestion>

    suspend fun repurposeContent(
        sourceScript: String,
        niche: String
    ): RepurposePackageResult

    suspend fun findRegionalTrends(
        region: String,
        niche: String
    ): List<TrendConcept>

    suspend fun generateStoryboard(
        scriptText: String,
        style: String,
        characterDescription: String
    ): List<StoryboardScene>

    suspend fun generateThumbnailConcepts(
        topic: String,
        format: String
    ): List<Pair<String, String>>

    suspend fun prepareAutomationWorkflow(
        idea: String,
        platform: String,
        language: String,
        characterDescription: String
    ): AutomationPackage
}
