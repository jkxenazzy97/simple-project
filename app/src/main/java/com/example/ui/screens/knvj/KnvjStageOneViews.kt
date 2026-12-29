package com.example.ui.screens.knvj

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.knvj.KnvjStagedPackage
import com.example.data.knvj.KnvjStorage
import com.example.ui.state.KnvjUiState
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassDialog
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun KnvjStageStatusBanner(knvj: KnvjUiState, modifier: Modifier = Modifier) {
    val palette = LocalTrainerPalette.current
    if (!knvj.busy && knvj.lastStatusMessage.isBlank()) return
    val tint = when {
        knvj.busy -> palette.accent
        knvj.lastStatusOk -> palette.success
        else -> palette.danger
    }
    Surface(
        color = tint.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Icon(
                    imageVector = when {
                        knvj.busy -> Icons.Rounded.Info
                        knvj.lastStatusOk -> Icons.Rounded.CheckCircle
                        else -> Icons.Rounded.ErrorOutline
                    },
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = knvj.lastStatusMessage,
                    fontSize = 10.5.sp,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (knvj.lastStatusCode.isNotBlank()) {
                    Text(
                        text = knvj.lastStatusCode,
                        fontFamily = TelemetryMono,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tint
                    )
                }
            }
            if (knvj.busy) {
                Spacer(Modifier.height(5.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(50)),
                    color = palette.accent,
                    trackColor = palette.glassBorderTop.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
fun KnvjStoragePermissionStrip(
    granted: Boolean,
    onRequestStorage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val tint = if (granted) palette.success else palette.accent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.12f))
            .border(0.8.dp, tint.copy(alpha = 0.38f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.LockOpen,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = if (granted) "Izin penyimpanan aktif" else "Izin penyimpanan belum aktif",
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f)
        )
        if (!granted) {
            OutlinedButton(
                onClick = onRequestStorage,
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.8.dp, tint),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_storage_grant_chip")
            ) {
                Text("Izinkan", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tint)
            }
        }
    }
}

@Composable
fun KnvjStagedPackageCard(
    pkg: KnvjStagedPackage,
    onInspect: () -> Unit,
    onRemove: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    Surface(
        color = palette.glassElevated.copy(alpha = 0.62f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.8.dp, palette.glassBorderTop.copy(alpha = 0.24f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = pkg.displayName,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = palette.accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.7.dp, palette.accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = pkg.kind.label,
                            fontFamily = TelemetryMono,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = "${KnvjStorage.formatBytes(pkg.sizeBytes)} • ${if (pkg.totalZipEntries > 0) "${pkg.totalZipEntries} file ZIP" else pkg.mimeType}",
                    fontFamily = TelemetryMono,
                    fontSize = 9.5.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "SHA-256: ${pkg.sha256.take(20)}…",
                    fontFamily = TelemetryMono,
                    fontSize = 9.sp,
                    color = palette.textMuted,
                    maxLines = 1
                )
            }
            IconButton(onClick = onInspect) {
                Icon(Icons.Rounded.Visibility, "Lihat isi paket", tint = palette.accent, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Rounded.DeleteOutline, "Hapus dari staging", tint = palette.danger, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun KnvjPackageInspectorDialog(
    pkg: KnvjStagedPackage,
    onDismiss: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.FolderOpen, null, tint = palette.accent) },
        title = {
            Text(
                text = pkg.displayName,
                fontFamily = DisplaySans,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleDisplay
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Ukuran: ${KnvjStorage.formatBytes(pkg.sizeBytes)} (${pkg.sizeBytes} B)\n" +
                        "Tipe: ${pkg.kind.label} (${pkg.mimeType})\n" +
                        "Sumber: ${pkg.providerType}\n" +
                        "SHA-256:\n${pkg.sha256}",
                    fontFamily = TelemetryMono,
                    fontSize = 9.5.sp,
                    color = palette.textSecondary,
                    lineHeight = 14.sp
                )
                Text(
                    text = "Status: Tersimpan di staging aplikasi (belum menulis ke file game).",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.success
                )
                if (pkg.zipEntries.isNotEmpty()) {
                    Text(
                        text = "Isi arsip (${pkg.totalZipEntries} file):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.titleSection
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.glassRail.copy(alpha = 0.6f))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        items(pkg.zipEntries) { entry ->
                            Text(
                                text = "• $entry",
                                fontFamily = TelemetryMono,
                                fontSize = 9.sp,
                                color = palette.textPrimary
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Bukan arsip ZIP (format ${pkg.kind.label}) — file disalin utuh ke staging.",
                        fontSize = 10.5.sp,
                        color = palette.textMuted
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", fontWeight = FontWeight.Bold, color = palette.accent)
            }
        }
    )
}

@Composable
fun KnvjStageHistorySection(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val fmt = SimpleDateFormat("dd/MM HH:mm:ss", Locale.US)
    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        item {
            LiquidGlassPanel(shape = RoundedCornerShape(20.dp), containerColor = palette.glassElevated, opacityScale = 0.88f, elevation = 3.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.History, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Riwayat Staging Permanen", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay)
                        Text("${knvj.history.size} catatan tersimpan di penyimpanan aplikasi", fontSize = 10.5.sp, color = palette.textMuted)
                    }
                    OutlinedButton(
                        onClick = { viewModel.knvj.clearHistory() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_clear_history_top_btn")
                    ) {
                        Text("Bersihkan", fontSize = 11.sp)
                    }
                }
            }
        }
        if (knvj.history.isEmpty()) {
            item {
                LiquidGlassPanel(shape = RoundedCornerShape(20.dp), containerColor = palette.glassElevated, opacityScale = 0.84f, elevation = 2.dp) {
                    Text(
                        "Belum ada riwayat. Gunakan Impor mod untuk menyalin & memeriksa paket.",
                        fontSize = 12.sp,
                        color = palette.textMuted,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(knvj.history, key = { it.id }) { h ->
                val tint = if (h.ok) palette.success else palette.danger
                LiquidGlassPanel(shape = RoundedCornerShape(18.dp), containerColor = palette.glassElevated, opacityScale = 0.86f, elevation = 2.dp) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = tint.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.7.dp, tint.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = if (h.ok) "OK" else "TOLAK",
                                    fontFamily = TelemetryMono,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tint,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                            Text(h.fileName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(fmt.format(Date(h.timestampMs)), fontFamily = TelemetryMono, fontSize = 9.sp, color = palette.textMuted)
                        }
                        Text("${h.code} • ${h.detail}", fontFamily = TelemetryMono, fontSize = 9.5.sp, color = palette.textSecondary)
                        if (h.sha256.isNotBlank()) {
                            Text(
                                text = "${KnvjStorage.formatBytes(h.sizeBytes)} • SHA-256: ${h.sha256.take(28)}…",
                                fontFamily = TelemetryMono,
                                fontSize = 9.sp,
                                color = palette.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnvjStageSettingsSection(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    onRequestStoragePermission: () -> Unit,
    onPickGameFolder: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val st = state.knvj.storage
    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        item {
            LiquidGlassPanel(shape = RoundedCornerShape(24.dp), opacityScale = 0.90f) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Setelan KNVJ Mod (Tahap 1–6)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay)
                    KnvjStoragePermissionStrip(
                        granted = st?.granted == true,
                        onRequestStorage = onRequestStoragePermission
                    )
                    if (st != null) {
                        val knvjState = state.knvj
                        Text(
                            text = "Folder staging: ${st.stagingDirPath}\n" +
                                "Staging: ${st.stagingCount} file (${KnvjStorage.formatBytes(st.stagingBytes)}) • Riwayat: ${knvjState.history.size} entri\n" +
                                "Mod terpasang: ${knvjState.installedMods.size} • Cadangan: ${knvjState.backups.size} file .bak\n" +
                                "Tahap 5 Konten: Radio ${knvjState.radioPreset.title} • Livery ${knvjState.liverySlot.label}\n" +
                                "Tahap 6 Extra: GFX ${knvjState.extraGfx.preset.label} • Handling ${knvjState.handlingVehicleModel.ifBlank { "elegy" }} (${knvjState.turboKitStage.label})",
                            fontFamily = TelemetryMono,
                            fontSize = 9.5.sp,
                            color = palette.textSecondary,
                            lineHeight = 14.5.sp
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onRequestStoragePermission,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_request_storage_btn")
                        ) {
                            Text(if (st?.granted == true) "Kelola Izin" else "Minta Izin Penyimpanan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { viewModel.knvj.refreshAll() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_refresh_status_btn")
                        ) {
                            Text("Segarkan Status", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.knvj.clearStagingAll() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_clear_staging_btn")
                        ) {
                            Text("Kosongkan Staging", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.knvj.clearHistory() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_clear_history_btn")
                        ) {
                            Text("Bersihkan Riwayat", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        item {
            KnvjTargetLayoutPanel(
                knvj = state.knvj,
                onRescanTarget = { viewModel.knvj.rescanGameTarget() },
                onPickGameFolder = onPickGameFolder,
                onResetAutoTarget = { viewModel.knvj.clearSafGameFolder() },
                onBackupTargetFile = { fileInfo -> viewModel.knvj.backupTargetFile(fileInfo) }
            )
        }
        item {
            LiquidGlassPanel(shape = RoundedCornerShape(24.dp), opacityScale = 0.90f) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Preferensi Engine & Tampilan", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Engine Bawaan Simple (${state.gameVersion.label})", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text("Resolusi otomatis mods/update.rpf & update/update.rpf aktif tanpa perlu pilih update.rpf manual.", fontSize = 10.sp, color = palette.textMuted)
                        }
                        LiquidGlassToggle(checked = state.modsEnabled, onCheckedChange = {
                            viewModel.setModsEnabled(it)
                            viewModel.showToast("Engine bawaan Simple (${state.gameVersion.label}) ${if (it) "aktif" else "nonaktif"}")
                        })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Efek Liquid Glass (Blur & Kilau)", fontSize = 12.5.sp, color = palette.textPrimary)
                        LiquidGlassToggle(checked = state.glassEnabled, onCheckedChange = { viewModel.setGlassEnabled(it) })
                    }
                    Text(
                        "Batas aman staging: paket ≤ 512 MiB • entri ZIP ≤ 512 • Anti path-traversal aktif • Archives & obb/ dilindungi.",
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
