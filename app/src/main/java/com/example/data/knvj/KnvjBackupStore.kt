package com.example.data.knvj

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.example.bridge.GameDataVersion
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID

enum class KnvjTargetLayout(val label: String) {
    MODS_UPDATE("mods/update (RPF)"),
    DIRECT_UPDATE("update/ (Langsung)"),
    CUSTOM_FOLDER("Folder Terdeteksi"),
    NOT_FOUND("Belum Terdeteksi")
}

enum class KnvjBackupOrigin(val label: String) {
    GAME_TARGET("GAME FILE"),
    STAGING_SNAPSHOT("STAGING SNAPSHOT")
}

enum class KnvjIntegrityStatus(val label: String) {
    UNVERIFIED("Belum Diverifikasi"),
    IDENTICAL("IDENTIK (Asli)"),
    TARGET_MODIFIED("TARGET BERUBAH"),
    TARGET_MISSING("TARGET HILANG"),
    BACKUP_CORRUPT("BACKUP RUSAK"),
    BACKUP_MISSING("BACKUP HILANG"),
    PROTECTED_BLOCKED("DIBLOKIR")
}

data class KnvjTargetFileInfo(
    val id: String,
    val label: String,
    val relativePath: String,
    val resolvedPathOrUri: String,
    val isSafUri: Boolean,
    val exists: Boolean,
    val sizeBytes: Long,
    val isProtected: Boolean
)

data class KnvjGameTargetReport(
    val detected: Boolean = false,
    val sourceKind: String = "none", // "auto_storage" | "saf_tree" | "none"
    val rootLabel: String = "Belum ada folder game terdeteksi",
    val rootPathOrUri: String = "",
    val layout: KnvjTargetLayout = KnvjTargetLayout.NOT_FOUND,
    val engineModeLabel: String = "Engine Bawaan Simple • Auto-Resolve",
    val activeUpdateRpfPath: String = "",
    val resolvedUpdateRpfExists: Boolean = false,
    val activeDlcPacksPath: String = "",
    val dlclistPath: String = "",
    val resolvedDlclistPathOrUri: String = "",
    val resolvedDlclistIsSaf: Boolean = false,
    val resolvedDlclistExists: Boolean = false,
    val obbReadOnlyPresent: Boolean = false,
    val targetFiles: List<KnvjTargetFileInfo> = emptyList(),
    val checkedAtMs: Long = 0L
)

data class KnvjBackupRecord(
    val id: String,
    val label: String,
    val category: String,
    val origin: KnvjBackupOrigin,
    val targetPathOrUri: String,
    val targetIsSaf: Boolean,
    val backupFilePath: String,
    val sizeBytes: Long,
    val sha256Before: String,
    val backupSha256: String,
    val lastVerifiedSha256: String = "",
    val lastVerifiedStatus: KnvjIntegrityStatus = KnvjIntegrityStatus.UNVERIFIED,
    val lastVerifiedAtMs: Long = 0L,
    val createdAtMs: Long
)

data class KnvjVerifyItemResult(
    val backupId: String,
    val label: String,
    val status: KnvjIntegrityStatus,
    val backupShaOk: Boolean,
    val currentTargetSha: String,
    val detail: String
)

data class KnvjVerifyReport(
    val checkedAtMs: Long,
    val totalBackups: Int,
    val validCount: Int,
    val modifiedCount: Int,
    val missingCount: Int,
    val corruptCount: Int,
    val stagedValidCount: Int,
    val stagedBrokenCount: Int,
    val items: List<KnvjVerifyItemResult>
)

/**
 * KNVJ Mod Stage 2 Engine (Keamanan: Target RPF, Backup, Restore, Verifikasi SHA-256).
 * - Protects sensitive `Archives` and `obb/` paths.
 * - Verifies SHA-256 before & after backup/restore.
 * - Requires explicit `confirmed = true` for restore and delete actions.
 */
object KnvjBackupStore {
    const val TARGET_PACKAGE = "com.thegwchr.fuzzy"
    const val BASELINE_VERSION = "1.6.1"

    private val PROTECTED_SEGMENTS = listOf("archives", "/archives/", "\\archives\\", "obb/", "/obb")

    private val CANDIDATE_GAME_ROOTS = listOf(
        "/storage/emulated/0/GTA V/$TARGET_PACKAGE/files/game",
        "/storage/emulated/0/GTA V/$TARGET_PACKAGE/files",
        "/storage/emulated/0/Android/data/$TARGET_PACKAGE/files/game",
        "/storage/emulated/0/Android/data/$TARGET_PACKAGE/files",
        "/storage/emulated/0/Android/media/$TARGET_PACKAGE/files/game",
        "/storage/emulated/0/GTA V/com.d4trainer.plus/files/game",
        "/storage/emulated/0/Android/data/com.d4trainer.plus/files/game",
        "/storage/emulated/0/GTA V/game",
        "/storage/emulated/0/GTA5"
    )

    private val KEY_TARGET_SPECS = listOf(
        Triple("mods_update_rpf", "mods/update.rpf", "mods/update/update.rpf"),
        Triple("update_rpf", "update.rpf", "update/update.rpf"),
        Triple("mods_dlclist_xml", "mods/dlclist.xml", "mods/update/common/data/dlclist.xml"),
        Triple("update_dlclist_xml", "update/dlclist.xml", "update/common/data/dlclist.xml"),
        Triple("dlclist_xml", "common/dlclist.xml", "common/data/dlclist.xml"),
        Triple("handling_meta", "handling.meta", "common/data/handling.meta"),
        Triple("visualsettings_dat", "visualsettings.dat", "common/data/visualsettings.dat"),
        Triple("vehicles_rpf", "vehicles.rpf", "x64/levels/gta5/vehicles.rpf")
    )

    fun backupsDir(context: Context): File =
        File(context.filesDir, "knvj_backups").apply { mkdirs() }

    private fun safetyDir(context: Context): File =
        File(backupsDir(context), "safety").apply { mkdirs() }

    fun isProtectedPath(pathOrUri: String?): Boolean {
        if (pathOrUri.isNullOrBlank()) return false
        val low = pathOrUri.lowercase(Locale.US)
        return PROTECTED_SEGMENTS.any { low.contains(it) }
    }

    fun detectGameTarget(
        context: Context,
        safTreeUriStr: String?,
        gameVersion: GameDataVersion = GameDataVersion.V1_61_1
    ): KnvjGameTargetReport {
        val now = System.currentTimeMillis()
        val engineLabel = "Engine Bawaan Simple ${gameVersion.label} (${gameVersion.engineLib}) • Auto-Resolve"
        val obbPresent = runCatching {
            File("/storage/emulated/0/Android/obb/$TARGET_PACKAGE").exists() ||
                File("/storage/emulated/0/Android/obb/com.d4trainer.plus").exists()
        }.getOrDefault(false)

        // 1. Auto-scan standard GTA V Android directories via built-in engine FIRST
        for (rootPath in CANDIDATE_GAME_ROOTS) {
            val dir = File(rootPath)
            if (dir.exists() && dir.isDirectory && dir.canRead()) {
                val files = KEY_TARGET_SPECS.map { (id, label, rel) ->
                    val f = File(dir, rel)
                    KnvjTargetFileInfo(
                        id = id,
                        label = label,
                        relativePath = rel,
                        resolvedPathOrUri = f.absolutePath,
                        isSafUri = false,
                        exists = f.exists() && f.isFile,
                        sizeBytes = if (f.exists() && f.isFile) f.length() else 0L,
                        isProtected = isProtectedPath(rel) || isProtectedPath(f.absolutePath)
                    )
                }
                val modsUpdateRpf = File(dir, "mods/update/update.rpf")
                val directUpdateRpf = File(dir, "update/update.rpf")
                val hasModsUpdate = modsUpdateRpf.exists() || File(dir, "mods/update/android/dlcpacks").exists()
                val hasDirectUpdate = directUpdateRpf.exists() || File(dir, "update/android/dlcpacks").exists()
                val layout = when {
                    hasModsUpdate -> KnvjTargetLayout.MODS_UPDATE
                    hasDirectUpdate -> KnvjTargetLayout.DIRECT_UPDATE
                    else -> KnvjTargetLayout.CUSTOM_FOLDER
                }
                val activeUpdateFile = when {
                    modsUpdateRpf.exists() -> modsUpdateRpf
                    directUpdateRpf.exists() -> directUpdateRpf
                    hasModsUpdate -> modsUpdateRpf
                    else -> directUpdateRpf
                }
                val dlcPacks = if (hasModsUpdate) "${dir.absolutePath}/mods/update/android/dlcpacks" else "${dir.absolutePath}/update/android/dlcpacks"
                val dlclistFile = listOf(
                    File(dir, "mods/update/common/data/dlclist.xml"),
                    File(dir, "update/common/data/dlclist.xml"),
                    File(dir, "common/data/dlclist.xml")
                ).firstOrNull { it.exists() && it.isFile }
                val dlclistPathLabel = dlclistFile?.absolutePath
                    ?: if (hasModsUpdate) "${dir.absolutePath}/mods/update/common/data/dlclist.xml" else "${dir.absolutePath}/common/data/dlclist.xml"

                return KnvjGameTargetReport(
                    detected = true,
                    sourceKind = "auto_storage",
                    rootLabel = dir.name,
                    rootPathOrUri = dir.absolutePath,
                    layout = layout,
                    engineModeLabel = engineLabel,
                    activeUpdateRpfPath = activeUpdateFile.absolutePath,
                    resolvedUpdateRpfExists = activeUpdateFile.exists() && activeUpdateFile.isFile,
                    activeDlcPacksPath = dlcPacks,
                    dlclistPath = dlclistPathLabel,
                    resolvedDlclistPathOrUri = dlclistFile?.absolutePath ?: "",
                    resolvedDlclistIsSaf = false,
                    resolvedDlclistExists = dlclistFile != null,
                    obbReadOnlyPresent = obbPresent,
                    targetFiles = files,
                    checkedAtMs = now
                )
            }
        }

        // 2. Optional SAF tree fallback if Scoped Storage blocks direct /storage paths
        if (!safTreeUriStr.isNullOrBlank()) {
            val treeReport = runCatching { inspectSafTreeTarget(context, Uri.parse(safTreeUriStr), now, engineLabel, obbPresent) }.getOrNull()
            if (treeReport != null && treeReport.detected) {
                return treeReport
            }
        }

        return KnvjGameTargetReport(
            detected = false,
            sourceKind = "none",
            rootLabel = "Menunggu izin / folder data $TARGET_PACKAGE",
            rootPathOrUri = "",
            layout = KnvjTargetLayout.NOT_FOUND,
            engineModeLabel = engineLabel,
            activeUpdateRpfPath = "Auto-resolve: mods/update/update.rpf / update/update.rpf (${gameVersion.engineLib})",
            resolvedUpdateRpfExists = false,
            activeDlcPacksPath = "Auto-resolve: mods/update/android/dlcpacks",
            dlclistPath = "Auto-resolve: common/data/dlclist.xml",
            obbReadOnlyPresent = obbPresent,
            targetFiles = emptyList(),
            checkedAtMs = now
        )
    }

    private fun inspectSafTreeTarget(
        context: Context,
        treeUri: Uri,
        now: Long,
        engineLabel: String,
        obbPresent: Boolean
    ): KnvjGameTargetReport? {
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val rootDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
        val rootName = queryDocDisplayName(context, rootDocUri) ?: treeDocId

        val files = KEY_TARGET_SPECS.map { (id, label, rel) ->
            val found = findSafChildByPath(context, treeUri, treeDocId, rel.split('/'))
            KnvjTargetFileInfo(
                id = id,
                label = label,
                relativePath = rel,
                resolvedPathOrUri = found?.first?.toString() ?: "",
                isSafUri = true,
                exists = found != null,
                sizeBytes = found?.second ?: 0L,
                isProtected = isProtectedPath(rel)
            )
        }
        val modsRpf = files.firstOrNull { it.id == "mods_update_rpf" }
        val directRpf = files.firstOrNull { it.id == "update_rpf" }
        val modsExists = (modsRpf?.exists == true) ||
            findSafChildByPath(context, treeUri, treeDocId, listOf("mods", "update", "android", "dlcpacks")) != null
        val directExists = (directRpf?.exists == true) ||
            findSafChildByPath(context, treeUri, treeDocId, listOf("update", "android", "dlcpacks")) != null
        val layout = when {
            modsExists -> KnvjTargetLayout.MODS_UPDATE
            directExists -> KnvjTargetLayout.DIRECT_UPDATE
            else -> KnvjTargetLayout.CUSTOM_FOLDER
        }
        val resolvedRpfExists = (modsRpf?.exists == true) || (directRpf?.exists == true)
        val resolvedDlclist = listOf("mods_dlclist_xml", "update_dlclist_xml", "dlclist_xml")
            .firstNotNullOfOrNull { id -> files.firstOrNull { it.id == id && it.exists } }

        return KnvjGameTargetReport(
            detected = true,
            sourceKind = "saf_tree",
            rootLabel = "SAF: $rootName",
            rootPathOrUri = treeUri.toString(),
            layout = layout,
            engineModeLabel = "$engineLabel (Fallback SAF)",
            activeUpdateRpfPath = if (modsExists) "$rootName/mods/update/update.rpf" else "$rootName/update/update.rpf",
            resolvedUpdateRpfExists = resolvedRpfExists,
            activeDlcPacksPath = if (modsExists) "$rootName/mods/update/android/dlcpacks" else "$rootName/update/android/dlcpacks",
            dlclistPath = resolvedDlclist?.let { "$rootName/${it.relativePath}" } ?: "$rootName/common/data/dlclist.xml",
            resolvedDlclistPathOrUri = resolvedDlclist?.resolvedPathOrUri ?: "",
            resolvedDlclistIsSaf = true,
            resolvedDlclistExists = resolvedDlclist != null,
            obbReadOnlyPresent = obbPresent,
            targetFiles = files,
            checkedAtMs = now
        )
    }

    fun createBackupFromTargetFile(
        context: Context,
        target: KnvjTargetFileInfo
    ): KnvjStageResult<KnvjBackupRecord> {
        if (target.isProtected || isProtectedPath(target.relativePath) || isProtectedPath(target.resolvedPathOrUri)) {
            return KnvjStageResult(
                ok = false,
                code = "ERR_ARCHIVES_PROTECTED",
                message = "Ditolak: area sensitif Archives/obb dilindungi dari operasi backup/tulis."
            )
        }
        if (!target.exists || target.resolvedPathOrUri.isBlank()) {
            return KnvjStageResult(
                ok = false,
                code = "ERR_TARGET_MISSING",
                message = "File target tidak ditemukan di perangkat: ${target.relativePath}"
            )
        }
        return createBackupInternal(
            context = context,
            label = target.label,
            category = "game_target",
            origin = KnvjBackupOrigin.GAME_TARGET,
            targetPathOrUri = target.resolvedPathOrUri,
            targetIsSaf = target.isSafUri,
            openInput = {
                if (target.isSafUri) {
                    context.contentResolver.openInputStream(Uri.parse(target.resolvedPathOrUri))
                } else {
                    FileInputStream(File(target.resolvedPathOrUri))
                }
            }
        )
    }

    fun createBackupFromStagedPackage(
        context: Context,
        pkg: KnvjStagedPackage
    ): KnvjStageResult<KnvjBackupRecord> {
        val srcFile = File(pkg.stagedPath)
        if (!srcFile.exists() || !srcFile.isFile) {
            return KnvjStageResult(
                ok = false,
                code = "ERR_STAGED_MISSING",
                message = "File staging tidak ditemukan di disk: ${pkg.displayName}"
            )
        }
        if (isProtectedPath(pkg.stagedPath)) {
            return KnvjStageResult(
                ok = false,
                code = "ERR_ARCHIVES_PROTECTED",
                message = "Ditolak: jalur terlindungi."
            )
        }
        return createBackupInternal(
            context = context,
            label = pkg.displayName,
            category = "staging_${pkg.kind.label.lowercase(Locale.US)}",
            origin = KnvjBackupOrigin.STAGING_SNAPSHOT,
            targetPathOrUri = pkg.stagedPath,
            targetIsSaf = false,
            openInput = { FileInputStream(srcFile) }
        )
    }

    private fun createBackupInternal(
        context: Context,
        label: String,
        category: String,
        origin: KnvjBackupOrigin,
        targetPathOrUri: String,
        targetIsSaf: Boolean,
        openInput: () -> InputStream?
    ): KnvjStageResult<KnvjBackupRecord> {
        val id = UUID.randomUUID().toString()
        val safeName = label.replace(Regex("[^a-zA-Z0-9._-]+"), "_").trim('_').ifEmpty { "backup" }
        val bakFile = File(backupsDir(context), "${System.currentTimeMillis()}_${safeName}.bak")
        val tmpFile = File(backupsDir(context), "${bakFile.name}.tmp")

        return runCatching {
            val stream = openInput()
                ?: return KnvjStageResult(
                    ok = false,
                    code = "ERR_BACKUP_READ",
                    message = "Gagal membuka stream sumber untuk backup: $label"
                )

            val srcDigest = MessageDigest.getInstance("SHA-256")
            var written = 0L
            stream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        srcDigest.update(buf, 0, n)
                        output.write(buf, 0, n)
                        written += n
                    }
                    output.fd.sync()
                }
            }

            if (!tmpFile.renameTo(bakFile)) {
                tmpFile.copyTo(bakFile, overwrite = true)
                tmpFile.delete()
            }

            val shaBefore = srcDigest.digest().joinToString("") { "%02x".format(it) }
            val bakSha = computeFileSha256(bakFile)
            if (bakSha != shaBefore) {
                bakFile.delete()
                return KnvjStageResult(
                    ok = false,
                    code = "ERR_BACKUP_SHA_MISMATCH",
                    message = "Verifikasi pasca-salin gagal: SHA-256 backup tidak cocok dengan sumber."
                )
            }

            val record = KnvjBackupRecord(
                id = id,
                label = label,
                category = category,
                origin = origin,
                targetPathOrUri = targetPathOrUri,
                targetIsSaf = targetIsSaf,
                backupFilePath = bakFile.absolutePath,
                sizeBytes = written,
                sha256Before = shaBefore,
                backupSha256 = bakSha,
                lastVerifiedSha256 = bakSha,
                lastVerifiedStatus = KnvjIntegrityStatus.IDENTICAL,
                lastVerifiedAtMs = System.currentTimeMillis(),
                createdAtMs = System.currentTimeMillis()
            )
            KnvjStageResult(
                ok = true,
                code = "BACKUP_CREATED",
                message = "Backup tersimpan & terverifikasi: $label (${KnvjStorage.formatBytes(written)})",
                data = record
            )
        }.getOrElse { err ->
            tmpFile.delete()
            bakFile.delete()
            KnvjStageResult(
                ok = false,
                code = "ERR_BACKUP_IO",
                message = "Gagal membuat cadangan $label: ${err.message ?: "unknown"}"
            )
        }
    }

    fun restoreBackup(
        context: Context,
        record: KnvjBackupRecord,
        confirmed: Boolean
    ): KnvjStageResult<Pair<String, String>> {
        if (!confirmed) {
            return KnvjStageResult(
                ok = false,
                code = "ERR_CONFIRMATION_REQUIRED",
                message = "Konfirmasi eksplisit wajib sebelum melakukan restore."
            )
        }
        if (isProtectedPath(record.targetPathOrUri)) {
            return KnvjStageResult(
                ok = false,
                code = "ERR_ARCHIVES_PROTECTED",
                message = "Restore diblokir: area sensitif Archives/obb dilindungi."
            )
        }
        val bakFile = File(record.backupFilePath)
        if (!bakFile.exists() || !bakFile.isFile) {
            return KnvjStageResult(
                ok = false,
                code = "ERR_BACKUP_MISSING",
                message = "File cadangan tidak ditemukan di disk: ${record.label}"
            )
        }

        return runCatching {
            val actualBakSha = computeFileSha256(bakFile)
            if (actualBakSha != record.backupSha256) {
                return KnvjStageResult(
                    ok = false,
                    code = "ERR_BACKUP_CORRUPT",
                    message = "Restore dibatalkan: file .bak rusak atau SHA-256 tidak cocok."
                )
            }

            // Compute SHA-256 of current target before overwriting + create pre-restore safety snapshot
            val shaBeforeRestore = readTargetSha256(context, record) ?: "missing"
            savePreRestoreSafetySnapshot(context, record)

            if (record.targetIsSaf) {
                val uri = Uri.parse(record.targetPathOrUri)
                val out = context.contentResolver.openOutputStream(uri, "wt")
                    ?: return KnvjStageResult(
                        ok = false,
                        code = "ERR_RESTORE_WRITE",
                        message = "Gagal membuka stream tulis SAF ke target."
                    )
                out.use { output ->
                    FileInputStream(bakFile).use { input ->
                        input.copyTo(output, 16 * 1024)
                    }
                }
            } else {
                val targetFile = File(record.targetPathOrUri)
                targetFile.parentFile?.mkdirs()
                val tmpTarget = File(targetFile.parentFile, "${targetFile.name}.knvj_restore.tmp")
                FileInputStream(bakFile).use { input ->
                    FileOutputStream(tmpTarget).use { output ->
                        input.copyTo(output, 16 * 1024)
                        output.fd.sync()
                    }
                }
                if (!tmpTarget.renameTo(targetFile)) {
                    tmpTarget.copyTo(targetFile, overwrite = true)
                    tmpTarget.delete()
                }
            }

            val shaAfterRestore = readTargetSha256(context, record) ?: ""
            if (shaAfterRestore != record.backupSha256) {
                return KnvjStageResult(
                    ok = false,
                    code = "ERR_RESTORE_VERIFY_FAILED",
                    message = "Peringatan: SHA-256 target pasca-restore tidak cocok dengan cadangan."
                )
            }

            KnvjStageResult(
                ok = true,
                code = "BACKUP_RESTORED",
                message = "Restore sukses & terverifikasi SHA-256: ${record.label}",
                data = shaBeforeRestore to shaAfterRestore
            )
        }.getOrElse { err ->
            KnvjStageResult(
                ok = false,
                code = "ERR_RESTORE_IO",
                message = "Restore gagal: ${err.message ?: "unknown"}"
            )
        }
    }

    fun verifyIntegrity(
        context: Context,
        backups: List<KnvjBackupRecord>,
        stagedPackages: List<KnvjStagedPackage>
    ): Pair<List<KnvjBackupRecord>, KnvjVerifyReport> {
        val now = System.currentTimeMillis()
        var validCount = 0
        var modifiedCount = 0
        var missingCount = 0
        var corruptCount = 0
        val items = mutableListOf<KnvjVerifyItemResult>()

        val updatedBackups = backups.map { rec ->
            if (isProtectedPath(rec.targetPathOrUri)) {
                items.add(
                    KnvjVerifyItemResult(
                        backupId = rec.id,
                        label = rec.label,
                        status = KnvjIntegrityStatus.PROTECTED_BLOCKED,
                        backupShaOk = false,
                        currentTargetSha = "",
                        detail = "Jalur terlindungi (Archives/obb)"
                    )
                )
                return@map rec.copy(lastVerifiedStatus = KnvjIntegrityStatus.PROTECTED_BLOCKED, lastVerifiedAtMs = now)
            }

            val bakFile = File(rec.backupFilePath)
            if (!bakFile.exists() || !bakFile.isFile) {
                missingCount++
                items.add(
                    KnvjVerifyItemResult(
                        backupId = rec.id,
                        label = rec.label,
                        status = KnvjIntegrityStatus.BACKUP_MISSING,
                        backupShaOk = false,
                        currentTargetSha = "",
                        detail = "File .bak hilang dari penyimpanan aplikasi"
                    )
                )
                return@map rec.copy(lastVerifiedStatus = KnvjIntegrityStatus.BACKUP_MISSING, lastVerifiedAtMs = now)
            }

            val actualBakSha = runCatching { computeFileSha256(bakFile) }.getOrNull()
            if (actualBakSha != rec.backupSha256) {
                corruptCount++
                items.add(
                    KnvjVerifyItemResult(
                        backupId = rec.id,
                        label = rec.label,
                        status = KnvjIntegrityStatus.BACKUP_CORRUPT,
                        backupShaOk = false,
                        currentTargetSha = "",
                        detail = "Checksum file .bak berubah dari SHA-256 asli"
                    )
                )
                return@map rec.copy(
                    lastVerifiedSha256 = actualBakSha ?: "",
                    lastVerifiedStatus = KnvjIntegrityStatus.BACKUP_CORRUPT,
                    lastVerifiedAtMs = now
                )
            }

            val targetSha = readTargetSha256(context, rec)
            val status = when {
                targetSha == null -> {
                    missingCount++
                    KnvjIntegrityStatus.TARGET_MISSING
                }
                targetSha == rec.backupSha256 -> {
                    validCount++
                    KnvjIntegrityStatus.IDENTICAL
                }
                else -> {
                    modifiedCount++
                    KnvjIntegrityStatus.TARGET_MODIFIED
                }
            }
            val detail = when (status) {
                KnvjIntegrityStatus.IDENTICAL -> "File .bak & target identik (${rec.backupSha256.take(12)}…)"
                KnvjIntegrityStatus.TARGET_MODIFIED -> "Backup sehat; file target berbeda (${targetSha?.take(12)}…)"
                KnvjIntegrityStatus.TARGET_MISSING -> "Backup sehat; file target tidak ditemukan"
                else -> status.label
            }
            items.add(
                KnvjVerifyItemResult(
                    backupId = rec.id,
                    label = rec.label,
                    status = status,
                    backupShaOk = true,
                    currentTargetSha = targetSha ?: "",
                    detail = detail
                )
            )
            rec.copy(
                lastVerifiedSha256 = targetSha ?: "",
                lastVerifiedStatus = status,
                lastVerifiedAtMs = now
            )
        }

        var stagedValid = 0
        var stagedBroken = 0
        stagedPackages.forEach { pkg ->
            val f = File(pkg.stagedPath)
            val ok = f.exists() && f.isFile && runCatching { computeFileSha256(f) == pkg.sha256 }.getOrDefault(false)
            if (ok) stagedValid++ else stagedBroken++
        }

        val report = KnvjVerifyReport(
            checkedAtMs = now,
            totalBackups = backups.size,
            validCount = validCount,
            modifiedCount = modifiedCount,
            missingCount = missingCount,
            corruptCount = corruptCount,
            stagedValidCount = stagedValid,
            stagedBrokenCount = stagedBroken,
            items = items
        )
        return updatedBackups to report
    }

    fun deleteBackup(record: KnvjBackupRecord, confirmed: Boolean): KnvjStageResult<Unit> {
        if (!confirmed) {
            return KnvjStageResult(
                ok = false,
                code = "ERR_CONFIRMATION_REQUIRED",
                message = "Konfirmasi eksplisit wajib sebelum menghapus cadangan."
            )
        }
        runCatching { File(record.backupFilePath).delete() }
        return KnvjStageResult(
            ok = true,
            code = "BACKUP_DELETED",
            message = "Cadangan dihapus: ${record.label}"
        )
    }

    fun encodeBackupsJson(backups: List<KnvjBackupRecord>): JSONArray {
        val arr = JSONArray()
        backups.forEach { b ->
            arr.put(
                JSONObject()
                    .put("id", b.id)
                    .put("label", b.label)
                    .put("category", b.category)
                    .put("origin", b.origin.name)
                    .put("targetPathOrUri", b.targetPathOrUri)
                    .put("targetIsSaf", b.targetIsSaf)
                    .put("backupFilePath", b.backupFilePath)
                    .put("sizeBytes", b.sizeBytes)
                    .put("sha256Before", b.sha256Before)
                    .put("backupSha256", b.backupSha256)
                    .put("lastVerifiedSha256", b.lastVerifiedSha256)
                    .put("lastVerifiedStatus", b.lastVerifiedStatus.name)
                    .put("lastVerifiedAtMs", b.lastVerifiedAtMs)
                    .put("createdAtMs", b.createdAtMs)
            )
        }
        return arr
    }

    fun decodeBackupsJson(arr: JSONArray?): List<KnvjBackupRecord> {
        if (arr == null) return emptyList()
        val list = mutableListOf<KnvjBackupRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            list.add(
                KnvjBackupRecord(
                    id = o.optString("id"),
                    label = o.optString("label"),
                    category = o.optString("category", "game_target"),
                    origin = runCatching {
                        KnvjBackupOrigin.valueOf(o.optString("origin", KnvjBackupOrigin.STAGING_SNAPSHOT.name))
                    }.getOrDefault(KnvjBackupOrigin.STAGING_SNAPSHOT),
                    targetPathOrUri = o.optString("targetPathOrUri"),
                    targetIsSaf = o.optBoolean("targetIsSaf", false),
                    backupFilePath = o.optString("backupFilePath"),
                    sizeBytes = o.optLong("sizeBytes"),
                    sha256Before = o.optString("sha256Before"),
                    backupSha256 = o.optString("backupSha256"),
                    lastVerifiedSha256 = o.optString("lastVerifiedSha256"),
                    lastVerifiedStatus = runCatching {
                        KnvjIntegrityStatus.valueOf(o.optString("lastVerifiedStatus", KnvjIntegrityStatus.UNVERIFIED.name))
                    }.getOrDefault(KnvjIntegrityStatus.UNVERIFIED),
                    lastVerifiedAtMs = o.optLong("lastVerifiedAtMs"),
                    createdAtMs = o.optLong("createdAtMs")
                )
            )
        }
        return list
    }

    private fun savePreRestoreSafetySnapshot(context: Context, record: KnvjBackupRecord) {
        runCatching {
            val input = if (record.targetIsSaf) {
                context.contentResolver.openInputStream(Uri.parse(record.targetPathOrUri))
            } else {
                val f = File(record.targetPathOrUri)
                if (f.exists() && f.isFile) FileInputStream(f) else null
            } ?: return
            val dest = File(safetyDir(context), "pre_restore_${System.currentTimeMillis()}_${record.id.take(8)}.bak")
            input.use { src ->
                FileOutputStream(dest).use { out -> src.copyTo(out, 16 * 1024) }
            }
            // Keep at most 10 latest safety snapshots
            val all = safetyDir(context).listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
            all.drop(10).forEach { it.delete() }
        }
    }

    private fun readTargetSha256(context: Context, record: KnvjBackupRecord): String? {
        return runCatching {
            if (record.targetIsSaf) {
                context.contentResolver.openInputStream(Uri.parse(record.targetPathOrUri))?.use {
                    computeStreamSha256(it)
                }
            } else {
                val f = File(record.targetPathOrUri)
                if (f.exists() && f.isFile) computeFileSha256(f) else null
            }
        }.getOrNull()
    }

    fun computeFileSha256(file: File): String =
        FileInputStream(file).use { computeStreamSha256(it) }

    private fun computeStreamSha256(stream: InputStream): String {
        val md = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(16 * 1024)
        while (true) {
            val n = stream.read(buf)
            if (n <= 0) break
            md.update(buf, 0, n)
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    private fun findSafChildByPath(
        context: Context,
        treeUri: Uri,
        parentDocId: String,
        segments: List<String>
    ): Pair<Uri, Long>? {
        var currentDocId = parentDocId
        var lastSize = 0L
        for (i in segments.indices) {
            val seg = segments[i]
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, currentDocId)
            var matchedDocId: String? = null
            var matchedMime: String? = null
            var matchedSize = 0L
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
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    val name = cursor.getString(1) ?: continue
                    if (name.equals(seg, ignoreCase = true)) {
                        matchedDocId = cursor.getString(0)
                        matchedMime = cursor.getString(2)
                        matchedSize = cursor.getLong(3)
                        break
                    }
                }
            }
            if (matchedDocId == null) return null
            val isDir = matchedMime == DocumentsContract.Document.MIME_TYPE_DIR
            if (i < segments.lastIndex && !isDir) return null
            currentDocId = matchedDocId!!
            lastSize = matchedSize
        }
        return DocumentsContract.buildDocumentUriUsingTree(treeUri, currentDocId) to lastSize
    }

    private fun queryDocDisplayName(context: Context, docUri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                docUri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null
            )?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }
}
