package com.example.bridge

import kotlinx.coroutines.flow.Flow

enum class SessionMode(val code: Int, val labelId: String, val labelEn: String) {
    ONLINE(0, "Online", "Online"),
    STORY(1, "Story Mode", "Story Mode"),
    SANDBOX(2, "Sandbox 100%", "Sandbox 100%")
}

enum class GameDataVersion(
    val code: Int,
    val label: String,
    val activityClass: String,
    val engineLib: String,
    val trainerLib: String,
    val bodyguardLib: String
) {
    V1_61_1(
        code = 1,
        label = "1.61.1",
        activityClass = "com.d4trainer.plus.GTAVNativeActivity161",
        engineLib = "libgt61.so",
        trainerLib = "libd4trainer161.so",
        bodyguardLib = "libd4bodyguard161.so"
    ),
    V1_73_0(
        code = 2,
        label = "1.73.0",
        activityClass = "com.thegwchr.fuzzy.GTAVNativeActivity",
        engineLib = "libgtav.so",
        trainerLib = "libd4trainer.so",
        bodyguardLib = "libd4bodyguard.so"
    ),
    UNKNOWN(
        code = 0,
        label = "unknown",
        activityClass = "com.d4trainer.plus.GTAVNativeActivity161",
        engineLib = "libgt61.so",
        trainerLib = "libd4trainer161.so",
        bodyguardLib = "libd4bodyguard161.so"
    )
}

enum class MenuItemClass(val badge: String, val defaultReason: String) {
    CLASS_A("A", "Local UI setting"),
    CLASS_B("B", "Requires arm64 native bridge verified on offline Story mode"),
    CLASS_C("C", "Unavailable by policy (single-player offline only)"),
    CLASS_D("D", "Policy / restricted action")
}

object MenuItemType {
    const val SUBMENU = 1
    const val TOGGLE = 2
    const val ACTION = 3
    const val SLIDER = 4
    const val SELECT = 5
    const val TEXT_INPUT = 7
    const val COLOR_PICKER = 8
    const val CONFIRM_ACTION = 9
    const val INFO = 10
    const val SECTION_HEADER = 11
}

data class MenuItem(
    val key: String,
    val parent: String,
    val label: String,
    val labelId: String = label,
    val target: String,
    val command: String? = null,
    val itemClass: MenuItemClass = MenuItemClass.CLASS_B,
    val type: Int,
    val path: String,
    val description: String,
    val keywords: String = "",
    val min: Float = 0f,
    val max: Float = 100f,
    val step: Float = 1f,
    val decimals: Int = 0,
    val defaultValue: Float = 0f,
    val options: List<String> = emptyList(),
    val disabled: Boolean = false,
    val reason: String? = null,
    val confirmMessage: String? = null,
    val iconKey: String = "default"
)

data class CommandResult(
    val ok: Boolean,
    val code: Int,
    val message: String,
    val raw: String
) {
    companion object {
        const val ONLINE_BLOCKED_RAW = "-3|Disabled in Online session (SP-only)"
        fun onlineBlocked() = CommandResult(
            ok = false,
            code = -3,
            message = "Disabled in Online session (SP-only)",
            raw = ONLINE_BLOCKED_RAW
        )
    }
}

data class BridgeStatus(
    val connected: Boolean,
    val mode: SessionMode,
    val gameVersion: GameDataVersion,
    val isMock: Boolean,
    val sessionId: String? = null
)

data class CommandLogEntry(
    val id: Long,
    val timeLabel: String,
    val key: String,
    val command: String,
    val replyRaw: String,
    val ok: Boolean,
    val code: Int
)

interface GameBridge {
    suspend fun getStatus(): BridgeStatus
    suspend fun exec(command: String, args: Map<String, Any?> = emptyMap()): CommandResult
    /** Session-aware production commands; older/test bridges fail closed by default. */
    suspend fun execForSession(sessionId: String, command: String, args: Map<String, Any?> = emptyMap()): CommandResult =
        CommandResult(false, -15, "Token sesi belum didukung", "-15|Token sesi belum didukung")
    suspend fun setMenuState(open: Boolean)
    suspend fun setAspect(ratio: Float)
    suspend fun setTouch(stateLabel: String)
    suspend fun setGamepadConfig(config: String)
    fun onGamepadEvent(): Flow<String>
}

