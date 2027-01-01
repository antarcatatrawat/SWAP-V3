package com.example.vision

/**
 * High-level status of automatic Match Masters board ROI tracking.
 */
enum class RoiTrackingStatus(val label: String) {
    SEARCHING("Mencari papan"),
    TRACKING("Menyesuaikan"),
    LOCKED("Terkunci"),
    HOLDING("Menahan posisi"),
    MANUAL("Manual")
}

data class RoiTrackingDecision(
    val status: RoiTrackingStatus,
    val roi: NormalizedRoi,
    val rows: Int,
    val cols: Int,
    val confidence: Int,
    val reason: String,
    val roiShiftedSignificantly: Boolean,
    val shouldClearRecommendations: Boolean,
    val shouldPersist: Boolean
)

/**
 * Multi-frame temporal ROI tracker with:
 * - 2-frame confirmation before locking or accepting large jumps.
 * - EMA smoothing for gentle board drift without jitter.
 * - Anti-ping-pong hysteresis & cooldown against competing candidates.
 * - Short animation/popup HOLD tolerance before returning to SEARCHING and clearing stale arrows.
 * - Throttled persistence signal (only when LOCKED and meaningfully moved).
 */
class RoiTracker(
    initialRoi: NormalizedRoi = NormalizedRoi.DEFAULT_PORTRAIT,
    initialRows: Int = 7,
    initialCols: Int = 7
) {
    private var committedRoi: NormalizedRoi = initialRoi.clamped()
    private var lastPersistedRoi: NormalizedRoi = initialRoi.clamped()
    private var committedRows: Int = initialRows.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
    private var committedCols: Int = initialCols.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
    private var status: RoiTrackingStatus = RoiTrackingStatus.SEARCHING
    private var lastConfidence: Int = 0
    private var pendingRoi: NormalizedRoi? = null
    private var pendingRows: Int = 7
    private var pendingCols: Int = 7
    private var pendingConfidence: Int = 0
    private var pendingStreak: Int = 0
    private var missStreak: Int = 0
    private var lastLargeJumpTimeMs: Long = 0L
    private var lastPersistTimeMs: Long = 0L

    fun syncManualRoi(roi: NormalizedRoi, rows: Int = committedRows, cols: Int = committedCols) {
        committedRoi = roi.clamped()
        lastPersistedRoi = committedRoi
        committedRows = rows.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
        committedCols = cols.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
        pendingRoi = null
        pendingStreak = 0
        missStreak = 0
        status = RoiTrackingStatus.MANUAL
    }

    fun reset(initialRoi: NormalizedRoi = committedRoi) {
        committedRoi = initialRoi.clamped()
        pendingRoi = null
        pendingStreak = 0
        missStreak = 0
        lastConfidence = 0
        lastLargeJumpTimeMs = 0L
        status = RoiTrackingStatus.SEARCHING
    }

    fun observe(
        result: CalibrationResult,
        autoEnabled: Boolean,
        nowMs: Long,
        holdMissLimit: Int = 3,
        expectedRows: Int? = null,
        expectedCols: Int? = null
    ): RoiTrackingDecision {
        val targetR = expectedRows?.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
        val targetC = expectedCols?.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
        if (targetR != null && targetC != null) {
            committedRows = targetR
            committedCols = targetC
        }
        if (!autoEnabled) {
            status = RoiTrackingStatus.MANUAL
            return RoiTrackingDecision(
                status = RoiTrackingStatus.MANUAL,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = if (result.found) result.confidence else lastConfidence,
                reason = "Pelacakan otomatis dijeda (Manual)",
                roiShiftedSignificantly = false,
                shouldClearRecommendations = false,
                shouldPersist = false
            )
        }

        val candidateRoi = result.roi?.takeIf { it.isValid() }?.clamped()
        if (!result.found || candidateRoi == null) {
            pendingRoi = null
            pendingStreak = 0
            missStreak++

            return if (status == RoiTrackingStatus.LOCKED || status == RoiTrackingStatus.HOLDING || status == RoiTrackingStatus.TRACKING) {
                if (missStreak <= holdMissLimit.coerceAtLeast(3)) {
                    status = RoiTrackingStatus.HOLDING
                    RoiTrackingDecision(
                        status = status,
                        roi = committedRoi,
                        rows = committedRows,
                        cols = committedCols,
                        confidence = lastConfidence,
                        reason = "Tertutup sementara — menahan posisi",
                        roiShiftedSignificantly = false,
                        shouldClearRecommendations = false,
                        shouldPersist = false
                    )
                } else {
                    status = RoiTrackingStatus.SEARCHING
                    lastConfidence = 0
                    RoiTrackingDecision(
                        status = status,
                        roi = committedRoi,
                        rows = committedRows,
                        cols = committedCols,
                        confidence = 0,
                        reason = result.reason,
                        roiShiftedSignificantly = false,
                        shouldClearRecommendations = true,
                        shouldPersist = false
                    )
                }
            } else {
                status = RoiTrackingStatus.SEARCHING
                lastConfidence = result.confidence.coerceIn(0, 49)
                RoiTrackingDecision(
                    status = status,
                    roi = committedRoi,
                    rows = committedRows,
                    cols = committedCols,
                    confidence = lastConfidence,
                    reason = result.reason,
                    roiShiftedSignificantly = false,
                    shouldClearRecommendations = true,
                    shouldPersist = false
                )
            }
        }

        // Valid candidate found
        missStreak = 0
        val delta = candidateRoi.maxEdgeDelta(committedRoi)
        val prevCommitted = committedRoi

        // Case 1: Already locked and virtually identical -> absorb micro-jitter
        if (status == RoiTrackingStatus.LOCKED && delta <= 0.012f) {
            lastConfidence = maxOf(result.confidence, (lastConfidence * 0.7f + result.confidence * 0.3f).toInt())
            pendingRoi = null
            pendingStreak = 0
            return RoiTrackingDecision(
                status = RoiTrackingStatus.LOCKED,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = lastConfidence,
                reason = "Papan terkunci (${committedRows}×${committedCols})",
                roiShiftedSignificantly = false,
                shouldClearRecommendations = false,
                shouldPersist = false
            )
        }

        // Case 2: Already locked with small drift -> smooth EMA adjustment
        if ((status == RoiTrackingStatus.LOCKED || status == RoiTrackingStatus.HOLDING) && delta <= 0.055f) {
            committedRoi = committedRoi.lerpTo(candidateRoi, 0.42f)
            committedRows = targetR ?: result.estimatedRows.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
            committedCols = targetC ?: result.estimatedCols.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
            lastConfidence = result.confidence
            status = RoiTrackingStatus.LOCKED
            pendingRoi = null
            pendingStreak = 0
            val shifted = committedRoi.maxEdgeDelta(prevCommitted) > 0.030f
            val shouldPersist = shouldPersistNow(committedRoi, nowMs)
            return RoiTrackingDecision(
                status = status,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = lastConfidence,
                reason = "Papan terkunci (${committedRows}×${committedCols})",
                roiShiftedSignificantly = shifted,
                shouldClearRecommendations = false,
                shouldPersist = shouldPersist
            )
        }

        // Case 3: Initial lock OR large jump -> require 2 consistent frames + anti-ping-pong cooldown
        val inCooldown = status == RoiTrackingStatus.LOCKED && (nowMs - lastLargeJumpTimeMs) < 900L
        val scoreAdvantageOk = status != RoiTrackingStatus.LOCKED ||
            result.confidence >= (lastConfidence - 8) ||
            !inCooldown

        if (!scoreAdvantageOk) {
            return RoiTrackingDecision(
                status = RoiTrackingStatus.LOCKED,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = lastConfidence,
                reason = "Papan terkunci (${committedRows}×${committedCols})",
                roiShiftedSignificantly = false,
                shouldClearRecommendations = false,
                shouldPersist = false
            )
        }

        val prevPending = pendingRoi
        if (prevPending != null && AutoBoardCalibrator.isRoughlyConsistent(prevPending, candidateRoi, tol = 0.045f)) {
            pendingStreak++
            pendingRoi = prevPending.lerpTo(candidateRoi, 0.55f)
            pendingRows = targetR ?: result.estimatedRows.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
            pendingCols = targetC ?: result.estimatedCols.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
            pendingConfidence = maxOf(pendingConfidence, result.confidence)
        } else {
            pendingRoi = candidateRoi
            pendingRows = targetR ?: result.estimatedRows.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
            pendingCols = targetC ?: result.estimatedCols.coerceIn(MIN_GRID_DIM, MAX_GRID_DIM)
            pendingConfidence = result.confidence
            pendingStreak = 1
        }

        val neededStreak = if (inCooldown) 3 else 2
        return if (pendingStreak >= neededStreak) {
            val target = pendingRoi ?: candidateRoi
            val shifted = target.maxEdgeDelta(prevCommitted) > 0.030f
            committedRoi = target.clamped()
            committedRows = targetR ?: pendingRows
            committedCols = targetC ?: pendingCols
            lastConfidence = pendingConfidence
            lastLargeJumpTimeMs = nowMs
            pendingRoi = null
            pendingStreak = 0
            status = RoiTrackingStatus.LOCKED
            val shouldPersist = shouldPersistNow(committedRoi, nowMs)
            RoiTrackingDecision(
                status = RoiTrackingStatus.LOCKED,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = lastConfidence,
                reason = "Papan terkunci (${committedRows}×${committedCols})",
                roiShiftedSignificantly = shifted,
                shouldClearRecommendations = false,
                shouldPersist = shouldPersist
            )
        } else {
            status = RoiTrackingStatus.TRACKING
            RoiTrackingDecision(
                status = RoiTrackingStatus.TRACKING,
                roi = committedRoi,
                rows = committedRows,
                cols = committedCols,
                confidence = result.confidence,
                reason = "Menyesuaikan posisi papan...",
                roiShiftedSignificantly = false,
                shouldClearRecommendations = false,
                shouldPersist = false
            )
        }
    }

    private fun shouldPersistNow(candidate: NormalizedRoi, nowMs: Long): Boolean {
        val movedEnough = candidate.maxEdgeDelta(lastPersistedRoi) > 0.015f
        val cooldownDone = lastPersistTimeMs == 0L || (nowMs - lastPersistTimeMs) >= 3_000L
        return if (movedEnough && cooldownDone) {
            lastPersistedRoi = candidate
            lastPersistTimeMs = nowMs
            true
        } else {
            false
        }
    }

    companion object {
        const val MIN_GRID_DIM = 6
        const val MAX_GRID_DIM = 9
    }
}
