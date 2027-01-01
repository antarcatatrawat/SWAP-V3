package com.example.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.EvaluationResult
import com.example.engine.MoveRecommendation
import com.example.engine.StrategyProfileResolver
import com.example.model.BoosterActionKind
import com.example.model.BoosterCatalog
import com.example.model.EngineSpeedPreset
import kotlin.math.roundToInt

/**
 * Tab Beranda: Hero Command Banner, compact 3-step onboarding, live HUD strip,
 * and high-contrast Top-3 move comparison.
 */
@Composable
fun HomeTabScreen(
    state: AdvisorUiState,
    overlayGranted: Boolean,
    uncertainCount: Int = 0,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onMoveToGame: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onPickScreenshot: () -> Unit,
    onNavigateTab: (AdvisorTab) -> Unit,
    onJumpToCalibrateUncertain: () -> Unit = { onNavigateTab(AdvisorTab.KALIBRASI) },
    viewModel: SoloAdvisorViewModel
) {
    val resolvedMode = remember(state.mode, state.params) {
        StrategyProfileResolver.resolve(state.mode, state.params).officialMode.displayName
    }
    val effectiveParams = if (state.liveState.isServiceRunning) state.liveState.effectiveParams else state.params
    val boosterName = remember(effectiveParams.activeBoosterId) {
        BoosterCatalog.findById(effectiveParams.activeBoosterId)?.name
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        HeroCommandCard(
            state = state,
            overlayGranted = overlayGranted,
            modeName = resolvedMode,
            boosterName = boosterName,
            onStartOverlay = onStartOverlay,
            onStopOverlay = onStopOverlay,
            onMoveToGame = onMoveToGame,
            onRequestOverlayPermission = onRequestOverlayPermission,
            onCycleSpeedPreset = {
                viewModel.updateKillSwitch { ks ->
                    val next = when (ks.speedPreset) {
                        EngineSpeedPreset.DEEP -> EngineSpeedPreset.BALANCED
                        EngineSpeedPreset.BALANCED -> EngineSpeedPreset.FLASH
                        EngineSpeedPreset.FLASH -> EngineSpeedPreset.DEEP
                    }
                    ks.copy(speedPreset = next)
                }
            }
        )

        // Live quick-action chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onNavigateTab(AdvisorTab.SETUP) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("home_go_setup_button")
            ) {
                Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Setup", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = { onNavigateTab(AdvisorTab.KALIBRASI) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_calibration_button")
            ) {
                Icon(Icons.Outlined.GridOn, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.action_manual), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = { viewModel.openGuide(0) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("header_guide_button")
            ) {
                Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Panduan", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // Compact Onboarding Checklist
        TacticalOnboardingCard(
            state = state,
            overlayGranted = overlayGranted,
            onRequestOverlayPermission = onRequestOverlayPermission,
            onPickScreenshot = onPickScreenshot,
            onNavigateSetup = { onNavigateTab(AdvisorTab.SETUP) },
            onStartOrCalibrate = {
                if (overlayGranted && !state.liveState.isServiceRunning) onStartOverlay()
                else onNavigateTab(AdvisorTab.KALIBRASI)
            },
            viewModel = viewModel
        )

        // Cross-tab synergy alert when OCR/board preview detects uncertain cells
        if (uncertainCount > 0) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onJumpToCalibrateUncertain() }
                    .testTag("home_uncertain_banner"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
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
                            text = "$uncertainCount sel ragu pada papan",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Koreksi di Kalibrasi agar rekomendasi makin akurat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onJumpToCalibrateUncertain,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_fix_uncertain_button")
                    ) {
                        Text("Koreksi", maxLines = 1)
                    }
                }
            }
        }

        // Live Status Strip
        val isLastMoveUrgent = effectiveParams.movesRemaining == 1
        val isBoosterReady = effectiveParams.isBoosterReady
        val previewRecEval = state.previewEvaluation as? EvaluationResult.Recommendations
        val activeTiming = previewRecEval?.timingAdvice
        val estPrefix = if (effectiveParams.isBoosterChargeEstimated && !isBoosterReady) "~" else ""
        val fallbackChargeStr = effectiveParams.boosterChargeCurrent?.let { cur ->
            val target = effectiveParams.boosterChargeTarget ?: 7
            "$estPrefix$cur/$target"
        }
        val boosterStatValue = when (activeTiming?.actionKind) {
            BoosterActionKind.ACTIVATE_NOW -> "TEKAN!"
            BoosterActionKind.HOLD_AFTER_MOVE -> "TAHAN #1"
            BoosterActionKind.HOLD_TIMER_OR_CAP -> "TAHAN ⏱"
            BoosterActionKind.LOCKED_OUT -> "BATAS"
            BoosterActionKind.HOLD_CHARGING -> activeTiming.chargeProgressText ?: fallbackChargeStr ?: "ISI"
            null -> when {
                isBoosterReady -> "SIAP!"
                fallbackChargeStr != null -> fallbackChargeStr
                else -> "—"
            }
        }
        val boosterStatAccent = when (activeTiming?.actionKind) {
            BoosterActionKind.ACTIVATE_NOW -> MaterialTheme.colorScheme.secondary
            BoosterActionKind.HOLD_AFTER_MOVE,
            BoosterActionKind.HOLD_TIMER_OR_CAP,
            BoosterActionKind.LOCKED_OUT -> MaterialTheme.colorScheme.tertiary
            BoosterActionKind.HOLD_CHARGING -> MaterialTheme.colorScheme.primary
            null -> if (isBoosterReady) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = when {
                isLastMoveUrgent -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                activeTiming?.actionKind == BoosterActionKind.ACTIVATE_NOW || (activeTiming == null && isBoosterReady) ->
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                activeTiming?.actionKind == BoosterActionKind.HOLD_AFTER_MOVE ->
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
                else -> MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
                width = if (isLastMoveUrgent || isBoosterReady) 1.5.dp else 1.dp,
                color = when {
                    isLastMoveUrgent -> MaterialTheme.colorScheme.tertiary
                    activeTiming?.actionKind == BoosterActionKind.ACTIVATE_NOW || (activeTiming == null && isBoosterReady) ->
                        MaterialTheme.colorScheme.secondary
                    activeTiming?.actionKind == BoosterActionKind.HOLD_AFTER_MOVE ->
                        MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.outline
                }
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniHudStat(
                    label = "LANGKAH",
                    value = effectiveParams.movesRemaining?.toString() ?: "—",
                    accent = if (isLastMoveUrgent) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MiniHudStat(
                    label = "SKOR",
                    value = effectiveParams.currentScore.toString(),
                    accent = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MiniHudStat(
                    label = "BOOSTER",
                    value = boosterStatValue,
                    accent = boosterStatAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_booster_status_stat")
                )
                MiniHudStat(
                    label = if (effectiveParams.targetScore != null) "TARGET" else "TIMER",
                    value = effectiveParams.targetScore?.toString()
                        ?: "${effectiveParams.turnSecondsRemaining ?: 30}d",
                    accent = if (isBoosterReady) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Top-3 Tactical Comparison
        Top3RecommendationsSection(
            state = state,
            onSelectRank = { viewModel.selectRecommendationRank(it) },
            onLoadDemo = { viewModel.loadSampleBoardDemo() },
            onPickScreenshot = onPickScreenshot
        )

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HeroCommandCard(
    state: AdvisorUiState,
    overlayGranted: Boolean,
    modeName: String,
    boosterName: String?,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onMoveToGame: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onCycleSpeedPreset: () -> Unit
) {
    val running = state.liveState.isServiceRunning

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (running) 1.5.dp else 1.dp,
            color = if (running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Pre-bundled local hero artwork with dark scrim for strong legibility
            Image(
                painter = painterResource(R.drawable.img_tactical_hud_hero),
                contentDescription = stringResource(R.string.cd_hero_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
                                MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.88f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadgePill(
                        text = if (running) state.liveState.status.label else stringResource(R.string.label_offline_badge),
                        accent = if (running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        showDot = true,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.82f)
                    )
                    val activePreset = state.calibration.killSwitch.speedPreset
                    val presetShort = when (activePreset) {
                        EngineSpeedPreset.DEEP -> "Dalam"
                        EngineSpeedPreset.BALANCED -> "Seimbang"
                        EngineSpeedPreset.FLASH -> "Kilat"
                    }
                    val presetAccent = when (activePreset) {
                        EngineSpeedPreset.DEEP -> MaterialTheme.colorScheme.primary
                        EngineSpeedPreset.BALANCED -> MaterialTheme.colorScheme.secondary
                        EngineSpeedPreset.FLASH -> MaterialTheme.colorScheme.tertiary
                    }
                    if (!overlayGranted) {
                        StatusBadgePill(
                            text = "Izin Overlay Belum",
                            accent = MaterialTheme.colorScheme.tertiary,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                        )
                    } else {
                        Surface(
                            onClick = onCycleSpeedPreset,
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, presetAccent),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_speed_preset_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Bolt,
                                    contentDescription = "Ubah kedalaman analisis",
                                    tint = presetAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = presetShort,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = presetAccent,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(modeName)
                            if (!boosterName.isNullOrBlank()) {
                                append("  •  ")
                                append(boosterName)
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        when {
                            running -> onStopOverlay()
                            !overlayGranted -> onRequestOverlayPermission()
                            else -> onStartOverlay()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (running) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("toggle_overlay_button")
                ) {
                    Icon(
                        imageVector = when {
                            running -> Icons.Outlined.Stop
                            !overlayGranted -> Icons.Outlined.Shield
                            else -> Icons.Outlined.PlayArrow
                        },
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            running -> stringResource(R.string.action_stop_overlay)
                            !overlayGranted -> "Aktifkan Izin Overlay"
                            else -> stringResource(R.string.action_start_overlay)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedVisibility(visible = running) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Overlay siap di atas game",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = onMoveToGame,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("move_to_game_button")
                            ) {
                                Text(stringResource(R.string.action_go_to_game))
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticalOnboardingCard(
    state: AdvisorUiState,
    overlayGranted: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onPickScreenshot: () -> Unit,
    onNavigateSetup: () -> Unit,
    onStartOrCalibrate: () -> Unit,
    viewModel: SoloAdvisorViewModel
) {
    val allDone = overlayGranted && state.liveState.isServiceRunning
    val collapsed = state.calibration.onboardingCollapsed || allDone

    Surface(
        onClick = { viewModel.collapseOnboarding() },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("onboarding_toggle"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (allDone) Icons.Outlined.CheckCircle else Icons.Outlined.Bolt,
                        contentDescription = null,
                        tint = if (allDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (collapsed) "Mulai Cepat (3 Langkah)" else "Siap dalam 3 Langkah",
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (collapsed) "Tampil" else "Lipat",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            AnimatedVisibility(
                visible = !collapsed,
                enter = fadeIn() + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OnboardingStepRow(
                        step = "1",
                        done = overlayGranted,
                        title = "Izin Overlay",
                        desc = "Aktifkan tampil di atas aplikasi lain agar sorotan tepi papan muncul.",
                        onClick = onRequestOverlayPermission
                    )
                    OnboardingStepRow(
                        step = "2",
                        done = state.params.selectedOfficialModeId != null,
                        title = "Atur Konteks Mode",
                        desc = "Pilih mode & paket booster di tab Setup (atau biarkan deteksi otomatis).",
                        onClick = onNavigateSetup
                    )
                    OnboardingStepRow(
                        step = "3",
                        done = state.liveState.isServiceRunning,
                        title = "Mulai & Uji",
                        desc = "Tekan Mulai Overlay lalu buka game. 100% offline & baca-saja.",
                        onClick = onStartOrCalibrate
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!overlayGranted) onRequestOverlayPermission() else onNavigateSetup()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("open_visual_guide_button")
                        ) {
                            Text(if (!overlayGranted) "Berikan Izin" else "Buka Setup")
                        }
                        OutlinedButton(
                            onClick = onPickScreenshot,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Uji Foto")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepRow(
    step: String,
    done: Boolean,
    title: String,
    desc: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .minimumInteractiveComponentSize()
                        .clickable { onClick() }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                } else {
                    Modifier
                }
            ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(24.dp),
            shape = CircleShape,
            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            border = if (done) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    text = if (done) "✓" else step,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MiniHudStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = accent,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun Top3RecommendationsSection(
    state: AdvisorUiState,
    onSelectRank: (Int) -> Unit,
    onLoadDemo: () -> Unit,
    onPickScreenshot: () -> Unit
) {
    var showAll by remember(state.previewEvaluation) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TacticalSectionHeader(
            title = stringResource(R.string.label_top3_title),
            subtitle = "Ketuk kartu untuk menyorot peringkat pada overlay"
        )

        when (val eval = state.previewEvaluation) {
            is EvaluationResult.Recommendations -> {
                val activeTelemetry = state.liveState.engineTelemetry ?: eval.telemetry
                EngineTelemetryBar(
                    telemetry = activeTelemetry,
                    thermalLabel = state.liveState.thermalLevel.label
                )

                // Adaptive Booster Decision & Charge Progress Card
                val effectiveParams = if (state.liveState.isServiceRunning) state.liveState.effectiveParams else state.params
                val timing = eval.timingAdvice
                val decisionHeadline = when (timing.actionKind) {
                    BoosterActionKind.ACTIVATE_NOW -> "⚡ TEKAN BOOSTER SEKARANG"
                    BoosterActionKind.HOLD_AFTER_MOVE -> "✋ TAHAN BOOSTER DULU"
                    BoosterActionKind.HOLD_TIMER_OR_CAP -> "⏱ TAHAN BOOSTER"
                    BoosterActionKind.LOCKED_OUT -> "⛔ BOOSTER TERKUNCI"
                    BoosterActionKind.HOLD_CHARGING -> "⏳ KUMPULKAN ENERGI"
                }
                val accentColor = when (timing.actionKind) {
                    BoosterActionKind.ACTIVATE_NOW -> MaterialTheme.colorScheme.secondary
                    BoosterActionKind.HOLD_AFTER_MOVE,
                    BoosterActionKind.HOLD_TIMER_OR_CAP,
                    BoosterActionKind.LOCKED_OUT -> MaterialTheme.colorScheme.tertiary
                    BoosterActionKind.HOLD_CHARGING -> MaterialTheme.colorScheme.primary
                }
                val pillContentColor = when (timing.actionKind) {
                    BoosterActionKind.ACTIVATE_NOW -> MaterialTheme.colorScheme.onSecondary
                    BoosterActionKind.HOLD_AFTER_MOVE,
                    BoosterActionKind.HOLD_TIMER_OR_CAP,
                    BoosterActionKind.LOCKED_OUT -> MaterialTheme.colorScheme.onTertiary
                    BoosterActionKind.HOLD_CHARGING -> MaterialTheme.colorScheme.onPrimary
                }
                val cardBg = when (timing.actionKind) {
                    BoosterActionKind.ACTIVATE_NOW -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
                    BoosterActionKind.HOLD_AFTER_MOVE,
                    BoosterActionKind.HOLD_TIMER_OR_CAP,
                    BoosterActionKind.LOCKED_OUT -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.44f)
                    BoosterActionKind.HOLD_CHARGING -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f)
                }
                val targetCost = (effectiveParams.boosterChargeTarget ?: BoosterCatalog.effectiveChargeCost(
                    BoosterCatalog.findById(effectiveParams.activeBoosterId),
                    effectiveParams
                )).coerceAtLeast(1)
                val chargeFraction = if (effectiveParams.isBoosterReady) {
                    1f
                } else {
                    ((effectiveParams.boosterChargeCurrent ?: 0).toFloat() / targetCost.toFloat()).coerceIn(0f, 0.99f)
                }
                val progressText = timing.chargeProgressText ?: if (effectiveParams.isBoosterReady) {
                    "Siap ($targetCost/$targetCost)"
                } else {
                    "?/$targetCost"
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_booster_decision_card"),
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    border = BorderStroke(1.5.dp, accentColor)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = accentColor
                            ) {
                                Text(
                                    text = decisionHeadline,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = pillContentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = progressText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { chargeFraction },
                            color = accentColor,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = timing.shortChip,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor
                            )
                        }
                        Text(
                            text = timing.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        eval.boosterTarget?.let { bt ->
                            val statusTag = when {
                                bt.missingRequirementWarning != null -> bt.missingRequirementWarning
                                bt.isPreviewOnly -> "Preview"
                                bt.isReadyToActivate -> "Target Siap"
                                else -> "Tahan Setup"
                            }
                            Text(
                                text = "Target ${bt.shortLabel} [$statusTag] — ${bt.detailReason}" +
                                    if (bt.isEstimated) " (ESTIMATED)" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        eval.perkAdvice?.let { pa ->
                            val orderLabel = if (pa.useBeforePrimarySwap) "Sebelum Geser" else "Opsional"
                            Text(
                                text = "Perk ${pa.perkName} [$orderLabel] — ${pa.detail}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        eval.degradedReason?.let { deg ->
                            Text(
                                text = "Catatan: $deg",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }

                val topScore = eval.moves.firstOrNull()?.let { effectiveMoveScore(it) } ?: 0.0
                val visibleMoves = eval.moves.take(if (showAll) eval.moves.size else 3)

                visibleMoves.forEach { rec ->
                    TacticalMoveCard(
                        rec = rec,
                        topScore = topScore,
                        isSelected = rec.rank == state.selectedRecommendationRank,
                        onSelect = { onSelectRank(rec.rank) }
                    )
                }

                if (eval.moves.size > 3) {
                    TextButton(
                        onClick = { showAll = !showAll },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_more_moves_button")
                    ) {
                        Text(if (showAll) "Tampilkan Top-3 saja" else "Lihat ${eval.moves.size - 3} opsi lainnya")
                    }
                }
            }
            is EvaluationResult.OutOfMoves -> StatusNoticeCard(eval.message)
            is EvaluationResult.DeadBoard -> {
                val msg = eval.boosterTarget?.let { bt ->
                    "${eval.message}\nBooster: ${bt.shortLabel} — ${bt.detailReason}"
                } ?: eval.message
                StatusNoticeCard(msg)
            }
            is EvaluationResult.InsufficientBoard -> StatusNoticeCard(eval.message)
            null -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.msg_no_recommendations),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onLoadDemo,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_load_demo_button")
                            ) {
                                Text("Contoh 7×7")
                            }
                            OutlinedButton(
                                onClick = onPickScreenshot,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(stringResource(R.string.action_test_screenshot))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun effectiveMoveScore(rec: MoveRecommendation): Double =
    rec.pointsEv ?: rec.simulation.directPoints.toDouble()

@Composable
private fun TacticalMoveCard(
    rec: MoveRecommendation,
    topScore: Double,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val view = LocalView.current
    val isPrimary = rec.rank == 1
    val accent = when {
        isPrimary || isSelected -> MaterialTheme.colorScheme.primary
        rec.rank == 2 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val scoreVal = effectiveMoveScore(rec)
    val delta = (scoreVal - topScore).roundToInt()
    val ratioDenom = topScore.coerceAtLeast(1.0)
    val ratio = (scoreVal / ratioDenom).toFloat().coerceIn(0.08f, 1f)

    val bgBrush = if (isPrimary) {
        Brush.verticalGradient(
            listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                MaterialTheme.colorScheme.surface
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surface)
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                onSelect()
            }
            .testTag("move_card_rank_${rec.rank}"),
        shape = RoundedCornerShape(if (isPrimary) 18.dp else 14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isPrimary || isSelected) 2.dp else 1.dp, accent)
    ) {
        Column(
            modifier = Modifier
                .background(bgBrush)
                .padding(if (isPrimary) 14.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = if (isPrimary) null else BorderStroke(1.dp, accent.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = if (isPrimary) "#1 UTAMA" else "#${rec.rank}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isPrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = rec.swap.directionLabel() + if (rec.isSpecialCombo) " ◆↔◆" else "",
                        style = if (isPrimary) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                        color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Clear score + delta vs #1
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${scoreVal.roundToInt()} pt",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    if (!isPrimary) {
                        Text(
                            text = "$delta pt",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    } else if (rec.badgeTag.isNotEmpty()) {
                        Text(
                            text = rec.badgeTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Relative strength comparison bar
            LinearProgressIndicator(
                progress = { ratio },
                color = if (isPrimary) MaterialTheme.colorScheme.primary else if (rec.rank == 2) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )

            if (rec.pointsEv != null && rec.pointsP25 != null && rec.pointsP90 != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    McMetricChip("EV", "%.0f".format(rec.pointsEv), Modifier.weight(1f), highlight = isPrimary)
                    McMetricChip("P25", "%.0f".format(rec.pointsP25), Modifier.weight(1f))
                    McMetricChip("P90", "%.0f".format(rec.pointsP90), Modifier.weight(1f))
                    McMetricChip("Gel.", "%.1f".format(rec.chainDepthMean ?: 1.0), Modifier.weight(1f))
                }
            } else {
                Text(
                    text = "${rec.simulation.destroyedCount} keping • charge ${rec.chargeRange.first}–${rec.chargeRange.last}" +
                        if (rec.simulation.cascadeEstimated) " • refill acak" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (rec.engineTags.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    rec.engineTags.forEach { tag ->
                        StatusBadgePill(
                            text = tag,
                            accent = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                }
            }

            Text(
                text = rec.reasons.joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (rec.uncertainties.isNotEmpty()) {
                Text(
                    text = rec.uncertainties.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun McMetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            1.dp,
            if (highlight) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
