package com.example.bridge

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Synthetic driver lives ONLY in test source; never registered in production. */
@RunWith(AndroidJUnit4::class)
class RuntimeSessionBackendInstrumentedTest {
    @Test fun lifecycleAndStaleSession() = runBlocking {
        val request = RuntimeLaunchRequest.new(SessionMode.STORY, GameDataVersion.V1_61_1, true)
        var ready = false
        var executed = 0
        var released = false
        val driver = object : RuntimeDriver {
            override suspend fun snapshot() = RuntimeSnapshot(
                request.sessionId, request.mode, request.version, ready, false
            )
            override suspend fun execute(sessionId: String, command: String, args: Map<String, Any?>): CommandResult {
                executed++
                return CommandResult(true, 0, "test fixture", "0|test fixture")
            }
            override suspend fun setMenuState(sessionId: String, open: Boolean) = Unit
            override suspend fun setAspect(sessionId: String, ratio: Float) = Unit
            override suspend fun setTouch(sessionId: String, stateLabel: String) = Unit
            override suspend fun setGamepadConfig(sessionId: String, config: String) = Unit
            override fun gamepadEvents(sessionId: String) = emptyFlow<String>()
            override suspend fun release(sessionId: String) { released = true }
        }
        val backend = RuntimeSessionBackend.attach(request, driver)
        try {
            assertFalse(backend.getStatus().connected)
            backend.onResume()
            assertFalse(backend.getStatus().connected)
            ready = true
            assertTrue(backend.getStatus().connected)
            assertFalse(backend.execForSession("123e4567-e89b-12d3-a456-426614174000", "test", emptyMap()).ok)
            assertEquals(0, executed)
            assertTrue(backend.execForSession(request.sessionId, "test", emptyMap()).ok)
            assertEquals(1, executed)
            backend.onPause()
            assertFalse(backend.getStatus().connected)
            assertFalse(backend.execForSession(request.sessionId, "test", emptyMap()).ok)
        } finally { backend.shutdown() }
        assertTrue(released)
        assertFalse(backend.getStatus().connected)
    }
}
