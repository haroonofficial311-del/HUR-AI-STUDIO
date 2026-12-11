package com.example.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ai.StoryboardScene
import com.example.data.local.CharacterEntity
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioLoadingPanel
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoryboardScreen(
    isBusy: Boolean,
    characters: List<CharacterEntity>,
    scenes: List<StoryboardScene>,
    onBack: () -> Unit,
    onGenerate: (script: String, style: String, characterId: Long?) -> Unit,
    onSaveToProjects: (String) -> Unit
) {
    var scriptText by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("Cinematic") }
    var selectedCharId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = { StudioTopBar("AI Storyboard Studio", "Scene Prompts & Character Consistency", onBack) }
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
                        value = scriptText,
                        onValueChange = { scriptText = it },
                        label = { Text("Paste Script or Scene Outline") },
                        minLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("storyboard_script_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Visual Style", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Cinematic", "Realistic", "Anime", "3D Render", "Digital Art").forEach { s ->
                            FilterChip(selected = style == s, onClick = { style = s }, label = { Text(s) })
                        }
                    }

                    if (characters.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Inject Saved Character", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedCharId == null,
                                onClick = { selectedCharId = null },
                                label = { Text("None") }
                            )
                            characters.forEach { c ->
                                FilterChip(
                                    selected = selectedCharId == c.id,
                                    onClick = { selectedCharId = c.id },
                                    label = { Text(c.name) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onGenerate(scriptText, style, selectedCharId) },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_storyboard_button")
                    ) {
                        Icon(Icons.Default.ViewCarousel, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Sequential Storyboard")
                    }
                }
            }

            if (isBusy) {
                item { StudioLoadingPanel("Breaking script into sequential scenes & prompts...") }
            }

            if (scenes.isNotEmpty()) {
                items(scenes, key = { it.sceneNumber }) { scene ->
                    StudioCard(accentBorder = true) {
                        Text("SCENE ${scene.sceneNumber} • ${scene.durationSeconds}s", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(scene.visualDescription, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Image Prompt:", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                        Text(scene.imagePrompt, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Video Motion Prompt:", style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                        Text(scene.videoPrompt, style = MaterialTheme.typography.bodySmall)
                    }
                }

                item {
                    Button(
                        onClick = {
                            val combined = scenes.joinToString("\n\n") {
                                "Scene ${it.sceneNumber} (${it.durationSeconds}s)\nVisual: ${it.visualDescription}\nImage Prompt: ${it.imagePrompt}\nVideo Prompt: ${it.videoPrompt}"
                            }
                            onSaveToProjects(combined)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Storyboard to Library")
                    }
                }
            }
        }
    }
}

@Composable
fun CharactersScreen(
    characters: List<CharacterEntity>,
    onBack: () -> Unit,
    onAddCharacter: (name: String, role: String, traits: String, outfit: String, styleTag: String, photoUri: Uri?) -> Unit,
    onDeleteCharacter: (Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Host / Protagonist") }
    var traits by remember { mutableStateOf("") }
    var outfit by remember { mutableStateOf("") }
    var styleTag by remember { mutableStateOf("Cinematic Realistic") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        photoUri = uri
    }

    Scaffold(
        topBar = { StudioTopBar("Character Consistency", "Save & Reuse Visual Traits", onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                StudioCard {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Character Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("character_name_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = role,
                        onValueChange = { role = it },
                        label = { Text("Role (e.g., Narrator, Detective)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = traits,
                        onValueChange = { traits = it },
                        label = { Text("Visual Traits (hair, age, face, lighting)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = outfit,
                        onValueChange = { outfit = it },
                        label = { Text("Outfit & Color Palette") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = styleTag,
                        onValueChange = { styleTag = it },
                        label = { Text("Art Style Tag") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (photoUri != null) "Ref Photo Added" else "Reference Image")
                        }
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    onAddCharacter(name, role, traits, outfit, styleTag, photoUri)
                                    name = ""
                                    traits = ""
                                    outfit = ""
                                    photoUri = null
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_character_button")
                        ) {
                            Icon(Icons.Default.Face, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save")
                        }
                    }
                }
            }

            items(characters, key = { it.id }) { char ->
                StudioCard(accentBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (char.referenceImagePath.isNotBlank() && File(char.referenceImagePath).exists()) {
                            AsyncImage(
                                model = File(char.referenceImagePath),
                                contentDescription = char.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                            Text("${char.name} • ${char.role}", style = MaterialTheme.typography.titleMedium)
                            Text("Traits: ${char.visualTraits}", style = MaterialTheme.typography.bodySmall)
                            Text("Outfit: ${char.outfitAndColors} | Style: ${char.styleTag}", style = MaterialTheme.typography.bodySmall, color = ElectricBlue)
                        }
                        IconButton(onClick = { onDeleteCharacter(char.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete character", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
