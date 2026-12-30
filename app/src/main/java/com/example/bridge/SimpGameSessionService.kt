package com.example.bridge

import android.app.Service
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/** Non-exported, same-app session endpoint hosted in :game. */
class SimpGameSessionService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutex = Mutex()
    private data class Subscription(val job: Job, val death: IBinder.DeathRecipient)
    private val subscriptions = mutableMapOf<IBinder, Subscription>()
    private val endpoint = Messenger(Handler(Looper.getMainLooper()) { msg ->
        if (msg.sendingUid == Process.myUid() && msg.arg2 == SimpIpcProtocol.VERSION) {
            val target = msg.replyTo
            if (target != null) {
                val op = msg.what
                val id = msg.arg1
                val data = Bundle(msg.data)
                when (op) {
                    SimpIpcProtocol.SUBSCRIBE -> subscribe(target, id, data.getString("sessionId"))
                    SimpIpcProtocol.UNSUBSCRIBE -> remove(target.binder)
                    else -> scope.launch {
                        val reply = try {
                            withTimeoutOrNull(1800L) { mutex.withLock { handle(op, data) } }
                                ?: SimpIpcProtocol.error(-11, "Runtime timeout")
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            SimpIpcProtocol.error(-12, "Runtime tidak dapat memproses permintaan")
                        }
                        send(target, SimpIpcProtocol.REPLY, id, reply)
                    }
                }
            }
        }
        true
    })

    override fun onBind(intent: Intent?): IBinder = endpoint.binder

    private suspend fun handle(op: Int, data: Bundle): Bundle {
        val backend = SimpRuntimeBackend.current
        val status = backend?.getStatus() ?: SimpIpcProtocol.disconnected()
        val ready = eligible(status) && RuntimeSessionGate.validSessionId(status.sessionId) && backend != null && SimpRuntimeBackend.current === backend
        if (op == SimpIpcProtocol.STATUS) {
            return SimpIpcProtocol.status(status.copy(connected = ready))
        }
        if (status.mode == SessionMode.ONLINE) return SimpIpcProtocol.result(CommandResult.onlineBlocked())
        if (!ready || backend == null) return SimpIpcProtocol.error(-10, "Runtime game belum terhubung")
        val sessionId = data.getString("sessionId")
        if (!RuntimeSessionGate.matches(status.sessionId, sessionId)) return SimpIpcProtocol.error(-15, "Token sesi tidak cocok")
        when (op) {
            SimpIpcProtocol.EXEC -> {
                val command = data.getString("command").orEmpty()
                require(command.length in 1..SimpIpcProtocol.MAX_TEXT)
                val args = SimpIpcProtocol.decodeArgs(data.getBundle("args") ?: Bundle())
                return SimpIpcProtocol.result(backend.execForSession(requireNotNull(sessionId), command, args))
            }
            SimpIpcProtocol.MENU -> backend.setMenuState(data.getBoolean("open"))
            SimpIpcProtocol.ASPECT -> {
                val ratio = data.getFloat("ratio", Float.NaN)
                require(ratio.isFinite() && ratio in 0.3f..5f)
                backend.setAspect(ratio)
            }
            SimpIpcProtocol.TOUCH -> backend.setTouch(bounded(data))
            SimpIpcProtocol.GAMEPAD -> backend.setGamepadConfig(bounded(data))
            else -> return SimpIpcProtocol.error(-13, "Operasi IPC tidak dikenal")
        }
        return SimpIpcProtocol.result(CommandResult(true, 0, "Diterima backend", "0|Diterima backend"))
    }

    private fun bounded(data: Bundle): String = data.getString("value").orEmpty().also {
        require(it.length in 1..SimpIpcProtocol.MAX_TEXT)
    }

    private fun eligible(status: BridgeStatus): Boolean =
        RuntimeLaunchPolicy.verified(status.connected, status.isMock, status.gameVersion.label,
            status.mode.name, GameDataVersion.V1_61_1.label, status.mode.name)

    private fun subscribe(target: Messenger, id: Int, sessionId: String?) {
        val key = target.binder
        remove(key)
        if (subscriptions.size >= 4 || !RuntimeSessionGate.validSessionId(sessionId)) return
        val death = IBinder.DeathRecipient { scope.launch { remove(key) } }
        try { key.linkToDeath(death, 0) } catch (_: Exception) { return }
        val job = scope.launch(start = CoroutineStart.LAZY) {
            SimpRuntimeBackend.changes.collectLatest { backend ->
                if (backend != null) {
                    try {
                        backend.onGamepadEvent().collect { event ->
                            val ready = withTimeoutOrNull(500L) { val status = backend.getStatus(); eligible(status) && RuntimeSessionGate.matches(sessionId, status.sessionId) } == true
                            if (ready && SimpRuntimeBackend.current === backend) {
                                val payload = Bundle().apply { putString("event", event.take(SimpIpcProtocol.MAX_TEXT)) }
                                if (!send(target, SimpIpcProtocol.EVENT, id, payload)) remove(key)
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        // No event is fabricated. A future backend registration can reconnect.
                    }
                }
            }
        }
        subscriptions[key] = Subscription(job, death)
        job.start()
    }

    private fun remove(key: IBinder) {
        subscriptions.remove(key)?.let {
            it.job.cancel()
            runCatching { key.unlinkToDeath(it.death, 0) }
        }
    }

    private fun send(target: Messenger, what: Int, id: Int, payload: Bundle): Boolean =
        runCatching {
            target.send(Message.obtain(null, what).apply {
                arg1 = id
                arg2 = SimpIpcProtocol.VERSION
                data = payload
            })
        }.isSuccess

    override fun onDestroy() {
        subscriptions.keys.toList().forEach(::remove)
        scope.cancel()
        super.onDestroy()
    }
}
