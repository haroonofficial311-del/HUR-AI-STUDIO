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
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AssetType
import com.example.media.CaptionCue
import com.example.media.CaptionStylePreset
import com.example.media.SrtEngine
import com.example.media.VideoEditConfig
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutoCaptionsScreen(
    cues: List<CaptionCue>,
    isVideoProcessing: Boolean,
    videoProgress: Int,
    onBack: () -> Unit,
    onGenerateCues: (text: String, durationSec: Int) -> Unit,
    onUpdateCue: (index: Int, newText: String) -> Unit,
    onExportSrt: (title: String) -> Unit,
    onBurnIntoVideo: (title: String, AssetType, VideoEditConfig) -> Unit
) {
    var scriptInput by remember { mutableStateOf("") }
    var durationSec by remember { mutableFloatStateOf(30f) }
    var selectedStyle by remember { mutableStateOf(CaptionStylePreset.NEON_BOX) }
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        selectedVideoUri = uri
    }

    Scaffold(
        topBar = { StudioTopBar("Auto Captions & Subtitles", "Urdu / English SRT & Video Burn-In", onBack) }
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
                        value = scriptInput,
                        onValueChange = { scriptInput = it },
                        label = { Text("Speech / Transcript (English or اردو)") },
                        placeholder = { Text("Paste dialogue or script sentences to auto-timestamp...") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("captions_script_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Target Audio Duration: ${durationSec.toInt()}s", style = MaterialTheme.typography.bodySmall)
                    Slider(value = durationSec, onValueChange = { durationSec = it }, valueRange = 10f..180f)

                    Text("Caption Visual Style", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CaptionStylePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = selectedStyle == preset,
                                onClick = { selectedStyle = preset },
                                label = { Text(preset.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onGenerateCues(scriptInput, durationSec.toInt()) },
                        enabled = scriptInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_captions_button")
                    ) {
                        Icon(Icons.Default.ClosedCaption, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Timestamped Captions")
                    }
                }
            }

            items(cues, key = { it.index }) { cue ->
                StudioCard {
                    Text(
                        text = "#${cue.index}  ${SrtEngine.formatSrtTime(cue.startMs)} --> ${SrtEngine.formatSrtTime(cue.endMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = cue.text,
                        onValueChange = { onUpdateCue(cue.index, it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (cues.isNotEmpty()) {
                item {
                    StudioCard(accentBorder = true) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onExportSrt("Studio Subtitles") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_srt_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export .SRT")
                            }
                            OutlinedButton(
                                onClick = {
                                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.VideoFile, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (selectedVideoUri != null) "Video Ready" else "Pick Video")
                            }
                        }

                        if (selectedVideoUri != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            if (isVideoProcessing) {
                                LinearProgressIndicator(
                                    progress = { videoProgress / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("Burning captions ($videoProgress%)...", style = MaterialTheme.typography.labelSmall)
                            } else {
                                Button(
                                    onClick = {
                                        val firstLine = cues.joinToString(" • ") { it.text }.take(90)
                                        onBurnIntoVideo(
                                            "Captioned Video",
                                            AssetType.VIDEO,
                                            VideoEditConfig(
                                                sourceUris = listOf(selectedVideoUri!!),
                                                burnCaptionText = firstLine,
                                                captionStyle = selectedStyle
                                            )
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Burn Subtitles into Video (Media3)")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
