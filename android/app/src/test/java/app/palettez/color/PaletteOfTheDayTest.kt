package app.palettez.color

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PaletteOfTheDayTest {

    @Test
    fun anchorDateSelectsTerracottaWithFullSpecsAndGuide() {
        val anchorEntry = PaletteOfTheDayCatalog.forDate(LocalDate.of(2026, 12, 1))
        assertEquals("Terracotta", anchorEntry.name)
        assertEquals("Earthy", anchorEntry.mood)
        assertEquals(anchorEntry.palette.colors.size, anchorEntry.colorInfos.size)
        assertEquals(100, anchorEntry.colorInfos.sumOf { it.sharePercent })
        assertTrue(anchorEntry.efficiencyTips.size >= 3)
        assertTrue(anchorEntry.bestFor.size >= 3)
    }

    @Test
    fun dailyRotationCyclesThroughAllPalettesDeterministically() {
        val day0 = PaletteOfTheDayCatalog.forDate(LocalDate.of(2026, 12, 1))
        val day1 = PaletteOfTheDayCatalog.forDate(LocalDate.of(2026, 12, 2))
        val wrapped = PaletteOfTheDayCatalog.forDate(
            LocalDate.of(2026, 12, 1).plusDays(PaletteOfTheDayCatalog.count.toLong())
        )

        assertEquals("Terracotta", day0.name)
        assertFalse(day0.name == day1.name)
        assertEquals(day0.name, wrapped.name)
    }

    @Test
    fun allDailyPalettesHaveCompleteColorSpecsAndValidRatios() {
        assertTrue(PaletteOfTheDayCatalog.count >= 16)
        val names = PaletteOfTheDayCatalog.ENTRIES.map { it.name }.toSet()
        assertEquals(PaletteOfTheDayCatalog.count, names.size)

        for (entry in PaletteOfTheDayCatalog.ENTRIES) {
            assertEquals(
                "${entry.name} colorInfos count must match palette colors",
                entry.palette.colors.size,
                entry.colorInfos.size
            )
            assertEquals(
                "${entry.name} sharePercent must sum to 100",
                100,
                entry.colorInfos.sumOf { it.sharePercent }
            )
            assertTrue("${entry.name} needs >= 3 efficiency tips", entry.efficiencyTips.size >= 3)
            for (info in entry.colorInfos) {
                assertTrue("${entry.name} missing hex #", info.hex.startsWith("#") && info.hex.length == 7)
                assertTrue("${entry.name} missing color name", info.name.isNotBlank())
                assertTrue("${entry.name} missing guidance", info.guidance.isNotBlank())
            }
        }
    }
}
