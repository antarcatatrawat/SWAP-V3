package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.ModifierId
import com.example.model.OfficialModeCatalog
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.vision.ColorProfileKind

/**
 * Interactive manual board editor rendered in the active Normal / Color Blind Assist palette
 * with distinct letter symbols and special piece brush selectors.
 */
@Composable
fun ManualBoardPanel(
    state: AdvisorUiState,
    onPaintCell: (CellCoord) -> Unit,
    onSelectColor: (PieceColor) -> Unit,
    onSelectSpecial: (SpecialType?) -> Unit,
    onSelectErase: () -> Unit,
    onToggleBlocker: (String) -> Unit = {},
    onResetBoard: () -> Unit,
    onUndo: () -> Unit = {},
    canUndo: Boolean = false,
    onAdjustMoves: (Int) -> Unit,
    onAdjustTarget: (Int) -> Unit,
    onCompute: () -> Unit,
    onClose: () -> Unit,
    useInternalScroll: Boolean = true,
    showCloseButton: Boolean = true
) {
    val isAssist = state.previewProfile == ColorProfileKind.ASSIST
    val board = state.manualBoard
    val selectedMode = OfficialModeCatalog.findById(state.params.selectedOfficialModeId)
    val paletteSize = when {
        ModifierId.SEVEN_COLORS in state.params.activeModifiers -> 7
        ModifierId.FIVE_COLORS in state.params.activeModifiers ||
            selectedMode?.overlappingModifierId == ModifierId.FIVE_COLORS -> 5
        else -> 6
    }
    val activePalette = PieceColor.defaultForSize(paletteSize)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (useInternalScroll) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(horizontal = if (useInternalScroll) 16.dp else 0.dp, vertical = if (useInternalScroll) 8.dp else 0.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Editor Papan Manual", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Pilih kuas warna ($paletteSize warna aktif) atau special lalu ketuk sel untuk menyusun papan secara akurat.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Color brush row (scoped to active 5/6/7-color palette)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            activePalette.forEach { color ->
                val selected = !state.manualBrushErase && state.manualBrushSpecial == null && state.manualBrushColor == color
                val bg = Color(color.previewArgb(isAssist))
                val ink = if (color == PieceColor.YELLOW || color == PieceColor.WHITE) MaterialTheme.colorScheme.onPrimary else Color.White
                Surface(
                    onClick = { onSelectColor(color) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("manual_brush_${color.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(color.symbol, color = ink, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Surface(
                onClick = onSelectErase,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("manual_brush_erase"),
                shape = RoundedCornerShape(10.dp),
                color = if (state.manualBrushErase) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    width = if (state.manualBrushErase) 2.dp else 1.dp,
                    color = if (state.manualBrushErase) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
                )
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "? Hapus",
                        color = if (state.manualBrushErase) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Special brush row (all SpecialType entries)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SpecialType.entries.forEach { sp ->
                val selected = state.manualBrushSpecial == sp
                Surface(
                    onClick = { onSelectSpecial(if (selected) null else sp) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("manual_special_${sp.shortCode.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${sp.shortCode} ${sp.displayName}",
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // Blocker brush row
        val activeBlocker = state.manualBrushBlocker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val blockerOptions = listOf(
                Triple("frozen", "Frozen", activeBlocker.frozen),
                Triple("locked", "Locked", activeBlocker.locked),
                Triple("covered", "Covered", activeBlocker.covered),
                Triple("counter", activeBlocker.counter?.let { "Counter #$it" } ?: "Counter", activeBlocker.counter != null)
            )
            blockerOptions.forEach { (key, title, selected) ->
                Surface(
                    onClick = { onToggleBlocker(key) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("manual_blocker_$key"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
            if (!activeBlocker.isNone) {
                Surface(
                    onClick = { onToggleBlocker("clear") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("manual_blocker_clear"),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tanpa Blocker",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        // Editable grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (r in 0 until board.rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (c in 0 until board.cols) {
                        val coord = CellCoord(r, c)
                        val cell = board.cellAt(coord)
                        val fallbackBg = MaterialTheme.colorScheme.surfaceVariant
                        val bg = when (cell) {
                            is CellContent.ColorPiece -> Color(cell.color.previewArgb(isAssist))
                            is CellContent.SpecialPiece -> cell.baseColor?.let { Color(it.previewArgb(isAssist)) } ?: fallbackBg
                            else -> fallbackBg
                        }
                        val label = when (cell) {
                            is CellContent.ColorPiece -> cell.color.symbol
                            is CellContent.SpecialPiece -> cell.type.shortCode
                            else -> "?"
                        }
                        val ink = when (cell) {
                            is CellContent.ColorPiece -> if (cell.color == PieceColor.YELLOW || cell.color == PieceColor.WHITE) MaterialTheme.colorScheme.onPrimary else Color.White
                            is CellContent.SpecialPiece -> when (cell.baseColor) {
                                PieceColor.YELLOW, PieceColor.WHITE -> MaterialTheme.colorScheme.onPrimary
                                null -> MaterialTheme.colorScheme.onSurface
                                else -> Color.White
                            }
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        val blocker = when (cell) {
                            is CellContent.ColorPiece -> cell.blocker
                            is CellContent.SpecialPiece -> cell.blocker
                            else -> com.example.model.BlockerState()
                        }
                        val blockerBadge = buildString {
                            if (blocker.frozen) append('F')
                            if (blocker.locked) append('L')
                            if (blocker.covered) append('C')
                            blocker.counter?.let { append(it) }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(7.dp))
                                .background(bg)
                                .border(
                                    width = if (blocker.isNone) 1.dp else 2.dp,
                                    color = if (blocker.isNone) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.tertiary,
                                    shape = RoundedCornerShape(7.dp)
                                )
                                .testTag("manual_cell_${r}_${c}")
                                .semantics {
                                    contentDescription = "Sel baris ${r + 1} kolom ${c + 1}: $label" +
                                        if (blockerBadge.isNotEmpty()) " blocker $blockerBadge" else ""
                                }
                                .clickable { onPaintCell(coord) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = ink, fontSize = if (label.length > 1) 9.sp else 12.sp, fontWeight = FontWeight.Bold)
                            if (blockerBadge.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(bottomStart = 4.dp))
                                        .padding(horizontal = 2.dp)
                                ) {
                                    Text(
                                        text = blockerBadge,
                                        color = MaterialTheme.colorScheme.onTertiary,
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Moves & Target adjusters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompactStepper(
                label = "Langkah: ${state.params.movesRemaining?.toString() ?: "Bebas"}",
                onMinus = { onAdjustMoves(-1) },
                onPlus = { onAdjustMoves(1) },
                testTagPrefix = "manual_moves",
                modifier = Modifier.weight(1f)
            )
            CompactStepper(
                label = "Target: ${state.params.targetScore ?: 0}",
                onMinus = { onAdjustTarget(-50) },
                onPlus = { onAdjustTarget(50) },
                testTagPrefix = "manual_target",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onUndo,
                enabled = canUndo,
                modifier = Modifier
                    .weight(0.9f)
                    .height(48.dp)
                    .testTag("manual_undo_button")
            ) {
                Text("Undo")
            }
            OutlinedButton(
                onClick = onResetBoard,
                modifier = Modifier
                    .weight(1.4f)
                    .height(48.dp)
                    .testTag("manual_reset_board_button")
            ) {
                Text("Reset Papan (${board.rows}×${board.cols})")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showCloseButton) {
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("manual_close_button")
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
            Button(
                onClick = onCompute,
                modifier = Modifier
                    .weight(1.6f)
                    .height(48.dp)
                    .testTag("manual_compute_button")
            ) {
                Text(stringResource(R.string.action_compute_top5))
            }
        }
        Spacer(Modifier.height(if (useInternalScroll) 12.dp else 4.dp))
    }
}

@Composable
fun CompactStepper(
    label: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onMinus,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .then(if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_minus") else Modifier),
                color = Color.Transparent
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    Text("−", style = MaterialTheme.typography.titleMedium)
                }
            }
            Text(label, style = MaterialTheme.typography.labelSmall)
            Surface(
                onClick = onPlus,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .then(if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_plus") else Modifier),
                color = Color.Transparent
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    Text("+", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
