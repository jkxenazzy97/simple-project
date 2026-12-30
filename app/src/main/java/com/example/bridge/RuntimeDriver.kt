package com.example.bridge

import kotlinx.coroutines.flow.Flow
import java.util.UUID

/** Correlates a launch request with the one actual runtime session it starts. */
data class RuntimeLaunchRequest(
    val sessionId: String,
    val mode: SessionMode,
    val version: GameDataVersion,
    val trainerEnabled: Boolean
) {
    init {
        require(RuntimeSessionGate.validSessionId(sessionId))
        require(RuntimeLaunchPolicy.canRequest(version.label, mode.name, true, true))
    }

    companion object {
        fun new(mode: SessionMode, version: GameDataVersion, trainerEnabled: Boolean) =
            RuntimeLaunchRequest(UUID.randomUUID().toString(), mode, version, trainerEnabled)
    }
}

/** Information must come from the actual engine adapter, not Android activity visibility. */
data class RuntimeSnapshot(
    val sessionId: String,
    val mode: SessionMode,
    val version: GameDataVersion,
    val nativeReady: Boolean,
    val isMock: Boolean
)

/**
 * Contract for an owner-authorized engine SDK or adapter, implemented in :game.
 * Every command must enforce its own native session/mode check atomically with execution.
 * All suspend functions must be non-blocking/cancellable or marshal onto the proper engine thread.
 * This source intentionally does not provide a mock implementation or game binary.
 */
interface RuntimeDriver {
    // UI action IDs, not native command strings. An implementation must independently
    // map each advertised ID to a verified, parameter-complete offline operation.
    suspend fun overlayActionKeys(sessionId: String): Set<String> = emptySet()
    suspend fun performOverlayAction(sessionId: String, actionKey: String): CommandResult =
        CommandResult(false, -16, "Aksi tidak tersedia", "-16|Aksi tidak tersedia")

    suspend fun snapshot(): RuntimeSnapshot
    suspend fun execute(sessionId: String, command: String, args: Map<String, Any?>): CommandResult
    suspend fun setMenuState(sessionId: String, open: Boolean)
    suspend fun setAspect(sessionId: String, ratio: Float)
    suspend fun setTouch(sessionId: String, stateLabel: String)
    suspend fun setGamepadConfig(sessionId: String, config: String)
    fun gamepadEvents(sessionId: String): Flow<String>
    suspend fun release(sessionId: String)
}
