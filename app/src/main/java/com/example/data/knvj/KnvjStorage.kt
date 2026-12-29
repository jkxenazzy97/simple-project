package com.example.data.knvj

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream

enum class KnvjPickPurpose {
    IMPOR_MOD,
    CRASH_LOG
}

enum class KnvjPackageKind(val label: String) {
    ZIP("ZIP"),
    OIV("OIV"),
    RPF("RPF"),
    SEVEN_Z("7Z"),
    YFT("YFT"),
    YTD("YTD"),
    META("META"),
    AUDIO("AUDIO"),
    OTHER("FILE")
}

data class KnvjStagedPackage(
    val id: String,
    val displayName: String,
    val sourceUri: String,
    val stagedPath: String,
    val mimeType: String,
    val sizeBytes: Long,
    val sha256: String,
    val kind: KnvjPackageKind,
    val providerType: String,
    val zipEntries: List<String>,
    val totalZipEntries: Int,
    val stagedAtMs: Long
)

data class KnvjStageHistoryEntry(
    val id: String,
    val action: String,
    val fileName: String,
    val code: String,
    val ok: Boolean,
    val detail: String,
    val sha256: String = "",
    val sizeBytes: Long = 0L,
    val timestampMs: Long
)

data class KnvjStorageStatus(
    val granted: Boolean,
    val isAndroid11Plus: Boolean,
    val stagingDirPath: String,
    val stagingBytes: Long,
    val stagingCount: Int
)

data class KnvjStageResult<T>(
    val ok: Boolean,
    val code: String,
    val message: String,
    val data: T? = null
)

/**
 * KNVJ Mod Stage 1 ONLY:
 * - Android storage permission check & intent request
 * - SAF document validation & safe copy into app-private staging directory
 * - Real SHA-256 digest + ZIP entry listing with strict Zip Slip / path-traversal rejection
 * - Persistent staged package & history catalog (`filesDir/knvj_stage_state.json`)
 * - Strictly ZERO writes to any GTA V game files.
 */
object KnvjStorage {
    const val MAX_STAGE_BYTES = 512L * 1024L * 1024L // 512 MiB
    const val MAX_ZIP_ENTRIES = 512
    const val MAX_ZIP_EXPANDED_BYTES = 512L * 1024L * 1024L

    fun stagingDir(context: Context): File =
        File(context.filesDir, "knvj_staging").apply { mkdirs() }

    private fun stateFile(context: Context): File =
        File(context.filesDir, "knvj_stage_state.json")

    fun hasStoragePermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            val readOk = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            val writeOk = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            readOk && writeOk
        }
    }

    fun getStorageStatus(context: Context, stagedCount: Int = 0): KnvjStorageStatus {
        val dir = stagingDir(context)
        val totalBytes = dir.listFiles()?.filter { it.isFile }?.sumOf { it.length() } ?: 0L
        return KnvjStorageStatus(
            granted = hasStoragePermission(context),
            isAndroid11Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R,
            stagingDirPath = dir.absolutePath,
            stagingBytes = totalBytes,
            stagingCount = stagedCount
        )
    }

    fun requestAllFilesAccessSettings(context: Context): KnvjStageResult<Unit> {
        return runCatching<KnvjStageResult<Unit>> {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
            KnvjStageResult<Unit>(true, "STORAGE_SETTINGS_OPENED", "Membuka pengaturan izin penyimpanan Android…")
        }.getOrElse { err ->
            KnvjStageResult<Unit>(false, "ERR_STORAGE_INTENT", "Gagal membuka pengaturan izin: ${err.message ?: "unknown"}")
        }
    }

    fun guessKind(fileName: String): KnvjPackageKind {
        val low = fileName.lowercase(Locale.US).trim()
        return when {
            low.endsWith(".zip") -> KnvjPackageKind.ZIP
            low.endsWith(".oiv") -> KnvjPackageKind.OIV
            low.endsWith(".rpf") -> KnvjPackageKind.RPF
            low.endsWith(".7z") -> KnvjPackageKind.SEVEN_Z
            low.endsWith(".yft") -> KnvjPackageKind.YFT
            low.endsWith(".ytd") -> KnvjPackageKind.YTD
            low.endsWith(".meta") || low.endsWith(".xml") || low.endsWith(".dat") -> KnvjPackageKind.META
            low.endsWith(".mp3") || low.endsWith(".ogg") || low.endsWith(".wav") || low.endsWith(".awc") -> KnvjPackageKind.AUDIO
            else -> KnvjPackageKind.OTHER
        }
    }

    fun stageUri(context: Context, uri: Uri): KnvjStageResult<KnvjStagedPackage> {
        val uriStr = uri.toString()
        val lowUri = uriStr.lowercase(Locale.US)
        val provider = when {
            lowUri.contains("zarchiver") -> "zarchiver"
            lowUri.startsWith("content://") -> "saf_document"
            else -> "file"
        }
        if (lowUri.startsWith("invalid://") || (provider == "zarchiver" && lowUri.contains("denied"))) {
            return KnvjStageResult(
                ok = false,
                code = "ERR_URI_REJECTED",
                message = "Paket ditolak: URI dari $provider tidak dapat dibaca."
            )
        }

        val rawName = queryDisplayName(context, uri) ?: "mod_${System.currentTimeMillis()}"
        val cleanName = rawName.substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("[^a-zA-Z0-9._\\- ]+"), "_")
            .trim()
            .ifEmpty { "mod_${System.currentTimeMillis()}" }
        val kind = guessKind(cleanName)
        val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
        val destDir = stagingDir(context)
        val stagedFile = File(destDir, "${System.currentTimeMillis()}_${cleanName.replace(' ', '_')}")

        return runCatching {
            val stream = context.contentResolver.openInputStream(uri)
                ?: return KnvjStageResult(
                    ok = false,
                    code = "ERR_URI_UNREADABLE",
                    message = "Gagal membuka stream file ($cleanName). Pilih ulang melalui pemilih dokumen sistem."
                )

            val md = MessageDigest.getInstance("SHA-256")
            var totalBytes = 0L
            stream.use { input ->
                FileOutputStream(stagedFile).use { output ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        totalBytes += n
                        if (totalBytes > MAX_STAGE_BYTES) {
                            stagedFile.delete()
                            return KnvjStageResult(
                                ok = false,
                                code = "ERR_FILE_TOO_LARGE",
                                message = "Ditolak: ukuran file melebihi batas aman staging (512 MiB)."
                            )
                        }
                        md.update(buf, 0, n)
                        output.write(buf, 0, n)
                    }
                }
            }

            val sha256 = md.digest().joinToString("") { "%02x".format(it) }
            val entries = mutableListOf<String>()
            var totalEntries = 0

            if (kind == KnvjPackageKind.ZIP || kind == KnvjPackageKind.OIV) {
                val (err, counted) = inspectZipSafely(stagedFile, entries)
                totalEntries = counted
                if (err != null) {
                    stagedFile.delete()
                    return KnvjStageResult(
                        ok = false,
                        code = "ERR_PATH_TRAVERSAL",
                        message = err
                    )
                }
            }

            val pkg = KnvjStagedPackage(
                id = UUID.randomUUID().toString(),
                displayName = cleanName,
                sourceUri = uriStr,
                stagedPath = stagedFile.absolutePath,
                mimeType = mime,
                sizeBytes = totalBytes,
                sha256 = sha256,
                kind = kind,
                providerType = provider,
                zipEntries = entries.take(200),
                totalZipEntries = totalEntries,
                stagedAtMs = System.currentTimeMillis()
            )
            KnvjStageResult(
                ok = true,
                code = "STAGED_OK",
                message = "Disalin ke staging: $cleanName (${formatBytes(totalBytes)})",
                data = pkg
            )
        }.getOrElse { err ->
            stagedFile.delete()
            KnvjStageResult(
                ok = false,
                code = "ERR_STAGE_IO",
                message = "Gagal menyalin ke staging: ${err.message ?: "unknown"}"
            )
        }
    }

    /**
     * Reads ZIP entries without extracting and rejects Zip Slip / path traversal.
     */
    fun inspectZipSafely(zipFile: File, outEntries: MutableList<String>): Pair<String?, Int> {
        val virtualRoot = File("/knvj_virtual_root").canonicalFile
        var entryCount = 0
        var fileCount = 0
        var expandedBytes = 0L
        return runCatching {
            ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
                while (true) {
                    val entry = zis.nextEntry ?: break
                    entryCount++
                    if (entryCount > MAX_ZIP_ENTRIES) {
                        return "Arsip ditolak: jumlah entri melebihi batas aman ($MAX_ZIP_ENTRIES)." to fileCount
                    }
                    val name = entry.name
                    if (name.startsWith("/") || name.startsWith("\\") || name.contains("..") || name.contains(":\\")) {
                        return "Arsip ditolak: terdeteksi path traversal ($name)." to fileCount
                    }
                    val resolved = File(virtualRoot, name).canonicalFile
                    if (!resolved.path.startsWith(virtualRoot.path + File.separator) && resolved != virtualRoot) {
                        return "Arsip ditolak: entri keluar dari folder tujuan ($name)." to fileCount
                    }
                    if (!entry.isDirectory) {
                        fileCount++
                        outEntries.add(name)
                        if (entry.size > 0L) expandedBytes += entry.size
                        if (expandedBytes > MAX_ZIP_EXPANDED_BYTES) {
                            return "Arsip ditolak: ukuran ekspansi melebihi batas aman (512 MiB)." to fileCount
                        }
                    }
                    zis.closeEntry()
                }
            }
            null to fileCount
        }.getOrElse { err ->
            "Arsip ZIP tidak valid atau rusak: ${err.message ?: "error"}" to fileCount
        }
    }

    data class KnvjPersistedSnapshot(
        val stagedPackages: List<KnvjStagedPackage> = emptyList(),
        val history: List<KnvjStageHistoryEntry> = emptyList(),
        val backups: List<KnvjBackupRecord> = emptyList(),
        val installedMods: List<KnvjInstalledModRecord> = emptyList(),
        val safGameTreeUri: String = ""
    )

    fun loadPersistedState(context: Context): Pair<List<KnvjStagedPackage>, List<KnvjStageHistoryEntry>> {
        val snap = loadPersistedFullState(context)
        return snap.stagedPackages to snap.history
    }

    fun savePersistedState(
        context: Context,
        stagedPackages: List<KnvjStagedPackage>,
        history: List<KnvjStageHistoryEntry>
    ) {
        val current = loadPersistedFullState(context)
        savePersistedFullState(
            context = context,
            stagedPackages = stagedPackages,
            history = history,
            backups = current.backups,
            installedMods = current.installedMods,
            safGameTreeUri = current.safGameTreeUri
        )
    }

    fun loadPersistedFullState(context: Context): KnvjPersistedSnapshot {
        val f = stateFile(context)
        if (!f.exists()) return KnvjPersistedSnapshot()
        return runCatching {
            val root = JSONObject(f.readText())
            val staged = mutableListOf<KnvjStagedPackage>()
            root.optJSONArray("stagedPackages")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val stagedPath = o.optString("stagedPath")
                    if (stagedPath.isNotBlank() && File(stagedPath).exists()) {
                        val entriesArr = o.optJSONArray("zipEntries")
                        val entries = buildList {
                            if (entriesArr != null) {
                                for (j in 0 until entriesArr.length()) {
                                    add(entriesArr.getString(j))
                                }
                            }
                        }
                        staged.add(
                            KnvjStagedPackage(
                                id = o.optString("id"),
                                displayName = o.optString("displayName"),
                                sourceUri = o.optString("sourceUri"),
                                stagedPath = stagedPath,
                                mimeType = o.optString("mimeType", "application/octet-stream"),
                                sizeBytes = o.optLong("sizeBytes"),
                                sha256 = o.optString("sha256"),
                                kind = runCatching {
                                    KnvjPackageKind.valueOf(o.optString("kind", KnvjPackageKind.OTHER.name))
                                }.getOrDefault(KnvjPackageKind.OTHER),
                                providerType = o.optString("providerType", "saf_document"),
                                zipEntries = entries,
                                totalZipEntries = o.optInt("totalZipEntries", entries.size),
                                stagedAtMs = o.optLong("stagedAtMs")
                            )
                        )
                    }
                }
            }
            val history = mutableListOf<KnvjStageHistoryEntry>()
            root.optJSONArray("history")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    history.add(
                        KnvjStageHistoryEntry(
                            id = o.optString("id"),
                            action = o.optString("action"),
                            fileName = o.optString("fileName"),
                            code = o.optString("code"),
                            ok = o.optBoolean("ok"),
                            detail = o.optString("detail"),
                            sha256 = o.optString("sha256"),
                            sizeBytes = o.optLong("sizeBytes"),
                            timestampMs = o.optLong("timestampMs")
                        )
                    )
                }
            }
            val backups = KnvjBackupStore.decodeBackupsJson(root.optJSONArray("backups"))
            val installed = KnvjCarInstaller.decodeInstalledModsJson(root.optJSONArray("installedMods"))
            val safTree = root.optString("safGameTreeUri", "")
            KnvjPersistedSnapshot(
                stagedPackages = staged,
                history = history,
                backups = backups,
                installedMods = installed,
                safGameTreeUri = safTree
            )
        }.getOrDefault(KnvjPersistedSnapshot())
    }

    fun savePersistedFullState(
        context: Context,
        stagedPackages: List<KnvjStagedPackage>,
        history: List<KnvjStageHistoryEntry>,
        backups: List<KnvjBackupRecord>,
        installedMods: List<KnvjInstalledModRecord> = emptyList(),
        safGameTreeUri: String
    ) {
        runCatching {
            val stagedArr = JSONArray()
            stagedPackages.forEach { p ->
                val entriesArr = JSONArray()
                p.zipEntries.forEach { entriesArr.put(it) }
                stagedArr.put(
                    JSONObject()
                        .put("id", p.id)
                        .put("displayName", p.displayName)
                        .put("sourceUri", p.sourceUri)
                        .put("stagedPath", p.stagedPath)
                        .put("mimeType", p.mimeType)
                        .put("sizeBytes", p.sizeBytes)
                        .put("sha256", p.sha256)
                        .put("kind", p.kind.name)
                        .put("providerType", p.providerType)
                        .put("zipEntries", entriesArr)
                        .put("totalZipEntries", p.totalZipEntries)
                        .put("stagedAtMs", p.stagedAtMs)
                )
            }
            val histArr = JSONArray()
            history.take(150).forEach { h ->
                histArr.put(
                    JSONObject()
                        .put("id", h.id)
                        .put("action", h.action)
                        .put("fileName", h.fileName)
                        .put("code", h.code)
                        .put("ok", h.ok)
                        .put("detail", h.detail)
                        .put("sha256", h.sha256)
                        .put("sizeBytes", h.sizeBytes)
                        .put("timestampMs", h.timestampMs)
                )
            }
            val root = JSONObject()
                .put("stagedPackages", stagedArr)
                .put("history", histArr)
                .put("backups", KnvjBackupStore.encodeBackupsJson(backups))
                .put("installedMods", KnvjCarInstaller.encodeInstalledModsJson(installedMods))
                .put("safGameTreeUri", safGameTreeUri)
            val target = stateFile(context)
            val tmp = File(context.filesDir, "knvj_stage_state.json.tmp")
            tmp.writeText(root.toString())
            if (!tmp.renameTo(target)) {
                target.writeText(root.toString())
                tmp.delete()
            }
        }
    }

    fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KiB", bytes / 1024.0)
            bytes < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.1f MiB", bytes / (1024.0 * 1024.0))
            else -> String.format(Locale.US, "%.2f GiB", bytes / (1024.0 * 1024.0 * 1024.0))
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        if (uri.scheme == "content") {
            runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) return c.getString(idx)
                    }
                }
            }
        }
        return uri.lastPathSegment
    }
}
