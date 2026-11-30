package app.palettez.fonts

import android.app.Application
import android.text.format.DateUtils
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class FontSort(val label: String) { Newest("Newest"), Popular("Popular"), Alpha("A–Z") }

class FontsViewModel(app: Application) : AndroidViewModel(app) {

    private val catalog = FontCatalog(app)
    val loader = FontLoader(app)

    private var googleFonts by mutableStateOf<List<FontInfo>>(emptyList())
    var importedFonts by mutableStateOf<List<FontInfo>>(emptyList()); private set
    val indieFonts = IndieFontsCatalog.getIndieFonts()

    val fonts: List<FontInfo>
        get() = importedFonts + indieFonts + googleFonts

    var loading by mutableStateOf(false); private set
    var status by mutableStateOf("Loading font list…"); private set

    var query by mutableStateOf("")
    var category by mutableStateOf(FontCategory.All)
    var sourceFilter by mutableStateOf(FontSource.All)
    var sort by mutableStateOf(FontSort.Newest)
    var previewText by mutableStateOf("The quick brown fox jumps over the lazy dog")
    var previewSize by mutableFloatStateOf(30f)
    var currentWindowDays by mutableStateOf(60)
    private var initialRefreshChecked = false

    init {
        viewModelScope.launch {
            loadImportedFonts()
            catalog.cached(currentWindowDays)?.let {
                googleFonts = it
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
        if (googleFonts.isNotEmpty()) {
            googleFonts = googleFonts.map { font ->
                val isNew = runCatching {
                    ChronoUnit.DAYS.between(LocalDate.parse(font.dateAdded.take(10)), today) <= windowDays
                }.getOrDefault(false)
                font.copy(isNew = isNew)
            }
            updateStatus(fromCache = true, windowDays = windowDays)
        }
        // SE-4: Respect "Update font list on open"; only hit network automatically if enabled
        if (!initialRefreshChecked) {
            initialRefreshChecked = true
            if (refreshOnOpen) {
                refresh(force = true, windowDays = windowDays)
            } else if (googleFonts.isEmpty()) {
                status = "Offline cache empty — tap refresh to download Google Fonts."
            }
        }
    }

    fun refresh(force: Boolean = true, windowDays: Int = currentWindowDays) {
        if (loading || (!force && googleFonts.isNotEmpty())) return
        loader.retryFailed()
        viewModelScope.launch {
            loading = true
            loadImportedFonts()
            runCatching { catalog.download(windowDays) }
                .onSuccess { googleFonts = it; updateStatus(fromCache = false, windowDays = windowDays) }
                .onFailure {
                    status = if (googleFonts.isEmpty()) "Couldn't reach Google Fonts. Check your connection and tap refresh."
                    else "Offline — showing the list saved ${relative(catalog.cachedAt)}."
                }
            loading = false
        }
    }

    private fun updateStatus(fromCache: Boolean, windowDays: Int = currentWindowDays) {
        val total = fonts.size
        val newCount = fonts.count { it.isNew }
        status = buildString {
            append("%,d families".format(total))
            if (importedFonts.isNotEmpty()) append(" · ${importedFonts.size} imported")
            append(" · ${indieFonts.size} indie")
            if (newCount > 0) append(" · $newCount new")
            append(if (fromCache) " · saved ${relative(catalog.cachedAt)}" else " · up to date")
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
