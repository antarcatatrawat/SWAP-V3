package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.capture.LiveCaptureSessionBus
import com.example.engine.EvaluationResult

/**
 * Tab Kalibrasi: Fast screenshot test, ROI & pip controls, live board preview with
 * 1-tap jump to uncertain cells, and inline quick manual board editor.
 */
@Composable
fun CalibrateTabScreen(
    state: AdvisorUiState,
    onPickScreenshot: () -> Unit,
    onNavigateHome: () -> Unit,
    viewModel: SoloAdvisorViewModel
) {
    val moves = (state.previewEvaluation as? EvaluationResult.Recommendations)?.moves.orEmpty()
    val bestMove = if (moves.isEmpty()) {
        null
    } else {
        val targetRank = state.selectedRecommendationRank.coerceIn(1, moves.size)
        moves.firstOrNull { it.rank == targetRank } ?: moves.getOrNull(targetRank - 1) ?: moves.firstOrNull()
    }
    val uncertainCells = remember(state.previewBoard, state.previewDetails) {
        LiveCaptureSessionBus.uncertainCellsOf(state.previewBoard, state.previewDetails)
    }
    var showManualEditor by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TacticalSectionHeader(
            title = "Kalibrasi & Koreksi Papan",
            subtitle = "Uji foto, atur ROI/pip, dan koreksi warna sel dengan cepat"
        )

        // Quick Calibration Source Actions
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onPickScreenshot,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("calibrate_pick_screenshot_button")
                    ) {
                        Icon(Icons.Outlined.ImageSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_test_screenshot), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { viewModel.loadSampleBoardDemo() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("calibrate_load_demo_button")
                    ) {
                        Text("Contoh 7×7", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.openSheet(ActiveSheet.CALIBRATION) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("calibrate_open_roi_button")
                    ) {
                        Icon(Icons.Outlined.CenterFocusWeak, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.action_open_roi_sheet), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { viewModel.openGuide(0) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("calibrate_open_guide_button")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.action_open_guide), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // 1-tap Jump to Uncertain Cell Banner
        if (uncertainCells.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${uncertainCells.size} sel kurang yakin terdeteksi",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Ketuk untuk langsung membuka koreksi warna 1-ketuk.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val next = LiveCaptureSessionBus.nextUncertainOverlayCell(
                                board = state.previewBoard,
                                details = state.previewDetails,
                                after = state.selectedFreezeCoord
                            )
                            viewModel.selectCellToCorrect(next)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("jump_uncertain_cell_button")
                    ) {
                        Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.action_next_uncertain), maxLines = 1)
                    }
                }
            }
        }

        // Interactive Board Preview Card
        BoardPreviewCard(
            board = state.previewBoard,
            details = state.previewDetails,
            profile = state.previewProfile,
            bestMove = bestMove,
            selectedFreezeCoord = state.selectedFreezeCoord,
            pipCount = state.liveState.pipCount,
            pipTotal = state.liveState.pipTotal,
            onCellTap = { viewModel.selectCellToCorrect(it) },
            onApplyCorrection = { coord, color -> viewModel.applyCellCorrection(coord, color) },
            onDismissCorrection = { viewModel.selectCellToCorrect(null) },
            onLoadSampleDemo = { viewModel.loadSampleBoardDemo() }
        )

        // Expandable Inline Manual Board Editor (fast correction without modal switching)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { showManualEditor = !showManualEditor },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(
                            1.dp,
                            if (showManualEditor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_manual_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Editor Papan Manual",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (showManualEditor) "Tutup ▲" else "Buka ▼",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (state.previewBoard != null) {
                        OutlinedButton(
                            onClick = {
                                viewModel.copyPreviewToManualBoard()
                                showManualEditor = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("copy_preview_to_manual_button")
                        ) {
                            Text("Salin Preview", maxLines = 1)
                        }
                    }
                }

                AnimatedVisibility(visible = showManualEditor) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        ManualBoardPanel(
                            state = state,
                            onPaintCell = { viewModel.paintManualCell(it) },
                            onSelectColor = { viewModel.setManualBrushColor(it) },
                            onSelectSpecial = { viewModel.setManualBrushSpecial(it) },
                            onSelectErase = { viewModel.setManualBrushErase() },
                            onToggleBlocker = { viewModel.toggleManualBrushBlocker(it) },
                            onResetBoard = { viewModel.resetManualBoard() },
                            onUndo = { viewModel.undoManualBoard() },
                            canUndo = state.manualBoardUndoStack.isNotEmpty(),
                            onAdjustMoves = { d ->
                                viewModel.updateParams { p ->
                                    val nextMoves = if (p.movesRemaining == null) 5 else (p.movesRemaining + d).coerceIn(0, 45)
                                    p.copy(movesRemaining = nextMoves)
                                }
                            },
                            onAdjustTarget = { d ->
                                viewModel.updateParams { p -> p.copy(targetScore = ((p.targetScore ?: 600) + d).coerceAtLeast(50)) }
                            },
                            onCompute = {
                                viewModel.evaluateManualBoard()
                                onNavigateHome()
                            },
                            onClose = { showManualEditor = false },
                            useInternalScroll = false,
                            showCloseButton = false
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { viewModel.openSheet(ActiveSheet.AUDIT) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("calibrate_open_audit_button")
        ) {
            Icon(
                Icons.Outlined.Analytics,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text("Audit Akurasi & Kalibrasi")
        }

        Spacer(Modifier.height(8.dp))
    }
}
