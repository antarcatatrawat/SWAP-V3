package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BoosterCatalog
import com.example.model.EngineSpeedPreset
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModifierCatalog
import com.example.model.PerkCatalog
import kotlin.math.roundToInt

/**
 * Tab Pengaturan: Permissions & fair-play, overlay ergonomics, engine performance toggles,
 * offline JSON backup/restore (SAF), and safe calibration reset.
 */
@Composable
fun SettingsTabScreen(
    state: AdvisorUiState,
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onExportDataset: () -> Unit = {},
    viewModel: SoloAdvisorViewModel
) {
    val ks = state.calibration.killSwitch
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TacticalSectionHeader(
            title = "Pengaturan & Sistem",
            subtitle = "Izin offline, ergonomi overlay, performa engine, dan cadangan lokal"
        )

        // Permissions & Fair-Play Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Izin & Keamanan Offline", style = MaterialTheme.typography.titleSmall)
                    StatusBadgePill(
                        text = "0 Internet",
                        accent = MaterialTheme.colorScheme.primary
                    )
                }

                PermissionStatusRow(
                    title = "Tampil di Atas Aplikasi Lain",
                    granted = overlayGranted,
                    actionLabel = if (overlayGranted) "Atur" else "Aktifkan",
                    icon = Icons.Outlined.Shield,
                    onClick = onRequestOverlayPermission,
                    testTag = "settings_overlay_perm_button"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                PermissionStatusRow(
                    title = "Notifikasi Layanan Aktif",
                    granted = notificationsGranted,
                    actionLabel = if (notificationsGranted) "Aktif" else "Izinkan",
                    icon = Icons.Outlined.Notifications,
                    onClick = onRequestNotificationPermission,
                    testTag = "settings_notif_perm_button"
                )

                TextButton(
                    onClick = { viewModel.openSheet(ActiveSheet.PERMISSIONS) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("header_permissions_button")
                ) {
                    Text("Lihat Detail Izin & Pemberitahuan Fair-Play")
                }
            }
        }

        // Overlay Appearance & Ergonomics Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Tampilan & Ergonomi Overlay", style = MaterialTheme.typography.titleSmall)

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Transparansi Penanda", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "${(state.calibration.overlayMarkerAlpha * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = state.calibration.overlayMarkerAlpha,
                        onValueChange = { viewModel.updateOverlayAppearance(markerAlpha = it) },
                        valueRange = 0.30f..1.0f,
                        modifier = Modifier.testTag("slider_overlay_alpha")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Skala Bar Kontrol", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "${(state.calibration.overlayBarScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = state.calibration.overlayBarScale,
                        onValueChange = { viewModel.updateOverlayAppearance(barScale = it) },
                        valueRange = 0.85f..1.25f,
                        modifier = Modifier.testTag("slider_overlay_scale")
                    )
                }

                TacticalToggleRow(
                    title = "Tampilkan Target Booster di Overlay",
                    checked = state.calibration.showBoosterTargetOverlay,
                    testTag = "toggle_booster_target_overlay",
                    onToggle = {
                        viewModel.updateOverlayAppearance(showBoosterTarget = !state.calibration.showBoosterTargetOverlay)
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.resetControlBarPosition() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Reset Posisi", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.updateOverlayAppearance(
                                markerAlpha = 0.68f,
                                barScale = 1.0f,
                                showBoosterTarget = true
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Reset Gaya", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Super Sized Grid Size Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Ukuran Grid Super Sized (Normal terkunci 7×7)", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(8, 9).forEach { sz ->
                        val selected = state.calibration.superSizedGridSize == sz
                        Surface(
                            onClick = { viewModel.updateSuperSizedGridSize(sz) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_supersized_grid_${sz}x$sz"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            BoxAlignmentCenter {
                                Text(
                                    text = "${sz}×$sz (Super Sized)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Engine Speed & Module Toggles Card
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
                Text("Performa Engine Evaluasi", style = MaterialTheme.typography.titleSmall)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EngineSpeedPreset.entries.forEach { preset ->
                        val selected = ks.speedPreset == preset
                        Surface(
                            onClick = {
                                viewModel.updateKillSwitch { it.copy(speedPreset = preset) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("speed_preset_${preset.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            BoxAlignmentCenter {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                TacticalToggleRow("Monte Carlo Refill", ks.enableMonteCarlo, "ks_mc") {
                    viewModel.updateKillSwitch { it.copy(enableMonteCarlo = !it.enableMonteCarlo) }
                }
                TacticalToggleRow("2-Ply Beam Search", ks.enableBeam2Ply, "ks_beam") {
                    viewModel.updateKillSwitch { it.copy(enableBeam2Ply = !it.enableBeam2Ply) }
                }
                TacticalToggleRow("PvP Opponent Expectimax", ks.enableOpponentExpectimax, "ks_exp") {
                    viewModel.updateKillSwitch { it.copy(enableOpponentExpectimax = !it.enableOpponentExpectimax) }
                }
                TacticalToggleRow("Timing & Target Booster Advisor", ks.enableTimingAdvisor, "ks_timing") {
                    viewModel.updateKillSwitch { it.copy(enableTimingAdvisor = !it.enableTimingAdvisor) }
                }
                TacticalToggleRow("Deteksi Keping Special", ks.enableSpecialDetector, "ks_spec") {
                    viewModel.updateKillSwitch { it.copy(enableSpecialDetector = !it.enableSpecialDetector) }
                }
                TacticalToggleRow("Cek Silang 2-Model Special", ks.enableSpecialCrossCheck, "ks_spec_xcheck") {
                    viewModel.updateKillSwitch { it.copy(enableSpecialCrossCheck = !it.enableSpecialCrossCheck) }
                }
                TacticalToggleRow("Auto-Sembunyi di Luar Game", ks.enableAutoHideNonGame, "ks_autohide") {
                    viewModel.updateKillSwitch { it.copy(enableAutoHideNonGame = !it.enableAutoHideNonGame) }
                }
                TacticalToggleRow("Getaran Haptik Pindah Giliran", ks.enableHapticTurnAlert, "ks_haptic") {
                    viewModel.updateKillSwitch { it.copy(enableHapticTurnAlert = !it.enableHapticTurnAlert) }
                }
                TacticalToggleRow("Auto Mode Cepat pada Timer", ks.autoFlashOnTimerMode, "ks_autoflash") {
                    viewModel.updateKillSwitch { it.copy(autoFlashOnTimerMode = !it.autoFlashOnTimerMode) }
                }
            }
        }

        // Local Backup & Reset Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Cadangan Data Lokal (JSON)", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Data tersimpan lokal di perangkat (cloud backup dinonaktifkan). Gunakan SAF untuk ekspor/impor file maks. 512 KB.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportJson,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_json_button")
                    ) {
                        Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.action_export_backup), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onImportJson,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("import_json_button")
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.action_import_backup), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_all_calibration_button")
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.action_reset_confirm),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }

        // Opt-In Local Training Dataset Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dataset Latih Lokal (Opt-In)", style = MaterialTheme.typography.titleSmall)
                    StatusBadgePill(
                        text = "${state.datasetStats.totalSamples} Sampel",
                        accent = if (state.calibration.optInLocalDatasetLogging) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                Text(
                    text = "Rekam koreksi sel & transisi skor giliran secara lokal untuk evaluasi akurasi offline. Default mati; tidak pernah dikirim ke internet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TacticalToggleRow(
                    title = "Catat Koreksi & Transisi Giliran (Lokal)",
                    checked = state.calibration.optInLocalDatasetLogging,
                    testTag = "toggle_opt_in_dataset"
                ) {
                    viewModel.setOptInLocalDatasetLogging(!state.calibration.optInLocalDatasetLogging)
                }
                Text(
                    text = "Tersimpan: ${state.datasetStats.cellSampleCount} koreksi sel • ${state.datasetStats.turnSampleCount} transisi giliran (${(state.datasetStats.totalBytes / 1024L)} KB)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportDataset,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_dataset_button")
                    ) {
                        Icon(Icons.Outlined.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ekspor Dataset", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { viewModel.clearLocalDataset() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("clear_dataset_button")
                    ) {
                        Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(4.dp))
                        Text("Hapus Data", color = MaterialTheme.colorScheme.tertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = { viewModel.openSheet(ActiveSheet.AUDIT) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_audit_sheet_button")
                ) {
                    Icon(Icons.Outlined.Analytics, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(6.dp))
                    Text("Audit Akurasi & Kalibrasi")
                }
            }
        }

        // Official Match Masters Catalog Status & Legacy Cleanup Card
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Database Resmi Candivore", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = OfficialModeCatalog.CATALOG_SNAPSHOT_DATE,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "${BoosterCatalog.allBoosters.size} Booster • ${PerkCatalog.allPerks.size} Perk • ${OfficialModeCatalog.allModes.size} Mode • ${OfficialModifierCatalog.allModifiers.size} Modifier",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Termasuk Booster Clash & mekanik Mini Bandit resmi. Alias lama seperti Checkerboard otomatis dimigrasi saat dimuat atau diimpor.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { viewModel.sanitizeSavedDatabase() },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_sanitize_db_button")
                ) {
                    Text("Periksa & Rapikan Data Lama")
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Reset Semua Kalibrasi?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("Semua profil warna, posisi ROI, dan preferensi overlay akan dikembalikan ke nilai bawaan.", style = MaterialTheme.typography.bodySmall) },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        viewModel.resetAllCalibration()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(stringResource(R.string.action_reset_confirm), color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        )
    }
}

@Composable
private fun BoxAlignmentCenter(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        content()
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    granted: Boolean,
    actionLabel: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = if (granted) "Diizinkan" else "Belum aktif",
                style = MaterialTheme.typography.labelSmall,
                color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
            )
        }
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag(testTag)
        ) {
            Text(actionLabel)
        }
    }
}

@Composable
private fun TacticalToggleRow(
    title: String,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .toggleable(value = checked, role = Role.Switch, onValueChange = { onToggle() })
            .padding(vertical = 2.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}
