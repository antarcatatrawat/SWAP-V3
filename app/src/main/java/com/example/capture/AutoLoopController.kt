package com.example.capture

import com.example.model.AutoLoopState
import com.example.model.AutoLoopStopReason
import com.example.model.BoardStabilityThresholds
import com.example.model.HapticCue
import com.example.model.MoveSource
import com.example.vision.ModeClassification

data class AutoLoopSnapshot(
    val state: AutoLoopState = AutoLoopState.IDLE,
    val markerVisible: Boolean = false,
    val clearRecommendations: Boolean = false,
    val isNonGameHidden: Boolean = false,
    val boosterActivationsThisTurn: Int = 0,
    val boosterActivationsThisRound: Int = 0,
    val isNewMatchDetected: Boolean = false,
    val stopReason: AutoLoopStopReason? = null,
    val statusMessage: String = "Siap",
    val pendingHapticCue: HapticCue? = null
)

/**
 * Deterministic state machine governing live capture lifecycle, overlay visibility,
 * non-game auto-hide hysteresis, opponent-turn gating, booster activation counting,
 * stale-evaluation rejection, and one-shot haptic cues.
 */
class AutoLoopController(
    private val nonGameHideThreshold: Int = 3
) {
    private var snap = AutoLoopSnapshot()
    private var nonGameStreak = 0
    private var wasOpponentTurn = false
    private var wasBoosterReady: Boolean? = null
    private var lastObservedScore = 0
    private var lastObservedMoves: Int? = null
    private var lastMoveCueActive = false
    private var shownBoardSignature: Long? = null
    private var pendingEvalSignature: Long? = null
    private var latestObservedSignature: Long? = null
    private var consecutiveScoreResetCount: Int = 0
    private var preResetScoreBaseline: Int? = null
    private var lastSeenRoundForActivations: Int? = null

    internal data class Memento(
        val snap: AutoLoopSnapshot,
        val shownBoardSignature: Long?,
        val pendingEvalSignature: Long?
    )

    fun current(): AutoLoopSnapshot = snap

    internal fun captureMemento(): Memento = Memento(
        snap = snap,
        shownBoardSignature = shownBoardSignature,
        pendingEvalSignature = pendingEvalSignature
    )

    internal fun restoreMemento(memento: Memento) {
        snap = memento.snap
        shownBoardSignature = memento.shownBoardSignature
        pendingEvalSignature = memento.pendingEvalSignature
    }

    fun reset(): AutoLoopSnapshot {
        nonGameStreak = 0
        wasOpponentTurn = false
        wasBoosterReady = null
        lastObservedScore = 0
        lastObservedMoves = null
        lastMoveCueActive = false
        shownBoardSignature = null
        pendingEvalSignature = null
        latestObservedSignature = null
        consecutiveScoreResetCount = 0
        preResetScoreBaseline = null
        lastSeenRoundForActivations = null
        snap = AutoLoopSnapshot()
        return snap
    }

    fun startSession(): AutoLoopSnapshot {
        reset()
        snap = AutoLoopSnapshot(
            state = AutoLoopState.WAIT_CONSENT,
            markerVisible = false,
            clearRecommendations = false,
            statusMessage = AutoLoopState.WAIT_CONSENT.label
        )
        return snap
    }

    fun onConsentGranted(): AutoLoopSnapshot {
        snap = snap.copy(
            state = AutoLoopState.CALIBRATING,
            markerVisible = false,
            stopReason = null,
            statusMessage = AutoLoopState.CALIBRATING.label
        )
        return snap
    }

    fun onCleanExit(reason: AutoLoopStopReason): AutoLoopSnapshot {
        shownBoardSignature = null
        pendingEvalSignature = null
        latestObservedSignature = null
        snap = snap.copy(
            state = AutoLoopState.IDLE,
            markerVisible = false,
            clearRecommendations = true,
            stopReason = reason,
            statusMessage = reason.label
        )
        return snap
    }

    fun onRoiCalibrated(isLobbyScreen: Boolean): AutoLoopSnapshot {
        if (isLobbyScreen) {
            shownBoardSignature = null
            pendingEvalSignature = null
        }
        snap = snap.copy(
            state = AutoLoopState.LOCK_CONTEXT,
            markerVisible = false,
            clearRecommendations = isLobbyScreen,
            statusMessage = if (isLobbyScreen) "Lobi terdeteksi" else AutoLoopState.LOCK_CONTEXT.label
        )
        return snap
    }

    fun onContextLocked(
        classification: ModeClassification,
        autoSwitched: Boolean = false
    ): AutoLoopSnapshot {
        if (autoSwitched) {
            shownBoardSignature = null
            pendingEvalSignature = null
            snap = snap.copy(
                state = AutoLoopState.WAIT_TURN,
                markerVisible = false,
                clearRecommendations = true,
                statusMessage = "Mode: ${classification.displayName}"
            )
            return snap
        }
        if (snap.state == AutoLoopState.SHOW_RECOMMENDATION && !snap.isNonGameHidden) {
            snap = snap.copy(
                markerVisible = true,
                clearRecommendations = false
            )
            return snap
        }
        val nextState = if (snap.state == AutoLoopState.IDLE || snap.state == AutoLoopState.WAIT_CONSENT) {
            snap.state
        } else {
            AutoLoopState.WAIT_TURN
        }
        snap = snap.copy(
            state = nextState,
            markerVisible = false,
            clearRecommendations = false,
            statusMessage = "Mode: ${classification.displayName}"
        )
        return snap
    }

    @Suppress("UNUSED_PARAMETER")
    fun onLobbyDetected(autoSwitchAllowed: Boolean): AutoLoopSnapshot {
        shownBoardSignature = null
        pendingEvalSignature = null
        latestObservedSignature = null
        wasOpponentTurn = false
        wasBoosterReady = null
        lastObservedScore = 0
        lastObservedMoves = null
        lastMoveCueActive = false
        consecutiveScoreResetCount = 0
        preResetScoreBaseline = null
        lastSeenRoundForActivations = null
        snap = snap.copy(
            state = AutoLoopState.WAIT_TURN,
            markerVisible = false,
            clearRecommendations = true,
            boosterActivationsThisTurn = 0,
            boosterActivationsThisRound = 0,
            isNewMatchDetected = false,
            statusMessage = "Lobi terdeteksi"
        )
        return snap
    }

    fun onBlockedOrDarkFrame(): AutoLoopSnapshot {
        shownBoardSignature = null
        pendingEvalSignature = null
        snap = snap.copy(
            state = AutoLoopState.WAIT_TURN,
            markerVisible = false,
            clearRecommendations = true,
            statusMessage = "Layar gelap / dilindungi"
        )
        return snap
    }

    fun onFrameGameVisibility(isGameLike: Boolean, autoHideEnabled: Boolean): AutoLoopSnapshot {
        if (!autoHideEnabled || isGameLike) {
            nonGameStreak = 0
            if (snap.isNonGameHidden) {
                snap = snap.copy(
                    isNonGameHidden = false,
                    statusMessage = "Kembali ke game"
                )
            }
            return snap
        }
        nonGameStreak++
        val hidden = nonGameStreak >= nonGameHideThreshold.coerceAtLeast(1)
        if (hidden) {
            shownBoardSignature = null
            pendingEvalSignature = null
            snap = snap.copy(
                isNonGameHidden = true,
                markerVisible = false,
                clearRecommendations = true,
                statusMessage = "Di luar game — penanda disembunyikan"
            )
        }
        return snap
    }

    @Suppress("UNUSED_PARAMETER")
    fun onHudUpdated(
        movesRemaining: Int?,
        currentScore: Int,
        boosterReady: Boolean?,
        unknownRatio: Float,
        nowMs: Long = 0L,
        currentRound: Int? = null
    ): AutoLoopSnapshot {
        val newMatch = isNewMatchTransition(movesRemaining, currentScore, allowScoreResetIncrement = true)
        val roundAdvanced = !newMatch && currentRound != null &&
            lastSeenRoundForActivations != null && currentRound > lastSeenRoundForActivations!!
        if (newMatch) {
            lastSeenRoundForActivations = currentRound
        } else if (currentRound != null && (lastSeenRoundForActivations == null || currentRound > lastSeenRoundForActivations!!)) {
            lastSeenRoundForActivations = currentRound
        }
        var activations = if (newMatch) 0 else snap.boosterActivationsThisTurn
        var roundActivations = if (newMatch || roundAdvanced) 0 else snap.boosterActivationsThisRound
        var cue = snap.pendingHapticCue

        if (newMatch) {
            shownBoardSignature = null
            pendingEvalSignature = null
            lastMoveCueActive = false
            consecutiveScoreResetCount = 0
            preResetScoreBaseline = null
        }

        if (!newMatch && !wasOpponentTurn) {
            if (wasBoosterReady == true && boosterReady == false) {
                activations++
                roundActivations++
            } else if (wasBoosterReady == false && boosterReady == true && cue == null) {
                cue = HapticCue.BOOSTER_READY
            }
        }
        if (boosterReady != null) {
            wasBoosterReady = boosterReady
        }

        if (movesRemaining == 1 && !lastMoveCueActive) {
            lastMoveCueActive = true
            if (cue == null) cue = HapticCue.LAST_MOVE
        } else if (movesRemaining != null && movesRemaining != 1) {
            lastMoveCueActive = false
        }

        if (movesRemaining != null) lastObservedMoves = movesRemaining
        if (preResetScoreBaseline == null || newMatch) {
            lastObservedScore = currentScore
        }

        val shouldClear = snap.clearRecommendations || movesRemaining == 0
        snap = snap.copy(
            markerVisible = if (movesRemaining == 0) false else snap.markerVisible,
            clearRecommendations = shouldClear,
            boosterActivationsThisTurn = activations,
            boosterActivationsThisRound = roundActivations,
            isNewMatchDetected = newMatch,
            pendingHapticCue = cue
        )
        return snap
    }

    @Suppress("UNUSED_PARAMETER")
    fun onFrameEvaluatedReadiness(
        boardSignature: Long,
        unknownRatio: Float,
        isBoardStable: Boolean,
        isOpponentTurn: Boolean,
        isPaused: Boolean,
        movesRemaining: Int?,
        currentScore: Int,
        boosterReady: Boolean?,
        nowMs: Long = 0L,
        stabilizingReason: String? = null,
        currentRound: Int? = null
    ): AutoLoopSnapshot {
        latestObservedSignature = boardSignature
        val newMatch = isNewMatchTransition(movesRemaining, currentScore, allowScoreResetIncrement = false)
        val roundAdvanced = !newMatch && currentRound != null &&
            lastSeenRoundForActivations != null && currentRound > lastSeenRoundForActivations!!
        if (newMatch) {
            lastSeenRoundForActivations = currentRound
        } else if (currentRound != null && (lastSeenRoundForActivations == null || currentRound > lastSeenRoundForActivations!!)) {
            lastSeenRoundForActivations = currentRound
        }
        var activations = if (newMatch) 0 else snap.boosterActivationsThisTurn
        var roundActivations = if (newMatch || roundAdvanced) 0 else snap.boosterActivationsThisRound
        var cue = snap.pendingHapticCue

        if (newMatch) {
            shownBoardSignature = null
            pendingEvalSignature = null
            lastMoveCueActive = false
            consecutiveScoreResetCount = 0
            preResetScoreBaseline = null
        }

        if (isOpponentTurn) {
            wasOpponentTurn = true
            activations = 0
            shownBoardSignature = null
            pendingEvalSignature = null
            if (boosterReady != null) wasBoosterReady = boosterReady
            if (movesRemaining != null) lastObservedMoves = movesRemaining
            if (preResetScoreBaseline == null || newMatch) {
                lastObservedScore = currentScore
            }
            snap = snap.copy(
                state = AutoLoopState.WAIT_TURN,
                markerVisible = false,
                clearRecommendations = true,
                boosterActivationsThisTurn = 0,
                boosterActivationsThisRound = roundActivations,
                isNewMatchDetected = newMatch,
                pendingHapticCue = cue,
                statusMessage = "Giliran lawan"
            )
            return snap
        }

        if (wasOpponentTurn) {
            wasOpponentTurn = false
            if (cue == null) cue = HapticCue.TURN_READY
        }

        if (!newMatch && !isPaused) {
            if (wasBoosterReady == true && boosterReady == false) {
                activations++
                roundActivations++
            } else if (wasBoosterReady == false && boosterReady == true && cue == null) {
                cue = HapticCue.BOOSTER_READY
            }
        }
        if (boosterReady != null) {
            wasBoosterReady = boosterReady
        }

        if (movesRemaining == 1 && !lastMoveCueActive) {
            lastMoveCueActive = true
            if (cue == null) cue = HapticCue.LAST_MOVE
        } else if (movesRemaining != null && movesRemaining != 1) {
            lastMoveCueActive = false
        }

        if (movesRemaining != null) lastObservedMoves = movesRemaining
        if (preResetScoreBaseline == null || newMatch) {
            lastObservedScore = currentScore
        }

        if (snap.isNonGameHidden) {
            shownBoardSignature = null
            pendingEvalSignature = null
            snap = snap.copy(
                state = AutoLoopState.WAIT_TURN,
                markerVisible = false,
                clearRecommendations = true,
                boosterActivationsThisTurn = activations,
                boosterActivationsThisRound = roundActivations,
                isNewMatchDetected = newMatch,
                pendingHapticCue = cue,
                statusMessage = "Di luar game — penanda disembunyikan"
            )
            return snap
        }

        if (isPaused) {
            snap = snap.copy(
                state = AutoLoopState.WAIT_TURN,
                markerVisible = false,
                clearRecommendations = false,
                boosterActivationsThisTurn = activations,
                boosterActivationsThisRound = roundActivations,
                isNewMatchDetected = newMatch,
                pendingHapticCue = cue,
                statusMessage = "Dijeda"
            )
            return snap
        }

        if (movesRemaining == 0) {
            shownBoardSignature = null
            pendingEvalSignature = null
            snap = snap.copy(
                state = AutoLoopState.WAIT_TURN,
                markerVisible = false,
                clearRecommendations = true,
                boosterActivationsThisTurn = activations,
                boosterActivationsThisRound = roundActivations,
                isNewMatchDetected = newMatch,
                pendingHapticCue = cue,
                statusMessage = "0 langkah — Game Over"
            )
            return snap
        }

        val boardChangedAfterShown = snap.state == AutoLoopState.SHOW_RECOMMENDATION &&
            shownBoardSignature != null &&
            boardSignature != shownBoardSignature

        if (boardChangedAfterShown) {
            shownBoardSignature = null
            pendingEvalSignature = null
            snap = snap.copy(
                state = AutoLoopState.WAIT_BOARD_CHANGE,
                markerVisible = false,
                clearRecommendations = true,
                boosterActivationsThisTurn = activations,
                boosterActivationsThisRound = roundActivations,
                isNewMatchDetected = newMatch,
                pendingHapticCue = cue,
                statusMessage = "Papan berubah — menunggu stabil"
            )
            return snap
        }

        if (snap.state == AutoLoopState.SHOW_RECOMMENDATION &&
            shownBoardSignature == boardSignature &&
            isBoardStable &&
            unknownRatio <= BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO
        ) {
            snap = snap.copy(
                markerVisible = true,
                clearRecommendations = false,
                boosterActivationsThisTurn = activations,
                boosterActivationsThisRound = roundActivations,
                isNewMatchDetected = newMatch,
                pendingHapticCue = cue
            )
            return snap
        }

        if (!isBoardStable || unknownRatio > BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO) {
            pendingEvalSignature = null
            val waitMsg = stabilizingReason?.takeIf { it.isNotBlank() }
                ?: if (unknownRatio > BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO) {
                    "Terlalu banyak sel belum yakin — menunggu papan jelas..."
                } else {
                    "Menunggu papan stabil..."
                }
            snap = snap.copy(
                state = AutoLoopState.WAIT_BOARD_CHANGE,
                markerVisible = false,
                clearRecommendations = true,
                boosterActivationsThisTurn = activations,
                boosterActivationsThisRound = roundActivations,
                isNewMatchDetected = newMatch,
                pendingHapticCue = cue,
                statusMessage = waitMsg
            )
            return snap
        }

        pendingEvalSignature = boardSignature
        snap = snap.copy(
            state = AutoLoopState.EVALUATE,
            markerVisible = false,
            clearRecommendations = false,
            boosterActivationsThisTurn = activations,
            boosterActivationsThisRound = roundActivations,
            isNewMatchDetected = newMatch,
            pendingHapticCue = cue,
            statusMessage = "Menghitung langkah..."
        )
        return snap
    }

    @Suppress("UNUSED_PARAMETER")
    fun onRecommendationReady(
        boardSignature: Long,
        primarySwapLabel: String,
        expectedPoints: Int,
        elapsedMs: Long,
        movesSource: MoveSource,
        unknownRatio: Float,
        movesRemaining: Int?,
        degradedReason: String? = null
    ): AutoLoopSnapshot {
        val matchesLatest = latestObservedSignature == null || boardSignature == latestObservedSignature
        val matchesPending = pendingEvalSignature != null && boardSignature == pendingEvalSignature
        if (!matchesLatest || !matchesPending) {
            snap = snap.copy(
                state = AutoLoopState.WAIT_BOARD_CHANGE,
                markerVisible = false,
                clearRecommendations = true,
                isNewMatchDetected = false,
                statusMessage = if (pendingEvalSignature == null) {
                    "Menunggu papan stabil..."
                } else {
                    "Saran lama diabaikan"
                }
            )
            return snap
        }

        if (unknownRatio > BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO) {
            pendingEvalSignature = null
            snap = snap.copy(
                state = AutoLoopState.WAIT_BOARD_CHANGE,
                markerVisible = false,
                clearRecommendations = true,
                isNewMatchDetected = false,
                statusMessage = "Terlalu banyak sel belum yakin — menunggu papan jelas..."
            )
            return snap
        }

        if (snap.isNonGameHidden || wasOpponentTurn || movesRemaining == 0) {
            snap = snap.copy(
                state = AutoLoopState.WAIT_TURN,
                markerVisible = false,
                clearRecommendations = true,
                isNewMatchDetected = false
            )
            return snap
        }

        shownBoardSignature = boardSignature
        snap = snap.copy(
            state = AutoLoopState.SHOW_RECOMMENDATION,
            markerVisible = true,
            clearRecommendations = false,
            isNewMatchDetected = false,
            statusMessage = "$primarySwapLabel (${elapsedMs}ms)"
        )
        return snap
    }

    fun consumeHapticCue(): HapticCue? {
        val cue = snap.pendingHapticCue
        if (cue != null) {
            snap = snap.copy(pendingHapticCue = null)
        }
        return cue
    }

    private fun isNewMatchTransition(
        movesRemaining: Int?,
        currentScore: Int,
        allowScoreResetIncrement: Boolean
    ): Boolean {
        val baseline = preResetScoreBaseline ?: lastObservedScore
        val isScoreDrop = baseline >= 100 && currentScore < baseline / 3
        val isSuffixClip = isScoreDrop && currentScore >= 50 &&
            baseline.toString().endsWith(currentScore.toString())
        val requiredConfirmCount = if (isSuffixClip) 3 else 2
        val scoreResetConfirmed: Boolean
        if (isScoreDrop) {
            if (preResetScoreBaseline == null) {
                preResetScoreBaseline = baseline
            }
            if (allowScoreResetIncrement) {
                consecutiveScoreResetCount++
            }
            scoreResetConfirmed = consecutiveScoreResetCount >= requiredConfirmCount
        } else {
            consecutiveScoreResetCount = 0
            preResetScoreBaseline = null
            scoreResetConfirmed = false
        }

        val prevMoves = lastObservedMoves
        val movesRefilledFromZero = movesRemaining != null &&
            prevMoves != null &&
            prevMoves <= 2 &&
            movesRemaining >= prevMoves + 3 &&
            currentScore <= 40
        return scoreResetConfirmed || movesRefilledFromZero
    }
}
