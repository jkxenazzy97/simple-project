package com.example.ui.screens.knvj

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.knvj.KnvjLiveryMode
import com.example.data.knvj.KnvjLiveryPlan
import com.example.data.knvj.KnvjLiverySlot
import com.example.data.knvj.KnvjPickPurpose
import com.example.data.knvj.KnvjRadioPlan
import com.example.data.knvj.KnvjRadioPreset
import com.example.data.knvj.KnvjSoundMappingReport
import com.example.ui.state.KnvjUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnvjLiveryPanel(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickKnvjFile: (KnvjPickPurpose) -> Unit,
    onPickGameFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val fmt = SimpleDateFormat("dd/MM HH:mm:ss", Locale.US)
    val selectedPkg = knvj.stagedPackages.firstOrNull { it.id == knvj.liverySelectedPkgId }
        ?: knvj.stagedPackages.firstOrNull()
    val installedLiveries = knvj.installedMods.filter { it.category == "livery" }
    val discoveredCars = knvj.catalogScanReport?.items
        ?.filter { it.sourceType == "vehicles_meta" }
        ?.map { it.name }
        ?.distinct()
        ?.take(8)
        ?: emptyList()

    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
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
                        Icon(Icons.Rounded.ColorLens, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Livery Kendaraan (.ytd / dlc.rpf)",
                                fontFamily = DisplaySans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = "Engine Bawaan Simple • Gambar .png/.jpg harus dikemas ke .ytd dulu",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }
                    }

                    KnvjStageStatusBanner(knvj)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "1. Pilih Paket Livery (${knvj.stagedPackages.size})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                        OutlinedButton(
                            onClick = { onPickKnvjFile(KnvjPickPurpose.IMPOR_MOD) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("knvj_import_livery_btn")
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Impor Livery", fontSize = 10.5.sp)
                        }
                    }

                    if (knvj.stagedPackages.isEmpty()) {
                        Text(
                            text = "Staging kosong. Impor file .ytd atau arsip .zip/.oiv/.rpf berisi livery.",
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
                                    onClick = { viewModel.knvj.selectLiveryPackage(pkg) },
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

                    Text("2. Kode Spawn Mobil & Slot Livery", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    OutlinedTextField(
                        value = knvj.liveryTargetCar,
                        onValueChange = { viewModel.knvj.setLiveryTargetCar(it) },
                        label = { Text("Kode spawn kendaraan (mis. elegy, sultanrs, r34)", fontSize = 11.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.glassBorderTop.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (discoveredCars.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            discoveredCars.forEach { carCode ->
                                val picked = knvj.liveryTargetCar.equals(carCode, ignoreCase = true)
                                Surface(
                                    onClick = { viewModel.knvj.setLiveryTargetCar(carCode) },
                                    color = if (picked) palette.accent.copy(alpha = 0.22f) else palette.glassRail.copy(alpha = 0.42f),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(0.8.dp, if (picked) palette.accent else palette.glassBorderTop.copy(alpha = 0.22f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(carCode, fontFamily = TelemetryMono, fontSize = 10.sp, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KnvjLiverySlot.entries.forEach { slot ->
                            val sel = knvj.liverySlot == slot
                            Surface(
                                onClick = { viewModel.knvj.setLiverySlot(slot) },
                                color = if (sel) palette.accent.copy(alpha = 0.22f) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, if (sel) palette.accent else palette.glassBorderTop.copy(alpha = 0.28f)),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = slot.label,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KnvjLiveryMode.entries.forEach { mode ->
                            val sel = knvj.liveryMode == mode
                            Surface(
                                onClick = { viewModel.knvj.setLiveryMode(mode) },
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

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.knvj.checkLiveryTarget() },
                            enabled = selectedPkg != null && !knvj.busy,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("knvj_check_livery_btn")
                        ) {
                            Icon(Icons.Rounded.Build, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Cek Target Livery", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        if (!knvj.targetReport.detected) {
                            OutlinedButton(onClick = onPickGameFolder, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pilih Folder Game", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        knvj.liveryPlan?.let { plan ->
            item {
                KnvjLiveryPlanCard(
                    plan = plan,
                    busy = knvj.busy,
                    onInstall = { viewModel.knvj.installLivery() }
                )
            }
        }

        if (installedLiveries.isNotEmpty()) {
            item {
                Text(
                    text = "LIVERY TERPASANG (${installedLiveries.size})",
                    fontFamily = TelemetryMono,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            items(installedLiveries, key = { it.id }) { mod ->
                KnvjInstalledModCard(
                    mod = mod,
                    fmt = fmt,
                    onDelete = { viewModel.knvj.requestDeleteInstalledMod(mod) }
                )
            }
        }
    }
}

@Composable
private fun KnvjLiveryPlanCard(
    plan: KnvjLiveryPlan,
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
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (plan.readyToInstall) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = if (plan.readyToInstall) "Rencana Livery Siap (${plan.targetCar})" else "Livery Tertahan (${plan.blockerCode})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleSection
                )
            }
            Text(
                text = buildString {
                    append("Paket: ${plan.packageName} • Mode: ${plan.mode.label} • ${plan.slot.label}\n")
                    append("SHA-256: ${plan.stagedSha256.take(24)}…\n")
                    if (plan.targetDisplayPath.isNotBlank()) append("Target: ${plan.targetDisplayPath}\n")
                    if (plan.mode == KnvjLiveryMode.ADDON) append("Entri dlclist: ${plan.dlclistEntryXml}")
                },
                fontFamily = TelemetryMono,
                fontSize = 9.5.sp,
                color = palette.textSecondary,
                lineHeight = 14.sp
            )
            if (!plan.readyToInstall) {
                Text(plan.blockerMessage, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.warning)
            } else {
                if (plan.targetAlreadyExists) {
                    Text(
                        text = "Target sudah ada — backup .bak SHA-256 otomatis dibuat sebelum menimpa.",
                        fontSize = 10.5.sp,
                        color = palette.accent
                    )
                }
                Button(
                    onClick = onInstall,
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.success, contentColor = Color(0xFF06210E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_install_livery_confirm_btn")
                ) {
                    Icon(Icons.Rounded.Verified, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Pasang Livery (Backup + Verifikasi)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnvjEngineSoundSection(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickKnvjFile: (KnvjPickPurpose) -> Unit,
    onPickGameFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val fmt = SimpleDateFormat("dd/MM HH:mm:ss", Locale.US)
    val selectedPkg = knvj.stagedPackages.firstOrNull { it.id == knvj.soundSelectedPkgId }
        ?: knvj.stagedPackages.firstOrNull()
    val installedSounds = knvj.installedMods.filter { it.category == "engine" }

    knvj.confirmDeleteMod?.let { mod ->
        KnvjConfirmDeleteModDialog(
            mod = mod,
            onDismiss = { viewModel.knvj.requestDeleteInstalledMod(null) },
            onConfirm = { viewModel.knvj.confirmAndDeleteInstalledMod(mod) }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        item {
            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.glassElevated,
                opacityScale = 0.90f,
                elevation = 4.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.GraphicEq, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Suara Mesin DLC (.awc / .dat151 / dlc.rpf)",
                                fontFamily = DisplaySans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = "Engine Bawaan Simple • Mapping audio DLC + Backup & Verifikasi SHA-256",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }
                    }

                    KnvjStageStatusBanner(knvj)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "1. Pilih Paket Suara Mesin (${knvj.stagedPackages.size})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                        OutlinedButton(
                            onClick = { onPickKnvjFile(KnvjPickPurpose.IMPOR_MOD) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("knvj_import_sound_btn")
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Impor Suara", fontSize = 10.5.sp)
                        }
                    }

                    if (knvj.stagedPackages.isEmpty()) {
                        Text(
                            text = "Staging kosong. Impor paket suara (.zip / .oiv / .rpf / .awc) untuk mengecek mapping audio.",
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
                                    onClick = { viewModel.knvj.selectSoundPackage(pkg) },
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

                    OutlinedTextField(
                        value = knvj.soundPackName,
                        onValueChange = { viewModel.knvj.setSoundPackName(it) },
                        label = { Text("Nama folder dlcpacks suara (huruf kecil / _)", fontSize = 11.sp) },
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
                            onClick = { viewModel.knvj.checkSoundMapping() },
                            enabled = selectedPkg != null && !knvj.busy,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("knvj_check_sound_btn")
                        ) {
                            Icon(Icons.Rounded.Build, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Cek Mapping Suara", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        if (!knvj.targetReport.detected) {
                            OutlinedButton(onClick = onPickGameFolder, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pilih Folder Game", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        knvj.soundMappingReport?.let { report ->
            item {
                KnvjSoundMappingCard(
                    report = report,
                    busy = knvj.busy,
                    onInstall = { viewModel.knvj.installDlcSound() }
                )
            }
        }

        item {
            Text(
                text = "SUARA MESIN TERPASANG (${installedSounds.size})",
                fontFamily = TelemetryMono,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        if (installedSounds.isEmpty()) {
            item {
                LiquidGlassPanel(shape = RoundedCornerShape(20.dp), containerColor = palette.glassElevated, opacityScale = 0.84f, elevation = 2.dp) {
                    Text(
                        text = "Belum ada pack suara mesin yang dipasang melalui KNVJ Mod.",
                        fontSize = 11.5.sp,
                        color = palette.textMuted,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(installedSounds, key = { it.id }) { mod ->
                KnvjInstalledModCard(
                    mod = mod,
                    fmt = fmt,
                    onDelete = { viewModel.knvj.requestDeleteInstalledMod(mod) }
                )
            }
        }
    }
}

@Composable
private fun KnvjSoundMappingCard(
    report: KnvjSoundMappingReport,
    busy: Boolean,
    onInstall: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val tint = if (report.readyToInstall) palette.success else palette.warning
    LiquidGlassPanel(shape = RoundedCornerShape(22.dp), containerColor = palette.glassElevated, opacityScale = 0.89f, elevation = 4.dp) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (report.readyToInstall) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = if (report.readyToInstall) "Mapping Suara Valid (${report.cleanPackName})" else "Mapping Tertahan (${report.blockerCode})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleSection
                )
            }
            Text(
                text = buildString {
                    append("Paket: ${report.packageName}\n")
                    append("Bank: ${report.awcFiles.size} .awc • ${report.dat151Files.size} .dat151 • ${report.dat54Files.size} .dat54 • ${report.looseAudioFiles.size} audio\n")
                    if (report.dlcEntryInArchive.isNotBlank()) append("Arsip DLC: ${report.dlcEntryInArchive}\n")
                    if (report.targetDisplayPath.isNotBlank()) append("Target: ${report.targetDisplayPath}\n")
                    append("Entri dlclist: ${report.dlclistEntryXml}")
                },
                fontFamily = TelemetryMono,
                fontSize = 9.5.sp,
                color = palette.textSecondary,
                lineHeight = 14.sp
            )
            if (!report.readyToInstall) {
                Text(report.blockerMessage, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.warning)
            } else {
                Button(
                    onClick = onInstall,
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.success, contentColor = Color(0xFF06210E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_install_sound_confirm_btn")
                ) {
                    Icon(Icons.Rounded.Verified, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Pasang Suara Mesin (Backup + Verifikasi)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnvjRadioSection(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickKnvjFile: (KnvjPickPurpose) -> Unit,
    onPickGameFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val fmt = SimpleDateFormat("dd/MM HH:mm:ss", Locale.US)
    val selectedPkg = knvj.stagedPackages.firstOrNull { it.id == knvj.radioSelectedPkgId }
        ?: knvj.stagedPackages.firstOrNull()
    val installedRadios = knvj.installedMods.filter { it.category == "radio" }

    knvj.confirmDeleteMod?.let { mod ->
        KnvjConfirmDeleteModDialog(
            mod = mod,
            onDismiss = { viewModel.knvj.requestDeleteInstalledMod(null) },
            onConfirm = { viewModel.knvj.confirmAndDeleteInstalledMod(mod) }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        item {
            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.glassElevated,
                opacityScale = 0.90f,
                elevation = 4.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Radio, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Radio Kustom & Self Radio (User Music)",
                                fontFamily = DisplaySans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = "Pasang lagu .mp3/.ogg/.wav ke User Music atau ganti bank stasiun audio/sfx/*.rpf",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }
                    }

                    KnvjStageStatusBanner(knvj)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "1. Pilih Audio / Bank Radio (${knvj.stagedPackages.size})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                        OutlinedButton(
                            onClick = { onPickKnvjFile(KnvjPickPurpose.IMPOR_MOD) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("knvj_import_radio_btn")
                        ) {
                            Icon(Icons.Rounded.MusicNote, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Impor Audio / RPF", fontSize = 10.5.sp)
                        }
                    }

                    if (knvj.stagedPackages.isEmpty()) {
                        Text(
                            text = "Staging kosong. Impor file lagu (.mp3/.ogg/.wav) untuk Self Radio atau bank stasiun .rpf.",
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
                                    onClick = { viewModel.knvj.selectRadioPackage(pkg) },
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

                    Text("2. Pilih Stasiun / Folder Tujuan", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KnvjRadioPreset.entries.forEach { preset ->
                            val sel = knvj.radioPreset == preset
                            Surface(
                                onClick = { viewModel.knvj.setRadioPreset(preset) },
                                color = if (sel) palette.accent.copy(alpha = 0.22f) else Color.Transparent,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, if (sel) palette.accent else palette.glassBorderTop.copy(alpha = 0.28f)),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = preset.title,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    if (knvj.radioPreset == KnvjRadioPreset.CUSTOM) {
                        OutlinedTextField(
                            value = knvj.customRadioBankName,
                            onValueChange = { viewModel.knvj.setCustomRadioBankName(it) },
                            label = { Text("Nama file bank stasiun (mis. RADIO_09_HIPHOP_OLD.rpf)", fontSize = 11.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.accent,
                                unfocusedBorderColor = palette.glassBorderTop.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.knvj.checkRadioTarget() },
                            enabled = selectedPkg != null && !knvj.busy,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("knvj_check_radio_btn")
                        ) {
                            Icon(Icons.Rounded.Build, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Cek Target Radio", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        if (!knvj.targetReport.detected) {
                            OutlinedButton(onClick = onPickGameFolder, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pilih Folder Game", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        knvj.radioPlan?.let { plan ->
            item {
                KnvjRadioPlanCard(
                    plan = plan,
                    busy = knvj.busy,
                    onApply = { viewModel.knvj.applyRadio() }
                )
            }
        }

        item {
            Text(
                text = "RADIO & AUDIO TERPASANG (${installedRadios.size})",
                fontFamily = TelemetryMono,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
        if (installedRadios.isEmpty()) {
            item {
                LiquidGlassPanel(shape = RoundedCornerShape(20.dp), containerColor = palette.glassElevated, opacityScale = 0.84f, elevation = 2.dp) {
                    Text(
                        text = "Belum ada lagu User Music atau bank radio yang diterapkan.",
                        fontSize = 11.5.sp,
                        color = palette.textMuted,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(installedRadios, key = { it.id }) { mod ->
                KnvjInstalledModCard(
                    mod = mod,
                    fmt = fmt,
                    onDelete = { viewModel.knvj.requestDeleteInstalledMod(mod) }
                )
            }
        }
    }
}

@Composable
private fun KnvjRadioPlanCard(
    plan: KnvjRadioPlan,
    busy: Boolean,
    onApply: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val tint = if (plan.readyToInstall) palette.success else palette.warning
    LiquidGlassPanel(shape = RoundedCornerShape(22.dp), containerColor = palette.glassElevated, opacityScale = 0.89f, elevation = 4.dp) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (plan.readyToInstall) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = if (plan.readyToInstall) "Rencana Radio Siap (${plan.targetBankName})" else "Radio Tertahan (${plan.blockerCode})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleSection
                )
            }
            Text(
                text = buildString {
                    append("Paket: ${plan.packageName}\n")
                    append("Mode: ${if (plan.isUserMusic) "Self Radio (User Music)" else "Stasiun Bank (.rpf)"}\n")
                    if (plan.targetDisplayPath.isNotBlank()) append("Target: ${plan.targetDisplayPath}")
                },
                fontFamily = TelemetryMono,
                fontSize = 9.5.sp,
                color = palette.textSecondary,
                lineHeight = 14.sp
            )
            if (!plan.readyToInstall) {
                Text(plan.blockerMessage, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.warning)
            } else {
                if (plan.targetAlreadyExists) {
                    Text(
                        text = "File radio sudah ada — backup .bak SHA-256 otomatis dibuat sebelum menimpa.",
                        fontSize = 10.5.sp,
                        color = palette.accent
                    )
                }
                Button(
                    onClick = onApply,
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.success, contentColor = Color(0xFF06210E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_apply_radio_confirm_btn")
                ) {
                    Icon(Icons.Rounded.Verified, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Terapkan Radio (Backup + Verifikasi)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
