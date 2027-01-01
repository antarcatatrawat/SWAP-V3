package com.example.vision

import com.example.model.HudLocks
import com.example.model.MoveSource

/**
 * Pure Kotlin multi-locale HUD OCR parser (supports "1.250", "1,250", "450/1200",
 * timer "0:42", opponent score, HP, rounds, and fallback move counts) plus
 * a 2-of-3 frame anti-flicker smoother honoring manual [HudLocks].
 */
data class HudSnapshot(
    val currentScore: Int? = null,
    val targetScore: Int? = null,
    val movesRemaining: Int? = null,
    val movesSource: MoveSource = MoveSource.OCR,
    val timerSeconds: Int? = null,
    val opponentScore: Int? = null,
    val playerHp: Int? = null,
    val opponentHp: Int? = null,
    val currentRound: Int? = null,
    val totalRounds: Int? = null,
    val rawTextPreview: String = ""
) {
    fun isEmpty(): Boolean =
        currentScore == null && targetScore == null && movesRemaining == null &&
            timerSeconds == null && opponentScore == null && playerHp == null &&
            currentRound == null
}

data class BoosterChargeReading(
    val current: Int,
    val target: Int
) {
    val isReady: Boolean get() = current >= target
}

object HudOcrParser {

    private val scoreTargetRegex = Regex("""([0-9Oo|lI]{1,3}(?:[., ][0-9Oo|lISBGZ]{3})*|[0-9Oo|lISBGZ]{1,7})\s*/\s*([0-9Oo|lISBGZ]{1,3}(?:[., ][0-9Oo|lISBGZ]{3})*|[0-9Oo|lISBGZ]{1,7})""")
    private val timerRegex = Regex("""\b(\d{1,2})\s*:\s*([0-5]\d)\b""")
    private val timeLeftRegex = Regex("""(?i)\b(?:time\s*left|waktu\s*sisa|sisa\s*waktu)\s*[:\-]?\s*([0-9Oo|lISBGZ]{1,3})\b""")
    private val roundRegex = Regex("""(?i)\b(?:round|ronde|rd)\s*([0-9Oo|lISBGZ]{1,2})\s*(?:/|of|dari)\s*([0-9Oo|lISBGZ]{1,2})\b""")
    private val movesLabelRegex = Regex("""(?i)\b(?:moves?(?:\s*left)?|langkah(?:\s*sisa)?|sisa(?:\s*langkah)?)\s*[:\-]?\s*([0-9Oo|lISBGZ]{1,2})\b|\b([0-9Oo|lISBGZ]{1,2})\s*(?:moves?|langkah|left)\b""")
    private val hpLabelRegex = Regex("""(?i)\bhp\s*[:\-]?\s*(\d{1,4})\b""")
    private val standaloneNumberRegex = Regex("""\b\d{1,3}(?:[.,]\d{3})+\b|\b\d{1,6}\b""")
    private val soloSpaceNumberRegex = Regex("""\b\d{1,3}(?:[., ]\d{3})+\b|\b\d{1,6}\b""")
    private val pvpNoiseRegex = Regex(
        """(?i)\b(?:top\s*\d+|rank\s*#?\d+|\d+\s*wins?|lv\.?\s*\d+|level\s*\d+|x\s*\d+)\b|\b\d+\s*=\s*[a-z]+\b|\b\d{1,2}\s*:\s*[0-5]\d\b"""
    )

    fun parse(
        rawText: String,
        isPvP: Boolean = false,
        isHpMode: Boolean = false,
        allowSingleDigitScore: Boolean = false
    ): HudSnapshot {
        if (rawText.isBlank()) return HudSnapshot()
        val flatText = rawText.replace('\n', ' ').trim()

        var score: Int? = null
        var target: Int? = null
        var timerSec: Int? = null
        var opponentScore: Int? = null
        var playerHp: Int? = null
        var opponentHp: Int? = null
        var curRound: Int? = null
        var totRounds: Int? = null
        var moves: Int? = null

        // 1. Round "Round 2/5" (extract & strip so it never leaks into scoreTargetRegex)
        var workingText = flatText
        roundRegex.find(workingText)?.let { m ->
            curRound = parseLocaleInt(m.groupValues[1])
            totRounds = parseLocaleInt(m.groupValues[2])
            workingText = workingText.replace(roundRegex, " ")
        }

        // 2. Timer "0:42" OR Match Masters "Time Left: 102"
        var textWithoutTimer = workingText
        var consumedTimerByStrip = false
        timerRegex.find(workingText)?.let { m ->
            val mins = m.groupValues[1].toIntOrNull() ?: 0
            val secs = m.groupValues[2].toIntOrNull() ?: 0
            val total = mins * 60 + secs
            if (total in 0..600) {
                timerSec = total
                textWithoutTimer = textWithoutTimer.replace(timerRegex, " ")
                consumedTimerByStrip = true
            }
        }
        timeLeftRegex.find(textWithoutTimer)?.let { m ->
            val secs = parseLocaleInt(m.groupValues[1])
            if (secs != null && secs in 0..600) {
                timerSec = secs
                textWithoutTimer = textWithoutTimer.replace(timeLeftRegex, " ")
                consumedTimerByStrip = true
            }
        }

        // 3. Fraction "450/1200" or HP "180/300" — strictly ignore booster charge bars like "0/7", "3/7", "7/7"
        val fractionMatches = scoreTargetRegex.findAll(textWithoutTimer).toList()
        if (fractionMatches.isNotEmpty()) {
            val validScoreFractions = mutableListOf<Pair<Int, Int>>()
            for (fm in fractionMatches) {
                val a = parseLocaleInt(fm.groupValues[1]) ?: continue
                val b = parseLocaleInt(fm.groupValues[2]) ?: continue
                if (isHpMode && b in 25..1500 && a in 0..b) {
                    validScoreFractions += a to b
                } else if (!isHpMode && b in 25..5_000_000 && a in 0..(b * 3)) {
                    validScoreFractions += a to b
                }
            }
            if (isHpMode && validScoreFractions.isNotEmpty()) {
                playerHp = validScoreFractions[0].first
                if (validScoreFractions.size >= 2) {
                    opponentHp = validScoreFractions[1].first
                }
            } else if (!isHpMode && validScoreFractions.isNotEmpty()) {
                score = validScoreFractions[0].first
                target = validScoreFractions[0].second
            }
            textWithoutTimer = textWithoutTimer.replace(scoreTargetRegex, " ")
        }

        // 4. Labeled moves fallback (uses textWithoutTimer so "Time Left: 102" never leaks into moves)
        var consumedMovesByStrip = false
        movesLabelRegex.find(textWithoutTimer)?.let { m ->
            val cand = parseLocaleInt(m.groupValues[1].ifEmpty { m.groupValues[2] })
            if (cand != null && cand in 0..45) {
                moves = cand
                textWithoutTimer = textWithoutTimer.replace(movesLabelRegex, " ")
                consumedMovesByStrip = true
            }
        }

        // 5. Explicit HP tags if not matched as fraction
        if (isHpMode && playerHp == null) {
            val hps = hpLabelRegex.findAll(textWithoutTimer).mapNotNull { it.groupValues[1].toIntOrNull() }.toList()
            if (hps.isNotEmpty()) playerHp = hps[0]
            if (hps.size >= 2) opponentHp = hps[1]
        }

        // 6. Clean noise (rank, legend, wins, levels, multipliers) before standalone fallback
        val cleanForScores = textWithoutTimer
            .replace(pvpNoiseRegex, " ")
            .replace(hpLabelRegex, " ")

        fun shouldExcludeResidual(n: Int): Boolean =
            (!consumedTimerByStrip && n == timerSec) || (!consumedMovesByStrip && n == moves)

        if (score == null && isPvP) {
            val rawNums = standaloneNumberRegex.findAll(cleanForScores)
                .mapNotNull { parseLocaleInt(it.value) }
                .filter { it in 0..2_000_000 && !shouldExcludeResidual(it) }
                .toList()
            val largeNums = if (allowSingleDigitScore) rawNums else rawNums.filter { it >= 10 || it == 0 }
            val chosen = if (largeNums.size >= 2) {
                largeNums
            } else if (allowSingleDigitScore) {
                rawNums
            } else {
                rawNums.filter { it >= 10 }
            }
            if (chosen.isNotEmpty()) score = chosen[0]
            if (chosen.size >= 2) opponentScore = chosen[1]
        } else if (score == null) {
            val minScore = if (allowSingleDigitScore) 0 else 10
            val regex = if (cleanForScores.contains(Regex("""\b\d{1,3} \d{3}\b"""))) {
                soloSpaceNumberRegex
            } else {
                standaloneNumberRegex
            }
            val largest = regex.findAll(cleanForScores)
                .mapNotNull { parseLocaleInt(it.value) }
                .filter { it in minScore..2_000_000 && !shouldExcludeResidual(it) }
                .maxOrNull()
            if (largest != null) score = largest
        }

        return HudSnapshot(
            currentScore = score,
            targetScore = target,
            movesRemaining = moves,
            movesSource = if (moves != null) MoveSource.OCR else MoveSource.SETUP,
            timerSeconds = timerSec,
            opponentScore = opponentScore,
            playerHp = playerHp,
            opponentHp = opponentHp,
            currentRound = curRound,
            totalRounds = totRounds,
            rawTextPreview = rawText.take(120)
        )
    }

    /**
     * Parses localized integer tokens such as "1.250", "1,250", "12,345", or "450".
     * Applies OCR digit lookalike fixes strictly inside numeric tokens.
     */
    fun parseLocaleInt(token: String): Int? {
        val rawTrimmed = token.trim()
        if (rawTrimmed.isEmpty()) return null
        val mapped = buildString(rawTrimmed.length) {
            for (ch in rawTrimmed) {
                append(
                    when (ch) {
                        'O', 'o' -> '0'
                        '|', 'l', 'I' -> '1'
                        'S' -> '5'
                        'B' -> '8'
                        'G' -> '6'
                        'Z' -> '2'
                        else -> ch
                    }
                )
            }
        }
        val cleaned = if (Regex("""^\d{1,3}( \d{3})+$""").matches(mapped)) {
            mapped.replace(" ", "")
        } else {
            mapped.replace(" ", "")
        }
        if (cleaned.isEmpty()) return null
        val digitsOnly = when {
            cleaned.contains('.') && cleaned.contains(',') -> cleaned.replace(".", "").replace(",", "")
            Regex("""^\d{1,3}(\.\d{3})+$""").matches(cleaned) -> cleaned.replace(".", "")
            Regex("""^\d{1,3}(,\d{3})+$""").matches(cleaned) -> cleaned.replace(",", "")
            else -> cleaned.filter { it.isDigit() }
        }
        return digitsOnly.toIntOrNull()
    }

    /**
     * Parses bottom-tray booster charge bars such as "4/7", "7/7", or "3/6".
     * Strictly scoped to denominator 2..14 so score targets (e.g., 450/1200) or
     * round labels are never mistaken for booster charge.
     */
    fun parseBoosterCharge(rawText: String): BoosterChargeReading? {
        if (rawText.isBlank()) return null
        val cleaned = rawText
            .replace(roundRegex, " ")
            .replace(timerRegex, " ")
        val candidates = scoreTargetRegex.findAll(cleaned).mapNotNull { fm ->
            val cur = parseLocaleInt(fm.groupValues[1]) ?: return@mapNotNull null
            val target = parseLocaleInt(fm.groupValues[2]) ?: return@mapNotNull null
            if (target in 2..14 && cur in 0..target) BoosterChargeReading(cur, target) else null
        }.toList()
        if (candidates.isEmpty()) return null
        // Prefer standard Match Masters booster charge targets (5..8) when multiple fractions appear
        return candidates.firstOrNull { it.target in 5..8 } ?: candidates.first()
    }
}

/**
 * 2-of-3 window majority smoother preventing OCR flicker while never overwriting
 * fields manually locked by the user.
 */
class HudOcrSmoother {
    private val scoreHistory = ArrayDeque<Int>()
    private val targetHistory = ArrayDeque<Int>()
    private val movesHistory = ArrayDeque<Int>()
    private val timerHistory = ArrayDeque<Int>()
    private val opponentScoreHistory = ArrayDeque<Int>()
    private val playerHpHistory = ArrayDeque<Int>()
    private val opponentHpHistory = ArrayDeque<Int>()
    private val roundHistory = ArrayDeque<Int>()
    private val totalRoundsHistory = ArrayDeque<Int>()

    private fun pushAndSmooth(
        queue: ArrayDeque<Int>,
        next: Int?,
        maxJumpRatio: Double? = null,
        allowMonotonicClimb: Boolean = false
    ): Int? {
        if (next == null) return majorityOf(queue)
        val prev = majorityOf(queue) ?: queue.lastOrNull()
        if (prev != null && maxJumpRatio != null && prev > 20) {
            val ratio = kotlin.math.abs(next - prev).toDouble() / prev.toDouble()
            if (ratio > maxJumpRatio) {
                // Only accept extreme jump once repeated at least twice
                val prevLast = queue.lastOrNull()
                queue.addLast(next)
                if (queue.size > 3) queue.removeFirst()
                return if (prevLast == next) next else prev
            }
        }
        queue.addLast(next)
        if (queue.size > 3) queue.removeFirst()
        if (allowMonotonicClimb && queue.size >= 3) {
            val a = queue.elementAt(queue.size - 3)
            val b = queue.elementAt(queue.size - 2)
            val c = queue.elementAt(queue.size - 1)
            val ratioOk = maxJumpRatio == null || b <= 20 || kotlin.math.abs(c - b).toDouble() / b <= maxJumpRatio
            if (a <= b && b < c && ratioOk) {
                return c
            }
        }
        majorityOf(queue)?.let { return it }
        return null
    }

    private fun majorityOf(queue: ArrayDeque<Int>): Int? {
        if (queue.isEmpty()) return null
        val counts = queue.groupingBy { it }.eachCount()
        val best = counts.maxByOrNull { it.value } ?: return null
        return if (best.value >= 2) best.key else null
    }

    fun smooth(raw: HudSnapshot, locks: HudLocks, pipsActive: Boolean): HudSnapshot {
        val smoothedScore = if (!locks.scoreLocked) {
            pushAndSmooth(scoreHistory, raw.currentScore, maxJumpRatio = 3.0, allowMonotonicClimb = true)
        } else null
        val smoothedTarget = if (!locks.targetLocked) pushAndSmooth(targetHistory, raw.targetScore, maxJumpRatio = 2.0) else null
        // PipReader takes strict priority over OCR moves whenever pips are active
        if (pipsActive) {
            movesHistory.clear()
        }
        val smoothedMoves = if (!locks.movesLocked && !pipsActive) pushAndSmooth(movesHistory, raw.movesRemaining) else null
        val smoothedTimer = if (!locks.timerLocked) raw.timerSeconds ?: majorityOf(timerHistory) else null
        if (!locks.timerLocked && raw.timerSeconds != null) {
            timerHistory.addLast(raw.timerSeconds)
            if (timerHistory.size > 3) timerHistory.removeFirst()
        }
        val smoothedOppScore = if (!locks.opponentScoreLocked) {
            pushAndSmooth(opponentScoreHistory, raw.opponentScore, maxJumpRatio = 3.0, allowMonotonicClimb = true)
        } else null
        val smoothedPlayerHp = if (!locks.hpLocked) pushAndSmooth(playerHpHistory, raw.playerHp) else null
        val smoothedOppHp = if (!locks.hpLocked) pushAndSmooth(opponentHpHistory, raw.opponentHp) else null
        val smoothedRound = pushAndSmooth(roundHistory, raw.currentRound)
        val smoothedTotalRounds = pushAndSmooth(totalRoundsHistory, raw.totalRounds) ?: majorityOf(totalRoundsHistory)

        return HudSnapshot(
            currentScore = smoothedScore,
            targetScore = smoothedTarget,
            movesRemaining = smoothedMoves,
            movesSource = if (smoothedMoves != null) MoveSource.OCR else MoveSource.SETUP,
            timerSeconds = smoothedTimer,
            opponentScore = smoothedOppScore,
            playerHp = smoothedPlayerHp,
            opponentHp = smoothedOppHp,
            currentRound = smoothedRound,
            totalRounds = smoothedTotalRounds,
            rawTextPreview = raw.rawTextPreview
        )
    }

    fun reset() {
        scoreHistory.clear()
        targetHistory.clear()
        movesHistory.clear()
        timerHistory.clear()
        opponentScoreHistory.clear()
        playerHpHistory.clear()
        opponentHpHistory.clear()
        roundHistory.clear()
        totalRoundsHistory.clear()
    }
}
