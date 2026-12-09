package app.palettez.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.palettez.fonts.FontSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

val SELECTABLE_FONT_SOURCES: List<FontSource> = listOf(
    FontSource.Google,
    FontSource.Fontshare,
    FontSource.Fontsource,
    FontSource.Indie,
    FontSource.Imported,
)

val DEFAULT_FONT_SOURCES: Set<FontSource> = SELECTABLE_FONT_SOURCES.toSet()

fun FontSource.description(): String = when (this) {
    FontSource.Google -> "Live Google Fonts catalog synced with weights & variable info"
    FontSource.Fontshare -> "Commercial-quality free families from Indian Type Foundry"
    FontSource.Fontsource -> "Open-source web & developer fonts (Geist, Monaspace, etc.)"
    FontSource.Indie -> "Curated independent type foundries (Velvetyne, Collletttivo, Atipo)"
    FontSource.Imported -> "Import your own local .ttf and .otf font files offline"
    FontSource.All -> "All enabled font sources"
}

data class BetaFeatureDescriptor(
    val id: String,
    val title: String,
    val description: String,
)

val BETA_FEATURE_DESCRIPTORS = listOf(
    BetaFeatureDescriptor(
        id = "poster_analysis",
        title = "Poster Layout Detection",
        description = "Scan a poster or flyer offline to detect Headline, Visual Hook, Copy & column grids.",
    ),
    BetaFeatureDescriptor(
        id = "daily_spotlights",
        title = "Font & Color of the Day",
        description = "Daily curated typeface study and color palette guide with usage notes.",
    ),
    BetaFeatureDescriptor(
        id = "font_pairing",
        title = "Font Pairing Studio",
        description = "Archetype companion suggestions, live headline/body preview & dual CSS/ZIP export.",
    ),
)

enum class AppTheme(val id: String, val label: String) {
    Light("light", "Light"),
    Dark("dark", "Dark"),
    System("system", "System");

    companion object {
        fun fromId(id: String?): AppTheme = entries.firstOrNull { it.id == id } ?: System
    }
}

enum class CopyFormat(val label: String) {
    HEX("HEX"),
    RGB("RGB"),
    CMYK("CMYK"),
    HSL("HSL");

    companion object {
        fun fromLabel(label: String?): CopyFormat = entries.firstOrNull { it.label == label } ?: HEX
    }
}

data class AppSettings(
    val theme: AppTheme = AppTheme.System,
    val defaultColorCount: Int = 6,
    val copyFormat: CopyFormat = CopyFormat.HEX,
    val rememberGrid: Boolean = true,
    val refreshFonts: Boolean = true,
    val newWindowDays: Int = 60,
    val onboardingDone: Boolean = false,
    val enabledFontSources: Set<FontSource> = DEFAULT_FONT_SOURCES,
    val posterAnalysisEnabled: Boolean = true,
    val dailySpotlightsEnabled: Boolean = true,
    val fontPairingEnabled: Boolean = true,
)

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "palettez_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val DEFAULT_COLOR_COUNT = intPreferencesKey("default_color_count")
        val COPY_FORMAT = stringPreferencesKey("copy_format")
        val REMEMBER_GRID = booleanPreferencesKey("remember_grid")
        val REFRESH_FONTS = booleanPreferencesKey("refresh_fonts")
        val NEW_WINDOW_DAYS = intPreferencesKey("new_window_days")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val ENABLED_FONT_SOURCES = stringSetPreferencesKey("enabled_font_sources")
        val POSTER_ANALYSIS_ENABLED = booleanPreferencesKey("poster_analysis_enabled")
        val DAILY_SPOTLIGHTS_ENABLED = booleanPreferencesKey("daily_spotlights_enabled")
        val FONT_PAIRING_ENABLED = booleanPreferencesKey("font_pairing_enabled")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val rawSources = prefs[Keys.ENABLED_FONT_SOURCES]
        val parsedSources = decodeFontSources(rawSources)
        AppSettings(
            theme = AppTheme.fromId(prefs[Keys.THEME]),
            defaultColorCount = (prefs[Keys.DEFAULT_COLOR_COUNT] ?: 6).coerceIn(2, 12),
            copyFormat = CopyFormat.fromLabel(prefs[Keys.COPY_FORMAT]),
            rememberGrid = prefs[Keys.REMEMBER_GRID] ?: true,
            refreshFonts = prefs[Keys.REFRESH_FONTS] ?: true,
            newWindowDays = prefs[Keys.NEW_WINDOW_DAYS] ?: 60,
            onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
            enabledFontSources = parsedSources,
            posterAnalysisEnabled = prefs[Keys.POSTER_ANALYSIS_ENABLED] ?: true,
            dailySpotlightsEnabled = prefs[Keys.DAILY_SPOTLIGHTS_ENABLED] ?: true,
            fontPairingEnabled = prefs[Keys.FONT_PAIRING_ENABLED] ?: true,
        )
    }

    suspend fun setTheme(theme: AppTheme) {
        context.settingsDataStore.edit { it[Keys.THEME] = theme.id }
    }

    suspend fun setDefaultColorCount(count: Int) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_COLOR_COUNT] = count.coerceIn(2, 12) }
    }

    suspend fun setCopyFormat(format: CopyFormat) {
        context.settingsDataStore.edit { it[Keys.COPY_FORMAT] = format.label }
    }

    suspend fun setRememberGrid(remember: Boolean) {
        context.settingsDataStore.edit { it[Keys.REMEMBER_GRID] = remember }
    }

    suspend fun setRefreshFonts(refresh: Boolean) {
        context.settingsDataStore.edit { it[Keys.REFRESH_FONTS] = refresh }
    }

    suspend fun setNewWindowDays(days: Int) {
        context.settingsDataStore.edit { it[Keys.NEW_WINDOW_DAYS] = days }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.settingsDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setEnabledFontSources(sources: Set<FontSource>) {
        val valid = normalizeFontSources(sources)
        context.settingsDataStore.edit {
            it[Keys.ENABLED_FONT_SOURCES] = valid.map { src -> src.name }.toSet()
        }
    }

    suspend fun setPosterAnalysisEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.POSTER_ANALYSIS_ENABLED] = enabled }
    }

    suspend fun setDailySpotlightsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DAILY_SPOTLIGHTS_ENABLED] = enabled }
    }

    suspend fun setFontPairingEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.FONT_PAIRING_ENABLED] = enabled }
    }

    companion object {
        fun decodeFontSources(rawNames: Collection<String>?): Set<FontSource> {
            if (rawNames == null) return DEFAULT_FONT_SOURCES
            val decoded = rawNames.mapNotNull { name ->
                SELECTABLE_FONT_SOURCES.firstOrNull { it.name == name }
            }.toSet()
            return decoded.ifEmpty { DEFAULT_FONT_SOURCES }
        }

        fun normalizeFontSources(sources: Set<FontSource>): Set<FontSource> {
            val filtered = sources.filter { it in SELECTABLE_FONT_SOURCES }.toSet()
            return filtered.ifEmpty { setOf(FontSource.Google) }
        }
    }

    fun getFontCacheSizeBytes(): Long {
        val dir = File(context.cacheDir, "google-fonts")
        return if (!dir.exists()) 0L else dir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    fun clearFontCache() {
        val dir = File(context.cacheDir, "google-fonts")
        if (dir.exists()) {
            dir.listFiles()?.forEach { it.delete() }
        }
    }
}
