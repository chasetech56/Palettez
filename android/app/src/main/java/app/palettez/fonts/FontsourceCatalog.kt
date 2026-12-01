package app.palettez.fonts

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Fetches and caches non-Google open-source fonts from Fontsource (api.fontsource.org/v1/fonts),
 * such as Geist, Monaspace, Commit Mono, iA Writer, Iosevka, Maple Mono, Cooper Hewitt,
 * Redaction, Aileron, Uncut Sans, Open Sauce, etc.
 */
class FontsourceCatalog(context: Context) {
    private val file = File(context.filesDir, "fontsource-catalog.json")

    suspend fun cached(windowDays: Int = 60): List<FontInfo>? = withContext(Dispatchers.IO) {
        if (!file.exists()) null else runCatching { parse(file.readText(), windowDays) }.getOrNull()
    }

    suspend fun download(windowDays: Int = 60): List<FontInfo> = withContext(Dispatchers.IO) {
        val raw = httpGet("https://api.fontsource.org/v1/fonts")
        // Filter before saving to keep the cached file compact (~35KB instead of 540KB)
        val allArr = JSONArray(raw)
        val filtered = JSONArray()
        for (i in 0 until allArr.length()) {
            val obj = allArr.optJSONObject(i) ?: continue
            if (obj.optString("type") != "google") {
                filtered.put(obj)
            }
        }
        val compact = filtered.toString()
        val list = parse(compact, windowDays)
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(compact)
        tmp.renameTo(file)
        list
    }

    fun parse(json: String, windowDays: Int = 60): List<FontInfo> {
        val today = LocalDate.now()
        val arr = JSONArray(json)
        val result = ArrayList<FontInfo>(arr.length())

        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("type") == "google") continue

            val id = o.optString("id").trim()
            val family = o.optString("family").trim()
            if (id.isEmpty() || family.isEmpty()) continue

            // Skip CJK-only punctuation overlay helper packages that lack A-Z preview glyphs
            if (id.startsWith("yakuhan")) continue

            val category = mapCategory(o.optString("category", "sans-serif"))
            val defSubset = o.optString("defSubset", "latin").ifBlank { "latin" }
            val weightsArr = o.optJSONArray("weights")
            val stylesArr = o.optJSONArray("styles")

            val weights = buildList {
                if (weightsArr != null) {
                    for (w in 0 until weightsArr.length()) add(weightsArr.optInt(w, 400))
                }
            }.ifEmpty { listOf(400) }.distinct().sorted()

            val styleTypes = buildList {
                if (stylesArr != null) {
                    for (s in 0 until stylesArr.length()) add(stylesArr.optString(s, "normal"))
                }
            }.ifEmpty { listOf("normal") }.distinct()

            val styles = mutableListOf<FontStyle>()
            val styleUrls = linkedMapOf<String, String>()
            for (styleName in styleTypes) {
                val isItalic = styleName.equals("italic", ignoreCase = true)
                for (w in weights) {
                    val fontStyle = FontStyle(w.coerceIn(100, 900), isItalic)
                    styles.add(fontStyle)
                    styleUrls[fontStyle.fileTag] =
                        "https://cdn.jsdelivr.net/fontsource/fonts/$id@latest/$defSubset-$w-${if (isItalic) "italic" else "normal"}.ttf"
                }
            }

            val dateAdded = o.optString("lastModified", "").take(10)
            val isNew = runCatching {
                ChronoUnit.DAYS.between(LocalDate.parse(dateAdded), today) <= windowDays
            }.getOrDefault(false)

            val license = formatLicense(o.optString("license", "OFL-1.1"))

            result.add(
                FontInfo(
                    family = family,
                    category = category,
                    styles = styles.distinct().sortedWith(compareBy({ it.italic }, { it.weight })),
                    popularity = 200 + i,
                    dateAdded = dateAdded,
                    isNew = isNew,
                    source = FontSource.Fontsource,
                    foundry = "Fontsource Open Catalog",
                    designer = null,
                    license = license,
                    directDownloadUrl = styleUrls.values.firstOrNull(),
                    styleUrls = styleUrls,
                    slug = id,
                    specimenUrlOverride = "https://fontsource.org/fonts/$id",
                )
            )
        }
        return result
    }

    private fun mapCategory(raw: String): FontCategory = when (raw.lowercase()) {
        "sans-serif" -> FontCategory.SansSerif
        "serif" -> FontCategory.Serif
        "monospace" -> FontCategory.Monospace
        "handwriting" -> FontCategory.Handwriting
        else -> FontCategory.Display
    }

    private fun formatLicense(spdx: String): String = when (spdx.uppercase()) {
        "OFL-1.1" -> "SIL Open Font License 1.1"
        "APACHE-2.0" -> "Apache 2.0"
        "MIT" -> "MIT License"
        "CC0-1.0" -> "CC0 Public Domain"
        else -> spdx
    }
}
