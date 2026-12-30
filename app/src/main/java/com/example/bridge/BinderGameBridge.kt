package com.example.bridge

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicInteger

/**
 * Real Android Messenger transport to the app's own non-exported service.
 * A responding Binder is not evidence of a running game.
 * Each request binds/unbinds; failed commands are never automatically replayed.
 */
class BinderGameBridge(context: Context) : GameBridge {
    private val app = context.applicationContext
    private val sequence = AtomicInteger()
    @Volatile private var currentSessionId: String? = null
    private fun nextId() = sequence.incrementAndGet()
    private fun intent() = Intent(app, SimpGameSessionService::class.java)

    private suspend fun request(op: Int, payload: Bundle = Bundle()): Bundle? =
        withContext(Dispatchers.Main.immediate) {
            val id = nextId()
            val reply = CompletableDeferred<Bundle?>()
            val receiver = Messenger(Handler(Looper.getMainLooper()) { message ->
                if (message.sendingUid == Process.myUid() &&
                    message.what == SimpIpcProtocol.REPLY &&
                    message.arg1 == id && message.arg2 == SimpIpcProtocol.VERSION
                ) reply.complete(Bundle(message.data))
                true
            })
            val connection = object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                    if (binder == null || !reply.isActive) { reply.complete(null); return }
                    val sent = runCatching {
                        Messenger(binder).send(Message.obtain(null, op).apply {
                            arg1 = id
                            arg2 = SimpIpcProtocol.VERSION
                            data = payload
                            replyTo = receiver
                        })
                    }.isSuccess
                    if (!sent) reply.complete(null)
                }
                override fun onServiceDisconnected(name: ComponentName?) { reply.complete(null) }
                override fun onBindingDied(name: ComponentName?) { reply.complete(null) }
                override fun onNullBinding(name: ComponentName?) { reply.complete(null) }
            }
            var bound = false
            try {
                bound = runCatching { app.bindService(intent(), connection, Context.BIND_AUTO_CREATE) }.getOrDefault(false)
                if (!bound) null else withTimeoutOrNull(2400L) { reply.await() }
            } finally {
                reply.cancel()
                if (bound) runCatching { app.unbindService(connection) }
            }
        }

    /** Test/diagnostic only: confirms the private IPC endpoint replied, not game readiness. */
    suspend fun isTransportAvailable(): Boolean =
        request(SimpIpcProtocol.STATUS)?.containsKey("connected") == true

    override suspend fun getStatus(): BridgeStatus {
        currentSessionId = null
        val response = request(SimpIpcProtocol.STATUS) ?: return SimpIpcProtocol.disconnected()
        val mode = SessionMode.entries.firstOrNull { it.name == response.getString("mode") }
            ?: return SimpIpcProtocol.disconnected()
        val version = GameDataVersion.entries.firstOrNull { it.name == response.getString("version") }
            ?: return SimpIpcProtocol.disconnected()
        val id = response.getString("sessionId")
        val connected = response.getBoolean("connected", false) && RuntimeSessionGate.validSessionId(id)
        if (connected && !response.getBoolean("mock", true)) currentSessionId = id
        return BridgeStatus(connected, mode, version, response.getBoolean("mock", true), id)
    }

    override suspend fun exec(command: String, args: Map<String, Any?>): CommandResult =
        CommandResult(false, -15, "Token sesi diperlukan", "-15|Token sesi diperlukan")

    override suspend fun execForSession(sessionId: String, command: String, args: Map<String, Any?>): CommandResult {
        if (!RuntimeSessionGate.validSessionId(sessionId)) return CommandResult(false, -15,
            "Token sesi tidak valid", "-15|Token sesi tidak valid")
        val payload = try {
            require(command.length in 1..SimpIpcProtocol.MAX_TEXT)
            Bundle().apply {
                putString("sessionId", sessionId)
                putString("command", command)
                putBundle("args", SimpIpcProtocol.args(args))
            }
        } catch (_: IllegalArgumentException) {
            return CommandResult(false, -14, "Command tidak valid", "-14|Command tidak valid")
        }
        val response = request(SimpIpcProtocol.EXEC, payload)
            ?: return CommandResult(false, -11, "IPC tidak merespons", "-11|IPC tidak merespons")
        val code = response.getInt("code", -12)
        return CommandResult(response.getBoolean("ok", false) && code == 0, code,
            response.getString("message") ?: "Balasan runtime tidak valid",
            response.getString("raw") ?: "-12|Balasan runtime tidak valid")
    }

    override suspend fun setMenuState(open: Boolean) {
        request(SimpIpcProtocol.MENU, sessionPayload().apply { putBoolean("open", open) })
    }

    override suspend fun setAspect(ratio: Float) {
        if (ratio.isFinite() && ratio in 0.3f..5f) {
            request(SimpIpcProtocol.ASPECT, sessionPayload().apply { putFloat("ratio", ratio) })
        }
    }

    override suspend fun setTouch(stateLabel: String) {
        if (stateLabel.length in 1..SimpIpcProtocol.MAX_TEXT) {
            request(SimpIpcProtocol.TOUCH, sessionPayload().apply { putString("value", stateLabel) })
        }
    }

    override suspend fun setGamepadConfig(config: String) {
        if (config.length in 1..SimpIpcProtocol.MAX_TEXT) {
            request(SimpIpcProtocol.GAMEPAD, sessionPayload().apply { putString("value", config) })
        }
    }

    private fun sessionPayload() = Bundle().apply { putString("sessionId", currentSessionId) }

    /** Actual event subscription; no event is emitted unless supplied by the live backend. */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onGamepadEvent(): Flow<String> = callbackFlow {
        val id = nextId()
        val subscribedSession = currentSessionId
        var remote: Messenger? = null
        val receiver = Messenger(Handler(Looper.getMainLooper()) { message ->
            if (message.sendingUid == Process.myUid() &&
                message.what == SimpIpcProtocol.EVENT &&
                message.arg1 == id && message.arg2 == SimpIpcProtocol.VERSION
            ) message.data.getString("event")?.let { trySend(it) }
            true
        })
        fun send(op: Int): Boolean {
            val target = remote ?: return false
            return runCatching {
                target.send(Message.obtain(null, op).apply {
                    arg1 = id
                    arg2 = SimpIpcProtocol.VERSION
                    replyTo = receiver
                    data = Bundle().apply { putString("sessionId", subscribedSession) }
                })
            }.isSuccess
        }
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                remote = binder?.let { Messenger(it) }
                if (!send(SimpIpcProtocol.SUBSCRIBE)) close()
            }
            override fun onServiceDisconnected(name: ComponentName?) { remote = null; close() }
            override fun onBindingDied(name: ComponentName?) { remote = null; close() }
            override fun onNullBinding(name: ComponentName?) { close() }
        }
        val bound = runCatching { app.bindService(intent(), connection, Context.BIND_AUTO_CREATE) }.getOrDefault(false)
        if (!bound) close()
        // awaitClose can execute on a cancellation thread; perform Android unbind on main.
        awaitClose {
            Handler(Looper.getMainLooper()).post {
                send(SimpIpcProtocol.UNSUBSCRIBE)
                if (bound) runCatching { app.unbindService(connection) }
                remote = null
            }
        }
    }.flowOn(Dispatchers.Main.immediate)
}
