package app.palettez.fonts

/**
 * Curated collection of distinctive open-source typefaces from celebrated indie foundries
 * (Velvetyne Type Foundry, Collletttivo, and The League of Moveable Type).
 * Every family provides direct verified style URLs to official raw GitHub distributions.
 */
object IndieFontsCatalog {

    private fun indieFont(
        family: String,
        category: FontCategory,
        foundry: String,
        designer: String,
        popularity: Int,
        dateAdded: String,
        specimenUrl: String,
        styleUrls: Map<FontStyle, String>,
    ): FontInfo {
        val sortedStyles = styleUrls.keys.sortedWith(compareBy({ it.italic }, { it.weight }))
        val urlMap = styleUrls.entries.associate { (k, v) -> k.fileTag to v }
        return FontInfo(
            family = family,
            category = category,
            styles = sortedStyles,
            popularity = popularity,
            dateAdded = dateAdded,
            isNew = false,
            source = FontSource.Indie,
            foundry = foundry,
            designer = designer,
            license = "SIL Open Font License",
            directDownloadUrl = urlMap.values.firstOrNull(),
            styleUrls = urlMap,
            specimenUrlOverride = specimenUrl,
        )
    }

    fun getIndieFonts(): List<FontInfo> = listOf(
        // === Velvetyne Type Foundry (VTF) ===
        indieFont(
            family = "Bluu Next",
            category = FontCategory.Serif,
            foundry = "Velvetyne Type Foundry",
            designer = "Jean-Baptiste Morizot",
            popularity = 8,
            dateAdded = "2024-02-01",
            specimenUrl = "https://velvetyne.fr/fonts/bluu-next/",
            styleUrls = mapOf(
                FontStyle(700, false) to "https://raw.githubusercontent.com/velvetyne/BluuNext/master/Fonts/BluuNext-Bold.otf",
                FontStyle(700, true) to "https://raw.githubusercontent.com/velvetyne/BluuNext/master/Fonts/BluuNext-Bolditalic.otf",
                FontStyle(900, false) to "https://raw.githubusercontent.com/velvetyne/BluuNext/master/Fonts/BluuNext-Titling.otf",
            ),
        ),
        indieFont(
            family = "Sporting Grotesque",
            category = FontCategory.SansSerif,
            foundry = "Velvetyne Type Foundry",
            designer = "Lucas Le Bihan",
            popularity = 10,
            dateAdded = "2024-02-01",
            specimenUrl = "https://velvetyne.fr/fonts/sporting-grotesque/",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/velvetyne/Sporting-Grotesque/main/fonts/SportingGrotesque-Regular.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/velvetyne/Sporting-Grotesque/main/fonts/SportingGrotesque-Bold.otf",
            ),
        ),
        indieFont(
            family = "Trickster",
            category = FontCategory.Display,
            foundry = "Velvetyne Type Foundry",
            designer = "Jean-Baptiste Morizot",
            popularity = 14,
            dateAdded = "2024-02-01",
            specimenUrl = "https://velvetyne.fr/fonts/trickster/",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/velvetyne/Trickster/master/fonts/Trickster-Reg.ttf",
            ),
        ),
        indieFont(
            family = "Typefesse",
            category = FontCategory.Display,
            foundry = "Velvetyne Type Foundry",
            designer = "Océane Juvin",
            popularity = 20,
            dateAdded = "2024-02-01",
            specimenUrl = "https://velvetyne.fr/fonts/typefesse/",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/velvetyne/Typefesse/master/Fonts/1-otf/Typefesse_Pleine.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/velvetyne/Typefesse/master/Fonts/1-otf/Typefesse_Claire-Obscure.otf",
            ),
        ),
        indieFont(
            family = "Format 1452",
            category = FontCategory.Display,
            foundry = "Velvetyne Type Foundry",
            designer = "Frank Adebiaye",
            popularity = 26,
            dateAdded = "2024-02-01",
            specimenUrl = "https://velvetyne.fr/fonts/format-1452/",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/velvetyne/Format_1452/master/fonts/format_1452_web/format_1452-webfont.ttf",
            ),
        ),
        indieFont(
            family = "Commune Nuit Debout",
            category = FontCategory.Display,
            foundry = "Velvetyne Type Foundry",
            designer = "Collectif",
            popularity = 32,
            dateAdded = "2024-02-01",
            specimenUrl = "https://velvetyne.fr/fonts/commune-nuit-debout/",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/velvetyne/Commune-Nuit-Debout/master/fonts/webfonts/NuitDebout/Commune-Nuit_Debout_web.ttf",
            ),
        ),

        // === Collletttivo ===
        indieFont(
            family = "Apfel Grotezk",
            category = FontCategory.SansSerif,
            foundry = "Collletttivo",
            designer = "Luigi Gorlero",
            popularity = 12,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/apfel-grotezk",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/apfel-grotezk/main/fonts/ApfelGrotezk-Regular.otf",
                FontStyle(500, false) to "https://raw.githubusercontent.com/collletttivo/apfel-grotezk/main/fonts/ApfelGrotezk-Mittel.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/collletttivo/apfel-grotezk/main/fonts/ApfelGrotezk-Fett.otf",
                FontStyle(800, false) to "https://raw.githubusercontent.com/collletttivo/apfel-grotezk/main/fonts/ApfelGrotezk-Brukt.otf",
            ),
        ),
        indieFont(
            family = "Ortica",
            category = FontCategory.Serif,
            foundry = "Collletttivo",
            designer = "Benedetta Bovani",
            popularity = 16,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/ortica",
            styleUrls = mapOf(
                FontStyle(300, false) to "https://raw.githubusercontent.com/collletttivo/ortica/main/fonts/OrticaLinear-Light.otf",
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/ortica/main/fonts/OrticaLinear-Regular.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/collletttivo/ortica/main/fonts/OrticaLinear-Bold.otf",
            ),
        ),
        indieFont(
            family = "Mazius Display",
            category = FontCategory.Serif,
            foundry = "Collletttivo",
            designer = "Matteo Civaschi",
            popularity = 18,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/mazius-display",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/mazius-display/main/fonts/MaziusDisplay-Regular.otf",
                FontStyle(400, true) to "https://raw.githubusercontent.com/collletttivo/mazius-display/main/fonts/MaziusDisplay-Extraitalic.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/collletttivo/mazius-display/main/fonts/MaziusDisplay-Bold.otf",
                FontStyle(700, true) to "https://raw.githubusercontent.com/collletttivo/mazius-display/main/fonts/MaziusDisplay-ExtraItalicBold.otf",
            ),
        ),
        indieFont(
            family = "Necto Mono",
            category = FontCategory.Monospace,
            foundry = "Collletttivo",
            designer = "Marco Goran Romano",
            popularity = 22,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/necto-mono",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/necto-mono/main/fonts/NectoMono-Regular.otf",
            ),
        ),
        indieFont(
            family = "Coconat",
            category = FontCategory.Display,
            foundry = "Collletttivo",
            designer = "Sara Lavazza",
            popularity = 24,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/coconat",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/coconat/main/fonts/Coconat-Regular.otf",
                FontStyle(600, false) to "https://raw.githubusercontent.com/collletttivo/coconat/main/fonts/Coconat-Demi.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/collletttivo/coconat/main/fonts/Coconat-Bold.otf",
            ),
        ),
        indieFont(
            family = "Ronzino",
            category = FontCategory.SansSerif,
            foundry = "Collletttivo",
            designer = "Luigi Gorlero",
            popularity = 28,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/ronzino",
            styleUrls = mapOf(
                FontStyle(500, false) to "https://raw.githubusercontent.com/collletttivo/ronzino/main/fonts/Ronzino-Medium.otf",
                FontStyle(500, true) to "https://raw.githubusercontent.com/collletttivo/ronzino/main/fonts/Ronzino-MediumOblique.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/collletttivo/ronzino/main/fonts/Ronzino-Bold.otf",
                FontStyle(700, true) to "https://raw.githubusercontent.com/collletttivo/ronzino/main/fonts/Ronzino-BoldOblique.otf",
            ),
        ),
        indieFont(
            family = "Halibut",
            category = FontCategory.Serif,
            foundry = "Collletttivo",
            designer = "Collletttivo",
            popularity = 30,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/halibut",
            styleUrls = mapOf(
                FontStyle(200, false) to "https://raw.githubusercontent.com/collletttivo/halibut/main/fonts/Halibut-ExpandedThin.otf",
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/halibut/main/fonts/Halibut-ExpandedRegular.otf",
            ),
        ),
        indieFont(
            family = "Messapia",
            category = FontCategory.Display,
            foundry = "Collletttivo",
            designer = "Luca Marsano",
            popularity = 34,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/messapia",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/messapia/main/fonts/Messapia-Regular.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/collletttivo/messapia/main/fonts/Messapia-Bold.otf",
            ),
        ),
        indieFont(
            family = "Ribes",
            category = FontCategory.Serif,
            foundry = "Collletttivo",
            designer = "Collletttivo",
            popularity = 36,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/ribes",
            styleUrls = mapOf(
                FontStyle(300, false) to "https://raw.githubusercontent.com/collletttivo/ribes/main/fonts/Ribes-Light.otf",
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/ribes/main/fonts/Ribes-Regular.otf",
                FontStyle(900, false) to "https://raw.githubusercontent.com/collletttivo/ribes/main/fonts/Ribes-Black.otf",
            ),
        ),
        indieFont(
            family = "Sinistre",
            category = FontCategory.Display,
            foundry = "Collletttivo",
            designer = "Jules Durand",
            popularity = 38,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/sinistre",
            styleUrls = mapOf(
                FontStyle(700, false) to "https://raw.githubusercontent.com/collletttivo/sinistre/main/fonts/Sinistre-Bold.ttf",
                FontStyle(900, false) to "https://raw.githubusercontent.com/collletttivo/sinistre/main/fonts/Sinistre-Dark.ttf",
            ),
        ),
        indieFont(
            family = "Sneaky Times",
            category = FontCategory.Serif,
            foundry = "Collletttivo",
            designer = "Luigi Gorlero",
            popularity = 40,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/sneaky-times",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/sneaky-times/main/fonts/Sneaky-Times.otf",
            ),
        ),
        indieFont(
            family = "Absans",
            category = FontCategory.SansSerif,
            foundry = "Collletttivo",
            designer = "Valerio Monopoli",
            popularity = 42,
            dateAdded = "2024-03-01",
            specimenUrl = "https://collletttivo.it/typefaces/absans",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/collletttivo/absans/main/fonts/Absans-Regular.otf",
            ),
        ),

        // === The League of Moveable Type ===
        indieFont(
            family = "Junction",
            category = FontCategory.SansSerif,
            foundry = "The League of Moveable Type",
            designer = "Caroline Hadilaksono",
            popularity = 15,
            dateAdded = "2024-01-01",
            specimenUrl = "https://www.theleagueofmoveabletype.com/junction",
            styleUrls = mapOf(
                FontStyle(300, false) to "https://raw.githubusercontent.com/theleagueof/junction/master/Junction-light.otf",
                FontStyle(400, false) to "https://raw.githubusercontent.com/theleagueof/junction/master/Junction-regular.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/theleagueof/junction/master/Junction-bold.otf",
            ),
        ),
        indieFont(
            family = "Linden Hill",
            category = FontCategory.Serif,
            foundry = "The League of Moveable Type",
            designer = "Barry Schwartz",
            popularity = 35,
            dateAdded = "2024-01-01",
            specimenUrl = "https://www.theleagueofmoveabletype.com/linden-hill",
            styleUrls = mapOf(
                FontStyle(400, false) to "https://raw.githubusercontent.com/theleagueof/linden-hill/master/Linden%20Hill.otf",
                FontStyle(400, true) to "https://raw.githubusercontent.com/theleagueof/linden-hill/master/Linden%20Hill%20Italic.otf",
            ),
        ),
        indieFont(
            family = "Ostrich Sans",
            category = FontCategory.Display,
            foundry = "The League of Moveable Type",
            designer = "Tyler Finck",
            popularity = 44,
            dateAdded = "2024-01-01",
            specimenUrl = "https://www.theleagueofmoveabletype.com/ostrich-sans",
            styleUrls = mapOf(
                FontStyle(500, false) to "https://raw.githubusercontent.com/theleagueof/ostrich-sans/master/OstrichSans-Medium.otf",
                FontStyle(700, false) to "https://raw.githubusercontent.com/theleagueof/ostrich-sans/master/OstrichSans-Bold.otf",
                FontStyle(900, false) to "https://raw.githubusercontent.com/theleagueof/ostrich-sans/master/OstrichSans-Black.otf",
            ),
        ),
    )
}
