package com.example.engine

import com.example.model.BoosterCatalog
import com.example.model.BoosterEffectPrimitive
import com.example.model.BoosterEntry
import com.example.model.EventParameters
import com.example.model.ModifierId
import com.example.model.PieceColor
import com.example.model.VerificationStatus

enum class BoosterTargetType {
    NONE,
    CELL_CROSS,
    ROW,
    COL,
    COLOR,
    AREA_CLUSTER,
    COPY_COL,
    SPECIAL_COPY,
    LONGEST_MATCH_SWAP,
    CONVERGE_EDGE
}

enum class BoosterFamily {
    CLEAR_COLOR_EXTRACTOR,
    TARGET_LINE_CROSS,
    RANDOM_SWEEP_BLAST,
    RECOLOR_TRANSFORM,
    CONVERGE_EDGE,
    SPAWN_SPECIAL_TOOL,
    BOARD_ZONE_COPY
}

/**
 * Explicit per-booster tactical strategy profile covering all 40 official
 * Match Masters boosters plus a safe conservative fallback for unknown IDs.
 */
data class BoosterStrategyProfile(
    val boosterId: String,
    val family: BoosterFamily,
    val targetType: BoosterTargetType,
    /** Normalized readiness score (0..100) required before recommending immediate activation in Solo. */
    val soloReadinessThreshold: Int,
    /** Extra threshold adjustment when the booster's Power Up version is active (e.g., Billie Boom 3 colors). */
    val powerUpThresholdDelta: Int = 0,
    /** Lowered hold threshold delta in PvP when opponent can steal/disrupt setup on next turn. */
    val pvpHoldThresholdDelta: Int = 14,
    /** Mandatory board color (e.g. Yellow for All Aboard). If absent, readiness drops to 0. */
    val requiredColor: PieceColor? = null,
    /** Prefer preserving/growing combinable specials before activating (e.g. Cleo Cadabra, McQuack). */
    val preservesSpecials: Boolean = false,
    /** Prefer preserving high-value dominant color before activating (e.g. Magic Wand, Sweep It). */
    val preservesDominantColor: Boolean = false,
    /** Extra value boost when board swaps are weak (e.g. Mastermind, Butler Bot). */
    val weakBoardRescueBonus: Double = 0.0,
    /** Avoid targeting Red under RED_ALERT modifier. */
    val avoidsRedOnRedAlert: Boolean = false,
    /** True if the booster loses output on repeat activations in the same turn (e.g. 2→1 lotus/scarab/extractor). */
    val hasRepeatActivationDecay: Boolean = false,
    /** Weight applied to post-swap readiness delta when booster is ready. */
    val readinessDeltaWeight: Double = 0.45,
    /** Multiplier on redundant filler energy penalty when bar is already full. */
    val redundantEnergyPenaltyScale: Double = 1.0,
    /** Whether the booster's exact outcome contains meaningful randomness / requires ESTIMATED badge. */
    val isRandomEstimated: Boolean = false,
    /** Extra honesty note (e.g. Solo rebalance UNKNOWN or modifier conflict). */
    val strategyNote: String = ""
)

object BoosterStrategyRegistry {

    private val profiles: Map<String, BoosterStrategyProfile> = listOf(
        // ─── 1. CLEAR_COLOR_EXTRACTOR (6) ───
        BoosterStrategyProfile(
            boosterId = "magic_wand",
            family = BoosterFamily.CLEAR_COLOR_EXTRACTOR,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 58,
            pvpHoldThresholdDelta = 16,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            readinessDeltaWeight = 0.55,
            strategyNote = "Pilih warna terbanyak/bernilai tinggi (hindari merah saat Red Alert)"
        ),
        BoosterStrategyProfile(
            boosterId = "ufo",
            family = BoosterFamily.CLEAR_COLOR_EXTRACTOR,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 48,
            pvpHoldThresholdDelta = 12,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            redundantEnergyPenaltyScale = 0.65,
            isRandomEstimated = true,
            strategyNote = "Hapus 2 warna acak; siklus cepat & snowball"
        ),
        BoosterStrategyProfile(
            boosterId = "ufo_se",
            family = BoosterFamily.CLEAR_COLOR_EXTRACTOR,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 50,
            powerUpThresholdDelta = 4,
            pvpHoldThresholdDelta = 14,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            hasRepeatActivationDecay = true,
            redundantEnergyPenaltyScale = 0.60,
            isRandomEstimated = true,
            strategyNote = "2 extractor awal→1 berikutnya; biru isi ulang bar"
        ),
        BoosterStrategyProfile(
            boosterId = "billie_boom",
            family = BoosterFamily.CLEAR_COLOR_EXTRACTOR,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 68,
            powerUpThresholdDelta = 8,
            pvpHoldThresholdDelta = 16,
            preservesSpecials = true,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            readinessDeltaWeight = 0.60,
            isRandomEstimated = true,
            strategyNote = "Hapus 2 warna (Power Up 3) + rantai bom"
        ),
        BoosterStrategyProfile(
            boosterId = "vinnie_valentine",
            family = BoosterFamily.CLEAR_COLOR_EXTRACTOR,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 56,
            pvpHoldThresholdDelta = 14,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            isRandomEstimated = true,
            strategyNote = "Heart arrow hapus sewarna (konflik Color Crush)"
        ),
        BoosterStrategyProfile(
            boosterId = "vinnie_valentine_se",
            family = BoosterFamily.CLEAR_COLOR_EXTRACTOR,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 60,
            powerUpThresholdDelta = 6,
            pvpHoldThresholdDelta = 16,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            isRandomEstimated = true,
            strategyNote = "2 hearts hingga 4 warna (konflik Color Crush)"
        ),

        // ─── 2. TARGET_LINE_CROSS (6) ───
        BoosterStrategyProfile(
            boosterId = "laser_beam",
            family = BoosterFamily.TARGET_LINE_CROSS,
            targetType = BoosterTargetType.CELL_CROSS,
            soloReadinessThreshold = 55,
            pvpHoldThresholdDelta = 16,
            preservesSpecials = true,
            readinessDeltaWeight = 0.55,
            strategyNote = "Hapus 1 baris + 1 kolom pilihan tanpa hitung ganda pusat"
        ),
        BoosterStrategyProfile(
            boosterId = "high_voltage",
            family = BoosterFamily.TARGET_LINE_CROSS,
            targetType = BoosterTargetType.CELL_CROSS,
            soloReadinessThreshold = 58,
            pvpHoldThresholdDelta = 16,
            preservesSpecials = true,
            readinessDeltaWeight = 0.55,
            strategyNote = "Kaitkan warna yg muncul ≥2× di baris+kolom pilihan"
        ),
        BoosterStrategyProfile(
            boosterId = "mr_appleberry",
            family = BoosterFamily.TARGET_LINE_CROSS,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 54,
            pvpHoldThresholdDelta = 14,
            preservesSpecials = true,
            isRandomEstimated = true,
            strategyNote = "Buah & keping di antaranya (ESTIMATED)"
        ),
        BoosterStrategyProfile(
            boosterId = "the_jelly",
            family = BoosterFamily.TARGET_LINE_CROSS,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 52,
            pvpHoldThresholdDelta = 14,
            preservesSpecials = true,
            isRandomEstimated = true,
            strategyNote = "Pilih sel asal penyebaran jelly (ESTIMATED)"
        ),
        BoosterStrategyProfile(
            boosterId = "woolly_workout",
            family = BoosterFamily.TARGET_LINE_CROSS,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 56,
            pvpHoldThresholdDelta = 14,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            isRandomEstimated = true,
            strategyNote = "Pilih warna padat untuk menyebar ke tetangga"
        ),
        BoosterStrategyProfile(
            boosterId = "all_aboard",
            family = BoosterFamily.TARGET_LINE_CROSS,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 60,
            pvpHoldThresholdDelta = 18,
            requiredColor = PieceColor.YELLOW,
            preservesSpecials = true,
            readinessDeltaWeight = 0.70,
            strategyNote = "Wajib ada keping kuning agar kereta menyapu!"
        ),

        // ─── 3. RANDOM_SWEEP_BLAST (7) ───
        BoosterStrategyProfile(
            boosterId = "firecracker",
            family = BoosterFamily.RANDOM_SWEEP_BLAST,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 45,
            pvpHoldThresholdDelta = 12,
            preservesSpecials = true,
            isRandomEstimated = true,
            strategyNote = "Fireworks acak kecil (ESTIMATED)"
        ),
        BoosterStrategyProfile(
            boosterId = "rubber_ducky",
            family = BoosterFamily.RANDOM_SWEEP_BLAST,
            targetType = BoosterTargetType.ROW,
            soloReadinessThreshold = 50,
            pvpHoldThresholdDelta = 14,
            preservesSpecials = true,
            readinessDeltaWeight = 0.50,
            strategyNote = "Bebek menyusuri baris tengah papan"
        ),
        BoosterStrategyProfile(
            boosterId = "crazy_rocket",
            family = BoosterFamily.RANDOM_SWEEP_BLAST,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 48,
            pvpHoldThresholdDelta = 12,
            preservesSpecials = true,
            isRandomEstimated = true,
            strategyNote = "Ledakan roket area acak (ESTIMATED)"
        ),
        BoosterStrategyProfile(
            boosterId = "balloon_blast",
            family = BoosterFamily.RANDOM_SWEEP_BLAST,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 50,
            pvpHoldThresholdDelta = 12,
            preservesSpecials = true,
            isRandomEstimated = true,
            strategyNote = "3 balon kolom acak (ESTIMATED)"
        ),
        BoosterStrategyProfile(
            boosterId = "lil_dragon",
            family = BoosterFamily.RANDOM_SWEEP_BLAST,
            targetType = BoosterTargetType.LONGEST_MATCH_SWAP,
            soloReadinessThreshold = 54,
            pvpHoldThresholdDelta = 14,
            readinessDeltaWeight = 0.55,
            strategyNote = "Match berikutnya membakar searah match"
        ),
        BoosterStrategyProfile(
            boosterId = "checkmate_charles",
            family = BoosterFamily.RANDOM_SWEEP_BLAST,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 55,
            pvpHoldThresholdDelta = 14,
            preservesSpecials = true,
            isRandomEstimated = true,
            strategyNote = "Garis acak + knights melompat (ESTIMATED)"
        ),
        BoosterStrategyProfile(
            boosterId = "all_aboard_se",
            family = BoosterFamily.RANDOM_SWEEP_BLAST,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 66,
            powerUpThresholdDelta = 8,
            pvpHoldThresholdDelta = 16,
            preservesSpecials = true,
            readinessDeltaWeight = 0.60,
            isRandomEstimated = true,
            strategyNote = "Kereta + bandit dynamite (utamakan biru/merah)"
        ),

        // ─── 4. RECOLOR_TRANSFORM (6) ───
        BoosterStrategyProfile(
            boosterId = "paint_bucket",
            family = BoosterFamily.RECOLOR_TRANSFORM,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 52,
            pvpHoldThresholdDelta = 12,
            preservesSpecials = true,
            isRandomEstimated = true,
            strategyNote = "Ubah keping acak membentuk setup Match 4/5"
        ),
        BoosterStrategyProfile(
            boosterId = "crazy_clovers",
            family = BoosterFamily.RECOLOR_TRANSFORM,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 50,
            pvpHoldThresholdDelta = 12,
            isRandomEstimated = true,
            strategyNote = "Ubah keping jadi hijau (sinergi Gimme Greens)"
        ),
        BoosterStrategyProfile(
            boosterId = "foxy_roxy",
            family = BoosterFamily.RECOLOR_TRANSFORM,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 56,
            pvpHoldThresholdDelta = 14,
            preservesSpecials = true,
            isRandomEstimated = true,
            strategyNote = "Spray-paint bentuk match panjang/special"
        ),
        BoosterStrategyProfile(
            boosterId = "foxy_roxy_se",
            family = BoosterFamily.RECOLOR_TRANSFORM,
            targetType = BoosterTargetType.ROW,
            soloReadinessThreshold = 58,
            powerUpThresholdDelta = 6,
            pvpHoldThresholdDelta = 14,
            preservesSpecials = true,
            readinessDeltaWeight = 0.55,
            isRandomEstimated = true,
            strategyNote = "2 spray cans mewarnai baris/kolom ke tepi"
        ),
        BoosterStrategyProfile(
            boosterId = "doctor_color",
            family = BoosterFamily.RECOLOR_TRANSFORM,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 54,
            pvpHoldThresholdDelta = 12,
            preservesDominantColor = true,
            isRandomEstimated = true,
            strategyNote = "Thinning 1 warna acak menjadi warna lain"
        ),
        BoosterStrategyProfile(
            boosterId = "doctor_color_se",
            family = BoosterFamily.RECOLOR_TRANSFORM,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 58,
            pvpHoldThresholdDelta = 14,
            preservesDominantColor = true,
            isRandomEstimated = true,
            strategyNote = "Ubah 2 warna non-pengisi diterapkan 2×"
        ),

        // ─── 5. CONVERGE_EDGE (4) ───
        BoosterStrategyProfile(
            boosterId = "sweep_it",
            family = BoosterFamily.CONVERGE_EDGE,
            targetType = BoosterTargetType.CONVERGE_EDGE,
            soloReadinessThreshold = 56,
            pvpHoldThresholdDelta = 16,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            readinessDeltaWeight = 0.55,
            strategyNote = "Sapu 1 warna mayoritas ke tepi gravitasi"
        ),
        BoosterStrategyProfile(
            boosterId = "sweep_it_se",
            family = BoosterFamily.CONVERGE_EDGE,
            targetType = BoosterTargetType.CONVERGE_EDGE,
            soloReadinessThreshold = 58,
            pvpHoldThresholdDelta = 16,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            hasRepeatActivationDecay = true,
            readinessDeltaWeight = 0.55,
            strategyNote = "2 broom awal→1 berikutnya sesuai arah swap"
        ),
        BoosterStrategyProfile(
            boosterId = "el_magneto",
            family = BoosterFamily.CONVERGE_EDGE,
            targetType = BoosterTargetType.CONVERGE_EDGE,
            soloReadinessThreshold = 60,
            pvpHoldThresholdDelta = 16,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            isRandomEstimated = true,
            strategyNote = "Tarik 3 warna acak ke tepi membentuk special"
        ),
        BoosterStrategyProfile(
            boosterId = "el_magneto_se",
            family = BoosterFamily.CONVERGE_EDGE,
            targetType = BoosterTargetType.CONVERGE_EDGE,
            soloReadinessThreshold = 62,
            pvpHoldThresholdDelta = 16,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            isRandomEstimated = true,
            strategyNote = "Tarik 4 warna acak ke tepi membentuk special"
        ),

        // ─── 6. SPAWN_SPECIAL_TOOL (5) ───
        BoosterStrategyProfile(
            boosterId = "mystery_hat",
            family = BoosterFamily.SPAWN_SPECIAL_TOOL,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 50,
            pvpHoldThresholdDelta = 14,
            isRandomEstimated = true,
            strategyNote = "Special hanya hidup di giliran yg sama"
        ),
        BoosterStrategyProfile(
            boosterId = "colonel_mcquack",
            family = BoosterFamily.SPAWN_SPECIAL_TOOL,
            targetType = BoosterTargetType.ROW,
            soloReadinessThreshold = 58,
            pvpHoldThresholdDelta = 16,
            preservesSpecials = true,
            readinessDeltaWeight = 0.60,
            strategyNote = "Bebek menyapu baris yg kaya special"
        ),
        BoosterStrategyProfile(
            boosterId = "monkey_joojoo",
            family = BoosterFamily.SPAWN_SPECIAL_TOOL,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 52,
            pvpHoldThresholdDelta = 12,
            isRandomEstimated = true,
            strategyNote = "Skull searah cahaya (Solo UNKNOWN)"
        ),
        BoosterStrategyProfile(
            boosterId = "brocco_boogie",
            family = BoosterFamily.SPAWN_SPECIAL_TOOL,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 56,
            pvpHoldThresholdDelta = 14,
            preservesDominantColor = true,
            avoidsRedOnRedAlert = true,
            isRandomEstimated = true,
            strategyNote = "3 Disco Ball hapus warna target tanpa langkah"
        ),
        BoosterStrategyProfile(
            boosterId = "cleo_cadabra",
            family = BoosterFamily.SPAWN_SPECIAL_TOOL,
            targetType = BoosterTargetType.SPECIAL_COPY,
            soloReadinessThreshold = 62,
            pvpHoldThresholdDelta = 18,
            preservesSpecials = true,
            hasRepeatActivationDecay = true,
            readinessDeltaWeight = 0.70,
            strategyNote = "2 scarab awal→1 berikutnya; salin special/jamur"
        ),

        // ─── 7. BOARD_ZONE_COPY (6) ───
        BoosterStrategyProfile(
            boosterId = "mastermind",
            family = BoosterFamily.BOARD_ZONE_COPY,
            targetType = BoosterTargetType.NONE,
            soloReadinessThreshold = 38,
            pvpHoldThresholdDelta = 10,
            weakBoardRescueBonus = 18.0,
            strategyNote = "Penyelamat papan lemah — buatkan match"
        ),
        BoosterStrategyProfile(
            boosterId = "butler_bot",
            family = BoosterFamily.BOARD_ZONE_COPY,
            targetType = BoosterTargetType.NONE,
            soloReadinessThreshold = 40,
            pvpHoldThresholdDelta = 10,
            weakBoardRescueBonus = 16.0,
            strategyNote = "Putar/susun keping saat opsi swap lemah"
        ),
        BoosterStrategyProfile(
            boosterId = "queen_cobra",
            family = BoosterFamily.BOARD_ZONE_COPY,
            targetType = BoosterTargetType.COPY_COL,
            soloReadinessThreshold = 60,
            pvpHoldThresholdDelta = 18,
            preservesSpecials = true,
            readinessDeltaWeight = 0.65,
            strategyNote = "Salin kolom paling kaya special ke tetangganya"
        ),
        BoosterStrategyProfile(
            boosterId = "froggy_fu",
            family = BoosterFamily.BOARD_ZONE_COPY,
            targetType = BoosterTargetType.COLOR,
            soloReadinessThreshold = 50,
            pvpHoldThresholdDelta = 12,
            preservesDominantColor = true,
            hasRepeatActivationDecay = true,
            redundantEnergyPenaltyScale = 0.60,
            strategyNote = "2 lotus awal→1 berikutnya (mengganda di Rainbow)"
        ),
        BoosterStrategyProfile(
            boosterId = "mixy_meow",
            family = BoosterFamily.BOARD_ZONE_COPY,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 56,
            pvpHoldThresholdDelta = 14,
            hasRepeatActivationDecay = true,
            isRandomEstimated = true,
            strategyNote = "3 warna awal→2 berikutnya (area auto-match)"
        ),
        BoosterStrategyProfile(
            boosterId = "jelly_se",
            family = BoosterFamily.BOARD_ZONE_COPY,
            targetType = BoosterTargetType.AREA_CLUSTER,
            soloReadinessThreshold = 52,
            pvpHoldThresholdDelta = 14,
            hasRepeatActivationDecay = true,
            redundantEnergyPenaltyScale = 0.60,
            isRandomEstimated = true,
            strategyNote = "Match area jelly ubah searea; biru tetap charge"
        )
    ).associateBy { it.boosterId }

    val allRegisteredIds: Set<String> get() = profiles.keys

    fun profileFor(boosterId: String?): BoosterStrategyProfile? {
        if (boosterId.isNullOrBlank()) return null
        return profiles[boosterId] ?: unknownFallbackProfile(boosterId)
    }

    fun unknownFallbackProfile(boosterId: String): BoosterStrategyProfile = BoosterStrategyProfile(
        boosterId = boosterId,
        family = BoosterFamily.RANDOM_SWEEP_BLAST,
        targetType = BoosterTargetType.NONE,
        soloReadinessThreshold = 55,
        pvpHoldThresholdDelta = 12,
        isRandomEstimated = true,
        strategyNote = "Booster belum terdaftar — evaluasi generik konservatif (UNKNOWN)"
    )

    fun effectiveThreshold(
        profile: BoosterStrategyProfile,
        booster: BoosterEntry?,
        params: EventParameters,
        strategy: StrategyProfile
    ): Int {
        var threshold = profile.soloReadinessThreshold
        if (params.activeBoosterIsPowerUp && booster?.hasPowerUpVersion == true) {
            threshold += profile.powerUpThresholdDelta
        }
        if (profile.hasRepeatActivationDecay && params.boosterActivationsThisTurn >= 1) {
            // Subsequent activations in same turn spawn fewer items (e.g. 2→1), so hold threshold drops slightly
            threshold -= 8
        }
        if (strategy.isPvpOpponentActive) {
            threshold -= profile.pvpHoldThresholdDelta
        }
        if (strategy.colorCrushNonEnergy && booster?.conflictWithColorCrush == true) {
            threshold -= 12
        }
        if (strategy.autoExplodeSpecials && profile.preservesSpecials) {
            // Specials explode immediately under BLOW_EM_UP so waiting to hoard them is pointless
            threshold -= 14
        }
        if (ModifierId.RAINBOW in strategy.effectiveModifiers && profile.boosterId == "froggy_fu") {
            threshold -= 12
        }
        if (ModifierId.GIMME_GREENS in strategy.effectiveModifiers && profile.boosterId == "crazy_clovers") {
            threshold -= 10
        }
        return threshold.coerceIn(22, 88)
    }
}
