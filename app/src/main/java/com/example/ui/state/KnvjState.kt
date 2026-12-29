package com.example.ui.state

import android.app.Application
import android.content.Intent
import android.net.Uri
import com.example.bridge.GameDataVersion
import com.example.data.knvj.KnvjBackupRecord
import com.example.data.knvj.KnvjBackupStore
import com.example.data.knvj.KnvjCarInstallMode
import com.example.data.knvj.KnvjCarInstallPlan
import com.example.data.knvj.KnvjCarInstaller
import com.example.data.knvj.KnvjCatalogScanReport
import com.example.data.knvj.KnvjContentEngine
import com.example.data.knvj.KnvjCrashAnalysisReport
import com.example.data.knvj.KnvjCrashTriggerReport
import com.example.data.knvj.KnvjDlcStatusReport
import com.example.data.knvj.KnvjDlclistCleanupPreview
import com.example.data.knvj.KnvjExtraEngine
import com.example.data.knvj.KnvjExtraGfxConfig
import com.example.data.knvj.KnvjGameTargetReport
import com.example.data.knvj.KnvjGfxPreset
import com.example.data.knvj.KnvjHandlingPreset
import com.example.data.knvj.KnvjHealthScanReport
import com.example.data.knvj.KnvjInstalledModRecord
import com.example.data.knvj.KnvjLiveryMode
import com.example.data.knvj.KnvjLiveryPlan
import com.example.data.knvj.KnvjLiverySlot
import com.example.data.knvj.KnvjMaintenanceEngine
import com.example.data.knvj.KnvjPickPurpose
import com.example.data.knvj.KnvjRadioPlan
import com.example.data.knvj.KnvjRadioPreset
import com.example.data.knvj.KnvjSoundMappingReport
import com.example.data.knvj.KnvjStageHistoryEntry
import com.example.data.knvj.KnvjStagedPackage
import com.example.data.knvj.KnvjStorage
import com.example.data.knvj.KnvjStorageStatus
import com.example.data.knvj.KnvjTargetFileInfo
import com.example.data.knvj.KnvjTurboKitStage
import com.example.data.knvj.KnvjTurboScanReport
import com.example.data.knvj.KnvjVerifyReport
import com.example.data.knvj.KnvjWireframeViewMode
import com.example.data.knvj.KnvjYftAddonPlan
import com.example.data.knvj.KnvjYftInspectionReport
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class KnvjUiState(
    val busy: Boolean = false,
    val storage: KnvjStorageStatus? = null,
    val stagedPackages: List<KnvjStagedPackage> = emptyList(),
    val history: List<KnvjStageHistoryEntry> = emptyList(),
    val inspectingPackage: KnvjStagedPackage? = null,
    val targetReport: KnvjGameTargetReport = KnvjGameTargetReport(),
    val safGameTreeUri: String = "",
    val backups: List<KnvjBackupRecord> = emptyList(),
    val verifyReport: KnvjVerifyReport? = null,
    val confirmRestoreBackup: KnvjBackupRecord? = null,
    val confirmDeleteBackup: KnvjBackupRecord? = null,
    // Stage 3: Vehicles (check_car_target, install_car, scan_car_catalog, scan_vehicles, delete_mod)
    val selectedCarPackageId: String = "",
    val carInstallMode: KnvjCarInstallMode = KnvjCarInstallMode.ADDON,
    val customCarResName: String = "",
    val carInstallPlan: KnvjCarInstallPlan? = null,
    val installedMods: List<KnvjInstalledModRecord> = emptyList(),
    val catalogScanReport: KnvjCatalogScanReport? = null,
    val confirmDeleteMod: KnvjInstalledModRecord? = null,
    // Stage 4: Maintenance & Diagnostics (check_dlc_status, cleanup_dlclist, health_scan, check_crash_triggers, analyze_crash_log)
    val dlcStatusReport: KnvjDlcStatusReport? = null,
    val dlclistCleanupPreview: KnvjDlclistCleanupPreview? = null,
    val healthScanReport: KnvjHealthScanReport? = null,
    val crashTriggerReport: KnvjCrashTriggerReport? = null,
    val crashLogInput: String = "",
    val crashAnalysisReport: KnvjCrashAnalysisReport? = null,
    // Stage 5: Content (Livery, Engine Sound, Custom Radio)
    val liverySelectedPkgId: String = "",
    val liveryTargetCar: String = "",
    val liverySlot: KnvjLiverySlot = KnvjLiverySlot.AUTO,
    val liveryMode: KnvjLiveryMode = KnvjLiveryMode.REPLACE,
    val liveryPlan: KnvjLiveryPlan? = null,
    val soundSelectedPkgId: String = "",
    val soundPackName: String = "",
    val soundMappingReport: KnvjSoundMappingReport? = null,
    val radioSelectedPkgId: String = "",
    val radioPreset: KnvjRadioPreset = KnvjRadioPreset.SELF_RADIO,
    val customRadioBankName: String = "RADIO_01_CLASS_ROCK.rpf",
    val radioPlan: KnvjRadioPlan? = null,
    // Stage 6: Extra (GFX visualsettings.dat, YFT Inspector + Wireframe + Add-on Converter, Handling/Turbo + Trainer Sync)
    val extraGfx: KnvjExtraGfxConfig = KnvjExtraGfxConfig(),
    val confirmRestoreExtraGfx: Boolean = false,
    val extraSelectedPkgId: String = "",
    val extraYftResName: String = "",
    val yftInspection: KnvjYftInspectionReport? = null,
    val yftAddonPlan: KnvjYftAddonPlan? = null,
    val wireframeViewMode: KnvjWireframeViewMode = KnvjWireframeViewMode.FULL,
    val wireframeAutoSpin: Boolean = true,
    val handlingVehicleModel: String = "elegy",
    val handlingPreset: KnvjHandlingPreset = KnvjHandlingPreset.DRIFT_PRO,
    val turboKitStage: KnvjTurboKitStage = KnvjTurboKitStage.STAGE_2,
    val turboScanReport: KnvjTurboScanReport? = null,
    val lastStatusMessage: String = "",
    val lastStatusOk: Boolean = true,
    val lastStatusCode: String = ""
)

/**
 * KNVJ Mod Stages 1–6 Controller:
 * - Stage 1: Android storage permissions, real SAF package staging, SHA-256 + ZIP listing,
 *   path traversal rejection, and permanent history persistence.
 * - Stage 2 (Keamanan): Automatic built-in `update.rpf` target/layout detection, real backup creation
 *   with SHA-256 before/after verification, integrity audit (`verify_integrity`),
 *   and explicit-confirmation restore/delete (`restore_backup`).
 * - Stage 3 (Kendaraan): Package analysis & install plan preview (`check_car_target`),
 *   Add-on `dlc.rpf` installation + loose `dlclist.xml` registration with rollback (`install_car`),
 *   real filesystem/SAF vehicle & DLC scanner (`scan_car_catalog`/`scan_vehicles`),
 *   and explicit-confirmation deletion (`delete_mod`).
 * - Stage 4 (Perawatan): `check_dlc_status`, `cleanup_dlclist` (with backup & confirmation),
 *   `health_scan`, `check_crash_triggers`, and `analyze_crash_log`.
 * - Stage 5 (Konten): Livery (`install_livery`), Suara Mesin (`check_sound_mapping`, `install_dlc_sound`),
 *   dan Radio Kustom / Self Radio (`apply_radio`).
 * - Stage 6 (Extra): GFX `visualsettings.dat`, YFT 3D Wireframe Inspector + Add-on Converter,
 *   dan Turbo/Handling Tuner dengan sinkronisasi Trainer.
 */
class KnvjController(
    private val app: Application,
    private val scope: CoroutineScope,
    private val getGameVersion: () -> GameDataVersion = { GameDataVersion.V1_61_1 },
    private val getState: () -> KnvjUiState,
    private val updateState: ((KnvjUiState) -> KnvjUiState) -> Unit,
    private val onToast: (String, Boolean) -> Unit
) {
    private var pendingPickPurpose: KnvjPickPurpose = KnvjPickPurpose.IMPOR_MOD

    fun refreshAll() {
        scope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val storage = KnvjStorage.getStorageStatus(app, snap.stagedPackages.size)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val verifiedMods = KnvjCarInstaller.verifyInstalledModsExist(app, snap.installedMods)
                DataFour(snap, storage, target, verifiedMods)
            }
            val (snap, storage, target, verifiedMods) = loaded
            updateState {
                val pickedId = it.selectedCarPackageId.ifBlank { snap.stagedPackages.firstOrNull()?.id ?: "" }
                it.copy(
                    stagedPackages = snap.stagedPackages,
                    history = snap.history,
                    backups = snap.backups,
                    installedMods = verifiedMods,
                    selectedCarPackageId = pickedId,
                    liverySelectedPkgId = it.liverySelectedPkgId.ifBlank { pickedId },
                    soundSelectedPkgId = it.soundSelectedPkgId.ifBlank { pickedId },
                    radioSelectedPkgId = it.radioSelectedPkgId.ifBlank { pickedId },
                    extraSelectedPkgId = it.extraSelectedPkgId.ifBlank { pickedId },
                    safGameTreeUri = snap.safGameTreeUri,
                    storage = storage,
                    targetReport = target
                )
            }
        }
    }

    fun setPendingPick(purpose: KnvjPickPurpose) {
        pendingPickPurpose = purpose
    }

    fun openStorageSettings() {
        val res = KnvjStorage.requestAllFilesAccessSettings(app)
        recordHistory(
            action = "request_storage",
            fileName = "Android Storage Permission",
            code = res.code,
            ok = res.ok,
            detail = res.message
        )
        onToast(res.message, !res.ok)
        refreshAll()
    }

    fun onLegacyStoragePermissionResult(granted: Boolean) {
        val code = if (granted) "STORAGE_GRANTED" else "STORAGE_DENIED"
        val msg = if (granted) "Izin penyimpanan aktif." else "Izin penyimpanan ditolak oleh pengguna."
        recordHistory(
            action = "request_storage",
            fileName = "READ/WRITE_EXTERNAL_STORAGE",
            code = code,
            ok = granted,
            detail = msg
        )
        onToast(msg, !granted)
        refreshAll()
    }

    fun onDocumentPicked(uri: Uri) {
        if (pendingPickPurpose == KnvjPickPurpose.CRASH_LOG) {
            pendingPickPurpose = KnvjPickPurpose.IMPOR_MOD
            analyzeCrashLogUri(uri)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Menyalin paket ke staging & menghitung SHA-256…",
                lastStatusOk = true,
                lastStatusCode = "STAGING"
            )
        }
        scope.launch {
            val res = withContext(Dispatchers.IO) { KnvjStorage.stageUri(app, uri) }
            val resultTuple = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val updatedStaged = if (res.ok && res.data != null) {
                    listOf(res.data) + snap.stagedPackages.filterNot { it.sha256 == res.data.sha256 }
                } else {
                    snap.stagedPackages
                }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "stage_source",
                    fileName = res.data?.displayName ?: (uri.lastPathSegment ?: "paket"),
                    code = res.code,
                    ok = res.ok,
                    detail = res.message,
                    sha256 = res.data?.sha256 ?: "",
                    sizeBytes = res.data?.sizeBytes ?: 0L,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = updatedStaged,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                Triple(updatedStaged, updatedHistory, KnvjStorage.getStorageStatus(app, updatedStaged.size))
            }
            val (nextStaged, nextHistory, storage) = resultTuple
            updateState {
                val pickedId = res.data?.id ?: it.selectedCarPackageId.ifBlank { nextStaged.firstOrNull()?.id ?: "" }
                it.copy(
                    busy = false,
                    stagedPackages = nextStaged,
                    history = nextHistory,
                    storage = storage,
                    selectedCarPackageId = pickedId,
                    liverySelectedPkgId = res.data?.id ?: it.liverySelectedPkgId.ifBlank { pickedId },
                    soundSelectedPkgId = res.data?.id ?: it.soundSelectedPkgId.ifBlank { pickedId },
                    radioSelectedPkgId = res.data?.id ?: it.radioSelectedPkgId.ifBlank { pickedId },
                    customCarResName = res.data?.let { d -> KnvjCarInstaller.sanitizeResourceName(d.displayName) } ?: it.customCarResName,
                    soundPackName = res.data?.let { d -> KnvjContentEngine.sanitizeName(d.displayName, "knvj_sound") } ?: it.soundPackName,
                    carInstallPlan = null,
                    liveryPlan = null,
                    soundMappingReport = null,
                    radioPlan = null,
                    inspectingPackage = res.data ?: it.inspectingPackage,
                    lastStatusMessage = res.message,
                    lastStatusOk = res.ok,
                    lastStatusCode = res.code
                )
            }
            onToast(res.message, !res.ok)
        }
    }

    fun inspectPackage(pkg: KnvjStagedPackage?) {
        updateState { it.copy(inspectingPackage = pkg) }
    }

    fun removeStagedPackage(id: String) {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = snap.stagedPackages.firstOrNull { it.id == id }
                if (target != null) {
                    runCatching { File(target.stagedPath).delete() }
                }
                val updatedStaged = snap.stagedPackages.filterNot { it.id == id }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "remove_staged",
                    fileName = target?.displayName ?: id,
                    code = "STAGING_REMOVED",
                    ok = true,
                    detail = "Paket dihapus dari folder staging aplikasi.",
                    sha256 = target?.sha256 ?: "",
                    sizeBytes = target?.sizeBytes ?: 0L,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = updatedStaged,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                val st = KnvjStorage.getStorageStatus(app, updatedStaged.size)
                DataFour(updatedStaged, updatedHistory, st, target?.displayName ?: id)
            }
            val (nextStaged, nextHistory, storage, removedName) = result
            updateState {
                val nextSelected = if (it.selectedCarPackageId == id) nextStaged.firstOrNull()?.id ?: "" else it.selectedCarPackageId
                it.copy(
                    stagedPackages = nextStaged,
                    history = nextHistory,
                    storage = storage,
                    selectedCarPackageId = nextSelected,
                    carInstallPlan = if (it.carInstallPlan?.packageId == id) null else it.carInstallPlan,
                    inspectingPackage = if (it.inspectingPackage?.id == id) null else it.inspectingPackage,
                    lastStatusMessage = "Dihapus dari staging: $removedName",
                    lastStatusOk = true,
                    lastStatusCode = "STAGING_REMOVED"
                )
            }
            onToast("Dihapus dari staging: $removedName", false)
        }
    }

    fun clearStagingAll() {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val dir = KnvjStorage.stagingDir(app)
                dir.listFiles()?.forEach { it.deleteRecursively() }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "clear_staging",
                    fileName = "Staging Cache",
                    code = "STAGING_CLEARED",
                    ok = true,
                    detail = "Semua file staging aplikasi dibersihkan.",
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = emptyList(),
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                updatedHistory to KnvjStorage.getStorageStatus(app, 0)
            }
            val (nextHistory, storage) = result
            updateState {
                it.copy(
                    stagedPackages = emptyList(),
                    history = nextHistory,
                    storage = storage,
                    selectedCarPackageId = "",
                    carInstallPlan = null,
                    inspectingPackage = null,
                    lastStatusMessage = "Folder staging dibersihkan",
                    lastStatusOk = true,
                    lastStatusCode = "STAGING_CLEARED"
                )
            }
            onToast("Folder staging dibersihkan", false)
        }
    }

    fun clearHistory() {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = emptyList(),
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                snap.stagedPackages to KnvjStorage.getStorageStatus(app, snap.stagedPackages.size)
            }
            val (curStaged, storage) = result
            updateState {
                it.copy(
                    stagedPackages = curStaged,
                    history = emptyList(),
                    storage = storage
                )
            }
            onToast("Riwayat KNVJ Mod dibersihkan", false)
        }
    }

    // --- Stage 2: Target RPF Detection, Backup, Verify Integrity, Restore ---

    fun onGameFolderTreePicked(uri: Uri) {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memeriksa layout folder game GTA V (SAF)…",
                lastStatusOk = true,
                lastStatusCode = "TARGET_SCAN"
            )
        }
        scope.launch {
            val treeStr = uri.toString()
            val result = withContext(Dispatchers.IO) {
                val rwFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                runCatching { app.contentResolver.takePersistableUriPermission(uri, rwFlags) }
                    .onFailure {
                        runCatching {
                            app.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                    }
                val report = KnvjBackupStore.detectGameTarget(app, treeStr, getGameVersion())
                val snap = KnvjStorage.loadPersistedFullState(app)
                val msg = if (report.detected) {
                    "Target game terdeteksi (${report.layout.label}): ${report.rootLabel}"
                } else {
                    "Folder dipilih tidak dapat diakses"
                }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "rpf_target",
                    fileName = report.rootLabel,
                    code = if (report.detected) "TARGET_SET" else "ERR_TARGET_UNREADABLE",
                    ok = report.detected,
                    detail = msg,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                val persistedTree = if (report.detected) treeStr else snap.safGameTreeUri
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = persistedTree
                )
                Triple(report, updatedHistory, persistedTree)
            }
            val (report, history, persistedTree) = result
            val msg = if (report.detected) {
                "Target: ${report.rootLabel} (${report.layout.label})"
            } else {
                "Folder game SAF gagal dibaca"
            }
            updateState {
                it.copy(
                    busy = false,
                    targetReport = report,
                    safGameTreeUri = persistedTree,
                    carInstallPlan = null,
                    history = history,
                    lastStatusMessage = msg,
                    lastStatusOk = report.detected,
                    lastStatusCode = if (report.detected) "TARGET_SET" else "ERR_TARGET"
                )
            }
            onToast(msg, !report.detected)
        }
    }

    fun clearSafGameFolder() {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val report = KnvjBackupStore.detectGameTarget(app, "", getGameVersion())
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "rpf_target",
                    fileName = "Auto Storage Scan",
                    code = "TARGET_RESET_AUTO",
                    ok = true,
                    detail = if (report.detected) "Deteksi otomatis: ${report.rootPathOrUri}" else "Folder game belum terdeteksi otomatis",
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = ""
                )
                report to updatedHistory
            }
            val (report, history) = result
            updateState {
                it.copy(
                    targetReport = report,
                    safGameTreeUri = "",
                    carInstallPlan = null,
                    history = history,
                    lastStatusMessage = if (report.detected) "Target otomatis: ${report.rootLabel}" else "Target direset ke deteksi otomatis",
                    lastStatusOk = true,
                    lastStatusCode = "TARGET_RESET_AUTO"
                )
            }
            onToast("Folder game direset ke deteksi otomatis", false)
        }
    }

    fun rescanGameTarget() {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memindai layout folder GTA V (${KnvjBackupStore.TARGET_PACKAGE})…",
                lastStatusOk = true,
                lastStatusCode = "TARGET_SCAN"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val report = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val foundFiles = report.targetFiles.count { it.exists }
                val msg = if (report.detected) {
                    "Layout: ${report.layout.label} • $foundFiles file target ditemukan"
                } else {
                    "Folder game ${KnvjBackupStore.TARGET_PACKAGE} belum ditemukan — gunakan Pilih Folder Game (SAF)"
                }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "rpf_target",
                    fileName = report.rootLabel,
                    code = if (report.detected) "TARGET_DETECTED" else "TARGET_NOT_FOUND",
                    ok = report.detected,
                    detail = msg,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                Triple(report, updatedHistory, msg)
            }
            val (report, history, msg) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = report,
                    carInstallPlan = null,
                    history = history,
                    lastStatusMessage = msg,
                    lastStatusOk = report.detected,
                    lastStatusCode = if (report.detected) "TARGET_DETECTED" else "TARGET_NOT_FOUND"
                )
            }
            onToast(msg, !report.detected)
        }
    }

    fun backupTargetFile(target: KnvjTargetFileInfo) {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Membuat cadangan & SHA-256 untuk ${target.label}…",
                lastStatusOk = true,
                lastStatusCode = "BACKUP_CREATING"
            )
        }
        scope.launch {
            val res = withContext(Dispatchers.IO) { KnvjBackupStore.createBackupFromTargetFile(app, target) }
            persistNewBackupResult(res, target.label)
        }
    }

    fun backupStagedPackage(pkg: KnvjStagedPackage) {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Mencadangkan snapshot staging: ${pkg.displayName}…",
                lastStatusOk = true,
                lastStatusCode = "BACKUP_CREATING"
            )
        }
        scope.launch {
            val res = withContext(Dispatchers.IO) { KnvjBackupStore.createBackupFromStagedPackage(app, pkg) }
            persistNewBackupResult(res, pkg.displayName)
        }
    }

    private suspend fun persistNewBackupResult(
        res: com.example.data.knvj.KnvjStageResult<KnvjBackupRecord>,
        fallbackName: String
    ) {
        val result = withContext(Dispatchers.IO) {
            val snap = KnvjStorage.loadPersistedFullState(app)
            val updatedBackups = if (res.ok && res.data != null) {
                listOf(res.data) + snap.backups
            } else {
                snap.backups
            }
            val entry = KnvjStageHistoryEntry(
                id = UUID.randomUUID().toString(),
                action = "create_backup",
                fileName = res.data?.label ?: fallbackName,
                code = res.code,
                ok = res.ok,
                detail = res.message,
                sha256 = res.data?.backupSha256 ?: "",
                sizeBytes = res.data?.sizeBytes ?: 0L,
                timestampMs = System.currentTimeMillis()
            )
            val updatedHistory = listOf(entry) + snap.history.take(149)
            KnvjStorage.savePersistedFullState(
                context = app,
                stagedPackages = snap.stagedPackages,
                history = updatedHistory,
                backups = updatedBackups,
                installedMods = snap.installedMods,
                safGameTreeUri = snap.safGameTreeUri
            )
            updatedBackups to updatedHistory
        }
        val (backups, history) = result
        updateState {
            it.copy(
                busy = false,
                backups = backups,
                history = history,
                lastStatusMessage = res.message,
                lastStatusOk = res.ok,
                lastStatusCode = res.code
            )
        }
        onToast(res.message, !res.ok)
    }

    fun requestRestoreBackup(record: KnvjBackupRecord?) {
        updateState { it.copy(confirmRestoreBackup = record) }
    }

    fun confirmAndRestoreBackup(record: KnvjBackupRecord) {
        updateState {
            it.copy(
                confirmRestoreBackup = null,
                busy = true,
                lastStatusMessage = "Memulihkan cadangan ${record.label} & memverifikasi SHA-256…",
                lastStatusOk = true,
                lastStatusCode = "RESTORING"
            )
        }
        scope.launch {
            val res = withContext(Dispatchers.IO) { KnvjBackupStore.restoreBackup(app, record, confirmed = true) }
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val (verifiedBackups, verifyReport) = KnvjBackupStore.verifyIntegrity(app, snap.backups, snap.stagedPackages)
                val shaSummary = res.data?.let { (before, after) ->
                    "${res.message} (Sebelum: ${before.take(10)}… -> Sesudah: ${after.take(10)}…)"
                } ?: res.message
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "restore_backup",
                    fileName = record.label,
                    code = res.code,
                    ok = res.ok,
                    detail = shaSummary,
                    sha256 = res.data?.second ?: record.backupSha256,
                    sizeBytes = record.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = verifiedBackups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                DataFour(verifiedBackups, updatedHistory, verifyReport, target)
            }
            val (backups, history, verifyReport, target) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    history = history,
                    verifyReport = verifyReport,
                    targetReport = target,
                    lastStatusMessage = res.message,
                    lastStatusOk = res.ok,
                    lastStatusCode = res.code
                )
            }
            onToast(res.message, !res.ok)
        }
    }

    fun requestDeleteBackup(record: KnvjBackupRecord?) {
        updateState { it.copy(confirmDeleteBackup = record) }
    }

    fun confirmAndDeleteBackup(record: KnvjBackupRecord) {
        updateState { it.copy(confirmDeleteBackup = null, busy = true) }
        scope.launch {
            val res = withContext(Dispatchers.IO) { KnvjBackupStore.deleteBackup(record, confirmed = true) }
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val updatedBackups = snap.backups.filterNot { it.id == record.id }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "delete_backup",
                    fileName = record.label,
                    code = res.code,
                    ok = res.ok,
                    detail = res.message,
                    sha256 = record.backupSha256,
                    sizeBytes = record.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                updatedBackups to updatedHistory
            }
            val (backups, history) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    history = history,
                    lastStatusMessage = res.message,
                    lastStatusOk = res.ok,
                    lastStatusCode = res.code
                )
            }
            onToast(res.message, !res.ok)
        }
    }

    fun verifyAllIntegrity() {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memeriksa integritas SHA-256 semua cadangan & staging…",
                lastStatusOk = true,
                lastStatusCode = "VERIFYING"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val (updatedBackups, report) = KnvjBackupStore.verifyIntegrity(app, snap.backups, snap.stagedPackages)
                val allOk = report.corruptCount == 0 && report.stagedBrokenCount == 0 && report.missingCount == 0
                val summary = "Verifikasi selesai: ${report.validCount} identik, ${report.modifiedCount} berubah, " +
                    "${report.missingCount} hilang, ${report.corruptCount} rusak • Staging ${report.stagedValidCount}/${snap.stagedPackages.size} valid"
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "verify_integrity",
                    fileName = "Audit Integritas SHA-256",
                    code = if (allOk) "INTEGRITY_OK" else "INTEGRITY_ISSUES",
                    ok = allOk,
                    detail = summary,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(updatedBackups, updatedHistory, report, summary to allOk)
            }
            val (backups, history, report, msgPair) = result
            val (summary, allOk) = msgPair
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    history = history,
                    verifyReport = report,
                    lastStatusMessage = summary,
                    lastStatusOk = allOk,
                    lastStatusCode = if (allOk) "INTEGRITY_OK" else "INTEGRITY_ISSUES"
                )
            }
            onToast(summary, !allOk)
        }
    }

    // --- Stage 3: Vehicles (check_car_target, install_car, scan_car_catalog, scan_vehicles, delete_mod) ---

    fun selectCarPackage(pkg: KnvjStagedPackage) {
        updateState {
            it.copy(
                selectedCarPackageId = pkg.id,
                customCarResName = KnvjCarInstaller.sanitizeResourceName(pkg.displayName),
                carInstallPlan = null
            )
        }
    }

    fun setCarInstallMode(mode: KnvjCarInstallMode) {
        updateState { it.copy(carInstallMode = mode, carInstallPlan = null) }
    }

    fun setCustomCarResName(name: String) {
        updateState { it.copy(customCarResName = name, carInstallPlan = null) }
    }

    fun checkCarInstallPlan() {
        val st = getState()
        val pkg = st.stagedPackages.firstOrNull { it.id == st.selectedCarPackageId }
            ?: st.stagedPackages.firstOrNull()
        if (pkg == null) {
            onToast("Pilih atau impor paket mod kendaraan dulu di Staging.", true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Menganalisis isi paket & target pasang (${pkg.displayName})…",
                lastStatusOk = true,
                lastStatusCode = "CHECK_CAR_TARGET"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val plan = KnvjCarInstaller.analyzeAndPlanCarInstall(
                    context = app,
                    pkg = pkg,
                    mode = st.carInstallMode,
                    customResName = st.customCarResName,
                    targetReport = target
                )
                val code = if (plan.readyToInstall) "TARGET_VALID" else plan.blockerCode
                val msg = if (plan.readyToInstall) {
                    "Rencana siap: ${plan.cleanResName} -> ${plan.targetDisplayPath}"
                } else {
                    plan.blockerMessage
                }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "check_car_target",
                    fileName = pkg.displayName,
                    code = code,
                    ok = plan.readyToInstall,
                    detail = msg,
                    sha256 = pkg.sha256,
                    sizeBytes = pkg.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(plan, target, updatedHistory, msg)
            }
            val (plan, target, history, msg) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    carInstallPlan = plan,
                    history = history,
                    lastStatusMessage = msg,
                    lastStatusOk = plan.readyToInstall,
                    lastStatusCode = if (plan.readyToInstall) "TARGET_VALID" else plan.blockerCode
                )
            }
            onToast(msg, !plan.readyToInstall)
        }
    }

    fun installCarWithPlan() {
        val st = getState()
        val plan = st.carInstallPlan
        if (plan == null) {
            onToast("Jalankan Analisis & Cek Target terlebih dahulu.", true)
            return
        }
        if (!plan.readyToInstall) {
            onToast(plan.blockerMessage, true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Backup otomatis & memasang ${plan.cleanResName} (tidak meluncurkan game)…",
                lastStatusOk = true,
                lastStatusCode = "INSTALLING_CAR"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val exec = KnvjCarInstaller.installCarAddonWithRollback(app, plan, target)
                val updatedBackups = if (exec.newBackups.isNotEmpty()) {
                    exec.newBackups + snap.backups
                } else {
                    snap.backups
                }
                val updatedMods = if (exec.ok && exec.installedMod != null) {
                    listOf(exec.installedMod) + snap.installedMods.filterNot { it.resName == exec.installedMod.resName }
                } else {
                    snap.installedMods
                }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "install_car",
                    fileName = plan.packageName,
                    code = exec.code,
                    ok = exec.ok,
                    detail = exec.message,
                    sha256 = exec.installedMod?.installedSha256 ?: plan.stagedSha256,
                    sizeBytes = exec.installedMod?.sizeBytes ?: 0L,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = updatedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(exec, updatedBackups, updatedMods, updatedHistory)
            }
            val (exec, backups, mods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    installedMods = mods,
                    history = history,
                    lastStatusMessage = exec.message,
                    lastStatusOk = exec.ok,
                    lastStatusCode = exec.code
                )
            }
            onToast(exec.message, !exec.ok)
        }
    }

    fun scanVehicleCatalog() {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memindai folder dlcpacks & vehicles.meta di perangkat…",
                lastStatusOk = true,
                lastStatusCode = "SCANNING_VEHICLES"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val scan = KnvjCarInstaller.scanInstalledCarsAndCatalog(app, target)
                val verifiedMods = KnvjCarInstaller.verifyInstalledModsExist(app, snap.installedMods)
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "scan_car_catalog",
                    fileName = target.rootLabel,
                    code = if (scan.gameDetected) "CATALOG_SCANNED" else "TARGET_NOT_FOUND",
                    ok = scan.gameDetected,
                    detail = scan.note,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = verifiedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(scan, target, verifiedMods, updatedHistory)
            }
            val (scan, target, verifiedMods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    catalogScanReport = scan,
                    installedMods = verifiedMods,
                    history = history,
                    lastStatusMessage = scan.note,
                    lastStatusOk = scan.gameDetected,
                    lastStatusCode = if (scan.gameDetected) "CATALOG_SCANNED" else "TARGET_NOT_FOUND"
                )
            }
            onToast(scan.note, !scan.gameDetected)
        }
    }

    fun requestDeleteInstalledMod(mod: KnvjInstalledModRecord?) {
        updateState { it.copy(confirmDeleteMod = mod) }
    }

    fun confirmAndDeleteInstalledMod(mod: KnvjInstalledModRecord) {
        updateState { it.copy(confirmDeleteMod = null, busy = true) }
        scope.launch {
            val res = withContext(Dispatchers.IO) { KnvjCarInstaller.deleteInstalledCarMod(app, mod, confirmed = true) }
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val updatedMods = if (res.ok) snap.installedMods.filterNot { it.id == mod.id } else snap.installedMods
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "delete_mod",
                    fileName = mod.name,
                    code = res.code,
                    ok = res.ok,
                    detail = res.message,
                    sha256 = mod.installedSha256,
                    sizeBytes = mod.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = updatedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                updatedMods to updatedHistory
            }
            val (mods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    installedMods = mods,
                    history = history,
                    lastStatusMessage = res.message,
                    lastStatusOk = res.ok,
                    lastStatusCode = res.code
                )
            }
            onToast(res.message, !res.ok)
        }
    }

    // --- Stage 4: Maintenance & Diagnostics (check_dlc_status, cleanup_dlclist, health_scan, check_crash_triggers, analyze_crash_log) ---

    fun checkDlcStatus() {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memeriksa status dlcpacks & dlclist.xml…",
                lastStatusOk = true,
                lastStatusCode = "CHECK_DLC_STATUS"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val report = KnvjMaintenanceEngine.checkDlcStatus(app, target, snap.installedMods)
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "check_dlc_status",
                    fileName = target.rootLabel,
                    code = if (report.gameDetected) "DLC_STATUS_OK" else "TARGET_NOT_FOUND",
                    ok = report.gameDetected,
                    detail = report.note,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                Triple(report, target, updatedHistory)
            }
            val (report, target, history) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    dlcStatusReport = report,
                    history = history,
                    lastStatusMessage = report.note,
                    lastStatusOk = report.gameDetected,
                    lastStatusCode = if (report.gameDetected) "DLC_STATUS_OK" else "TARGET_NOT_FOUND"
                )
            }
            onToast(report.note, !report.gameDetected)
        }
    }

    fun requestCleanupDlclist() {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memeriksa entri duplikat/yatim dlclist.xml…",
                lastStatusOk = true,
                lastStatusCode = "PREVIEW_CLEANUP"
            )
        }
        scope.launch {
            val preview = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                target to KnvjMaintenanceEngine.previewDlclistCleanup(app, target)
            }
            val (target, plan) = preview
            if (!plan.canClean) {
                updateState {
                    it.copy(
                        busy = false,
                        targetReport = target,
                        dlclistCleanupPreview = null,
                        lastStatusMessage = plan.reasonIfBlocked,
                        lastStatusOk = true,
                        lastStatusCode = "CLEANUP_SKIPPED"
                    )
                }
                onToast(plan.reasonIfBlocked, false)
            } else {
                updateState {
                    it.copy(
                        busy = false,
                        targetReport = target,
                        dlclistCleanupPreview = plan
                    )
                }
            }
        }
    }

    fun dismissCleanupDlclist() {
        updateState { it.copy(dlclistCleanupPreview = null) }
    }

    fun confirmAndCleanupDlclist() {
        updateState {
            it.copy(
                dlclistCleanupPreview = null,
                busy = true,
                lastStatusMessage = "Membuat cadangan dlclist.xml & membersihkan entri…",
                lastStatusOk = true,
                lastStatusCode = "CLEANING_DLCLIST"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val cleanRes = KnvjMaintenanceEngine.cleanupDlclist(app, target, confirmed = true)
                val updatedBackups = if (cleanRes.backupRecord != null) {
                    listOf(cleanRes.backupRecord) + snap.backups
                } else {
                    snap.backups
                }
                val nextDlcReport = KnvjMaintenanceEngine.checkDlcStatus(app, target, snap.installedMods)
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "cleanup_dlclist",
                    fileName = target.dlclistPath,
                    code = cleanRes.code,
                    ok = cleanRes.ok,
                    detail = cleanRes.message,
                    sha256 = cleanRes.backupRecord?.backupSha256 ?: "",
                    sizeBytes = cleanRes.backupRecord?.sizeBytes ?: 0L,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(cleanRes, updatedBackups, nextDlcReport, updatedHistory)
            }
            val (cleanRes, backups, nextDlcReport, history) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    dlcStatusReport = nextDlcReport,
                    history = history,
                    lastStatusMessage = cleanRes.message,
                    lastStatusOk = cleanRes.ok,
                    lastStatusCode = cleanRes.code
                )
            }
            onToast(cleanRes.message, !cleanRes.ok)
        }
    }

    fun runHealthScan() {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Menjalankan Health Scan menyeluruh…",
                lastStatusOk = true,
                lastStatusCode = "HEALTH_SCAN"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val dlc = KnvjMaintenanceEngine.checkDlcStatus(app, target, snap.installedMods)
                val health = KnvjMaintenanceEngine.runHealthScan(app, target, snap.backups, snap.stagedPackages, dlc)
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "health_scan",
                    fileName = "Diagnostik Sistem KNVJ",
                    code = if (health.criticalCount == 0) "HEALTH_OK" else "HEALTH_ISSUES",
                    ok = health.criticalCount == 0,
                    detail = health.summary,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(health, dlc, target, updatedHistory)
            }
            val (health, dlc, target, history) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    dlcStatusReport = dlc,
                    healthScanReport = health,
                    history = history,
                    lastStatusMessage = health.summary,
                    lastStatusOk = health.criticalCount == 0,
                    lastStatusCode = if (health.criticalCount == 0) "HEALTH_OK" else "HEALTH_ISSUES"
                )
            }
            onToast(health.summary, health.criticalCount > 0)
        }
    }

    fun checkCrashTriggers() {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memindai file aset korup & log crash di perangkat…",
                lastStatusOk = true,
                lastStatusCode = "CHECK_CRASH_TRIGGERS"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val dlc = KnvjMaintenanceEngine.checkDlcStatus(app, target, snap.installedMods)
                val triggers = KnvjMaintenanceEngine.checkCrashTriggers(app, target, dlc, snap.backups)
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "check_crash_triggers",
                    fileName = target.rootLabel,
                    code = if (triggers.findings.isEmpty()) "NO_TRIGGERS" else "TRIGGERS_FOUND",
                    ok = triggers.findings.isEmpty(),
                    detail = triggers.summary,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(triggers, dlc, target, updatedHistory)
            }
            val (triggers, dlc, target, history) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    dlcStatusReport = dlc,
                    crashTriggerReport = triggers,
                    history = history,
                    lastStatusMessage = triggers.summary,
                    lastStatusOk = triggers.findings.none { f -> f.severity == com.example.data.knvj.KnvjDiagnosticSeverity.CRITICAL },
                    lastStatusCode = if (triggers.findings.isEmpty()) "NO_TRIGGERS" else "TRIGGERS_FOUND"
                )
            }
            onToast(triggers.summary, triggers.findings.any { it.severity == com.example.data.knvj.KnvjDiagnosticSeverity.CRITICAL })
        }
    }

    fun setCrashLogInput(text: String) {
        updateState { it.copy(crashLogInput = text) }
    }

    fun analyzePastedCrashLog() {
        val raw = getState().crashLogInput
        if (raw.isBlank()) {
            onToast("Tempel teks log crash atau pilih file .log/.txt terlebih dahulu.", true)
            return
        }
        analyzeCrashLogContent(raw, "Teks Log Tempelan")
    }

    fun analyzeDiscoveredCrashLogFile(path: String) {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Membaca file log: $path…",
                lastStatusOk = true,
                lastStatusCode = "READ_LOG"
            )
        }
        scope.launch {
            val res = withContext(Dispatchers.IO) { KnvjMaintenanceEngine.readCrashLogFromFile(path) }
            if (!res.ok || res.data == null) {
                updateState {
                    it.copy(
                        busy = false,
                        lastStatusMessage = res.message,
                        lastStatusOk = false,
                        lastStatusCode = res.code
                    )
                }
                onToast(res.message, true)
            } else {
                analyzeCrashLogContent(res.data.second, res.data.first)
            }
        }
    }

    private fun analyzeCrashLogUri(uri: Uri) {
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Membaca file log crash melalui pemilih sistem…",
                lastStatusOk = true,
                lastStatusCode = "READ_LOG_URI"
            )
        }
        scope.launch {
            val res = withContext(Dispatchers.IO) { KnvjMaintenanceEngine.readCrashLogFromUri(app, uri) }
            if (!res.ok || res.data == null) {
                updateState {
                    it.copy(
                        busy = false,
                        lastStatusMessage = res.message,
                        lastStatusOk = false,
                        lastStatusCode = res.code
                    )
                }
                onToast(res.message, true)
            } else {
                analyzeCrashLogContent(res.data.second, res.data.first)
            }
        }
    }

    private fun analyzeCrashLogContent(rawText: String, sourceName: String) {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val report = KnvjMaintenanceEngine.analyzeCrashLog(rawText, sourceName)
                val snap = KnvjStorage.loadPersistedFullState(app)
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "analyze_crash_log",
                    fileName = sourceName,
                    code = if (report.matches.isEmpty()) "LOG_NO_SIGNATURE" else "LOG_ANALYZED",
                    ok = true,
                    detail = report.summary,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                report to updatedHistory
            }
            val (report, history) = result
            updateState {
                it.copy(
                    busy = false,
                    crashLogInput = rawText.take(8000),
                    crashAnalysisReport = report,
                    history = history,
                    lastStatusMessage = report.summary,
                    lastStatusOk = true,
                    lastStatusCode = if (report.matches.isEmpty()) "LOG_CLEAN" else "LOG_ANALYZED"
                )
            }
            onToast(report.summary, false)
        }
    }

    // --- Stage 5: Content (Livery, Engine Sound, Custom Radio) ---

    fun selectLiveryPackage(pkg: KnvjStagedPackage) {
        updateState {
            val guessedCar = if (pkg.kind == com.example.data.knvj.KnvjPackageKind.YTD) {
                KnvjContentEngine.sanitizeName(pkg.displayName, it.liveryTargetCar)
            } else {
                it.liveryTargetCar
            }
            it.copy(
                liverySelectedPkgId = pkg.id,
                liveryTargetCar = guessedCar,
                liveryPlan = null
            )
        }
    }

    fun setLiveryTargetCar(car: String) {
        updateState { it.copy(liveryTargetCar = car, liveryPlan = null) }
    }

    fun setLiverySlot(slot: KnvjLiverySlot) {
        updateState { it.copy(liverySlot = slot, liveryPlan = null) }
    }

    fun setLiveryMode(mode: KnvjLiveryMode) {
        updateState { it.copy(liveryMode = mode, liveryPlan = null) }
    }

    fun checkLiveryTarget() {
        val st = getState()
        val pkg = st.stagedPackages.firstOrNull { it.id == st.liverySelectedPkgId }
            ?: st.stagedPackages.firstOrNull()
        if (pkg == null) {
            onToast("Pilih atau impor paket livery (.ytd / .zip / .rpf) di Staging.", true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memeriksa target livery (${pkg.displayName})…",
                lastStatusOk = true,
                lastStatusCode = "CHECK_LIVERY_TARGET"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val plan = KnvjContentEngine.analyzeLiveryTarget(
                    context = app,
                    pkg = pkg,
                    targetCarRaw = st.liveryTargetCar,
                    slot = st.liverySlot,
                    mode = st.liveryMode,
                    targetReport = target
                )
                val msg = if (plan.readyToInstall) {
                    "Livery siap dipasang: ${plan.targetCar} -> ${plan.targetDisplayPath}"
                } else {
                    plan.blockerMessage
                }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "check_livery_target",
                    fileName = pkg.displayName,
                    code = if (plan.readyToInstall) "LIVERY_TARGET_VALID" else plan.blockerCode,
                    ok = plan.readyToInstall,
                    detail = msg,
                    sha256 = pkg.sha256,
                    sizeBytes = pkg.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(plan, target, updatedHistory, msg)
            }
            val (plan, target, history, msg) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    liveryPlan = plan,
                    history = history,
                    lastStatusMessage = msg,
                    lastStatusOk = plan.readyToInstall,
                    lastStatusCode = if (plan.readyToInstall) "LIVERY_TARGET_VALID" else plan.blockerCode
                )
            }
            onToast(msg, !plan.readyToInstall)
        }
    }

    fun installLivery() {
        val st = getState()
        val plan = st.liveryPlan
        if (plan == null) {
            onToast("Jalankan Cek Target Livery terlebih dahulu.", true)
            return
        }
        if (!plan.readyToInstall) {
            onToast(plan.blockerMessage, true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Backup otomatis & memasang livery ${plan.targetCar}…",
                lastStatusOk = true,
                lastStatusCode = "INSTALLING_LIVERY"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val exec = KnvjContentEngine.installLiveryWithRollback(app, plan, target)
                val updatedBackups = if (exec.newBackups.isNotEmpty()) exec.newBackups + snap.backups else snap.backups
                val updatedMods = if (exec.ok && exec.installedMod != null) {
                    listOf(exec.installedMod) + snap.installedMods.filterNot { it.resName == exec.installedMod.resName && it.category == "livery" }
                } else snap.installedMods
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "install_livery",
                    fileName = plan.packageName,
                    code = exec.code,
                    ok = exec.ok,
                    detail = exec.message,
                    sha256 = exec.installedMod?.installedSha256 ?: plan.stagedSha256,
                    sizeBytes = exec.installedMod?.sizeBytes ?: 0L,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = updatedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(exec, updatedBackups, updatedMods, updatedHistory)
            }
            val (exec, backups, mods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    installedMods = mods,
                    history = history,
                    lastStatusMessage = exec.message,
                    lastStatusOk = exec.ok,
                    lastStatusCode = exec.code
                )
            }
            onToast(exec.message, !exec.ok)
        }
    }

    fun selectSoundPackage(pkg: KnvjStagedPackage) {
        updateState {
            it.copy(
                soundSelectedPkgId = pkg.id,
                soundPackName = KnvjContentEngine.sanitizeName(pkg.displayName, "knvj_sound"),
                soundMappingReport = null
            )
        }
    }

    fun setSoundPackName(name: String) {
        updateState { it.copy(soundPackName = name, soundMappingReport = null) }
    }

    fun checkSoundMapping() {
        val st = getState()
        val pkg = st.stagedPackages.firstOrNull { it.id == st.soundSelectedPkgId }
            ?: st.stagedPackages.firstOrNull()
        if (pkg == null) {
            onToast("Pilih atau impor paket suara mesin (.zip/.oiv/.rpf/.awc) dulu.", true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memeriksa mapping bank audio & dlc.rpf (${pkg.displayName})…",
                lastStatusOk = true,
                lastStatusCode = "CHECK_SOUND_MAPPING"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val report = KnvjContentEngine.checkSoundMapping(app, pkg, st.soundPackName, target)
                val msg = if (report.readyToInstall) {
                    "Mapping suara siap (${report.cleanPackName}): ${report.awcFiles.size} .awc • ${report.dat151Files.size} dat151 • ${report.dat54Files.size} dat54"
                } else {
                    report.blockerMessage
                }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "check_sound_mapping",
                    fileName = pkg.displayName,
                    code = if (report.readyToInstall) "SOUND_MAPPING_VALID" else report.blockerCode,
                    ok = report.readyToInstall,
                    detail = msg,
                    sha256 = pkg.sha256,
                    sizeBytes = pkg.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(report, target, updatedHistory, msg)
            }
            val (report, target, history, msg) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    soundMappingReport = report,
                    history = history,
                    lastStatusMessage = msg,
                    lastStatusOk = report.readyToInstall,
                    lastStatusCode = if (report.readyToInstall) "SOUND_MAPPING_VALID" else report.blockerCode
                )
            }
            onToast(msg, !report.readyToInstall)
        }
    }

    fun installDlcSound() {
        val st = getState()
        val report = st.soundMappingReport
        if (report == null) {
            onToast("Jalankan Cek Mapping Suara terlebih dahulu.", true)
            return
        }
        if (!report.readyToInstall) {
            onToast(report.blockerMessage, true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Backup otomatis & memasang suara mesin ${report.cleanPackName}…",
                lastStatusOk = true,
                lastStatusCode = "INSTALLING_SOUND"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val exec = KnvjContentEngine.installDlcSoundWithRollback(app, report, target)
                val updatedBackups = if (exec.newBackups.isNotEmpty()) exec.newBackups + snap.backups else snap.backups
                val updatedMods = if (exec.ok && exec.installedMod != null) {
                    listOf(exec.installedMod) + snap.installedMods.filterNot { it.resName == exec.installedMod.resName && it.category == "engine" }
                } else snap.installedMods
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "install_dlc_sound",
                    fileName = report.packageName,
                    code = exec.code,
                    ok = exec.ok,
                    detail = exec.message,
                    sha256 = exec.installedMod?.installedSha256 ?: report.stagedSha256,
                    sizeBytes = exec.installedMod?.sizeBytes ?: 0L,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = updatedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(exec, updatedBackups, updatedMods, updatedHistory)
            }
            val (exec, backups, mods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    installedMods = mods,
                    history = history,
                    lastStatusMessage = exec.message,
                    lastStatusOk = exec.ok,
                    lastStatusCode = exec.code
                )
            }
            onToast(exec.message, !exec.ok)
        }
    }

    fun selectRadioPackage(pkg: KnvjStagedPackage) {
        updateState { it.copy(radioSelectedPkgId = pkg.id, radioPlan = null) }
    }

    fun setRadioPreset(preset: KnvjRadioPreset) {
        updateState { it.copy(radioPreset = preset, radioPlan = null) }
    }

    fun setCustomRadioBankName(bankName: String) {
        updateState { it.copy(customRadioBankName = bankName, radioPlan = null) }
    }

    fun checkRadioTarget() {
        val st = getState()
        val pkg = st.stagedPackages.firstOrNull { it.id == st.radioSelectedPkgId }
            ?: st.stagedPackages.firstOrNull()
        if (pkg == null) {
            onToast("Pilih atau impor file audio (.mp3/.ogg/.wav) atau bank .rpf dulu.", true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memeriksa target radio (${st.radioPreset.title})…",
                lastStatusOk = true,
                lastStatusCode = "CHECK_RADIO_TARGET"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val plan = KnvjContentEngine.analyzeRadioTarget(
                    context = app,
                    pkg = pkg,
                    preset = st.radioPreset,
                    customBankName = st.customRadioBankName,
                    targetReport = target
                )
                val msg = if (plan.readyToInstall) {
                    "Radio siap diterapkan -> ${plan.targetDisplayPath}"
                } else {
                    plan.blockerMessage
                }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "check_radio_target",
                    fileName = pkg.displayName,
                    code = if (plan.readyToInstall) "RADIO_TARGET_VALID" else plan.blockerCode,
                    ok = plan.readyToInstall,
                    detail = msg,
                    sha256 = pkg.sha256,
                    sizeBytes = pkg.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(plan, target, updatedHistory, msg)
            }
            val (plan, target, history, msg) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    radioPlan = plan,
                    history = history,
                    lastStatusMessage = msg,
                    lastStatusOk = plan.readyToInstall,
                    lastStatusCode = if (plan.readyToInstall) "RADIO_TARGET_VALID" else plan.blockerCode
                )
            }
            onToast(msg, !plan.readyToInstall)
        }
    }

    fun applyRadio() {
        val st = getState()
        val plan = st.radioPlan
        if (plan == null) {
            onToast("Jalankan Cek Target Radio terlebih dahulu.", true)
            return
        }
        if (!plan.readyToInstall) {
            onToast(plan.blockerMessage, true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Backup otomatis & menerapkan radio ${plan.targetBankName}…",
                lastStatusOk = true,
                lastStatusCode = "APPLYING_RADIO"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val exec = KnvjContentEngine.applyRadioWithRollback(app, plan, target)
                val updatedBackups = if (exec.newBackups.isNotEmpty()) exec.newBackups + snap.backups else snap.backups
                val updatedMods = if (exec.ok && exec.installedMod != null) {
                    listOf(exec.installedMod) + snap.installedMods.filterNot { it.resName == exec.installedMod.resName && it.category == "radio" }
                } else snap.installedMods
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "apply_radio",
                    fileName = plan.packageName,
                    code = exec.code,
                    ok = exec.ok,
                    detail = exec.message,
                    sha256 = exec.installedMod?.installedSha256 ?: plan.stagedSha256,
                    sizeBytes = exec.installedMod?.sizeBytes ?: 0L,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = updatedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(exec, updatedBackups, updatedMods, updatedHistory)
            }
            val (exec, backups, mods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    installedMods = mods,
                    history = history,
                    lastStatusMessage = exec.message,
                    lastStatusOk = exec.ok,
                    lastStatusCode = exec.code
                )
            }
            onToast(exec.message, !exec.ok)
        }
    }

    // ------------------------------------------------------------------------
    // STAGE 6: EXTRA (GFX, YFT Inspector + 3D Wireframe + Add-on, Turbo/Handling)
    // ------------------------------------------------------------------------

    fun selectGfxPreset(preset: KnvjGfxPreset) {
        updateState {
            it.copy(
                extraGfx = it.extraGfx.copy(
                    preset = preset,
                    bloom = preset.bloom,
                    headlightEmissive = preset.headlightEmissive,
                    rainReflection = preset.rainReflection,
                    skyHdr = preset.skyHdr,
                    fogStart = preset.fogStart
                ),
                lastStatusCode = "GFX_PRESET_${preset.id.uppercase()}",
                lastStatusOk = true,
                lastStatusMessage = "Preset visualsettings.dat dipilih: ${preset.label}"
            )
        }
    }

    fun updateExtraGfx(transform: (KnvjExtraGfxConfig) -> KnvjExtraGfxConfig) {
        updateState { it.copy(extraGfx = transform(it.extraGfx)) }
    }

    fun applyExtraGfx() {
        val cfg = getState().extraGfx
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Backup & menulis visualsettings.dat (${cfg.preset.label})…",
                lastStatusOk = true,
                lastStatusCode = "APPLY_EXTRA"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val exec = KnvjExtraEngine.applyVisualSettingsWithRollback(app, cfg, target)
                val updatedBackups = if (exec.newBackups.isNotEmpty()) exec.newBackups + snap.backups else snap.backups
                val updatedMods = if (exec.ok && exec.installedMod != null) {
                    listOf(exec.installedMod) + snap.installedMods.filterNot { it.id == exec.installedMod.id }
                } else snap.installedMods
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "apply_extra",
                    fileName = "visualsettings.dat (${cfg.preset.label})",
                    code = exec.code,
                    ok = exec.ok,
                    detail = exec.message,
                    sha256 = exec.sha256,
                    sizeBytes = exec.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = updatedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(exec, updatedBackups, updatedMods, updatedHistory)
            }
            val (exec, backups, mods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    installedMods = mods,
                    history = history,
                    lastStatusMessage = exec.message,
                    lastStatusOk = exec.ok,
                    lastStatusCode = exec.code
                )
            }
            onToast(exec.message, !exec.ok)
        }
    }

    fun requestRestoreExtraGfx(show: Boolean) {
        updateState { it.copy(confirmRestoreExtraGfx = show) }
    }

    fun confirmAndRestoreExtraGfx() {
        updateState {
            it.copy(
                confirmRestoreExtraGfx = false,
                busy = true,
                lastStatusMessage = "Memulihkan visualsettings.dat ke asli…",
                lastStatusOk = true,
                lastStatusCode = "RESTORE_EXTRA"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val exec = KnvjExtraEngine.restoreVisualSettingsWithRollback(app, target, snap.backups)
                val updatedMods = if (exec.ok) snap.installedMods.filterNot { it.id == "extra_gfx_profile" } else snap.installedMods
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "restore_extra",
                    fileName = "visualsettings.dat",
                    code = exec.code,
                    ok = exec.ok,
                    detail = exec.message,
                    sha256 = exec.sha256,
                    sizeBytes = exec.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = updatedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                Triple(exec, updatedMods, updatedHistory)
            }
            val (exec, mods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    extraGfx = if (exec.ok) KnvjExtraGfxConfig(preset = KnvjGfxPreset.BALANCED) else it.extraGfx,
                    installedMods = mods,
                    history = history,
                    lastStatusMessage = exec.message,
                    lastStatusOk = exec.ok,
                    lastStatusCode = exec.code
                )
            }
            onToast(exec.message, !exec.ok)
        }
    }

    fun selectExtraPackage(pkg: KnvjStagedPackage) {
        updateState {
            it.copy(
                extraSelectedPkgId = pkg.id,
                extraYftResName = KnvjCarInstaller.sanitizeResourceName(pkg.displayName),
                yftAddonPlan = null
            )
        }
    }

    fun setExtraYftResName(name: String) {
        updateState { it.copy(extraYftResName = name, yftAddonPlan = null) }
    }

    fun setWireframeViewMode(mode: KnvjWireframeViewMode) {
        updateState { it.copy(wireframeViewMode = mode) }
    }

    fun setWireframeAutoSpin(spin: Boolean) {
        updateState { it.copy(wireframeAutoSpin = spin) }
    }

    fun inspectYftVehicle() {
        val st = getState()
        val pkg = st.stagedPackages.firstOrNull { it.id == st.extraSelectedPkgId }
            ?: st.stagedPackages.firstOrNull()
        if (pkg == null) {
            onToast("Impor file .yft, .rpf, .zip, atau .oiv terlebih dahulu.", true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memeriksa header RSC7/RPF7 & struktur wireframe ${pkg.displayName}…",
                lastStatusOk = true,
                lastStatusCode = "INSPECT_VEHICLE"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val report = KnvjExtraEngine.inspectVehiclePackage(app, pkg)
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "inspect_vehicle",
                    fileName = pkg.displayName,
                    code = "VEHICLE_INSPECTED",
                    ok = true,
                    detail = report.integrityNote,
                    sha256 = pkg.sha256,
                    sizeBytes = pkg.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                Pair(report, updatedHistory)
            }
            val (report, history) = result
            updateState {
                it.copy(
                    busy = false,
                    yftInspection = report,
                    handlingVehicleModel = report.spawnCodeSuggestion.ifBlank { it.handlingVehicleModel },
                    extraYftResName = it.extraYftResName.ifBlank { report.spawnCodeSuggestion },
                    history = history,
                    lastStatusMessage = "Inspeksi YFT selesai: ${report.headerMagic} • ~${report.estimatedTriangles} tris",
                    lastStatusOk = true,
                    lastStatusCode = "VEHICLE_INSPECTED"
                )
            }
            onToast("Wireframe 3D & header ${report.headerMagic} dimuat (${report.spawnCodeSuggestion})", false)
        }
    }

    fun checkYftAddon() {
        val st = getState()
        val pkg = st.stagedPackages.firstOrNull { it.id == st.extraSelectedPkgId }
            ?: st.stagedPackages.firstOrNull()
        if (pkg == null) {
            onToast("Pilih paket .yft/.zip/.oiv/.rpf terlebih dahulu.", true)
            return
        }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Validasi struktur YFT & target Add-on (${pkg.displayName})…",
                lastStatusOk = true,
                lastStatusCode = "CHECK_YFT"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val plan = KnvjExtraEngine.checkYftPackage(pkg, st.extraYftResName, target)
                Triple(plan, target, snap)
            }
            val (plan, target, _) = result
            val ok = plan.statusCode != "ERR_ARCHIVES_PROTECTED" && plan.statusCode != "ERR_YFT_NOT_FOUND"
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    yftAddonPlan = plan,
                    lastStatusMessage = plan.statusMessage,
                    lastStatusOk = ok,
                    lastStatusCode = plan.statusCode
                )
            }
            onToast(plan.statusMessage, !ok)
        }
    }

    fun convertYftAddon() {
        val st = getState()
        val pkg = st.stagedPackages.firstOrNull { it.id == st.extraSelectedPkgId }
            ?: st.stagedPackages.firstOrNull()
        if (pkg == null) {
            onToast("Pilih paket YFT terlebih dahulu.", true)
            return
        }
        val plan = st.yftAddonPlan ?: KnvjExtraEngine.checkYftPackage(pkg, st.extraYftResName, st.targetReport)
        updateState {
            it.copy(
                busy = true,
                yftAddonPlan = plan,
                lastStatusMessage = "Memproses konversi / Add-on YFT (${plan.cleanResName})…",
                lastStatusOk = true,
                lastStatusCode = "CONVERT_YFT"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val exec = KnvjExtraEngine.convertYftAddonWithRollback(app, pkg, plan, target)
                val updatedBackups = if (exec.newBackups.isNotEmpty()) exec.newBackups + snap.backups else snap.backups
                val updatedMods = if (exec.ok && exec.installedMod != null) {
                    listOf(exec.installedMod) + snap.installedMods.filterNot { it.resName == exec.installedMod.resName && it.category == exec.installedMod.category }
                } else snap.installedMods
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "convert_yft",
                    fileName = pkg.displayName,
                    code = exec.code,
                    ok = exec.ok,
                    detail = exec.message,
                    sha256 = exec.sha256.ifBlank { pkg.sha256 },
                    sizeBytes = exec.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = updatedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(exec, updatedBackups, updatedMods, updatedHistory)
            }
            val (exec, backups, mods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    installedMods = mods,
                    history = history,
                    lastStatusMessage = exec.message,
                    lastStatusOk = exec.ok,
                    lastStatusCode = exec.code
                )
            }
            onToast(exec.message, !exec.ok)
        }
    }

    fun setHandlingVehicleModel(model: String) {
        updateState { it.copy(handlingVehicleModel = model) }
    }

    fun setHandlingPreset(preset: KnvjHandlingPreset) {
        updateState { it.copy(handlingPreset = preset) }
    }

    fun setTurboKitStage(stage: KnvjTurboKitStage) {
        updateState { it.copy(turboKitStage = stage) }
    }

    fun scanTurboAndHandling() {
        val st = getState()
        val pkg = st.stagedPackages.firstOrNull { it.id == st.extraSelectedPkgId }
            ?: st.stagedPackages.firstOrNull()
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Memindai handling.meta & kit Turbo pada target game…",
                lastStatusOk = true,
                lastStatusCode = "SCAN_TURBO"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val report = KnvjExtraEngine.scanTurboAndHandling(app, target, pkg)
                Pair(report, target)
            }
            val (report, target) = result
            updateState {
                it.copy(
                    busy = false,
                    targetReport = target,
                    turboScanReport = report,
                    lastStatusMessage = report.summary,
                    lastStatusOk = true,
                    lastStatusCode = "TURBO_SCANNED"
                )
            }
            onToast(report.summary, false)
        }
    }

    fun applyHandlingAndTurbo() {
        val st = getState()
        val model = st.handlingVehicleModel.ifBlank { "elegy" }
        updateState {
            it.copy(
                busy = true,
                lastStatusMessage = "Backup & menerapkan CHandlingData + ${st.turboKitStage.label} ($model)…",
                lastStatusOk = true,
                lastStatusCode = "APPLY_HANDLING"
            )
        }
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val target = KnvjBackupStore.detectGameTarget(app, snap.safGameTreeUri, getGameVersion())
                val exec = KnvjExtraEngine.applyHandlingAndTurboWithRollback(
                    context = app,
                    vehicleModel = model,
                    preset = st.handlingPreset,
                    turboStage = st.turboKitStage,
                    targetReport = target
                )
                val updatedBackups = if (exec.newBackups.isNotEmpty()) exec.newBackups + snap.backups else snap.backups
                val updatedMods = if (exec.ok && exec.installedMod != null) {
                    listOf(exec.installedMod) + snap.installedMods.filterNot { it.id == exec.installedMod.id }
                } else snap.installedMods
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "apply_handling",
                    fileName = "${model}_handling.meta",
                    code = exec.code,
                    ok = exec.ok,
                    detail = exec.message,
                    sha256 = exec.sha256,
                    sizeBytes = exec.sizeBytes,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updatedHistory,
                    backups = updatedBackups,
                    installedMods = updatedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                DataFour(exec, updatedBackups, updatedMods, updatedHistory)
            }
            val (exec, backups, mods, history) = result
            updateState {
                it.copy(
                    busy = false,
                    backups = backups,
                    installedMods = mods,
                    history = history,
                    lastStatusMessage = exec.message,
                    lastStatusOk = exec.ok,
                    lastStatusCode = exec.code
                )
            }
            onToast(exec.message, !exec.ok)
        }
    }

    private fun recordHistory(
        action: String,
        fileName: String,
        code: String,
        ok: Boolean,
        detail: String
    ) {
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                val snap = KnvjStorage.loadPersistedFullState(app)
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = action,
                    fileName = fileName,
                    code = code,
                    ok = ok,
                    detail = detail,
                    timestampMs = System.currentTimeMillis()
                )
                val updated = listOf(entry) + snap.history.take(149)
                KnvjStorage.savePersistedFullState(
                    context = app,
                    stagedPackages = snap.stagedPackages,
                    history = updated,
                    backups = snap.backups,
                    installedMods = snap.installedMods,
                    safGameTreeUri = snap.safGameTreeUri
                )
                Triple(snap.stagedPackages, updated, KnvjStorage.getStorageStatus(app, snap.stagedPackages.size))
            }
            val (curStaged, nextHistory, storage) = result
            updateState {
                it.copy(
                    stagedPackages = curStaged,
                    history = nextHistory,
                    storage = storage,
                    lastStatusMessage = detail,
                    lastStatusOk = ok,
                    lastStatusCode = code
                )
            }
        }
    }

    private data class DataFour<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
