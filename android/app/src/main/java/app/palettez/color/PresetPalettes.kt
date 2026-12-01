package app.palettez.color

data class PresetPalette(
    val name: String,
    val mood: String,
    val colors: List<String>,
    val isMine: Boolean = false,
) {
    val roles: ColorEngine.Roles by lazy { ColorEngine.autoRoles(colors) }
    val contrastRatio: Double by lazy { ColorEngine.contrast(roles.background, roles.text) }
    val contrastGrade: String by lazy { ColorEngine.grade(contrastRatio) }
}

object PresetPalettes {
    val MOODS = listOf("All", "Earthy", "Warm", "Cool", "Pastel", "Bold", "Neutral")

    val ALL: List<PresetPalette> = listOf(
        // ---- YOUR SAVED SAMPLE ----
        PresetPalette(
            name = "Sunset",
            mood = "Warm",
            isMine = true,
            colors = listOf("#F6E7CB", "#E4572E", "#8C5383", "#F2A65A", "#2E4057", "#1B998B"),
        ),

        // ---- EARTHY (5 presets) ----
        PresetPalette(
            name = "Terracotta",
            mood = "Earthy",
            colors = listOf("#2F3E46", "#C8553D", "#F28F3B", "#588B8B", "#FFE8DC"),
        ),
        PresetPalette(
            name = "Clay & Moss",
            mood = "Earthy",
            colors = listOf("#2E3A23", "#8C6A4F", "#6B7F4E", "#D9B48F", "#F3ECE0"),
        ),
        PresetPalette(
            name = "Savanna",
            mood = "Earthy",
            colors = listOf("#1F2A22", "#C8643B", "#E59A55", "#3E5641", "#F4E6C9"),
        ),
        PresetPalette(
            name = "Desert Olive",
            mood = "Earthy",
            colors = listOf("#1E241C", "#7B845B", "#C9A66B", "#A3573A", "#EFE8D8"),
        ),
        PresetPalette(
            name = "Canyon Clay",
            mood = "Earthy",
            colors = listOf("#2B1914", "#B84B32", "#DE8B5F", "#6E7F72", "#FBF1E8"),
        ),

        // ---- WARM (4 presets + Sunset) ----
        PresetPalette(
            name = "Ember",
            mood = "Warm",
            colors = listOf("#3D0C11", "#D94F30", "#8E1B1B", "#F59E42", "#FCE8C8"),
        ),
        PresetPalette(
            name = "Market day",
            mood = "Warm",
            colors = listOf("#16323F", "#D91A60", "#F25C05", "#1B8C6D", "#FFF4D6"),
        ),
        PresetPalette(
            name = "Saffron Tea",
            mood = "Warm",
            colors = listOf("#2E1A12", "#D97724", "#F2B73D", "#9E3B33", "#FFF7E8"),
        ),
        PresetPalette(
            name = "Amber Velvet",
            mood = "Warm",
            colors = listOf("#241418", "#B53445", "#E86F38", "#D9A752", "#FDF3EB"),
        ),

        // ---- COOL (5 presets) ----
        PresetPalette(
            name = "Lagoon",
            mood = "Cool",
            colors = listOf("#0B3954", "#087E8B", "#5FB49C", "#F2A541", "#F5F1E8"),
        ),
        PresetPalette(
            name = "Night swim",
            mood = "Cool",
            colors = listOf("#101A2B", "#45607F", "#86A0BE", "#E4C36B", "#E4E7EA"),
        ),
        PresetPalette(
            name = "Nordic Fjord",
            mood = "Cool",
            colors = listOf("#0F1D28", "#2B5B7A", "#639AB5", "#88C4B6", "#F0F5F7"),
        ),
        PresetPalette(
            name = "Deep Forest",
            mood = "Cool",
            colors = listOf("#0F1E18", "#1E5641", "#4A8E6E", "#A7D86E", "#F1F6F1"),
        ),
        PresetPalette(
            name = "Cobalt Ice",
            mood = "Cool",
            colors = listOf("#101935", "#254EDB", "#5680F5", "#9BBDF9", "#F4F7FC"),
        ),

        // ---- PASTEL (5 presets) ----
        PresetPalette(
            name = "Sorbet",
            mood = "Pastel",
            colors = listOf("#3B3450", "#E7798F", "#C1F0DC", "#C9D7F8", "#FFF6E6"),
        ),
        PresetPalette(
            name = "Linen",
            mood = "Pastel",
            colors = listOf("#4B5859", "#C9828C", "#AFC5B3", "#E9B4BC", "#F6EEE8"),
        ),
        PresetPalette(
            name = "Matcha Oat",
            mood = "Pastel",
            colors = listOf("#29382C", "#94B88E", "#D5E3C8", "#DFB398", "#FAF6EE"),
        ),
        PresetPalette(
            name = "Lavender Mist",
            mood = "Pastel",
            colors = listOf("#2B233A", "#9B8AD4", "#D2C7F2", "#F2BED1", "#FBF9FD"),
        ),
        PresetPalette(
            name = "Peach Bloom",
            mood = "Pastel",
            colors = listOf("#3C2826", "#F4A28C", "#FAD1BF", "#A7C7B7", "#FFF8F4"),
        ),

        // ---- BOLD (5 presets) ----
        PresetPalette(
            name = "Palettez",
            mood = "Bold",
            colors = listOf("#151515", "#6A58CC", "#E2603F", "#F4C542", "#A7D86E", "#EFE9DF"),
        ),
        PresetPalette(
            name = "Pop",
            mood = "Bold",
            colors = listOf("#151515", "#FF3B6B", "#2979FF", "#FFC233", "#FFFFFF"),
        ),
        PresetPalette(
            name = "Riso",
            mood = "Bold",
            colors = listOf("#1A1A40", "#FF48B0", "#0078BF", "#FFE800", "#F5F1E8"),
        ),
        PresetPalette(
            name = "Acid Bauhaus",
            mood = "Bold",
            colors = listOf("#141414", "#E63946", "#FFB703", "#219EBC", "#F8F7F2"),
        ),
        PresetPalette(
            name = "Electric Club",
            mood = "Bold",
            colors = listOf("#0F101E", "#7C3AED", "#00E5FF", "#C3FF42", "#F5F6FF"),
        ),

        // ---- NEUTRAL (5 presets) ----
        PresetPalette(
            name = "Paper",
            mood = "Neutral",
            colors = listOf("#151515", "#4A453E", "#9C958A", "#D7CFC2", "#FBF8F3"),
        ),
        PresetPalette(
            name = "Concrete",
            mood = "Neutral",
            colors = listOf("#1F2124", "#3C4046", "#7D838C", "#C3C8CE", "#F2F3F5"),
        ),
        PresetPalette(
            name = "Espresso",
            mood = "Neutral",
            colors = listOf("#1B1613", "#54433A", "#8C7667", "#C9B9AA", "#F7F3EE"),
        ),
        PresetPalette(
            name = "Obsidian Ink",
            mood = "Neutral",
            colors = listOf("#0D0F12", "#282C34", "#5C6370", "#ABB2BF", "#F4F5F7"),
        ),
        PresetPalette(
            name = "Sandstone",
            mood = "Neutral",
            colors = listOf("#2E2924", "#756B5E", "#B8AB98", "#DFD6C7", "#FBF9F5"),
        ),
    )
}
