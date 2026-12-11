package com.example.media

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.util.Locale

data class CaptionCue(
    val index: Int,
    val startMs: Long,
    val endMs: Long,
    val text: String
)

enum class CaptionStylePreset(
    val label: String,
    val textColor: Int,
    val bgColor: Int,
    val strokeColor: Int
) {
    NEON_BOX("Electric Studio Pill", Color.WHITE, Color.argb(215, 16, 24, 51), Color.argb(255, 56, 189, 248)),
    VIRAL_YELLOW("Viral Bold Yellow", Color.YELLOW, Color.argb(180, 0, 0, 0), Color.BLACK),
    MINIMAL_WHITE("Clean Minimal", Color.WHITE, Color.argb(145, 10, 14, 30), Color.BLACK),
    PURPLE_GLOW("Neon Purple Highlight", Color.WHITE, Color.argb(210, 109, 40, 217), Color.WHITE)
}

object SrtEngine {

    fun generateFromText(scriptText: String, totalDurationMs: Long = 30_000L): List<CaptionCue> {
        val rawSegments = scriptText
            .split(Regex("[\\n]+|(?<=[.!?۔])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (rawSegments.isEmpty()) return emptyList()

        val safeDuration = totalDurationMs.coerceAtLeast(rawSegments.size * 2500L)
        val totalChars = rawSegments.sumOf { it.length.coerceAtLeast(1) }
        var cursorMs = 0L

        return rawSegments.mapIndexed { idx, line ->
            val fraction = line.length.coerceAtLeast(1).toDouble() / totalChars.toDouble()
            val slotMs = (safeDuration * fraction).toLong().coerceAtLeast(1500L)
            val endMs = if (idx == rawSegments.lastIndex) safeDuration else (cursorMs + slotMs).coerceAtMost(safeDuration)
            val cue = CaptionCue(
                index = idx + 1,
                startMs = cursorMs,
                endMs = endMs,
                text = line
            )
            cursorMs = endMs
            cue
        }
    }

    fun toSrtString(cues: List<CaptionCue>): String {
        return cues.mapIndexed { idx, cue ->
            """
            ${idx + 1}
            ${formatSrtTime(cue.startMs)} --> ${formatSrtTime(cue.endMs)}
            ${cue.text}
            """.trimIndent()
        }.joinToString("\n\n")
    }

    fun parseSrt(srt: String): List<CaptionCue> {
        val blocks = srt.trim().split(Regex("\\r?\\n\\s*\\r?\\n"))
        val result = mutableListOf<CaptionCue>()
        blocks.forEachIndexed { idx, block ->
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val timeLine = lines.firstOrNull { it.contains("-->") } ?: return@forEachIndexed
            val parts = timeLine.split("-->")
            if (parts.size == 2) {
                val start = parseSrtTime(parts[0].trim())
                val end = parseSrtTime(parts[1].trim())
                val textStartIdx = lines.indexOf(timeLine) + 1
                val text = lines.drop(textStartIdx).joinToString(" ")
                if (text.isNotBlank()) {
                    result.add(CaptionCue(idx + 1, start, end, text))
                }
            }
        }
        return result
    }

    fun formatSrtTime(ms: Long): String {
        val total = ms.coerceAtLeast(0L)
        val hours = total / 3_600_000L
        val mins = (total % 3_600_000L) / 60_000L
        val secs = (total % 60_000L) / 1000L
        val millis = total % 1000L
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", hours, mins, secs, millis)
    }

    private fun parseSrtTime(ts: String): Long {
        val clean = ts.replace('.', ',')
        val mainAndMs = clean.split(',')
        val hms = mainAndMs[0].split(':')
        if (hms.size != 3) return 0L
        val h = hms[0].toLongOrNull() ?: 0L
        val m = hms[1].toLongOrNull() ?: 0L
        val s = hms[2].toLongOrNull() ?: 0L
        val ms = mainAndMs.getOrNull(1)?.toLongOrNull() ?: 0L
        return h * 3_600_000L + m * 60_000L + s * 1000L + ms
    }

    fun renderCaptionBannerBitmap(
        text: String,
        style: CaptionStylePreset,
        width: Int = 960,
        height: Int = 220
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.TRANSPARENT)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.bgColor
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.strokeColor
            this.style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        val rect = RectF(28f, 24f, width - 28f, height - 24f)
        canvas.drawRoundRect(rect, 32f, 32f, bgPaint)
        canvas.drawRoundRect(rect, 32f, 32f, borderPaint)

        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.textColor
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(4f, 0f, 3f, Color.BLACK)
        }
        val maxTextWidth = (width - 104).coerceAtLeast(100)
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, textPaint, maxTextWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(3)
            .build()

        canvas.save()
        val dy = ((height - layout.height) / 2f).coerceAtLeast(24f)
        canvas.translate(52f, dy)
        layout.draw(canvas)
        canvas.restore()

        return bitmap
    }
}
