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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ai.AutomationPackage
import com.example.data.local.AutomationWorkflowEntity
import com.example.data.local.CharacterEntity
import com.example.data.local.ContentPlanEntity
import com.example.data.local.PlanStatus
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioLoadingPanel
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.AmberPulse
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.NeonPurple

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutomationAgentScreen(
    isBusy: Boolean,
    characters: List<CharacterEntity>,
    pendingPackage: AutomationPackage?,
    savedWorkflows: List<AutomationWorkflowEntity>,
    onBack: () -> Unit,
    onPrepare: (idea: String, platform: String, language: String, characterId: Long?) -> Unit,
    onApprove: () -> Unit,
    onDiscard: () -> Unit,
    onDeleteWorkflow: (Long) -> Unit
) {
    var idea by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf("YouTube Shorts") }
    var language by remember { mutableStateOf("English") }
    var selectedCharId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = { StudioTopBar("AI Automation Agent", "End-to-End Pack with Approval Gate", onBack) }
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
                        value = idea,
                        onValueChange = { idea = it },
                        label = { Text("Enter One Video Idea") },
                        placeholder = { Text("e.g., How to edit viral Shorts on an Android phone") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("agent_idea_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("YouTube Shorts", "YouTube", "TikTok", "Instagram Reels").forEach { p ->
                            FilterChip(selected = platform == p, onClick = { platform = p }, label = { Text(p) })
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("English", "Urdu").forEach { l ->
                            FilterChip(selected = language == l, onClick = { language = l }, label = { Text(l) })
                        }
                    }
                    if (characters.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = selectedCharId == null, onClick = { selectedCharId = null }, label = { Text("No Character") })
                            characters.forEach { c ->
                                FilterChip(selected = selectedCharId == c.id, onClick = { selectedCharId = c.id }, label = { Text(c.name) })
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onPrepare(idea, platform, language, selectedCharId) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("agent_prepare_button")
                    ) {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Prepare Production Workflow")
                    }
                }
            }

            if (isBusy) {
                item { StudioLoadingPanel("Preparing script, scenes, prompts, voiceover & captions...") }
            }

            pendingPackage?.let { pkg ->
                item {
                    StudioCard(accentBorder = true) {
                        Text("APPROVAL REQUIRED", style = MaterialTheme.typography.labelSmall, color = AmberPulse)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(pkg.idea, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("1. Script Preview:", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        Text(pkg.script.take(360), style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("2. Scenes (${pkg.sceneDescriptions.size}):", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        pkg.sceneDescriptions.take(2).forEach { s ->
                            Text("• $s", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("3. Voiceover & Captions Ready", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        Text(pkg.voiceoverText.take(200), style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("4. Titles & Hashtags:", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        Text("${pkg.titles.firstOrNull().orEmpty()}\n${pkg.hashtags.joinToString(" ")}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onApprove,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGlow),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("agent_approve_button")
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Approve & Save")
                            }
                            OutlinedButton(
                                onClick = onDiscard,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Discard")
                            }
                        }
                    }
                }
            }

            if (savedWorkflows.isNotEmpty()) {
                item {
                    Text("Approved Studio Workflows", style = MaterialTheme.typography.titleMedium)
                }
                items(savedWorkflows, key = { it.id }) { wf ->
                    StudioCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                                Text("${wf.platform} • ${wf.statusLabel}", style = MaterialTheme.typography.labelSmall, color = EmeraldGlow)
                                Text(wf.idea, style = MaterialTheme.typography.titleSmall)
                            }
                            IconButton(onClick = { onDeleteWorkflow(wf.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete workflow")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContentPlannerScreen(
    plans: List<ContentPlanEntity>,
    onBack: () -> Unit,
    onAddPlan: (title: String, platform: String, category: String, dateLabel: String, reminderLabel: String, notes: String) -> Unit,
    onCycleStatus: (ContentPlanEntity) -> Unit,
    onDeletePlan: (Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf("YouTube Shorts") }
    var dateLabel by remember { mutableStateOf("Tomorrow") }
    var reminderLabel by remember { mutableStateOf("6:00 PM") }
    var notes by remember { mutableStateOf("") }
    var filterStatus by remember { mutableStateOf<PlanStatus?>(null) }

    val filtered = remember(plans, filterStatus) {
        if (filterStatus == null) plans else plans.filter { it.status == filterStatus?.name }
    }

    Scaffold(
        topBar = { StudioTopBar("Content Planner", "Daily Ideas, Calendar, Drafts & Reminders", onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                StudioCard {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Content Title or Daily Idea") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_title_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("YouTube Shorts", "YouTube", "TikTok", "Instagram Reels").forEach { p ->
                            FilterChip(selected = platform == p, onClick = { platform = p }, label = { Text(p) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dateLabel,
                            onValueChange = { dateLabel = it },
                            label = { Text("Schedule Day") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = reminderLabel,
                            onValueChange = { reminderLabel = it },
                            label = { Text("Reminder Time") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Hook / Checklist Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onAddPlan(title, platform, "Creator Schedule", dateLabel, reminderLabel, notes)
                                title = ""
                                notes = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("planner_add_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Schedule")
                    }
                }
            }

            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filterStatus == null, onClick = { filterStatus = null }, label = { Text("All (${plans.size})") })
                    PlanStatus.entries.forEach { st ->
                        FilterChip(
                            selected = filterStatus == st,
                            onClick = { filterStatus = if (filterStatus == st) null else st },
                            label = { Text(st.label) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { plan ->
                StudioCard(accentBorder = plan.status == PlanStatus.COMPLETED.name) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                            Text("${plan.platform} • ${plan.scheduledDateLabel} ${plan.reminderTimeLabel}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                            Text(plan.title, style = MaterialTheme.typography.titleMedium)
                            if (plan.notes.isNotBlank()) {
                                Text(plan.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        FilterChip(
                            selected = plan.status == PlanStatus.COMPLETED.name,
                            onClick = { onCycleStatus(plan) },
                            label = { Text(plan.status) }
                        )
                        IconButton(onClick = { onDeletePlan(plan.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete plan")
                        }
                    }
                }
            }
        }
    }
}
