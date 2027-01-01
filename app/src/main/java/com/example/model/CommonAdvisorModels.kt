package com.example.model

enum class AutoLoopState(val label: String) {
    IDLE("Siap"),
    WAIT_CONSENT("Menunggu Izin"),
    CALIBRATING("Mengkalibrasi"),
    LOCK_CONTEXT("Mengunci Konteks"),
    WAIT_TURN("Menunggu Giliran"),
    EVALUATE("Menghitung"),
    SHOW_RECOMMENDATION("Menampilkan Saran"),
    WAIT_BOARD_CHANGE("Menunggu Perubahan Papan");

    val isOverlayAllowed: Boolean get() = this != IDLE && this != WAIT_CONSENT
}

enum class HapticCue {
    TURN_READY,
    LAST_MOVE,
    BOOSTER_READY
}

enum class AutoLoopStopReason(val label: String) {
    USER_STOP("Dihentikan pengguna"),
    PERMISSION_REVOKED("Izin tangkap layar dicabut"),
    FLAG_SECURE("Layar dilindungi FLAG_SECURE"),
    SCREEN_OFF("Layar perangkat mati")
}

enum class ModeConfidenceStatus(val badgeLabel: String) {
    CONFIDENT("Akurat"),
    PERKIRAAN("Perkiraan"),
    UNKNOWN("Ragu")
}

enum class BoosterActionKind {
    ACTIVATE_NOW,
    HOLD_AFTER_MOVE,
    HOLD_TIMER_OR_CAP,
    LOCKED_OUT,
    HOLD_CHARGING
}

data class EngineTelemetry(
    val presetLabel: String = "Seimbang",
    val summaryText: String = "≤480ms • 2-Ply",
    val avgEvalMs: Long = 280L,
    val p95EvalMs: Long = 420L,
    val elapsedMs: Long = 0L,
    val budgetMs: Long = 480L,
    val depthReached: Int = 2,
    val mcSamples: Int = 120,
    val cacheHit: Boolean = false,
    val earlyExit: Boolean = false,
    val marginDelta: Int = 0,
    val marginLabel: String = "Normal",
    val degradedReason: String? = null
)
