package app.palettez.fonts

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

object ImportedFontsManager {

    private const val CATALOG_FILE = "imported-fonts-catalog.json"
    private const val IMPORT_DIR = "imported_fonts"

    suspend fun getImportedFonts(context: Context): List<FontInfo> = withContext(Dispatchers.IO) {
        val catalogFile = File(context.filesDir, CATALOG_FILE)
        if (!catalogFile.exists()) return@withContext emptyList()

        runCatching {
            val json = catalogFile.readText()
            val arr = JSONArray(json)
            val list = mutableListOf<FontInfo>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val family = obj.getString("family")
                val category = FontCategory.from(obj.optString("category", "Display"))
                val dateAdded = obj.optString("dateAdded", LocalDate.now().toString())
                val designer = if (obj.has("designer") && !obj.isNull("designer")) obj.getString("designer").takeIf { it.isNotBlank() } else null
                val foundry = obj.optString("foundry", "Imported")
                val license = obj.optString("license", "Custom / Local License")
                val filePath = obj.getString("filePath")
                val localFile = File(filePath)

                if (localFile.exists() && localFile.length() > 0) {
                    val stylesArr = obj.optJSONArray("styles")
                    val styles = if (stylesArr != null && stylesArr.length() > 0) {
                        List(stylesArr.length()) { sIdx ->
                            val sObj = stylesArr.getJSONObject(sIdx)
                            FontStyle(sObj.getInt("weight"), sObj.getBoolean("italic"))
                        }
                    } else {
                        listOf(FontStyle(400, false))
                    }

                    list.add(
                        FontInfo(
                            family = family,
                            category = category,
                            styles = styles,
                            popularity = 1,
                            dateAdded = dateAdded,
                            isNew = true,
                            source = FontSource.Imported,
                            foundry = foundry,
                            designer = designer,
                            license = license,
                            localFile = localFile,
                        )
                    )
                }
            }
            list
        }.getOrDefault(emptyList())
    }

    suspend fun importFont(context: Context, uri: Uri): Result<FontInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = queryDisplayName(context, uri) ?: "imported_font.ttf"
            val fallbackName = fileName.substringBeforeLast(".")

            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Could not open file stream")

            require(FontParser.isValidSfnt(bytes)) {
                "Unsupported or corrupt font file (expected valid .ttf or .otf)"
            }

            val parsed = FontParser.parse(bytes, fallbackName = fallbackName)

            val dir = File(context.filesDir, IMPORT_DIR).apply { mkdirs() }
            val safeFamily = parsed.family.replace(Regex("""[^A-Za-z0-9]"""), "_").ifBlank { "ImportedFont" }
            val ext = if (bytes.size >= 4 && bytes[0] == 'O'.code.toByte() && bytes[1] == 'T'.code.toByte() && bytes[2] == 'T'.code.toByte() && bytes[3] == 'O'.code.toByte()) "otf" else "ttf"
            val targetFile = File(dir, "${safeFamily}_${parsed.weight}${if (parsed.italic) "i" else ""}.$ext")
            targetFile.writeBytes(bytes)

            val newStyle = FontStyle(parsed.weight, parsed.italic)

            // Update local catalog
            val existing = getImportedFonts(context).toMutableList()
            val existingIndex = existing.indexOfFirst { it.family.equals(parsed.family, ignoreCase = true) }

            val fontInfo = if (existingIndex >= 0) {
                val old = existing[existingIndex]
                val updatedStyles = (old.styles + newStyle).distinctBy { it.weight to it.italic }
                    .sortedWith(compareBy({ it.italic }, { it.weight }))
                val updated = old.copy(styles = updatedStyles, localFile = targetFile)
                existing[existingIndex] = updated
                updated
            } else {
                val created = FontInfo(
                    family = parsed.family,
                    category = FontCategory.Display,
                    styles = listOf(newStyle),
                    popularity = 1,
                    dateAdded = LocalDate.now().toString(),
                    isNew = true,
                    source = FontSource.Imported,
                    foundry = parsed.manufacturer ?: "Imported",
                    designer = parsed.designer,
                    license = parsed.license ?: "Custom / Local License",
                    localFile = targetFile,
                )
                existing.add(0, created)
                created
            }

            saveCatalog(context, existing)
            fontInfo
        }
    }

    suspend fun deleteImportedFont(context: Context, family: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val existing = getImportedFonts(context).toMutableList()
            val toRemove = existing.filter { it.family.equals(family, ignoreCase = true) }
            toRemove.forEach { it.localFile?.delete() }

            val remaining = existing.filterNot { it.family.equals(family, ignoreCase = true) }
            saveCatalog(context, remaining)
            true
        }.getOrDefault(false)
    }

    private fun saveCatalog(context: Context, fonts: List<FontInfo>) {
        val arr = JSONArray()
        for (f in fonts) {
            val obj = JSONObject()
            obj.put("family", f.family)
            obj.put("category", f.category.label)
            obj.put("dateAdded", f.dateAdded)
            obj.put("designer", f.designer ?: "")
            obj.put("foundry", f.foundry ?: "Imported")
            obj.put("license", f.license)
            obj.put("filePath", f.localFile?.absolutePath ?: "")

            val stylesArr = JSONArray()
            for (s in f.styles) {
                val sObj = JSONObject()
                sObj.put("weight", s.weight)
                sObj.put("italic", s.italic)
                stylesArr.put(sObj)
            }
            obj.put("styles", stylesArr)
            arr.put(obj)
        }
        val catalogFile = File(context.filesDir, CATALOG_FILE)
        catalogFile.writeText(arr.toString())
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        if (uri.scheme == "content") {
            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0 && cursor.moveToFirst()) {
                        return cursor.getString(nameIdx)
                    }
                }
            }
        }
        return uri.lastPathSegment
    }
}
