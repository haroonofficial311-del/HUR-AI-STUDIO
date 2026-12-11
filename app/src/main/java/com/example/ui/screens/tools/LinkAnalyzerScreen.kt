package com.example.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ai.AiLinkAnalysisResult
import com.example.media.FetchedVideoLinkInfo
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioLoadingPanel
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple

@Composable
fun LinkAnalyzerScreen(
    isBusy: Boolean,
    fetchedInfo: FetchedVideoLinkInfo?,
    analysis: AiLinkAnalysisResult?,
    onBack: () -> Unit,
    onAnalyze: (url: String, manualTranscript: String) -> Unit,
    onSaveScript: (title: String, content: String) -> Unit
) {
    val context = LocalContext.current
    var urlInput by remember { mutableStateOf("") }
    var manualTranscript by remember { mutableStateOf("") }

    val transcriptPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { text ->
                manualTranscript = text
            }
        }
    }

    Scaffold(
        topBar = { StudioTopBar("Video Link Analyzer", "Public Metadata, Captions & Remix Script", onBack) }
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
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("Paste YouTube or Video URL") },
                        placeholder = { Text("https://www.youtube.com/watch?v=...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("link_url_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = manualTranscript,
                        onValueChange = { manualTranscript = it },
                        label = { Text("Manual Transcript / Notes (if link restricts captions)") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("link_transcript_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { transcriptPicker.launch(arrayOf("text/*", "application/x-subrip")) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FileOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import .TXT/.SRT")
                        }
                        Button(
                            onClick = { onAnalyze(urlInput, manualTranscript) },
                            enabled = !isBusy,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("analyze_link_button")
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Analyze")
                        }
                    }
                }
            }

            if (isBusy) {
                item { StudioLoadingPanel("Fetching public video metadata & analyzing structure...") }
            }

            fetchedInfo?.let { info ->
                item {
                    StudioCard {
                        if (info.thumbnailUrl.isNotBlank()) {
                            AsyncImage(
                                model = info.thumbnailUrl,
                                contentDescription = info.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        Text(info.title, style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                        Text("Creator: ${info.authorName}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(info.statusNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (info.extractedTranscript.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Extracted Public Captions:", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                            Text(info.extractedTranscript.take(400), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            analysis?.let { res ->
                item {
                    StudioCard(accentBorder = true) {
                        Text("Summary", style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                        Text(res.summary, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Important Points", style = MaterialTheme.typography.titleSmall, color = NeonPurple)
                        res.keyPoints.forEach { pt -> Text("• $pt", style = MaterialTheme.typography.bodySmall) }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Topics: ${res.topics.joinToString(", ")}", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Scene Descriptions", style = MaterialTheme.typography.titleSmall, color = NeonPurple)
                        res.sceneDescriptions.forEach { sc -> Text("• $sc", style = MaterialTheme.typography.bodySmall) }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Original Remix Script", style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
                        Text(res.originalScript, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onSaveScript(fetchedInfo?.title ?: "Analyzed Video Script", res.originalScript) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Original Script to Library")
                        }
                    }
                }
            }
        }
    }
}
