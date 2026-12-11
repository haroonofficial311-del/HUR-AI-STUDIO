package com.example.data.ai

import kotlinx.coroutines.delay

/**
 * Sample-mode implementation used when Firebase AI Logic is not enabled.
 * Clearly labels every output as sample mode and never fabricates live trend stats or API calls.
 */
class SampleAiRepository : AiRepository {
    override val isCloudAiConnected: Boolean = false

    private val sampleHeader = "[Sample Mode — Firebase AI Required]"

    override suspend fun generateScript(
        topic: String,
        platform: String,
        category: String,
        language: String,
        durationSeconds: Int
    ): AiScriptResult {
        delay(350)
        val cleanTopic = topic.ifBlank { "AI Creator Productivity on Mobile" }
        val isUrdu = language.equals("Urdu", ignoreCase = true)

        val hook = if (isUrdu) {
            "کیا آپ جانتے ہیں کہ صرف اپنے موبائل فون سے $cleanTopic کیسے ممکن ہے؟ یہ 3 راز مس نہ کریں!"
        } else {
            "Stop scrolling — if you're trying $cleanTopic on $platform, 90% of creators miss this first step."
        }

        val body = if (isUrdu) {
            """
            [Scene 1 - 0:00-0:05 | Close-up]
            $hook
            
            [Scene 2 - 0:05-0:25 | Fast Cutaway]
            زیادہ تر لوگ $category ویڈیوز بناتے وقت پہلے 3 سیکنڈ ضائع کر دیتے ہیں۔ سب سے پہلے ایک مضبوط ہک اور واضح ویژول رکھیں۔
            
            [Scene 3 - 0:25-${durationSeconds}s | Studio Demo]
            اب اپنے اسکرپٹ کو مختصر جملوں، تیز کیپشنز اور صاف وائس اوور کے ساتھ جوڑیں۔
            """.trimIndent()
        } else {
            """
            [0:00 - 0:04 | HOOK]
            $hook
            
            [0:04 - 0:${(durationSeconds * 0.45).toInt().coerceAtLeast(10)} | VALUE BEAT 1 — $category]
            Start with high-contrast pacing around "$cleanTopic". Show the result within the first 2 seconds before explaining how it works.
            
            [0:${(durationSeconds * 0.45).toInt().coerceAtLeast(10)} - 0:${(durationSeconds * 0.8).toInt().coerceAtLeast(18)} | VALUE BEAT 2]
            Break down the 3 actionable takeaways so viewers on $platform stay locked in through the middle retention dip.
            """.trimIndent()
        }

        val ending = if (isUrdu) {
            "یہی طریقہ آپ کی اگلی ویڈیو کو اگلے درجے تک لے جا سکتا ہے۔"
        } else {
            "Test this structure on your very next upload and compare your 3-second hold rate."
        }

        val cta = if (isUrdu) {
            "اس ویڈیو کو محفوظ کریں اور پارٹ 2 کے لیے فالو کریں!"
        } else {
            "Save this script for your next shoot and comment \"STUDIO\" for Part 2."
        }

        val full = """
            $sampleHeader
            Platform: $platform | Style: $category | Language: $language | Target: ${durationSeconds}s
            
            HOOK:
            $hook
            
            SCRIPT BODY:
            $body
            
            ENDING:
            $ending
            
            CALL TO ACTION:
            $cta
        """.trimIndent()

        return AiScriptResult(
            title = "$cleanTopic ($platform)",
            hook = hook,
            body = body,
            ending = ending,
            callToAction = cta,
            fullScript = full,
            isSampleMode = true
        )
    }

    override suspend fun buildImagePromptConcept(
        prompt: String,
        style: String,
        aspectRatio: String,
        characterPrefix: String,
        isVariation: Boolean,
        isEnhancement: Boolean
    ): ImagePromptPackage {
        delay(250)
        val base = prompt.ifBlank { "Futuristic neon creator studio desk with floating holographic screens" }
        val charPart = if (characterPrefix.isNotBlank()) "Character reference: $characterPrefix. " else ""
        val modPart = buildString {
            if (isVariation) append("Alternative composition angle & lighting variation. ")
            if (isEnhancement) append("Ultra-crisp detail enhancement, clean rim lighting, sharp focus. ")
        }
        val refined = "$charPart$base, $style style, $aspectRatio framing, volumetric studio lighting. $modPart"
        return ImagePromptPackage(
            refinedPrompt = refined.trim(),
            styleNotes = "$sampleHeader Style preset: $style ($aspectRatio). Cloud Gemini Nano Banana image synthesis requires Firebase AI Logic.",
            providerNotice = "Firebase AI Logic is not enabled. Copy this enhanced prompt or switch to Thumbnail Canvas Studio for real on-device PNG export.",
            isSampleMode = true
        )
    }

    override suspend fun analyzeVideoContext(
        title: String,
        sourceUrl: String,
        transcriptText: String
    ): AiLinkAnalysisResult {
        delay(350)
        val cleanTitle = title.ifBlank { "Uploaded Video / Link" }
        val sentences = transcriptText
            .split(Regex("[.!?\\n]+"))
            .map { it.trim() }
            .filter { it.length > 12 }

        val keyPoints = if (sentences.isNotEmpty()) {
            sentences.take(4).mapIndexed { i, s -> "Point ${i + 1}: $s" }
        } else {
            listOf(
                "Strong opening hook establishing viewer curiosity around $cleanTitle.",
                "Structured problem-to-solution pacing suited for retention.",
                "Clear visual transitions and spoken callout cues.",
                "Direct closing call-to-action encouraging saves and shares."
            )
        }

        val summary = buildString {
            append("$sampleHeader\n")
            append("Analyzed \"$cleanTitle\"")
            if (sourceUrl.isNotBlank()) append(" ($sourceUrl)")
            append(".\n")
            if (transcriptText.isNotBlank()) {
                append("Extracted ${transcriptText.split(Regex("\\s+")).size} transcript words. Core narrative focuses on clear hook delivery, step-by-step demonstration, and concise wrap-up.")
            } else {
                append("No transcript was provided or publicly exposed on the link; showing sample structural breakdown. Paste or import a transcript for tighter point extraction.")
            }
        }

        return AiLinkAnalysisResult(
            summary = summary,
            keyPoints = keyPoints,
            topics = listOf("Creator Workflow", "Retention Hook", "Visual Storytelling", "Audience Growth"),
            sceneDescriptions = listOf(
                "Scene 1 (0:00–0:05): High-energy intro frame introducing $cleanTitle.",
                "Scene 2 (0:05–0:20): Main demonstration / B-roll sequence illustrating key point.",
                "Scene 3 (0:20–0:40): Proof & takeaway highlight with bold on-screen captions.",
                "Scene 4 (0:40+): Closing CTA card."
            ),
            originalScript = "$sampleHeader\nOriginal Remix Script inspired by \"$cleanTitle\":\n\nHook: \"Everyone talks about $cleanTitle, but here is the workflow nobody shows you on mobile.\"\nBody: Walk through the 3 core takeaways in tight 4-second visual beats.\nCTA: Follow for the full breakdown.",
            isSampleMode = true
        )
    }

    override suspend fun suggestShortSegments(
        transcriptText: String,
        totalDurationMs: Long,
        targetSeconds: Int
    ): List<ShortSegmentSuggestion> {
        delay(250)
        val duration = totalDurationMs.coerceAtLeast(targetSeconds * 1000L)
        val targetMs = targetSeconds * 1000L
        val lines = transcriptText.lines().map { it.trim() }.filter { it.length > 8 }

        val slots = listOf(0.05f, 0.35f, 0.65f)
        return slots.mapIndexed { idx, fraction ->
            val start = (duration * fraction).toLong().coerceAtMost((duration - targetMs).coerceAtLeast(0L))
            val end = (start + targetMs).coerceAtMost(duration)
            val hook = lines.getOrNull(idx) ?: when (idx) {
                0 -> "Strong Opening Hook — First Peak Moment"
                1 -> "Mid-Video Key Insight & Turn"
                else -> "High-Retention Climax & Takeaway"
            }
            ShortSegmentSuggestion(
                title = "Short #${idx + 1} (${targetSeconds}s)",
                hookLine = "$sampleHeader $hook",
                startMs = start,
                endMs = end,
                reason = "Balanced ${targetSeconds}s segment window positioned at ${(fraction * 100).toInt()}% of video duration."
            )
        }
    }

    override suspend fun repurposeContent(
        sourceScript: String,
        niche: String
    ): RepurposePackageResult {
        delay(300)
        val topicHint = sourceScript.lineSequence().firstOrNull { it.isNotBlank() }?.take(60)
            ?: "Mobile Creator Studio Tips"
        return RepurposePackageResult(
            shortsScripts = listOf(
                "$sampleHeader Short 1 (Hook Angle): \"Stop doing $niche the slow way — watch this 20-second shortcut for $topicHint.\"",
                "$sampleHeader Short 2 (Mistake Angle): \"The #1 mistake costing $niche creators views right now — and the 1-tap fix.\"",
                "$sampleHeader Short 3 (Checklist Angle): \"3 things to check before publishing $topicHint today.\""
            ),
            youtubeTitle = "$sampleHeader How to Master $niche on Your Phone (Step-by-Step)",
            youtubeDescription = "$sampleHeader\nIn this breakdown on $topicHint, learn a repeatable mobile workflow for faster scripts, cleaner captions, and higher retention.\n\nChapters:\n0:00 Hook\n0:15 Core Workflow\n0:45 Final Checklist",
            tiktokCaption = "$sampleHeader Save this before your next edit! $topicHint #creatorworkflow",
            instagramCaption = "$sampleHeader Full mobile studio breakdown for $niche creators. Save for later and share with a friend building from their phone.",
            facebookPost = "$sampleHeader Building content entirely from mobile? Here is our clean checklist for $topicHint.",
            hashtags = listOf("#ContentCreator", "#MobileEditing", "#ShortsCreator", "#HURCreatorAI", "#VideoTips"),
            thumbnailIdeas = listOf(
                "Split before/after frame with bold 3-word yellow text: \"PHONE ONLY?!\"",
                "Close-up shocked reaction + glowing timeline overlay: \"3X FASTER\"",
                "Clean dark studio mockup with big arrow pointing to 9:16 Short"
            ),
            isSampleMode = true
        )
    }

    override suspend fun findRegionalTrends(
        region: String,
        niche: String
    ): List<TrendConcept> {
        delay(250)
        val cleanNiche = niche.ifBlank { "Tech & Creator Tools" }
        return listOf(
            TrendConcept(
                region = region,
                topicTitle = "$sampleHeader \"Built Entirely on My Phone\" $cleanNiche Challenge ($region)",
                angle = "Document a 60-second end-to-end creation challenge using zero desktop software.",
                keywords = listOf("mobile creator", cleanNiche.lowercase(), "phone workflow", "no pc"),
                formatSuggestion = "45s Vertical Short (9:16) with fast kinetic captions",
                sourceNote = "Sample concept — live search volume & trend metrics require an external trend API or Firebase AI."
            ),
            TrendConcept(
                region = region,
                topicTitle = "$sampleHeader 3 Underrated $cleanNiche Habits in 2026 ($region)",
                angle = "Open with a surprising counter-intuitive hook tailored to $region audiences.",
                keywords = listOf("${cleanNiche.lowercase()} tips", "2026 workflow", "retention"),
                formatSuggestion = "30s Reel / TikTok + Carousel breakdown",
                sourceNote = "Sample concept — no fabricated live view counts or trend percentages."
            ),
            TrendConcept(
                region = region,
                topicTitle = "$sampleHeader Storytime: Testing a Viral $cleanNiche Myth ($region)",
                angle = "Test a popular belief on camera with honest before/after results.",
                keywords = listOf("myth busting", cleanNiche.lowercase(), "honest review"),
                formatSuggestion = "YouTube 8-min Deep Dive + 2 Repurposed Shorts",
                sourceNote = "Sample concept — enable Firebase AI Logic for custom Gemini-researched concepts."
            )
        )
    }

    override suspend fun generateStoryboard(
        scriptText: String,
        style: String,
        characterDescription: String
    ): List<StoryboardScene> {
        delay(300)
        val lines = scriptText.lines().map { it.trim() }.filter { it.length > 5 }
        val charPrefix = if (characterDescription.isNotBlank()) "Character: $characterDescription. " else ""
        val sceneLines = if (lines.size >= 3) lines.take(4) else listOf(
            "Opening hook establishing the conflict and visual curiosity.",
            "Core reveal showing the transformation or key insight.",
            "Actionable step-by-step moment with close-up detail.",
            "Memorable closing frame with clear call-to-action."
        )
        return sceneLines.mapIndexed { idx, line ->
            StoryboardScene(
                sceneNumber = idx + 1,
                durationSeconds = if (idx == 0) 4 else 8,
                visualDescription = "$sampleHeader $charPrefix$line",
                imagePrompt = "$charPrefix$style frame for Scene ${idx + 1}: $line, dramatic studio rim lighting, sharp composition",
                videoPrompt = "$charPrefix Slow cinematic push-in camera movement, subtle particle glow, $style aesthetic, scene action: $line",
                narrationLine = line
            )
        }
    }

    override suspend fun generateThumbnailConcepts(
        topic: String,
        format: String
    ): List<Pair<String, String>> {
        delay(200)
        val clean = topic.ifBlank { "Creator Secret" }
        return listOf(
            "STOP DOING THIS" to "$sampleHeader High-contrast dark backdrop + electric blue glow highlighting $clean ($format)",
            "PHONE ONLY?!" to "$sampleHeader Split screen comparison with neon purple arrow and bold white headline",
            "3X FASTER" to "$sampleHeader Minimalist close-up + glowing progress badge for $clean"
        )
    }

    override suspend fun prepareAutomationWorkflow(
        idea: String,
        platform: String,
        language: String,
        characterDescription: String
    ): AutomationPackage {
        delay(350)
        val cleanIdea = idea.ifBlank { "How to Create Studio Videos on Android" }
        val script = generateScript(cleanIdea, platform, "Educational", language, 45)
        val storyboard = generateStoryboard(script.body, "Cinematic", characterDescription)
        return AutomationPackage(
            idea = cleanIdea,
            platform = platform,
            script = script.fullScript,
            sceneDescriptions = storyboard.map { "Scene ${it.sceneNumber} (${it.durationSeconds}s): ${it.visualDescription}" },
            imagePrompts = storyboard.map { it.imagePrompt },
            videoPrompts = storyboard.map { it.videoPrompt },
            voiceoverText = "${script.hook} ${script.ending} ${script.callToAction}",
            captionsPreview = "1\n00:00:00,000 --> 00:00:04,000\n${script.hook}\n\n2\n00:00:04,000 --> 00:00:10,000\n${script.ending}",
            titles = listOf(
                "$sampleHeader $cleanIdea (Mobile Studio Guide)",
                "$sampleHeader Why Everyone Is Switching to This $platform Workflow"
            ),
            hashtags = listOf("#HURCreatorAI", "#MobileCreator", "#ContentStudio", "#Shorts"),
            isSampleMode = true
        )
    }
}
