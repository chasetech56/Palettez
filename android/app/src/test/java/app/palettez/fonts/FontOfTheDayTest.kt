package app.palettez.fonts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FontOfTheDayTest {

    @Test
    fun anchorDateSelectsInterAsFirstFontOfTheDay() {
        val anchorEntry = FontOfTheDayCatalog.forDate(LocalDate.of(2026, 12, 1))
        assertEquals("Inter", anchorEntry.family)
        assertEquals("Rasmus Andersson", anchorEntry.designer)
        assertTrue(anchorEntry.history.contains("Interface"))
        assertTrue(anchorEntry.useCases.size >= 3)
        assertTrue(anchorEntry.pairings.size >= 3)
    }

    @Test
    fun dailyRotationCyclesThroughCatalogDeterministically() {
        val day0 = FontOfTheDayCatalog.forDate(LocalDate.of(2026, 12, 1))
        val day1 = FontOfTheDayCatalog.forDate(LocalDate.of(2026, 12, 2))
        val wrapped = FontOfTheDayCatalog.forDate(
            LocalDate.of(2026, 12, 1).plusDays(FontOfTheDayCatalog.count.toLong())
        )

        assertEquals("Inter", day0.family)
        assertFalse(day0.family == day1.family)
        assertEquals(day0.family, wrapped.family)
    }

    @Test
    fun allEntriesHaveCompleteHistoryUseCasesAndPairings() {
        assertTrue(FontOfTheDayCatalog.count >= 20)
        val families = FontOfTheDayCatalog.ENTRIES.map { it.family }.toSet()
        assertEquals(FontOfTheDayCatalog.count, families.size)

        for (entry in FontOfTheDayCatalog.ENTRIES) {
            assertTrue("${entry.family} missing designer", entry.designer.isNotBlank())
            assertTrue("${entry.family} missing history", entry.history.length >= 60)
            assertTrue("${entry.family} needs >= 3 use cases", entry.useCases.size >= 3)
            assertTrue("${entry.family} needs >= 3 pairings", entry.pairings.size >= 3)
            assertTrue("${entry.family} needs DNA highlights", entry.dnaHighlights.isNotEmpty())
        }
    }
}
