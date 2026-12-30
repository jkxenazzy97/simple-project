package com.example.ui.runtime

import android.graphics.Rect
import android.view.Gravity
import android.widget.FrameLayout
import androidx.annotation.MainThread
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.example.bridge.*
import com.example.data.MenuCatalog
import kotlinx.coroutines.*

/**
 * In-process child overlay. Only the authorized real game host may instantiate this.
 * The host supplies validated safe regions in its own physical-pixel coordinates:
 * closed region must avoid all native controls; open region bounds the trainer window.
 * No system overlay, no pointer injection and no changes to native controls or game data.
 * Caller owns backend onResume/onPause/shutdown and the actual game launch.
 */
@MainThread
class SimpTrainerOverlayHost(
    private val root: FrameLayout,
    private val owner: LifecycleOwner,
    private val backend: RuntimeSessionBackend,
    private val request: RuntimeLaunchRequest,
    private val region: (open: Boolean) -> Rect?
) : DefaultLifecycleObserver {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var polling: Job? = null
    private var action: Job? = null
    private var view: ComposeView? = null
    private var open by mutableStateOf(false)
    private var available by mutableStateOf<List<MenuItem>>(emptyList())
    private var feedback by mutableStateOf("")
    private var pending by mutableStateOf(false)
    private var disposed = false
    private var appliedBounds: Rect? = null

    init { owner.lifecycle.addObserver(this) }

    override fun onResume(owner: LifecycleOwner) {
        if (disposed || polling?.isActive == true) return
        polling = scope.launch {
            while (isActive) {
                refresh()
                delay(400)
            }
        }
    }

    override fun onPause(owner: LifecycleOwner) {
        polling?.cancel()
        polling = null
        action?.cancel()
        action = null
        pending = false
        open = false
        available = emptyList()
        feedback = ""
        removeView()
    }

    override fun onDestroy(owner: LifecycleOwner) { dispose() }

    fun dispose() {
        if (disposed) return
        disposed = true
        onPause(owner)
        owner.lifecycle.removeObserver(this)
        scope.cancel()
    }

    private fun eligibleItems(keys: Set<String>): List<MenuItem> =
        MenuCatalog.allItems.filter {
            it.key in keys && !it.disabled && it.itemClass == MenuItemClass.CLASS_B &&
                it.type == MenuItemType.ACTION
        }.distinctBy { it.key }

    private suspend fun refresh() {
        val keys = try {
            withTimeoutOrNull(900) { backend.overlayActionKeys(request.sessionId) }.orEmpty()
        } catch (e: CancellationException) { throw e }
          catch (_: Exception) { emptySet() }
        available = eligibleItems(keys)
        if (available.isEmpty()) {
            action?.cancel()
            open = false
            feedback = ""
            removeView()
        } else render()
    }

    private fun render() {
        val b = region(open)?.let { Rect(it) }
        val minPx = (if (open) 160 else 48).let {
            (it * root.resources.displayMetrics.density).toInt()
        }.coerceAtLeast(1)
        if (b == null || !RuntimeOverlayPolicy.validRegion(
                owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED),
                root.isAttachedToWindow, root.width, root.height,
                b.left, b.top, b.right, b.bottom, minPx
            ) || available.isEmpty()) {
            open = false
            feedback = ""
            removeView()
            return
        }
        val layout = FrameLayout.LayoutParams(b.width(), b.height(), Gravity.TOP or Gravity.LEFT).apply {
            leftMargin = b.left
            topMargin = b.top
        }
        val current = view
        if (current != null) {
            if (appliedBounds != b) current.layoutParams = layout
        } else {
            view = ComposeView(root.context).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
                setContent {
                    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFFA2D48))) {
                        if (open) MenuPanel() else Button(
                            onClick = { open = true; feedback = ""; render() },
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) { Text("SIMP", color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                }
                root.addView(this, layout)
            }
        }
        appliedBounds = b
    }

    private fun removeView() {
        view?.let { root.removeView(it); it.disposeComposition() }
        view = null
        appliedBounds = null
    }

    private fun execute(item: MenuItem) {
        if (!open || pending || item !in available ||
            !owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
        pending = true
        feedback = ""
        action = scope.launch {
            try {
                val reply = withTimeoutOrNull(3_000) {
                    backend.performOverlayAction(request.sessionId, item.key)
                }
                feedback = if (reply == null) "Respons belum diterima; hasil tidak diketahui."
                    else "${if (reply.ok) "Runtime OK" else "Runtime gagal"} (${reply.code}): ${reply.message.take(180)}"
            } catch (e: CancellationException) { throw e }
              catch (_: Exception) { feedback = "Respons runtime gagal; hasil tidak diketahui." }
            finally { pending = false }
            refresh()
        }
    }

    @Composable
    private fun MenuPanel() {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xF0232529),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
        ) {
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("SIMP Trainer", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Sesi offline", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
                    }
                    TextButton(onClick = { open = false; feedback = ""; render() }) { Text("Tutup") }
                }
                if (feedback.isNotEmpty()) Text(feedback, color = Color.White)
                if (pending) LinearProgressIndicator(Modifier.fillMaxWidth())
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(available, key = { it.key }) { item ->
                        OutlinedButton(
                            onClick = { execute(item) },
                            enabled = !pending,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text(item.labelId, color = Color.White) }
                    }
                }
            }
        }
    }
}
