# Match Masters Advisor — Status Revisi & Audit

## Ringkasan Perbaikan Audit (31 Des 2026)

1. **Manifest, Metadata, & Pembersihan Kode Mati**:
   - Menghapus fitur spekulatif / UI mati (`NightBalanceGuard`, `ActionMirror`, `MatchRecap`, toggle dead kill-switch `enableOnlineCalibration`/`enableNightBalanceGuard`, drawer Setup Wizard usang, serta `AutoLoopCaptureStub`).
   - Memastikan manifest tetap offline & read-only tanpa `INTERNET`, `ACCESS_NETWORK_STATE`, maupun `AccessibilityService`, serta menambah cache snapshot in-memory `@Volatile` pada `CalibrationStore`.
2. **Perbaikan Engine (`MatchDetector`, `RecommendationEngineV2`, `MonteCarloRefill`)**:
   - Mengganti BFS 4-tetangga pada `MatchDetector` menjadi graf keterhubungan internal per bentuk (*shape-internal adjacency*) sehingga dua run paralel/terpisah yang bersentuhan tepi tidak pernah bergabung menjadi `BOMB` palsu.
   - Menambahkan logika giliran 2 langkah PvP (`keepsTurnBaseline` & `keepsTurnAfterMove`) yang turut menjadi bagian dari `SimCacheKey`, mengaktifkan evaluasi 2-Ply Beam saat sisa langkah terverifikasi `>= 2` dan menunda penalti PvP denial hingga langkah terakhir (`m == 1`).
3. **Isolasi Overlay & Eksklusi HUD (`OverlayMarkerView`, `HudVisualScanner`, `HudOcrReader`, `BoardSampler`)**:
   - Menghapus titik ghost cascade pada overlay dan membatasi sorotan swap primer ke bingkai tepi luar sel (`r >= 0.85`) plus panah/diamond di batas antar-sel agar sampling cincin warna `BoardSampler` tidak tercemar.
   - Mempublikasikan batas persegi panjang semua pil overlay (`markerExcludeRects`) bersama posisi bar kontrol melayang (`controlWindowRect`), memakai `NormalizedRoi.isValidExclude()`, lalu memblokirnya baik pada pemindai piksel HUD maupun pada crop & blok teks OCR ML Kit.
4. **Modularisasi Layanan Tangkapan & Gerbang Giliran Lawan**:
   - Memecah `LiveCaptureService` menjadi koordinator terpisah (`LiveCaptureService`, `LiveCaptureOverlayCoordinator`, `LiveCaptureHudCoordinator`, `LiveCaptureFrameProcessor`, dan `AutoLoopController`).
   - Menegakkan gerbang keras giliran lawan / layar non-game / `movesRemaining == 0` / `BLOCKED_SECURE` (`isHardBlockedForEvaluation` dan `canTriggerForceRecalcOnNullFrame`) pada seluruh jalur evaluasi, *force-recalc*, dan publikasi rekomendasi.
5. **Penguatan Audit Total (Memori, Fisika Kaskade, Defensive Bounds, & Rollback Overlay)**:
   - Menjaga penutupan aman `hudCoordinator.close()` di `LiveCaptureService.onDestroy()` serta memastikan daur ulang bitmap aman saat penghentian mendadak.
   - Menambahkan rollback atomik di `LiveCaptureOverlayCoordinator.attachOverlays()` agar tidak terjadi *ghost overlay* jika penempelan jendela kontrol gagal.
   - Menambahkan *defensive zero-dimension & buffer bounds guard* di `BoardSampler`, `SpecialDetector`, `PipReader`, `HsvClassifier`, dan `RecommendationEngineV2`.
   - Menyelaraskan arah ledakan kolom *Drillin' Down* terhadap *Anti-Gravity* serta memperluas penanganan kombo *Color Crystals* di `CascadeSimulator`.
6. **Penyempurnaan Lanjutan (Fase 1–4 & Tindak Lanjut Audit)**:
   - **Akurasi Input & Vision**: `userFallbackMode` pada `ModeClassifier`, deteksi strip 2–15 pip ketat di `PipReader`, validator lompatan langkah di `LiveCaptureHudCoordinator`, CIE Lab Delta-E + white-balance + kalibrasi drift-bounded per profil (`NORMAL`/`ASSIST`), arsitektur pluggable `TileClassifier`, prioritas `CROSSHAIR`/`LIGHTNING` di atas `BOMB`, serta penerusan `excludeRects` ke `SpecialDetector`.
   - **Akurasi Engine & Replay Benchmark**: Preset `DEEP`, `RefillSessionTracker`, fisika `blocker.isImmovable` / thaw-only / unlock / kombo `CROSSHAIR` & `FIREWORK`, EV kontinu, adaptive 2-Ply beam dalam Monte Carlo, serta `ReplayAccuracyBenchmarkTest` (18 skenario offline lulus 100%).
   - **Runtime, Overlay, ROI, Editor Manual, Preset, & Pembersihan**:
     - `LiveCaptureService`: promosi ulang `startForegroundNotification()` segera setelah token `MediaProjection` aktif jika percobaan awal gagal (`SecurityException` Android 14+).
     - `OverlayMarkerView` & `LiveCaptureOverlayCoordinator`: menjaga ukuran konten hasil tangkapan (`preferCapturedBounds`) pada mode Single-App / split-screen serta memindahkan diamond `CELL_CROSS` ke sudut sel di luar patch tengah (`distNorm < 0.32f`) disertai `recordPillExclude`.
     - `RoiTracker`: menyamakan batas dimensi grid menjadi `6..9` (`MIN_GRID_DIM..MAX_GRID_DIM`) selaras dengan `AutoBoardCalibrator`.
     - `ManualBoardPanel` & `QuickPreset`: membuka seluruh 15 `SpecialType`, menambah kuas & badge blocker (`frozen`, `locked`, `covered`, `counter`), serta menyimpan/memulihkan `modifiers`, `hotColor`, dan `totalRounds` secara kompatibel dengan JSON lama.
     - Menghapus kode yatim `ActiveSheet.SETTINGS`, `SettingsSheetContent`, dan `KillSwitchRow`, serta menyinkronkan dokumentasi.

## Verifikasi

- `testDebugUnitTest`: **247 tes, 0 gagal, 0 error, 1 dilewati** (termasuk `Phase1AccuracyTest`, `Phase2VisionAccuracyTest`, `Phase3EngineAccuracyTest`, `ReplayAccuracyBenchmarkTest`, dan `AuditFixesRegressionTest`).
  - 1 tes dilewati (`AutoBoardTrackingTest.realMatchMastersScreenshotDetectsExactLatticePipsAndColors`) karena fixture `.jpg` asli tidak disertakan di repositori.
- Kompilasi APK debug penuh terverifikasi lewat `./gradlew testDebugUnitTest assembleDebug`.
- Manifest gabungan tetap offline (`MANIFEST_OK_OFFLINE`): tanpa `INTERNET`, `ACCESS_NETWORK_STATE`, maupun `AccessibilityService`; model OCR ML Kit tetap bundled offline di perangkat.

## Batas yang Masih Ada

- Aturan yang diberikan belum menetapkan angka skor tiap mode, efek rinci semua booster/perk, atau peluang refill; ranking menggunakan bobot heuristik dan bukan skor resmi game.
- Tidak dilakukan uji instrumentasi visual pada perangkat Android fisik/emulator interaktif; alur dialog izin Android 14+ (Single-App / split-screen), promosi foreground, serta tampilan overlay pada resolusi tertentu tetap perlu diuji di perangkat fisik.
- Build yang diverifikasi adalah konfigurasi `debug` dengan `debug.keystore` lokal untuk pengembangan; gunakan keystore terpisah untuk build `release`.
