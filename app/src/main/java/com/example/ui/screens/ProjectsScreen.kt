package com.example.ui.screens

import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AssetType
import com.example.data.local.CreatorAssetEntity
import com.example.ui.components.StudioCard
import com.example.ui.components.VideoPreviewPlayer
import com.example.ui.theme.ElectricBlue
import java.io.File

@Composable
fun ProjectsScreen(
    assets: List<CreatorAssetEntity>,
    onRename: (Long, String) -> Unit,
    onDelete: (CreatorAssetEntity) -> Unit,
    onExport: (CreatorAssetEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<AssetType?>(null) }
    var previewAsset by remember { mutableStateOf<CreatorAssetEntity?>(null) }
    var renameTarget by remember { mutableStateOf<CreatorAssetEntity?>(null) }
    var renameText by remember { mutableStateOf("") }

    val filtered = remember(assets, searchQuery, selectedType) {
        assets.filter { asset ->
            val matchesType = selectedType == null || asset.type == selectedType?.name
            val matchesQuery = searchQuery.isBlank() ||
                asset.title.contains(searchQuery, ignoreCase = true) ||
                asset.textContent.contains(searchQuery, ignoreCase = true)
            matchesType && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("projects_library_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Creator Library", style = MaterialTheme.typography.headlineMedium)
            Text(
                "All saved images, videos, Shorts, scripts, voiceovers, thumbnails, and projects.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search assets by title or content...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { selectedType = null },
                        label = { Text("All (${assets.size})") }
                    )
                }
                items(AssetType.entries) { type ->
                    val count = assets.count { it.type == type.name }
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = if (selectedType == type) null else type },
                        label = { Text("${type.label} ($count)") }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                StudioCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_vault_1796979684342),
                            contentDescription = "Empty Creator Library",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No matching assets yet", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Create a script, thumbnail, voiceover, or edited video from Create or AI Tools to see it stored here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { asset ->
                StudioCard(modifier = Modifier.testTag("library_item_${asset.id}")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = asset.type,
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue
                            )
                            Text(
                                text = asset.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = asset.metadataSummary.ifBlank { asset.aspectRatio },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { previewAsset = asset },
                            modifier = Modifier.testTag("preview_asset_${asset.id}")
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = "Preview asset")
                        }
                        IconButton(
                            onClick = {
                                renameTarget = asset
                                renameText = asset.title
                            },
                            modifier = Modifier.testTag("rename_asset_${asset.id}")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Rename asset")
                        }
                        IconButton(
                            onClick = { onExport(asset) },
                            modifier = Modifier.testTag("export_asset_${asset.id}")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Export asset")
                        }
                        IconButton(
                            onClick = { onDelete(asset) },
                            modifier = Modifier.testTag("delete_asset_${asset.id}")
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete asset",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    previewAsset?.let { asset ->
        AssetPreviewDialog(
            asset = asset,
            onDismiss = { previewAsset = null },
            onExport = { onExport(asset) }
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Asset") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRename(target.id, renameText)
                        renameTarget = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AssetPreviewDialog(
    asset: CreatorAssetEntity,
    onDismiss: () -> Unit,
    onExport: () -> Unit
) {
    var isAudioPlaying by remember { mutableStateOf(false) }
    val mediaPlayer = remember(asset.filePath) {
        if (asset.type == AssetType.VOICEOVER.name && asset.filePath.isNotBlank() && File(asset.filePath).exists()) {
            MediaPlayer().apply {
                runCatching {
                    setDataSource(asset.filePath)
                    prepare()
                    setOnCompletionListener { isAudioPlaying = false }
                }
            }
        } else null
    }

    DisposableEffect(mediaPlayer) {
        onDispose {
            runCatching {
                if (mediaPlayer?.isPlaying == true) mediaPlayer.stop()
                mediaPlayer?.release()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(asset.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if ((asset.type == AssetType.IMAGE.name || asset.type == AssetType.THUMBNAIL.name) &&
                    asset.filePath.isNotBlank() && File(asset.filePath).exists()
                ) {
                    val bmp = remember(asset.filePath) { BitmapFactory.decodeFile(asset.filePath) }
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = asset.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(MaterialTheme.shapes.medium),
                            contentScale = ContentScale.Fit
                        )
                    }
                } else if ((asset.type == AssetType.VIDEO.name || asset.type == AssetType.SHORT.name) &&
                    asset.filePath.isNotBlank() && File(asset.filePath).exists()
                ) {
                    VideoPreviewPlayer(uri = Uri.fromFile(File(asset.filePath)))
                } else if (asset.type == AssetType.VOICEOVER.name && mediaPlayer != null) {
                    Button(
                        onClick = {
                            if (isAudioPlaying) {
                                mediaPlayer.pause()
                                mediaPlayer.seekTo(0)
                                isAudioPlaying = false
                            } else {
                                mediaPlayer.start()
                                isAudioPlaying = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            if (isAudioPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isAudioPlaying) "Stop Audio Preview" else "Play Voiceover WAV")
                    }
                }

                if (asset.textContent.isNotBlank()) {
                    Text(
                        text = asset.textContent,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onExport) { Text("Export / Share") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
