package com.example.ui.screens.tools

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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.media.VoiceTtsEngine
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceStudioScreen(
    ttsEngine: VoiceTtsEngine,
    isBusy: Boolean,
    lastVoiceFile: File?,
    onBack: () -> Unit,
    onExportWav: (title: String, text: String, language: String, voiceId: String?, pitch: Float, speed: Float) -> Unit,
    onShareFile: (File) -> Unit
) {
    val isReady by ttsEngine.isReady.collectAsStateWithLifecycle()
    val isSpeaking by ttsEngine.isSpeaking.collectAsStateWithLifecycle()
    val voices by ttsEngine.voices.collectAsStateWithLifecycle()
    val statusMsg by ttsEngine.statusMessage.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("Studio Voiceover") }
    var text by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("English") }
    var selectedVoiceId by remember { mutableStateOf<String?>(null) }
    var pitch by remember { mutableFloatStateOf(1.0f) }
    var speed by remember { mutableFloatStateOf(1.0f) }

    Scaffold(
        topBar = { StudioTopBar("AI Voice Studio", "Android TTS Voices & WAV Export", onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                StudioCard(accentBorder = true) {
                    Text(statusMsg, style = MaterialTheme.typography.labelMedium, color = if (isReady) EmeraldGlow else ElectricBlue)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Uses genuine installed Android Text-to-Speech voices offline for free—preview live and export WAV audio for your Video Editor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                StudioCard {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Voiceover Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("Voiceover Script Text") },
                        placeholder = { Text("Type or paste your narration here...") },
                        minLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("voice_text_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Language", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("English", "English (UK)", "Urdu", "Hindi", "Arabic", "Spanish").forEach { lang ->
                            FilterChip(
                                selected = selectedLang == lang,
                                onClick = {
                                    selectedLang = lang
                                    selectedVoiceId = null
                                },
                                label = { Text(lang) }
                            )
                        }
                    }

                    if (voices.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Installed Device Voices", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedVoiceId == null,
                                onClick = { selectedVoiceId = null },
                                label = { Text("Auto Default") }
                            )
                            voices.take(8).forEach { v ->
                                FilterChip(
                                    selected = selectedVoiceId == v.id,
                                    onClick = { selectedVoiceId = v.id },
                                    label = { Text("${v.displayName} (${v.qualityLabel})") }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Pitch: ${String.format("%.2f", pitch)}x", style = MaterialTheme.typography.bodySmall)
                    Slider(value = pitch, onValueChange = { pitch = it }, valueRange = 0.6f..1.5f)
                    Text("Speed: ${String.format("%.2f", speed)}x", style = MaterialTheme.typography.bodySmall)
                    Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.6f..1.8f)

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                if (isSpeaking) {
                                    ttsEngine.stop()
                                } else {
                                    ttsEngine.applyConfig(selectedLang, selectedVoiceId, pitch, speed)
                                    ttsEngine.speakPreview(text)
                                }
                            },
                            enabled = isReady && text.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_preview_button")
                        ) {
                            Icon(if (isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSpeaking) "Stop" else "Preview")
                        }
                        Button(
                            onClick = { onExportWav(title, text, selectedLang, selectedVoiceId, pitch, speed) },
                            enabled = isReady && !isBusy && text.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_export_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isBusy) "Saving..." else "Export WAV")
                        }
                    }
                }
            }

            lastVoiceFile?.let { wav ->
                if (wav.exists()) {
                    item {
                        StudioCard {
                            Text("Latest WAV Ready: ${wav.name}", style = MaterialTheme.typography.titleSmall, color = EmeraldGlow)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = { onShareFile(wav) }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share Voiceover File")
                            }
                        }
                    }
                }
            }
        }
    }
}
