package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.MoveRecommendation
import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.PieceColor
import com.example.vision.ColorProfileKind
import com.example.vision.SampledCellInfo

/**
 * Interactive board snapshot preview showing piece symbols (color-blind-safe),
 * confidence borders, highlighted #1 move cells, and tap-to-correct freeze dialog.
 */
@Composable
fun BoardPreviewCard(
    board: BoardState?,
    details: List<SampledCellInfo>,
    profile: ColorProfileKind,
    bestMove: MoveRecommendation?,
    selectedFreezeCoord: CellCoord?,
    pipCount: Int?,
    pipTotal: Int?,
    onCellTap: (CellCoord) -> Unit,
    onApplyCorrection: (CellCoord, PieceColor) -> Unit,
    onDismissCorrection: () -> Unit,
    onLoadSampleDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAssist = profile == ColorProfileKind.ASSIST

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedFreezeCoord != null) "Snapshot Beku (Koreksi)" else "Pratinjau Papan",
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (isAssist) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = if (isAssist) "Assist Aktif" else "Normal",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAssist) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (pipCount != null && pipTotal != null && pipTotal > 0) {
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Titik:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    for (i in 0 until pipTotal.coerceAtMost(12)) {
                        val active = i < pipCount
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.secondary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        )
                    }
                    Text(
                        text = "$pipCount/$pipTotal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (board == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Belum ada papan yang dibaca.\nTekan Mulai Overlay (Baca-Saja) lalu buka Match Masters, atau coba contoh papan di bawah.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onLoadSampleDemo,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("empty_load_demo_button")
                    ) {
                        Text(stringResource(R.string.action_load_demo))
                    }
                }
            } else {
                val detailMap = remember(details) { details.associateBy { it.coord } }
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
                                val conf = detailMap[coord]?.confidence ?: 1f
                                val isHighlight = bestMove != null && (coord == bestMove.swap.a || coord == bestMove.swap.b)
                                val borderColor = when {
                                    isHighlight -> MaterialTheme.colorScheme.primary
                                    conf < 0.72f -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                                val fallbackBg = MaterialTheme.colorScheme.surfaceVariant
                                val bgColor = when (cell) {
                                    is CellContent.ColorPiece -> Color(cell.color.previewArgb(isAssist))
                                    is CellContent.SpecialPiece -> cell.baseColor?.let { Color(it.previewArgb(isAssist)) } ?: fallbackBg
                                    CellContent.Empty -> MaterialTheme.colorScheme.background
                                    CellContent.Unknown -> fallbackBg
                                }
                                val label = when (cell) {
                                    is CellContent.ColorPiece -> cell.color.symbol
                                    is CellContent.SpecialPiece -> cell.type.shortCode
                                    CellContent.Empty -> "·"
                                    CellContent.Unknown -> "?"
                                }
                                val textInk = when (cell) {
                                    is CellContent.ColorPiece -> if (cell.color == PieceColor.YELLOW || cell.color == PieceColor.WHITE) MaterialTheme.colorScheme.onPrimary else Color.White
                                    is CellContent.SpecialPiece -> when (cell.baseColor) {
                                        PieceColor.YELLOW, PieceColor.WHITE -> MaterialTheme.colorScheme.onPrimary
                                        null -> MaterialTheme.colorScheme.onSurface
                                        else -> Color.White
                                    }
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(bgColor)
                                        .border(if (isHighlight) 2.5.dp else 1.dp, borderColor, RoundedCornerShape(7.dp))
                                        .testTag("preview_cell_${r}_${c}")
                                        .clickable { onCellTap(coord) }
                                        .semantics { contentDescription = "Sel ${coord.label()} $label" },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = textInk,
                                        fontSize = if (label.length > 1) 9.sp else 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Bingkai biru: Pilihan Utama • Oranye: kurang yakin — ketuk sel manapun untuk koreksi warna.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // Freeze-Snapshot cell correction dialog
    if (selectedFreezeCoord != null) {
        AlertDialog(
            onDismissRequest = onDismissCorrection,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text("Koreksi Sel ${selectedFreezeCoord.label()}", style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pilih warna asli di papan (${profile.displayName}):",
                        style = MaterialTheme.typography.bodySmall
                    )
                    val colors = PieceColor.entries
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        colors.take(4).forEach { color ->
                            ColorPickChip(color, isAssist, Modifier.weight(1f)) {
                                onApplyCorrection(selectedFreezeCoord, color)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        colors.drop(4).forEach { color ->
                            ColorPickChip(color, isAssist, Modifier.weight(1f)) {
                                onApplyCorrection(selectedFreezeCoord, color)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = onDismissCorrection,
                    modifier = Modifier.testTag("cancel_cell_correction_button")
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun ColorPickChip(
    color: PieceColor,
    isAssist: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = Color(color.previewArgb(isAssist))
    val ink = if (color == PieceColor.YELLOW || color == PieceColor.WHITE) MaterialTheme.colorScheme.onPrimary else Color.White
    Surface(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("correct_color_${color.name.lowercase()}"),
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = color.symbol, color = ink, fontWeight = FontWeight.Bold)
        }
    }
}
