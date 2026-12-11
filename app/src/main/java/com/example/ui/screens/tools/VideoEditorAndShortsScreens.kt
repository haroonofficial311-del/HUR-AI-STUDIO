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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ai.ShortSegmentSuggestion
import com.example.data.local.AssetType
import com.example.media.CaptionStylePreset
import com.example.media.VideoEditConfig
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioTopBar
import com.example.ui.components.VideoPreviewPlayer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoEditorScreen(
    defaultQuality: String,
    isProcessing: Boolean,
    progress: Int,
    exportedFile: File?,
    onBack: () -> Unit,
    onExportVideo: (title: String, AssetType, VideoEditConfig) -> Unit,
    onExportToGallery: (File) -> Unit
) {
    var selectedVideos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var overlayAudioUri by remember { mutableStateOf<Uri?>(null) }
    var title by remember { mutableStateOf("Edited Studio Video") }
    var trimStartSec by remember { mutableStateOf("0") }
    var trimEndSec by remember { mutableStateOf("0") }
    var rotation by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var crop9x16 by remember { mutableStateOf(false) }
    var removeAudio by remember { mutableStateOf(false) }
    var quality by remember(defaultQuality) { mutableStateOf(defaultQuality) }
    var overlayText by remember { mutableStateOf("") }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        selectedVideos = uris
    }

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        overlayAudioUri = uri
    }

    Scaffold(
        topBar = { StudioTopBar("AI Video Editor", "Media3 Trim, Merge, Crop, Speed & Mix", onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                StudioCard {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Project Export Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("editor_pick_video_button")
                        ) {
                            Icon(Icons.Default.VideoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clips (${selectedVideos.size})")
                        }
                        OutlinedButton(
                            onClick = { audioPicker.launch(arrayOf("audio/*")) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AudioFile, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (overlayAudioUri != null) "Audio Added" else "Add Audio/Music")
                        }
                    }
                }
            }

            if (selectedVideos.isNotEmpty()) {
                item {
                    StudioCard {
                        Text("Source Clip Preview", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        VideoPreviewPlayer(uri = selectedVideos.first())
                    }
                }
            }

            item {
                StudioCard {
                    Text("Trim First Clip (Seconds, 0 = Full)", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = trimStartSec,
                            onValueChange = { trimStartSec = it.filter(Char::isDigit) },
                            label = { Text("Start (s)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = trimEndSec,
                            onValueChange = { trimEndSec = it.filter(Char::isDigit) },
                            label = { Text("End (s)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Rotate", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0f, 90f, 180f, 270f).forEach { deg ->
                            FilterChip(selected = rotation == deg, onClick = { rotation = deg }, label = { Text("${deg.toInt()}°") })
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Speed Adjustment", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { sp ->
                            FilterChip(selected = speed == sp, onClick = { speed = sp }, label = { Text("${sp}x") })
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Export Quality", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("480p", "720p", "1080p").forEach { q ->
                            FilterChip(selected = quality == q, onClick = { quality = q }, label = { Text(q) })
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Crop to 9:16 Vertical (Shorts)", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = crop9x16, onCheckedChange = { crop9x16 = it })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mute Original Video Audio", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = removeAudio, onCheckedChange = { removeAudio = it })
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = overlayText,
                        onValueChange = { overlayText = it },
                        label = { Text("Burn-In Text / Subtitle Overlay (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    if (isProcessing) {
                        LinearProgressIndicator(
                            progress = { progress / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Processing with Media3 Transformer ($progress%)...", style = MaterialTheme.typography.labelMedium)
                    } else {
                        Button(
                            onClick = {
                                val targetH = when (quality) {
                                    "1080p" -> 1080
                                    "480p" -> 480
                                    else -> 720
                                }
                                onExportVideo(
                                    title,
                                    if (crop9x16) AssetType.SHORT else AssetType.VIDEO,
                                    VideoEditConfig(
                                        sourceUris = selectedVideos,
                                        trimStartMs = (trimStartSec.toLongOrNull() ?: 0L) * 1000L,
                                        trimEndMs = (trimEndSec.toLongOrNull() ?: 0L) * 1000L,
                                        cropToShorts9x16 = crop9x16,
                                        rotationDegrees = rotation,
                                        speedMultiplier = speed,
                                        targetHeight = targetH,
                                        removeOriginalAudio = removeAudio,
                                        overlayAudioUri = overlayAudioUri,
                                        burnCaptionText = overlayText
                                    )
                                )
                            },
                            enabled = selectedVideos.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_export_button")
                        ) {
                            Icon(Icons.Default.VideoSettings, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Render & Export MP4")
                        }
                    }
                }
            }

            exportedFile?.let { file ->
                if (file.exists()) {
                    item {
                        StudioCard(accentBorder = true) {
                            Text("Latest Exported Video", style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                            Spacer(modifier = Modifier.height(8.dp))
                            VideoPreviewPlayer(uri = Uri.fromFile(file))
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(onClick = { onExportToGallery(file) }, modifier = Modifier.fillMaxWidth()) {
                                Text("Save Copy to Movies/HURCreatorAI")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LongToShortsScreen(
    suggestions: List<ShortSegmentSuggestion>,
    isProcessing: Boolean,
    progress: Int,
    onBack: () -> Unit,
    onAnalyzeSegments: (Uri?, String, Int) -> Unit,
    onExportShort: (title: String, AssetType, VideoEditConfig) -> Unit
) {
    var longVideoUri by remember { mutableStateOf<Uri?>(null) }
    var transcript by remember { mutableStateOf("") }
    var targetSec by remember { mutableIntStateOf(30) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        longVideoUri = uri
    }

    Scaffold(
        topBar = { StudioTopBar("Long Video to Shorts", "Auto 9:16 Slice & Captions", onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                StudioCard {
                    Button(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shorts_pick_video_button")
                    ) {
                        Icon(Icons.Default.VideoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (longVideoUri != null) "Long Video Loaded" else "Upload Long Video")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Target Short Duration", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 45, 60).forEach { sec ->
                            FilterChip(selected = targetSec == sec, onClick = { targetSec = sec }, label = { Text("${sec}s") })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = transcript,
                        onValueChange = { transcript = it },
                        label = { Text("Transcript / Key Hooks (Optional)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onAnalyzeSegments(longVideoUri, transcript, targetSec) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shorts_detect_button")
                    ) {
                        Icon(Icons.Default.ContentCut, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Detect ${targetSec}s Viral Moments")
                    }
                }
            }

            if (isProcessing) {
                item {
                    StudioCard {
                        LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Exporting 9:16 Short ($progress%)...", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            items(suggestions) { seg ->
                StudioCard(accentBorder = true) {
                    Text("${seg.title} • ${seg.startMs / 1000}s - ${seg.endMs / 1000}s", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(seg.hookLine, style = MaterialTheme.typography.titleSmall, color = NeonPurple)
                    Text(seg.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (longVideoUri != null) {
                                onExportShort(
                                    seg.title,
                                    AssetType.SHORT,
                                    VideoEditConfig(
                                        sourceUris = listOf(longVideoUri!!),
                                        trimStartMs = seg.startMs,
                                        trimEndMs = seg.endMs,
                                        cropToShorts9x16 = true,
                                        targetHeight = 1080,
                                        burnCaptionText = seg.hookLine.take(64),
                                        captionStyle = CaptionStylePreset.VIRAL_YELLOW
                                    )
                                )
                            }
                        },
                        enabled = longVideoUri != null && !isProcessing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (longVideoUri != null) "Export 9:16 Short MP4" else "Upload Video Above to Export")
                    }
                }
            }
        }
    }
}
