package app.palettez.fonts

import java.time.LocalDate

data class FontUseCase(
    val title: String,
    val description: String,
    val recommendedWeights: String,
)

data class FontOfTheDayPairing(
    val companionFamily: String,
    val role: String,
    val reason: String,
)

data class FontOfTheDayEntry(
    val family: String,
    val source: FontSource,
    val category: FontCategory,
    val designer: String,
    val yearReleased: String,
    val tagline: String,
    val history: String,
    val dnaHighlights: List<String>,
    val useCases: List<FontUseCase>,
    val pairings: List<FontOfTheDayPairing>,
    val sampleHeadline: String,
    val sampleBody: String,
)

/**
 * Deterministic daily curated typography dossier ("Font of the Day").
 * Anchored so 2026-12-01 opens on Inter and rotates cleanly every calendar day.
 */
object FontOfTheDayCatalog {

    private val anchorDate = LocalDate.of(2026, 12, 1)

    fun forDate(date: LocalDate = LocalDate.now()): FontOfTheDayEntry {
        val index = (date.toEpochDay() - anchorDate.toEpochDay()).mod(ENTRIES.size)
        return ENTRIES[index]
    }

    fun byIndex(index: Int): FontOfTheDayEntry {
        val safe = index.mod(ENTRIES.size)
        return ENTRIES[safe]
    }

    fun indexOf(entry: FontOfTheDayEntry): Int =
        ENTRIES.indexOfFirst { it.family == entry.family }.coerceAtLeast(0)

    val count: Int get() = ENTRIES.size

    val ENTRIES: List<FontOfTheDayEntry> = listOf(
        FontOfTheDayEntry(
            family = "Inter",
            source = FontSource.Google,
            category = FontCategory.SansSerif,
            designer = "Rasmus Andersson",
            yearReleased = "2017",
            tagline = "Engineered from the pixel grid up for screen legibility and dense UI.",
            history = "Created in 2016–2017 by Swedish designer and early Figma contributor Rasmus Andersson, Inter began as an experiment called 'Interface' when existing system fonts felt cramped at small UI sizes. Inspired by classic Swiss Neo-Grotesques like Helvetica and Univers, Andersson gave Inter an extra-tall x-height, open apertures, and contextual alternates (slashed zero, tabular figures) so mixed numbers and labels stay unmistakable across every density.",
            dnaHighlights = listOf("Tall x-height", "Open apertures", "Tabular figures", "Slashed zero"),
            useCases = listOf(
                FontUseCase(
                    title = "SaaS Dashboards & Complex Data Tables",
                    description = "Crisp tabular numerals and distinct glyph shapes (1/l/I, 0/O) prevent misreads in financial metrics, charts, and admin panels.",
                    recommendedWeights = "400 Regular · 500 Medium · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Mobile & Cross-Platform Design Systems",
                    description = "Consistent baseline geometry keeps buttons, inputs, and dense microcopy legible down to 11sp without losing hierarchy.",
                    recommendedWeights = "400 Regular · 700 Bold"
                ),
                FontUseCase(
                    title = "Long-Form Documentation & Technical Blogs",
                    description = "Generous inner counters reduce eye fatigue across multi-paragraph product guides and developer portals.",
                    recommendedWeights = "400 Regular · 400 Italic · 700 Bold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Playfair Display", "Editorial Contrast", "High-contrast serif drama elevates hero titles above Inter's clean UI restraint."),
                FontOfTheDayPairing("Fraunces", "Expressive Heritage", "Warm soft-serif curves add personality to marketing sections backed by Inter body copy."),
                FontOfTheDayPairing("JetBrains Mono", "Developer Technical", "Aligned proportions make code blocks, badges, and API specs sit effortlessly inline.")
            ),
            sampleHeadline = "Designed for computer screens.",
            sampleBody = "Open apertures and a tall x-height keep labels, dense tables, and body paragraphs effortless to scan."
        ),
        FontOfTheDayEntry(
            family = "Playfair Display",
            source = FontSource.Google,
            category = FontCategory.Serif,
            designer = "Claus Eggers Sørensen",
            yearReleased = "2011",
            tagline = "High-contrast Transitional display serif sculpted for modern editorial impact.",
            history = "Danish type designer Claus Eggers Sørensen released Playfair Display in 2011, drawing inspiration from late 18th-century European Enlightenment letterforms — especially John Baskerville and the Scotch Roman cuts. Moving away from flat digital proportions, it pairs hairline serifs and dramatic thick-thin modulation with a broad x-height tailored for contemporary screens.",
            dnaHighlights = listOf("Hairline serifs", "High stroke contrast", "Ball terminals", "Sweeping italics"),
            useCases = listOf(
                FontUseCase(
                    title = "Editorial Magazine Mastheads & Feature Titles",
                    description = "Delivers unmistakable literary authority and fashion-forward elegance at 36sp+ display sizes.",
                    recommendedWeights = "700 Bold · 700 Italic · 900 Black"
                ),
                FontUseCase(
                    title = "Luxury, Hospitality & Culinary Branding",
                    description = "Expressive ball terminals and sharp serifs communicate craft, heritage, and tactile refinement on menus and packaging.",
                    recommendedWeights = "500 Medium · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Pull Quotes & Cultural Landing Pages",
                    description = "Italic cuts carry calligraphic rhythm that anchors visual storytelling beside photography.",
                    recommendedWeights = "400 Italic · 600 Italic"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Inter", "Modern UI Grounding", "Neutral grotesque clarity keeps body copy clean while Playfair commands attention."),
                FontOfTheDayPairing("Figtree", "Warm Contemporary", "Friendly circular geometry softens Playfair's crisp historical serifs."),
                FontOfTheDayPairing("Lato", "Humanist Companion", "Balanced proportions complement Playfair's classical rhythm without competing.")
            ),
            sampleHeadline = "Modern Romantic Editorial",
            sampleBody = "Inspired by 18th-century Enlightenment broadsheets, shaped for contemporary digital headlines."
        ),
        FontOfTheDayEntry(
            family = "JetBrains Mono",
            source = FontSource.Google,
            category = FontCategory.Monospace,
            designer = "Philipp Nurullin",
            yearReleased = "2020",
            tagline = "Developer-first monospace with tall lowercase height and smart code ligatures.",
            history = "Commissioned by JetBrains and released open-source in 2020 under Philipp Nurullin's direction, JetBrains Mono was engineered specifically after studying how programmers' eyes scan vertical code blocks. By increasing lowercase height while holding uniform character advance widths, it maximizes character clarity and eliminates visual clutter across dense syntax.",
            dnaHighlights = listOf("Tall lowercase", "138+ code ligatures", "Oval forms", "True italics"),
            useCases = listOf(
                FontUseCase(
                    title = "IDEs, Terminals & Developer Tools",
                    description = "Clear distinction between 0/O, 1/l/I and bracket glyphs dramatically cuts syntax parsing errors.",
                    recommendedWeights = "400 Regular · 500 Medium"
                ),
                FontUseCase(
                    title = "Design Token & Color Spec Badges",
                    description = "Crisp tabular spacing aligns HEX codes, CSS variables, and telemetry readouts vertically across cards.",
                    recommendedWeights = "500 Medium · 700 Bold"
                ),
                FontUseCase(
                    title = "Technical Architecture Diagrams & Changelogs",
                    description = "Brings authentic engineering precision to release trackers and API documentation.",
                    recommendedWeights = "400 Regular · 600 SemiBold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Anton", "Poster Spec Contrast", "Palettez signature pairing: condensed impact headers grounded by mono telemetry."),
                FontOfTheDayPairing("Inter", "Product & Docs Balance", "Seamless hierarchy between technical readouts and clean UI prose."),
                FontOfTheDayPairing("Figtree", "Friendly Dev Brand", "Approachable geometric sans paired with crisp engineering monospacing.")
            ),
            sampleHeadline = "#E4572E · OKLab(0.64, 0.16, 0.11)",
            sampleBody = "fun renderTokens(hex: String) = ColorEngine.scaleOf(hex).joinToString()"
        ),
        FontOfTheDayEntry(
            family = "Cabinet Grotesk",
            source = FontSource.Fontshare,
            category = FontCategory.SansSerif,
            designer = "Indian Type Foundry",
            yearReleased = "2021",
            tagline = "Playful, sharp-featured neo-grotesque built for bold visual brands.",
            history = "Released by Indian Type Foundry via Fontshare, Cabinet Grotesk blends Swiss structural discipline with spirited, idiosyncratic quirks — pinched joins, angled stroke terminals, and tight headline tracking. Designed to shine brightest at heavy display weights, it has become a staple across modern design portfolios, creative studios, and bold digital brands.",
            dnaHighlights = listOf("Pinched ink traps", "Tight display rhythm", "Expressive weights", "Modern quirk"),
            useCases = listOf(
                FontUseCase(
                    title = "Creative Agency & Portfolio Heroes",
                    description = "Black and Extrabold cuts turn short statements into graphic architectural blocks.",
                    recommendedWeights = "700 Bold · 800 Extrabold · 900 Black"
                ),
                FontUseCase(
                    title = "Startup Identity & Product Launches",
                    description = "Feels confident and fresh where generic sans-serifs blend into the background.",
                    recommendedWeights = "500 Medium · 700 Bold"
                ),
                FontUseCase(
                    title = "Poster & Packaging Typography",
                    description = "Strong vertical presence holds up against vibrant color-block layouts.",
                    recommendedWeights = "800 Extrabold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Inter", "Crisp Body Copy", "Calm neutral text offsets Cabinet Grotesk's expressive display character."),
                FontOfTheDayPairing("Zodiak", "Editorial Counterweight", "Sharp contemporary serif from Fontshare balances bold grotesque headlines."),
                FontOfTheDayPairing("JetBrains Mono", "Studio Technical", "Adds crisp mono metadata under heavyweight agency headings.")
            ),
            sampleHeadline = "BOLD STUDIO IDENTITY",
            sampleBody = "Sharp terminals and deep weights built to give modern brands unmistakable character."
        ),
        FontOfTheDayEntry(
            family = "Fraunces",
            source = FontSource.Google,
            category = FontCategory.Serif,
            designer = "Phaedra Charles & Flavia Zimbardi",
            yearReleased = "2020",
            tagline = "Tactile, swooping soft-serif inspired by early 20th-century advertising type.",
            history = "Created by Undercase Type (Phaedra Charles and Flavia Zimbardi) in 2020, Fraunces revives the warmth of early 1900s display types like Windsor and Cooper Black. Its variable optical-size and 'softness' axes bring liquid ink bleed and chunky terminals into modern web and mobile typography.",
            dnaHighlights = listOf("Soft rounded serifs", "Retro warmth", "Optical modulation", "Chunky italics"),
            useCases = listOf(
                FontUseCase(
                    title = "Artisanal Food, Coffee & Craft Brands",
                    description = "Organically rounded serifs immediately convey warmth, human touch, and heritage.",
                    recommendedWeights = "600 SemiBold · 700 Bold · 900 Black"
                ),
                FontUseCase(
                    title = "Independent Publishing & Zines",
                    description = "Expressive italics bring playful editorial energy to section openers and essays.",
                    recommendedWeights = "400 Italic · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Warm Consumer App Onboarding",
                    description = "Welcomes users without sterile corporate coldness.",
                    recommendedWeights = "500 Medium · 700 Bold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Figtree", "Modern Friendly Pair", "Rounded geometric clarity harmonizes with Fraunces' soft ink traps."),
                FontOfTheDayPairing("Inter", "Clean Functional Body", "Keeps controls and descriptions crystal clear beneath rich serif headings."),
                FontOfTheDayPairing("Space Grotesk", "Quirky Contrast", "An offbeat editorial pairing of organic curves and futuristic corners.")
            ),
            sampleHeadline = "Warm Craft & Tactile Ink",
            sampleBody = "Inspired by early 20th-century old-style serifs, reimagined with organic warmth."
        ),
        FontOfTheDayEntry(
            family = "Space Grotesk",
            source = FontSource.Google,
            category = FontCategory.SansSerif,
            designer = "Florian Karsten",
            yearReleased = "2018",
            tagline = "Proportional grotesque adapted from Space Mono's idiosyncratic tech DNA.",
            history = "Designed by Florian Karsten in 2018, Space Grotesk took Colophon Foundry's popular fixed-width Space Mono and converted it into a proportional family. By keeping Space Mono's signature deep ink traps, squared shoulders, and quirky lowercase gestures while freeing character widths, it became an instant favorite for tech and design-forward brands.",
            dnaHighlights = listOf("Squared curves", "Deep ink traps", "Tech heritage", "Clean numerals"),
            useCases = listOf(
                FontUseCase(
                    title = "AI, Hardware & Frontier Tech Sites",
                    description = "Signals precision and forward motion without looking rigid or dated.",
                    recommendedWeights = "500 Medium · 700 Bold"
                ),
                FontUseCase(
                    title = "Conference & Exhibition Branding",
                    description = "Distinctive uppercase glyphs work beautifully in poster lockups and wayfinding.",
                    recommendedWeights = "600 SemiBold · 700 Bold"
                ),
                FontUseCase(
                    title = "Compact UI Labels & Navigation",
                    description = "Sturdy strokes hold visual weight cleanly on dark and vibrant cards.",
                    recommendedWeights = "400 Regular · 500 Medium"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Space Mono", "Sister Monospace", "Identical skeletal DNA makes badges, code, and headlines feel bespoke."),
                FontOfTheDayPairing("Inter", "Readable Body", "Smooths out multi-paragraph reading beneath quirky Space Grotesk headers."),
                FontOfTheDayPairing("DM Sans", "Clean Geometric", "Lightweight secondary text pairing with balanced x-height.")
            ),
            sampleHeadline = "ARCHITECTURAL TECH SYSTEM",
            sampleBody = "Born from fixed-width roots, retaining angular ink traps across proportional letterforms."
        ),
        FontOfTheDayEntry(
            family = "Anton",
            source = FontSource.Google,
            category = FontCategory.Display,
            designer = "Vernon Adams",
            yearReleased = "2011",
            tagline = "Heavy condensed impact grotesque built to dominate posters and color blocks.",
            history = "Crafted by the late British type designer Vernon Adams in 2011, Anton reworks traditional sans-serif advertising wood types — like Impact and Compacta — for crisp high-DPI digital rendering. Opening up its counters just enough for modern screens, Anton turns uppercase headlines into solid, poster-ready graphic architecture.",
            dnaHighlights = listOf("Ultra-condensed", "Heavy solid stems", "High impact", "Tight tracking"),
            useCases = listOf(
                FontUseCase(
                    title = "Color-Block Specimen & App Headers",
                    description = "Palettez's signature display face: delivers immediate hierarchy on cream and dark surfaces.",
                    recommendedWeights = "400 Regular (Display)"
                ),
                FontUseCase(
                    title = "Music Flyers, Sports & Event Posters",
                    description = "Packs maximum word count into narrow vertical columns at massive point sizes.",
                    recommendedWeights = "400 Regular"
                ),
                FontUseCase(
                    title = "KPI Callouts & Hero Stat Blocks",
                    description = "Big numbers stand out effortlessly on presentation slides and thumbnails.",
                    recommendedWeights = "400 Regular"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Figtree", "Palettez Signature", "Soft open-counter sans provides easy reading beneath Anton's heavyweight shout."),
                FontOfTheDayPairing("JetBrains Mono", "Specimen Metadata", "Crisp monospace captions frame poster typography cleanly."),
                FontOfTheDayPairing("Inter", "Neutral Body", "Lets heavy condensed headers carry 100% of the visual drama.")
            ),
            sampleHeadline = "GRAPHIC WOODTYPE PUNCH",
            sampleBody = "Condensed industrial stems designed to fill columns edge-to-edge with visual energy."
        ),
        FontOfTheDayEntry(
            family = "Satoshi",
            source = FontSource.Fontshare,
            category = FontCategory.SansSerif,
            designer = "Deni Anggara",
            yearReleased = "2021",
            tagline = "Modernist geometric-grotesque hybrid with razor-sharp contemporary balance.",
            history = "Designed by Indonesian typographer Deni Anggara for Indian Type Foundry's Fontshare in 2021, Satoshi draws from early 20th-century industrial grotesques and Swiss modernism. Combining circular geometric bowls with crisp grotesque terminals, it bridges clean product interfaces and expressive editorial layouts.",
            dnaHighlights = listOf("Modernist geometry", "Crisp terminals", "Balanced counters", "UI & Display range"),
            useCases = listOf(
                FontUseCase(
                    title = "Modern Web Apps & Product Landing Pages",
                    description = "Delivers a bespoke, studio-crafted alternative to Inter or Helvetica across hero copy and UI.",
                    recommendedWeights = "400 Regular · 500 Medium · 700 Bold"
                ),
                FontUseCase(
                    title = "Minimalist Brand Identities",
                    description = "Subtle geometric perfection creates clean wordmarks with zero ornament.",
                    recommendedWeights = "700 Bold · 900 Black"
                ),
                FontUseCase(
                    title = "Pitch Decks & Investor Presentations",
                    description = "Reads authoritatively at both slide-title scale and dense footnote captions.",
                    recommendedWeights = "500 Medium · 700 Bold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Instrument Serif", "High-Fashion Editorial", "Condensed editorial serifs sharpen Satoshi's modernist geometry."),
                FontOfTheDayPairing("JetBrains Mono", "Modern Telemetry", "Crisp technical foil for sleek product interfaces."),
                FontOfTheDayPairing("Boska", "Fontshare Heritage", "Sculptural high-contrast serif pairing within the Fontshare family.")
            ),
            sampleHeadline = "Modernist Geometric Craft",
            sampleBody = "Where Swiss industrial rigor meets crisp contemporary digital geometry."
        ),
        FontOfTheDayEntry(
            family = "Figtree",
            source = FontSource.Google,
            category = FontCategory.SansSerif,
            designer = "Erik Kennedy",
            yearReleased = "2022",
            tagline = "Warm, crisp geometric sans crafted specifically for clean modern interfaces.",
            history = "Designed by UI educator and designer Erik Kennedy and released open-source in 2022, Figtree set out to hit the sweet spot between overly stiff neo-grotesques and overly bubbly rounded fonts. With subtly friendly curves, clean geometry, and a comprehensive weight ladder, it powers approachable consumer tools like Palettez.",
            dnaHighlights = listOf("Warm geometry", "Generous counters", "Crisp hierarchy", "Approachable tone"),
            useCases = listOf(
                FontUseCase(
                    title = "Consumer Mobile Apps & Toolkits",
                    description = "Friendly proportions keep everyday buttons, chips, and settings pleasant to read.",
                    recommendedWeights = "400 Regular · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Clean Onboarding & Empty States",
                    description = "Communicates clarity and warmth without sounding clinical.",
                    recommendedWeights = "500 Medium · 700 Bold"
                ),
                FontUseCase(
                    title = "Mixed Editorial & UI Cards",
                    description = "Pairs seamlessly with bold display fonts across modular card layouts.",
                    recommendedWeights = "400 Regular · 600 SemiBold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Anton", "Palettez Bold Edition", "Heavy condensed headlines anchored by crisp, welcoming body text."),
                FontOfTheDayPairing("Fraunces", "Warm Storytelling", "Soft rounded serifs amplify Figtree's human touch."),
                FontOfTheDayPairing("Playfair Display", "Modern Editorial", "High-contrast elegance tempered by clean geometric legibility.")
            ),
            sampleHeadline = "Clean Friendly Geometry",
            sampleBody = "Crafted for crisp mobile controls, balanced line heights, and effortless scanning."
        ),
        FontOfTheDayEntry(
            family = "Clash Display",
            source = FontSource.Fontshare,
            category = FontCategory.Display,
            designer = "Indian Type Foundry",
            yearReleased = "2021",
            tagline = "Wide, razor-angled display neo-grotesque radiating contemporary luxury.",
            history = "Built by Indian Type Foundry as a flagship Fontshare release, Clash Display is an expanded neo-grotesque display family characterized by tiny open apertures, sharp vertical cuts, and wide confident stance. It excels wherever headlines need immediate luxury, street-culture confidence, or architectural punch.",
            dnaHighlights = listOf("Wide stance", "Tight apertures", "Architectural cuts", "High impact"),
            useCases = listOf(
                FontUseCase(
                    title = "Fashion, Sneakers & Youth Culture Drops",
                    description = "Expanded proportions command attention across full-bleed campaign banners.",
                    recommendedWeights = "600 SemiBold · 700 Bold"
                ),
                FontUseCase(
                    title = "Interactive Microsites & 3D Web Headers",
                    description = "Bold geometric strokes stay razor-clean over dark gradients and photography.",
                    recommendedWeights = "500 Medium · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Album Artwork & Event Titles",
                    description = "Minimalist uppercase lockups look instantly iconic with generous letter spacing.",
                    recommendedWeights = "600 SemiBold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("General Sans", "Clean Functional Foil", "Crisp understated sans keeps product details effortless below wide Clash headers."),
                FontOfTheDayPairing("Inter", "UI Readability", "Hyper-clear small labels offset Clash Display's tight apertures."),
                FontOfTheDayPairing("Space Mono", "Futurist Badge", "Monospaced drop numbers and timestamps pair tightly with wide display type.")
            ),
            sampleHeadline = "WIDE CULTURAL PRESENCE",
            sampleBody = "Expanded proportions and taut apertures tailored for bold contemporary campaigns."
        ),
        FontOfTheDayEntry(
            family = "Bluu Next",
            source = FontSource.Indie,
            category = FontCategory.Serif,
            designer = "Jean-Baptiste Morizot",
            yearReleased = "2018",
            tagline = "Chiseled, sharp-serif display face from Velvetyne blending gothic & modern edge.",
            history = "Originally sketched by Jean-Baptiste Morizot and published by the pioneering French collective Velvetyne Type Foundry, Bluu Next pushes blackletter and traditional serif geometry through a razor-sharp contemporary lens. Dramatic angular cuts and sweeping italics make it an indie favorite for zines, posters, and identity work.",
            dnaHighlights = listOf("Angular terminals", "Gothic DNA", "Dramatic cuts", "Indie classic"),
            useCases = listOf(
                FontUseCase(
                    title = "Music Posters, Festivals & Record Covers",
                    description = "Cuts sharply across noisy textures and experimental poster grids.",
                    recommendedWeights = "700 Bold · 900 Titling"
                ),
                FontUseCase(
                    title = "Cultural Magazines & Indie Book Covers",
                    description = "Balances scholarly heritage with unmistakable avant-garde attitude.",
                    recommendedWeights = "700 Bold · 700 Italic"
                ),
                FontUseCase(
                    title = "Statement Logos & Monograms",
                    description = "Single words take on sculptural graphic weight.",
                    recommendedWeights = "900 Titling"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Sporting Grotesque", "Velvetyne Duo", "Fellow VTF neo-grotesque matches Bluu Next's bold indie attitude."),
                FontOfTheDayPairing("Inter", "Clean Captions", "Neutral UI clarity lets Bluu Next remain the undisputed star."),
                FontOfTheDayPairing("JetBrains Mono", "Editorial Colophon", "Crisp technical notes underline chiseled serif headlines.")
            ),
            sampleHeadline = "Chiseled Indie Manifesto",
            sampleBody = "Razor-angled serifs from Velvetyne Type Foundry pushing historical forms forward."
        ),
        FontOfTheDayEntry(
            family = "Merriweather",
            source = FontSource.Google,
            category = FontCategory.Serif,
            designer = "Eben Sorkin",
            yearReleased = "2010",
            tagline = "Sturdy, warm screen serif engineered specifically for long-form digital reading.",
            history = "Created by Eben Sorkin in 2010, Merriweather was crafted from day one for comfortable reading on lower- and high-resolution displays alike. Featuring a very large x-height, slightly condensed proportions, sturdy slab-like serifs, and open counters, it remains one of the most reliable workhorse book serifs online.",
            dnaHighlights = listOf("Large x-height", "Sturdy serifs", "Condensed width", "Open counters"),
            useCases = listOf(
                FontUseCase(
                    title = "Digital Journalism & Long Essays",
                    description = "Guides the reader's eye effortlessly down 2,000+ word articles without stroke shimmer.",
                    recommendedWeights = "400 Regular · 400 Italic · 700 Bold"
                ),
                FontUseCase(
                    title = "Academic Papers & Knowledge Bases",
                    description = "Carries traditional scholarly gravitas while maximizing words per line cleanly.",
                    recommendedWeights = "400 Regular · 700 Bold"
                ),
                FontUseCase(
                    title = "Editorial Newsletter Body Copy",
                    description = "Renders reliably across mobile mail clients and dark/light themes.",
                    recommendedWeights = "400 Regular"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Open Sans", "Classic Editorial Duo", "Matched open humanist proportions make titles and articles flow seamlessly."),
                FontOfTheDayPairing("Montserrat", "Sharp Architectural Head", "Wide geometric capitals contrast neatly with condensed Merriweather body text."),
                FontOfTheDayPairing("Inter", "Modern News UI", "Clean navigationchrome and metadata paired with literary serif reading.")
            ),
            sampleHeadline = "Comfortable Long-Form Reading",
            sampleBody = "Sturdy serifs and open counters designed for calm, focused reading across screens."
        ),
        FontOfTheDayEntry(
            family = "Apfel Grotezk",
            source = FontSource.Indie,
            category = FontCategory.SansSerif,
            designer = "Luigi Gorlero",
            yearReleased = "2020",
            tagline = "Clean, softly rounded European grotesque crafted by Italian collective Collletttivo.",
            history = "Designed by Luigi Gorlero and released open-source through Milan-based collective Collletttivo, Apfel Grotezk draws from mid-century Swiss and German signage lettering. Its slightly wide proportions, rounded subtle corners, and balanced 4-weight range (Regular, Mittel, Fett, Brukt) bring refined gallery poise to open-source design.",
            dnaHighlights = listOf("Warm Swiss DNA", "Gallery poise", "Subtle rounding", "Custom weights"),
            useCases = listOf(
                FontUseCase(
                    title = "Architecture, Gallery & Exhibition Catalogs",
                    description = "Clean neutrality with subtle Italian character elevates minimalist editorial grids.",
                    recommendedWeights = "400 Regular · 500 Mittel"
                ),
                FontUseCase(
                    title = "Independent Brand & Packaging Systems",
                    description = "Stands out cleanly from default Google Fonts in lookbooks and labels.",
                    recommendedWeights = "700 Fett · 800 Brukt"
                ),
                FontUseCase(
                    title = "Editorial Headlines & Grid Callouts",
                    description = "Crisp proportions sit solidly inside Swiss multi-column grids.",
                    recommendedWeights = "500 Mittel · 700 Fett"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Ortica", "Collletttivo Serif", "Fellow Collletttivo serif pairs warm literary rhythm with Apfel's poise."),
                FontOfTheDayPairing("Necto Mono", "Studio Index", "Clean monospace tags alongside European grotesque titles."),
                FontOfTheDayPairing("Lora", "Classic Foil", "Delicate calligraphic serif warms minimalist layouts.")
            ),
            sampleHeadline = "EUROPEAN GALLERY POISE",
            sampleBody = "Released open-source by Collletttivo with refined geometric warmth and editorial rhythm."
        ),
        FontOfTheDayEntry(
            family = "Lora",
            source = FontSource.Google,
            category = FontCategory.Serif,
            designer = "Cyreal (Olga Karpushina & Alexei Vanyashin)",
            yearReleased = "2011",
            tagline = "Well-balanced contemporary serif rooted in expressive brush calligraphy.",
            history = "Created by foundry Cyreal in 2011, Lora marries delicate brushed curves with sturdy driving serifs suited for modern screens. Its contrast between crisp razor serifs and flowing diagonal strokes gives editorial websites and storytelling apps an unmistakable literary grace.",
            dnaHighlights = listOf("Brushed curves", "Moderate contrast", "Literary rhythm", "Italic flourish"),
            useCases = listOf(
                FontUseCase(
                    title = "Publishing Platforms & Storytelling Apps",
                    description = "Captures classic print warmth without sacrificing sharp mobile readability.",
                    recommendedWeights = "400 Regular · 500 Medium · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Creative Portfolios & Case Studies",
                    description = "Italic headings elevate pull-quotes and narrative transitions.",
                    recommendedWeights = "400 Italic · 700 Bold"
                ),
                FontUseCase(
                    title = "Boutique E-Commerce Descriptions",
                    description = "Adds thoughtful heritage tone to craft and lifestyle product pages.",
                    recommendedWeights = "400 Regular"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Montserrat", "Architectural Contrast", "Sharp geometric uppercase headings heighten Lora's soft calligraphic grace."),
                FontOfTheDayPairing("Inter", "Editorial Utility", "Neutral UI labels keep article interfaces clean around Lora text."),
                FontOfTheDayPairing("Poppins", "Geometric Pop", "Circular sans headings paired cleanly with literary serif paragraphs.")
            ),
            sampleHeadline = "Calligraphic Digital Grace",
            sampleBody = "Rooted in brush calligraphy and tuned for balanced contrast across screens and print."
        ),
        FontOfTheDayEntry(
            family = "General Sans",
            source = FontSource.Fontshare,
            category = FontCategory.SansSerif,
            designer = "Frode Helland",
            yearReleased = "2021",
            tagline = "Compact, ultra-rationalist grotesque built as a precision design-system workhorse.",
            history = "Designed by Norwegian type designer Frode Helland for Fontshare (Indian Type Foundry), General Sans takes its cues from 1950s rationalist corporate typography while polishing spacing and curves for crisp modern screens. Its slightly compact footprint makes it exceptionally space-efficient for dashboards and mobile UI.",
            dnaHighlights = listOf("Compact footprint", "Rationalist DNA", "Razor legibility", "6 balanced weights"),
            useCases = listOf(
                FontUseCase(
                    title = "Enterprise & Productivity Interfaces",
                    description = "Compact horizontal width fits dense toolbars and multi-column nav cleanly.",
                    recommendedWeights = "400 Regular · 500 Medium · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Corporate & Fintech Identity",
                    description = "Communicates calm competence, trustworthiness, and clean engineering rigor.",
                    recommendedWeights = "500 Medium · 700 Bold"
                ),
                FontUseCase(
                    title = "Body Copy Under Expressive Display",
                    description = "Steps back gracefully beneath loud display headers like Clash Display.",
                    recommendedWeights = "400 Regular · 500 Medium"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Clash Display", "ITF Flagship Duo", "High-energy expanded headlines grounded by compact General Sans UI."),
                FontOfTheDayPairing("Gambetta", "Rationalist Serif", "Balanced Fontshare serif pairing for editorial callouts."),
                FontOfTheDayPairing("JetBrains Mono", "System Specs", "Sharp mono tags paired seamlessly with clean rationalist headings.")
            ),
            sampleHeadline = "Rationalist System Precision",
            sampleBody = "Compact proportions and rationalist polish built for modern product interfaces."
        ),
        FontOfTheDayEntry(
            family = "Poppins",
            source = FontSource.Google,
            category = FontCategory.SansSerif,
            designer = "Indian Type Foundry (Jonny Pinhorn & Ninad Kale)",
            yearReleased = "2014",
            tagline = "Pure circular geometric sans uniting Devanagari and Latin scripts cleanly.",
            history = "Published by Indian Type Foundry in 2014 with Jonny Pinhorn designing the Latin script and Ninad Kale crafting Devanagari, Poppins pushed pure geometric modernism into multi-script harmony. Near-monolinear strokes and crisp circular bowls give it a cheerful, forward-looking energy popular across startups and apps worldwide.",
            dnaHighlights = listOf("True circles", "Single-story 'a' option", "Monolinear feel", "Multi-script harmony"),
            useCases = listOf(
                FontUseCase(
                    title = "Friendly Consumer Onboarding & Cards",
                    description = "Circular geometry feels optimistic, tidy, and instantly legible on mobile.",
                    recommendedWeights = "500 Medium · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Education & Creative Learning Apps",
                    description = "Clear simple letter skeletons are effortless for fast scanning across age groups.",
                    recommendedWeights = "400 Regular · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Bold Geometric Callouts & Badges",
                    description = "Round bowls align naturally inside pill chips and rounded containers.",
                    recommendedWeights = "700 Bold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Playfair Display", "Geometric Drama", "High-contrast serif romance contrasts neatly with pure circular geometry."),
                FontOfTheDayPairing("Inter", "Dense Body Fallback", "Handles small 12sp captions cleanly under friendly Poppins headings."),
                FontOfTheDayPairing("Lora", "Editorial Balance", "Warm literary serifs soften circular sans headlines.")
            ),
            sampleHeadline = "Pure Geometric Optimism",
            sampleBody = "Near-monolinear strokes and circular bowls crafted across Latin and Devanagari scripts."
        ),
        FontOfTheDayEntry(
            family = "EB Garamond",
            source = FontSource.Google,
            category = FontCategory.Serif,
            designer = "Georg Duffner & Octavio Pardo",
            yearReleased = "2011",
            tagline = "Faithful open-source revival of Claude Garamont's 16th-century French Renaissance classic.",
            history = "Started in 2011 by Viennese designer Georg Duffner and later expanded by Octavio Pardo, EB Garamond directly Digitizes Konrad Berner's iconic 1592 specimen of Claude Garamont's Roman and Robert Granjon's Italic types. Five centuries on, its organic proportion and sweeping italics remain the gold standard of book typography.",
            dnaHighlights = listOf("1592 Egenolff-Berner", "Renaissance italics", "Low contrast grace", "Classical proportions"),
            useCases = listOf(
                FontUseCase(
                    title = "Literary Books, Essays & Long Fiction",
                    description = "Timeless horizontal flow carries readers page after page with classic humanist warmth.",
                    recommendedWeights = "400 Regular · 400 Italic · 500 Medium"
                ),
                FontUseCase(
                    title = "Academic, Museum & Cultural Print",
                    description = "Signals enduring scholarly authority and museum-grade editorial heritage.",
                    recommendedWeights = "400 Regular · 600 SemiBold"
                ),
                FontUseCase(
                    title = "Classic Monograms & Editorial Invitations",
                    description = "Authentic Renaissance italics bring unmatched grace to formal titles.",
                    recommendedWeights = "400 Italic · 700 Bold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Inter", "Museum Digital Guide", "Hyper-clean modern UI keeps navigation crisp beside historical serifs."),
                FontOfTheDayPairing("Oswald", "Sharp Tension", "Condensed modern gothic headings contrast sharply against classical Garamond."),
                FontOfTheDayPairing("Lato", "Humanist Companion", "Warm contemporary sans harmonizes with Renaissance proportions.")
            ),
            sampleHeadline = "Five Centuries of Garamont",
            sampleBody = "Faithfully revived from the 1592 Berner specimen with Granjon's sweeping italics."
        ),
        FontOfTheDayEntry(
            family = "Oswald",
            source = FontSource.Google,
            category = FontCategory.SansSerif,
            designer = "Vernon Adams, Kalapi Gajjar & Cyreal",
            yearReleased = "2011",
            tagline = "Reworked Alternate Gothic condensed display workhorse tuned for digital screens.",
            history = "Originally designed by Vernon Adams in 2011 as a digital reworking of classic 20th-century Alternate Gothic condensed faces, Oswald was optimized to fit tight grid columns across pixel screens without blurring. Later updated by Kalapi Gajjar and Cyreal with lighter and heavier weights, it remains an editorial headline powerhouse.",
            dnaHighlights = listOf("Alternate Gothic roots", "Tight horizontal width", "Tall capitals", "Screen crispness"),
            useCases = listOf(
                FontUseCase(
                    title = "News Headlines & Sports Editorial",
                    description = "Packs dramatic breaking titles cleanly into narrow mobile viewports.",
                    recommendedWeights = "500 Medium · 600 SemiBold · 700 Bold"
                ),
                FontUseCase(
                    title = "Modular Bento Grids & Posters",
                    description = "Condensed rhythm locks tightly against vertical column guides.",
                    recommendedWeights = "600 SemiBold · 700 Bold"
                ),
                FontUseCase(
                    title = "YouTube Thumbnails & Video Titles",
                    description = "Instant scannability from small preview cards up to full 16:9 exports.",
                    recommendedWeights = "700 Bold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Open Sans", "Balanced Open Body", "Welcoming humanist proportions relieve tight condensed tension."),
                FontOfTheDayPairing("EB Garamond", "Heritage vs. Grit", "Renaissance serifs create striking editorial tension under tall gothic heads."),
                FontOfTheDayPairing("Merriweather", "Editorial Story", "Classic literary serif pairs solidly with punchy news titles.")
            ),
            sampleHeadline = "ALTERNATE GOTHIC REBORN",
            sampleBody = "Condensed vertical rhythm optimized to fit narrow columns with unmistakable clarity."
        ),
        FontOfTheDayEntry(
            family = "Sporting Grotesque",
            source = FontSource.Indie,
            category = FontCategory.SansSerif,
            designer = "Lucas Le Bihan",
            yearReleased = "2016",
            tagline = "Wide, muscular Parisian grotesque from Velvetyne with bold athletic attitude.",
            history = "Designed by Lucas Le Bihan and distributed open-source by Velvetyne Type Foundry, Sporting Grotesque draws directly from mid-century French athletic jersey typography and street signage. Its generous width, heavy shoulder cuts, and subtle idiosyncrasies have made it an underground design favorite worldwide.",
            dnaHighlights = listOf("Wide stance", "French athletic DNA", "Muscular strokes", "Indie favorite"),
            useCases = listOf(
                FontUseCase(
                    title = "Streetwear, Skate & Athletic Identity",
                    description = "Wide bold proportions sit naturally across jerseys, tags, and campaign posters.",
                    recommendedWeights = "400 Regular · 700 Bold"
                ),
                FontUseCase(
                    title = "Art Zines & Music Festival Graphics",
                    description = "Unapologetic character gives flyers instant street credibility.",
                    recommendedWeights = "700 Bold"
                ),
                FontUseCase(
                    title = "Section Openers in Color-Block Layouts",
                    description = "Bold horizontality balances tall vertical grid structures.",
                    recommendedWeights = "400 Regular · 700 Bold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("Bluu Next", "Velvetyne Edge", "Two iconic Velvetyne faces colliding in dynamic editorial hierarchy."),
                FontOfTheDayPairing("Inter", "Technical Details", "Quiet compact labels ground oversized Sporting headers."),
                FontOfTheDayPairing("JetBrains Mono", "Match Stats & Spec", "Crisp scoreboard telemetry under muscular grotesque titles.")
            ),
            sampleHeadline = "WIDE FRENCH ATHLETIC TYPE",
            sampleBody = "Inspired by vintage European sportswear typography and published open-source by Velvetyne."
        ),
        FontOfTheDayEntry(
            family = "DM Sans",
            source = FontSource.Google,
            category = FontCategory.SansSerif,
            designer = "Colophon Foundry & Jonny Pinhorn",
            yearReleased = "2019",
            tagline = "Low-contrast geometric sans built in collaboration with Google for crisp digital UI.",
            history = "Commissioned by Google from London-based Colophon Foundry (with Latin design rooted in ITF's Poppins and adjusted for compact UI clarity) in 2019, DM Sans refined geometric proportions for clean small-text performance. Its steady contrast and airy rhythm make it a go-to foundation for contemporary web design.",
            dnaHighlights = listOf("Low contrast", "Clean geometry", "Crisp small scale", "Modern staple"),
            useCases = listOf(
                FontUseCase(
                    title = "Minimalist Portfolio & SaaS Websites",
                    description = "Feels lighter and slightly warmer than cold Swiss grotesques.",
                    recommendedWeights = "400 Regular · 500 Medium · 700 Bold"
                ),
                FontUseCase(
                    title = "Clean Mobile Onboarding & Cards",
                    description = "Open counters preserve readability across light cream and deep dark themes.",
                    recommendedWeights = "400 Regular · 500 Medium"
                ),
                FontUseCase(
                    title = "Editorial Captions & Navigation Bars",
                    description = "Compact geometric polish keeps headers balanced across aspect ratios.",
                    recommendedWeights = "500 Medium · 700 Bold"
                )
            ),
            pairings = listOf(
                FontOfTheDayPairing("DM Serif Display", "Sister Display Serif", "Designed in tandem by Colophon for effortless high-contrast harmony."),
                FontOfTheDayPairing("Space Grotesk", "Creative Tech", "Pairs clean functional body text with quirky technical display."),
                FontOfTheDayPairing("Playfair Display", "Editorial Chic", "Classic high-fashion serifs anchored by modern low-contrast sans.")
            ),
            sampleHeadline = "Clean Modern Interface Sans",
            sampleBody = "Low-contrast geometric balance engineered with Colophon Foundry for small-scale clarity."
        ),
    )
}
