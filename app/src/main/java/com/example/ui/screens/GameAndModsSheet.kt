package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuxiliaryData
import com.example.data.MenuCatalog
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassSlider
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono

/**
 * Game Graphics CLI Builder + 14 Touch Button Themes (matching Screenshots 2 & 4).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameGraphicsSheet(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    onClose: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val cli = state.cliSettings
    val activeTouchTheme = AuxiliaryData.touchThemes.firstOrNull { it.id == state.touchThemeId } ?: AuxiliaryData.touchThemes[2]

    ModalShell("GRAFIS & KONTROL SENTUH", "CLI Args + 14 Tema Tombol SIMP", onClose, "graphics_close_button") {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LiquidGlassPanel(shape = RoundedCornerShape(22.dp), containerColor = palette.glassElevated, opacityScale = 0.86f, elevation = 4.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("PRESET GRAFIS — ${cli.presetName}", fontFamily = TelemetryMono, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AuxiliaryData.graphicsPresets.forEach { preset ->
                                val selected = cli.presetName == preset
                                Surface(
                                    onClick = { viewModel.updateCliSettings { it.copy(presetName = preset) } },
                                    color = if (selected) palette.accent.copy(alpha = 0.25f) else palette.glassBase.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.8.dp, if (selected) palette.accent else palette.glassBorderTop.copy(alpha = 0.2f))
                                ) {
                                    Text(preset, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                        Text("FPS Target: ${cli.fpsTarget} FPS", fontSize = 12.sp, color = palette.textPrimary)
                        LiquidGlassSlider(
                            value = cli.fpsTarget.toFloat(),
                            onValueChange = { f -> viewModel.updateCliSettings { it.copy(fpsTarget = f.toInt()) } },
                            valueRange = 30f..120f
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Matikan V-Sync (-androidNoVSync)", fontSize = 12.sp, color = palette.textPrimary)
                            LiquidGlassToggle(checked = cli.noVsync, onCheckedChange = { v -> viewModel.updateCliSettings { it.copy(noVsync = v) } })
                        }
                        Text("Driver Vulkan", fontSize = 11.5.sp, color = palette.textMuted)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AuxiliaryData.vulkanDrivers.forEach { drv ->
                                val sel = cli.vulkanDriver == drv
                                Surface(
                                    onClick = { viewModel.updateCliSettings { it.copy(vulkanDriver = drv) } },
                                    color = if (sel) palette.accent.copy(alpha = 0.25f) else palette.glassBase.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.8.dp, if (sel) palette.accent else palette.glassBorderTop.copy(alpha = 0.2f))
                                ) {
                                    Text(drv, fontSize = 10.5.sp, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                                }
                            }
                        }
                        OutlinedTextField(
                            value = cli.extraCommandLine,
                            onValueChange = { s -> viewModel.updateCliSettings { it.copy(extraCommandLine = s) } },
                            label = { Text("commandline.txt", fontSize = 11.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(color = palette.glassRail.copy(alpha = 0.8f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(cli.buildArgsPreview(), fontFamily = TelemetryMono, fontSize = 10.sp, color = palette.success, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
            }

            // 14 Touch Button Themes matching Screenshot 4
            item {
                LiquidGlassPanel(shape = RoundedCornerShape(22.dp), containerColor = palette.glassElevated, opacityScale = 0.86f, elevation = 4.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("TEMA TOMBOL KONTROL SENTUH (14)", fontFamily = TelemetryMono, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                        // Preview bar matching Tembak / Jeda / Lari
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(palette.glassRail, activeTouchTheme.ringColor.copy(alpha = 0.28f), palette.glassRail))),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                                TouchPreviewIcon("Tembak", activeTouchTheme.ringColor, activeTouchTheme.fillColor)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.Pause, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    Text("Jeda", fontSize = 10.sp, color = Color.White)
                                }
                                TouchPreviewIcon("Lari", activeTouchTheme.ringColor, activeTouchTheme.fillColor, isRun = true)
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AuxiliaryData.touchThemes.forEach { t ->
                                val active = t.id == state.touchThemeId
                                Surface(
                                    onClick = { viewModel.setTouchTheme(t.id) },
                                    color = if (active) palette.accent.copy(alpha = 0.25f) else palette.glassBase.copy(alpha = 0.52f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(if (active) 1.4.dp else 0.8.dp, if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.2f))
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(t.fillColor)
                                                .border(1.6.dp, t.ringColor, CircleShape)
                                        )
                                        Spacer(Modifier.width(7.dp))
                                        Text(t.label, fontSize = 11.5.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TouchPreviewIcon(label: String, ring: Color, fill: Color, isRun: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(fill)
                .border(1.5.dp, ring, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isRun) Icons.Rounded.DirectionsRun else Icons.Rounded.Security,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(label, fontSize = 10.sp, color = Color.White)
    }
}

/**
 * Mods Manager & SHV ARM64 Plugins (matching Screenshot 3 + 5 whitelist SHA-256).
 */
@Composable
fun ModsPluginsSheet(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    onClose: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val installed = state.plugins.count { it.installed }
    val active = state.plugins.count { it.active }

    ModalShell("MODS & PLUGINS (Simple SHV v1)", "Terpasang $installed/16 • Aktif $active/4 • ARM64 ELF64", onClose, "mods_close_button") {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                LiquidGlassPanel(shape = RoundedCornerShape(18.dp), containerColor = palette.glassElevated, opacityScale = 0.84f, elevation = 2.dp) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Simple Project • Whitelist SHV Plugin Validator", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = palette.titleSection)
                        Text("Batas aman audit: ZIP ≤ 16 MiB • Ekspansi ≤ 32 MiB • ≤ 64 entri • .so ≤ 8 MiB • Tidak ada file .so asli dibundel.", fontSize = 11.sp, color = palette.textMuted)
                    }
                }
            }
            items(state.plugins, key = { it.fileName }) { plugin ->
                LiquidGlassPanel(shape = RoundedCornerShape(20.dp), containerColor = palette.glassElevated, opacityScale = 0.84f, elevation = 3.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Extension, null, tint = if (plugin.active) palette.success else palette.accent, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plugin.title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text("${plugin.fileName} • kind ${plugin.kind}", fontFamily = TelemetryMono, fontSize = 10.sp, color = palette.textSecondary)
                            }
                            if (plugin.installed) {
                                LiquidGlassToggle(checked = plugin.active, onCheckedChange = { viewModel.togglePluginActive(plugin.fileName) })
                            } else {
                                Button(
                                    onClick = { viewModel.simulateInstallPlugin(plugin.fileName) },
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Belum tersedia", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(plugin.note, fontSize = 11.sp, color = palette.textMuted)
                        Text("SHA-256: ${plugin.sha256.take(24)}…${plugin.sha256.takeLast(8)}", fontFamily = TelemetryMono, fontSize = 9.5.sp, color = palette.textMuted)
                    }
                }
            }
        }
    }
}

/**
 * Updates Sheet with editable release.json schema 1 and SHA-256 mock check.
 */
@Composable
fun UpdatesSheet(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    onClose: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    ModalShell("PEMBARUAN (RELEASE SCHEMA 1)", "Origin HTTPS contoh — tanpa URL produksi", onClose, "updates_close_button") {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = state.releaseJsonText,
                    onValueChange = { viewModel.updateReleaseJson(it) },
                    label = { Text("release.json (editable)", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().height(190.dp),
                    shape = RoundedCornerShape(16.dp)
                )
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { viewModel.checkUpdatesMock() },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cek Update (Mock)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    state.updateCheckResult?.let {
                        Text(it, fontFamily = TelemetryMono, fontSize = 10.5.sp, color = palette.accent, modifier = Modifier.weight(1f))
                    }
                }
            }
            items(state.updateFiles, key = { it.path }) { f ->
                LiquidGlassPanel(shape = RoundedCornerShape(16.dp), containerColor = palette.glassElevated, opacityScale = 0.82f, elevation = 2.dp) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = palette.success, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(f.path, fontFamily = TelemetryMono, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text("${f.bytes} B • sha256: ${f.sha256Short}", fontFamily = TelemetryMono, fontSize = 9.5.sp, color = palette.textMuted)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Quick Access Editor sheet (`Atur` button next to `Akses cepat`).
 */
@Composable
fun QuickAccessEditSheet(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    onClose: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val candidates = listOf("pl_god", "ext_veh_fix_all", "tp_waypoint", "ext_pl_armor", "pl_never_wanted", "ext_freecam_t", "ext_wp_give", "ext_wth_snow")
    ModalShell("ATUR AKSES CEPAT", "Pilih 1–4 pintasan di Beranda", onClose, "quick_edit_close") {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(candidates, key = { it }) { key ->
                val item = MenuCatalog.findByKey(key) ?: return@items
                val checked = state.quickActionKeys.contains(key)
                LiquidGlassPanel(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    opacityScale = 0.84f,
                    elevation = 2.dp,
                    modifier = Modifier.clickable { viewModel.toggleQuickAction(key) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(item.labelId, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text("${item.key} → ${item.command ?: item.target}", fontFamily = TelemetryMono, fontSize = 10.sp, color = palette.textMuted)
                        }
                        LiquidGlassToggle(checked = checked, onCheckedChange = { viewModel.toggleQuickAction(key) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ModalShell(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    closeTag: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val palette = LocalTrainerPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassPanel(
            shape = RoundedCornerShape(30.dp),
            opacityScale = 0.96f,
            highlighted = true,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontFamily = TelemetryMono, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay, letterSpacing = 1.sp)
                        Text(subtitle, fontFamily = DisplaySans, fontSize = 12.sp, color = palette.titleSection)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag(closeTag)) {
                        Icon(Icons.Rounded.Close, "Close", tint = palette.textPrimary)
                    }
                }
                content()
            }
        }
    }
}
