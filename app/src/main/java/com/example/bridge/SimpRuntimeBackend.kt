package com.example.bridge

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Process-local backend registration for an authorized game adapter.
 * Attach from the actual runtime lifecycle in :game, after it owns a real session.
 * No mock or native library is installed by this module.
 */
object SimpRuntimeBackend {
    private val mutableBackend = MutableStateFlow<GameBridge?>(null)
    internal val changes = mutableBackend.asStateFlow()
    internal val current: GameBridge? get() = changes.value

    fun attach(backend: GameBridge) {
        require(backend !is BinderGameBridge) { "Do not attach an IPC client as its own backend." }
        check(mutableBackend.compareAndSet(null, backend)) { "A runtime backend is already attached." }
    }
    fun detach(backend: GameBridge) {
        mutableBackend.compareAndSet(backend, null)
    }
}
