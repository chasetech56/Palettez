package app.palettez.fonts

import java.io.File
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class ParsedFontMetadata(
    val family: String,
    val subfamily: String,
    val fullName: String,
    val postScriptName: String,
    val weight: Int,
    val italic: Boolean,
    val designer: String? = null,
    val manufacturer: String? = null,
    val license: String? = null,
)

/**
 * Pure Kotlin parser for TrueType (.ttf) and OpenType (.otf) font headers.
 * Extracts family name, style, weight, and license info directly from the binary
 * 'name' and 'OS/2' tables without external native dependencies.
 */
object FontParser {

    fun parse(file: File): ParsedFontMetadata {
        return runCatching {
            parse(file.readBytes(), fallbackName = file.nameWithoutExtension)
        }.getOrElse {
            fallbackFromFileName(file.nameWithoutExtension)
        }
    }

    fun parse(stream: InputStream, fallbackName: String = "Imported Font"): ParsedFontMetadata {
        return runCatching {
            parse(stream.readBytes(), fallbackName = fallbackName)
        }.getOrElse {
            fallbackFromFileName(fallbackName)
        }
    }

    /** Checks whether [bytes] begins with a valid TrueType or OpenType SFNT header. */
    fun isValidSfnt(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        val buffer = ByteBuffer.wrap(bytes, 0, 12).order(ByteOrder.BIG_ENDIAN)
        val sfntVersion = buffer.int
        return sfntVersion == 0x00010000 ||
            sfntVersion == 0x4F54544F || // 'OTTO'
            sfntVersion == 0x74727565 || // 'true'
            sfntVersion == 0x74797031 || // 'typ1'
            sfntVersion == 0x74746366    // 'ttcf'
    }

    fun parse(bytes: ByteArray, fallbackName: String = "Imported Font"): ParsedFontMetadata {
        if (bytes.size < 12) return fallbackFromFileName(fallbackName)

        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        val sfntVersion = buffer.int

        // Valid SFNT headers: 0x00010000 (TrueType), 0x4F54544F ('OTTO'), 0x74727565 ('true'), 0x74797031 ('typ1')
        val isValidSfnt = isValidSfnt(bytes)

        if (!isValidSfnt) return fallbackFromFileName(fallbackName)

        val numTables = buffer.short.toInt() and 0xFFFF
        if (numTables <= 0 || bytes.size < 12 + (numTables * 16)) {
            return fallbackFromFileName(fallbackName)
        }

        buffer.position(12) // Skip searchRange, entrySelector, rangeShift

        var nameTableOffset = -1
        var nameTableLength = 0
        var os2TableOffset = -1
        var os2TableLength = 0

        for (i in 0 until numTables) {
            val tag = buffer.int
            buffer.int // checksum
            val offset = buffer.int
            val length = buffer.int

            when (tag) {
                0x6E616D65 -> { // 'name'
                    nameTableOffset = offset
                    nameTableLength = length
                }
                0x4F532F32 -> { // 'OS/2'
                    os2TableOffset = offset
                    os2TableLength = length
                }
            }
        }

        val nameStrings = if (nameTableOffset > 0 && nameTableOffset + nameTableLength <= bytes.size) {
            parseNameTable(bytes, nameTableOffset, nameTableLength)
        } else {
            emptyMap()
        }

        var weight = 400
        var italic = false

        if (os2TableOffset > 0 && os2TableOffset + 64 <= bytes.size) {
            runCatching {
                val os2Buf = ByteBuffer.wrap(bytes, os2TableOffset, os2TableLength).order(ByteOrder.BIG_ENDIAN)
                val os2Version = os2Buf.short.toInt() and 0xFFFF
                os2Buf.short // xAvgCharWidth
                val usWeightClass = os2Buf.short.toInt() and 0xFFFF
                if (usWeightClass in 100..900) {
                    weight = usWeightClass
                }
                if (os2TableLength >= 64) {
                    os2Buf.position(62)
                    val fsSelection = os2Buf.short.toInt() and 0xFFFF
                    if ((fsSelection and 0x01) != 0) italic = true
                    if (weight == 400 && (fsSelection and 0x20) != 0) weight = 700
                }
            }
        }

        // Typographic names (16/17) take precedence over legacy names (1/2)
        val family = nameStrings[16] ?: nameStrings[1] ?: fallbackName
        val subfamily = nameStrings[17] ?: nameStrings[2] ?: "Regular"
        val fullName = nameStrings[4] ?: "$family $subfamily"
        val postScriptName = nameStrings[6] ?: family.replace(" ", "")

        // If OS/2 wasn't present or gave default 400, inspect subfamily name
        val lowerSub = subfamily.lowercase()
        if (weight == 400) {
            when {
                lowerSub.contains("thin") || lowerSub.contains("hairline") -> weight = 100
                lowerSub.contains("extralight") || lowerSub.contains("extra light") -> weight = 200
                lowerSub.contains("light") -> weight = 300
                lowerSub.contains("medium") -> weight = 500
                lowerSub.contains("semibold") || lowerSub.contains("semi bold") || lowerSub.contains("demi") -> weight = 600
                lowerSub.contains("extrabold") || lowerSub.contains("extra bold") -> weight = 800
                lowerSub.contains("black") || lowerSub.contains("heavy") -> weight = 900
                lowerSub.contains("bold") -> weight = 700
            }
        }
        if (!italic && (lowerSub.contains("italic") || lowerSub.contains("oblique"))) {
            italic = true
        }

        return ParsedFontMetadata(
            family = family.trim(),
            subfamily = subfamily.trim(),
            fullName = fullName.trim(),
            postScriptName = postScriptName.trim(),
            weight = weight,
            italic = italic,
            designer = nameStrings[9]?.trim(),
            manufacturer = nameStrings[8]?.trim(),
            license = nameStrings[13]?.trim(),
        )
    }

    private fun parseNameTable(bytes: ByteArray, offset: Int, length: Int): Map<Int, String> {
        val result = mutableMapOf<Int, String>()
        val buf = ByteBuffer.wrap(bytes, offset, length).order(ByteOrder.BIG_ENDIAN)
        val format = buf.short.toInt() and 0xFFFF
        val count = buf.short.toInt() and 0xFFFF
        val stringOffset = buf.short.toInt() and 0xFFFF

        val stringBase = offset + stringOffset

        for (i in 0 until count) {
            if (buf.remaining() < 12) break
            val platformID = buf.short.toInt() and 0xFFFF
            val encodingID = buf.short.toInt() and 0xFFFF
            val languageID = buf.short.toInt() and 0xFFFF
            val nameID = buf.short.toInt() and 0xFFFF
            val strLength = buf.short.toInt() and 0xFFFF
            val strOffset = buf.short.toInt() and 0xFFFF

            val absStrPos = stringBase + strOffset
            if (absStrPos + strLength <= bytes.size) {
                val str = when (platformID) {
                    3, 0 -> { // Windows or Unicode -> UTF-16BE
                        runCatching { String(bytes, absStrPos, strLength, Charsets.UTF_16BE) }.getOrNull()
                    }
                    1 -> { // Macintosh -> Latin / ASCII
                        runCatching { String(bytes, absStrPos, strLength, Charsets.ISO_8859_1) }.getOrNull()
                    }
                    else -> null
                }
                if (!str.isNullOrBlank() && (!result.containsKey(nameID) || platformID == 3)) {
                    result[nameID] = str
                }
            }
        }
        return result
    }

    private fun fallbackFromFileName(fileName: String): ParsedFontMetadata {
        val clean = fileName.replace(Regex("""[-_]"""), " ")
        val lower = clean.lowercase()
        var weight = 400
        var italic = false

        when {
            lower.contains("thin") -> weight = 100
            lower.contains("extralight") -> weight = 200
            lower.contains("light") -> weight = 300
            lower.contains("medium") -> weight = 500
            lower.contains("semibold") -> weight = 600
            lower.contains("extrabold") -> weight = 800
            lower.contains("black") -> weight = 900
            lower.contains("bold") -> weight = 700
        }
        if (lower.contains("italic") || lower.contains("oblique")) {
            italic = true
        }

        val family = clean.replace(Regex("""(?i)(regular|extrabold|extra bold|semibold|semi bold|extralight|extra light|bold|italic|light|medium|black|thin|oblique)"""), "").trim()
        val finalFamily = if (family.isBlank()) clean else family

        return ParsedFontMetadata(
            family = finalFamily,
            subfamily = if (weight == 700 && italic) "Bold Italic" else if (weight == 700) "Bold" else if (italic) "Italic" else "Regular",
            fullName = clean,
            postScriptName = clean.replace(" ", ""),
            weight = weight,
            italic = italic,
        )
    }
}
