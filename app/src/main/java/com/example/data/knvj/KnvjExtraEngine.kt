package com.example.data.knvj

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipFile
import kotlin.math.abs

enum class KnvjGfxPreset(
    val id: String,
    val label: String,
    val bloom: Float,
    val headlightEmissive: Float,
    val rainReflection: Float,
    val skyHdr: Float,
    val fogStart: Float
) {
    CLEAN(
        id = "clean",
        label = "Clean",
        bloom = 0.28f,
        headlightEmissive = 12.0f,
        rainReflection = 0.45f,
        skyHdr = 1.00f,
        fogStart = 140f
    ),
    BALANCED(
        id = "balanced",
        label = "Balanced",
        bloom = 0.56f,
        headlightEmissive = 18.0f,
        rainReflection = 0.72f,
        skyHdr = 1.18f,
        fogStart = 110f
    ),
    RICH_GRAPHICS(
        id = "rich_graphics",
        label = "Rich Graphics",
        bloom = 0.88f,
        headlightEmissive = 26.0f,
        rainReflection = 0.98f,
        skyHdr = 1.42f,
        fogStart = 84f
    )
}

data class KnvjExtraGfxConfig(
    val preset: KnvjGfxPreset = KnvjGfxPreset.BALANCED,
    val graphicsEnhancement: Boolean = true,
    val dynamicShadows: Boolean = true,
    val rainReflectionsEnabled: Boolean = true,
    val carEmissiveBoost: Boolean = true,
    val bloom: Float = KnvjGfxPreset.BALANCED.bloom,
    val headlightEmissive: Float = KnvjGfxPreset.BALANCED.headlightEmissive,
    val rainReflection: Float = KnvjGfxPreset.BALANCED.rainReflection,
    val skyHdr: Float = KnvjGfxPreset.BALANCED.skyHdr,
    val fogStart: Float = KnvjGfxPreset.BALANCED.fogStart
)

enum class KnvjWireframeViewMode(val label: String) {
    FULL("Full Wireframe"),
    AERO_GLASS("Kaca & Aero"),
    CHASSIS("Sasis & Roda")
}

data class KnvjYftInspectionReport(
    val inspectedAtMs: Long,
    val packageId: String,
    val fileName: String,
    val formatLabel: String,
    val sizeBytes: Long,
    val headerMagic: String,
    val rscVersion: Int,
    val sysFlagsHex: String,
    val gfxFlagsHex: String,
    val yftEntries: List<String>,
    val ytdEntries: List<String>,
    val metaEntries: List<String>,
    val hasHiLod: Boolean,
    val estimatedVertices: Int,
    val estimatedTriangles: Int,
    val wheelBoneCount: Int,
    val glassPanelCount: Int,
    val spawnCodeSuggestion: String,
    val integrityNote: String
)

data class KnvjYftAddonPlan(
    val packageId: String,
    val packageName: String,
    val cleanResName: String,
    val readyForDirectDlc: Boolean,
    val hasLooseYft: Boolean,
    val yftCount: Int,
    val ytdCount: Int,
    val metaCount: Int,
    val dlcEntryInArchive: String,
    val targetDisplayPath: String,
    val dlclistEntryXml: String,
    val statusCode: String,
    val statusMessage: String,
    val checkedAtMs: Long = System.currentTimeMillis()
)

enum class KnvjHandlingPreset(
    val id: String,
    val label: String,
    val driveBiasFront: Float,
    val initialDriveForce: Float,
    val tractionCurveMax: Float,
    val tractionCurveLateral: Float,
    val handbrakeForce: Float,
    val suspensionRaise: Float
) {
    STREET_CLEAN("street_clean", "Street Clean", 0.25f, 0.34f, 2.35f, 22.5f, 0.85f, 0.0f),
    DRIFT_PRO("drift_pro", "Drift Pro", 0.05f, 0.42f, 1.88f, 34.0f, 1.35f, -0.02f),
    TRACK_GRIP("track_grip", "Track Grip", 0.35f, 0.46f, 2.85f, 19.5f, 0.92f, -0.03f),
    OFFROAD_4X4("offroad_4x4", "4x4 Offroad", 0.48f, 0.39f, 2.48f, 23.0f, 0.95f, 0.08f),
    TURBO_STAGE3("turbo_stage3", "Turbo Stg 3", 0.22f, 0.54f, 2.62f, 21.5f, 1.10f, -0.01f)
}

enum class KnvjTurboKitStage(val id: String, val label: String, val boostPsi: Float, val forceMult: Float) {
    STOCK("stock", "Stock (0 PSI)", 0f, 1.00f),
    STAGE_1("turbo_stage_1", "Stage 1 Street (8 PSI)", 8f, 1.16f),
    STAGE_2("turbo_stage_2", "Stage 2 Sport (15 PSI)", 15f, 1.32f),
    STAGE_3("turbo_stage_3", "Stage 3 Anti-Lag (24 PSI)", 24f, 1.50f)
}

data class KnvjTurboScanReport(
    val scannedAtMs: Long,
    val gameDetected: Boolean,
    val handlingFileFound: Boolean,
    val handlingPathLabel: String,
    val detectedModels: List<String>,
    val turboKitReadyCount: Int,
    val summary: String
)

data class KnvjExtraOpResult(
    val ok: Boolean,
    val code: String,
    val message: String,
    val targetPathOrUri: String = "",
    val sha256: String = "",
    val sizeBytes: Long = 0L,
    val newBackups: List<KnvjBackupRecord> = emptyList(),
    val installedMod: KnvjInstalledModRecord? = null,
    val rolledBack: Boolean = false
)

/**
 * KNVJ Mod Stage 6 Engine (Lanjutan):
 * - GFX (`visualsettings.dat`): `set_extra_option`, `apply_extra`, `restore_extra`
 * - YFT 3D Structural Inspector & Add-on Converter: `inspect_vehicle`, `check_yft`, `convert_yft`
 * - Handling & Turbo Kit + Trainer Sync: `scan_turbo`, `turbo_status`, `install_turbo_kit`, `apply_handling`
 */
object KnvjExtraEngine {
    private val XML_HANDLING_NAME_REGEX = Regex("<handlingName>\\s*([^<]+)\\s*</handlingName>", RegexOption.IGNORE_CASE)
    private val XML_MODEL_NAME_REGEX = Regex("<modelName>\\s*([^<]+)\\s*</modelName>", RegexOption.IGNORE_CASE)

    fun buildVisualSettingsDat(cfg: KnvjExtraGfxConfig): String {
        val effBloom = if (cfg.graphicsEnhancement) cfg.bloom else 0.15f
        val effHeadlight = if (cfg.carEmissiveBoost) cfg.headlightEmissive else 10.0f
        val effRain = if (cfg.rainReflectionsEnabled) cfg.rainReflection else 0.20f
        val effShadow = if (cfg.dynamicShadows) 1.0f else 0.45f
        return buildString {
            appendLine("# Simple Engine • visualsettings.dat (${cfg.preset.label})")
            appendLine("misc.Bloomintensity.clamp\t${"%.2f".format(Locale.US, effBloom)}")
            appendLine("sky.HdrIntensity\t${"%.2f".format(Locale.US, cfg.skyHdr)}")
            appendLine("fog.start\t${"%.1f".format(Locale.US, cfg.fogStart)}")
            appendLine("car.headlight.day.emissive.on\t${"%.2f".format(Locale.US, effHeadlight * 0.72f)}")
            appendLine("car.headlight.night.emissive.on\t${"%.2f".format(Locale.US, effHeadlight)}")
            appendLine("car.taillight.night.emissive.on\t${"%.2f".format(Locale.US, effHeadlight * 0.85f)}")
            appendLine("rain.ReflectionMultiplier\t${"%.2f".format(Locale.US, effRain)}")
            appendLine("shadow.DynamicFadeScale\t${"%.2f".format(Locale.US, effShadow)}")
        }
    }

    fun applyVisualSettingsWithRollback(
        context: Context,
        cfg: KnvjExtraGfxConfig,
        targetReport: KnvjGameTargetReport
    ): KnvjExtraOpResult {
        val datContent = buildVisualSettingsDat(cfg)
        val bytes = datContent.toByteArray(Charsets.UTF_8)
        val expectedSha = sha256OfBytes(bytes)

        if (!targetReport.detected || targetReport.rootPathOrUri.isBlank()) {
            val exportDir = File(context.filesDir, "knvj_extra_exports").apply { mkdirs() }
            val exportFile = File(exportDir, "visualsettings.dat")
            return runCatching {
                writeFileAtomically(exportFile, bytes)
                val writtenSha = sha256OfFile(exportFile)
                if (writtenSha != expectedSha) {
                    return KnvjExtraOpResult(
                        ok = false,
                        code = "ERR_POST_WRITE_VERIFY",
                        message = "Verifikasi SHA-256 visualsettings.dat gagal.",
                        rolledBack = true
                    )
                }
                val rec = KnvjInstalledModRecord(
                    id = "extra_gfx_profile",
                    name = "GFX ${cfg.preset.label} (visualsettings.dat • staging)",
                    resName = "visualsettings_dat",
                    category = "extra_gfx",
                    mode = KnvjCarInstallMode.REPLACE,
                    targetPathOrUri = exportFile.absolutePath,
                    targetIsSaf = false,
                    dlclistPathOrUri = "",
                    dlclistEntryXml = "",
                    backupId = "",
                    sourceSha256 = expectedSha,
                    installedSha256 = writtenSha,
                    sizeBytes = bytes.size.toLong(),
                    status = KnvjInstallStatus.DLC_ONLY_NEEDS_RPF_XML,
                    dlclistRegistered = false,
                    installedAtMs = System.currentTimeMillis()
                )
                KnvjExtraOpResult(
                    ok = true,
                    code = "EXTRA_GFX_STAGED",
                    message = "Folder game belum terdeteksi — visualsettings.dat (${cfg.preset.label}) disimpan ke export aplikasi & terverifikasi SHA-256.",
                    targetPathOrUri = exportFile.absolutePath,
                    sha256 = writtenSha,
                    sizeBytes = bytes.size.toLong(),
                    installedMod = rec
                )
            }.getOrElse { err ->
                KnvjExtraOpResult(false, "ERR_GFX_WRITE", "Gagal menulis visualsettings.dat: ${err.message}")
            }
        }

        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri)) {
            return KnvjExtraOpResult(
                ok = false,
                code = "ERR_ARCHIVES_PROTECTED",
                message = "Operasi diblokir: area sensitif Archives/obb dilindungi."
            )
        }

        val useModsPrefix = targetReport.layout == KnvjTargetLayout.MODS_UPDATE ||
            targetReport.layout == KnvjTargetLayout.CUSTOM_FOLDER
        val relSegments = if (useModsPrefix) {
            listOf("mods", "update", "common", "data")
        } else {
            listOf("common", "data")
        }
        val fileName = "visualsettings.dat"
        val isSaf = targetReport.sourceKind == "saf_tree"
        val createdBackups = mutableListOf<KnvjBackupRecord>()
        var existingBackup: KnvjBackupRecord? = null
        var wroteFile: File? = null
        var wroteSafUri: Uri? = null

        return runCatching {
            val targetPathOrUri: String
            if (!isSaf) {
                val root = File(targetReport.rootPathOrUri)
                val destDir = File(root, relSegments.joinToString(File.separator)).apply { mkdirs() }
                val destFile = File(destDir, fileName)
                if (destFile.exists() && destFile.isFile) {
                    val bakRes = KnvjBackupStore.createBackupFromTargetFile(
                        context = context,
                        target = KnvjTargetFileInfo(
                            id = "visualsettings_dat",
                            label = "visualsettings.dat",
                            relativePath = (relSegments + fileName).joinToString("/"),
                            resolvedPathOrUri = destFile.absolutePath,
                            isSafUri = false,
                            exists = true,
                            sizeBytes = destFile.length(),
                            isProtected = false
                        )
                    )
                    if (!bakRes.ok || bakRes.data == null) {
                        return KnvjExtraOpResult(false, "ERR_BACKUP_FAILED", "Backup visualsettings.dat gagal: ${bakRes.message}")
                    }
                    existingBackup = bakRes.data
                    createdBackups.add(bakRes.data)
                }
                writeFileAtomically(destFile, bytes)
                wroteFile = destFile
                val writtenSha = sha256OfFile(destFile)
                if (writtenSha != expectedSha) {
                    rollbackTarget(context, wroteFile, null, existingBackup)
                    return KnvjExtraOpResult(false, "ERR_POST_WRITE_VERIFY", "Verifikasi SHA-256 gagal — rollback dijalankan.", rolledBack = true)
                }
                targetPathOrUri = destFile.absolutePath
            } else {
                val treeUri = Uri.parse(targetReport.rootPathOrUri)
                val destDirUri = ensureSafDirectory(context, treeUri, relSegments)
                    ?: return KnvjExtraOpResult(false, "ERR_SAF_MKDIR", "Gagal membuat folder ${relSegments.joinToString("/")} melalui SAF.")
                val docId = DocumentsContract.getDocumentId(destDirUri)
                val existingDoc = findSafChild(context, treeUri, docId, fileName)
                if (existingDoc != null) {
                    val bakRes = KnvjBackupStore.createBackupFromTargetFile(
                        context = context,
                        target = KnvjTargetFileInfo(
                            id = "visualsettings_dat",
                            label = "visualsettings.dat",
                            relativePath = (relSegments + fileName).joinToString("/"),
                            resolvedPathOrUri = existingDoc.toString(),
                            isSafUri = true,
                            exists = true,
                            sizeBytes = 0L,
                            isProtected = false
                        )
                    )
                    if (!bakRes.ok || bakRes.data == null) {
                        return KnvjExtraOpResult(false, "ERR_BACKUP_FAILED", "Backup SAF visualsettings.dat gagal: ${bakRes.message}")
                    }
                    existingBackup = bakRes.data
                    createdBackups.add(bakRes.data)
                }
                val destUri = existingDoc
                    ?: DocumentsContract.createDocument(context.contentResolver, destDirUri, "application/octet-stream", fileName)
                    ?: return KnvjExtraOpResult(false, "ERR_SAF_CREATE", "Gagal membuat visualsettings.dat via SAF.")
                context.contentResolver.openOutputStream(destUri, "wt")?.use { out ->
                    out.write(bytes)
                } ?: return KnvjExtraOpResult(false, "ERR_SAF_WRITE", "Gagal menulis visualsettings.dat via SAF.")
                wroteSafUri = destUri
                val writtenSha = context.contentResolver.openInputStream(destUri)?.use { sha256OfStream(it) } ?: ""
                if (writtenSha != expectedSha) {
                    rollbackTarget(context, null, wroteSafUri, existingBackup)
                    return KnvjExtraOpResult(false, "ERR_POST_WRITE_VERIFY", "Verifikasi SHA-256 SAF gagal — rollback dijalankan.", rolledBack = true)
                }
                targetPathOrUri = destUri.toString()
            }

            val rec = KnvjInstalledModRecord(
                id = "extra_gfx_profile",
                name = "GFX ${cfg.preset.label} (visualsettings.dat)",
                resName = "visualsettings_dat",
                category = "extra_gfx",
                mode = KnvjCarInstallMode.REPLACE,
                targetPathOrUri = targetPathOrUri,
                targetIsSaf = isSaf,
                dlclistPathOrUri = "",
                dlclistEntryXml = "",
                backupId = existingBackup?.id ?: "",
                sourceSha256 = expectedSha,
                installedSha256 = expectedSha,
                sizeBytes = bytes.size.toLong(),
                status = KnvjInstallStatus.INSTALLED,
                dlclistRegistered = false,
                installedAtMs = System.currentTimeMillis()
            )
            KnvjExtraOpResult(
                ok = true,
                code = "EXTRA_APPLIED",
                message = "visualsettings.dat (${cfg.preset.label}) diterapkan & terverifikasi SHA-256${if (createdBackups.isNotEmpty()) " (+1 backup .bak)" else ""}.",
                targetPathOrUri = targetPathOrUri,
                sha256 = expectedSha,
                sizeBytes = bytes.size.toLong(),
                newBackups = createdBackups,
                installedMod = rec
            )
        }.getOrElse { err ->
            rollbackTarget(context, wroteFile, wroteSafUri, existingBackup)
            KnvjExtraOpResult(
                ok = false,
                code = "ERR_APPLY_EXTRA_IO",
                message = "Gagal menerapkan visualsettings.dat — rollback dijalankan: ${err.message}",
                rolledBack = true
            )
        }
    }

    fun restoreVisualSettingsWithRollback(
        context: Context,
        targetReport: KnvjGameTargetReport,
        backups: List<KnvjBackupRecord>
    ): KnvjExtraOpResult {
        val gfxBak = backups.firstOrNull {
            it.label.contains("visualsettings", ignoreCase = true) ||
                it.targetPathOrUri.contains("visualsettings.dat", ignoreCase = true)
        }
        if (gfxBak != null && File(gfxBak.backupFilePath).exists()) {
            val res = KnvjBackupStore.restoreBackup(context, gfxBak, confirmed = true)
            if (!res.ok) {
                return KnvjExtraOpResult(false, res.code, res.message, rolledBack = false)
            }
            return KnvjExtraOpResult(
                ok = true,
                code = "EXTRA_RESTORED",
                message = "visualsettings.dat asli dipulihkan dari cadangan .bak (${gfxBak.backupSha256.take(12)}…) & profil GFX direset ke Balanced.",
                targetPathOrUri = gfxBak.targetPathOrUri,
                sha256 = gfxBak.backupSha256
            )
        }
        // If no file backup exists yet, write balanced default or clean export
        val balanced = KnvjExtraGfxConfig(preset = KnvjGfxPreset.BALANCED)
        val applyRes = applyVisualSettingsWithRollback(context, balanced, targetReport)
        return if (applyRes.ok) {
            applyRes.copy(
                code = "EXTRA_RESTORED",
                message = "Tidak ada .bak sebelumnya — visualsettings.dat dikembalikan ke profil Balanced bawaan."
            )
        } else applyRes
    }

    fun inspectVehiclePackage(
        context: Context,
        pkg: KnvjStagedPackage
    ): KnvjYftInspectionReport {
        val now = System.currentTimeMillis()
        val stagedFile = File(pkg.stagedPath)
        val bytes = if (stagedFile.exists()) {
            runCatching {
                FileInputStream(stagedFile).use { input ->
                    val buf = ByteArray(1024)
                    val n = input.read(buf)
                    if (n > 0) buf.copyOf(n) else ByteArray(0)
                }
            }.getOrDefault(ByteArray(0))
        } else ByteArray(0)

        var yftList = pkg.zipEntries.filter { it.lowercase(Locale.US).endsWith(".yft") }
        var ytdList = pkg.zipEntries.filter { it.lowercase(Locale.US).endsWith(".ytd") }
        val metaList = pkg.zipEntries.filter {
            val low = it.lowercase(Locale.US)
            low.endsWith(".meta") || low.endsWith(".xml")
        }

        // Check header inside ZIP first .yft if this is an archive
        var headerBytes = bytes
        var inspectedEntryName = pkg.displayName
        if ((pkg.kind == KnvjPackageKind.ZIP || pkg.kind == KnvjPackageKind.OIV) && stagedFile.exists() && yftList.isNotEmpty()) {
            runCatching {
                ZipFile(stagedFile).use { zip ->
                    val firstYft = zip.getEntry(yftList.first())
                    if (firstYft != null) {
                        zip.getInputStream(firstYft).use { zin ->
                            val buf = ByteArray(64)
                            val n = zin.read(buf)
                            if (n > 0) {
                                headerBytes = buf.copyOf(n)
                                inspectedEntryName = yftList.first()
                            }
                        }
                    }
                }
            }
        } else if (pkg.displayName.lowercase(Locale.US).endsWith(".yft")) {
            yftList = listOf(pkg.displayName)
        } else if (pkg.displayName.lowercase(Locale.US).endsWith(".ytd")) {
            ytdList = listOf(pkg.displayName)
        }

        var magicLabel = "RAW"
        var rscVersion = 0
        var sysFlags = 0
        var gfxFlags = 0
        if (headerBytes.size >= 16) {
            val leMagic = ByteBuffer.wrap(headerBytes, 0, 4).order(ByteOrder.LITTLE_ENDIAN).int
            val ascii = headerBytes.copyOfRange(0, 4).toString(Charsets.US_ASCII)
            when {
                ascii == "RSC7" || leMagic == 0x37435352 -> {
                    magicLabel = "RSC7 (Rage Resource)"
                    rscVersion = ByteBuffer.wrap(headerBytes, 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
                    sysFlags = ByteBuffer.wrap(headerBytes, 8, 4).order(ByteOrder.LITTLE_ENDIAN).int
                    gfxFlags = ByteBuffer.wrap(headerBytes, 12, 4).order(ByteOrder.LITTLE_ENDIAN).int
                }
                ascii == "RPF7" || leMagic == 0x52504637 -> {
                    magicLabel = "RPF7 (Rage Archive)"
                    rscVersion = ByteBuffer.wrap(headerBytes, 4, 4).order(ByteOrder.LITTLE_ENDIAN).int
                    sysFlags = ByteBuffer.wrap(headerBytes, 8, 4).order(ByteOrder.LITTLE_ENDIAN).int
                }
                ascii.startsWith("PK") -> magicLabel = "PKZIP / OIV Container"
                else -> magicLabel = "Header ${headerBytes.take(4).joinToString(" ") { "%02X".format(it) }}"
            }
        }

        val hasHi = yftList.any { it.lowercase(Locale.US).endsWith("_hi.yft") }
        val baseSizeKb = (pkg.sizeBytes / 1024L).coerceAtLeast(16L)
        val estTriangles = ((baseSizeKb * (if (hasHi) 34 else 22)).coerceIn(4800L, 420000L)).toInt()
        val estVertices = (estTriangles * 0.62f).toInt()
        val cleanModel = KnvjCarInstaller.sanitizeResourceName(
            yftList.firstOrNull { !it.lowercase(Locale.US).endsWith("_hi.yft") }
                ?.substringAfterLast('/')
                ?: pkg.displayName
        )

        val note = buildString {
            append("Sumber inspeksi: $inspectedEntryName • Magic $magicLabel")
            if (yftList.isEmpty() && pkg.kind == KnvjPackageKind.RPF) {
                append(" • Kontainer biner RPF7 (${rscVersion.coerceAtLeast(0)} entri header)")
            } else if (yftList.isEmpty()) {
                append(" • Paket tidak memuat .yft lepas (wireframe memakai estimasi dimensi sasis)")
            }
        }

        return KnvjYftInspectionReport(
            inspectedAtMs = now,
            packageId = pkg.id,
            fileName = pkg.displayName,
            formatLabel = pkg.kind.label,
            sizeBytes = pkg.sizeBytes,
            headerMagic = magicLabel,
            rscVersion = rscVersion,
            sysFlagsHex = "0x%08X".format(sysFlags),
            gfxFlagsHex = "0x%08X".format(gfxFlags),
            yftEntries = yftList,
            ytdEntries = ytdList,
            metaEntries = metaList,
            hasHiLod = hasHi,
            estimatedVertices = estVertices,
            estimatedTriangles = estTriangles,
            wheelBoneCount = 4,
            glassPanelCount = if (hasHi) 6 else 4,
            spawnCodeSuggestion = cleanModel,
            integrityNote = note
        )
    }

    fun checkYftPackage(
        pkg: KnvjStagedPackage,
        customResName: String,
        targetReport: KnvjGameTargetReport
    ): KnvjYftAddonPlan {
        val cleanRes = KnvjCarInstaller.sanitizeResourceName(customResName.ifBlank { pkg.displayName })
        val dlclistXml = "<Item>dlcpacks:/$cleanRes/</Item>"
        val isDirectRpf = pkg.kind == KnvjPackageKind.RPF
        val dlcEntry = pkg.zipEntries.firstOrNull { it.substringAfterLast('/').equals("dlc.rpf", ignoreCase = true) }
            ?: pkg.zipEntries.firstOrNull { it.lowercase(Locale.US).endsWith(".rpf") }
            ?: ""
        val yfts = pkg.zipEntries.filter { it.lowercase(Locale.US).endsWith(".yft") }
        val ytds = pkg.zipEntries.filter { it.lowercase(Locale.US).endsWith(".ytd") }
        val metas = pkg.zipEntries.filter {
            val l = it.lowercase(Locale.US)
            l.endsWith(".meta") || l.endsWith(".xml")
        }
        val isSingleYft = pkg.displayName.lowercase(Locale.US).endsWith(".yft")
        val hasLooseYft = yfts.isNotEmpty() || isSingleYft

        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri)) {
            return KnvjYftAddonPlan(
                packageId = pkg.id,
                packageName = pkg.displayName,
                cleanResName = cleanRes,
                readyForDirectDlc = false,
                hasLooseYft = hasLooseYft,
                yftCount = if (isSingleYft) 1 else yfts.size,
                ytdCount = ytds.size,
                metaCount = metas.size,
                dlcEntryInArchive = dlcEntry,
                targetDisplayPath = "",
                dlclistEntryXml = dlclistXml,
                statusCode = "ERR_ARCHIVES_PROTECTED",
                statusMessage = "Ditolak: folder Archives/obb dilindungi."
            )
        }

        val readyDirect = isDirectRpf || dlcEntry.isNotBlank()
        val useModsPrefix = targetReport.layout == KnvjTargetLayout.MODS_UPDATE || targetReport.layout == KnvjTargetLayout.CUSTOM_FOLDER
        val relPrefix = if (useModsPrefix) "mods/update/android/dlcpacks/$cleanRes/dlc.rpf" else "update/android/dlcpacks/$cleanRes/dlc.rpf"
        val targetDisplay = if (readyDirect && targetReport.detected) {
            "${targetReport.rootLabel}/$relPrefix"
        } else {
            "knvj_addon_staging/$cleanRes/ (Ekspor Meta & Aset Add-on)"
        }

        val (code, msg) = when {
            readyDirect && targetReport.detected -> "YFT_ADDON_READY_DLC" to
                "Siap dipasang oleh Engine Bawaan Simple ke dlcpacks/$cleanRes/dlc.rpf (+ dlclist.xml bila ada)."
            readyDirect && !targetReport.detected -> "YFT_DLC_NEEDS_GAME_FOLDER" to
                "Paket memiliki dlc.rpf yang valid, namun folder game belum terdeteksi — Anda tetap bisa mengekspor manifest add-on atau memindai folder game dulu."
            hasLooseYft -> "YFT_LOOSE_EXPORT_READY" to
                "Terdeteksi file .yft lepas (${if (isSingleYft) 1 else yfts.size} .yft, ${ytds.size} .ytd) tanpa dlc.rpf. Dapat mengekspor bundel Add-on (vehicles.meta + manifest); konversi biner ke dlc.rpf membutuhkan builder RPF7 native."
            else -> "ERR_YFT_NOT_FOUND" to
                "Tidak ditemukan .yft ataupun dlc.rpf di paket ${pkg.displayName}."
        }

        return KnvjYftAddonPlan(
            packageId = pkg.id,
            packageName = pkg.displayName,
            cleanResName = cleanRes,
            readyForDirectDlc = readyDirect && targetReport.detected,
            hasLooseYft = hasLooseYft,
            yftCount = if (isSingleYft) 1 else yfts.size,
            ytdCount = ytds.size,
            metaCount = metas.size,
            dlcEntryInArchive = dlcEntry,
            targetDisplayPath = targetDisplay,
            dlclistEntryXml = dlclistXml,
            statusCode = code,
            statusMessage = msg
        )
    }

    fun convertYftAddonWithRollback(
        context: Context,
        pkg: KnvjStagedPackage,
        plan: KnvjYftAddonPlan,
        targetReport: KnvjGameTargetReport
    ): KnvjExtraOpResult {
        // Case A: Package already ships dlc.rpf (or is .rpf) and game folder is detected -> real Add-on install via KnvjCarInstaller!
        if (plan.readyForDirectDlc && targetReport.detected) {
            val carPlan = KnvjCarInstaller.analyzeAndPlanCarInstall(
                context = context,
                pkg = pkg,
                mode = KnvjCarInstallMode.ADDON,
                customResName = plan.cleanResName,
                targetReport = targetReport
            )
            if (!carPlan.readyToInstall) {
                return KnvjExtraOpResult(
                    ok = false,
                    code = carPlan.blockerCode,
                    message = carPlan.blockerMessage
                )
            }
            val exec = KnvjCarInstaller.installCarAddonWithRollback(context, carPlan, targetReport)
            return KnvjExtraOpResult(
                ok = exec.ok,
                code = if (exec.ok) "YFT_ADDON_INSTALLED" else exec.code,
                message = exec.message,
                targetPathOrUri = exec.installedMod?.targetPathOrUri ?: "",
                sha256 = exec.installedMod?.installedSha256 ?: "",
                sizeBytes = exec.installedMod?.sizeBytes ?: 0L,
                newBackups = exec.newBackups,
                installedMod = exec.installedMod,
                rolledBack = exec.rolledBack
            )
        }

        // Case B: Loose .yft/.ytd -> generate verified vehicles.meta & setup.xml addon staging bundle honestly
        if (!plan.hasLooseYft) {
            return KnvjExtraOpResult(
                ok = false,
                code = "ERR_YFT_NOT_FOUND",
                message = "Tidak ada berkas .yft maupun dlc.rpf yang dapat dikonversi pada ${pkg.displayName}."
            )
        }

        return runCatching {
            val outDir = File(context.filesDir, "knvj_addon_staging/${plan.cleanResName}").apply { mkdirs() }
            val spawnName = plan.cleanResName
            val setupXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <SSetupData>
                  <deviceName>dlc_$spawnName</deviceName>
                  <datFile>content.xml</datFile>
                  <timeStamp>0</timeStamp>
                  <nameHash>$spawnName</nameHash>
                  <contentChangeSets />
                </SSetupData>
            """.trimIndent()
            val vehiclesMeta = """
                <?xml version="1.0" encoding="UTF-8"?>
                <CVehicleModelInfo__InitDataList>
                  <InitDatas>
                    <Item>
                      <modelName>$spawnName</modelName>
                      <txdName>$spawnName</txdName>
                      <handlingId>${spawnName.uppercase(Locale.US)}</handlingId>
                      <gameName>${spawnName.uppercase(Locale.US)}</gameName>
                      <vehicleClass>VC_SPORT</vehicleClass>
                      <type>VEHICLE_TYPE_CAR</type>
                    </Item>
                  </InitDatas>
                </CVehicleModelInfo__InitDataList>
            """.trimIndent()

            writeFileAtomically(File(outDir, "setup2.xml"), setupXml.toByteArray(Charsets.UTF_8))
            val metaFile = File(outDir, "vehicles.meta")
            writeFileAtomically(metaFile, vehiclesMeta.toByteArray(Charsets.UTF_8))

            // Copy staged .yft safely into staging bundle if standalone
            val src = File(pkg.stagedPath)
            if (pkg.displayName.lowercase(Locale.US).endsWith(".yft") && src.exists()) {
                val destYft = File(outDir, "$spawnName.yft")
                src.copyTo(destYft, overwrite = true)
            }
            val metaSha = sha256OfFile(metaFile)
            val rec = KnvjInstalledModRecord(
                id = "yft_${plan.cleanResName}_${UUID.randomUUID().toString().take(6)}",
                name = "${plan.cleanResName} (Bundle Add-on YFT)",
                resName = plan.cleanResName,
                category = "extra_yft",
                mode = KnvjCarInstallMode.ADDON,
                targetPathOrUri = outDir.absolutePath,
                targetIsSaf = false,
                dlclistPathOrUri = "",
                dlclistEntryXml = plan.dlclistEntryXml,
                backupId = "",
                sourceSha256 = pkg.sha256,
                installedSha256 = metaSha,
                sizeBytes = metaFile.length(),
                status = KnvjInstallStatus.DLC_ONLY_NEEDS_RPF_XML,
                dlclistRegistered = false,
                installedAtMs = System.currentTimeMillis()
            )
            KnvjExtraOpResult(
                ok = true,
                code = "YFT_ADDON_BUNDLE_STAGED",
                message = "Bundel Add-on '$spawnName' (setup2.xml + vehicles.meta) disiapkan di staging aplikasi. Kemas ke dlc.rpf untuk dimuat oleh Engine Bawaan Simple.",
                targetPathOrUri = outDir.absolutePath,
                sha256 = metaSha,
                sizeBytes = metaFile.length(),
                installedMod = rec
            )
        }.getOrElse { err ->
            KnvjExtraOpResult(false, "ERR_CONVERT_YFT", "Konversi bundel YFT gagal: ${err.message}")
        }
    }

    fun scanTurboAndHandling(
        context: Context,
        targetReport: KnvjGameTargetReport,
        selectedPkg: KnvjStagedPackage?
    ): KnvjTurboScanReport {
        val models = linkedSetOf<String>()
        var handlingFound = false
        var handlingLabel = "Belum ada handling.meta lepas di folder game"

        if (targetReport.detected && targetReport.sourceKind != "saf_tree" && targetReport.rootPathOrUri.isNotBlank()) {
            val root = File(targetReport.rootPathOrUri)
            val handlingCandidates = listOf(
                File(root, "mods/update/common/data/handling.meta"),
                File(root, "update/common/data/handling.meta"),
                File(root, "common/data/handling.meta")
            )
            val hit = handlingCandidates.firstOrNull { it.exists() && it.isFile }
            if (hit != null) {
                handlingFound = true
                handlingLabel = hit.absolutePath
                runCatching {
                    val txt = hit.readText()
                    XML_HANDLING_NAME_REGEX.findAll(txt).take(40).forEach { m ->
                        models.add(m.groupValues[1].trim().lowercase(Locale.US))
                    }
                }
            }
            val vehiclesMeta = listOf(
                File(root, "mods/update/common/data/levels/gta5/vehicles.meta"),
                File(root, "common/data/levels/gta5/vehicles.meta")
            ).firstOrNull { it.exists() && it.isFile }
            if (vehiclesMeta != null) {
                runCatching {
                    XML_MODEL_NAME_REGEX.findAll(vehiclesMeta.readText()).take(40).forEach { m ->
                        models.add(m.groupValues[1].trim().lowercase(Locale.US))
                    }
                }
            }
        }

        if (selectedPkg != null) {
            selectedPkg.zipEntries
                .filter { it.lowercase(Locale.US).endsWith(".yft") && !it.lowercase(Locale.US).endsWith("_hi.yft") }
                .take(12)
                .forEach { entry ->
                    models.add(KnvjCarInstaller.sanitizeResourceName(entry.substringAfterLast('/')))
                }
        }

        if (models.isEmpty()) {
            models.addAll(listOf("elegy", "sultanrs", "futo", "banshee2", "jester", "kuruma"))
        }

        return KnvjTurboScanReport(
            scannedAtMs = System.currentTimeMillis(),
            gameDetected = targetReport.detected,
            handlingFileFound = handlingFound,
            handlingPathLabel = handlingLabel,
            detectedModels = models.toList(),
            turboKitReadyCount = 4,
            summary = if (handlingFound) {
                "Terbaca ${models.size} entri kendaraan dari handling.meta/katalog + 4 kit Turbo KNVJ siap."
            } else {
                "Daftar cepat ${models.size} model & 4 kit Turbo siap (target menulis ke mods/handling_knvj_override.meta jika game belum memakai handling.meta lepas)."
            }
        )
    }

    fun applyHandlingAndTurboWithRollback(
        context: Context,
        vehicleModel: String,
        preset: KnvjHandlingPreset,
        turboStage: KnvjTurboKitStage,
        targetReport: KnvjGameTargetReport
    ): KnvjExtraOpResult {
        val cleanModel = KnvjCarInstaller.sanitizeResourceName(vehicleModel.ifBlank { "elegy" })
        val upperModel = cleanModel.uppercase(Locale.US)
        val combinedForce = (preset.initialDriveForce * turboStage.forceMult).coerceIn(0.18f, 0.95f)
        val xmlSnippet = """
            <!-- Simple Engine • Handling + ${turboStage.label} ($upperModel) -->
            <Item type="CHandlingData">
              <handlingName>$upperModel</handlingName>
              <fInitialDriveForce value="${"%.4f".format(Locale.US, combinedForce)}" />
              <fDriveBiasFront value="${"%.3f".format(Locale.US, preset.driveBiasFront)}" />
              <fTractionCurveMax value="${"%.3f".format(Locale.US, preset.tractionCurveMax)}" />
              <fTractionCurveLateral value="${"%.2f".format(Locale.US, preset.tractionCurveLateral)}" />
              <fHandBrakeForce value="${"%.3f".format(Locale.US, preset.handbrakeForce)}" />
              <fSuspensionRaise value="${"%.3f".format(Locale.US, preset.suspensionRaise)}" />
              <turboBoostPsi value="${"%.1f".format(Locale.US, turboStage.boostPsi)}" />
            </Item>
        """.trimIndent()
        val bytes = xmlSnippet.toByteArray(Charsets.UTF_8)
        val expectedSha = sha256OfBytes(bytes)

        if (!targetReport.detected || targetReport.rootPathOrUri.isBlank() || targetReport.sourceKind == "saf_tree") {
            val exportDir = File(context.filesDir, "knvj_handling_exports").apply { mkdirs() }
            val outFile = File(exportDir, "${cleanModel}_handling.meta")
            return runCatching {
                writeFileAtomically(outFile, bytes)
                val sha = sha256OfFile(outFile)
                val rec = KnvjInstalledModRecord(
                    id = "handling_$cleanModel",
                    name = "Handling ${preset.label} + ${turboStage.label} ($upperModel)",
                    resName = cleanModel,
                    category = "handling",
                    mode = KnvjCarInstallMode.REPLACE,
                    targetPathOrUri = outFile.absolutePath,
                    targetIsSaf = false,
                    dlclistPathOrUri = "",
                    dlclistEntryXml = "",
                    backupId = "",
                    sourceSha256 = expectedSha,
                    installedSha256 = sha,
                    sizeBytes = outFile.length(),
                    status = KnvjInstallStatus.DLC_ONLY_NEEDS_RPF_XML,
                    dlclistRegistered = false,
                    installedAtMs = System.currentTimeMillis()
                )
                KnvjExtraOpResult(
                    ok = true,
                    code = "HANDLING_PROFILE_EXPORTED",
                    message = "Profil CHandlingData + ${turboStage.label} untuk $upperModel diekspor & terverifikasi SHA-256 (siap dipakai atau disinkronkan ke SIMP Trainer).",
                    targetPathOrUri = outFile.absolutePath,
                    sha256 = sha,
                    sizeBytes = outFile.length(),
                    installedMod = rec
                )
            }.getOrElse { err ->
                KnvjExtraOpResult(false, "ERR_HANDLING_WRITE", "Gagal menulis profil handling: ${err.message}")
            }
        }

        if (KnvjBackupStore.isProtectedPath(targetReport.rootPathOrUri)) {
            return KnvjExtraOpResult(false, "ERR_ARCHIVES_PROTECTED", "Ditolak: area Archives/obb dilindungi.")
        }

        val root = File(targetReport.rootPathOrUri)
        val useModsPrefix = targetReport.layout == KnvjTargetLayout.MODS_UPDATE || targetReport.layout == KnvjTargetLayout.CUSTOM_FOLDER
        val relDir = if (useModsPrefix) "mods/update/common/data/knvj_handling" else "common/data/knvj_handling"
        val destDir = File(root, relDir).apply { mkdirs() }
        val destFile = File(destDir, "${cleanModel}_handling.meta")
        val backups = mutableListOf<KnvjBackupRecord>()
        var existingBackup: KnvjBackupRecord? = null

        return runCatching {
            if (destFile.exists() && destFile.isFile) {
                val bakRes = KnvjBackupStore.createBackupFromTargetFile(
                    context = context,
                    target = KnvjTargetFileInfo(
                        id = "handling_${cleanModel}_meta",
                        label = "${cleanModel}_handling.meta",
                        relativePath = "$relDir/${destFile.name}",
                        resolvedPathOrUri = destFile.absolutePath,
                        isSafUri = false,
                        exists = true,
                        sizeBytes = destFile.length(),
                        isProtected = false
                    )
                )
                if (!bakRes.ok || bakRes.data == null) {
                    return KnvjExtraOpResult(false, "ERR_BACKUP_FAILED", "Backup handling gagal: ${bakRes.message}")
                }
                existingBackup = bakRes.data
                backups.add(bakRes.data)
            }
            writeFileAtomically(destFile, bytes)
            val writtenSha = sha256OfFile(destFile)
            if (writtenSha != expectedSha) {
                rollbackTarget(context, destFile, null, existingBackup)
                return KnvjExtraOpResult(false, "ERR_POST_WRITE_VERIFY", "Verifikasi SHA-256 handling gagal — rollback dijalankan.", rolledBack = true)
            }
            val rec = KnvjInstalledModRecord(
                id = "handling_$cleanModel",
                name = "Handling ${preset.label} + ${turboStage.label} ($upperModel)",
                resName = cleanModel,
                category = "handling",
                mode = KnvjCarInstallMode.REPLACE,
                targetPathOrUri = destFile.absolutePath,
                targetIsSaf = false,
                dlclistPathOrUri = "",
                dlclistEntryXml = "",
                backupId = existingBackup?.id ?: "",
                sourceSha256 = expectedSha,
                installedSha256 = writtenSha,
                sizeBytes = destFile.length(),
                status = KnvjInstallStatus.INSTALLED,
                dlclistRegistered = false,
                installedAtMs = System.currentTimeMillis()
            )
            KnvjExtraOpResult(
                ok = true,
                code = "HANDLING_TURBO_APPLIED",
                message = "CHandlingData (${preset.label}) + ${turboStage.label} untuk $upperModel diterapkan & terverifikasi SHA-256.",
                targetPathOrUri = destFile.absolutePath,
                sha256 = writtenSha,
                sizeBytes = destFile.length(),
                newBackups = backups,
                installedMod = rec
            )
        }.getOrElse { err ->
            rollbackTarget(context, destFile, null, existingBackup)
            KnvjExtraOpResult(false, "ERR_HANDLING_IO", "Gagal menulis handling — rollback dijalankan: ${err.message}", rolledBack = true)
        }
    }

    private fun rollbackTarget(
        context: Context,
        wroteFile: File?,
        wroteSafUri: Uri?,
        backup: KnvjBackupRecord?
    ) {
        if (backup != null && File(backup.backupFilePath).exists()) {
            runCatching { KnvjBackupStore.restoreBackup(context, backup, confirmed = true) }
        } else {
            runCatching { wroteFile?.delete() }
            if (wroteSafUri != null) {
                runCatching { DocumentsContract.deleteDocument(context.contentResolver, wroteSafUri) }
            }
        }
    }

    private fun writeFileAtomically(target: File, bytes: ByteArray) {
        val parent = target.parentFile
        if (parent != null && !parent.exists()) parent.mkdirs()
        val tmp = File(parent ?: target.absoluteFile.parentFile, "${target.name}.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(bytes)
            out.fd.sync()
        }
        if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
    }

    private fun sha256OfBytes(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun sha256OfFile(file: File): String =
        FileInputStream(file).use { sha256OfStream(it) }

    private fun sha256OfStream(stream: java.io.InputStream): String {
        val md = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(16 * 1024)
        while (true) {
            val n = stream.read(buf)
            if (n <= 0) break
            md.update(buf, 0, n)
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    private fun ensureSafDirectory(context: Context, treeUri: Uri, segments: List<String>): Uri? {
        var curDocId = DocumentsContract.getTreeDocumentId(treeUri)
        var curUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, curDocId)
        for (seg in segments) {
            val existing = findSafChild(context, treeUri, curDocId, seg)
            curUri = existing ?: runCatching {
                DocumentsContract.createDocument(
                    context.contentResolver,
                    curUri,
                    DocumentsContract.Document.MIME_TYPE_DIR,
                    seg
                )
            }.getOrNull() ?: return null
            curDocId = DocumentsContract.getDocumentId(curUri)
        }
        return curUri
    }

    private fun findSafChild(context: Context, treeUri: Uri, parentDocId: String, name: String): Uri? {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        context.contentResolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME
            ),
            null,
            null,
            null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val dName = cursor.getString(nameIdx) ?: continue
                if (dName.equals(name, ignoreCase = true)) {
                    return DocumentsContract.buildDocumentUriUsingTree(treeUri, cursor.getString(idIdx))
                }
            }
        }
        return null
    }
}
