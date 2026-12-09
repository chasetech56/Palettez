package app.palettez.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsNewTest {

    @Test
    fun WN1_latestReleaseIsRegistered() {
        val latest = WhatsNewRegistry.getLatestRelease()
        assertNotNull("Latest release note must exist", latest)
        assertEquals(12, latest.versionCode)
        assertEquals("2.0.5-beta", latest.versionName)
        assertTrue("Headline must not be empty", latest.headline.isNotEmpty())
        assertTrue("Release must contain highlights", latest.items.isNotEmpty())
    }

    @Test
    fun WN3_changelogIncludesNewFeaturesAndImprovements() {
        val latest = WhatsNewRegistry.getLatestRelease()
        val hasNew = latest.items.any { it.tag == ChangeTag.New }
        val hasImproved = latest.items.any { it.tag == ChangeTag.Improved }

        assertTrue("Release should highlight brand new features", hasNew)
        assertTrue("Release should highlight improvements", hasImproved)

        val titles = latest.items.map { it.title }
        assertTrue(titles.any { it.contains("Font Sources") })
        assertTrue(titles.any { it.contains("Onboarding") })
    }

    @Test
    fun WN5_releaseNotesCanBeRetrievedByVersionCode() {
        val v1 = WhatsNewRegistry.getReleaseForVersion(1)
        assertEquals("1.0.0", v1.versionName)

        val v2 = WhatsNewRegistry.getReleaseForVersion(2)
        assertEquals("1.1.0", v2.versionName)

        val v3 = WhatsNewRegistry.getReleaseForVersion(3)
        assertEquals("1.2.0", v3.versionName)

        val v4 = WhatsNewRegistry.getReleaseForVersion(4)
        assertEquals("1.2.1", v4.versionName)

        val v5 = WhatsNewRegistry.getReleaseForVersion(5)
        assertEquals("1.2.2", v5.versionName)

        val v6 = WhatsNewRegistry.getReleaseForVersion(6)
        assertEquals("1.2.3", v6.versionName)

        val v7 = WhatsNewRegistry.getReleaseForVersion(7)
        assertEquals("2.0.0-beta", v7.versionName)

        val v8 = WhatsNewRegistry.getReleaseForVersion(8)
        assertEquals("2.0.1-beta", v8.versionName)

        val v9 = WhatsNewRegistry.getReleaseForVersion(9)
        assertEquals("2.0.2-beta", v9.versionName)

        val v10 = WhatsNewRegistry.getReleaseForVersion(10)
        assertEquals("2.0.3-beta", v10.versionName)

        val v11 = WhatsNewRegistry.getReleaseForVersion(11)
        assertEquals("2.0.4-beta", v11.versionName)

        val v12 = WhatsNewRegistry.getReleaseForVersion(12)
        assertEquals("2.0.5-beta", v12.versionName)
    }
}
