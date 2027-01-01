package com.example.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BoosterCatalog
import com.example.model.BoosterTier
import com.example.model.ColorBlindAssistOption
import com.example.model.PerkCatalog
import com.example.vision.ColorProfileKind
import com.example.vision.NormalizedRoi

import kotlin.math.hypot

@Composable
fun CalibrationSheetContent(
    state: AdvisorUiState,
    onPickScreenshot: () -> Unit,
    onLoadSampleDemo: () -> Unit,
    onUpdateRoi: (NormalizedRoi) -> Unit,
    onNudgePip: (Float) -> Unit,
    onSuperSizedGridSize: (Int) -> Unit,
    onAssistOption: (ColorBlindAssistOption) -> Unit,
    onToggleShowGridInOverlay: () -> Unit,
    onToggleAutoTrackRoi: (Boolean) -> Unit,
    onResumeAutoTrackRoi: () -> Unit,
    onResetControlPos: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onResetNormal: () -> Unit,
    onResetAssist: () -> Unit,
    onResetRoi: () -> Unit,
    onClose: () -> Unit
) {
    val roi = state.calibration.roiPortrait
    val pip = state.calibration.pipStrip

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Kalibrasi & Uji Screenshot", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Gunakan Photo Picker (tanpa izin penyimpanan) untuk menguji deteksi papan, menggeser ROI, dan memverifikasi profil warna.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Live ROI Auto-Tracking Diagnostics Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val track = state.liveState
                val confText = if (track.roiConfidence > 0) " • Keyakinan ${track.roiConfidence}%" else ""
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pelacakan ROI: ${track.roiTrackingStatus.label}$confText",
                        style = MaterialTheme.typography.labelLarge,
                        color = when (track.roiTrackingStatus) {
                            com.example.vision.RoiTrackingStatus.LOCKED -> MaterialTheme.colorScheme.primary
                            com.example.vision.RoiTrackingStatus.MANUAL -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.secondary
                        }
                    )
                    Text(
                        text = "${state.calibration.boardRows}×${state.calibration.boardCols}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = track.roiReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pelacakan Otomatis Berkelanjutan", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Otomatis mengikuti papan saat berpindah arena atau ukuran layar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = state.calibration.autoTrackRoiEnabled,
                        onCheckedChange = onToggleAutoTrackRoi,
                        modifier = Modifier.testTag("toggle_auto_track_roi")
                    )
                }
                if (!state.calibration.autoTrackRoiEnabled || track.roiTrackingStatus == com.example.vision.RoiTrackingStatus.MANUAL) {
                    OutlinedButton(
                        onClick = onResumeAutoTrackRoi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("resume_auto_track_roi_button")
                    ) {
                        Text("Reset ke Otomatis & Pindai Ulang")
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPickScreenshot,
                modifier = Modifier
                    .weight(1.3f)
                    .height(48.dp)
                    .testTag("pick_screenshot_button")
            ) {
                Text(stringResource(R.string.action_test_screenshot))
            }
            OutlinedButton(
                onClick = onLoadSampleDemo,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("cal_load_demo_button")
            ) {
                Text("Contoh Papan")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Tampilkan Garis ROI di Overlay", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Menampilkan kotak biru & titik langkah langsung di atas game.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = state.showCalibrationGridInOverlay,
                onCheckedChange = { onToggleShowGridInOverlay() },
                modifier = Modifier.testTag("toggle_roi_grid_overlay")
            )
        }

        state.testScreenshotStatus?.let { msg ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Visual ROI drag + corner resize box directly on the picked screenshot
        val bmp: Bitmap? = state.testScreenshotBitmap
        if (bmp != null) {
            Text(
                text = "Seret tengah kotak biru untuk geser, atau tarik sudut kiri-atas / kanan-bawah untuk mengubah ukuran:",
                style = MaterialTheme.typography.bodySmall
            )
            val aspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1)).coerceAtLeast(0.25f)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                val imageBitmap = remember(bmp) { bmp.asImageBitmap() }

                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Screenshot uji kalibrasi",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                val cyan = MaterialTheme.colorScheme.primary
                val amber = MaterialTheme.colorScheme.secondary
                val hitRadiusPx = with(LocalDensity.current) { 30.dp.toPx() }
                var dragRoi by remember(roi) { mutableStateOf(roi) }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(roi, hitRadiusPx) {
                            var dragMode = 0 // 0=shift, 1=top-left resize, 2=bottom-right resize
                            detectDragGestures(
                                onDragStart = { start ->
                                    val tl = Offset(dragRoi.left * boxW, dragRoi.top * boxH)
                                    val br = Offset(dragRoi.right * boxW, dragRoi.bottom * boxH)
                                    dragMode = when {
                                        hypot(start.x - tl.x, start.y - tl.y) <= hitRadiusPx -> 1
                                        hypot(start.x - br.x, start.y - br.y) <= hitRadiusPx -> 2
                                        else -> 0
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val dx = dragAmount.x / boxW
                                    val dy = dragAmount.y / boxH
                                    dragRoi = when (dragMode) {
                                        1 -> dragRoi.copy(
                                            left = (dragRoi.left + dx).coerceIn(0f, dragRoi.right - 0.18f),
                                            top = (dragRoi.top + dy).coerceIn(0.05f, dragRoi.bottom - 0.18f)
                                        )
                                        2 -> dragRoi.copy(
                                            right = (dragRoi.right + dx).coerceIn(dragRoi.left + 0.18f, 1f),
                                            bottom = (dragRoi.bottom + dy).coerceIn(dragRoi.top + 0.18f, 1f)
                                        )
                                        else -> dragRoi.shifted(dx, dy)
                                    }
                                },
                                onDragEnd = { onUpdateRoi(dragRoi) },
                                onDragCancel = { dragRoi = roi }
                            )
                        }
                ) {
                    val activeRoi = dragRoi
                    val l = activeRoi.left * size.width
                    val t = activeRoi.top * size.height
                    val w = activeRoi.width * size.width
                    val h = activeRoi.height * size.height
                    drawRect(
                        color = cyan,
                        topLeft = Offset(l, t),
                        size = Size(w, h),
                        style = Stroke(width = 4f)
                    )
                    // Corner resize handles
                    drawCircle(color = cyan, radius = 14f, center = Offset(l, t))
                    drawCircle(color = cyan, radius = 14f, center = Offset(l + w, t + h))
                    // Draw subtle internal grid
                    val cw = w / state.calibration.boardCols.coerceAtLeast(1)
                    val ch = h / state.calibration.boardRows.coerceAtLeast(1)
                    for (i in 1 until state.calibration.boardCols) {
                        drawLine(cyan.copy(alpha = 0.55f), Offset(l + i * cw, t), Offset(l + i * cw, t + h), 2f)
                    }
                    for (j in 1 until state.calibration.boardRows) {
                        drawLine(cyan.copy(alpha = 0.55f), Offset(l, t + j * ch), Offset(l + w, t + j * ch), 2f)
                    }
                    // Draw pip dots if located
                    pip?.let { strip ->
                        val rPx = (strip.dotRadiusFrac * size.width).coerceIn(6f, 18f)
                        for (i in 0 until strip.totalSlots) {
                            val (fx, fy) = strip.dotCenter(i)
                            drawCircle(
                                color = amber,
                                radius = rPx,
                                center = Offset(fx * size.width, fy * size.height),
                                style = Stroke(width = 3f)
                            )
                        }
                    }
                }
            }
        }

        // Fine ROI size & pip strip controls
        Text("Konfigurasi Grid Papan", style = MaterialTheme.typography.titleSmall)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Mode Normal: Terkunci Permanen 7×7",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Pelacakan otomatis dipatok 7×7 untuk mencegah salah deteksi 8×7.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text("Ukuran Grid Khusus Super Sized", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(8, 9).forEach { sz ->
                val selected = state.calibration.superSizedGridSize == sz
                Surface(
                    onClick = { onSuperSizedGridSize(sz) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("supersized_grid_${sz}x$sz"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "${sz}×$sz (Super Sized)",
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onUpdateRoi(NormalizedRoi(roi.left + 0.015f, roi.top + 0.01f, roi.right - 0.015f, roi.bottom - 0.01f)) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Perkecil ROI") }
            OutlinedButton(
                onClick = { onUpdateRoi(NormalizedRoi(roi.left - 0.015f, roi.top - 0.01f, roi.right + 0.015f, roi.bottom + 0.01f)) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Perbesar ROI") }
        }
        if (pip != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onNudgePip(-0.01f) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Titik ↑") }
                OutlinedButton(
                    onClick = { onNudgePip(0.01f) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Titik ↓") }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // Color Blind Assist selector
        Text("Profil Color Blind Assist", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColorBlindAssistOption.entries.forEach { opt ->
                val selected = state.calibration.assistOption == opt
                Surface(
                    onClick = { onAssistOption(opt) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("assist_${opt.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            opt.label,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // SAF JSON Backup / Restore
        Text("Cadangan Kalibrasi (SAF JSON)", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onExportJson,
                modifier = Modifier.weight(1f).height(48.dp).testTag("export_json_button")
            ) { Text(stringResource(R.string.action_export_backup)) }
            OutlinedButton(
                onClick = onImportJson,
                modifier = Modifier.weight(1f).height(48.dp).testTag("import_json_button")
            ) { Text(stringResource(R.string.action_import_backup)) }
        }

        // Partial Resets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(onClick = onResetControlPos, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Reset Bar Melayang")
            }
            TextButton(onClick = onResetNormal, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Reset Normal")
            }
            TextButton(onClick = onResetAssist, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Reset Assist")
            }
            TextButton(onClick = onResetRoi, modifier = Modifier.minimumInteractiveComponentSize()) {
                Text("Reset ROI/Titik")
            }
        }

        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("calibration_close_button")
        ) { Text("Selesai") }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun PairSheetContent(
    state: AdvisorUiState,
    onToggleFilterOwned: (Boolean) -> Unit,
    onAdjustTrophies: (Int) -> Unit,
    onToggleShield: (Boolean) -> Unit,
    onSetStakes: (Int) -> Unit,
    onToggleTierOwned: (BoosterTier) -> Unit,
    onClearLockedBooster: () -> Unit,
    onClose: () -> Unit
) {
    val inv = state.calibration.inventory
    val unlockedPerkCount = PerkCatalog.unlockedAt(inv.trophyCount).size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val effectiveMode = state.liveState.modeClassification?.mode?.takeIf { state.liveState.isServiceRunning } ?: state.mode
        Text("Rekomendasi Booster & 2 Perk", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Mode aktif: ${effectiveMode.displayName} • Evaluasi 40 booster × 91 pasang perk (${unlockedPerkCount}/14 perk terbuka di ${inv.trophyCount} trofi).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Ideal vs Filter milikku
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(false to "Ideal (Semua)", true to "Filter Milikku").forEach { (filter, label) ->
                val selected = state.pairFilterOwned == filter
                Surface(
                    onClick = { onToggleFilterOwned(filter) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("pair_filter_${if (filter) "owned" else "ideal"}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            label,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Trophy + Shield + Stakes
        CompactStepper(
            label = "Trofi: ${inv.trophyCount}",
            onMinus = { onAdjustTrophies(-1500) },
            onPlus = { onAdjustTrophies(1500) },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Shield aktif (lindungi Legendary/SE)", style = MaterialTheme.typography.bodyMedium)
            Switch(
                checked = inv.shieldActive,
                onCheckedChange = onToggleShield,
                modifier = Modifier.testTag("pair_shield_switch")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Stakes:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf(1, 2, 3, 4, 5).forEach { mult ->
                val selected = inv.stakesMultiplier == mult
                Surface(
                    onClick = { onSetStakes(mult) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("stakes_x$mult"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "x$mult",
                            color = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Quick booster tier ownership toggles
        Text("Tier Booster Dimiliki (ketuk cepat)", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BoosterTier.entries.forEach { tier ->
                val tierIds = BoosterCatalog.allBoosters.filter { it.tier == tier }.map { it.id }
                val allOwned = tierIds.isNotEmpty() && tierIds.all { it in inv.ownedBoosterIds }
                Surface(
                    onClick = { onToggleTierOwned(tier) },
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("own_tier_${tier.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (allOwned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text(
                            tier.shortLabel,
                            color = if (allOwned) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        if (state.pairLockedBoosterId != null) {
            TextButton(
                onClick = onClearLockedBooster,
                modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("pair_clear_locked_booster")
            ) { Text("Lepas kunci booster") }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // Top 3 diverse results
        if (state.pairResults.isEmpty()) {
            Text(
                text = "Tidak ada kombinasi yang cocok dengan filter inventaris saat ini. Coba mode Ideal (Semua).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        } else {
            state.pairResults.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    border = BorderStroke(
                        1.dp,
                        if (item.rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val rankLabel = if (item.rank == 1) "Pilihan Utama" else "#${item.rank}"
                            Text(
                                "$rankLabel • ${item.booster.name} (${item.booster.tier.shortLabel})",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (item.rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.isIdealUnowned) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Text(
                                            "Belum dimiliki",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    "Skor %.0f".format(item.score),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        Text(
                            "Perk: ${item.perk1.name} + ${item.perk2.name} • Charge ${item.booster.chargeCostBlue} biru",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(item.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        item.targetHint?.let { hint ->
                            Text("Target: $hint", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Text("Keyakinan: ${item.confidenceLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        item.economyWarning?.let { warn ->
                            Text(warn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
        }

        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pair_close_button")
        ) { Text("Tutup") }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun PermissionsSheetContent(
    overlayGranted: Boolean,
    notificationsGranted: Boolean,
    lastError: String?,
    onRequestOverlay: () -> Unit,
    onRequestNotifications: () -> Unit,
    onFallbackManual: () -> Unit,
    onFallbackScreenshot: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Izin & Risiko Fair-Play", style = MaterialTheme.typography.headlineSmall)

        PermissionRow(
            title = "Tampil di Atas Aplikasi",
            granted = overlayGranted,
            buttonLabel = "Buka Pengaturan",
            testTag = "perm_overlay_button",
            onAction = onRequestOverlay
        )
        PermissionRow(
            title = "Notifikasi Layanan",
            granted = notificationsGranted,
            buttonLabel = "Izinkan",
            testTag = "perm_notif_button",
            onAction = onRequestNotifications
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = stringResource(R.string.fair_play_body) +
                    "\n\nAuto-Hide di luar game bekerja murni dari frame MediaProjection (tanpa PACKAGE_USAGE_STATS). Izin normal VIBRATE hanya dipakai jika Anda mengaktifkan getar halus giliran / LAST! di Pengaturan.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
            )
        }

        lastError?.let { err ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
            ) {
                Text(
                    text = "Log kendala terakhir: $err",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Atasi Kendala Cepat", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text(
                    "• Panah belum muncul: buka Strategi di bar melayang → pindah ke tab Koreksi, nyalakan Grid & tekan Deteksi Ulang.\n• Langkah kurang tepat: gunakan +/− di tab Strategi untuk kunci manual sementara.\n• Layar gelap/terblokir: hindari layar pembayaran, atau pakai mode Manual / Uji Foto.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onFallbackManual, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Mode Manual")
            }
            OutlinedButton(onClick = onFallbackScreenshot, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Uji Foto")
            }
        }

        Button(onClick = onClose, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Tutup")
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    buttonLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (granted) "Aktif" else "Belum aktif",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                )
            }
            if (!granted) {
                Spacer(Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onAction,
                    modifier = Modifier.height(48.dp).testTag(testTag)
                ) { Text(buttonLabel) }
            }
        }
    }
}

@Composable
fun SettingsSheetContent(
    state: AdvisorUiState,
    onToggleKillSwitch: (String) -> Unit,
    onSuperSizedGridSize: (Int) -> Unit,
    onUpdateOverlayAlpha: (Float) -> Unit,
    onUpdateOverlayBarScale: (Float) -> Unit,
    onToggleBoosterTargetOverlay: (Boolean) -> Unit,
    onResetOverlayAppearance: () -> Unit,
    onResetControlPos: () -> Unit,
    onResetAllConfirmed: () -> Unit,
    onClose: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    val ks = state.calibration.killSwitch

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Pengaturan Lanjutan", style = MaterialTheme.typography.headlineSmall)
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = "Status termal: ${state.liveState.thermalLevel.label} • Budget: ${minOf(ks.speedPreset.budgetMs, state.liveState.thermalLevel.timeBudgetMs)} ms (${ks.speedPreset.label})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(10.dp)
            )
        }

        Text("Ukuran Grid Super Sized (Normal terkunci 7×7)", style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(8, 9).forEach { sz ->
                val selected = state.calibration.superSizedGridSize == sz
                Surface(
                    onClick = { onSuperSizedGridSize(sz) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("settings_supersized_grid_${sz}x$sz"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "${sz}×$sz (Super Sized)",
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        // Overlay appearance sliders (arrow transparency + control bar scale)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tampilan Overlay", style = MaterialTheme.typography.titleSmall)
            TextButton(
                onClick = onResetOverlayAppearance,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("reset_overlay_appearance_button")
            ) {
                Text("Reset", style = MaterialTheme.typography.labelSmall)
            }
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            val alphaPct = (state.calibration.overlayMarkerAlpha * 100f).toInt()
            Text(
                text = "Transparansi Panah: $alphaPct%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = state.calibration.overlayMarkerAlpha,
                onValueChange = onUpdateOverlayAlpha,
                valueRange = 0.30f..1.0f,
                modifier = Modifier.fillMaxWidth().testTag("slider_overlay_alpha")
            )
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            val scalePct = (state.calibration.overlayBarScale * 100f).toInt()
            Text(
                text = "Ukuran Bar Overlay: $scalePct%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = state.calibration.overlayBarScale,
                onValueChange = onUpdateOverlayBarScale,
                valueRange = 0.85f..1.25f,
                modifier = Modifier.fillMaxWidth().testTag("slider_overlay_bar_scale")
            )
        }
        KillSwitchRow(
            title = "Sorot target booster di overlay",
            checked = state.calibration.showBoosterTargetOverlay,
            testTag = "switch_booster_target_overlay"
        ) {
            onToggleBoosterTargetOverlay(!state.calibration.showBoosterTargetOverlay)
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        KillSwitchRow("Monte Carlo CRN (refill acak)", ks.enableMonteCarlo, "switch_mc") { onToggleKillSwitch("mc") }
        KillSwitchRow("Beam 2-Ply (setup langkah berikut)", ks.enableBeam2Ply, "switch_beam") { onToggleKillSwitch("beam") }
        KillSwitchRow("Expectimax PvP (waspada balasan)", ks.enableOpponentExpectimax, "switch_exp") { onToggleKillSwitch("exp") }
        KillSwitchRow("Saran Waktu (TimingAdvisor)", ks.enableTimingAdvisor, "switch_timing") { onToggleKillSwitch("timing") }
        KillSwitchRow("Detektor Keping Special", ks.enableSpecialDetector, "switch_spec") { onToggleKillSwitch("spec") }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        KillSwitchRow("Sembunyikan overlay di luar game", ks.enableAutoHideNonGame, "switch_auto_hide") { onToggleKillSwitch("autoHide") }
        KillSwitchRow("Getar halus giliran / LAST!", ks.enableHapticTurnAlert, "switch_haptic") { onToggleKillSwitch("haptic") }
        KillSwitchRow("Otomatis Kilat ≤250 ms di mode timer", ks.autoFlashOnTimerMode, "switch_auto_flash") { onToggleKillSwitch("autoFlash") }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        OutlinedButton(
            onClick = onResetControlPos,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_control_pos_button")
        ) {
            Text(stringResource(R.string.action_reset_control_pos))
        }

        OutlinedButton(
            onClick = { showResetConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_all_request_button")
        ) {
            Text(stringResource(R.string.action_reset_confirm))
        }

        Button(onClick = onClose, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Tutup")
        }
        Spacer(Modifier.height(16.dp))
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Reset Semua Kalibrasi?") },
            text = {
                Text(
                    "Semua posisi ROI, titik langkah, profil warna Normal/Assist, dan inventaris akan dikembalikan ke bawaan.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetAllConfirmed()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.height(48.dp).testTag("reset_all_confirm_button")
                ) { Text("Ya, Reset") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.height(48.dp)
                ) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Composable
private fun KillSwitchRow(title: String, checked: Boolean, testTag: String, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .toggleable(value = checked, role = Role.Switch, onValueChange = { onToggle() })
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}
