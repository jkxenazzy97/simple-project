package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bridge.SessionMode
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassDialog
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LauncherAndSavesSheet(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    onClose: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    var showBackup by remember { mutableStateOf(false) }
    var confirmResetSandbox by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassPanel(
            shape = RoundedCornerShape(30.dp),
            opacityScale = 0.96f,
            highlighted = true,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("SIMPLE LAUNCHER & SAVE MANAGER", fontFamily = TelemetryMono, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.titleDisplay, letterSpacing = 1.sp)
                        Text("Simple 1.0 • GTA V ${state.gameVersion.label}", fontSize = 12.sp, color = palette.titleSection)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("launcher_close_button")) {
                        Icon(Icons.Rounded.Close, "Close", tint = palette.textPrimary)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Mode & Launch card
                    item {
                        LiquidGlassPanel(shape = RoundedCornerShape(22.dp), containerColor = palette.glassElevated, opacityScale = 0.86f, elevation = 4.dp) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("MODE PELUNCURAN", fontFamily = TelemetryMono, fontSize = 10.sp, color = palette.titleSection, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SessionMode.entries.forEach { mode ->
                                        val selected = state.sessionMode == mode
                                        val tint = if (mode == SessionMode.ONLINE) palette.danger else palette.accent
                                        Surface(
                                            onClick = { viewModel.setSessionMode(mode) },
                                            color = if (selected) tint.copy(alpha = 0.25f) else palette.glassBase.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, if (selected) tint else palette.glassBorderTop.copy(alpha = 0.25f))
                                        ) {
                                            Text(mode.labelId, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                        }
                                    }
                                }
                                Text(
                                    text = "Activity: ${state.gameVersion.activityClass}\nEngine: ${state.gameVersion.engineLib} • Trainer: ${state.gameVersion.trainerLib}",
                                    fontFamily = TelemetryMono,
                                    fontSize = 10.sp,
                                    color = palette.textMuted
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Trainer Overlay ON/OFF", fontSize = 13.sp, color = palette.textPrimary)
                                    LiquidGlassToggle(checked = state.trainerEnabled, onCheckedChange = { viewModel.setTrainerEnabled(it) })
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.runLaunchSimulation() },
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier.weight(1f).testTag("launch_simulate_button")
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (state.isLaunching) "Meluncurkan..." else "PLAY / LAUNCH", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.runBenchmarkMock() },
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(0.9.dp, palette.accent.copy(alpha = 0.55f))
                                    ) {
                                        Icon(Icons.Rounded.Speed, null, tint = palette.accent, modifier = Modifier.size(17.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Benchmark", color = palette.accent, fontSize = 12.sp)
                                    }
                                }
                                Text(state.benchmarkSummary ?: "", fontFamily = TelemetryMono, fontSize = 10.5.sp, color = palette.textSecondary)

                                if (state.launchLogs.isNotEmpty()) {
                                    Surface(
                                        color = palette.glassRail.copy(alpha = 0.8f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            state.launchLogs.forEach { log ->
                                                Text(log, fontFamily = TelemetryMono, fontSize = 9.5.sp, color = palette.success)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Save Manager section matching Screenshot 1
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val saveCount = state.saves.count { !it.isBackup }
                                val backupCount = state.saves.count { it.isBackup }
                                Surface(
                                    onClick = { showBackup = false },
                                    color = if (!showBackup) palette.accent.copy(alpha = 0.25f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.8.dp, if (!showBackup) palette.accent else palette.glassBorderTop.copy(alpha = 0.2f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Simpanan  $saveCount", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                                }
                                Surface(
                                    onClick = { showBackup = true },
                                    color = if (showBackup) palette.accent.copy(alpha = 0.25f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.8.dp, if (showBackup) palette.accent else palette.glassBorderTop.copy(alpha = 0.2f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Cadangan  $backupCount", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                                }
                            }
                            OutlinedButton(
                                onClick = { confirmResetSandbox = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, palette.warning.copy(alpha = 0.65f))
                            ) {
                                Icon(Icons.Rounded.RestartAlt, null, tint = palette.warning, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reset Sandbox", color = palette.warning, fontSize = 11.sp)
                            }
                        }
                    }

                    val shownSaves = state.saves.filter { it.isBackup == showBackup }
                    items(shownSaves, key = { it.id }) { save ->
                        LiquidGlassPanel(shape = RoundedCornerShape(18.dp), containerColor = palette.glassElevated, opacityScale = 0.82f, elevation = 2.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (save.folder == "sandbox_userdata") Icons.Rounded.Folder else Icons.Rounded.Save,
                                    contentDescription = null,
                                    tint = if (save.folder == "sandbox_userdata") palette.warning else palette.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(save.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                    Text("${save.fileName} • ${save.folder} • ${save.updatedAt}", fontFamily = TelemetryMono, fontSize = 10.sp, color = palette.textMuted)
                                }
                                Surface(color = palette.accent.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                    Text("${save.progressPct}%", fontFamily = TelemetryMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmResetSandbox) {
        LiquidGlassDialog(
            onDismissRequest = { confirmResetSandbox = false },
            title = { Text("Reset Sandbox", fontFamily = DisplaySans, fontWeight = FontWeight.Bold, color = palette.titleDisplay) },
            text = {
                Text(
                    "Reset Sandbox save back to the original 100% template. Does not affect Story saves.",
                    color = palette.textSecondary,
                    fontSize = 13.sp
                )
            },
            dismissButton = {
                TextButton(onClick = { confirmResetSandbox = false }) { Text("Batal", color = palette.textSecondary) }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetSandboxSaves()
                        confirmResetSandbox = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.warning, contentColor = Color(0xFF1A1200))
                ) {
                    Text("Reset Sandbox", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
