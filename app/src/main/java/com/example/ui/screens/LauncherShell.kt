package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bridge.CommandResult
import com.example.bridge.GameDataVersion
import com.example.bridge.SessionMode
import com.example.data.LocalizedStrings
import com.example.ui.state.LauncherSettingsSection
import com.example.ui.state.LauncherTab
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassTile
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import com.example.ui.theme.UiDesignStyle

/**
 * Primary entry screen for Simple Project — a full-screen LANDSCAPE GTA V Launcher styled in heavy
 * PLAY opens the installed game if no integrated adapter is registered.
 * External handoff does not start a SIMP trainer session.
 */
@Composable
fun LauncherShell(
    state: SimpleUiState,
    strings: LocalizedStrings,
    viewModel: SimpleViewModel,
    onPickBackgroundPhoto: () -> Unit,
    onPickTrainerWallpaper: () -> Unit,
    onPickKnvjFile: (com.example.data.knvj.KnvjPickPurpose) -> Unit = {},
    onPickKnvjGameFolder: () -> Unit = {},
    onRequestKnvjStorage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    val isPixel = glass.isPixel

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("launcher_shell")
    ) {
        // Top Translucent iOS 27 Glass / Solid Google Pixel M3 Landscape Launcher Header Bar
        LiquidGlassPanel(
            shape = RoundedCornerShape(if (isPixel) 28.dp else 20.dp),
            opacityScale = 0.94f,
            elevation = if (isPixel) 4.dp else 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = if (isPixel) 6.dp else 4.dp, bottom = if (isPixel) 6.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand logo: SIMP + subtle Powered by Draccotech caption
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { viewModel.setLauncherTab(LauncherTab.HOME) }
                        .padding(end = 14.dp, top = 4.dp, bottom = 6.dp)
                ) {
                    Text(
                        text = "Simple",
                        fontFamily = DisplaySans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = palette.titleDisplay,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Powered by Draccotech",
                        fontFamily = DisplaySans,
                        fontSize = 8.5.sp,
                        color = palette.titleSection.copy(alpha = 0.90f)
                    )
                }

                // Main Landscape Launcher Tabs with bottom cyan underline matching sample screenshot
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    LauncherTopTab(Icons.Rounded.Home, "Beranda", state.launcherTab == LauncherTab.HOME, "ltab_home") {
                        viewModel.setLauncherTab(LauncherTab.HOME)
                    }
                    LauncherTopTab(Icons.Rounded.Save, "Save Manager", state.launcherTab == LauncherTab.SAVES, "ltab_saves") {
                        viewModel.setLauncherTab(LauncherTab.SAVES)
                    }
                    LauncherTopTab(Icons.Rounded.Extension, "KNVJ Mod", state.launcherTab == LauncherTab.MODS, "ltab_mods") {
                        viewModel.setLauncherTab(LauncherTab.MODS)
                    }
                    LauncherTopTab(Icons.Rounded.Tune, "Pengaturan", state.launcherTab == LauncherTab.SETTINGS, "ltab_settings") {
                        viewModel.setLauncherTab(LauncherTab.SETTINGS)
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Quick 1-tap iOS Glass <-> Pixel Android style toggle + version indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = if (isPixel) 0.dp else 4.dp)
                ) {
                    Surface(
                        onClick = {
                            val nextStyle = if (isPixel) UiDesignStyle.IOS_GLASS else UiDesignStyle.PIXEL_ANDROID
                            viewModel.setUiDesignStyle(nextStyle)
                        },
                        color = if (isPixel) palette.accent.copy(alpha = 0.20f) else palette.glassElevated.copy(alpha = 0.55f),
                        shape = CircleShape,
                        border = BorderStroke(
                            width = 0.9.dp,
                            color = if (isPixel) palette.accent.copy(alpha = 0.65f) else palette.glassBorderTop.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("launcher_style_toggle_pill")
                    ) {
                        Text(
                            text = if (isPixel) "Pixel M3" else "iOS 27",
                            fontFamily = TelemetryMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.titleDisplay,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Surface(
                        onClick = {
                            val next = if (state.gameVersion == GameDataVersion.V1_61_1) GameDataVersion.V1_73_0 else GameDataVersion.V1_61_1
                            viewModel.setGameVersion(next)
                        },
                        color = Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("version_toggle_pill")
                    ) {
                        Text(
                            text = "Simple 1.0 • ${state.gameVersion.label}",
                            fontFamily = DisplaySans,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }

                    // Rounded X button matching sample screenshot top-right corner
                    Surface(
                        onClick = {
                            if (state.launcherTab != LauncherTab.HOME) {
                                viewModel.setLauncherTab(LauncherTab.HOME)
                            } else {
                                viewModel.showToast("Simple Project siap — tekan PLAY / LAUNCH")
                            }
                        },
                        color = palette.glassElevated.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.9.dp, palette.glassBorderTop.copy(alpha = 0.32f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(38.dp)
                            .testTag("launcher_close_x")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Kembali",
                                tint = palette.textPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Main Launcher Content Area
        AnimatedContent(
            targetState = state.launcherTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "launcherTabContent",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                LauncherTab.HOME -> LauncherHomeTab(state, strings, viewModel)
                LauncherTab.SAVES -> SaveManagerTab(state, viewModel)
                LauncherTab.MODS -> ModsManagerTab(
                    state = state,
                    viewModel = viewModel,
                    onPickKnvjFile = onPickKnvjFile,
                    onPickGameFolder = onPickKnvjGameFolder,
                    onRequestStoragePermission = onRequestKnvjStorage
                )
                LauncherTab.SETTINGS -> LauncherSettingsTab(
                    state = state,
                    strings = strings,
                    viewModel = viewModel,
                    onPickBackgroundPhoto = onPickBackgroundPhoto,
                    onPickTrainerWallpaper = onPickTrainerWallpaper
                )
            }
        }
    }
}

@Composable
private fun LauncherTopTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val glass = LocalGlassConfig.current
    if (glass.isPixel) {
        // Pure Google Pixel Material 3 Expressive pill tab indicator
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (selected) palette.accent else Color.Transparent,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) palette.onAccent else palette.textSecondary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = label,
                    fontFamily = DisplaySans,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) palette.onAccent else palette.textSecondary,
                    maxLines = 1
                )
            }
        }
        return
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp, bottom = 9.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) palette.accent else palette.textSecondary,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                fontFamily = DisplaySans,
                fontSize = 13.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) palette.titleDisplay else palette.textSecondary,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .width(if (selected) 88.dp else 0.dp)
                .height(2.8.dp)
                .clip(CircleShape)
                .background(palette.accent)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LauncherHomeTab(
    state: SimpleUiState,
    strings: LocalizedStrings,
    viewModel: SimpleViewModel
) {
    val palette = LocalTrainerPalette.current
    val cli = state.cliSettings
    val activePlugins = state.plugins.count { it.active }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 560.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LauncherHeroCard(state, viewModel, Modifier.weight(1.38f))
                        LauncherControlCard(state, strings, viewModel, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LauncherHeroCard(state, viewModel, Modifier.fillMaxWidth())
                        LauncherControlCard(state, strings, viewModel, Modifier.fillMaxWidth())
                    }
                }
            }

            // Online SP-only warning banner when Online mode is selected
            if (state.sessionMode == SessionMode.ONLINE) {
                item {
                    Surface(
                        color = palette.danger.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Warning, null, tint = palette.danger, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Mode Online aktif • Trainer otomatis diblokir: ${CommandResult.ONLINE_BLOCKED_RAW}",
                                fontFamily = TelemetryMono,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.danger
                            )
                        }
                    }
                }
            }

            // Launch sequence terminal output
            if (state.launchLogs.isNotEmpty()) {
                item {
                    LiquidGlassPanel(
                        shape = RoundedCornerShape(22.dp),
                        containerColor = palette.glassRail,
                        opacityScale = 0.92f,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "URUTAN PELUNCURAN (ALUR SISTEM)",
                                fontFamily = TelemetryMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleSection
                            )
                            state.launchLogs.forEach { log ->
                                Text(log, fontFamily = TelemetryMono, fontSize = 10.5.sp, color = palette.success)
                            }
                        }
                    }
                }
            }

            // Quick Launcher Tiles row (Graphics, Saves, Mods)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryGlassTile(
                        label = "Grafis Aktif",
                        value = "${cli.presetName} • ${cli.fpsTarget} FPS",
                        sub = "${cli.width}×${cli.height} • ${cli.vulkanDriver}",
                        modifier = Modifier.weight(1f)
                    ) {
                        viewModel.setLauncherSettingsSection(LauncherSettingsSection.GRAFIS)
                        viewModel.setLauncherTab(LauncherTab.SETTINGS)
                    }
                    SummaryGlassTile(
                        label = "Save Manager",
                        value = "${state.saves.count { !it.isBackup }} Simpanan",
                        sub = if (state.sessionMode == SessionMode.SANDBOX) "sandbox_userdata" else "userdata (Story)",
                        modifier = Modifier.weight(1f)
                    ) {
                        viewModel.setLauncherTab(LauncherTab.SAVES)
                    }
                    SummaryGlassTile(
                        label = "KNVJ Mod",
                        value = "${state.knvj.installedMods.size} Terpasang • ${state.knvj.backups.size} Cadangan",
                        sub = if (state.knvj.targetReport.detected) "Target: ${state.knvj.targetReport.layout.label}" else "Staging: ${state.knvj.stagedPackages.size} • Tahap 1–6",
                        modifier = Modifier.weight(1f)
                    ) {
                        viewModel.setLauncherTab(LauncherTab.MODS)
                    }
                }
            }
        }
    }
}

@Composable
private fun LauncherHeroCard(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(28.dp),
        opacityScale = 0.98f,
        highlighted = true,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.glassHighlight.copy(alpha = 0.06f),
                            Color.Transparent,
                            Color.Black.copy(alpha = if (palette.isDark) 0.14f else 0.03f)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = palette.glassElevated.copy(alpha = 0.50f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.8.dp, palette.glassBorderTop.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "SIMPLE PROJECT",
                        fontFamily = TelemetryMono,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.titleSection,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (state.bridgeConnected) "Runtime terhubung • ${state.gameVersion.label}" else "Runtime belum terhubung • ${state.gameVersion.label}",
                    fontFamily = TelemetryMono,
                    fontSize = 10.sp,
                    color = palette.textSecondary
                )
            }

            Column {
                Text(
                    text = "Grand Theft Auto V",
                    fontFamily = DisplaySans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = palette.titleDisplay,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = if (viewModel.hasIntegratedLaunch)
                        "Koneksi runtime harus terverifikasi sebelum fitur game dapat digunakan."
                    else "Membuka aplikasi game 1.61.1 yang terinstal. Mode permainan dipilih di game; trainer SIMP belum terhubung.",
                    fontFamily = DisplaySans,
                    fontSize = 11.5.sp,
                    color = palette.textSecondary,
                    lineHeight = 16.sp
                )
            }

            val isPixel = LocalGlassConfig.current.isPixel
            // Integrated mode is not sent to the external application.
            if (viewModel.hasIntegratedLaunch) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SessionMode.entries.forEach { mode ->
                    val active = state.sessionMode == mode
                    val tint = if (mode == SessionMode.ONLINE) palette.danger else palette.accent
                    Surface(
                        onClick = { viewModel.setSessionMode(mode) },
                        color = when {
                            isPixel && active -> tint.copy(alpha = 0.90f)
                            isPixel -> palette.glassElevated.copy(alpha = 0.72f)
                            active -> tint.copy(alpha = 0.26f)
                            else -> palette.glassElevated.copy(alpha = 0.45f)
                        },
                        shape = if (isPixel) CircleShape else RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (active) 1.3.dp else 0.8.dp,
                            if (active) tint else if (isPixel) palette.textMuted.copy(alpha = 0.22f) else palette.glassBorderTop.copy(alpha = 0.24f)
                        ),
                        modifier = Modifier.testTag("mode_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.labelId,
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (isPixel && active) palette.onAccent else if (active) palette.textPrimary else palette.textSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Primary PLAY / LAUNCH button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { viewModel.requestPlayFromHome() },
                    enabled = !state.isLaunching && !state.bridgeConnected,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    ),
                    shape = if (isPixel) CircleShape else RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("launcher_play_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            state.isLaunching -> "MELUNCURKAN..."
                            viewModel.hasIntegratedLaunch -> "PLAY / LAUNCH"
                            else -> "PLAY GAME"
                        },
                        fontFamily = DisplaySans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.6.sp
                    )
                }
                OutlinedButton(
                    onClick = { viewModel.runBenchmarkMock() },
                    shape = if (isPixel) CircleShape else RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (isPixel) palette.textMuted.copy(alpha = 0.35f) else palette.glassBorderTop.copy(alpha = 0.4f)),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(Icons.Rounded.Speed, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Uji FPS", color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun LauncherControlCard(
    state: SimpleUiState,
    strings: LocalizedStrings,
    viewModel: SimpleViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(28.dp),
        opacityScale = 0.95f,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "KONFIGURASI PELUNCURAN",
                fontFamily = TelemetryMono,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleSection,
                letterSpacing = 1.sp
            )

            // The external app is not controlled by SIMP. No effective trainer toggle in this mode.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.trainerToggle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = if (!viewModel.hasIntegratedLaunch) "Tidak tersedia pada peluncuran eksternal"
                        else if (state.trainerEnabled) "Trainer diminta; overlay belum terintegrasi" else "Nonaktif",
                        fontSize = 11.sp,
                        color = palette.textMuted
                    )
                }
                if (viewModel.hasIntegratedLaunch) LiquidGlassToggle(
                    checked = state.trainerEnabled,
                    onCheckedChange = { viewModel.setTrainerEnabled(it) },
                    testTag = "launcher_trainer_toggle"
                )
            }

            // Engine version mapping readout
            Surface(
                color = palette.glassRail.copy(alpha = 0.65f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(0.8.dp, palette.glassBorderTop.copy(alpha = 0.16f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "PEMETAAN VERSI DATA (${state.gameVersion.label})",
                        fontFamily = TelemetryMono,
                        fontSize = 9.5.sp,
                        color = palette.titleSection,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (state.bridgeConnected) "Sesi runtime terverifikasi"
                        else if (viewModel.hasIntegratedLaunch) "Backend runtime belum terverifikasi"
                        else "Peluncuran eksternal • tanpa koneksi trainer",
                        fontFamily = TelemetryMono,
                        fontSize = 11.sp,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "SIMP IPC • baseline 1.61.1",
                        fontFamily = TelemetryMono,
                        fontSize = 10.sp,
                        color = palette.textMuted
                    )
                }
            }

            // Benchmark summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hasil Benchmark Terakhir", fontSize = 11.5.sp, color = palette.textMuted)
                    Text(
                        text = state.benchmarkSummary ?: "—",
                        fontFamily = TelemetryMono,
                        fontSize = 10.5.sp,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (state.overlayPermGranted) palette.success else palette.warning)
                )
            }
        }
    }
}

@Composable
private fun SummaryGlassTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassTile(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.height(70.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, fontFamily = TelemetryMono, fontSize = 9.5.sp, color = palette.titleSection, fontWeight = FontWeight.Bold)
            Text(value, fontFamily = DisplaySans, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, fontSize = 10.5.sp, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

