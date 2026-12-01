package app.palettez.color

import java.time.LocalDate

data class DailyColorInfo(
    val hex: String,
    val name: String,
    val roleLabel: String,
    val sharePercent: Int,
    val guidance: String,
)

data class ColorEfficiencyTip(
    val title: String,
    val detail: String,
    val tag: String,
)

data class PaletteOfTheDayEntry(
    val name: String,
    val mood: String,
    val tagline: String,
    val story: String,
    val palette: PresetPalette,
    val colorInfos: List<DailyColorInfo>,
    val efficiencyTips: List<ColorEfficiencyTip>,
    val bestFor: List<String>,
)

/**
 * Deterministic daily curated color palette dossiers ("Color Palette of the Day").
 * Pure Kotlin with zero Android dependencies. Anchored to 2026-12-01.
 */
object PaletteOfTheDayCatalog {

    private val anchorDate = LocalDate.of(2026, 12, 1)

    fun forDate(date: LocalDate = LocalDate.now()): PaletteOfTheDayEntry {
        val index = (date.toEpochDay() - anchorDate.toEpochDay()).mod(ENTRIES.size)
        return ENTRIES[index]
    }

    fun byIndex(index: Int): PaletteOfTheDayEntry = ENTRIES[index.mod(ENTRIES.size)]

    fun indexOf(entry: PaletteOfTheDayEntry): Int =
        ENTRIES.indexOfFirst { it.name == entry.name }.coerceAtLeast(0)

    val count: Int get() = ENTRIES.size

    private fun presetNamed(name: String): PresetPalette =
        PresetPalettes.ALL.first { it.name.equals(name, ignoreCase = true) }

    val ENTRIES: List<PaletteOfTheDayEntry> = listOf(
        PaletteOfTheDayEntry(
            name = "Terracotta",
            mood = "Earthy",
            tagline = "Sun-baked clay balanced by deep Mediterranean coastal slate.",
            story = "Terracotta pairs warm mineral pigments (burnt clay and marigold) with the cool mineral poise of slate blue-green. Because warm reds advance visually while slate blue recedes, the system creates natural spatial depth without heavy drop shadows.",
            palette = presetNamed("Terracotta"),
            colorInfos = listOf(
                DailyColorInfo("#FFE8DC", "Warm Alabaster", "Canvas Ground", 55, "Dominant light surface; softens eye strain compared to sterile #FFFFFF."),
                DailyColorInfo("#2F3E46", "Harbor Slate", "Ink & Headings", 20, "High-contrast dark ink anchor for headlines, icons, and dark cards."),
                DailyColorInfo("#C8553D", "Burnt Terracotta", "Primary CTA", 12, "Reserve for primary buttons, active states, and key focal badges."),
                DailyColorInfo("#588B8B", "Aegean Verdigris", "Secondary Calm", 8, "Cool counterbalance for tags, dividers, charts, and subtle cards."),
                DailyColorInfo("#F28F3B", "Ochre Marigold", "Micro Accent", 5, "Use sparingly (<5%) for alert dots, highlights, and pricing callouts.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Follow 60-30-10 Warm/Cool Restraint", "Keep 60% in Warm Alabaster + soft verdigris tints, 30% in Harbor Slate typography, and 10% in Terracotta/Marigold CTAs so warm orange stays magnetic.", "RATIO"),
                ColorEfficiencyTip("Pair Harbor Slate for AAA Readability", "Use Harbor Slate (#2F3E46) on Warm Alabaster (#FFE8DC) for body copy (~9.7:1 AAA). Avoid placing white text directly over Ochre Marigold.", "WCAG"),
                ColorEfficiencyTip("Invert Cleanly for Dark Mode", "Swap #FFE8DC -> Deep Slate (#1C252A) for cards and keep #C8553D or lighten Terracotta one OKLab step for legible buttons.", "DARK MODE")
            ),
            bestFor = listOf("Hospitality & Culinary", "Architectural Portfolios", "Artisanal Packaging")
        ),
        PaletteOfTheDayEntry(
            name = "Palettez",
            mood = "Bold",
            tagline = "Signature color-block modernism anchored by warm studio paper.",
            story = "The Palettez house system borrows from vintage Bauhaus specimen sheets and Pantone swatch books. A quiet warm paper ground (#EFE9DF) and crisp charcoal ink (#151515) give bold saturated blocks (Grape, Coral, Mustard, Lime) room to breathe without clashing.",
            palette = presetNamed("Palettez"),
            colorInfos = listOf(
                DailyColorInfo("#EFE9DF", "Studio Cream", "Canvas Ground", 54, "Universal page canvas that gives colorful bento cards gallery-wall warmth."),
                DailyColorInfo("#151515", "Carbon Ink", "Primary Ink & Pills", 20, "Used for headlines, tab bars, borders, and crisp foreground contrast."),
                DailyColorInfo("#6A58CC", "Electric Grape", "Primary Action", 9, "High-personality brand purple; pair strictly with pure white (#FFFFFF) labels."),
                DailyColorInfo("#A7D86E", "Acid Lime", "Highlight CTA", 7, "High-energy confirmation badge and action button; pair with #151515 ink."),
                DailyColorInfo("#E2603F", "Studio Coral", "Creative Card", 5, "Category blocks and expressive callouts; pair with dark Carbon Ink."),
                DailyColorInfo("#F4C542", "Signal Mustard", "Accent Block", 5, "Warning highlights and specimen category cards with crisp dark text.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Isolate Saturated Blocks on Cream", "Never stack two saturated accents edge-to-edge without a gap of Studio Cream (#EFE9DF) or a crisp #151515 rule.", "SPACING"),
                ColorEfficiencyTip("Swap Ink/White Polarity Per Card", "Use pure white text on Grape (#6A58CC) and Carbon Ink (#151515) on Lime (#A7D86E), Mustard (#F4C542), and Coral (#E2603F).", "CONTRAST"),
                ColorEfficiencyTip("Limit Simultaneous Accents", "Pick one accent (Grape or Lime) for interactive navigation and keep the other hues purely informational per screen.", "FOCUS")
            ),
            bestFor = listOf("Creative Design Tools", "Editorial Bento UI", "Interactive Brand Systems")
        ),
        PaletteOfTheDayEntry(
            name = "Nordic Fjord",
            mood = "Cool",
            tagline = "Glacial teal-blues layered for calm clarity and deep technical trust.",
            story = "Inspired by Scandinavian coastal light over basalt cliffs, Nordic Fjord uses monochromatic-analogous blues stepped cleanly across OKLab lightness. The progression from #F0F5F7 ice white down to #0F1D28 abyssal navy guarantees effortless elevation hierarchy.",
            palette = presetNamed("Nordic Fjord"),
            colorInfos = listOf(
                DailyColorInfo("#F0F5F7", "Glacier Mist", "Light Canvas", 58, "Cool airy ground that keeps SaaS dashboards calm and clinical."),
                DailyColorInfo("#0F1D28", "Abyssal Fjord", "Deep Ink / Dark Ground", 22, "Doubles as ultra-sharp dark body ink or deep dark-mode canvas."),
                DailyColorInfo("#2B5B7A", "Deep Steel Blue", "Primary Action", 10, "Authoritative trust-building color for primary controls and headers."),
                DailyColorInfo("#639AB5", "Horizon Blue", "Secondary UI", 6, "Subtle chart series, secondary chips, and selected states."),
                DailyColorInfo("#88C4B6", "Seafoam Mint", "Positive Accent", 4, "Crisp status indicator for positive trends and highlights.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Build Elevation with Blue-Grey Steps", "Step cards from #F0F5F7 background to white cards with #639AB5 12% subtle borders for crisp visual clarity.", "HIERARCHY"),
                ColorEfficiencyTip("Ensure High Contrast on Mint", "Seafoam Mint (#88C4B6) is light; always pair it with Abyssal Fjord (#0F1D28) text rather than white.", "WCAG"),
                ColorEfficiencyTip("Ideal for Charts & Data Viz", "Use the 3 midtones (#2B5B7A -> #639AB5 -> #88C4B6) for sequential multi-series bar and area graphs.", "CHARTS")
            ),
            bestFor = listOf("Fintech & Analytics", "HealthTech Platforms", "Developer Dashboards")
        ),
        PaletteOfTheDayEntry(
            name = "Acid Bauhaus",
            mood = "Bold",
            tagline = "Primary-color modernist geometry sharpened with warm gallery paper.",
            story = "Paying homage to Weimar Bauhaus poster printmaking, Acid Bauhaus revises strict pure red-yellow-blue primaries into slightly warmer, print-friendly digital pigments (#E63946, #FFB703, #219EBC) grounded by charcoal black (#141414) and off-white paper (#F8F7F2).",
            palette = presetNamed("Acid Bauhaus"),
            colorInfos = listOf(
                DailyColorInfo("#F8F7F2", "Print Paper", "Canvas Ground", 56, "Tactile off-white poster stock preventing harsh pure-white screen glare."),
                DailyColorInfo("#141414", "Woodcut Black", "Ink & Grid Rules", 22, "Sharp borders, bold headlines, and modular grid dividers."),
                DailyColorInfo("#E63946", "Signal Crimson", "Primary Focal", 10, "Commands immediate urgency on buttons, tags, and featured headers."),
                DailyColorInfo("#219EBC", "Bauhaus Cerulean", "Secondary Block", 7, "Cool geometric counterweight balancing Crimson's heat."),
                DailyColorInfo("#FFB703", "Cadmium Yellow", "Highlight Accent", 5, "Bright badge and active indicator highlight; always use #141414 text on top.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Anchor Geometry with Solid Lines", "1.5dp–2dp solid Woodcut Black (#141414) rules make bright primaries feel curated rather than chaotic.", "LAYOUT"),
                ColorEfficiencyTip("Protect Yellow Text Contrast", "Never put white text on Cadmium Yellow (#FFB703). Lock foreground labels to #141414 for ~11.6:1 contrast.", "WCAG"),
                ColorEfficiencyTip("Use One Primary Per View", "Let Crimson drive interactive CTAs while Cerulean and Yellow color static data categories.", "CLARITY")
            ),
            bestFor = listOf("Exhibition Posters", "Creative Studio Sites", "Modular Print Goods")
        ),
        PaletteOfTheDayEntry(
            name = "Matcha Oat",
            mood = "Pastel",
            tagline = "Organic ceremonial green softened with toasted oat-milk neutrals.",
            story = "Born from contemporary Japanese cafe and wellness packaging trends, Matcha Oat balances muted botanical sage-greens (#94B88E, #D5E3C8) against warm oat neutrals (#FAF6EE, #DFB398) and a deep forest charcoal ink (#29382C) that keeps soft pastels razor legible.",
            palette = presetNamed("Matcha Oat"),
            colorInfos = listOf(
                DailyColorInfo("#FAF6EE", "Steamed Oat", "Canvas Ground", 58, "Warm minimalist base ideal for lifestyle, skincare, and clean editorial UI."),
                DailyColorInfo("#29382C", "Deep Pine Ink", "Primary Text", 20, "Dark botanical ink delivering crisp contrast without harsh pure black."),
                DailyColorInfo("#94B88E", "Ceremonial Matcha", "Primary Fill", 11, "Soft botanical CTA and header block color paired with #29382C ink."),
                DailyColorInfo("#D5E3C8", "Pistachio Tint", "Surface Elevation", 7, "Delicate tint for info banners, chips, and subtle grouped containers."),
                DailyColorInfo("#DFB398", "Roasted Clay Oat", "Warm Accent", 4, "Subtle earthy contrast accent to break up monochrome greens.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Use Dark Ink on All Pastel Surfaces", "Because Matcha (#94B88E) and Clay Oat (#DFB398) sit high on the lightness scale, pair them exclusively with Deep Pine Ink (#29382C).", "WCAG"),
                ColorEfficiencyTip("Layer Tints Over Whitespace", "Use #D5E3C8 cards directly on #FAF6EE ground for borderless, ultra-calm visual separation.", "SURFACE"),
                ColorEfficiencyTip("Match Warm Photography", "Pair with soft natural daylight product photos featuring linen, ceramic, and foliage tones.", "BRANDING")
            ),
            bestFor = listOf("Skincare & Wellness", "Cafes & Food Packaging", "Minimal Lifestyle Apps")
        ),
        PaletteOfTheDayEntry(
            name = "Riso",
            mood = "Bold",
            tagline = "Vibrant Risograph spot-ink overprint palette with deep indigo anchor.",
            story = "Inspired by tactile Risograph stencil duplicating machines, this palette mimics fluorescent pink (#FF48B0), cobalt cyan (#0078BF), and sunflower yellow (#FFE800) spot-inks printed over a rich indigo shadow (#1A1A40) and natural cream stock (#F5F1E8).",
            palette = presetNamed("Riso"),
            colorInfos = listOf(
                DailyColorInfo("#F5F1E8", "Munken Cream", "Paper Ground", 55, "Natural uncoated stock color that lets neon Risograph inks pop realistically."),
                DailyColorInfo("#1A1A40", "Riso Indigo", "Ink & Structure", 23, "Deep chromatic dark anchor replacing flat black with print richness."),
                DailyColorInfo("#FF48B0", "Fluorescent Pink", "Hero Accent", 9, "Iconic Riso spot color for featured badges and standout callouts."),
                DailyColorInfo("#0078BF", "Medium Blue", "Secondary CTA", 8, "Crisp cobalt-blue ink for interactive links, cards, and UI buttons."),
                DailyColorInfo("#FFE800", "Riso Yellow", "Spotlight Ink", 5, "Electric yellow highlight block; strictly pair with Riso Indigo text.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Account for Print vs. Screen Gamut", "Fluorescent Pink (#FF48B0) exceeds standard CMYK paper gamut — use spot Pantone/Riso drums for physical print runs.", "PRINT"),
                ColorEfficiencyTip("Indigo Unifies Loud Spot Inks", "Using Riso Indigo (#1A1A40) instead of #000000 binds Pink, Blue, and Yellow into one cohesive system.", "HARMONY"),
                ColorEfficiencyTip("Pair Yellow with Indigo Text", "Never pair #FFE800 with white text; #1A1A40 on #FFE800 achieves sharp poster legibility.", "CONTRAST")
            ),
            bestFor = listOf("Zines & Independent Press", "Music & Arts Festivals", "Bold Merch Drops")
        ),
        PaletteOfTheDayEntry(
            name = "Saffron Tea",
            mood = "Warm",
            tagline = "Spiced saffron amber and spiced brick grounded by dark roasted cacao.",
            story = "Drawing from autumn market spices and terracotta textiles, Saffron Tea layers high-chroma warm tones (#D97724, #F2B73D, #9E3B33) over an extra-warm cream ground (#FFF7E8) and dark espresso-cacao ink (#2E1A12) for inviting warmth.",
            palette = presetNamed("Saffron Tea"),
            colorInfos = listOf(
                DailyColorInfo("#FFF7E8", "Cardamom Cream", "Canvas Ground", 57, "Warm sunlit base inviting comfort and appetite."),
                DailyColorInfo("#2E1A12", "Roasted Cacao", "Primary Ink", 21, "Rich dark umber typography tone harmonizing with reds and golds."),
                DailyColorInfo("#D97724", "Burnt Saffron", "Primary Action", 10, "Tactile spice orange for buttons and active selections."),
                DailyColorInfo("#9E3B33", "Spiced Brick", "Secondary Rich", 7, "Deep crimson accent for dark cards, borders, and badges."),
                DailyColorInfo("#F2B73D", "Turmeric Gold", "Warm Accent", 5, "Luminous highlight tint for ratings, awards, and decorative lines.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Separate Saffron and Brick with Cream", "Avoid putting #D97724 directly on #9E3B33 for small text; separate them on Cardamom Cream.", "CONTRAST"),
                ColorEfficiencyTip("Use Spiced Brick for Rich Headers", "#9E3B33 pairs clearly with #FFF7E8 text (~6.4:1 AA) for expressive banner blocks.", "WCAG"),
                ColorEfficiencyTip("Reinforce Warm Photography", "Best applied alongside golden-hour imagery and warm wood/stone textures.", "STYLING")
            ),
            bestFor = listOf("Food & Beverage Brands", "Hospitality & Boutique Travel", "Autumn Seasonal Campaigns")
        ),
        PaletteOfTheDayEntry(
            name = "Deep Forest",
            mood = "Cool",
            tagline = "Verdant woodland greens punctuated by crisp electric botanical lime.",
            story = "Rooted in evergreen canopy palettes updated for dark-and-light digital interfaces, Deep Forest pairs solemn moss and pine shades (#0F1E18, #1E5641) with an unmistakable fresh lime spark (#A7D86E) for modern eco-tech clarity.",
            palette = presetNamed("Deep Forest"),
            colorInfos = listOf(
                DailyColorInfo("#F1F6F1", "Morning Fog", "Light Ground", 55, "Crisp barely-green neutral canvas for ultra-clean layouts."),
                DailyColorInfo("#0F1E18", "Midnight Pine", "Dark Ink / Ground", 23, "Ultra-dark green-black creating crisp luxury contrast."),
                DailyColorInfo("#1E5641", "Emerald Canopy", "Primary Brand", 11, "Deep sustainable green for primary headers and active tabs."),
                DailyColorInfo("#4A8E6E", "Moss Sage", "Secondary UI", 6, "Calm midtone surface for supporting stats and containers."),
                DailyColorInfo("#A7D86E", "Botanical Lime", "Electric Accent", 5, "Vibrant action spark on Midnight Pine dark surfaces.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Unlock Dark-Mode Excellence", "Use Midnight Pine (#0F1E18) as the dark background and Botanical Lime (#A7D86E) for primary buttons (~10.4:1 contrast).", "DARK MODE"),
                ColorEfficiencyTip("Keep Light UI Crisp", "On Morning Fog (#F1F6F1), let Emerald Canopy (#1E5641) lead CTAs with crisp white labels.", "WCAG"),
                ColorEfficiencyTip("Avoid Overusing Lime", "Restrict Botanical Lime to key metrics and primary triggers so it never fatigues the eye.", "BALANCE")
            ),
            bestFor = listOf("Climate Tech & EV Apps", "Outdoor Gear Brands", "Financial Dark UIs")
        ),
        PaletteOfTheDayEntry(
            name = "Lavender Mist",
            mood = "Pastel",
            tagline = "Dreamy digital periwinkle and blush grounded by deep aubergine ink.",
            story = "Combining soft violet periwinkles (#9B8AD4, #D2C7F2) with delicate rose blush (#F2BED1), Lavender Mist achieves modern editorial softness without losing clarity thanks to its deep aubergine text anchor (#2B233A).",
            palette = presetNamed("Lavender Mist"),
            colorInfos = listOf(
                DailyColorInfo("#FBF9FD", "Soft Pearl", "Canvas Ground", 58, "Airy violet-tinted white giving crisp breathing room."),
                DailyColorInfo("#2B233A", "Deep Aubergine", "Ink & Anchor", 20, "Plum-charcoal typography tone preventing washed-out pastels."),
                DailyColorInfo("#9B8AD4", "Iris Violet", "Primary Hue", 11, "Smooth lavender centerpiece for brand accents and illustrations."),
                DailyColorInfo("#D2C7F2", "Wisteria Tint", "Card Surface", 7, "Soft tinted container fill for feature pills and banners."),
                DailyColorInfo("#F2BED1", "Peony Blush", "Secondary Accent", 4, "Playful gentle contrast tag and decorative highlight.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Never Pair White on Iris Violet Small Text", "#9B8AD4 is too bright for white body text; use Deep Aubergine (#2B233A) on all three pastel hues.", "WCAG"),
                ColorEfficiencyTip("Use Aubergine for Solid CTAs", "Make primary action buttons #2B233A with #FBF9FD text for maximum clickability.", "CONVERSION"),
                ColorEfficiencyTip("Gradient Polish", "Smooth OKLab transitions between #D2C7F2 and #F2BED1 avoid muddy grey midpoints.", "GRADIENTS")
            ),
            bestFor = listOf("Beauty & Self-Care", "Audio & Meditation Apps", "Creator Economy Products")
        ),
        PaletteOfTheDayEntry(
            name = "Night swim",
            mood = "Cool",
            tagline = "Nocturnal navy depths illuminated by warm architectural brass.",
            story = "Inspired by illuminated pools at midnight, Night swim contrasts cool slate-blues (#101A2B, #45607F, #86A0BE) against a single warm metallic honey-gold note (#E4C36B) that feels luxurious and cinematic.",
            palette = presetNamed("Night swim"),
            colorInfos = listOf(
                DailyColorInfo("#101A2B", "Midnight Basin", "Dark Ground", 50, "Luxurious deep navy canvas crafted specifically for nocturnal themes."),
                DailyColorInfo("#E4E7EA", "Silver Mist", "Light Text / Alt Ground", 24, "Soft silver-white typography keeping contrast sharp without glare."),
                DailyColorInfo("#45607F", "Dusk Slate", "Elevated Surface", 14, "Clean card and modal fill resting cleanly over Midnight Basin."),
                DailyColorInfo("#86A0BE", "Poolside Blue", "Secondary Text", 7, "Muted slate-blue for timestamps, captions, and borders."),
                DailyColorInfo("#E4C36B", "Brass Lantern", "Warm Gold Accent", 5, "Signature high-contrast gold CTA; always pair with #101A2B text.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Design Dark-First", "This palette shines brightest inverted: use Midnight Basin (#101A2B) as your primary canvas.", "DARK FIRST"),
                ColorEfficiencyTip("Protect Gold Legibility", "Pair Brass Lantern (#E4C36B) strictly with Midnight Basin (#101A2B) ink for ~9.6:1 contrast.", "WCAG"),
                ColorEfficiencyTip("Subtle Border Glows", "Use Poolside Blue (#86A0BE) at 20% opacity for hairline dark-mode card strokes.", "SURFACE")
            ),
            bestFor = listOf("Luxury Hospitality", "Streaming & Media UI", "Premium Finance Apps")
        ),
        PaletteOfTheDayEntry(
            name = "Clay & Moss",
            mood = "Earthy",
            tagline = "Organic ceramic sienna and olive moss over raw linen paper.",
            story = "Crafted around natural earth pigments — raw umber, moss green, and warm sandstone — Clay & Moss brings quiet tactile calm and organic balance ideal for slow-living brands and editorial storytelling.",
            palette = presetNamed("Clay & Moss"),
            colorInfos = listOf(
                DailyColorInfo("#F3ECE0", "Raw Linen", "Canvas Ground", 56, "Soft unbleached cotton tone with calm warmth."),
                DailyColorInfo("#2E3A23", "Dark Lichen", "Ink & Anchor", 22, "Earthy forest charcoal carrying clean 10.6:1 contrast on Raw Linen."),
                DailyColorInfo("#6B7F4E", "Pressed Moss", "Primary Brand", 10, "Organic green ideal for headers, badges, and botanical tags."),
                DailyColorInfo("#8C6A4F", "Kiln Umber", "Secondary Tone", 7, "Grounded pottery brown for secondary containers and icons."),
                DailyColorInfo("#D9B48F", "Sandstone Buff", "Soft Accent", 5, "Warm neutral highlight tint for dividers and subtle pill fills.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Pair Lichen Ink Everywhere", "Keep Dark Lichen (#2E3A23) consistent for typography on both Linen and Sandstone Buff.", "CONSISTENCY"),
                ColorEfficiencyTip("Use Pressed Moss for Primary Actions", "White text on Pressed Moss (#6B7F4E) suits large headline tags; use #2E3A23 on #D9B48F.", "WCAG"),
                ColorEfficiencyTip("Organic Photography Pairing", "Ideal with matte photography, stone textures, and serif headline typography.", "EDITORIAL")
            ),
            bestFor = listOf("Ceramics & Home Goods", "Sustainable Fashion", "Organic Grocery & Botanicals")
        ),
        PaletteOfTheDayEntry(
            name = "Electric Club",
            mood = "Bold",
            tagline = "Ultraviolet nightlife indigo electrified by neon cyan and volt lime.",
            story = "Designed for modern audio software, gaming hardware, and high-energy digital drops, Electric Club sets ultra-saturated cyan (#00E5FF) and volt green (#C3FF42) against a deep obsidian-indigo backdrop (#0F101E).",
            palette = presetNamed("Electric Club"),
            colorInfos = listOf(
                DailyColorInfo("#0F101E", "Sub-Bass Obsidian", "Dark Canvas", 54, "Deep blue-black night canvas maximizing neon luminance pop."),
                DailyColorInfo("#F5F6FF", "Ice Phosphor", "Crisp Light Text", 20, "Clean cool white text preserving razor sharpness in dark UI."),
                DailyColorInfo("#7C3AED", "Ultraviolet Core", "Primary Action", 14, "Rich electric purple button fill pairing cleanly with #F5F6FF."),
                DailyColorInfo("#00E5FF", "Laser Cyan", "Data / Wave Accent", 7, "High-visibility waveform and telemetry accent on dark surfaces."),
                DailyColorInfo("#C3FF42", "Volt Green", "Peak Highlight", 5, "Immediate focal glow for live indicators and CTA highlights.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Use Neon Only on Obsidian", "Laser Cyan (#00E5FF) and Volt Green (#C3FF42) become unreadable on white; reserve them for dark surfaces or dark ink.", "CONTRAST"),
                ColorEfficiencyTip("Keep Body Text Pure Phosphor", "Never set long paragraphs in neon cyan or purple; restrict neons to single-line numbers and icons.", "LEGIBILITY"),
                ColorEfficiencyTip("Ultraviolet Bridges Dark & Neon", "Use #7C3AED as the midtone structural color linking obsidian backgrounds to volt highlights.", "DEPTH")
            ),
            bestFor = listOf("Audio Plugins & DAWs", "Gaming & Esports", "Nightlife Event Microsites")
        ),
        PaletteOfTheDayEntry(
            name = "Espresso",
            mood = "Neutral",
            tagline = "Warm monochrome roasted browns stepped cleanly for timeless craft.",
            story = "Proof that neutral monochrome doesn't need cold grey: Espresso replaces flat grayscale with warm cocoa, crema, and oat-milk steps from #1B1613 down to #F7F3EE, creating rich editorial elegance.",
            palette = presetNamed("Espresso"),
            colorInfos = listOf(
                DailyColorInfo("#F7F3EE", "Steamed Crema", "Canvas Ground", 58, "Quiet warm paper canvas inviting relaxed editorial focus."),
                DailyColorInfo("#1B1613", "Double Ristretto", "Primary Ink", 22, "Warm deep espresso black achieving >14:1 contrast on Crema."),
                DailyColorInfo("#54433A", "Mocha Bark", "Dark Secondary", 9, "Subtle dark UI surfaces, subheadings, and secondary buttons."),
                DailyColorInfo("#8C7667", "Cinnamon Roast", "Muted Midtone", 6, "Metadata, captions, and refined monochrome borders."),
                DailyColorInfo("#C9B9AA", "Latte Foam", "Subtle Highlight", 5, "Tonal card backgrounds, badges, and gentle visual framing.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Rely on Scale Contrast Instead of Hue", "Since all 5 hues share brown warmth, build hierarchy through bold weight shifts and generous scale separation.", "HIERARCHY"),
                ColorEfficiencyTip("Avoid Midtone Text on Light Ground", "Keep Cinnamon Roast (#8C7667) for large icons or rules; use #54433A or #1B1613 for body text.", "WCAG"),
                ColorEfficiencyTip("Elevate With Classic Serifs", "Pairs effortlessly with EB Garamond, Lora, or Playfair Display for high-craft branding.", "PAIRING")
            ),
            bestFor = listOf("Specialty Coffee & Roasters", "Luxury Leather Goods", "Architectural Case Studies")
        ),
        PaletteOfTheDayEntry(
            name = "Cobalt Ice",
            mood = "Cool",
            tagline = "International Klein Blue clarity paired with crisp atmospheric tints.",
            story = "Anchored by saturated ultramarine cobalt (#254EDB), Cobalt Ice brings bold European graphic clarity to modern software, pairing crisp interactive blue triggers with cool porcelain surfaces (#F4F7FC).",
            palette = presetNamed("Cobalt Ice"),
            colorInfos = listOf(
                DailyColorInfo("#F4F7FC", "Porcelain Ice", "Canvas Ground", 58, "Cool crisp canvas highlighting saturated cobalt buttons cleanly."),
                DailyColorInfo("#101935", "Indigo Night", "Primary Ink", 20, "Deep navy typography tone matching cobalt undertones."),
                DailyColorInfo("#254EDB", "Klein Cobalt", "Primary Action", 12, "Unmistakable high-chroma blue CTA with sharp white foreground text."),
                DailyColorInfo("#5680F5", "Sky Azure", "Secondary Accent", 6, "Hover states, progress bars, and secondary badge highlights."),
                DailyColorInfo("#9BBDF9", "Periwinkle Frost", "Tint Fill", 4, "Subtle selected card backgrounds and pill containers.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Keep Klein Cobalt for Actions Only", "Reserving #254EDB strictly for clickable links and buttons trains users instantaneously on what is interactive.", "AFFORDANCE"),
                ColorEfficiencyTip("Pair Periwinkle Frost with Indigo Night", "Always place Indigo Night (#101935) text over Periwinkle Frost chips.", "WCAG"),
                ColorEfficiencyTip("Ideal for Crisp Geometric Sans", "Matches Satoshi, Inter, or General Sans for clean Swiss-style precision.", "TYPOGRAPHY")
            ),
            bestFor = listOf("SaaS & Cloud Software", "Architecture & Industrial", "Design System Tokens")
        ),
        PaletteOfTheDayEntry(
            name = "Peach Bloom",
            mood = "Pastel",
            tagline = "Sunlit apricot blush balanced by cool eucalyptus sage and deep cocoa.",
            story = "Using subtle complementary balance, Peach Bloom pairs warm coral-peach (#F4A28C, #FAD1BF) with a cooling touch of eucalyptus (#A7C7B7) and anchors the composition with rich warm umber (#3C2826) so typography never disappears.",
            palette = presetNamed("Peach Bloom"),
            colorInfos = listOf(
                DailyColorInfo("#FFF8F4", "Blossom Cream", "Canvas Ground", 58, "Barely-peach warm canvas bringing friendly light to screens."),
                DailyColorInfo("#3C2826", "Warm Espresso Ink", "Ink & Structure", 20, "Deep brownish-charcoal maintaining strong contrast across pastels."),
                DailyColorInfo("#F4A28C", "Coral Peach", "Primary Accent", 10, "Hero visual blocks and friendly featured cards paired with #3C2826."),
                DailyColorInfo("#FAD1BF", "Apricot Tint", "Card Surface", 7, "Soft background containers for onboarding tips and callouts."),
                DailyColorInfo("#A7C7B7", "Eucalyptus Leaf", "Cool Counterweight", 5, "Fresh botanical contrast pill breaking up warm pink-peach dominance.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Anchor Warmth with Eucalyptus", "A tiny 5% touch of #A7C7B7 cools down Coral Peach so the palette feels curated rather than sugary.", "BALANCE"),
                ColorEfficiencyTip("Use Dark Ink on Coral Peach", "Coral Peach (#F4A28C) fails contrast with white text — lock all labels to Warm Espresso Ink (#3C2826).", "WCAG"),
                ColorEfficiencyTip("Soft Pill Corners", "Shines inside rounded cards and friendly geometric typography like Figtree or Fraunces.", "STYLE")
            ),
            bestFor = listOf("Lifestyle & Parenting", "Boutique Bakeries", "Friendly Consumer Apps")
        ),
        PaletteOfTheDayEntry(
            name = "Market day",
            mood = "Warm",
            tagline = "Lively open-air market spices cooled with emerald teal and deep slate.",
            story = "Inspired by vibrant artisan stalls and Mediterranean spices, Market day balances high-energy magenta (#D91A60) and tangerine (#F25C05) against grounding teal (#1B8C6D) and harbor ink (#16323F) on warm parchment (#FFF4D6).",
            palette = presetNamed("Market day"),
            colorInfos = listOf(
                DailyColorInfo("#FFF4D6", "Sunlit Parchment", "Canvas Ground", 55, "Warm straw-cream ground bringing tactile poster energy."),
                DailyColorInfo("#16323F", "Harbor Charcoal", "Primary Ink", 22, "Deep teal-black delivering razor sharpness across headlines."),
                DailyColorInfo("#D91A60", "Hibiscus Magenta", "Hero Accent", 9, "Festive saturated magenta for standout tags and badges with white text."),
                DailyColorInfo("#F25C05", "Mandarin Spice", "Secondary CTA", 8, "Energetic citrus orange for action highlights and callouts."),
                DailyColorInfo("#1B8C6D", "Bazaar Emerald", "Cool Anchor", 6, "Rich green-teal balancing magenta and orange exuberance.")
            ),
            efficiencyTips = listOf(
                ColorEfficiencyTip("Let Parchment Breathe Between Hues", "Generous Sunlit Parchment (#FFF4D6) margins prevent Magenta, Orange, and Emerald from visually vibrating.", "LAYOUT"),
                ColorEfficiencyTip("Use Harbor Charcoal for Dense Text", "Keep multi-line prose strictly in #16323F rather than colored inks.", "WCAG"),
                ColorEfficiencyTip("Color-Code Categories", "Great for multi-category tags where Magenta, Orange, and Emerald each denote distinct content types.", "SYSTEM")
            ),
            bestFor = listOf("Cultural Events & Food Markets", "Editorial Campaigns", "Illustrative Brand Systems")
        ),
    )
}
