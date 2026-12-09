package app.palettez.update

enum class ChangeTag(val label: String) {
    New("NEW"),
    Improved("IMPROVED"),
    Fixed("FIXED")
}

data class ReleaseItem(
    val title: String,
    val description: String,
    val tag: ChangeTag
)

data class ReleaseNote(
    val versionCode: Int,
    val versionName: String,
    val releaseDate: String,
    val headline: String,
    val items: List<ReleaseItem>
)

object WhatsNewRegistry {

    val RELEASES = listOf(
        ReleaseNote(
            versionCode = 12,
            versionName = "2.0.5-beta",
            releaseDate = "December 2026",
            headline = "Palettez Beta v2.0.5: Feature Controls, Onboarding Picker & Stability Fixes!",
            items = listOf(
                ReleaseItem(
                    title = "Beta Feature Controls & Font Sources",
                    description = "Choose which font libraries appear (Google Fonts, Fontshare, Fontsource, Indie Foundries, Local) and toggle Poster Detection, Daily Spotlights & Pairing Studio in Settings.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Guided Feature Selection Onboarding",
                    description = "Fresh installs now include a dedicated onboarding step explaining each Beta tool and font catalog so you can tailor your workspace upfront.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "3-Column Poster Guard & Reliability Fixes",
                    description = "Protected wide headlines from 3-way column splits, tightened single Logo/CTA role matching, fixed locale SVG formatting, Grid persistence, Back navigation & SAF exports.",
                    tag = ChangeTag.Fixed
                ),
                ReleaseItem(
                    title = "Font Import Validation & Cache Sync",
                    description = "Validated SFNT headers before importing local fonts, hardened Typeface loading, fixed Fontshare fallback URLs, and prevented empty/duplicate font ZIP bundles.",
                    tag = ChangeTag.Improved
                )
            )
        ),
        ReleaseNote(
            versionCode = 11,
            versionName = "2.0.4-beta",
            releaseDate = "December 2026",
            headline = "Palettez Beta v2.0.4: Unified OCR-Guided XY-Cut Layout Accuracy Fix!",
            items = listOf(
                ReleaseItem(
                    title = "Fused OCR + Structural XY-Cut Engine",
                    description = "Fixed the v2.0.3-beta layout regression by feeding offline OCR typography signals directly into structural XY-Cut segmentation with cut protection around intact text blocks.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Stylized Headline & Visual Hook Preservation",
                    description = "Stylized display titles missed by OCR remain Headline anchors, while printed product labels inside hero photography stay part of Visual Hook.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Dual-Gutter 3-Column Archetype Guard",
                    description = "Required authentic gutter valleys on both flanking sides of Visual Hook before matching 3-Column Framed layouts so single hero images stay intact.",
                    tag = ChangeTag.Fixed
                )
            )
        ),
        ReleaseNote(
            versionCode = 10,
            versionName = "2.0.3-beta",
            releaseDate = "December 2026",
            headline = "Palettez Beta v2.0.3: Bundled Offline OCR & Canonical Poster Archetype Detection!",
            items = listOf(
                ReleaseItem(
                    title = "On-Device Offline Text Recognition",
                    description = "Bundled ML Kit Latin OCR measures real typography bounding boxes and glyph heights locally (zero network calls) to separate Headlines, Subheadlines, Logos, CTAs, and Copy rails.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Text-Subtracted Subject Saliency",
                    description = "Masks detected text zones before isolating Visual Hook and Foreground regions so full-bleed flyer photography no longer merges text with hero imagery.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Canonical Archetype Edge Snapping",
                    description = "Matches compositions against 7 layout archetypes (Stacked Hero, Visual-First, Editorial Rail, 3-Column Framed, Alternating Z, Foreground Stage, Minimal Hero).",
                    tag = ChangeTag.New
                )
            )
        ),
        ReleaseNote(
            versionCode = 9,
            versionName = "2.0.2-beta",
            releaseDate = "December 2026",
            headline = "Palettez Beta v2.0.2: Original Schematic Shapes, Poster Color DNA & Smarter Detection!",
            items = listOf(
                ReleaseItem(
                    title = "Original Palettez Schematic Shapes & Themes",
                    description = "Redesigned Poster Anatomy with warm dot-grid paper, capsule pills for Logo/CTA, crosshair media cards, paragraph motifs, and Poster Palette, Palettez Bold & Studio Mono themes.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Backdrop-Invariant Flyer Segmentation",
                    description = "Added 5x5 local high-pass filtering, scanline typography rhythm analysis, Flyer Color DNA extraction, and Simple / Balanced / Detailed granularity modes.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Sliver Prevention & Clean Wrapping",
                    description = "Enforced minimum zone widths, tight core snapping, dashed alignment guides toggle, and crisp L-bracket Overlay crop markers.",
                    tag = ChangeTag.Fixed
                )
            )
        ),
        ReleaseNote(
            versionCode = 8,
            versionName = "2.0.1-beta",
            releaseDate = "December 2026",
            headline = "Palettez Beta v2.0.1: Poster Anatomy wireframe analysis & cleaner exports!",
            items = listOf(
                ReleaseItem(
                    title = "Poster Anatomy Wireframe Engine",
                    description = "Rebuilt on-device layout reverse-engineering to segment flyers and posters into Headline, Subheadline, Logo, Visual Hook, Description, CTA, and Framing blocks.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Side-by-Side Split & Interactive Blueprint",
                    description = "Added Split compare cards alongside full Anatomy, Overlay, and Columns views with Blush Wireframe vs. Role Coded themes and 1-tap zone relabeling.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Breakdown Slide PNG, SVG & Panel Layout Sync",
                    description = "Export 1600px side-by-side Poster Anatomy breakdown slides as PNG or layered SVG wireframes, or open detected hierarchies directly in Panel Layouts.",
                    tag = ChangeTag.Improved
                )
            )
        ),
        ReleaseNote(
            versionCode = 7,
            versionName = "2.0.0-beta",
            releaseDate = "December 2026",
            headline = "Welcome to Palettez 2.0 Beta! Major multi-source typography engine:",
            items = listOf(
                ReleaseItem(
                    title = "Color Palette of the Day & 30 Presets",
                    description = "Doubled the curated presets library (30 palettes across 6 moods) and added daily color spotlights with per-swatch HEX/RGB/CMYK/OKLab specs, 60-30-10 ratios, and efficiency rules.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Font of the Day Spotlight",
                    description = "Daily curated typographic dossiers featuring origin history, real-world use case scenarios, recommended weights, and live font pairings.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Local Font Import (.ttf / .otf)",
                    description = "Import any font directly from your device via Storage Access Framework with zero network traffic and local sandboxed storage.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Fontshare & Fontsource Open Catalogs",
                    description = "Added Indian Type Foundry's Fontshare (100 commercial-free families) and Fontsource's non-Google open catalog (119+ families like Geist, Monaspace, Commit Mono, Aileron, Uncut Sans).",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Indie Open-Source Foundries",
                    description = "Curated collection of 21 verified open-source typefaces from Velvetyne, Collletttivo, and The League of Moveable Type with multi-weight previews.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Multi-Source Typography Navigation",
                    description = "Filter fonts across All Sources, Google Fonts, Fontshare, Fontsource, Indie Foundries, and Local Imported fonts with source badges and live counts.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Pure Binary TTF/OTF Header Parser",
                    description = "Instant on-device extraction of font family names, styles, weight classes (100–900), and SIL OFL license metadata.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Exported Brand Card Polish",
                    description = "Refined 2-column metrics for 1:1 square cards, improved swatch block ratios, and generous bottom breathing room.",
                    tag = ChangeTag.Improved
                )
            )
        ),
        ReleaseNote(
            versionCode = 6,
            versionName = "1.2.3",
            releaseDate = "November 2026",
            headline = "You're on the latest build! Here is what's polished in v1.2.3:",
            items = listOf(
                ReleaseItem(
                    title = "Exported Brand Card Polish",
                    description = "Refined hierarchy, increased label-to-hex spacing, separate footer row for contrast pill, and added 10-step scale bar to 1:1 cards.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "One-Tap Image Reset",
                    description = "Dismiss any loaded image and reset the stage back to the initial state with one tap.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Direct Role Swatch Selector",
                    description = "Assign color system roles immediately with an interactive strip of every palette color under each role.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Custom Canvas Ratio Presets",
                    description = "Quick-fill popular aspect ratios (1440×900, 1920×1080, 1200×630, 1600×1200) in Custom Canvas dialog.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Async Font Bundling Indicator",
                    description = "Active progress spinner while packaging and compressing multi-style font bundles.",
                    tag = ChangeTag.Improved
                )
            )
        ),
        ReleaseNote(
            versionCode = 5,
            versionName = "1.2.2",
            releaseDate = "November 2026",
            headline = "You're on the latest build! Here is what's new & fixed in v1.2.2:",
            items = listOf(
                ReleaseItem(
                    title = "Live Color Count Stepper",
                    description = "Adjust extracted colors (2–12) directly on the Palette screen without visiting Settings.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "One-Tap WCAG Contrast Fix",
                    description = "Automatically adjust failing role pairings in Color System to the closest passing shade.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Custom Canvas Size & Complete SVG",
                    description = "Set custom grid dimensions (64–4096 px) and export baselines, center lines, and thirds in SVG.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Live Font Size Slider & Badges",
                    description = "Resize font catalog previews live (18–44 sp), clear searches in one tap, and view style counts.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Memory, Cache & SVG Stability Fixes",
                    description = "Recycled scaled analysis bitmaps, pruned orphaned camera JPEGs, cleaned failed font .part files, and guarded negative SVG bounds.",
                    tag = ChangeTag.Fixed
                )
            )
        ),
        ReleaseNote(
            versionCode = 4,
            versionName = "1.2.1",
            releaseDate = "November 2026",
            headline = "You're on the latest build! Here is what's new & improved in v1.2.1:",
            items = listOf(
                ReleaseItem(
                    title = "Full-Resolution Camera Capture",
                    description = "Capture high-resolution photos straight into app cache via FileProvider with zero CAMERA permissions.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Complete PRD Verification",
                    description = "100% automated test coverage across all 57 requirements (PA, CS, GR, LA, FO, ON, SE).",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Pure Engine Guarantees",
                    description = "Color and Layout engines verified free of Android dependencies with CI purity checks.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Golden Layout Calibrations",
                    description = "Panel tree counts across all 15 layout templates exactly calibrated against the reference engine.",
                    tag = ChangeTag.Fixed
                )
            )
        ),
        ReleaseNote(
            versionCode = 3,
            versionName = "1.2.0",
            releaseDate = "November 2026",
            headline = "You're on the latest build! Here is what's new & fixed in Palettez:",
            items = listOf(
                ReleaseItem(
                    title = "Local Backup & Restore",
                    description = "Export your saved palettes, grid settings, and preferences as a local JSON file via Storage Access Framework, and restore anytime.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Automatic Homepage Updates",
                    description = "Palettez checks chasetech56.github.io/Palettez on launch and resume, and lets you check manually in Settings → About.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Font Refresh & Category Search",
                    description = "Respects 'Update font list on open' when disabled, and searches both family names and font categories (Sans, Serif, Mono).",
                    tag = ChangeTag.Fixed
                ),
                ReleaseItem(
                    title = "200 MB Font Cache LRU & Stability",
                    description = "Automatic oldest-first eviction keeps cached .ttf files under 200 MB, with failed-download backoff and zero Lint errors.",
                    tag = ChangeTag.Improved
                )
            )
        ),
        ReleaseNote(
            versionCode = 2,
            versionName = "1.1.0",
            releaseDate = "November 2026",
            headline = "You're on the latest build! Here is what's new in Palettez:",
            items = listOf(
                ReleaseItem(
                    title = "On-Device Grid Analysis",
                    description = "Upload any poster, flyer, or editorial composition to reverse-engineer columns, margins, and gutters on-device, and instantly apply it to the Grid or Layouts editor.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Brand Identity Specimen Export",
                    description = "Export presentation-ready brand cards in 16:9 slides and 1:1 squares with multi-color-space readouts (HEX, RGB, CMYK, HSL, OKLab) and WCAG certification.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Font Pairing Suggestions & Studio",
                    description = "Intelligent archetype pairings across Google Fonts with an interactive split specimen studio, live typing, size sliders, role swap (⇄), and combined TTF / CSS export.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Image Recents & Smart Extraction",
                    description = "Recent image palettes are saved locally and accessible on the Palette home tab for quick restoration and exploration.",
                    tag = ChangeTag.Improved
                ),
                ReleaseItem(
                    title = "Deep Dark Mode & UI Contrast",
                    description = "Comprehensive contrast enhancements across all tools, status bar edge-to-edge rendering, and color-matched font cards.",
                    tag = ChangeTag.Improved
                )
            )
        ),
        ReleaseNote(
            versionCode = 1,
            versionName = "1.0.0",
            releaseDate = "Kickoff Release",
            headline = "Welcome to Palettez — The all-in-one local-first design kit.",
            items = listOf(
                ReleaseItem(
                    title = "Palette from Image",
                    description = "Extract 2–12 colors from photos with real-time coverage percentages and multiple color modes.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Presets & Color System",
                    description = "14 curated designer presets, 10-step scales, semantic roles, and code export.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Column Grids & Panel Layouts",
                    description = "Custom columns, gutters, margins, and 15 panel layout templates with procedural shuffle.",
                    tag = ChangeTag.New
                ),
                ReleaseItem(
                    title = "Google Fonts Browser",
                    description = "Full catalog browsing, specimen testing, CSS embed codes, and direct TTF downloads.",
                    tag = ChangeTag.New
                )
            )
        )
    )

    fun getLatestRelease(): ReleaseNote = RELEASES.first()

    fun getReleaseForVersion(versionCode: Int): ReleaseNote =
        RELEASES.firstOrNull { it.versionCode == versionCode } ?: getLatestRelease()
}
