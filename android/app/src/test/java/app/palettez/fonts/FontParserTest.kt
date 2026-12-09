package app.palettez.fonts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FontParserTest {

    @Test
    fun testParseAntonTtf() {
        val antonFile = File("src/main/res/font/anton_regular.ttf")
        if (!antonFile.exists()) return // skip if path differs in test runner

        val parsed = FontParser.parse(antonFile)
        assertEquals("Anton", parsed.family)
        assertEquals(700, parsed.weight)
        assertFalse(parsed.italic)
        assertNotNull(parsed.fullName)
    }

    @Test
    fun testParseFigtreeBoldTtf() {
        val figtreeFile = File("src/main/res/font/figtree_bold.ttf")
        if (!figtreeFile.exists()) return

        val parsed = FontParser.parse(figtreeFile)
        assertEquals("Figtree", parsed.family)
        assertEquals(700, parsed.weight)
        assertFalse(parsed.italic)
    }

    @Test
    fun testFallbackFromFileName() {
        val parsed = FontParser.parse(byteArrayOf(1, 2, 3), fallbackName = "CabinetGrotesk-Extrabold")
        assertEquals("CabinetGrotesk", parsed.family)
        assertEquals(800, parsed.weight)
        assertFalse(parsed.italic)
    }

    @Test
    fun testFallbackItalic() {
        val parsed = FontParser.parse(byteArrayOf(0), fallbackName = "ClashDisplay-BoldItalic")
        assertEquals("ClashDisplay", parsed.family)
        assertEquals(700, parsed.weight)
        assertTrue(parsed.italic)
    }

    @Test
    fun testIsValidSfntRejectsCorruptOrNonFontBytes() {
        assertFalse(FontParser.isValidSfnt(byteArrayOf()))
        assertFalse(FontParser.isValidSfnt("PNG\r\n\u001a\n123456".toByteArray()))
        assertTrue(FontParser.isValidSfnt(byteArrayOf(0x4F, 0x54, 0x54, 0x4F, 0, 1, 0, 0, 0, 0, 0, 0))) // OTTO
        val antonFile = File("src/main/res/font/anton_regular.ttf")
        if (antonFile.exists()) {
            assertTrue(FontParser.isValidSfnt(antonFile.readBytes()))
        }
    }
}
