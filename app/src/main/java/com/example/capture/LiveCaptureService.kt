package com.example.capture

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import com.example.MainActivity
import com.example.R
import com.example.model.AutoLoopStopReason
import com.example.model.CalibrationSnapshot
import com.example.model.CalibrationStore
import com.example.model.ModifierId
import com.example.model.ThermalLevel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Strictly read-only foreground capture service using MediaProjection.
 * Registers MediaProjection.Callback BEFORE createVirtualDisplay, delegates
 * overlay, HUD/OCR, and board frame evaluation to focused coordinators.
 */
class LiveCaptureService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var store: CalibrationStore
    private lateinit var powerManager: PowerManager
    private lateinit var overlayCoordinator: LiveCaptureOverlayCoordinator
    private lateinit var hudCoordinator: LiveCaptureHudCoordinator
    private lateinit var frameProcessor: LiveCaptureFrameProcessor

    private val autoLoop = AutoLoopController(nonGameHideThreshold = 3)

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null

    private val readerLock = Any()
    private val processorMutex = Mutex()
    @Volatile
    private var frameInUse = false
    private var reusableBitmap: Bitmap? = null
    private var reusableCroppedBitmap: Bitmap? = null
    private var reusableCropCanvas: Canvas? = null
    private val srcCropRect = Rect()
    private val dstCropRect = Rect()
    private val cropCopyPaint = Paint().apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
        isFilterBitmap = false
    }
    private var analysisJob: Job? = null
    private var observerJob: Job? = null
    private var thermalListener: Any? = null
    private var screenOffReceiverRegistered = false
    @Volatile
    private var stopHandled = false

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                Log.i(TAG, "Layar mati — menghentikan tangkapan dengan rapi")
                stopSelfCleanly(null, AutoLoopStopReason.SCREEN_OFF)
            }
        }
    }

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            Log.i(TAG, "MediaProjection berhenti dari sistem")
            stopSelfCleanly(null)
        }

        override fun onCapturedContentResize(width: Int, height: Int) {
            if (width > 0 && height > 0 &&
                (width != overlayCoordinator.screenW || height != overlayCoordinator.screenH)
            ) {
                overlayCoordinator.updateCapturedSize(width, height)
                recreateSurfaceForResize(width, height)
                val snap = store.load()
                val resRoi = snap.roiForProfile(CalibrationSnapshot.resolutionKey(width, height))
                scope.launch {
                    processorMutex.withLock {
                        if (stopHandled) return@withLock
                        frameProcessor.resetForResize(resRoi)
                        hudCoordinator.resetForResize()
                        overlayCoordinator.syncDisplayBoundsOnResize()
                        LiveCaptureSessionBus.requestRecalibrate()
                        LiveCaptureSessionBus.updateState {
                            it.copy(
                                lastCapturedBoard = null,
                                lastEvaluation = null,
                                recommendations = emptyList(),
                                primaryRecommendation = null,
                                status = CaptureStatus.STABILIZING,
                                statusLine = "Orientasi berubah — menstabilkan papan..."
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        store = CalibrationStore(this)
        powerManager = getSystemService(PowerManager::class.java)
        val windowManager = getSystemService(WindowManager::class.java)

        val datasetStore = com.example.model.LocalTrainingDatasetStore(this)
        overlayCoordinator = LiveCaptureOverlayCoordinator(this, windowManager, store, datasetStore)
        hudCoordinator = LiveCaptureHudCoordinator(store, autoLoop)
        frameProcessor = LiveCaptureFrameProcessor(store, autoLoop, datasetStore) { stopHandled }

        overlayCoordinator.updateDisplayMetrics()
        val snap = store.load()
        val resKey = CalibrationSnapshot.resolutionKey(overlayCoordinator.screenW, overlayCoordinator.screenH)
        val initialRoi = snap.roiForProfile(resKey)
        frameProcessor.initFromSnapshot(snap, initialRoi)

        val existingCfg = LiveCaptureSessionBus.config.value
        val isSuperSizedInitial = ModifierId.SUPER_SIZED in existingCfg.params.activeModifiers ||
            existingCfg.params.selectedOfficialModeId == "super_sized" ||
            (existingCfg.params.selectedOfficialModeId == null && snap.boardRows in 8..9)
        val initialGridDim = if (isSuperSizedInitial) snap.superSizedGridSize.coerceIn(8, 9) else 7

        LiveCaptureSessionBus.setControlPosition(snap.controlXFrac, snap.controlYFrac)
        LiveCaptureSessionBus.updateConfig { cfg ->
            cfg.copy(
                roi = initialRoi,
                pipStrip = snap.pipStrip,
                rows = initialGridDim,
                cols = initialGridDim,
                superSizedGridSize = snap.superSizedGridSize,
                paletteSize = snap.paletteSize,
                assistOption = snap.assistOption,
                killSwitch = snap.killSwitch,
                autoTrackRoiEnabled = snap.autoTrackRoiEnabled
            )
        }
        registerThermalListener()
        registerScreenOffReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelfCleanly(null)
            return START_NOT_STICKY
        }

        // Promote to foreground immediately before permission/consent checks so
        // ContextCompat.startForegroundService never hits ForegroundServiceDidNotStartInTimeException.
        var fgStarted = false
        try {
            startForegroundNotification()
            fgStarted = true
        } catch (e: SecurityException) {
            Log.w(TAG, "Promosi foreground tertunda sebelum token MediaProjection aktif: ${e.message}")
        }

        if (!Settings.canDrawOverlays(this)) {
            Log.w(TAG, "Izin overlay belum diberikan")
            stopSelfCleanly("Izin Tampil di Atas Aplikasi belum aktif")
            return START_NOT_STICKY
        }

        val consent = LiveCaptureSessionBus.consumeOneTimeConsent()
        if (consent == null) {
            Log.w(TAG, "Token izin MediaProjection tidak tersedia atau sudah terpakai")
            stopSelfCleanly("Izin tangkap layar perlu diminta ulang")
            return START_NOT_STICKY
        }

        overlayCoordinator.updateDisplayMetrics()

        try {
            val mpManager = getSystemService(MediaProjectionManager::class.java)
            val projection = mpManager.getMediaProjection(consent.first, consent.second)
            if (projection == null) {
                stopSelfCleanly("Sistem menolak sesi MediaProjection")
                return START_NOT_STICKY
            }
            mediaProjection = projection
            if (shouldRetryForegroundPromotion(fgStarted)) {
                try {
                    startForegroundNotification()
                    fgStarted = true
                } catch (e: Exception) {
                    Log.e(TAG, "Promosi foreground gagal setelah token MediaProjection aktif: ${e.message}")
                    stopSelfCleanly("Layanan tangkap layar gagal aktif di latar depan")
                    return START_NOT_STICKY
                }
            }
            val thread = HandlerThread("CaptureFrameThread").apply { start() }
            captureThread = thread
            captureHandler = Handler(thread.looper)

            // CRITICAL: Register callback BEFORE createVirtualDisplay (Android 14+ requirement)
            projection.registerCallback(projectionCallback, captureHandler)

            overlayCoordinator.attachOverlays(
                isStopHandled = { stopHandled },
                onStopRequested = { err -> stopSelfCleanly(err) },
                onFreezeCellCorrected = { coord, color ->
                    overlayCoordinator.applyOverlayCellCorrection(
                        coord = coord,
                        correctedColor = color,
                        scope = scope,
                        onlineCalibrator = frameProcessor.onlineCalibrator,
                        runSerialized = { block ->
                            processorMutex.withLock {
                                try {
                                    if (!stopHandled) block()
                                } finally {
                                    if (stopHandled) {
                                        hudCoordinator.clearSessionState()
                                        frameProcessor.clearSessionState()
                                    }
                                }
                            }
                        },
                        onDigestInvalidated = { frameProcessor.invalidateDigest() },
                        onApplyEvaluation = { sig, eval ->
                            frameProcessor.applyEvaluation(sig, eval, isManualFreezeCorrection = true)
                        },
                        refillDistribution = frameProcessor.refillTracker.current()
                    )
                }
            )
            createOrUpdateVirtualDisplay()

            val snapCfg = LiveCaptureSessionBus.config.value
            val snapSt = LiveCaptureSessionBus.state.value
            hudCoordinator.resetForNewSession(snapCfg, snapSt, System.currentTimeMillis())

            autoLoop.startSession()
            val loopSnap = autoLoop.onConsentGranted()
            LiveCaptureSessionBus.updateState {
                it.copy(
                    isServiceRunning = true,
                    isPaused = false,
                    autoLoopState = loopSnap.state,
                    status = CaptureStatus.STABILIZING,
                    statusLine = loopSnap.statusMessage,
                    lastErrorReason = null
                )
            }
            startObserversAndLoop()
        } catch (e: Exception) {
            Log.e(TAG, "Gagal memulai LiveCaptureService", e)
            stopSelfCleanly("Gagal memulai tangkapan: ${e.message ?: "kesalahan sistem"}")
        }

        return START_NOT_STICKY
    }

    private fun startForegroundNotification() {
        val channelId = "live_capture_channel"
        val nm = getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(channelId) == null) {
            nm.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, LiveCaptureService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, channelId)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(R.drawable.ic_advisor_notif)
            .setContentIntent(openIntent)
            .addAction(
                Notification.Action.Builder(
                    null,
                    getString(R.string.btn_stop_overlay),
                    stopIntent
                ).build()
            )
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun computeCaptureSize(rawW: Int, rawH: Int): Pair<Int, Int> {
        val safeW = rawW.coerceAtLeast(360)
        val safeH = rawH.coerceAtLeast(360)
        val shortSide = minOf(safeW, safeH)
        val scale = if (shortSide > 720) 720f / shortSide.toFloat() else 1f
        val capW = (safeW * scale).toInt().coerceAtLeast(360) and 1.inv()
        val capH = (safeH * scale).toInt().coerceAtLeast(360) and 1.inv()
        return capW to capH
    }

    private fun createOrUpdateVirtualDisplay() {
        val (capW, capH) = computeCaptureSize(overlayCoordinator.screenW, overlayCoordinator.screenH)
        synchronized(readerLock) {
            val reader = ImageReader.newInstance(capW, capH, PixelFormat.RGBA_8888, 2)
            val oldReader = imageReader
            val vd = virtualDisplay
            if (vd == null) {
                virtualDisplay = mediaProjection?.createVirtualDisplay(
                    "MatchMastersAdvisorVD",
                    capW,
                    capH,
                    overlayCoordinator.screenDpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    reader.surface,
                    null,
                    captureHandler
                )
            } else {
                vd.resize(capW, capH, overlayCoordinator.screenDpi)
                vd.surface = reader.surface
            }
            oldReader?.close()
            imageReader = reader
        }
    }

    private fun recreateSurfaceForResize(width: Int, height: Int) {
        try {
            val (capW, capH) = computeCaptureSize(width, height)
            synchronized(readerLock) {
                val newReader = ImageReader.newInstance(capW, capH, PixelFormat.RGBA_8888, 2)
                virtualDisplay?.resize(capW, capH, overlayCoordinator.screenDpi)
                virtualDisplay?.surface = newReader.surface
                imageReader?.close()
                imageReader = newReader
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gagal resize VirtualDisplay: ${e.message}", e)
            LiveCaptureSessionBus.updateState { it.copy(lastErrorReason = "Resize layar gagal: ${e.message}") }
        }
    }

    private fun startObserversAndLoop() {
        observerJob = scope.launch(Dispatchers.Main) {
            combine(LiveCaptureSessionBus.state, LiveCaptureSessionBus.config) { st, cfg -> st to cfg }
                .collectLatest { (st, cfg) ->
                    if (stopHandled) return@collectLatest
                    overlayCoordinator.renderUpdate(st, cfg)
                }
        }

        analysisJob = scope.launch {
            var lastRecalcTrigger = 0L
            var wasPaused = false
            while (LiveCaptureSessionBus.state.value.isServiceRunning) {
                if (!Settings.canDrawOverlays(this@LiveCaptureService)) {
                    stopSelfCleanly("Izin overlay dicabut saat sesi berjalan")
                    break
                }

                val st = LiveCaptureSessionBus.state.value
                val cfg = LiveCaptureSessionBus.config.value
                val nowLoopMs = System.currentTimeMillis()
                if (st.matchLockToastText != null && st.matchLockToastUntilMs > 0L && nowLoopMs > st.matchLockToastUntilMs) {
                    LiveCaptureSessionBus.updateState { cur ->
                        if (cur.matchLockToastUntilMs == st.matchLockToastUntilMs) {
                            cur.copy(matchLockToastText = null, matchLockToastUntilMs = 0L)
                        } else cur
                    }
                }
                if (st.isPaused) {
                    if (st.isBoardFrozenForCorrection &&
                        st.forceRecalcTrigger != 0L &&
                        st.forceRecalcTrigger != lastRecalcTrigger
                    ) {
                        lastRecalcTrigger = st.forceRecalcTrigger
                        processorMutex.withLock {
                            frameProcessor.processNullFrameForceRecalc(cfg, st)
                        }
                    }
                    wasPaused = true
                    delay(350L)
                    continue
                }
                if (wasPaused) {
                    wasPaused = false
                    processorMutex.withLock {
                        frameProcessor.resetAfterResume()
                    }
                }

                val frame = acquireLatestBitmap()
                if (frame != null) {
                    try {
                        processorMutex.withLock {
                            frameProcessor.processFrame(
                                frame = frame,
                                cfg = cfg,
                                st = st,
                                screenW = overlayCoordinator.screenW,
                                screenH = overlayCoordinator.screenH,
                                hudCoordinator = hudCoordinator,
                                onHapticCue = { cue -> overlayCoordinator.playHapticCue(cue) }
                            )
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "Kesalahan saat memproses frame", e)
                        frameProcessor.invalidateDigest()
                        LiveCaptureSessionBus.updateState {
                            it.copy(lastErrorReason = "Kesalahan frame: ${e.message}")
                        }
                    } finally {
                        val shouldRecycle = synchronized(readerLock) {
                            frameInUse = false
                            val isServiceActive = LiveCaptureSessionBus.state.value.isServiceRunning
                            ((frame !== reusableBitmap && frame !== reusableCroppedBitmap) || !isServiceActive) && !frame.isRecycled
                        }
                        if (shouldRecycle) {
                            frame.recycle()
                        }
                    }
                } else if (st.forceRecalcTrigger != 0L && st.forceRecalcTrigger != lastRecalcTrigger) {
                    lastRecalcTrigger = st.forceRecalcTrigger
                    processorMutex.withLock {
                        frameProcessor.processNullFrameForceRecalc(cfg, st)
                    }
                }

                val latestSt = LiveCaptureSessionBus.state.value
                val baseIntervalMs = when (latestSt.thermalLevel) {
                    ThermalLevel.NORMAL -> 320L
                    ThermalLevel.LIGHT -> 420L
                    ThermalLevel.MODERATE -> 550L
                    ThermalLevel.SEVERE -> 750L
                }
                val intervalMs = when {
                    latestSt.isNonGameHidden -> maxOf(baseIntervalMs, 900L)
                    latestSt.status == CaptureStatus.OPPONENT_TURN -> maxOf(baseIntervalMs, 550L)
                    else -> baseIntervalMs
                }
                delay(intervalMs)
            }
        }
    }

    private fun acquireLatestBitmap(): Bitmap? = synchronized(readerLock) {
        val reader = imageReader ?: return null
        val image = try {
            reader.acquireLatestImage()
        } catch (e: Exception) {
            Log.w(TAG, "acquireLatestImage gagal: ${e.message}")
            return null
        } ?: return null

        return try {
            val plane = image.planes.firstOrNull() ?: return null
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val w = image.width
            val h = image.height
            if (w <= 0 || h <= 0 || pixelStride <= 0 || rowStride < pixelStride * w) {
                return null
            }
            val rowPadding = (rowStride - pixelStride * w).coerceAtLeast(0)
            val paddedW = w + rowPadding / pixelStride
            val paddedBitmap = reusableBitmap?.takeIf {
                !it.isRecycled && it.width == paddedW && it.height == h
            } ?: Bitmap.createBitmap(paddedW, h, Bitmap.Config.ARGB_8888).also {
                if (!frameInUse) {
                    reusableBitmap?.takeIf { old -> !old.isRecycled }?.recycle()
                }
                reusableBitmap = it
            }
            buffer.rewind()
            paddedBitmap.copyPixelsFromBuffer(buffer)
            val out = if (rowPadding == 0) {
                paddedBitmap
            } else {
                val cropped = reusableCroppedBitmap?.takeIf {
                    !it.isRecycled && it.width == w && it.height == h
                } ?: Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
                    if (!frameInUse) {
                        reusableCroppedBitmap?.takeIf { old -> !old.isRecycled }?.recycle()
                    }
                    reusableCroppedBitmap = it
                }
                val canvas = reusableCropCanvas?.also { it.setBitmap(cropped) }
                    ?: Canvas(cropped).also { reusableCropCanvas = it }
                srcCropRect.set(0, 0, w, h)
                dstCropRect.set(0, 0, w, h)
                canvas.drawBitmap(paddedBitmap, srcCropRect, dstCropRect, cropCopyPaint)
                cropped
            }
            frameInUse = true
            out
        } finally {
            image.close()
        }
    }

    private fun registerThermalListener() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val listener = PowerManager.OnThermalStatusChangedListener { status ->
                val level = when {
                    status >= PowerManager.THERMAL_STATUS_SEVERE -> ThermalLevel.SEVERE
                    status >= PowerManager.THERMAL_STATUS_MODERATE -> ThermalLevel.MODERATE
                    status >= PowerManager.THERMAL_STATUS_LIGHT -> ThermalLevel.LIGHT
                    else -> ThermalLevel.NORMAL
                }
                LiveCaptureSessionBus.updateState { it.copy(thermalLevel = level) }
            }
            thermalListener = listener
            try {
                powerManager.addThermalStatusListener(listener)
            } catch (e: Exception) {
                Log.w(TAG, "Gagal pasang thermal listener: ${e.message}")
            }
        }
    }

    private fun registerScreenOffReceiver() {
        val filter = IntentFilter(Intent.ACTION_SCREEN_OFF)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(screenOffReceiver, filter, RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(screenOffReceiver, filter)
            }
            screenOffReceiverRegistered = true
        } catch (e: Exception) {
            Log.w(TAG, "Gagal daftar screen-off receiver: ${e.message}")
        }
    }

    @Synchronized
    private fun stopSelfCleanly(
        errorReason: String?,
        stopReasonOverride: AutoLoopStopReason? = null
    ) {
        if (stopHandled) return
        stopHandled = true
        analysisJob?.cancel()
        observerJob?.cancel()
        LiveCaptureSessionBus.clearConsent()
        overlayCoordinator.detachOverlays()

        synchronized(readerLock) {
            try { virtualDisplay?.release() } catch (e: Exception) { Log.w(TAG, "release VD: ${e.message}") }
            virtualDisplay = null
            try { imageReader?.close() } catch (e: Exception) { Log.w(TAG, "close reader: ${e.message}") }
            imageReader = null
            if (!frameInUse) {
                reusableBitmap?.takeIf { !it.isRecycled }?.recycle()
                reusableCroppedBitmap?.takeIf { !it.isRecycled }?.recycle()
            }
            reusableBitmap = null
            reusableCroppedBitmap = null
            reusableCropCanvas = null
        }
        try {
            mediaProjection?.unregisterCallback(projectionCallback)
            mediaProjection?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "stop MP: ${e.message}")
        }
        mediaProjection = null

        captureThread?.quitSafely()
        captureThread = null
        captureHandler = null

        autoLoop.onCleanExit(
            stopReasonOverride ?: when {
                errorReason?.contains("FLAG_SECURE", ignoreCase = true) == true -> AutoLoopStopReason.FLAG_SECURE
                errorReason?.contains("izin", ignoreCase = true) == true -> AutoLoopStopReason.PERMISSION_REVOKED
                else -> AutoLoopStopReason.USER_STOP
            }
        )
        if (processorMutex.tryLock()) {
            try {
                hudCoordinator.clearSessionState()
                frameProcessor.clearSessionState()
            } finally {
                processorMutex.unlock()
            }
        } else {
            scope.launch {
                processorMutex.withLock {
                    if (stopHandled) {
                        hudCoordinator.clearSessionState()
                        frameProcessor.clearSessionState()
                    }
                }
            }
        }
        LiveCaptureSessionBus.markServiceStopped(errorReason)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopSelfCleanly(null)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            (thermalListener as? PowerManager.OnThermalStatusChangedListener)?.let {
                try {
                    powerManager.removeThermalStatusListener(it)
                } catch (e: Exception) {
                    Log.w(TAG, "Gagal melepas thermal listener: ${e.message}")
                }
            }
        }
        if (screenOffReceiverRegistered) {
            try {
                unregisterReceiver(screenOffReceiver)
            } catch (e: Exception) {
                Log.w(TAG, "Gagal melepas screen-off receiver: ${e.message}")
            }
            screenOffReceiverRegistered = false
        }
        if (::hudCoordinator.isInitialized) {
            hudCoordinator.close()
        }
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "LiveCaptureService"
        private const val NOTIF_ID = 2041
        const val ACTION_STOP = "com.aistudio.soloadvisor.kqvxmt.action.STOP_CAPTURE"

        internal fun shouldRetryForegroundPromotion(fgStarted: Boolean): Boolean = !fgStarted
    }
}
