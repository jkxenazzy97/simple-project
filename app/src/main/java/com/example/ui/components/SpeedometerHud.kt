package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowDropUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.NfsBlinkerState
import com.example.data.NfsGaugeAssetLoader
import com.example.data.NfsGaugeAssets
import com.example.data.NfsGaugeConfig
import com.example.data.NfsSkinId
import com.example.data.NfsSpeedUnit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure transparent NFSgauge v2.63.2 renderer — ZERO iOS Liquid Glass frame or card chrome.
 *
 * Automatically layers real user-copied PNGs from `<externalFilesDir>/NFSgauge/` when found
 * (NFSgauge_rc1..rc20.png and custom_NFSgauge/custom_*.png), and renders faithful pure
 * transparent NFSgauge Canvas geometry for all 4 skins when PNG files are not yet copied.
 */
@Composable
fun SpeedometerHud(
    config: NfsGaugeConfig,
    assets: NfsGaugeAssets? = null,
    blinkPhaseOn: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (config.hideOutsideVehicle && !config.inVehicle) return

    val scaleFactor = (config.scalePercent / 100f).coerceIn(0.55f, 1.45f)
    val hudAlpha = (config.transparencyPercent / 100f).coerceIn(0.2f, 1f)
    val smoothRpm by animateFloatAsState(
        targetValue = config.rpm.coerceIn(0f, 10f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "nfsRpm"
    )
    val displaySpeed = (config.speedKmh * config.speedUnit.multiplierFromKmh).roundToInt().coerceAtLeast(0)
    val healthStep = NfsGaugeAssetLoader.healthStep(config.engineHealth)

    val baseWidth = (if (config.skinId == NfsSkinId.MODERN) 248.dp else 196.dp) * scaleFactor
    val baseHeight = (if (config.skinId == NfsSkinId.MODERN) 108.dp else 184.dp) * scaleFactor

    Box(
        modifier = modifier
            .size(width = baseWidth, height = baseHeight)
            .alpha(hudAlpha)
            .then(
                if (config.skinId == NfsSkinId.CUSTOM && config.enableCustomBg) {
                    Modifier.background(Color(0xCC000000), RoundedCornerShape(8.dp))
                } else Modifier
            )
            .testTag("speedometer_hud"),
        contentAlignment = Alignment.Center
    ) {
        when (config.skinId) {
            NfsSkinId.HP2 -> Hp2SkinView(config, assets, smoothRpm, displaySpeed, healthStep, blinkPhaseOn)
            NfsSkinId.NFS2015 -> Nfs2015SkinView(config, assets, smoothRpm, displaySpeed, blinkPhaseOn)
            NfsSkinId.MODERN -> ModernSkinView(config, assets, smoothRpm, displaySpeed)
            NfsSkinId.CUSTOM -> CustomSkinView(config, assets, smoothRpm, displaySpeed, healthStep)
        }

        // Shift Up / Down indicators (matches rc19 / rc20 or clean rc17 arrow)
        if (config.shiftIndicators && (config.shiftUpActive || config.shiftDownActive)) {
            val isUp = config.shiftUpActive
            val shiftPng = assets?.get(if (isUp) "NFSgauge_rc19.png" else "NFSgauge_rc20.png")
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .size((32 * scaleFactor).dp),
                contentAlignment = Alignment.Center
            ) {
                if (shiftPng != null) {
                    Image(
                        bitmap = shiftPng,
                        contentDescription = if (isUp) "Shift Up" else "Shift Down",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Icon(
                        imageVector = if (isUp) Icons.Rounded.ArrowDropUp else Icons.Rounded.ArrowDropDown,
                        contentDescription = if (isUp) "Shift Up" else "Shift Down",
                        tint = if (isUp) Color(0xFF39FF5A) else Color(0xFF32C5FF),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Skin 1: NFS Hot Pursuit 2 (rc1 day / rc9 night purple glow, rc2 dial, rc3..rc7 health, rc8 needle)
// ---------------------------------------------------------------------------
@Composable
private fun Hp2SkinView(
    config: NfsGaugeConfig,
    assets: NfsGaugeAssets?,
    rpm: Float,
    displaySpeed: Int,
    healthStep: Int,
    blinkPhaseOn: Boolean
) {
    val bgPng = assets?.get(if (config.nightLight) "NFSgauge_rc9.png" else "NFSgauge_rc1.png")
    val dialPng = assets?.get("NFSgauge_rc2.png")
    val healthPng = assets?.get("NFSgauge_rc${3 + healthStep}.png")
    val needlePng = assets?.get("NFSgauge_rc8.png")
    val blinkerPng = assets?.get("NFSgauge_rc18.png")

    val hasCorePngs = bgPng != null && dialPng != null

    if (hasCorePngs) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(bgPng, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            healthPng?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
            Image(dialPng, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            val needleAngle = -132f + (rpm.coerceIn(0f, 9f) / 9f) * 264f
            if (needlePng != null) {
                Image(
                    bitmap = needlePng,
                    contentDescription = "RPM Needle",
                    modifier = Modifier.fillMaxSize().rotate(needleAngle),
                    contentScale = ContentScale.Fit
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawDigitalSpeedAndGear(
                    speedText = displaySpeed.toString(),
                    unitLabel = config.speedUnit.label,
                    gear = config.gear,
                    speedColor = if (config.enableMaxRedSpeed && config.isTopSpeed) Color(0xFFFF3030) else Color.White,
                    gearColor = Color(0xFFECECEC),
                    centerYRatio = 0.56f
                )
            }
        }
    } else {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.48f
            val cy = h * 0.54f
            val r = minOf(w, h) * 0.40f

            // Night purple/magenta ambient halo matching NFSgauge_rc9.png
            if (config.nightLight) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x999C27B0), Color(0x666A1B9A), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = r * 1.28f
                    ),
                    radius = r * 1.28f,
                    center = Offset(cx, cy)
                )
            }

            // Dark semicircle cluster body matching rc1 / rc9
            drawArc(
                color = Color(0xF00B0C10),
                startAngle = 148f,
                sweepAngle = 244f,
                useCenter = true,
                topLeft = Offset(cx - r * 1.08f, cy - r * 1.06f),
                size = Size(r * 2.16f, r * 2.12f)
            )
            // Lower central rounded housing
            drawCircle(
                color = Color(0xEE111318),
                radius = r * 0.62f,
                center = Offset(cx, cy + r * 0.14f)
            )
            // Subtle outer rim (pinkish purple in night mode)
            drawArc(
                color = if (config.nightLight) Color(0xFFE040FB) else Color(0x99FFFFFF),
                startAngle = 148f,
                sweepAngle = 244f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.06f, cy - r * 1.04f),
                size = Size(r * 2.12f, r * 2.08f),
                style = Stroke(width = if (config.nightLight) 2.5f else 1.5f, cap = StrokeCap.Round)
            )

            // Right-side 4-segment red engine health arc matching rc3..rc7
            val healthStart = -48f
            val segSweep = 21f
            val gap = 3.5f
            val hr = r * 1.15f
            for (seg in 0..3) {
                val active = seg < healthStep
                val angle = healthStart + (3 - seg) * (segSweep + gap)
                drawArc(
                    color = if (active) Color(0xFFFF1E1E) else Color(0x55202020),
                    startAngle = angle,
                    sweepAngle = segSweep,
                    useCenter = false,
                    topLeft = Offset(cx - hr, cy - hr),
                    size = Size(hr * 2f, hr * 2f),
                    style = Stroke(width = r * 0.085f, cap = StrokeCap.Butt)
                )
                drawArc(
                    color = Color(0x99101010),
                    startAngle = angle,
                    sweepAngle = segSweep,
                    useCenter = false,
                    topLeft = Offset(cx - hr, cy - hr),
                    size = Size(hr * 2f, hr * 2f),
                    style = Stroke(width = 1.1f)
                )
            }

            // Inner RPM 0..9 ring matching rc2
            drawArc(
                color = Color(0xAAFFFFFF),
                startAngle = 142f,
                sweepAngle = 216f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.88f, cy - r * 0.88f),
                size = Size(r * 1.76f, r * 1.76f),
                style = Stroke(width = 1.6f)
            )
            // Redline zone 8..9
            drawArc(
                color = Color(0xFFFF2424),
                startAngle = 142f + 216f,
                sweepAngle = 40f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.88f, cy - r * 0.88f),
                size = Size(r * 1.76f, r * 1.76f),
                style = Stroke(width = r * 0.13f)
            )

            // RPM tick numbers 0..9
            drawRpmTicks(cx, cy, r * 0.78f, startDeg = 142f, sweepDeg = 256f, maxRpm = 9, numColor = Color.White, redStart = 8)

            // Small gear box + main digital speed box matching rc1
            drawRoundRect(
                color = Color(0xB832363E),
                topLeft = Offset(cx - r * 0.18f, cy - r * 0.34f),
                size = Size(r * 0.36f, r * 0.25f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color(0xB832363E),
                topLeft = Offset(cx - r * 0.44f, cy - r * 0.02f),
                size = Size(r * 0.88f, r * 0.38f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Rotating red needle tip matching rc8
            val needleDeg = 142f + (rpm.coerceIn(0f, 9f) / 9f) * 256f
            rotate(degrees = needleDeg, pivot = Offset(cx, cy)) {
                val p = Path().apply {
                    moveTo(cx + r * 0.52f, cy - 3.5f)
                    lineTo(cx + r * 0.90f, cy)
                    lineTo(cx + r * 0.52f, cy + 3.5f)
                    close()
                }
                drawPath(p, color = Color(0xFFFF2222))
            }

            // Tiny red engine icon bottom right
            drawEngineIcon(
                center = Offset(cx + r * 0.68f, cy + r * 0.62f),
                iconSize = r * 0.24f,
                tint = if (healthStep <= 1) Color(0xFFFF1E1E) else Color(0xFFD62B2B)
            )

            // Blinkers (rc18)
            if (config.blinkersEnabled && blinkPhaseOn) {
                val showL = config.blinkerState == NfsBlinkerState.LEFT || config.blinkerState == NfsBlinkerState.HAZARD
                val showR = config.blinkerState == NfsBlinkerState.RIGHT || config.blinkerState == NfsBlinkerState.HAZARD
                if (showL) drawTurnArrow(Offset(cx - r * 0.55f, cy + r * 0.62f), r * 0.14f, left = true)
                if (showR) drawTurnArrow(Offset(cx + r * 0.28f, cy + r * 0.62f), r * 0.14f, left = false)
            }

            drawDigitalSpeedAndGear(
                speedText = displaySpeed.toString(),
                unitLabel = config.speedUnit.label,
                gear = config.gear,
                speedColor = if (config.enableMaxRedSpeed && config.isTopSpeed) Color(0xFFFF3030) else Color.White,
                gearColor = Color.White,
                centerYRatio = 0.58f,
                cxOverride = cx,
                cyOverride = cy,
                radiusOverride = r
            )
        }
    }

    // Optional PNG blinker arrows overlay
    if (hasCorePngs && config.blinkersEnabled && blinkPhaseOn && blinkerPng != null) {
        val showL = config.blinkerState == NfsBlinkerState.LEFT || config.blinkerState == NfsBlinkerState.HAZARD
        val showR = config.blinkerState == NfsBlinkerState.RIGHT || config.blinkerState == NfsBlinkerState.HAZARD
        Box(modifier = Modifier.fillMaxSize()) {
            if (showL) {
                Image(
                    bitmap = blinkerPng,
                    contentDescription = "Left Blinker",
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp).size(18.dp).rotate(180f)
                )
            }
            if (showR) {
                Image(
                    bitmap = blinkerPng,
                    contentDescription = "Right Blinker",
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).size(18.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Skin 2: NFS 2015 (rc10 MPH / rc12 KM/H glowing blue ring, rc11 glowing white-red needle)
// ---------------------------------------------------------------------------
@Composable
private fun Nfs2015SkinView(
    config: NfsGaugeConfig,
    assets: NfsGaugeAssets?,
    rpm: Float,
    displaySpeed: Int,
    blinkPhaseOn: Boolean
) {
    val dialPng = assets?.get(if (config.speedUnit == NfsSpeedUnit.MPH) "NFSgauge_rc10.png" else "NFSgauge_rc12.png")
    val needlePng = assets?.get("NFSgauge_rc11.png")

    if (dialPng != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(dialPng, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            val needleAngle = -132f + (rpm.coerceIn(0f, 10f) / 10f) * 264f
            if (needlePng != null) {
                Image(
                    bitmap = needlePng,
                    contentDescription = "RPM Needle",
                    modifier = Modifier.fillMaxSize().rotate(needleAngle),
                    contentScale = ContentScale.Fit
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawNfs2015Readout(displaySpeed, config.speedUnit.label, config.gear, config.enableMaxRedSpeed && config.isTopSpeed)
            }
        }
    } else {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.48f
            val r = minOf(w, h) * 0.41f

            // Electric cyan-blue ambient glow matching NFSgauge_rc10 / rc12
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x5529B6F6), Color(0x220288D1), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.25f
                ),
                radius = r * 1.25f,
                center = Offset(cx, cy)
            )

            // Subtle dark dial center
            drawCircle(
                color = Color(0x88081421),
                radius = r * 0.96f,
                center = Offset(cx, cy)
            )

            // Outer glowing blue tick marks (0..10 RPM)
            for (i in 0..40) {
                val frac = i / 40f
                val deg = 138f + frac * 264f
                val rad = deg * (PI / 180.0)
                val major = i % 4 == 0
                val inner = r * (if (major) 0.80f else 0.86f)
                val outer = r * 0.97f
                val tickColor = if (frac >= 0.85f) Color(0xFFFF4040) else Color(0xFF8BE2FF)
                drawLine(
                    color = tickColor,
                    start = Offset(cx + cos(rad).toFloat() * inner, cy + sin(rad).toFloat() * inner),
                    end = Offset(cx + cos(rad).toFloat() * outer, cy + sin(rad).toFloat() * outer),
                    strokeWidth = if (major) 2.8f else 1.3f,
                    cap = StrokeCap.Round
                )
            }

            drawRpmTicks(cx, cy, r * 0.66f, startDeg = 138f, sweepDeg = 264f, maxRpm = 10, numColor = Color(0xFFE3F7FF), redStart = 9)

            // RPM x1000 & Unit label
            drawContext.canvas.nativeCanvas.apply {
                val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textAlign = android.graphics.Paint.Align.CENTER
                    color = android.graphics.Color.rgb(100, 210, 255)
                    textSize = r * 0.14f
                    isFakeBoldText = true
                }
                drawText("RPM", cx, cy - r * 0.24f, p)
                p.textSize = r * 0.10f
                p.isFakeBoldText = false
                drawText("x1000", cx, cy - r * 0.13f, p)
                p.textSize = r * 0.15f
                p.isFakeBoldText = true
                drawText(config.speedUnit.label, cx, cy + r * 0.44f, p)
            }

            // Bottom blue digital speed box matching rc10/rc12
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xDD1A5684), Color(0xDD5892BC), Color(0xDD1A5684))),
                topLeft = Offset(cx - r * 0.48f, cy + r * 0.50f),
                size = Size(r * 0.96f, r * 0.34f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = Color(0x99A9E4FF),
                topLeft = Offset(cx - r * 0.48f, cy + r * 0.50f),
                size = Size(r * 0.96f, r * 0.34f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 1.2f)
            )

            // Long white-to-red needle matching NFSgauge_rc11.png
            val needleDeg = 138f + (rpm.coerceIn(0f, 10f) / 10f) * 264f
            rotate(degrees = needleDeg, pivot = Offset(cx, cy)) {
                val p = Path().apply {
                    moveTo(cx - r * 0.12f, cy - 3.5f)
                    lineTo(cx + r * 0.92f, cy)
                    lineTo(cx - r * 0.12f, cy + 3.5f)
                    close()
                }
                drawPath(
                    p,
                    brush = Brush.horizontalGradient(
                        listOf(Color.White, Color.White, Color(0xFFFF2E2E)),
                        startX = cx,
                        endX = cx + r * 0.92f
                    )
                )
            }
            drawCircle(Color(0xFF0A0C12), r * 0.10f, Offset(cx, cy))
            drawCircle(Color(0xAAFF4040), r * 0.10f, Offset(cx, cy), style = Stroke(1.6f))

            if (config.blinkersEnabled && blinkPhaseOn) {
                val showL = config.blinkerState == NfsBlinkerState.LEFT || config.blinkerState == NfsBlinkerState.HAZARD
                val showR = config.blinkerState == NfsBlinkerState.RIGHT || config.blinkerState == NfsBlinkerState.HAZARD
                if (showL) drawTurnArrow(Offset(cx - r * 0.72f, cy + r * 0.67f), r * 0.13f, left = true)
                if (showR) drawTurnArrow(Offset(cx + r * 0.72f, cy + r * 0.67f), r * 0.13f, left = false)
            }

            drawNfs2015Readout(displaySpeed, config.speedUnit.label, config.gear, config.enableMaxRedSpeed && config.isTopSpeed, cx, cy, r)
        }
    }
}

// ---------------------------------------------------------------------------
// Skin 3: Modern (rc13 horizontal bar panel + engine icon + H-pattern gear + rc14 needle)
// ---------------------------------------------------------------------------
@Composable
private fun ModernSkinView(
    config: NfsGaugeConfig,
    assets: NfsGaugeAssets?,
    rpm: Float,
    displaySpeed: Int
) {
    val panelPng = assets?.get("NFSgauge_rc13.png")
    if (panelPng != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(panelPng, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val barLeft = w * 0.25f
                val barRight = w * 0.94f
                val fillW = (barRight - barLeft) * (rpm / 9f).coerceIn(0f, 1f)
                drawRect(
                    color = if (rpm >= 7.8f) Color(0xCCFF2828) else Color(0xCC35C8FF),
                    topLeft = Offset(barLeft, h * 0.72f),
                    size = Size(fillW, h * 0.13f)
                )
                drawContext.canvas.nativeCanvas.apply {
                    val sp = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = android.graphics.Paint.Align.CENTER
                        color = if (config.enableMaxRedSpeed && config.isTopSpeed) android.graphics.Color.rgb(255, 50, 50) else android.graphics.Color.WHITE
                        textSize = h * 0.36f
                        isFakeBoldText = true
                    }
                    drawText("$displaySpeed", w * 0.48f, h * 0.56f, sp)
                    sp.textSize = h * 0.14f
                    sp.color = android.graphics.Color.rgb(180, 220, 240)
                    drawText(config.speedUnit.label, w * 0.67f, h * 0.54f, sp)
                    sp.color = android.graphics.Color.WHITE
                    sp.textSize = h * 0.22f
                    drawText(config.gear, w * 0.85f, h * 0.46f, sp)
                }
            }
        }
    } else {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val skew = w * 0.045f

            val frame = Path().apply {
                moveTo(skew, h * 0.06f)
                lineTo(w * 0.96f, h * 0.06f)
                lineTo(w * 0.99f, h * 0.94f)
                lineTo(0f, h * 0.94f)
                close()
            }
            drawPath(frame, color = Color(0xD80A0D12))
            drawPath(frame, color = Color(0xAAFFFFFF), style = Stroke(width = 1.6f))

            // Horizontal divider lines matching rc13
            drawLine(Color(0x66FFFFFF), Offset(w * 0.05f, h * 0.28f), Offset(w * 0.95f, h * 0.28f), 1.2f)
            drawLine(Color(0x66FFFFFF), Offset(w * 0.05f, h * 0.68f), Offset(w * 0.95f, h * 0.68f), 1.2f)

            // Engine icon top-left colored by health
            val engTint = when {
                config.engineHealth <= 0.25f -> Color(0xFFFF2828)
                config.engineHealth <= 0.55f -> Color(0xFFFF9100)
                else -> Color.White
            }
            drawEngineIcon(Offset(w * 0.14f, h * 0.17f), h * 0.14f, engTint)

            // Right gear circle badge
            drawCircle(Color(0xFF151A22), h * 0.16f, Offset(w * 0.84f, h * 0.48f))
            drawCircle(Color(0xCCFFFFFF), h * 0.16f, Offset(w * 0.84f, h * 0.48f), style = Stroke(1.6f))

            // Horizontal RPM 0..9 bar matching rc13
            val barLeft = w * 0.24f
            val barTop = h * 0.74f
            val barW = w * 0.70f
            val barH = h * 0.14f
            drawRect(Color(0xFF1B2029), Offset(barLeft, barTop), Size(barW, barH))
            // Redline background 8..9
            drawRect(Color(0x88FF2424), Offset(barLeft + barW * (7.8f / 9f), barTop), Size(barW * (1.2f / 9f), barH))
            // Live RPM fill
            val fillFrac = (rpm / 9f).coerceIn(0f, 1f)
            drawRect(
                brush = Brush.horizontalGradient(
                    if (rpm >= 7.8f) listOf(Color(0xFF28C9FF), Color(0xFFFF2828))
                    else listOf(Color(0xFF0A84FF), Color(0xFF56E8FF))
                ),
                topLeft = Offset(barLeft, barTop),
                size = Size(barW * fillFrac, barH)
            )
            drawRect(Color(0xAAFFFFFF), Offset(barLeft, barTop), Size(barW, barH), style = Stroke(1.1f))

            // Needle pointer matching rc14
            val ptrX = barLeft + barW * fillFrac
            val ptr = Path().apply {
                moveTo(ptrX - 4f, barTop - 5f)
                lineTo(ptrX + 4f, barTop - 5f)
                lineTo(ptrX, barTop + barH + 2f)
                close()
            }
            drawPath(ptr, Color.White)

            // Text labels
            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textAlign = android.graphics.Paint.Align.CENTER
                    color = android.graphics.Color.rgb(55, 200, 255)
                    textSize = h * 0.125f
                    isFakeBoldText = true
                }
                drawText("RPM", w * 0.13f, h * 0.85f, paint)
                paint.color = android.graphics.Color.WHITE
                paint.textSize = h * 0.105f
                paint.isFakeBoldText = false
                for (i in 0..9) {
                    val tx = barLeft + barW * ((i + 0.4f) / 10f)
                    drawText("$i", tx, barTop + barH * 0.78f, paint)
                }

                // Speed
                paint.color = if (config.enableMaxRedSpeed && config.isTopSpeed) android.graphics.Color.rgb(255, 50, 50) else android.graphics.Color.WHITE
                paint.textSize = h * 0.34f
                paint.isFakeBoldText = true
                paint.textAlign = android.graphics.Paint.Align.LEFT
                drawText("$displaySpeed", w * 0.09f, h * 0.59f, paint)

                paint.textSize = h * 0.13f
                paint.color = android.graphics.Color.rgb(180, 200, 220)
                drawText(config.speedUnit.label, w * 0.44f, h * 0.57f, paint)

                // Gear
                paint.textAlign = android.graphics.Paint.Align.CENTER
                paint.color = android.graphics.Color.WHITE
                paint.textSize = h * 0.21f
                drawText(config.gear, w * 0.84f, h * 0.55f, paint)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Skin 4: Custom by yahiba (custom_background + custom_skeleton + custom_health_0..4 + custom_needle)
// ---------------------------------------------------------------------------
@Composable
private fun CustomSkinView(
    config: NfsGaugeConfig,
    assets: NfsGaugeAssets?,
    rpm: Float,
    displaySpeed: Int,
    healthStep: Int
) {
    val bgPng = assets?.get(if (config.nightLight) "custom_background_night.png" else "custom_background.png")
    val skelPng = assets?.get("custom_skeleton.png")
    val healthPng = assets?.get("custom_health_$healthStep.png")
    val needlePng = assets?.get("custom_needle.png")

    if (bgPng != null && skelPng != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(bgPng, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            Image(skelPng, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            healthPng?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
            if (needlePng != null) {
                val needleAngle = -132f + (rpm.coerceIn(0f, 9f) / 9f) * 264f
                Image(
                    bitmap = needlePng,
                    contentDescription = "Custom RPM Needle",
                    modifier = Modifier.fillMaxSize().rotate(needleAngle),
                    contentScale = ContentScale.Fit
                )
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawDigitalSpeedAndGear(
                    speedText = displaySpeed.toString(),
                    unitLabel = config.speedUnit.label,
                    gear = config.gear,
                    speedColor = if (config.enableMaxRedSpeed && config.isTopSpeed) Color(0xFFFF3030) else Color.White,
                    gearColor = Color(0xFF9BE7FF),
                    centerYRatio = 0.54f
                )
            }
        }
    } else {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.48f
            val cy = h * 0.52f
            val r = minOf(w, h) * 0.40f
            val bandAlpha = if (config.nightLight) 0.62f else 0.85f

            // Sky-blue RPM arc + redline band matching custom_background.png
            drawArc(
                color = Color(0xFF56A3D9).copy(alpha = bandAlpha),
                startAngle = 148f,
                sweepAngle = 186f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.82f, cy - r * 0.82f),
                size = Size(r * 1.64f, r * 1.64f),
                style = Stroke(width = r * 0.36f)
            )
            drawArc(
                color = Color(0xFFC85250).copy(alpha = bandAlpha),
                startAngle = 334f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.82f, cy - r * 0.82f),
                size = Size(r * 1.64f, r * 1.64f),
                style = Stroke(width = r * 0.36f)
            )

            // Dark center circle matching custom_background.png
            drawCircle(Color(0xE82A2C30), r * 0.62f, Offset(cx, cy))
            drawCircle(Color(0xDDFFFFFF), r * 0.62f, Offset(cx, cy), style = Stroke(2.2f))

            // Skeleton RPM 0..9 ticks matching custom_skeleton.png
            drawRpmTicks(cx, cy, r * 0.82f, startDeg = 148f, sweepDeg = 246f, maxRpm = 9, numColor = Color.White, redStart = 8)

            // Right-side 4-segment color-coded health arc (custom_health_0..4: red -> orange -> yellow -> green)
            val healthColor = when (healthStep) {
                1 -> Color(0xFFEF5350)
                2 -> Color(0xFFFF8A65)
                3 -> Color(0xFFFFD54F)
                4 -> Color(0xFF81C784)
                else -> Color(0x44222222)
            }
            val hr = r * 1.12f
            for (seg in 0..3) {
                val active = seg < healthStep
                drawArc(
                    color = if (active) healthColor else Color(0x55202020),
                    startAngle = -54f + (3 - seg) * 24f,
                    sweepAngle = 20f,
                    useCenter = false,
                    topLeft = Offset(cx - hr, cy - hr),
                    size = Size(hr * 2f, hr * 2f),
                    style = Stroke(width = r * 0.08f, cap = StrokeCap.Round)
                )
            }
            drawEngineIcon(
                center = Offset(cx + r * 0.88f, cy - r * 0.78f),
                iconSize = r * 0.22f,
                tint = if (healthStep == 0) Color(0xFF757575) else healthColor
            )

            // White needle tip matching custom_needle.png
            val needleDeg = 148f + (rpm.coerceIn(0f, 9f) / 9f) * 246f
            rotate(degrees = needleDeg, pivot = Offset(cx, cy)) {
                val p = Path().apply {
                    moveTo(cx + r * 0.56f, cy - 3.5f)
                    lineTo(cx + r * 0.94f, cy)
                    lineTo(cx + r * 0.56f, cy + 3.5f)
                    close()
                }
                drawPath(p, color = Color.White)
            }

            drawDigitalSpeedAndGear(
                speedText = displaySpeed.toString(),
                unitLabel = config.speedUnit.label,
                gear = config.gear,
                speedColor = if (config.enableMaxRedSpeed && config.isTopSpeed) Color(0xFFFF3030) else Color.White,
                gearColor = Color(0xFF8BE2FF),
                centerYRatio = 0.52f,
                cxOverride = cx,
                cyOverride = cy,
                radiusOverride = r
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Shared crisp Canvas helpers
// ---------------------------------------------------------------------------
private fun DrawScope.drawRpmTicks(
    cx: Float,
    cy: Float,
    numRadius: Float,
    startDeg: Float,
    sweepDeg: Float,
    maxRpm: Int,
    numColor: Color,
    redStart: Int
) {
    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = numRadius * 0.21f
            isFakeBoldText = true
        }
        for (i in 0..maxRpm) {
            val deg = startDeg + (i.toFloat() / maxRpm.toFloat()) * sweepDeg
            val rad = deg * (PI / 180.0)
            val tx = cx + cos(rad).toFloat() * numRadius
            val ty = cy + sin(rad).toFloat() * numRadius + paint.textSize * 0.35f
            paint.color = if (i >= redStart) android.graphics.Color.rgb(255, 65, 65) else android.graphics.Color.argb(
                (numColor.alpha * 255).roundToInt(),
                (numColor.red * 255).roundToInt(),
                (numColor.green * 255).roundToInt(),
                (numColor.blue * 255).roundToInt()
            )
            drawText(i.toString(), tx, ty, paint)
        }
    }
}

private fun DrawScope.drawDigitalSpeedAndGear(
    speedText: String,
    unitLabel: String,
    gear: String,
    speedColor: Color,
    gearColor: Color,
    centerYRatio: Float,
    cxOverride: Float? = null,
    cyOverride: Float? = null,
    radiusOverride: Float? = null
) {
    val cx = cxOverride ?: (size.width * 0.48f)
    val cy = cyOverride ?: (size.height * centerYRatio)
    val r = radiusOverride ?: (minOf(size.width, size.height) * 0.40f)

    drawContext.canvas.nativeCanvas.apply {
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            color = android.graphics.Color.argb(
                (gearColor.alpha * 255).roundToInt(),
                (gearColor.red * 255).roundToInt(),
                (gearColor.green * 255).roundToInt(),
                (gearColor.blue * 255).roundToInt()
            )
            textSize = r * 0.22f
            isFakeBoldText = true
        }
        drawText(gear, cx, cy - r * 0.14f, p)

        p.color = android.graphics.Color.argb(
            (speedColor.alpha * 255).roundToInt(),
            (speedColor.red * 255).roundToInt(),
            (speedColor.green * 255).roundToInt(),
            (speedColor.blue * 255).roundToInt()
        )
        p.textSize = r * 0.34f
        drawText(speedText, cx, cy + r * 0.26f, p)

        p.textSize = r * 0.13f
        p.color = android.graphics.Color.rgb(200, 208, 220)
        drawText(unitLabel, cx, cy + r * 0.48f, p)
    }
}

private fun DrawScope.drawNfs2015Readout(
    displaySpeed: Int,
    unitLabel: String,
    gear: String,
    isTopSpeed: Boolean,
    cxOverride: Float? = null,
    cyOverride: Float? = null,
    radiusOverride: Float? = null
) {
    val cx = cxOverride ?: (size.width * 0.5f)
    val cy = cyOverride ?: (size.height * 0.48f)
    val r = radiusOverride ?: (minOf(size.width, size.height) * 0.41f)

    drawContext.canvas.nativeCanvas.apply {
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            color = android.graphics.Color.rgb(225, 245, 255)
            textSize = r * 0.24f
            isFakeBoldText = true
        }
        drawText(gear, cx, cy + r * 0.28f, p)

        p.color = if (isTopSpeed) android.graphics.Color.rgb(255, 50, 50) else android.graphics.Color.WHITE
        p.textSize = r * 0.30f
        drawText(displaySpeed.toString(), cx, cy + r * 0.77f, p)
    }
}

private fun DrawScope.drawEngineIcon(center: Offset, iconSize: Float, tint: Color) {
    val w = iconSize
    val h = iconSize * 0.62f
    drawRoundRect(
        color = tint,
        topLeft = Offset(center.x - w * 0.36f, center.y - h * 0.4f),
        size = Size(w * 0.72f, h * 0.8f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    // Top cap & side exhaust nubs
    drawRect(tint, Offset(center.x - w * 0.14f, center.y - h * 0.58f), Size(w * 0.28f, h * 0.2f))
    drawRect(tint, Offset(center.x - w * 0.50f, center.y - h * 0.22f), Size(w * 0.16f, h * 0.44f))
    drawRect(tint, Offset(center.x + w * 0.34f, center.y - h * 0.14f), Size(w * 0.16f, h * 0.28f))
}

private fun DrawScope.drawTurnArrow(center: Offset, arrowSize: Float, left: Boolean) {
    val dir = if (left) -1f else 1f
    val p = Path().apply {
        moveTo(center.x + dir * arrowSize, center.y)
        lineTo(center.x - dir * arrowSize * 0.1f, center.y - arrowSize * 0.65f)
        lineTo(center.x - dir * arrowSize * 0.1f, center.y - arrowSize * 0.28f)
        lineTo(center.x - dir * arrowSize, center.y - arrowSize * 0.28f)
        lineTo(center.x - dir * arrowSize, center.y + arrowSize * 0.28f)
        lineTo(center.x - dir * arrowSize * 0.1f, center.y + arrowSize * 0.28f)
        lineTo(center.x - dir * arrowSize * 0.1f, center.y + arrowSize * 0.65f)
        close()
    }
    drawPath(p, Color(0xFF42FF62))
}
