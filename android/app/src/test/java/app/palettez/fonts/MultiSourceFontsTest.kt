package app.palettez.fonts

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MultiSourceFontsTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun parseFontshareCatalog_extractsStylesUrlsAndMetadata() {
        val sampleJson = """
        {
          "fonts": [
            {
              "name": "Cabinet Grotesk",
              "slug": "cabinet-grotesk",
              "category": "Sans, Display",
              "is_new": false,
              "inserted_at": "2022-05-10T12:00:00Z",
              "views": 500000,
              "publisher": { "name": "Indian Type Foundry" },
              "designers": [{ "name": "Frodo" }],
              "styles": [
                {
                  "is_variable": false,
                  "is_italic": false,
                  "file": "//cdn.fontshare.com/wf/ABC/DEF/GHI",
                  "weight": { "weight": 400 }
                },
                {
                  "is_variable": false,
                  "is_italic": false,
                  "file": "//cdn.fontshare.com/wf/ABC/DEF/BOLD",
                  "weight": { "weight": 700 }
                },
                {
                  "is_variable": true,
                  "is_italic": false,
                  "file": "//cdn.fontshare.com/wf/VAR",
                  "weight": { "weight": 400 }
                }
              ]
            }
          ]
        }
        """.trimIndent()

        val list = FontshareCatalog(context).parse(sampleJson, windowDays = 60)
        assertEquals(1, list.size)

        val font = list.first()
        assertEquals("Cabinet Grotesk", font.family)
        assertEquals(FontSource.Fontshare, font.source)
        assertEquals(FontCategory.SansSerif, font.category)
        assertEquals("Indian Type Foundry", font.foundry)
        assertEquals("Frodo", font.designer)
        assertEquals(2, font.styles.size)
        assertEquals(
            "https://cdn.fontshare.com/wf/ABC/DEF/GHI.ttf",
            font.resolveStyleUrl(FontStyle(400, false))
        )
        assertEquals(
            "https://cdn.fontshare.com/wf/ABC/DEF/BOLD.ttf",
            font.resolveStyleUrl(FontStyle(700, false))
        )
        assertTrue(font.embedLink.contains("https://api.fontshare.com/v2/css?f[]=cabinet-grotesk@400,700"))
        assertEquals("https://www.fontshare.com/fonts/cabinet-grotesk", font.specimenUrl)
    }

    @Test
    fun parseFontsourceCatalog_filtersGoogleAndExtractsNonGoogleOssFonts() {
        val sampleJson = """
        [
          {
            "id": "roboto",
            "family": "Roboto",
            "category": "sans-serif",
            "weights": [400],
            "styles": ["normal"],
            "defSubset": "latin",
            "lastModified": "2025-01-01",
            "license": "Apache-2.0",
            "type": "google"
          },
          {
            "id": "yakuhanjp",
            "family": "YakuHanJP",
            "category": "sans-serif",
            "weights": [400],
            "styles": ["normal"],
            "defSubset": "latin",
            "lastModified": "2025-01-01",
            "license": "OFL-1.1",
            "type": "other"
          },
          {
            "id": "geist-sans",
            "family": "Geist Sans",
            "category": "sans-serif",
            "weights": [400, 700],
            "styles": ["normal", "italic"],
            "defSubset": "latin",
            "lastModified": "2025-02-15",
            "license": "OFL-1.1",
            "type": "other"
          }
        ]
        """.trimIndent()

        val list = FontsourceCatalog(context).parse(sampleJson, windowDays = 60)
        assertEquals(1, list.size)

        val font = list.first()
        assertEquals("Geist Sans", font.family)
        assertEquals(FontSource.Fontsource, font.source)
        assertEquals(FontCategory.SansSerif, font.category)
        assertEquals("SIL Open Font License 1.1", font.license)
        assertEquals(4, font.styles.size)
        assertEquals(
            "https://cdn.jsdelivr.net/fontsource/fonts/geist-sans@latest/latin-700-italic.ttf",
            font.resolveStyleUrl(FontStyle(700, true))
        )
        assertEquals("https://fontsource.org/fonts/geist-sans", font.specimenUrl)
    }

    @Test
    fun indieFontsCatalog_hasUniqueFamiliesAndValidStyleUrls() {
        val indie = IndieFontsCatalog.getIndieFonts()
        assertTrue("Expected at least 18 curated indie fonts", indie.size >= 18)

        val uniqueKeys = indie.map { "${it.source.name}:${it.family}" }.toSet()
        assertEquals(indie.size, uniqueKeys.size)

        for (font in indie) {
            assertEquals(FontSource.Indie, font.source)
            assertFalse(font.styles.isEmpty())
            assertNotNull(font.foundry)
            assertNotNull(font.specimenUrlOverride)
            for (style in font.styles) {
                val url = font.resolveStyleUrl(style)
                assertNotNull("Missing URL for ${font.family} ${style.label}", url)
                assertTrue("URL must be HTTPS for ${font.family}", url!!.startsWith("https://"))
            }
        }
    }

    @Test
    fun dualEmbedSnippet_supportsCrossSourcePairings() {
        val fontshare = FontInfo(
            family = "Satoshi",
            category = FontCategory.SansSerif,
            styles = listOf(FontStyle(400, false), FontStyle(700, false)),
            popularity = 10,
            dateAdded = "2024-01-01",
            isNew = false,
            source = FontSource.Fontshare,
            slug = "satoshi",
        )
        val google = FontInfo(
            family = "Playfair Display",
            category = FontCategory.Serif,
            styles = listOf(FontStyle(400, false)),
            popularity = 20,
            dateAdded = "2024-01-01",
            isNew = false,
            source = FontSource.Google,
        )

        val snippet = FontPairingEngine.getDualEmbedSnippet(fontshare, google)
        assertTrue(snippet.contains("https://api.fontshare.com/v2/css?f[]=satoshi@400,700"))
        assertTrue(snippet.contains("https://fonts.googleapis.com/css2?family=Playfair+Display"))
        assertTrue(snippet.contains("--font-headline: \"Satoshi\""))
        assertTrue(snippet.contains("--font-body: \"Playfair Display\""))
    }

    @Test
    fun parseFontshareCatalog_variableFallbackNormalizesHttpsUrl() {
        val sampleJson = """
        {
          "fonts": [
            {
              "name": "VarOnly",
              "slug": "var-only",
              "category": "Sans",
              "styles": [
                {
                  "is_variable": true,
                  "is_italic": false,
                  "file": "https://cdn.fontshare.com/wf/VARONLY/File"
                }
              ]
            }
          ]
        }
        """.trimIndent()

        val list = FontshareCatalog(context).parse(sampleJson, windowDays = 60)
        assertEquals(1, list.size)
        val url = list.first().resolveStyleUrl()
        assertEquals("https://cdn.fontshare.com/wf/VARONLY/File.ttf", url)
    }

    @Test
    fun fontsViewModel_respectsEnabledFontSourcesFilter() {
        val app = context.applicationContext as android.app.Application
        val vm = FontsViewModel(app)
        vm.sourceFilter = FontSource.Google
        vm.applySettings(
            refreshOnOpen = false,
            windowDays = 60,
            allowedSources = setOf(FontSource.Indie),
        )
        assertEquals(FontSource.All, vm.sourceFilter)
        assertEquals(setOf(FontSource.Indie), vm.enabledSources)
        val visible = vm.visible()
        assertTrue(visible.isNotEmpty())
        assertTrue(visible.all { it.source == FontSource.Indie })
    }
}
