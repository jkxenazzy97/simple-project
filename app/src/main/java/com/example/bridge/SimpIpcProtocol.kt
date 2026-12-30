package com.example.bridge

import android.os.Bundle

/** SIMPLE PROJECT's own versioned message contract. No third-party transaction IDs. */
internal object SimpIpcProtocol {
    const val VERSION = 1
    const val STATUS = 1
    const val EXEC = 2
    const val MENU = 3
    const val ASPECT = 4
    const val TOUCH = 5
    const val GAMEPAD = 6
    const val SUBSCRIBE = 7
    const val UNSUBSCRIBE = 8
    const val REPLY = 100
    const val EVENT = 101
    const val MAX_TEXT = 4096
    const val MAX_ARGS = 24

    fun error(code: Int, message: String) = result(CommandResult(false, code, message, "$code|$message"))
    fun result(result: CommandResult) = Bundle().apply {
        putBoolean("ok", result.ok)
        putInt("code", result.code)
        putString("message", result.message.take(MAX_TEXT))
        putString("raw", result.raw.take(MAX_TEXT))
    }
    fun status(status: BridgeStatus) = Bundle().apply {
        putBoolean("connected", status.connected)
        putString("mode", status.mode.name)
        putString("version", status.gameVersion.name)
        putBoolean("mock", status.isMock)
        putString("sessionId", status.sessionId)
    }
    fun disconnected() = BridgeStatus(false, SessionMode.STORY, GameDataVersion.UNKNOWN, false)

    fun args(values: Map<String, Any?>): Bundle {
        require(values.size <= MAX_ARGS) { "Too many arguments" }
        return Bundle().apply {
            values.forEach { (key, value) ->
                require(key.length in 1..96)
                when (value) {
                    null -> putString(key, null)
                    is String -> { require(value.length <= MAX_TEXT); putString(key, value) }
                    is Boolean -> putBoolean(key, value)
                    is Int -> putInt(key, value)
                    is Long -> putLong(key, value)
                    is Float -> { require(value.isFinite()); putFloat(key, value) }
                    is Double -> { require(value.isFinite()); putDouble(key, value) }
                    else -> throw IllegalArgumentException("Unsupported argument type")
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    fun decodeArgs(bundle: Bundle): Map<String, Any?> {
        require(bundle.size() <= MAX_ARGS)
        return bundle.keySet().associateWith { key ->
            require(key.length in 1..96)
            val value = bundle.get(key)
            when (value) {
                null, is Boolean, is Int, is Long -> value
                is String -> { require(value.length <= MAX_TEXT); value }
                is Float -> { require(value.isFinite()); value }
                is Double -> { require(value.isFinite()); value }
                else -> throw IllegalArgumentException("Unsupported argument type")
            }
        }
    }
}
