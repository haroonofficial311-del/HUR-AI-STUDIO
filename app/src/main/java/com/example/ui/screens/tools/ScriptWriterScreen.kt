package com.example.ui.screens.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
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
import com.example.data.ai.AiScriptResult
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioLoadingPanel
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScriptWriterScreen(
    defaultPlatform: String,
    defaultLanguage: String,
    isBusy: Boolean,
    result: AiScriptResult?,
    onBack: () -> Unit,
    onGenerate: (topic: String, platform: String, category: String, language: String, durationSec: Int) -> Unit,
    onSaveToLibrary: (title: String, content: String) -> Unit,
    onShare: (String) -> Unit
) {
    var topic by remember { mutableStateOf("") }
    var platform by remember(defaultPlatform) { mutableStateOf(defaultPlatform) }
    var category by remember { mutableStateOf("Viral Short-Form") }
    var language by remember(defaultLanguage) { mutableStateOf(defaultLanguage) }
    var durationSec by remember { mutableFloatStateOf(45f) }

    val platforms = listOf("YouTube", "YouTube Shorts", "TikTok", "Instagram Reels", "Facebook Reels")
    val categories = listOf(
        "Viral Short-Form", "Horror Stories", "Quiz Videos",
        "Facts", "Educational", "Storytelling"
    )
    val languages = listOf("English", "Urdu", "Hindi", "Arabic", "Spanish")

    Scaffold(
        topBar = { StudioTopBar("AI Script Writer", "Hooks, Scripts, Endings & CTAs", onBack) }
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
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Video Topic or Idea") },
                        placeholder = { Text("e.g., 5 Hidden Android Features for Creators") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("script_topic_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Platform", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        platforms.forEach { p ->
                            FilterChip(selected = platform == p, onClick = { platform = p }, label = { Text(p) })
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Content Style", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        categories.forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Language", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        languages.forEach { l ->
                            FilterChip(selected = language == l, onClick = { language = l }, label = { Text(l) })
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Target Duration: ${durationSec.toInt()} seconds", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = durationSec,
                        onValueChange = { durationSec = it },
                        valueRange = 15f..180f,
                        steps = 10
                    )

                    Button(
                        onClick = { onGenerate(topic, platform, category, language, durationSec.toInt()) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_script_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Complete Script")
                    }
                }
            }

            if (isBusy) {
                item { StudioLoadingPanel("Structuring hook, beats, ending & CTA...") }
            }

            result?.let { script ->
                item {
                    StudioCard(accentBorder = true) {
                        Text(script.title, style = MaterialTheme.typography.titleLarge, color = ElectricBlue)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("HOOK", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                        Text(script.hook, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("FULL SCRIPT", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                        Text(script.body, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("ENDING & CALL TO ACTION", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                        Text("${script.ending}\n${script.callToAction}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onSaveToLibrary(script.title, script.fullScript) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_script_button")
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save")
                            }
                            OutlinedButton(
                                onClick = { onShare(script.fullScript) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }
        }
    }
}
