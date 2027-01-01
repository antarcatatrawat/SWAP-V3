package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.capture.LiveCaptureSessionBus
import com.example.model.BoosterCatalog

/**
 * Adaptive 4-tab Dark Tactical HUD shell:
 *  - Phones / Compact & Medium: bottom NavigationBar respecting WindowInsets.navigationBars
 *  - Tablets / Expanded (>= 840.dp): left NavigationRail with constrained readable content
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: AdvisorUiState,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onPickScreenshot: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onMoveToGame: () -> Unit,
    viewModel: SoloAdvisorViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTabName by rememberSaveable { mutableStateOf(AdvisorTab.BERANDA.name) }
    val activeTab = remember(activeTabName) {
        AdvisorTab.entries.firstOrNull { it.name == activeTabName } ?: AdvisorTab.BERANDA
    }
    val uncertainCount = remember(state.previewBoard, state.previewDetails) {
        LiveCaptureSessionBus.uncertainCellsOf(state.previewBoard, state.previewDetails).size
    }

    // Return to Beranda on system Back when viewing any secondary tab
    BackHandler(enabled = activeTab != AdvisorTab.BERANDA && state.activeSheet == ActiveSheet.NONE) {
        activeTabName = AdvisorTab.BERANDA.name
    }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    val atmosphericBg = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surfaceContainerLowest,
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(atmosphericBg)
    ) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isExpanded) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AdvisorTab.entries.forEach { tab ->
                                val selected = tab == activeTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTabName = tab.name },
                                    icon = {
                                        TabBadgeIcon(
                                            tab = tab,
                                            selected = selected,
                                            isLiveRunning = state.liveState.isServiceRunning,
                                            uncertainCount = uncertainCount
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                    alwaysShowLabel = true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(16.dp))
                        AdvisorTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTabName = tab.name },
                                icon = {
                                    TabBadgeIcon(
                                        tab = tab,
                                        selected = selected,
                                        isLiveRunning = state.liveState.isServiceRunning,
                                        uncertainCount = uncertainCount
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        },
                        label = "tab_content",
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = if (isExpanded) 760.dp else 600.dp)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) { tab ->
                        when (tab) {
                            AdvisorTab.BERANDA -> HomeTabScreen(
                                state = state,
                                overlayGranted = overlayGranted,
                                uncertainCount = uncertainCount,
                                onStartOverlay = onStartOverlay,
                                onStopOverlay = onStopOverlay,
                                onMoveToGame = onMoveToGame,
                                onRequestOverlayPermission = onRequestOverlayPermission,
                                onPickScreenshot = onPickScreenshot,
                                onNavigateTab = { activeTabName = it.name },
                                onJumpToCalibrateUncertain = {
                                    viewModel.focusFirstUncertainCell()
                                    activeTabName = AdvisorTab.KALIBRASI.name
                                },
                                viewModel = viewModel
                            )
                            AdvisorTab.SETUP -> SetupTabScreen(
                                state = state,
                                viewModel = viewModel
                            )
                            AdvisorTab.KALIBRASI -> CalibrateTabScreen(
                                state = state,
                                onPickScreenshot = onPickScreenshot,
                                onNavigateHome = { activeTabName = AdvisorTab.BERANDA.name },
                                viewModel = viewModel
                            )
                            AdvisorTab.PENGATURAN -> SettingsTabScreen(
                                state = state,
                                overlayGranted = overlayGranted,
                                notificationsGranted = notificationsGranted,
                                onRequestOverlayPermission = onRequestOverlayPermission,
                                onRequestNotificationPermission = onRequestNotificationPermission,
                                onExportJson = onExportJson,
                                onImportJson = onImportJson,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }

    // 1x dismissible Fair-Play dialog
    if (state.showFairPlayDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissFairPlayDialog() },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.fair_play_title), style = MaterialTheme.typography.headlineSmall) },
            text = { Text(stringResource(R.string.fair_play_body), style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissFairPlayDialog() },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("fair_play_accept_button")
                ) {
                    Text(stringResource(R.string.action_understand))
                }
            }
        )
    }

    // Modal Bottom Sheets preserved for direct drill-in actions (Guide, ROI/Pip, Pair, Permissions, Settings, Manual)
    if (state.activeSheet != ActiveSheet.NONE) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.closeSheet() },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.navigationBarsPadding()
        ) {
            when (state.activeSheet) {
                ActiveSheet.GUIDE -> GuideSheetContent(
                    currentPage = state.guidePage,
                    overlayGranted = overlayGranted,
                    onSelectPage = { viewModel.setGuidePage(it) },
                    onLoadSampleDemo = { viewModel.loadSampleBoardDemo() },
                    onOpenPermissions = { viewModel.openSheet(ActiveSheet.PERMISSIONS) },
                    onOpenCalibration = { viewModel.openSheet(ActiveSheet.CALIBRATION) },
                    onOpenPair = { viewModel.openSheet(ActiveSheet.PAIR) },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.CALIBRATION -> CalibrationSheetContent(
                    state = state,
                    onPickScreenshot = onPickScreenshot,
                    onLoadSampleDemo = { viewModel.loadSampleBoardDemo() },
                    onUpdateRoi = { viewModel.updateRoi(it) },
                    onNudgePip = { dy ->
                        val cur = state.calibration.pipStrip ?: return@CalibrationSheetContent
                        viewModel.updatePipStrip(cur.shifted(0f, dy))
                    },
                    onSuperSizedGridSize = { sz -> viewModel.updateSuperSizedGridSize(sz) },
                    onAssistOption = { viewModel.setAssistOption(it) },
                    onToggleShowGridInOverlay = { viewModel.toggleShowCalibrationGridInOverlay() },
                    onToggleAutoTrackRoi = { viewModel.setAutoTrackRoi(it) },
                    onResumeAutoTrackRoi = { viewModel.resumeAutoTrackRoi() },
                    onResetControlPos = { viewModel.resetControlBarPosition() },
                    onExportJson = onExportJson,
                    onImportJson = onImportJson,
                    onResetNormal = { viewModel.resetColorProfile(com.example.vision.ColorProfileKind.NORMAL) },
                    onResetAssist = { viewModel.resetColorProfile(com.example.vision.ColorProfileKind.ASSIST) },
                    onResetRoi = { viewModel.resetRoiAndPip() },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.MANUAL -> ManualBoardPanel(
                    state = state,
                    onPaintCell = { viewModel.paintManualCell(it) },
                    onSelectColor = { viewModel.setManualBrushColor(it) },
                    onSelectSpecial = { viewModel.setManualBrushSpecial(it) },
                    onSelectErase = { viewModel.setManualBrushErase() },
                    onResetBoard = { viewModel.resetManualBoard() },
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
                        activeTabName = AdvisorTab.BERANDA.name
                    },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.PAIR -> PairSheetContent(
                    state = state,
                    onToggleFilterOwned = { viewModel.setPairFilterOwned(it) },
                    onAdjustTrophies = { d ->
                        viewModel.updateInventory { it.copy(trophyCount = (it.trophyCount + d).coerceIn(0, 100_000)) }
                    },
                    onToggleShield = { enabled ->
                        viewModel.updateInventory { it.copy(shieldActive = enabled) }
                    },
                    onSetStakes = { mult ->
                        viewModel.updateInventory { it.copy(stakesMultiplier = mult) }
                    },
                    onToggleTierOwned = { tier ->
                        val ids = BoosterCatalog.allBoosters.filter { it.tier == tier }.map { it.id }.toSet()
                        viewModel.updateInventory { inv ->
                            val allOwned = ids.all { it in inv.ownedBoosterIds }
                            val next = if (allOwned) inv.ownedBoosterIds - ids else inv.ownedBoosterIds + ids
                            inv.copy(ownedBoosterIds = next)
                        }
                    },
                    onClearLockedBooster = { viewModel.setPairLockedBooster(null) },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.PERMISSIONS -> PermissionsSheetContent(
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    lastError = state.liveState.lastErrorReason,
                    onRequestOverlay = onRequestOverlayPermission,
                    onRequestNotifications = onRequestNotificationPermission,
                    onFallbackManual = { viewModel.openSheet(ActiveSheet.MANUAL) },
                    onFallbackScreenshot = onPickScreenshot,
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.SETTINGS -> SettingsSheetContent(
                    state = state,
                    onToggleKillSwitch = { key ->
                        viewModel.updateKillSwitch { ks ->
                            when (key) {
                                "mc" -> ks.copy(enableMonteCarlo = !ks.enableMonteCarlo)
                                "beam" -> ks.copy(enableBeam2Ply = !ks.enableBeam2Ply)
                                "exp" -> ks.copy(enableOpponentExpectimax = !ks.enableOpponentExpectimax)
                                "timing" -> ks.copy(enableTimingAdvisor = !ks.enableTimingAdvisor)
                                "spec" -> ks.copy(enableSpecialDetector = !ks.enableSpecialDetector)
                                "autoHide" -> ks.copy(enableAutoHideNonGame = !ks.enableAutoHideNonGame)
                                "haptic" -> ks.copy(enableHapticTurnAlert = !ks.enableHapticTurnAlert)
                                "autoFlash" -> ks.copy(autoFlashOnTimerMode = !ks.autoFlashOnTimerMode)
                                else -> ks
                            }
                        }
                    },
                    onSuperSizedGridSize = { sz -> viewModel.updateSuperSizedGridSize(sz) },
                    onUpdateOverlayAlpha = { alpha -> viewModel.updateOverlayAppearance(markerAlpha = alpha) },
                    onUpdateOverlayBarScale = { scale -> viewModel.updateOverlayAppearance(barScale = scale) },
                    onToggleBoosterTargetOverlay = { enabled -> viewModel.updateOverlayAppearance(showBoosterTarget = enabled) },
                    onResetOverlayAppearance = { viewModel.updateOverlayAppearance(markerAlpha = 0.68f, barScale = 1.0f, showBoosterTarget = true) },
                    onResetControlPos = { viewModel.resetControlBarPosition() },
                    onResetAllConfirmed = { viewModel.resetAllCalibration() },
                    onClose = { viewModel.closeSheet() }
                )
                ActiveSheet.NONE -> Unit
            }
        }
    }
}

@Composable
private fun TabBadgeIcon(
    tab: AdvisorTab,
    selected: Boolean,
    isLiveRunning: Boolean,
    uncertainCount: Int
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    val label = stringResource(tab.labelRes)
    when {
        tab == AdvisorTab.KALIBRASI && uncertainCount > 0 -> {
            BadgedBox(
                badge = {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(if (uncertainCount > 9) "9+" else uncertainCount.toString())
                    }
                }
            ) {
                Icon(imageVector = icon, contentDescription = label)
            }
        }
        tab == AdvisorTab.BERANDA && isLiveRunning -> {
            BadgedBox(
                badge = {
                    Badge(containerColor = MaterialTheme.colorScheme.primary)
                }
            ) {
                Icon(imageVector = icon, contentDescription = label)
            }
        }
        else -> Icon(imageVector = icon, contentDescription = label)
    }
}
