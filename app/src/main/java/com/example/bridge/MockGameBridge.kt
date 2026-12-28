package com.example.bridge

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.random.Random

/**
 * In-memory mock implementation of GameBridge for UI preview and interactive control testing.
 * Strictly honors the SP-only online guard: returns "-3|Disabled in Online session (SP-only)".
 */
class MockGameBridge : GameBridge {
    @Volatile
    var sessionMode: SessionMode = SessionMode.STORY

    @Volatile
    var gameVersion: GameDataVersion = GameDataVersion.V1_61_1

    @Volatile
    var trainerEnabled: Boolean = true

    @Volatile
    var connected: Boolean = true

    private val gamepadEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    private val runtimeState = mutableMapOf<String, String>()

    override suspend fun getStatus(): BridgeStatus {
        return BridgeStatus(
            connected = connected && trainerEnabled,
            mode = sessionMode,
            gameVersion = gameVersion,
            isMock = true
        )
    }

    override suspend fun exec(command: String, args: Map<String, Any?>): CommandResult {
        delay(Random.nextLong(60, 145))

        // Hard SP-only online guard (must match D4 Trainer 3.1 exact string!)
        if (sessionMode == SessionMode.ONLINE) {
            return CommandResult.onlineBlocked()
        }

        if (!trainerEnabled) {
            return CommandResult(
                ok = false,
                code = -1,
                message = "Trainer disabled (d4t_trainer_enabled=false)",
                raw = "-1|Trainer disabled (d4t_trainer_enabled=false)"
            )
        }

        if (!connected) {
            return CommandResult(
                ok = false,
                code = -2,
                message = "Bridge disconnected (mock)",
                raw = "-2|Bridge disconnected (mock)"
            )
        }

        val valueStr = args["value"]?.toString()
        if (valueStr != null) {
            runtimeState[command] = valueStr
        }

        val message = when {
            command == "pl_god" -> if (valueStr == "true") "Invincibility ON" else "Invincibility OFF"
            command == "ext_pl_full_armor" -> "Health & armour restored"
            command == "ext_veh_fix_all" -> "Vehicle repaired & washed"
            command == "ext_tp_waypoint" -> "Teleported to waypoint (mock)"
            command == "ext_tp_ground" -> "Grounded safely (mock)"
            command.startsWith("ext_tp_up") -> "Elevated +50m (mock)"
            command == "ext_tp_wp_here" -> "Waypoint set at player pos"
            command == "ext_spooner_delete_all" -> "Deleted spooner entities (mock)"
            command.startsWith("ext_enb_") -> "ENB param synced (mock)"
            command.startsWith("ext_lsc_") -> "SIMP Customs applied (mock)"
            command.startsWith("ext_world_") -> "World state updated (mock)"
            command.startsWith("ext_weather") -> "Weather applied (mock)"
            command.startsWith("ext_time") -> "Time updated (mock)"
            command.startsWith("pl_bg_") -> "Bodyguard squad command executed (mock)"
            command.startsWith("ext_veh_") -> "Vehicle command executed (mock)"
            command.startsWith("ext_weap_") -> "Weapon option updated (mock)"
            command == "ext_misc_reset_all" -> "Reset all trainer flags (mock)"
            valueStr != null -> "OK: $command = $valueStr"
            else -> "Executed: $command (mock)"
        }

        return CommandResult(
            ok = true,
            code = 0,
            message = message,
            raw = "0|$message"
        )
    }

    override suspend fun setMenuState(open: Boolean) {
        runtimeState["TX_106_MENU_STATE"] = if (open) "1" else "0"
    }

    override suspend fun setAspect(ratio: Float) {
        runtimeState["TX_103_ASPECT"] = "%.3f".format(ratio)
    }

    override suspend fun setTouch(stateLabel: String) {
        runtimeState["TX_101_TOUCH"] = stateLabel
    }

    override suspend fun setGamepadConfig(config: String) {
        runtimeState["TX_105_GAMEPAD"] = config
    }

    override fun onGamepadEvent(): Flow<String> = gamepadEvents.asSharedFlow()
}
