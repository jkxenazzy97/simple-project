package com.example.data.knvj

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream

enum class KnvjCarInstallMode(val id: String, val label: String) {
    ADDON("addon", "Add-on (dlcpacks)"),
    REPLACE("replace", "Replace (vehicles.rpf)")
}

enum class KnvjInstallStatus(val label: String) {
    INSTALLED("Terpasang + dlclist"),
    DLC_ONLY_NEEDS_RPF_XML("dlc.rpf OK (dlclist di update.rpf)"),
    MISSING_ON_DISK("File Tidak Ada"),
    ROLLED_BACK("Rollback")
}

data class KnvjCarInstallPlan(
    val packageId: String,
    val packageName: String,
    val stagedPath: String,
    val stagedSha256: String,
    val mode: KnvjCarInstallMode,
    val cleanResName: String,
    val readyToInstall: Boolean,
    val blockerCode: String = "",
    val blockerMessage: String = "",
    val dlcEntryInArchive: String = "",
    val yftFiles: List<String> = emptyList(),
    val ytdFiles: List<String> = emptyList(),
    val metaFiles: List<String> = emptyList(),
    val targetDisplayPath: String = "",
    val targetDirPathOrUri: String = "",
    val targetFilePathOrUri: String = "",
    val targetIsSaf: Boolean = false,
    val dlclistPathOrUri: String = "",
    val dlclistEntryXml: String = "",
    val dlclistInUpdateRpfOnly: Boolean = false,
    val targetAlreadyExists: Boolean = false,
    val checkedAtMs: Long = System.currentTimeMillis()
)

data class KnvjInstalledModRecord(
    val id: String,
    val name: String,
    val resName: String,
    val category: String,
    val mode: KnvjCarInstallMode,
    val targetPathOrUri: String,
    val targetIsSaf: Boolean,
    val dlclistPathOrUri: String,
    val dlclistEntryXml: String,
    val backupId: String,
    val sourceSha256: String,
    val installedSha256: String,
    val sizeBytes: Long,
    val status: KnvjInstallStatus,
    val dlclistRegistered: Boolean,
    val installedAtMs: Long
)

data class KnvjScannedVehicleItem(
    val id: String,
    val name: String,
    val sourceType: String, // "dlcpacks" | "dlclist_xml" | "vehicles_meta" | "rpf_archive"
    val relativePath: String,
    val resolvedPathOrUri: String,
    val sizeBytes: Long,
    val detail: String
)

data class KnvjCatalogScanReport(
    val scannedAtMs: Long,
    val gameDetected: Boolean,
    val dlcPacksCount: Int,
    val dlclistEntries: List<String>,
    val items: List<KnvjScannedVehicleItem>,
    val note: String
)

/**
 * KNVJ Mod Stage 3 Engine (Kendaraan: check_car_target, install_car, scan_car_catalog, scan_vehicles, delete_mod).
 *
 * Strict integrity & safety rules:
 * - Never guesses proprietary Rage .rpf binary packing/encryption: if a task needs modifying inside
 *   `vehicles.rpf` or `update.rpf`, explicitly stops and reports that Simple's built-in engine operates on loose XML/DLC files while binary RPF packing requires pre-built dlc.rpf.
 * - Real Add-on installation for packages containing `dlc.rpf` (or standalone `.rpf`):
 *   Analyze -> Plan -> Mandatory Backup -> Safe Extract/Write -> Loose `dlclist.xml` registration (if present)
 *   -> Post-write SHA-256 verification -> Automatic Rollback on any step failure.
 * - Protects `Archives/` and `obb/`; requires explicit confirmation for delete.
 */
object KnvjCarInstaller {
    private val XML_ITEM_MODEL_REGEX = Regex("<modelName>\\s*([^<]+)\\s*</modelName>", RegexOption.IGNORE_CASE)
    private val XML_DLC_ITEM_REGEX = Regex("<Item>\\s*(dlcpacks:/[^<]+/)\\s*</Item>", RegexOption.IGNORE_CASE)

    fun sanitizeResourceName(rawName: String): String {
        val base = rawName.substringBeforeLast('.')
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9_]+"), "_")
            .trim('_')
        return base.ifEmpty { "knvj_car" }.take(40)
    }

    fun analyzeAndPlanCarInstall(
        context: Context,
        pkg: KnvjStagedPackage,
        mode: KnvjCarInstallMode,
        customResName: String,
        targetReport: KnvjGameTargetReport
    ): KnvjCarInstallPlan {
        val resName = sanitizeResourceName(customResName.ifBlank { pkg.displayName })
        val dlclistEntryXml = "<Item>dlcpacks:/$resName/</Item>"

        // Inspect archive entries (Stage 1 already validated against path traversal)
        val entries = pkg.zipEntries
        val dlcInZip = entries.firstOrNull {
            it.substringAfterLast('/').equals("dlc.rpf", ignoreCase = true)
        } ?: entries.firstOrNull { it.lowercase(Locale.US).endsWith(".rpf") } ?: ""
        val yftFiles = entries.filter { it.lowercase(Locale.US).endsWith(".yft") }
        val ytdFiles = entries.filter { it.lowercase(Locale.US).endsWith(".ytd") }
        val metaFiles = entries.filter {
            val low = it.lowercase(Locale.US)
            low.endsWith(".meta") || low.endsWith(".xml")
        }

        // Reject unsupported .7z or raw image formats honestly
        if (pkg.kind == KnvjPackageKind.SEVEN_Z) {
            return KnvjCarInstallPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                mode = mode,
                cleanResName = resName,
                readyToInstall = false,
                blockerCode = "ERR_7Z_NEEDS_NATIVE",
                blockerMessage = "Arsip .7z membutuhkan dekoder 7z native. Ekstrak ke .zip atau gunakan paket berisi dlc.rpf.",
                dlclistEntryXml = dlclistEntryXml
            )
        }

        if (!File(pkg.stagedPath).exists()) {
            return KnvjCarInstallPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                mode = mode,
                cleanResName = resName,
                readyToInstall = false,
                blockerCode = "ERR_STAGED_MISSING",
                blockerMessage = "File staging tidak ditemukan di disk. Impor ulang paket mod.",
                dlclistEntryXml = dlclistEntryXml
            )
        }

        if (!targetReport.detected || targetReport.rootPathOrUri.isBlank()) {
            return KnvjCarInstallPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                mode = mode,
                cleanResName = resName,
                readyToInstall = false,
                blockerCode = "ERR_GAME_FOLDER_NOT_SET",
                blockerMessage = "Folder game GTA V (${KnvjBackupStore.TARGET_PACKAGE}) belum terdeteksi. Pindai target atau pilih folder game lewat SAF di tab Cadangan.",
                dlcEntryInArchive = dlcInZip,
                yftFiles = yftFiles,
                ytdFiles = ytdFiles,
                metaFiles = metaFiles,
                dlclistEntryXml = dlclistEntryXml
            )
        }

        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri) ||
            KnvjBackupStore.isProtectedPath(targetReport.activeDlcPacksPath)
        ) {
            return KnvjCarInstallPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                mode = mode,
                cleanResName = resName,
                readyToInstall = false,
                blockerCode = "ERR_ARCHIVES_PROTECTED",
                blockerMessage = "Operasi diblokir: area sensitif Archives/obb dilindungi.",
                dlclistEntryXml = dlclistEntryXml
            )
        }

        if (mode == KnvjCarInstallMode.REPLACE) {
            return KnvjCarInstallPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                mode = mode,
                cleanResName = resName,
                readyToInstall = false,
                blockerCode = "ERR_RPF_REPACK_NATIVE_REQUIRED",
                blockerMessage = "Mode Replace ke x64/levels/gta5/vehicles.rpf tidak membongkar arsip biner RPF secara manual; gunakan mode Add-on (dlc.rpf) dengan Engine Bawaan Simple agar arsip game tetap aman.",
                dlcEntryInArchive = dlcInZip,
                yftFiles = yftFiles,
                ytdFiles = ytdFiles,
                metaFiles = metaFiles,
                targetDisplayPath = "${targetReport.rootLabel}/x64/levels/gta5/vehicles.rpf",
                dlclistEntryXml = dlclistEntryXml
            )
        }

        // Add-on mode requires a ready dlc.rpf (either standalone .rpf or inside .zip/.oiv)
        val hasDirectRpf = pkg.kind == KnvjPackageKind.RPF
        if (!hasDirectRpf && dlcInZip.isBlank()) {
            val detail = if (yftFiles.isNotEmpty() || ytdFiles.isNotEmpty()) {
                "Paket hanya berisi file mentah (${yftFiles.size} .yft, ${ytdFiles.size} .ytd) tanpa dlc.rpf. Gunakan arsip yang sudah menyertakan dlc.rpf untuk dipasang oleh Engine Bawaan Simple."
            } else {
                "Paket tidak memiliki dlc.rpf untuk mode Add-on."
            }
            return KnvjCarInstallPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                mode = mode,
                cleanResName = resName,
                readyToInstall = false,
                blockerCode = "ERR_NO_DLC_RPF",
                blockerMessage = detail,
                yftFiles = yftFiles,
                ytdFiles = ytdFiles,
                metaFiles = metaFiles,
                dlclistEntryXml = dlclistEntryXml
            )
        }

        val isSaf = targetReport.sourceKind == "saf_tree"
        val useModsPrefix = targetReport.layout == KnvjTargetLayout.MODS_UPDATE ||
            targetReport.layout == KnvjTargetLayout.CUSTOM_FOLDER
        val dlcRelSegments = if (useModsPrefix) {
            listOf("mods", "update", "android", "dlcpacks", resName)
        } else {
            listOf("update", "android", "dlcpacks", resName)
        }
        val dlcDisplayPath = "${dlcRelSegments.joinToString("/")}/dlc.rpf"

        var targetDir = ""
        var targetFile = ""
        var targetExists = false
        var looseDlclistPath = ""

        if (!isSaf) {
            val rootDir = File(targetReport.rootPathOrUri)
            val destDir = File(rootDir, dlcRelSegments.joinToString(File.separator))
            val destFile = File(destDir, "dlc.rpf")
            targetDir = destDir.absolutePath
            targetFile = destFile.absolutePath
            targetExists = destFile.exists() && destFile.isFile
            looseDlclistPath = findLooseDlclistFile(rootDir)?.absolutePath ?: ""
        } else {
            val treeUri = Uri.parse(targetReport.rootPathOrUri)
            val existingDlc = findSafPathUri(context, treeUri, dlcRelSegments + "dlc.rpf")
            targetDir = treeUri.toString()
            targetFile = existingDlc?.toString() ?: ""
            targetExists = existingDlc != null
            looseDlclistPath = findLooseDlclistSaf(context, treeUri)?.toString() ?: ""
        }

        return KnvjCarInstallPlan(
            packageId = pkg.id,
            packageName = pkg.displayName,
            stagedPath = pkg.stagedPath,
            stagedSha256 = pkg.sha256,
            mode = mode,
            cleanResName = resName,
            readyToInstall = true,
            dlcEntryInArchive = if (hasDirectRpf) pkg.displayName else dlcInZip,
            yftFiles = yftFiles,
            ytdFiles = ytdFiles,
            metaFiles = metaFiles,
            targetDisplayPath = "${targetReport.rootLabel}/$dlcDisplayPath",
            targetDirPathOrUri = targetDir,
            targetFilePathOrUri = targetFile,
            targetIsSaf = isSaf,
            dlclistPathOrUri = looseDlclistPath,
            dlclistEntryXml = dlclistEntryXml,
            dlclistInUpdateRpfOnly = looseDlclistPath.isBlank(),
            targetAlreadyExists = targetExists
        )
    }

    data class InstallExecutionResult(
        val ok: Boolean,
        val code: String,
        val message: String,
        val installedMod: KnvjInstalledModRecord? = null,
        val newBackups: List<KnvjBackupRecord> = emptyList(),
        val rolledBack: Boolean = false
    )

    fun installCarAddonWithRollback(
        context: Context,
        plan: KnvjCarInstallPlan,
        targetReport: KnvjGameTargetReport
    ): InstallExecutionResult {
        if (!plan.readyToInstall) {
            return InstallExecutionResult(false, plan.blockerCode.ifBlank { "ERR_PLAN_INVALID" }, plan.blockerMessage)
        }
        val stagedFile = File(plan.stagedPath)
        if (!stagedFile.exists()) {
            return InstallExecutionResult(false, "ERR_STAGED_MISSING", "File staging tidak ditemukan.")
        }
        if (KnvjBackupStore.isProtectedPath(plan.targetDisplayPath) ||
            KnvjBackupStore.isProtectedPath(plan.targetFilePathOrUri)
        ) {
            return InstallExecutionResult(false, "ERR_ARCHIVES_PROTECTED", "Ditolak: area Archives/obb dilindungi.")
        }

        val createdBackups = mutableListOf<KnvjBackupRecord>()
        var existingDlcBackup: KnvjBackupRecord? = null
        var dlclistBackup: KnvjBackupRecord? = null
        var wroteDlcFile: File? = null
        var wroteDlcSafUri: Uri? = null

        return runCatching {
            // 1. Extract or locate the dlc.rpf payload into temp staging before touching game dir
            val tempDlc = File(context.cacheDir, "knvj_dlc_${UUID.randomUUID()}.rpf.tmp")
            try {
                val extractedSha: String
                val extractedBytes: Long
                if (plan.packageName.lowercase(Locale.US).endsWith(".rpf")) {
                    val md = MessageDigest.getInstance("SHA-256")
                    var bytes = 0L
                    FileInputStream(stagedFile).use { input ->
                        FileOutputStream(tempDlc).use { out ->
                            val buf = ByteArray(16 * 1024)
                            while (true) {
                                val n = input.read(buf)
                                if (n <= 0) break
                                md.update(buf, 0, n)
                                out.write(buf, 0, n)
                                bytes += n
                            }
                            out.fd.sync()
                        }
                    }
                    extractedSha = md.digest().joinToString("") { "%02x".format(it) }
                    extractedBytes = bytes
                } else {
                    val targetEntry = plan.dlcEntryInArchive
                    val pair = extractSingleZipEntrySafe(stagedFile, targetEntry, tempDlc)
                        ?: return InstallExecutionResult(
                            ok = false,
                            code = "ERR_DLC_EXTRACT_MISSING",
                            message = "Gagal mengekstrak $targetEntry dari paket."
                        )
                    extractedSha = pair.first
                    extractedBytes = pair.second
                }

                // 2. Mandatory Backup before overwrite
                if (plan.targetAlreadyExists && plan.targetFilePathOrUri.isNotBlank()) {
                    val bakRes = KnvjBackupStore.createBackupFromTargetFile(
                        context = context,
                        target = KnvjTargetFileInfo(
                            id = "car_${plan.cleanResName}",
                            label = "${plan.cleanResName}/dlc.rpf",
                            relativePath = plan.targetDisplayPath,
                            resolvedPathOrUri = plan.targetFilePathOrUri,
                            isSafUri = plan.targetIsSaf,
                            exists = true,
                            sizeBytes = 0L,
                            isProtected = false
                        )
                    )
                    if (!bakRes.ok || bakRes.data == null) {
                        return InstallExecutionResult(
                            ok = false,
                            code = "ERR_PRE_BACKUP_FAILED",
                            message = "Instalasi dibatalkan karena backup awal gagal: ${bakRes.message}"
                        )
                    }
                    existingDlcBackup = bakRes.data
                    createdBackups.add(bakRes.data)
                }

                // 3. Write dlc.rpf to target (File or SAF Tree) + verify SHA-256
                val finalTargetPathOrUri: String
                if (!plan.targetIsSaf) {
                    val destFile = File(plan.targetFilePathOrUri)
                    destFile.parentFile?.mkdirs()
                    val stageWrite = File(destFile.parentFile, ".knvj_install_${plan.cleanResName}.tmp")
                    FileInputStream(tempDlc).use { input ->
                        FileOutputStream(stageWrite).use { out ->
                            input.copyTo(out, 16 * 1024)
                            out.fd.sync()
                        }
                    }
                    if (!stageWrite.renameTo(destFile)) {
                        stageWrite.copyTo(destFile, overwrite = true)
                        stageWrite.delete()
                    }
                    wroteDlcFile = destFile
                    val writtenSha = KnvjBackupStore.computeFileSha256(destFile)
                    if (writtenSha != extractedSha) {
                        rollbackInstall(context, wroteDlcFile, wroteDlcSafUri, existingDlcBackup, dlclistBackup)
                        return InstallExecutionResult(
                            ok = false,
                            code = "ERR_POST_WRITE_VERIFY",
                            message = "Verifikasi SHA-256 gagal setelah menulis dlc.rpf — rollback dijalankan.",
                            rolledBack = true
                        )
                    }
                    finalTargetPathOrUri = destFile.absolutePath
                } else {
                    val treeUri = Uri.parse(targetReport.rootPathOrUri)
                    val useMods = targetReport.layout == KnvjTargetLayout.MODS_UPDATE ||
                        targetReport.layout == KnvjTargetLayout.CUSTOM_FOLDER
                    val segments = if (useMods) {
                        listOf("mods", "update", "android", "dlcpacks", plan.cleanResName)
                    } else {
                        listOf("update", "android", "dlcpacks", plan.cleanResName)
                    }
                    val dlcDirUri = ensureSafDirectory(context, treeUri, segments)
                        ?: return InstallExecutionResult(
                            ok = false,
                            code = "ERR_SAF_MKDIR",
                            message = "Gagal membuat folder dlcpacks/${plan.cleanResName} melalui SAF. Pastikan izin tulis SAF diberikan."
                        )
                    val destUri = findSafDirectChild(context, treeUri, DocumentsContract.getDocumentId(dlcDirUri), "dlc.rpf")
                        ?: DocumentsContract.createDocument(context.contentResolver, dlcDirUri, "application/octet-stream", "dlc.rpf")
                        ?: return InstallExecutionResult(
                            ok = false,
                            code = "ERR_SAF_CREATE",
                            message = "Gagal membuat file dlc.rpf di folder game SAF."
                        )
                    val out = context.contentResolver.openOutputStream(destUri, "wt")
                        ?: return InstallExecutionResult(
                            ok = false,
                            code = "ERR_SAF_WRITE",
                            message = "Gagal membuka stream tulis SAF ke dlc.rpf."
                        )
                    out.use { output ->
                        FileInputStream(tempDlc).use { input -> input.copyTo(output, 16 * 1024) }
                    }
                    wroteDlcSafUri = destUri
                    val writtenSha = context.contentResolver.openInputStream(destUri)?.use { computeStreamSha256(it) } ?: ""
                    if (writtenSha != extractedSha) {
                        rollbackInstall(context, wroteDlcFile, wroteDlcSafUri, existingDlcBackup, dlclistBackup)
                        return InstallExecutionResult(
                            ok = false,
                            code = "ERR_POST_WRITE_VERIFY",
                            message = "Verifikasi SHA-256 SAF gagal — rollback dijalankan.",
                            rolledBack = true
                        )
                    }
                    finalTargetPathOrUri = destUri.toString()
                }

                // 4. Register in loose dlclist.xml ONLY if a plain dlclist.xml exists on disk/SAF
                var dlclistRegistered = false
                if (plan.dlclistPathOrUri.isNotBlank()) {
                    val dlcBakRes = KnvjBackupStore.createBackupFromTargetFile(
                        context = context,
                        target = KnvjTargetFileInfo(
                            id = "dlclist_xml",
                            label = "dlclist.xml",
                            relativePath = "common/data/dlclist.xml",
                            resolvedPathOrUri = plan.dlclistPathOrUri,
                            isSafUri = plan.targetIsSaf,
                            exists = true,
                            sizeBytes = 0L,
                            isProtected = false
                        )
                    )
                    if (!dlcBakRes.ok || dlcBakRes.data == null) {
                        rollbackInstall(context, wroteDlcFile, wroteDlcSafUri, existingDlcBackup, dlclistBackup)
                        return InstallExecutionResult(
                            ok = false,
                            code = "ERR_DLCLIST_BACKUP_FAILED",
                            message = "Backup dlclist.xml gagal — rollback dijalankan: ${dlcBakRes.message}",
                            rolledBack = true
                        )
                    }
                    dlclistBackup = dlcBakRes.data
                    createdBackups.add(dlcBakRes.data)

                    val regOk = registerInDlclist(context, plan.dlclistPathOrUri, plan.targetIsSaf, plan.cleanResName)
                    if (!regOk) {
                        rollbackInstall(context, wroteDlcFile, wroteDlcSafUri, existingDlcBackup, dlclistBackup)
                        return InstallExecutionResult(
                            ok = false,
                            code = "ERR_DLCLIST_WRITE_FAILED",
                            message = "Gagal memperbarui dlclist.xml — rollback dijalankan.",
                            rolledBack = true
                        )
                    }
                    dlclistRegistered = true
                }

                val status = if (dlclistRegistered) {
                    KnvjInstallStatus.INSTALLED
                } else {
                    KnvjInstallStatus.DLC_ONLY_NEEDS_RPF_XML
                }
                val record = KnvjInstalledModRecord(
                    id = "car_${plan.cleanResName}_${UUID.randomUUID().toString().take(6)}",
                    name = plan.packageName.substringBeforeLast('.'),
                    resName = plan.cleanResName,
                    category = "car",
                    mode = plan.mode,
                    targetPathOrUri = finalTargetPathOrUri,
                    targetIsSaf = plan.targetIsSaf,
                    dlclistPathOrUri = plan.dlclistPathOrUri,
                    dlclistEntryXml = plan.dlclistEntryXml,
                    backupId = existingDlcBackup?.id ?: dlclistBackup?.id ?: "",
                    sourceSha256 = plan.stagedSha256,
                    installedSha256 = extractedSha,
                    sizeBytes = extractedBytes,
                    status = status,
                    dlclistRegistered = dlclistRegistered,
                    installedAtMs = System.currentTimeMillis()
                )
                val msg = if (dlclistRegistered) {
                    "Mod kendaraan terpasang & terdaftar di dlclist.xml: ${plan.cleanResName}"
                } else {
                    "dlc.rpf terpasang ke dlcpacks/${plan.cleanResName}/ oleh Engine Bawaan Simple. Salin dlclist.xml longgar ke folder game agar entri DLC terbaca tanpa edit RPF manual."
                }
                InstallExecutionResult(
                    ok = true,
                    code = if (dlclistRegistered) "CAR_INSTALLED" else "CAR_DLC_COPIED_NEEDS_RPF_XML",
                    message = msg,
                    installedMod = record,
                    newBackups = createdBackups
                )
            } finally {
                tempDlc.delete()
            }
        }.getOrElse { err ->
            rollbackInstall(context, wroteDlcFile, wroteDlcSafUri, existingDlcBackup, dlclistBackup)
            InstallExecutionResult(
                ok = false,
                code = "ERR_INSTALL_CAR_IO",
                message = "Instalasi gagal & rollback dijalankan: ${err.message ?: "unknown"}",
                rolledBack = true
            )
        }
    }

    fun scanInstalledCarsAndCatalog(
        context: Context,
        targetReport: KnvjGameTargetReport
    ): KnvjCatalogScanReport {
        val now = System.currentTimeMillis()
        if (!targetReport.detected || targetReport.rootPathOrUri.isBlank()) {
            return KnvjCatalogScanReport(
                scannedAtMs = now,
                gameDetected = false,
                dlcPacksCount = 0,
                dlclistEntries = emptyList(),
                items = emptyList(),
                note = "Folder game GTA V (${KnvjBackupStore.TARGET_PACKAGE}) belum terdeteksi."
            )
        }

        val items = mutableListOf<KnvjScannedVehicleItem>()
        val dlclistEntries = mutableListOf<String>()
        var dlcCount = 0

        if (targetReport.sourceKind != "saf_tree") {
            val root = File(targetReport.rootPathOrUri)
            listOf("mods/update/android/dlcpacks", "update/android/dlcpacks").forEach { relBase ->
                val dlcBase = File(root, relBase)
                if (dlcBase.exists() && dlcBase.isDirectory) {
                    dlcBase.listFiles()?.filter { it.isDirectory }?.sortedBy { it.name }?.forEach { folder ->
                        val rpf = File(folder, "dlc.rpf")
                        if (rpf.exists() && rpf.isFile) {
                            dlcCount++
                            items.add(
                                KnvjScannedVehicleItem(
                                    id = "dlc_${relBase}_${folder.name}",
                                    name = folder.name,
                                    sourceType = "dlcpacks",
                                    relativePath = "$relBase/${folder.name}/dlc.rpf",
                                    resolvedPathOrUri = rpf.absolutePath,
                                    sizeBytes = rpf.length(),
                                    detail = "Add-on DLC pack (${KnvjStorage.formatBytes(rpf.length())})"
                                )
                            )
                        }
                    }
                }
            }

            findLooseDlclistFile(root)?.let { xmlFile ->
                runCatching {
                    val xml = xmlFile.readText()
                    XML_DLC_ITEM_REGEX.findAll(xml).forEach { m ->
                        val itemPath = m.groupValues[1].trim()
                        dlclistEntries.add(itemPath)
                    }
                }
            }

            listOf("common/data/levels/gta5/vehicles.meta", "mods/update/common/data/levels/gta5/vehicles.meta")
                .map { it to File(root, it) }
                .firstOrNull { it.second.exists() && it.second.isFile }
                ?.let { (rel, vFile) ->
                    runCatching {
                        val content = vFile.readText()
                        XML_ITEM_MODEL_REGEX.findAll(content).take(120).forEach { m ->
                            val model = m.groupValues[1].trim()
                            if (model.isNotBlank()) {
                                items.add(
                                    KnvjScannedVehicleItem(
                                        id = "meta_$model",
                                        name = model,
                                        sourceType = "vehicles_meta",
                                        relativePath = rel,
                                        resolvedPathOrUri = vFile.absolutePath,
                                        sizeBytes = vFile.length(),
                                        detail = "Terdaftar di vehicles.meta"
                                    )
                                )
                            }
                        }
                    }
                }

            val vehiclesRpf = File(root, "x64/levels/gta5/vehicles.rpf")
            if (vehiclesRpf.exists() && vehiclesRpf.isFile) {
                items.add(
                    KnvjScannedVehicleItem(
                        id = "rpf_vehicles",
                        name = "vehicles.rpf (Arsip RPF Biner)",
                        sourceType = "rpf_archive",
                        relativePath = "x64/levels/gta5/vehicles.rpf",
                        resolvedPathOrUri = vehiclesRpf.absolutePath,
                        sizeBytes = vehiclesRpf.length(),
                        detail = "Arsip biner vehicles.rpf terdeteksi oleh Engine Bawaan Simple; kelola mod aman via dlcpacks/ Add-on."
                    )
                )
            }
        } else {
            val treeUri = Uri.parse(targetReport.rootPathOrUri)
            listOf(listOf("mods", "update", "android", "dlcpacks"), listOf("update", "android", "dlcpacks")).forEach { segs ->
                val baseUri = findSafPathUri(context, treeUri, segs)
                if (baseUri != null) {
                    val baseDocId = DocumentsContract.getDocumentId(baseUri)
                    listSafChildren(context, treeUri, baseDocId).filter { it.isDir }.forEach { folder ->
                        val rpf = findSafDirectChildInfo(context, treeUri, folder.docId, "dlc.rpf")
                        if (rpf != null) {
                            dlcCount++
                            items.add(
                                KnvjScannedVehicleItem(
                                    id = "saf_dlc_${folder.name}",
                                    name = folder.name,
                                    sourceType = "dlcpacks",
                                    relativePath = "${segs.joinToString("/")}/${folder.name}/dlc.rpf",
                                    resolvedPathOrUri = rpf.uri.toString(),
                                    sizeBytes = rpf.size,
                                    detail = "Add-on DLC pack SAF (${KnvjStorage.formatBytes(rpf.size)})"
                                )
                            )
                        }
                    }
                }
            }
            findLooseDlclistSaf(context, treeUri)?.let { xmlUri ->
                runCatching {
                    val xml = context.contentResolver.openInputStream(xmlUri)?.bufferedReader()?.use { it.readText() } ?: ""
                    XML_DLC_ITEM_REGEX.findAll(xml).forEach { m ->
                        dlclistEntries.add(m.groupValues[1].trim())
                    }
                }
            }
        }

        val note = buildString {
            append("Ditemukan $dlcCount folder dlcpacks")
            if (dlclistEntries.isNotEmpty()) append(", ${dlclistEntries.size} entri dlclist.xml")
            append(". Engine Bawaan Simple mendeteksi target otomatis; modifikasi aman via dlcpacks/ & file longgar.")
        }

        return KnvjCatalogScanReport(
            scannedAtMs = now,
            gameDetected = true,
            dlcPacksCount = dlcCount,
            dlclistEntries = dlclistEntries.distinct(),
            items = items,
            note = note
        )
    }

    fun deleteInstalledCarMod(
        context: Context,
        mod: KnvjInstalledModRecord,
        confirmed: Boolean
    ): KnvjStageResult<Unit> {
        if (!confirmed) {
            return KnvjStageResult(false, "ERR_CONFIRMATION_REQUIRED", "Konfirmasi eksplisit wajib sebelum menghapus mod.")
        }
        if (KnvjBackupStore.isProtectedPath(mod.targetPathOrUri)) {
            return KnvjStageResult(false, "ERR_ARCHIVES_PROTECTED", "Ditolak: area sensitif Archives/obb dilindungi.")
        }
        return runCatching {
            if (!mod.targetIsSaf) {
                val f = File(mod.targetPathOrUri)
                if (f.exists()) f.delete()
                val parent = f.parentFile
                if (parent != null && parent.isDirectory && (parent.listFiles()?.isEmpty() == true)) {
                    parent.delete()
                }
            } else if (mod.targetPathOrUri.isNotBlank()) {
                runCatching { DocumentsContract.deleteDocument(context.contentResolver, Uri.parse(mod.targetPathOrUri)) }
            }

            if (mod.dlclistRegistered && mod.dlclistPathOrUri.isNotBlank()) {
                unregisterFromDlclist(context, mod.dlclistPathOrUri, mod.targetIsSaf, mod.resName)
            }

            KnvjStageResult<Unit>(
                ok = true,
                code = "MOD_DELETED",
                message = "Mod kendaraan dihapus dari perangkat: ${mod.name}"
            )
        }.getOrElse { err ->
            KnvjStageResult<Unit>(
                ok = false,
                code = "ERR_DELETE_MOD",
                message = "Gagal menghapus mod: ${err.message ?: "unknown"}"
            )
        }
    }

    fun verifyInstalledModsExist(context: Context, mods: List<KnvjInstalledModRecord>): List<KnvjInstalledModRecord> {
        return mods.map { mod ->
            val exists = if (!mod.targetIsSaf) {
                File(mod.targetPathOrUri).let { it.exists() && it.isFile }
            } else {
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(mod.targetPathOrUri))?.close()
                    true
                }.getOrDefault(false)
            }
            if (!exists) {
                mod.copy(status = KnvjInstallStatus.MISSING_ON_DISK)
            } else if (mod.status == KnvjInstallStatus.MISSING_ON_DISK) {
                mod.copy(status = if (mod.dlclistRegistered) KnvjInstallStatus.INSTALLED else KnvjInstallStatus.DLC_ONLY_NEEDS_RPF_XML)
            } else {
                mod
            }
        }
    }

    fun encodeInstalledModsJson(mods: List<KnvjInstalledModRecord>): JSONArray {
        val arr = JSONArray()
        mods.forEach { m ->
            arr.put(
                JSONObject()
                    .put("id", m.id)
                    .put("name", m.name)
                    .put("resName", m.resName)
                    .put("category", m.category)
                    .put("mode", m.mode.name)
                    .put("targetPathOrUri", m.targetPathOrUri)
                    .put("targetIsSaf", m.targetIsSaf)
                    .put("dlclistPathOrUri", m.dlclistPathOrUri)
                    .put("dlclistEntryXml", m.dlclistEntryXml)
                    .put("backupId", m.backupId)
                    .put("sourceSha256", m.sourceSha256)
                    .put("installedSha256", m.installedSha256)
                    .put("sizeBytes", m.sizeBytes)
                    .put("status", m.status.name)
                    .put("dlclistRegistered", m.dlclistRegistered)
                    .put("installedAtMs", m.installedAtMs)
            )
        }
        return arr
    }

    fun decodeInstalledModsJson(arr: JSONArray?): List<KnvjInstalledModRecord> {
        if (arr == null) return emptyList()
        val list = mutableListOf<KnvjInstalledModRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            list.add(
                KnvjInstalledModRecord(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    resName = o.optString("resName"),
                    category = o.optString("category", "car"),
                    mode = runCatching { KnvjCarInstallMode.valueOf(o.optString("mode", KnvjCarInstallMode.ADDON.name)) }
                        .getOrDefault(KnvjCarInstallMode.ADDON),
                    targetPathOrUri = o.optString("targetPathOrUri"),
                    targetIsSaf = o.optBoolean("targetIsSaf", false),
                    dlclistPathOrUri = o.optString("dlclistPathOrUri"),
                    dlclistEntryXml = o.optString("dlclistEntryXml"),
                    backupId = o.optString("backupId"),
                    sourceSha256 = o.optString("sourceSha256"),
                    installedSha256 = o.optString("installedSha256"),
                    sizeBytes = o.optLong("sizeBytes"),
                    status = runCatching { KnvjInstallStatus.valueOf(o.optString("status", KnvjInstallStatus.INSTALLED.name)) }
                        .getOrDefault(KnvjInstallStatus.INSTALLED),
                    dlclistRegistered = o.optBoolean("dlclistRegistered", false),
                    installedAtMs = o.optLong("installedAtMs")
                )
            )
        }
        return list
    }

    private fun extractSingleZipEntrySafe(zipFile: File, targetEntryName: String, outFile: File): Pair<String, Long>? {
        val virtualRoot = File("/knvj_virtual_root").canonicalFile
        ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                val name = entry.name
                if (name.startsWith("/") || name.startsWith("\\") || name.contains("..") || name.contains(":\\")) {
                    throw SecurityException("Path traversal terdeteksi: $name")
                }
                val resolved = File(virtualRoot, name).canonicalFile
                if (!resolved.path.startsWith(virtualRoot.path + File.separator) && resolved != virtualRoot) {
                    throw SecurityException("Zip slip terdeteksi: $name")
                }
                if (!entry.isDirectory && name == targetEntryName) {
                    val md = MessageDigest.getInstance("SHA-256")
                    var bytes = 0L
                    FileOutputStream(outFile).use { out ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val n = zis.read(buf)
                            if (n <= 0) break
                            bytes += n
                            if (bytes > KnvjStorage.MAX_STAGE_BYTES) {
                                throw IllegalStateException("Ukuran dlc.rpf melebihi batas 512 MiB")
                            }
                            md.update(buf, 0, n)
                            out.write(buf, 0, n)
                        }
                        out.fd.sync()
                    }
                    return md.digest().joinToString("") { "%02x".format(it) } to bytes
                }
                zis.closeEntry()
            }
        }
        return null
    }

    private fun rollbackInstall(
        context: Context,
        wroteDlcFile: File?,
        wroteDlcSafUri: Uri?,
        existingDlcBackup: KnvjBackupRecord?,
        dlclistBackup: KnvjBackupRecord?
    ) {
        if (existingDlcBackup != null) {
            runCatching { KnvjBackupStore.restoreBackup(context, existingDlcBackup, confirmed = true) }
        } else {
            runCatching { wroteDlcFile?.delete() }
            if (wroteDlcSafUri != null) {
                runCatching { DocumentsContract.deleteDocument(context.contentResolver, wroteDlcSafUri) }
            }
        }
        if (dlclistBackup != null) {
            runCatching { KnvjBackupStore.restoreBackup(context, dlclistBackup, confirmed = true) }
        }
    }

    private fun findLooseDlclistFile(root: File): File? {
        return listOf("mods/update/common/data/dlclist.xml", "update/common/data/dlclist.xml", "common/data/dlclist.xml")
            .map { File(root, it) }
            .firstOrNull { it.exists() && it.isFile }
    }

    private fun findLooseDlclistSaf(context: Context, treeUri: Uri): Uri? {
        return listOf(
            listOf("mods", "update", "common", "data", "dlclist.xml"),
            listOf("update", "common", "data", "dlclist.xml"),
            listOf("common", "data", "dlclist.xml")
        ).firstNotNullOfOrNull { findSafPathUri(context, treeUri, it) }
    }

    private fun registerInDlclist(context: Context, pathOrUri: String, isSaf: Boolean, resName: String): Boolean {
        val entryLine = "\t\t<Item>dlcpacks:/$resName/</Item>"
        val marker = "dlcpacks:/$resName/"
        return runCatching {
            val current = if (isSaf) {
                context.contentResolver.openInputStream(Uri.parse(pathOrUri))?.bufferedReader()?.use { it.readText() } ?: ""
            } else {
                File(pathOrUri).readText()
            }
            if (current.contains(marker, ignoreCase = true)) return true
            val updated = if (current.contains("</Paths>", ignoreCase = true)) {
                current.replaceFirst("</Paths>", "$entryLine\n\t</Paths>", ignoreCase = true)
            } else if (current.contains("</SMandatoryPacksData>", ignoreCase = true)) {
                current.replaceFirst("</SMandatoryPacksData>", "$entryLine\n</SMandatoryPacksData>", ignoreCase = true)
            } else {
                "$current\n$entryLine\n"
            }
            if (isSaf) {
                context.contentResolver.openOutputStream(Uri.parse(pathOrUri), "wt")?.bufferedWriter()?.use { it.write(updated) }
            } else {
                File(pathOrUri).writeText(updated)
            }
            true
        }.getOrDefault(false)
    }

    private fun unregisterFromDlclist(context: Context, pathOrUri: String, isSaf: Boolean, resName: String) {
        val marker = "dlcpacks:/$resName/"
        runCatching {
            val current = if (isSaf) {
                context.contentResolver.openInputStream(Uri.parse(pathOrUri))?.bufferedReader()?.use { it.readText() } ?: ""
            } else {
                val f = File(pathOrUri)
                if (!f.exists()) return
                f.readText()
            }
            if (!current.contains(marker, ignoreCase = true)) return
            val filtered = current.lines().filterNot { it.contains(marker, ignoreCase = true) }.joinToString("\n")
            if (isSaf) {
                context.contentResolver.openOutputStream(Uri.parse(pathOrUri), "wt")?.bufferedWriter()?.use { it.write(filtered) }
            } else {
                File(pathOrUri).writeText(filtered)
            }
        }
    }

    private fun computeStreamSha256(stream: java.io.InputStream): String {
        val md = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(16 * 1024)
        while (true) {
            val n = stream.read(buf)
            if (n <= 0) break
            md.update(buf, 0, n)
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    private data class SafChild(val docId: String, val name: String, val isDir: Boolean, val size: Long, val uri: Uri)

    private fun listSafChildren(context: Context, treeUri: Uri, parentDocId: String): List<SafChild> {
        val out = mutableListOf<SafChild>()
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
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
        return out
    }

    private fun findSafDirectChild(context: Context, treeUri: Uri, parentDocId: String, name: String): Uri? =
        findSafDirectChildInfo(context, treeUri, parentDocId, name)?.uri

    private fun findSafDirectChildInfo(context: Context, treeUri: Uri, parentDocId: String, name: String): SafChild? =
        listSafChildren(context, treeUri, parentDocId).firstOrNull { it.name.equals(name, ignoreCase = true) }

    private fun findSafPathUri(context: Context, treeUri: Uri, segments: List<String>): Uri? {
        var docId = DocumentsContract.getTreeDocumentId(treeUri)
        var lastUri: Uri? = null
        for (i in segments.indices) {
            val child = findSafDirectChildInfo(context, treeUri, docId, segments[i]) ?: return null
            if (i < segments.lastIndex && !child.isDir) return null
            docId = child.docId
            lastUri = child.uri
        }
        return lastUri
    }

    private fun ensureSafDirectory(context: Context, treeUri: Uri, segments: List<String>): Uri? {
        var docId = DocumentsContract.getTreeDocumentId(treeUri)
        var currentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        for (seg in segments) {
            val existing = findSafDirectChildInfo(context, treeUri, docId, seg)
            if (existing != null && existing.isDir) {
                docId = existing.docId
                currentUri = existing.uri
            } else if (existing == null) {
                val created = DocumentsContract.createDocument(
                    context.contentResolver,
                    currentUri,
                    DocumentsContract.Document.MIME_TYPE_DIR,
                    seg
                ) ?: return null
                docId = DocumentsContract.getDocumentId(created)
                currentUri = created
            } else {
                return null
            }
        }
        return currentUri
    }
}
