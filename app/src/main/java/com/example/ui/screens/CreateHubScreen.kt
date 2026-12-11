package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.ToolTileCard
import com.example.ui.navigation.StudioRoutes
import com.example.ui.theme.AmberPulse
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.NeonPurple

@Composable
fun CreateHubScreen(
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("create_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Create Studio", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Produce scripts, voiceovers, thumbnails, captions, Shorts, and edited videos directly on your phone.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item { FirebaseNoticeBanner() }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "AI Script Writer",
                        subtitle = "YouTube, TikTok, Reels, Horror, Quiz & Urdu/EN",
                        badge = "Sample AI",
                        icon = Icons.Default.Description,
                        accentColor = NeonPurple,
                        testTag = "tile_script_writer",
                        onClick = { onNavigate(StudioRoutes.SCRIPT_WRITER) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "Thumbnail Maker",
                        subtitle = "16:9 & 9:16 Canvas studio with PNG export",
                        badge = "On-Device",
                        icon = Icons.Default.Image,
                        accentColor = ElectricBlue,
                        testTag = "tile_thumbnail_maker",
                        onClick = { onNavigate(StudioRoutes.THUMBNAIL_MAKER) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "AI Voice Studio",
                        subtitle = "Multi-voice TTS preview & WAV audio export",
                        badge = "On-Device",
                        icon = Icons.Default.GraphicEq,
                        accentColor = EmeraldGlow,
                        testTag = "tile_voice_studio",
                        onClick = { onNavigate(StudioRoutes.VOICE_STUDIO) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "Auto Captions",
                        subtitle = "Urdu & English SRT editor + video burn-in",
                        badge = "On-Device",
                        icon = Icons.Default.ClosedCaption,
                        accentColor = AmberPulse,
                        testTag = "tile_auto_captions",
                        onClick = { onNavigate(StudioRoutes.AUTO_CAPTIONS) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "AI Video Editor",
                        subtitle = "Trim, Merge, 9:16 Crop, Speed, Audio Mix",
                        badge = "Media3",
                        icon = Icons.Default.VideoSettings,
                        accentColor = ElectricBlue,
                        testTag = "tile_video_editor",
                        onClick = { onNavigate(StudioRoutes.VIDEO_EDITOR) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "Long to Shorts",
                        subtitle = "Auto-slice 15/30/45/60s vertical clips",
                        badge = "Media3",
                        icon = Icons.Default.ContentCut,
                        accentColor = NeonPurple,
                        testTag = "tile_long_to_shorts",
                        onClick = { onNavigate(StudioRoutes.LONG_TO_SHORTS) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "AI Image Studio",
                        subtitle = "Style presets, variations & character prompts",
                        badge = "Sample AI",
                        icon = Icons.Default.Brush,
                        accentColor = NeonPurple,
                        testTag = "tile_image_gen",
                        onClick = { onNavigate(StudioRoutes.IMAGE_GEN) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "AI Video Studio",
                        subtitle = "Scene prompts & local image-to-MP4 compiler",
                        badge = "Hybrid",
                        icon = Icons.Default.MovieCreation,
                        accentColor = EmeraldGlow,
                        testTag = "tile_video_gen",
                        onClick = { onNavigate(StudioRoutes.VIDEO_GEN) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
