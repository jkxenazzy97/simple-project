package com.example.ui.screens.knvj

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.knvj.KnvjCarInstallMode
import com.example.data.knvj.KnvjCarInstallPlan
import com.example.data.knvj.KnvjCatalogScanReport
import com.example.data.knvj.KnvjInstallStatus
import com.example.data.knvj.KnvjInstalledModRecord
import com.example.data.knvj.KnvjPickPurpose
import com.example.data.knvj.KnvjStorage
import com.example.ui.state.KnvjUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassDialog
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnvjVehiclesSection(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickKnvjFile: (KnvjPickPurpose) -> Unit,
    onPickGameFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val fmt = SimpleDateFormat("dd/MM HH:mm:ss", Locale.US)
    var subTab by remember { mutableStateOf(0) } // 0 = Kendaraan DLC, 1 = Livery
    val selectedPkg = knvj.stagedPackages.firstOrNull { it.id == knvj.selectedCarPackageId }
        ?: knvj.stagedPackages.firstOrNull()

    knvj.confirmDeleteMod?.let { mod ->
        KnvjConfirmDeleteModDialog(
            mod = mod,
            onDismiss = { viewModel.knvj.requestDeleteInstalledMod(null) },
            onConfirm = { viewModel.knvj.confirmAndDeleteInstalledMod(mod) }
        )
    }

    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Kendaraan DLC" to 0, "Livery (.ytd / DLC)" to 1).forEach { (title, idx) ->
                val sel = subTab == idx
                Surface(
                    onClick = { subTab = idx },
                    color = if (sel) palette.accent.copy(alpha = 0.24f) else palette.glassRail.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.9.dp, if (sel) palette.accent else palette.glassBorderTop.copy(alpha = 0.24f)),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("knvj_vehicle_subtab_$idx")
                ) {
                    Text(
                        text = title,
                        fontSize = 11.5.sp,
                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (subTab == 1) {
            KnvjLiveryPanel(
                knvj = knvj,
                viewModel = viewModel,
                onPickKnvjFile = onPickKnvjFile,
                onPickGameFolder = onPickGameFolder,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 14.dp)
        ) {
        // Header & Package Installer Builder
        item {
            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.glassElevated,
                opacityScale = 0.90f,
                elevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.DirectionsCar, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kendaraan: Cek Target, Pasang & Scan",
                                fontFamily = DisplaySans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = "Backup wajib • Verifikasi SHA-256 • Rollback otomatis • Tidak auto-launch game",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }
                    }

                    KnvjStageStatusBanner(knvj)

                    // Package selection from Stage 1 staging
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "1. Pilih Paket dari Staging (${knvj.stagedPackages.size})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                        OutlinedButton(
                            onClick = { onPickKnvjFile(KnvjPickPurpose.IMPOR_MOD) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Impor Paket", fontSize = 10.5.sp)
                        }
                    }

                    if (knvj.stagedPackages.isEmpty()) {
                        Text(
                            text = "Staging kosong. Ketuk Impor Paket (.zip / .oiv / .rpf) untuk memulai analisis pasang kendaraan.",
                            fontSize = 11.sp,
                            color = palette.textMuted
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            knvj.stagedPackages.forEach { pkg ->
                                val active = selectedPkg?.id == pkg.id
                                Surface(
                                    onClick = { viewModel.knvj.selectCarPackage(pkg) },
                                    color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassRail.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.9.dp, if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.25f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = "${pkg.displayName} (${pkg.kind.label})",
                                        fontSize = 10.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Install mode selector
                    Text("2. Mode Pemasangan & Nama DLC", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KnvjCarInstallMode.entries.forEach { mode ->
                            val sel = knvj.carInstallMode == mode
                            Surface(
                                onClick = { viewModel.knvj.setCarInstallMode(mode) },
                                color = if (sel) palette.accent.copy(alpha = 0.22f) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, if (sel) palette.accent else palette.glassBorderTop.copy(alpha = 0.28f)),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = knvj.customCarResName,
                        onValueChange = { viewModel.knvj.setCustomCarResName(it) },
                        label = { Text("Nama folder dlcpacks (huruf kecil / angka / _)", fontSize = 11.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.glassBorderTop.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.knvj.checkCarInstallPlan() },
                            enabled = selectedPkg != null && !knvj.busy,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("knvj_check_car_target_btn")
                        ) {
                            Icon(Icons.Rounded.Build, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Cek Target & Rencana", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { viewModel.knvj.scanVehicleCatalog() },
                            enabled = !knvj.busy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("knvj_scan_vehicles_btn")
                        ) {
                            Icon(Icons.Rounded.Search, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pindai Katalog & Mobil", fontSize = 11.sp)
                        }
                        if (!knvj.targetReport.detected) {
                            OutlinedButton(
                                onClick = onPickGameFolder,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pilih Folder Game", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Install Plan Preview & Execute Card
        knvj.carInstallPlan?.let { plan ->
            item {
                KnvjCarInstallPlanCard(
                    plan = plan,
                    busy = knvj.busy,
                    onInstall = { viewModel.knvj.installCarWithPlan() }
                )
            }
        }

        // Real Catalog / Vehicles Scan Report
        knvj.catalogScanReport?.let { scan ->
            item {
                KnvjCatalogScanCard(scan = scan, fmt = fmt)
            }
        }

        // Installed Car Mods List (`delete_mod`)
        item {
            Text(
                text = "MOD KENDARAAN TERPASANG (${knvj.installedMods.size})",
                fontFamily = TelemetryMono,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (knvj.installedMods.isEmpty()) {
            item {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(20.dp),
                    containerColor = palette.glassElevated,
                    opacityScale = 0.84f,
                    elevation = 2.dp
                ) {
                    Text(
                        text = "Belum ada mod kendaraan yang dipasang melalui KNVJ Mod.",
                        fontSize = 11.5.sp,
                        color = palette.textMuted,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(knvj.installedMods, key = { it.id }) { mod ->
                KnvjInstalledModCard(
                    mod = mod,
                    fmt = fmt,
                    onDelete = { viewModel.knvj.requestDeleteInstalledMod(mod) }
                )
            }
        }
    }
    }
}

@Composable
private fun KnvjCarInstallPlanCard(
    plan: KnvjCarInstallPlan,
    busy: Boolean,
    onInstall: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val tint = if (plan.readyToInstall) palette.success else palette.warning
    LiquidGlassPanel(
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.89f,
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (plan.readyToInstall) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = if (plan.readyToInstall) "Rencana Pasang Siap (${plan.cleanResName})" else "Rencana Pasang Tertahan (${plan.blockerCode})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleSection
                )
            }

            Text(
                text = buildString {
                    append("Paket: ${plan.packageName} • Mode: ${plan.mode.label}\n")
                    append("SHA-256 Sumber: ${plan.stagedSha256.take(24)}…\n")
                    if (plan.dlcEntryInArchive.isNotBlank()) append("Arsip DLC: ${plan.dlcEntryInArchive}\n")
                    if (plan.yftFiles.isNotEmpty() || plan.ytdFiles.isNotEmpty()) {
                        append("Isi terdeteksi: ${plan.yftFiles.size} .yft, ${plan.ytdFiles.size} .ytd, ${plan.metaFiles.size} .meta/.xml\n")
                    }
                    if (plan.targetDisplayPath.isNotBlank()) {
                        append("Target: ${plan.targetDisplayPath}\n")
                    }
                    append("Entri dlclist: ${plan.dlclistEntryXml}")
                },
                fontFamily = TelemetryMono,
                fontSize = 9.5.sp,
                color = palette.textSecondary,
                lineHeight = 14.sp
            )

            if (!plan.readyToInstall) {
                Text(
                    text = plan.blockerMessage,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.warning
                )
            } else {
                if (plan.dlclistInUpdateRpfOnly) {
                    Text(
                        text = "Catatan: tidak ada dlclist.xml lepas di disk; Engine Bawaan Simple akan memasang dlc.rpf ke dlcpacks/${plan.cleanResName}/ tanpa membongkar arsip biner update.rpf.",
                        fontSize = 10.5.sp,
                        color = palette.warning
                    )
                }
                if (plan.targetAlreadyExists) {
                    Text(
                        text = "File target sudah ada — backup otomatis wajib dijalankan sebelum menimpa.",
                        fontSize = 10.5.sp,
                        color = palette.accent
                    )
                }
                Button(
                    onClick = onInstall,
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.success, contentColor = Color(0xFF06210E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_install_car_confirm_btn")
                ) {
                    Icon(Icons.Rounded.Verified, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Pasang Mod Sekarang (Backup + Verifikasi)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun KnvjCatalogScanCard(
    scan: KnvjCatalogScanReport,
    fmt: SimpleDateFormat
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(20.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.86f,
        elevation = 3.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Hasil Scan Katalog (${fmt.format(Date(scan.scannedAtMs))})",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Text(
                text = scan.note,
                fontFamily = TelemetryMono,
                fontSize = 9.5.sp,
                color = palette.textSecondary
            )
            if (scan.items.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    scan.items.take(25).forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.glassRail.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                Text(item.relativePath, fontFamily = TelemetryMono, fontSize = 8.5.sp, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(
                                text = item.sourceType,
                                fontFamily = TelemetryMono,
                                fontSize = 8.5.sp,
                                color = palette.accent
                            )
                        }
                    }
                    if (scan.items.size > 25) {
                        Text("… dan ${scan.items.size - 25} item lainnya", fontSize = 10.sp, color = palette.textMuted)
                    }
                }
            }
        }
    }
}

@Composable
internal fun KnvjInstalledModCard(
    mod: KnvjInstalledModRecord,
    fmt: SimpleDateFormat,
    onDelete: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val tint = when (mod.status) {
        KnvjInstallStatus.INSTALLED -> palette.success
        KnvjInstallStatus.DLC_ONLY_NEEDS_RPF_XML -> palette.warning
        KnvjInstallStatus.MISSING_ON_DISK, KnvjInstallStatus.ROLLED_BACK -> palette.danger
    }
    LiquidGlassPanel(
        shape = RoundedCornerShape(18.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.86f,
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = mod.name,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = tint.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.7.dp, tint.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = mod.status.label,
                            fontFamily = TelemetryMono,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = tint,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${mod.resName} • ${KnvjStorage.formatBytes(mod.sizeBytes)} • ${fmt.format(Date(mod.installedAtMs))}",
                    fontFamily = TelemetryMono,
                    fontSize = 9.sp,
                    color = palette.textSecondary
                )
                Text(
                    text = "SHA-256: ${mod.installedSha256.take(24)}… • ${mod.targetPathOrUri}",
                    fontFamily = TelemetryMono,
                    fontSize = 8.5.sp,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("knvj_delete_mod_btn_${mod.resName}")
            ) {
                Icon(Icons.Rounded.DeleteOutline, "Hapus mod", tint = palette.danger, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
internal fun KnvjConfirmDeleteModDialog(
    mod: KnvjInstalledModRecord,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.DeleteOutline, null, tint = palette.danger) },
        title = {
            Text(
                text = "Konfirmasi Hapus Mod",
                fontFamily = DisplaySans,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleDisplay
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "Hapus \"${mod.name}\" (${mod.resName}) dari folder game? Jika terdaftar di dlclist.xml lepas, entri tersebut juga akan dibersihkan.",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
                Text(
                    text = "Target: ${mod.targetPathOrUri}",
                    fontFamily = TelemetryMono,
                    fontSize = 9.sp,
                    color = palette.textMuted
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = palette.textSecondary)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = palette.danger, contentColor = Color.White),
                modifier = Modifier.testTag("knvj_confirm_delete_mod_btn")
            ) {
                Text("Hapus Mod", fontWeight = FontWeight.Bold)
            }
        }
    )
}
