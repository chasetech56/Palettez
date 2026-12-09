package app.palettez.grid

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import app.palettez.R
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Renders a high-resolution, publication-style Side-by-Side Poster & Schematic
 * Breakdown PNG using Palettez's original Bold Edition shapes, dot-grid paper,
 * role-specific geometry, and dynamic extracted palette colors.
 */
object PosterBreakdownRenderer {

    fun render(
        context: Context,
        sourceBitmap: Bitmap,
        result: GridAnalysisResult,
        blocks: List<PosterBlock>,
        theme: WireframeTheme = WireframeTheme.POSTER_PALETTE,
        showGuides: Boolean = true,
        isDark: Boolean = false,
    ): Bitmap {
        val outW = 1600
        val imgAspect = sourceBitmap.width.toFloat() / max(1, sourceBitmap.height).toFloat()
        val safeAspect = imgAspect.coerceIn(0.48f, 1.55f)

        val outerPad = 56f
        val headerH = 142f
        val hasSwatches = result.dominantColorsHex.isNotEmpty()
        val footerH = if (hasSwatches) 232f else 176f
        val midGap = 32f
        val innerCardW = (outW - outerPad * 2f - midGap) * 0.5f
        val cardPad = 24f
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
            textSize = 20f
        }
        canvas.drawText("POSTER ANATOMY", outerPad, outerPad + 48f, titlePaint)
        canvas.drawText(
            "${result.compositionPattern.uppercase()} · ${result.detectedAspectDescription.uppercase()} · ${theme.label.uppercase()}",
            outerPad,
            outerPad + 86f,
            tagPaint
        )

        val brandText = "PALETTEZ · ${blocks.size} ZONES"
        val brandBounds = Rect()
        tagPaint.getTextBounds(brandText, 0, brandText.length, brandBounds)
        val pillW = brandBounds.width() + 40f
        val pillRect = RectF(outW - outerPad - pillW, outerPad + 14f, outW - outerPad, outerPad + 58f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A7D86E")
        }
        val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#151515")
            typeface = fontMono
            textSize = 18f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawRoundRect(pillRect, 22f, 22f, pillPaint)
        canvas.drawText(brandText, pillRect.centerX(), pillRect.centerY() + 6f, pillTextPaint)

        val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = lineColor
            strokeWidth = 2f
        }
        canvas.drawLine(outerPad, outerPad + 112f, outW - outerPad, outerPad + 112f, rulePaint)

        // 2. Side-by-Side Framed Cards
        val stageTop = outerPad + headerH
        val leftCardRect = RectF(outerPad, stageTop, outerPad + innerCardW, stageTop + stageH)
        val rightCardRect = RectF(outerPad + innerCardW + midGap, stageTop, outW - outerPad, stageTop + stageH)

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceColor }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = lineColor
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(leftCardRect, 28f, 28f, cardBgPaint)
        canvas.drawRoundRect(leftCardRect, 28f, 28f, cardBorderPaint)
        canvas.drawRoundRect(rightCardRect, 28f, 28f, cardBgPaint)
        canvas.drawRoundRect(rightCardRect, 28f, 28f, cardBorderPaint)

        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(24, 21, 21, 21)
        }

        // Left: Source Poster (rounded container)
        val leftImgRect = RectF(
            leftCardRect.left + cardPad,
            leftCardRect.top + cardPad,
            leftCardRect.right - cardPad,
            leftCardRect.bottom - cardPad
        )
        canvas.drawRoundRect(
            RectF(leftImgRect.left + 4f, leftImgRect.top + 8f, leftImgRect.right + 4f, leftImgRect.bottom + 8f),
            24f, 24f, shadowPaint
        )
        canvas.save()
        val imgClip = Path().apply { addRoundRect(leftImgRect, 24f, 24f, Path.Direction.CW) }
        canvas.clipPath(imgClip)
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val srcRect = Rect(0, 0, sourceBitmap.width, sourceBitmap.height)
        canvas.drawBitmap(sourceBitmap, srcRect, leftImgRect, bitmapPaint)
        canvas.restore()

        val frameStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#151515")
            style = Paint.Style.STROKE
            strokeWidth = 3.2f
        }
        canvas.drawRoundRect(leftImgRect, 24f, 24f, frameStrokePaint)

        // Right: Palettez Schematic Blueprint (rounded dot-grid canvas + role shapes)
        val wireRect = RectF(
            rightCardRect.left + cardPad,
            rightCardRect.top + cardPad,
            rightCardRect.right - cardPad,
            rightCardRect.bottom - cardPad
        )
        canvas.drawRoundRect(
            RectF(wireRect.left + 4f, wireRect.top + 8f, wireRect.right + 4f, wireRect.bottom + 8f),
            24f, 24f, shadowPaint
        )
        val wireBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FBF8F3") }
        canvas.drawRoundRect(wireRect, 24f, 24f, wireBgPaint)

        canvas.save()
        val wireClip = Path().apply { addRoundRect(wireRect, 24f, 24f, Path.Direction.CW) }
        canvas.clipPath(wireClip)

        // Studio dot-grid texture inside blueprint paper
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D7CFC2") }
        val step = 28f
        var dy = wireRect.top + step * 0.5f
        while (dy < wireRect.bottom) {
            var dx = wireRect.left + step * 0.5f
            while (dx < wireRect.right) {
                canvas.drawCircle(dx, dy, 2.2f, dotPaint)
                dx += step
            }
            dy += step
        }

        // Optional dashed alignment guides
        if (showGuides && blocks.isNotEmpty()) {
            val minL = wireRect.left + blocks.minOf { it.left } * wireRect.width()
            val maxR = wireRect.left + blocks.maxOf { it.right } * wireRect.width()
            val minT = wireRect.top + blocks.minOf { it.top } * wireRect.height()
            val maxB = wireRect.top + blocks.maxOf { it.bottom } * wireRect.height()
            val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(38, 21, 21, 21)
                strokeWidth = 1.6f
                pathEffect = DashPathEffect(floatArrayOf(8f, 8f), 0f)
            }
            canvas.drawLine(minL, wireRect.top, minL, wireRect.bottom, guidePaint)
            canvas.drawLine(maxR, wireRect.top, maxR, wireRect.bottom, guidePaint)
            canvas.drawLine(wireRect.left, minT, wireRect.right, minT, guidePaint)
            canvas.drawLine(wireRect.left, maxB, wireRect.right, maxB, guidePaint)
        }

        val blockFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val blockBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#151515")
            style = Paint.Style.STROKE
            strokeWidth = 3.0f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = fontFigtree
            textAlign = Paint.Align.CENTER
        }
        val motifPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }

        blocks.forEachIndexed { idx, block ->
            val br = RectF(
                wireRect.left + block.left * wireRect.width(),
                wireRect.top + block.top * wireRect.height(),
                wireRect.left + block.right * wireRect.width(),
                wireRect.top + block.bottom * wireRect.height(),
            )
            val (fillHex, txtHex) = result.resolveBlockColors(block, idx, theme)
            val fillC = app.palettez.util.safeParseColorInt(fillHex, Color.WHITE)
            val txtC = app.palettez.util.safeParseColorInt(txtHex, Color.BLACK)

            val cornerR = when (block.role) {
                PosterRole.LOGO, PosterRole.CTA -> br.height() * 0.5f
                PosterRole.VISUAL_HOOK -> 24f
                PosterRole.HEADLINE -> 20f
                else -> 16f
            }

            blockFillPaint.color = fillC
            canvas.drawRoundRect(br, cornerR, cornerR, blockFillPaint)
            canvas.drawRoundRect(br, cornerR, cornerR, blockBorderPaint)

            // Draw subtle internal role motifs
            motifPaint.color = Color.argb(40, Color.red(txtC), Color.green(txtC), Color.blue(txtC))
            when (block.role) {
                PosterRole.VISUAL_HOOK -> {
                    motifPaint.strokeWidth = 2.0f
                    val pad = min(br.width(), br.height()) * 0.12f
                    canvas.drawLine(br.left + pad, br.top + pad, br.right - pad, br.bottom - pad, motifPaint)
                    canvas.drawLine(br.right - pad, br.top + pad, br.left + pad, br.bottom - pad, motifPaint)
                }
                PosterRole.DESCRIPTION -> {
                    motifPaint.strokeWidth = 3.2f
                    val lineW = br.width() * 0.54f
                    val lx = br.centerX() - lineW * 0.5f
                    val ly = br.bottom - max(18f, br.height() * 0.20f)
                    canvas.drawLine(lx, ly, lx + lineW, ly, motifPaint)
                    canvas.drawLine(lx, ly + 10f, lx + lineW * 0.68f, ly + 10f, motifPaint)
                }
                PosterRole.HEADLINE -> {
                    motifPaint.strokeWidth = 4.0f
                    val barW = br.width() * 0.36f
                    canvas.drawLine(br.centerX() - barW * 0.5f, br.top + 10f, br.centerX() + barW * 0.5f, br.top + 10f, motifPaint)
                }
                else -> Unit
            }

            labelPaint.color = txtC
            drawCenteredWrappedLabel(canvas, br, block, labelPaint)
        }

        canvas.restore()
        canvas.drawRoundRect(wireRect, 24f, 24f, frameStrokePaint)

        // 3. Footer Summary & Extracted Palette Swatches
        val footerTop = stageTop + stageH + 28f
        val footerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            typeface = fontFigtree
            textSize = 26f
        }
        val footerBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMutedColor
            typeface = fontRegular
            textSize = 20f
        }
        val flowText = "Scan flow: " + blocks.sortedBy { it.readingOrder }.joinToString("  ->  ") {
            "${it.readingOrder}. ${it.displayLabel}"
        }
        canvas.drawText(flowText, outerPad, footerTop + 26f, footerTitlePaint)
        canvas.drawText(
            "${result.estimatedColumns} cols · ${result.estimatedGutterPx}px gutter · ${result.detectedFamily.name} family · ${result.confidence}% match",
            outerPad,
            footerTop + 62f,
            tagPaint
        )
        canvas.drawText(result.designNote, outerPad, footerTop + 98f, footerBodyPaint)

        if (hasSwatches) {
            var sx = outerPad
            val swatchY = footerTop + 124f
            val chipH = 42f
            val chipW = 148f
            val chipGap = 14f

            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val chipBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceColor }
            val hexPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = inkColor
                typeface = fontMono
                textSize = 18f
            }

            for (hex in result.dominantColorsHex.take(5)) {
                val chipRect = RectF(sx, swatchY, sx + chipW, swatchY + chipH)
                canvas.drawRoundRect(chipRect, 21f, 21f, chipBgPaint)
                canvas.drawRoundRect(chipRect, 21f, 21f, cardBorderPaint)
                dotPaint.color = runCatching { Color.parseColor(hex) }.getOrElse { Color.GRAY }
                canvas.drawCircle(sx + 21f, swatchY + chipH * 0.5f, 11f, dotPaint)
                canvas.drawText(hex.uppercase(), sx + 40f, swatchY + 27f, hexPaint)
                sx += chipW + chipGap
            }
        }

        return bmp
    }

    private fun drawCenteredWrappedLabel(
        canvas: Canvas,
        rect: RectF,
        block: PosterBlock,
        paint: Paint,
    ) {
        val maxW = max(24f, rect.width() - 20f)
        val maxH = max(18f, rect.height() - 16f)
        val isNarrowTall = block.width < 0.26f && block.height > 0.25f

        val lines = when {
            isNarrowTall && block.displayLabel == "Description" -> listOf("Descrip-", "tion")
            block.displayLabel == "Visual Hook" && rect.width() < rect.height() * 1.1f ->
                listOf("Visual", "Hook")
            block.role == PosterRole.CTA -> listOf("${block.displayLabel} ->")
            else -> listOf(block.displayLabel)
        }

        val longestLine = lines.maxByOrNull { it.length } ?: block.displayLabel
        var fontSize = min(32f, min(maxH / max(1, lines.size) * 0.62f, maxW * 0.23f)).coerceAtLeast(14f)
        paint.textSize = fontSize
        while (fontSize > 12f && paint.measureText(longestLine) > maxW) {
            fontSize -= 1.2f
            paint.textSize = fontSize
        }

        val fm = paint.fontMetrics
        val lineHeight = fontSize * 1.15f
        val totalHeight = lineHeight * lines.size
        var y = rect.centerY() - totalHeight * 0.5f - fm.ascent + (lineHeight - (fm.descent - fm.ascent)) * 0.5f
        for (line in lines) {
            canvas.drawText(line, rect.centerX(), y, paint)
            y += lineHeight
        }
    }
}
