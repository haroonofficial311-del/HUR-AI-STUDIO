package com.example.ui.screens.tools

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
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ai.RepurposePackageResult
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioLoadingPanel
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple

@Composable
fun RepurposerScreen(
    isBusy: Boolean,
    result: RepurposePackageResult?,
    onBack: () -> Unit,
    onRepurpose: (script: String, niche: String) -> Unit,
    onSave: (title: String, content: String) -> Unit,
    onShare: (String) -> Unit
) {
    var sourceScript by remember { mutableStateOf("") }
    var niche by remember { mutableStateOf("Tech & Mobile Creators") }

    Scaffold(
        topBar = { StudioTopBar("AI Content Repurposer", "1 Script -> Multi-Platform Kit", onBack) }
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
                        value = niche,
                        onValueChange = { niche = it },
                        label = { Text("Channel Niche") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = sourceScript,
                        onValueChange = { sourceScript = it },
                        label = { Text("Paste Original Video Script or Idea") },
                        minLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("repurpose_script_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onRepurpose(sourceScript, niche) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("repurpose_generate_button")
                    ) {
                        Icon(Icons.Default.Repeat, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Repurpose Content")
                    }
                }
            }

            if (isBusy) {
                item { StudioLoadingPanel("Building Shorts scripts, captions, hashtags & thumbnail ideas...") }
            }

            result?.let { pkg ->
                item {
                    val fullText = buildString {
                        append("YOUTUBE TITLE:\n${pkg.youtubeTitle}\n\n")
                        append("YOUTUBE DESCRIPTION:\n${pkg.youtubeDescription}\n\n")
                        append("SHORTS SCRIPTS:\n${pkg.shortsScripts.joinToString("\n\n")}\n\n")
                        append("TIKTOK CAPTION:\n${pkg.tiktokCaption}\n\n")
                        append("INSTAGRAM CAPTION:\n${pkg.instagramCaption}\n\n")
                        append("FACEBOOK POST:\n${pkg.facebookPost}\n\n")
                        append("HASHTAGS:\n${pkg.hashtags.joinToString(" ")}\n\n")
                        append("THUMBNAIL IDEAS:\n${pkg.thumbnailIdeas.joinToString("\n- ", "- ")}")
                    }
                    StudioCard(accentBorder = true) {
                        Text("Shorts Scripts", style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
                        Spacer(modifier = Modifier.height(6.dp))
                        pkg.shortsScripts.forEach { s ->
                            Text("• $s", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Titles & Platform Captions", style = MaterialTheme.typography.titleMedium, color = NeonPurple)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("YouTube: ${pkg.youtubeTitle}", style = MaterialTheme.typography.bodySmall)
                        Text("TikTok: ${pkg.tiktokCaption}", style = MaterialTheme.typography.bodySmall)
                        Text("Instagram: ${pkg.instagramCaption}", style = MaterialTheme.typography.bodySmall)
                        Text("Facebook: ${pkg.facebookPost}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Hashtags: ${pkg.hashtags.joinToString(" ")}", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Thumbnail Ideas", style = MaterialTheme.typography.titleSmall)
                        pkg.thumbnailIdeas.forEach { idea ->
                            Text("• $idea", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onSave("Repurposed Kit ($niche)", fullText) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save")
                            }
                            OutlinedButton(
                                onClick = { onShare(fullText) },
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
