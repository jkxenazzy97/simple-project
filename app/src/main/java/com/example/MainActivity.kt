package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.NosGamepadButton
import com.example.data.TrainerLocale
import com.example.data.knvj.KnvjPickPurpose
import com.example.ui.components.ItemInspectorDialog
import com.example.ui.components.LaunchLoadingOverlay
import com.example.ui.components.NosHud
import com.example.ui.components.OnboardingOverlay
import com.example.ui.components.SpeedometerHud
import com.example.ui.components.TelemetryCapsule
import com.example.ui.components.TrainerWindow
import com.example.ui.screens.EnbPanelModal
import com.example.ui.screens.GameGraphicsSheet
import com.example.ui.screens.LauncherAndSavesSheet
import com.example.ui.screens.LauncherShell
import com.example.ui.screens.ModsPluginsSheet
import com.example.ui.screens.QuickAccessEditSheet
import com.example.ui.screens.UpdatesSheet
import com.example.ui.state.LauncherTab
import com.example.ui.state.SimpleViewModel
import com.example.ui.state.WorkspaceModal
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.GlassColorSwatches
import com.example.ui.theme.LiquidBackgroundCanvas
import com.example.ui.theme.LiquidGlassConfig
import com.example.ui.theme.LiquidGlassDialog
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.SimpleTheme
import com.example.ui.theme.TelemetryMono
import com.example.ui.theme.TrainerPalettes

class MainActivity : ComponentActivity() {
    var onGamepadKey: ((keyCode: Int, isDown: Boolean) -> Unit)? = null
    var onGamepadHat: ((hatX: Float, hatY: Float) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimpleProjectApp(
                registerGamepadListeners = { keyCb, hatCb ->
                    onGamepadKey = keyCb
                    onGamepadHat = hatCb
                }
            )
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.repeatCount == 0 && (event.action == KeyEvent.ACTION_DOWN || event.action == KeyEvent.ACTION_UP)) {
            onGamepadKey?.invoke(event.keyCode, event.action == KeyEvent.ACTION_DOWN)
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.isFromSource(InputDevice.SOURCE_JOYSTICK) && event.action == MotionEvent.ACTION_MOVE) {
            val hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X)
            val hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y)
            onGamepadHat?.invoke(hatX, hatY)
        }
        return super.onGenericMotionEvent(event)
    }
}

@Composable
private fun SimpleProjectApp(
    vm: SimpleViewModel = viewModel(),
    registerGamepadListeners: (((Int, Boolean) -> Unit)?, ((Float, Float) -> Unit)?) -> Unit = { _, _ -> }
) {
    DisposableEffect(vm) {
        registerGamepadListeners(
            { keyCode, isDown ->
                val padBtn = NosGamepadButton.fromAndroidKeyCode(keyCode)
                if (padBtn != null) {
                    vm.onGamepadButtonEvent(padBtn, isDown)
                }
                if (isDown) {
                    vm.onDriftHotkeyKeyCode(keyCode)
                }
            },
            { hatX, hatY ->
                vm.onGamepadHatChanged(hatX, hatY)
            }
        )
        onDispose {
            registerGamepadListeners(null, null)
        }
    }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val basePalette = TrainerPalettes.byId(state.themeId)
    val customAccentSwatch = state.customAccentId?.let { id -> GlassColorSwatches.accentColors.firstOrNull { it.id == id } }
    val customTitleSwatch = state.customTitleColorId?.let { id -> GlassColorSwatches.titleFontColors.firstOrNull { it.id == id } }
    val accentPalette = if (customAccentSwatch != null) {
        basePalette.copy(
            accent = Color(customAccentSwatch.hex),
            onAccent = Color(customAccentSwatch.onHex)
        )
    } else {
        basePalette
    }
    val palette = if (customTitleSwatch != null) {
        val displayCol = Color(customTitleSwatch.hex)
        accentPalette.copy(
            titleDisplay = displayCol,
            titleSection = lerp(displayCol, accentPalette.accentSecondary, 0.45f)
        )
    } else {
        accentPalette
    }
    val toggleSwatch = GlassColorSwatches.toggleColors.firstOrNull { it.id == state.toggleColorId }
        ?: GlassColorSwatches.toggleColors.first()
    val strings = TrainerLocale.strings(state.language)

    // Zero-permission Android Photo Pickers (independent Launcher wallpaper & Trainer wallpaper)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) vm.loadBackgroundUri(uri)
    }
    val trainerPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) vm.loadTrainerWallpaperUri(uri)
    }
    val openPhotoPicker = {
        photoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }
    val openTrainerWallpaperPicker = {
        trainerPhotoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val knvjDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.knvj.onDocumentPicked(uri)
        }
    }
    val knvjTreePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            vm.knvj.onGameFolderTreePicked(uri)
        }
    }
    val openKnvjFilePicker: (KnvjPickPurpose) -> Unit = { purpose ->
        vm.knvj.setPendingPick(purpose)
        knvjDocPicker.launch(arrayOf("*/*"))
    }
    val openKnvjGameFolderPicker: () -> Unit = {
        knvjTreePicker.launch(null)
    }
    val legacyStoragePermsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result.values.all { it }
        vm.knvj.onLegacyStoragePermissionResult(granted)
    }
    val requestKnvjStorage: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            vm.knvj.openStorageSettings()
        } else {
            legacyStoragePermsLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            )
        }
    }

    BackHandler(
        enabled = state.isInGame ||
            state.launcherTab != LauncherTab.HOME ||
            state.activeModal != WorkspaceModal.NONE ||
            state.selectedItem != null ||
            state.confirmPendingItem != null
    ) {
        if (state.isInGame) {
            if (!vm.navigateBack()) vm.exitToLauncher()
        } else {
            if (!vm.navigateBack()) vm.setLauncherTab(LauncherTab.HOME)
        }
    }

    SimpleTheme(
        palette = palette,
        glassConfig = LiquidGlassConfig(
            opacity = state.glassOpacity,
            blurRadiusDp = state.backgroundBlur,
            specularIntensity = state.specularIntensity,
            uiScale = state.uiScale,
            hapticsEnabled = state.hapticsEnabled,
            showTelemetry = state.showTelemetry,
            toggleActiveColor = Color(toggleSwatch.hex),
            glassEnabled = state.glassEnabled,
            designStyle = state.uiDesignStyle
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { ev ->
                    if (ev.key == Key.ShiftLeft || ev.key == Key.ShiftRight) {
                        when (ev.type) {
                            KeyEventType.KeyDown -> vm.setNosBoostHeld(true)
                            KeyEventType.KeyUp -> vm.setNosBoostHeld(false)
                            else -> Unit
                        }
                    }
                    false
                }
        ) {
            // Launcher background strictly stays on Launcher; In-Game uses an isolated neutral dark stage
            if (!state.isInGame) {
                LiquidBackgroundCanvas(
                    preset = state.backgroundPreset,
                    customBackground = state.customBackground,
                    backgroundBlurDp = state.backgroundBlur
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF0E121B), Color(0xFF050609))
                            )
                        )
                )
            }

            // Subtle RaceTurbo screen-edge glow while NOS is actively boosting
            AnimatedVisibility(
                visible = state.isInGame && state.nos.enabled && state.nfsGauge.inVehicle && state.nos.isBoosting && state.nos.screenEffect,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color(0x3600B4FF),
                                    Color(0x660088FF)
                                )
                            )
                        )
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                val isWide = maxWidth >= 680.dp
                val containerMaxWidth = maxWidth
                val containerMaxHeight = maxHeight
                val density = LocalDensity.current
                val containerWidthPx = with(density) { containerMaxWidth.toPx().coerceAtLeast(1f) }
                val containerHeightPx = with(density) { containerMaxHeight.toPx().coerceAtLeast(1f) }

                // Primary flow: LAUNCHER FIRST -> PLAY/LAUNCH -> IN-GAME STAGE + FLOATING SIMP TRAINER OVERLAY
                AnimatedContent(
                    targetState = state.isInGame,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "launcherToGame",
                    modifier = Modifier.fillMaxSize()
                ) { inGame ->
                    if (!inGame) {
                        LauncherShell(
                            state = state,
                            strings = strings,
                            viewModel = vm,
                            onPickBackgroundPhoto = openPhotoPicker,
                            onPickTrainerWallpaper = openTrainerWallpaperPicker,
                            onPickKnvjFile = openKnvjFilePicker,
                            onPickKnvjGameFolder = openKnvjGameFolderPicker,
                            onRequestKnvjStorage = requestKnvjStorage
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            val isPixel = state.uiDesignStyle == com.example.ui.theme.UiDesignStyle.PIXEL_ANDROID
                            // Subtle in-game viewport indicator & Return-to-Launcher capsule
                            Surface(
                                onClick = { vm.exitToLauncher() },
                                color = if (isPixel) palette.glassElevated.copy(alpha = 0.94f) else palette.glassRail.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(50),
                                border = if (isPixel) BorderStroke(0.8.dp, palette.textMuted.copy(alpha = 0.25f)) else BorderStroke(0.9.dp, palette.glassBorderTop.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .testTag("back_to_launcher_pill")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Launcher", tint = palette.accent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Launcher", fontFamily = DisplaySans, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                }
                            }

                            // Center placeholder tag showing game viewport is active (neutral background held as requested)
                            if (state.isMinimized) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.align(Alignment.Center)
                                ) {
                                    Text(
                                        text = "NATIVE VIEWPORT BELUM TERINTEGRASI",
                                        fontFamily = TelemetryMono,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = if (state.trainerEnabled) "Ketuk orb SIMP di kanan atas untuk membuka trainer" else "Trainer SIMP dimatikan di Launcher",
                                        fontSize = 11.5.sp,
                                        color = palette.textMuted
                                    )
                                }
                            }

                            val panelAlign = when {
                                !isWide -> Alignment.Center
                                state.menuPosition == 1 -> Alignment.CenterStart
                                state.menuPosition == 2 -> Alignment.CenterEnd
                                else -> Alignment.Center
                            }

                            val chromeOffset = if (state.showTelemetry) 52.dp else 8.dp
                            val maxWinHeight = (containerMaxHeight - chromeOffset).coerceAtLeast(220.dp)
                            val minWinWidth = 290.dp.coerceAtMost(containerMaxWidth)
                            val targetWinWidth = (containerMaxWidth * (state.trainerWidthPercent / 100f))
                                .coerceIn(minWinWidth, containerMaxWidth)
                            val targetWinHeight = ((containerMaxHeight * (state.trainerHeightPercent / 100f)) - chromeOffset)
                                .coerceIn(220.dp.coerceAtMost(maxWinHeight), maxWinHeight)

                            var resizeWAccum by remember { mutableFloatStateOf(0f) }
                            var resizeHAccum by remember { mutableFloatStateOf(0f) }

                            // Floating Telemetry Capsule + Resizable SIMP TRAINER Liquid Glass Overlay
                            AnimatedVisibility(
                                visible = !state.isMinimized,
                                enter = fadeIn() + scaleIn(initialScale = 0.94f),
                                exit = fadeOut() + scaleOut(targetScale = 0.92f),
                                modifier = Modifier.align(panelAlign)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.Start,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .width(targetWinWidth)
                                        .scale(state.uiScale.coerceIn(0.86f, 1.05f))
                                ) {
                                    if (state.showTelemetry) {
                                        TelemetryCapsule(
                                            clock = state.telemetryClock,
                                            fps = state.telemetryFps,
                                            ramMb = state.telemetryRamMb,
                                            tempC = state.telemetryTempC,
                                            showClock = state.showHudClock,
                                            showFps = state.showHudFps,
                                            showTemp = state.showHudTemp,
                                            showRam = state.showHudRam,
                                            sessionMode = state.sessionMode,
                                            trainerEnabled = state.trainerEnabled,
                                            onTap = { vm.openModal(WorkspaceModal.LAUNCHER_SAVES) }
                                        )
                                        Spacer(Modifier.height(8.dp))
                                    }

                                    TrainerWindow(
                                        state = state,
                                        strings = strings,
                                        viewModel = vm,
                                        onPickBackgroundPhoto = openPhotoPicker,
                                        onPickTrainerWallpaper = openTrainerWallpaperPicker,
                                        onResizeDrag = { dxPx, dyPx ->
                                            resizeWAccum += dxPx
                                            resizeHAccum += dyPx
                                            val deltaWPct = (resizeWAccum / containerWidthPx) * 100f
                                            if (abs(deltaWPct) >= 1f) {
                                                val stepW = deltaWPct.toInt()
                                                vm.setTrainerWidthPercent(state.trainerWidthPercent + stepW)
                                                resizeWAccum -= stepW * containerWidthPx / 100f
                                            }
                                            val deltaHPct = (resizeHAccum / containerHeightPx) * 100f
                                            if (abs(deltaHPct) >= 1f) {
                                                val stepH = deltaHPct.toInt()
                                                vm.setTrainerHeightPercent(state.trainerHeightPercent + stepH)
                                                resizeHAccum -= stepH * containerHeightPx / 100f
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(targetWinHeight)
                                    )
                                }
                            }

                            // Pure NFSgauge Speedometer HUD — freely draggable anywhere when unlocked (zero iOS chrome)
                            var gaugeSize by remember { mutableStateOf(IntSize.Zero) }
                            val availGaugeW = (containerWidthPx - gaugeSize.width).coerceAtLeast(1f)
                            val availGaugeH = (containerHeightPx - gaugeSize.height).coerceAtLeast(1f)
                            val latestAvailW = rememberUpdatedState(availGaugeW)
                            val latestAvailH = rememberUpdatedState(availGaugeH)
                            val latestPosX = rememberUpdatedState(state.nfsGauge.posX)
                            val latestPosY = rememberUpdatedState(state.nfsGauge.posY)
                            val latestLocked = rememberUpdatedState(state.nfsGauge.lockPosition)

                            AnimatedVisibility(
                                visible = state.showSpeedometer,
                                enter = fadeIn() + scaleIn(initialScale = 0.9f),
                                exit = fadeOut() + scaleOut(targetScale = 0.9f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset {
                                        IntOffset(
                                            x = (state.nfsGauge.posX * (containerWidthPx - gaugeSize.width).coerceAtLeast(0f)).roundToInt(),
                                            y = (state.nfsGauge.posY * (containerHeightPx - gaugeSize.height).coerceAtLeast(0f)).roundToInt()
                                        )
                                    }
                                    .onSizeChanged { gaugeSize = it }
                                    .pointerInput(state.nfsGauge.lockPosition) {
                                        if (!latestLocked.value) {
                                            var dragX = latestPosX.value
                                            var dragY = latestPosY.value
                                            detectDragGestures(
                                                onDragStart = {
                                                    dragX = latestPosX.value
                                                    dragY = latestPosY.value
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragX = (dragX + dragAmount.x / latestAvailW.value).coerceIn(0f, 1f)
                                                    dragY = (dragY + dragAmount.y / latestAvailH.value).coerceIn(0f, 1f)
                                                    vm.setNfsPosition(dragX, dragY, persist = false)
                                                },
                                                onDragEnd = {
                                                    vm.setNfsPosition(dragX, dragY, persist = true)
                                                }
                                            )
                                        }
                                    }
                            ) {
                                SpeedometerHud(
                                    config = state.nfsGauge,
                                    assets = state.nfsAssets,
                                    blinkPhaseOn = state.nfsBlinkPhaseOn
                                )
                            }

                            // Pure N2O (NOS) HUD indicator — visible ONLY when NOS ON & player in vehicle; freely draggable
                            var nosSize by remember { mutableStateOf(IntSize.Zero) }
                            val availNosW = (containerWidthPx - nosSize.width).coerceAtLeast(1f)
                            val availNosH = (containerHeightPx - nosSize.height).coerceAtLeast(1f)
                            val latestNosAvailW = rememberUpdatedState(availNosW)
                            val latestNosAvailH = rememberUpdatedState(availNosH)
                            val latestNosPosX = rememberUpdatedState(state.nos.posX)
                            val latestNosPosY = rememberUpdatedState(state.nos.posY)
                            val latestNosLocked = rememberUpdatedState(state.nos.lockPosition)

                            AnimatedVisibility(
                                visible = state.nos.enabled && state.nfsGauge.inVehicle,
                                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                                exit = fadeOut() + scaleOut(targetScale = 0.85f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .offset {
                                        IntOffset(
                                            x = (state.nos.posX * (containerWidthPx - nosSize.width).coerceAtLeast(0f)).roundToInt(),
                                            y = (state.nos.posY * (containerHeightPx - nosSize.height).coerceAtLeast(0f)).roundToInt()
                                        )
                                    }
                                    .onSizeChanged { nosSize = it }
                                    .pointerInput(state.nos.lockPosition) {
                                        if (!latestNosLocked.value) {
                                            var dragX = latestNosPosX.value
                                            var dragY = latestNosPosY.value
                                            detectDragGestures(
                                                onDragStart = {
                                                    dragX = latestNosPosX.value
                                                    dragY = latestNosPosY.value
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragX = (dragX + dragAmount.x / latestNosAvailW.value).coerceIn(0f, 1f)
                                                    dragY = (dragY + dragAmount.y / latestNosAvailH.value).coerceIn(0f, 1f)
                                                    vm.setNosPosition(dragX, dragY, persist = false)
                                                },
                                                onDragEnd = {
                                                    vm.setNosPosition(dragX, dragY, persist = true)
                                                }
                                            )
                                        }
                                    }
                            ) {
                                NosHud(config = state.nos)
                            }

                            // Minimized floating SIMP Liquid Glass Orb (pure frosted glass)
                            AnimatedVisibility(
                                visible = state.isMinimized,
                                enter = fadeIn() + scaleIn(),
                                exit = fadeOut() + scaleOut(),
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (state.showTelemetry) {
                                        TelemetryCapsule(
                                            clock = state.telemetryClock,
                                            fps = state.telemetryFps,
                                            ramMb = state.telemetryRamMb,
                                            tempC = state.telemetryTempC,
                                            showClock = state.showHudClock,
                                            showFps = state.showHudFps,
                                            showTemp = state.showHudTemp,
                                            showRam = state.showHudRam,
                                            sessionMode = state.sessionMode,
                                            trainerEnabled = state.trainerEnabled,
                                            onTap = { vm.setMinimized(false) }
                                        )
                                    }
                                    if (state.trainerEnabled) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color(0x99242730), Color(0x9912141A))
                                                    )
                                                )
                                                .border(
                                                    1.dp,
                                                    Brush.verticalGradient(
                                                        listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.14f))
                                                    ),
                                                    CircleShape
                                                )
                                                .clickable { vm.setMinimized(false) }
                                                .testTag("minimized_orb"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "SIMP",
                                                fontFamily = DisplaySans,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                letterSpacing = 0.6.sp,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Workspace Modal Sheets
                when (state.activeModal) {
                    WorkspaceModal.ENB -> EnbPanelModal(state, vm) { vm.openModal(WorkspaceModal.NONE) }
                    WorkspaceModal.LAUNCHER_SAVES -> LauncherAndSavesSheet(state, vm) { vm.openModal(WorkspaceModal.NONE) }
                    WorkspaceModal.GAME_GRAPHICS -> GameGraphicsSheet(state, vm) { vm.openModal(WorkspaceModal.NONE) }
                    WorkspaceModal.MODS_PLUGINS -> ModsPluginsSheet(state, vm) { vm.openModal(WorkspaceModal.NONE) }
                    WorkspaceModal.UPDATES -> UpdatesSheet(state, vm) { vm.openModal(WorkspaceModal.NONE) }
                    WorkspaceModal.QUICK_EDIT -> QuickAccessEditSheet(state, vm) { vm.openModal(WorkspaceModal.NONE) }
                    WorkspaceModal.NONE -> Unit
                }

                // Floating Liquid Glass Toast feedback
                AnimatedVisibility(
                    visible = state.toastMessage != null,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                ) {
                    val p = LocalTrainerPalette.current
                    val accent = if (state.toastIsError) p.danger else p.accent
                    Surface(
                        color = p.glassElevated.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.75f)),
                        shadowElevation = 12.dp
                    ) {
                        Text(
                            text = state.toastMessage ?: "",
                            fontFamily = TelemetryMono,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (state.toastIsError) p.danger else p.textPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // Onboarding permission flow
            if (state.showOnboarding) {
                OnboardingOverlay(
                    strings = strings,
                    initialOverlay = state.overlayPermGranted,
                    initialNotif = state.notifPermGranted,
                    onComplete = { ov, nf -> vm.completeOnboarding(ov, nf) }
                )
            }

            // Full-screen adaptive GTA V launch loading overlay (iOS spinner vs Pixel spectrum wave)
            AnimatedVisibility(
                visible = state.isLaunching,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LaunchLoadingOverlay(
                    state = state,
                    onCancel = { vm.cancelLaunch() }
                )
            }

            // Item detail inspector dialog
            state.selectedItem?.let { item ->
                ItemInspectorDialog(item = item, onDismiss = { vm.inspectItem(null) })
            }

            // Confirm dialog for Type 9 actions (iOS 27 Liquid Glass)
            state.confirmPendingItem?.let { item ->
                LiquidGlassDialog(
                    onDismissRequest = { vm.requestConfirm(null) },
                    title = {
                        Text(
                            text = item.labelId,
                            fontFamily = DisplaySans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = palette.titleDisplay
                        )
                    },
                    text = {
                        Text(
                            text = item.confirmMessage ?: "Are you sure you want to proceed?",
                            color = palette.textSecondary,
                            fontSize = 13.sp
                        )
                    },
                    dismissButton = {
                        TextButton(onClick = { vm.requestConfirm(null) }) {
                            Text(strings.cancel, color = palette.textSecondary)
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val target = item
                                vm.requestConfirm(null)
                                if (target.key == "TRAINER_EXIT_ITEM_ID") {
                                    vm.exitToLauncher()
                                } else {
                                    vm.executeMenuItem(target, null)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.danger, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.confirm, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }
    }
}

