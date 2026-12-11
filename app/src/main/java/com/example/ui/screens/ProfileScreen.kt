package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.preferences.StudioSettings
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.ThemeMode

@Composable
fun ProfileScreen(
    settings: StudioSettings,
    assetCount: Int,
    characterCount: Int,
    planCount: Int,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetCreatorName: (String) -> Unit,
    onSetPlatform: (String) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetExportQuality: (String) -> Unit
) {
    var nameDraft by remember(settings.creatorName) { mutableStateOf(settings.creatorName) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Creator Profile & Studio", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Zero-budget mobile studio preferences stored locally on your device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            StudioCard(accentBorder = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = ElectricBlue)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Studio Stats", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatColumn("Library", assetCount.toString())
                    StatColumn("Characters", characterCount.toString())
                    StatColumn("Plans", planCount.toString())
                }
            }
        }

        item {
            StudioCard {
                Text("Creator Identity", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("Creator / Channel Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onSetCreatorName(nameDraft) },
                    modifier = Modifier.testTag("save_creator_name_button")
                ) {
                    Text("Save Profile Name")
                }
            }
        }

        item {
            StudioCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = ElectricBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Studio Theme", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            modifier = Modifier.testTag("theme_chip_${mode.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Default Export Resolution", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("480p", "720p", "1080p").forEach { q ->
                        FilterChip(
                            selected = settings.exportQuality == q,
                            onClick = { onSetExportQuality(q) },
                            label = { Text(q) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Default Script / Voice Language", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("English", "Urdu", "Hindi", "Arabic").forEach { lang ->
                        FilterChip(
                            selected = settings.defaultLanguage == lang,
                            onClick = { onSetLanguage(lang) },
                            label = { Text(lang) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Primary Platform", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("YouTube Shorts", "YouTube", "TikTok", "Reels").forEach { plat ->
                        FilterChip(
                            selected = settings.defaultPlatform == plat,
                            onClick = { onSetPlatform(plat) },
                            label = { Text(plat) }
                        )
                    }
                }
            }
        }

        item {
            FirebaseNoticeBanner()
        }

        item {
            StudioCard {
                Text("Engine Transparency Status", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                EngineRow("On-Device Media3 Video Editor & Shorts", "Active (Free)", true)
                EngineRow("On-Device Android TTS Voice & WAV Export", "Active (Free)", true)
                EngineRow("On-Device Canvas Thumbnail Maker", "Active (Free)", true)
                EngineRow("On-Device SRT Captions & Quality Inspector", "Active (Free)", true)
                EngineRow("Room Local Creator Library & Planner", "Active (Free)", true)
                EngineRow("Public Link oEmbed & Caption Fetcher", "Active (Public Links)", true)
                EngineRow("Cloud Gemini Generative AI", "Sample Mode (Requires Firebase)", false)
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = ElectricBlue)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EngineRow(name: String, status: String, active: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.Info,
                contentDescription = null,
                tint = if (active) EmeraldGlow else ElectricBlue
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(name, style = MaterialTheme.typography.bodySmall)
        }
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) EmeraldGlow else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
