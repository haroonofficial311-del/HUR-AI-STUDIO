package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiLinkAnalysisResult
import com.example.data.ai.AiRepository
import com.example.data.ai.AiScriptResult
import com.example.data.ai.AutomationPackage
import com.example.data.ai.ImagePromptPackage
import com.example.data.ai.RepurposePackageResult
import com.example.data.ai.SampleAiRepository
import com.example.data.ai.ShortSegmentSuggestion
import com.example.data.ai.StoryboardScene
import com.example.data.ai.TrendConcept
import com.example.data.local.AssetType
import com.example.data.local.AutomationWorkflowEntity
import com.example.data.local.CharacterEntity
import com.example.data.local.ContentPlanEntity
import com.example.data.local.CreatorAssetEntity
import com.example.data.local.HurDatabase
import com.example.data.local.PlanStatus
import com.example.data.preferences.StudioPreferences
import com.example.data.preferences.StudioSettings
import com.example.data.repository.CreatorRepository
import com.example.media.CaptionCue
import com.example.media.CaptionStylePreset
import com.example.media.FetchedVideoLinkInfo
import com.example.media.MediaInspector
import com.example.media.SrtEngine
import com.example.media.ThumbnailCanvasRenderer
import com.example.media.ThumbnailThemePreset
import com.example.media.VideoEditConfig
import com.example.media.VideoLinkFetcher
import com.example.media.VideoProcessor
import com.example.media.VideoQualityReport
import com.example.media.VoiceTtsEngine
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HurDatabase.getInstance(application)
    val repository = CreatorRepository(
        context = application,
        assetDao = db.assetDao(),
        characterDao = db.characterDao(),
        planDao = db.contentPlanDao(),
        workflowDao = db.automationWorkflowDao()
    )
    private val preferences = StudioPreferences(application)
    val aiRepository: AiRepository = SampleAiRepository()
    val ttsEngine = VoiceTtsEngine(application)

    val settings: StateFlow<StudioSettings> = preferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudioSettings())

    val assets: StateFlow<List<CreatorAssetEntity>> = repository.allAssets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val characters: StateFlow<List<CharacterEntity>> = repository.allCharacters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plans: StateFlow<List<ContentPlanEntity>> = repository.allPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workflows: StateFlow<List<AutomationWorkflowEntity>> = repository.allWorkflows
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    // Preferences
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { preferences.setThemeMode(mode) }
    fun setCreatorName(name: String) = viewModelScope.launch { preferences.setCreatorName(name) }
    fun setDefaultPlatform(platform: String) = viewModelScope.launch { preferences.setDefaultPlatform(platform) }
    fun setDefaultLanguage(lang: String) = viewModelScope.launch { preferences.setDefaultLanguage(lang) }
    fun setExportQuality(q: String) = viewModelScope.launch { preferences.setExportQuality(q) }

    // 1. Script Writer State
    private val _scriptBusy = MutableStateFlow(false)
    val scriptBusy: StateFlow<Boolean> = _scriptBusy.asStateFlow()
    private val _scriptResult = MutableStateFlow<AiScriptResult?>(null)
    val scriptResult: StateFlow<AiScriptResult?> = _scriptResult.asStateFlow()

    fun generateScript(topic: String, platform: String, category: String, language: String, durationSec: Int) {
        viewModelScope.launch {
            _scriptBusy.value = true
            try {
                _scriptResult.value = aiRepository.generateScript(topic, platform, category, language, durationSec)
            } finally {
                _scriptBusy.value = false
            }
        }
    }

    fun saveScriptToLibrary(title: String, content: String) {
        viewModelScope.launch {
            repository.saveAsset(
                CreatorAssetEntity(
                    title = title.ifBlank { "Script ${System.currentTimeMillis()}" },
                    type = AssetType.SCRIPT.name,
                    textContent = content,
                    metadataSummary = "${content.length} chars"
                )
            )
            _toastMessage.value = "Script saved to Creator Library."
        }
    }

    // 2. Image Prompt Studio State
    private val _imagePromptResult = MutableStateFlow<ImagePromptPackage?>(null)
    val imagePromptResult: StateFlow<ImagePromptPackage?> = _imagePromptResult.asStateFlow()
    private val _imageBusy = MutableStateFlow(false)
    val imageBusy: StateFlow<Boolean> = _imageBusy.asStateFlow()

    fun buildImageConcept(
        prompt: String,
        style: String,
        aspectRatio: String,
        characterId: Long?,
        isVariation: Boolean = false,
        isEnhancement: Boolean = false
    ) {
        viewModelScope.launch {
            _imageBusy.value = true
            try {
                val charDesc = characters.value.firstOrNull { it.id == characterId }?.let {
                    "${it.name}: ${it.visualTraits}, wearing ${it.outfitAndColors}"
                }.orEmpty()
                _imagePromptResult.value = aiRepository.buildImagePromptConcept(
                    prompt, style, aspectRatio, charDesc, isVariation, isEnhancement
                )
            } finally {
                _imageBusy.value = false
            }
        }
    }

    fun savePromptAsProjectNote(title: String, prompt: String, aspectRatio: String) {
        viewModelScope.launch {
            repository.saveAsset(
                CreatorAssetEntity(
                    title = title,
                    type = AssetType.PROJECT.name,
                    textContent = prompt,
                    aspectRatio = aspectRatio,
                    metadataSummary = "AI Image Prompt Concept ($aspectRatio)"
                )
            )
            _toastMessage.value = "Image prompt saved to Projects."
        }
    }

    // 3. Thumbnail Maker State
    private val _thumbnailBitmap = MutableStateFlow<Bitmap?>(null)
    val thumbnailBitmap: StateFlow<Bitmap?> = _thumbnailBitmap.asStateFlow()

    fun renderThumbnail(
        headline: String,
        subtitle: String,
        badge: String,
        isVertical9x16: Boolean,
        preset: ThumbnailThemePreset,
        bgPhotoUri: Uri?
    ) {
        viewModelScope.launch(Dispatchers.Default) {
            val bgBitmap = if (bgPhotoUri != null) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(bgPhotoUri)?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }.getOrNull()
            } else null

            val rendered = ThumbnailCanvasRenderer.renderThumbnail(
                headline = headline,
                subtitle = subtitle,
                badgeText = badge,
                isShortsVertical = isVertical9x16,
                preset = preset,
                backgroundPhoto = bgBitmap
            )
            _thumbnailBitmap.value = rendered
        }
    }

    fun saveAndExportThumbnail(title: String, isVertical: Boolean, alsoExportToGallery: Boolean) {
        val bmp = _thumbnailBitmap.value ?: return
        viewModelScope.launch {
            val ratio = if (isVertical) "9:16" else "16:9"
            val asset = repository.saveBitmapAsset(
                bitmap = bmp,
                title = title.ifBlank { "Thumbnail ${System.currentTimeMillis()}" },
                type = AssetType.THUMBNAIL,
                aspectRatio = ratio,
                metadata = "${bmp.width}x${bmp.height} PNG"
            )
            if (alsoExportToGallery) {
                val res = repository.exportImageToGallery(asset.filePath, asset.title)
                _toastMessage.value = if (res.isSuccess) {
                    "Saved to Library & exported to Gallery!"
                } else {
                    "Saved to Library (Gallery export failed: ${res.exceptionOrNull()?.message})"
                }
            } else {
                _toastMessage.value = "Thumbnail saved to Creator Library."
            }
        }
    }

    // 4. Voice Studio State
    private val _lastVoiceFile = MutableStateFlow<File?>(null)
    val lastVoiceFile: StateFlow<File?> = _lastVoiceFile.asStateFlow()
    private val _voiceBusy = MutableStateFlow(false)
    val voiceBusy: StateFlow<Boolean> = _voiceBusy.asStateFlow()

    fun exportVoiceoverWav(title: String, text: String, language: String, voiceId: String?, pitch: Float, speed: Float) {
        viewModelScope.launch {
            _voiceBusy.value = true
            try {
                ttsEngine.applyConfig(language, voiceId, pitch, speed)
                val outFile = File(
                    repository.studioDir("voiceovers"),
                    "voice_${System.currentTimeMillis()}.wav"
                )
                val res = withContext(Dispatchers.IO) {
                    ttsEngine.synthesizeToWav(text, outFile)
                }
                if (res.isSuccess) {
                    _lastVoiceFile.value = outFile
                    repository.saveAsset(
                        CreatorAssetEntity(
                            title = title.ifBlank { "Voiceover ($language)" },
                            type = AssetType.VOICEOVER.name,
                            filePath = outFile.absolutePath,
                            textContent = text,
                            metadataSummary = "$language • WAV audio"
                        )
                    )
                    _toastMessage.value = "Voiceover exported & saved to Library!"
                } else {
                    _toastMessage.value = res.exceptionOrNull()?.message ?: "Voice synthesis failed."
                }
            } finally {
                _voiceBusy.value = false
            }
        }
    }

    // 5. Link Analyzer State
    private val _linkBusy = MutableStateFlow(false)
    val linkBusy: StateFlow<Boolean> = _linkBusy.asStateFlow()
    private val _fetchedLinkInfo = MutableStateFlow<FetchedVideoLinkInfo?>(null)
    val fetchedLinkInfo: StateFlow<FetchedVideoLinkInfo?> = _fetchedLinkInfo.asStateFlow()
    private val _linkAnalysis = MutableStateFlow<AiLinkAnalysisResult?>(null)
    val linkAnalysis: StateFlow<AiLinkAnalysisResult?> = _linkAnalysis.asStateFlow()

    fun fetchAndAnalyzeLink(url: String, manualTranscript: String) {
        viewModelScope.launch {
            _linkBusy.value = true
            try {
                var title = "Manual Transcript"
                var transcript = manualTranscript.trim()
                if (url.isNotBlank()) {
                    val fetchRes = VideoLinkFetcher.fetchPublicInfo(url)
                    if (fetchRes.isSuccess) {
                        val info = fetchRes.getOrThrow()
                        _fetchedLinkInfo.value = info
                        title = info.title
                        if (transcript.isBlank()) transcript = info.extractedTranscript
                    } else {
                        _toastMessage.value = fetchRes.exceptionOrNull()?.message
                    }
                }
                _linkAnalysis.value = aiRepository.analyzeVideoContext(title, url, transcript)
            } finally {
                _linkBusy.value = false
            }
        }
    }

    // 6. Auto Captions State
    private val _captionCues = MutableStateFlow<List<CaptionCue>>(emptyList())
    val captionCues: StateFlow<List<CaptionCue>> = _captionCues.asStateFlow()

    fun generateCaptionsFromText(text: String, durationSec: Int) {
        _captionCues.value = SrtEngine.generateFromText(text, durationSec * 1000L)
    }

    fun updateCaptionCue(index: Int, newText: String) {
        _captionCues.value = _captionCues.value.map {
            if (it.index == index) it.copy(text = newText) else it
        }
    }

    fun exportSrtAndSave(title: String) {
        val cues = _captionCues.value
        if (cues.isEmpty()) return
        viewModelScope.launch {
            val srt = SrtEngine.toSrtString(cues)
            val file = repository.saveTextFile("captions", "captions_${System.currentTimeMillis()}.srt", srt)
            repository.saveAsset(
                CreatorAssetEntity(
                    title = title.ifBlank { "Subtitles (${cues.size} cues)" },
                    type = AssetType.SCRIPT.name,
                    filePath = file.absolutePath,
                    textContent = srt,
                    metadataSummary = "SRT • ${cues.size} cues"
                )
            )
            repository.shareFile(file, "application/x-subrip", "Export SRT Subtitles")
        }
    }

    // 7. Video Editor & Long-to-Shorts State (Media3 Transformer)
    private val _videoProcessing = MutableStateFlow(false)
    val videoProcessing: StateFlow<Boolean> = _videoProcessing.asStateFlow()
    private val _videoProgress = MutableStateFlow(0)
    val videoProgress: StateFlow<Int> = _videoProgress.asStateFlow()
    private val _exportedVideoFile = MutableStateFlow<File?>(null)
    val exportedVideoFile: StateFlow<File?> = _exportedVideoFile.asStateFlow()

    private val _shortSuggestions = MutableStateFlow<List<ShortSegmentSuggestion>>(emptyList())
    val shortSuggestions: StateFlow<List<ShortSegmentSuggestion>> = _shortSuggestions.asStateFlow()

    fun analyzeForShorts(videoUri: Uri?, transcript: String, targetSeconds: Int) {
        viewModelScope.launch {
            var durationMs = 60_000L
            if (videoUri != null) {
                val report = MediaInspector.inspectVideo(getApplication(), videoUri).getOrNull()
                if (report != null && report.durationMs > 0L) durationMs = report.durationMs
            }
            _shortSuggestions.value = aiRepository.suggestShortSegments(transcript, durationMs, targetSeconds)
        }
    }

    fun runVideoExport(
        title: String,
        assetType: AssetType,
        config: VideoEditConfig
    ) {
        viewModelScope.launch {
            _videoProcessing.value = true
            _videoProgress.value = 0
            try {
                val sub = if (assetType == AssetType.SHORT) "shorts" else "videos"
                val outFile = File(repository.studioDir(sub), "${sub}_${System.currentTimeMillis()}.mp4")
                val res = VideoProcessor.exportEditedVideo(
                    context = getApplication(),
                    config = config,
                    outputFile = outFile,
                    onProgress = { pct -> _videoProgress.value = pct }
                )
                if (res.isSuccess) {
                    _exportedVideoFile.value = outFile
                    val inspection = MediaInspector.inspectVideo(getApplication(), Uri.fromFile(outFile)).getOrNull()
                    repository.saveAsset(
                        CreatorAssetEntity(
                            title = title.ifBlank { "Studio Export" },
                            type = assetType.name,
                            filePath = outFile.absolutePath,
                            aspectRatio = if (config.cropToShorts9x16) "9:16" else "16:9",
                            durationMs = inspection?.durationMs ?: 0L,
                            metadataSummary = "${inspection?.width ?: 0}x${inspection?.height ?: 0} MP4"
                        )
                    )
                    _toastMessage.value = "Video exported & saved to Creator Library!"
                } else {
                    _toastMessage.value = "Export failed: ${res.exceptionOrNull()?.localizedMessage ?: "Codec error"}"
                }
            } finally {
                _videoProcessing.value = false
            }
        }
    }

    // 8. Quality Checker State
    private val _qualityReport = MutableStateFlow<VideoQualityReport?>(null)
    val qualityReport: StateFlow<VideoQualityReport?> = _qualityReport.asStateFlow()
    private val _qualityBusy = MutableStateFlow(false)
    val qualityBusy: StateFlow<Boolean> = _qualityBusy.asStateFlow()

    fun inspectVideoQuality(uri: Uri) {
        viewModelScope.launch {
            _qualityBusy.value = true
            try {
                val res = MediaInspector.inspectVideo(getApplication(), uri, _captionCues.value.size)
                if (res.isSuccess) {
                    _qualityReport.value = res.getOrThrow()
                } else {
                    _toastMessage.value = res.exceptionOrNull()?.message ?: "Could not inspect video."
                }
            } finally {
                _qualityBusy.value = false
            }
        }
    }

    // 9. Repurposer, Trends, Storyboard, Automation Agent
    private val _repurposeResult = MutableStateFlow<RepurposePackageResult?>(null)
    val repurposeResult: StateFlow<RepurposePackageResult?> = _repurposeResult.asStateFlow()
    private val _trends = MutableStateFlow<List<TrendConcept>>(emptyList())
    val trends: StateFlow<List<TrendConcept>> = _trends.asStateFlow()
    private val _storyboardScenes = MutableStateFlow<List<StoryboardScene>>(emptyList())
    val storyboardScenes: StateFlow<List<StoryboardScene>> = _storyboardScenes.asStateFlow()
    private val _pendingAutomation = MutableStateFlow<AutomationPackage?>(null)
    val pendingAutomation: StateFlow<AutomationPackage?> = _pendingAutomation.asStateFlow()
    private val _toolsBusy = MutableStateFlow(false)
    val toolsBusy: StateFlow<Boolean> = _toolsBusy.asStateFlow()

    fun repurposeScript(script: String, niche: String) {
        viewModelScope.launch {
            _toolsBusy.value = true
            try {
                _repurposeResult.value = aiRepository.repurposeContent(script, niche)
            } finally {
                _toolsBusy.value = false
            }
        }
    }

    fun findTrends(region: String, niche: String) {
        viewModelScope.launch {
            _toolsBusy.value = true
            try {
                _trends.value = aiRepository.findRegionalTrends(region, niche)
            } finally {
                _toolsBusy.value = false
            }
        }
    }

    fun buildStoryboard(script: String, style: String, characterId: Long?) {
        viewModelScope.launch {
            _toolsBusy.value = true
            try {
                val charDesc = characters.value.firstOrNull { it.id == characterId }?.let {
                    "${it.name} (${it.visualTraits}, ${it.outfitAndColors}, ${it.styleTag})"
                }.orEmpty()
                _storyboardScenes.value = aiRepository.generateStoryboard(script, style, charDesc)
            } finally {
                _toolsBusy.value = false
            }
        }
    }

    fun prepareAutomation(idea: String, platform: String, language: String, characterId: Long?) {
        viewModelScope.launch {
            _toolsBusy.value = true
            try {
                val charDesc = characters.value.firstOrNull { it.id == characterId }?.let {
                    "${it.name}: ${it.visualTraits}, ${it.outfitAndColors}"
                }.orEmpty()
                _pendingAutomation.value = aiRepository.prepareAutomationWorkflow(idea, platform, language, charDesc)
            } finally {
                _toolsBusy.value = false
            }
        }
    }

    fun approveAndSaveAutomation() {
        val pkg = _pendingAutomation.value ?: return
        viewModelScope.launch {
            repository.saveWorkflow(
                AutomationWorkflowEntity(
                    idea = pkg.idea,
                    platform = pkg.platform,
                    scriptText = pkg.script,
                    scenePrompts = pkg.sceneDescriptions.joinToString("\n"),
                    voiceoverText = pkg.voiceoverText,
                    srtCaptions = pkg.captionsPreview,
                    titlesHashtags = (pkg.titles + pkg.hashtags).joinToString("\n"),
                    statusLabel = "Approved & Saved",
                    isApproved = true
                )
            )
            repository.saveAsset(
                CreatorAssetEntity(
                    title = pkg.idea,
                    type = AssetType.PROJECT.name,
                    textContent = "${pkg.script}\n\nVOICEOVER:\n${pkg.voiceoverText}\n\nCAPTIONS:\n${pkg.captionsPreview}",
                    metadataSummary = "${pkg.platform} • Full Automation Package"
                )
            )
            repository.savePlan(
                ContentPlanEntity(
                    title = pkg.idea,
                    platform = pkg.platform,
                    category = "AI Workflow",
                    scheduledDateLabel = "This Week",
                    reminderTimeLabel = "10:00 AM",
                    notes = pkg.titles.firstOrNull().orEmpty(),
                    status = PlanStatus.SCHEDULED.name
                )
            )
            _pendingAutomation.value = null
            _toastMessage.value = "Workflow approved! Saved to Library & Content Planner."
        }
    }

    fun discardAutomation() {
        _pendingAutomation.value = null
        _toastMessage.value = "Automation draft discarded."
    }

    // Characters & Content Planner CRUD
    fun addCharacter(
        name: String,
        role: String,
        traits: String,
        outfit: String,
        styleTag: String,
        photoUri: Uri?
    ) {
        viewModelScope.launch {
            val localPhoto = if (photoUri != null) {
                repository.copyUriToStudio(photoUri, "characters", "jpg")?.absolutePath.orEmpty()
            } else ""
            repository.saveCharacter(
                CharacterEntity(
                    name = name.trim(),
                    role = role.trim(),
                    visualTraits = traits.trim(),
                    outfitAndColors = outfit.trim(),
                    styleTag = styleTag.trim(),
                    referenceImagePath = localPhoto
                )
            )
            _toastMessage.value = "Character \"$name\" saved for scene reuse."
        }
    }

    fun deleteCharacter(id: Long) = viewModelScope.launch { repository.deleteCharacter(id) }

    fun addContentPlan(
        title: String,
        platform: String,
        category: String,
        dateLabel: String,
        reminderLabel: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.savePlan(
                ContentPlanEntity(
                    title = title.trim(),
                    platform = platform,
                    category = category,
                    scheduledDateLabel = dateLabel.ifBlank { "Today" },
                    reminderTimeLabel = reminderLabel,
                    notes = notes.trim(),
                    status = PlanStatus.SCHEDULED.name
                )
            )
            _toastMessage.value = "Added to Content Planner."
        }
    }

    fun cyclePlanStatus(plan: ContentPlanEntity) {
        viewModelScope.launch {
            val next = when (plan.status) {
                PlanStatus.IDEA.name -> PlanStatus.DRAFT.name
                PlanStatus.DRAFT.name -> PlanStatus.SCHEDULED.name
                PlanStatus.SCHEDULED.name -> PlanStatus.COMPLETED.name
                else -> PlanStatus.IDEA.name
            }
            repository.updatePlanStatus(plan.id, next)
        }
    }

    fun deletePlan(id: Long) = viewModelScope.launch { repository.deletePlan(id) }

    fun deleteWorkflow(id: Long) = viewModelScope.launch {
        repository.deleteWorkflow(id)
        _toastMessage.value = "Workflow deleted."
    }

    // Library operations
    fun renameAsset(id: Long, newTitle: String) = viewModelScope.launch { repository.renameAsset(id, newTitle) }
    fun deleteAsset(asset: CreatorAssetEntity) = viewModelScope.launch { repository.deleteAsset(asset) }

    fun exportAsset(asset: CreatorAssetEntity) {
        viewModelScope.launch {
            when (asset.type) {
                AssetType.IMAGE.name, AssetType.THUMBNAIL.name -> {
                    if (asset.filePath.isNotBlank()) {
                        val res = repository.exportImageToGallery(asset.filePath, asset.title)
                        _toastMessage.value = if (res.isSuccess) "Exported image to Pictures/HURCreatorAI" else "Export failed"
                    } else {
                        repository.shareText(asset.textContent, "Share Concept")
                    }
                }
                AssetType.VIDEO.name, AssetType.SHORT.name -> {
                    if (asset.filePath.isNotBlank()) {
                        val res = repository.exportVideoToGallery(asset.filePath, asset.title)
                        _toastMessage.value = if (res.isSuccess) "Exported video to Movies/HURCreatorAI" else "Export failed"
                    }
                }
                AssetType.VOICEOVER.name -> {
                    if (asset.filePath.isNotBlank()) {
                        repository.shareFile(File(asset.filePath), "audio/wav", "Export Voiceover")
                    }
                }
                else -> {
                    if (asset.filePath.isNotBlank() && File(asset.filePath).exists()) {
                        repository.shareFile(File(asset.filePath), "text/plain", "Export ${asset.title}")
                    } else {
                        repository.shareText(asset.textContent, "Share ${asset.title}")
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsEngine.shutdown()
    }
}
