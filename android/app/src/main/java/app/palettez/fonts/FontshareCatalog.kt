package app.palettez.fonts

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Fetches and caches Indian Type Foundry's free Fontshare catalog (100+ commercial-grade fonts)
 * from api.fontshare.com with direct per-style .ttf URLs on cdn.fontshare.com.
 */
class FontshareCatalog(context: Context) {
    private val file = File(context.filesDir, "fontshare-catalog.json")

    suspend fun cached(windowDays: Int = 60): List<FontInfo>? = withContext(Dispatchers.IO) {
        if (!file.exists()) null else runCatching { parse(file.readText(), windowDays) }.getOrNull()
    }

    suspend fun download(windowDays: Int = 60): List<FontInfo> = withContext(Dispatchers.IO) {
        val allItems = JSONArray()
        var offset = 0
        val limit = 100
        while (true) {
            val raw = httpGet("https://api.fontshare.com/v2/fonts?offset=$offset&limit=$limit")
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray("fonts") ?: break
            for (i in 0 until arr.length()) {
                allItems.put(arr.getJSONObject(i))
            }
            if (!obj.optBoolean("has_more", false) || arr.length() == 0) break
            offset += arr.length()
        }

        val combined = JSONObject().put("fonts", allItems).toString()
        val list = parse(combined, windowDays)
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(combined)
        tmp.renameTo(file)
        list
    }

    fun parse(json: String, windowDays: Int = 60): List<FontInfo> {
        val today = LocalDate.now()
        val root = JSONObject(json)
        val arr = root.optJSONArray("fonts") ?: return emptyList()
        val result = ArrayList<FontInfo>(arr.length())

        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("name").trim()
            if (name.isEmpty()) continue
            val slug = o.optString("slug").trim().ifEmpty {
                name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
            }

            val rawCategory = o.optString("category", "Display")
            val category = mapCategory(rawCategory)

            val rawStyles = o.optJSONArray("styles")
            val parsedStyles = mutableListOf<FontStyle>()
            val styleUrls = linkedMapOf<String, String>()

            if (rawStyles != null) {
                for (sIdx in 0 until rawStyles.length()) {
                    val sObj = rawStyles.optJSONObject(sIdx) ?: continue
                    if (sObj.optBoolean("is_variable", false)) continue
                    val weightObj = sObj.optJSONObject("weight")
                    val weight = weightObj?.optInt("weight", 400) ?: 400
                    val italic = sObj.optBoolean("is_italic", false)
                    val filePath = sObj.optString("file").trim()
                    if (filePath.isEmpty()) continue

                    val style = FontStyle(weight.coerceIn(100, 900), italic)
                    val url = normalizeFontshareUrl(filePath)
                    parsedStyles.add(style)
                    styleUrls.putIfAbsent(style.fileTag, url)
                }
            }

            // Fallback if font only published a variable file
            if (parsedStyles.isEmpty() && rawStyles != null && rawStyles.length() > 0) {
                val sObj = rawStyles.optJSONObject(0)
                val filePath = sObj?.optString("file")?.trim().orEmpty()
                if (filePath.isNotEmpty()) {
                    val style = FontStyle(400, false)
                    val url = normalizeFontshareUrl(filePath)
                    parsedStyles.add(style)
                    styleUrls[style.fileTag] = url
                }
            }

            if (parsedStyles.isEmpty()) continue

            val sortedStyles = parsedStyles.distinct().sortedWith(compareBy({ it.italic }, { it.weight }))
            val designersArr = o.optJSONArray("designers")
            val designerNames = buildList {
                if (designersArr != null) {
                    for (dIdx in 0 until designersArr.length()) {
                        designersArr.optJSONObject(dIdx)?.optString("name")?.trim()?.takeIf { it.isNotEmpty() }?.let(::add)
                    }
                }
            }.joinToString(", ").takeIf { it.isNotEmpty() }

            val publisher = o.optJSONObject("publisher")?.optString("name")?.trim()?.takeIf { it.isNotEmpty() }
                ?: "Fontshare (ITF)"
            val dateAdded = o.optString("inserted_at", "").take(10)
            val isNew = o.optBoolean("is_new", false) || runCatching {
                ChronoUnit.DAYS.between(LocalDate.parse(dateAdded), today) <= windowDays
            }.getOrDefault(false)

            val views = o.optInt("views", 0)
            val popularity = if (views > 0) (10_000_000 / views).coerceIn(1, 50_000) else (500 + i)

            result.add(
                FontInfo(
                    family = name,
                    category = category,
                    styles = sortedStyles,
                    popularity = popularity,
                    dateAdded = dateAdded,
                    isNew = isNew,
                    source = FontSource.Fontshare,
                    foundry = publisher,
                    designer = designerNames,
                    license = "Fontshare Free Commercial",
                    directDownloadUrl = styleUrls.values.firstOrNull(),
                    styleUrls = styleUrls,
                    slug = slug,
                    specimenUrlOverride = "https://www.fontshare.com/fonts/$slug",
                )
            )
        }
        return result
    }

    private fun normalizeFontshareUrl(rawPath: String): String {
        val withScheme = when {
            rawPath.startsWith("https://", ignoreCase = true) -> rawPath
            rawPath.startsWith("//") -> "https:$rawPath"
            else -> "https://$rawPath"
        }
        return if (withScheme.endsWith(".ttf", ignoreCase = true) || withScheme.endsWith(".otf", ignoreCase = true)) {
            withScheme
        } else {
            "$withScheme.ttf"
        }
    }

    private fun mapCategory(raw: String): FontCategory {
        val lower = raw.lowercase()
        return when {
            lower.contains("mono") -> FontCategory.Monospace
            lower.contains("handwritten") || lower.contains("script") -> FontCategory.Handwriting
            lower.contains("serif") || lower.contains("slab") -> FontCategory.Serif
            lower.contains("sans") -> FontCategory.SansSerif
            else -> FontCategory.Display
        }
    }
}
