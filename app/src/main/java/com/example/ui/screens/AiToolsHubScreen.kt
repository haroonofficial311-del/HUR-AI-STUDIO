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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewCarousel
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
fun AiToolsHubScreen(
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_tools_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("AI Studio Tools", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Analyze video links, repurpose scripts, find trends, build storyboards, check quality, and automate workflows.",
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
                        title = "Link Analyzer",
                        subtitle = "Fetch YouTube info, captions & remix script",
                        badge = "HTTP + AI",
                        icon = Icons.Default.Link,
                        accentColor = ElectricBlue,
                        testTag = "tile_link_analyzer",
                        onClick = { onNavigate(StudioRoutes.LINK_ANALYZER) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "AI Repurposer",
                        subtitle = "1 script -> 3 Shorts, captions, tags & hooks",
                        badge = "Sample AI",
                        icon = Icons.Default.Repeat,
                        accentColor = NeonPurple,
                        testTag = "tile_repurposer",
                        onClick = { onNavigate(StudioRoutes.REPURPOSER) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "Viral Trend Finder",
                        subtitle = "USA, UK & Canada content ideas & keywords",
                        badge = "Sample AI",
                        icon = Icons.Default.TrendingUp,
                        accentColor = AmberPulse,
                        testTag = "tile_trend_finder",
                        onClick = { onNavigate(StudioRoutes.TREND_FINDER) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "Storyboard Studio",
                        subtitle = "Sequential scenes, image & video prompts",
                        badge = "Sample AI",
                        icon = Icons.Default.ViewCarousel,
                        accentColor = ElectricBlue,
                        testTag = "tile_storyboard",
                        onClick = { onNavigate(StudioRoutes.STORYBOARD) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "Character Vault",
                        subtitle = "Save character traits & reuse across scenes",
                        badge = "On-Device",
                        icon = Icons.Default.Face,
                        accentColor = NeonPurple,
                        testTag = "tile_characters",
                        onClick = { onNavigate(StudioRoutes.CHARACTERS) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "Quality Checker",
                        subtitle = "Inspect real resolution, bitrate, audio & captions",
                        badge = "Inspector",
                        icon = Icons.Default.Verified,
                        accentColor = EmeraldGlow,
                        testTag = "tile_quality_checker",
                        onClick = { onNavigate(StudioRoutes.QUALITY_CHECKER) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolTileCard(
                        title = "Automation Agent",
                        subtitle = "Idea -> full production pack with approval gate",
                        badge = "Workflow",
                        icon = Icons.Default.RocketLaunch,
                        accentColor = NeonPurple,
                        testTag = "tile_automation_agent",
                        onClick = { onNavigate(StudioRoutes.AUTOMATION_AGENT) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolTileCard(
                        title = "Content Planner",
                        subtitle = "Daily ideas, calendar, drafts & reminders",
                        badge = "On-Device",
                        icon = Icons.Default.CalendarMonth,
                        accentColor = ElectricBlue,
                        testTag = "tile_content_planner",
                        onClick = { onNavigate(StudioRoutes.CONTENT_PLANNER) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
