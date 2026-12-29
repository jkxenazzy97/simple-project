package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EnbCatalog
import com.example.data.EnbGroup
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassDialog
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassSlider
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono

@Composable
fun EnbPanelModal(
    state: SimpleUiState,
    viewModel: SimpleViewModel,
    onClose: () -> Unit
) {
    val palette = LocalTrainerPalette.current
    var selectedGroup by remember { mutableStateOf(EnbGroup.MAIN) }
    var showJsonDialog by remember { mutableStateOf(false) }
    var jsonDraft by remember { mutableStateOf("") }
    val bypassOn = state.enbToggles["ext_enb_bypass"] == true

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
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ENB / VISUAL LANJUTAN",
                            fontFamily = TelemetryMono,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.titleDisplay,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${EnbCatalog.sliders.size} slider • ${EnbCatalog.toggles.size} toggle • ${EnbCatalog.options.size} opsi",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                    // Before / After quick bypass toggle
                    Surface(
                        onClick = { viewModel.setEnbToggle("ext_enb_bypass", "ext_enb_param", !bypassOn) },
                        color = if (bypassOn) palette.warning.copy(alpha = 0.25f) else palette.glassElevated.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.9.dp, if (bypassOn) palette.warning else palette.glassBorderTop.copy(alpha = 0.25f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Rounded.Compare, null, tint = if (bypassOn) palette.warning else palette.textPrimary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (bypassOn) "Before" else "After", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        }
                    }
                    IconButton(onClick = {
                        jsonDraft = viewModel.exportEnbJson()
                        showJsonDialog = true
                    }) {
                        Icon(Icons.Rounded.FileUpload, "Export JSON", tint = palette.textPrimary)
                    }
                    IconButton(onClick = { viewModel.resetEnb() }) {
                        Icon(Icons.Rounded.RestartAlt, "Reset ENB", tint = palette.textSecondary)
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("enb_close_button")) {
                        Icon(Icons.Rounded.Close, "Close", tint = palette.textPrimary)
                    }
                }

                // Live stylized visual grading preview strip
                val exposure = (state.sliderValues["ext_enb_exposure"] ?: 0f).coerceIn(-1f, 1f)
                val saturation = (state.sliderValues["ext_enb_saturation"] ?: 1f).coerceIn(0f, 2f)
                val temp = (state.sliderValues["ext_enb_temperature"] ?: 0f).coerceIn(-1f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (bypassOn) {
                                Brush.horizontalGradient(listOf(Color(0xFF282E3A), Color(0xFF475569)))
                            } else {
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(
                                            red = (0.18f + exposure * 0.14f + temp * 0.12f).coerceIn(0f, 1f),
                                            green = (0.20f + exposure * 0.12f + saturation * 0.04f).coerceIn(0f, 1f),
                                            blue = (0.34f + exposure * 0.10f - temp * 0.10f).coerceIn(0f, 1f)
                                        ),
                                        Color(
                                            red = (0.38f + exposure * 0.18f + temp * 0.16f).coerceIn(0f, 1f),
                                            green = (0.26f + exposure * 0.12f).coerceIn(0f, 1f),
                                            blue = (0.58f + exposure * 0.14f - temp * 0.12f).coerceIn(0f, 1f)
                                        ),
                                        palette.accent.copy(alpha = (0.35f + saturation * 0.25f).coerceIn(0.2f, 0.9f))
                                    )
                                )
                            }
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = if (bypassOn) "BYPASS: Original Tone (Before)" else "LIVE PREVIEW • Exp ${"%.2f".format(exposure)} • Sat ${"%.2f".format(saturation)} • Temp ${"%.2f".format(temp)}",
                        fontFamily = TelemetryMono,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                // 10 group filter pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EnbGroup.entries.forEach { group ->
                        val active = group == selectedGroup
                        Surface(
                            onClick = { selectedGroup = group },
                            color = if (active) palette.accent else palette.glassElevated.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.25f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = group.title,
                                fontSize = 11.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) palette.onAccent else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Group controls
                val groupOptions = EnbCatalog.options.filter { it.group == selectedGroup }
                val groupToggles = EnbCatalog.toggles.filter { it.group == selectedGroup }
                val groupSliders = EnbCatalog.sliders.filter { it.group == selectedGroup }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(selectedGroup.subtitle, fontSize = 11.5.sp, color = palette.textMuted)
                    }

                    items(groupOptions, key = { it.key }) { opt ->
                        val idx = state.enbOptions[opt.key] ?: opt.defaultIndex
                        LiquidGlassPanel(shape = RoundedCornerShape(18.dp), containerColor = palette.glassElevated, opacityScale = 0.82f, elevation = 2.dp) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(opt.label, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                Spacer(Modifier.height(6.dp))
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    opt.options.forEachIndexed { i, lbl ->
                                        Surface(
                                            onClick = { viewModel.setEnbOption(opt.key, opt.command, i) },
                                            color = if (i == idx) palette.accent.copy(alpha = 0.28f) else palette.glassBase.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(0.8.dp, if (i == idx) palette.accent else palette.glassBorderTop.copy(alpha = 0.2f)),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text(lbl, fontSize = 11.sp, color = palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(groupToggles, key = { it.key }) { tog ->
                        val checked = state.enbToggles[tog.key] ?: tog.defaultValue
                        LiquidGlassPanel(shape = RoundedCornerShape(18.dp), containerColor = palette.glassElevated, opacityScale = 0.82f, elevation = 2.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(tog.label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
                                LiquidGlassToggle(checked = checked, onCheckedChange = { viewModel.setEnbToggle(tog.key, tog.command, it) })
                            }
                        }
                    }

                    items(groupSliders, key = { it.key }) { sld ->
                        val current = state.sliderValues[sld.key] ?: sld.defaultValue
                        LiquidGlassPanel(shape = RoundedCornerShape(18.dp), containerColor = palette.glassElevated, opacityScale = 0.82f, elevation = 2.dp) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(sld.label, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
                                    Text("%.2f".format(current), fontFamily = TelemetryMono, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                                }
                                LiquidGlassSlider(
                                    value = current.coerceIn(sld.min, sld.max),
                                    onValueChange = { viewModel.setEnbSlider(sld.key, sld.command, it) },
                                    valueRange = sld.min..sld.max
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showJsonDialog) {
        LiquidGlassDialog(
            onDismissRequest = { showJsonDialog = false },
            title = { Text("Import / Export Preset ENB (JSON)", fontFamily = DisplaySans, fontWeight = FontWeight.Bold, color = palette.titleDisplay) },
            text = {
                OutlinedTextField(
                    value = jsonDraft,
                    onValueChange = { jsonDraft = it },
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    shape = RoundedCornerShape(14.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { showJsonDialog = false }) {
                    Text("Tutup", color = palette.textSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.importEnbJson(jsonDraft)
                        showJsonDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent)
                ) {
                    Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Impor")
                }
            }
        )
    }
}
