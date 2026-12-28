package com.example.ui.state

import android.app.Application
import android.net.Uri
import com.example.data.knvj.KnvjPickPurpose
import com.example.data.knvj.KnvjStageHistoryEntry
import com.example.data.knvj.KnvjStagedPackage
import com.example.data.knvj.KnvjStorage
import com.example.data.knvj.KnvjStorageStatus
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
    val lastStatusMessage: String = "",
    val lastStatusOk: Boolean = true,
    val lastStatusCode: String = ""
)

/**
 * KNVJ Mod Stage 1 Controller:
 * Handles Android storage permissions, real SAF package staging, SHA-256 + ZIP listing,
 * path traversal rejection, and permanent history persistence. Does NOT write to game files.
 */
class KnvjController(
    private val app: Application,
    private val scope: CoroutineScope,
    private val getState: () -> KnvjUiState,
    private val updateState: ((KnvjUiState) -> KnvjUiState) -> Unit,
    private val onToast: (String, Boolean) -> Unit
) {
    fun refreshAll() {
        scope.launch {
            val (staged, history, storage) = withContext(Dispatchers.IO) {
                val (s, h) = KnvjStorage.loadPersistedState(app)
                Triple(s, h, KnvjStorage.getStorageStatus(app, s.size))
            }
            updateState {
                it.copy(
                    stagedPackages = staged,
                    history = history,
                    storage = storage
                )
            }
        }
    }

    fun setPendingPick(@Suppress("UNUSED_PARAMETER") purpose: KnvjPickPurpose) = Unit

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
            val (nextStaged, nextHistory, storage) = withContext(Dispatchers.IO) {
                val (curStaged, curHistory) = KnvjStorage.loadPersistedState(app)
                val updatedStaged = if (res.ok && res.data != null) {
                    listOf(res.data) + curStaged.filterNot { it.sha256 == res.data.sha256 }
                } else {
                    curStaged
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
                val updatedHistory = listOf(entry) + curHistory.take(149)
                KnvjStorage.savePersistedState(app, updatedStaged, updatedHistory)
                Triple(updatedStaged, updatedHistory, KnvjStorage.getStorageStatus(app, updatedStaged.size))
            }
            updateState {
                it.copy(
                    busy = false,
                    stagedPackages = nextStaged,
                    history = nextHistory,
                    storage = storage,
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
            val (nextStaged, nextHistory, storage, removedName) = withContext(Dispatchers.IO) {
                val (curStaged, curHistory) = KnvjStorage.loadPersistedState(app)
                val target = curStaged.firstOrNull { it.id == id }
                if (target != null) {
                    runCatching { File(target.stagedPath).delete() }
                }
                val updatedStaged = curStaged.filterNot { it.id == id }
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = "remove_staged",
                    fileName = target?.displayName ?: id,
                    code = "STAGING_REMOVED",
                    ok = true,
                    detail = "Paket dihapus dari folder staging aplikasi (file game tidak disentuh).",
                    sha256 = target?.sha256 ?: "",
                    sizeBytes = target?.sizeBytes ?: 0L,
                    timestampMs = System.currentTimeMillis()
                )
                val updatedHistory = listOf(entry) + curHistory.take(149)
                KnvjStorage.savePersistedState(app, updatedStaged, updatedHistory)
                val st = KnvjStorage.getStorageStatus(app, updatedStaged.size)
                DataFour(updatedStaged, updatedHistory, st, target?.displayName ?: id)
            }
            updateState {
                it.copy(
                    stagedPackages = nextStaged,
                    history = nextHistory,
                    storage = storage,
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
            val (nextHistory, storage) = withContext(Dispatchers.IO) {
                val (_, curHistory) = KnvjStorage.loadPersistedState(app)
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
                val updatedHistory = listOf(entry) + curHistory.take(149)
                KnvjStorage.savePersistedState(app, emptyList(), updatedHistory)
                updatedHistory to KnvjStorage.getStorageStatus(app, 0)
            }
            updateState {
                it.copy(
                    stagedPackages = emptyList(),
                    history = nextHistory,
                    storage = storage,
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
            val (curStaged, storage) = withContext(Dispatchers.IO) {
                val (s, _) = KnvjStorage.loadPersistedState(app)
                KnvjStorage.savePersistedState(app, s, emptyList())
                s to KnvjStorage.getStorageStatus(app, s.size)
            }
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

    private fun recordHistory(
        action: String,
        fileName: String,
        code: String,
        ok: Boolean,
        detail: String
    ) {
        scope.launch {
            val (curStaged, nextHistory, storage) = withContext(Dispatchers.IO) {
                val (s, h) = KnvjStorage.loadPersistedState(app)
                val entry = KnvjStageHistoryEntry(
                    id = UUID.randomUUID().toString(),
                    action = action,
                    fileName = fileName,
                    code = code,
                    ok = ok,
                    detail = detail,
                    timestampMs = System.currentTimeMillis()
                )
                val updated = listOf(entry) + h.take(149)
                KnvjStorage.savePersistedState(app, s, updated)
                Triple(s, updated, KnvjStorage.getStorageStatus(app, s.size))
            }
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
