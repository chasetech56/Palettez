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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewQuilt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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

    // Compute on-device analysis on background dispatcher
    var analysisResult by remember(bitmap) { mutableStateOf<GridAnalysisResult?>(null) }
    var editableBlocks by remember(bitmap) { mutableStateOf<List<PosterBlock>>(emptyList()) }
    var selectedBlockId by remember(bitmap) { mutableStateOf<Int?>(null) }

    LaunchedEffect(bitmap) {
        val computed = withContext(Dispatchers.Default) {
            GridAnalysisEngine.analyze(bitmap)
        }
        analysisResult = computed
        editableBlocks = computed.detectedBlocks
        selectedBlockId = computed.detectedBlocks
            .firstOrNull { it.role == PosterRole.VISUAL_HOOK }?.id
            ?: computed.detectedBlocks.firstOrNull()?.id
    }

    var visualModeIndex by remember { mutableIntStateOf(0) }
    var useRoleColors by remember { mutableStateOf(false) } // false = Blush Wireframe (#F9C4C8)
    var showReadingOrder by remember { mutableStateOf(false) }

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
                        useRoleColors = useRoleColors,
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
                    res.copy(detectedBlocks = editableBlocks).toBlueprintSvg(useRoleColors = useRoleColors)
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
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

                // Style & annotation chips
                if (visualMode != AnalysisVisualMode.COLUMNS) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChoiceChip(
                            label = "Blush Wireframe",
                            selected = !useRoleColors,
                            onClick = { useRoleColors = false }
                        )
                        ChoiceChip(
                            label = "Role Coded",
                            selected = useRoleColors,
                            onClick = { useRoleColors = true }
                        )
                        ChoiceChip(
                            label = if (showReadingOrder) "Order: On" else "Order: Off",
                            selected = showReadingOrder,
                            onClick = { showReadingOrder = !showReadingOrder }
                        )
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
                            // Side-by-Side Source Poster vs Wireframe Blueprint (matching reference slides)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.line, RoundedCornerShape(20.dp))
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        // Left pane: Source Image
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(imgRatio)
                                                    .border(1.5.dp, Color(0xFF151515))
                                                    .background(Color.White)
                                            ) {
                                                Image(
                                                    bitmap = bitmap.asImageBitmap(),
                                                    contentDescription = "Source poster",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                // Subtle focus box on source poster matching selected wireframe block
                                                val sel = editableBlocks.firstOrNull { it.id == selectedBlockId }
                                                if (sel != null) {
                                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                                        val l = sel.left * size.width
                                                        val t = sel.top * size.height
                                                        val w = sel.width * size.width
                                                        val h = sel.height * size.height
                                                        drawRect(
                                                            color = Color(0xFFA7D86E).copy(alpha = 0.22f),
                                                            topLeft = Offset(l, t),
                                                            size = Size(w, h)
                                                        )
                                                        drawRect(
                                                            color = Color(0xFFA7D86E),
                                                            topLeft = Offset(l, t),
                                                            size = Size(w, h),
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

                                        // Right pane: Clean Wireframe Blueprint
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            PosterWireframeCanvas(
                                                blocks = editableBlocks,
                                                aspectRatio = imgRatio,
                                                selectedBlockId = selectedBlockId,
                                                useRoleColors = useRoleColors,
                                                showReadingOrder = showReadingOrder,
                                                compact = true,
                                                onSelectBlock = { selectedBlockId = it },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Text(
                                                text = "LAYOUT ANATOMY · TAP BLOCK",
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
                        }

                        AnalysisVisualMode.BLUEPRINT -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.line, RoundedCornerShape(20.dp))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                PosterWireframeCanvas(
                                    blocks = editableBlocks,
                                    aspectRatio = imgRatio,
                                    selectedBlockId = selectedBlockId,
                                    useRoleColors = useRoleColors,
                                    showReadingOrder = showReadingOrder,
                                    compact = false,
                                    onSelectBlock = { selectedBlockId = it },
                                    modifier = Modifier.fillMaxWidth()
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
                                        .background(Color.Black.copy(alpha = 0.24f))
                                )
                                OverlayBlocksLayer(
                                    blocks = editableBlocks,
                                    selectedBlockId = selectedBlockId,
                                    useRoleColors = useRoleColors,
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

                            // Flow strip of clickable role pills
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                editableBlocks.sortedBy { it.readingOrder }.forEachIndexed { idx, block ->
                                    val isSel = block.id == selectedBlock?.id
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSel) colors.ink
                                                else parseHexColor(block.role.tintHex)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSel) colors.ink else Color(0xFF151515).copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { selectedBlockId = block.id }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "${block.readingOrder}. ${block.displayLabel}",
                                            style = typography.caption.copy(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) colors.onInk else Color(0xFF151515)
                                            )
                                        )
                                    }
                                    if (idx < editableBlocks.lastIndex) {
                                        Text(
                                            text = "->",
                                            style = typography.value.copy(fontSize = 11.sp, color = colors.inkMuted)
                                        )
                                    }
                                }
                            }

                            // Selected Block Details & Quick Role Adjuster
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
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (active) colors.lime else colors.surface)
                                                        .border(
                                                            1.dp,
                                                            if (active) Color(0xFF151515) else colors.line,
                                                            RoundedCornerShape(12.dp)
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
                                                        .padding(horizontal = 10.dp, vertical = 5.dp)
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

                    // 5. Grid & Structure Metrics Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.line, RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "COMPOSITION & GRID SPECS",
                                style = typography.label.copy(fontWeight = FontWeight.Bold),
                                color = colors.ink
                            )
                            if (res.designNote.isNotEmpty()) {
                                Text(
                                    text = res.designNote,
                                    style = typography.body.copy(fontSize = 13.sp, color = colors.inkMuted)
                                )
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
                        // Save Breakdown Slide PNG + Anatomy SVG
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

                        // Apply detected columns/margins to Columns Grid
                        PrimaryButton(
                            label = "APPLY TO COLUMNS GRID",
                            onClick = { onApplyToColumns(res.toGridSpec()) }
                        )

                        // Open detected wireframe directly in Panel Layouts editor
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
 * Architectural Poster Wireframe Blueprint rendering clean pastel blocks
 * with crisp dark ink outlines and centered readable role labels.
 */
@Composable
private fun PosterWireframeCanvas(
    blocks: List<PosterBlock>,
    aspectRatio: Float,
    selectedBlockId: Int?,
    useRoleColors: Boolean,
    showReadingOrder: Boolean,
    compact: Boolean,
    onSelectBlock: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = PalettezTheme.typography

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(aspectRatio)
            .background(Color.White)
            .border(width = if (compact) 1.5.dp else 2.dp, color = Color(0xFF151515))
    ) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()

        blocks.forEach { block ->
            val bx = (block.left * wPx).roundToInt()
            val by = (block.top * hPx).roundToInt()
            val bw = max(18, (block.width * wPx).roundToInt())
            val bh = max(16, (block.bottom * hPx).roundToInt() - by)
            val isSelected = block.id == selectedBlockId
            val fillColor = parseHexColor(if (useRoleColors) block.role.tintHex else "#F9C4C8")
            val isNarrowTallRail = block.width < 0.25f && block.height > 0.25f

            val minSideDp = with(androidx.compose.ui.platform.LocalDensity.current) {
                min(bw, bh).toDp().value
            }
            val labelSize = when {
                compact -> (minSideDp * 0.24f).coerceIn(8.5f, 13.5f).sp
                else -> (minSideDp * 0.26f).coerceIn(11f, 20f).sp
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(bx, by) }
                    .size(
                        width = with(androidx.compose.ui.platform.LocalDensity.current) { bw.toDp() },
                        height = with(androidx.compose.ui.platform.LocalDensity.current) { bh.toDp() }
                    )
                    .background(fillColor)
                    .border(
                        width = if (isSelected) 2.5.dp else if (compact) 1.25.dp else 1.75.dp,
                        color = if (isSelected) Color(0xFF151515) else Color(0xFF3A3532)
                    )
                    .clickable { onSelectBlock(block.id) }
                    .padding(horizontal = if (compact) 3.dp else 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                // Active accent corner indicator when selected
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(2.dp)
                            .size(if (compact) 6.dp else 8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFA7D86E))
                            .border(1.dp, Color(0xFF151515), CircleShape)
                    )
                }

                // Reading order pill badge
                if (showReadingOrder) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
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

                val shownLabel = when {
                    compact && isNarrowTallRail && block.displayLabel == "Description" -> "Des-\ncrip-\ntion"
                    isNarrowTallRail && block.displayLabel == "Description" -> "Descrip-\ntion"
                    else -> block.displayLabel
                }

                Text(
                    text = shownLabel,
                    style = typography.body.copy(
                        color = Color(0xFF151515),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = labelSize,
                        lineHeight = labelSize * 1.12f
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = if (isNarrowTallRail) 3 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Interactive bounding-box overlay directly on top of the source poster.
 */
@Composable
private fun OverlayBlocksLayer(
    blocks: List<PosterBlock>,
    selectedBlockId: Int?,
    useRoleColors: Boolean,
    onSelectBlock: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = PalettezTheme.typography

    BoxWithConstraints(modifier = modifier) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()

        blocks.forEach { block ->
            val bx = (block.left * wPx).roundToInt()
            val by = (block.top * hPx).roundToInt()
            val bw = max(24, (block.width * wPx).roundToInt())
            val bh = max(24, (block.bottom * hPx).roundToInt() - by)
            val isSelected = block.id == selectedBlockId
            val accent = parseHexColor(if (useRoleColors) block.role.tintHex else "#F9C4C8")

            Box(
                modifier = Modifier
                    .offset { IntOffset(bx, by) }
                    .size(
                        width = with(androidx.compose.ui.platform.LocalDensity.current) { bw.toDp() },
                        height = with(androidx.compose.ui.platform.LocalDensity.current) { bh.toDp() }
                    )
                    .background(accent.copy(alpha = if (isSelected) 0.30f else 0.16f))
                    .border(
                        width = if (isSelected) 2.5.dp else 1.5.dp,
                        color = if (isSelected) Color(0xFFA7D86E) else accent
                    )
                    .clickable { onSelectBlock(block.id) }
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF151515).copy(alpha = 0.88f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${block.readingOrder} · ${block.displayLabel}",
                        style = typography.caption.copy(
                            color = accent,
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
