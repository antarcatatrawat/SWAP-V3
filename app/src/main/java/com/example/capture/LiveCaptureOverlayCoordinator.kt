package com.example.capture

import android.content.Context
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.Log
import android.view.Display
import android.view.Gravity
import android.view.WindowManager
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.engine.RefillDistribution
import com.example.model.CalibrationStore
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.CellPatchSample
import com.example.model.HapticCue
import com.example.model.LocalTrainingDatasetStore
import com.example.model.PieceColor
import com.example.vision.HsvClassifier
import com.example.vision.NormalizedRoi
import com.example.vision.OnlineCalibrator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Manages the floating WindowManager overlays (non-touchable board marker +
 * draggable control bar), freeze-mode cell corrections, and haptic alerts.
 */
internal class LiveCaptureOverlayCoordinator(
    private val context: Context,
    private val windowManager: WindowManager,
    private val store: CalibrationStore,
    private val datasetStore: LocalTrainingDatasetStore = LocalTrainingDatasetStore(context)
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    var screenW: Int = 1080
        private set
    @Volatile
    var screenH: Int = 2400
        private set
    @Volatile
    var screenDpi: Int = 420
        private set

    private var markerView: OverlayMarkerView? = null
    private var controlView: OverlayControlView? = null
    private var controlParams: WindowManager.LayoutParams? = null

    fun updateDisplayMetrics() {
        val dm = DisplayMetrics()
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        @Suppress("DEPRECATION")
        display?.getRealMetrics(dm)
        if (dm.widthPixels > 0 && dm.heightPixels > 0) {
            screenW = dm.widthPixels
            screenH = dm.heightPixels
            screenDpi = dm.densityDpi.coerceAtLeast(160)
        }
    }

    fun updateCapturedSize(width: Int, height: Int) {
        if (width > 0 && height > 0) {
            screenW = width
            screenH = height
        }
    }

    fun syncDisplayBoundsOnResize() {
        mainHandler.post {
            markerView?.syncDisplayBounds(screenW, screenH, preferCapturedBounds = true)
            val cp = controlParams
            val cv = controlView
            if (cp != null && cv != null && cv.isAttachedToWindow) {
                val st = LiveCaptureSessionBus.state.value
                val maxW = (screenW - cv.width.coerceAtLeast(180) - 8).coerceAtLeast(8)
                val maxH = (screenH - cv.height.coerceAtLeast(100) - 24).coerceAtLeast(40)
                cp.x = (st.controlXFrac * screenW).toInt().coerceIn(8, maxW)
                cp.y = (st.controlYFrac * screenH).toInt().coerceIn(40, maxH)
                try {
                    windowManager.updateViewLayout(cv, cp)
                } catch (e: Exception) {
                    Log.w(TAG, "Gagal sesuaikan posisi overlay saat resize: ${e.message}")
                }
                reportControlWindowBounds()
            }
        }
    }

    fun attachOverlays(
        isStopHandled: () -> Boolean,
        onStopRequested: (String?) -> Unit,
        onFreezeCellCorrected: (CellCoord, PieceColor) -> Unit
    ) {
        mainHandler.post {
            try {
                if (isStopHandled()) return@post
                if (!Settings.canDrawOverlays(context)) {
                    onStopRequested("Izin overlay dicabut sebelum overlay dipasang")
                    return@post
                }
                val marker = OverlayMarkerView(context)
                val markerLp = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                windowManager.addView(marker, markerLp)
                markerView = marker

                val snap = store.load()
                val cp = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    x = (snap.controlXFrac * screenW).toInt().coerceIn(8, (screenW - 220).coerceAtLeast(8))
                    y = (snap.controlYFrac * screenH).toInt().coerceIn(48, (screenH - 160).coerceAtLeast(48))
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        layoutInDisplayCutoutMode =
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    }
                }
                controlParams = cp

                val control = OverlayControlView(
                    context = context,
                    onDragMoved = { dx, dy ->
                        val params = controlParams ?: return@OverlayControlView
                        val cv = controlView ?: return@OverlayControlView
                        if (!cv.isAttachedToWindow || isStopHandled()) return@OverlayControlView
                        val maxW = (screenW - cv.width.coerceAtLeast(180) - 8).coerceAtLeast(8)
                        val maxH = (screenH - cv.height.coerceAtLeast(100) - 24).coerceAtLeast(40)
                        params.x = (params.x + dx.toInt()).coerceIn(8, maxW)
                        params.y = (params.y + dy.toInt()).coerceIn(40, maxH)
                        try {
                            windowManager.updateViewLayout(cv, params)
                        } catch (e: Exception) {
                            Log.w(TAG, "Gagal geser overlay control: ${e.message}")
                        }
                    },
                    onDragFinished = {
                        val params = controlParams ?: return@OverlayControlView
                        val fx = params.x.toFloat() / screenW.coerceAtLeast(1)
                        val fy = params.y.toFloat() / screenH.coerceAtLeast(1)
                        LiveCaptureSessionBus.setControlPosition(fx, fy)
                        store.update { it.copy(controlXFrac = fx, controlYFrac = fy) }
                        reportControlWindowBounds()
                    },
                    onStopRequested = { onStopRequested(null) },
                    onPanelToggled = { LiveCaptureSessionBus.toggleScorePanel() },
                    onFreezeCellCorrected = onFreezeCellCorrected
                )
                control.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                    reportControlWindowBounds()
                }
                windowManager.addView(control, cp)
                controlView = control
                reportControlWindowBounds()
                renderUpdate(LiveCaptureSessionBus.state.value, LiveCaptureSessionBus.config.value)
            } catch (e: Exception) {
                Log.e(TAG, "Gagal memasang overlay window", e)
                try {
                    markerView?.let { windowManager.removeViewImmediate(it) }
                } catch (cleanupErr: Exception) {
                    Log.w(TAG, "Rollback marker overlay gagal: ${cleanupErr.message}")
                }
                markerView = null
                try {
                    controlView?.let { windowManager.removeViewImmediate(it) }
                } catch (cleanupErr: Exception) {
                    Log.w(TAG, "Rollback control overlay gagal: ${cleanupErr.message}")
                }
                controlView = null
                onStopRequested("Gagal memasang overlay: ${e.message ?: "izin ditolak"}")
            }
        }
    }

    fun renderUpdate(st: LiveCaptureState, cfg: LiveCaptureConfig) {
        markerView?.render(st, cfg)
        controlView?.render(st, cfg)
        val cp = controlParams
        val cv = controlView
        if (cp != null && cv != null && cv.isAttachedToWindow) {
            val maxW = (screenW - cv.width.coerceAtLeast(180) - 8).coerceAtLeast(8)
            val maxH = (screenH - cv.height.coerceAtLeast(100) - 24).coerceAtLeast(40)
            val targetX = (st.controlXFrac * screenW).toInt().coerceIn(8, maxW)
            val targetY = (st.controlYFrac * screenH).toInt().coerceIn(40, maxH)
            if (kotlin.math.abs(cp.x - targetX) > 24 || kotlin.math.abs(cp.y - targetY) > 24) {
                cp.x = targetX
                cp.y = targetY
                try {
                    windowManager.updateViewLayout(cv, cp)
                    reportControlWindowBounds()
                } catch (e: Exception) {
                    Log.w(TAG, "Gagal update posisi overlay: ${e.message}")
                }
            }
        }
    }

    fun reportControlWindowBounds() {
        val cv = controlView ?: return
        if (!cv.isAttachedToWindow || cv.width <= 0 || cv.height <= 0) return
        val loc = IntArray(2)
        cv.getLocationOnScreen(loc)
        val w = screenW.coerceAtLeast(1).toFloat()
        val h = screenH.coerceAtLeast(1).toFloat()
        val rect = NormalizedRoi(
            left = (loc[0] / w).coerceIn(0f, 0.99f),
            top = (loc[1] / h).coerceIn(0f, 0.99f),
            right = ((loc[0] + cv.width) / w).coerceIn(0.01f, 1f),
            bottom = ((loc[1] + cv.height) / h).coerceIn(0.01f, 1f)
        )
        LiveCaptureSessionBus.setControlWindowRect(rect)
    }

    fun applyOverlayCellCorrection(
        coord: CellCoord,
        correctedColor: PieceColor,
        scope: CoroutineScope,
        onlineCalibrator: OnlineCalibrator,
        runSerialized: suspend (suspend () -> Unit) -> Unit = { block -> block() },
        onDigestInvalidated: () -> Unit,
        onApplyEvaluation: (Long, EvaluationResult) -> Unit,
        refillDistribution: RefillDistribution = RefillDistribution()
    ) {
        val st = LiveCaptureSessionBus.state.value
        val cfg = LiveCaptureSessionBus.config.value
        val board = st.lastCapturedBoard ?: return
        if (coord.row !in 0 until board.rows || coord.col !in 0 until board.cols) return

        val detail = st.lastAnalysisDetails.firstOrNull { it.coord == coord }
        val updatedContent = CellContent.ColorPiece(
            color = correctedColor,
            confidence = 1f,
            uncertainKind = false
        )
        val updatedBoard = board.withCell(coord.row, coord.col, updatedContent)
        val updatedDetails = st.lastAnalysisDetails.map { info ->
            if (info.coord == coord) {
                info.copy(content = updatedContent, confidence = 1f, secondMargin = 1f)
            } else {
                info
            }
        }

        val nextUncertain = LiveCaptureSessionBus.nextUncertainOverlayCell(
            board = updatedBoard,
            details = updatedDetails,
            after = coord,
            exclude = coord
        )
        val remainingUncertain = LiveCaptureSessionBus.uncertainCellsOf(updatedBoard, updatedDetails).size
        LiveCaptureSessionBus.updateState {
            it.copy(
                lastCapturedBoard = updatedBoard,
                lastAnalysisDetails = updatedDetails,
                selectedOverlayCell = nextUncertain,
                statusLine = if (remainingUncertain == 0) {
                    "Semua sel yakin — ketuk Lanjut!"
                } else {
                    "Sel (${coord.row + 1},${coord.col + 1}) → ${correctedColor.displayName} • sisa $remainingUncertain"
                }
            )
        }

        val effectiveMode = st.modeClassification?.mode ?: cfg.mode
        scope.launch(Dispatchers.Default) {
            if (detail != null) {
                onlineCalibrator.learnFromUserCorrection(st.activeProfile, correctedColor, detail.wbCorrectedHsv)
                val updatedSnap = store.update { snap ->
                    snap.copy(
                        normalPrototypes = onlineCalibrator.normalPrototypes(),
                        assistPrototypes = onlineCalibrator.assistPrototypes(),
                        manualCorrectedNormal = onlineCalibrator.manualCorrectedNormalColors(),
                        manualCorrectedAssist = onlineCalibrator.manualCorrectedAssistColors()
                    )
                }
                if (updatedSnap.optInLocalDatasetLogging) {
                    val predColor = when (val c = detail.content) {
                        is CellContent.ColorPiece -> c.color
                        is CellContent.SpecialPiece -> c.baseColor
                        else -> null
                    }
                    datasetStore.recordCellCorrection(
                        sample = CellPatchSample(
                            timestampMs = System.currentTimeMillis(),
                            profile = st.activeProfile.name,
                            row = coord.row,
                            col = coord.col,
                            rows = board.rows,
                            cols = board.cols,
                            rawHsv = detail.sampledHsv,
                            wbCorrectedHsv = detail.wbCorrectedHsv,
                            patchLab = HsvClassifier.hsvToLab(detail.wbCorrectedHsv),
                            predictedColor = predColor,
                            predictedConfidence = detail.confidence,
                            secondMargin = detail.secondMargin,
                            correctedColor = correctedColor
                        ),
                        optInEnabled = true
                    )
                }
                LiveCaptureSessionBus.notifyCalibrationChanged()
            }
            runSerialized {
                onDigestInvalidated()
                val eval = RecommendationEngineV2.evaluate(
                    board = updatedBoard,
                    mode = effectiveMode,
                    params = st.effectiveParams,
                    killSwitch = cfg.killSwitch,
                    thermalLevel = st.thermalLevel,
                    refillDistribution = refillDistribution,
                    boosterHysteresis = st.boosterTargetHysteresis
                )
                onApplyEvaluation(updatedBoard.structuralSignature(), eval)
            }
        }
    }

    fun playHapticCue(cue: HapticCue) {
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() != true) return
            val effect = when (cue) {
                HapticCue.TURN_READY -> VibrationEffect.createOneShot(45L, 110)
                HapticCue.LAST_MOVE -> VibrationEffect.createWaveform(
                    longArrayOf(0L, 45L, 55L, 70L),
                    intArrayOf(0, 140, 0, 190),
                    -1
                )
                HapticCue.BOOSTER_READY -> VibrationEffect.createWaveform(
                    longArrayOf(0L, 35L, 45L, 35L),
                    intArrayOf(0, 130, 0, 160),
                    -1
                )
            }
            vibrator.vibrate(effect)
        } catch (e: Exception) {
            Log.w(TAG, "Haptic cue gagal: ${e.message}")
        }
    }

    fun detachOverlays() {
        mainHandler.post {
            try {
                markerView?.takeIf { it.isAttachedToWindow }?.let { windowManager.removeView(it) }
            } catch (e: Exception) {
                Log.w(TAG, "remove marker: ${e.message}")
            }
            try {
                controlView?.takeIf { it.isAttachedToWindow }?.let { windowManager.removeView(it) }
            } catch (e: Exception) {
                Log.w(TAG, "remove control: ${e.message}")
            }
            markerView = null
            controlView = null
            controlParams = null
        }
        LiveCaptureSessionBus.setControlWindowRect(null)
        LiveCaptureSessionBus.setMarkerExcludeRects(emptyList())
    }

    companion object {
        private const val TAG = "LiveCaptureOverlay"
    }
}
