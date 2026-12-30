package com.example.bridge

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Run on a clean debug installation, without a registered runtime backend. */
@RunWith(AndroidJUnit4::class)
class SimpGameSessionInstrumentedTest {
    private fun bridge() = BinderGameBridge(InstrumentationRegistry.getInstrumentation().targetContext)

    @Test fun transportRespondsWithoutPretendingGameIsRunning() = runBlocking {
        val client = bridge()
        assertTrue("Private Binder must respond", client.isTransportAvailable())
        val status = client.getStatus()
        assertFalse(status.connected)
        assertFalse(status.isMock)
        assertEquals(GameDataVersion.UNKNOWN, status.gameVersion)
    }

    @Test fun disconnectedCommandsFailClosed() = runBlocking {
        val result = bridge().execForSession("123e4567-e89b-12d3-a456-426614174000", "test.noop")
        assertFalse(result.ok)
        assertEquals(-10, result.code)
    }

    @Test fun unsafeArgumentTypeRejectedLocally() = runBlocking {
        val result = bridge().execForSession("123e4567-e89b-12d3-a456-426614174000", "test.noop", mapOf("unsupported" to listOf(1)))
        assertFalse(result.ok)
        assertEquals(-14, result.code)
    }

    @Test fun noSyntheticGamepadEvent() = runBlocking {
        assertNull(withTimeoutOrNull(1500L) { bridge().onGamepadEvent().first() })
    }
}
