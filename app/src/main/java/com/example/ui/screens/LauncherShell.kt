package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.bridge.ExternalGameLauncher
import com.example.bridge.SessionMode
import com.example.data.LocalizedStrings
import com.example.data.knvj.KnvjPickPurpose
import com.example.ui.state.LauncherTab
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LocalTrainerPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val SimpAccent = Color(0xFFFA2D48)

@Composable
fun LauncherShell(
    state: SimpleUiState,
    strings: LocalizedStrings,
    viewModel: SimpleViewModel,
    onPickBackgroundPhoto: () -> Unit,
    onPickTrainerWallpaper: () -> Unit,
    onPickKnvjFile: (KnvjPickPurpose) -> Unit = {},
    onPickKnvjGameFolder: () -> Unit = {},
    onRequestKnvjStorage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    AdaptiveLauncherFrame(
        selected = state.launcherTab,
        onSelect = viewModel::setLauncherTab,
        modifier = modifier.testTag("launcher_shell")
    ) {
        key(state.launcherTab) {
            when (state.launcherTab) {
                LauncherTab.HOME -> LauncherHomeTab(state, viewModel, onPickKnvjGameFolder)
                LauncherTab.SAVES -> SaveManagerTab(state, viewModel)
                LauncherTab.MODS -> ModsManagerTab(
                    state = state, viewModel = viewModel, onPickKnvjFile = onPickKnvjFile,
                    onPickGameFolder = onPickKnvjGameFolder, onRequestStoragePermission = onRequestKnvjStorage
                )
                LauncherTab.SETTINGS -> LauncherSettingsTab(
                    state = state, strings = strings, viewModel = viewModel,
                    onPickBackgroundPhoto = onPickBackgroundPhoto,
                    onPickTrainerWallpaper = onPickTrainerWallpaper
                )
            }
        }
    }
}

/** One bounded content area. Short landscape never allocates two stacked toolbars. */
@Composable
fun AdaptiveLauncherFrame(
    selected: LauncherTab,
    onSelect: (LauncherTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalTrainerPalette.current
    BoxWithConstraints(modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = palette.glassElevated.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, palette.glassBorderTop.copy(alpha = 0.30f))
            ) {
                if (wide) {
                    Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("SIMP", fontFamily = DisplaySans, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                            color = palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp))
                        LauncherNav(selected, onSelect, Modifier.weight(1f))
                    }
                } else {
                    // All four destinations stay inside the measured width, with short labels.
                    LauncherNav(selected, onSelect, Modifier.fillMaxWidth().padding(4.dp))
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        }
    }
}

@Composable
private fun LauncherNav(selected: LauncherTab, onSelect: (LauncherTab) -> Unit, modifier: Modifier) {
    val palette = LocalTrainerPalette.current
    val entries = listOf(
        Triple(LauncherTab.HOME, "Home", Icons.Rounded.Home),
        Triple(LauncherTab.SAVES, "Save", Icons.Rounded.Save),
        Triple(LauncherTab.MODS, "Mod", Icons.Rounded.Extension),
        Triple(LauncherTab.SETTINGS, "Setelan", Icons.Rounded.Settings)
    )
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        entries.forEach { (tab, label, icon) ->
            val active = selected == tab
            Surface(onClick = { onSelect(tab) }, modifier = Modifier.weight(1f)
                .heightIn(min = 48.dp).testTag("ltab_" + tab.name.lowercase()),
                shape = RoundedCornerShape(14.dp),
                color = if (active) SimpAccent.copy(alpha = 0.16f) else Color.Transparent,
                border = if (active) BorderStroke(1.dp, SimpAccent.copy(alpha = 0.45f)) else null) {
                Column(Modifier.padding(horizontal = 2.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(icon, contentDescription = null, tint = if (active) SimpAccent else palette.textSecondary,
                        modifier = Modifier.size(19.dp))
                    Text(label, fontSize = 11.sp, color = palette.textPrimary, fontWeight =
                        if (active) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
private fun LauncherHomeTab(state: SimpleUiState, viewModel: SimpleViewModel, onPickGameFolder: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext
    val owner = LocalLifecycleOwner.current
    val palette = LocalTrainerPalette.current
    var selectedId by rememberSaveable { mutableStateOf(ExternalGameLauncher.selectedId(app)) }
    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var discovery by remember { mutableStateOf(ExternalGameLauncher.Discovery(emptyList())) }
    val integrated = viewModel.hasIntegratedLaunch

    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh++
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(refresh, integrated) {
        if (!integrated) {
            loading = true
            discovery = withContext(Dispatchers.IO) { ExternalGameLauncher.discover(app) }
            loading = false
        }
    }
    val chosen = discovery.targets.firstOrNull { it.id == selectedId }

    if (pickerOpen && !integrated) {
        val results = discovery.targets.filter {
            query.isBlank() || it.label.contains(query, true) || it.packageName.contains(query, true)
        }
        LazyColumn(Modifier.fillMaxSize().testTag("game_picker"),
            contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                GlassCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Pilih aplikasi game", color = palette.textPrimary, fontSize = 18.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { pickerOpen = false }) { Text("Tutup", color = SimpAccent) }
                    }
                    Text("Pilih game yang benar-benar sudah terinstal. Daftar ini lokal di HP lu; SIMP tidak memindai file data.",
                        color = palette.textSecondary, fontSize = 12.sp)
                    OutlinedTextField(value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth().testTag("game_search"), singleLine = true,
                        label = { Text("Cari nama atau paket aplikasi") })
                    TextButton(onClick = { refresh++ }, enabled = !loading) {
                        Text("Muat ulang", color = SimpAccent)
                    }
                    if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    discovery.error?.let { Text(it, color = palette.danger) }
                    if (!loading && results.isEmpty()) Text("Tidak ada aplikasi yang cocok. Pastikan game terinstal dan terlihat di launcher Android.", color = palette.textSecondary)
                }
            }
            items(results, key = { it.id }) { target ->
                Surface(onClick = {
                    ExternalGameLauncher.select(app, target)
                    selectedId = target.id
                    pickerOpen = false
                    query = ""
                }, modifier = Modifier.fillMaxWidth().testTag("game_option"),
                    shape = RoundedCornerShape(16.dp), color = palette.glassElevated.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, if (selectedId == target.id) SimpAccent else palette.glassBorderTop.copy(alpha = 0.25f))) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(target.label, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, fontSize = 15.sp)
                        Text(target.packageName, color = palette.textSecondary, fontSize = 12.sp)
                        Text("Versi: ${target.version ?: "tidak diketahui"}" + if (target.preferred) " • Baseline sesuai metadata" else "",
                            color = if (target.baseline) palette.success else palette.textMuted, fontSize = 12.sp)
                    }
                }
            }
        }
        return
    }

    LazyColumn(Modifier.fillMaxSize().testTag("launcher_home"),
        contentPadding = PaddingValues(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            GlassCard {
                Text("SIMPLE PROJECT", color = palette.textPrimary, fontFamily = DisplaySans,
                    fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Launcher  •  DRACCO TECH", color = palette.textSecondary, fontSize = 12.sp)
                HorizontalDivider(color = palette.glassBorderTop.copy(alpha = 0.24f))
                if (integrated) {
                    Text("Runtime terintegrasi", color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                    Text(if (state.bridgeConnected) "Sesi runtime terverifikasi" else "Menunggu sesi runtime",
                        color = palette.textSecondary)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Trainer", Modifier.weight(1f), color = palette.textPrimary)
                        Switch(checked = state.trainerEnabled, onCheckedChange = viewModel::setTrainerEnabled)
                    }
                    SessionMode.entries.filter { it != SessionMode.ONLINE }.forEach { mode ->
                        FilterChip(selected = state.sessionMode == mode, onClick = { viewModel.setSessionMode(mode) },
                            label = { Text(mode.labelId) })
                    }
                } else {
                    Text("Aplikasi game", color = palette.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text(chosen?.label ?: if (selectedId != null) "Aplikasi pilihan tidak tersedia" else "Belum memilih game",
                        color = palette.textPrimary, fontWeight = FontWeight.Medium)
                    chosen?.let { target ->
                        Text(target.packageName, color = palette.textSecondary, fontSize = 12.sp)
                        Text("Versi: ${target.version ?: "tidak diketahui"}", color = palette.textSecondary, fontSize = 12.sp)
                        if (!target.baseline) Text("Versi berbeda dari baseline 1.61.1. Hanya buka aplikasi; trainer dan mod tidak otomatis dihubungkan.",
                            color = palette.warning, fontSize = 12.sp)
                    }
                    if (chosen == null) Text("Game yang sudah terinstal dapat dipilih meskipun nama paketnya berbeda.",
                        color = palette.textSecondary, fontSize = 12.sp)
                    discovery.error?.let { Text(it, color = palette.danger) }
                    OutlinedButton(onClick = { pickerOpen = true; refresh++ },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pick_game"),
                        shape = RoundedCornerShape(14.dp)) {
                        Text(if (chosen == null) "Pilih aplikasi game" else "Ganti aplikasi game", color = palette.textPrimary)
                    }
                }
                Button(onClick = { viewModel.requestPlayFromHome(chosen) },
                    enabled = !state.isLaunching && !state.bridgeConnected && (integrated || (chosen != null && !loading)),
                    colors = ButtonDefaults.buttonColors(containerColor = SimpAccent, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("launcher_play_button")) {
                    Icon(Icons.Rounded.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text("PLAY GAME", fontWeight = FontWeight.Bold)
                }
                if (!integrated) Text("Mode eksternal: aplikasi game mengatur HUD dan kontrolnya sendiri. Trainer SIMP belum terintegrasi.",
                    color = palette.textSecondary, fontSize = 12.sp)
            }
        }
        item {
            GlassCard {
                Text("Trainer & overlay", fontWeight = FontWeight.SemiBold, color = palette.textPrimary, fontSize = 16.sp)
                Text(if (integrated) "Overlay dalam jendela game menunggu sesi runtime yang terverifikasi."
                    else "Belum tersedia untuk game eksternal. Izin tampil di atas aplikasi lain tidak diperlukan dan tidak akan menghubungkan trainer ke engine.",
                    color = palette.textSecondary, fontSize = 13.sp)
            }
        }
        item {
            GlassCard {
                Text("KNVJ Mod Manager", fontWeight = FontWeight.SemiBold, color = palette.textPrimary, fontSize = 16.sp)
                Text("Pengelolaan folder dan file mod tetap terpisah dari pemilihan aplikasi game.",
                    color = palette.textSecondary, fontSize = 13.sp)
                Text(if (state.knvj.targetReport.detected) "Folder KNVJ: ${state.knvj.targetReport.rootLabel}"
                    else "Folder data belum terdeteksi di KNVJ.", color = palette.textSecondary, fontSize = 12.sp)
                OutlinedButton(onClick = onPickGameFolder, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp)) { Text("Pilih folder data game", color = palette.textPrimary) }
                OutlinedButton(onClick = { viewModel.setLauncherTab(LauncherTab.MODS) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("Buka Mod Manager", color = palette.textPrimary)
                }
            }
        }
        if (state.launchLogs.isNotEmpty()) item {
            GlassCard {
                Text("Status terakhir", color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                state.launchLogs.forEach { Text(it, color = palette.textSecondary, fontSize = 13.sp) }
            }
        }
    }
}

@Composable
private fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    val palette = LocalTrainerPalette.current
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        color = palette.glassElevated.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, palette.glassBorderTop.copy(alpha = 0.32f))) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
    }
}
