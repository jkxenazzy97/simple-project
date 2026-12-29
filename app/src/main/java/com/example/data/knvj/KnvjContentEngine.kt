package com.example.data.knvj

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import org.json.JSONArray
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream

enum class KnvjLiveryMode(val label: String) {
    REPLACE("Replace (.ytd)"),
    ADDON("Add-on (dlc.rpf)")
}

enum class KnvjLiverySlot(val code: String, val label: String) {
    AUTO("auto", "Auto (_sign_*)"),
    SIGN_1("sign_1", "Slot 1 (_sign_1)"),
    SIGN_2("sign_2", "Slot 2 (_sign_2)"),
    SIGN_3("sign_3", "Slot 3 (_sign_3)"),
    SIGN_4("sign_4", "Slot 4 (_sign_4)")
}

enum class KnvjRadioPreset(val fileName: String, val title: String, val isUserMusic: Boolean) {
    SELF_RADIO("User Music", "Self Radio (User Music)", true),
    CLASS_ROCK("RADIO_01_CLASS_ROCK.rpf", "Los Santos Rock (01)", false),
    POP("RADIO_02_POP.rpf", "Non-Stop-Pop FM (02)", false),
    HIPHOP_NEW("RADIO_03_HIPHOP_NEW.rpf", "Radio Los Santos (03)", false),
    PUNK("RADIO_04_PUNK.rpf", "Channel X (04)", false),
    TALK("RADIO_05_TALK_01.rpf", "WCTR Talk (05)", false),
    CUSTOM("CUSTOM_RADIO.rpf", "Kustom Bank (.rpf)", false)
}

data class KnvjLiveryPlan(
    val packageId: String,
    val packageName: String,
    val stagedPath: String,
    val stagedSha256: String,
    val targetCar: String,
    val slot: KnvjLiverySlot,
    val mode: KnvjLiveryMode,
    val readyToInstall: Boolean,
    val blockerCode: String = "",
    val blockerMessage: String = "",
    val payloadKind: String = "", // "ytd" | "dlc_rpf" | "zip_ytd"
    val entryInArchive: String = "",
    val supportingMetaFiles: List<String> = emptyList(),
    val targetDisplayPath: String = "",
    val dlclistPathOrUri: String = "",
    val dlclistEntryXml: String = "",
    val dlclistInUpdateRpfOnly: Boolean = false,
    val targetAlreadyExists: Boolean = false
)

data class KnvjSoundMappingReport(
    val packageId: String,
    val packageName: String,
    val stagedPath: String,
    val stagedSha256: String,
    val cleanPackName: String,
    val dlcEntryInArchive: String = "",
    val awcFiles: List<String> = emptyList(),
    val dat151Files: List<String> = emptyList(),
    val dat54Files: List<String> = emptyList(),
    val looseAudioFiles: List<String> = emptyList(),
    val readyToInstall: Boolean = false,
    val blockerCode: String = "",
    val blockerMessage: String = "",
    val targetDisplayPath: String = "",
    val dlclistPathOrUri: String = "",
    val dlclistEntryXml: String = "",
    val dlclistInUpdateRpfOnly: Boolean = false,
    val targetAlreadyExists: Boolean = false,
    val checkedAtMs: Long = 0L
)

data class KnvjRadioPlan(
    val packageId: String,
    val packageName: String,
    val stagedPath: String,
    val stagedSha256: String,
    val targetBankName: String,
    val isUserMusic: Boolean,
    val matchedAudioEntries: List<String> = emptyList(),
    val matchedRpfEntry: String = "",
    val readyToInstall: Boolean = false,
    val blockerCode: String = "",
    val blockerMessage: String = "",
    val targetDisplayPath: String = "",
    val targetAlreadyExists: Boolean = false
)

data class KnvjContentExecutionResult(
    val ok: Boolean,
    val code: String,
    val message: String,
    val installedMod: KnvjInstalledModRecord? = null,
    val newBackups: List<KnvjBackupRecord> = emptyList(),
    val rolledBack: Boolean = false
)

/**
 * KNVJ Mod Stage 5 Engine (Konten: Livery, Suara Mesin, Radio Kustom).
 * Built cleanly on Simple's auto-resolved `KnvjGameTargetReport` (no manual `update.rpf` picking):
 * - Validates staged payload types & rejects raw images for Livery (`ERR_RAW_IMAGE_NEEDS_YTD`).
 * - Protects `Archives/` and `obb/`.
 * - Performs mandatory `.bak` SHA-256 backup before overwriting any existing target or `dlclist.xml`.
 * - Verifies post-write SHA-256 and rolls back automatically on failure.
 * - Never auto-launches the game.
 */
object KnvjContentEngine {

    private val RAW_IMAGE_REGEX = Regex("\\.(png|jpe?g|webp|bmp)$", RegexOption.IGNORE_CASE)
    private val AUDIO_EXT_REGEX = Regex("\\.(mp3|ogg|wav|awc|flac|m4a)$", RegexOption.IGNORE_CASE)

    fun sanitizeName(raw: String, fallback: String): String {
        val cleaned = raw.substringBeforeLast('.')
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9_]+"), "_")
            .trim('_')
        return cleaned.ifEmpty { fallback }.take(40)
    }

    fun sanitizeRadioBankFileName(raw: String): String {
        val base = raw.trim().substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("[^a-zA-Z0-9._-]+"), "_")
        if (base.isBlank() || base == ".rpf") return "RADIO_01_CLASS_ROCK.rpf"
        return if (base.lowercase(Locale.US).endsWith(".rpf")) base else "$base.rpf"
    }

    // -------------------------------------------------------------------------
    // 1. LIVERY (`analyzeLiveryTarget`, `installLiveryWithRollback`)
    // -------------------------------------------------------------------------

    fun analyzeLiveryTarget(
        context: Context,
        pkg: KnvjStagedPackage,
        targetCarRaw: String,
        slot: KnvjLiverySlot,
        mode: KnvjLiveryMode,
        targetReport: KnvjGameTargetReport
    ): KnvjLiveryPlan {
        val cleanCar = sanitizeName(targetCarRaw, "")
        val resName = if (cleanCar.isNotBlank()) "${cleanCar}_livery" else sanitizeName(pkg.displayName, "knvj_livery")
        val dlclistXml = "<Item>dlcpacks:/$resName/</Item>"

        if (RAW_IMAGE_REGEX.containsMatchIn(pkg.displayName.trim())) {
            return KnvjLiveryPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetCar = cleanCar,
                slot = slot,
                mode = mode,
                readyToInstall = false,
                blockerCode = "ERR_RAW_IMAGE_NEEDS_YTD",
                blockerMessage = "File gambar mentah (.png/.jpg/.webp) tidak dapat dipasang langsung. Kemas tekstur livery ke file .ytd atau paket dlc.rpf terlebih dahulu.",
                payloadKind = "raw_image",
                dlclistEntryXml = dlclistXml
            )
        }

        if (pkg.kind == KnvjPackageKind.SEVEN_Z) {
            return KnvjLiveryPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetCar = cleanCar,
                slot = slot,
                mode = mode,
                readyToInstall = false,
                blockerCode = "ERR_7Z_NEEDS_NATIVE",
                blockerMessage = "Arsip .7z membutuhkan dekoder 7z native. Ekstrak ke .zip atau pilih file .ytd / dlc.rpf.",
                dlclistEntryXml = dlclistXml
            )
        }

        if (!File(pkg.stagedPath).exists()) {
            return KnvjLiveryPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetCar = cleanCar,
                slot = slot,
                mode = mode,
                readyToInstall = false,
                blockerCode = "ERR_STAGED_MISSING",
                blockerMessage = "File staging tidak ditemukan di disk. Impor ulang paket livery.",
                dlclistEntryXml = dlclistXml
            )
        }

        if (cleanCar.isBlank()) {
            return KnvjLiveryPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetCar = cleanCar,
                slot = slot,
                mode = mode,
                readyToInstall = false,
                blockerCode = "ERR_NO_VEHICLE",
                blockerMessage = "Masukkan kode spawn kendaraan tujuan (mis. elegy, sultanrs, r34).",
                dlclistEntryXml = dlclistXml
            )
        }

        if (!targetReport.detected || targetReport.rootPathOrUri.isBlank()) {
            return KnvjLiveryPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetCar = cleanCar,
                slot = slot,
                mode = mode,
                readyToInstall = false,
                blockerCode = "ERR_GAME_FOLDER_NOT_SET",
                blockerMessage = "Folder game GTA V (${KnvjBackupStore.TARGET_PACKAGE}) belum terdeteksi. Pindai target atau pilih folder lewat SAF di tab Cadangan.",
                dlclistEntryXml = dlclistXml
            )
        }

        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri) ||
            KnvjBackupStore.isProtectedPath(targetReport.activeDlcPacksPath)
        ) {
            return KnvjLiveryPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetCar = cleanCar,
                slot = slot,
                mode = mode,
                readyToInstall = false,
                blockerCode = "ERR_ARCHIVES_PROTECTED",
                blockerMessage = "Operasi diblokir: area sensitif Archives/obb dilindungi.",
                dlclistEntryXml = dlclistXml
            )
        }

        val entries = pkg.zipEntries
        val ytdEntry = entries.firstOrNull { it.lowercase(Locale.US).endsWith(".ytd") } ?: ""
        val dlcEntry = entries.firstOrNull {
            it.substringAfterLast('/').equals("dlc.rpf", ignoreCase = true)
        } ?: entries.firstOrNull { it.lowercase(Locale.US).endsWith(".rpf") } ?: ""
        val metaFiles = entries.filter {
            val low = it.lowercase(Locale.US)
            low.endsWith(".meta") || low.endsWith(".xml")
        }

        val useModsPrefix = targetReport.layout == KnvjTargetLayout.MODS_UPDATE ||
            targetReport.layout == KnvjTargetLayout.CUSTOM_FOLDER
        val isSaf = targetReport.sourceKind == "saf_tree"
        val looseDlclistExists = targetReport.resolvedDlclistExists && targetReport.resolvedDlclistPathOrUri.isNotBlank()

        if (mode == KnvjLiveryMode.ADDON) {
            val hasRpf = pkg.kind == KnvjPackageKind.RPF || dlcEntry.isNotBlank()
            if (!hasRpf) {
                return KnvjLiveryPlan(
                    packageId = pkg.id,
                    packageName = pkg.displayName,
                    stagedPath = pkg.stagedPath,
                    stagedSha256 = pkg.sha256,
                    targetCar = cleanCar,
                    slot = slot,
                    mode = mode,
                    readyToInstall = false,
                    blockerCode = "ERR_NO_DLC_RPF",
                    blockerMessage = "Mode Add-on livery memerlukan paket berisi dlc.rpf (atau gunakan mode Replace untuk file .ytd langsung).",
                    supportingMetaFiles = metaFiles,
                    dlclistEntryXml = dlclistXml
                )
            }
            val relSegments = if (useModsPrefix) {
                listOf("mods", "update", "android", "dlcpacks", resName, "dlc.rpf")
            } else {
                listOf("update", "android", "dlcpacks", resName, "dlc.rpf")
            }
            val relPath = relSegments.joinToString("/")
            val targetExists = checkTargetExists(context, targetReport, relSegments)
            return KnvjLiveryPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetCar = cleanCar,
                slot = slot,
                mode = mode,
                readyToInstall = true,
                payloadKind = "dlc_rpf",
                entryInArchive = dlcEntry,
                supportingMetaFiles = metaFiles,
                targetDisplayPath = if (isSaf) "${targetReport.rootLabel}/$relPath" else File(targetReport.rootPathOrUri, relPath).absolutePath,
                dlclistPathOrUri = targetReport.resolvedDlclistPathOrUri,
                dlclistEntryXml = dlclistXml,
                dlclistInUpdateRpfOnly = !looseDlclistExists,
                targetAlreadyExists = targetExists
            )
        }

        // REPLACE mode: handles standalone .ytd or .zip/.oiv containing .ytd into loose vehicles/livery directory
        val payloadKind = when {
            pkg.kind == KnvjPackageKind.YTD -> "ytd"
            ytdEntry.isNotBlank() -> "zip_ytd"
            else -> ""
        }
        if (payloadKind.isBlank()) {
            val blockerMsg = if (dlcEntry.isNotBlank()) {
                "Paket ini berisi dlc.rpf — ganti Mode ke Add-on (dlc.rpf) agar terpasang oleh Engine Bawaan Simple."
            } else {
                "File .ytd livery tidak ditemukan di dalam paket. Pilih file .ytd atau arsip .zip/.oiv berisi .ytd."
            }
            return KnvjLiveryPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetCar = cleanCar,
                slot = slot,
                mode = mode,
                readyToInstall = false,
                blockerCode = "ERR_NO_YTD_LIVERY",
                blockerMessage = blockerMsg,
                supportingMetaFiles = metaFiles,
                dlclistEntryXml = dlclistXml
            )
        }

        val ytdFileName = if (slot == KnvjLiverySlot.AUTO) "$cleanCar.ytd" else "${cleanCar}_${slot.code}.ytd"
        val relSegments = if (useModsPrefix) {
            listOf("mods", "update", "x64", "levels", "gta5", "vehicles", ytdFileName)
        } else {
            listOf("update", "x64", "levels", "gta5", "vehicles", ytdFileName)
        }
        val relPath = relSegments.joinToString("/")
        val targetExists = checkTargetExists(context, targetReport, relSegments)
        return KnvjLiveryPlan(
            packageId = pkg.id,
            packageName = pkg.displayName,
            stagedPath = pkg.stagedPath,
            stagedSha256 = pkg.sha256,
            targetCar = cleanCar,
            slot = slot,
            mode = mode,
            readyToInstall = true,
            payloadKind = payloadKind,
            entryInArchive = ytdEntry,
            supportingMetaFiles = metaFiles,
            targetDisplayPath = if (isSaf) "${targetReport.rootLabel}/$relPath" else File(targetReport.rootPathOrUri, relPath).absolutePath,
            dlclistPathOrUri = targetReport.resolvedDlclistPathOrUri,
            dlclistEntryXml = dlclistXml,
            dlclistInUpdateRpfOnly = false,
            targetAlreadyExists = targetExists
        )
    }

    fun installLiveryWithRollback(
        context: Context,
        plan: KnvjLiveryPlan,
        targetReport: KnvjGameTargetReport
    ): KnvjContentExecutionResult {
        if (!plan.readyToInstall) {
            return KnvjContentExecutionResult(
                ok = false,
                code = plan.blockerCode.ifBlank { "ERR_PLAN_NOT_READY" },
                message = plan.blockerMessage.ifBlank { "Rencana pemasangan livery belum siap." }
            )
        }
        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri) || KnvjBackupStore.isProtectedPath(plan.targetDisplayPath)) {
            return KnvjContentExecutionResult(false, "ERR_ARCHIVES_PROTECTED", "Operasi diblokir: area sensitif Archives/obb dilindungi.")
        }
        val stagedFile = File(plan.stagedPath)
        if (!stagedFile.exists() || !stagedFile.isFile) {
            return KnvjContentExecutionResult(false, "ERR_STAGED_MISSING", "File staging livery tidak ditemukan.")
        }

        val isSaf = targetReport.sourceKind == "saf_tree"
        val useModsPrefix = targetReport.layout == KnvjTargetLayout.MODS_UPDATE ||
            targetReport.layout == KnvjTargetLayout.CUSTOM_FOLDER
        val createdBackups = mutableListOf<KnvjBackupRecord>()
        var existingTargetBackup: KnvjBackupRecord? = null
        var dlclistBackup: KnvjBackupRecord? = null
        var wroteFile: File? = null
        var wroteSafUri: Uri? = null

        return runCatching {
            val tempDir = File(context.cacheDir, "knvj_stage5_tmp").apply { mkdirs() }
            val tempPayload = File(tempDir, "liv_${System.currentTimeMillis()}.bin")
            try {
                val (expectedSha, expectedBytes) = if (plan.payloadKind == "ytd" || (plan.payloadKind == "dlc_rpf" && plan.entryInArchive.isBlank())) {
                    val sha = KnvjBackupStore.computeFileSha256(stagedFile)
                    stagedFile.copyTo(tempPayload, overwrite = true)
                    sha to stagedFile.length()
                } else {
                    extractSingleZipEntrySafe(stagedFile, plan.entryInArchive, tempPayload)
                        ?: return KnvjContentExecutionResult(
                            ok = false,
                            code = "ERR_ENTRY_MISSING",
                            message = "Entri ${plan.entryInArchive} tidak ditemukan di arsip."
                        )
                }

                val resName = "${plan.targetCar}_livery"
                val relSegments = if (plan.mode == KnvjLiveryMode.ADDON) {
                    if (useModsPrefix) listOf("mods", "update", "android", "dlcpacks", resName, "dlc.rpf")
                    else listOf("update", "android", "dlcpacks", resName, "dlc.rpf")
                } else {
                    val ytdFileName = if (plan.slot == KnvjLiverySlot.AUTO) "${plan.targetCar}.ytd" else "${plan.targetCar}_${plan.slot.code}.ytd"
                    if (useModsPrefix) listOf("mods", "update", "x64", "levels", "gta5", "vehicles", ytdFileName)
                    else listOf("update", "x64", "levels", "gta5", "vehicles", ytdFileName)
                }

                val writeRes = writePayloadSafelyWithBackup(
                    context = context,
                    targetReport = targetReport,
                    relSegments = relSegments,
                    backupIdPrefix = "liv_${plan.targetCar}",
                    backupLabel = "Livery ${plan.targetCar} (${relSegments.last()})",
                    sourcePayloadFile = tempPayload,
                    expectedSha = expectedSha,
                    isSaf = isSaf
                )
                existingTargetBackup = writeRes.existingBackup
                existingTargetBackup?.let { createdBackups.add(it) }
                wroteFile = writeRes.wroteFile
                wroteSafUri = writeRes.wroteSafUri

                if (!writeRes.ok) {
                    rollbackStage5(context, wroteFile, wroteSafUri, existingTargetBackup, null)
                    return KnvjContentExecutionResult(
                        ok = false,
                        code = writeRes.code,
                        message = writeRes.message,
                        rolledBack = true
                    )
                }

                // Register in loose dlclist.xml if Add-on mode and loose XML exists
                var dlclistRegistered = false
                if (plan.mode == KnvjLiveryMode.ADDON &&
                    targetReport.resolvedDlclistExists &&
                    targetReport.resolvedDlclistPathOrUri.isNotBlank() &&
                    !KnvjBackupStore.isProtectedPath(targetReport.resolvedDlclistPathOrUri)
                ) {
                    val xmlBak = KnvjBackupStore.createBackupFromTargetFile(
                        context = context,
                        target = KnvjTargetFileInfo(
                            id = "dlclist_pre_liv_${plan.targetCar}",
                            label = "dlclist.xml (sebelum livery ${plan.targetCar})",
                            relativePath = targetReport.dlclistPath,
                            resolvedPathOrUri = targetReport.resolvedDlclistPathOrUri,
                            isSafUri = targetReport.resolvedDlclistIsSaf,
                            exists = true,
                            sizeBytes = 0L,
                            isProtected = false
                        )
                    )
                    if (xmlBak.ok && xmlBak.data != null) {
                        dlclistBackup = xmlBak.data
                        createdBackups.add(xmlBak.data)
                        dlclistRegistered = registerInDlclist(
                            context,
                            targetReport.resolvedDlclistPathOrUri,
                            targetReport.resolvedDlclistIsSaf,
                            resName
                        )
                    }
                }

                val status = when {
                    plan.mode == KnvjLiveryMode.REPLACE -> KnvjInstallStatus.INSTALLED
                    dlclistRegistered -> KnvjInstallStatus.INSTALLED
                    else -> KnvjInstallStatus.DLC_ONLY_NEEDS_RPF_XML
                }

                val finalTarget = writeRes.finalPathOrUri
                val record = KnvjInstalledModRecord(
                    id = UUID.randomUUID().toString(),
                    name = "Livery: ${plan.targetCar} (${plan.slot.label})",
                    resName = if (plan.mode == KnvjLiveryMode.ADDON) resName else "${plan.targetCar}_ytd",
                    category = "livery",
                    mode = if (plan.mode == KnvjLiveryMode.ADDON) KnvjCarInstallMode.ADDON else KnvjCarInstallMode.REPLACE,
                    targetPathOrUri = finalTarget,
                    targetIsSaf = isSaf,
                    dlclistPathOrUri = targetReport.resolvedDlclistPathOrUri,
                    dlclistEntryXml = if (plan.mode == KnvjLiveryMode.ADDON) plan.dlclistEntryXml else "",
                    backupId = existingTargetBackup?.id ?: dlclistBackup?.id ?: "",
                    sourceSha256 = plan.stagedSha256,
                    installedSha256 = expectedSha,
                    sizeBytes = expectedBytes,
                    status = status,
                    dlclistRegistered = dlclistRegistered,
                    installedAtMs = System.currentTimeMillis()
                )

                val msg = if (plan.mode == KnvjLiveryMode.ADDON && !dlclistRegistered) {
                    "Livery dlc.rpf terpasang ke dlcpacks/$resName/; Engine Bawaan Simple menjaga update.rpf tetap utuh."
                } else {
                    "Livery ${plan.targetCar} (${plan.mode.label}) terpasang & terverifikasi SHA-256."
                }
                KnvjContentExecutionResult(
                    ok = true,
                    code = "LIVERY_INSTALLED",
                    message = msg,
                    installedMod = record,
                    newBackups = createdBackups
                )
            } finally {
                tempPayload.delete()
            }
        }.getOrElse { err ->
            rollbackStage5(context, wroteFile, wroteSafUri, existingTargetBackup, dlclistBackup)
            KnvjContentExecutionResult(
                ok = false,
                code = "ERR_INSTALL_LIVERY_IO",
                message = "Pemasangan livery gagal & rollback dijalankan: ${err.message ?: "unknown"}",
                rolledBack = true
            )
        }
    }

    // -------------------------------------------------------------------------
    // 2. ENGINE SOUND (`checkSoundMapping`, `installDlcSoundWithRollback`)
    // -------------------------------------------------------------------------

    fun checkSoundMapping(
        context: Context,
        pkg: KnvjStagedPackage,
        customPackName: String,
        targetReport: KnvjGameTargetReport
    ): KnvjSoundMappingReport {
        val now = System.currentTimeMillis()
        val packName = sanitizeName(customPackName.ifBlank { pkg.displayName }, "knvj_sound")
        val dlclistXml = "<Item>dlcpacks:/$packName/</Item>"

        if (pkg.kind == KnvjPackageKind.SEVEN_Z) {
            return KnvjSoundMappingReport(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                cleanPackName = packName,
                readyToInstall = false,
                blockerCode = "ERR_7Z_NEEDS_NATIVE",
                blockerMessage = "Arsip .7z membutuhkan dekoder 7z native. Ekstrak ke .zip atau pilih paket berisi dlc.rpf / .awc.",
                dlclistEntryXml = dlclistXml,
                checkedAtMs = now
            )
        }

        if (!File(pkg.stagedPath).exists()) {
            return KnvjSoundMappingReport(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                cleanPackName = packName,
                readyToInstall = false,
                blockerCode = "ERR_STAGED_MISSING",
                blockerMessage = "File staging audio tidak ditemukan di disk.",
                dlclistEntryXml = dlclistXml,
                checkedAtMs = now
            )
        }

        val entries = pkg.zipEntries
        val dlcEntry = entries.firstOrNull {
            it.substringAfterLast('/').equals("dlc.rpf", ignoreCase = true)
        } ?: entries.firstOrNull { it.lowercase(Locale.US).endsWith(".rpf") } ?: ""
        val awcFiles = entries.filter { it.lowercase(Locale.US).endsWith(".awc") }
        val dat151 = entries.filter { it.lowercase(Locale.US).contains("dat151") }
        val dat54 = entries.filter { it.lowercase(Locale.US).contains("dat54") }
        val looseAudio = buildList {
            if (pkg.kind == KnvjPackageKind.AUDIO) add(pkg.displayName)
            addAll(entries.filter { AUDIO_EXT_REGEX.containsMatchIn(it) && !it.lowercase(Locale.US).endsWith(".awc") })
        }

        val hasDlcRpf = pkg.kind == KnvjPackageKind.RPF || dlcEntry.isNotBlank()
        val hasSoundPayload = hasDlcRpf || awcFiles.isNotEmpty() || dat151.isNotEmpty() || dat54.isNotEmpty() || looseAudio.isNotEmpty()
        if (!hasSoundPayload) {
            return KnvjSoundMappingReport(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                cleanPackName = packName,
                readyToInstall = false,
                blockerCode = "ERR_NO_SOUND_PAYLOAD",
                blockerMessage = "Tidak ada dlc.rpf, bank .awc, file .dat151/.dat54, atau audio di dalam paket.",
                dlclistEntryXml = dlclistXml,
                checkedAtMs = now
            )
        }

        if (!targetReport.detected || targetReport.rootPathOrUri.isBlank()) {
            return KnvjSoundMappingReport(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                cleanPackName = packName,
                dlcEntryInArchive = dlcEntry,
                awcFiles = awcFiles,
                dat151Files = dat151,
                dat54Files = dat54,
                looseAudioFiles = looseAudio,
                readyToInstall = false,
                blockerCode = "ERR_GAME_FOLDER_NOT_SET",
                blockerMessage = "Folder game GTA V (${KnvjBackupStore.TARGET_PACKAGE}) belum terdeteksi.",
                dlclistEntryXml = dlclistXml,
                checkedAtMs = now
            )
        }

        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri) ||
            KnvjBackupStore.isProtectedPath(targetReport.activeDlcPacksPath)
        ) {
            return KnvjSoundMappingReport(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                cleanPackName = packName,
                readyToInstall = false,
                blockerCode = "ERR_ARCHIVES_PROTECTED",
                blockerMessage = "Operasi diblokir: area sensitif Archives/obb dilindungi.",
                dlclistEntryXml = dlclistXml,
                checkedAtMs = now
            )
        }

        val useModsPrefix = targetReport.layout == KnvjTargetLayout.MODS_UPDATE ||
            targetReport.layout == KnvjTargetLayout.CUSTOM_FOLDER
        val isSaf = targetReport.sourceKind == "saf_tree"
        val targetFileName = if (hasDlcRpf) "dlc.rpf" else (awcFiles.firstOrNull()?.substringAfterLast('/') ?: pkg.displayName)
        val relSegments = if (useModsPrefix) {
            listOf("mods", "update", "android", "dlcpacks", packName, targetFileName)
        } else {
            listOf("update", "android", "dlcpacks", packName, targetFileName)
        }
        val relPath = relSegments.joinToString("/")
        val targetExists = checkTargetExists(context, targetReport, relSegments)
        val looseDlclistExists = targetReport.resolvedDlclistExists && targetReport.resolvedDlclistPathOrUri.isNotBlank()

        return KnvjSoundMappingReport(
            packageId = pkg.id,
            packageName = pkg.displayName,
            stagedPath = pkg.stagedPath,
            stagedSha256 = pkg.sha256,
            cleanPackName = packName,
            dlcEntryInArchive = dlcEntry,
            awcFiles = awcFiles,
            dat151Files = dat151,
            dat54Files = dat54,
            looseAudioFiles = looseAudio,
            readyToInstall = true,
            targetDisplayPath = if (isSaf) "${targetReport.rootLabel}/$relPath" else File(targetReport.rootPathOrUri, relPath).absolutePath,
            dlclistPathOrUri = targetReport.resolvedDlclistPathOrUri,
            dlclistEntryXml = dlclistXml,
            dlclistInUpdateRpfOnly = !looseDlclistExists,
            targetAlreadyExists = targetExists,
            checkedAtMs = now
        )
    }

    fun installDlcSoundWithRollback(
        context: Context,
        report: KnvjSoundMappingReport,
        targetReport: KnvjGameTargetReport
    ): KnvjContentExecutionResult {
        if (!report.readyToInstall) {
            return KnvjContentExecutionResult(
                ok = false,
                code = report.blockerCode.ifBlank { "ERR_SOUND_NOT_READY" },
                message = report.blockerMessage.ifBlank { "Mapping suara mesin belum siap." }
            )
        }
        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri)) {
            return KnvjContentExecutionResult(false, "ERR_ARCHIVES_PROTECTED", "Operasi diblokir: area sensitif Archives/obb dilindungi.")
        }
        val stagedFile = File(report.stagedPath)
        if (!stagedFile.exists()) {
            return KnvjContentExecutionResult(false, "ERR_STAGED_MISSING", "File staging audio tidak ditemukan.")
        }

        val isSaf = targetReport.sourceKind == "saf_tree"
        val useModsPrefix = targetReport.layout == KnvjTargetLayout.MODS_UPDATE ||
            targetReport.layout == KnvjTargetLayout.CUSTOM_FOLDER
        val createdBackups = mutableListOf<KnvjBackupRecord>()
        var existingBackup: KnvjBackupRecord? = null
        var dlclistBackup: KnvjBackupRecord? = null
        var wroteFile: File? = null
        var wroteSafUri: Uri? = null

        return runCatching {
            val tempDir = File(context.cacheDir, "knvj_stage5_tmp").apply { mkdirs() }
            val tempPayload = File(tempDir, "snd_${System.currentTimeMillis()}.bin")
            try {
                val entryToExtract = report.dlcEntryInArchive.ifBlank {
                    report.awcFiles.firstOrNull() ?: report.looseAudioFiles.firstOrNull() ?: ""
                }
                val isDirectFile = report.dlcEntryInArchive.isBlank() &&
                    (report.packageName.lowercase(Locale.US).endsWith(".rpf") ||
                        AUDIO_EXT_REGEX.containsMatchIn(report.packageName))

                val (expectedSha, expectedBytes) = if (isDirectFile || entryToExtract.isBlank()) {
                    val sha = KnvjBackupStore.computeFileSha256(stagedFile)
                    stagedFile.copyTo(tempPayload, overwrite = true)
                    sha to stagedFile.length()
                } else {
                    extractSingleZipEntrySafe(stagedFile, entryToExtract, tempPayload)
                        ?: return KnvjContentExecutionResult(
                            ok = false,
                            code = "ERR_SOUND_ENTRY_MISSING",
                            message = "Entri audio $entryToExtract tidak ditemukan di arsip."
                        )
                }

                val targetFileName = if (report.dlcEntryInArchive.isNotBlank() || report.packageName.lowercase(Locale.US).endsWith(".rpf")) {
                    "dlc.rpf"
                } else {
                    entryToExtract.substringAfterLast('/').ifBlank { report.packageName }
                }

                val relSegments = if (useModsPrefix) {
                    listOf("mods", "update", "android", "dlcpacks", report.cleanPackName, targetFileName)
                } else {
                    listOf("update", "android", "dlcpacks", report.cleanPackName, targetFileName)
                }

                val writeRes = writePayloadSafelyWithBackup(
                    context = context,
                    targetReport = targetReport,
                    relSegments = relSegments,
                    backupIdPrefix = "snd_${report.cleanPackName}",
                    backupLabel = "Sound ${report.cleanPackName}/$targetFileName",
                    sourcePayloadFile = tempPayload,
                    expectedSha = expectedSha,
                    isSaf = isSaf
                )
                existingBackup = writeRes.existingBackup
                existingBackup?.let { createdBackups.add(it) }
                wroteFile = writeRes.wroteFile
                wroteSafUri = writeRes.wroteSafUri

                if (!writeRes.ok) {
                    rollbackStage5(context, wroteFile, wroteSafUri, existingBackup, null)
                    return KnvjContentExecutionResult(
                        ok = false,
                        code = writeRes.code,
                        message = writeRes.message,
                        rolledBack = true
                    )
                }

                var dlclistRegistered = false
                if (targetReport.resolvedDlclistExists &&
                    targetReport.resolvedDlclistPathOrUri.isNotBlank() &&
                    !KnvjBackupStore.isProtectedPath(targetReport.resolvedDlclistPathOrUri)
                ) {
                    val xmlBak = KnvjBackupStore.createBackupFromTargetFile(
                        context = context,
                        target = KnvjTargetFileInfo(
                            id = "dlclist_pre_snd_${report.cleanPackName}",
                            label = "dlclist.xml (sebelum suara ${report.cleanPackName})",
                            relativePath = targetReport.dlclistPath,
                            resolvedPathOrUri = targetReport.resolvedDlclistPathOrUri,
                            isSafUri = targetReport.resolvedDlclistIsSaf,
                            exists = true,
                            sizeBytes = 0L,
                            isProtected = false
                        )
                    )
                    if (xmlBak.ok && xmlBak.data != null) {
                        dlclistBackup = xmlBak.data
                        createdBackups.add(xmlBak.data)
                        dlclistRegistered = registerInDlclist(
                            context,
                            targetReport.resolvedDlclistPathOrUri,
                            targetReport.resolvedDlclistIsSaf,
                            report.cleanPackName
                        )
                    }
                }

                val status = if (dlclistRegistered) KnvjInstallStatus.INSTALLED else KnvjInstallStatus.DLC_ONLY_NEEDS_RPF_XML
                val record = KnvjInstalledModRecord(
                    id = UUID.randomUUID().toString(),
                    name = "Suara Mesin: ${report.cleanPackName}",
                    resName = report.cleanPackName,
                    category = "engine",
                    mode = KnvjCarInstallMode.ADDON,
                    targetPathOrUri = writeRes.finalPathOrUri,
                    targetIsSaf = isSaf,
                    dlclistPathOrUri = targetReport.resolvedDlclistPathOrUri,
                    dlclistEntryXml = report.dlclistEntryXml,
                    backupId = existingBackup?.id ?: dlclistBackup?.id ?: "",
                    sourceSha256 = report.stagedSha256,
                    installedSha256 = expectedSha,
                    sizeBytes = expectedBytes,
                    status = status,
                    dlclistRegistered = dlclistRegistered,
                    installedAtMs = System.currentTimeMillis()
                )

                val msg = if (dlclistRegistered) {
                    "Pack suara mesin ${report.cleanPackName} terpasang & terdaftar di dlclist.xml."
                } else {
                    "Pack suara mesin terpasang ke dlcpacks/${report.cleanPackName}/ oleh Engine Bawaan Simple."
                }
                KnvjContentExecutionResult(
                    ok = true,
                    code = "SOUND_DLC_INSTALLED",
                    message = msg,
                    installedMod = record,
                    newBackups = createdBackups
                )
            } finally {
                tempPayload.delete()
            }
        }.getOrElse { err ->
            rollbackStage5(context, wroteFile, wroteSafUri, existingBackup, dlclistBackup)
            KnvjContentExecutionResult(
                ok = false,
                code = "ERR_INSTALL_SOUND_IO",
                message = "Instalasi suara mesin gagal & rollback dijalankan: ${err.message ?: "unknown"}",
                rolledBack = true
            )
        }
    }

    // -------------------------------------------------------------------------
    // 3. RADIO KUSTOM (`analyzeRadioTarget`, `applyRadioWithRollback`)
    // -------------------------------------------------------------------------

    fun analyzeRadioTarget(
        context: Context,
        pkg: KnvjStagedPackage,
        preset: KnvjRadioPreset,
        customBankName: String,
        targetReport: KnvjGameTargetReport
    ): KnvjRadioPlan {
        val bankName = when {
            preset.isUserMusic -> "User Music"
            preset == KnvjRadioPreset.CUSTOM -> sanitizeRadioBankFileName(customBankName)
            else -> preset.fileName
        }

        if (pkg.kind == KnvjPackageKind.SEVEN_Z) {
            return KnvjRadioPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetBankName = bankName,
                isUserMusic = preset.isUserMusic,
                readyToInstall = false,
                blockerCode = "ERR_7Z_NEEDS_NATIVE",
                blockerMessage = "Arsip .7z tidak didukung langsung. Ekstrak ke .zip atau pilih file audio / .rpf langsung."
            )
        }

        if (!File(pkg.stagedPath).exists()) {
            return KnvjRadioPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetBankName = bankName,
                isUserMusic = preset.isUserMusic,
                readyToInstall = false,
                blockerCode = "ERR_STAGED_MISSING",
                blockerMessage = "File staging radio tidak ditemukan di disk."
            )
        }

        if (!targetReport.detected || targetReport.rootPathOrUri.isBlank()) {
            return KnvjRadioPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetBankName = bankName,
                isUserMusic = preset.isUserMusic,
                readyToInstall = false,
                blockerCode = "ERR_GAME_FOLDER_NOT_SET",
                blockerMessage = "Folder game GTA V (${KnvjBackupStore.TARGET_PACKAGE}) belum terdeteksi."
            )
        }

        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri)) {
            return KnvjRadioPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetBankName = bankName,
                isUserMusic = preset.isUserMusic,
                readyToInstall = false,
                blockerCode = "ERR_ARCHIVES_PROTECTED",
                blockerMessage = "Operasi diblokir: area sensitif Archives/obb dilindungi."
            )
        }

        val entries = pkg.zipEntries
        val isSaf = targetReport.sourceKind == "saf_tree"

        if (preset.isUserMusic) {
            val directAudio = pkg.kind == KnvjPackageKind.AUDIO || AUDIO_EXT_REGEX.containsMatchIn(pkg.displayName)
            val audioEntries = entries.filter { AUDIO_EXT_REGEX.containsMatchIn(it) }
            if (!directAudio && audioEntries.isEmpty()) {
                return KnvjRadioPlan(
                    packageId = pkg.id,
                    packageName = pkg.displayName,
                    stagedPath = pkg.stagedPath,
                    stagedSha256 = pkg.sha256,
                    targetBankName = bankName,
                    isUserMusic = true,
                    readyToInstall = false,
                    blockerCode = "ERR_NO_AUDIO_TRACK",
                    blockerMessage = "Self Radio (User Music) memerlukan file audio (.mp3/.ogg/.wav/.awc) atau .zip berisi lagu."
                )
            }
            val trackName = if (directAudio) pkg.displayName else audioEntries.first().substringAfterLast('/')
            val relSegments = listOf("User Music", trackName)
            val relPath = relSegments.joinToString("/")
            return KnvjRadioPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetBankName = trackName,
                isUserMusic = true,
                matchedAudioEntries = audioEntries,
                readyToInstall = true,
                targetDisplayPath = if (isSaf) "${targetReport.rootLabel}/$relPath" else File(targetReport.rootPathOrUri, relPath).absolutePath,
                targetAlreadyExists = checkTargetExists(context, targetReport, relSegments)
            )
        }

        // Station .rpf bank target (`audio/sfx/<station>.rpf` or `mods/audio/sfx/<station>.rpf`)
        val rpfEntry = entries.firstOrNull { it.lowercase(Locale.US).endsWith(".rpf") } ?: ""
        val hasRpf = pkg.kind == KnvjPackageKind.RPF || rpfEntry.isNotBlank()
        if (!hasRpf) {
            return KnvjRadioPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                stagedPath = pkg.stagedPath,
                stagedSha256 = pkg.sha256,
                targetBankName = bankName,
                isUserMusic = false,
                readyToInstall = false,
                blockerCode = "ERR_RADIO_NEEDS_RPF",
                blockerMessage = "Target stasiun $bankName memerlukan file bank .rpf (atau pilih preset \"Self Radio (User Music)\" untuk lagu .mp3/.ogg/.wav)."
            )
        }

        val useModsAudio = targetReport.layout == KnvjTargetLayout.MODS_UPDATE
        val relSegments = if (useModsAudio) {
            listOf("mods", "audio", "sfx", bankName)
        } else {
            listOf("audio", "sfx", bankName)
        }
        val relPath = relSegments.joinToString("/")
        return KnvjRadioPlan(
            packageId = pkg.id,
            packageName = pkg.displayName,
            stagedPath = pkg.stagedPath,
            stagedSha256 = pkg.sha256,
            targetBankName = bankName,
            isUserMusic = false,
            matchedRpfEntry = rpfEntry,
            readyToInstall = true,
            targetDisplayPath = if (isSaf) "${targetReport.rootLabel}/$relPath" else File(targetReport.rootPathOrUri, relPath).absolutePath,
            targetAlreadyExists = checkTargetExists(context, targetReport, relSegments)
        )
    }

    fun applyRadioWithRollback(
        context: Context,
        plan: KnvjRadioPlan,
        targetReport: KnvjGameTargetReport
    ): KnvjContentExecutionResult {
        if (!plan.readyToInstall) {
            return KnvjContentExecutionResult(
                ok = false,
                code = plan.blockerCode.ifBlank { "ERR_RADIO_NOT_READY" },
                message = plan.blockerMessage.ifBlank { "Rencana terapkan radio belum siap." }
            )
        }
        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri) || KnvjBackupStore.isProtectedPath(plan.targetDisplayPath)) {
            return KnvjContentExecutionResult(false, "ERR_ARCHIVES_PROTECTED", "Operasi diblokir: area sensitif Archives/obb dilindungi.")
        }
        val stagedFile = File(plan.stagedPath)
        if (!stagedFile.exists()) {
            return KnvjContentExecutionResult(false, "ERR_STAGED_MISSING", "File staging radio tidak ditemukan.")
        }

        val isSaf = targetReport.sourceKind == "saf_tree"
        val createdBackups = mutableListOf<KnvjBackupRecord>()
        var existingBackup: KnvjBackupRecord? = null
        var wroteFile: File? = null
        var wroteSafUri: Uri? = null

        return runCatching {
            val tempDir = File(context.cacheDir, "knvj_stage5_tmp").apply { mkdirs() }
            val tempPayload = File(tempDir, "rad_${System.currentTimeMillis()}.bin")
            try {
                val archiveEntry = if (plan.isUserMusic) {
                    plan.matchedAudioEntries.firstOrNull() ?: ""
                } else {
                    plan.matchedRpfEntry
                }
                val isDirectFile = archiveEntry.isBlank()
                val (expectedSha, expectedBytes) = if (isDirectFile) {
                    val sha = KnvjBackupStore.computeFileSha256(stagedFile)
                    stagedFile.copyTo(tempPayload, overwrite = true)
                    sha to stagedFile.length()
                } else {
                    extractSingleZipEntrySafe(stagedFile, archiveEntry, tempPayload)
                        ?: return KnvjContentExecutionResult(
                            ok = false,
                            code = "ERR_RADIO_ENTRY_MISSING",
                            message = "Entri $archiveEntry tidak ditemukan di dalam arsip."
                        )
                }

                val relSegments = if (plan.isUserMusic) {
                    listOf("User Music", plan.targetBankName)
                } else if (targetReport.layout == KnvjTargetLayout.MODS_UPDATE) {
                    listOf("mods", "audio", "sfx", plan.targetBankName)
                } else {
                    listOf("audio", "sfx", plan.targetBankName)
                }

                val writeRes = writePayloadSafelyWithBackup(
                    context = context,
                    targetReport = targetReport,
                    relSegments = relSegments,
                    backupIdPrefix = "rad_${sanitizeName(plan.targetBankName, "radio")}",
                    backupLabel = "Radio ${plan.targetBankName}",
                    sourcePayloadFile = tempPayload,
                    expectedSha = expectedSha,
                    isSaf = isSaf
                )
                existingBackup = writeRes.existingBackup
                existingBackup?.let { createdBackups.add(it) }
                wroteFile = writeRes.wroteFile
                wroteSafUri = writeRes.wroteSafUri

                if (!writeRes.ok) {
                    rollbackStage5(context, wroteFile, wroteSafUri, existingBackup, null)
                    return KnvjContentExecutionResult(
                        ok = false,
                        code = writeRes.code,
                        message = writeRes.message,
                        rolledBack = true
                    )
                }

                val record = KnvjInstalledModRecord(
                    id = UUID.randomUUID().toString(),
                    name = if (plan.isUserMusic) "Self Radio: ${plan.targetBankName}" else "Radio: ${plan.targetBankName}",
                    resName = sanitizeName(plan.targetBankName, "radio_bank"),
                    category = "radio",
                    mode = KnvjCarInstallMode.REPLACE,
                    targetPathOrUri = writeRes.finalPathOrUri,
                    targetIsSaf = isSaf,
                    dlclistPathOrUri = "",
                    dlclistEntryXml = "",
                    backupId = existingBackup?.id ?: "",
                    sourceSha256 = plan.stagedSha256,
                    installedSha256 = expectedSha,
                    sizeBytes = expectedBytes,
                    status = KnvjInstallStatus.INSTALLED,
                    dlclistRegistered = false,
                    installedAtMs = System.currentTimeMillis()
                )
                KnvjContentExecutionResult(
                    ok = true,
                    code = "RADIO_APPLIED",
                    message = "Radio ${plan.targetBankName} terpasang & terverifikasi SHA-256.",
                    installedMod = record,
                    newBackups = createdBackups
                )
            } finally {
                tempPayload.delete()
            }
        }.getOrElse { err ->
            rollbackStage5(context, wroteFile, wroteSafUri, existingBackup, null)
            KnvjContentExecutionResult(
                ok = false,
                code = "ERR_APPLY_RADIO_IO",
                message = "Terapkan radio gagal & rollback dijalankan: ${err.message ?: "unknown"}",
                rolledBack = true
            )
        }
    }

    // -------------------------------------------------------------------------
    // Shared safe filesystem + SAF helpers
    // -------------------------------------------------------------------------

    private data class PayloadWriteResult(
        val ok: Boolean,
        val code: String = "OK",
        val message: String = "",
        val finalPathOrUri: String = "",
        val existingBackup: KnvjBackupRecord? = null,
        val wroteFile: File? = null,
        val wroteSafUri: Uri? = null
    )

    private fun writePayloadSafelyWithBackup(
        context: Context,
        targetReport: KnvjGameTargetReport,
        relSegments: List<String>,
        backupIdPrefix: String,
        backupLabel: String,
        sourcePayloadFile: File,
        expectedSha: String,
        isSaf: Boolean
    ): PayloadWriteResult {
        val relPath = relSegments.joinToString("/")
        if (!isSaf) {
            val targetFile = File(targetReport.rootPathOrUri, relPath)
            var backupRecord: KnvjBackupRecord? = null
            if (targetFile.exists() && targetFile.isFile) {
                val bakRes = KnvjBackupStore.createBackupFromTargetFile(
                    context = context,
                    target = KnvjTargetFileInfo(
                        id = backupIdPrefix,
                        label = backupLabel,
                        relativePath = relPath,
                        resolvedPathOrUri = targetFile.absolutePath,
                        isSafUri = false,
                        exists = true,
                        sizeBytes = targetFile.length(),
                        isProtected = false
                    )
                )
                if (!bakRes.ok || bakRes.data == null) {
                    return PayloadWriteResult(
                        ok = false,
                        code = "ERR_PRE_BACKUP_FAILED",
                        message = "Dibatalkan karena backup otomatis target gagal: ${bakRes.message}"
                    )
                }
                backupRecord = bakRes.data
            }

            targetFile.parentFile?.mkdirs()
            val tmpTarget = File(targetFile.parentFile, "${relSegments.last()}.knvj_tmp")
            FileInputStream(sourcePayloadFile).use { input ->
                FileOutputStream(tmpTarget).use { output ->
                    input.copyTo(output, 16 * 1024)
                    output.fd.sync()
                }
            }
            if (!tmpTarget.renameTo(targetFile)) {
                tmpTarget.copyTo(targetFile, overwrite = true)
                tmpTarget.delete()
            }

            val verifySha = KnvjBackupStore.computeFileSha256(targetFile)
            if (verifySha != expectedSha) {
                return PayloadWriteResult(
                    ok = false,
                    code = "ERR_VERIFY_FAILED",
                    message = "Verifikasi SHA-256 pasca-tulis gagal! Perubahan dibatalkan (rollback).",
                    existingBackup = backupRecord,
                    wroteFile = targetFile
                )
            }
            return PayloadWriteResult(
                ok = true,
                finalPathOrUri = targetFile.absolutePath,
                existingBackup = backupRecord,
                wroteFile = targetFile
            )
        }

        // SAF Tree mode
        val treeUri = Uri.parse(targetReport.rootPathOrUri)
        val existingUri = findSafPathUri(context, treeUri, relSegments)
        var backupRecord: KnvjBackupRecord? = null
        if (existingUri != null) {
            val bakRes = KnvjBackupStore.createBackupFromTargetFile(
                context = context,
                target = KnvjTargetFileInfo(
                    id = backupIdPrefix,
                    label = backupLabel,
                    relativePath = relPath,
                    resolvedPathOrUri = existingUri.toString(),
                    isSafUri = true,
                    exists = true,
                    sizeBytes = 0L,
                    isProtected = false
                )
            )
            if (!bakRes.ok || bakRes.data == null) {
                return PayloadWriteResult(
                    ok = false,
                    code = "ERR_PRE_BACKUP_FAILED",
                    message = "Dibatalkan karena backup otomatis target SAF gagal: ${bakRes.message}"
                )
            }
            backupRecord = bakRes.data
        }

        val parentUri = ensureSafDirectory(context, treeUri, relSegments.dropLast(1))
            ?: return PayloadWriteResult(
                ok = false,
                code = "ERR_SAF_DIR_CREATE",
                message = "Gagal membuat folder tujuan melalui SAF: ${relSegments.dropLast(1).joinToString("/")}"
            )
        val destUri = existingUri ?: DocumentsContract.createDocument(
            context.contentResolver,
            parentUri,
            "application/octet-stream",
            relSegments.last()
        ) ?: return PayloadWriteResult(
            ok = false,
            code = "ERR_SAF_FILE_CREATE",
            message = "Gagal membuat file tujuan melalui SAF: ${relSegments.last()}"
        )

        val outStream = context.contentResolver.openOutputStream(destUri, "wt")
            ?: return PayloadWriteResult(
                ok = false,
                code = "ERR_SAF_WRITE",
                message = "Gagal membuka stream tulis SAF."
            )
        outStream.use { output ->
            FileInputStream(sourcePayloadFile).use { input ->
                input.copyTo(output, 16 * 1024)
            }
        }
        val verifySha = context.contentResolver.openInputStream(destUri)?.use { computeStreamSha256(it) } ?: ""
        if (verifySha != expectedSha) {
            return PayloadWriteResult(
                ok = false,
                code = "ERR_SAF_VERIFY_FAILED",
                message = "Verifikasi SHA-256 pasca-tulis SAF gagal! Rollback dijalankan.",
                existingBackup = backupRecord,
                wroteSafUri = destUri
            )
        }
        return PayloadWriteResult(
            ok = true,
            finalPathOrUri = destUri.toString(),
            existingBackup = backupRecord,
            wroteSafUri = destUri
        )
    }

    private fun checkTargetExists(context: Context, targetReport: KnvjGameTargetReport, relSegments: List<String>): Boolean {
        return if (targetReport.sourceKind == "saf_tree") {
            findSafPathUri(context, Uri.parse(targetReport.rootPathOrUri), relSegments) != null
        } else {
            val f = File(targetReport.rootPathOrUri, relSegments.joinToString("/"))
            f.exists() && f.isFile
        }
    }

    private fun rollbackStage5(
        context: Context,
        wroteFile: File?,
        wroteSafUri: Uri?,
        existingBackup: KnvjBackupRecord?,
        dlclistBackup: KnvjBackupRecord?
    ) {
        if (existingBackup != null) {
            runCatching { KnvjBackupStore.restoreBackup(context, existingBackup, confirmed = true) }
        } else {
            runCatching { wroteFile?.delete() }
            if (wroteSafUri != null) {
                runCatching { DocumentsContract.deleteDocument(context.contentResolver, wroteSafUri) }
            }
        }
        if (dlclistBackup != null) {
            runCatching { KnvjBackupStore.restoreBackup(context, dlclistBackup, confirmed = true) }
        }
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
                                throw IllegalStateException("Ukuran payload melebihi batas 512 MiB")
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
