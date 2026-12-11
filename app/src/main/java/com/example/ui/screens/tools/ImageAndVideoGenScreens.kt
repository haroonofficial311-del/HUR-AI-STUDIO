package com.example.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ai.ImagePromptPackage
import com.example.data.local.AssetType
import com.example.data.local.CharacterEntity
import com.example.data.local.CreatorAssetEntity
import com.example.data.repository.CreatorRepository
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioLoadingPanel
import com.example.ui.components.StudioTopBar
import com.example.ui.components.VideoPreviewPlayer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImageGeneratorScreen(
    isBusy: Boolean,
    characters: List<CharacterEntity>,
    promptPackage: ImagePromptPackage?,
    onBack: () -> Unit,
    onGeneratePrompt: (prompt: String, style: String, ratio: String, charId: Long?, variation: Boolean, enhance: Boolean) -> Unit,
    onSavePromptProject: (title: String, prompt: String, ratio: String) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("Cinematic") }
    var aspectRatio by remember { mutableStateOf("9:16") }
    var selectedCharId by remember { mutableStateOf<Long?>(null) }
    var refImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        refImageUri = uri
    }

    Scaffold(
        topBar = { StudioTopBar("AI Image Studio", "Prompts, Styles, Variations & Consistency", onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { FirebaseNoticeBanner() }

            item {
                StudioCard {
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = { Text("Describe Your Image") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("image_prompt_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Artistic Style", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Realistic", "Cinematic", "Anime", "3D", "Digital Art").forEach { s ->
                            FilterChip(selected = style == s, onClick = { style = s }, label = { Text(s) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Aspect Ratio", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("9:16", "1:1", "16:9").forEach { r ->
                            FilterChip(selected = aspectRatio == r, onClick = { aspectRatio = r }, label = { Text(r) })
                        }
                    }
                    if (characters.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Character Consistency", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = selectedCharId == null, onClick = { selectedCharId = null }, label = { Text("None") })
                            characters.forEach { c ->
                                FilterChip(selected = selectedCharId == c.id, onClick = { selectedCharId = c.id }, label = { Text(c.name) })
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (refImageUri != null) "Image-to-Image Reference Attached" else "Attach Image-to-Image Reference")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onGeneratePrompt(prompt, style, aspectRatio, selectedCharId, false, false) },
                            enabled = !isBusy,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("image_generate_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate")
                        }
                        OutlinedButton(
                            onClick = { onGeneratePrompt(prompt, style, aspectRatio, selectedCharId, true, true) },
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Enhance / Vary")
                        }
                    }
                }
            }

            if (isBusy) {
                item { StudioLoadingPanel("Preparing image prompt & style parameters...") }
            }

            promptPackage?.let { pkg ->
                item {
                    StudioCard(accentBorder = true) {
                        Text(pkg.styleNotes, style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Structured Prompt:", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                        Text(pkg.refinedPrompt, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(pkg.providerNotice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onSavePromptProject("Image Concept ($style)", pkg.refinedPrompt, aspectRatio) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Concept to Projects")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoGeneratorScreen(
    repository: CreatorRepository,
    onBack: () -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var scenePrompt by remember { mutableStateOf("") }
    var cameraMovement by remember { mutableStateOf("Slow Push-In") }
    var cinematicStyle by remember { mutableStateOf("Cyberpunk Neon") }
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isRendering by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0) }
    var renderedVideoFile by remember { mutableStateOf<File?>(null) }

    val multiImagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris ->
        selectedImageUris = uris
    }

    Scaffold(
        topBar = { StudioTopBar("AI Video Studio", "Scene Prompts & Local Image-to-MP4", onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { FirebaseNoticeBanner() }

            item {
                StudioCard {
                    Text(
                        "Honest Provider Notice: Cloud text-to-video synthesis is not available without a connected paid/cloud video model. Below you can design structured camera prompts AND compile real MP4 videos from your own images on-device using Media3.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                StudioCard {
                    OutlinedTextField(
                        value = scenePrompt,
                        onValueChange = { scenePrompt = it },
                        label = { Text("Scene Description") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("video_gen_scene_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Camera Movement", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Slow Push-In", "Drone Orbit", "Handheld Pan", "Static Tripod").forEach { cam ->
                            FilterChip(selected = cameraMovement == cam, onClick = { cameraMovement = cam }, label = { Text(cam) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Cinematic Style", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Cyberpunk Neon", "Documentary", "Anime Motion", "Moody Noir").forEach { st ->
                            FilterChip(selected = cinematicStyle == st, onClick = { cinematicStyle = st }, label = { Text(st) })
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                val fullPrompt = "Scene: ${scenePrompt.ifBlank { "Creator studio" }} | Camera: $cameraMovement | Style: $cinematicStyle"
                                repository.saveAsset(
                                    CreatorAssetEntity(
                                        title = "Video Prompt ($cinematicStyle)",
                                        type = AssetType.PROJECT.name,
                                        textContent = fullPrompt,
                                        metadataSummary = "Video Generation Prompt"
                                    )
                                )
                                onMessage("Video scene prompt saved to Projects.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Video Scene Prompt")
                    }
                }
            }

            item {
                StudioCard(accentBorder = true) {
                    Text("On-Device Image-to-Video MP4 Compiler (Free)", style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Pick 1–6 images from your phone to render a real MP4 video clip locally with Media3 Transformer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            multiImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Select Images (${selectedImageUris.size} selected)")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (isRendering) {
                        LinearProgressIndicator(
                            progress = { progress / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Rendering MP4 ($progress%)...", style = MaterialTheme.typography.labelMedium)
                    } else {
                        Button(
                            onClick = {
                                if (selectedImageUris.isEmpty()) {
                                    onMessage("Select at least one image first.")
                                    return@Button
                                }
                                scope.launch {
                                    isRendering = true
                                    progress = 0
                                    val outFile = File(repository.studioDir("videos"), "img_video_${System.currentTimeMillis()}.mp4")
                                    val res = compileImagesToVideo(
                                        context = context,
                                        imageUris = selectedImageUris,
                                        outputFile = outFile,
                                        onProgress = { progress = it }
                                    )
                                    isRendering = false
                                    if (res.isSuccess) {
                                        renderedVideoFile = outFile
                                        repository.saveAsset(
                                            CreatorAssetEntity(
                                                title = scenePrompt.ifBlank { "Image Sequence Video" }.take(32),
                                                type = AssetType.VIDEO.name,
                                                filePath = outFile.absolutePath,
                                                metadataSummary = "${selectedImageUris.size} images • MP4"
                                            )
                                        )
                                        onMessage("Real MP4 compiled & saved to Library!")
                                    } else {
                                        onMessage("Render failed: ${res.exceptionOrNull()?.localizedMessage}")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("compile_images_video_button")
                        ) {
                            Icon(Icons.Default.MovieCreation, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Compile Images to MP4")
                        }
                    }
                }
            }

            renderedVideoFile?.let { file ->
                if (file.exists()) {
                    item {
                        StudioCard {
                            Text("Rendered MP4 Preview", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            VideoPreviewPlayer(uri = Uri.fromFile(file))
                        }
                    }
                }
            }
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
private suspend fun compileImagesToVideo(
    context: android.content.Context,
    imageUris: List<Uri>,
    outputFile: File,
    onProgress: (Int) -> Unit
): Result<File> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
    kotlinx.coroutines.suspendCancellableCoroutine { cont ->
        val items = imageUris.map { uri ->
            val mediaItem = androidx.media3.common.MediaItem.Builder()
                .setUri(uri)
                .setImageDurationMs(3000L)
                .build()
            androidx.media3.transformer.EditedMediaItem.Builder(mediaItem)
                .setFrameRate(30)
                .build()
        }
        val seq = androidx.media3.transformer.EditedMediaItemSequence.withVideoFrom(items)
        val comp = androidx.media3.transformer.Composition.Builder(listOf(seq)).build()
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        var runnable: Runnable? = null

        val transformer = androidx.media3.transformer.Transformer.Builder(context)
            .addListener(object : androidx.media3.transformer.Transformer.Listener {
                override fun onCompleted(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: androidx.media3.transformer.ExportResult
                ) {
                    runnable?.let { handler.removeCallbacks(it) }
                    onProgress(100)
                    if (cont.isActive) cont.resumeWith(Result.success(Result.success(outputFile)))
                }

                override fun onError(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: androidx.media3.transformer.ExportResult,
                    exportException: androidx.media3.transformer.ExportException
                ) {
                    runnable?.let { handler.removeCallbacks(it) }
                    if (cont.isActive) cont.resumeWith(Result.success(Result.failure(exportException)))
                }
            })
            .build()

        val holder = androidx.media3.transformer.ProgressHolder()
        runnable = object : Runnable {
            override fun run() {
                val state = transformer.getProgress(holder)
                if (state == androidx.media3.transformer.Transformer.PROGRESS_STATE_AVAILABLE) {
                    onProgress(holder.progress.coerceIn(0, 99))
                }
                if (state != androidx.media3.transformer.Transformer.PROGRESS_STATE_NOT_STARTED && cont.isActive) {
                    handler.postDelayed(this, 250)
                }
            }
        }
        transformer.start(comp, outputFile.absolutePath)
        handler.post(runnable)
    }
}
