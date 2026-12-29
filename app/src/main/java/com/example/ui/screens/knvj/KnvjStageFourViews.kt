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
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Layers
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.knvj.KnvjCrashAnalysisReport
import com.example.data.knvj.KnvjCrashTriggerReport
import com.example.data.knvj.KnvjDiagnosticSeverity
import com.example.data.knvj.KnvjDlcStatusReport
import com.example.data.knvj.KnvjDlclistCleanupPreview
import com.example.data.knvj.KnvjHealthScanReport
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
fun KnvjMaintenanceSection(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickKnvjFile: (KnvjPickPurpose) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val fmt = SimpleDateFormat("dd/MM HH:mm:ss", Locale.US)

    knvj.dlclistCleanupPreview?.let { preview ->
        KnvjConfirmCleanupDlclistDialog(
            preview = preview,
            onDismiss = { viewModel.knvj.dismissCleanupDlclist() },
            onConfirm = { viewModel.knvj.confirmAndCleanupDlclist() }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        // Header & Stage 4 Actions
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
                        Icon(Icons.Rounded.HealthAndSafety, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Perawatan: DLC, Kesehatan & Crash Log",
                                fontFamily = DisplaySans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = "${knvj.targetReport.engineModeLabel} • Backup wajib sebelum ubah XML",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    KnvjStageStatusBanner(knvj)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { viewModel.knvj.runHealthScan() },
                            enabled = !knvj.busy,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_health_scan_btn")
                        ) {
                            Icon(Icons.Rounded.HealthAndSafety, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Health Scan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { viewModel.knvj.checkDlcStatus() },
                            enabled = !knvj.busy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_check_dlc_btn")
                        ) {
                            Icon(Icons.Rounded.Layers, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Status DLC", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.knvj.requestCleanupDlclist() },
                            enabled = !knvj.busy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_cleanup_dlclist_btn")
                        ) {
                            Icon(Icons.Rounded.CleaningServices, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bersihkan dlclist", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { viewModel.knvj.checkCrashTriggers() },
                            enabled = !knvj.busy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_check_crash_triggers_btn")
                        ) {
                            Icon(Icons.Rounded.BugReport, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pemicu Crash", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Health Scan Result Card
        knvj.healthScanReport?.let { report ->
            item {
                KnvjHealthScanCard(report = report, fmt = fmt)
            }
        }

        // DLC Status Report Card
        knvj.dlcStatusReport?.let { dlc ->
            item {
                KnvjDlcStatusCard(report = dlc, fmt = fmt)
            }
        }

        // Crash Triggers & Discovered Log Files Card
        knvj.crashTriggerReport?.let { triggerReport ->
            item {
                KnvjCrashTriggersCard(
                    report = triggerReport,
                    fmt = fmt,
                    onAnalyzeLogFile = { path -> viewModel.knvj.analyzeDiscoveredCrashLogFile(path) }
                )
            }
        }

        // Crash Log Analyzer Card (`analyze_crash_log`)
        item {
            KnvjCrashLogAnalyzerCard(
                knvj = knvj,
                onPickLogFile = { onPickKnvjFile(KnvjPickPurpose.CRASH_LOG) },
                onInputChanged = { viewModel.knvj.setCrashLogInput(it) },
                onAnalyzeText = { viewModel.knvj.analyzePastedCrashLog() }
            )
        }

        // Crash Analysis Result Card
        knvj.crashAnalysisReport?.let { analysis ->
            item {
                KnvjCrashAnalysisResultCard(report = analysis, fmt = fmt)
            }
        }
    }
}

@Composable
private fun severityColor(severity: KnvjDiagnosticSeverity): Color {
    val palette = LocalTrainerPalette.current
    return when (severity) {
        KnvjDiagnosticSeverity.OK -> palette.success
        KnvjDiagnosticSeverity.WARN -> palette.warning
        KnvjDiagnosticSeverity.CRITICAL -> palette.danger
    }
}

@Composable
private fun KnvjHealthScanCard(report: KnvjHealthScanReport, fmt: SimpleDateFormat) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.88f,
        elevation = 3.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Diagnostik Sistem (`health_scan`)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                Text(fmt.format(Date(report.scannedAtMs)), fontFamily = TelemetryMono, fontSize = 9.sp, color = palette.textMuted)
            }
            Text(
                text = "Sehat: ${report.okCount} • Perhatian: ${report.warnCount} • Masalah: ${report.criticalCount}",
                fontFamily = TelemetryMono,
                fontSize = 10.sp,
                color = palette.accent
            )
            report.checks.forEach { check ->
                val tint = severityColor(check.severity)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.glassRail.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = tint.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.7.dp, tint.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = check.severity.label,
                            fontFamily = TelemetryMono,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = tint,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(check.title, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                        Text(check.detail, fontFamily = TelemetryMono, fontSize = 9.5.sp, color = palette.textSecondary, lineHeight = 13.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun KnvjDlcStatusCard(report: KnvjDlcStatusReport, fmt: SimpleDateFormat) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.88f,
        elevation = 3.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Status DLC & dlclist.xml (`check_dlc_status`)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                Text(fmt.format(Date(report.checkedAtMs)), fontFamily = TelemetryMono, fontSize = 9.sp, color = palette.textMuted)
            }
            Text(
                text = report.note,
                fontFamily = TelemetryMono,
                fontSize = 9.5.sp,
                color = palette.textSecondary,
                lineHeight = 13.5.sp
            )
            Text(
                text = "Folder dlcpacks: ${report.dlcPacksDirLabel}\ndlclist.xml: ${report.dlclistPathLabel}",
                fontFamily = TelemetryMono,
                fontSize = 9.sp,
                color = palette.textMuted,
                lineHeight = 13.sp
            )
            if (report.entries.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    report.entries.take(18).forEach { entry ->
                        val tint = when (entry.status) {
                            "SYNCED" -> palette.success
                            "DUPLICATE" -> palette.danger
                            else -> palette.warning
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.glassRail.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = tint.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.7.dp, tint.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = entry.status,
                                    fontFamily = TelemetryMono,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tint,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("dlcpacks:/${entry.resName}/", fontFamily = TelemetryMono, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text(entry.detail, fontSize = 9.5.sp, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KnvjCrashTriggersCard(
    report: KnvjCrashTriggerReport,
    fmt: SimpleDateFormat,
    onAnalyzeLogFile: (String) -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.88f,
        elevation = 3.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Pemindaian Pemicu Crash (`check_crash_triggers`)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
                Text(fmt.format(Date(report.scannedAtMs)), fontFamily = TelemetryMono, fontSize = 9.sp, color = palette.textMuted)
            }
            Text(report.summary, fontFamily = TelemetryMono, fontSize = 9.5.sp, color = palette.textSecondary)

            report.findings.forEach { f ->
                val tint = severityColor(f.severity)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tint.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                        .padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("${f.severity.label} • ${f.title}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = tint)
                    Text(f.detail, fontSize = 10.sp, color = palette.textPrimary)
                    Text(f.path, fontFamily = TelemetryMono, fontSize = 8.5.sp, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            if (report.discoveredLogs.isNotEmpty()) {
                Text("File Log Ditemukan di Perangkat (${report.discoveredLogs.size}):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                report.discoveredLogs.forEach { log ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.glassRail.copy(alpha = 0.48f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Description, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text("${KnvjStorage.formatBytes(log.sizeBytes)} • ${log.path}", fontFamily = TelemetryMono, fontSize = 8.5.sp, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onAnalyzeLogFile(log.path) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Analisis", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KnvjCrashLogAnalyzerCard(
    knvj: KnvjUiState,
    onPickLogFile: () -> Unit,
    onInputChanged: (String) -> Unit,
    onAnalyzeText: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassPanel(
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.88f,
        elevation = 3.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Build, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                Text("Analisis Log Crash (`analyze_crash_log`)", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.titleSection)
            }
            Text(
                text = "Pilih file .log / .txt dari perangkat atau tempel potongan stacktrace / tombstone / error log untuk dideteksi penyebab pastinya.",
                fontSize = 10.5.sp,
                color = palette.textMuted
            )
            OutlinedTextField(
                value = knvj.crashLogInput,
                onValueChange = onInputChanged,
                label = { Text("Tempel log crash (opsional jika memilih file)", fontSize = 11.sp) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.glassBorderTop.copy(alpha = 0.25f)
                ),
                modifier = Modifier.fillMaxWidth().testTag("knvj_crash_log_input")
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = onAnalyzeText,
                    enabled = !knvj.busy,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_analyze_crash_text_btn")
                ) {
                    Text("Analisis Teks Log", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onPickLogFile,
                    enabled = !knvj.busy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_pick_crash_log_btn")
                ) {
                    Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pilih File .log / .txt", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun KnvjCrashAnalysisResultCard(report: KnvjCrashAnalysisReport, fmt: SimpleDateFormat) {
    val palette = LocalTrainerPalette.current
    val headerTint = severityColor(report.highestSeverity)
    LiquidGlassPanel(
        shape = RoundedCornerShape(22.dp),
        containerColor = palette.glassElevated,
        opacityScale = 0.90f,
        elevation = 4.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Hasil Analisis: ${report.sourceName}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = headerTint, modifier = Modifier.weight(1f))
                Text(fmt.format(Date(report.analyzedAtMs)), fontFamily = TelemetryMono, fontSize = 9.sp, color = palette.textMuted)
            }
            Text("${report.summary} (${report.charCount} karakter)", fontFamily = TelemetryMono, fontSize = 9.5.sp, color = palette.textSecondary)

            report.matches.forEach { m ->
                val tint = severityColor(m.severity)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tint.copy(alpha = 0.11f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("${m.code} • ${m.title}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = tint)
                    Text(m.recommendation, fontSize = 10.5.sp, color = palette.textPrimary, lineHeight = 14.5.sp)
                    m.matchedLines.forEach { line ->
                        Text(
                            text = "> ${line.trim()}",
                            fontFamily = TelemetryMono,
                            fontSize = 8.5.sp,
                            color = palette.textMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KnvjConfirmCleanupDlclistDialog(
    preview: KnvjDlclistCleanupPreview,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    LiquidGlassDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Warning, null, tint = palette.warning) },
        title = {
            Text(
                text = "Konfirmasi Bersihkan dlclist.xml",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = palette.titleDisplay
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Backup SHA-256 wajib dari dlclist.xml akan dibuat otomatis sebelum perubahan diterapkan:",
                    fontSize = 11.5.sp,
                    color = palette.textSecondary
                )
                if (preview.duplicateEntries.isNotEmpty()) {
                    Text(
                        text = "Duplikat (${preview.duplicateEntries.size}): ${preview.duplicateEntries.joinToString(", ")}",
                        fontFamily = TelemetryMono,
                        fontSize = 9.5.sp,
                        color = palette.danger
                    )
                }
                if (preview.orphanEntries.isNotEmpty()) {
                    Text(
                        text = "Entri yatim tanpa folder (${preview.orphanEntries.size}): ${preview.orphanEntries.joinToString(", ")}",
                        fontFamily = TelemetryMono,
                        fontSize = 9.5.sp,
                        color = palette.warning
                    )
                }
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
                colors = ButtonDefaults.buttonColors(containerColor = palette.warning, contentColor = Color(0xFF1A1200)),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Backup & Bersihkan", fontWeight = FontWeight.Bold)
            }
        }
    )
}
