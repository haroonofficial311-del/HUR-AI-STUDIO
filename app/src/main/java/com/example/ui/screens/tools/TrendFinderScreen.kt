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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import com.example.data.ai.TrendConcept
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioLoadingPanel
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.AmberPulse
import com.example.ui.theme.ElectricBlue

@Composable
fun TrendFinderScreen(
    isBusy: Boolean,
    trends: List<TrendConcept>,
    onBack: () -> Unit,
    onFindTrends: (region: String, niche: String) -> Unit,
    onAddToPlanner: (TrendConcept) -> Unit
) {
    var region by remember { mutableStateOf("USA") }
    var niche by remember { mutableStateOf("AI & Mobile Tech") }

    Scaffold(
        topBar = { StudioTopBar("Viral Trend Finder", "USA, UK & Canada Concept Studio", onBack) }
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
                    Text("Target Audience Region", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("USA", "UK", "Canada").forEach { r ->
                            FilterChip(
                                selected = region == r,
                                onClick = { region = r },
                                label = { Text(r) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = niche,
                        onValueChange = { niche = it },
                        label = { Text("Content Niche / Topic") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trend_niche_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onFindTrends(region, niche) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("find_trends_button")
                    ) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Discover Content Concepts")
                    }
                }
            }

            if (isBusy) {
                item { StudioLoadingPanel("Generating regional content angles & keywords...") }
            }

            items(trends) { trend ->
                StudioCard(accentBorder = true) {
                    Text("${trend.region} • ${trend.formatSuggestion}", style = MaterialTheme.typography.labelSmall, color = AmberPulse)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(trend.topicTitle, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(trend.angle, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Keywords: ${trend.keywords.joinToString(", ")}", style = MaterialTheme.typography.labelMedium, color = ElectricBlue)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(trend.sourceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(onClick = { onAddToPlanner(trend) }) {
                        Text("Save Idea to Content Planner")
                    }
                }
            }
        }
    }
}
