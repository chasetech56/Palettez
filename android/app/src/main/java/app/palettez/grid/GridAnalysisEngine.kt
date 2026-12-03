package app.palettez.grid

import android.graphics.Bitmap
import app.palettez.layout.LayoutEngine
import app.palettez.palette.PaletteExtractor
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Visual diagram aesthetic theme for Poster Anatomy blueprints & exports.
 */
enum class WireframeTheme(val label: String) {
    POSTER_PALETTE("Poster Palette"),
    PALETTEZ_BOLD("Palettez Bold"),
    STUDIO_MONO("Studio Mono"),
}

/**
 * Granularity preset for decomposing poster and flyer layouts.
 */
enum class AnalysisDetailLevel(
    val label: String,
    val maxDepth: Int,
    val minCutScore: Float,
    val maxBlocks: Int,
) {
    SIMPLE(label = "Simple", maxDepth = 2, minCutScore = 0.21f, maxBlocks = 4),
    BALANCED(label = "Balanced", maxDepth = 3, minCutScore = 0.145f, maxBlocks = 6),
    DETAILED(label = "Detailed", maxDepth = 4, minCutScore = 0.115f, maxBlocks = 8),
}

/**
 * Semantic role assigned to a detected block inside a poster or flyer layout.
 */
enum class PosterRole(
    val displayLabel: String,
    val shortTag: String,
    val tintHex: String,
    val guidance: String,
) {
    LOGO(
        displayLabel = "Logo",
        shortTag = "LOGO",
        tintHex = "#A7D86E",
        guidance = "Compact brand anchor placed cleanly in a quiet header or corner."
    ),
    HEADLINE(
        displayLabel = "Headline",
        shortTag = "HEAD",
        tintHex = "#F4C542",
        guidance = "Primary typographic hook built with heavy weight and strong contrast."
    ),
    SUBHEADLINE(
        displayLabel = "Subheadline",
        shortTag = "SUB",
        tintHex = "#F6D0B1",
        guidance = "Supporting callout bridging the main headline and visual subject."
    ),
    VISUAL_HOOK(
        displayLabel = "Visual Hook",
        shortTag = "HOOK",
        tintHex = "#AFCBEA",
        guidance = "Dominant visual focal point drawing first eye contact on the canvas."
    ),
    DESCRIPTION(
        displayLabel = "Description",
        shortTag = "COPY",
        tintHex = "#EFE9DF",
        guidance = "Secondary body copy or supporting details in a calm scannable block."
    ),
    CTA(
        displayLabel = "CTA",
        shortTag = "CTA",
        tintHex = "#E2603F",
        guidance = "Action trigger pill, badge, or QR zone positioned at scan completion."
    ),
    FRAMING(
        displayLabel = "Framing",
        shortTag = "FRAME",
        tintHex = "#6A58CC",
        guidance = "Structural border strip or info band framing the focal centerpiece."
    ),
    FOREGROUND(
        displayLabel = "Foreground",
        shortTag = "FG",
        tintHex = "#4E7A5B",
        guidance = "Layered base visual grounding the lower edge of the composition."
    ),
}

/**
 * Single structural region extracted from a poster/flyer composition.
 * All coordinates are normalized in 0f..1f relative to the full poster frame.
 */
data class PosterBlock(
    val id: Int,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val role: PosterRole,
    val displayLabel: String = role.displayLabel,
    val textDensity: Float = 0f,
    val visualRichness: Float = 0f,
    val readingOrder: Int = 1,
) {
    val width: Float get() = (right - left).coerceAtLeast(0.01f)
    val height: Float get() = (bottom - top).coerceAtLeast(0.01f)
    val area: Float get() = width * height
    val coveragePercent: Int get() = (area * 100f).roundToInt().coerceIn(1, 99)
    val centerX: Float get() = (left + right) * 0.5f
    val centerY: Float get() = (top + bottom) * 0.5f
}

/**
 * Result of on-device layout, grid, and poster-anatomy analysis (GA-1 .. GA-11).
 */
data class GridAnalysisResult(
    val estimatedColumns: Int,
    val estimatedGutterPx: Int,
    val estimatedMarginLeft: Int,
    val estimatedMarginRight: Int,
    val estimatedMarginTop: Int,
    val estimatedMarginBottom: Int,
    val confidence: Int, // 0..100%
    val detectedFamily: LayoutEngine.LayoutFamily,
    val recommendedTemplate: LayoutEngine.LayoutTemplate,
    val detectedAspectDescription: String,
    val columnDividers: List<Float>, // normalized 0..1
    val rowDividers: List<Float>, // normalized 0..1
    val imageWidth: Int,
    val imageHeight: Int,
    val detectedBlocks: List<PosterBlock> = emptyList(),
    val compositionPattern: String = "Balanced Poster Composition",
    val hierarchyFlow: String = "Headline -> Visual Hook -> Description",
    val designNote: String = "",
    val detectedLayoutNode: LayoutEngine.LayoutNode? = null,
    val dominantColorsHex: List<String> = emptyList(),
    val detailLevel: AnalysisDetailLevel = AnalysisDetailLevel.BALANCED,
) {
    fun toGridSpec(): GridSpec {
        return GridSpec(
            width = imageWidth,
            height = imageHeight,
            columns = estimatedColumns,
            rows = if (rowDividers.size in 2..6) rowDividers.size + 1 else 0,
            gutter = estimatedGutterPx,
            marginLeft = estimatedMarginLeft,
            marginRight = estimatedMarginRight,
            marginTop = estimatedMarginTop,
            marginBottom = estimatedMarginBottom,
        )
    }

    /**
     * Converts the analyzed poster hierarchy into an editable LayoutTemplate
     * so users can open their poster's wireframe directly in Panel Layouts.
     */
    fun toCustomLayoutTemplate(): LayoutEngine.LayoutTemplate {
        return if (detectedLayoutNode != null) {
            LayoutEngine.LayoutTemplate(
                name = "Analyzed Poster",
                family = detectedFamily.key,
                node = detectedLayoutNode
            )
        } else {
            recommendedTemplate
        }
    }

    /**
     * Resolves an original Palettez fill hex + accessible ink hex for any block and theme.
     */
    fun resolveBlockColors(
        block: PosterBlock,
        index: Int,
        theme: WireframeTheme,
    ): Pair<String, String> {
        val fillHex = when (theme) {
            WireframeTheme.PALETTEZ_BOLD -> block.role.tintHex
            WireframeTheme.STUDIO_MONO -> when (block.role) {
                PosterRole.VISUAL_HOOK -> "#E7E1D6"
                PosterRole.HEADLINE, PosterRole.CTA -> "#151515"
                PosterRole.LOGO -> "#EFE9DF"
                else -> "#FBF8F3"
            }
            WireframeTheme.POSTER_PALETTE -> {
                if (dominantColorsHex.isNotEmpty()) {
                    val base = dominantColorsHex[(block.role.ordinal + index) % dominantColorsHex.size]
                    mixHex(base, "#FBF8F3", 0.34f)
                } else {
                    block.role.tintHex
                }
            }
        }
        val textHex = contrastTextHex(fillHex)
        return fillHex to textHex
    }

    /**
     * Exports a clean vector SVG matching Palettez's original rounded-modular anatomy style.
     */
    fun toBlueprintSvg(
        theme: WireframeTheme = WireframeTheme.POSTER_PALETTE,
        includeGuides: Boolean = true,
    ): String {
        val w = max(320, imageWidth)
        val h = max(320, imageHeight)
        val strokeW = max(2f, min(w, h) * 0.0045f)
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
        sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 $w $h\" width=\"$w\" height=\"$h\">\n")
        val dotGap = max(18, (min(w, h) * 0.03f).roundToInt())
        sb.append("  <defs>\n")
        sb.append("    <pattern id=\"dot-paper\" width=\"$dotGap\" height=\"$dotGap\" patternUnits=\"userSpaceOnUse\">\n")
        sb.append("      <circle cx=\"${dotGap / 2}\" cy=\"${dotGap / 2}\" r=\"1.4\" fill=\"#D7CFC2\"/>\n")
        sb.append("    </pattern>\n")
        sb.append("  </defs>\n")
        sb.append("  <rect x=\"0\" y=\"0\" width=\"$w\" height=\"$h\" rx=\"18\" fill=\"#FBF8F3\" stroke=\"#151515\" stroke-width=\"${strokeW * 1.4f}\"/>\n")
        sb.append("  <rect x=\"0\" y=\"0\" width=\"$w\" height=\"$h\" rx=\"18\" fill=\"url(#dot-paper)\"/>\n")

        if (includeGuides && detectedBlocks.isNotEmpty()) {
            val minL = detectedBlocks.minOf { it.left } * w
            val maxR = detectedBlocks.maxOf { it.right } * w
            val minT = detectedBlocks.minOf { it.top } * h
            val maxB = detectedBlocks.maxOf { it.bottom } * h
            val dash = max(4, (strokeW * 3f).roundToInt())
            sb.append("  <g id=\"alignment-guides\" stroke=\"#151515\" stroke-opacity=\"0.14\" stroke-width=\"${strokeW * 0.45f}\" stroke-dasharray=\"$dash $dash\" fill=\"none\">\n")
            sb.append("    <line x1=\"${minL.roundToInt()}\" y1=\"0\" x2=\"${minL.roundToInt()}\" y2=\"$h\"/>\n")
            sb.append("    <line x1=\"${maxR.roundToInt()}\" y1=\"0\" x2=\"${maxR.roundToInt()}\" y2=\"$h\"/>\n")
            sb.append("    <line x1=\"0\" y1=\"${minT.roundToInt()}\" x2=\"$w\" y2=\"${minT.roundToInt()}\"/>\n")
            sb.append("    <line x1=\"0\" y1=\"${maxB.roundToInt()}\" x2=\"$w\" y2=\"${maxB.roundToInt()}\"/>\n")
            sb.append("  </g>\n")
        }

        detectedBlocks.forEachIndexed { idx, block ->
            val bx = (block.left * w).roundToInt()
            val by = (block.top * h).roundToInt()
            val bw = max(16, (block.width * w).roundToInt())
            val bh = max(16, (block.height * h).roundToInt())
            val (fill, textHex) = resolveBlockColors(block, idx, theme)
            val cornerR = when (block.role) {
                PosterRole.LOGO, PosterRole.CTA -> bh / 2
                PosterRole.VISUAL_HOOK -> max(12, (min(bw, bh) * 0.10f).roundToInt())
                else -> max(8, (min(bw, bh) * 0.08f).roundToInt())
            }
            val fontSize = max(14, min((min(bw, bh) * 0.25f).roundToInt(), (min(w, h) * 0.045f).roundToInt()))
            val cx = bx + bw / 2
            val isNarrowRail = block.width < 0.26f && block.height > 0.25f && block.displayLabel == "Description"

            sb.append("  <g data-role=\"${block.role.name}\">\n")
            sb.append("    <rect x=\"$bx\" y=\"$by\" width=\"$bw\" height=\"$bh\" rx=\"$cornerR\" fill=\"$fill\" stroke=\"#151515\" stroke-width=\"$strokeW\"/>\n")

            // Role-distinct schematic motifs inside blocks
            if (block.role == PosterRole.VISUAL_HOOK) {
                val pad = max(8, (min(bw, bh) * 0.08f).roundToInt())
                sb.append("    <g stroke=\"$textHex\" stroke-opacity=\"0.14\" stroke-width=\"${strokeW * 0.6f}\">\n")
                sb.append("      <line x1=\"${bx + pad}\" y1=\"${by + pad}\" x2=\"${bx + bw - pad}\" y2=\"${by + bh - pad}\"/>\n")
                sb.append("      <line x1=\"${bx + bw - pad}\" y1=\"${by + pad}\" x2=\"${bx + pad}\" y2=\"${by + bh - pad}\"/>\n")
                sb.append("    </g>\n")
            } else if (block.role == PosterRole.DESCRIPTION) {
                val lineW = (bw * 0.54f).roundToInt()
                val lx = cx - lineW / 2
                val ly1 = by + bh - max(12, (bh * 0.22f).roundToInt())
                val ly2 = ly1 + max(6, (strokeW * 2.5f).roundToInt())
                sb.append("    <g stroke=\"$textHex\" stroke-opacity=\"0.16\" stroke-width=\"${strokeW * 0.8f}\" stroke-linecap=\"round\">\n")
                sb.append("      <line x1=\"$lx\" y1=\"$ly1\" x2=\"${lx + lineW}\" y2=\"$ly1\"/>\n")
                sb.append("      <line x1=\"$lx\" y1=\"$ly2\" x2=\"${lx + (lineW * 0.72f).roundToInt()}\" y2=\"$ly2\"/>\n")
                sb.append("    </g>\n")
            }

            if (isNarrowRail) {
                val lineH = (fontSize * 1.15f).roundToInt()
                val cyTop = by + bh / 2 - lineH / 2
                sb.append("    <text x=\"$cx\" y=\"$cyTop\" text-anchor=\"middle\" font-family=\"sans-serif\" font-weight=\"700\" font-size=\"$fontSize\" fill=\"$textHex\">\n")
                sb.append("      <tspan x=\"$cx\" dy=\"0\">Descrip-</tspan>\n")
                sb.append("      <tspan x=\"$cx\" dy=\"$lineH\">tion</tspan>\n")
                sb.append("    </text>\n")
            } else {
                val cy = by + bh / 2 + (fontSize * 0.34f).roundToInt()
                sb.append("    <text x=\"$cx\" y=\"$cy\" text-anchor=\"middle\" font-family=\"sans-serif\" font-weight=\"700\" font-size=\"$fontSize\" fill=\"$textHex\">${escapeXml(block.displayLabel)}</text>\n")
            }
            sb.append("  </g>\n")
        }

        sb.append("</svg>")
        return sb.toString()
    }

    private fun mixHex(hexA: String, hexB: String, weightB: Float): String {
        val ca = parseRgbHex(hexA)
        val cb = parseRgbHex(hexB)
        val w = weightB.coerceIn(0f, 1f)
        val r = (ca[0] * (1f - w) + cb[0] * w).roundToInt().coerceIn(0, 255)
        val g = (ca[1] * (1f - w) + cb[1] * w).roundToInt().coerceIn(0, 255)
        val b = (ca[2] * (1f - w) + cb[2] * w).roundToInt().coerceIn(0, 255)
        return String.format("#%02X%02X%02X", r, g, b)
    }

    private fun contrastTextHex(bgHex: String): String {
        val c = parseRgbHex(bgHex)
        val lum = (0.299f * c[0] + 0.587f * c[1] + 0.114f * c[2]) / 255f
        return if (lum > 0.56f) "#151515" else "#FFFFFF"
    }

    private fun parseRgbHex(hex: String): IntArray {
        val clean = hex.removePrefix("#")
        val value = clean.toLongOrNull(16)?.toInt() ?: 0xEFE9DF
        return intArrayOf((value shr 16) and 0xFF, (value shr 8) and 0xFF, value and 0xFF)
    }

    private fun escapeXml(value: String): String {
        return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}

/**
 * Pure on-device poster/flyer layout & grid reverse-engineering analyzer.
 * Combines Sobel gradient projections, gradient-invariant high-pass contrast,
 * horizontal scanline stroke periodicity, OKLab palette extraction, and
 * adaptive XY-cut hierarchy segmentation — completely offline with zero network calls.
 */
object GridAnalysisEngine {

    private data class RectFNorm(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float,
    ) {
        val width: Float get() = (right - left).coerceAtLeast(0f)
        val height: Float get() = (bottom - top).coerceAtLeast(0f)
        val area: Float get() = width * height
    }

    private sealed class AnatomyTree {
        data class Leaf(val rect: RectFNorm) : AnatomyTree()
        data class Split(
            val direction: String, // "h" = top-to-bottom rows, "v" = left-to-right cols
            val ratios: List<Double>,
            val children: List<AnatomyTree>,
        ) : AnatomyTree()
    }

    private data class BlockFeatures(
        val rect: RectFNorm,
        val textDensity: Float,
        val visualRichness: Float,
        val meanSalience: Float,
        val peakStrokeHeight: Float,
        val scanlinePeriodicity: Float,
        val colorDiversity: Float,
        val rowCountEstimate: Int,
        val isSingleColumnBand: Boolean,
    )

    fun analyze(
        bitmap: Bitmap,
        detailLevel: AnalysisDetailLevel = AnalysisDetailLevel.BALANCED,
    ): GridAnalysisResult {
        val origW = bitmap.width
        val origH = bitmap.height

        val scale = min(1f, 480f / max(origW, origH))
        val targetW = max(32, (origW * scale).toInt())
        val targetH = max(32, (origH * scale).toInt())
        val scaled = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)

        val pixels = IntArray(targetW * targetH)
        scaled.getPixels(pixels, 0, targetW, 0, 0, targetW, targetH)
        if (scaled !== bitmap) {
            scaled.recycle()
        }

        return analyzePixels(
            origW = origW,
            origH = origH,
            sampleW = targetW,
            sampleH = targetH,
            pixels = pixels,
            detailLevel = detailLevel,
        )
    }

    /**
     * Pure algorithm running on a pixel buffer for fast execution and JVM unit testing.
     */
    fun analyzePixels(
        origW: Int,
        origH: Int,
        sampleW: Int,
        sampleH: Int,
        pixels: IntArray,
        detailLevel: AnalysisDetailLevel = AnalysisDetailLevel.BALANCED,
    ): GridAnalysisResult {
        val targetW = max(16, sampleW)
        val targetH = max(16, sampleH)
        val pixelCount = targetW * targetH

        // 1. Extract RGB, Grayscale luminance, Saturation & Quantized Hue Bins
        val rBuf = FloatArray(pixelCount)
        val gBuf = FloatArray(pixelCount)
        val bBuf = FloatArray(pixelCount)
        val lum = FloatArray(pixelCount)
        val sat = FloatArray(pixelCount)

        for (i in 0 until min(pixelCount, pixels.size)) {
            val c = pixels[i]
            val r = ((c shr 16) and 0xFF).toFloat()
            val g = ((c shr 8) and 0xFF).toFloat()
            val b = (c and 0xFF).toFloat()
            rBuf[i] = r
            gBuf[i] = g
            bBuf[i] = b
            lum[i] = 0.299f * r + 0.587f * g + 0.114f * b
            val mx = max(r, max(g, b))
            val mn = min(r, min(g, b))
            sat[i] = if (mx > 1f) (mx - mn) / mx else 0f
        }

        // Extract top 5 OKLab poster palette swatches on a fast deterministic stride sample
        val dominantColorsHex = extractDominantPaletteHex(pixels)

        // 2. Horizontal & Vertical Sobel Edge Gradient + Horizontal Stroke Zero-Crossings
        val gradX = FloatArray(pixelCount)
        val gradY = FloatArray(pixelCount)
        val gradMag = FloatArray(pixelCount)
        var totalGrad = 0.0
        var slantScore = 0.0

        for (y in 1 until targetH - 1) {
            for (x in 1 until targetW - 1) {
                val idx = y * targetW + x
                val gx = (
                    -1 * lum[(y - 1) * targetW + (x - 1)] + 1 * lum[(y - 1) * targetW + (x + 1)]
                        - 2 * lum[y * targetW + (x - 1)] + 2 * lum[y * targetW + (x + 1)]
                        - 1 * lum[(y + 1) * targetW + (x - 1)] + 1 * lum[(y + 1) * targetW + (x + 1)]
                    )
                val gy = (
                    -1 * lum[(y - 1) * targetW + (x - 1)] - 2 * lum[(y - 1) * targetW + x] - 1 * lum[(y - 1) * targetW + (x + 1)]
                        + 1 * lum[(y + 1) * targetW + (x - 1)] + 2 * lum[(y + 1) * targetW + x] + 1 * lum[(y + 1) * targetW + (x + 1)]
                    )
                gradX[idx] = abs(gx)
                gradY[idx] = abs(gy)
                val mag = sqrt((gx * gx + gy * gy).toDouble()).toFloat()
                gradMag[idx] = mag
                totalGrad += mag

                if (abs(gx) > 30f && abs(gy) > 30f) {
                    val angle = abs(abs(gx) - abs(gy)) / (abs(gx) + abs(gy))
                    if (angle < 0.4f) slantScore += mag
                }
            }
        }

        // 3. Column & Row Gradient Projections (GA-1 .. GA-4)
        val projX = FloatArray(targetW)
        val projY = FloatArray(targetH)

        for (x in 0 until targetW) {
            var sum = 0f
            for (y in 0 until targetH) sum += gradX[y * targetW + x]
            projX[x] = sum
        }

        for (y in 0 until targetH) {
            var sum = 0f
            for (x in 0 until targetW) sum += gradY[y * targetW + x]
            projY[y] = sum
        }

        val avgGradX = projX.average().toFloat()
        val avgGradY = projY.average().toFloat()
        val threshX = avgGradX * 0.45f
        val threshY = avgGradY * 0.45f

        var leftCut = 0
        while (leftCut < targetW / 4 && projX[leftCut] < threshX) leftCut++

        var rightCut = targetW - 1
        while (rightCut > targetW * 3 / 4 && projX[rightCut] < threshX) rightCut--

        var topCut = 0
        while (topCut < targetH / 4 && projY[topCut] < threshY) topCut++

        var bottomCut = targetH - 1
        while (bottomCut > targetH * 3 / 4 && projY[bottomCut] < threshY) bottomCut--

        val normMarginL = (leftCut.toFloat() / targetW).coerceIn(0.02f, 0.20f)
        val normMarginR = ((targetW - 1 - rightCut).toFloat() / targetW).coerceIn(0.02f, 0.20f)
        val normMarginT = (topCut.toFloat() / targetH).coerceIn(0.02f, 0.20f)
        val normMarginB = ((targetH - 1 - bottomCut).toFloat() / targetH).coerceIn(0.02f, 0.20f)

        val colCandidates = listOf(1, 2, 3, 4, 6, 8, 12)
        var bestColScore = -1f
        var bestCols = 3

        val innerStart = (targetW * normMarginL).toInt()
        val innerEnd = (targetW * (1f - normMarginR)).toInt()
        val innerWidth = max(1, innerEnd - innerStart)

        for (cols in colCandidates) {
            if (cols == 1) continue
            var score = 0f
            for (c in 1 until cols) {
                val expectedX = innerStart + (innerWidth * c) / cols
                val window = max(1, (innerWidth / (cols * 10)))
                var localMax = 0f
                for (wx in (expectedX - window)..(expectedX + window)) {
                    if (wx in 0 until targetW) {
                        localMax = max(localMax, projX[wx])
                    }
                }
                score += localMax
            }
            val avgScore = score / (cols - 1)
            val penalty = if (cols > 4) 0.85f else 1.0f
            val finalScore = avgScore * penalty
            if (finalScore > bestColScore) {
                bestColScore = finalScore
                bestCols = cols
            }
        }

        val bestGutterFrac = (1f / (bestCols * 8)).coerceIn(0.012f, 0.05f)

        val rowDivs = mutableListOf<Float>()
        val rowWindow = max(4, targetH / 12)
        for (y in (targetH * 0.2f).toInt() until (targetH * 0.8f).toInt() step rowWindow) {
            var peakY = y
            var maxV = 0f
            for (wy in (y - rowWindow / 2) until (y + rowWindow / 2)) {
                if (wy in 0 until targetH && projY[wy] > maxV) {
                    maxV = projY[wy]
                    peakY = wy
                }
            }
            if (maxV > avgGradY * 1.3f && rowDivs.none { abs(it - peakY.toFloat() / targetH) < 0.12f }) {
                rowDivs.add(peakY.toFloat() / targetH)
            }
        }

        // 4. Spatial Poster Anatomy Extraction
        val anatomy = extractPosterAnatomy(
            w = targetW,
            h = targetH,
            rBuf = rBuf,
            gBuf = gBuf,
            bBuf = bBuf,
            lum = lum,
            sat = sat,
            gradMag = gradMag,
            normMarginL = normMarginL,
            normMarginR = normMarginR,
            normMarginT = normMarginT,
            normMarginB = normMarginB,
            detailLevel = detailLevel,
        )

        // 5. Family Classification (LayoutEngine.FAMILIES)
        val aspect = origW.toFloat() / max(1, origH).toFloat()
        val aspectDesc = when {
            aspect in 0.95f..1.05f -> "1:1 Square"
            aspect in 0.70f..0.80f -> "3:4 Portrait"
            aspect in 0.52f..0.60f -> "9:16 Story"
            aspect in 1.70f..1.85f -> "16:9 Landscape"
            aspect > 1.05f -> "Landscape Poster"
            else -> "Portrait Flyer"
        }

        val slantRatio = if (totalGrad > 0) (slantScore / totalGrad).toFloat() else 0f

        val hasSideRail = anatomy.blocks.any { it.width < 0.42f && it.height > 0.25f }
        val hasCornerBadge = anatomy.blocks.any { (it.role == PosterRole.LOGO || it.role == PosterRole.CTA) && it.width < 0.55f }

        val detectedFamilyKey = when {
            slantRatio > 0.18f -> "slants"
            hasSideRail && bestCols == 2 && aspect < 0.75f -> "stacks"
            bestCols == 2 && aspect < 0.75f -> "stacks"
            hasCornerBadge && anatomy.blocks.size in 3..5 -> "insets"
            rowDivs.size >= 2 || anatomy.blocks.size >= 4 -> "classic"
            bestCols >= 3 -> "mosaic"
            else -> "classic"
        }

        val family = LayoutEngine.FAMILIES.firstOrNull { it.key == detectedFamilyKey }
            ?: LayoutEngine.FAMILIES.first()

        val template = LayoutEngine.TEMPLATES.firstOrNull { it.family == family.key }
            ?: LayoutEngine.TEMPLATES.first()

        val confidence = (76 + (min(20, (bestColScore / (avgGradX + 1f) * 10).toInt()))).coerceIn(72, 97)

        val columnDividers = List(bestCols - 1) { c ->
            normMarginL + (1f - normMarginL - normMarginR) * (c + 1) / bestCols
        }

        return GridAnalysisResult(
            estimatedColumns = bestCols,
            estimatedGutterPx = (origW * bestGutterFrac).roundToInt().coerceIn(12, 120),
            estimatedMarginLeft = (origW * normMarginL).roundToInt().coerceIn(16, 240),
            estimatedMarginRight = (origW * normMarginR).roundToInt().coerceIn(16, 240),
            estimatedMarginTop = (origH * normMarginT).roundToInt().coerceIn(16, 240),
            estimatedMarginBottom = (origH * normMarginB).roundToInt().coerceIn(16, 240),
            confidence = confidence,
            detectedFamily = family,
            recommendedTemplate = template,
            detectedAspectDescription = aspectDesc,
            columnDividers = columnDividers,
            rowDividers = rowDivs,
            imageWidth = origW,
            imageHeight = origH,
            detectedBlocks = anatomy.blocks,
            compositionPattern = anatomy.patternTitle,
            hierarchyFlow = anatomy.hierarchyFlow,
            designNote = anatomy.designNote,
            detectedLayoutNode = anatomy.layoutNode,
            dominantColorsHex = dominantColorsHex,
            detailLevel = detailLevel,
        )
    }

    private fun extractDominantPaletteHex(pixels: IntArray): List<String> {
        if (pixels.isEmpty()) return emptyList()
        val maxSamples = 1200
        val step = max(1, pixels.size / maxSamples)
        val sampled = ArrayList<Int>(min(maxSamples, pixels.size))
        var i = 0
        while (i < pixels.size && sampled.size < maxSamples) {
            val p = pixels[i]
            if (((p ushr 24) and 0xFF) > 125 || (p ushr 24) == 0) {
                sampled.add(p and 0xFFFFFF)
            }
            i += step
        }
        if (sampled.isEmpty()) return emptyList()
        return try {
            PaletteExtractor.extract(sampled.toIntArray(), 5)
                .map { it.hex }
                .distinct()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private data class ExtractedAnatomy(
        val blocks: List<PosterBlock>,
        val patternTitle: String,
        val hierarchyFlow: String,
        val designNote: String,
        val layoutNode: LayoutEngine.LayoutNode,
    )

    private fun extractPosterAnatomy(
        w: Int,
        h: Int,
        rBuf: FloatArray,
        gBuf: FloatArray,
        bBuf: FloatArray,
        lum: FloatArray,
        sat: FloatArray,
        gradMag: FloatArray,
        normMarginL: Float,
        normMarginR: Float,
        normMarginT: Float,
        normMarginB: Float,
        detailLevel: AnalysisDetailLevel,
    ): ExtractedAnatomy {
        val scale = min(1f, 112f / max(w, h).toFloat())
        val gw = max(24, (w * scale).roundToInt())
        val gh = max(24, (h * scale).roundToInt())
        val cellCount = gw * gh

        val cellR = FloatArray(cellCount)
        val cellG = FloatArray(cellCount)
        val cellB = FloatArray(cellCount)
        val cellLum = FloatArray(cellCount)
        val cellSat = FloatArray(cellCount)
        val cellEdge = FloatArray(cellCount)
        val cellStroke = FloatArray(cellCount)
        val cellFlips = FloatArray(cellCount) // horizontal polarity transitions per row inside cell

        for (gy in 0 until gh) {
            val y0 = (gy * h) / gh
            val y1 = max(y0 + 1, ((gy + 1) * h) / gh)
            for (gx in 0 until gw) {
                val x0 = (gx * w) / gw
                val x1 = max(x0 + 1, ((gx + 1) * w) / gw)
                var sr = 0f
                var sg = 0f
                var sb = 0f
                var sl = 0f
                var ss = 0f
                var se = 0f
                var minL = 255f
                var maxL = 0f
                var cnt = 0

                for (y in y0 until y1) {
                    val rowOff = y * w
                    for (x in x0 until x1) {
                        val idx = rowOff + x
                        if (idx < lum.size) {
                            sr += rBuf[idx]
                            sg += gBuf[idx]
                            sb += bBuf[idx]
                            val lv = lum[idx]
                            sl += lv
                            if (lv < minL) minL = lv
                            if (lv > maxL) maxL = lv
                            ss += sat[idx]
                            se += gradMag[idx]
                            cnt++
                        }
                    }
                }

                val cIdx = gy * gw + gx
                val inv = 1f / max(1, cnt)
                val meanL = sl * inv
                cellR[cIdx] = sr * inv
                cellG[cIdx] = sg * inv
                cellB[cIdx] = sb * inv
                cellLum[cIdx] = meanL
                cellSat[cIdx] = ss * inv
                cellEdge[cIdx] = (se * inv) / 255f
                cellStroke[cIdx] = ((maxL - minL) / 255f) * (0.4f + cellEdge[cIdx].coerceIn(0f, 1.5f))

                // Measure sharp horizontal glyph crossings around cell mean luminance
                var flips = 0
                for (y in y0 until y1) {
                    val rowOff = y * w
                    var prevSide = 0
                    for (x in x0 until x1) {
                        val diff = lum[rowOff + x] - meanL
                        if (abs(diff) > 22f) {
                            val side = if (diff > 0f) 1 else -1
                            if (prevSide != 0 && side != prevSide) flips++
                            prevSide = side
                        }
                    }
                }
                cellFlips[cIdx] = (flips.toFloat() / max(1, (x1 - x0) * (y1 - y0))).coerceIn(0f, 1f)
            }
        }

        // Smooth 5x5 backdrop luminance & color to stay invariant to smooth gradients and split-tone backdrops
        val smoothLum = FloatArray(cellCount)
        val smoothR = FloatArray(cellCount)
        val smoothG = FloatArray(cellCount)
        val smoothB = FloatArray(cellCount)
        for (gy in 0 until gh) {
            for (gx in 0 until gw) {
                var sl = 0f
                var sr = 0f
                var sg = 0f
                var sb = 0f
                var cnt = 0
                for (dy in -2..2) {
                    val ny = (gy + dy).coerceIn(0, gh - 1)
                    for (dx in -2..2) {
                        val nx = (gx + dx).coerceIn(0, gw - 1)
                        val ni = ny * gw + nx
                        sl += cellLum[ni]
                        sr += cellR[ni]
                        sg += cellG[ni]
                        sb += cellB[ni]
                        cnt++
                    }
                }
                val i = gy * gw + gx
                val inv = 1f / max(1, cnt)
                smoothLum[i] = sl * inv
                smoothR[i] = sr * inv
                smoothG[i] = sg * inv
                smoothB[i] = sb * inv
            }
        }

        // Estimate dominant outer border background color
        val borderBins = HashMap<Int, Int>()
        fun binColor(r: Float, g: Float, b: Float): Int {
            val rq = (r.toInt() shr 4) and 0xF
            val gq = (g.toInt() shr 4) and 0xF
            val bq = (b.toInt() shr 4) and 0xF
            return (rq shl 8) or (gq shl 4) or bq
        }
        for (gy in 0 until gh) {
            for (gx in 0 until gw) {
                if (gx <= 1 || gx >= gw - 2 || gy <= 1 || gy >= gh - 2) {
                    val i = gy * gw + gx
                    val bin = binColor(cellR[i], cellG[i], cellB[i])
                    borderBins[bin] = (borderBins[bin] ?: 0) + 1
                }
            }
        }
        val domBin = borderBins.maxByOrNull { it.value }?.key ?: 0xFFF
        val bgR = (((domBin shr 8) and 0xF) * 16 + 8).toFloat()
        val bgG = (((domBin shr 4) and 0xF) * 16 + 8).toFloat()
        val bgB = ((domBin and 0xF) * 16 + 8).toFloat()

        val rowBgR = FloatArray(gh)
        val rowBgG = FloatArray(gh)
        val rowBgB = FloatArray(gh)
        for (gy in 0 until gh) {
            val l0 = gy * gw
            val r0 = gy * gw + (gw - 1)
            rowBgR[gy] = ((cellR[l0] + cellR[r0]) * 0.5f) * 0.55f + bgR * 0.45f
            rowBgG[gy] = ((cellG[l0] + cellG[r0]) * 0.5f) * 0.55f + bgG * 0.45f
            rowBgB[gy] = ((cellB[l0] + cellB[r0]) * 0.5f) * 0.55f + bgB * 0.45f
        }

        // Compute High-Pass Contrast, Color Richness, Text Signal, Photo Signal & Salience
        val rawSalience = FloatArray(cellCount)
        val textMap = FloatArray(cellCount)
        val photoMap = FloatArray(cellCount)
        var peakSal = 0.001f

        for (gy in 0 until gh) {
            for (gx in 0 until gw) {
                val i = gy * gw + gx
                val dr = cellR[i] - rowBgR[gy]
                val dg = cellG[i] - rowBgG[gy]
                val db = cellB[i] - rowBgB[gy]
                val globalDist = (sqrt((dr * dr + dg * dg + db * db).toDouble()).toFloat() / 441.67f)

                // Local high-pass delta (completely invariant to slow sky gradients & solid orange/blue panels)
                val highPass = abs(cellLum[i] - smoothLum[i]) / 255f
                val localColDev = (
                    abs(cellR[i] - smoothR[i]) +
                        abs(cellG[i] - smoothG[i]) +
                        abs(cellB[i] - smoothB[i])
                    ) / (3f * 255f)

                var satSum = 0f
                var hueSpread = 0f
                var nCnt = 0
                for (dy in -1..1) {
                    val ny = (gy + dy).coerceIn(0, gh - 1)
                    for (dx in -1..1) {
                        val nx = (gx + dx).coerceIn(0, gw - 1)
                        val ni = ny * gw + nx
                        satSum += cellSat[ni]
                        hueSpread += abs(cellR[ni] - cellR[i]) + abs(cellG[ni] - cellG[i]) + abs(cellB[ni] - cellB[i])
                        nCnt++
                    }
                }
                val localSpread = (hueSpread / max(1, nCnt)) / 255f
                val tSig = cellStroke[i] * 0.52f + cellEdge[i] * 0.23f + cellFlips[i] * 1.15f + highPass * 0.45f
                val pSig = (localColDev * 0.70f + (satSum / max(1, nCnt)) * 0.45f + localSpread * 0.55f + globalDist * 0.35f) -
                    (cellFlips[i] * 0.35f)

                // Weighted salience favors edges + high-pass structure over flat colored backdrop areas
                val sal = (
                    highPass * 1.15f +
                        cellEdge[i] * 0.85f +
                        cellStroke[i] * 0.55f +
                        localSpread * 0.45f +
                        globalDist * 0.32f
                    ).coerceAtLeast(0f)

                rawSalience[i] = sal
                textMap[i] = tSig.coerceAtLeast(0f)
                photoMap[i] = pSig.coerceAtLeast(0f)
                if (sal > peakSal) peakSal = sal
            }
        }

        // Smooth 3x3 salience map so glyphs glue cleanly into coherent blocks
        val salience = FloatArray(cellCount)
        for (gy in 0 until gh) {
            for (gx in 0 until gw) {
                var sum = 0f
                var cnt = 0
                for (dy in -1..1) {
                    val ny = (gy + dy).coerceIn(0, gh - 1)
                    for (dx in -1..1) {
                        val nx = (gx + dx).coerceIn(0, gw - 1)
                        sum += rawSalience[ny * gw + nx] / peakSal
                        cnt++
                    }
                }
                salience[gy * gw + gx] = (sum / cnt).coerceIn(0f, 1f)
            }
        }

        // Handle completely blank / uniform canvases gracefully
        val meanSalience = salience.average().toFloat()
        if (peakSal < 0.032f || meanSalience < 0.018f) {
            val fallbackRects = listOf(
                RectFNorm(0.08f, 0.08f, 0.92f, 0.25f),
                RectFNorm(0.08f, 0.28f, 0.92f, 0.76f),
                RectFNorm(0.08f, 0.79f, 0.92f, 0.92f),
            )
            val fallbackBlocks = listOf(
                PosterBlock(1, 0.08f, 0.08f, 0.92f, 0.25f, PosterRole.HEADLINE, textDensity = 0.75f, visualRichness = 0.15f, readingOrder = 1),
                PosterBlock(2, 0.08f, 0.28f, 0.92f, 0.76f, PosterRole.VISUAL_HOOK, textDensity = 0.20f, visualRichness = 0.85f, readingOrder = 2),
                PosterBlock(3, 0.08f, 0.79f, 0.92f, 0.92f, PosterRole.DESCRIPTION, textDensity = 0.65f, visualRichness = 0.10f, readingOrder = 3),
            )
            return ExtractedAnatomy(
                blocks = fallbackBlocks,
                patternTitle = "Stacked Poster Hierarchy",
                hierarchyFlow = "Headline -> Visual Hook -> Description",
                designNote = "Uniform canvas mapped to classic Headline, Visual Hook, and Description tiers.",
                layoutNode = buildLayoutNodeFromLeaves(fallbackRects)
            )
        }

        val innerL = normMarginL.coerceIn(0.04f, 0.14f)
        val innerR = (1f - normMarginR.coerceIn(0.04f, 0.14f)).coerceAtLeast(innerL + 0.5f)
        val innerT = normMarginT.coerceIn(0.04f, 0.14f)
        val innerB = (1f - normMarginB.coerceIn(0.04f, 0.14f)).coerceAtLeast(innerT + 0.5f)
        val rootRect = RectFNorm(innerL, innerT, innerR, innerB)

        // Recursive XY-Cut respecting detailLevel
        val tree = splitRegionRecursive(
            rect = rootRect,
            depth = 0,
            detailLevel = detailLevel,
            gw = gw,
            gh = gh,
            salience = salience,
            textMap = textMap,
            photoMap = photoMap,
        )

        var rawLeaves = collectLeaves(tree).toMutableList()

        // Trim corner bands AND snap loose internal margins so floating blocks hug their true silhouettes
        val snappedLeaves = rawLeaves.map { box ->
            val trimmed = trimAsymmetricBand(box, gw, gh, salience)
            snapBoxToActiveCore(trimmed, gw, gh, salience)
        }

        // Enforce minimum readable block width (prevents tiny slivers like "Visu-al")
        val gutterNorm = 0.015f
        val spacedLeaves = snappedLeaves.map { box ->
            val l = (box.left + gutterNorm * 0.5f).coerceIn(innerL, innerR - 0.16f)
            val r = (box.right - gutterNorm * 0.5f).coerceIn(l + 0.15f, innerR)
            val t = (box.top + gutterNorm * 0.5f).coerceIn(innerT, innerB - 0.07f)
            val b = (box.bottom - gutterNorm * 0.5f).coerceIn(t + 0.065f, innerB)
            RectFNorm(l, t, r, b)
        }.take(detailLevel.maxBlocks)

        // Extract rich per-block pixel & scanline periodicity statistics
        val featureList = spacedLeaves.map { box ->
            computeBlockFeatures(box, spacedLeaves, gw, gh, salience, textMap, photoMap, cellR, cellG, cellB)
        }

        val assignedBlocks = assignPosterRoles(featureList)
        val orderedBlocks = sortReadingOrder(assignedBlocks)

        val flowStr = orderedBlocks
            .distinctBy { it.role to it.readingOrder }
            .joinToString(" -> ") { it.displayLabel }

        val patternTitle = classifyCompositionPattern(orderedBlocks)
        val hookPct = orderedBlocks.firstOrNull { it.role == PosterRole.VISUAL_HOOK }?.coveragePercent ?: 35
        val designNote = buildDesignNote(orderedBlocks, hookPct, patternTitle)
        val layoutNode = convertTreeToLayoutNode(tree)

        return ExtractedAnatomy(
            blocks = orderedBlocks,
            patternTitle = patternTitle,
            hierarchyFlow = flowStr,
            designNote = designNote,
            layoutNode = layoutNode,
        )
    }

    private fun splitRegionRecursive(
        rect: RectFNorm,
        depth: Int,
        detailLevel: AnalysisDetailLevel,
        gw: Int,
        gh: Int,
        salience: FloatArray,
        textMap: FloatArray,
        photoMap: FloatArray,
    ): AnatomyTree {
        if (depth >= detailLevel.maxDepth ||
            (rect.width < 0.22f && rect.height < 0.17f) ||
            rect.area < 0.055f
        ) {
            return AnatomyTree.Leaf(rect)
        }

        val gx0 = (rect.left * gw).toInt().coerceIn(0, gw - 1)
        val gx1 = (rect.right * gw).toInt().coerceIn(gx0 + 1, gw)
        val gy0 = (rect.top * gh).toInt().coerceIn(0, gh - 1)
        val gy1 = (rect.bottom * gh).toInt().coerceIn(gy0 + 1, gh)

        val spanW = gx1 - gx0
        val spanH = gy1 - gy0

        val rowSal = FloatArray(spanH)
        val rowText = FloatArray(spanH)
        val rowPhoto = FloatArray(spanH)
        for (dy in 0 until spanH) {
            val gy = gy0 + dy
            var sSum = 0f
            var tSum = 0f
            var pSum = 0f
            for (gx in gx0 until gx1) {
                val i = gy * gw + gx
                sSum += salience[i]
                tSum += textMap[i]
                pSum += photoMap[i]
            }
            val inv = 1f / max(1, spanW)
            rowSal[dy] = sSum * inv
            rowText[dy] = tSum * inv
            rowPhoto[dy] = pSum * inv
        }

        val colSal = FloatArray(spanW)
        val colText = FloatArray(spanW)
        val colPhoto = FloatArray(spanW)
        for (dx in 0 until spanW) {
            val gx = gx0 + dx
            var sSum = 0f
            var tSum = 0f
            var pSum = 0f
            for (gy in gy0 until gy1) {
                val i = gy * gw + gx
                sSum += salience[i]
                tSum += textMap[i]
                pSum += photoMap[i]
            }
            val inv = 1f / max(1, spanH)
            colSal[dx] = sSum * inv
            colText[dx] = tSum * inv
            colPhoto[dx] = pSum * inv
        }

        val minCut = detailLevel.minCutScore

        val bestH = if (rect.height >= 0.20f && spanH >= 10) {
            findBestCut(rowSal, rowText, rowPhoto, minPartFrac = if (depth == 0) 0.10f else 0.17f, minScore = minCut)
        } else null

        val bestV = if (rect.width >= 0.42f && spanW >= 12) {
            val minVFrac = max(0.24f, 0.17f / rect.width)
            if (minVFrac < 0.45f) {
                findBestCut(colSal, colText, colPhoto, minPartFrac = minVFrac, minScore = minCut)
            } else null
        } else null

        // Check for 3-column symmetric flanking ([Description | Visual Hook | Description])
        val threeColSplit = if (rect.width >= 0.72f && rect.height >= 0.28f && spanW >= 24) {
            findThreeWayCut(colSal)
        } else null

        if (threeColSplit != null && (bestH == null || threeColSplit.score > bestH.score * 0.90f)) {
            val xA = rect.left + rect.width * threeColSplit.frac1
            val xB = rect.left + rect.width * threeColSplit.frac2
            val boxes = listOf(
                RectFNorm(rect.left, rect.top, xA, rect.bottom),
                RectFNorm(xA, rect.top, xB, rect.bottom),
                RectFNorm(xB, rect.top, rect.right, rect.bottom),
            )
            val ratios = boxes.map { it.width.toDouble() }
            val children = boxes.map { b ->
                splitRegionRecursive(b, depth + 1, detailLevel, gw, gh, salience, textMap, photoMap)
            }
            return AnatomyTree.Split("v", ratios, children)
        }

        val chooseHorizontal = when {
            bestH == null && bestV == null -> return AnatomyTree.Leaf(rect)
            bestH != null && bestV == null -> true
            bestH == null && bestV != null -> false
            else -> {
                val hBoost = if (depth == 0) 1.12f else 1.0f
                bestH!!.score * hBoost >= bestV!!.score
            }
        }

        if (chooseHorizontal && bestH != null) {
            val yCut = rect.top + rect.height * bestH.frac
            val topBox = RectFNorm(rect.left, rect.top, rect.right, yCut)
            val bottomBox = RectFNorm(rect.left, yCut, rect.right, rect.bottom)
            return AnatomyTree.Split(
                direction = "h",
                ratios = listOf(topBox.height.toDouble(), bottomBox.height.toDouble()),
                children = listOf(
                    splitRegionRecursive(topBox, depth + 1, detailLevel, gw, gh, salience, textMap, photoMap),
                    splitRegionRecursive(bottomBox, depth + 1, detailLevel, gw, gh, salience, textMap, photoMap),
                )
            )
        } else if (bestV != null) {
            val xCut = rect.left + rect.width * bestV.frac
            val leftBox = RectFNorm(rect.left, rect.top, xCut, rect.bottom)
            val rightBox = RectFNorm(xCut, rect.top, rect.right, rect.bottom)
            return AnatomyTree.Split(
                direction = "v",
                ratios = listOf(leftBox.width.toDouble(), rightBox.width.toDouble()),
                children = listOf(
                    splitRegionRecursive(leftBox, depth + 1, detailLevel, gw, gh, salience, textMap, photoMap),
                    splitRegionRecursive(rightBox, depth + 1, detailLevel, gw, gh, salience, textMap, photoMap),
                )
            )
        }

        return AnatomyTree.Leaf(rect)
    }

    private data class CutCandidate(val frac: Float, val score: Float)
    private data class ThreeCutCandidate(val frac1: Float, val frac2: Float, val score: Float)

    private fun findBestCut(
        salProfile: FloatArray,
        textProfile: FloatArray,
        photoProfile: FloatArray,
        minPartFrac: Float,
        minScore: Float,
    ): CutCandidate? {
        val n = salProfile.size
        if (n < 10) return null

        val minIdx = max(2, (n * minPartFrac).roundToInt())
        val maxIdx = min(n - 3, (n * (1f - minPartFrac)).roundToInt())
        if (minIdx >= maxIdx) return null

        val prefSal = FloatArray(n + 1)
        val prefText = FloatArray(n + 1)
        val prefPhoto = FloatArray(n + 1)
        for (i in 0 until n) {
            prefSal[i + 1] = prefSal[i] + salProfile[i]
            prefText[i + 1] = prefText[i] + textProfile[i]
            prefPhoto[i + 1] = prefPhoto[i] + photoProfile[i]
        }

        var bestScore = minScore
        var bestIdx = -1

        for (i in minIdx..maxIdx) {
            val meanA = prefSal[i] / max(1, i)
            val meanB = (prefSal[n] - prefSal[i]) / max(1, n - i)
            val weakerPeak = min(meanA, meanB)
            if (weakerPeak < 0.065f) continue

            val valley = min(
                salProfile[i],
                min(salProfile[(i - 1).coerceAtLeast(0)], salProfile[(i + 1).coerceAtMost(n - 1)])
            )
            val valleyContrast = ((weakerPeak - valley) / (weakerPeak + 0.01f)).coerceIn(0f, 1f)

            val tA = prefText[i] / max(1, i)
            val tB = (prefText[n] - prefText[i]) / max(1, n - i)
            val pA = prefPhoto[i] / max(1, i)
            val pB = (prefPhoto[n] - prefPhoto[i]) / max(1, n - i)

            val ratioA = tA / (tA + pA + 0.01f)
            val ratioB = tB / (tB + pB + 0.01f)
            val roleContrast = abs(ratioA - ratioB)
            val salContrast = abs(meanA - meanB) / (max(meanA, meanB) + 0.01f)

            val combined = valleyContrast * 0.60f + roleContrast * 0.58f + salContrast * 0.22f
            if (combined > bestScore) {
                bestScore = combined
                bestIdx = i
            }
        }

        return if (bestIdx >= 0) CutCandidate(bestIdx.toFloat() / n, bestScore) else null
    }

    private fun findThreeWayCut(profile: FloatArray): ThreeCutCandidate? {
        val n = profile.size
        if (n < 22) return null

        val c1Lo = (n * 0.16f).roundToInt()
        val c1Hi = (n * 0.38f).roundToInt()
        val c2Lo = (n * 0.62f).roundToInt()
        val c2Hi = (n * 0.84f).roundToInt()

        var min1 = Float.MAX_VALUE
        var idx1 = -1
        for (i in c1Lo..c1Hi) {
            if (profile[i] < min1) {
                min1 = profile[i]
                idx1 = i
            }
        }

        var min2 = Float.MAX_VALUE
        var idx2 = -1
        for (i in c2Lo..c2Hi) {
            if (profile[i] < min2) {
                min2 = profile[i]
                idx2 = i
            }
        }

        if (idx1 < 0 || idx2 <= idx1 + 4) return null

        val avgLeft = profile.slice(0 until idx1).average().toFloat()
        val avgMid = profile.slice(idx1 until idx2).average().toFloat()
        val avgRight = profile.slice(idx2 until n).average().toFloat()
        val minBand = min(avgLeft, min(avgMid, avgRight))
        if (minBand < 0.08f) return null

        val valleyAvg = (min1 + min2) * 0.5f
        val score = ((minBand - valleyAvg) / (minBand + 0.01f)).coerceIn(0f, 1f)
        return if (score > 0.22f) {
            ThreeCutCandidate(idx1.toFloat() / n, idx2.toFloat() / n, score)
        } else null
    }

    private fun trimAsymmetricBand(
        box: RectFNorm,
        gw: Int,
        gh: Int,
        salience: FloatArray,
    ): RectFNorm {
        if (box.height > 0.22f || box.width < 0.58f) return box
        if (box.top > 0.22f && box.bottom < 0.78f) return box

        val gx0 = (box.left * gw).toInt().coerceIn(0, gw - 1)
        val gx1 = (box.right * gw).toInt().coerceIn(gx0 + 1, gw)
        val gy0 = (box.top * gh).toInt().coerceIn(0, gh - 1)
        val gy1 = (box.bottom * gh).toInt().coerceIn(gy0 + 1, gh)

        val spanW = gx1 - gx0
        if (spanW < 8) return box

        val colEnergy = FloatArray(spanW)
        var maxE = 0f
        for (dx in 0 until spanW) {
            var sum = 0f
            for (gy in gy0 until gy1) sum += salience[gy * gw + gx0 + dx]
            colEnergy[dx] = sum / max(1, gy1 - gy0)
            if (colEnergy[dx] > maxE) maxE = colEnergy[dx]
        }
        if (maxE <= 0.05f) return box

        val activeThresh = maxE * 0.28f
        var firstActive = 0
        while (firstActive < spanW && colEnergy[firstActive] < activeThresh) firstActive++
        var lastActive = spanW - 1
        while (lastActive > firstActive && colEnergy[lastActive] < activeThresh) lastActive--

        val activeSpanFrac = (lastActive - firstActive + 1).toFloat() / spanW
        if (activeSpanFrac > 0.56f) return box

        val leftGap = firstActive.toFloat() / spanW
        val rightGap = (spanW - 1 - lastActive).toFloat() / spanW

        return when {
            leftGap > 0.35f && rightGap < 0.22f -> {
                val newLeft = (box.left + box.width * (firstActive.toFloat() / spanW - 0.05f))
                    .coerceIn(box.left + box.width * 0.30f, box.right - 0.22f)
                box.copy(left = newLeft)
            }
            rightGap > 0.35f && leftGap < 0.22f -> {
                val newRight = (box.left + box.width * (lastActive.toFloat() / spanW + 0.05f))
                    .coerceIn(box.left + 0.22f, box.right - box.width * 0.30f)
                box.copy(right = newRight)
            }
            else -> box
        }
    }

    /**
     * Gently tightens any side of a leaf box that contains broad empty padding (>26%)
     * so floating subjects, logos, and buttons match their real visual footprint.
     */
    private fun snapBoxToActiveCore(
        box: RectFNorm,
        gw: Int,
        gh: Int,
        salience: FloatArray,
    ): RectFNorm {
        val gx0 = (box.left * gw).toInt().coerceIn(0, gw - 1)
        val gx1 = (box.right * gw).toInt().coerceIn(gx0 + 1, gw)
        val gy0 = (box.top * gh).toInt().coerceIn(0, gh - 1)
        val gy1 = (box.bottom * gh).toInt().coerceIn(gy0 + 1, gh)

        val sw = gx1 - gx0
        val sh = gy1 - gy0
        if (sw < 6 || sh < 6) return box

        val rowE = FloatArray(sh)
        var maxRow = 0f
        for (dy in 0 until sh) {
            var s = 0f
            val rowOff = (gy0 + dy) * gw
            for (gx in gx0 until gx1) s += salience[rowOff + gx]
            rowE[dy] = s / sw
            if (rowE[dy] > maxRow) maxRow = rowE[dy]
        }

        val colE = FloatArray(sw)
        var maxCol = 0f
        for (dx in 0 until sw) {
            var s = 0f
            val gx = gx0 + dx
            for (gy in gy0 until gy1) s += salience[gy * gw + gx]
            colE[dx] = s / sh
            if (colE[dx] > maxCol) maxCol = colE[dx]
        }

        if (maxRow < 0.08f || maxCol < 0.08f) return box

        val rt = maxRow * 0.22f
        val ct = maxCol * 0.22f
        var topTrim = 0
        while (topTrim < sh / 3 && rowE[topTrim] < rt) topTrim++
        var botTrim = sh - 1
        while (botTrim > sh * 2 / 3 && rowE[botTrim] < rt) botTrim--
        var leftTrim = 0
        while (leftTrim < sw / 3 && colE[leftTrim] < ct) leftTrim++
        var rightTrim = sw - 1
        while (rightTrim > sw * 2 / 3 && colE[rightTrim] < ct) rightTrim--

        val newL = if (leftTrim.toFloat() / sw > 0.14f) {
            (box.left + box.width * (leftTrim.toFloat() / sw * 0.72f)).coerceAtMost(box.right - 0.14f)
        } else box.left
        val newR = if ((sw - 1 - rightTrim).toFloat() / sw > 0.14f) {
            (box.right - box.width * ((sw - 1 - rightTrim).toFloat() / sw * 0.72f)).coerceAtLeast(newL + 0.14f)
        } else box.right
        val newT = if (topTrim.toFloat() / sh > 0.16f) {
            (box.top + box.height * (topTrim.toFloat() / sh * 0.72f)).coerceAtMost(box.bottom - 0.09f)
        } else box.top
        val newB = if ((sh - 1 - botTrim).toFloat() / sh > 0.16f) {
            (box.bottom - box.height * ((sh - 1 - botTrim).toFloat() / sh * 0.72f)).coerceAtLeast(newT + 0.09f)
        } else box.bottom

        return RectFNorm(newL, newT, newR, newB)
    }

    private fun computeBlockFeatures(
        box: RectFNorm,
        allBoxes: List<RectFNorm>,
        gw: Int,
        gh: Int,
        salience: FloatArray,
        textMap: FloatArray,
        photoMap: FloatArray,
        cellR: FloatArray,
        cellG: FloatArray,
        cellB: FloatArray,
    ): BlockFeatures {
        val gx0 = (box.left * gw).toInt().coerceIn(0, gw - 1)
        val gx1 = (box.right * gw).toInt().coerceIn(gx0 + 1, gw)
        val gy0 = (box.top * gh).toInt().coerceIn(0, gh - 1)
        val gy1 = (box.bottom * gh).toInt().coerceIn(gy0 + 1, gh)

        var sumS = 0f
        var sumT = 0f
        var sumP = 0f
        var count = 0
        val distinctBins = HashSet<Int>()

        val rowText = FloatArray(max(1, gy1 - gy0))
        for (dy in 0 until max(1, gy1 - gy0)) {
            val gy = gy0 + dy
            var rt = 0f
            for (gx in gx0 until gx1) {
                val idx = gy * gw + gx
                sumS += salience[idx]
                sumT += textMap[idx]
                sumP += photoMap[idx]
                rt += textMap[idx]
                val rq = (cellR[idx].toInt() shr 5) and 0x7
                val gq = (cellG[idx].toInt() shr 5) and 0x7
                val bq = (cellB[idx].toInt() shr 5) and 0x7
                distinctBins.add((rq shl 6) or (gq shl 3) or bq)
                count++
            }
            rowText[dy] = rt / max(1, gx1 - gx0)
        }

        val avgS = sumS / max(1, count)
        val avgT = (sumT / max(1, count)).coerceIn(0f, 1.5f)
        val avgP = (sumP / max(1, count)).coerceIn(0f, 1.5f)

        val colorDiversity = (distinctBins.size.toFloat() / 24f).coerceIn(0f, 1f)

        // Inter-line rhythm periodicity separates multi-line typography from solid pictorial areas
        val meanRowT = rowText.average().toFloat()
        var activeRows = 0
        var runLengths = 0
        var currentRun = 0
        var rowSwitches = 0
        var prevActive = false
        for (rv in rowText) {
            val act = rv > meanRowT * 1.04f && rv > 0.08f
            if (act != prevActive) {
                rowSwitches++
                prevActive = act
            }
            if (act) {
                currentRun++
            } else if (currentRun > 0) {
                activeRows++
                runLengths += currentRun
                currentRun = 0
            }
        }
        if (currentRun > 0) {
            activeRows++
            runLengths += currentRun
        }
        val scanlinePeriodicity = (rowSwitches.toFloat() / max(2f, rowText.size * 0.45f)).coerceIn(0f, 1f)
        val avgStrokeHeight = if (activeRows > 0) (runLengths.toFloat() / activeRows) / gh else 0f

        val adjustedT = avgT * (0.75f + 0.45f * scanlinePeriodicity)
        val adjustedP = avgP * (0.70f + 0.50f * colorDiversity)
        val totalModality = adjustedT + adjustedP + 0.001f

        val textDensity = (adjustedT / totalModality).coerceIn(0f, 1f)
        val visualRichness = (adjustedP / totalModality).coerceIn(0f, 1f)

        val overlapsY = allBoxes.count { other ->
            other !== box && min(other.bottom, box.bottom) - max(other.top, box.top) > min(other.height, box.height) * 0.45f
        }

        return BlockFeatures(
            rect = box,
            textDensity = textDensity,
            visualRichness = visualRichness,
            meanSalience = avgS,
            peakStrokeHeight = avgStrokeHeight,
            scanlinePeriodicity = scanlinePeriodicity,
            colorDiversity = colorDiversity,
            rowCountEstimate = activeRows,
            isSingleColumnBand = overlapsY == 0,
        )
    }

    private fun assignPosterRoles(features: List<BlockFeatures>): List<PosterBlock> {
        if (features.isEmpty()) return emptyList()

        val roles = Array<PosterRole?>(features.size) { null }
        val customLabels = Array<String?>(features.size) { null }

        // 1. Visual Hook: highest visual centerpiece (large area + visual richness + chromatic variety + center focus)
        var bestHookIdx = -1
        var bestHookScore = -1f
        features.forEachIndexed { i, f ->
            val centrality = 1f - abs(f.rect.top + f.rect.height * 0.5f - 0.50f)
            val areaFactor = f.rect.area
            val aspectPenalty = if (f.rect.height < 0.17f && f.rect.width > 0.6f) 0.32f else 1f
            val score = areaFactor * (0.40f + f.visualRichness + 0.25f * f.colorDiversity) *
                (0.65f + 0.5f * centrality) * aspectPenalty
            if (score > bestHookScore) {
                bestHookScore = score
                bestHookIdx = i
            }
        }
        if (bestHookIdx >= 0) {
            roles[bestHookIdx] = PosterRole.VISUAL_HOOK
        }

        val pairedRowCount = features.count { !it.isSingleColumnBand && it.rect.height in 0.13f..0.34f }
        val isAlternatingGrid = pairedRowCount >= 4 && features.size >= 5

        // 2. Headline: strongest typographic prominence + stroke scale
        var bestHeadlineIdx = -1
        var bestHeadlineScore = -1f
        features.forEachIndexed { i, f ->
            if (roles[i] != null) return@forEachIndexed
            val cy = (f.rect.top + f.rect.bottom) * 0.5f
            val widthBonus = if (f.rect.width > 0.52f) 1.38f else 0.85f
            val posBonus = when {
                cy < 0.40f -> 1.38f
                cy > 0.60f && f.rect.width > 0.48f -> 1.12f
                else -> 0.80f
            }
            val score = (f.textDensity * 0.68f + f.peakStrokeHeight * 4.5f + f.scanlinePeriodicity * 0.25f) *
                widthBonus * posBonus * (0.35f + min(0.28f, f.rect.area))
            if (score > bestHeadlineScore) {
                bestHeadlineScore = score
                bestHeadlineIdx = i
            }
        }
        if (bestHeadlineIdx >= 0) {
            roles[bestHeadlineIdx] = PosterRole.HEADLINE
        }

        // Handle Z-pattern alternating splits (e.g., Headline | Visual / Visual | Headline)
        if (isAlternatingGrid) {
            features.forEachIndexed { i, f ->
                if (roles[i] != null) return@forEachIndexed
                if (!f.isSingleColumnBand && f.rect.height in 0.13f..0.34f) {
                    if (f.visualRichness + f.colorDiversity * 0.25f >= f.textDensity) {
                        roles[i] = PosterRole.VISUAL_HOOK
                        customLabels[i] = "Visual"
                    } else {
                        roles[i] = PosterRole.HEADLINE
                    }
                }
            }
        }

        // 3. Logo: small corner/header badge
        features.forEachIndexed { i, f ->
            if (roles[i] != null) return@forEachIndexed
            val cy = (f.rect.top + f.rect.bottom) * 0.5f
            val isSmallTopCorner = cy < 0.21f && f.rect.area < 0.14f && (f.rect.width < 0.58f || f.rect.height < 0.12f)
            val isSmallBottomRightCorner = cy > 0.79f && f.rect.area < 0.10f && f.rect.left > 0.42f
            if (isSmallTopCorner) {
                roles[i] = PosterRole.LOGO
            } else if (isSmallBottomRightCorner && roles.none { it == PosterRole.LOGO }) {
                roles[i] = PosterRole.LOGO
            }
        }

        // 4. CTA: compact badge / QR / button zone at lower region
        features.forEachIndexed { i, f ->
            if (roles[i] != null) return@forEachIndexed
            val cy = (f.rect.top + f.rect.bottom) * 0.5f
            if (cy > 0.70f && f.rect.area < 0.12f && f.rect.width < 0.65f) {
                roles[i] = PosterRole.CTA
            }
        }

        // 5. Subheadline, Side-Rail Description, Foreground, Framing
        val headlineFeature = features.getOrNull(bestHeadlineIdx)
        val headlineBottom = headlineFeature?.rect?.bottom ?: 0.30f
        val headlineStroke = headlineFeature?.peakStrokeHeight ?: 0.05f

        features.forEachIndexed { i, f ->
            if (roles[i] != null) return@forEachIndexed
            val cy = (f.rect.top + f.rect.bottom) * 0.5f
            val isSideRail = !f.isSingleColumnBand && f.rect.width < 0.44f && f.rect.height > 0.18f
            val isBelowHeadlineBand = f.rect.top >= headlineBottom - 0.04f &&
                f.rect.top < 0.48f &&
                f.rect.height < 0.14f &&
                f.rect.width > 0.45f &&
                f.peakStrokeHeight <= headlineStroke * 0.90f &&
                roles.none { it == PosterRole.SUBHEADLINE }

            roles[i] = when {
                isSideRail -> PosterRole.DESCRIPTION
                isBelowHeadlineBand -> PosterRole.SUBHEADLINE
                cy > 0.78f && f.visualRichness > 0.52f && f.rect.width > 0.66f -> PosterRole.FOREGROUND
                cy > 0.80f && f.rect.width > 0.68f && roles.any { it == PosterRole.DESCRIPTION } -> PosterRole.FRAMING
                else -> PosterRole.DESCRIPTION
            }
        }

        return features.mapIndexed { idx, f ->
            val role = roles[idx] ?: PosterRole.DESCRIPTION
            PosterBlock(
                id = idx + 1,
                left = f.rect.left,
                top = f.rect.top,
                right = f.rect.right,
                bottom = f.rect.bottom,
                role = role,
                displayLabel = customLabels[idx] ?: role.displayLabel,
                textDensity = f.textDensity,
                visualRichness = f.visualRichness,
            )
        }
    }

    private fun sortReadingOrder(blocks: List<PosterBlock>): List<PosterBlock> {
        val sorted = blocks.sortedWith(
            compareBy<PosterBlock> { (it.top * 5f).roundToInt() }.thenBy { it.left }
        )
        return sorted.mapIndexed { idx, block ->
            block.copy(readingOrder = idx + 1)
        }
    }

    private fun classifyCompositionPattern(blocks: List<PosterBlock>): String {
        val hasSideRail = blocks.any { it.width < 0.42f && it.height > 0.25f }
        val twoSideRails = blocks.count { it.width < 0.36f && it.height > 0.24f } >= 2
        val zigZagCount = blocks.count { it.displayLabel == "Visual" }
        val head = blocks.firstOrNull { it.role == PosterRole.HEADLINE }
        val hook = blocks.firstOrNull { it.role == PosterRole.VISUAL_HOOK }

        return when {
            zigZagCount >= 2 -> "Alternating Z-Pattern Grid"
            twoSideRails -> "3-Column Framed Poster"
            hasSideRail -> "Editorial Rail + Hero Visual"
            head != null && hook != null && head.centerY > hook.centerY -> "Visual First + Bottom Headline"
            blocks.any { it.role == PosterRole.LOGO } -> "Branded Stacked Hierarchy"
            else -> "Top Headline + Focal Hero"
        }
    }

    private fun buildDesignNote(
        blocks: List<PosterBlock>,
        hookPct: Int,
        patternTitle: String,
    ): String {
        val hasCta = blocks.any { it.role == PosterRole.CTA }
        val hasDesc = blocks.any { it.role == PosterRole.DESCRIPTION }
        val parts = mutableListOf<String>()
        parts += "$patternTitle across ${blocks.size} structural zones."
        parts += "Visual Hook commands ~$hookPct% of the frame."
        if (hasDesc && hasCta) {
            parts += "Copy and CTA guide the eye cleanly from scan to action."
        } else if (hasDesc) {
            parts += "Supporting Description balances the focal mass cleanly."
        }
        return parts.joinToString(" ")
    }

    private fun collectLeaves(node: AnatomyTree): List<RectFNorm> {
        return when (node) {
            is AnatomyTree.Leaf -> listOf(node.rect)
            is AnatomyTree.Split -> node.children.flatMap { collectLeaves(it) }
        }
    }

    private fun convertTreeToLayoutNode(tree: AnatomyTree): LayoutEngine.LayoutNode {
        return when (tree) {
            is AnatomyTree.Leaf -> LayoutEngine.LayoutNode.Split("h", listOf(1.0), null, null)
            is AnatomyTree.Split -> {
                val safeRatios = tree.ratios.map { max(0.15, it) }
                val childNodes = tree.children.map { child ->
                    when (child) {
                        is AnatomyTree.Leaf -> null
                        is AnatomyTree.Split -> convertTreeToLayoutNode(child)
                    }
                }
                LayoutEngine.LayoutNode.Split(
                    direction = tree.direction,
                    ratios = safeRatios,
                    slants = null,
                    children = if (childNodes.all { it == null }) null else childNodes
                )
            }
        }
    }

    private fun buildLayoutNodeFromLeaves(leaves: List<RectFNorm>): LayoutEngine.LayoutNode {
        return LayoutEngine.LayoutNode.Split(
            direction = "h",
            ratios = leaves.map { max(0.15, it.height.toDouble()) },
            slants = null,
            children = null
        )
    }
}
