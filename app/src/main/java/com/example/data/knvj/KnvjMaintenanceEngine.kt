package com.example.data.knvj

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.io.File
import java.security.MessageDigest
import java.util.Locale

enum class KnvjDiagnosticSeverity(val label: String) {
    OK("SEHAT"),
    WARN("PERHATIAN"),
    CRITICAL("MASALAH")
}

data class KnvjDlcEntryState(
    val resName: String,
    val status: String, // "SYNCED" | "UNREGISTERED" | "ORPHAN" | "DUPLICATE"
    val folderExists: Boolean,
    val hasDlcRpf: Boolean,
    val xmlCount: Int,
    val sizeBytes: Long,
    val detail: String
)

data class KnvjDlcStatusReport(
    val checkedAtMs: Long,
    val gameDetected: Boolean,
    val dlclistLooseFound: Boolean,
    val dlclistPathLabel: String,
    val dlcPacksDirLabel: String,
    val folderCount: Int,
    val xmlEntryCount: Int,
    val syncedCount: Int,
    val unregisteredCount: Int,
    val orphanCount: Int,
    val duplicateCount: Int,
    val entries: List<KnvjDlcEntryState>,
    val note: String
)

data class KnvjDlclistCleanupPreview(
    val canClean: Boolean,
    val reasonIfBlocked: String = "",
    val dlclistPathOrUri: String = "",
    val duplicateEntries: List<String> = emptyList(),
    val orphanEntries: List<String> = emptyList()
)

data class KnvjDlclistCleanupResult(
    val ok: Boolean,
    val code: String,
    val message: String,
    val removedDuplicates: Int = 0,
    val removedOrphans: Int = 0,
    val backupRecord: KnvjBackupRecord? = null
)

data class KnvjHealthCheckItem(
    val id: String,
    val title: String,
    val severity: KnvjDiagnosticSeverity,
    val detail: String
)

data class KnvjHealthScanReport(
    val scannedAtMs: Long,
    val okCount: Int,
    val warnCount: Int,
    val criticalCount: Int,
    val summary: String,
    val checks: List<KnvjHealthCheckItem>
)

data class KnvjCrashTriggerFinding(
    val id: String,
    val title: String,
    val severity: KnvjDiagnosticSeverity,
    val path: String,
    val detail: String
)

data class KnvjDiscoveredLog(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val lastModifiedMs: Long
)

data class KnvjCrashTriggerReport(
    val scannedAtMs: Long,
    val scannedFileCount: Int,
    val findings: List<KnvjCrashTriggerFinding>,
    val discoveredLogs: List<KnvjDiscoveredLog>,
    val summary: String
)

data class KnvjCrashHintMatch(
    val code: String,
    val title: String,
    val severity: KnvjDiagnosticSeverity,
    val recommendation: String,
    val matchedLines: List<String>
)

data class KnvjCrashAnalysisReport(
    val analyzedAtMs: Long,
    val sourceName: String,
    val lineCount: Int,
    val charCount: Int,
    val highestSeverity: KnvjDiagnosticSeverity,
    val matches: List<KnvjCrashHintMatch>,
    val summary: String
)

/**
 * KNVJ Mod Stage 4 Engine (Perawatan: `check_dlc_status`, `cleanup_dlclist`, `health_scan`,
 * `check_crash_triggers`, `analyze_crash_log`).
 *
 * Strictly uses real filesystem / SAF inspection, mandatory backup before modifying `dlclist.xml`,
 * and honest crash signature analysis with zero mock outcomes.
 */
object KnvjMaintenanceEngine {
    private val XML_DLC_ITEM_REGEX = Regex("<Item>\\s*dlcpacks:/([^/<\\s]+)/\\s*</Item>", RegexOption.IGNORE_CASE)

    fun checkDlcStatus(
        context: Context,
        targetReport: KnvjGameTargetReport,
        @Suppress("UNUSED_PARAMETER") installedMods: List<KnvjInstalledModRecord>
    ): KnvjDlcStatusReport {
        val now = System.currentTimeMillis()
        if (!targetReport.detected || targetReport.rootPathOrUri.isBlank()) {
            return KnvjDlcStatusReport(
                checkedAtMs = now,
                gameDetected = false,
                dlclistLooseFound = false,
                dlclistPathLabel = targetReport.dlclistPath,
                dlcPacksDirLabel = targetReport.activeDlcPacksPath,
                folderCount = 0,
                xmlEntryCount = 0,
                syncedCount = 0,
                unregisteredCount = 0,
                orphanCount = 0,
                duplicateCount = 0,
                entries = emptyList(),
                note = "Folder game ${KnvjBackupStore.TARGET_PACKAGE} belum terdeteksi. Berikan izin penyimpanan atau pilih fallback SAF."
            )
        }

        val folderInfos = scanDlcPackFolders(context, targetReport)
        val folderMap = folderInfos.associateBy { it.name.lowercase(Locale.US) }

        val xmlText = readLooseDlclistText(context, targetReport)
        val xmlFound = xmlText != null
        val xmlCounts = linkedMapOf<String, Int>()
        val xmlOriginalNames = linkedMapOf<String, String>()
        if (xmlText != null) {
            XML_DLC_ITEM_REGEX.findAll(xmlText).forEach { m ->
                val rawName = m.groupValues[1].trim()
                val key = rawName.lowercase(Locale.US)
                xmlOriginalNames.putIfAbsent(key, rawName)
                xmlCounts[key] = (xmlCounts[key] ?: 0) + 1
            }
        }

        val allKeys = (folderMap.keys + xmlCounts.keys).distinct()
        val entries = mutableListOf<KnvjDlcEntryState>()
        var synced = 0
        var unregistered = 0
        var orphan = 0
        var duplicate = 0

        for (key in allKeys) {
            val folder = folderMap[key]
            val count = xmlCounts[key] ?: 0
            val displayName = folder?.name ?: xmlOriginalNames[key] ?: key
            val status: String
            val detail: String

            when {
                count > 1 && folder != null -> {
                    status = "DUPLICATE"
                    duplicate++
                    detail = "Terdaftar $count× di dlclist.xml + folder dlcpacks ada"
                }
                count > 1 && folder == null -> {
                    status = "DUPLICATE"
                    duplicate++
                    detail = "Terdaftar $count× di dlclist.xml tanpa folder dlcpacks"
                }
                folder != null && count == 1 -> {
                    status = "SYNCED"
                    synced++
                    detail = if (folder.hasDlcRpf) {
                        "Tersinkron (${KnvjStorage.formatBytes(folder.dlcRpfBytes)})"
                    } else {
                        "Terdaftar di XML namun dlc.rpf tidak ditemukan di folder"
                    }
                }
                folder != null && count == 0 -> {
                    status = "UNREGISTERED"
                    unregistered++
                    detail = if (xmlFound) {
                        "Folder ada di dlcpacks (${KnvjStorage.formatBytes(folder.dlcRpfBytes)}) namun belum masuk dlclist.xml"
                    } else {
                        "Folder ada (${KnvjStorage.formatBytes(folder.dlcRpfBytes)}); dlclist.xml berada di dalam update.rpf"
                    }
                }
                else -> {
                    status = "ORPHAN"
                    orphan++
                    detail = "Tercatat di dlclist.xml tetapi folder dlcpacks/$displayName tidak ada di disk"
                }
            }

            entries.add(
                KnvjDlcEntryState(
                    resName = displayName,
                    status = status,
                    folderExists = folder != null,
                    hasDlcRpf = folder?.hasDlcRpf ?: false,
                    xmlCount = count,
                    sizeBytes = folder?.dlcRpfBytes ?: 0L,
                    detail = detail
                )
            )
        }

        val sorted = entries.sortedWith(compareBy<KnvjDlcEntryState> {
            when (it.status) {
                "DUPLICATE" -> 0
                "ORPHAN" -> 1
                "UNREGISTERED" -> 2
                else -> 3
            }
        }.thenBy { it.resName })

        val note = buildString {
            append("${folderInfos.size} folder dlcpacks • ")
            if (xmlFound) {
                append("${xmlCounts.values.sum()} entri dlclist.xml • ")
                append("$synced sinkron, $unregistered belum terdaftar, $orphan yatim, $duplicate duplikat.")
            } else {
                append("dlclist.xml longgar tidak ditemukan (masih di dalam update.rpf biner).")
            }
        }

        return KnvjDlcStatusReport(
            checkedAtMs = now,
            gameDetected = true,
            dlclistLooseFound = xmlFound,
            dlclistPathLabel = targetReport.dlclistPath,
            dlcPacksDirLabel = targetReport.activeDlcPacksPath,
            folderCount = folderInfos.size,
            xmlEntryCount = xmlCounts.values.sum(),
            syncedCount = synced,
            unregisteredCount = unregistered,
            orphanCount = orphan,
            duplicateCount = duplicate,
            entries = sorted,
            note = note
        )
    }

    fun previewDlclistCleanup(
        context: Context,
        targetReport: KnvjGameTargetReport
    ): KnvjDlclistCleanupPreview {
        if (!targetReport.detected) {
            return KnvjDlclistCleanupPreview(
                canClean = false,
                reasonIfBlocked = "Folder game GTA V belum terdeteksi."
            )
        }
        if (KnvjBackupStore.isProtectedPath(targetReport.resolvedDlclistPathOrUri)) {
            return KnvjDlclistCleanupPreview(
                canClean = false,
                reasonIfBlocked = "Jalur dlclist.xml termasuk area terlindungi Archives/obb."
            )
        }
        val xmlText = readLooseDlclistText(context, targetReport)
            ?: return KnvjDlclistCleanupPreview(
                canClean = false,
                reasonIfBlocked = "dlclist.xml longgar tidak ditemukan di disk/SAF (update.rpf ditangani otomatis oleh Engine Bawaan Simple tanpa bongkar biner manual)."
            )

        val folders = scanDlcPackFolders(context, targetReport).map { it.name.lowercase(Locale.US) }.toSet()
        val seen = mutableSetOf<String>()
        val dupes = mutableListOf<String>()
        val orphans = mutableListOf<String>()

        XML_DLC_ITEM_REGEX.findAll(xmlText).forEach { m ->
            val name = m.groupValues[1].trim()
            val key = name.lowercase(Locale.US)
            if (!seen.add(key)) {
                dupes.add(name)
            } else if (!folders.contains(key)) {
                orphans.add(name)
            }
        }

        if (dupes.isEmpty() && orphans.isEmpty()) {
            return KnvjDlclistCleanupPreview(
                canClean = false,
                reasonIfBlocked = "dlclist.xml sudah bersih (0 duplikat & 0 entri yatim).",
                dlclistPathOrUri = targetReport.resolvedDlclistPathOrUri
            )
        }

        return KnvjDlclistCleanupPreview(
            canClean = true,
            dlclistPathOrUri = targetReport.resolvedDlclistPathOrUri,
            duplicateEntries = dupes.distinct(),
            orphanEntries = orphans.distinct()
        )
    }

    fun cleanupDlclist(
        context: Context,
        targetReport: KnvjGameTargetReport,
        confirmed: Boolean
    ): KnvjDlclistCleanupResult {
        if (!confirmed) {
            return KnvjDlclistCleanupResult(false, "ERR_CONFIRMATION_REQUIRED", "Konfirmasi eksplisit wajib sebelum membersihkan dlclist.xml.")
        }
        if (KnvjBackupStore.isProtectedPath(targetReport.resolvedDlclistPathOrUri)) {
            return KnvjDlclistCleanupResult(false, "ERR_ARCHIVES_PROTECTED", "Operasi diblokir: area sensitif Archives/obb dilindungi.")
        }
        val dlclistPath = targetReport.resolvedDlclistPathOrUri
        val currentText = readLooseDlclistText(context, targetReport)
        if (!targetReport.resolvedDlclistExists || dlclistPath.isBlank() || currentText == null) {
            return KnvjDlclistCleanupResult(
                ok = false,
                code = "ERR_DLCLIST_NOT_LOOSE",
                message = "dlclist.xml longgar tidak tersedia di disk/SAF; Engine Bawaan Simple menjaga keutuhan biner update.rpf asli."
            )
        }

        // Mandatory backup before modifying dlclist.xml
        val bakRes = KnvjBackupStore.createBackupFromTargetFile(
            context = context,
            target = KnvjTargetFileInfo(
                id = "dlclist_cleanup",
                label = "dlclist.xml (pre-cleanup)",
                relativePath = targetReport.dlclistPath,
                resolvedPathOrUri = dlclistPath,
                isSafUri = targetReport.resolvedDlclistIsSaf,
                exists = true,
                sizeBytes = currentText.toByteArray().size.toLong(),
                isProtected = false
            )
        )
        if (!bakRes.ok || bakRes.data == null) {
            return KnvjDlclistCleanupResult(
                ok = false,
                code = "ERR_PRE_BACKUP_FAILED",
                message = "Pembersihan dibatalkan karena backup dlclist.xml gagal: ${bakRes.message}"
            )
        }

        val folders = scanDlcPackFolders(context, targetReport).map { it.name.lowercase(Locale.US) }.toSet()
        val seen = mutableSetOf<String>()
        var removedDuplicates = 0
        var removedOrphans = 0

        val cleanedLines = currentText.lines().filter { line ->
            val match = XML_DLC_ITEM_REGEX.find(line)
            if (match == null) {
                true
            } else {
                val key = match.groupValues[1].trim().lowercase(Locale.US)
                if (!seen.add(key)) {
                    removedDuplicates++
                    false
                } else if (!folders.contains(key)) {
                    removedOrphans++
                    false
                } else {
                    true
                }
            }
        }

        if (removedDuplicates == 0 && removedOrphans == 0) {
            return KnvjDlclistCleanupResult(
                ok = true,
                code = "DLCLIST_ALREADY_CLEAN",
                message = "dlclist.xml sudah bersih (0 duplikat, 0 entri yatim). Backup tetap disimpan.",
                backupRecord = bakRes.data
            )
        }

        val updatedText = cleanedLines.joinToString("\n")
        val expectedSha = sha256String(updatedText)
        val writeOk = writeLooseDlclistText(context, targetReport, updatedText)
        val readBack = if (writeOk) readLooseDlclistText(context, targetReport) else null
        if (!writeOk || readBack == null || sha256String(readBack) != expectedSha) {
            KnvjBackupStore.restoreBackup(context, bakRes.data, confirmed = true)
            return KnvjDlclistCleanupResult(
                ok = false,
                code = "ERR_DLCLIST_WRITE_ROLLBACK",
                message = "Penulisan dlclist.xml gagal diverifikasi — rollback otomatis dijalankan.",
                backupRecord = bakRes.data
            )
        }

        return KnvjDlclistCleanupResult(
            ok = true,
            code = "DLCLIST_CLEANED",
            message = "dlclist.xml dibersihkan: $removedDuplicates duplikat & $removedOrphans entri yatim dihapus (backup tersimpan).",
            removedDuplicates = removedDuplicates,
            removedOrphans = removedOrphans,
            backupRecord = bakRes.data
        )
    }

    fun runHealthScan(
        context: Context,
        targetReport: KnvjGameTargetReport,
        backups: List<KnvjBackupRecord>,
        stagedPackages: List<KnvjStagedPackage>,
        dlcReport: KnvjDlcStatusReport
    ): KnvjHealthScanReport {
        val now = System.currentTimeMillis()
        val checks = mutableListOf<KnvjHealthCheckItem>()

        // 1. Storage Permission
        val hasPerm = KnvjStorage.hasStoragePermission(context)
        checks.add(
            KnvjHealthCheckItem(
                id = "storage_perm",
                title = "Izin Penyimpanan Android",
                severity = if (hasPerm) KnvjDiagnosticSeverity.OK else KnvjDiagnosticSeverity.WARN,
                detail = if (hasPerm) {
                    "Akses penyimpanan penuh aktif untuk pemindaian langsung."
                } else {
                    "Izin penyimpanan penuh belum aktif (gunakan tombol Izinkan atau fallback SAF)."
                }
            )
        )

        // 2. Built-in update.rpf engine resolution
        val rpfSev = when {
            targetReport.detected && targetReport.resolvedUpdateRpfExists -> KnvjDiagnosticSeverity.OK
            targetReport.detected -> KnvjDiagnosticSeverity.WARN
            else -> KnvjDiagnosticSeverity.CRITICAL
        }
        checks.add(
            KnvjHealthCheckItem(
                id = "builtin_rpf_engine",
                title = "Engine Bawaan & update.rpf Otomatis",
                severity = rpfSev,
                detail = when {
                    targetReport.detected && targetReport.resolvedUpdateRpfExists ->
                        "${targetReport.engineModeLabel} -> ${targetReport.activeUpdateRpfPath}"
                    targetReport.detected ->
                        "Folder game ditemukan (${targetReport.layout.label}), tetapi file update.rpf belum ada di jalur target."
                    else ->
                        "Folder data ${KnvjBackupStore.TARGET_PACKAGE} belum ditemukan. Berikan izin penyimpanan atau pilih fallback SAF."
                }
            )
        )

        // 3. Protected areas guard
        checks.add(
            KnvjHealthCheckItem(
                id = "protected_guard",
                title = "Proteksi Archives & OBB",
                severity = KnvjDiagnosticSeverity.OK,
                detail = if (targetReport.obbReadOnlyPresent) {
                    "Android/obb terdeteksi (mode read-only) • Penulisan ke Archives/ dan obb/ diblokir penuh."
                } else {
                    "Penulisan ke Archives/ dan obb/ diblokir penuh oleh engine keamanan."
                }
            )
        )

        // 4. Backup integrity spot check
        val corruptBackups = backups.count { rec ->
            val f = File(rec.backupFilePath)
            !f.exists() || !f.isFile || KnvjBackupStore.computeFileSha256(f) != rec.backupSha256
        }
        val bakSev = when {
            backups.isEmpty() -> KnvjDiagnosticSeverity.WARN
            corruptBackups > 0 -> KnvjDiagnosticSeverity.CRITICAL
            else -> KnvjDiagnosticSeverity.OK
        }
        checks.add(
            KnvjHealthCheckItem(
                id = "backups_health",
                title = "Kesehatan Cadangan (.bak + SHA-256)",
                severity = bakSev,
                detail = when {
                    backups.isEmpty() -> "Belum ada file cadangan .bak. Buat cadangan di tab Cadangan sebelum modifikasi."
                    corruptBackups > 0 -> "$corruptBackups dari ${backups.size} cadangan .bak hilang atau SHA-256 berubah."
                    else -> "Semua ${backups.size} cadangan .bak utuh & cocok dengan SHA-256."
                }
            )
        )

        // 5. Staging files check
        val missingStaged = stagedPackages.count { !File(it.stagedPath).exists() }
        checks.add(
            KnvjHealthCheckItem(
                id = "staging_health",
                title = "Integritas Staging Mod",
                severity = if (missingStaged > 0) KnvjDiagnosticSeverity.WARN else KnvjDiagnosticSeverity.OK,
                detail = if (missingStaged > 0) {
                    "$missingStaged file staging hilang dari penyimpanan privat aplikasi."
                } else {
                    "${stagedPackages.size} paket staging siap digunakan."
                }
            )
        )

        // 6. DLC sync check
        val dlcSev = when {
            !dlcReport.gameDetected -> KnvjDiagnosticSeverity.WARN
            dlcReport.duplicateCount > 0 || dlcReport.orphanCount > 0 -> KnvjDiagnosticSeverity.CRITICAL
            dlcReport.unregisteredCount > 0 && dlcReport.dlclistLooseFound -> KnvjDiagnosticSeverity.WARN
            else -> KnvjDiagnosticSeverity.OK
        }
        checks.add(
            KnvjHealthCheckItem(
                id = "dlc_sync",
                title = "Sinkronisasi dlcpacks & dlclist.xml",
                severity = dlcSev,
                detail = dlcReport.note
            )
        )

        val okCount = checks.count { it.severity == KnvjDiagnosticSeverity.OK }
        val warnCount = checks.count { it.severity == KnvjDiagnosticSeverity.WARN }
        val critCount = checks.count { it.severity == KnvjDiagnosticSeverity.CRITICAL }
        val summary = "Health Scan: $okCount sehat • $warnCount perhatian • $critCount masalah"

        return KnvjHealthScanReport(
            scannedAtMs = now,
            okCount = okCount,
            warnCount = warnCount,
            criticalCount = critCount,
            summary = summary,
            checks = checks
        )
    }

    fun checkCrashTriggers(
        context: Context,
        targetReport: KnvjGameTargetReport,
        dlcReport: KnvjDlcStatusReport,
        backups: List<KnvjBackupRecord>
    ): KnvjCrashTriggerReport {
        val now = System.currentTimeMillis()
        val findings = mutableListOf<KnvjCrashTriggerFinding>()
        var scannedFiles = 0

        if (dlcReport.duplicateCount > 0) {
            findings.add(
                KnvjCrashTriggerFinding(
                    id = "dup_dlclist",
                    title = "Entri Duplikat dlclist.xml (${dlcReport.duplicateCount})",
                    severity = KnvjDiagnosticSeverity.CRITICAL,
                    path = dlcReport.dlclistPathLabel,
                    detail = "Entri dlcpacks:/ yang tercatat lebih dari sekali memicu konflik/crash saat inisialisasi DLC. Gunakan Bersihkan dlclist.xml."
                )
            )
        }
        if (dlcReport.orphanCount > 0) {
            findings.add(
                KnvjCrashTriggerFinding(
                    id = "orphan_dlclist",
                    title = "Entri DLC Yatim di dlclist.xml (${dlcReport.orphanCount})",
                    severity = KnvjDiagnosticSeverity.WARN,
                    path = dlcReport.dlclistPathLabel,
                    detail = "dlclist.xml menunjuk ke folder dlcpacks yang tidak ada di disk."
                )
            )
        }
        if (targetReport.detected && !targetReport.resolvedUpdateRpfExists) {
            findings.add(
                KnvjCrashTriggerFinding(
                    id = "missing_update_rpf",
                    title = "update.rpf Tidak Ditemukan di Layout Aktif",
                    severity = KnvjDiagnosticSeverity.CRITICAL,
                    path = targetReport.activeUpdateRpfPath,
                    detail = "Engine otomatis tidak menemukan update.rpf pada layout ${targetReport.layout.label}."
                )
            )
        }

        // Check backup corruption
        backups.forEach { b ->
            val f = File(b.backupFilePath)
            if (!f.exists() || KnvjBackupStore.computeFileSha256(f) != b.backupSha256) {
                findings.add(
                    KnvjCrashTriggerFinding(
                        id = "broken_bak_${b.id}",
                        title = "File Backup .bak Rusak/Hilang",
                        severity = KnvjDiagnosticSeverity.WARN,
                        path = b.backupFilePath,
                        detail = "Cadangan ${b.label} gagal verifikasi SHA-256."
                    )
                )
            }
        }

        // Scan game directories for 0-byte critical assets or oversized mobile YTDs
        if (targetReport.detected && targetReport.sourceKind == "auto_storage") {
            val rootDir = File(targetReport.rootPathOrUri)
            val dirsToScan = listOf(
                File(rootDir, "mods/update/android/dlcpacks"),
                File(rootDir, "update/android/dlcpacks"),
                File(rootDir, "mods/update/common/data"),
                File(rootDir, "update/common/data"),
                File(rootDir, "common/data")
            ).filter { it.exists() && it.isDirectory && it.canRead() }

            for (scanDir in dirsToScan) {
                val stack = ArrayDeque<File>()
                stack.add(scanDir)
                while (stack.isNotEmpty() && scannedFiles < 800) {
                    val cur = stack.removeFirst()
                    if (KnvjBackupStore.isProtectedPath(cur.absolutePath)) continue
                    val children = cur.listFiles() ?: continue
                    for (child in children) {
                        if (scannedFiles >= 800) break
                        if (child.isDirectory) {
                            stack.add(child)
                        } else if (child.isFile) {
                            scannedFiles++
                            val low = child.name.lowercase(Locale.US)
                            val size = child.length()
                            val isAsset = low.endsWith(".rpf") || low.endsWith(".yft") ||
                                low.endsWith(".ytd") || low.endsWith(".meta") || low.endsWith(".xml")
                            if (isAsset && size == 0L) {
                                findings.add(
                                    KnvjCrashTriggerFinding(
                                        id = "zero_${child.absolutePath.hashCode()}",
                                        title = "File Aset 0 Byte (Korup)",
                                        severity = KnvjDiagnosticSeverity.CRITICAL,
                                        path = child.absolutePath,
                                        detail = "${child.name} berukuran 0 byte — penyebab utama crash Rage saat memuat."
                                    )
                                )
                            } else if (low.endsWith(".ytd") && size > 24L * 1024L * 1024L) {
                                findings.add(
                                    KnvjCrashTriggerFinding(
                                        id = "big_ytd_${child.absolutePath.hashCode()}",
                                        title = "Tekstur .ytd Terlalu Besar (>24 MiB)",
                                        severity = KnvjDiagnosticSeverity.WARN,
                                        path = child.absolutePath,
                                        detail = "${child.name} (${KnvjStorage.formatBytes(size)}) berisiko memicu OutOfMemory di Android."
                                    )
                                )
                            }
                        }
                    }
                }
            }
        } else if (targetReport.detected && targetReport.sourceKind == "saf_tree") {
            val dlcFolders = scanDlcPackFolders(context, targetReport)
            dlcFolders.forEach { folder ->
                scannedFiles++
                if (!folder.hasDlcRpf || folder.dlcRpfBytes == 0L) {
                    findings.add(
                        KnvjCrashTriggerFinding(
                            id = "saf_dlc_zero_${folder.name}",
                            title = if (!folder.hasDlcRpf) "Folder DLC Tanpa dlc.rpf" else "dlc.rpf 0 Byte",
                            severity = KnvjDiagnosticSeverity.WARN,
                            path = "${targetReport.activeDlcPacksPath}/${folder.name}",
                            detail = if (!folder.hasDlcRpf) {
                                "Folder dlcpacks/${folder.name} tidak berisi dlc.rpf."
                            } else {
                                "dlc.rpf di ${folder.name} berukuran 0 byte."
                            }
                        )
                    )
                }
            }
        }

        val discoveredLogs = discoverCrashLogs(context, targetReport)
        val summary = if (findings.isEmpty()) {
            "Tidak ditemukan pemicu crash umum pada $scannedFiles file terpindai (${discoveredLogs.size} file log ditemukan)."
        } else {
            "${findings.size} potensi pemicu crash terdeteksi ($scannedFiles file terpindai, ${discoveredLogs.size} file log ditemukan)."
        }

        return KnvjCrashTriggerReport(
            scannedAtMs = now,
            scannedFileCount = scannedFiles,
            findings = findings,
            discoveredLogs = discoveredLogs,
            summary = summary
        )
    }

    fun readCrashLogFromUri(context: Context, uri: Uri): KnvjStageResult<Pair<String, String>> {
        return runCatching {
            val name = queryUriDisplayName(context, uri) ?: (uri.lastPathSegment ?: "crash.log")
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                val buf = CharArray(256 * 1024)
                val read = reader.read(buf)
                if (read > 0) String(buf, 0, read) else ""
            } ?: return KnvjStageResult(false, "ERR_LOG_UNREADABLE", "Gagal membaca file log dari pemilih sistem.")

            if (text.isBlank()) {
                return KnvjStageResult(false, "ERR_LOG_EMPTY", "File log kosong (0 karakter): $name")
            }
            KnvjStageResult(true, "LOG_LOADED", "Log dimuat: $name", name to text)
        }.getOrElse { err ->
            KnvjStageResult(false, "ERR_LOG_IO", "Gagal membuka file log: ${err.message ?: "unknown"}")
        }
    }

    fun readCrashLogFromFile(path: String): KnvjStageResult<Pair<String, String>> {
        val f = File(path)
        if (!f.exists() || !f.isFile || !f.canRead()) {
            return KnvjStageResult(false, "ERR_LOG_MISSING", "File log tidak ditemukan atau tidak bisa dibaca: $path")
        }
        return runCatching {
            val text = f.bufferedReader().use { reader ->
                val buf = CharArray(256 * 1024)
                val read = reader.read(buf)
                if (read > 0) String(buf, 0, read) else ""
            }
            if (text.isBlank()) {
                return KnvjStageResult(false, "ERR_LOG_EMPTY", "File log kosong: ${f.name}")
            }
            KnvjStageResult(true, "LOG_LOADED", "Log dibaca: ${f.name}", f.name to text)
        }.getOrElse { err ->
            KnvjStageResult(false, "ERR_LOG_IO", "Gagal membaca log: ${err.message ?: "unknown"}")
        }
    }

    fun analyzeCrashLog(rawText: String, sourceName: String): KnvjCrashAnalysisReport {
        val now = System.currentTimeMillis()
        val lines = rawText.lines()
        val matches = mutableListOf<KnvjCrashHintMatch>()

        fun collectLines(vararg tokens: String): List<String> {
            return lines.filter { line ->
                val low = line.lowercase(Locale.US)
                tokens.any { low.contains(it) }
            }.take(4)
        }

        // 1. Native crash / SIGSEGV / SIGABRT
        val sigLines = collectLines("sigsegv", "sigabrt", "fatal signal", "segv_maperr", "backtrace:", "tombstone")
        if (sigLines.isNotEmpty()) {
            matches.add(
                KnvjCrashHintMatch(
                    code = "SIG_NATIVE_FAULT",
                    title = "Crash Native ARM64 (SIGSEGV / SIGABRT)",
                    severity = KnvjDiagnosticSeverity.CRITICAL,
                    recommendation = "Terjadi akses memori ilegal atau abort pada library native. Periksa kecocokan versi data (1.61.1 vs 1.73.0), file .yft/.rpf korup, atau plugin SHV yang tidak kompatibel.",
                    matchedLines = sigLines
                )
            )
        }

        // 2. Game version / engine lib mismatch
        val libLines = collectLines("libgtav.so", "libgt61.so", "libd4trainer", "libd4bodyguard", "scripthookv", ".so")
        if (libLines.isNotEmpty()) {
            matches.add(
                KnvjCrashHintMatch(
                    code = "SIG_ENGINE_OR_PLUGIN",
                    title = "Jejak Engine / Plugin Native Terlibat",
                    severity = KnvjDiagnosticSeverity.WARN,
                    recommendation = "Pastikan versi launcher (1.61.1 libgt61.so vs 1.73.0 libgtav.so) sesuai dengan data game di perangkat dan nonaktifkan plugin SHV sementara untuk mengisolasi penyebab.",
                    matchedLines = libLines
                )
            )
        }

        // 3. OOM / Pool limit / gameconfig
        val memLines = collectLines("outofmemory", "err_mem_", "pool", "gameconfig", "allocation failed", "texture")
        if (memLines.isNotEmpty()) {
            matches.add(
                KnvjCrashHintMatch(
                    code = "SIG_MEMORY_OR_POOL",
                    title = "Batas Memori / Pool GTA V Tercapai",
                    severity = KnvjDiagnosticSeverity.CRITICAL,
                    recommendation = "Kurangi tekstur .ytd berukuran besar (>24 MiB), kurangi jumlah add-on DLC aktif bersamaan, atau pastikan gameconfig sesuai dengan batas pool add-on.",
                    matchedLines = memLines
                )
            )
        }

        // 4. RPF / DLC / Meta XML error
        val rpfXmlLines = collectLines("rpf", "dlcpacks", "dlclist", "vehicles.meta", "handling.meta", "xml", "parse")
        if (rpfXmlLines.isNotEmpty()) {
            matches.add(
                KnvjCrashHintMatch(
                    code = "SIG_RPF_OR_META",
                    title = "Kesalahan Arsip RPF / XML / Meta",
                    severity = KnvjDiagnosticSeverity.WARN,
                    recommendation = "Jalankan Cek Status DLC dan Bersihkan dlclist.xml di tab Perawatan, lalu pulihkan file .meta / dlc.rpf dari tab Cadangan jika ada mod baru yang memicu crash.",
                    matchedLines = rpfXmlLines
                )
            )
        }

        // 5. Storage / Permission denied
        val permLines = collectLines("enoent", "eacces", "permission denied", "no such file", "scoped storage")
        if (permLines.isNotEmpty()) {
            matches.add(
                KnvjCrashHintMatch(
                    code = "SIG_STORAGE_ACCESS",
                    title = "File Tidak Ditemukan atau Izin Ditolak",
                    severity = KnvjDiagnosticSeverity.WARN,
                    recommendation = "Pastikan izin penyimpanan Android aktif dan jalur game terdeteksi dengan benar oleh engine bawaan Simple.",
                    matchedLines = permLines
                )
            )
        }

        val highest = when {
            matches.any { it.severity == KnvjDiagnosticSeverity.CRITICAL } -> KnvjDiagnosticSeverity.CRITICAL
            matches.any { it.severity == KnvjDiagnosticSeverity.WARN } -> KnvjDiagnosticSeverity.WARN
            else -> KnvjDiagnosticSeverity.OK
        }

        val summary = if (matches.isEmpty()) {
            "Dibaca ${lines.size} baris dari $sourceName: tidak ditemukan pola crash GTA V/Android yang dikenal."
        } else {
            "Terdeteksi ${matches.size} indikasi crash pada $sourceName (${lines.size} baris)."
        }

        return KnvjCrashAnalysisReport(
            analyzedAtMs = now,
            sourceName = sourceName,
            lineCount = lines.size,
            charCount = rawText.length,
            highestSeverity = highest,
            matches = matches,
            summary = summary
        )
    }

    private data class DlcFolderScan(
        val name: String,
        val hasDlcRpf: Boolean,
        val dlcRpfBytes: Long
    )

    private fun scanDlcPackFolders(context: Context, targetReport: KnvjGameTargetReport): List<DlcFolderScan> {
        if (!targetReport.detected || targetReport.rootPathOrUri.isBlank()) return emptyList()
        if (targetReport.sourceKind != "saf_tree") {
            val root = File(targetReport.rootPathOrUri)
            val dlcDir = listOf(
                File(root, "mods/update/android/dlcpacks"),
                File(root, "update/android/dlcpacks")
            ).firstOrNull { it.exists() && it.isDirectory && it.canRead() }
                ?: return emptyList()
            return dlcDir.listFiles()
                ?.filter { it.isDirectory }
                ?.sortedBy { it.name.lowercase(Locale.US) }
                ?.map { sub ->
                    val rpf = File(sub, "dlc.rpf")
                    DlcFolderScan(
                        name = sub.name,
                        hasDlcRpf = rpf.exists() && rpf.isFile,
                        dlcRpfBytes = if (rpf.exists() && rpf.isFile) rpf.length() else 0L
                    )
                }
                ?: emptyList()
        } else {
            val treeUri = Uri.parse(targetReport.rootPathOrUri)
            val dlcSegs = if (targetReport.layout == KnvjTargetLayout.DIRECT_UPDATE) {
                listOf("update", "android", "dlcpacks")
            } else {
                listOf("mods", "update", "android", "dlcpacks")
            }
            val dlcDirUri = findSafPathUri(context, treeUri, dlcSegs) ?: return emptyList()
            val dlcDocId = DocumentsContract.getDocumentId(dlcDirUri)
            return listSafChildren(context, treeUri, dlcDocId)
                .filter { it.isDir }
                .sortedBy { it.name.lowercase(Locale.US) }
                .map { sub ->
                    val children = listSafChildren(context, treeUri, sub.docId)
                    val rpf = children.firstOrNull { !it.isDir && it.name.equals("dlc.rpf", ignoreCase = true) }
                    DlcFolderScan(
                        name = sub.name,
                        hasDlcRpf = rpf != null,
                        dlcRpfBytes = rpf?.size ?: 0L
                    )
                }
        }
    }

    private fun readLooseDlclistText(context: Context, targetReport: KnvjGameTargetReport): String? {
        val path = targetReport.resolvedDlclistPathOrUri
        if (!targetReport.resolvedDlclistExists || path.isBlank()) return null
        return runCatching {
            if (targetReport.resolvedDlclistIsSaf) {
                context.contentResolver.openInputStream(Uri.parse(path))?.bufferedReader()?.use { it.readText() }
            } else {
                val f = File(path)
                if (f.exists() && f.isFile && f.canRead()) f.readText() else null
            }
        }.getOrNull()
    }

    private fun writeLooseDlclistText(context: Context, targetReport: KnvjGameTargetReport, content: String): Boolean {
        val path = targetReport.resolvedDlclistPathOrUri
        if (path.isBlank()) return false
        return runCatching {
            if (targetReport.resolvedDlclistIsSaf) {
                context.contentResolver.openOutputStream(Uri.parse(path), "wt")?.bufferedWriter()?.use {
                    it.write(content)
                    it.flush()
                } ?: return false
                true
            } else {
                val f = File(path)
                f.writeText(content)
                true
            }
        }.getOrDefault(false)
    }

    private fun discoverCrashLogs(context: Context, targetReport: KnvjGameTargetReport): List<KnvjDiscoveredLog> {
        val roots = linkedSetOf<File>()
        if (targetReport.detected && targetReport.sourceKind == "auto_storage") {
            val gameDir = File(targetReport.rootPathOrUri)
            roots.add(gameDir)
            gameDir.parentFile?.let { roots.add(it) }
        }
        listOf(
            "/storage/emulated/0/GTA V/${KnvjBackupStore.TARGET_PACKAGE}/files",
            "/storage/emulated/0/Android/data/${KnvjBackupStore.TARGET_PACKAGE}/files",
            "/storage/emulated/0/GTA V/com.d4trainer.plus/files"
        ).forEach { roots.add(File(it)) }
        roots.add(context.filesDir)
        context.getExternalFilesDir(null)?.let { roots.add(it) }

        val logs = linkedMapOf<String, KnvjDiscoveredLog>()
        for (root in roots) {
            if (!root.exists() || !root.isDirectory || !root.canRead()) continue
            val candidates = mutableListOf<File>()
            root.listFiles()?.forEach { f ->
                if (f.isFile) {
                    candidates.add(f)
                } else if (f.isDirectory && f.name.equals("logs", ignoreCase = true)) {
                    f.listFiles()?.filter { it.isFile }?.let { candidates.addAll(it) }
                }
            }
            candidates.forEach { file ->
                val low = file.name.lowercase(Locale.US)
                val isLog = low.endsWith(".log") ||
                    (low.endsWith(".txt") && (low.contains("crash") || low.contains("log") || low.contains("d4trainer") || low.contains("gtav")))
                if (isLog && !low.startsWith("knvj_")) {
                    logs.putIfAbsent(
                        file.absolutePath,
                        KnvjDiscoveredLog(
                            name = file.name,
                            path = file.absolutePath,
                            sizeBytes = file.length(),
                            lastModifiedMs = file.lastModified()
                        )
                    )
                }
            }
        }
        return logs.values.sortedByDescending { it.lastModifiedMs }.take(15)
    }

    private fun queryUriDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    private fun sha256String(text: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }

    private data class SafChild(val docId: String, val name: String, val isDir: Boolean, val size: Long, val uri: Uri)

    private fun listSafChildren(context: Context, treeUri: Uri, parentDocId: String): List<SafChild> {
        val out = mutableListOf<SafChild>()
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        runCatching {
            context.contentResolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_SIZE
                ),
                null,
                null,
                null
            )?.use { c ->
                while (c.moveToNext()) {
                    val id = c.getString(0) ?: continue
                    val name = c.getString(1) ?: continue
                    val mime = c.getString(2) ?: ""
                    val size = c.getLong(3)
                    out.add(
                        SafChild(
                            docId = id,
                            name = name,
                            isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR,
                            size = size,
                            uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
                        )
                    )
                }
            }
        }
        return out
    }

    private fun findSafPathUri(context: Context, treeUri: Uri, segments: List<String>): Uri? {
        var docId = DocumentsContract.getTreeDocumentId(treeUri)
        var lastUri: Uri? = null
        for (i in segments.indices) {
            val child = listSafChildren(context, treeUri, docId)
                .firstOrNull { it.name.equals(segments[i], ignoreCase = true) } ?: return null
            if (i < segments.lastIndex && !child.isDir) return null
            docId = child.docId
            lastUri = child.uri
        }
        return lastUri
    }
}
