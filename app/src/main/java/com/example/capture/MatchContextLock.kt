package com.example.capture

import com.example.model.BoosterCatalog
import com.example.model.GameMode
import com.example.model.ModeConfidenceStatus
import com.example.model.ModifierId
import com.example.model.OfficialModeCatalog
import com.example.model.PerkCatalog
import com.example.vision.LoadoutDetection
import com.example.vision.ModeClassification
import kotlin.math.max

enum class MatchLockPhase {
    UNLOCKED,
    PROVISIONAL,
    HARD_LOCKED
}

data class MatchLockSnapshot(
    val phase: MatchLockPhase = MatchLockPhase.UNLOCKED,
    val lockTimestampMs: Long = 0L,
    val provisionalStartMs: Long = 0L,
    val lockedMode: GameMode? = null,
    val lockedOfficialModeId: String? = null,
    val lockedModeDisplayName: String? = null,
    val lockedModifiers: Set<ModifierId> = emptySet(),
    val lockedBoosterId: String? = null,
    val lockedPerk1Id: String? = null,
    val lockedPerk2Id: String? = null,
    val maxObservedDistinctColorsInMatch: Int = 0,
    val toastMessage: String? = null,
    val toastUntilMs: Long = 0L
) {
    val isHardLocked: Boolean get() = phase == MatchLockPhase.HARD_LOCKED
    val isModeFrozen: Boolean get() = phase == MatchLockPhase.HARD_LOCKED
    val isLoadoutFrozen: Boolean get() = phase == MatchLockPhase.HARD_LOCKED
}

data class MatchLockStepResult(
    val snapshot: MatchLockSnapshot,
    val effectiveModeClass: ModeClassification,
    val effectiveLoadout: LoadoutDetection,
    val didApplyModeChange: Boolean,
    val didApplyLoadoutChange: Boolean,
    val justLockedToast: String? = null,
    val toastUntilMs: Long = 0L
)

/**
 * Pure-JVM controller for Two-Phase Match Context Locking:
 *  - Lobby / Pre-Match: captures full Mode, Modifiers, Booster, and Perk 1+2 cleanly.
 *  - Provisional (~3.5s on mid-match start): strictly monotonic upgrades only; never flips between
 *    confident modes or overwrites already-identified Booster/Perk slots.
 *  - Hard Match Lock: freezes Mode, Modifiers, Booster ID, Perk 1 ID, and Perk 2 ID for the match,
 *    emitting a 3-second confirmation toast. Unlocks only on Lobby/New Match or user Unlock action.
 */
class MatchContextLockController(
    private val provisionalWindowMs: Long = 3_500L,
    private val toastDurationMs: Long = 3_000L
) {
    private var state = MatchLockSnapshot()
    private var hasLobbySnapshot = false
    private var boardSeenInCurrentMatch = false
    private var manualModePinned = false
    private var manualLoadoutPinned = false

    fun current(): MatchLockSnapshot = state

    fun resetForNewSession(
        initialMode: GameMode? = null,
        initialOfficialModeId: String? = null,
        initialModifiers: Set<ModifierId> = emptySet(),
        initialBoosterId: String? = null,
        initialPerk1Id: String? = null,
        initialPerk2Id: String? = null,
        isPinned: Boolean = false,
        isLoadoutPinned: Boolean = false,
        nowMs: Long = 0L
    ) {
        val entry = initialOfficialModeId?.let { OfficialModeCatalog.findById(it) }
            ?: initialMode?.let { OfficialModeCatalog.defaultEntryFor(it) }
        val m = initialMode ?: entry?.baseEngineMode
        val id = entry?.id ?: initialOfficialModeId
        val name = entry?.displayName ?: m?.displayName
        manualModePinned = isPinned && (m != null || id != null)
        manualLoadoutPinned = isLoadoutPinned
        val lockPhase = if (manualModePinned || manualLoadoutPinned) MatchLockPhase.HARD_LOCKED else MatchLockPhase.UNLOCKED
        state = MatchLockSnapshot(
            phase = lockPhase,
            lockTimestampMs = if (lockPhase == MatchLockPhase.HARD_LOCKED && nowMs > 0L) nowMs else 0L,
            lockedMode = if (manualModePinned) m else m,
            lockedOfficialModeId = id,
            lockedModeDisplayName = name,
            lockedModifiers = initialModifiers,
            lockedBoosterId = initialBoosterId,
            lockedPerk1Id = initialPerk1Id,
            lockedPerk2Id = initialPerk2Id
        )
        hasLobbySnapshot = manualModePinned
        boardSeenInCurrentMatch = false
    }

    fun syncManualPin(
        mode: GameMode?,
        officialModeId: String?,
        modifiers: Set<ModifierId>,
        boosterId: String?,
        perk1Id: String?,
        perk2Id: String?,
        pinMode: Boolean,
        pinLoadout: Boolean,
        nowMs: Long = 0L
    ): MatchLockSnapshot {
        manualModePinned = pinMode
        manualLoadoutPinned = pinLoadout
        val entry = officialModeId?.let { OfficialModeCatalog.findById(it) }
            ?: mode?.let { OfficialModeCatalog.defaultEntryFor(it) }
        val resolvedMode = mode ?: entry?.baseEngineMode
        val resolvedId = entry?.id ?: officialModeId
        val resolvedName = entry?.displayName ?: resolvedMode?.displayName
        val nextPhase = when {
            pinMode || pinLoadout -> MatchLockPhase.HARD_LOCKED
            else -> MatchLockPhase.UNLOCKED
        }
        state = state.copy(
            phase = nextPhase,
            lockTimestampMs = if (nextPhase == MatchLockPhase.HARD_LOCKED && nowMs > 0L) nowMs else 0L,
            lockedMode = if (pinMode) resolvedMode else null,
            lockedOfficialModeId = if (pinMode) resolvedId else null,
            lockedModeDisplayName = if (pinMode) resolvedName else null,
            lockedModifiers = if (pinMode) modifiers else emptySet(),
            lockedBoosterId = if (pinLoadout) boosterId else null,
            lockedPerk1Id = if (pinLoadout) perk1Id else null,
            lockedPerk2Id = if (pinLoadout) perk2Id else null
        )
        if (pinMode) hasLobbySnapshot = true
        return state
    }

    fun unlockForRescan(): MatchLockSnapshot {
        manualModePinned = false
        manualLoadoutPinned = false
        state = MatchLockSnapshot()
        hasLobbySnapshot = false
        boardSeenInCurrentMatch = false
        return state
    }

    fun onLobbyEntered(): MatchLockSnapshot {
        if (manualModePinned || manualLoadoutPinned) {
            boardSeenInCurrentMatch = false
            state = state.copy(
                phase = MatchLockPhase.HARD_LOCKED,
                lockedMode = if (manualModePinned) state.lockedMode else null,
                lockedOfficialModeId = if (manualModePinned) state.lockedOfficialModeId else null,
                lockedModeDisplayName = if (manualModePinned) state.lockedModeDisplayName else null,
                lockedModifiers = if (manualModePinned) state.lockedModifiers else emptySet(),
                lockedBoosterId = if (manualLoadoutPinned) state.lockedBoosterId else null,
                lockedPerk1Id = if (manualLoadoutPinned) state.lockedPerk1Id else null,
                lockedPerk2Id = if (manualLoadoutPinned) state.lockedPerk2Id else null,
                maxObservedDistinctColorsInMatch = 0
            )
            hasLobbySnapshot = manualModePinned
            return state
        }
        // Only unlock previous match lock once a board was previously played, or if nothing locked yet
        if (boardSeenInCurrentMatch || state.phase == MatchLockPhase.HARD_LOCKED) {
            state = MatchLockSnapshot()
            boardSeenInCurrentMatch = false
        }
        hasLobbySnapshot = true
        return state
    }

    fun onNewMatchReset(): MatchLockSnapshot {
        if (manualModePinned || manualLoadoutPinned) {
            boardSeenInCurrentMatch = false
            state = state.copy(
                phase = MatchLockPhase.HARD_LOCKED,
                lockedMode = if (manualModePinned) state.lockedMode else null,
                lockedOfficialModeId = if (manualModePinned) state.lockedOfficialModeId else null,
                lockedModeDisplayName = if (manualModePinned) state.lockedModeDisplayName else null,
                lockedModifiers = if (manualModePinned) state.lockedModifiers else emptySet(),
                lockedBoosterId = if (manualLoadoutPinned) state.lockedBoosterId else null,
                lockedPerk1Id = if (manualLoadoutPinned) state.lockedPerk1Id else null,
                lockedPerk2Id = if (manualLoadoutPinned) state.lockedPerk2Id else null,
                maxObservedDistinctColorsInMatch = 0
            )
            hasLobbySnapshot = manualModePinned
            return state
        }
        state = MatchLockSnapshot()
        hasLobbySnapshot = false
        boardSeenInCurrentMatch = false
        return state
    }

    fun observe(
        isLobbyScreen: Boolean,
        isBoardVisible: Boolean,
        rawModeClass: ModeClassification,
        rawLoadout: LoadoutDetection,
        observedDistinctColors: Int?,
        nowMs: Long
    ): MatchLockStepResult {
        if (observedDistinctColors != null && observedDistinctColors in 5..7) {
            val nextMax = max(state.maxObservedDistinctColorsInMatch, observedDistinctColors)
            if (nextMax != state.maxObservedDistinctColorsInMatch) {
                state = state.copy(maxObservedDistinctColorsInMatch = nextMax)
            }
        }

        if (isLobbyScreen && !isBoardVisible) {
            if (boardSeenInCurrentMatch) {
                // Returned to lobby after active gameplay -> unlock auto state while keeping manual pins
                onLobbyEntered()
            } else {
                hasLobbySnapshot = true
            }
            val nextMode = if (manualModePinned) {
                null
            } else {
                rawModeClass.takeIf {
                    it.status == ModeConfidenceStatus.CONFIDENT || it.isManuallyPinned
                }
            }
            val bId = if (manualLoadoutPinned) state.lockedBoosterId else (rawLoadout.booster.item?.id ?: state.lockedBoosterId)
            val p1Id = if (manualLoadoutPinned) state.lockedPerk1Id else (rawLoadout.perk1.item?.id ?: state.lockedPerk1Id)
            val p2Id = if (manualLoadoutPinned) {
                state.lockedPerk2Id
            } else {
                rawLoadout.perk2.item?.id?.takeIf { it != p1Id } ?: state.lockedPerk2Id?.takeIf { it != p1Id }
            }

            val modeChanged = !manualModePinned && nextMode != null &&
                (nextMode.officialModeId != state.lockedOfficialModeId || nextMode.mode != state.lockedMode)
            val loadoutChanged = !manualLoadoutPinned &&
                (bId != state.lockedBoosterId || p1Id != state.lockedPerk1Id || p2Id != state.lockedPerk2Id)

            if (nextMode != null) {
                state = state.copy(
                    lockedMode = nextMode.mode,
                    lockedOfficialModeId = nextMode.officialModeId,
                    lockedModeDisplayName = nextMode.displayName,
                    lockedModifiers = nextMode.detectedModifierIds,
                    lockedBoosterId = bId,
                    lockedPerk1Id = p1Id,
                    lockedPerk2Id = p2Id
                )
            } else if (loadoutChanged) {
                state = state.copy(
                    lockedBoosterId = bId,
                    lockedPerk1Id = p1Id,
                    lockedPerk2Id = p2Id
                )
            }
            val effModeClass = if (manualModePinned) {
                buildLockedModeClassification(rawModeClass)
            } else {
                rawModeClass.copy(autoSwitched = modeChanged)
            }
            val effLoadout = if (manualLoadoutPinned) {
                buildLockedLoadout(rawLoadout)
            } else {
                rawLoadout.copy(autoUpdated = loadoutChanged)
            }
            return MatchLockStepResult(
                snapshot = state,
                effectiveModeClass = effModeClass,
                effectiveLoadout = effLoadout,
                didApplyModeChange = modeChanged,
                didApplyLoadoutChange = loadoutChanged
            )
        }

        if (isBoardVisible) {
            boardSeenInCurrentMatch = true
        }

        // Active board path
        return when (state.phase) {
            MatchLockPhase.HARD_LOCKED -> {
                val lockedClass = buildLockedModeClassification(rawModeClass)
                val lockedLoad = buildLockedLoadout(rawLoadout)
                MatchLockStepResult(
                    snapshot = state,
                    effectiveModeClass = lockedClass,
                    effectiveLoadout = lockedLoad,
                    didApplyModeChange = false,
                    didApplyLoadoutChange = false
                )
            }

            MatchLockPhase.UNLOCKED, MatchLockPhase.PROVISIONAL -> {
                val startedMs = if (state.phase == MatchLockPhase.PROVISIONAL && state.provisionalStartMs > 0L) {
                    state.provisionalStartMs
                } else {
                    nowMs
                }

                // Monotonic upgrade guard for Mode
                val prevHadConfidentMode = state.lockedOfficialModeId != null &&
                    (state.lockedModifiers.isNotEmpty() || state.lockTimestampMs > 0L || hasLobbySnapshot)

                val acceptMode = when {
                    rawModeClass.isManuallyPinned -> true
                    state.lockedMode == null || state.lockedOfficialModeId == null ->
                        rawModeClass.status == ModeConfidenceStatus.CONFIDENT
                    // Allow upgrade from lower confidence -> CONFIDENT if same or not already locked by lobby
                    !hasLobbySnapshot &&
                        !prevHadConfidentMode &&
                        rawModeClass.status == ModeConfidenceStatus.CONFIDENT -> true
                    rawModeClass.officialModeId == state.lockedOfficialModeId -> true
                    else -> false
                }

                // Prevent false 5 Colors switch if 6+ colors were already seen
                val blockedFiveColors = state.maxObservedDistinctColorsInMatch >= 6 &&
                    (rawModeClass.officialModeId == "five_colors" || ModifierId.FIVE_COLORS in rawModeClass.detectedModifierIds)

                val appliedMode = if (acceptMode && !blockedFiveColors) {
                    rawModeClass
                } else {
                    buildLockedModeClassification(rawModeClass)
                }

                val modeChanged = acceptMode && !blockedFiveColors &&
                    (appliedMode.officialModeId != state.lockedOfficialModeId || appliedMode.mode != state.lockedMode) &&
                    appliedMode.status != ModeConfidenceStatus.UNKNOWN

                val nextMode = if (acceptMode && !blockedFiveColors && appliedMode.status != ModeConfidenceStatus.UNKNOWN) {
                    appliedMode.mode
                } else {
                    state.lockedMode
                }
                val nextModeId = if (acceptMode && !blockedFiveColors && appliedMode.status != ModeConfidenceStatus.UNKNOWN) {
                    appliedMode.officialModeId
                } else {
                    state.lockedOfficialModeId
                }
                val nextModeName = if (acceptMode && !blockedFiveColors && appliedMode.status != ModeConfidenceStatus.UNKNOWN) {
                    appliedMode.displayName
                } else {
                    state.lockedModeDisplayName
                }
                val nextMods = if (acceptMode && !blockedFiveColors && appliedMode.detectedModifierIds.isNotEmpty()) {
                    state.lockedModifiers + appliedMode.detectedModifierIds
                } else {
                    state.lockedModifiers
                }.let { mods ->
                    if (state.maxObservedDistinctColorsInMatch >= 6) mods - ModifierId.FIVE_COLORS else mods
                }

                // Monotonic slot-fill only for Booster & Perks (never overwrite already locked slot or manual pin)
                val nextB = if (manualLoadoutPinned) state.lockedBoosterId else (state.lockedBoosterId ?: rawLoadout.booster.item?.id)
                val nextP1 = if (manualLoadoutPinned) state.lockedPerk1Id else (state.lockedPerk1Id ?: rawLoadout.perk1.item?.id)
                val candidateP2 = rawLoadout.perk2.item?.id?.takeIf { it != nextP1 }
                    ?: rawLoadout.perk1.item?.id?.takeIf { nextP1 != null && it != nextP1 }
                val nextP2 = if (manualLoadoutPinned) state.lockedPerk2Id else (state.lockedPerk2Id ?: candidateP2)

                val loadoutChanged = !manualLoadoutPinned && (
                    nextB != state.lockedBoosterId ||
                        nextP1 != state.lockedPerk1Id ||
                        nextP2 != state.lockedPerk2Id
                    )

                // Seal into HARD_LOCKED only when mode is confident or pinned (never seal PERKIRAAN or UNKNOWN):
                // 1. Lobby already locked confident mode and board is visible, OR
                // 2. Provisional window (~3.5s) elapsed on active board with confident mode, OR
                // 3. Confident Mode + Booster + both Perks are all detected cleanly
                val elapsed = (nowMs - startedMs).coerceAtLeast(0L)
                val isModeConfidentOrPinned = rawModeClass.isManuallyPinned ||
                    appliedMode.status == ModeConfidenceStatus.CONFIDENT ||
                    (hasLobbySnapshot && nextModeId != null)
                val shouldSeal = isBoardVisible && isModeConfidentOrPinned && (
                    hasLobbySnapshot ||
                        elapsed >= provisionalWindowMs ||
                        (nextB != null && nextP1 != null && nextP2 != null)
                    )

                val nextPhase = if (shouldSeal) MatchLockPhase.HARD_LOCKED else MatchLockPhase.PROVISIONAL
                val toastText = if (shouldSeal) buildLockToast(nextModeName ?: appliedMode.displayName, nextB, nextP1, nextP2) else state.toastMessage
                val toastUntil = if (shouldSeal) nowMs + toastDurationMs else state.toastUntilMs

                state = state.copy(
                    phase = nextPhase,
                    lockTimestampMs = if (shouldSeal) nowMs else state.lockTimestampMs,
                    provisionalStartMs = startedMs,
                    lockedMode = nextMode ?: appliedMode.mode,
                    lockedOfficialModeId = nextModeId,
                    lockedModeDisplayName = nextModeName,
                    lockedModifiers = nextMods,
                    lockedBoosterId = nextB,
                    lockedPerk1Id = nextP1,
                    lockedPerk2Id = nextP2,
                    toastMessage = toastText,
                    toastUntilMs = toastUntil
                )

                val finalModeClass = if (shouldSeal) {
                    buildLockedModeClassification(appliedMode).copy(autoSwitched = modeChanged)
                } else {
                    appliedMode.copy(autoSwitched = modeChanged)
                }
                val finalLoadout = buildLockedLoadout(rawLoadout).copy(autoUpdated = loadoutChanged)

                MatchLockStepResult(
                    snapshot = state,
                    effectiveModeClass = finalModeClass,
                    effectiveLoadout = finalLoadout,
                    didApplyModeChange = modeChanged,
                    didApplyLoadoutChange = loadoutChanged,
                    justLockedToast = if (shouldSeal) toastText else null,
                    toastUntilMs = if (shouldSeal) toastUntil else 0L
                )
            }
        }
    }

    private fun buildLockedModeClassification(raw: ModeClassification): ModeClassification {
        val m = state.lockedMode ?: raw.mode
        val id = state.lockedOfficialModeId ?: raw.officialModeId
        val entry = OfficialModeCatalog.findById(id) ?: OfficialModeCatalog.defaultEntryFor(m)
        val isFrozen = state.phase == MatchLockPhase.HARD_LOCKED
        val finalModifiers = if (isFrozen) {
            state.lockedModifiers
        } else {
            state.lockedModifiers + raw.detectedModifierIds
        }.let { mods ->
            if (state.maxObservedDistinctColorsInMatch >= 6) mods - ModifierId.FIVE_COLORS else mods
        }
        return raw.copy(
            mode = m,
            officialModeId = entry.id,
            displayName = state.lockedModeDisplayName ?: entry.displayName,
            categoryGroup = entry.categoryGroup,
            confidencePercent = if (raw.isManuallyPinned) 100 else raw.confidencePercent,
            status = if (isFrozen) ModeConfidenceStatus.CONFIDENT else raw.status,
            lockedByLobby = isFrozen || raw.lockedByLobby,
            autoSwitched = false,
            detectedModifierIds = finalModifiers,
            reasoning = if (isFrozen) {
                "Terkunci untuk pertandingan aktif hingga lobi/match baru."
            } else {
                raw.reasoning
            }
        )
    }

    private fun buildLockedLoadout(raw: LoadoutDetection): LoadoutDetection {
        val bEntry = state.lockedBoosterId?.let { BoosterCatalog.findById(it) }
        val p1Entry = state.lockedPerk1Id?.let { PerkCatalog.findById(it) }
        val p2Entry = state.lockedPerk2Id?.let { PerkCatalog.findById(it) }
        return raw.copy(
            booster = bEntry?.let {
                com.example.vision.DetectedItem(it, 95, ModeConfidenceStatus.CONFIDENT, "Locked")
            } ?: raw.booster,
            perk1 = p1Entry?.let {
                com.example.vision.DetectedItem(it, 95, ModeConfidenceStatus.CONFIDENT, "Locked")
            } ?: raw.perk1,
            perk2 = p2Entry?.let {
                com.example.vision.DetectedItem(it, 95, ModeConfidenceStatus.CONFIDENT, "Locked")
            } ?: raw.perk2,
            autoUpdated = false,
            boosterTierHint = bEntry?.tier ?: raw.boosterTierHint
        )
    }

    private fun buildLockToast(modeName: String, bId: String?, p1Id: String?, p2Id: String?): String {
        val bShort = bId?.let { BoosterCatalog.findById(it)?.shortName } ?: "Auto Booster"
        val p1Short = p1Id?.let { PerkCatalog.findById(it)?.shortName }
        val p2Short = p2Id?.let { PerkCatalog.findById(it)?.shortName }
        val perkSummary = listOfNotNull(p1Short, p2Short).joinToString(" + ").ifEmpty { "Perk Auto" }
        return "🔒 Terkunci: $modeName • $bShort • $perkSummary"
    }
}
