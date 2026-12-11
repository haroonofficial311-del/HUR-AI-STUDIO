package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ContentPlanEntity
import com.example.data.local.CreatorAssetEntity
import com.example.data.preferences.StudioSettings
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.components.ToolTileCard
import com.example.ui.navigation.StudioRoutes
import com.example.ui.theme.AmberPulse
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.NeonPurple

@Composable
fun HomeScreen(
    settings: StudioSettings,
    recentAssets: List<CreatorAssetEntity>,
    upcomingPlans: List<ContentPlanEntity>,
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_studio_hero_1796979637500),
                    contentDescription = "HUR Creator AI Studio Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x66050814),
                                    Color(0xE6050814)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ElectricBlue.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "MOBILE STUDIO • ${settings.creatorName.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlue
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onNavigate(StudioRoutes.AUTOMATION_AGENT) },
                            modifier = Modifier.testTag("home_launch_agent_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonPurple,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Launch AI Automation Agent")
                        }
                    }
                }
            }
        }

        item {
            FirebaseNoticeBanner()
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Production Studios",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = { onNavigate(StudioRoutes.CREATE) }) {
                    Text("See all")
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "Script Writer",
                        subtitle = "Hooks, Shorts & Urdu/EN",
                        badge = "AI Sample",
                        icon = Icons.Default.Description,
                        accentColor = NeonPurple,
                        testTag = "quick_script_writer",
                        onClick = { onNavigate(StudioRoutes.SCRIPT_WRITER) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "Thumbnail Studio",
                        subtitle = "16:9 & 9:16 PNG export",
                        badge = "Offline",
                        icon = Icons.Default.Image,
                        accentColor = ElectricBlue,
                        testTag = "quick_thumbnail",
                        onClick = { onNavigate(StudioRoutes.THUMBNAIL_MAKER) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "Voice Studio",
                        subtitle = "Multi-voice TTS to WAV",
                        badge = "Offline",
                        icon = Icons.Default.GraphicEq,
                        accentColor = EmeraldGlow,
                        testTag = "quick_voice",
                        onClick = { onNavigate(StudioRoutes.VOICE_STUDIO) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "Video Editor",
                        subtitle = "Trim, Crop 9:16 & Export",
                        badge = "Media3",
                        icon = Icons.Default.VideoSettings,
                        accentColor = AmberPulse,
                        testTag = "quick_video_editor",
                        onClick = { onNavigate(StudioRoutes.VIDEO_EDITOR) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "Long to Shorts",
                        subtitle = "15–60s auto 9:16 clips",
                        badge = "Media3",
                        icon = Icons.Default.ContentCut,
                        accentColor = ElectricBlue,
                        testTag = "quick_shorts",
                        onClick = { onNavigate(StudioRoutes.LONG_TO_SHORTS) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "Auto Captions",
                        subtitle = "SRT & burned subtitles",
                        badge = "UR / EN",
                        icon = Icons.Default.ClosedCaption,
                        accentColor = NeonPurple,
                        testTag = "quick_captions",
                        onClick = { onNavigate(StudioRoutes.AUTO_CAPTIONS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Content Planner & Reminders", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { onNavigate(StudioRoutes.CONTENT_PLANNER) }) {
                    Text("Open Planner")
                }
            }
        }

        item {
            if (upcomingPlans.isEmpty()) {
                StudioCard(onClick = { onNavigate(StudioRoutes.CONTENT_PLANNER) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Plan your next upload", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Tap to schedule daily ideas, drafts, and upload reminders.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(upcomingPlans.take(5), key = { it.id }) { plan ->
                        StudioCard(
                            modifier = Modifier.width(220.dp),
                            onClick = { onNavigate(StudioRoutes.CONTENT_PLANNER) }
                        ) {
                            Text(
                                text = "${plan.platform} • ${plan.status}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = plan.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${plan.scheduledDateLabel} ${plan.reminderTimeLabel}".trim(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Studio Exports", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { onNavigate(StudioRoutes.PROJECTS) }) {
                    Text("Library (${recentAssets.size})")
                }
            }
        }

        if (recentAssets.isEmpty()) {
            item {
                StudioCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.SmartToy,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Your generated scripts, thumbnails, voiceovers, Shorts, and edited videos will appear here automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(recentAssets.take(4), key = { it.id }) { asset ->
                StudioCard(onClick = { onNavigate(StudioRoutes.PROJECTS) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = asset.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${asset.type} • ${asset.metadataSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = asset.aspectRatio,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
