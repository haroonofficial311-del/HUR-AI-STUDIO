package com.example.ui.screens.tools

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.media.ThumbnailThemePreset
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.ElectricBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThumbnailMakerScreen(
    previewBitmap: Bitmap?,
    onBack: () -> Unit,
    onRender: (headline: String, subtitle: String, badge: String, isVertical: Boolean, preset: ThumbnailThemePreset, bgUri: Uri?) -> Unit,
    onSaveAndExport: (title: String, isVertical: Boolean, exportGallery: Boolean) -> Unit
) {
    var headline by remember { mutableStateOf("PHONE ONLY STUDIO") }
    var subtitle by remember { mutableStateOf("Build Viral Videos Faster") }
    var badge by remember { mutableStateOf("2026 GUIDE") }
    var isVertical by remember { mutableStateOf(false) }
    var preset by remember { mutableStateOf(ThumbnailThemePreset.CYBER_NAVY) }
    var bgUri by remember { mutableStateOf<Uri?>(null) }

    val bgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        bgUri = uri
    }

    LaunchedEffect(headline, subtitle, badge, isVertical, preset, bgUri) {
        onRender(headline, subtitle, badge, isVertical, preset, bgUri)
    }

    Scaffold(
        topBar = { StudioTopBar("AI Thumbnail Maker", "16:9 YouTube & 9:16 Shorts PNG Studio", onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            previewBitmap?.let { bmp ->
                item {
                    StudioCard(accentBorder = true) {
                        Text(
                            if (isVertical) "Shorts 9:16 Preview (${bmp.width}x${bmp.height})" else "YouTube 16:9 Preview (${bmp.width}x${bmp.height})",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlue
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Thumbnail preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isVertical) 260.dp else 190.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                    }
                }
            }

            item {
                StudioCard {
                    Text("Format", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !isVertical, onClick = { isVertical = false }, label = { Text("YouTube 16:9") })
                        FilterChip(selected = isVertical, onClick = { isVertical = true }, label = { Text("Shorts 9:16") })
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = headline,
                        onValueChange = { headline = it },
                        label = { Text("Bold Headline Text") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("thumbnail_headline_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("Subtitle Line") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = badge,
                        onValueChange = { badge = it },
                        label = { Text("Top Badge Pill") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Studio Theme", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThumbnailThemePreset.entries.forEach { p ->
                            FilterChip(selected = preset == p, onClick = { preset = p }, label = { Text(p.label) })
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            bgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (bgUri != null) "Change Background Photo" else "Pick Background Photo (Optional)")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onSaveAndExport(headline, isVertical, false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("thumbnail_save_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save")
                        }
                        Button(
                            onClick = { onSaveAndExport(headline, isVertical, true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("thumbnail_export_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export PNG")
                        }
                    }
                }
            }
        }
    }
}
