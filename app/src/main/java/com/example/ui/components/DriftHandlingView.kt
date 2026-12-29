package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bridge.SessionMode
import com.example.data.DriftHotkey
import com.example.data.HandlingMode
import com.example.ui.state.SimpleUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassSlider
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalGlassConfig
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono

/**
 * Pure iOS 27 Liquid Glass submenu for Drift / Wheelie / 4x4 vehicle handling.
 * Story Mode only — automatically disabled & backed-up values restored in GTA Online.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DriftHandlingView(
    state: SimpleUiState,
    viewModel: SimpleViewModel
) {
    val palette = LocalTrainerPalette.current
    val cardAlpha = (LocalGlassConfig.current.opacity * 0.65f).coerceIn(0.03f, 0.58f)
    val cfg = state.drift
    val isOnline = state.sessionMode == SessionMode.ONLINE

    Column(modifier = Modifier.fillMaxSize()) {
        // Header bar matching SubmenuView & HudMonitorView
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier.testTag("drift_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = palette.textPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Drift / Wheelie / 4x4",
                    fontFamily = DisplaySans,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleDisplay,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isOnline) {
                        "Dinonaktifkan otomatis (GTA Online)"
                    } else if (cfg.mode == HandlingMode.OFF) {
                        "OFF • Hotkey ${cfg.hotkey.label} • Handling asli"
                    } else {
                        "${cfg.mode.label} aktif • ${cfg.appliedFieldCount} field CHandlingData"
                    },
                    fontFamily = DisplaySans,
                    fontSize = 10.sp,
                    color = if (isOnline) palette.danger else palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = { viewModel.resetDriftSettings() },
                color = palette.glassElevated.copy(alpha = 0.55f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(0.7.dp, palette.glassBorderTop.copy(alpha = 0.35f)),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("drift_reset_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Restore, null, tint = palette.textPrimary, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset", fontFamily = DisplaySans, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isOnline) {
                item {
                    LiquidGlassPanel(
                        shape = RoundedCornerShape(16.dp),
                        containerColor = palette.danger.copy(alpha = 0.16f),
                        alphaOverride = cardAlpha,
                        elevation = 0.dp,
                        borderWidth = 0.8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Warning, null, tint = palette.danger, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Khusus Story Mode. Saat masuk GTA Online, handling dikembalikan ke backup asli.",
                                fontFamily = DisplaySans,
                                fontSize = 11.sp,
                                color = palette.danger
                            )
                        }
                    }
                }
            }

            // Mode selector (4 equal iOS 27 Liquid Glass segmented pills)
            item {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    alphaOverride = cardAlpha,
                    elevation = 0.dp,
                    borderWidth = 0.75.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MODE HANDLING",
                            fontFamily = TelemetryMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.titleSection,
                            letterSpacing = 0.9.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            HandlingMode.entries.forEach { m ->
                                val active = cfg.mode == m
                                Surface(
                                    onClick = { viewModel.setHandlingMode(m) },
                                    color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.28f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("drift_mode_${m.id}")
                                ) {
                                    Text(
                                        text = m.label,
                                        fontFamily = DisplaySans,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (active) palette.textPrimary else palette.textMuted,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = cfg.mode.subtitle,
                            fontFamily = DisplaySans,
                            fontSize = 10.5.sp,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            // Reduce Damage toggle
            item {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    alphaOverride = cardAlpha,
                    elevation = 0.dp,
                    borderWidth = 0.75.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (cfg.reduceDamage) palette.accent else palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reduce Damage",
                                fontFamily = DisplaySans,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (cfg.reduceDamage) "ON • Collision & Deformation = 0.0" else "OFF • Collision & Deformation = 1.0",
                                fontFamily = DisplaySans,
                                fontSize = 10.sp,
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        LiquidGlassToggle(
                            checked = cfg.reduceDamage,
                            onCheckedChange = { viewModel.setDriftReduceDamage(it) },
                            testTag = "drift_toggle_reduce_damage"
                        )
                    }
                }
            }

            // Active mode sliders card
            item {
                val activeDisplayMode = if (cfg.mode == HandlingMode.OFF) cfg.lastActiveMode else cfg.mode
                LiquidGlassPanel(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    alphaOverride = cardAlpha,
                    elevation = 0.dp,
                    borderWidth = 0.75.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "SLIDER ${activeDisplayMode.label.uppercase()}" + if (cfg.mode == HandlingMode.OFF) " (PRATINJAU)" else "",
                            fontFamily = TelemetryMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.titleSection,
                            letterSpacing = 0.9.sp
                        )
                        when (activeDisplayMode) {
                            HandlingMode.DRIFT -> {
                                val d = cfg.drift
                                DriftSliderItem("Traction Curve Lateral", d.tractionCurveLateral, 0f..20f, "%.0f") {
                                    viewModel.updateDriftSliders { s -> s.copy(tractionCurveLateral = it) }
                                }
                                DriftSliderItem("Penggerak (RWD–AWD–FWD)", d.driveBias, 0f..10f, "%.0f") {
                                    viewModel.updateDriftSliders { s -> s.copy(driveBias = it) }
                                }
                                DriftSliderItem("Max Steer Angle", d.maxSteerAngle, 40f..90f, "%.0f°") {
                                    viewModel.updateDriftSliders { s -> s.copy(maxSteerAngle = it) }
                                }
                                DriftSliderItem("Suspension Raise", d.suspensionRaise, 0f..20f, "%.0f") {
                                    viewModel.updateDriftSliders { s -> s.copy(suspensionRaise = it) }
                                }
                                DriftSliderItem("Handbrake Force", d.handbrakeForce, 0f..20f, "%.0f") {
                                    viewModel.updateDriftSliders { s -> s.copy(handbrakeForce = it) }
                                }
                                DriftSliderItem("Suspension Force", d.suspensionForce, 0f..20f, "%.0f") {
                                    viewModel.updateDriftSliders { s -> s.copy(suspensionForce = it) }
                                }
                            }
                            HandlingMode.WHEELIE -> {
                                val w = cfg.wheelie
                                DriftSliderItem("Wheelie Force", w.wheelieForce, 0f..18f, "%.0f") {
                                    viewModel.updateWheelieSliders { s -> s.copy(wheelieForce = it) }
                                }
                                DriftSliderItem("Acceleration Force", w.accelerationForce, 0f..10f, "%.0f") {
                                    viewModel.updateWheelieSliders { s -> s.copy(accelerationForce = it) }
                                }
                                DriftSliderItem("Brake Force", w.brakeForce, 0f..20f, "%.0f") {
                                    viewModel.updateWheelieSliders { s -> s.copy(brakeForce = it) }
                                }
                                DriftSliderItem("Suspension Raise", w.suspensionRaise, 0f..20f, "%.0f") {
                                    viewModel.updateWheelieSliders { s -> s.copy(suspensionRaise = it) }
                                }
                                DriftSliderItem("Suspension Force", w.suspensionForce, 0f..20f, "%.0f") {
                                    viewModel.updateWheelieSliders { s -> s.copy(suspensionForce = it) }
                                }
                            }
                            HandlingMode.OFFROAD_4X4, HandlingMode.OFF -> {
                                val f = cfg.fourByFour
                                DriftSliderItem("Brake Force", f.brakeForce, 0f..20f, "%.0f") {
                                    viewModel.updateFourByFourSliders { s -> s.copy(brakeForce = it) }
                                }
                                DriftSliderItem("Penggerak (RWD–4x4–FWD)", f.driveBias, 0f..10f, "%.0f") {
                                    viewModel.updateFourByFourSliders { s -> s.copy(driveBias = it) }
                                }
                                DriftSliderItem("Suspension Raise", f.suspensionRaise, 0f..20f, "%.0f") {
                                    viewModel.updateFourByFourSliders { s -> s.copy(suspensionRaise = it) }
                                }
                                DriftSliderItem("Suspension Force", f.suspensionForce, 0f..20f, "%.0f") {
                                    viewModel.updateFourByFourSliders { s -> s.copy(suspensionForce = it) }
                                }
                                DriftSliderItem("Mass (kg)", f.mass, 100f..1000f, "%.0f") {
                                    viewModel.updateFourByFourSliders { s -> s.copy(mass = it) }
                                }
                            }
                        }
                    }
                }
            }

            // Hotkey F1–F12 selector card
            item {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    alphaOverride = cardAlpha,
                    elevation = 0.dp,
                    borderWidth = 0.75.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "HOTKEY ON/OFF (F1–F12)",
                            fontFamily = TelemetryMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.titleSection,
                            letterSpacing = 0.9.sp
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DriftHotkey.entries.forEach { hk ->
                                val active = cfg.hotkey == hk
                                Surface(
                                    onClick = { viewModel.setDriftHotkey(hk) },
                                    color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.28f)
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("drift_hk_${hk.label}")
                                ) {
                                    Text(
                                        text = hk.label,
                                        fontFamily = TelemetryMono,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                        color = if (active) palette.textPrimary else palette.textMuted,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Tekan ${cfg.hotkey.label} untuk toggle ON/OFF mode ${cfg.lastActiveMode.label} saat di kendaraan.",
                            fontFamily = DisplaySans,
                            fontSize = 10.sp,
                            color = palette.textMuted
                        )
                    }
                }
            }

            // Live CHandlingData output & per-model backup card
            item {
                val preview = cfg.previewPairs()
                LiquidGlassPanel(
                    shape = RoundedCornerShape(16.dp),
                    containerColor = palette.glassElevated,
                    alphaOverride = cardAlpha,
                    elevation = 0.dp,
                    borderWidth = 0.75.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.DirectionsCar, null, tint = palette.textSecondary, modifier = Modifier.size(15.dp))
                            Text(
                                text = "BACKUP & CHANDLINGDATA (${cfg.activeVehicleModel})",
                                fontFamily = TelemetryMono,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleSection,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Text(
                            text = if (cfg.backupModels.isEmpty()) {
                                "Backup asli otomatis dibuat saat mode diaktifkan (tidak pernah menimpa nilai modifikasi)."
                            } else {
                                "Backup tersimpan: ${cfg.backupModels.joinToString(", ")} • OFF/Online memulihkan nilai asli."
                            },
                            fontFamily = DisplaySans,
                            fontSize = 10.sp,
                            color = palette.textSecondary,
                            lineHeight = 14.sp
                        )
                        if (preview.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(0.6.dp)
                                    .background(palette.glassBorderBottom.copy(alpha = 0.40f))
                            )
                            preview.forEach { (field, value) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = field,
                                        fontFamily = TelemetryMono,
                                        fontSize = 10.sp,
                                        color = palette.textMuted
                                    )
                                    Text(
                                        text = value,
                                        fontFamily = TelemetryMono,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DriftSliderItem(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: String,
    onValueChange: (Float) -> Unit
) {
    val palette = LocalTrainerPalette.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontFamily = DisplaySans,
                fontSize = 11.5.sp,
                color = palette.textSecondary
            )
            Text(
                text = format.format(value),
                fontFamily = TelemetryMono,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accent
            )
        }
        LiquidGlassSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}
