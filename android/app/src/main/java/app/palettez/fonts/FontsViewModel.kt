package app.palettez.fonts

import android.app.Application
import android.text.format.DateUtils
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class FontSort(val label: String) { Newest("Newest"), Popular("Popular"), Alpha("A–Z") }

class FontsViewModel(app: Application) : AndroidViewModel(app) {

    private val googleCatalog = FontCatalog(app)
    private val fontshareCatalog = FontshareCatalog(app)
    private val fontsourceCatalog = FontsourceCatalog(app)
    val loader = FontLoader(app)

    var googleFonts by mutableStateOf<List<FontInfo>>(emptyList()); private set
    var fontshareFonts by mutableStateOf<List<FontInfo>>(emptyList()); private set
    var fontsourceFonts by mutableStateOf<List<FontInfo>>(emptyList()); private set
    var importedFonts by mutableStateOf<List<FontInfo>>(emptyList()); private set
    val indieFonts = IndieFontsCatalog.getIndieFonts()

    val fonts: List<FontInfo>
        get() = importedFonts + fontshareFonts + indieFonts + fontsourceFonts + googleFonts

    var loading by mutableStateOf(false); private set
    var status by mutableStateOf("Loading font catalogs…"); private set

    var query by mutableStateOf("")
    var category by mutableStateOf(FontCategory.All)
    var sourceFilter by mutableStateOf(FontSource.All)
    var sort by mutableStateOf(FontSort.Newest)
    var previewText by mutableStateOf("The quick brown fox jumps over the lazy dog")
    var previewSize by mutableFloatStateOf(30f)
    var currentWindowDays by mutableIntStateOf(60)
    private var initialRefreshChecked = false

    init {
        viewModelScope.launch {
            loadImportedFonts()
            coroutineScope {
                val gDeferred = async { googleCatalog.cached(currentWindowDays) }
                val fsDeferred = async { fontshareCatalog.cached(currentWindowDays) }
                val ossDeferred = async { fontsourceCatalog.cached(currentWindowDays) }
                gDeferred.await()?.let { googleFonts = it }
                fsDeferred.await()?.let { fontshareFonts = it }
                ossDeferred.await()?.let { fontsourceFonts = it }
            }
            if (googleFonts.isNotEmpty() || fontshareFonts.isNotEmpty() || fontsourceFonts.isNotEmpty()) {
                updateStatus(fromCache = true, windowDays = currentWindowDays)
            }
        }
    }

    suspend fun loadImportedFonts() {
        importedFonts = ImportedFontsManager.getImportedFonts(getApplication())
    }

    fun importFont(uri: android.net.Uri, onComplete: (Result<FontInfo>) -> Unit = {}) {
        viewModelScope.launch {
            val result = ImportedFontsManager.importFont(getApplication(), uri)
            result.onSuccess {
                loadImportedFonts()
                sourceFilter = FontSource.Imported
            }
            onComplete(result)
        }
    }

    fun deleteImportedFont(family: String, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val success = ImportedFontsManager.deleteImportedFont(getApplication(), family)
            if (success) {
                loadImportedFonts()
            }
            onComplete(success)
        }
    }

    fun applySettings(refreshOnOpen: Boolean, windowDays: Int) {
        currentWindowDays = windowDays
        val today = LocalDate.now()
        val refreshWindow: (List<FontInfo>) -> List<FontInfo> = { list ->
            list.map { font ->
                val isNew = runCatching {
                    ChronoUnit.DAYS.between(LocalDate.parse(font.dateAdded.take(10)), today) <= windowDays
                }.getOrDefault(false)
                font.copy(isNew = isNew)
            }
        }
        if (googleFonts.isNotEmpty()) googleFonts = refreshWindow(googleFonts)
        if (fontshareFonts.isNotEmpty()) fontshareFonts = refreshWindow(fontshareFonts)
        if (fontsourceFonts.isNotEmpty()) fontsourceFonts = refreshWindow(fontsourceFonts)

        if (googleFonts.isNotEmpty() || fontshareFonts.isNotEmpty() || fontsourceFonts.isNotEmpty()) {
            updateStatus(fromCache = true, windowDays = windowDays)
        }

        // SE-4: Respect "Update font list on open"; only hit network automatically if enabled
        if (!initialRefreshChecked) {
            initialRefreshChecked = true
            if (refreshOnOpen) {
                refresh(force = true, windowDays = windowDays)
            } else if (googleFonts.isEmpty() && fontshareFonts.isEmpty() && fontsourceFonts.isEmpty()) {
                status = "Showing ${indieFonts.size} indie fonts — tap refresh to sync Google Fonts, Fontshare & Fontsource."
            }
        }
    }

    fun refresh(force: Boolean = true, windowDays: Int = currentWindowDays) {
        if (loading || (!force && googleFonts.isNotEmpty() && fontshareFonts.isNotEmpty() && fontsourceFonts.isNotEmpty())) return
        loader.retryFailed()
        viewModelScope.launch {
            loading = true
            loadImportedFonts()

            var anySuccess = false
            coroutineScope {
                val gJob = async { runCatching { googleCatalog.download(windowDays) } }
                val fsJob = async { runCatching { fontshareCatalog.download(windowDays) } }
                val ossJob = async { runCatching { fontsourceCatalog.download(windowDays) } }

                gJob.await().onSuccess { googleFonts = it; anySuccess = true }
                fsJob.await().onSuccess { fontshareFonts = it; anySuccess = true }
                ossJob.await().onSuccess { fontsourceFonts = it; anySuccess = true }
            }

            if (anySuccess) {
                updateStatus(fromCache = false, windowDays = windowDays)
            } else if (googleFonts.isEmpty() && fontshareFonts.isEmpty() && fontsourceFonts.isEmpty()) {
                status = "Offline — showing ${indieFonts.size} indie fonts. Connect & tap refresh for full catalogs."
            } else {
                status = "Offline — showing saved catalogs (${relative(googleCatalog.cachedAt)})."
            }
            loading = false
        }
    }

    private fun updateStatus(fromCache: Boolean, windowDays: Int = currentWindowDays) {
        val total = fonts.size
        val activeSources = buildList {
            if (googleFonts.isNotEmpty()) add("Google Fonts")
            if (fontshareFonts.isNotEmpty()) add("Fontshare")
            if (fontsourceFonts.isNotEmpty()) add("Fontsource")
            add("Indie")
            if (importedFonts.isNotEmpty()) add("Imported")
        }.size
        val newCount = fonts.count { it.isNew }
        status = buildString {
            append(String.format(java.util.Locale.US, "%,d families across %d sources", total, activeSources))
            if (newCount > 0) append(" · $newCount new")
            append(if (fromCache) " · saved ${relative(googleCatalog.cachedAt)}" else " · up to date")
        }
    }

    private fun relative(time: Long): String =
        if (time == 0L) "earlier" else DateUtils.getRelativeTimeSpanString(time).toString().lowercase()

    fun visible(): List<FontInfo> {
        val q = query.trim()
        val list = fonts.filter {
            (sourceFilter == FontSource.All || it.source == sourceFilter) &&
                (category == FontCategory.All || it.category == category) &&
                (q.isEmpty() ||
                    it.family.contains(q, ignoreCase = true) ||
                    it.category.label.contains(q, ignoreCase = true) ||
                    it.source.label.contains(q, ignoreCase = true) ||
                    (it.foundry?.contains(q, ignoreCase = true) == true) ||
                    (it.designer?.contains(q, ignoreCase = true) == true))
        }
        return when (sort) {
            FontSort.Newest -> list.sortedWith(
                compareByDescending<FontInfo> { it.source == FontSource.Imported }
                    .thenByDescending { it.dateAdded }
                    .thenBy { it.popularity }
            )
            FontSort.Popular -> list.sortedBy { it.popularity }
            FontSort.Alpha -> list.sortedBy { it.family.lowercase() }
        }
    }
}
