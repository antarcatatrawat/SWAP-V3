package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.capture.LivePhysicsAuditStats
import com.example.engine.CalibrationMetrics
import com.example.engine.MatchDetector
import com.example.engine.OracleRegretRunner
import com.example.engine.OracleRegretSummary
import com.example.engine.ProbabilityCalibrationReport
import com.example.engine.QuantileCalibrationReport
import com.example.engine.QuantileObservation
import com.example.engine.StrategyProfileResolver
import com.example.model.BoardState
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.LocalTrainingDataset
import com.example.model.PieceColor
import kotlin.math.roundToInt

data class ColorConfusionPair(
    val predicted: PieceColor,
    val actual: PieceColor,
    val count: Int
)

data class PerColorAccuracyRow(
    val color: PieceColor,
    val total: Int,
    val correct: Int,
    val accuracy: Float
)

data class CalibrationAuditSummary(
    val cellSampleCount: Int,
    val overallColorAccuracy: Float?,
    val perColorAccuracy: List<PerColorAccuracyRow>,
    val topConfusionPair: ColorConfusionPair?,
    val turnSampleCount: Int,
    val meanEvError: Double?,
    val quantileReport: QuantileCalibrationReport?,
    val deadRiskReport: ProbabilityCalibrationReport?,
    val physicsStats: LivePhysicsAuditStats
)

object CalibrationAuditCalculator {

    fun compute(
        dataset: LocalTrainingDataset,
        physicsStats: LivePhysicsAuditStats = LivePhysicsAuditStats()
    ): CalibrationAuditSummary {
        // 1. Color patch accuracy & confusion matrix
        var totalCells = 0
        var correctCells = 0
        val colorTotals = HashMap<PieceColor, Int>()
        val colorCorrect = HashMap<PieceColor, Int>()
        val confusions = HashMap<Pair<PieceColor, PieceColor>, Int>()

        for (patch in dataset.cellPatches) {
            totalCells++
            val actual = patch.correctedColor
            val pred = patch.predictedColor
            colorTotals[actual] = (colorTotals[actual] ?: 0) + 1
            if (pred == actual) {
                correctCells++
                colorCorrect[actual] = (colorCorrect[actual] ?: 0) + 1
            } else if (pred != null) {
                val key = pred to actual
                confusions[key] = (confusions[key] ?: 0) + 1
            }
        }

        val perColor = colorTotals.entries.map { (color, total) ->
            val ok = colorCorrect[color] ?: 0
            PerColorAccuracyRow(
                color = color,
                total = total,
                correct = ok,
                accuracy = if (total > 0) ok.toFloat() / total else 0f
            )
        }.sortedWith(compareBy<PerColorAccuracyRow> { it.accuracy }.thenByDescending { it.total })

        val topConf = confusions.maxByOrNull { it.value }?.let { (pair, cnt) ->
            ColorConfusionPair(predicted = pair.first, actual = pair.second, count = cnt)
        }

        // 2. Turn outcomes: mean EV error, P25..P90 coverage, and exact dead-board Brier/ECE
        var evErrSum = 0.0
        var evErrCount = 0
        val quantileObs = ArrayList<QuantileObservation>()
        val deadPreds = ArrayList<Pair<Double, Boolean>>()

        for (turn in dataset.turnOutcomes) {
            val ev = turn.expectedEv
            if (ev != null && ev.isFinite()) {
                evErrSum += (turn.observedScoreDelta.toDouble() - ev)
                evErrCount++
            }
            val p25 = turn.expectedP25
            val p90 = turn.expectedP90
            if (p25 != null && p90 != null && p25.isFinite() && p90.isFinite()) {
                quantileObs += QuantileObservation(
                    p25 = p25,
                    p90 = p90,
                    realized = turn.observedScoreDelta.toDouble()
                )
            }
            val deadProb = turn.predictedDeadRisk
            val postTokens = turn.observedPostBoardTokens
            if (deadProb != null && deadProb.isFinite() && !postTokens.isNullOrEmpty()) {
                val samplePalette = when (turn.paletteSize) {
                    5 -> PieceColor.PALETTE_5
                    7 -> PieceColor.PALETTE_7
                    else -> PieceColor.PALETTE_6
                }
                val parsed = runCatching {
                    BoardState.fromTokens(
                        rows = turn.rows,
                        cols = turn.cols,
                        tokenGrid = postTokens.joinToString("\n"),
                        palette = samplePalette
                    )
                }.getOrNull()
                if (parsed != null && parsed.unknownRatio() <= 0.15f) {
                    val strategy = StrategyProfileResolver.resolve(
                        turn.mode,
                        EventParameters(
                            selectedOfficialModeId = turn.officialModeId,
                            activeModifiers = turn.modifiers
                        )
                    )
                    val isDead = !MatchDetector.hasAnyLegalSwap(
                        board = parsed,
                        squareMatchEnabled = strategy.squareMatchEnabled,
                        merge2Enabled = strategy.merge2Enabled
                    )
                    deadPreds += deadProb to isDead
                }
            }
        }

        val quantileReport = if (quantileObs.isNotEmpty()) {
            CalibrationMetrics.evaluateQuantileCalibration(quantileObs)
        } else null

        val deadRiskReport = if (deadPreds.isNotEmpty()) {
            CalibrationMetrics.evaluateProbabilityCalibration(deadPreds)
        } else null

        return CalibrationAuditSummary(
            cellSampleCount = totalCells,
            overallColorAccuracy = if (totalCells > 0) correctCells.toFloat() / totalCells else null,
            perColorAccuracy = perColor,
            topConfusionPair = topConf,
            turnSampleCount = dataset.turnOutcomes.size,
            meanEvError = if (evErrCount > 0) evErrSum / evErrCount else null,
            quantileReport = quantileReport,
            deadRiskReport = deadRiskReport,
            physicsStats = physicsStats
        )
    }

    fun runQuickOracleBenchmark(oracleSamples: Int = 56): OracleRegretSummary {
        val boardA = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R B G Y P O R
                G Y R B O P G
                B G B O Y R B
                O P Y G B O Y
                Y O R P G Y O
                P R O B R G P
                B Y G R O B R
            """.trimIndent(),
            palette = PieceColor.PALETTE_6
        )
        val boardB = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                B R G Y P B G
                R G B O Y R P
                G B R P O G Y
                Y O G B R P B
                P Y O R G B O
                O P Y G B R Y
                B G R O Y P R
            """.trimIndent(),
            palette = PieceColor.PALETTE_6
        )
        val cases = listOf(
            Triple(boardA, GameMode.PVP_STANDARD, EventParameters(selectedOfficialModeId = "pvp_standard", movesRemaining = 2)),
            Triple(boardB, GameMode.PVP_DAILY, EventParameters(selectedOfficialModeId = "daily_default", movesRemaining = 6))
        )
        val presets = listOf(
            EngineSpeedPreset.FLASH,
            EngineSpeedPreset.BALANCED,
            EngineSpeedPreset.DEEP
        )
        val perPresetRegrets = presets.associateWith { ArrayList<Double>() }
        val perPresetTop1 = presets.associateWith { ArrayList<Boolean>() }
        val perPresetTop3 = presets.associateWith { ArrayList<Boolean>() }
        val perPresetMs = presets.associateWith { ArrayList<Long>() }

        for ((board, mode, params) in cases) {
            val results = OracleRegretRunner.evaluateCase(
                board = board,
                mode = mode,
                params = params,
                presets = presets,
                oracleSamples = oracleSamples,
                clearCacheBetweenPresets = false
            )
            for (r in results) {
                perPresetRegrets[r.preset]?.add(r.regret)
                perPresetTop1[r.preset]?.add(r.top1MatchesOracle)
                perPresetTop3[r.preset]?.add(r.top3ContainsOracle)
                perPresetMs[r.preset]?.add(r.elapsedMs)
            }
        }

        return OracleRegretSummary(
            caseCount = cases.size,
            meanRegretByPreset = presets.associateWith { p ->
                perPresetRegrets[p]?.average() ?: 0.0
            },
            maxRegretByPreset = presets.associateWith { p ->
                perPresetRegrets[p]?.maxOrNull() ?: 0.0
            },
            top1AgreementByPreset = presets.associateWith { p ->
                val list = perPresetTop1[p].orEmpty()
                if (list.isEmpty()) 0.0 else list.count { it }.toDouble() / list.size
            },
            top3AgreementByPreset = presets.associateWith { p ->
                val list = perPresetTop3[p].orEmpty()
                if (list.isEmpty()) 0.0 else list.count { it }.toDouble() / list.size
            },
            meanElapsedMsByPreset = presets.associateWith { p ->
                perPresetMs[p]?.average() ?: 0.0
            }
        )
    }
}

@Composable
fun CalibrationAuditSheetContent(
    summary: CalibrationAuditSummary?,
    benchmarkSummary: OracleRegretSummary?,
    isBenchmarkRunning: Boolean,
    isOptInEnabled: Boolean,
    onRefresh: () -> Unit,
    onRunBenchmark: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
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
                    imageVector = Icons.Outlined.Analytics,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Audit Akurasi & Kalibrasi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isOptInEnabled) "Pencatatan dataset lokal aktif" else "Pencatatan lokal mati (opt-in)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            StatusBadgePill(
                text = "100% Offline",
                accent = MaterialTheme.colorScheme.primary
            )
        }

        // Top KPI Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val colorPct = summary?.overallColorAccuracy?.let { "${(it * 100f).roundToInt()}%" } ?: "—"
            val p25p90Pct = summary?.quantileReport?.let { "${(it.withinP25ToP90Rate * 100.0).roundToInt()}%" } ?: "—"
            val physicsTotal = summary?.physicsStats?.totalAudits ?: 0
            val physicsOkPct = if (physicsTotal > 0) {
                "${((summary!!.physicsStats.consistentCount * 100f) / physicsTotal).roundToInt()}%"
            } else "—"

            AuditKpiCard(
                label = "Akurasi Warna",
                value = colorPct,
                sub = "${summary?.cellSampleCount ?: 0} sampel",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            AuditKpiCard(
                label = "P25–P90",
                value = p25p90Pct,
                sub = "${summary?.quantileReport?.sampleCount ?: 0} transisi",
                accent = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            AuditKpiCard(
                label = "Audit Fisika",
                value = physicsOkPct,
                sub = "$physicsTotal cek",
                accent = if (physicsTotal > 0 && (summary?.physicsStats?.mismatchCount ?: 0) > 0) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.weight(1f)
            )
        }

        // Color Accuracy & Confusion Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Evaluasi Warna & Kebingungan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (summary == null || summary.cellSampleCount == 0) {
                    Text(
                        text = "Belum ada koreksi sel tersimpan. Aktifkan 'Catat Koreksi & Transisi Giliran' di Pengaturan lalu koreksi sel di mode beku.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    summary.topConfusionPair?.let { conf ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Tertukar terbanyak: ${conf.predicted.displayName} → ${conf.actual.displayName} (${conf.count}×)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    summary.perColorAccuracy.take(6).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = row.color.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.width(56.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            LinearProgressIndicator(
                                progress = { row.accuracy.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = when {
                                    row.accuracy >= 0.85f -> MaterialTheme.colorScheme.primary
                                    row.accuracy >= 0.65f -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.tertiary
                                },
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )
                            Text(
                                text = "${(row.accuracy * 100f).roundToInt()}% (${row.correct}/${row.total})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(74.dp)
                            )
                        }
                    }
                }
            }
        }

        // Score & Risk Calibration Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Kalibrasi Skor (EV & P25–P90)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                val q = summary?.quantileReport
                if (summary == null || summary.turnSampleCount == 0 || q == null) {
                    Text(
                        text = "Belum ada transisi skor giliran tercatat. Mainkan sesi live dengan pencatatan lokal aktif untuk melihat bias EV, cakupan P25–P90, Brier & ECE.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    summary.meanEvError?.let { err ->
                        val sign = if (err >= 0) "+" else ""
                        Text(
                            text = "Selisih rata-rata (Aktual − EV): $sign${err.roundToInt()} poin",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    // Visual segmented coverage bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    ) {
                        val b = q.belowP25Rate.toFloat().coerceAtLeast(0f)
                        val w = q.withinP25ToP90Rate.toFloat().coerceAtLeast(0f)
                        val a = q.aboveP90Rate.toFloat().coerceAtLeast(0f)
                        if (b > 0f) Box(Modifier.weight(b).height(10.dp).background(MaterialTheme.colorScheme.tertiary))
                        if (w > 0f) Box(Modifier.weight(w).height(10.dp).background(MaterialTheme.colorScheme.primary))
                        if (a > 0f) Box(Modifier.weight(a).height(10.dp).background(MaterialTheme.colorScheme.secondary))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "<P25: ${(q.belowP25Rate * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            "P25–P90: ${(q.withinP25ToP90Rate * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            ">P90: ${(q.aboveP90Rate * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = "Pinball Loss P25: ${"%.1f".format(q.pinballLossP25)} • P90: ${"%.1f".format(q.pinballLossP90)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    summary.deadRiskReport?.let { dr ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        Text(
                            text = "Risiko Papan Buntu (${dr.sampleCount} sampel): Brier ${"%.3f".format(dr.brierScore)} • ECE ${"%.3f".format(dr.ece)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Live Physics-Diff Validator Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Validasi Fisika Live (Sesi Ini)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                val ps = summary?.physicsStats ?: LivePhysicsAuditStats()
                if (ps.totalAudits == 0) {
                    Text(
                        text = "Belum ada transisi papan live yang diaudit pada sesi ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Konsisten: ${ps.consistentCount} • Mismatch: ${ps.mismatchCount} • Presisi terakhir: ${(ps.lastPrecision * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Flag Blocker palsu: ${ps.totalFlaggedFalseBlockers} • Flag Special palsu: ${ps.totalFlaggedFalseSpecials}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (ps.totalFlaggedFalseBlockers + ps.totalFlaggedFalseSpecials > 0) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        // Quick Oracle-Regret Benchmark Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Outlined.Speed,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Uji Cepat Engine (Oracle Regret)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "Bandingkan preset Cepat, Seimbang, dan Dalam terhadap referensi simulasi lokal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                benchmarkSummary?.let { bench ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    bench.meanRegretByPreset.keys.forEach { preset ->
                        val regret = bench.meanRegretByPreset[preset] ?: 0.0
                        val top1 = ((bench.top1AgreementByPreset[preset] ?: 0.0) * 100.0).roundToInt()
                        val top3 = ((bench.top3AgreementByPreset[preset] ?: 0.0) * 100.0).roundToInt()
                        val ms = (bench.meanElapsedMsByPreset[preset] ?: 0.0).roundToInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.width(86.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Regret ${"%.1f".format(regret)} • Top-1 $top1% • Top-3 $top3%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${ms}ms",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Button(
                    onClick = onRunBenchmark,
                    enabled = !isBenchmarkRunning,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("audit_run_benchmark_button")
                ) {
                    if (isBenchmarkRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Menjalankan uji lokal...")
                    } else {
                        Icon(Icons.Outlined.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Jalankan Uji Cepat Engine")
                    }
                }
            }
        }

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onRefresh,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("audit_refresh_button")
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Segarkan")
            }
            Button(
                onClick = onClose,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("audit_close_button")
            ) {
                Text("Tutup")
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AuditKpiCard(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
