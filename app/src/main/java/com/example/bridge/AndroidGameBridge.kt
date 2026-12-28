package com.example.bridge

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Documented stub for a real Android Binder / JNI bridge matching D4 Trainer 3.1 architecture.
 * NOT connected to any game engine or native library (.so).
 *
 * Binder interface: com.d4trainer.IGameSession
 *   TX 2   -> Check online status (returns 1/0)
 *   TX 3   -> Get launch mode string
 *   TX 4   -> NativeBridge status (code, tick, text)
 *   TX 5   -> Route command (pl_bg_* -> libd4bodyguard*, ext_* -> libd4ext, else libd4trainer*)
 *   TX 6   -> RAM monitor tick & notice
 *   TX 7   -> Notify RAM monitor
 *   TX 101 -> TX_SET_TOUCH
 *   TX 102 -> TX_EXEC_SYNC (D4ExtBridge.execBinderCommand)
 *   TX 103 -> TX_SET_ASPECT
 *   TX 104 -> TX_REGISTER_GAMEPAD_CB (com.d4trainer.IGamepadCallback, event 1)
 *   TX 105 -> TX_SET_GAMEPAD_CONFIG
 *   TX 106 -> TX_SET_MENU_STATE
 *
 * Game version mapping (verified from GameVersionDetector 3.1):
 *   1.61.1 (code 1) -> GTAVNativeActivity161 -> libgt61.so / libd4trainer161.so / libd4bodyguard161.so
 *   1.73.0 (code 2) -> GTAVNativeActivity    -> libgtav.so / libd4trainer.so    / libd4bodyguard.so
 */
class AndroidGameBridgeStub : GameBridge {
    override suspend fun getStatus(): BridgeStatus {
        return BridgeStatus(
            connected = false,
            mode = SessionMode.STORY,
            gameVersion = GameDataVersion.UNKNOWN,
            isMock = false
        )
    }

    override suspend fun exec(command: String, args: Map<String, Any?>): CommandResult {
        return CommandResult(
            ok = false,
            code = -10,
            message = "AndroidGameBridgeStub belum terhubung ke proses :game",
            raw = "-10|AndroidGameBridgeStub not bound to :game process"
        )
    }

    override suspend fun setMenuState(open: Boolean) = Unit
    override suspend fun setAspect(ratio: Float) = Unit
    override suspend fun setTouch(stateLabel: String) = Unit
    override suspend fun setGamepadConfig(config: String) = Unit
    override fun onGamepadEvent(): Flow<String> = emptyFlow()
}
