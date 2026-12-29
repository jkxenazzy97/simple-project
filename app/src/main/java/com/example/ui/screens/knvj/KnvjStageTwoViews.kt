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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.knvj.KnvjBackupOrigin
import com.example.data.knvj.KnvjBackupRecord
import com.example.data.knvj.KnvjBackupStore
import com.example.data.knvj.KnvjIntegrityStatus
import com.example.data.knvj.KnvjStorage
import com.example.data.knvj.KnvjTargetFileInfo
import com.example.data.knvj.KnvjVerifyReport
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
fun KnvjRecoverySection(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickGameFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val fmt = SimpleDateFormat("dd/MM HH:mm:ss", Locale.US)

    // Explicit confirmation dialogs for Restore & Delete (security rule)
    knvj.confirmRestoreBackup?.let { rec ->
        KnvjConfirmRestoreDialog(
            record = rec,
            onDismiss = { viewModel.knvj.requestRestoreBackup(null) },
            onConfirm = { viewModel.knvj.confirmAndRestoreBackup(rec) }
        )
    }
    knvj.confirmDeleteBackup?.let { rec ->
        KnvjConfirmDeleteBackupDialog(
            record = rec,
            onDismiss = { viewModel.knvj.requestDeleteBackup(null) },
            onConfirm = { viewModel.knvj.confirmAndDeleteBackup(rec) }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        // Header & Stage 2 Primary Actions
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
                        Icon(Icons.Rounded.Security, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Keamanan: Backup, Restore & Verifikasi",
                                fontFamily = DisplaySans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = "${knvj.backups.size} cadangan • SHA-256 sebelum & sesudah • Archives/obb dilindungi",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }
                    }

                    KnvjStageStatusBanner(knvj)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.knvj.verifyAllIntegrity() },
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_verify_integrity_btn")
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Verifikasi Integritas", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { viewModel.knvj.rescanGameTarget() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_rescan_target_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Deteksi Engine Bawaan", fontSize = 11.sp)
                        }
                        if (!knvj.targetReport.detected || knvj.safGameTreeUri.isNotBlank()) {
                            OutlinedButton(
                                onClick = onPickGameFolder,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_pick_game_folder_btn")
                            ) {
                                Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Folder Kustom (SAF)", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Integrity verification summary card (if run)
        knvj.verifyReport?.let { report ->
            item {
                KnvjVerifyReportCard(report = report, totalStaged = knvj.stagedPackages.size, fmt = fmt)
            }
        }

        // Game target & layout detection panel (`rpf_target`)
        item {
            KnvjTargetLayoutPanel(
                knvj = knvj,
                onRescanTarget = { viewModel.knvj.rescanGameTarget() },
                onPickGameFolder = onPickGameFolder,
                onResetAutoTarget = { viewModel.knvj.clearSafGameFolder() },
                onBackupTargetFile = { fileInfo -> viewModel.knvj.backupTargetFile(fileInfo) }
            )
        }

        // Staging packages snapshot section (allows creating real SHA-256 .bak from staged files too)
        if (knvj.stagedPackages.isNotEmpty()) {
            item {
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
                            text = "Cadangkan Snapshot dari Staging (${knvj.stagedPackages.size})",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Buat cadangan .bak + SHA-256 dari paket di staging agar bisa diverifikasi atau dipulihkan kapan saja.",
                            fontSize = 10.sp,
                            color = palette.textMuted
                        )
                        knvj.stagedPackages.take(5).forEach { pkg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.glassRail.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pkg.displayName, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${KnvjStorage.formatBytes(pkg.sizeBytes)} • SHA ${pkg.sha256.take(14)}…", fontFamily = TelemetryMono, fontSize = 9.sp, color = palette.textMuted)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.knvj.backupStagedPackage(pkg) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Rounded.Backup, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Cadangkan", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Backup list header
        item {
            Text(
                text = "DAFTAR CADANGAN TERSIMPAN (${knvj.backups.size})",
                fontFamily = TelemetryMono,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (knvj.backups.isEmpty()) {
            item {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(20.dp),
                    containerColor = palette.glassElevated,
                    opacityScale = 0.84f,
                    elevation = 2.dp
                ) {
                    Text(
                        text = "Belum ada cadangan tersimpan. Pindai folder game GTA V (${KnvjBackupStore.TARGET_PACKAGE}) atau cadangkan paket dari Staging di atas.",
                        fontSize = 11.5.sp,
                        color = palette.textMuted,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(knvj.backups, key = { it.id }) { rec ->
                KnvjBackupItemCard(
                    record = rec,
                    fmt = fmt,
                    onRestore = { viewModel.knvj.requestRestoreBackup(rec) },
                    onDelete = { viewModel.knvj.requestDeleteBackup(rec) }
                )
            }
        }
    }
}

@Composable
private fun KnvjVerifyReportCard(
    report: KnvjVerifyReport,
    totalStaged: Int,
    fmt: SimpleDateFormat
) {
    val palette = LocalTrainerPalette.current
    val healthy = report.corruptCount == 0 && report.stagedBrokenCount == 0 && report.missingCount == 0
    val tint = if (healthy) palette.success else palette.warning
    LiquidGlassPanel(
        shape = RoundedCornerShape(20.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.88f,
        elevation = 3.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    imageVector = if (healthy) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Hasil Audit Integritas (${fmt.format(Date(report.checkedAtMs))})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            }
            Text(
                text = "Identik: ${report.validCount} • Target berubah: ${report.modifiedCount} • Hilang: ${report.missingCount} • Rusak: ${report.corruptCount} • Staging valid: ${report.stagedValidCount}/$totalStaged",
                fontFamily = TelemetryMono,
                fontSize = 9.5.sp,
                color = palette.textSecondary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnvjTargetLayoutPanel(
    knvj: KnvjUiState,
    onRescanTarget: () -> Unit,
    onPickGameFolder: () -> Unit,
    onResetAutoTarget: () -> Unit,
    onBackupTargetFile: (KnvjTargetFileInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val report = knvj.targetReport
    val layoutTint = if (report.detected) palette.success else palette.warning

    LiquidGlassPanel(
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.88f,
        elevation = 3.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Target Engine Bawaan (Auto-Resolve)",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.titleSection
                    )
                    Text(
                        text = report.engineModeLabel,
                        fontFamily = TelemetryMono,
                        fontSize = 9.5.sp,
                        color = palette.accent
                    )
                }
                Surface(
                    color = layoutTint.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.8.dp, layoutTint.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = report.layout.label,
                        fontFamily = TelemetryMono,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = layoutTint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "Root: ${report.rootLabel}\n" +
                    "update.rpf (otomatis): ${report.activeUpdateRpfPath}\n" +
                    "dlcpacks: ${report.activeDlcPacksPath}" +
                    if (report.obbReadOnlyPresent) "\nOBB terdeteksi (read-only • dilindungi)" else "",
                fontFamily = TelemetryMono,
                fontSize = 9.5.sp,
                color = palette.textSecondary,
                lineHeight = 14.sp
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onRescanTarget, shape = RoundedCornerShape(10.dp), modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Pindai Otomatis", fontSize = 10.5.sp)
                }
                OutlinedButton(onClick = onPickGameFolder, shape = RoundedCornerShape(10.dp), modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Fallback SAF", fontSize = 10.5.sp)
                }
                if (knvj.safGameTreeUri.isNotBlank()) {
                    OutlinedButton(onClick = onResetAutoTarget, shape = RoundedCornerShape(10.dp), modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Kembali Auto", fontSize = 10.5.sp)
                    }
                }
            }

            if (report.targetFiles.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    report.targetFiles.forEach { file ->
                        val fTint = when {
                            file.isProtected -> palette.danger
                            file.exists -> palette.success
                            else -> palette.textMuted
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.glassRail.copy(alpha = 0.48f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                Text(
                                    text = if (file.exists) "${file.relativePath} • ${KnvjStorage.formatBytes(file.sizeBytes)}" else "${file.relativePath} • Tidak ada",
                                    fontFamily = TelemetryMono,
                                    fontSize = 9.sp,
                                    color = fTint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (file.exists && !file.isProtected) {
                                OutlinedButton(
                                    onClick = { onBackupTargetFile(file) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_backup_target_${file.id}")
                                ) {
                                    Text("Cadangkan", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                Text(
                                    text = if (file.isProtected) "Dilindungi" else "—",
                                    fontFamily = TelemetryMono,
                                    fontSize = 9.sp,
                                    color = fTint
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "Engine bawaan Simple memindai update.rpf secara otomatis di penyimpanan perangkat. Berikan izin penyimpanan atau ketuk Fallback SAF hanya jika Android membatasi akses folder game.",
                    fontSize = 10.5.sp,
                    color = palette.textMuted
                )
            }
        }
    }
}

@Composable
private fun KnvjBackupItemCard(
    record: KnvjBackupRecord,
    fmt: SimpleDateFormat,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    val statusTint = when (record.lastVerifiedStatus) {
        KnvjIntegrityStatus.IDENTICAL -> palette.success
        KnvjIntegrityStatus.TARGET_MODIFIED -> palette.warning
        KnvjIntegrityStatus.BACKUP_CORRUPT,
        KnvjIntegrityStatus.BACKUP_MISSING,
        KnvjIntegrityStatus.PROTECTED_BLOCKED -> palette.danger
        KnvjIntegrityStatus.TARGET_MISSING -> palette.warning
        KnvjIntegrityStatus.UNVERIFIED -> palette.textSecondary
    }
    val originTint = if (record.origin == KnvjBackupOrigin.GAME_TARGET) palette.accent else palette.textSecondary

    LiquidGlassPanel(
        shape = RoundedCornerShape(18.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.86f,
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = record.label,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = originTint.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.7.dp, originTint.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = record.origin.label,
                        fontFamily = TelemetryMono,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = originTint,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    color = statusTint.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.7.dp, statusTint.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = record.lastVerifiedStatus.label,
                        fontFamily = TelemetryMono,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusTint,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = "${KnvjStorage.formatBytes(record.sizeBytes)} • Dibuat ${fmt.format(Date(record.createdAtMs))}",
                fontFamily = TelemetryMono,
                fontSize = 9.sp,
                color = palette.textSecondary
            )
            Text(
                text = "Target: ${record.targetPathOrUri}",
                fontFamily = TelemetryMono,
                fontSize = 8.5.sp,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "SHA-256 Backup: ${record.backupSha256.take(28)}…",
                fontFamily = TelemetryMono,
                fontSize = 8.5.sp,
                color = palette.textMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onRestore,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, palette.accent.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("knvj_restore_btn_${record.id}")
                ) {
                    Icon(Icons.Rounded.Restore, null, tint = palette.accent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Restore", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                }
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, "Hapus cadangan", tint = palette.danger, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@Composable
private fun KnvjConfirmRestoreDialog(
    record: KnvjBackupRecord,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Restore, null, tint = palette.accent) },
        title = {
            Text(
                text = "Konfirmasi Restore Cadangan",
                fontFamily = DisplaySans,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleDisplay
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pulihkan \"${record.label}\" ke lokasi target? Sistem akan menyimpan snapshot pengaman sementara sebelum menimpa dan memverifikasi SHA-256 sesudahnya.",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
                Text(
                    text = "Target: ${record.targetPathOrUri}\nSHA-256 Cadangan:\n${record.backupSha256}",
                    fontFamily = TelemetryMono,
                    fontSize = 9.sp,
                    color = palette.textMuted,
                    lineHeight = 13.sp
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
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                modifier = Modifier.testTag("knvj_confirm_restore_btn")
            ) {
                Text("Pulihkan Sekarang", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun KnvjConfirmDeleteBackupDialog(
    record: KnvjBackupRecord,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.DeleteOutline, null, tint = palette.danger) },
        title = {
            Text(
                text = "Hapus File Cadangan?",
                fontFamily = DisplaySans,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleDisplay
            )
        },
        text = {
            Text(
                text = "Hapus file .bak \"${record.label}\" dari penyimpanan cadangan aplikasi? File game asli tidak akan disentuh.",
                fontSize = 12.sp,
                color = palette.textSecondary
            )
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
                modifier = Modifier.testTag("knvj_confirm_delete_backup_btn")
            ) {
                Text("Hapus Cadangan", fontWeight = FontWeight.Bold)
            }
        }
    )
}
