package com.example.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.media.VideoQualityReport
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioLoadingPanel
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.AmberPulse
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.RoseAlert

@Composable
fun QualityCheckerScreen(
    isBusy: Boolean,
    report: VideoQualityReport?,
    onBack: () -> Unit,
    onInspectVideo: (Uri) -> Unit
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onInspectVideo(uri)
    }

    Scaffold(
        topBar = { StudioTopBar("AI Quality Checker", "Real Resolution, Bitrate, Audio & Caption Audit", onBack) }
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
                    Text(
                        "Pick any video file from your device to inspect real codec dimensions, bitrate, audio sample rate, and subtitle readiness.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quality_pick_video_button")
                    ) {
                        Icon(Icons.Default.VideoFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Inspect Video File")
                    }
                }
            }

            if (isBusy) {
                item { StudioLoadingPanel("Inspecting video & audio streams...") }
            }

            report?.let { r ->
                val scoreColor = when {
                    r.overallScore >= 80 -> EmeraldGlow
                    r.overallScore >= 55 -> AmberPulse
                    else -> RoseAlert
                }
                item {
                    StudioCard(accentBorder = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row {
                                Icon(Icons.Default.Verified, contentDescription = null, tint = scoreColor)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Studio Readiness Score", style = MaterialTheme.typography.titleMedium)
                            }
                            Text("${r.overallScore}/100", style = MaterialTheme.typography.titleLarge, color = scoreColor)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { r.overallScore / 100f },
                            color = scoreColor,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Resolution: ${r.width} x ${r.height} (Rot ${r.rotation}°)", style = MaterialTheme.typography.bodySmall)
                            Text("Aspect Ratio: ${r.aspectRatioLabel}", style = MaterialTheme.typography.bodySmall, color = ElectricBlue)
                            Text("Duration: ${r.durationMs / 1000}s | Bitrate: ${r.bitrateKbps} kbps", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Audio: ${if (r.hasAudio) "${r.audioSampleRateHz} Hz, ${r.audioChannels} ch" else "No audio track"}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (r.issues.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Detected Issues", style = MaterialTheme.typography.titleSmall, color = RoseAlert)
                            r.issues.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Improvement Suggestions", style = MaterialTheme.typography.titleSmall, color = EmeraldGlow)
                        r.suggestions.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }
}
