package app.palettez.palette

import android.graphics.Color as AndroidColor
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.palettez.color.ColorEngine
import app.palettez.color.PaletteOfTheDayCatalog
import app.palettez.color.PaletteOfTheDayEntry
import app.palettez.color.PresetPalette
import app.palettez.ui.components.IconCircleButton
import app.palettez.ui.theme.CardRadius
import app.palettez.ui.theme.PalettezTheme
import app.palettez.util.LocalMessenger
import app.palettez.util.copyText
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun parseColor(hex: String): Color = app.palettez.util.safeParseComposeColor(hex)

@Composable
fun PaletteOfTheDayBanner(
    entry: PaletteOfTheDayEntry,
    onOpenSpotlight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PalettezTheme.colors
    val typography = PalettezTheme.typography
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
            // Top Pills: PALETTE OF THE DAY + Date + Mood + Arrow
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
                            text = "PALETTE OF THE DAY",
                            style = typography.caption.copy(
                                color = Color(0xFF151515),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                    Text(
                        text = "$dateLabel · ${entry.mood}",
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
                        contentDescription = "Explore ${entry.name}",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Proportional Color Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                entry.colorInfos.forEach { info ->
                    val swatchColor = parseColor(info.hex)
                    val labelColor = parseColor(ColorEngine.inkOn(info.hex))
                    Box(
                        modifier = Modifier
                            .weight(info.sharePercent.coerceAtLeast(8).toFloat())
                            .fillMaxSize()
                            .background(swatchColor)
                            .padding(6.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        if (info.sharePercent >= 12) {
                            Text(
                                text = info.hex,
                                style = typography.value.copy(
                                    color = labelColor.copy(alpha = 0.85f),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Palette Name + Tagline
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = entry.name.uppercase(),
                    style = typography.display.copy(
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                        color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
            }

            // Summary Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "${entry.colorInfos.size} Color Specs",
                    "60-30-10 Guide",
                    "WCAG ${entry.palette.contrastGrade} (${String.format(Locale.US, "%.1f", entry.palette.contrastRatio)}:1)",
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
fun PaletteOfTheDayScreen(
    initialEntry: PaletteOfTheDayEntry,
    onOpenColorSystem: (PresetPalette) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val message = LocalMessenger.current
    val typography = PalettezTheme.typography

    var currentIndex by remember(initialEntry) {
        mutableIntStateOf(PaletteOfTheDayCatalog.indexOf(initialEntry))
    }
    val entry = remember(currentIndex) { PaletteOfTheDayCatalog.byIndex(currentIndex) }
    val todayIndex = remember { PaletteOfTheDayCatalog.indexOf(PaletteOfTheDayCatalog.forDate()) }

    val roles = remember(entry) { entry.palette.roles }
    val groundHex = roles.background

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
            // 1. Hero Swatch Block Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1F2622))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Navigation + Day Switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconCircleButton(
                            icon = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to palettes",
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
                                    .background(Color(0xFF2D3631))
                                    .clickable { currentIndex -= 1 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                    contentDescription = "Previous daily palette",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFF2D3631))
                                    .clickable { currentIndex = todayIndex }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (currentIndex == todayIndex) "TODAY" else "PALETTE ${currentIndex + 1}/${PaletteOfTheDayCatalog.count}",
                                    style = typography.value.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF2D3631))
                                    .clickable { currentIndex += 1 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = "Next daily palette",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Header Title + Mood
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "COLOR PALETTE OF THE DAY · ${entry.mood.uppercase()}",
                            style = typography.value.copy(
                                color = Color(0xFFA7D86E),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        )
                        Text(
                            text = entry.name.uppercase(),
                            style = typography.display.copy(
                                fontSize = 42.sp,
                                lineHeight = 46.sp,
                                color = Color.White
                            )
                        )
                        Text(
                            text = entry.tagline,
                            style = typography.body.copy(
                                color = Color(0xFFD6DDD7),
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        )
                    }

                    // Tappable Vertical Color Blocks Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        entry.colorInfos.forEach { info ->
                            val swatchColor = parseColor(info.hex)
                            val inkColor = parseColor(ColorEngine.inkOn(info.hex))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(swatchColor)
                                    .clickable {
                                        context.copyText(info.hex)
                                        message("Copied ${info.hex} (${info.name})")
                                    }
                                    .padding(8.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Column {
                                    Text(
                                        text = "${info.sharePercent}%",
                                        style = typography.caption.copy(
                                            color = inkColor.copy(alpha = 0.72f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = info.hex.removePrefix("#"),
                                        style = typography.value.copy(
                                            color = inkColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Best For Tags
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        entry.bestFor.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2B342F))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = tag,
                                    style = typography.caption.copy(
                                        color = Color(0xFFE6ECE7),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 2. Editorial Dossier Sections
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
                    .padding(bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                // Palette Theory & Story
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "COLOR STORY & BALANCE",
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
                            text = entry.story,
                            style = typography.body.copy(
                                color = Color(0xFFDCE2DD),
                                fontSize = 15.sp,
                                lineHeight = 23.sp
                            )
                        )
                    }
                }

                // 60-30-10 Allocation Visualizer Bar
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SURFACE RATIO GUIDE",
                            style = typography.display.copy(fontSize = 22.sp, color = Color.White)
                        )
                        Text(
                            text = "60 · 30 · 10 Rule",
                            style = typography.value.copy(color = Color(0xFFA7D86E), fontSize = 12.sp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(CardRadius))
                            .background(Color(0xFF212824))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                entry.colorInfos.forEach { info ->
                                    Box(
                                        modifier = Modifier
                                            .weight(info.sharePercent.coerceAtLeast(3).toFloat())
                                            .fillMaxSize()
                                            .background(parseColor(info.hex))
                                    )
                                }
                            }
                            Text(
                                text = "Proportional area budget showing how much canvas, structural surface, and focal accent each hue should occupy.",
                                style = typography.caption.copy(
                                    color = Color(0xFFB5BDB6),
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            )
                        }
                    }
                }

                // Individual Color Specs ("Needed Info for the Colors")
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "COLOR SPECS & ROLES",
                        style = typography.display.copy(fontSize = 22.sp, color = Color.White)
                    )
                    entry.colorInfos.forEach { info ->
                        val swatchColor = parseColor(info.hex)
                        val inkColor = parseColor(ColorEngine.inkOn(info.hex))
                        val (r, g, b) = remember(info.hex) { ColorEngine.hexToRgb(info.hex) }
                        val hsl = remember(info.hex) { hslOf(r, g, b) }
                        val cmyk = remember(info.hex) { cmykOf(r, g, b) }
                        val ok = remember(info.hex) { ColorEngine.toOklab(info.hex) }
                        val contrastVsGround = remember(info.hex, groundHex) {
                            ColorEngine.contrast(info.hex, groundHex)
                        }
                        val grade = remember(contrastVsGround) { ColorEngine.grade(contrastVsGround) }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(CardRadius))
                                .background(Color(0xFF212824))
                                .border(1.dp, Color(0xFF303933), RoundedCornerShape(CardRadius))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Header: Color Swatch + Name + Role + Share %
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(swatchColor)
                                            .clickable {
                                                context.copyText(info.hex)
                                                message("Copied ${info.hex}")
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = "Copy ${info.hex}",
                                            tint = inkColor.copy(alpha = 0.75f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = info.name,
                                                style = typography.section.copy(
                                                    color = Color.White,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF2F3833))
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "${info.sharePercent}%",
                                                    style = typography.value.copy(
                                                        color = Color(0xFFA7D86E),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "${info.hex} · ${info.roleLabel}",
                                            style = typography.value.copy(
                                                color = Color(0xFFC5CCC6),
                                                fontSize = 12.sp
                                            )
                                        )
                                    }
                                }

                                // Colorimetric Readouts (RGB / HSL / CMYK / OKLab)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF171C19))
                                        .padding(12.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "RGB  $r · $g · $b",
                                                style = typography.value.copy(color = Color(0xFFD6DDD7), fontSize = 11.sp)
                                            )
                                            Text(
                                                text = "HSL  ${hsl[0]}° · ${hsl[1]}% · ${hsl[2]}%",
                                                style = typography.value.copy(color = Color(0xFFD6DDD7), fontSize = 11.sp)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "CMYK ${cmyk[0]} · ${cmyk[1]} · ${cmyk[2]} · ${cmyk[3]}",
                                                style = typography.value.copy(color = Color(0xFFA8B2AA), fontSize = 11.sp)
                                            )
                                            Text(
                                                text = "OKLab ${String.format(Locale.US, "%.2f", ok.l)} · ${String.format(Locale.US, "%.2f", ok.a)} · ${String.format(Locale.US, "%.2f", ok.b)}",
                                                style = typography.value.copy(color = Color(0xFFA8B2AA), fontSize = 11.sp)
                                            )
                                        }
                                    }
                                }

                                // Usage Guidance + Contrast Check
                                Text(
                                    text = info.guidance,
                                    style = typography.body.copy(
                                        color = Color(0xFFC8CFC9),
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                )

                                if (!info.hex.equals(groundHex, ignoreCase = true)) {
                                    Text(
                                        text = "vs Ground ($groundHex): ${String.format(Locale.US, "%.1f", contrastVsGround)}:1 WCAG $grade",
                                        style = typography.caption.copy(
                                            color = if (grade == "Fail") Color(0xFFE2603F) else Color(0xFFA7D86E),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Live UI Mockup Card Applied with Palette Roles
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "LIVE UI APPLICATION",
                        style = typography.display.copy(fontSize = 22.sp, color = Color.White)
                    )
                    val bg = parseColor(roles.background)
                    val text = parseColor(roles.text)
                    val primary = parseColor(roles.primary)
                    val primaryLabel = parseColor(ColorEngine.inkOn(roles.primary))
                    val secondary = parseColor(roles.secondary)
                    val secondaryLabel = parseColor(ColorEngine.inkOn(roles.secondary))
                    val accent = parseColor(roles.accent)
                    val accentLabel = parseColor(ColorEngine.inkOn(roles.accent))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(CardRadius))
                            .background(bg)
                            .border(1.dp, Color(0xFF333C36), RoundedCornerShape(CardRadius))
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accent)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "NEW COLLECTION",
                                        style = typography.caption.copy(
                                            color = accentLabel,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Text(
                                    text = "${entry.name.uppercase()} SPEC",
                                    style = typography.value.copy(
                                        color = text.copy(alpha = 0.65f),
                                        fontSize = 11.sp
                                    )
                                )
                            }

                            Text(
                                text = "Balanced color hierarchy in action",
                                style = typography.display.copy(
                                    color = text,
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp
                                )
                            )
                            Text(
                                text = "This preview binds your palette roles directly: ground canvas, readable ink, secondary tag, and contrast-checked action pill.",
                                style = typography.body.copy(
                                    color = text.copy(alpha = 0.8f),
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(primary)
                                        .padding(horizontal = 18.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "Primary Action",
                                        style = typography.label.copy(
                                            color = primaryLabel,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(secondary)
                                        .padding(horizontal = 18.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "Secondary",
                                        style = typography.label.copy(
                                            color = secondaryLabel,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // How to Use Efficiently (Best Practices)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "HOW TO USE EFFICIENTLY",
                        style = typography.display.copy(fontSize = 22.sp, color = Color.White)
                    )
                    entry.efficiencyTips.forEachIndexed { idx, tip ->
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFA7D86E))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "0${idx + 1} · ${tip.tag}",
                                            style = typography.value.copy(
                                                color = Color(0xFF151515),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }
                                    Text(
                                        text = tip.title,
                                        style = typography.section.copy(
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Text(
                                    text = tip.detail,
                                    style = typography.body.copy(
                                        color = Color(0xFFC5CCC6),
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Primary CTA -> Open Full Color System Screen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .background(Color(0xFFA7D86E))
                        .clickable { onOpenColorSystem(entry.palette) },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF151515),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "OPEN COLOR SYSTEM, SCALES & EXPORT",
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
