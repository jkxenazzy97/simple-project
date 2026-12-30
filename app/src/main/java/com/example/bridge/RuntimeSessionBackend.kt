package com.example.bridge

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Real session lifecycle wrapper. The driver is provided by an authorized runtime.
 * Register this from the actual :game activity/service, not from the launcher UI.
 */
class RuntimeSessionBackend private constructor(
    private val request: RuntimeLaunchRequest,
    private val driver: RuntimeDriver
) : GameBridge {
    private val gate = RuntimeSessionGate(request.sessionId, request.version.label, request.mode.name)
    private val mutex = Mutex()
    @Volatile private var closed = false

    /** Called only from real runtime lifecycle; resume is not native readiness. */
    fun onResume() = gate.resume()
    fun onPause() = gate.pause()

    suspend fun shutdown(): Boolean {
        gate.close()
        SimpRuntimeBackend.detach(this)
        // Detach immediately; report release failure instead of claiming it succeeded.
        return withContext(NonCancellable) {
            withTimeoutOrNull(3_000L) {
                mutex.withLock {
                    if (closed) return@withLock false
                    closed = true
                    driver.release(request.sessionId)
                    true
                }
            } == true
        }
    }

    private suspend fun statusLocked(): BridgeStatus {
        if (closed) return SimpIpcProtocol.disconnected()
        val current = try { driver.snapshot() }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { return SimpIpcProtocol.disconnected() }
        val ready = gate.permits(current.sessionId, current.version.label, current.mode.name,
            current.nativeReady, current.isMock)
        return BridgeStatus(ready, current.mode, current.version, current.isMock, current.sessionId)
    }

    override suspend fun getStatus(): BridgeStatus = mutex.withLock { statusLocked() }
    override suspend fun exec(command: String, args: Map<String, Any?>): CommandResult =
        CommandResult(false, -15, "Token sesi diperlukan", "-15|Token sesi diperlukan")

    override suspend fun execForSession(sessionId: String, command: String, args: Map<String, Any?>): CommandResult =
        mutex.withLock {
            val status = statusLocked()
            if (status.mode == SessionMode.ONLINE) return@withLock CommandResult.onlineBlocked()
            if (!request.trainerEnabled || !status.connected || !RuntimeSessionGate.matches(request.sessionId, sessionId)) {
                return@withLock CommandResult(false, -10, "Sesi trainer belum siap", "-10|Sesi trainer belum siap")
            }
            driver.execute(request.sessionId, command, args)
        }

    private fun overlayAllowed(sessionId: String, status: BridgeStatus): Boolean =
        RuntimeOverlayPolicy.sessionAllowed(request.trainerEnabled, status.connected, status.isMock,
            request.sessionId, sessionId, status.sessionId, request.version.label,
            status.gameVersion.label, request.mode.name, status.mode.name)

    suspend fun overlayActionKeys(sessionId: String): Set<String> = mutex.withLock {
        if (!overlayAllowed(sessionId, statusLocked())) return@withLock emptySet()
        driver.overlayActionKeys(sessionId).filter { RuntimeOverlayPolicy.validActionKey(it) }.toSet()
    }

    suspend fun performOverlayAction(sessionId: String, actionKey: String): CommandResult = mutex.withLock {
        if (!overlayAllowed(sessionId, statusLocked()) ||
            !RuntimeOverlayPolicy.validActionKey(actionKey) ||
            actionKey !in driver.overlayActionKeys(sessionId)) {
            return@withLock CommandResult(false, -16, "Aksi tidak tersedia", "-16|Aksi tidak tersedia")
        }
        // Driver is responsible for an atomic native session check and the exact operation.
        driver.performOverlayAction(sessionId, actionKey)
    }

    private suspend fun configure(action: suspend () -> Unit) {
        mutex.withLock {
            check(statusLocked().connected) { "Sesi runtime belum siap" }
            action()
        }
    }

    override suspend fun setMenuState(open: Boolean) =
        configure { check(request.trainerEnabled); driver.setMenuState(request.sessionId, open) }
    override suspend fun setAspect(ratio: Float) =
        configure { driver.setAspect(request.sessionId, ratio) }
    override suspend fun setTouch(stateLabel: String) =
        configure { driver.setTouch(request.sessionId, stateLabel) }
    override suspend fun setGamepadConfig(config: String) =
        configure { driver.setGamepadConfig(request.sessionId, config) }

    override fun onGamepadEvent(): Flow<String> =
        driver.gamepadEvents(request.sessionId).filter { getStatus().connected }

    companion object {
        /** Calling this only installs the adapter; ready remains false until native readiness + resume. */
        fun attach(request: RuntimeLaunchRequest, driver: RuntimeDriver): RuntimeSessionBackend =
            RuntimeSessionBackend(request, driver).also { SimpRuntimeBackend.attach(it) }
    }
}
