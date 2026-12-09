package app.palettez.grid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GridAnalysisTest {

    @Test
    fun GA3_detectsThreeColumnLayoutWithMargins() {
        val w = 300
        val h = 400
        val pixels = IntArray(w * h) { 0xFFFFFFFF.toInt() } // White background

        // Draw 3 darker columns with 20px margins and 10px gutters
        // Margins: 20px on left and right -> inner width = 260px
        // 3 columns: col width ~ 80px, gutters at ~100px and ~190px
        for (y in 20 until 380) {
            for (x in 20 until 100) {
                pixels[y * w + x] = 0xFF202020.toInt()
            }
            for (x in 110 until 190) {
                pixels[y * w + x] = 0xFF202020.toInt()
            }
            for (x in 200 until 280) {
                pixels[y * w + x] = 0xFF202020.toInt()
            }
        }

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels
        )

        assertEquals("Should detect 3 columns", 3, result.estimatedColumns)
        assertTrue("Confidence should be above 70%", result.confidence >= 70)
        assertTrue("Left margin should be positive", result.estimatedMarginLeft > 0)
        assertTrue("Right margin should be positive", result.estimatedMarginRight > 0)
        assertTrue("Gutter should be positive", result.estimatedGutterPx > 0)
        assertNotNull("Should detect a layout family", result.detectedFamily)
    }

    @Test
    fun GA4_aspectRatioAndFamilyClassification() {
        val w = 200
        val h = 400
        val pixels = IntArray(w * h) { 0xFFEFE9DF.toInt() }

        // Two tall stacks
        for (y in 20 until 380) {
            for (x in 20 until 95) {
                pixels[y * w + x] = 0xFF151515.toInt()
            }
            for (x in 105 until 180) {
                pixels[y * w + x] = 0xFF151515.toInt()
            }
        }

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 2160,
            sampleW = w,
            sampleH = h,
            pixels = pixels
        )

        assertEquals("Stacks should detect 2 columns", 2, result.estimatedColumns)
        assertEquals("Tall portrait should classify into stacks", "stacks", result.detectedFamily.key)
    }

    @Test
    fun GA6_gridSpecConversion() {
        val w = 200
        val h = 200
        val pixels = IntArray(w * h) { 0xFFFFFFFF.toInt() }

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1080,
            sampleW = w,
            sampleH = h,
            pixels = pixels
        )

        val spec = result.toGridSpec()
        assertEquals(1080, spec.width)
        assertEquals(1080, spec.height)
        assertEquals(result.estimatedColumns, spec.columns)
        assertEquals(result.estimatedGutterPx, spec.gutter)
        assertEquals(result.estimatedMarginLeft, spec.marginLeft)
    }

    /**
     * Requirement GR-1:
     * Standard column & row grid specifications with defaults.
     */
    @Test
    fun GR1_gridDefaultsAndGeometry() {
        val spec = GridSpec()
        assertEquals(1080, spec.width)
        assertEquals(1080, spec.height)
        assertEquals(12, spec.columns)
        assertEquals(20, spec.gutter)
        assertEquals(60, spec.marginTop)

        val geom = spec.geometry()
        assertEquals(960f, geom.innerW) // 1080 - 60 - 60
        assertEquals(12, geom.colX.size)
        assertTrue(geom.colW > 0)
    }

    /**
     * Requirement GR-2:
     * Preset canvas sizes match standard industry dimensions.
     */
    @Test
    fun GR2_presetCanvasSizes() {
        assertTrue(GridPresets.any { it.label == "Instagram post" && it.width == 1080 && it.height == 1080 })
        assertTrue(GridPresets.any { it.label == "Story / Reel" && it.width == 1080 && it.height == 1920 })
        assertTrue(GridPresets.any { it.label == "HD slide" && it.width == 1920 && it.height == 1080 })
    }

    /**
     * Requirement GR-3:
     * Margin & gutter controls with clamping and summary string.
     */
    @Test
    fun GR3_clampingAndSummary() {
        val spec = GridSpec(width = 5000, height = -10, columns = 60, gutter = -5)
        assertEquals(MAX_SIDE, spec.w)
        assertEquals(16, spec.h)
        assertEquals(48, spec.cols)
        assertEquals(0, spec.gut)

        val summary = spec.summary()
        assertTrue(summary.contains("px"))
    }

    /**
     * Requirement GR-4:
     * Aspect ratio controls, center lines, and rule of thirds guides.
     */
    @Test
    fun GR4_centerLinesAndThirds() {
        val spec = GridSpec(centerLines = true, thirds = true)
        val svg = spec.toSvg()
        assertTrue(svg.contains("stroke-dasharray"))
        assertTrue(svg.contains("id=\"grid\""))
        assertTrue(svg.contains("id=\"margins\""))
    }

    /**
     * Requirement GR-7:
     * Export grid as CSS and SVG.
     */
    @Test
    fun GR7_exportCssAndSvg() {
        val spec = GridSpec(columns = 12, gutter = 24)
        val css = spec.toCss()
        assertTrue(css.contains(".container {"))
        assertTrue(css.contains("grid-template-columns: repeat(12, 1fr);"))
        assertTrue(css.contains("gap: 24px;"))

        val svg = spec.toSvg()
        assertTrue(svg.startsWith("<svg"))
        assertTrue(svg.endsWith("</svg>"))
    }

    /**
     * Requirement GR-8:
     * Serialization: GridSpec toJson and fromJson round-trips cleanly.
     */
    @Test
    fun GR8_jsonRoundTrip() {
        val original = GridSpec(width = 1920, height = 1080, columns = 16, gutter = 32, centerLines = true)
        val json = original.toJson()
        val restored = GridSpec.fromJson(json)
        assertEquals(original.width, restored.width)
        assertEquals(original.height, restored.height)
        assertEquals(original.columns, restored.columns)
        assertEquals(original.gutter, restored.gutter)
        assertEquals(original.centerLines, restored.centerLines)
    }

    /**
     * Requirement GR-5:
     * On-device reverse grid analysis estimates columns and gutters.
     */
    @Test
    fun GR5_reverseGridDetection() {
        val w = 100
        val h = 100
        val pixels = IntArray(w * h) { 0xFFFFFFFF.toInt() }
        val result = GridAnalysisEngine.analyzePixels(1080, 1080, w, h, pixels)
        assertTrue(result.estimatedColumns in 1..12)
        assertNotNull(result.detectedFamily)
    }

    /**
     * Requirement GR-6:
     * Column and row guidelines preview geometry calculation.
     */
    @Test
    fun GR6_guidelinesPreviewCalculation() {
        val spec = GridSpec(columns = 6, rows = 4, gutter = 16)
        val geom = spec.geometry()
        assertEquals(6, geom.colX.size)
        assertEquals(4, geom.rowY.size)
        assertTrue(geom.colW > 0)
        assertTrue(geom.rowH > 0)
    }

    /**
     * Requirement GA-7:
     * Poster anatomy segmentation identifies top headline text band, large visual focal hook,
     * and footer copy/CTA block, ordered cleanly and convertible to blueprint SVG and LayoutNode.
     */
    @Test
    fun GA7_extractsPosterAnatomyBlocksAndRoles() {
        val w = 180
        val h = 240
        val pixels = IntArray(w * h) { 0xFFFBF8F3.toInt() } // Cream ground

        // 1. Top high-contrast Headline stripe pattern (bars simulating bold text strokes)
        for (y in 20 until 52) {
            for (x in 18 until 162) {
                val isStroke = ((x / 6) + (y / 8)) % 2 == 0
                pixels[y * w + x] = if (isStroke) 0xFF151515.toInt() else 0xFFFBF8F3.toInt()
            }
        }

        // 2. Central richly colored Visual Hook block
        for (y in 68 until 178) {
            for (x in 22 until 158) {
                val r = (180 + ((x * 3) % 70)).coerceIn(0, 255)
                val g = (80 + ((y * 2) % 90)).coerceIn(0, 255)
                val b = (40 + (((x + y) * 2) % 80)).coerceIn(0, 255)
                pixels[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }

        // 3. Bottom-right compact CTA pill
        for (y in 196 until 220) {
            for (x in 98 until 162) {
                val isBorderOrText = y < 199 || y > 216 || ((x / 4) % 2 == 0 && y in 204..212)
                pixels[y * w + x] = if (isBorderOrText) 0xFF151515.toInt() else 0xFFA7D86E.toInt()
            }
        }

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels
        )

        assertTrue("Should detect multiple anatomy blocks", result.detectedBlocks.size >= 3)
        assertTrue(
            "Should detect Visual Hook role",
            result.detectedBlocks.any { it.role == PosterRole.VISUAL_HOOK }
        )
        assertTrue(
            "Should detect Headline role",
            result.detectedBlocks.any { it.role == PosterRole.HEADLINE }
        )
        assertTrue("All blocks meet minimum width threshold", result.detectedBlocks.all { it.width >= 0.145f })
        val svg = result.toBlueprintSvg(theme = WireframeTheme.PALETTEZ_BOLD)
        assertTrue(svg.contains("<svg"))
        assertTrue(svg.contains("id=\"dot-paper\""))
        assertTrue(svg.contains("Visual Hook"))
        assertTrue(svg.contains("</svg>"))

        val tpl = result.toCustomLayoutTemplate()
        assertEquals("Analyzed Poster", tpl.name)
    }

    /**
     * Requirement GA-8:
     * Side-rail editorial flyers segment horizontal columns cleanly beside tall focal hero blocks.
     */
    @Test
    fun GA8_extractsSideRailEditorialPosterLayout() {
        val w = 180
        val h = 240
        val pixels = IntArray(w * h) { 0xFF1040B8.toInt() } // Bold cobalt blue poster background

        // Left narrow vertical copy rail
        for (y in 24 until 92) {
            for (x in 14 until 44) {
                val isLine = (y % 7 < 3) && (x % 4 < 2)
                pixels[y * w + x] = if (isLine) 0xFFFFFFFF.toInt() else 0xFF1040B8.toInt()
            }
        }

        // Tall center hero visual hook
        for (y in 20 until 182) {
            for (x in 58 until 136) {
                val g = (190 + (y % 55)).coerceIn(0, 255)
                pixels[y * w + x] = (0xFF shl 24) or (215 shl 16) or (g shl 8) or 45
            }
        }

        // Bottom bold headline block
        for (y in 196 until 226) {
            for (x in 28 until 156) {
                val stroke = ((x / 7) + (y / 9)) % 2 == 0
                pixels[y * w + x] = if (stroke) 0xFFFFFFFF.toInt() else 0xFF1040B8.toInt()
            }
        }

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels
        )

        assertTrue("Should detect at least 2 distinct spatial blocks", result.detectedBlocks.size >= 2)
        assertTrue(
            "Reading flow should be non-empty",
            result.hierarchyFlow.isNotBlank()
        )
        assertTrue(
            "Custom layout conversion renders cleanly",
            app.palettez.layout.LayoutEngine.renderLayout(result.toCustomLayoutTemplate().node, 300.0, 400.0).panelCount >= 2
        )
    }

    /**
     * Requirement GA-9:
     * Split-tone two-color backgrounds (e.g. orange top + cream base) do not pollute
     * foreground block detection; Logo corner, central Visual Hook, and Headline are detected.
     */
    @Test
    fun GA9_splitTonePosterClassification() {
        val w = 180
        val h = 240
        // Smooth two-tone backdrop: warm mango orange upper half, soft cream lower half
        val pixels = IntArray(w * h) { idx ->
            val y = idx / w
            if (y < 95) 0xFFF4A100.toInt() else 0xFFFFF8EC.toInt()
        }

        // Top-right corner Logo mark
        for (y in 12 until 34) {
            for (x in 118 until 166) {
                val stroke = ((x / 4) + (y / 4)) % 2 == 0
                pixels[y * w + x] = if (stroke) 0xFFFFFFFF.toInt() else 0xFFF4A100.toInt()
            }
        }

        // Center colorful product Visual Hook overlapping split background line
        for (y in 48 until 152) {
            for (x in 44 until 136) {
                val r = (190 + ((x * 2) % 60)).coerceIn(0, 255)
                val g = (110 + ((y * 3) % 100)).coerceIn(0, 255)
                val b = (30 + (((x + y) * 2) % 50)).coerceIn(0, 255)
                pixels[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }

        // Bold dark Headline below product
        for (y in 170 until 202) {
            for (x in 28 until 152) {
                val stroke = ((x / 6) + (y / 7)) % 2 == 0
                pixels[y * w + x] = if (stroke) 0xFFE68900.toInt() else 0xFFFFF8EC.toInt()
            }
        }

        // Compact Description footer strip
        for (y in 212 until 228) {
            for (x in 34 until 146) {
                val thinLine = (y % 4 == 0) && ((x / 3) % 2 == 0)
                pixels[y * w + x] = if (thinLine) 0xFF7A6855.toInt() else 0xFFFFF8EC.toInt()
            }
        }

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels,
            detailLevel = AnalysisDetailLevel.BALANCED
        )

        assertTrue("Split-tone poster should yield >= 3 blocks", result.detectedBlocks.size >= 3)
        assertTrue(
            "Should identify central Visual Hook",
            result.detectedBlocks.any { it.role == PosterRole.VISUAL_HOOK }
        )
        assertTrue(
            "Should extract non-empty 5-color Flyer Color DNA",
            result.dominantColorsHex.size >= 2 && result.dominantColorsHex.all { it.startsWith("#") }
        )
    }

    /**
     * Requirement GA-10:
     * Three-column flanked layouts (left copy rail | central hero | right copy rail)
     * detect flanking Description zones cleanly.
     */
    @Test
    fun GA10_threeColumnFlankedPosterLayout() {
        val w = 180
        val h = 240
        val pixels = IntArray(w * h) { 0xFFFBF8F3.toInt() }

        // Top Headline banner
        for (y in 16 until 52) {
            for (x in 20 until 160) {
                val stroke = ((x / 6) + (y / 8)) % 2 == 0
                pixels[y * w + x] = if (stroke) 0xFF3E2FA0.toInt() else 0xFFFBF8F3.toInt()
            }
        }

        // Left & right narrow copy rails flanking central hero
        for (y in 70 until 182) {
            for (x in 14 until 46) {
                val thinLine = (y % 6 < 2) && (x % 4 < 2)
                pixels[y * w + x] = if (thinLine) 0xFF2D2926.toInt() else 0xFFFBF8F3.toInt()
            }
            for (x in 134 until 166) {
                val thinLine = (y % 6 < 2) && (x % 4 < 2)
                pixels[y * w + x] = if (thinLine) 0xFF2D2926.toInt() else 0xFFFBF8F3.toInt()
            }
        }

        // Central richly illustrated Visual Hook
        for (y in 68 until 184) {
            for (x in 62 until 118) {
                val r = (220 - (x % 40)).coerceIn(0, 255)
                val g = (140 + (y % 60)).coerceIn(0, 255)
                val b = (110 + ((x + y) % 50)).coerceIn(0, 255)
                pixels[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            }
        }

        // Bottom footer band
        for (y in 198 until 224) {
            for (x in 24 until 156) {
                val thinLine = (y % 5 == 0) && ((x / 3) % 2 == 0)
                pixels[y * w + x] = if (thinLine) 0xFF151515.toInt() else 0xFFFBF8F3.toInt()
            }
        }

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels,
            detailLevel = AnalysisDetailLevel.DETAILED
        )

        assertTrue("3-column poster should detect >= 4 blocks", result.detectedBlocks.size >= 4)
        assertTrue(
            "Should detect Headline",
            result.detectedBlocks.any { it.role == PosterRole.HEADLINE }
        )
        assertTrue(
            "Should detect Visual Hook",
            result.detectedBlocks.any { it.role == PosterRole.VISUAL_HOOK }
        )
    }

    /**
     * Requirement GA-11:
     * AnalysisDetailLevel controls layout segmentation granularity (Simple <= Detailed),
     * and SVG export embeds alignment guides cleanly.
     */
    @Test
    fun GA11_detailLevelChangesGranularityAndExportsGuides() {
        val w = 180
        val h = 240
        val pixels = IntArray(w * h) { 0xFFFFFFFF.toInt() }

        // Alternating 3-row Z-pattern: [Text | Visual], [Visual | Text], [Text | Visual]
        val rows = listOf(22 to 76, 90 to 144, 158 to 212)
        rows.forEachIndexed { idx, (y0, y1) ->
            val leftIsText = idx % 2 == 0
            val textX = if (leftIsText) (18 until 82) else (98 until 162)
            val visX = if (leftIsText) (98 until 162) else (18 until 82)
            for (y in y0 until y1) {
                for (x in textX) {
                    val stroke = ((x / 5) + (y / 7)) % 2 == 0
                    pixels[y * w + x] = if (stroke) 0xFF151515.toInt() else 0xFFFFFFFF.toInt()
                }
                for (x in visX) {
                    val r = (80 + ((x * 2) % 140)).coerceIn(0, 255)
                    val g = (140 + ((y * 2) % 100)).coerceIn(0, 255)
                    pixels[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or 90
                }
            }
        }

        val simpleRes = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels,
            detailLevel = AnalysisDetailLevel.SIMPLE
        )
        val detailedRes = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels,
            detailLevel = AnalysisDetailLevel.DETAILED
        )

        assertTrue("Simple mode respects max 4 blocks", simpleRes.detectedBlocks.size <= 4)
        assertTrue(
            "Detailed mode splits >= Simple mode (${detailedRes.detectedBlocks.size} vs ${simpleRes.detectedBlocks.size})",
            detailedRes.detectedBlocks.size >= simpleRes.detectedBlocks.size
        )
        val svgWithGuides = detailedRes.toBlueprintSvg(theme = WireframeTheme.POSTER_PALETTE, includeGuides = true)
        assertTrue("SVG should contain alignment-guides group", svgWithGuides.contains("id=\"alignment-guides\""))
        val monoSvg = detailedRes.toBlueprintSvg(theme = WireframeTheme.STUDIO_MONO, includeGuides = false)
        assertTrue("Studio Mono SVG renders cleanly", monoSvg.contains("#FBF8F3"))
    }

    /**
     * Requirement GA-12:
     * Hybrid OCR + Text-Subtracted Saliency merges stacked display lines, classifies
     * typography roles by glyph height, isolates Visual Hook over bold backdrops,
     * and matches Editorial Rail archetype.
     */
    @Test
    fun GA12_hybridOcrTextSubtractedVisualHookAndEditorialArchetype() {
        val w = 180
        val h = 240
        val pixels = IntArray(w * h) { 0xFF0E3AB5.toInt() } // Bold cobalt backdrop

        // Rich center-right Visual Hook object
        for (y in 44 until 184) {
            for (x in 72 until 148) {
                val r = (180 + ((x * 2) % 70)).coerceIn(0, 255)
                val g = (210 + ((y * 2) % 40)).coerceIn(0, 255)
                pixels[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or 40
            }
        }

        // Simulated OCR blocks matching stacked bottom headline + tall left editorial rail + top corner mark
        val ocr = listOf(
            RecognizedTextRegion(
                left = 0.08f,
                top = 0.08f,
                right = 0.34f,
                bottom = 0.14f,
                text = "BRAND STUDIO",
                lineCount = 1,
                medianLineHeightNorm = 0.022f
            ),
            RecognizedTextRegion(
                left = 0.08f,
                top = 0.22f,
                right = 0.30f,
                bottom = 0.56f,
                text = "Push through every limit you see today.\nStay consistent.",
                lineCount = 5,
                medianLineHeightNorm = 0.020f
            ),
            // Two close lines that should merge into one Headline cluster
            RecognizedTextRegion(
                left = 0.28f,
                top = 0.78f,
                right = 0.88f,
                bottom = 0.85f,
                text = "PUSH THE",
                lineCount = 1,
                medianLineHeightNorm = 0.062f
            ),
            RecognizedTextRegion(
                left = 0.28f,
                top = 0.86f,
                right = 0.88f,
                bottom = 0.93f,
                text = "LIMITS",
                lineCount = 1,
                medianLineHeightNorm = 0.062f
            )
        )

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels,
            detailLevel = AnalysisDetailLevel.BALANCED,
            recognizedTexts = ocr
        )

        assertTrue("Should flag OCR hybrid execution", result.usedOnDeviceOcr)
        assertTrue("Should classify largest text cluster as Headline", result.detectedBlocks.any { it.role == PosterRole.HEADLINE })
        assertTrue("Should classify narrow left copy block as Description", result.detectedBlocks.any { it.role == PosterRole.DESCRIPTION && it.width < 0.42f })
        assertTrue("Should isolate center Visual Hook", result.detectedBlocks.any { it.role == PosterRole.VISUAL_HOOK })
        assertEquals(PosterArchetype.EDITORIAL_RAIL, result.matchedArchetype)
    }

    /**
     * Requirement GA-13:
     * OCR CTA keyword + lower-pill heuristic isolates action triggers cleanly while keeping
     * large display titles as Headline and Subheadline below.
     */
    @Test
    fun GA13_hybridOcrDetectsCtaPillAndSubheadline() {
        val w = 180
        val h = 240
        val pixels = IntArray(w * h) { 0xFF7CB342.toInt() } // Fresh kiwi green

        // Left visual subject
        for (y in 84 until 208) {
            for (x in 16 until 108) {
                val r = (120 + (y % 80)).coerceIn(0, 255)
                val g = (170 + (x % 60)).coerceIn(0, 255)
                pixels[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or 50
            }
        }

        val ocr = listOf(
            RecognizedTextRegion(0.16f, 0.08f, 0.86f, 0.24f, "KIWI JUICE", 2, 0.070f),
            RecognizedTextRegion(0.18f, 0.26f, 0.84f, 0.34f, "Fresh cold pressed daily", 1, 0.028f),
            RecognizedTextRegion(0.62f, 0.82f, 0.90f, 0.90f, "shop now", 1, 0.026f),
        )

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels,
            detailLevel = AnalysisDetailLevel.BALANCED,
            recognizedTexts = ocr
        )

        assertTrue("Should detect Headline", result.detectedBlocks.any { it.role == PosterRole.HEADLINE })
        assertTrue("Should detect Subheadline", result.detectedBlocks.any { it.role == PosterRole.SUBHEADLINE })
        assertTrue("Should detect CTA action block", result.detectedBlocks.any { it.role == PosterRole.CTA })
        assertTrue("Should detect Visual Hook", result.detectedBlocks.any { it.role == PosterRole.VISUAL_HOOK })
    }

    /**
     * Requirement GA-14:
     * Archetype matcher distinguishes Visual-First Showcase (Visual Hook above bold bottom Headline)
     * from Stacked Hero Hierarchy cleanly.
     */
    @Test
    fun GA14_archetypeMatcherDistinguishesVisualFirstVsStackedHero() {
        val w = 180
        val h = 240
        val pixels = IntArray(w * h) { 0xFFFFF8EC.toInt() }

        // Upper-center visual focal mass
        for (y in 44 until 152) {
            for (x in 36 until 144) {
                val r = (220 + (x % 30)).coerceIn(0, 255)
                val g = (120 + (y % 90)).coerceIn(0, 255)
                pixels[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or 35
            }
        }

        val visualFirstOcr = listOf(
            RecognizedTextRegion(0.64f, 0.07f, 0.90f, 0.14f, "MANGO", 1, 0.026f),
            RecognizedTextRegion(0.18f, 0.72f, 0.82f, 0.84f, "MANGO JUICE", 1, 0.068f),
            RecognizedTextRegion(0.14f, 0.86f, 0.86f, 0.93f, "Cold pressed natural fruit blend available daily", 2, 0.018f),
        )

        val res = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels,
            recognizedTexts = visualFirstOcr
        )

        assertEquals(PosterArchetype.VISUAL_FIRST, res.matchedArchetype)
    }

    /**
     * Requirement GA-15:
     * Regression guard for partially missed OCR (e.g. stylized display headline + product label):
     * Visual XY-Cut still captures the stylized top Headline and large central Visual Hook
     * without letting small embedded product text drop or steal Visual Hook.
     */
    @Test
    fun GA15_stylizedHeadlineMissedByOcrWithSmallProductLabelPreservesHookAndHeadline() {
        val w = 180
        val h = 240
        val pixels = IntArray(w * h) { 0xFFFCF7EE.toInt() }

        // Large stylized top Headline (thick bold strokes, omitted from OCR intentionally)
        for (y in 18 until 56) {
            for (x in 16 until 164) {
                val boldBar = ((x / 8) + (y / 10)) % 2 == 0
                pixels[y * w + x] = if (boldBar) 0xFF151515.toInt() else 0xFFFCF7EE.toInt()
            }
        }

        // Giant colorful Visual Hook in center containing a small printed product label
        for (y in 72 until 182) {
            for (x in 24 until 156) {
                val r = (190 + ((x * 2) % 60)).coerceIn(0, 255)
                val g = (80 + ((y * 3) % 120)).coerceIn(0, 255)
                pixels[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or 45
            }
        }

        // Small bottom body caption
        for (y in 200 until 224) {
            for (x in 20 until 160) {
                val thinLine = (y % 4 == 0) && ((x / 3) % 2 == 0)
                pixels[y * w + x] = if (thinLine) 0xFF333333.toInt() else 0xFFFCF7EE.toInt()
            }
        }

        // OCR only detected the tiny product bottle label and the small bottom caption (missed stylized title)
        val partialOcr = listOf(
            RecognizedTextRegion(0.38f, 0.44f, 0.62f, 0.50f, "FRESH", 1, 0.022f),
            RecognizedTextRegion(0.12f, 0.84f, 0.88f, 0.93f, "Cold pressed fruit drink available now in stores", 2, 0.016f),
        )

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels,
            detailLevel = AnalysisDetailLevel.BALANCED,
            recognizedTexts = partialOcr
        )

        val hook = result.detectedBlocks.firstOrNull { it.role == PosterRole.VISUAL_HOOK }
        val head = result.detectedBlocks.firstOrNull { it.role == PosterRole.HEADLINE }

        assertTrue("Visual Hook must not be dropped", hook != null && hook.area >= 0.18f)
        assertTrue("Top stylized Headline must still be detected as Headline", head != null && head.centerY < 0.40f)
    }

    /**
     * Requirement GA-16:
     * Wide top OCR Headline protects horizontal band from 3-way column splits and ensures
     * at most one compact Logo block is assigned.
     */
    @Test
    fun GA16_threeColumnSplitRespectsWideHeadlineAndSingleLogo() {
        val w = 180
        val h = 240
        val pixels = IntArray(w * h) { 0xFFFCF7EE.toInt() }

        // Wide top Headline spanning across the full top width
        for (y in 18 until 54) {
            for (x in 14 until 166) {
                val boldBar = ((x / 6) + (y / 8)) % 2 == 0
                pixels[y * w + x] = if (boldBar) 0xFF151515.toInt() else 0xFFFCF7EE.toInt()
            }
        }

        // Three lower columns: left description, center colorful visual hook, right description
        for (y in 72 until 206) {
            for (x in 14 until 46) {
                val isLine = (y % 6 < 2) && (x % 4 < 2)
                pixels[y * w + x] = if (isLine) 0xFF222222.toInt() else 0xFFFCF7EE.toInt()
            }
            for (x in 56 until 124) {
                val r = (180 + ((x * 2) % 70)).coerceIn(0, 255)
                val g = (90 + ((y * 3) % 100)).coerceIn(0, 255)
                pixels[y * w + x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or 60
            }
            for (x in 134 until 166) {
                val isLine = (y % 6 < 2) && (x % 4 < 2)
                pixels[y * w + x] = if (isLine) 0xFF222222.toInt() else 0xFFFCF7EE.toInt()
            }
        }

        val ocr = listOf(
            RecognizedTextRegion(0.08f, 0.08f, 0.92f, 0.22f, "ANNUAL DESIGN SUMMIT", 1, 0.08f),
            RecognizedTextRegion(0.08f, 0.32f, 0.25f, 0.80f, "Left schedule details and speaker list", 6, 0.018f),
            RecognizedTextRegion(0.74f, 0.32f, 0.92f, 0.80f, "Right venue info and ticket hours", 6, 0.018f),
        )

        val result = GridAnalysisEngine.analyzePixels(
            origW = 1080,
            origH = 1440,
            sampleW = w,
            sampleH = h,
            pixels = pixels,
            detailLevel = AnalysisDetailLevel.BALANCED,
            recognizedTexts = ocr
        )

        val headlines = result.detectedBlocks.filter { it.role == PosterRole.HEADLINE && it.centerY < 0.35f }
        assertTrue("Wide top headline should remain unsplit horizontally", headlines.any { it.width >= 0.70f })
        val logos = result.detectedBlocks.filter { it.role == PosterRole.LOGO }
        assertTrue("At most one block should be assigned Logo, was ${logos.size}", logos.size <= 1)
    }

    @Test
    fun gridSpecFromJsonHandlesNullAndBlankSafely() {
        val def = GridSpec()
        assertEquals(def, GridSpec.fromJson(null))
        assertEquals(def, GridSpec.fromJson("   "))
        assertEquals(def, GridSpec.fromJson("{not-json"))
    }
}
