package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bridge.CommandResult
import com.example.bridge.MenuItem
import com.example.bridge.MenuItemClass
import com.example.bridge.SessionMode
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings
import com.example.data.HandlingMode
import com.example.data.MenuCatalog
import com.example.data.NfsBlinkerState
import com.example.data.NfsSkinId
import com.example.data.NfsSpeedUnit
import com.example.data.NosConfig
import com.example.data.NosGamepadButton
import com.example.ui.screens.SettingsPanel
import com.example.ui.state.RailTab
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.state.WorkspaceModal
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassSlider
import com.example.ui.theme.LiquidGlassTile
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import com.example.ui.theme.TrainerWallpaperPreset
import com.example.ui.theme.UiDesignStyle
import androidx.compose.ui.graphics.lerp

@Composable
fun TrainerWindow(
    state: SimpleUiState,
    strings: LocalizedStrings,
    viewModel: SimpleViewModel,
    onPickBackgroundPhoto: () -> Unit,
    onPickTrainerWallpaper: () -> Unit,
    modifier: Modifier = Modifier,
    onResizeDrag: (dxPx: Float, dyPx: Float) -> Unit = { _, _ -> }
) {
    val palette = LocalTrainerPalette.current
    val outerGlass = LocalGlassConfig.current
    val useId = state.language == AppLanguage.ID
    val activeToggleCount = state.toggleStates.count { it.value }
    val latestResizeDrag = rememberUpdatedState(onResizeDrag)

    val isPureTransparent = state.customTrainerWallpaper == null && state.trainerWallpaperPreset == TrainerWallpaperPreset.TRANSPARENT
    val effectiveAlpha = state.trainerOpacity.coerceIn(0.04f, 0.95f)
    val hasWallpaperImage = state.customTrainerWallpaper != null || state.trainerWallpaperPreset == TrainerWallpaperPreset.CRYSTAL_ART
    val panelShellAlpha = when {
        !outerGlass.glassEnabled -> 0.94f
        hasWallpaperImage -> (effectiveAlpha * 0.44f).coerceIn(0.03f, 0.46f)
        isPureTransparent -> effectiveAlpha
        else -> effectiveAlpha
    }
    val wpBlurDp = if (outerGlass.glassEnabled) (state.trainerBlur * 0.55f).coerceIn(0f, 18f) else 0f

    val isPixel = outerGlass.isPixel
    CompositionLocalProvider(
        LocalGlassConfig provides outerGlass.copy(
            opacity = effectiveAlpha,
            blurRadiusDp = state.trainerBlur
        )
    ) {
        LiquidGlassPanel(
            modifier = modifier.testTag("trainer_window"),
            shape = RoundedCornerShape(if (isPixel) 28.dp else 30.dp),
            alphaOverride = panelShellAlpha,
            elevation = if (effectiveAlpha < 0.25f && outerGlass.glassEnabled) 6.dp else if (isPixel) 8.dp else 22.dp,
            borderWidth = 0.9.dp
        ) {
            // Dedicated Trainer Wallpaper layered strictly inside SIMP TRAINER and scaled by trainerOpacity + trainerBlur
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.customTrainerWallpaper != null -> {
                        Image(
                            bitmap = state.customTrainerWallpaper,
                            contentDescription = "Trainer wallpaper",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (wpBlurDp > 0.5f) Modifier.blur(wpBlurDp.dp) else Modifier)
                                .alpha((effectiveAlpha + 0.22f).coerceIn(0.10f, 0.96f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(palette.glassRail.copy(alpha = (effectiveAlpha * 0.40f).coerceIn(0.04f, 0.34f)))
                        )
                    }
                    state.trainerWallpaperPreset == TrainerWallpaperPreset.CRYSTAL_ART -> {
                        val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_simp_glass_banner) else null
                        AsyncImage(
                            model = R.drawable.img_simp_glass_banner,
                            contentDescription = "Trainer crystal glass wallpaper",
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (wpBlurDp > 0.5f) Modifier.blur(wpBlurDp.dp) else Modifier)
                                .alpha((effectiveAlpha + 0.20f).coerceIn(0.10f, 0.94f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(palette.glassRail.copy(alpha = (effectiveAlpha * 0.42f).coerceIn(0.04f, 0.36f)))
                        )
                    }
                    state.trainerWallpaperPreset == TrainerWallpaperPreset.SILVER_MIST -> {
                        val a1 = (effectiveAlpha * 0.88f).coerceIn(0.04f, 0.86f)
                        val a2 = (effectiveAlpha * 0.82f).coerceIn(0.04f, 0.80f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (wpBlurDp > 0.5f) Modifier.blur(wpBlurDp.dp) else Modifier)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF262A33).copy(alpha = a1),
                                            Color(0xFF15171C).copy(alpha = a2),
                                            Color(0xFF1E2026).copy(alpha = a1)
                                        )
                                    )
                                )
                        )
                    }
                    state.trainerWallpaperPreset == TrainerWallpaperPreset.SMOKED_DARK -> {
                        val a1 = (effectiveAlpha * 0.90f).coerceIn(0.04f, 0.88f)
                        val a2 = (effectiveAlpha * 0.84f).coerceIn(0.04f, 0.82f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (wpBlurDp > 0.5f) Modifier.blur(wpBlurDp.dp) else Modifier)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFF0A0B0E).copy(alpha = a1),
                                            Color(0xFF101216).copy(alpha = a2)
                                        )
                                    )
                                )
                        )
                    }
                    else -> Unit
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isCompactWidth = maxWidth < 430.dp
                    val isShortHeight = maxHeight < 310.dp
                    val railWidth = if (isCompactWidth) 52.dp else 68.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                    // Left Vertical iOS 27 Liquid Glass Rail (adaptive width + scrollable on compact landscape!)
                    Column(
                        modifier = Modifier
                            .width(railWidth)
                            .fillMaxHeight()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        palette.glassRail.copy(alpha = (effectiveAlpha * 0.86f).coerceIn(0.04f, 0.86f)),
                                        palette.glassRail.copy(alpha = (effectiveAlpha * 0.72f).coerceIn(0.03f, 0.80f))
                                    )
                                )
                            )
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 10.dp, horizontal = if (isCompactWidth) 4.dp else 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                RailButton(Icons.Rounded.Home, strings.navHome, state.activeTab == RailTab.HOME, "rail_home", compact = isCompactWidth) {
                    viewModel.selectTab(RailTab.HOME)
                }
                Spacer(Modifier.height(4.dp))
                RailButton(Icons.Rounded.Search, strings.navSearch, state.activeTab == RailTab.SEARCH, "rail_search", compact = isCompactWidth) {
                    viewModel.selectTab(RailTab.SEARCH)
                }
                Spacer(Modifier.height(4.dp))
                RailButton(Icons.Rounded.Star, strings.navFavorites, state.activeTab == RailTab.FAVORITES, "rail_favorites", compact = isCompactWidth) {
                    viewModel.selectTab(RailTab.FAVORITES)
                }
                Spacer(Modifier.height(4.dp))
                RailButton(Icons.Rounded.History, strings.navHistory, state.activeTab == RailTab.HISTORY, "rail_history", compact = isCompactWidth) {
                    viewModel.selectTab(RailTab.HISTORY)
                }
                Spacer(Modifier.height(4.dp))
                RailButton(
                    icon = Icons.Rounded.GraphicEq,
                    label = strings.navActive,
                    selected = state.activeTab == RailTab.ACTIVE,
                    testTag = "rail_active",
                    badgeCount = activeToggleCount,
                    compact = isCompactWidth
                ) {
                    viewModel.selectTab(RailTab.ACTIVE)
                }
                Spacer(Modifier.height(4.dp))
                RailButton(Icons.Rounded.Settings, strings.navSettings, state.activeTab == RailTab.SETTINGS, "rail_settings", compact = isCompactWidth) {
                    viewModel.selectTab(RailTab.SETTINGS)
                }

                Spacer(Modifier.weight(1f))

                // Exit button pinned to bottom returns to Launcher
                RailButton(
                    icon = Icons.AutoMirrored.Rounded.ExitToApp,
                    label = strings.navExit,
                    selected = false,
                    testTag = "rail_exit",
                    tintOverride = palette.textSecondary,
                    compact = isCompactWidth
                ) {
                    viewModel.exitToLauncher()
                }
            }

            // Thin vertical specular glass divider
            Box(
                modifier = Modifier
                    .width(0.8.dp)
                    .fillMaxHeight()
                    .background(palette.glassHighlight.copy(alpha = if (palette.isDark) 0.14f else 0.35f))
            )

            // Right main pane — switches cleanly between iOS 27 Glass header and Google Pixel M3 tonal header
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                val badgeText = when {
                    !state.trainerEnabled -> "OFF"
                    state.sessionMode == SessionMode.ONLINE -> "ONLINE (SP-ONLY)"
                    state.sessionMode == SessionMode.SANDBOX -> "SANDBOX"
                    else -> "STORY"
                }
                val isDanger = state.sessionMode == SessionMode.ONLINE
                if (isPixel) {
                    PixelAndroidTrainerHeader(
                        badgeText = badgeText,
                        isDanger = isDanger,
                        onSwitchToIos = { viewModel.setUiDesignStyle(UiDesignStyle.IOS_GLASS) },
                        onMinimize = { viewModel.setMinimized(true) },
                        onClose = { viewModel.setMinimized(true) }
                    )
                } else {
                    IosGlassTrainerHeader(
                        gameVersion = state.gameVersion.label,
                        badgeText = badgeText,
                        isDanger = isDanger,
                        onSwitchToPixel = { viewModel.setUiDesignStyle(UiDesignStyle.PIXEL_ANDROID) },
                        onMinimize = { viewModel.setMinimized(true) },
                        onClose = { viewModel.setMinimized(true) }
                    )
                }

                // Guard banners
                if (state.sessionMode == SessionMode.ONLINE) {
                    Surface(
                        color = palette.danger.copy(alpha = 0.2f),
                        border = BorderStroke(0.9.dp, palette.danger.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Rounded.Warning, null, tint = palette.danger, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = CommandResult.ONLINE_BLOCKED_RAW,
                                fontFamily = TelemetryMono,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.danger
                            )
                        }
                    }
                } else if (!state.overlayPermGranted) {
                    Surface(
                        onClick = { viewModel.reopenOnboarding() },
                        color = palette.warning.copy(alpha = 0.18f),
                        border = BorderStroke(0.9.dp, palette.warning.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Izin overlay belum aktif — ketuk untuk membuka pengaturan izin.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.warning,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                AnimatedContent(
                    targetState = Triple(state.activeTab, state.submenuStack.lastOrNull(), state.language),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "paneContent",
                    modifier = Modifier.weight(1f)
                ) { (tab, activeSubmenu, _) ->
                    when (tab) {
                        RailTab.HOME -> {
                            when {
                                activeSubmenu == "hud_ops" -> HudMonitorView(state = state, viewModel = viewModel)
                                activeSubmenu == "drift_ops" -> DriftHandlingView(state = state, viewModel = viewModel)
                                activeSubmenu != null -> SubmenuView(
                                    submenuId = activeSubmenu,
                                    stack = state.submenuStack,
                                    state = state,
                                    useId = useId,
                                    viewModel = viewModel
                                )
                                else -> HomeGridView(
                                    state = state,
                                    strings = strings,
                                    useId = useId,
                                    viewModel = viewModel,
                                    compactWidth = isCompactWidth,
                                    shortHeight = isShortHeight
                                )
                            }
                        }
                        RailTab.SEARCH -> SearchView(state, strings, useId, viewModel)
                        RailTab.FAVORITES -> FavoritesView(state, strings, useId, viewModel)
                        RailTab.HISTORY -> HistoryView(state, strings)
                        RailTab.ACTIVE -> ActiveView(state, strings, useId, viewModel)
                        RailTab.SETTINGS -> SettingsPanel(
                            state = state,
                            strings = strings,
                            viewModel = viewModel,
                            onPickBackgroundPhoto = onPickBackgroundPhoto,
                            onPickTrainerWallpaper = onPickTrainerWallpaper,
                            isTrainer = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
            } // end BoxWithConstraints

            // Subtle interactive bottom-right corner resize grip (iOS floating sheet affordance)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(48.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            latestResizeDrag.value(dragAmount.x, dragAmount.y)
                        }
                    }
                    .testTag("trainer_resize_handle"),
                contentAlignment = Alignment.BottomEnd
            ) {
                Canvas(
                    modifier = Modifier
                        .padding(end = 9.dp, bottom = 9.dp)
                        .size(14.dp)
                ) {
                    val strokeColor = palette.textMuted.copy(alpha = 0.58f)
                    val w = size.width
                    val h = size.height
                    drawLine(
                        color = strokeColor,
                        start = Offset(w * 0.25f, h),
                        end = Offset(w, h * 0.25f),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = strokeColor,
                        start = Offset(w * 0.62f, h),
                        end = Offset(w, h * 0.62f),
                        strokeWidth = 2.2f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
    }
}

/**
 * Pure iOS 27 Liquid Glass Trainer Header — zero monogram box clutter,
 * crisp typography, subtle status capsule, and matching frosted glass window orbs.
 */
@Composable
private fun IosGlassTrainerHeader(
    gameVersion: String,
    badgeText: String,
    isDanger: Boolean,
    onSwitchToPixel: () -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SIMP",
                        fontFamily = DisplaySans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp,
                        color = palette.titleDisplay,
                        letterSpacing = 0.2.sp
                    )
                    Surface(
                        color = if (isDanger) palette.danger.copy(alpha = 0.18f) else palette.glassElevated.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            0.65.dp,
                            if (isDanger) palette.danger.copy(alpha = 0.50f) else palette.glassBorderTop.copy(alpha = 0.28f)
                        )
                    ) {
                        Text(
                            text = badgeText,
                            fontFamily = TelemetryMono,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDanger) palette.danger else palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "Simple Project v1.0  •  Powered by Draccotech",
                    fontFamily = DisplaySans,
                    fontSize = 10.sp,
                    color = palette.titleSection.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = onSwitchToPixel,
                shape = CircleShape,
                color = palette.glassElevated.copy(alpha = 0.55f),
                border = BorderStroke(0.75.dp, palette.glassBorderTop.copy(alpha = 0.35f)),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("trainer_style_switch_btn")
            ) {
                Text(
                    text = "iOS 27",
                    fontFamily = TelemetryMono,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }

            IconButton(onClick = onMinimize, modifier = Modifier.testTag("trainer_minimize_button")) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(palette.glassElevated.copy(alpha = 0.55f))
                        .border(0.75.dp, palette.glassBorderTop.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Remove, "Minimize", tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                }
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("trainer_close_button")) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(palette.glassElevated.copy(alpha = 0.55f))
                        .border(0.75.dp, palette.glassBorderTop.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, "Close", tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.6.dp)
                .background(palette.glassBorderBottom.copy(alpha = 0.35f))
        )
    }
}

/**
 * Pure Google Pixel Material You / M3 Expressive Trainer header with tonal icon buttons
 * and 1-tap switcher back to iOS 27 Liquid Glass.
 */
@Composable
private fun PixelAndroidTrainerHeader(
    badgeText: String,
    isDanger: Boolean,
    onSwitchToIos: () -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SIMP",
                        fontFamily = DisplaySans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.5.sp,
                        color = palette.titleDisplay,
                        letterSpacing = (-0.2).sp
                    )
                    Surface(
                        color = if (isDanger) palette.danger else palette.accent,
                        shape = CircleShape
                    ) {
                        Text(
                            text = badgeText,
                            fontFamily = TelemetryMono,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDanger) Color.White else palette.onAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                        )
                    }
                }
                Text(
                    text = "Simple Project • Material You",
                    fontFamily = DisplaySans,
                    fontSize = 10.sp,
                    color = palette.titleSection,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = onSwitchToIos,
                shape = CircleShape,
                color = lerp(palette.glassElevated, palette.accent, 0.22f),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("trainer_style_switch_btn")
            ) {
                Text(
                    text = "Pixel M3",
                    fontFamily = TelemetryMono,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleDisplay,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            IconButton(onClick = onMinimize, modifier = Modifier.testTag("trainer_minimize_button")) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.glassElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Remove, "Minimize", tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                }
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("trainer_close_button")) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.glassElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, "Close", tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(palette.textMuted.copy(alpha = 0.14f))
        )
    }
}

@Composable
private fun RailButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    testTag: String,
    badgeCount: Int = 0,
    tintOverride: Color? = null,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val isPixel = LocalGlassConfig.current.isPixel
    if (isPixel) {
        // Pure Material 3 NavigationRail capsule indicator behind the icon
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onClick)
                .padding(vertical = 4.dp)
                .testTag(testTag)
        ) {
            Box(
                modifier = Modifier
                    .width(if (compact) 42.dp else 52.dp)
                    .height(28.dp)
                    .clip(CircleShape)
                    .background(if (selected) palette.accent else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tintOverride ?: if (selected) palette.onAccent else palette.textMuted,
                    modifier = Modifier.size(18.dp)
                )
                if (badgeCount > 0 && !selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 6.dp, top = 2.dp)
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(palette.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeCount.coerceAtMost(9).toString(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.onAccent
                        )
                    }
                }
            }
            if (!compact) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label,
                    fontSize = 8.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) palette.titleDisplay else palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        return
    }
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 48.dp else 50.dp)
            .clip(shape)
            .background(
                if (selected) palette.accent.copy(alpha = 0.22f) else Color.Transparent
            )
            .border(
                width = if (selected) 0.9.dp else 0.dp,
                color = if (selected) palette.accent.copy(alpha = 0.65f) else Color.Transparent,
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tintOverride ?: if (selected) palette.textPrimary else palette.textMuted,
                    modifier = Modifier.size(19.dp)
                )
                if (badgeCount > 0 && !selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(palette.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeCount.coerceAtMost(9).toString(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.onAccent
                        )
                    }
                }
            }
            if (!compact) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label,
                    fontFamily = DisplaySans,
                    fontSize = 9.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = tintOverride ?: if (selected) palette.textPrimary else palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeGridView(
    state: SimpleUiState,
    strings: LocalizedStrings,
    useId: Boolean,
    viewModel: SimpleViewModel,
    compactWidth: Boolean = false,
    shortHeight: Boolean = false
) {
    val palette = LocalTrainerPalette.current
    val playersDisabledItem = MenuCatalog.findByKey("main_players")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = if (compactWidth) 10.dp else 14.dp,
            vertical = if (shortHeight) 8.dp else 12.dp
        ),
        verticalArrangement = Arrangement.spacedBy(if (shortHeight) 7.dp else 10.dp)
    ) {
        // Akses cepat header + Atur
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.quickAccess,
                    fontFamily = DisplaySans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleDisplay
                )
                Surface(
                    onClick = { viewModel.openModal(WorkspaceModal.QUICK_EDIT) },
                    color = Color.Transparent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("quick_edit_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, null, tint = palette.textPrimary, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = strings.edit,
                            fontFamily = DisplaySans,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }

        // Quick Action Pills (exact 3-pill strip: Kebal, Perbaiki, Titik peta — vertical when narrow so labels stay crisp)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compactWidth) 6.dp else 8.dp)
            ) {
                state.quickActionKeys.forEach { key ->
                    val item = MenuCatalog.findByKey(key) ?: return@forEach
                    val isToggle = item.type == 2
                    val isOn = state.toggleStates[key] == true
                    val icon = when (key) {
                        "pl_god" -> Icons.Rounded.Shield
                        "ext_veh_fix_all" -> Icons.Rounded.Build
                        "tp_waypoint" -> Icons.Rounded.LocationOn
                        else -> Icons.Rounded.Bolt
                    }
                    LiquidGlassTile(
                        onClick = {
                            if (isToggle) viewModel.executeMenuItem(item, !isOn)
                            else viewModel.executeMenuItem(item, null)
                        },
                        selected = isToggle && isOn,
                        shape = RoundedCornerShape(18.dp),
                        testTag = "quick_$key",
                        modifier = Modifier
                            .weight(1f)
                            .height(if (compactWidth) 54.dp else 48.dp)
                    ) {
                        if (compactWidth) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isToggle && isOn) palette.accent else palette.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = if (useId) item.labelId else item.label,
                                    fontFamily = DisplaySans,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isToggle && isOn) palette.accent else palette.textPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (useId) item.labelId else item.label,
                                    fontFamily = DisplaySans,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Menu utama section
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.mainMenu,
                fontFamily = DisplaySans,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleDisplay
            )
        }

        // Balanced Liquid Glass grid:
        // - Standard (>= 430dp): 3x3 grid + balanced 2-col row (HUD & Monitor | ENB / Visual)
        // - Compact (< 430dp):   2x5 grid (includes HUD & Monitor as tile #10 so ZERO orphan gap!) + full-width ENB / Visual
        val hudActive = state.showTelemetry || state.showSpeedometer || state.nos.enabled
        val coreGridItems = listOf(
            Triple("player_ops", strings.tilePlayer, Icons.Rounded.Person),
            Triple("vehicle_ops", strings.tileVehicle, Icons.Rounded.DirectionsCar),
            Triple("teleport_ops", strings.tileTeleport, Icons.Rounded.LocationOn),
            Triple("weapon_ops", strings.tileWeapon, Icons.Rounded.TrackChanges),
            Triple("weather_ops", strings.tileWeather, Icons.Rounded.Cloud),
            Triple("time_ops", strings.tileTime, Icons.Rounded.Schedule),
            Triple("world_ops", strings.tileWorld, Icons.Rounded.Public),
            Triple("spooner_ops", strings.tileSpooner, Icons.Rounded.ViewInAr),
            Triple("misc_ops", strings.tileMisc, Icons.Rounded.Tune)
        )
        val gridItems = if (compactWidth) {
            coreGridItems + Triple("hud_ops", "HUD & NOS", Icons.Rounded.Speed)
        } else {
            coreGridItems
        }
        val colCount = if (compactWidth) 2 else 3
        val tileHeight = if (shortHeight) 50.dp else 62.dp
        gridItems.chunked(colCount).forEach { rowItems ->
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (compactWidth) 7.dp else 9.dp)
                ) {
                    rowItems.forEach { (submenuId, label, icon) ->
                        val isHudTile = submenuId == "hud_ops"
                        val iconTint = when (submenuId) {
                            "player_ops" -> palette.accent
                            "vehicle_ops" -> palette.accentSecondary
                            "teleport_ops" -> palette.titleSection
                            "weapon_ops" -> palette.danger
                            "weather_ops" -> palette.titleDisplay
                            "time_ops" -> palette.warning
                            "world_ops" -> palette.success
                            "spooner_ops" -> palette.accentSecondary
                            "misc_ops" -> palette.accent
                            else -> if (isHudTile && hudActive) palette.accent else palette.titleDisplay
                        }
                        LiquidGlassTile(
                            onClick = { viewModel.openSubmenu(submenuId) },
                            selected = isHudTile && hudActive,
                            shape = RoundedCornerShape(18.dp),
                            testTag = "tile_$submenuId",
                            modifier = Modifier
                                .weight(1f)
                                .height(tileHeight)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = iconTint,
                                    modifier = Modifier.size(if (shortHeight) 18.dp else 20.dp)
                                )
                                Spacer(Modifier.height(if (shortHeight) 2.dp else 4.dp))
                                Text(
                                    text = label,
                                    fontFamily = DisplaySans,
                                    fontSize = if (compactWidth) 10.5.sp else 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom row: always 100% balanced — 2 tiles when compact (Drift | ENB), 3 tiles when standard (HUD & NOS | Drift | ENB)
        item {
            val driftActive = state.drift.mode != HandlingMode.OFF
            if (compactWidth) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    LiquidGlassTile(
                        onClick = { viewModel.openSubmenu("drift_ops") },
                        selected = driftActive,
                        shape = RoundedCornerShape(18.dp),
                        testTag = "tile_drift_ops",
                        modifier = Modifier
                            .weight(1f)
                            .height(if (shortHeight) 48.dp else 52.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = "Drift",
                                tint = if (driftActive) palette.accent else palette.textPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (driftActive) state.drift.mode.label else "Drift",
                                fontFamily = DisplaySans,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    LiquidGlassTile(
                        onClick = { viewModel.openModal(WorkspaceModal.ENB) },
                        shape = RoundedCornerShape(18.dp),
                        testTag = "tile_enb_ops",
                        modifier = Modifier
                            .weight(1f)
                            .height(if (shortHeight) 48.dp else 52.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = strings.tileEnb,
                                tint = palette.textPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "ENB",
                                fontFamily = DisplaySans,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    LiquidGlassTile(
                        onClick = { viewModel.openSubmenu("hud_ops") },
                        selected = hudActive,
                        shape = RoundedCornerShape(18.dp),
                        testTag = "tile_hud_ops",
                        modifier = Modifier
                            .weight(1f)
                            .height(if (shortHeight) 48.dp else 54.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = "HUD & NOS",
                                tint = if (hudActive) palette.accent else palette.textPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "HUD & NOS",
                                fontFamily = DisplaySans,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    LiquidGlassTile(
                        onClick = { viewModel.openSubmenu("drift_ops") },
                        selected = driftActive,
                        shape = RoundedCornerShape(18.dp),
                        testTag = "tile_drift_ops",
                        modifier = Modifier
                            .weight(1f)
                            .height(if (shortHeight) 48.dp else 54.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = "Drift / Wheelie / 4x4",
                                tint = if (driftActive) palette.accent else palette.textPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (driftActive) state.drift.mode.label else "Drift / 4x4",
                                fontFamily = DisplaySans,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    LiquidGlassTile(
                        onClick = { viewModel.openModal(WorkspaceModal.ENB) },
                        shape = RoundedCornerShape(18.dp),
                        testTag = "tile_enb_ops",
                        modifier = Modifier
                            .weight(1f)
                            .height(if (shortHeight) 48.dp else 54.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = strings.tileEnb,
                                tint = palette.textPrimary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "ENB / Visual",
                                fontFamily = DisplaySans,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Quick jump back to Launcher pages (balanced rows in both standard & compact widths)
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Simple Project Launcher",
                fontFamily = TelemetryMono,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleSection,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (compactWidth) 7.dp else 8.dp)) {
                UtilityTile(Icons.Rounded.RocketLaunch, strings.launcherTitle, "util_launcher", Modifier.weight(1f)) {
                    viewModel.exitToLauncher()
                }
                UtilityTile(Icons.Rounded.Save, strings.savesTitle, "util_saves", Modifier.weight(1f)) {
                    viewModel.openModal(WorkspaceModal.LAUNCHER_SAVES)
                }
            }
            Spacer(Modifier.height(if (compactWidth) 7.dp else 8.dp))
            if (compactWidth) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    UtilityTile(Icons.Rounded.Tune, strings.gameSettingsTitle, "util_graphics", Modifier.weight(1f)) {
                        viewModel.openModal(WorkspaceModal.GAME_GRAPHICS)
                    }
                    UtilityTile(Icons.Rounded.Extension, strings.modsPluginsTitle, "util_mods", Modifier.weight(1f)) {
                        viewModel.openModal(WorkspaceModal.MODS_PLUGINS)
                    }
                }
                Spacer(Modifier.height(7.dp))
                UtilityTile(Icons.Rounded.SystemUpdate, strings.updatesTitle, "util_updates", Modifier.fillMaxWidth()) {
                    viewModel.openModal(WorkspaceModal.UPDATES)
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UtilityTile(Icons.Rounded.Tune, strings.gameSettingsTitle, "util_graphics", Modifier.weight(1f)) {
                        viewModel.openModal(WorkspaceModal.GAME_GRAPHICS)
                    }
                    UtilityTile(Icons.Rounded.Extension, strings.modsPluginsTitle, "util_mods", Modifier.weight(1f)) {
                        viewModel.openModal(WorkspaceModal.MODS_PLUGINS)
                    }
                    UtilityTile(Icons.Rounded.SystemUpdate, strings.updatesTitle, "util_updates", Modifier.weight(1f)) {
                        viewModel.openModal(WorkspaceModal.UPDATES)
                    }
                }
            }
        }

        // Bottom disabled main_players row (clean minimalist iOS style, zero letter badge)
        if (playersDisabledItem != null) {
            item {
                LiquidGlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(0.48f)
                        .testTag("tile_main_players")
                        .clickable { viewModel.inspectItem(playersDisabledItem) },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    opacityScale = 0.72f,
                    elevation = 0.dp,
                    borderWidth = 0.75.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Block, null, tint = palette.danger, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (useId) playersDisabledItem.labelId else playersDisabledItem.label,
                                fontFamily = DisplaySans,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = MenuItemClass.CLASS_C.defaultReason,
                                fontFamily = DisplaySans,
                                fontSize = 10.sp,
                                color = palette.danger
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun UtilityTile(
    icon: ImageVector,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassTile(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        testTag = testTag,
        modifier = modifier.height(50.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(icon, null, tint = palette.accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SubmenuView(
    submenuId: String,
    stack: List<String>,
    state: SimpleUiState,
    useId: Boolean,
    viewModel: SimpleViewModel
) {
    val palette = LocalTrainerPalette.current
    val items = MenuCatalog.itemsIn(submenuId)
    val breadcrumb = (listOf("Main") + stack).joinToString(" › ")

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier.testTag("submenu_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = palette.textPrimary)
            }
            Text(
                text = breadcrumb,
                fontFamily = TelemetryMono,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleSection,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items, key = { it.key }) { item ->
                MenuItemRow(
                    item = item,
                    useIndonesian = useId,
                    isFavorite = state.favorites.contains(item.key),
                    toggleValue = state.toggleStates[item.key] == true,
                    sliderValue = state.sliderValues[item.key] ?: item.defaultValue,
                    selectIndex = state.selectIndices[item.key] ?: 0,
                    textValue = state.textValues[item.key] ?: "",
                    colorValue = state.colorValues[item.key],
                    onOpenSubmenu = { viewModel.openSubmenu(it) },
                    onExecute = { mi, v -> viewModel.executeMenuItem(mi, v) },
                    onRequestConfirm = { viewModel.requestConfirm(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onInspect = { viewModel.inspectItem(it) },
                    onPickColor = { mi, c -> viewModel.updateColorValue(mi, c) }
                )
            }
        }
    }
}

@Composable
private fun SearchView(
    state: SimpleUiState,
    strings: LocalizedStrings,
    useId: Boolean,
    viewModel: SimpleViewModel
) {
    val palette = LocalTrainerPalette.current
    val results = MenuCatalog.search(state.searchQuery, state.searchOnlyAvailable)

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = { Text(strings.searchPlaceholder, fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = palette.accent) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.glassBorderTop.copy(alpha = 0.25f),
                focusedTextColor = palette.textPrimary,
                unfocusedTextColor = palette.textPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_input")
        )
        Spacer(Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterChip(
                selected = state.searchOnlyAvailable,
                onClick = { viewModel.toggleSearchOnlyAvailable() },
                label = { Text("Tersedia saja", fontSize = 11.5.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.accent.copy(alpha = 0.25f),
                    selectedLabelColor = palette.textPrimary
                )
            )
            Text(
                text = "${results.size} item",
                fontFamily = TelemetryMono,
                fontSize = 10.5.sp,
                color = palette.textMuted
            )
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(results, key = { it.key }) { item ->
                MenuItemRow(
                    item = item,
                    useIndonesian = useId,
                    isFavorite = state.favorites.contains(item.key),
                    toggleValue = state.toggleStates[item.key] == true,
                    sliderValue = state.sliderValues[item.key] ?: item.defaultValue,
                    selectIndex = state.selectIndices[item.key] ?: 0,
                    textValue = state.textValues[item.key] ?: "",
                    colorValue = state.colorValues[item.key],
                    onOpenSubmenu = { viewModel.openSubmenu(it) },
                    onExecute = { mi, v -> viewModel.executeMenuItem(mi, v) },
                    onRequestConfirm = { viewModel.requestConfirm(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onInspect = { viewModel.inspectItem(it) },
                    onPickColor = { mi, c -> viewModel.updateColorValue(mi, c) }
                )
            }
        }
    }
}

@Composable
private fun FavoritesView(
    state: SimpleUiState,
    strings: LocalizedStrings,
    useId: Boolean,
    viewModel: SimpleViewModel
) {
    val favItems = state.favorites.mapNotNull { MenuCatalog.findByKey(it) }
    if (favItems.isEmpty()) {
        EmptyStateCard(Icons.Rounded.Star, strings.emptyFavorites)
    } else {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(favItems, key = { it.key }) { item ->
                MenuItemRow(
                    item = item,
                    useIndonesian = useId,
                    isFavorite = true,
                    toggleValue = state.toggleStates[item.key] == true,
                    sliderValue = state.sliderValues[item.key] ?: item.defaultValue,
                    selectIndex = state.selectIndices[item.key] ?: 0,
                    textValue = state.textValues[item.key] ?: "",
                    colorValue = state.colorValues[item.key],
                    onOpenSubmenu = { viewModel.openSubmenu(it) },
                    onExecute = { mi, v -> viewModel.executeMenuItem(mi, v) },
                    onRequestConfirm = { viewModel.requestConfirm(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onInspect = { viewModel.inspectItem(it) },
                    onPickColor = { mi, c -> viewModel.updateColorValue(mi, c) }
                )
            }
        }
    }
}

@Composable
private fun ActiveView(
    state: SimpleUiState,
    strings: LocalizedStrings,
    useId: Boolean,
    viewModel: SimpleViewModel
) {
    val activeItems = state.toggleStates.filterValues { it }.keys.mapNotNull { MenuCatalog.findByKey(it) }
    if (activeItems.isEmpty()) {
        EmptyStateCard(Icons.Rounded.GraphicEq, strings.emptyActive)
    } else {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(activeItems, key = { it.key }) { item ->
                MenuItemRow(
                    item = item,
                    useIndonesian = useId,
                    isFavorite = state.favorites.contains(item.key),
                    toggleValue = true,
                    sliderValue = state.sliderValues[item.key] ?: item.defaultValue,
                    selectIndex = state.selectIndices[item.key] ?: 0,
                    textValue = state.textValues[item.key] ?: "",
                    colorValue = state.colorValues[item.key],
                    onOpenSubmenu = { viewModel.openSubmenu(it) },
                    onExecute = { mi, v -> viewModel.executeMenuItem(mi, v) },
                    onRequestConfirm = { viewModel.requestConfirm(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onInspect = { viewModel.inspectItem(it) },
                    onPickColor = { mi, c -> viewModel.updateColorValue(mi, c) }
                )
            }
        }
    }
}

@Composable
private fun HistoryView(state: SimpleUiState, strings: LocalizedStrings) {
    val palette = LocalTrainerPalette.current
    if (state.historyLog.isEmpty()) {
        EmptyStateCard(Icons.Rounded.History, strings.emptyHistory)
    } else {
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.historyLog, key = { it.id }) { entry ->
                LiquidGlassPanel(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    opacityScale = 0.78f,
                    elevation = 2.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${entry.key} → ${entry.command}",
                                fontFamily = TelemetryMono,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (entry.ok) palette.accent else palette.danger
                            )
                            Text(
                                text = entry.timeLabel,
                                fontFamily = TelemetryMono,
                                fontSize = 10.sp,
                                color = palette.textMuted
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = entry.replyRaw,
                            fontFamily = TelemetryMono,
                            fontSize = 11.sp,
                            color = if (entry.ok) palette.textSecondary else palette.danger
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(icon: ImageVector, message: String) {
    val palette = LocalTrainerPalette.current
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = palette.accent, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = message,
                fontSize = 13.sp,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Dedicated HUD & Monitor submenu inside SIMP TRAINER (all OFF by default on initial launch).
 * Lets users toggle the floating monitor bar (Clock, FPS, real device Temp °C, RAM) and Speedometer.
 */
@Composable
private fun HudMonitorView(
    state: SimpleUiState,
    viewModel: SimpleViewModel
) {
    val palette = LocalTrainerPalette.current
    val tempDisplay = if (state.telemetryTempC > 0f) "${"%.1f".format(state.telemetryTempC)}°C" else "Sensor tidak tersedia"

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier.testTag("hud_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = palette.textPrimary)
            }
            Text(
                text = "HUD & Monitor",
                fontFamily = DisplaySans,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleDisplay,
                modifier = Modifier.weight(1f)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                HudToggleRow(
                    title = "Aktifkan Monitor Bar Atas",
                    subtitle = "Kapsul kaca mengambang untuk Jam, FPS, dan Suhu HP",
                    checked = state.showTelemetry,
                    testTag = "hud_toggle_master",
                    onCheckedChange = { viewModel.setShowTelemetry(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Jam Real-Time",
                    subtitle = "Saat ini ${state.telemetryClock} • Pengingat agar tidak terlalu lama main",
                    checked = state.showHudClock,
                    testTag = "hud_toggle_clock",
                    onCheckedChange = { viewModel.setShowHudClock(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Counter FPS",
                    subtitle = "Menampilkan estimasi frame rate di bar monitor",
                    checked = state.showHudFps,
                    testTag = "hud_toggle_fps",
                    onCheckedChange = { viewModel.setShowHudFps(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Suhu HP (Sensor Baterai)",
                    subtitle = "Pembacaan perangkat: $tempDisplay",
                    checked = state.showHudTemp,
                    testTag = "hud_toggle_temp",
                    onCheckedChange = { viewModel.setShowHudTemp(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Penggunaan RAM",
                    subtitle = "Opsional • Tampilkan pemakaian memori di bar monitor",
                    checked = state.showHudRam,
                    testTag = "hud_toggle_ram",
                    onCheckedChange = { viewModel.setShowHudRam(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Speedometer (NFSgauge)",
                    subtitle = "Pure NFSgauge tanpa bingkai iOS • ${if (state.nfsGauge.customAssetCount > 0) "${state.nfsGauge.customAssetCount} PNG dimuat" else "skin bawaan aktif"}",
                    checked = state.showSpeedometer,
                    testTag = "hud_toggle_speedometer",
                    onCheckedChange = { viewModel.setShowSpeedometer(it) }
                )
            }
            item {
                val g = state.nfsGauge
                LiquidGlassPanel(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    opacityScale = 0.74f,
                    elevation = 0.dp,
                    borderWidth = 0.75.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SETELAN NFSGAUGE",
                                fontFamily = TelemetryMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleSection,
                                letterSpacing = 0.9.sp
                            )
                            Surface(
                                onClick = { viewModel.reloadNfsGaugeAssets(silent = false) },
                                color = palette.glassElevated.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.7.dp, palette.glassBorderTop.copy(alpha = 0.28f)),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("nfs_reload_png_button")
                            ) {
                                Text(
                                    text = "Muat PNG",
                                    fontFamily = DisplaySans,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Skin 1..4 selector
                        Text("Skin Speedometer", fontSize = 11.5.sp, color = palette.textSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NfsSkinId.entries.forEach { skin ->
                                val active = g.skinId == skin
                                Surface(
                                    onClick = { viewModel.setNfsSkin(skin) },
                                    color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.75.dp, if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)),
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("nfs_skin_${skin.id}")
                                ) {
                                    Text(
                                        text = when (skin) {
                                            NfsSkinId.HP2 -> "HP2"
                                            NfsSkinId.NFS2015 -> "2015"
                                            NfsSkinId.MODERN -> "Modern"
                                            NfsSkinId.CUSTOM -> "Custom"
                                        },
                                        fontSize = 10.5.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (active) palette.textPrimary else palette.textMuted,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                    )
                                }
                            }
                        }

                        // Speed Unit (MPH / KM/H / M/S)
                        Text("Satuan Kecepatan", fontSize = 11.5.sp, color = palette.textSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NfsSpeedUnit.entries.forEach { unit ->
                                val active = g.speedUnit == unit
                                Surface(
                                    onClick = { viewModel.setNfsSpeedUnit(unit) },
                                    color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.75.dp, if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)),
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = unit.label,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (active) palette.textPrimary else palette.textMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        // Blinker state pills
                        Text("Lampu Sein (HP2 & 2015)", fontSize = 11.5.sp, color = palette.textSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                NfsBlinkerState.OFF to "Mati",
                                NfsBlinkerState.LEFT to "Kiri",
                                NfsBlinkerState.RIGHT to "Kanan",
                                NfsBlinkerState.HAZARD to "Hazard"
                            ).forEach { (st, lbl) ->
                                val active = g.blinkerState == st
                                Surface(
                                    onClick = { viewModel.setNfsBlinkerState(st) },
                                    color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.75.dp, if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)),
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = lbl,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (active) palette.textPrimary else palette.textMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        // Scale, Transparency, Engine Health sliders
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Skala Ukuran", fontSize = 11.5.sp, color = palette.textSecondary)
                                Text("${g.scalePercent}%", fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            }
                            LiquidGlassSlider(
                                value = g.scalePercent.toFloat(),
                                onValueChange = { viewModel.setNfsScale(it.toInt()) },
                                valueRange = 55f..145f
                            )
                        }
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Transparansi", fontSize = 11.5.sp, color = palette.textSecondary)
                                Text("${g.transparencyPercent}%", fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            }
                            LiquidGlassSlider(
                                value = g.transparencyPercent.toFloat(),
                                onValueChange = { viewModel.setNfsTransparency(it.toInt()) },
                                valueRange = 20f..100f
                            )
                        }
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Kesehatan Mesin (Preview)", fontSize = 11.5.sp, color = palette.textSecondary)
                                Text("${(g.engineHealth * 100).toInt()}%", fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            }
                            LiquidGlassSlider(
                                value = g.engineHealth,
                                onValueChange = { viewModel.setNfsEngineHealth(it) },
                                valueRange = 0f..1f
                            )
                        }

                        // Posisi Speedometer presets (free drag also active when unlocked)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Posisi Speedometer", fontSize = 11.5.sp, color = palette.textSecondary)
                            val rowTop = listOf(
                                Triple("Kiri Atas", 0.06f, 0.08f),
                                Triple("Tengah", 0.50f, 0.50f),
                                Triple("Kanan Atas", 0.94f, 0.08f)
                            )
                            val rowBottom = listOf(
                                Triple("Kiri Bawah", 0.06f, 0.92f),
                                Triple("Kanan Bawah", 0.90f, 0.86f)
                            )
                            listOf(rowTop, rowBottom).forEach { presets ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    presets.forEach { (label, px, py) ->
                                        val isNear = kotlin.math.abs(g.posX - px) < 0.08f && kotlin.math.abs(g.posY - py) < 0.08f
                                        Surface(
                                            onClick = { viewModel.setNfsPosition(px, py) },
                                            color = if (isNear) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(0.75.dp, if (isNear) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("nfs_pos_${label.lowercase().replace(' ', '_')}")
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                fontWeight = if (isNear) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (isNear) palette.textPrimary else palette.textMuted,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Tarik langsung speedometer di layar saat tidak dikunci untuk penempatan bebas.",
                                fontFamily = DisplaySans,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }

                        // PNG folder hint
                        val pathHint = state.nfsAssets?.baseDirPath ?: "Android/data/<pkg>/files/NFSgauge"
                        Text(
                            text = "Salin file NFSgauge_rc*.png ke:\n$pathHint\ndan custom_*.png ke subfolder custom_NFSgauge/",
                            fontFamily = TelemetryMono,
                            fontSize = 9.5.sp,
                            color = palette.textMuted,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
            item {
                HudToggleRow(
                    title = "Kunci Posisi Speedometer",
                    subtitle = "Nonaktifkan agar speedometer bisa diseret bebas ke mana saja",
                    checked = state.nfsGauge.lockPosition,
                    testTag = "nfs_toggle_lock_pos",
                    onCheckedChange = { viewModel.setNfsLockPosition(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Simulasi Test Drive",
                    subtitle = "Uji jarum RPM, gigi 1–6, top speed merah & shift indicator",
                    checked = state.nfsGauge.demoDriveActive,
                    testTag = "nfs_toggle_demo",
                    onCheckedChange = { viewModel.setNfsDemoDrive(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Lampu Malam (Night Light)",
                    subtitle = "Ganti background siang/malam (rc1 ↔ rc9 / custom night)",
                    checked = state.nfsGauge.nightLight,
                    testTag = "nfs_toggle_night",
                    onCheckedChange = { viewModel.setNfsNightLight(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Indikator Shift Up / Down",
                    subtitle = "Tampilkan panah ganti gigi (rc19 / rc20)",
                    checked = state.nfsGauge.shiftIndicators,
                    testTag = "nfs_toggle_shift",
                    onCheckedChange = { viewModel.setNfsShiftIndicators(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Sembunyikan di Luar Kendaraan",
                    subtitle = "Otomatis sembunyi saat karakter berjalan kaki",
                    checked = state.nfsGauge.hideOutsideVehicle,
                    testTag = "nfs_toggle_hide_on_foot",
                    onCheckedChange = { viewModel.setNfsHideOutsideVehicle(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Status di Dalam Kendaraan (Mock)",
                    subtitle = "Matikan untuk menguji fitur sembunyi otomatis",
                    checked = state.nfsGauge.inVehicle,
                    testTag = "nfs_toggle_in_vehicle",
                    onCheckedChange = { viewModel.setNfsInVehicle(it) }
                )
            }
            if (state.nfsGauge.skinId == NfsSkinId.CUSTOM) {
                item {
                    HudToggleRow(
                        title = "Background Hitam Custom Skin",
                        subtitle = "Aktifkan enable_custom_bg (kotak hitam belakang skin 4)",
                        checked = state.nfsGauge.enableCustomBg,
                        testTag = "nfs_toggle_custom_bg",
                        onCheckedChange = { viewModel.setNfsCustomBg(it) }
                    )
                }
            }

            // === NOS / Nitro (N2O) — Realistic Nitro HUD Section ===
            item {
                Spacer(Modifier.height(6.dp))
                HudToggleRow(
                    title = "NOS / Nitro (N2O)",
                    subtitle = "Ikon n2o_icon.png + bar tangki • Tahan Shift saat di kendaraan",
                    checked = state.nos.enabled,
                    testTag = "nos_toggle_master",
                    onCheckedChange = { viewModel.setNosEnabled(it) }
                )
            }
            item {
                val n = state.nos
                val statusLabel = when {
                    !n.enabled -> "Nonaktif"
                    !state.nfsGauge.inVehicle -> "Di luar kendaraan"
                    n.isCooldown -> "Cooldown ${(n.cooldownRemainingMs / 1000f).let { String.format("%.1fs", it) }}"
                    n.isBoosting -> "BOOST AKTIF • ${String.format("%.1fx", n.effectiveTorqueMultiplier)}"
                    else -> "Siap (${(n.tankLevel * 100).toInt()}%)"
                }
                val statusColor = when {
                    !n.enabled || !state.nfsGauge.inVehicle -> palette.textMuted
                    n.isCooldown -> palette.danger
                    n.isBoosting -> Color(0xFF00D4FF)
                    else -> palette.textSecondary
                }
                LiquidGlassPanel(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    opacityScale = 0.74f,
                    elevation = 0.dp,
                    borderWidth = 0.75.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_n2o_icon),
                                contentDescription = "N2O",
                                modifier = Modifier.size(30.dp).clip(CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SETELAN NOS (N2O)",
                                    fontFamily = TelemetryMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.titleSection,
                                    letterSpacing = 0.9.sp
                                )
                                Text(
                                    text = statusLabel,
                                    fontFamily = DisplaySans,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = statusColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = { viewModel.refillNosTank() },
                                color = palette.glassElevated.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.7.dp, palette.glassBorderTop.copy(alpha = 0.28f)),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("nos_refill_button")
                            ) {
                                Text(
                                    text = "Isi Ulang",
                                    fontFamily = DisplaySans,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // Tank preview bar + Hold-to-Test Boost button (simulates holding Shift key)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(palette.glassRail.copy(alpha = 0.55f))
                                .border(0.6.dp, palette.glassBorderTop.copy(alpha = 0.25f), RoundedCornerShape(50))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(
                                        if (n.isCooldown) (1f - n.cooldownRemainingMs / NosConfig.COOLDOWN_MS.toFloat()).coerceIn(0f, 1f)
                                        else n.tankLevel.coerceIn(0f, 1f)
                                    )
                                    .background(
                                        when {
                                            n.isCooldown -> Color(0xFFFF3B30)
                                            n.isBoosting -> Color(0xFF00D4FF)
                                            else -> Color(0xFF4CA8D6)
                                        }
                                    )
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (n.isBoosting) Color(0x4400C8FF) else palette.glassBase.copy(alpha = 0.42f)
                                )
                                .border(
                                    width = 0.9.dp,
                                    color = if (n.isBoosting) Color(0xFF00D4FF) else palette.glassBorderTop.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            viewModel.setNosBoostHeld(true)
                                            tryAwaitRelease()
                                            viewModel.setNosBoostHeld(false)
                                        }
                                    )
                                }
                                .testTag("nos_hold_boost_button")
                        ) {
                            Text(
                                text = if (n.isBoosting) {
                                    "BOOST AKTIF — Lepas untuk berhenti"
                                } else {
                                    "Tahan Uji Boost (Shift / ${n.gamepadComboLabel})"
                                },
                                fontFamily = DisplaySans,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (n.isBoosting) Color(0xFF00B4FF) else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Boost Force, Tank Size, Icon Scale, Transparency sliders
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Kekuatan Boost (Torque)", fontSize = 11.5.sp, color = palette.textSecondary)
                                Text(
                                    "${n.boostForcePercent}% (${String.format("%.1fx", n.effectiveTorqueMultiplier)})",
                                    fontFamily = TelemetryMono,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent
                                )
                            }
                            LiquidGlassSlider(
                                value = n.boostForcePercent.toFloat(),
                                onValueChange = { viewModel.setNosBoostForce(it.toInt()) },
                                valueRange = 50f..250f
                            )
                        }
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ukuran Tangki", fontSize = 11.5.sp, color = palette.textSecondary)
                                Text("${n.tankSize} L", fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            }
                            LiquidGlassSlider(
                                value = n.tankSize.toFloat(),
                                onValueChange = { viewModel.setNosTankSize(it.toInt()) },
                                valueRange = 1f..10f
                            )
                        }
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Skala Ikon N2O", fontSize = 11.5.sp, color = palette.textSecondary)
                                Text("${n.scalePercent}%", fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            }
                            LiquidGlassSlider(
                                value = n.scalePercent.toFloat(),
                                onValueChange = { viewModel.setNosScale(it.toInt()) },
                                valueRange = 55f..145f
                            )
                        }
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Transparansi Ikon", fontSize = 11.5.sp, color = palette.textSecondary)
                                Text("${n.transparencyPercent}%", fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            }
                            LiquidGlassSlider(
                                value = n.transparencyPercent.toFloat(),
                                onValueChange = { viewModel.setNosTransparency(it.toInt()) },
                                valueRange = 25f..100f
                            )
                        }

                        // Posisi Ikon N2O presets (identical structure to Speedometer!)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Posisi Ikon N2O", fontSize = 11.5.sp, color = palette.textSecondary)
                            val rowTop = listOf(
                                Triple("Kiri Atas", 0.06f, 0.08f),
                                Triple("Tengah", 0.50f, 0.50f),
                                Triple("Kanan Atas", 0.94f, 0.08f)
                            )
                            val rowBottom = listOf(
                                Triple("Kiri Bawah", 0.06f, 0.92f),
                                Triple("Dekat Speedo", 0.72f, 0.84f),
                                Triple("Kanan Bawah", 0.94f, 0.92f)
                            )
                            listOf(rowTop, rowBottom).forEach { presets ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    presets.forEach { (label, px, py) ->
                                        val isNear = kotlin.math.abs(n.posX - px) < 0.08f && kotlin.math.abs(n.posY - py) < 0.08f
                                        Surface(
                                            onClick = { viewModel.setNosPosition(px, py) },
                                            color = if (isNear) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.35f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(0.75.dp, if (isNear) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .testTag("nos_pos_${label.lowercase().replace(' ', '_')}")
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                fontWeight = if (isNear) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (isNear) palette.textPrimary else palette.textMuted,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Tarik langsung ikon N2O di layar saat tidak dikunci untuk penempatan bebas.",
                                fontFamily = DisplaySans,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }

                        Text(
                            text = "Native: ${NosConfig.NATIVE_TORQUE_HASH} • ${NosConfig.NATIVE_BOOST_ACTIVE_HASH} • ${NosConfig.SCREEN_EFFECT_NAME} • ${NosConfig.PARTICLE_ASSET}/${NosConfig.PARTICLE_NAME}",
                            fontFamily = TelemetryMono,
                            fontSize = 9.sp,
                            color = palette.textMuted,
                            lineHeight = 13.sp
                        )
                    }
                }
            }
            item {
                HudToggleRow(
                    title = "Pemicu NOS Gamepad (GTA V)",
                    subtitle = if (state.nos.gamepadEnabled) {
                        "Aktif: ${state.nos.gamepadComboLabel} • ${state.nos.nativeControlCheck}"
                    } else {
                        "Nonaktif • Hanya pakai tombol Shift"
                    },
                    checked = state.nos.gamepadEnabled,
                    testTag = "nos_toggle_gamepad",
                    onCheckedChange = { viewModel.setNosGamepadEnabled(it) }
                )
            }
            if (state.nos.gamepadEnabled) {
                item {
                    NosGamepadConfigCard(state = state, viewModel = viewModel)
                }
            }
            item {
                HudToggleRow(
                    title = "Kunci Posisi Ikon N2O",
                    subtitle = "Nonaktifkan agar ikon N2O bisa diseret bebas ke mana saja",
                    checked = state.nos.lockPosition,
                    testTag = "nos_toggle_lock_pos",
                    onCheckedChange = { viewModel.setNosLockPosition(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Isi Ulang Otomatis",
                    subtitle = "Tangki terisi otomatis 0.015/tank tiap 40ms saat tidak boost",
                    checked = state.nos.autoRecharge,
                    testTag = "nos_toggle_auto_recharge",
                    onCheckedChange = { viewModel.setNosAutoRecharge(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Efek Layar (RaceTurbo)",
                    subtitle = "Kilau tepi layar saat boost aktif, berhenti saat dilepas",
                    checked = state.nos.screenEffect,
                    testTag = "nos_toggle_screen_fx",
                    onCheckedChange = { viewModel.setNosScreenEffect(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Efek Knalpot (veh_backfire)",
                    subtitle = "Api core/veh_backfire pada bone exhaust..exhaust_7",
                    checked = state.nos.exhaustEffect,
                    testTag = "nos_toggle_exhaust_fx",
                    onCheckedChange = { viewModel.setNosExhaustEffect(it) }
                )
            }
            item {
                HudToggleRow(
                    title = "Kerusakan Mesin Saat Boost",
                    subtitle = "Kurangi engine health sedikit jika upgrade mesin rendah",
                    checked = state.nos.engineDamage,
                    testTag = "nos_toggle_engine_dmg",
                    onCheckedChange = { viewModel.setNosEngineDamage(it) }
                )
            }
        }
    }
}

@Composable
private fun HudToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(16.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.74f,
        elevation = 0.dp,
        borderWidth = 0.75.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = DisplaySans,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.textPrimary
                )
                Text(
                    text = subtitle,
                    fontFamily = DisplaySans,
                    fontSize = 10.5.sp,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            LiquidGlassToggle(
                checked = checked,
                onCheckedChange = onCheckedChange,
                testTag = testTag
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NosGamepadConfigCard(
    state: SimpleUiState,
    viewModel: SimpleViewModel
) {
    val palette = LocalTrainerPalette.current
    val n = state.nos
    LiquidGlassPanel(
        shape = RoundedCornerShape(16.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.74f,
        elevation = 0.dp,
        borderWidth = 0.75.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "COMBO GAMEPAD NOS",
                    fontFamily = TelemetryMono,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleSection,
                    letterSpacing = 0.9.sp
                )
                Surface(
                    color = if (n.gamepadHeldNow) Color(0x3300D4FF) else palette.glassBase.copy(alpha = 0.40f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        0.7.dp,
                        if (n.gamepadHeldNow) Color(0xFF00D4FF) else palette.glassBorderTop.copy(alpha = 0.25f)
                    )
                ) {
                    Text(
                        text = if (n.gamepadHeldNow) "TERTEKAN" else n.gamepadComboLabel,
                        fontFamily = TelemetryMono,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (n.gamepadHeldNow) Color(0xFF00A8E8) else palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Verified RealisticNitro & popular GTA V presets
            val row1 = listOf(
                Triple("D-Pad → + A", NosGamepadButton.DPAD_RIGHT, NosGamepadButton.A),
                Triple("LB + RB", NosGamepadButton.LB, NosGamepadButton.RB)
            )
            val row2 = listOf(
                Triple("L3 / LS", NosGamepadButton.LS, NosGamepadButton.LS),
                Triple("R3 / RS", NosGamepadButton.RS, NosGamepadButton.RS),
                Triple("X / □", NosGamepadButton.X, NosGamepadButton.X)
            )
            listOf(row1, row2).forEach { presets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { (label, k1, k2) ->
                        val active = n.padKey1 == k1 && n.padKey2 == k2
                        Surface(
                            onClick = { viewModel.setNosGamepadPreset(k1, k2) },
                            color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                0.75.dp,
                                if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("nos_pad_preset_${k1.controlId}_${k2.controlId}")
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (active) palette.textPrimary else palette.textMuted,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }

            // Custom Tombol 1 (PadNitroKey)
            Text("Tombol 1 (PadNitroKey)", fontSize = 11.sp, color = palette.textSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NosGamepadButton.entries.forEach { btn ->
                    val active = n.padKey1 == btn
                    Surface(
                        onClick = { viewModel.setNosPadKey1(btn) },
                        color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            0.7.dp,
                            if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = btn.label,
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) palette.textPrimary else palette.textMuted,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Custom Tombol 2 (SecondPadNitroKey) — same button = single-button mode!
            Text(
                text = "Tombol 2 (sama dengan Tombol 1 = 1 tombol saja)",
                fontSize = 11.sp,
                color = palette.textSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NosGamepadButton.entries.forEach { btn ->
                    val active = n.padKey2 == btn
                    Surface(
                        onClick = { viewModel.setNosPadKey2(btn) },
                        color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            0.7.dp,
                            if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            text = btn.label,
                            fontSize = 10.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) palette.textPrimary else palette.textMuted,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Text(
                text = "${n.nativeControlCheck} • Hindari bentrok combo buka Trainer (${state.gamepadConfig.openCombo}).",
                fontFamily = TelemetryMono,
                fontSize = 9.sp,
                color = palette.textMuted,
                lineHeight = 13.sp
            )
        }
    }
}

