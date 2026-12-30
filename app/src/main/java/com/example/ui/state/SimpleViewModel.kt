package com.example.ui.state

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.BatteryManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.bridge.CommandLogEntry
import com.example.bridge.CommandResult
import com.example.bridge.GameBridge
import com.example.bridge.ExternalGameLauncher
import com.example.bridge.GameDataVersion
import com.example.bridge.MenuItem
import com.example.bridge.AndroidGameBridgeStub
import com.example.bridge.BinderGameBridge
import com.example.bridge.RuntimeLaunchPolicy
import com.example.bridge.RuntimeLaunchRequest
import com.example.bridge.RuntimeSessionGate
import com.example.bridge.BridgeStatus
import com.example.bridge.SessionMode
import com.example.data.AppLanguage
import com.example.data.AuxiliaryData
import com.example.data.EnbCatalog
import com.example.data.GameCliSettings
import com.example.data.GamepadConfigState
import com.example.data.MenuCatalog
import com.example.data.NfsBlinkerState
import com.example.data.NfsGaugeAssetLoader
import com.example.data.NfsGaugeAssets
import com.example.data.NfsGaugeConfig
import com.example.data.NfsSkinId
import com.example.data.NfsSpeedUnit
import com.example.data.DriftConfig
import com.example.data.DriftHotkey
import com.example.data.DriftSliders
import com.example.data.FourByFourSliders
import com.example.data.HandlingBackupStore
import com.example.data.HandlingMode
import com.example.data.NosConfig
import com.example.data.NosGamepadButton
import com.example.data.WheelieSliders
import com.example.data.SaveSlotRecord
import com.example.data.ShvPluginRecord
import com.example.data.SimplePrefs
import com.example.data.UpdateFileItem
import com.example.ui.theme.BackgroundPresetId
import com.example.ui.theme.TrainerThemeId
import com.example.ui.theme.TrainerWallpaperPreset
import com.example.ui.theme.UiDesignStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

enum class RailTab {
    HOME, SEARCH, FAVORITES, HISTORY, ACTIVE, SETTINGS
}

enum class LauncherTab {
    HOME, SAVES, MODS, SETTINGS
}

enum class ModsSection(val label: String) {
    KOLEKSI("Koleksi"),
    KENDARAAN("Kendaraan"),
    CADANGAN("Cadangan"),
    RADIO("Radio"),
    MESIN("Mesin"),
    PERAWATAN("Perawatan"),
    EXTRA("Extra"),
    RIWAYAT("Riwayat"),
    SETELAN("Setelan"),
    PLUGINS("Plugins")
}

enum class LauncherSettingsSection(val label: String) {
    GRAFIS("Grafis"),
    KONTROL("Kontrol sentuh"),
    SISTEM("Sistem"),
    BENCHMARK("Hasil Uji Performa"),
    PEMBARUAN("Pembaruan"),
    ABOUT("About")
}

enum class WorkspaceModal {
    NONE, ENB, LAUNCHER_SAVES, GAME_GRAPHICS, MODS_PLUGINS, UPDATES, QUICK_EDIT
}

data class SimpleUiState(
    val themeId: TrainerThemeId = TrainerThemeId.IOS_GLASS,
    val uiDesignStyle: UiDesignStyle = UiDesignStyle.IOS_GLASS,
    val language: AppLanguage = AppLanguage.ID,
    val backgroundPreset: BackgroundPresetId = BackgroundPresetId.HOLD_NEUTRAL,
    val customBackground: ImageBitmap? = null,
    val trainerWallpaperPreset: TrainerWallpaperPreset = TrainerWallpaperPreset.GLASS_NEUTRAL,
    val customTrainerWallpaper: ImageBitmap? = null,
    val toggleColorId: String = "ios_green",
    val customAccentId: String? = null,
    val customTitleColorId: String? = null,
    val glassOpacity: Float = 0.58f,
    val trainerOpacity: Float = 0.58f,
    val backgroundBlur: Float = 22f,
    val trainerBlur: Float = 16f,
    val glassEnabled: Boolean = true,
    val specularIntensity: Float = 0.96f,
    val uiScale: Float = 1.0f,
    val hapticsEnabled: Boolean = true,
    val showTelemetry: Boolean = false,
    val showHudClock: Boolean = true,
    val showHudFps: Boolean = true,
    val showHudTemp: Boolean = true,
    val showHudRam: Boolean = false,
    val showSpeedometer: Boolean = false,
    val menuPosition: Int = 0, // 0 center, 1 left, 2 right
    val trainerWidthPercent: Int = 76,   // 48..98% of landscape screen width
    val trainerHeightPercent: Int = 88,  // 56..98% of landscape screen height
    val trainerEnabled: Boolean = true,
    val sessionMode: SessionMode = SessionMode.STORY,
    val gameVersion: GameDataVersion = GameDataVersion.V1_61_1,
    val bridgeConnected: Boolean = false,
    val runtimeSessionId: String? = null,
    val showOnboarding: Boolean = false,
    val overlayPermGranted: Boolean = false,
    val notifPermGranted: Boolean = false,
    // Launcher-first architecture: app opens on Launcher, enters In-Game when PLAY/LAUNCH completes
    val isInGame: Boolean = false,
    val launcherTab: LauncherTab = LauncherTab.HOME,
    val modsSection: ModsSection = ModsSection.KOLEKSI,
    val modsEnabled: Boolean = true,
    val modsSearch: String = "",
    val modsFilter: Int = 0, // 0 Semua, 1 Aktif, 2 Nonaktif
    val launcherSettingsSection: LauncherSettingsSection = LauncherSettingsSection.GRAFIS,
    val selectedSaveId: String? = null,
    val isMinimized: Boolean = false,
    val activeTab: RailTab = RailTab.HOME,
    val activeModal: WorkspaceModal = WorkspaceModal.NONE,
    val submenuStack: List<String> = emptyList(),
    val searchQuery: String = "",
    val searchOnlyAvailable: Boolean = false,
    val selectedItem: MenuItem? = null,
    val confirmPendingItem: MenuItem? = null,
    val toastMessage: String? = null,
    val toastIsError: Boolean = false,
    val commandInFlight: Boolean = false,
    val toggleStates: Map<String, Boolean> = emptyMap(),
    val sliderValues: Map<String, Float> = EnbCatalog.sliders.associate { it.key to it.defaultValue },
    val selectIndices: Map<String, Int> = emptyMap(),
    val textValues: Map<String, String> = emptyMap(),
    val colorValues: Map<String, Long> = emptyMap(),
    val enbToggles: Map<String, Boolean> = EnbCatalog.toggles.associate { it.key to it.defaultValue },
    val enbOptions: Map<String, Int> = EnbCatalog.options.associate { it.key to it.defaultIndex },
    val favorites: Set<String> = setOf("pl_god", "ext_veh_fix_all", "tp_waypoint"),
    val quickActionKeys: List<String> = listOf("pl_god", "ext_veh_fix_all", "tp_waypoint"),
    val historyLog: List<CommandLogEntry> = emptyList(),
    val plugins: List<ShvPluginRecord> = emptyList(),
    val saves: List<SaveSlotRecord> = emptyList(),
    val cliSettings: GameCliSettings = GameCliSettings(),
    val touchThemeId: String = "kontur",
    val gamepadConfig: GamepadConfigState = GamepadConfigState(),
    val releaseJsonText: String = "",
    val updateFiles: List<UpdateFileItem> = emptyList(),
    val updateCheckResult: String? = null,
    val launchLogs: List<String> = emptyList(),
    val isLaunching: Boolean = false,
    val launchProgress: Float = 0f,
    val launchStepIndex: Int = 0,
    val launchTotalSteps: Int = 7,
    val launchCurrentLabel: String = "",
    val benchmarkSummary: String? = "Belum tersedia — runtime telemetry belum terintegrasi.",
    val telemetryClock: String = "--:--:--",
    val telemetryFps: Int = -1,
    val telemetryRamMb: Float = -1f,
    val telemetryTempC: Float = -1f,
    val nfsGauge: NfsGaugeConfig = NfsGaugeConfig(),
    val nfsAssets: NfsGaugeAssets? = null,
    val nfsBlinkPhaseOn: Boolean = true,
    val nos: NosConfig = NosConfig(),
    val drift: DriftConfig = DriftConfig(),
    val knvj: KnvjUiState = KnvjUiState()
)

class SimpleViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        /**
         * Hook integrasi launcher asli:
         * Isi sebelum MainActivity dibuat untuk mengganti bridge yang terputus
         * dengan implementasi Binder/JNI nyata (mis. AndroidGameBridge).
         */
        @Volatile
        var bridgeProvider: (() -> GameBridge)? = null

        /**
         * Hook opsional saat tombol PLAY / LAUNCH selesai atau siap membuka proses game asli.
         * Mengembalikan true jika peluncuran ditangani launcher asli.
         */
        @Volatile
        @Deprecated("Use the session-correlated onRuntimeLaunchRequested callback.")
        var onRealLaunchRequested: ((mode: SessionMode, version: GameDataVersion, trainerEnabled: Boolean) -> Boolean)? = null

        /** Must start an authorized runtime and pass its launch request unchanged to :game. */
        @Volatile
        var onRuntimeLaunchRequested: ((RuntimeLaunchRequest) -> Boolean)? = null
    }

    private val prefs = SimplePrefs(application.applicationContext)
    private val bridge: GameBridge = runCatching { bridgeProvider?.invoke() }.getOrNull() ?: BinderGameBridge(application)
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _uiState = MutableStateFlow(
        SimpleUiState(
            themeId = prefs.themeId,
            uiDesignStyle = prefs.uiDesignStyle,
            language = prefs.language,
            backgroundPreset = prefs.backgroundPreset,
            trainerWallpaperPreset = prefs.trainerWallpaperPreset,
            toggleColorId = prefs.toggleColorId,
            customAccentId = prefs.customAccentId,
            customTitleColorId = prefs.customTitleColorId,
            glassOpacity = prefs.glassOpacity,
            trainerOpacity = prefs.trainerOpacity,
            backgroundBlur = prefs.backgroundBlur,
            trainerBlur = prefs.trainerBlur,
            glassEnabled = prefs.glassEnabled,
            specularIntensity = prefs.specularIntensity,
            uiScale = prefs.uiScale,
            hapticsEnabled = prefs.hapticsEnabled,
            showTelemetry = prefs.showTelemetry,
            showHudClock = prefs.showHudClock,
            showHudFps = prefs.showHudFps,
            showHudTemp = prefs.showHudTemp,
            showHudRam = prefs.showHudRam,
            showSpeedometer = prefs.showSpeedometer,
            nfsGauge = NfsGaugeConfig(
                skinId = NfsSkinId.fromId(prefs.nfsSkinId),
                speedUnit = NfsSpeedUnit.fromId(prefs.nfsSpeedUnitId),
                scalePercent = prefs.nfsScalePercent,
                transparencyPercent = prefs.nfsTransparencyPercent,
                posX = prefs.nfsPosX,
                posY = prefs.nfsPosY,
                lockPosition = prefs.nfsLockPosition,
                nightLight = prefs.nfsNightLight,
                shiftIndicators = prefs.nfsShiftIndicators,
                blinkersEnabled = prefs.nfsBlinkersEnabled,
                hideOutsideVehicle = prefs.nfsHideOutsideVehicle,
                enableCustomBg = prefs.nfsCustomBg
            ),
            nos = NosConfig(
                enabled = prefs.nosEnabled,
                tankSize = prefs.nosTankSize.coerceIn(1, 10),
                boostForcePercent = prefs.nosBoostForcePercent.coerceIn(50, 250),
                autoRecharge = prefs.nosAutoRecharge,
                screenEffect = prefs.nosScreenEffect,
                exhaustEffect = prefs.nosExhaustEffect,
                engineDamage = prefs.nosEngineDamage,
                posX = prefs.nosPosX,
                posY = prefs.nosPosY,
                lockPosition = prefs.nosLockPosition,
                scalePercent = prefs.nosScalePercent.coerceIn(55, 145),
                transparencyPercent = prefs.nosTransparencyPercent.coerceIn(25, 100),
                gamepadEnabled = prefs.nosGamepadEnabled,
                padKey1 = NosGamepadButton.fromControlId(prefs.nosPadKey1Id, NosGamepadButton.DPAD_RIGHT),
                padKey2 = NosGamepadButton.fromControlId(prefs.nosPadKey2Id, NosGamepadButton.A)
            ),
            drift = DriftConfig(
                mode = HandlingMode.fromId(prefs.driftModeId),
                lastActiveMode = HandlingMode.fromId(prefs.driftLastActiveModeId).let { if (it == HandlingMode.OFF) HandlingMode.DRIFT else it },
                hotkey = DriftHotkey.fromLabel(prefs.driftHotkey),
                reduceDamage = prefs.driftReduceDamage,
                drift = DriftSliders(
                    tractionCurveLateral = prefs.driftTractionLateral,
                    driveBias = prefs.driftDriveBias,
                    maxSteerAngle = prefs.driftSteerAngle,
                    suspensionRaise = prefs.driftSuspRaise,
                    handbrakeForce = prefs.driftHandbrake,
                    suspensionForce = prefs.driftSuspForce
                ),
                wheelie = WheelieSliders(
                    wheelieForce = prefs.wheelieForce,
                    accelerationForce = prefs.wheelieAccel,
                    brakeForce = prefs.wheelieBrake,
                    suspensionRaise = prefs.wheelieSuspRaise,
                    suspensionForce = prefs.wheelieSuspForce
                ),
                fourByFour = FourByFourSliders(
                    brakeForce = prefs.offroadBrake,
                    driveBias = prefs.offroadDriveBias,
                    suspensionRaise = prefs.offroadSuspRaise,
                    suspensionForce = prefs.offroadSuspForce,
                    mass = prefs.offroadMass
                )
            ),
            menuPosition = prefs.menuPosition,
            trainerWidthPercent = prefs.trainerWidthPercent,
            trainerHeightPercent = prefs.trainerHeightPercent,
            trainerEnabled = prefs.trainerEnabled,
            showOnboarding = false,
            overlayPermGranted = android.provider.Settings.canDrawOverlays(application),
            notifPermGranted = android.os.Build.VERSION.SDK_INT < 33 || application.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED,
            favorites = prefs.favorites,
            quickActionKeys = prefs.quickActions,
            touchThemeId = prefs.touchThemeId,
            sliderValues = buildMap {
                MenuCatalog.allItems.forEach { put(it.key, it.defaultValue) }
                EnbCatalog.sliders.forEach { put(it.key, it.defaultValue) }
            },
            selectIndices = MenuCatalog.allItems.associate { it.key to it.defaultValue.toInt() }
        )
    )
    val uiState: StateFlow<SimpleUiState> = _uiState.asStateFlow()

    private var logCounter = 1L
    private var launchJob: Job? = null
    private var launchGeneration = 0L

    val knvj: KnvjController = KnvjController(
        app = application,
        scope = viewModelScope,
        getGameVersion = { _uiState.value.gameVersion },
        getState = { _uiState.value.knvj },
        updateState = { transform -> _uiState.update { it.copy(knvj = transform(it.knvj)) } },
        onToast = { msg, isErr -> showToast(msg, isErr) }
    )

    init {
        // Restore persisted custom background / trainer wallpaper if available
        prefs.customBgUri?.let { saved ->
            restoreWallpaper(saved, isTrainer = false)
        }
        prefs.customTrainerWpUri?.let { saved ->
            restoreWallpaper(saved, isTrainer = true)
        }
        reloadNfsGaugeAssets(silent = true)
        startTelemetryTicker()
        knvj.refreshAll()
    }

    fun setGlassEnabled(enabled: Boolean) {
        prefs.glassEnabled = enabled
        _uiState.update { it.copy(glassEnabled = enabled) }
        showToast(if (enabled) "Efek Liquid Glass aktif" else "Mode fallback tanpa blur aktif")
    }

    private fun readBatteryTemperatureC(): Float {
        return runCatching {
            val intent = getApplication<Application>().registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )
            val tenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
            if (tenths > 0) tenths / 10f else -1f
        }.getOrDefault(-1f)
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (true) {
                val now = timeFormat.format(Date())
                val snapshot = _uiState.value
                val connected = snapshot.bridgeConnected && verifiedStatus(snapshot.gameVersion, snapshot.sessionMode, snapshot.runtimeSessionId)
                val tempC = readBatteryTemperatureC()
                _uiState.update {
                    it.copy(
                        telemetryClock = now,
                        telemetryFps = -1,
                        telemetryRamMb = -1f,
                        bridgeConnected = if (it.gameVersion == snapshot.gameVersion && it.sessionMode == snapshot.sessionMode && it.runtimeSessionId == snapshot.runtimeSessionId && snapshot.bridgeConnected) connected else it.bridgeConnected,
                        telemetryTempC = tempC
                    )
                }
                delay(1000)
            }
        }
    }

    fun showToast(message: String, isError: Boolean = false) {
        _uiState.update { it.copy(toastMessage = message, toastIsError = isError) }
        viewModelScope.launch {
            delay(2600)
            _uiState.update { state ->
                if (state.toastMessage == message) state.copy(toastMessage = null) else state
            }
        }
    }

    fun setTheme(id: TrainerThemeId) {
        prefs.themeId = id
        _uiState.update { it.copy(themeId = id) }
    }

    fun setUiDesignStyle(style: UiDesignStyle) {
        prefs.uiDesignStyle = style
        _uiState.update { it.copy(uiDesignStyle = style) }
        showToast(
            if (style == UiDesignStyle.PIXEL_ANDROID) {
                "Gaya Pixel Android (Material You) aktif"
            } else {
                "Gaya iOS 27 Liquid Glass aktif"
            }
        )
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.language = lang
        _uiState.update { it.copy(language = lang) }
    }

    private fun launcherWallpaperFile(): File =
        File(getApplication<Application>().filesDir, "launcher_custom_bg.png")

    private fun trainerWallpaperFile(): File =
        File(getApplication<Application>().filesDir, "trainer_custom_wp.png")

    private fun decodeSampledBitmapFromStream(openStream: () -> java.io.InputStream?): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openStream()?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        val maxEdge = 1920
        var sample = 1
        while (bounds.outWidth / sample > maxEdge || bounds.outHeight / sample > maxEdge) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return openStream()?.use { BitmapFactory.decodeStream(it, null, opts) }
    }

    private fun restoreWallpaper(savedPathOrUri: String, isTrainer: Boolean) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                val asFile = File(savedPathOrUri)
                if (asFile.exists() && asFile.isFile) {
                    runCatching { decodeSampledBitmapFromStream { asFile.inputStream() }?.asImageBitmap() }.getOrNull()
                } else {
                    val uri = runCatching { Uri.parse(savedPathOrUri) }.getOrNull() ?: return@withContext null
                    val ctx = getApplication<Application>()
                    val decoded = runCatching {
                        decodeSampledBitmapFromStream { ctx.contentResolver.openInputStream(uri) }
                    }.getOrNull() ?: return@withContext null
                    val targetFile = if (isTrainer) trainerWallpaperFile() else launcherWallpaperFile()
                    runCatching {
                        FileOutputStream(targetFile).use { out ->
                            decoded.compress(Bitmap.CompressFormat.PNG, 95, out)
                        }
                        if (isTrainer) prefs.customTrainerWpUri = targetFile.absolutePath
                        else prefs.customBgUri = targetFile.absolutePath
                    }
                    decoded.asImageBitmap()
                }
            }
            if (bitmap != null) {
                _uiState.update {
                    if (isTrainer) it.copy(customTrainerWallpaper = bitmap)
                    else it.copy(customBackground = bitmap)
                }
            }
        }
    }

    fun setBackgroundPreset(preset: BackgroundPresetId) {
        prefs.backgroundPreset = preset
        prefs.customBgUri = null
        viewModelScope.launch(Dispatchers.IO) { runCatching { launcherWallpaperFile().delete() } }
        _uiState.update { it.copy(backgroundPreset = preset, customBackground = null) }
    }

    fun loadBackgroundUri(uri: Uri, persist: Boolean = true) {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val ctx = getApplication<Application>()
                val raw = runCatching {
                    decodeSampledBitmapFromStream { ctx.contentResolver.openInputStream(uri) }
                }.getOrNull() ?: return@withContext null
                if (persist) {
                    val outFile = launcherWallpaperFile()
                    runCatching {
                        FileOutputStream(outFile).use { out ->
                            raw.compress(Bitmap.CompressFormat.PNG, 95, out)
                        }
                        prefs.customBgUri = outFile.absolutePath
                    }.onFailure {
                        prefs.customBgUri = uri.toString()
                    }
                }
                raw.asImageBitmap()
            }
            if (loaded != null) {
                _uiState.update { it.copy(customBackground = loaded) }
                if (persist) showToast("Wallpaper Launcher diterapkan")
            } else if (persist) {
                showToast("Gagal memuat gambar latar Launcher", isError = true)
            }
        }
    }

    fun clearCustomBackground() {
        prefs.customBgUri = null
        viewModelScope.launch(Dispatchers.IO) { runCatching { launcherWallpaperFile().delete() } }
        _uiState.update { it.copy(customBackground = null) }
        showToast("Wallpaper Launcher dikembalikan ke netral")
    }

    fun setTrainerWallpaperPreset(preset: TrainerWallpaperPreset) {
        prefs.trainerWallpaperPreset = preset
        prefs.customTrainerWpUri = null
        viewModelScope.launch(Dispatchers.IO) { runCatching { trainerWallpaperFile().delete() } }
        val nextOpacity = if (preset == TrainerWallpaperPreset.TRANSPARENT) {
            _uiState.value.trainerOpacity.coerceAtMost(0.20f)
        } else {
            _uiState.value.trainerOpacity.coerceAtLeast(0.24f)
        }
        prefs.trainerOpacity = nextOpacity
        _uiState.update {
            it.copy(
                trainerWallpaperPreset = preset,
                customTrainerWallpaper = null,
                trainerOpacity = nextOpacity
            )
        }
    }

    fun loadTrainerWallpaperUri(uri: Uri, persist: Boolean = true) {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val ctx = getApplication<Application>()
                val raw = runCatching {
                    decodeSampledBitmapFromStream { ctx.contentResolver.openInputStream(uri) }
                }.getOrNull() ?: return@withContext null
                if (persist) {
                    val outFile = trainerWallpaperFile()
                    runCatching {
                        FileOutputStream(outFile).use { out ->
                            raw.compress(Bitmap.CompressFormat.PNG, 95, out)
                        }
                        prefs.customTrainerWpUri = outFile.absolutePath
                    }.onFailure {
                        prefs.customTrainerWpUri = uri.toString()
                    }
                }
                raw.asImageBitmap()
            }
            if (loaded != null) {
                val adjustedOpacity = _uiState.value.trainerOpacity.coerceAtLeast(0.45f)
                prefs.trainerOpacity = adjustedOpacity
                _uiState.update {
                    it.copy(
                        customTrainerWallpaper = loaded,
                        trainerOpacity = adjustedOpacity
                    )
                }
                if (persist) showToast("Wallpaper Trainer (SIMP) diterapkan")
            } else if (persist) {
                showToast("Gagal memuat wallpaper trainer", isError = true)
            }
        }
    }

    fun clearTrainerWallpaper() {
        prefs.customTrainerWpUri = null
        viewModelScope.launch(Dispatchers.IO) { runCatching { trainerWallpaperFile().delete() } }
        _uiState.update { it.copy(customTrainerWallpaper = null) }
        showToast("Wallpaper Trainer dikembalikan ke default")
    }

    fun setToggleColor(id: String) {
        prefs.toggleColorId = id
        _uiState.update { it.copy(toggleColorId = id) }
    }

    fun setCustomAccent(id: String?) {
        prefs.customAccentId = id
        _uiState.update { it.copy(customAccentId = id) }
    }

    fun setCustomTitleColor(id: String?) {
        prefs.customTitleColorId = id
        _uiState.update { it.copy(customTitleColorId = id) }
    }

    fun setGlassOpacity(v: Float) {
        val clamped = v.coerceIn(0.05f, 0.95f)
        prefs.glassOpacity = clamped
        _uiState.update { it.copy(glassOpacity = clamped) }
    }

    fun setTrainerOpacity(v: Float) {
        val clamped = v.coerceIn(0.04f, 0.95f)
        prefs.trainerOpacity = clamped
        _uiState.update { it.copy(trainerOpacity = clamped) }
    }

    fun setBackgroundBlur(v: Float) {
        val clamped = v.coerceIn(0f, 34f)
        prefs.backgroundBlur = clamped
        _uiState.update { it.copy(backgroundBlur = clamped) }
    }

    fun setTrainerBlur(v: Float) {
        val clamped = v.coerceIn(0f, 34f)
        prefs.trainerBlur = clamped
        _uiState.update { it.copy(trainerBlur = clamped) }
    }

    fun setSpecularIntensity(v: Float) {
        prefs.specularIntensity = v
        _uiState.update { it.copy(specularIntensity = v) }
    }

    fun setUiScale(v: Float) {
        prefs.uiScale = v
        _uiState.update { it.copy(uiScale = v) }
    }

    fun setMenuPosition(pos: Int) {
        prefs.menuPosition = pos
        _uiState.update { it.copy(menuPosition = pos) }
    }

    fun setTrainerWidthPercent(pct: Int) {
        val clamped = pct.coerceIn(48, 98)
        prefs.trainerWidthPercent = clamped
        _uiState.update { it.copy(trainerWidthPercent = clamped) }
    }

    fun setTrainerHeightPercent(pct: Int) {
        val clamped = pct.coerceIn(56, 98)
        prefs.trainerHeightPercent = clamped
        _uiState.update { it.copy(trainerHeightPercent = clamped) }
    }

    fun resetTrainerSize() {
        prefs.trainerWidthPercent = 76
        prefs.trainerHeightPercent = 88
        prefs.uiScale = 1.0f
        _uiState.update { it.copy(trainerWidthPercent = 76, trainerHeightPercent = 88, uiScale = 1.0f) }
        showToast("Ukuran trainer dikembalikan ke default")
    }

    fun setHaptics(enabled: Boolean) {
        prefs.hapticsEnabled = enabled
        _uiState.update { it.copy(hapticsEnabled = enabled) }
    }

    fun setShowTelemetry(show: Boolean) {
        prefs.showTelemetry = show
        _uiState.update { it.copy(showTelemetry = show) }
    }

    fun setShowHudClock(show: Boolean) {
        prefs.showHudClock = show
        _uiState.update { it.copy(showHudClock = show) }
    }

    fun setShowHudFps(show: Boolean) {
        prefs.showHudFps = show
        _uiState.update { it.copy(showHudFps = show) }
    }

    fun setShowHudTemp(show: Boolean) {
        prefs.showHudTemp = show
        _uiState.update { it.copy(showHudTemp = show) }
    }

    fun setShowHudRam(show: Boolean) {
        prefs.showHudRam = show
        _uiState.update { it.copy(showHudRam = show) }
    }

    fun setShowSpeedometer(show: Boolean) {
        prefs.showSpeedometer = show
        _uiState.update { it.copy(showSpeedometer = show) }
    }

    fun reloadNfsGaugeAssets(silent: Boolean = false) {
        viewModelScope.launch {
            val assets = NfsGaugeAssetLoader.load(getApplication<Application>())
            _uiState.update {
                it.copy(
                    nfsAssets = assets,
                    nfsGauge = it.nfsGauge.copy(customAssetCount = assets.bitmaps.size)
                )
            }
            if (!silent) {
                val msg = if (assets.hasAnyCustomPng) {
                    "NFSgauge: ${assets.bitmaps.size} file PNG dimuat"
                } else {
                    "Belum ada PNG di folder NFSgauge — memakai skin bawaan"
                }
                showToast(msg)
            }
        }
    }

    fun setNfsSkin(skin: NfsSkinId) {
        prefs.nfsSkinId = skin.id
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(skinId = skin)) }
    }

    fun setNfsSpeedUnit(unit: NfsSpeedUnit) {
        prefs.nfsSpeedUnitId = unit.id
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(speedUnit = unit)) }
    }

    fun setNfsScale(pct: Int) {
        val clamped = pct.coerceIn(55, 145)
        prefs.nfsScalePercent = clamped
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(scalePercent = clamped)) }
    }

    fun setNfsTransparency(pct: Int) {
        val clamped = pct.coerceIn(20, 100)
        prefs.nfsTransparencyPercent = clamped
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(transparencyPercent = clamped)) }
    }

    fun setNfsPosition(x: Float, y: Float, persist: Boolean = true) {
        val cx = x.coerceIn(0f, 1f)
        val cy = y.coerceIn(0f, 1f)
        if (persist) {
            prefs.nfsPosX = cx
            prefs.nfsPosY = cy
        }
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(posX = cx, posY = cy)) }
    }

    fun setNfsLockPosition(locked: Boolean) {
        prefs.nfsLockPosition = locked
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(lockPosition = locked)) }
    }

    fun setNfsNightLight(enabled: Boolean) {
        prefs.nfsNightLight = enabled
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(nightLight = enabled)) }
    }

    fun setNfsShiftIndicators(enabled: Boolean) {
        prefs.nfsShiftIndicators = enabled
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(shiftIndicators = enabled)) }
    }

    fun setNfsBlinkersEnabled(enabled: Boolean) {
        prefs.nfsBlinkersEnabled = enabled
        _uiState.update {
            it.copy(
                nfsGauge = it.nfsGauge.copy(
                    blinkersEnabled = enabled,
                    blinkerState = if (!enabled) NfsBlinkerState.OFF else it.nfsGauge.blinkerState
                )
            )
        }
    }

    fun setNfsBlinkerState(state: NfsBlinkerState) {
        _uiState.update {
            it.copy(
                nfsGauge = it.nfsGauge.copy(
                    blinkersEnabled = state != NfsBlinkerState.OFF || it.nfsGauge.blinkersEnabled,
                    blinkerState = state
                )
            )
        }
    }

    fun setNfsHideOutsideVehicle(hide: Boolean) {
        prefs.nfsHideOutsideVehicle = hide
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(hideOutsideVehicle = hide)) }
    }

    fun setNfsInVehicle(inVehicle: Boolean) {
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(inVehicle = inVehicle)) }
    }

    fun setNfsCustomBg(enabled: Boolean) {
        prefs.nfsCustomBg = enabled
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(enableCustomBg = enabled)) }
    }

    fun setNfsEngineHealth(health: Float) {
        _uiState.update { it.copy(nfsGauge = it.nfsGauge.copy(engineHealth = health.coerceIn(0f, 1f))) }
    }

    fun setNfsDemoDrive(active: Boolean) {
        _uiState.update {
            it.copy(
                showSpeedometer = if (active) true else it.showSpeedometer,
                nfsGauge = it.nfsGauge.copy(
                    demoDriveActive = active,
                    inVehicle = if (active) true else it.nfsGauge.inVehicle,
                    speedKmh = if (!active) 0f else it.nfsGauge.speedKmh,
                    rpm = if (!active) 0.8f else it.nfsGauge.rpm,
                    gear = if (!active) "P" else it.nfsGauge.gear,
                    shiftUpActive = false,
                    shiftDownActive = false,
                    isTopSpeed = false
                )
            )
        }
        if (active) prefs.showSpeedometer = true
    }

    private fun startNfsDemoLoop() {
        viewModelScope.launch {
            var tick = 0
            var speed = 0f
            var accel = true
            while (true) {
                delay(120)
                tick++
                val g = _uiState.value.nfsGauge
                val blinkOn = (tick / 4) % 2 == 0
                if (g.demoDriveActive) {
                    if (accel) {
                        speed += 5.5f
                        if (speed >= 262f) accel = false
                    } else {
                        speed -= 8.0f
                        if (speed <= 0f) {
                            speed = 0f
                            accel = true
                        }
                    }
                    val (gear, rpm) = when {
                        speed < 2f -> "P" to 0.85f
                        speed < 42f -> "1" to (1.5f + (speed / 42f) * 7.2f)
                        speed < 86f -> "2" to (3.4f + ((speed - 42f) / 44f) * 5.4f)
                        speed < 132f -> "3" to (3.9f + ((speed - 86f) / 46f) * 4.9f)
                        speed < 178f -> "4" to (4.2f + ((speed - 132f) / 46f) * 4.6f)
                        speed < 224f -> "5" to (4.6f + ((speed - 178f) / 46f) * 4.2f)
                        else -> "6" to (5.1f + ((speed - 224f) / 40f) * 3.8f)
                    }
                    _uiState.update {
                        it.copy(
                            nfsBlinkPhaseOn = blinkOn,
                            nfsGauge = it.nfsGauge.copy(
                                speedKmh = speed,
                                rpm = rpm.coerceIn(0f, 9.6f),
                                gear = gear,
                                shiftUpActive = accel && rpm >= 8.0f && gear != "6",
                                shiftDownActive = !accel && speed > 15f && rpm <= 4.3f,
                                isTopSpeed = speed >= 238f
                            )
                        )
                    }
                } else if (g.blinkersEnabled && g.blinkerState != NfsBlinkerState.OFF) {
                    _uiState.update { it.copy(nfsBlinkPhaseOn = blinkOn) }
                }
            }
        }
    }

    // --- NOS (N2O) — Realistic Nitro behavior (40ms tick, 0.015 step, 2000ms cooldown) ---
    @Volatile
    private var nosBoostHeld: Boolean = false
    private val pressedPadButtons = mutableSetOf<NosGamepadButton>()

    private fun isNosGamepadComboPressed(): Boolean {
        val st = _uiState.value
        if (!st.nos.enabled || !st.nos.gamepadEnabled || !st.gamepadConfig.enabled) return false
        val k1 = st.nos.padKey1
        val k2 = st.nos.padKey2
        return synchronized(pressedPadButtons) {
            if (k1 == k2) pressedPadButtons.contains(k1)
            else pressedPadButtons.contains(k1) && pressedPadButtons.contains(k2)
        }
    }

    private fun syncNosGamepadState() {
        val held = isNosGamepadComboPressed()
        if (_uiState.value.nos.gamepadHeldNow != held) {
            _uiState.update { it.copy(nos = it.nos.copy(gamepadHeldNow = held)) }
        }
    }

    fun onGamepadButtonEvent(button: NosGamepadButton, pressed: Boolean) {
        synchronized(pressedPadButtons) {
            if (pressed) pressedPadButtons.add(button) else pressedPadButtons.remove(button)
        }
        syncNosGamepadState()
    }

    fun onGamepadHatChanged(hatX: Float, hatY: Float) {
        synchronized(pressedPadButtons) {
            if (hatX > 0.5f) pressedPadButtons.add(NosGamepadButton.DPAD_RIGHT)
            else pressedPadButtons.remove(NosGamepadButton.DPAD_RIGHT)
            if (hatX < -0.5f) pressedPadButtons.add(NosGamepadButton.DPAD_LEFT)
            else pressedPadButtons.remove(NosGamepadButton.DPAD_LEFT)
            if (hatY < -0.5f) pressedPadButtons.add(NosGamepadButton.DPAD_UP)
            else pressedPadButtons.remove(NosGamepadButton.DPAD_UP)
            if (hatY > 0.5f) pressedPadButtons.add(NosGamepadButton.DPAD_DOWN)
            else pressedPadButtons.remove(NosGamepadButton.DPAD_DOWN)
        }
        syncNosGamepadState()
    }

    fun setNosGamepadEnabled(enabled: Boolean) {
        prefs.nosGamepadEnabled = enabled
        _uiState.update { it.copy(nos = it.nos.copy(gamepadEnabled = enabled)) }
        syncNosGamepadState()
        val n = _uiState.value.nos
        viewModelScope.launch {
            bridge.setGamepadConfig("nos_pad=${if (enabled) 1 else 0};k1=${n.padKey1.controlId};k2=${n.padKey2.controlId}")
        }
    }

    fun setNosGamepadPreset(key1: NosGamepadButton, key2: NosGamepadButton) {
        prefs.nosPadKey1Id = key1.controlId
        prefs.nosPadKey2Id = key2.controlId
        _uiState.update { it.copy(nos = it.nos.copy(padKey1 = key1, padKey2 = key2)) }
        syncNosGamepadState()
        viewModelScope.launch {
            bridge.setGamepadConfig("nos_pad=${if (_uiState.value.nos.gamepadEnabled) 1 else 0};k1=${key1.controlId};k2=${key2.controlId}")
        }
        showToast("Gamepad NOS: ${if (key1 == key2) key1.label else "${key1.label} + ${key2.label}"}")
    }

    fun setNosPadKey1(button: NosGamepadButton) {
        setNosGamepadPreset(button, _uiState.value.nos.padKey2)
    }

    fun setNosPadKey2(button: NosGamepadButton) {
        setNosGamepadPreset(_uiState.value.nos.padKey1, button)
    }

    fun setNosEnabled(enabled: Boolean) {
        prefs.nosEnabled = enabled
        if (!enabled) {
            nosBoostHeld = false
            synchronized(pressedPadButtons) { pressedPadButtons.clear() }
        }
        _uiState.update {
            it.copy(
                nos = it.nos.copy(
                    enabled = enabled,
                    isBoosting = if (!enabled) false else it.nos.isBoosting,
                    gamepadHeldNow = if (!enabled) false else it.nos.gamepadHeldNow
                )
            )
        }
        val msg = if (enabled) "NOS (N2O) aktif — tahan Shift / ${_uiState.value.nos.gamepadComboLabel}" else "NOS (N2O) dimatikan"
        showToast(msg)
    }

    fun setNosBoostForce(pct: Int) {
        val clamped = pct.coerceIn(50, 250)
        prefs.nosBoostForcePercent = clamped
        _uiState.update { it.copy(nos = it.nos.copy(boostForcePercent = clamped)) }
    }

    fun setNosTankSize(size: Int) {
        val clamped = size.coerceIn(1, 10)
        prefs.nosTankSize = clamped
        _uiState.update { it.copy(nos = it.nos.copy(tankSize = clamped)) }
    }

    fun setNosAutoRecharge(enabled: Boolean) {
        prefs.nosAutoRecharge = enabled
        _uiState.update { it.copy(nos = it.nos.copy(autoRecharge = enabled)) }
    }

    fun setNosScreenEffect(enabled: Boolean) {
        prefs.nosScreenEffect = enabled
        _uiState.update { it.copy(nos = it.nos.copy(screenEffect = enabled)) }
    }

    fun setNosExhaustEffect(enabled: Boolean) {
        prefs.nosExhaustEffect = enabled
        _uiState.update { it.copy(nos = it.nos.copy(exhaustEffect = enabled)) }
    }

    fun setNosEngineDamage(enabled: Boolean) {
        prefs.nosEngineDamage = enabled
        _uiState.update { it.copy(nos = it.nos.copy(engineDamage = enabled)) }
    }

    fun setNosPosition(x: Float, y: Float, persist: Boolean = true) {
        val cx = x.coerceIn(0f, 1f)
        val cy = y.coerceIn(0f, 1f)
        if (persist) {
            prefs.nosPosX = cx
            prefs.nosPosY = cy
        }
        _uiState.update { it.copy(nos = it.nos.copy(posX = cx, posY = cy)) }
    }

    fun setNosLockPosition(locked: Boolean) {
        prefs.nosLockPosition = locked
        _uiState.update { it.copy(nos = it.nos.copy(lockPosition = locked)) }
    }

    fun setNosScale(pct: Int) {
        val clamped = pct.coerceIn(55, 145)
        prefs.nosScalePercent = clamped
        _uiState.update { it.copy(nos = it.nos.copy(scalePercent = clamped)) }
    }

    fun setNosTransparency(pct: Int) {
        val clamped = pct.coerceIn(25, 100)
        prefs.nosTransparencyPercent = clamped
        _uiState.update { it.copy(nos = it.nos.copy(transparencyPercent = clamped)) }
    }

    fun setNosBoostHeld(held: Boolean) {
        nosBoostHeld = held
    }

    fun refillNosTank() {
        _uiState.update {
            it.copy(
                nos = it.nos.copy(
                    tankLevel = 1.0f,
                    isCooldown = false,
                    cooldownRemainingMs = 0
                )
            )
        }
        showToast("Tangki NOS diisi penuh (100%)")
    }

    private fun startNosLoop() {
        viewModelScope.launch {
            var wasBoosting = false
            while (true) {
                delay(NosConfig.TICK_MS)
                val st = _uiState.value
                val n = st.nos
                val inVeh = st.nfsGauge.inVehicle

                if (!n.enabled || !inVeh) {
                    if (n.isBoosting || wasBoosting) {
                        wasBoosting = false
                        _uiState.update { it.copy(nos = it.nos.copy(isBoosting = false)) }
                    }
                    continue
                }

                var tank = n.tankLevel
                var cooldown = n.isCooldown
                var cdRemaining = n.cooldownRemainingMs
                var boosting = false
                var newEngineHealth = st.nfsGauge.engineHealth

                if (cooldown) {
                    cdRemaining -= NosConfig.TICK_MS.toInt()
                    if (cdRemaining <= 0) {
                        cdRemaining = 0
                        cooldown = false
                    }
                }

                val padHeld = isNosGamepadComboPressed()
                val canBoost = (nosBoostHeld || padHeld) && !cooldown && tank > 0f
                if (canBoost) {
                    val drain = (NosConfig.VARIATION_STEP / n.tankSize.coerceAtLeast(1)) *
                        (n.boostForcePercent / 100f)
                    tank = (tank - drain).coerceAtLeast(0f)
                    if (tank <= 0f) {
                        tank = 0f
                        cooldown = true
                        cdRemaining = NosConfig.COOLDOWN_MS
                        boosting = false
                    } else {
                        boosting = true
                        if (n.engineDamage && newEngineHealth > 0.1f) {
                            newEngineHealth = (newEngineHealth - 0.0022f * (n.boostForcePercent / 100f)).coerceAtLeast(0.1f)
                        }
                    }
                } else if (n.autoRecharge && !cooldown && tank < 1.0f) {
                    val fill = NosConfig.VARIATION_STEP / n.tankSize.coerceAtLeast(1)
                    tank = (tank + fill).coerceAtMost(1.0f)
                }

                val changed = tank != n.tankLevel ||
                    cooldown != n.isCooldown ||
                    cdRemaining != n.cooldownRemainingMs ||
                    boosting != n.isBoosting ||
                    padHeld != n.gamepadHeldNow ||
                    newEngineHealth != st.nfsGauge.engineHealth

                if (changed) {
                    if (boosting && !wasBoosting) {
                        val mult = String.format(Locale.US, "%.1f", n.effectiveTorqueMultiplier)
                        val src = if (padHeld) "PAD[${n.padKey1.controlId}+${n.padKey2.controlId}]" else "SHIFT"
                        appendNosLog(
                            key = "nos_boost_on",
                            cmd = "TORQUE(${NosConfig.NATIVE_TORQUE_HASH}, $mult)",
                            reply = "OK src=$src fx=${if (n.screenEffect) NosConfig.SCREEN_EFFECT_NAME else "off"} exhaust=${if (n.exhaustEffect) NosConfig.PARTICLE_NAME else "off"}"
                        )
                    } else if (!boosting && wasBoosting) {
                        appendNosLog(
                            key = "nos_boost_off",
                            cmd = "BOOST(${NosConfig.NATIVE_BOOST_ACTIVE_HASH}, 0)",
                            reply = if (cooldown) "OK cooldown=${NosConfig.COOLDOWN_MS}ms" else "OK stopped"
                        )
                    }
                    wasBoosting = boosting
                    _uiState.update {
                        it.copy(
                            nos = it.nos.copy(
                                tankLevel = tank,
                                isCooldown = cooldown,
                                cooldownRemainingMs = cdRemaining,
                                isBoosting = boosting,
                                gamepadHeldNow = padHeld
                            ),
                            nfsGauge = if (newEngineHealth != it.nfsGauge.engineHealth) {
                                it.nfsGauge.copy(engineHealth = newEngineHealth)
                            } else it.nfsGauge
                        )
                    }
                }
            }
        }
    }

    private fun appendNosLog(key: String, cmd: String, reply: String) {
        val entry = CommandLogEntry(
            id = logCounter++,
            timeLabel = timeFormat.format(Date()),
            key = key,
            command = cmd,
            replyRaw = reply,
            ok = true,
            code = 0
        )
        _uiState.update { it.copy(historyLog = (listOf(entry) + it.historyLog).take(60)) }
    }

    fun setTouchTheme(id: String) {
        prefs.touchThemeId = id
        _uiState.update { it.copy(touchThemeId = id) }
        viewModelScope.launch { bridge.setTouch("theme=$id") }
    }

    fun setSessionMode(mode: SessionMode) {
        if (_uiState.value.isLaunching) return
        _uiState.update { it.copy(sessionMode = mode, bridgeConnected = false, runtimeSessionId = null) }
        if (mode == SessionMode.ONLINE) {
            if (_uiState.value.drift.mode != HandlingMode.OFF) {
                restoreHandlingAndTurnOff(reason = "ONLINE_AUTO_RESTORE")
            }
            showToast(CommandResult.ONLINE_BLOCKED_RAW, isError = true)
        } else {
            showToast("Mode: ${mode.labelId}")
        }
    }

    // --- Drift / Wheelie / 4x4 Handling (Story Mode only + non-overwriting per-model backup) ---
    fun setHandlingMode(mode: HandlingMode) {
        if (mode != HandlingMode.OFF && _uiState.value.sessionMode == SessionMode.ONLINE) {
            restoreHandlingAndTurnOff(reason = "ONLINE_BLOCKED")
            showToast("Drift/Wheelie/4x4 hanya untuk Story Mode", isError = true)
            return
        }
        val current = _uiState.value.drift
        val model = current.activeVehicleModel
        if (mode == HandlingMode.OFF) {
            prefs.driftModeId = HandlingMode.OFF.id
            restoreHandlingAndTurnOff(reason = "OFF")
            showToast("Handling dikembalikan ke asli ($model)")
            return
        }
        // Backup original stock values ONCE before modifying (never overwrites existing backup!)
        HandlingBackupStore.ensureBackup(model)
        val nextCfg = current.copy(
            mode = mode,
            lastActiveMode = mode,
            backupModels = HandlingBackupStore.backedUpModels()
        )
        val fields = nextCfg.computeHandlingFields()
        prefs.driftModeId = mode.id
        prefs.driftLastActiveModeId = mode.id
        _uiState.update { it.copy(drift = nextCfg.copy(appliedFieldCount = fields.size)) }
        appendNosLog(
            key = "handling_${mode.id}",
            cmd = "SET_VEHICLE_HANDLING_FLOAT($model, ${fields.size} fields)",
            reply = "OK backup=preserved mode=${mode.label} dmg=${if (nextCfg.reduceDamage) "0.0" else "1.0"}"
        )
        showToast("Mode ${mode.label} aktif (${fields.size} field CHandlingData)")
    }

    private fun restoreHandlingAndTurnOff(reason: String) {
        val model = _uiState.value.drift.activeVehicleModel
        val restored = HandlingBackupStore.restore(model)
        prefs.driftModeId = HandlingMode.OFF.id
        _uiState.update {
            it.copy(
                drift = it.drift.copy(
                    mode = HandlingMode.OFF,
                    appliedFieldCount = 0,
                    backupModels = HandlingBackupStore.backedUpModels()
                )
            )
        }
        if (restored != null) {
            appendNosLog(
                key = "handling_restore",
                cmd = "RESTORE_HANDLING($model, ${restored.size} fields)",
                reply = "OK reason=$reason"
            )
        }
    }

    fun setDriftHotkey(hotkey: DriftHotkey) {
        prefs.driftHotkey = hotkey.label
        _uiState.update { it.copy(drift = it.drift.copy(hotkey = hotkey)) }
        showToast("Hotkey Drift: ${hotkey.label}")
    }

    fun setDriftVehicleModel(model: String) {
        val clean = model.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9_]+"), "_").trim('_')
        if (clean.isEmpty()) {
            showToast("Kode spawn kendaraan tidak valid", isError = true)
            return
        }
        _uiState.update { it.copy(drift = it.drift.copy(activeVehicleModel = clean)) }
        appendNosLog(
            key = "sync_trainer_spawn",
            cmd = "SET_ACTIVE_VEHICLE_MODEL($clean)",
            reply = "OK synced_to=SIMP_TRAINER"
        )
        showToast("Spawn kendaraan '$clean' disinkronkan ke SIMP Trainer")
    }

    fun onDriftHotkeyKeyCode(keyCode: Int) {
        val st = _uiState.value
        if (!st.isInGame || !st.trainerEnabled) return
        val pressed = DriftHotkey.fromKeyCode(keyCode) ?: return
        if (pressed == st.drift.hotkey) {
            val nextMode = if (st.drift.mode == HandlingMode.OFF) st.drift.lastActiveMode else HandlingMode.OFF
            setHandlingMode(nextMode)
        }
    }

    fun setDriftReduceDamage(enabled: Boolean) {
        prefs.driftReduceDamage = enabled
        _uiState.update {
            val updated = it.drift.copy(reduceDamage = enabled)
            it.copy(drift = updated.copy(appliedFieldCount = updated.computeHandlingFields().size))
        }
    }

    fun updateDriftSliders(transform: (DriftSliders) -> DriftSliders) {
        val next = transform(_uiState.value.drift.drift)
        prefs.driftTractionLateral = next.tractionCurveLateral
        prefs.driftDriveBias = next.driveBias
        prefs.driftSteerAngle = next.maxSteerAngle
        prefs.driftSuspRaise = next.suspensionRaise
        prefs.driftHandbrake = next.handbrakeForce
        prefs.driftSuspForce = next.suspensionForce
        _uiState.update {
            val updated = it.drift.copy(drift = next)
            it.copy(drift = updated.copy(appliedFieldCount = if (updated.mode == HandlingMode.OFF) 0 else updated.computeHandlingFields().size))
        }
    }

    fun updateWheelieSliders(transform: (WheelieSliders) -> WheelieSliders) {
        val next = transform(_uiState.value.drift.wheelie)
        prefs.wheelieForce = next.wheelieForce
        prefs.wheelieAccel = next.accelerationForce
        prefs.wheelieBrake = next.brakeForce
        prefs.wheelieSuspRaise = next.suspensionRaise
        prefs.wheelieSuspForce = next.suspensionForce
        _uiState.update {
            val updated = it.drift.copy(wheelie = next)
            it.copy(drift = updated.copy(appliedFieldCount = if (updated.mode == HandlingMode.OFF) 0 else updated.computeHandlingFields().size))
        }
    }

    fun updateFourByFourSliders(transform: (FourByFourSliders) -> FourByFourSliders) {
        val next = transform(_uiState.value.drift.fourByFour)
        prefs.offroadBrake = next.brakeForce
        prefs.offroadDriveBias = next.driveBias
        prefs.offroadSuspRaise = next.suspensionRaise
        prefs.offroadSuspForce = next.suspensionForce
        prefs.offroadMass = next.mass
        _uiState.update {
            val updated = it.drift.copy(fourByFour = next)
            it.copy(drift = updated.copy(appliedFieldCount = if (updated.mode == HandlingMode.OFF) 0 else updated.computeHandlingFields().size))
        }
    }

    fun resetDriftSettings() {
        restoreHandlingAndTurnOff(reason = "RESET")
        val d = DriftSliders()
        val w = WheelieSliders()
        val f = FourByFourSliders()
        prefs.driftReduceDamage = false
        prefs.driftHotkey = DriftHotkey.F5.label
        prefs.driftTractionLateral = d.tractionCurveLateral
        prefs.driftDriveBias = d.driveBias
        prefs.driftSteerAngle = d.maxSteerAngle
        prefs.driftSuspRaise = d.suspensionRaise
        prefs.driftHandbrake = d.handbrakeForce
        prefs.driftSuspForce = d.suspensionForce
        prefs.wheelieForce = w.wheelieForce
        prefs.wheelieAccel = w.accelerationForce
        prefs.wheelieBrake = w.brakeForce
        prefs.wheelieSuspRaise = w.suspensionRaise
        prefs.wheelieSuspForce = w.suspensionForce
        prefs.offroadBrake = f.brakeForce
        prefs.offroadDriveBias = f.driveBias
        prefs.offroadSuspRaise = f.suspensionRaise
        prefs.offroadSuspForce = f.suspensionForce
        prefs.offroadMass = f.mass
        _uiState.update {
            it.copy(
                drift = DriftConfig(
                    activeVehicleModel = it.drift.activeVehicleModel,
                    backupModels = HandlingBackupStore.backedUpModels()
                )
            )
        }
        showToast("Drift / Wheelie / 4x4 direset & handling asli dipulihkan")
    }

    fun setGameVersion(version: GameDataVersion) {
        if (_uiState.value.isLaunching) return
        _uiState.update { it.copy(gameVersion = version, bridgeConnected = false, runtimeSessionId = null) }
        knvj.refreshAll()
        showToast("Versi data dipilih: ${version.label}. Runtime belum diverifikasi.")
    }

    fun setTrainerEnabled(enabled: Boolean) {
        prefs.trainerEnabled = enabled
        _uiState.update { it.copy(trainerEnabled = enabled) }
    }

    fun completeOnboarding(overlayGranted: Boolean, notifGranted: Boolean) {
        val app = getApplication<Application>()
        val realOverlay = android.provider.Settings.canDrawOverlays(app)
        val realNotif = android.os.Build.VERSION.SDK_INT < 33 || app.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        prefs.overlayPermGranted = realOverlay
        prefs.notifPermGranted = realNotif
        prefs.onboardingDone = true
        _uiState.update {
            it.copy(
                overlayPermGranted = realOverlay,
                notifPermGranted = realNotif,
                showOnboarding = false
            )
        }
    }

    fun reopenOnboarding() {
        showToast("Overlay SIMP belum tersedia pada peluncuran eksternal. Tidak perlu izin overlay.")
    }

    fun setMinimized(minimized: Boolean) {
        _uiState.update { it.copy(isMinimized = minimized) }
        viewModelScope.launch { bridge.setMenuState(!minimized) }
    }

    fun selectTab(tab: RailTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                activeModal = WorkspaceModal.NONE,
                submenuStack = if (tab == RailTab.HOME) emptyList() else it.submenuStack
            )
        }
    }

    fun openSubmenu(submenuId: String) {
        when (submenuId) {
            "enb_ops" -> _uiState.update { it.copy(activeModal = WorkspaceModal.ENB) }
            "settings" -> _uiState.update { it.copy(activeTab = RailTab.SETTINGS, activeModal = WorkspaceModal.NONE) }
            else -> _uiState.update {
                it.copy(
                    activeTab = RailTab.HOME,
                    activeModal = WorkspaceModal.NONE,
                    submenuStack = it.submenuStack + submenuId
                )
            }
        }
    }

    fun navigateBack(): Boolean {
        val state = _uiState.value
        return when {
            state.confirmPendingItem != null -> {
                _uiState.update { it.copy(confirmPendingItem = null) }
                true
            }
            state.selectedItem != null -> {
                _uiState.update { it.copy(selectedItem = null) }
                true
            }
            state.activeModal != WorkspaceModal.NONE -> {
                _uiState.update { it.copy(activeModal = WorkspaceModal.NONE) }
                true
            }
            state.submenuStack.isNotEmpty() -> {
                _uiState.update { it.copy(submenuStack = it.submenuStack.dropLast(1)) }
                true
            }
            state.activeTab != RailTab.HOME -> {
                _uiState.update { it.copy(activeTab = RailTab.HOME) }
                true
            }
            else -> false
        }
    }

    fun openModal(modal: WorkspaceModal) {
        _uiState.update { it.copy(activeModal = modal) }
    }

    fun setSearchQuery(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun toggleSearchOnlyAvailable() {
        _uiState.update { it.copy(searchOnlyAvailable = !it.searchOnlyAvailable) }
    }

    fun inspectItem(item: MenuItem?) {
        _uiState.update { it.copy(selectedItem = item) }
    }

    fun toggleFavorite(key: String) {
        val updated = _uiState.value.favorites.toMutableSet().apply {
            if (!add(key)) remove(key)
        }
        prefs.favorites = updated
        _uiState.update { it.copy(favorites = updated) }
    }

    fun toggleQuickAction(key: String) {
        val current = _uiState.value.quickActionKeys.toMutableList()
        if (current.contains(key)) {
            if (current.size > 1) current.remove(key)
        } else if (current.size < 4) {
            current.add(key)
        }
        prefs.quickActions = current
        _uiState.update { it.copy(quickActionKeys = current) }
    }

    fun requestConfirm(item: MenuItem?) {
        _uiState.update { it.copy(confirmPendingItem = item) }
    }

    fun executeMenuItem(item: MenuItem, valueOverride: Any? = null) {
        if (item.disabled) {
            showToast(item.reason ?: "Disabled", isError = true)
            return
        }
        val cmd = item.command ?: item.target
        viewModelScope.launch {
            _uiState.update { it.copy(commandInFlight = true) }
            val result = checkedExec(cmd, if (valueOverride != null) mapOf("value" to valueOverride) else emptyMap())
            val entry = CommandLogEntry(
                id = logCounter++,
                timeLabel = timeFormat.format(Date()),
                key = item.key,
                command = cmd,
                replyRaw = result.raw,
                ok = result.ok,
                code = result.code
            )
            _uiState.update { state ->
                val newToggles = if (result.ok && valueOverride is Boolean) {
                    state.toggleStates + (item.key to valueOverride)
                } else state.toggleStates
                val newSliders = if (result.ok && valueOverride is Float) {
                    state.sliderValues + (item.key to valueOverride)
                } else state.sliderValues
                val newSelects = if (result.ok && valueOverride is Int) {
                    state.selectIndices + (item.key to valueOverride)
                } else state.selectIndices
                val newTexts = if (result.ok && valueOverride is String) {
                    state.textValues + (item.key to valueOverride)
                } else state.textValues

                state.copy(
                    commandInFlight = false,
                    toggleStates = newToggles,
                    sliderValues = newSliders,
                    selectIndices = newSelects,
                    textValues = newTexts,
                    historyLog = (listOf(entry) + state.historyLog).take(60)
                )
            }
            showToast(if (result.ok) result.message else result.raw, isError = !result.ok)
        }
    }

    fun updateColorValue(item: MenuItem, colorHex: Long) {
        _uiState.update { it.copy(colorValues = it.colorValues + (item.key to colorHex)) }
        executeMenuItem(item, "#%08X".format(colorHex))
    }

    fun setEnbSlider(key: String, command: String, value: Float) {
        _uiState.update { it.copy(sliderValues = it.sliderValues + (key to value)) }
        viewModelScope.launch {
            val res = checkedExec(command, mapOf("key" to key, "value" to "%.2f".format(value)))
            if (!res.ok) showToast(res.raw, isError = true)
        }
    }

    fun setEnbToggle(key: String, command: String, enabled: Boolean) {
        _uiState.update { it.copy(enbToggles = it.enbToggles + (key to enabled)) }
        viewModelScope.launch {
            val res = checkedExec(command, mapOf("key" to key, "value" to enabled))
            showToast(if (res.ok) "$key = $enabled" else res.raw, isError = !res.ok)
        }
    }

    fun setEnbOption(key: String, command: String, index: Int) {
        _uiState.update { state ->
            val updatedSliders = if (key == "ext_enb_preset") {
                state.sliderValues + EnbCatalog.presetValues(index)
            } else state.sliderValues
            state.copy(
                enbOptions = state.enbOptions + (key to index),
                sliderValues = updatedSliders
            )
        }
        viewModelScope.launch {
            val res = checkedExec(command, mapOf("key" to key, "value" to index))
            showToast(if (res.ok) res.message else res.raw, isError = !res.ok)
        }
    }

    fun resetEnb() {
        _uiState.update { state ->
            state.copy(
                sliderValues = state.sliderValues + EnbCatalog.sliders.associate { it.key to it.defaultValue },
                enbToggles = EnbCatalog.toggles.associate { it.key to it.defaultValue },
                enbOptions = EnbCatalog.options.associate { it.key to it.defaultIndex }
            )
        }
        showToast("ENB direset ke default Cinematic")
    }

    fun exportEnbJson(): String {
        val obj = JSONObject()
        val state = _uiState.value
        val slidersObj = JSONObject()
        EnbCatalog.sliders.forEach { slidersObj.put(it.key, state.sliderValues[it.key] ?: it.defaultValue) }
        obj.put("sliders", slidersObj)
        val togglesObj = JSONObject()
        EnbCatalog.toggles.forEach { togglesObj.put(it.key, state.enbToggles[it.key] ?: it.defaultValue) }
        obj.put("toggles", togglesObj)
        return obj.toString(2)
    }

    fun importEnbJson(raw: String) {
        runCatching {
            val obj = JSONObject(raw)
            val newSliders = _uiState.value.sliderValues.toMutableMap()
            obj.optJSONObject("sliders")?.let { s ->
                s.keys().forEach { k -> newSliders[k] = s.optDouble(k, 0.0).toFloat() }
            }
            val newToggles = _uiState.value.enbToggles.toMutableMap()
            obj.optJSONObject("toggles")?.let { t ->
                t.keys().forEach { k -> newToggles[k] = t.optBoolean(k, false) }
            }
            _uiState.update { it.copy(sliderValues = newSliders, enbToggles = newToggles) }
            showToast("Preset ENB JSON berhasil diimpor")
        }.onFailure {
            showToast("Format JSON tidak valid", isError = true)
        }
    }

    fun togglePluginActive(fileName: String) {
        val list = _uiState.value.plugins
        val activeCount = list.count { it.active }
        val target = list.firstOrNull { it.fileName == fileName } ?: return
        if (!target.installed) {
            showToast("Pasang plugin dulu sebelum mengaktifkan", isError = true)
            return
        }
        if (!target.active && activeCount >= 4) {
            showToast("Batas maksimal 4 plugin aktif tercapai", isError = true)
            return
        }
        _uiState.update { state ->
            state.copy(plugins = state.plugins.map {
                if (it.fileName == fileName) it.copy(active = !it.active) else it
            })
        }
    }

    fun simulateInstallPlugin(fileName: String) {
        showToast("Belum tersedia — pemasangan $fileName membutuhkan engine SHV ARM64 native", isError = true)
    }

    fun updateCliSettings(transform: (GameCliSettings) -> GameCliSettings) {
        _uiState.update { it.copy(cliSettings = transform(it.cliSettings)) }
    }

    fun updateGamepadConfig(transform: (GamepadConfigState) -> GamepadConfigState) {
        _uiState.update { it.copy(gamepadConfig = transform(it.gamepadConfig)) }
        viewModelScope.launch { bridge.setGamepadConfig(_uiState.value.gamepadConfig.openCombo) }
    }

    fun resetSandboxSaves() {
        showToast("Reset Sandbox belum terintegrasi; tidak ada file yang diubah.", isError = true)
    }

    fun updateReleaseJson(raw: String) {
        _uiState.update { it.copy(releaseJsonText = raw) }
    }

    fun checkUpdatesMock() {
        val message = "Pemeriksaan update belum terintegrasi ke server produksi."
        _uiState.update { it.copy(updateCheckResult = message) }
        showToast(message, isError = true)
    }

    fun setLauncherTab(tab: LauncherTab) {
        _uiState.update { it.copy(launcherTab = tab) }
    }

    fun setModsSection(section: ModsSection) {
        _uiState.update { it.copy(modsSection = section) }
    }

    fun setModsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(modsEnabled = enabled) }
    }

    fun setModsSearch(q: String) {
        _uiState.update { it.copy(modsSearch = q) }
    }

    fun setModsFilter(filter: Int) {
        _uiState.update { it.copy(modsFilter = filter) }
    }

    fun setLauncherSettingsSection(section: LauncherSettingsSection) {
        _uiState.update { it.copy(launcherSettingsSection = section) }
    }

    fun selectSave(id: String?) {
        _uiState.update { it.copy(selectedSaveId = id) }
    }

    fun exitToLauncher() {
        if (_uiState.value.drift.mode != HandlingMode.OFF) {
            restoreHandlingAndTurnOff(reason = "TRAINER_EXIT")
        }
        _uiState.update {
            it.copy(
                isInGame = false,
                isMinimized = false,
                activeModal = WorkspaceModal.NONE,
                submenuStack = emptyList(),
                activeTab = RailTab.HOME
            )
        }
        showToast("Kembali ke Simple Project Launcher")
    }

    fun cancelLaunch() {
        launchGeneration++
        launchJob?.cancel()
        launchJob = null
        _uiState.update {
            it.copy(
                isLaunching = false,
                bridgeConnected = false,
                runtimeSessionId = null,
                launchProgress = 0f,
                launchStepIndex = 0,
                launchCurrentLabel = ""
            )
        }
        showToast("Peluncuran dibatalkan")
    }

    private suspend fun verifiedStatus(version: GameDataVersion, mode: SessionMode, sessionId: String?): Boolean {
        if (!RuntimeSessionGate.validSessionId(sessionId)) return false
        val status: BridgeStatus = try {
            withTimeoutOrNull(1_500L) { withContext(Dispatchers.IO) { bridge.getStatus() } }
                ?: return false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return false
        }
        return RuntimeSessionGate.matches(sessionId, status.sessionId) &&
            RuntimeLaunchPolicy.verified(status.connected, status.isMock, status.gameVersion.label,
                status.mode.name, version.label, mode.name)
    }

    private suspend fun checkedExec(command: String, args: Map<String, Any?>): CommandResult {
        val snapshot = _uiState.value
        if (snapshot.sessionMode == SessionMode.ONLINE) return CommandResult.onlineBlocked()
        if (!snapshot.trainerEnabled || !snapshot.bridgeConnected ||
            !verifiedStatus(snapshot.gameVersion, snapshot.sessionMode, snapshot.runtimeSessionId)) {
            return CommandResult(false, -10, "Runtime trainer belum terhubung", "-10|Runtime trainer belum terhubung")
        }
        val current = _uiState.value
        if (!current.trainerEnabled || !current.bridgeConnected || current.gameVersion != snapshot.gameVersion ||
            current.sessionMode != snapshot.sessionMode || current.runtimeSessionId != snapshot.runtimeSessionId) {
            return CommandResult(false, -10, "Sesi game berubah", "-10|Sesi game berubah")
        }
        val sessionId = snapshot.runtimeSessionId ?: return CommandResult(false, -15, "Token sesi diperlukan", "-15|Token sesi diperlukan")
        return try {
            withTimeoutOrNull(3_000L) { withContext(Dispatchers.IO) { bridge.execForSession(sessionId, command, args) } }
                ?: CommandResult(false, -11, "Command timeout", "-11|Command timeout")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            CommandResult(false, -12, "Runtime command gagal", "-12|Runtime command gagal")
        }
    }

    // External handoff is a separate path, never a fake RuntimeLaunchRequest.
    // Only the Home Play button may use it; Save Manager and other integrated paths stay gated.
    val hasIntegratedLaunch: Boolean
        get() = onRuntimeLaunchRequested != null

    fun requestPlayFromHome(target: ExternalGameLauncher.Target? = null) {
        val state = _uiState.value
        if (state.isLaunching || state.bridgeConnected || state.isInGame) return
        if (hasIntegratedLaunch) {
            requestGameLaunch()
            return
        }
        if (target == null) { showToast("Pilih aplikasi game terinstal terlebih dahulu.", isError = true); return }
        val result = ExternalGameLauncher.open(getApplication<Application>(), target)
        _uiState.update {
            it.copy(bridgeConnected = false, isInGame = false, runtimeSessionId = null,
                launchProgress = 0f, launchStepIndex = 0, launchCurrentLabel = "",
                launchLogs = listOf(result.message))
        }
        showToast(result.message, isError = !result.handoffRequested)
    }

    fun requestGameLaunch() {
        val snapshot = _uiState.value
        if (snapshot.isLaunching || snapshot.bridgeConnected) return
        val launch = onRuntimeLaunchRequested
        if (!RuntimeLaunchPolicy.canRequest(snapshot.gameVersion.label, snapshot.sessionMode.name,
                bridge !is AndroidGameBridgeStub, launch != null)) {
            val reason = when {
                snapshot.gameVersion != GameDataVersion.V1_61_1 -> "Phase 1 hanya mendukung baseline 1.61.1."
                snapshot.sessionMode == SessionMode.ONLINE -> "Phase 1 hanya mendukung sesi offline."
                else -> "Runtime adapter belum dipasang. Game belum diluncurkan."
            }
            _uiState.update { it.copy(bridgeConnected = false, isInGame = false, launchLogs = listOf(reason)) }
            showToast(reason, isError = true)
            return
        }
        val realLaunch = launch ?: return
        val request = RuntimeLaunchRequest.new(snapshot.sessionMode, snapshot.gameVersion, snapshot.trainerEnabled)
        val generation = ++launchGeneration
        launchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLaunching = true, isInGame = false, bridgeConnected = false, runtimeSessionId = request.sessionId,
                launchProgress = 0.15f, launchStepIndex = 1, launchTotalSteps = 2,
                launchCurrentLabel = "Meminta peluncuran runtime", launchLogs = emptyList()) }
            try {
                val accepted = realLaunch(request)
                if (!accepted) {
                    showToast("Runtime menolak permintaan peluncuran.", isError = true)
                    _uiState.update { it.copy(launchLogs = listOf("Permintaan peluncuran ditolak.")) }
                    return@launch
                }
                _uiState.update { it.copy(launchProgress = 0.5f, launchStepIndex = 2,
                    launchCurrentLabel = "Menunggu konfirmasi koneksi runtime",
                    launchLogs = listOf("Permintaan diterima; sesi belum terverifikasi.")) }
                val ready = withTimeoutOrNull(15_000L) {
                    var confirmed = false
                    while (!confirmed) {
                        confirmed = verifiedStatus(snapshot.gameVersion, snapshot.sessionMode, request.sessionId)
                        if (!confirmed) delay(500L)
                    }
                    confirmed
                } == true
                val stillRequested = _uiState.value.gameVersion == snapshot.gameVersion &&
                    _uiState.value.sessionMode == snapshot.sessionMode &&
                    _uiState.value.runtimeSessionId == request.sessionId
                val verified = ready && stillRequested
                val message = if (verified) "Sesi game terverifikasi. Overlay belum terintegrasi."
                    else "Sesi game belum terverifikasi. Periksa runtime dan coba lagi."
                // Keep the launcher visible. An empty Compose stage is not the native viewport.
                _uiState.update { it.copy(bridgeConnected = verified, isInGame = false,
                    runtimeSessionId = if (verified) request.sessionId else null,
                    launchProgress = if (verified) 1f else 0f, launchLogs = it.launchLogs + message) }
                showToast(message, isError = !verified)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(bridgeConnected = false, launchLogs = listOf("Runtime gagal diluncurkan.")) }
                showToast("Runtime gagal diluncurkan.", isError = true)
            } finally {
                if (generation == launchGeneration) {
                    _uiState.update { it.copy(isLaunching = false, launchCurrentLabel = "",
                        runtimeSessionId = if (it.bridgeConnected) it.runtimeSessionId else null) }
                    launchJob = null
                }
            }
        }
    }

    @Deprecated("Use requestGameLaunch; no simulated game launch exists.")
    fun runLaunchSimulation() = requestGameLaunch()

    fun runBenchmarkMock() {
        val message = "Benchmark belum tersedia: runtime telemetry belum terintegrasi."
        _uiState.update { it.copy(benchmarkSummary = message) }
        showToast(message, isError = true)
    }

    fun resetAppPreferences() {
        prefs.resetAll()
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { launcherWallpaperFile().delete() }
            runCatching { trainerWallpaperFile().delete() }
        }
        _uiState.update {
            it.copy(
                themeId = TrainerThemeId.IOS_GLASS,
                uiDesignStyle = UiDesignStyle.IOS_GLASS,
                language = AppLanguage.ID,
                backgroundPreset = BackgroundPresetId.HOLD_NEUTRAL,
                customBackground = null,
                trainerWallpaperPreset = TrainerWallpaperPreset.GLASS_NEUTRAL,
                customTrainerWallpaper = null,
                toggleColorId = "ios_green",
                customAccentId = null,
                customTitleColorId = null,
                glassOpacity = 0.58f,
                trainerOpacity = 0.58f,
                backgroundBlur = 22f,
                trainerBlur = 16f,
                glassEnabled = true,
                specularIntensity = 0.96f,
                uiScale = 1.0f,
                hapticsEnabled = true,
                showTelemetry = false,
                showHudClock = true,
                showHudFps = true,
                showHudTemp = true,
                showHudRam = false,
                showSpeedometer = false,
                menuPosition = 0,
                trainerWidthPercent = 76,
                trainerHeightPercent = 88,
                nos = NosConfig(),
                drift = DriftConfig()
            )
        }
        showToast("Pengaturan UI direset")
    }
}

