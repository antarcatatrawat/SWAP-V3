package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capture.LiveCaptureService
import com.example.capture.LiveCaptureSessionBus
import com.example.ui.ActiveSheet
import com.example.ui.MainScreen
import com.example.ui.SoloAdvisorViewModel
import com.example.ui.theme.MatchMastersAdvisorTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SoloAdvisorViewModel by viewModels()

    private var overlayGranted by mutableStateOf(false)
    private var notificationsGranted by mutableStateOf(true)

    private val overlaySettingsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshPermissions()
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        refreshPermissions()
    }

    private val mediaProjectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == RESULT_OK && data != null) {
            refreshPermissions()
            if (!overlayGranted) {
                LiveCaptureSessionBus.markServiceStopped("Izin Tampil di Atas Aplikasi belum aktif")
                viewModel.openSheet(ActiveSheet.PERMISSIONS)
                return@registerForActivityResult
            }
            val st = viewModel.uiState.value
            if (st.setupWizard.canStartOverlay || st.setupWizard.modeConfirmed) {
                LiveCaptureSessionBus.lockWizardBaseline(st.mode, st.params)
            }
            LiveCaptureSessionBus.stageOneTimeConsent(result.resultCode, data)
            val svcIntent = Intent(this, LiveCaptureService::class.java)
            ContextCompat.startForegroundService(this, svcIntent)
        } else {
            LiveCaptureSessionBus.markServiceStopped("Izin tangkap layar dibatalkan.")
        }
    }

    // Zero-permission Android Photo Picker
    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.loadTestScreenshot(uri)
            viewModel.openSheet(ActiveSheet.CALIBRATION)
        }
    }

    // SAF JSON Backup / Restore
    private val exportJsonLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportCalibrationToUri(uri)
    }

    private val importJsonLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importCalibrationFromUri(uri)
    }

    private val exportDatasetLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportDatasetToUri(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshPermissions()

        setContent {
            MatchMastersAdvisorTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                MainScreen(
                    state = state,
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    onStartOverlay = { requestStartOverlayFlow() },
                    onStopOverlay = { stopOverlayService() },
                    onRequestOverlayPermission = { openOverlayPermissionSettings() },
                    onRequestNotificationPermission = { requestNotifications() },
                    onPickScreenshot = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onExportJson = {
                        exportJsonLauncher.launch("match_masters_advisor_backup.json")
                    },
                    onImportJson = {
                        importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    },
                    onExportDataset = {
                        exportDatasetLauncher.launch("match_masters_local_dataset.json")
                    },
                    onMoveToGame = { moveTaskToGameOrBackground() },
                    viewModel = viewModel
                )
            }
        }
    }

    private fun moveTaskToGameOrBackground() {
        val launchIntent = runCatching {
            packageManager.getLaunchIntentForPackage("com.funtomic.matchmasters")
        }.getOrNull()
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            moveTaskToBack(true)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
    }

    private fun refreshPermissions() {
        overlayGranted = Settings.canDrawOverlays(this)
        notificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun requestStartOverlayFlow() {
        refreshPermissions()
        if (!overlayGranted) {
            viewModel.openSheet(ActiveSheet.PERMISSIONS)
            return
        }
        val mpManager = getSystemService(MediaProjectionManager::class.java)
        mediaProjectionLauncher.launch(mpManager.createScreenCaptureIntent())
    }

    private fun stopOverlayService() {
        val stopIntent = Intent(this, LiveCaptureService::class.java).apply {
            action = LiveCaptureService.ACTION_STOP
        }
        runCatching { startService(stopIntent) }
    }

    private fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlaySettingsLauncher.launch(intent)
    }

    private fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
