package app.palettez.grid

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewQuilt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.palettez.layout.LayoutEngine
import app.palettez.ui.components.ChoiceChip
import app.palettez.ui.components.IconCircleButton
import app.palettez.ui.components.ModeSwitch
import app.palettez.ui.components.PrimaryButton
import app.palettez.ui.theme.PalettezTheme
import app.palettez.util.LocalMessenger
import app.palettez.util.copyText
import app.palettez.util.writeBytes
import app.palettez.util.writePng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private enum class AnalysisVisualMode(val label: String) {
    COMPARE("Split"),
    BLUEPRINT("Anatomy"),
    OVERLAY("Overlay"),
    COLUMNS("Grid"),
}

@Composable
fun GridAnalysisDialog(
    bitmap: Bitmap,
    onDismiss: () -> Unit,
    onApplyToColumns: (GridSpec) -> Unit,
    onOpenInLayouts: (LayoutEngine.LayoutTemplate) -> Unit,
) {
    val context = LocalContext.current
    val message = LocalMessenger.current
    val scope = rememberCoroutineScope()
    val colors = PalettezTheme.colors
    val typography = PalettezTheme.typography

    var detailLevel by remember(bitmap) { mutableStateOf(AnalysisDetailLevel.BALANCED) }
    var wireframeTheme by remember { mutableStateOf(WireframeTheme.POSTER_PALETTE) }
    var analysisResult by remember(bitmap) { mutableStateOf<GridAnalysisResult?>(null) }
    var editableBlocks by remember(bitmap) { mutableStateOf<List<PosterBlock>>(emptyList()) }
    var selectedBlockId by remember(bitmap) { mutableStateOf<Int?>(null) }

    LaunchedEffect(bitmap, detailLevel) {
        val computed = withContext(Dispatchers.Default) {
            GridAnalysisEngine.analyzePoster(bitmap, detailLevel = detailLevel)
        }
        analysisResult = computed
        editableBlocks = computed.detectedBlocks
        selectedBlockId = computed.detectedBlocks
            .firstOrNull { it.role == PosterRole.VISUAL_HOOK }?.id
            ?: computed.detectedBlocks.firstOrNull()?.id
    }

    var visualModeIndex by remember { mutableIntStateOf(0) }
    var showReadingOrder by remember { mutableStateOf(false) }
    var showGuides by remember { mutableStateOf(true) }

    val visualMode = AnalysisVisualMode.entries[visualModeIndex]

    val saveSlidePngLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        val res = analysisResult
        if (uri != null && res != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.Default) {
                    PosterBreakdownRenderer.render(
                        context = context,
                        sourceBitmap = bitmap,
                        result = res,
                        blocks = editableBlocks,
                        theme = wireframeTheme,
                        showGuides = showGuides,
                        isDark = false
                    )
                }
                val ok = context.writePng(uri, bmp)
                message(if (ok) "Saved breakdown slide PNG" else "Failed to save PNG")
            }
        }
    }

    val saveBlueprintSvgLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("image/svg+xml")
    ) { uri ->
        val res = analysisResult
        if (uri != null && res != null) {
            scope.launch {
                val svg = withContext(Dispatchers.Default) {
                    res.copy(detectedBlocks = editableBlocks).toBlueprintSvg(
                        theme = wireframeTheme,
                        includeGuides = showGuides
                    )
                }
                val ok = context.writeBytes(uri, svg.toByteArray())
                message(if (ok) "Saved anatomy wireframe SVG" else "Failed to save SVG")
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.ground)
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "POSTER ANATOMY",
                            style = typography.display.copy(fontSize = 31.sp, lineHeight = 35.sp),
                            color = colors.ink
                        )
                        Text(
                            text = analysisResult?.compositionPattern ?: "Reverse engineering poster hierarchy...",
                            style = typography.caption.copy(fontSize = 13.sp),
                            color = colors.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconCircleButton(
                        icon = Icons.Filled.Close,
                        contentDescription = "Close poster analysis",
                        onClick = onDismiss
                    )
                }

                // 2. View Mode Switcher
                ModeSwitch(
                    options = AnalysisVisualMode.entries.map { it.label },
                    selectedIndex = visualModeIndex,
                    onSelect = { visualModeIndex = it }
                )

                // Granularity row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnalysisDetailLevel.entries.forEach { level ->
                        ChoiceChip(
                            label = level.label,
                            selected = detailLevel == level,
                            onClick = { detailLevel = level }
                        )
                    }
                    if (visualMode != AnalysisVisualMode.COLUMNS) {
                        ChoiceChip(
                            label = if (showGuides) "Guides: On" else "Guides: Off",
                            selected = showGuides,
                            onClick = { showGuides = !showGuides }
                        )
                        ChoiceChip(
                            label = if (showReadingOrder) "Order: On" else "Order: Off",
                            selected = showReadingOrder,
                            onClick = { showReadingOrder = !showReadingOrder }
                        )
                    }
                }

                // Palettez-original Diagram Theme row
                if (visualMode != AnalysisVisualMode.COLUMNS) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WireframeTheme.entries.forEach { themeOption ->
                            ChoiceChip(
                                label = themeOption.label,
                                selected = wireframeTheme == themeOption,
                                onClick = { wireframeTheme = themeOption }
                            )
                        }
                    }
                }

                // 3. Visual Stage
                val imgRatio = (bitmap.width.toFloat() / max(1, bitmap.height).toFloat()).coerceIn(0.50f, 1.85f)
                val res = analysisResult

                if (res == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.line, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = colors.lime, modifier = Modifier.size(36.dp))
                            Text(
                                text = "Segmenting headline, visual hook & copy blocks...",
                                style = typography.caption,
                                color = colors.inkMuted
                            )
                        }
                    }
                } else {
                    when (visualMode) {
                        AnalysisVisualMode.COMPARE -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.line, RoundedCornerShape(22.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    // Left pane: Source Poster
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(imgRatio)
                                                .shadow(3.dp, RoundedCornerShape(14.dp))
                                                .clip(RoundedCornerShape(14.dp))
                                                .border(1.5.dp, Color(0xFF151515), RoundedCornerShape(14.dp))
                                                .background(Color(0xFFFBF8F3))
                                        ) {
                                            Image(
                                                bitmap = bitmap.asImageBitmap(),
                                                contentDescription = "Source poster",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            val sel = editableBlocks.firstOrNull { it.id == selectedBlockId }
                                            if (sel != null) {
                                                Canvas(modifier = Modifier.fillMaxSize()) {
                                                    val l = sel.left * size.width
                                                    val t = sel.top * size.height
                                                    val w = sel.width * size.width
                                                    val h = sel.height * size.height
                                                    drawRoundRect(
                                                        color = Color(0xFFA7D86E).copy(alpha = 0.20f),
                                                        topLeft = Offset(l, t),
                                                        size = Size(w, h),
                                                        cornerRadius = CornerRadius(12f, 12f)
                                                    )
                                                    drawRoundRect(
                                                        color = Color(0xFFA7D86E),
                                                        topLeft = Offset(l, t),
                                                        size = Size(w, h),
                                                        cornerRadius = CornerRadius(12f, 12f),
                                                        style = Stroke(width = 2.5.dp.toPx())
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "SOURCE POSTER",
                                            style = typography.caption.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.inkMuted
                                            )
                                        )
                                    }

                                    // Right pane: Original Palettez Anatomy Blueprint
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        PosterWireframeCanvas(
                                            result = res,
                                            blocks = editableBlocks,
                                            aspectRatio = imgRatio,
                                            selectedBlockId = selectedBlockId,
                                            theme = wireframeTheme,
                                            showReadingOrder = showReadingOrder,
                                            showGuides = showGuides,
                                            compact = true,
                                            onSelectBlock = { selectedBlockId = it },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .shadow(3.dp, RoundedCornerShape(14.dp))
                                        )
                                        Text(
                                            text = "PALETTEZ SCHEMATIC",
                                            style = typography.caption.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.inkMuted
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        AnalysisVisualMode.BLUEPRINT -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.line, RoundedCornerShape(22.dp))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                PosterWireframeCanvas(
                                    result = res,
                                    blocks = editableBlocks,
                                    aspectRatio = imgRatio,
                                    selectedBlockId = selectedBlockId,
                                    theme = wireframeTheme,
                                    showReadingOrder = showReadingOrder,
                                    showGuides = showGuides,
                                    compact = false,
                                    onSelectBlock = { selectedBlockId = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(4.dp, RoundedCornerShape(18.dp))
                                )
                            }
                        }

                        AnalysisVisualMode.OVERLAY -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(imgRatio)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.surface)
                                    .border(1.5.dp, colors.line, RoundedCornerShape(20.dp))
                            ) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Source poster overlay",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.28f))
                                )
                                OverlayBlocksLayer(
                                    result = res,
                                    blocks = editableBlocks,
                                    selectedBlockId = selectedBlockId,
                                    theme = wireframeTheme,
                                    showGuides = showGuides,
                                    onSelectBlock = { selectedBlockId = it },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        AnalysisVisualMode.COLUMNS -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(imgRatio)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.line, RoundedCornerShape(20.dp))
                            ) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Source poster grid columns",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                ColumnsGridOverlay(
                                    result = res,
                                    accentColor = colors.lime,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF151515).copy(alpha = 0.90f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${res.estimatedColumns} COLS · ${res.estimatedGutterPx}PX GUTTER · ${res.confidence}% MATCH",
                                        style = typography.caption.copy(
                                            color = colors.lime,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // 4. Reading Hierarchy & Interactive Block Inspector Card
                    val selectedBlock = editableBlocks.firstOrNull { it.id == selectedBlockId }
                        ?: editableBlocks.firstOrNull()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.line, RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "READING HIERARCHY",
                                    style = typography.label.copy(fontWeight = FontWeight.Bold),
                                    color = colors.ink
                                )
                                Text(
                                    text = "${editableBlocks.size} ZONES",
                                    style = typography.value.copy(fontSize = 11.sp, color = colors.inkMuted)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val sorted = editableBlocks.sortedBy { it.readingOrder }
                                sorted.forEachIndexed { idx, block ->
                                    val isSel = block.id == selectedBlock?.id
                                    val (fillHex, txtHex) = res.resolveBlockColors(block, idx, wireframeTheme)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(if (isSel) colors.ink else parseHexColor(fillHex))
                                            .border(
                                                width = 1.dp,
                                                color = if (isSel) colors.ink else Color(0xFF151515).copy(alpha = 0.35f),
                                                shape = RoundedCornerShape(50)
                                            )
                                            .clickable { selectedBlockId = block.id }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "${block.readingOrder}. ${block.displayLabel}",
                                            style = typography.caption.copy(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) colors.onInk else parseHexColor(txtHex)
                                            )
                                        )
                                    }
                                    if (idx < sorted.lastIndex) {
                                        Text(
                                            text = "->",
                                            style = typography.value.copy(fontSize = 11.sp, color = colors.inkMuted)
                                        )
                                    }
                                }
                            }

                            if (selectedBlock != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.ground)
                                        .padding(12.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "0${selectedBlock.readingOrder} · ${selectedBlock.displayLabel.uppercase()}",
                                                style = typography.section.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                                                color = colors.ink
                                            )
                                            Text(
                                                text = "${selectedBlock.coveragePercent}% OF CANVAS",
                                                style = typography.value.copy(fontSize = 11.sp, color = colors.inkMuted)
                                            )
                                        }
                                        Text(
                                            text = selectedBlock.role.guidance,
                                            style = typography.caption.copy(fontSize = 12.sp, color = colors.inkMuted)
                                        )
                                        Text(
                                            text = "RELABEL SELECTED ZONE",
                                            style = typography.caption.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.inkMuted
                                            )
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            PosterRole.entries.forEach { candidateRole ->
                                                val active = selectedBlock.role == candidateRole
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50))
                                                        .background(if (active) colors.lime else colors.surface)
                                                        .border(
                                                            1.dp,
                                                            if (active) Color(0xFF151515) else colors.line,
                                                            RoundedCornerShape(50)
                                                        )
                                                        .clickable {
                                                            editableBlocks = editableBlocks.map { blk ->
                                                                if (blk.id == selectedBlock.id) {
                                                                    blk.copy(
                                                                        role = candidateRole,
                                                                        displayLabel = candidateRole.displayLabel
                                                                    )
                                                                } else blk
                                                            }
                                                        }
                                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                                ) {
                                                    Text(
                                                        text = candidateRole.displayLabel,
                                                        style = typography.caption.copy(
                                                            fontSize = 11.sp,
                                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (active) Color(0xFF151515) else colors.ink
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Composition, Palette DNA & Grid Metrics Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.line, RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "COMPOSITION & GRID SPECS",
                                    style = typography.label.copy(fontWeight = FontWeight.Bold),
                                    color = colors.ink
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (res.usedOnDeviceOcr) colors.lime.copy(alpha = 0.25f) else colors.ground)
                                        .border(
                                            1.dp,
                                            if (res.usedOnDeviceOcr) Color(0xFF151515).copy(alpha = 0.25f) else colors.line,
                                            RoundedCornerShape(50)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (res.usedOnDeviceOcr) "OFFLINE OCR + ARCHETYPE" else "VISION + ARCHETYPE",
                                        style = typography.value.copy(fontSize = 9.sp, color = colors.ink, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                            if (res.designNote.isNotEmpty()) {
                                Text(
                                    text = res.designNote,
                                    style = typography.body.copy(fontSize = 13.sp, color = colors.inkMuted)
                                )
                            }

                            if (res.dominantColorsHex.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "FLYER COLOR DNA (TAP TO COPY)",
                                        style = typography.caption.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.inkMuted
                                        )
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        res.dominantColorsHex.forEach { hex ->
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(colors.ground)
                                                    .border(1.dp, colors.line, RoundedCornerShape(50))
                                                    .clickable {
                                                        context.copyText(hex.uppercase())
                                                        message("Copied ${hex.uppercase()}")
                                                    }
                                                    .padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(parseHexColor(hex))
                                                        .border(1.dp, Color(0xFF151515).copy(alpha = 0.25f), CircleShape)
                                                )
                                                Text(
                                                    text = hex.uppercase(),
                                                    style = typography.value.copy(fontSize = 11.sp, color = colors.ink)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InfoTile(
                                    label = "COLUMNS",
                                    value = "${res.estimatedColumns}",
                                    subtext = "${res.estimatedGutterPx}px gutter",
                                    modifier = Modifier.weight(1f)
                                )
                                InfoTile(
                                    label = "FAMILY",
                                    value = res.detectedFamily.name,
                                    subtext = "${res.confidence}% match",
                                    modifier = Modifier.weight(1f)
                                )
                                InfoTile(
                                    label = "ASPECT",
                                    value = res.detectedAspectDescription.substringBefore(" "),
                                    subtext = "${res.imageWidth}×${res.imageHeight}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = "Margins · L ${res.estimatedMarginLeft}px · R ${res.estimatedMarginRight}px · T ${res.estimatedMarginTop}px · B ${res.estimatedMarginBottom}px",
                                style = typography.value.copy(fontSize = 11.sp, color = colors.inkMuted)
                            )
                        }
                    }

                    // 6. Export & Actions
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(27.dp))
                                    .background(colors.lime)
                                    .clickable {
                                        saveSlidePngLauncher.launch("poster-anatomy-${res.imageWidth}x${res.imageHeight}.png")
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "SAVE SLIDE PNG",
                                    style = typography.display.copy(color = Color(0xFF151515), fontSize = 19.sp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(27.dp))
                                    .background(colors.ink)
                                    .clickable {
                                        saveBlueprintSvgLauncher.launch("poster-wireframe.svg")
                                    }
                                    .padding(horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "SVG",
                                    style = typography.display.copy(color = colors.onInk, fontSize = 19.sp)
                                )
                            }
                        }

                        PrimaryButton(
                            label = "APPLY TO COLUMNS GRID",
                            onClick = { onApplyToColumns(res.toGridSpec()) }
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(27.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.line, RoundedCornerShape(27.dp))
                                .clickable {
                                    onOpenInLayouts(res.toCustomLayoutTemplate())
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ViewQuilt,
                                    contentDescription = null,
                                    tint = colors.ink,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "EDIT WIREFRAME IN PANEL LAYOUTS",
                                    style = typography.label.copy(color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

/**
 * Palettez-original Poster Schematic Blueprint:
 * Uses warm Cream/Dot-Grid studio canvas, role-distinct geometry (capsules for Logo/CTA,
 * rounded media cards with crosshair guides for Visual Hook, editorial line cards for Copy),
 * and dynamic contrast-verified typography.
 */
@Composable
private fun PosterWireframeCanvas(
    result: GridAnalysisResult,
    blocks: List<PosterBlock>,
    aspectRatio: Float,
    selectedBlockId: Int?,
    theme: WireframeTheme,
    showReadingOrder: Boolean,
    showGuides: Boolean,
    compact: Boolean,
    onSelectBlock: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = PalettezTheme.typography
    val density = LocalDensity.current
    val outerShape = RoundedCornerShape(if (compact) 14.dp else 18.dp)
    val paperBg = Color(0xFFFBF8F3)

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(outerShape)
            .background(paperBg)
            .border(width = if (compact) 1.5.dp else 2.dp, color = Color(0xFF151515), shape = outerShape)
    ) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()

        // Studio dot-grid texture & optional dashed alignment guides
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = if (compact) 14.dp.toPx() else 18.dp.toPx()
            var y = step * 0.5f
            while (y < size.height) {
                var x = step * 0.5f
                while (x < size.width) {
                    drawCircle(
                        color = Color(0xFFD7CFC2),
                        radius = if (compact) 1.1.dp.toPx() else 1.4.dp.toPx(),
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }

            if (showGuides && blocks.isNotEmpty()) {
                val minL = blocks.minOf { it.left } * size.width
                val maxR = blocks.maxOf { it.right } * size.width
                val minT = blocks.minOf { it.top } * size.height
                val maxB = blocks.maxOf { it.bottom } * size.height
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                val guideColor = Color(0xFF151515).copy(alpha = 0.16f)
                drawLine(guideColor, Offset(minL, 0f), Offset(minL, size.height), strokeWidth = 1f, pathEffect = dash)
                drawLine(guideColor, Offset(maxR, 0f), Offset(maxR, size.height), strokeWidth = 1f, pathEffect = dash)
                drawLine(guideColor, Offset(0f, minT), Offset(size.width, minT), strokeWidth = 1f, pathEffect = dash)
                drawLine(guideColor, Offset(0f, maxB), Offset(size.width, maxB), strokeWidth = 1f, pathEffect = dash)
            }
        }

        blocks.forEachIndexed { idx, block ->
            val bx = (block.left * wPx).roundToInt()
            val by = (block.top * hPx).roundToInt()
            val bw = max(24, (block.width * wPx).roundToInt())
            val bh = max(18, (block.bottom * hPx).roundToInt() - by)
            val isSelected = block.id == selectedBlockId
            val (fillHex, txtHex) = result.resolveBlockColors(block, idx, theme)
            val fillColor = parseHexColor(fillHex)
            val textColor = parseHexColor(txtHex)

            // Original role-differentiated geometry
            val blockShape = when (block.role) {
                PosterRole.LOGO, PosterRole.CTA -> RoundedCornerShape(50)
                PosterRole.VISUAL_HOOK -> RoundedCornerShape(if (compact) 12.dp else 16.dp)
                PosterRole.HEADLINE -> RoundedCornerShape(if (compact) 10.dp else 14.dp)
                else -> RoundedCornerShape(if (compact) 8.dp else 12.dp)
            }

            val isNarrowTallRail = block.width < 0.25f && block.height > 0.24f
            val minSideDp = with(density) { min(bw, bh).toDp().value }
            val labelSize = when {
                compact -> (minSideDp * 0.22f).coerceIn(8.0f, 13.0f).sp
                else -> (minSideDp * 0.25f).coerceIn(10.5f, 18.5f).sp
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(bx, by) }
                    .size(
                        width = with(density) { bw.toDp() },
                        height = with(density) { bh.toDp() }
                    )
                    .clip(blockShape)
                    .background(fillColor)
                    .border(
                        width = if (isSelected) 2.5.dp else if (compact) 1.25.dp else 1.75.dp,
                        color = if (isSelected) Color(0xFF151515) else Color(0xFF151515).copy(alpha = 0.85f),
                        shape = blockShape
                    )
                    .clickable { onSelectBlock(block.id) },
                contentAlignment = Alignment.Center
            ) {
                // Role-distinct schematic texture lines (no solid flat clone look)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    when (block.role) {
                        PosterRole.VISUAL_HOOK -> {
                            val pad = min(size.width, size.height) * 0.12f
                            drawLine(
                                color = textColor.copy(alpha = 0.13f),
                                start = Offset(pad, pad),
                                end = Offset(size.width - pad, size.height - pad),
                                strokeWidth = 1.2.dp.toPx()
                            )
                            drawLine(
                                color = textColor.copy(alpha = 0.13f),
                                start = Offset(size.width - pad, pad),
                                end = Offset(pad, size.height - pad),
                                strokeWidth = 1.2.dp.toPx()
                            )
                        }
                        PosterRole.DESCRIPTION -> {
                            val lineW = size.width * 0.56f
                            val lx = (size.width - lineW) * 0.5f
                            val ly = size.height - max(8.dp.toPx(), size.height * 0.18f)
                            drawLine(
                                color = textColor.copy(alpha = 0.16f),
                                start = Offset(lx, ly),
                                end = Offset(lx + lineW, ly),
                                strokeWidth = if (compact) 1.5.dp.toPx() else 2.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = textColor.copy(alpha = 0.16f),
                                start = Offset(lx, ly + (if (compact) 4.dp else 6.dp).toPx()),
                                end = Offset(lx + lineW * 0.68f, ly + (if (compact) 4.dp else 6.dp).toPx()),
                                strokeWidth = if (compact) 1.5.dp.toPx() else 2.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        PosterRole.HEADLINE -> {
                            val barW = size.width * 0.40f
                            drawLine(
                                color = textColor.copy(alpha = 0.25f),
                                start = Offset((size.width - barW) * 0.5f, 5.dp.toPx()),
                                end = Offset((size.width + barW) * 0.5f, 5.dp.toPx()),
                                strokeWidth = if (compact) 2.dp.toPx() else 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        else -> Unit
                    }
                }

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(if (block.role == PosterRole.LOGO || block.role == PosterRole.CTA) 4.dp else 3.dp)
                            .size(if (compact) 6.dp else 8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFA7D86E))
                            .border(1.dp, Color(0xFF151515), CircleShape)
                    )
                }

                if (showReadingOrder) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF151515))
                            .padding(horizontal = if (compact) 4.dp else 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${block.readingOrder}",
                            style = typography.value.copy(
                                color = Color.White,
                                fontSize = if (compact) 7.sp else 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                if (!compact && block.height > 0.14f && block.width > 0.22f) {
                    Text(
                        text = "${block.coveragePercent}%",
                        style = typography.value.copy(
                            color = textColor.copy(alpha = 0.55f),
                            fontSize = 10.sp
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                val shownLabel = when {
                    compact && isNarrowTallRail && block.displayLabel == "Description" -> "Des-\ncrip-\ntion"
                    isNarrowTallRail && block.displayLabel == "Description" -> "Descrip-\ntion"
                    block.displayLabel == "Visual Hook" && block.width < block.height * 1.1f -> "Visual\nHook"
                    block.role == PosterRole.CTA -> "${block.displayLabel} ->"
                    else -> block.displayLabel
                }

                Text(
                    text = shownLabel,
                    style = typography.body.copy(
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = labelSize,
                        lineHeight = labelSize * 1.12f
                    ),
                    textAlign = TextAlign.Center,
                    softWrap = shownLabel.contains("\n"),
                    maxLines = if (shownLabel.contains("\n")) 3 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = if (compact) 4.dp else 8.dp)
                )
            }
        }
    }
}

/**
 * Interactive bounding-box overlay with crisp rounded frames and L-shaped crop brackets.
 */
@Composable
private fun OverlayBlocksLayer(
    result: GridAnalysisResult,
    blocks: List<PosterBlock>,
    selectedBlockId: Int?,
    theme: WireframeTheme,
    showGuides: Boolean,
    onSelectBlock: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = PalettezTheme.typography
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()

        if (showGuides && blocks.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val minL = blocks.minOf { it.left } * size.width
                val maxR = blocks.maxOf { it.right } * size.width
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                drawLine(Color.White.copy(alpha = 0.40f), Offset(minL, 0f), Offset(minL, size.height), strokeWidth = 1.dp.toPx(), pathEffect = dash)
                drawLine(Color.White.copy(alpha = 0.40f), Offset(maxR, 0f), Offset(maxR, size.height), strokeWidth = 1.dp.toPx(), pathEffect = dash)
            }
        }

        blocks.forEachIndexed { idx, block ->
            val bx = (block.left * wPx).roundToInt()
            val by = (block.top * hPx).roundToInt()
            val bw = max(24, (block.width * wPx).roundToInt())
            val bh = max(24, (block.bottom * hPx).roundToInt() - by)
            val isSelected = block.id == selectedBlockId
            val (fillHex, _) = result.resolveBlockColors(block, idx, theme)
            val accent = parseHexColor(fillHex)
            val strokeColor = if (isSelected) Color(0xFFA7D86E) else accent
            val cornerShape = if (block.role == PosterRole.LOGO || block.role == PosterRole.CTA) {
                RoundedCornerShape(50)
            } else {
                RoundedCornerShape(10.dp)
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(bx, by) }
                    .size(
                        width = with(density) { bw.toDp() },
                        height = with(density) { bh.toDp() }
                    )
                    .clip(cornerShape)
                    .background(accent.copy(alpha = if (isSelected) 0.28f else 0.14f))
                    .clickable { onSelectBlock(block.id) }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        color = strokeColor.copy(alpha = if (isSelected) 0.95f else 0.55f),
                        style = Stroke(width = if (isSelected) 2.dp.toPx() else 1.dp.toPx())
                    )
                    val arm = min(14.dp.toPx(), min(size.width, size.height) * 0.28f)
                    val sw = if (isSelected) 3.5.dp.toPx() else 2.2.dp.toPx()
                    drawLine(strokeColor, Offset(0f, 0f), Offset(arm, 0f), strokeWidth = sw)
                    drawLine(strokeColor, Offset(0f, 0f), Offset(0f, arm), strokeWidth = sw)
                    drawLine(strokeColor, Offset(size.width, 0f), Offset(size.width - arm, 0f), strokeWidth = sw)
                    drawLine(strokeColor, Offset(size.width, 0f), Offset(size.width, arm), strokeWidth = sw)
                    drawLine(strokeColor, Offset(0f, size.height), Offset(arm, size.height), strokeWidth = sw)
                    drawLine(strokeColor, Offset(0f, size.height), Offset(0f, size.height - arm), strokeWidth = sw)
                    drawLine(strokeColor, Offset(size.width, size.height), Offset(size.width - arm, size.height), strokeWidth = sw)
                    drawLine(strokeColor, Offset(size.width, size.height), Offset(size.width, size.height - arm), strokeWidth = sw)
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF151515).copy(alpha = 0.88f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${block.readingOrder} · ${block.displayLabel}",
                        style = typography.caption.copy(
                            color = strokeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Exact normalized Canvas renderer for Column, Margin, and Row guidelines.
 */
@Composable
private fun ColumnsGridOverlay(
    result: GridAnalysisResult,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawRect(color = Color.Black.copy(alpha = 0.25f))

        val marginL = (result.estimatedMarginLeft.toFloat() / max(1, result.imageWidth)) * size.width
        val marginR = (result.estimatedMarginRight.toFloat() / max(1, result.imageWidth)) * size.width
        val marginT = (result.estimatedMarginTop.toFloat() / max(1, result.imageHeight)) * size.height
        val marginB = (result.estimatedMarginBottom.toFloat() / max(1, result.imageHeight)) * size.height

        val innerW = (size.width - marginL - marginR).coerceAtLeast(10f)
        val innerH = (size.height - marginT - marginB).coerceAtLeast(10f)
        val gutterPx = (result.estimatedGutterPx.toFloat() / max(1, result.imageWidth)) * size.width
        val cols = max(1, result.estimatedColumns)
        val colW = ((innerW - gutterPx * (cols - 1)) / cols).coerceAtLeast(4f)

        for (c in 0 until cols) {
            val cx = marginL + c * (colW + gutterPx)
            drawRect(
                color = accentColor.copy(alpha = 0.22f),
                topLeft = Offset(cx, marginT),
                size = Size(colW, innerH)
            )
            drawRect(
                color = accentColor.copy(alpha = 0.78f),
                topLeft = Offset(cx, marginT),
                size = Size(colW, innerH),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        result.rowDividers.forEach { normY ->
            val y = normY * size.height
            drawLine(
                color = Color.White.copy(alpha = 0.7f),
                start = Offset(marginL, y),
                end = Offset(size.width - marginR, y),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

@Composable
private fun InfoTile(
    label: String,
    value: String,
    subtext: String,
    modifier: Modifier = Modifier,
) {
    val colors = PalettezTheme.colors
    val typography = PalettezTheme.typography

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.ground)
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = typography.caption.copy(color = colors.inkMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            )
            Text(
                text = value,
                style = typography.section.copy(color = colors.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtext,
                style = typography.caption.copy(color = colors.inkMuted, fontSize = 10.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
