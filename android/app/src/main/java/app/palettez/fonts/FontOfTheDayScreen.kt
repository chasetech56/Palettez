package app.palettez.fonts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.palettez.ui.components.IconCircleButton
import app.palettez.ui.theme.CardRadius
import app.palettez.ui.theme.PalettezTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun resolveCatalogFont(
    family: String,
    preferredSource: FontSource,
    category: FontCategory,
    allFonts: List<FontInfo>,
): FontInfo {
    return allFonts.firstOrNull {
        it.family.equals(family, ignoreCase = true) && it.source == preferredSource
    } ?: allFonts.firstOrNull {
        it.family.equals(family, ignoreCase = true)
    } ?: FontInfo(
        family = family,
        category = category,
        styles = listOf(FontStyle(400, false), FontStyle(500, false), FontStyle(600, false), FontStyle(700, false)),
        popularity = 1,
        dateAdded = "",
        isNew = false,
        source = preferredSource,
    )
}

@Composable
fun FontOfTheDayBanner(
    entry: FontOfTheDayEntry,
    allFonts: List<FontInfo>,
    loader: FontLoader,
    onOpenSpotlight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PalettezTheme.colors
    val typography = PalettezTheme.typography

    val fontInfo = remember(entry, allFonts) {
        resolveCatalogFont(entry.family, entry.source, entry.category, allFonts)
    }
    var typeface by remember(fontInfo) { mutableStateOf(loader.peek(fontInfo, fontInfo.previewStyle)) }
    LaunchedEffect(fontInfo) {
        if (typeface == null) typeface = loader.load(fontInfo, fontInfo.previewStyle)
    }
    val fallbackFamily = remember(entry.category) {
        when (entry.category) {
            FontCategory.Serif -> FontFamily.Serif
            FontCategory.Monospace -> FontFamily.Monospace
            FontCategory.Handwriting -> FontFamily.Cursive
            else -> FontFamily.SansSerif
        }
    }
    val fontFamily = remember(typeface) {
        typeface?.let { FontFamily(it) } ?: fallbackFamily
    }

    val dateLabel = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("MMM dd", Locale.US)).uppercase()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardRadius))
            .background(Color(0xFF1A201D))
            .clickable { onOpenSpotlight() }
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Top Pills: FONT OF THE DAY + Date + Source
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.lime)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "FONT OF THE DAY",
                            style = typography.caption.copy(
                                color = Color(0xFF151515),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                    Text(
                        text = dateLabel,
                        style = typography.value.copy(
                            color = Color(0xFF9EA8A0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2B342F)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "Explore ${entry.family}",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Hero Family Title + Large "Aa" glyph
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.family,
                        fontFamily = fontFamily,
                        fontSize = 34.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${entry.designer} · ${entry.yearReleased} · ${entry.source.label}",
                        style = typography.caption.copy(
                            color = Color(0xFFA7D86E),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "Aa",
                    fontFamily = fontFamily,
                    fontSize = 44.sp,
                    lineHeight = 44.sp,
                    color = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier.padding(start = 12.dp)
                )
            }

            // Editorial Tagline
            Text(
                text = entry.tagline,
                style = typography.body.copy(
                    color = Color(0xFFD6DDD7),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Quick Summary Pills: History, Use Cases, Pairings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "History & Origin",
                    "${entry.useCases.size} Use Cases",
                    "${entry.pairings.size} Pairings",
                ).forEach { chip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF28302B))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = chip,
                            style = typography.caption.copy(
                                color = Color(0xFFE5EAE6),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FontOfTheDayScreen(
    initialEntry: FontOfTheDayEntry,
    allFonts: List<FontInfo>,
    loader: FontLoader,
    onInspectFont: (FontInfo) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = PalettezTheme.typography
    var currentIndex by remember(initialEntry) {
        mutableIntStateOf(FontOfTheDayCatalog.indexOf(initialEntry))
    }
    val entry = remember(currentIndex) { FontOfTheDayCatalog.byIndex(currentIndex) }
    val todayIndex = remember { FontOfTheDayCatalog.indexOf(FontOfTheDayCatalog.forDate()) }

    val (cardBg, cardText) = remember(entry.family) { fontCardColors(entry.family) }

    val fontInfo = remember(entry, allFonts) {
        resolveCatalogFont(entry.family, entry.source, entry.category, allFonts)
    }
    var typeface by remember(fontInfo) { mutableStateOf(loader.peek(fontInfo, fontInfo.previewStyle)) }
    LaunchedEffect(fontInfo) {
        if (typeface == null) typeface = loader.load(fontInfo, fontInfo.previewStyle)
    }
    val fallbackFamily = remember(entry.category) {
        when (entry.category) {
            FontCategory.Serif -> FontFamily.Serif
            FontCategory.Monospace -> FontFamily.Monospace
            FontCategory.Handwriting -> FontFamily.Cursive
            else -> FontFamily.SansSerif
        }
    }
    val fontFamily = remember(typeface) {
        typeface?.let { FontFamily(it) } ?: fallbackFamily
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF151A17))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Banner in card color block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardBg)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Navigation & Day Switcher Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconCircleButton(
                            icon = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to fonts",
                            onClick = onBack
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(cardText.copy(alpha = 0.14f))
                                    .clickable { currentIndex -= 1 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                    contentDescription = "Previous spotlight font",
                                    tint = cardText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(cardText.copy(alpha = 0.14f))
                                    .clickable { currentIndex = todayIndex }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (currentIndex == todayIndex) "TODAY" else "SPOTLIGHT ${currentIndex + 1}/${FontOfTheDayCatalog.count}",
                                    style = typography.value.copy(
                                        color = cardText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(cardText.copy(alpha = 0.14f))
                                    .clickable { currentIndex += 1 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = "Next spotlight font",
                                    tint = cardText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Tag + Specimen Headline
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "FONT OF THE DAY · ${entry.source.label.uppercase()} · ${entry.category.label.uppercase()}",
                            style = typography.value.copy(
                                color = cardText.copy(alpha = 0.78f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = entry.family,
                                fontFamily = fontFamily,
                                fontSize = 46.sp,
                                lineHeight = 50.sp,
                                fontWeight = FontWeight.Bold,
                                color = cardText,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Aa",
                                fontFamily = fontFamily,
                                fontSize = 54.sp,
                                lineHeight = 54.sp,
                                color = cardText.copy(alpha = 0.25f)
                            )
                        }
                        Text(
                            text = "${entry.designer} · Released ${entry.yearReleased}",
                            style = typography.body.copy(
                                color = cardText.copy(alpha = 0.9f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        )
                    }

                    // Live Specimen Preview Box inside hero
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardText.copy(alpha = 0.1f))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = entry.sampleHeadline,
                                fontFamily = fontFamily,
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = cardText
                            )
                            Text(
                                text = entry.sampleBody,
                                fontFamily = fontFamily,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = cardText.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // DNA Trait Badges
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        entry.dnaHighlights.forEach { trait ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cardText.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = trait,
                                    style = typography.caption.copy(
                                        color = cardText,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Editorial Content Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
                    .padding(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // 1. History & Origin Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "HISTORY & ORIGIN",
                        style = typography.display.copy(fontSize = 22.sp, color = Color.White)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(CardRadius))
                            .background(Color(0xFF212824))
                            .padding(18.dp)
                    ) {
                        Text(
                            text = entry.history,
                            style = typography.body.copy(
                                color = Color(0xFFDCE2DD),
                                fontSize = 15.sp,
                                lineHeight = 23.sp
                            )
                        )
                    }
                }

                // 2. Use Case Scenarios
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "USE CASE SCENARIOS",
                        style = typography.display.copy(fontSize = 22.sp, color = Color.White)
                    )
                    entry.useCases.forEachIndexed { idx, useCase ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(CardRadius))
                                .background(Color(0xFF212824))
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFA7D86E))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "0${idx + 1}",
                                            style = typography.value.copy(
                                                color = Color(0xFF151515),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                    Text(
                                        text = useCase.title,
                                        style = typography.section.copy(
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = useCase.description,
                                    style = typography.body.copy(
                                        color = Color(0xFFC5CCC6),
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF2C3630))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "Weights: ${useCase.recommendedWeights}",
                                        style = typography.value.copy(
                                            color = Color(0xFFA7D86E),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Curated Font Pairings (Live dual specimens)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "RECOMMENDED PAIRINGS",
                        style = typography.display.copy(fontSize = 22.sp, color = Color.White)
                    )
                    entry.pairings.forEach { pairing ->
                        val companionInfo = remember(pairing.companionFamily, allFonts) {
                            allFonts.firstOrNull { it.family.equals(pairing.companionFamily, ignoreCase = true) }
                                ?: FontInfo(
                                    family = pairing.companionFamily,
                                    category = if (pairing.companionFamily.contains("Mono")) FontCategory.Monospace
                                    else if (pairing.companionFamily.contains("Display") || pairing.companionFamily.contains("Serif") || pairing.companionFamily == "Fraunces" || pairing.companionFamily == "Lora" || pairing.companionFamily == "Merriweather" || pairing.companionFamily == "Zodiak" || pairing.companionFamily == "Boska" || pairing.companionFamily == "Gambetta" || pairing.companionFamily == "Bluu Next" || pairing.companionFamily == "Ortica" || pairing.companionFamily == "EB Garamond") FontCategory.Serif
                                    else FontCategory.SansSerif,
                                    styles = listOf(FontStyle(400, false), FontStyle(700, false)),
                                    popularity = 50,
                                    dateAdded = "",
                                    isNew = false,
                                )
                        }
                        var compTypeface by remember(companionInfo) {
                            mutableStateOf(loader.peek(companionInfo, companionInfo.previewStyle))
                        }
                        LaunchedEffect(companionInfo) {
                            if (compTypeface == null) compTypeface = loader.load(companionInfo, companionInfo.previewStyle)
                        }
                        val compFallback = remember(companionInfo.category) {
                            when (companionInfo.category) {
                                FontCategory.Serif -> FontFamily.Serif
                                FontCategory.Monospace -> FontFamily.Monospace
                                FontCategory.Handwriting -> FontFamily.Cursive
                                else -> FontFamily.SansSerif
                            }
                        }
                        val compFamily = remember(compTypeface) {
                            compTypeface?.let { FontFamily(it) } ?: compFallback
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(CardRadius))
                                .background(Color(0xFF212824))
                                .border(1.dp, Color(0xFF313B35), RoundedCornerShape(CardRadius))
                                .clickable { onInspectFont(companionInfo) }
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${entry.family} + ${pairing.companionFamily}",
                                            style = typography.section.copy(
                                                color = Color.White,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = pairing.role,
                                            style = typography.caption.copy(
                                                color = cardBg,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp
                                            )
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2D3631)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.NorthEast,
                                            contentDescription = "Inspect ${pairing.companionFamily}",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // Mini Dual Preview Specimen
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF171C19))
                                        .padding(14.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "${pairing.companionFamily} Headline",
                                            fontFamily = compFamily,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Paired cleanly with ${entry.family} body copy for balanced contrast and hierarchy.",
                                            fontFamily = fontFamily,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = Color(0xFFB8C0B9)
                                        )
                                    }
                                }

                                Text(
                                    text = pairing.reason,
                                    style = typography.body.copy(
                                        color = Color(0xFFC5CCC6),
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // 4. Primary CTA: Open Full Font Detail & Download
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .background(Color(0xFFA7D86E))
                        .clickable { onInspectFont(fontInfo) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = null,
                            tint = Color(0xFF151515),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "INSPECT ${entry.family.uppercase()} & DOWNLOAD",
                            style = typography.label.copy(
                                color = Color(0xFF151515),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
