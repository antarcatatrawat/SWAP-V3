package com.example.ui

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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BoosterCatalog
import com.example.model.BoosterTier
import com.example.model.GameMode

/**
 * Tab Setup: Quick presets, guided mode/modifier/pair wizard, and tactile match context controls.
 */
@Composable
fun SetupTabScreen(
    state: AdvisorUiState,
    viewModel: SoloAdvisorViewModel
) {
    val effectiveParams = if (state.liveState.isServiceRunning) state.liveState.effectiveParams else state.params
    val effectiveMode = state.liveState.modeClassification?.mode?.takeIf { state.liveState.isServiceRunning } ?: state.mode
    var boosterMenuExpanded by remember { mutableStateOf(false) }
    val activeBoosterName = remember(effectiveParams.activeBoosterId) {
        BoosterCatalog.findById(effectiveParams.activeBoosterId)?.name ?: "Pilih Booster"
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TacticalSectionHeader(
            title = "Setup Pertandingan",
            subtitle = "Preset favorit, mode resmi, paket booster/perk, dan parameter skor",
            trailing = {
                OutlinedButton(
                    onClick = { viewModel.openSheet(ActiveSheet.PAIR) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_pair_button")
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.action_pair), maxLines = 1)
                }
            }
        )

        val activeDim = if (
            com.example.model.ModifierId.SUPER_SIZED in state.params.activeModifiers ||
            state.params.selectedOfficialModeId == "super_sized"
        ) state.calibration.superSizedGridSize.coerceIn(8, 9) else 7
        QuickPresetsCard(
            presets = state.calibration.quickPresets,
            activeModeId = state.params.selectedOfficialModeId,
            activeBoosterId = state.params.activeBoosterId,
            activePerkIds = state.params.selectedPerkIds,
            activeModifiers = state.params.activeModifiers,
            activeGridDim = activeDim,
            activeHotColor = state.params.hotColor,
            activeMutationVariant = state.params.mutationLabVariant,
            activeSoloQuestSubModeId = state.params.soloQuestSubModeId,
            onApplyPreset = { viewModel.applyQuickPreset(it) },
            onSaveCurrentPreset = { viewModel.saveCurrentAsQuickPreset(it) },
            onDeletePreset = { viewModel.deleteQuickPreset(it) }
        )

        SetupWizardCard(state, viewModel)

        // Direct tactile Match Context & Booster Status card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toggle_match_context"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Parameter Pertandingan & Booster", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Sisa ${effectiveParams.movesRemaining ?: "-"} langkah (${effectiveParams.movesSource.badge})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (state.liveState.hudLocks.anyLocked) {
                        TextButton(
                            onClick = { viewModel.releaseAllManualLocks() },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                stringResource(R.string.action_release_all_locks),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1.4f)) {
                        OutlinedButton(
                            onClick = { boosterMenuExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("active_booster_selector")
                        ) {
                            Text(
                                text = activeBoosterName,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(
                            expanded = boosterMenuExpanded,
                            onDismissRequest = { boosterMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Tanpa Booster") },
                                onClick = {
                                    viewModel.updateParams { p -> p.copy(activeBoosterId = null, isBoosterReady = false) }
                                    boosterMenuExpanded = false
                                }
                            )
                            BoosterTier.entries.forEach { tier ->
                                val tierBoosters = BoosterCatalog.allBoosters.filter { it.tier == tier }
                                if (tierBoosters.isNotEmpty()) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                    Text(
                                        text = tier.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                    tierBoosters.forEach { b ->
                                        DropdownMenuItem(
                                            text = { Text(b.name) },
                                            onClick = {
                                                viewModel.updateParams { p -> p.copy(activeBoosterId = b.id) }
                                                boosterMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            viewModel.updateParams { p -> p.copy(isBoosterReady = !p.isBoosterReady) }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("toggle_booster_ready"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (effectiveParams.isBoosterReady) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(
                            1.dp,
                            if (effectiveParams.isBoosterReady) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (effectiveParams.isBoosterReady) "Siap ✓" else "Belum Siap",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (effectiveParams.isBoosterReady) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactStepper(
                        label = "Skor: ${effectiveParams.currentScore}",
                        onMinus = { viewModel.updateParams { p -> p.copy(currentScore = (p.currentScore - 50).coerceAtLeast(0)) } },
                        onPlus = { viewModel.updateParams { p -> p.copy(currentScore = p.currentScore + 50) } },
                        testTagPrefix = "hud_score",
                        modifier = Modifier.weight(1f)
                    )
                    if (effectiveMode.isPvP && !effectiveMode.isHpMode) {
                        CompactStepper(
                            label = "Lawan: ${effectiveParams.opponentScore ?: 0}",
                            onMinus = { viewModel.updateParams { p -> p.copy(opponentScore = ((p.opponentScore ?: 0) - 50).coerceAtLeast(0)) } },
                            onPlus = { viewModel.updateParams { p -> p.copy(opponentScore = (p.opponentScore ?: 0) + 50) } },
                            testTagPrefix = "hud_opp",
                            modifier = Modifier.weight(1f)
                        )
                    } else if (effectiveMode.hasMoveLimit || effectiveMode.capsScoreAtCheckpoint) {
                        CompactStepper(
                            label = "Target: ${effectiveParams.targetScore ?: 600}",
                            onMinus = { viewModel.updateParams { p -> p.copy(targetScore = ((p.targetScore ?: 600) - 100).coerceAtLeast(50)) } },
                            onPlus = { viewModel.updateParams { p -> p.copy(targetScore = (p.targetScore ?: 600) + 100) } },
                            testTagPrefix = "hud_target",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CompactStepper(
                        label = "Timer: ${effectiveParams.turnSecondsRemaining ?: 30}d",
                        onMinus = { viewModel.updateParams { p -> p.copy(turnSecondsRemaining = ((p.turnSecondsRemaining ?: 30) - 5).coerceIn(0, 300)) } },
                        onPlus = { viewModel.updateParams { p -> p.copy(turnSecondsRemaining = ((p.turnSecondsRemaining ?: 30) + 5).coerceIn(0, 300)) } },
                        testTagPrefix = "hud_timer",
                        modifier = Modifier.weight(1f)
                    )
                    if (effectiveMode == GameMode.COSMIC_RUSH) {
                        CompactStepper(
                            label = "O₂: ${effectiveParams.oxygenSeconds ?: 40}d",
                            onMinus = { viewModel.updateParams { p -> p.copy(oxygenSeconds = ((p.oxygenSeconds ?: 40) - 5).coerceIn(0, 120)) } },
                            onPlus = { viewModel.updateParams { p -> p.copy(oxygenSeconds = ((p.oxygenSeconds ?: 40) + 5).coerceIn(0, 120)) } },
                            testTagPrefix = "hud_oxygen",
                            modifier = Modifier.weight(1f)
                        )
                    } else if (effectiveMode.isRoundBased) {
                        CompactStepper(
                            label = "Ronde: ${effectiveParams.currentRound}/${effectiveParams.totalRounds}",
                            onMinus = { viewModel.updateParams { p -> p.copy(currentRound = (p.currentRound - 1).coerceIn(1, p.totalRounds)) } },
                            onPlus = { viewModel.updateParams { p -> p.copy(currentRound = (p.currentRound + 1).coerceIn(1, p.totalRounds)) } },
                            testTagPrefix = "hud_round",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
