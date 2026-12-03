package app.palettez.grid

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import app.palettez.R
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Renders a high-resolution, publication-style Side-by-Side Poster & Wireframe
 * Breakdown PNG matching the Palettez Bold Edition visual grammar.
 */
object PosterBreakdownRenderer {

    fun render(
        context: Context,
        sourceBitmap: Bitmap,
        result: GridAnalysisResult,
        blocks: List<PosterBlock>,
        useRoleColors: Boolean = false,
        isDark: Boolean = false,
    ): Bitmap {
        val outW = 1600
        val imgAspect = sourceBitmap.width.toFloat() / max(1, sourceBitmap.height).toFloat()
        val safeAspect = imgAspect.coerceIn(0.48f, 1.55f)

        val outerPad = 56f
        val headerH = 136f
        val footerH = 176f
        val midGap = 32f
        val innerCardW = (outW - outerPad * 2f - midGap) * 0.5f
        val cardPad = 18f
        val previewW = innerCardW - cardPad * 2f
        val previewH = (previewW / safeAspect).coerceIn(360f, 1060f)
        val stageH = previewH + cardPad * 2f
        val outH = (outerPad + headerH + stageH + footerH + outerPad).roundToInt()

        val bmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val fontAnton = runCatching { ResourcesCompat.getFont(context, R.font.anton_regular) }.getOrNull() ?: Typeface.DEFAULT_BOLD
        val fontFigtree = runCatching { ResourcesCompat.getFont(context, R.font.figtree_semibold) }.getOrNull() ?: Typeface.DEFAULT_BOLD
        val fontRegular = runCatching { ResourcesCompat.getFont(context, R.font.figtree_regular) }.getOrNull() ?: Typeface.DEFAULT
        val fontMono = runCatching { ResourcesCompat.getFont(context, R.font.jetbrains_mono_medium) }.getOrNull() ?: Typeface.MONOSPACE

        val groundColor = if (isDark) Color.parseColor("#141916") else Color.parseColor("#EFE9DF")
        val surfaceColor = if (isDark) Color.parseColor("#222A25") else Color.parseColor("#FBF8F3")
        val inkColor = if (isDark) Color.parseColor("#FFFFFF") else Color.parseColor("#151515")
        val inkMutedColor = if (isDark) Color.parseColor("#A8B0A9") else Color.parseColor("#5E584F")
        val lineColor = if (isDark) Color.parseColor("#323D36") else Color.parseColor("#D7CFC2")

        canvas.drawColor(groundColor)

        // 1. Header
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            typeface = fontAnton
            textSize = 54f
        }
        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMutedColor
            typeface = fontMono
            textSize = 21f
        }
        canvas.drawText("POSTER ANATOMY", outerPad, outerPad + 48f, titlePaint)
        canvas.drawText(
            "${result.compositionPattern.uppercase()} · ${result.detectedAspectDescription.uppercase()}",
            outerPad,
            outerPad + 84f,
            tagPaint
        )

        // Palettez badge top-right
        val brandText = "PALETTEZ GRID"
        val brandBounds = Rect()
        tagPaint.getTextBounds(brandText, 0, brandText.length, brandBounds)
        val pillW = brandBounds.width() + 36f
        val pillRect = RectF(outW - outerPad - pillW, outerPad + 14f, outW - outerPad, outerPad + 58f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A7D86E")
        }
        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#151515")
            typeface = fontMono
            textSize = 19f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawRoundRect(pillRect, 22f, 22f, pillPaint)
        canvas.drawText(brandText, pillRect.centerX(), pillRect.centerY() + 7f, pillTextPaint)

        // Hairline separator
        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = lineColor
            strokeWidth = 2f
        }
        canvas.drawLine(outerPad, outerPad + 106f, outW - outerPad, outerPad + 106f, rulePaint)

        // 2. Side-by-Side Cards
        val stageTop = outerPad + headerH
        val leftCardRect = RectF(outerPad, stageTop, outerPad + innerCardW, stageTop + stageH)
        val rightCardRect = RectF(outerPad + innerCardW + midGap, stageTop, outW - outerPad, stageTop + stageH)

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceColor }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = lineColor
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(leftCardRect, 24f, 24f, cardBgPaint)
        canvas.drawRoundRect(leftCardRect, 24f, 24f, cardBorderPaint)
        canvas.drawRoundRect(rightCardRect, 24f, 24f, cardBgPaint)
        canvas.drawRoundRect(rightCardRect, 24f, 24f, cardBorderPaint)

        // Left: Source Poster
        val leftImgRect = RectF(
            leftCardRect.left + cardPad,
            leftCardRect.top + cardPad,
            leftCardRect.right - cardPad,
            leftCardRect.bottom - cardPad
        )
        canvas.save()
        val imgClip = android.graphics.Path().apply { addRoundRect(leftImgRect, 12f, 12f, android.graphics.Path.Direction.CW) }
        canvas.clipPath(imgClip)
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        // Center-crop / fit nicely inside target rect
        val srcRect = Rect(0, 0, sourceBitmap.width, sourceBitmap.height)
        canvas.drawBitmap(sourceBitmap, srcRect, leftImgRect, bitmapPaint)
        canvas.restore()

        val frameStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#151515")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(leftImgRect, frameStrokePaint)

        // Right: Crisp Wireframe Blueprint
        val wireRect = RectF(
            rightCardRect.left + cardPad,
            rightCardRect.top + cardPad,
            rightCardRect.right - cardPad,
            rightCardRect.bottom - cardPad
        )
        val wireBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFFFF") }
        canvas.drawRect(wireRect, wireBgPaint)

        val blockFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val blockBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#151515")
            style = Paint.Style.STROKE
            strokeWidth = 3.2f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#151515")
            typeface = fontFigtree
            textAlign = Paint.Align.CENTER
        }

        for (block in blocks) {
            val br = RectF(
                wireRect.left + block.left * wireRect.width(),
                wireRect.top + block.top * wireRect.height(),
                wireRect.left + block.right * wireRect.width(),
                wireRect.top + block.bottom * wireRect.height(),
            )
            blockFillPaint.color = Color.parseColor(if (useRoleColors) block.role.tintHex else "#F9C4C8")
            canvas.drawRect(br, blockFillPaint)
            canvas.drawRect(br, blockBorderPaint)

            // Fit label cleanly centered inside block
            val maxW = max(24f, br.width() - 16f)
            val maxH = max(18f, br.height() - 12f)
            var fontSize = min(34f, min(maxH * 0.42f, maxW * 0.24f)).coerceAtLeast(15f)
            labelPaint.textSize = fontSize
            while (fontSize > 13f && labelPaint.measureText(block.displayLabel) > maxW) {
                fontSize -= 1.5f
                labelPaint.textSize = fontSize
            }
            val fm = labelPaint.fontMetrics
            val textY = br.centerY() - (fm.ascent + fm.descent) * 0.5f
            canvas.drawText(block.displayLabel, br.centerX(), textY, labelPaint)
        }
        // Crisp outer wireframe frame on top
        canvas.drawRect(wireRect, frameStrokePaint)

        // 3. Footer Summary
        val footerTop = stageTop + stageH + 28f
        val footerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            typeface = fontFigtree
            textSize = 26f
        }
        val footerBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMutedColor
            typeface = fontRegular
            textSize = 21f
        }
        val flowText = "Scan flow: " + blocks.sortedBy { it.readingOrder }.joinToString("  ->  ") {
            "${it.readingOrder}. ${it.displayLabel}"
        }
        canvas.drawText(flowText, outerPad, footerTop + 26f, footerTitlePaint)
        canvas.drawText(
            "${result.estimatedColumns} cols · ${result.estimatedGutterPx}px gutter · ${result.detectedFamily.name} family · ${result.confidence}% match",
            outerPad,
            footerTop + 66f,
            tagPaint
        )
        canvas.drawText(result.designNote, outerPad, footerTop + 104f, footerBodyPaint)

        return bmp
    }
}
