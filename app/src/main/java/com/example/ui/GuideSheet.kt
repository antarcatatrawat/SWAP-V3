package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PieceColor
import com.example.vision.NormalizedRoi
import kotlin.math.hypot

/**
 * Interactive 4-page visual guide explaining Permissions, Board/Pip Calibration
 * (with draggable + corner-resizable demo board), In-Game Overlay symbols/controls,
 * Mode/Pair setup, and Quick Troubleshooting.
 */
@Composable
fun GuideSheetContent(
    currentPage: Int,
    overlayGranted: Boolean,
    onSelectPage: (Int) -> Unit,
    onLoadSampleDemo: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenCalibration: () -> Unit,
    onOpenPair: () -> Unit,
    onClose: () -> Unit
) {
    val titles = listOf(
        "1. Izin & Persiapan",
        "2. Kalibrasi Papan & Titik",
        "3. Simbol & Bar Overlay",
        "4. Mode, Paket & Kendala"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Panduan Visual Match Masters Advisor", style = MaterialTheme.typography.headlineSmall)

        // Interactive 4-step page selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            titles.forEachIndexed { idx, _ ->
                val active = currentPage == idx
                Surface(
                    onClick = { onSelectPage(idx) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("guide_tab_${idx + 1}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Hal ${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Text(
            text = titles[currentPage.coerceIn(0, 3)],
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        when (currentPage) {
            0 -> GuidePagePermissions(overlayGranted, onOpenPermissions)
            1 -> GuidePageCalibrationDemo(onLoadSampleDemo, onOpenCalibration)
            2 -> GuidePageOverlayControls()
            else -> GuidePageModePairAndFaq(onOpenPair)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (currentPage > 0) {
                OutlinedButton(
                    onClick = { onSelectPage(currentPage - 1) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("guide_prev_button")
                ) { Text("Sebelumnya") }
            } else {
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Tutup") }
            }

            if (currentPage < 3) {
                Button(
                    onClick = { onSelectPage(currentPage + 1) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("guide_next_button")
                ) { Text("Lanjut") }
            } else {
                Button(
                    onClick = onClose,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("guide_finish_button")
                ) { Text("Siap Pakai") }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun GuidePagePermissions(overlayGranted: Boolean, onOpenPermissions: () -> Unit) {
    GuideCard(
        title = "Apa yang dilakukan aplikasi ini?",
        body = "Aplikasi bekerja seperti catatan taktis baca-saja: hanya membaca tampilan papan di layar Anda untuk menghitung langkah terbaik. Tidak ada sentuhan otomatis, tidak menyentuh memori game, dan tanpa izin INTERNET."
    )
    GuideCard(
        title = "2 Izin yang Dibutuhkan",
        body = "• Tampil di Atas Aplikasi: agar panah Pilihan Utama dan bar kontrol mungil bisa mengambang di atas game Match Masters.\n• Tangkap Layar (MediaProjection): diminta Android setiap kali Anda menekan Mulai Overlay (Baca-Saja).\n• Getar halus (opsional): memakai izin normal VIBRATE tanpa akses internet atau layar."
    )
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (overlayGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (overlayGranted) "Izin Overlay sudah aktif ✓" else "Izin Overlay belum aktif",
                style = MaterialTheme.typography.titleSmall,
                color = if (overlayGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            if (!overlayGranted) {
                OutlinedButton(
                    onClick = onOpenPermissions,
                    modifier = Modifier.height(48.dp)
                ) { Text("Aktifkan") }
            }
        }
    }
}

@Composable
private fun GuidePageCalibrationDemo(
    onLoadSampleDemo: () -> Unit,
    onOpenCalibration: () -> Unit
) {
    var demoRoi by remember { mutableStateOf(NormalizedRoi(0.10f, 0.24f, 0.90f, 0.84f)) }

    Text(
        text = "Kotak biru (ROI) harus pas mengelilingi papan (mode normal terkunci 7×7; Super Sized pilih 8×8 atau 9×9 di Pengaturan). Lingkaran kuning otomatis mencari titik emas sisa langkah.",
        style = MaterialTheme.typography.bodySmall
    )

    // Interactive simulated Match Masters board diagram
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.1f)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0B0F15))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
    ) {
        val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val cyan = MaterialTheme.colorScheme.primary
        val amber = MaterialTheme.colorScheme.secondary
        val hitRadiusPx = with(LocalDensity.current) { 30.dp.toPx() }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(demoRoi, hitRadiusPx) {
                    var dragMode = 0 // 0=move, 1=top-left, 2=bottom-right
                    detectDragGestures(
                        onDragStart = { start ->
                            val tl = Offset(demoRoi.left * boxW, demoRoi.top * boxH)
                            val br = Offset(demoRoi.right * boxW, demoRoi.bottom * boxH)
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
                            demoRoi = when (dragMode) {
                                1 -> demoRoi.copy(
                                    left = (demoRoi.left + dx).coerceIn(0.02f, demoRoi.right - 0.25f),
                                    top = (demoRoi.top + dy).coerceIn(0.14f, demoRoi.bottom - 0.25f)
                                )
                                2 -> demoRoi.copy(
                                    right = (demoRoi.right + dx).coerceIn(demoRoi.left + 0.25f, 0.98f),
                                    bottom = (demoRoi.bottom + dy).coerceIn(demoRoi.top + 0.25f, 0.96f)
                                )
                                else -> demoRoi.shifted(dx, dy)
                            }
                        }
                    )
                }
        ) {
            // Draw simulated gold move pips bar at y = 0.12f
            val pipY = size.height * 0.12f
            for (i in 0 until 7) {
                val px = size.width * (0.23f + i * 0.09f)
                drawCircle(
                    color = if (i < 5) Color(0xFFFBBF24) else Color(0xFF334155),
                    radius = size.minDimension * 0.024f,
                    center = Offset(px, pipY)
                )
                drawCircle(
                    color = amber,
                    radius = size.minDimension * 0.035f,
                    center = Offset(px, pipY),
                    style = Stroke(width = 2.5f)
                )
            }

            // Draw simulated 7x7 tile board at 0.10..0.90 x 0.24..0.84
            val bL = size.width * 0.10f
            val bT = size.height * 0.24f
            val bW = size.width * 0.80f
            val bH = size.height * 0.60f
            val cw = bW / 7f
            val ch = bH / 7f
            val palette = PieceColor.PALETTE_6
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val col = Color(palette[(r * 3 + c * 2) % palette.size].normalPreviewArgb)
                    drawRoundRect(
                        color = col.copy(alpha = 0.78f),
                        topLeft = Offset(bL + c * cw + 3f, bT + r * ch + 3f),
                        size = Size(cw - 6f, ch - 6f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }

            // Draw draggable/resizable ROI frame
            val rL = demoRoi.left * size.width
            val rT = demoRoi.top * size.height
            val rW = demoRoi.width * size.width
            val rH = demoRoi.height * size.height
            drawRect(color = cyan, topLeft = Offset(rL, rT), size = Size(rW, rH), style = Stroke(width = 5f))
            // Corner handles
            drawCircle(color = cyan, radius = 12f, center = Offset(rL, rT))
            drawCircle(color = cyan, radius = 12f, center = Offset(rL + rW, rT + rH))
        }
    }

    Text(
        text = "Latihan: seret bagian tengah kotak biru untuk menggeser, atau tarik titik biru di sudut kiri-atas / kanan-bawah untuk mengubah ukuran.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onLoadSampleDemo,
            modifier = Modifier.weight(1f).height(48.dp).testTag("guide_load_demo_button")
        ) { Text("Muat Contoh Papan") }
        Button(
            onClick = onOpenCalibration,
            modifier = Modifier.weight(1f).height(48.dp)
        ) { Text("Buka Kalibrasi") }
    }
}

@Composable
private fun GuidePageOverlayControls() {
    GuideCard(
        title = "Arti Simbol Panah & Telemetri di Atas Papan",
        body = "• Panah/sorotan cyan: dua sel terbaik untuk ditukar (Pilihan Utama saja, transparansi ≤ 0,70, tidak menghalangi sentuhan).\n• ◆ ↔ ◆: kombo dua keping special; cek badge [2-Ply], [PvP], atau [Combo].\n• Pil 'L:7 [Titik] • Dominan': jumlah sisa langkah, sumber pembacaan, dan keunggulan Pilihan Utama.\n• Otomatis sembunyi saat giliran lawan, animasi papan, sisa 0 langkah, atau saat Anda membuka aplikasi lain (Auto-Hide)."
    )
    GuideCard(
        title = "Fungsi Tombol Bar Melayang (Bisa Digeser)",
        body = "• ⋮⋮ : Seret untuk memindahkan bar, atau ketuk untuk melipat menjadi kapsul mini.\n• Jeda : Menghentikan analisis sementara tanpa menutup overlay.\n• Intip : Menyembunyikan panah sementara (menyala kuning saat aktif).\n• Mode : Membuka tab Koreksi untuk ganti mode, booster, perk, atau Grid ROI.\n• Strat : Membuka tab Strategi (ringkasan Pilihan Utama, tombol Pindai, Booster, OCR, dan angka +/−).\n• Stop : Menghentikan overlay sepenuhnya."
    )
}

@Composable
private fun GuidePageModePairAndFaq(onOpenPair: () -> Unit) {
    GuideCard(
        title = "Deteksi Otomatis, Override & Paket / Inventaris",
        body = "1. Mode, booster, dan perk terdeteksi otomatis dari layar lobby/HUD (Setup Manual bersifat opsional).\n2. Jika nama event ambigu (mis. irisan Daily ∩ Modifier), status tampil sebagai Perkiraan — Anda tetap bisa bermain atau mengunci manual lewat tombol Koreksi & kembali dengan 1-tap Auto.\n3. Rekomendasi Paket / Inventaris (booster + 2 perk) adalah peringkat internal, bukan peringkat resmi game."
    )
    OutlinedButton(
        onClick = onOpenPair,
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) { Text("Coba Lihat Paket / Inventaris") }

    GuideCard(
        title = "Atasi Kendala Cepat",
        body = "1. Panah belum muncul? Buka tab Koreksi di bar melayang → nyalakan 'Grid' lalu tekan 'Deteksi Ulang'.\n2. Layar gelap / terblokir? Normal pada layar pembayaran atau FLAG_SECURE; gunakan mode Manual atau Uji Foto."
    )
}

@Composable
private fun GuideCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
