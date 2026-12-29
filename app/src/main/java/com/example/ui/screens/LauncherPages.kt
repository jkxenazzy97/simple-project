package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.data.knvj.KnvjPackageKind
import com.example.data.knvj.KnvjPickPurpose
import com.example.ui.screens.knvj.KnvjEngineSoundSection
import com.example.ui.screens.knvj.KnvjExtraSection
import com.example.ui.screens.knvj.KnvjMaintenanceSection
import com.example.ui.screens.knvj.KnvjPackageInspectorDialog
import com.example.ui.screens.knvj.KnvjRadioSection
import com.example.ui.screens.knvj.KnvjRecoverySection
import com.example.ui.screens.knvj.KnvjStageHistorySection
import com.example.ui.screens.knvj.KnvjStageSettingsSection
import com.example.ui.screens.knvj.KnvjStageStatusBanner
import com.example.ui.screens.knvj.KnvjStagedPackageCard
import com.example.ui.screens.knvj.KnvjStoragePermissionStrip
import com.example.ui.screens.knvj.KnvjVehiclesSection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AuxiliaryData
import com.example.data.LocalizedStrings
import com.example.ui.components.CreatorSocialLinks
import com.example.ui.components.CreatorSocialSection
import com.example.ui.state.LauncherSettingsSection
import com.example.ui.state.ModsSection
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassDialog
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassSlider
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen Save Manager matching Screenshot 1, upgraded to thick iOS 27 Liquid Glass.
 */
@Composable
fun SaveManagerTab(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    var showBackup by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    val saves = state.saves.filter { it.isBackup == showBackup }
    val selected = saves.firstOrNull { it.id == state.selectedSaveId }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 640.dp

        val previewPane: @Composable (Modifier) -> Unit = { mod ->
            LiquidGlassPanel(
                shape = RoundedCornerShape(26.dp),
                opacityScale = 0.94f,
                modifier = mod
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                    if (selected == null) {
                        Text(
                            text = "Impor simpanan atau pilih folder.",
                            fontFamily = DisplaySans,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Save, null, tint = palette.accent, modifier = Modifier.size(42.dp))
                            Text(selected.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay, textAlign = TextAlign.Center)
                            Text("${selected.fileName} • ${selected.folder}", fontFamily = TelemetryMono, fontSize = 11.sp, color = palette.titleSection)
                            Text("Progress ${selected.progressPct}% • ${selected.updatedAt}", fontSize = 12.sp, color = palette.textMuted)
                        }
                    }
                }
            }
        }

        val listPane: @Composable (Modifier) -> Unit = { mod ->
            Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Header row: Simpanan N | Cadangan N | Impor
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        SaveSubTab("Simpanan  ${state.saves.count { !it.isBackup }}", !showBackup) { showBackup = false }
                        SaveSubTab("Cadangan  ${state.saves.count { it.isBackup }}", showBackup) { showBackup = true }
                    }
                    Surface(
                        onClick = { viewModel.showToast("Pilih file save SGTA5xxxx (mock)") },
                        color = palette.glassElevated.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.9.dp, palette.glassBorderTop.copy(alpha = 0.35f))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Icon(Icons.Rounded.Upload, null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Impor", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        }
                    }
                }

                // Save list
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(saves, key = { it.id }) { save ->
                        val active = save.id == state.selectedSaveId
                        LiquidGlassPanel(
                            shape = RoundedCornerShape(18.dp),
                            containerColor = palette.glassElevated,
                            opacityScale = if (active) 0.98f else 0.82f,
                            highlighted = active,
                            elevation = 3.dp,
                            modifier = Modifier.fillMaxWidth().clickable { viewModel.selectSave(save.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (save.folder == "sandbox_userdata") Icons.Rounded.Folder else Icons.Rounded.Save,
                                    contentDescription = null,
                                    tint = if (save.folder == "sandbox_userdata") palette.warning else palette.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(save.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                    Text("${save.fileName} • ${save.folder}", fontFamily = TelemetryMono, fontSize = 10.sp, color = palette.textMuted)
                                }
                                Text("${save.progressPct}%", fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            }
                        }
                    }
                }

                // Hairline divider matching Screenshot 1 above bottom action buttons
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.glassBorderTop.copy(alpha = 0.22f))
                )

                // Bottom action row matching Screenshot 1 (Folder | Reset | + Game baru)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.showToast("Folder aktif: userdata / sandbox_userdata") },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.9.dp, palette.glassBorderTop.copy(alpha = 0.35f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Folder, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Folder", color = palette.textPrimary, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { confirmReset = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.9.dp, palette.warning.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Icon(Icons.Rounded.RestartAlt, null, tint = palette.warning, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset", color = palette.warning, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { viewModel.runLaunchSimulation() },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.25f)
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Game baru", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                previewPane(Modifier.weight(0.42f).fillMaxHeight())
                listPane(Modifier.weight(0.58f).fillMaxHeight())
            }
        } else {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                previewPane(Modifier.fillMaxWidth().height(150.dp))
                listPane(Modifier.fillMaxWidth().weight(1f))
            }
        }
    }

    if (confirmReset) {
        LiquidGlassDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Sandbox 100%", color = palette.textPrimary, fontFamily = DisplaySans, fontWeight = FontWeight.Bold) },
            text = { Text("Reset Sandbox save back to the original 100% template. Does not affect Story saves.", color = palette.textSecondary, fontSize = 13.sp) },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Batal", color = palette.textSecondary) } },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetSandboxSaves()
                        confirmReset = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.warning, contentColor = Color(0xFF1A1200))
                ) { Text("Reset Sandbox", fontWeight = FontWeight.Bold) }
            }
        )
    }
}

@Composable
private fun SaveSubTab(label: String, active: Boolean, onClick: () -> Unit) {
    val palette = LocalTrainerPalette.current
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) palette.titleDisplay else palette.textMuted
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(if (active) 76.dp else 0.dp)
                .height(2.5.dp)
                .clip(CircleShape)
                .background(palette.accent)
        )
    }
}

/**
 * Full-screen KNVJ Mod Manager (vertical rail, search, Simple Mod Bay banner, and SHV Plugins).
 */
@Composable
fun ModsManagerTab(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    onPickKnvjFile: (KnvjPickPurpose) -> Unit = {},
    onPickGameFolder: () -> Unit = {},
    onRequestStoragePermission: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val activePlugins = state.plugins.count { it.active }
    val installedPlugins = state.plugins.count { it.installed }
    val knvj = state.knvj

    // Liquid Glass modal showing full package metadata, SHA-256, and ZIP contents
    knvj.inspectingPackage?.let { pkg ->
        KnvjPackageInspectorDialog(
            pkg = pkg,
            onDismiss = { viewModel.knvj.inspectPackage(null) }
        )
    }

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Top KNVJ Mod action bar in pure iOS 27 Liquid Glass
        LiquidGlassPanel(
            shape = RoundedCornerShape(20.dp),
            opacityScale = 0.92f,
            elevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("KNVJ Mod", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay, modifier = Modifier.weight(1f))
                Text(
                    text = "${knvj.stagedPackages.size} staging • $activePlugins aktif",
                    fontFamily = TelemetryMono,
                    fontSize = 11.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.width(8.dp))
                LiquidGlassToggle(checked = state.modsEnabled, onCheckedChange = { viewModel.setModsEnabled(it) })
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onPickKnvjFile(KnvjPickPurpose.IMPOR_MOD) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("knvj_import_mod_top_btn")
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Impor mod", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Split content: Icon rail | Content / Plugins
        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            // Left vertical icon rail — scrollable so Setelan & Plugins never clip on landscape phones!
            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.glassRail,
                opacityScale = 0.95f,
                modifier = Modifier.width(72.dp).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModsSection.entries.forEach { sec ->
                        val active = sec == state.modsSection
                        val icon = when (sec) {
                            ModsSection.KOLEKSI -> Icons.Rounded.GridView
                            ModsSection.KENDARAAN -> Icons.Rounded.DirectionsCar
                            ModsSection.CADANGAN -> Icons.Rounded.Security
                            ModsSection.RADIO -> Icons.Rounded.Radio
                            ModsSection.MESIN -> Icons.Rounded.GraphicEq
                            ModsSection.PERAWATAN -> Icons.Rounded.HealthAndSafety
                            ModsSection.EXTRA -> Icons.Rounded.AutoFixHigh
                            ModsSection.RIWAYAT -> Icons.Rounded.History
                            ModsSection.SETELAN -> Icons.Rounded.Settings
                            ModsSection.PLUGINS -> Icons.Rounded.Extension
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) palette.accent else Color.Transparent)
                                .clickable { viewModel.setModsSection(sec) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(icon, sec.label, tint = if (active) palette.onAccent else palette.textSecondary, modifier = Modifier.size(18.dp))
                                Text(sec.label, fontSize = 8.5.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = if (active) palette.onAccent else palette.textSecondary, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Right detail area
            when (state.modsSection) {
                ModsSection.PLUGINS -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text(
                                text = "SHV ARM64 PLUGINS • Terpasang $installedPlugins/16 • Aktif $activePlugins/4",
                                fontFamily = TelemetryMono,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleSection
                            )
                        }
                        items(state.plugins, key = { it.fileName }) { plugin ->
                            LiquidGlassPanel(shape = RoundedCornerShape(20.dp), containerColor = palette.glassElevated, opacityScale = 0.86f, elevation = 3.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Extension, null, tint = if (plugin.active) palette.success else palette.accent, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(plugin.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                        Text("${plugin.fileName} • ${plugin.sha256.take(18)}…", fontFamily = TelemetryMono, fontSize = 9.5.sp, color = palette.textMuted)
                                    }
                                    if (plugin.installed) {
                                        LiquidGlassToggle(checked = plugin.active, onCheckedChange = { viewModel.togglePluginActive(plugin.fileName) })
                                    } else {
                                        Button(
                                            onClick = { viewModel.simulateInstallPlugin(plugin.fileName) },
                                            colors = ButtonDefaults.buttonColors(containerColor = palette.glassElevated, contentColor = palette.textSecondary),
                                            shape = RoundedCornerShape(12.dp)
                                        ) { Text("Belum tersedia", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) }
                                    }
                                }
                            }
                        }
                    }
                }
                ModsSection.KENDARAAN -> {
                    KnvjVehiclesSection(
                        knvj = knvj,
                        viewModel = viewModel,
                        onPickKnvjFile = onPickKnvjFile,
                        onPickGameFolder = onPickGameFolder,
                        modifier = Modifier.weight(1f)
                    )
                }
                ModsSection.CADANGAN -> {
                    KnvjRecoverySection(
                        knvj = knvj,
                        viewModel = viewModel,
                        onPickGameFolder = onPickGameFolder,
                        modifier = Modifier.weight(1f)
                    )
                }
                ModsSection.RADIO -> {
                    KnvjRadioSection(
                        knvj = knvj,
                        viewModel = viewModel,
                        onPickKnvjFile = onPickKnvjFile,
                        onPickGameFolder = onPickGameFolder,
                        modifier = Modifier.weight(1f)
                    )
                }
                ModsSection.MESIN -> {
                    KnvjEngineSoundSection(
                        knvj = knvj,
                        viewModel = viewModel,
                        onPickKnvjFile = onPickKnvjFile,
                        onPickGameFolder = onPickGameFolder,
                        modifier = Modifier.weight(1f)
                    )
                }
                ModsSection.PERAWATAN -> {
                    KnvjMaintenanceSection(
                        knvj = knvj,
                        viewModel = viewModel,
                        onPickKnvjFile = onPickKnvjFile,
                        modifier = Modifier.weight(1f)
                    )
                }
                ModsSection.EXTRA -> {
                    KnvjExtraSection(
                        knvj = knvj,
                        viewModel = viewModel,
                        onPickKnvjFile = onPickKnvjFile,
                        onPickGameFolder = onPickGameFolder,
                        modifier = Modifier.weight(1f)
                    )
                }
                ModsSection.RIWAYAT -> {
                    KnvjStageHistorySection(
                        knvj = knvj,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1f)
                    )
                }
                ModsSection.SETELAN -> {
                    KnvjStageSettingsSection(
                        state = state,
                        viewModel = viewModel,
                        onRequestStoragePermission = onRequestStoragePermission,
                        onPickGameFolder = onPickGameFolder,
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> {
                // Simple Mod Bay featured banner + scroll-safe mod staging collection (no clipping on short landscape!)
                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val wide = maxWidth >= 500.dp
                    val colCard: @Composable (Modifier) -> Unit = { m ->
                        LiquidGlassPanel(shape = RoundedCornerShape(24.dp), opacityScale = 0.90f, modifier = m) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val filteredStaged = knvj.stagedPackages.filter { p ->
                                    val matchQuery = state.modsSearch.isBlank() ||
                                        p.displayName.contains(state.modsSearch, ignoreCase = true) ||
                                        p.sha256.contains(state.modsSearch, ignoreCase = true)
                                    val matchFilter = when (state.modsFilter) {
                                        1 -> p.kind == KnvjPackageKind.ZIP || p.kind == KnvjPackageKind.OIV
                                        2 -> p.kind != KnvjPackageKind.ZIP && p.kind != KnvjPackageKind.OIV
                                        else -> true
                                    }
                                    matchQuery && matchFilter
                                }
                                Text("Staging mod  ${filteredStaged.size}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.titleSection)
                                KnvjStoragePermissionStrip(
                                    granted = knvj.storage?.granted == true,
                                    onRequestStorage = onRequestStoragePermission
                                )
                                KnvjStageStatusBanner(knvj)
                                OutlinedTextField(
                                    value = state.modsSearch,
                                    onValueChange = { viewModel.setModsSearch(it) },
                                    placeholder = { Text("Cari nama atau SHA-256...", fontSize = 11.5.sp) },
                                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = palette.textMuted, modifier = Modifier.size(18.dp)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = palette.accent,
                                        unfocusedBorderColor = palette.glassBorderTop.copy(alpha = 0.25f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("Semua", "ZIP / OIV", "Lainnya").forEachIndexed { idx, lbl ->
                                        val sel = state.modsFilter == idx
                                        Surface(
                                            onClick = { viewModel.setModsFilter(idx) },
                                            color = if (sel) palette.accent.copy(alpha = 0.22f) else Color.Transparent,
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(0.8.dp, if (sel) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(lbl, fontSize = 10.5.sp, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                        }
                                    }
                                }
                                if (filteredStaged.isEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Staging kosong", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = palette.textPrimary)
                                        Text("Ketuk Impor mod untuk memilih arsip lewat SAF (belum menulis ke file game).", fontSize = 11.sp, color = palette.textMuted, textAlign = TextAlign.Center)
                                    }
                                } else {
                                    filteredStaged.forEach { pkg ->
                                        KnvjStagedPackageCard(
                                            pkg = pkg,
                                            onInspect = { viewModel.knvj.inspectPackage(pkg) },
                                            onRemove = { viewModel.knvj.removeStagedPackage(pkg.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val heroCard: @Composable (Modifier) -> Unit = { m ->
                        LiquidGlassPanel(shape = RoundedCornerShape(24.dp), opacityScale = 0.92f, modifier = m) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                            ) {
                                // Original studio mod-bay hero banner (pure iOS 27 Liquid Glass frame)
                                val carPreview = if (LocalInspectionMode.current) {
                                    painterResource(R.drawable.img_simple_mod_bay_1798499870374)
                                } else {
                                    null
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(118.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(
                                            width = 0.9.dp,
                                            brush = Brush.verticalGradient(
                                                listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.10f))
                                            ),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                ) {
                                    AsyncImage(
                                        model = R.drawable.img_simple_mod_bay_1798499870374,
                                        contentDescription = "Simple Mod Bay studio showcase",
                                        placeholder = carPreview,
                                        error = carPreview,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color.Transparent, Color(0x8007090F))
                                                )
                                            )
                                    )
                                    Surface(
                                        color = Color(0x7A10131A),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.38f)),
                                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                                    ) {
                                        Text(
                                            text = "Simple Mod Bay",
                                            fontFamily = DisplaySans,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Tambahkan mod pertama", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay)
                                    Text("Impor kendaraan, radio, audio, pakaian, animasi, dan lainnya.", fontSize = 11.sp, color = palette.textMuted, textAlign = TextAlign.Center)
                                }
                                Button(
                                    onClick = { onPickKnvjFile(KnvjPickPurpose.IMPOR_MOD) },
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("knvj_import_mod_hero_btn")
                                ) {
                                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Impor mod", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (wide) {
                        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            colCard(Modifier.weight(0.85f).fillMaxHeight())
                            heroCard(Modifier.weight(1.25f).fillMaxHeight())
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item { heroCard(Modifier.fillMaxWidth().height(250.dp)) }
                            item { colCard(Modifier.fillMaxWidth().height(240.dp)) }
                        }
                    }
                }
                }
            }
        }
    }
}

/**
 * Full-screen Launcher Settings matching Screenshots 2 & 4 (Grafis, Kontrol sentuh 14 themes,
 * Sistem with 8 themes / 6 languages / Background Hold + Photo Picker, Benchmark, Updates, About).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LauncherSettingsTab(
    state: SimpleUiState,
    strings: LocalizedStrings,
    viewModel: SimpleViewModel,
    onPickBackgroundPhoto: () -> Unit,
    onPickTrainerWallpaper: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val cli = state.cliSettings
    val activeTouchTheme = AuxiliaryData.touchThemes.firstOrNull { it.id == state.touchThemeId } ?: AuxiliaryData.touchThemes[2]

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        val sidebar: @Composable (Modifier) -> Unit = { m ->
            LiquidGlassPanel(
                shape = RoundedCornerShape(24.dp),
                containerColor = palette.glassRail,
                opacityScale = 0.94f,
                modifier = m
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Pengaturan", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                    LauncherSettingsSection.entries.forEach { sec ->
                        val active = state.launcherSettingsSection == sec
                        val icon = when (sec) {
                            LauncherSettingsSection.GRAFIS -> Icons.Rounded.Monitor
                            LauncherSettingsSection.KONTROL -> Icons.Rounded.TouchApp
                            LauncherSettingsSection.SISTEM -> Icons.Rounded.Tune
                            LauncherSettingsSection.BENCHMARK -> Icons.Rounded.Speed
                            LauncherSettingsSection.PEMBARUAN -> Icons.Rounded.SystemUpdate
                            LauncherSettingsSection.ABOUT -> Icons.Rounded.Info
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) palette.accent.copy(alpha = 0.2f) else Color.Transparent)
                                .border(if (active) 0.9.dp else 0.dp, if (active) palette.accent.copy(alpha = 0.6f) else Color.Transparent, RoundedCornerShape(14.dp))
                                .clickable { viewModel.setLauncherSettingsSection(sec) }
                                .padding(horizontal = 10.dp, vertical = 9.dp)
                        ) {
                            Icon(icon, null, tint = if (active) palette.accent else palette.textSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(9.dp))
                            Text(sec.label, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = if (active) palette.textPrimary else palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        val detailPane: @Composable (Modifier) -> Unit = { m ->
            when (state.launcherSettingsSection) {
                LauncherSettingsSection.GRAFIS -> {
                    LazyColumn(modifier = m, verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 14.dp)) {
                        item {
                            // Hero PRESET GRAFIS — KUSTOM matching Screenshot 2
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(88.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Brush.linearGradient(listOf(palette.bannerTintEnd.copy(alpha = 0.55f), palette.glassElevated)))
                                    .border(1.dp, palette.glassBorderTop.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // Minimal ferris wheel silhouette
                                    val c = Offset(size.width * 0.78f, size.height * 0.56f)
                                    val r = size.height * 0.42f
                                    drawCircle(Color(0x350A141B), r, c, style = Stroke(3f))
                                    for (i in 0 until 8) {
                                        val a = i * (PI / 4.0)
                                        drawLine(Color(0x350A141B), c, Offset(c.x + (cos(a) * r).toFloat(), c.y + (sin(a) * r).toFloat()), 2f)
                                    }
                                    drawLine(Color(0x450A141B), Offset(size.width * 0.48f, size.height), Offset(size.width * 0.54f, size.height * 0.25f), 4f, cap = StrokeCap.Round)
                                }
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("PRESET GRAFIS", fontFamily = TelemetryMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                                        Text(cli.presetName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay)
                                    }
                                    Surface(
                                        onClick = {
                                            val list = AuxiliaryData.graphicsPresets
                                            val next = list[(list.indexOf(cli.presetName) + 1) % list.size]
                                            viewModel.updateCliSettings { it.copy(presetName = next) }
                                        },
                                        color = palette.glassRail.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.9.dp, palette.glassBorderTop.copy(alpha = 0.40f))
                                    ) {
                                        Text("Preset ▾", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                    }
                                }
                            }
                        }
                        item {
                            LiquidGlassPanel(shape = RoundedCornerShape(22.dp), opacityScale = 0.92f) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("GRAFIS", fontFamily = TelemetryMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                                    SettingPillRow("GRAFIS", cli.graphicsLevel) {
                                        val opts = listOf("RENDAH", "BAWAAN", "TINGGI")
                                        viewModel.updateCliSettings { it.copy(graphicsLevel = opts[(opts.indexOf(it.graphicsLevel) + 1) % opts.size]) }
                                    }
                                    SettingPillRow("KUALITAS TEKSTUR", cli.textureQuality) {
                                        val opts = listOf("BAWAAN RENDAH", "BAWAAN NORMAL", "BAWAAN SANGAT TINGGI")
                                        viewModel.updateCliSettings { it.copy(textureQuality = opts[(opts.indexOf(it.textureQuality) + 1) % opts.size]) }
                                    }
                                    Text("TAMPILAN DAN FPS (${cli.fpsTarget} FPS)", fontFamily = TelemetryMono, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                                    LiquidGlassSlider(value = cli.fpsTarget.toFloat(), onValueChange = { f -> viewModel.updateCliSettings { it.copy(fpsTarget = f.toInt()) } }, valueRange = 30f..120f)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Matikan V-Sync (-androidNoVSync)", fontSize = 12.sp, color = palette.textPrimary)
                                        LiquidGlassToggle(checked = cli.noVsync, onCheckedChange = { v -> viewModel.updateCliSettings { it.copy(noVsync = v) } })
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
                    }
                }
                LauncherSettingsSection.KONTROL -> {
                    LazyColumn(modifier = m, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            // Touch Preview bar matching Screenshot 4
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(82.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(Brush.horizontalGradient(listOf(palette.glassRail, activeTouchTheme.ringColor.copy(alpha = 0.3f), palette.glassRail)))
                                    .border(1.dp, palette.glassBorderTop.copy(alpha = 0.3f), RoundedCornerShape(22.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(34.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TouchOrb("Tembak", activeTouchTheme.ringColor, activeTouchTheme.fillColor, false)
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Rounded.Pause, null, tint = Color.White, modifier = Modifier.size(24.dp))
                                        Text("Jeda", fontSize = 11.sp, color = Color.White)
                                    }
                                    TouchOrb("Lari", activeTouchTheme.ringColor, activeTouchTheme.fillColor, true)
                                }
                            }
                        }
                        item {
                            Text("TEMA TOMBOL (14 PILIHAN)", fontFamily = TelemetryMono, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                AuxiliaryData.touchThemes.forEach { t ->
                                    val sel = t.id == state.touchThemeId
                                    Surface(
                                        onClick = { viewModel.setTouchTheme(t.id) },
                                        color = if (sel) palette.accent.copy(alpha = 0.24f) else palette.glassElevated.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(if (sel) 1.4.dp else 0.8.dp, if (sel) palette.accent else palette.glassBorderTop.copy(alpha = 0.2f))
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                            Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(t.fillColor).border(1.6.dp, t.ringColor, CircleShape))
                                            Spacer(Modifier.width(8.dp))
                                            Text(t.label, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                LauncherSettingsSection.SISTEM -> SettingsPanel(
                    state = state,
                    strings = strings,
                    viewModel = viewModel,
                    onPickBackgroundPhoto = onPickBackgroundPhoto,
                    onPickTrainerWallpaper = onPickTrainerWallpaper,
                    isTrainer = false,
                    modifier = m
                )
                LauncherSettingsSection.BENCHMARK -> {
                    LiquidGlassPanel(shape = RoundedCornerShape(24.dp), opacityScale = 0.92f, modifier = m) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("HASIL UJI PERFORMA", fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                            Text(state.benchmarkSummary ?: "Belum ada hasil", fontFamily = TelemetryMono, fontSize = 14.sp, color = palette.textPrimary)
                            Button(
                                onClick = { viewModel.runBenchmarkMock() },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Rounded.Speed, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Mulai Benchmark (Mock)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                LauncherSettingsSection.PEMBARUAN -> {
                    LazyColumn(modifier = m, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            OutlinedTextField(
                                value = state.releaseJsonText,
                                onValueChange = { viewModel.updateReleaseJson(it) },
                                label = { Text("release.json (schema 1)") },
                                modifier = Modifier.fillMaxWidth().height(170.dp),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { viewModel.checkUpdatesMock() },
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                                    shape = RoundedCornerShape(14.dp)
                                ) { Text("Cek Update (Mock)", fontWeight = FontWeight.Bold) }
                                state.updateCheckResult?.let { Text(it, fontFamily = TelemetryMono, fontSize = 10.5.sp, color = palette.accent) }
                            }
                        }
                        items(state.updateFiles, key = { it.path }) { f ->
                            LiquidGlassPanel(shape = RoundedCornerShape(14.dp), containerColor = palette.glassElevated, opacityScale = 0.84f, elevation = 2.dp) {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = palette.success, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text("${f.path} • ${f.sha256Short}", fontFamily = TelemetryMono, fontSize = 11.sp, color = palette.textPrimary)
                                }
                            }
                        }
                    }
                }
                LauncherSettingsSection.ABOUT -> {
                    LiquidGlassPanel(shape = RoundedCornerShape(24.dp), opacityScale = 0.92f, modifier = m) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Simple Project",
                                        fontFamily = DisplaySans,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.titleDisplay
                                    )
                                    Text(
                                        text = "GTA V Launcher & SIMP TRAINER  •  Powered by Draccotech",
                                        fontFamily = DisplaySans,
                                        fontSize = 11.5.sp,
                                        color = palette.titleSection,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Surface(
                                    color = palette.glassElevated.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(0.85.dp, palette.glassBorderTop.copy(alpha = 0.30f))
                                ) {
                                    Text(
                                        text = "VERSI ${CreatorSocialLinks.APP_VERSION}",
                                        fontFamily = TelemetryMono,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Launcher GTA V landscape dengan overlay SIMP TRAINER v${CreatorSocialLinks.TRAINER_VERSION} terintegrasi — mendukung dua gaya penuh (iOS 27 Liquid Glass & Google Pixel Material You) beserta layar loading adaptif. Alur utama: launcher → deteksi versi data game (1.61.1 / 1.73.0) → peluncuran → overlay trainer mengambang.",
                                fontFamily = DisplaySans,
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                lineHeight = 17.5.sp
                            )

                            // Thin iOS glass divider
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.8.dp)
                                    .background(palette.glassBorderTop.copy(alpha = 0.22f))
                            )

                            CreatorSocialSection(
                                compact = false,
                                onMessage = { msg -> viewModel.showToast(msg, isError = true) }
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.8.dp)
                                    .background(palette.glassBorderTop.copy(alpha = 0.18f))
                            )

                            Text(
                                text = "Catatan: build final UI ini siap dikawinkan ke launcher asli melalui antarmuka GameBridge / SimpleViewModel.bridgeProvider (saat ini aktif dengan MockGameBridge lokal tanpa file .so atau hook native).",
                                fontFamily = TelemetryMono,
                                fontSize = 10.sp,
                                color = palette.textMuted,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
        }

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                sidebar(Modifier.width(196.dp).fillMaxHeight())
                detailPane(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LauncherSettingsSection.entries.forEach { sec ->
                        val active = state.launcherSettingsSection == sec
                        Surface(
                            onClick = { viewModel.setLauncherSettingsSection(sec) },
                            color = if (active) palette.accent.copy(alpha = 0.25f) else palette.glassElevated.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.9.dp, if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.2f))
                        ) {
                            Text(sec.label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
                detailPane(Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SettingPillRow(label: String, value: String, onClick: () -> Unit) {
    val palette = LocalTrainerPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
        Surface(
            color = palette.glassRail.copy(alpha = 0.65f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(0.9.dp, palette.glassBorderTop.copy(alpha = 0.28f))
        ) {
            Text(value, fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
        }
    }
}

@Composable
private fun TouchOrb(label: String, ring: Color, fill: Color, isRun: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(fill).border(1.6.dp, ring, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(if (isRun) Icons.Rounded.DirectionsRun else Icons.Rounded.Security, label, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(label, fontSize = 11.sp, color = Color.White)
    }
}

@Composable
private fun SimpleModSectionCard(
    title: String,
    subtitle: String,
    detail: String,
    buttonText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(24.dp),
        opacityScale = 0.92f,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                fontFamily = DisplaySans,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleDisplay
            )
            Text(
                text = subtitle,
                fontSize = 12.5.sp,
                color = palette.titleSection,
                lineHeight = 18.sp
            )
            Surface(
                color = palette.glassElevated.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.8.dp, palette.glassBorderTop.copy(alpha = 0.22f))
            ) {
                Text(
                    text = detail,
                    fontFamily = TelemetryMono,
                    fontSize = 11.sp,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent
                ),
                shape = RoundedCornerShape(50),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(buttonText, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

