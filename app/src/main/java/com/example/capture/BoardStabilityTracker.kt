package com.example.capture

import com.example.engine.MoveRecommendation
import com.example.model.BoardStabilityThresholds
import com.example.model.BoardState
import com.example.vision.ColorProfileKind

/**
 * Guards against animation frames, lobby screens, FLAG_SECURE black frames,
 * and mid-match color profile flicker. Also handles hysteresis for the #1 overlay arrow.
 */
class BoardStabilityTracker {
    private var lastBoard: BoardState? = null
    private var lastStructuralSignature: Long? = null
    private var lastUnknownRatio: Float = 0f
    private var stableStreak: Int = 0
    private var darkFrameStreak: Int = 0
    private var lobbyStreak: Int = 0
    private var pendingProfile: ColorProfileKind? = null
    private var pendingProfileStreak: Int = 0
    private var committedProfile: ColorProfileKind = ColorProfileKind.NORMAL

    fun observeFrame(
        board: BoardState,
        isVeryDarkFrame: Boolean,
        detectedProfile: ColorProfileKind,
        profileMargin: Float
    ): FrameStabilityDecision {
        if (isVeryDarkFrame) {
            darkFrameStreak++
            stableStreak = 0
            return FrameStabilityDecision(
                isStable = false,
                isBlockedOrBlack = darkFrameStreak >= 2,
                isLobbyOrMenu = false,
                shouldAutoUnlockManualLocks = false,
                profileToUse = committedProfile,
                reason = if (darkFrameStreak >= 2) {
                    "Layar gelap / dilindungi"
                } else {
                    "Layar berkedip gelap — menunggu pulih..."
                },
                structuralDiff = Int.MAX_VALUE,
                unknownJump = 1f
            )
        }
        darkFrameStreak = 0

        val unknownRatio = board.unknownRatio()
        if (unknownRatio > BoardStabilityThresholds.MAX_READABLE_UNKNOWN_RATIO) {
            stableStreak = 0
            if (unknownRatio > BoardStabilityThresholds.LOBBY_UNKNOWN_RATIO) {
                lobbyStreak++
            } else {
                lobbyStreak = 0
            }
            lastBoard = board
            lastStructuralSignature = board.structuralSignature()
            val jump = (unknownRatio - lastUnknownRatio).coerceAtLeast(0f)
            lastUnknownRatio = unknownRatio
            return FrameStabilityDecision(
                isStable = false,
                isBlockedOrBlack = false,
                isLobbyOrMenu = lobbyStreak >= 2,
                shouldAutoUnlockManualLocks = lobbyStreak == 4,
                profileToUse = committedProfile,
                reason = if (lobbyStreak >= 2) {
                    "Lobi / menu terdeteksi"
                } else {
                    "Terlalu banyak sel belum yakin — menunggu papan jelas..."
                },
                structuralDiff = Int.MAX_VALUE,
                unknownJump = jump
            )
        }
        lobbyStreak = 0

        // 2-frame profile hysteresis prevents Normal <-> Assist oscillation
        var profileFlipped = false
        if (detectedProfile != committedProfile && profileMargin >= 0.045f) {
            if (pendingProfile == detectedProfile) {
                pendingProfileStreak++
                if (pendingProfileStreak >= 2) {
                    committedProfile = detectedProfile
                    pendingProfile = null
                    pendingProfileStreak = 0
                    profileFlipped = true
                }
            } else {
                pendingProfile = detectedProfile
                pendingProfileStreak = 1
            }
        } else {
            pendingProfile = null
            pendingProfileStreak = 0
        }

        val sig = board.structuralSignature()
        val prevBoard = lastBoard
        val structuralDiff = prevBoard?.structuralDifferenceCount(board) ?: Int.MAX_VALUE
        val unknownJump = (unknownRatio - lastUnknownRatio).coerceAtLeast(0f)
        val isLikelySwap = prevBoard != null && board.isLikelySwapTransition(prevBoard)
        val shimmerTol = if (unknownRatio <= BoardStabilityThresholds.MAX_SHIMMER_UNKNOWN_RATIO) {
            BoardStabilityThresholds.SHIMMER_DIFF_TOLERANCE
        } else {
            1
        }
        val isConsistent = !profileFlipped && (
            sig == lastStructuralSignature ||
                (prevBoard != null &&
                    !isLikelySwap &&
                    unknownJump < BoardStabilityThresholds.MAX_SHIMMER_UNKNOWN_JUMP &&
                    structuralDiff <= shimmerTol)
            )

        if (profileFlipped) {
            stableStreak = 0
        } else if (isConsistent) {
            stableStreak++
        } else {
            stableStreak = 1
        }
        lastBoard = board
        lastStructuralSignature = sig
        lastUnknownRatio = unknownRatio

        val isStable = stableStreak >= 2
        val reason = when {
            isStable -> "Papan stabil"
            profileFlipped -> "Profil warna berubah — menstabilkan papan..."
            prevBoard == null -> "Menunggu papan stabil..."
            isLikelySwap || structuralDiff > shimmerTol || unknownJump >= BoardStabilityThresholds.MAX_SHIMMER_UNKNOWN_JUMP ->
                "Animasi papan berlangsung — menunggu stabil..."
            else -> "Menunggu papan stabil..."
        }

        return FrameStabilityDecision(
            isStable = isStable,
            isBlockedOrBlack = false,
            isLobbyOrMenu = false,
            shouldAutoUnlockManualLocks = false,
            profileToUse = committedProfile,
            reason = reason,
            structuralDiff = structuralDiff,
            unknownJump = unknownJump,
            isLikelySwap = isLikelySwap,
            profileFlipped = profileFlipped
        )
    }

    fun reset() {
        lastBoard = null
        lastStructuralSignature = null
        lastUnknownRatio = 0f
        stableStreak = 0
        darkFrameStreak = 0
        lobbyStreak = 0
        pendingProfile = null
        pendingProfileStreak = 0
    }
}

data class FrameStabilityDecision(
    val isStable: Boolean,
    val isBlockedOrBlack: Boolean,
    val isLobbyOrMenu: Boolean,
    val shouldAutoUnlockManualLocks: Boolean,
    val profileToUse: ColorProfileKind,
    val reason: String = if (isStable) "Papan stabil" else "Menunggu papan stabil...",
    val structuralDiff: Int = 0,
    val unknownJump: Float = 0f,
    val isLikelySwap: Boolean = false,
    val profileFlipped: Boolean = false
)

/**
 * Hysteresis stabilizer so the #1 overlay marker never flickers between
 * nearly-equal utility candidates across frames.
 */
class OverlayRecommendationStabilizer {
    private var lastBoardSig: Long? = null
    private var lastBest: MoveRecommendation? = null

    fun stabilize(boardSig: Long, ranked: List<MoveRecommendation>): MoveRecommendation? {
        val fresh = ranked.firstOrNull() ?: return null
        val prev = lastBest
        if (boardSig == lastBoardSig && prev != null) {
            val prevInFresh = ranked.firstOrNull { it.swap.canonical() == prev.swap.canonical() }
            if (prevInFresh != null &&
                prevInFresh.priorityTier == fresh.priorityTier &&
                (fresh.utilityScore - prevInFresh.utilityScore) < 3.0
            ) {
                lastBest = prevInFresh
                return prevInFresh
            }
        }
        lastBoardSig = boardSig
        lastBest = fresh
        return fresh
    }

    fun reset() {
        lastBoardSig = null
        lastBest = null
    }
}
