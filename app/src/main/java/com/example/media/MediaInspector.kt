package com.example.media

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class VideoQualityReport(
    val width: Int,
    val height: Int,
    val rotation: Int,
    val durationMs: Long,
    val bitrateKbps: Int,
    val hasAudio: Boolean,
    val audioSampleRateHz: Int,
    val audioChannels: Int,
    val aspectRatioLabel: String,
    val overallScore: Int,
    val issues: List<String>,
    val suggestions: List<String>
)

object MediaInspector {

    suspend fun inspectVideo(
        context: Context,
        uri: Uri,
        captionCount: Int = 0
    ): Result<VideoQualityReport> = withContext(Dispatchers.IO) {
        runCatching {
            val retriever = MediaMetadataRetriever()
            var rawWidth = 0
            var rawHeight = 0
            var rotation = 0
            var durationMs = 0L
            var bitrateBps = 0L
            var hasAudio = false

            try {
                retriever.setDataSource(context, uri)
                rawWidth = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                rawHeight = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                bitrateBps = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toLongOrNull() ?: 0L
                hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) == "yes"
            } finally {
                runCatching { retriever.release() }
            }

            var sampleRate = 0
            var channels = 0
            val extractor = MediaExtractor()
            try {
                extractor.setDataSource(context, uri, null)
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                    if (mime.startsWith("audio/")) {
                        hasAudio = true
                        if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        }
                        if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                        }
                    }
                }
            } catch (_: Exception) {
                // Keep retriever values if extractor cannot inspect stream tracks
            } finally {
                runCatching { extractor.release() }
            }

            val displayWidth = if (rotation == 90 || rotation == 270) rawHeight else rawWidth
            val displayHeight = if (rotation == 90 || rotation == 270) rawWidth else rawHeight
            val bitrateKbps = (bitrateBps / 1000L).toInt()

            val ratio = if (displayHeight > 0) displayWidth.toFloat() / displayHeight.toFloat() else 1f
            val aspectLabel = when {
                ratio in 0.50f..0.62f -> "9:16 Vertical (Shorts / Reels)"
                ratio in 0.92f..1.08f -> "1:1 Square"
                ratio in 1.70f..1.85f -> "16:9 Widescreen (YouTube)"
                else -> "${displayWidth}x${displayHeight}"
            }

            val issues = mutableListOf<String>()
            val suggestions = mutableListOf<String>()
            var score = 100

            val minDim = minOf(displayWidth, displayHeight)
            if (minDim < 720) {
                score -= 22
                issues.add("Low video resolution (${displayWidth}x${displayHeight}).")
                suggestions.add("Export at 720p or 1080p for sharper playback on YouTube & Shorts.")
            } else if (minDim >= 1080) {
                suggestions.add("Great Full HD+ clarity (${displayWidth}x${displayHeight}).")
            }

            if (bitrateKbps in 1..1499) {
                score -= 15
                issues.add("Low bitrate (${bitrateKbps} kbps) may cause compression artifacts.")
                suggestions.add("Re-export at 1080p quality to preserve crisp edges and captions.")
            }

            if (!hasAudio) {
                score -= 25
                issues.add("No audio track detected in this video.")
                suggestions.add("Use AI Voice Studio or Video Editor Audio Mix to add narration or background music.")
            } else if (sampleRate in 1..22050) {
                score -= 10
                issues.add("Audio sample rate is low (${sampleRate} Hz).")
                suggestions.add("Use 44.1 kHz or 48 kHz voiceovers for cleaner speech intelligibility.")
            }

            if (captionCount == 0) {
                score -= 12
                issues.add("No captions / subtitles attached to this project.")
                suggestions.add("Generate timestamped captions in Auto Captions and burn them in for silent viewers.")
            }

            if (durationMs < 2000L) {
                score -= 10
                issues.add("Very short clip (${(durationMs / 1000f).roundToInt()}s).")
            }

            if (issues.isEmpty()) {
                suggestions.add("All technical video, audio, and aspect checks look ready for publishing.")
            }

            VideoQualityReport(
                width = displayWidth,
                height = displayHeight,
                rotation = rotation,
                durationMs = durationMs,
                bitrateKbps = bitrateKbps,
                hasAudio = hasAudio,
                audioSampleRateHz = sampleRate,
                audioChannels = channels,
                aspectRatioLabel = aspectLabel,
                overallScore = score.coerceIn(0, 100),
                issues = issues,
                suggestions = suggestions
            )
        }
    }
}
