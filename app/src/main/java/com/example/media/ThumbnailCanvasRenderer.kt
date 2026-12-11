package com.example.media

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint

enum class ThumbnailThemePreset(
    val label: String,
    val startColor: Int,
    val endColor: Int,
    val accentColor: Int
) {
    CYBER_NAVY("Cyber Navy & Blue", Color.parseColor("#060B1D"), Color.parseColor("#0D2B59"), Color.parseColor("#38BDF8")),
    NEON_VIOLET("Neon Violet Studio", Color.parseColor("#13072E"), Color.parseColor("#4C1D95"), Color.parseColor("#C084FC")),
    VIRAL_CRIMSON("High-CTR Crimson", Color.parseColor("#1F0712"), Color.parseColor("#7F1D1D"), Color.parseColor("#FACC15")),
    EMERALD_TECH("Emerald Pro Tech", Color.parseColor("#041D1A"), Color.parseColor("#065F46"), Color.parseColor("#34D399"))
}

object ThumbnailCanvasRenderer {

    fun renderThumbnail(
        headline: String,
        subtitle: String,
        badgeText: String,
        isShortsVertical: Boolean,
        preset: ThumbnailThemePreset,
        backgroundPhoto: Bitmap? = null
    ): Bitmap {
        val width = if (isShortsVertical) 1080 else 1280
        val height = if (isShortsVertical) 1920 else 720
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Background gradient or user photo with dark vignette overlay
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                preset.startColor, preset.endColor, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        if (backgroundPhoto != null) {
            val scale = maxOf(
                width.toFloat() / backgroundPhoto.width.toFloat(),
                height.toFloat() / backgroundPhoto.height.toFloat()
            )
            val scaledW = (backgroundPhoto.width * scale).toInt()
            val scaledH = (backgroundPhoto.height * scale).toInt()
            val left = (width - scaledW) / 2
            val top = (height - scaledH) / 2
            val dst = Rect(left, top, left + scaledW, top + scaledH)
            canvas.drawBitmap(backgroundPhoto, null, dst, null)

            // Contrast scrim for crisp text legibility
            val scrimPaint = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    Color.argb(120, 5, 8, 20),
                    Color.argb(215, 5, 8, 20),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)
        }

        // 2. Decorative futuristic glow ring & accent bar
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = preset.accentColor
            alpha = 48
        }
        canvas.drawCircle(width * 0.85f, height * 0.22f, width * 0.26f, glowPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = preset.accentColor
            style = Paint.Style.STROKE
            strokeWidth = 10f
            alpha = 180
        }
        canvas.drawRoundRect(
            RectF(24f, 24f, width - 24f, height - 24f),
            36f, 36f, borderPaint
        )

        val padding = if (isShortsVertical) 96f else 84f
        var yCursor = if (isShortsVertical) height * 0.28f else height * 0.18f

        // 3. Top badge pill
        if (badgeText.isNotBlank()) {
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = preset.accentColor
            }
            val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#050814")
                textSize = if (isShortsVertical) 42f else 34f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val textW = badgeTextPaint.measureText(badgeText.uppercase())
            val pillRect = RectF(padding, yCursor, padding + textW + 64f, yCursor + 72f)
            canvas.drawRoundRect(pillRect, 20f, 20f, badgePaint)
            canvas.drawText(badgeText.uppercase(), padding + 32f, yCursor + 48f, badgeTextPaint)
            yCursor += 116f
        }

        // 4. Bold main headline with stroke shadow
        val cleanHeadline = headline.ifBlank { "WATCH THIS FIRST" }
        val maxTextWidth = (width - padding * 2).toInt().coerceAtLeast(200)
        val headlineSize = if (isShortsVertical) 108f else 92f

        val strokePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = headlineSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            style = Paint.Style.STROKE
            strokeWidth = 14f
        }
        val fillPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = headlineSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setShadowLayer(12f, 0f, 8f, Color.argb(180, 0, 0, 0))
        }

        val strokeLayout = StaticLayout.Builder
            .obtain(cleanHeadline, 0, cleanHeadline.length, strokePaint, maxTextWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(4)
            .build()
        val fillLayout = StaticLayout.Builder
            .obtain(cleanHeadline, 0, cleanHeadline.length, fillPaint, maxTextWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setMaxLines(4)
            .build()

        canvas.save()
        canvas.translate(padding, yCursor)
        strokeLayout.draw(canvas)
        fillLayout.draw(canvas)
        canvas.restore()

        yCursor += fillLayout.height + 36f

        // 5. Subtitle strip
        if (subtitle.isNotBlank()) {
            val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E2E8F0")
                textSize = if (isShortsVertical) 48f else 40f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subLayout = StaticLayout.Builder
                .obtain(subtitle, 0, subtitle.length, subPaint, maxTextWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setMaxLines(2)
                .build()
            canvas.save()
            canvas.translate(padding, yCursor)
            subLayout.draw(canvas)
            canvas.restore()
        }

        return bitmap
    }
}
