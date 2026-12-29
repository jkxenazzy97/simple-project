package com.example.ui.screens.knvj

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.knvj.KnvjExtraEngine
import com.example.data.knvj.KnvjGfxPreset
import com.example.data.knvj.KnvjHandlingPreset
import com.example.data.knvj.KnvjPickPurpose
import com.example.data.knvj.KnvjStorage
import com.example.data.knvj.KnvjTurboKitStage
import com.example.data.knvj.KnvjWireframeViewMode
import com.example.data.knvj.KnvjYftInspectionReport
import com.example.ui.state.KnvjUiState
import com.example.ui.state.SimpleViewModel
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.LiquidGlassDialog
import com.example.ui.theme.LiquidGlassPanel
import com.example.ui.theme.LiquidGlassSlider
import com.example.ui.theme.LiquidGlassToggle
import com.example.ui.theme.LocalTrainerPalette
import com.example.ui.theme.TelemetryMono
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KnvjExtraSection(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickKnvjFile: (KnvjPickPurpose) -> Unit,
    onPickGameFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    var subTab by rememberSaveable { mutableIntStateOf(0) }
    val subTabs = listOf("GFX (visualsettings)", "YFT & Wireframe 3D", "Turbo & Handling")

    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // iOS 27 Liquid Glass Segmented Sub-Tab Strip
        LiquidGlassPanel(
            shape = RoundedCornerShape(18.dp),
            containerColor = palette.glassRail,
            opacityScale = 0.88f,
            elevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                subTabs.forEachIndexed { idx, label ->
                    val active = subTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("knvj_extra_subtab_$idx")
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(13.dp))
                            .background(if (active) palette.accent else Color.Transparent)
                            .clickable { subTab = idx }
                            .padding(horizontal = 6.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (active) palette.onAccent else palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (subTab) {
            0 -> KnvjExtraGfxPanel(
                knvj = knvj,
                viewModel = viewModel,
                onPickGameFolder = onPickGameFolder,
                modifier = Modifier.weight(1f)
            )
            1 -> KnvjExtraYftInspectorPanel(
                knvj = knvj,
                viewModel = viewModel,
                onPickKnvjFile = onPickKnvjFile,
                onPickGameFolder = onPickGameFolder,
                modifier = Modifier.weight(1f)
            )
            else -> KnvjExtraTurboHandlingPanel(
                knvj = knvj,
                viewModel = viewModel,
                onPickGameFolder = onPickGameFolder,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KnvjExtraGfxPanel(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickGameFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val gfx = knvj.extraGfx
    val datPreview = remember(gfx) { KnvjExtraEngine.buildVisualSettingsDat(gfx) }

    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        item {
            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.glassElevated,
                opacityScale = 0.88f,
                elevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoFixHigh, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GFX Engine • visualsettings.dat",
                                fontFamily = DisplaySans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = if (knvj.targetReport.detected) {
                                    "Target: ${knvj.targetReport.rootLabel} (${knvj.targetReport.layout.label})"
                                } else {
                                    "Mode staging export — pilih folder game bila ingin menulis langsung"
                                },
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!knvj.targetReport.detected) {
                            OutlinedButton(
                                onClick = onPickGameFolder,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_extra_pick_folder_btn")
                            ) {
                                Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Folder", fontSize = 10.sp)
                            }
                        }
                    }

                    KnvjStageStatusBanner(knvj)

                    Text(
                        text = "1. Preset Profil Visual",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        KnvjGfxPreset.entries.forEach { preset ->
                            val selected = gfx.preset == preset
                            Surface(
                                onClick = { viewModel.knvj.selectGfxPreset(preset) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    width = if (selected) 1.2.dp else 0.75.dp,
                                    color = if (selected) palette.accent else palette.glassBorderTop.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("knvj_gfx_preset_${preset.id}")
                            ) {
                                Text(
                                    text = preset.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.accent else palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Option toggles
                    GfxOptionToggleRow(
                        title = "Peningkatan Grafis (Bloom & Kontras)",
                        subtitle = "Aktifkan penyesuaian clamp bloom",
                        checked = gfx.graphicsEnhancement,
                        testTag = "knvj_gfx_toggle_enhance",
                        onCheckedChange = { v -> viewModel.knvj.updateExtraGfx { it.copy(graphicsEnhancement = v) } }
                    )
                    GfxOptionToggleRow(
                        title = "Bayangan Dinamis",
                        subtitle = "Scale fade bayangan kendaraan & dunia",
                        checked = gfx.dynamicShadows,
                        testTag = "knvj_gfx_toggle_shadows",
                        onCheckedChange = { v -> viewModel.knvj.updateExtraGfx { it.copy(dynamicShadows = v) } }
                    )
                    GfxOptionToggleRow(
                        title = "Refleksi Hujan",
                        subtitle = "Multiplier pantulan aspal basah",
                        checked = gfx.rainReflectionsEnabled,
                        testTag = "knvj_gfx_toggle_rain",
                        onCheckedChange = { v -> viewModel.knvj.updateExtraGfx { it.copy(rainReflectionsEnabled = v) } }
                    )
                    GfxOptionToggleRow(
                        title = "Boost Emissive Lampu Mobil",
                        subtitle = "Terang lampu depan & rem malam hari",
                        checked = gfx.carEmissiveBoost,
                        testTag = "knvj_gfx_toggle_emissive",
                        onCheckedChange = { v -> viewModel.knvj.updateExtraGfx { it.copy(carEmissiveBoost = v) } }
                    )

                    // Fine Sliders
                    GfxSliderRow(
                        label = "Bloom Intensity",
                        valueText = "%.2f".format(Locale.US, gfx.bloom),
                        value = gfx.bloom,
                        range = 0.05f..1.50f,
                        testTag = "knvj_gfx_slider_bloom",
                        onValueChange = { v -> viewModel.knvj.updateExtraGfx { it.copy(bloom = v) } }
                    )
                    GfxSliderRow(
                        label = "Headlight Emissive",
                        valueText = "%.1f".format(Locale.US, gfx.headlightEmissive),
                        value = gfx.headlightEmissive,
                        range = 5.0f..40.0f,
                        testTag = "knvj_gfx_slider_emissive",
                        onValueChange = { v -> viewModel.knvj.updateExtraGfx { it.copy(headlightEmissive = v) } }
                    )
                    GfxSliderRow(
                        label = "Rain Reflection",
                        valueText = "%.2f".format(Locale.US, gfx.rainReflection),
                        value = gfx.rainReflection,
                        range = 0.10f..1.60f,
                        testTag = "knvj_gfx_slider_rain",
                        onValueChange = { v -> viewModel.knvj.updateExtraGfx { it.copy(rainReflection = v) } }
                    )
                    GfxSliderRow(
                        label = "Sky HDR Intensity",
                        valueText = "%.2f".format(Locale.US, gfx.skyHdr),
                        value = gfx.skyHdr,
                        range = 0.60f..2.20f,
                        testTag = "knvj_gfx_slider_skyhdr",
                        onValueChange = { v -> viewModel.knvj.updateExtraGfx { it.copy(skyHdr = v) } }
                    )
                    GfxSliderRow(
                        label = "Fog Start Distance",
                        valueText = "%.0f m".format(Locale.US, gfx.fogStart),
                        value = gfx.fogStart,
                        range = 30f..240f,
                        testTag = "knvj_gfx_slider_fog",
                        onValueChange = { v -> viewModel.knvj.updateExtraGfx { it.copy(fogStart = v) } }
                    )
                }
            }
        }

        item {
            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.glassElevated,
                opacityScale = 0.86f,
                elevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Pratinjau Output visualsettings.dat",
                        fontFamily = DisplaySans,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.glassRail.copy(alpha = 0.7f))
                            .border(0.7.dp, palette.glassBorderTop.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = datPreview.trimEnd(),
                            fontFamily = TelemetryMono,
                            fontSize = 9.5.sp,
                            lineHeight = 13.sp,
                            color = palette.textSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.knvj.applyExtraGfx() },
                            enabled = !knvj.busy,
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier
                                .weight(1.35f)
                                .heightIn(min = 48.dp)
                                .testTag("knvj_apply_extra_btn")
                        ) {
                            Icon(Icons.Rounded.Verified, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Terapkan GFX (.bak + SHA)", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { viewModel.knvj.requestRestoreExtraGfx(true) },
                            enabled = !knvj.busy,
                            shape = RoundedCornerShape(13.dp),
                            border = BorderStroke(0.9.dp, palette.danger.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(0.9f)
                                .heightIn(min = 48.dp)
                                .testTag("knvj_restore_extra_btn")
                        ) {
                            Icon(Icons.Rounded.Restore, null, tint = palette.danger, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pulihkan Asli", fontSize = 11.sp, color = palette.danger, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    if (knvj.confirmRestoreExtraGfx) {
        LiquidGlassDialog(
            onDismissRequest = { viewModel.knvj.requestRestoreExtraGfx(false) },
            icon = {
                Icon(Icons.Rounded.Warning, null, tint = palette.danger, modifier = Modifier.size(22.dp))
            },
            title = {
                Text(
                    text = "Pulihkan visualsettings.dat Asli?",
                    fontFamily = DisplaySans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleDisplay
                )
            },
            text = {
                Text(
                    text = "Tindakan ini akan mengembalikan visualsettings.dat dari cadangan .bak (jika tersedia) atau mereset profil ke setelan Balanced bawaan.",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.knvj.requestRestoreExtraGfx(false) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_restore_extra_cancel")
                ) {
                    Text("Batal", color = palette.textSecondary)
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.knvj.confirmAndRestoreExtraGfx() },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.danger, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_restore_extra_confirm")
                ) {
                    Text("Ya, Pulihkan", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KnvjExtraYftInspectorPanel(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickKnvjFile: (KnvjPickPurpose) -> Unit,
    onPickGameFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val selectedPkg = knvj.stagedPackages.firstOrNull { it.id == knvj.extraSelectedPkgId }
        ?: knvj.stagedPackages.firstOrNull()
    val inspection = knvj.yftInspection
    val plan = knvj.yftAddonPlan

    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        item {
            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.glassElevated,
                opacityScale = 0.88f,
                elevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.ViewInAr, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "YFT 3D Inspector & Konverter Add-on",
                                fontFamily = DisplaySans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = "Inspeksi header RSC7/RPF7, Wireframe interaktif & konversi Add-on",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }
                        OutlinedButton(
                            onClick = { onPickKnvjFile(KnvjPickPurpose.IMPOR_MOD) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_yft_import_btn")
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Impor .yft/.zip", fontSize = 10.5.sp)
                        }
                    }

                    KnvjStageStatusBanner(knvj)

                    Text(
                        text = "Paket di Staging (${knvj.stagedPackages.size}):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )

                    if (knvj.stagedPackages.isEmpty()) {
                        Text(
                            text = "Staging masih kosong. Impor file .yft, .ytd, .rpf, .zip, atau .oiv terlebih dahulu.",
                            fontSize = 11.sp,
                            color = palette.textMuted
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            knvj.stagedPackages.forEach { pkg ->
                                val active = selectedPkg?.id == pkg.id
                                Surface(
                                    onClick = { viewModel.knvj.selectExtraPackage(pkg) },
                                    shape = RoundedCornerShape(50),
                                    color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.55f),
                                    border = BorderStroke(
                                        width = if (active) 1.2.dp else 0.75.dp,
                                        color = if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("knvj_yft_pkg_${pkg.id.take(8)}")
                                ) {
                                    Text(
                                        text = "${pkg.displayName} (${KnvjStorage.formatBytes(pkg.sizeBytes)})",
                                        fontSize = 10.5.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) palette.accent else palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = knvj.extraYftResName,
                        onValueChange = { viewModel.knvj.setExtraYftResName(it) },
                        label = { Text("Nama Resource / Spawn Add-on", fontSize = 11.sp) },
                        placeholder = { Text("contoh: elegyrh7", fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.glassBorderTop.copy(alpha = 0.45f),
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("knvj_yft_resname_input")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.knvj.inspectYftVehicle() },
                            enabled = !knvj.busy && selectedPkg != null,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_inspect_yft_btn")
                        ) {
                            Icon(Icons.Rounded.Search, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Inspeksi & Preview 3D", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.knvj.checkYftAddon() },
                            enabled = !knvj.busy && selectedPkg != null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_check_yft_btn")
                        ) {
                            Icon(Icons.Rounded.Verified, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cek Struktur YFT", fontSize = 11.sp)
                        }

                        Button(
                            onClick = { viewModel.knvj.convertYftAddon() },
                            enabled = !knvj.busy && selectedPkg != null,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.success,
                                contentColor = Color(0xFF06210E)
                            ),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_convert_yft_btn")
                        ) {
                            Icon(Icons.Rounded.Build, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Konversi / Pasang Add-on", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (!knvj.targetReport.detected) {
                        OutlinedButton(
                            onClick = onPickGameFolder,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("knvj_yft_pick_folder_btn")
                        ) {
                            Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Pilih Folder Game GTA V (untuk pemasangan dlc.rpf langsung)", fontSize = 10.5.sp)
                        }
                    }
                }
            }
        }

        // Interactive 3D Wireframe Canvas + RSC7 Telemetry Card
        item {
            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.glassElevated,
                opacityScale = 0.88f,
                elevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Preview Wireframe 3D Interaktif",
                                fontFamily = DisplaySans,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleSection
                            )
                            Text(
                                text = "Geser area kanvas untuk memutar sudut kamera 3D",
                                fontSize = 10.sp,
                                color = palette.textMuted
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Putar", fontSize = 10.5.sp, color = palette.textSecondary)
                            LiquidGlassToggle(
                                checked = knvj.wireframeAutoSpin,
                                onCheckedChange = { viewModel.knvj.setWireframeAutoSpin(it) },
                                testTag = "knvj_wireframe_spin_toggle"
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KnvjWireframeViewMode.entries.forEach { mode ->
                            val selected = knvj.wireframeViewMode == mode
                            Surface(
                                onClick = { viewModel.knvj.setWireframeViewMode(mode) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.50f),
                                border = BorderStroke(
                                    width = if (selected) 1.2.dp else 0.75.dp,
                                    color = if (selected) palette.accent else palette.glassBorderTop.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("knvj_wireframe_mode_${mode.name.lowercase(Locale.US)}")
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.accent else palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    YftWireframeCanvas(
                        inspection = inspection,
                        viewMode = knvj.wireframeViewMode,
                        autoSpin = knvj.wireframeAutoSpin,
                        accent = palette.accent,
                        accentSecondary = palette.accentSecondary,
                        surfaceTint = palette.glassRail,
                        textColor = palette.textPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(0.9.dp, palette.glassBorderTop.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .testTag("knvj_yft_wireframe_canvas")
                    )

                    if (inspection != null) {
                        Text(
                            text = "${inspection.headerMagic} • Ver ${inspection.rscVersion} • ~${inspection.estimatedTriangles} tris • ~${inspection.estimatedVertices} verts",
                            fontFamily = TelemetryMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent
                        )
                        Text(
                            text = "Sys: ${inspection.sysFlagsHex} | Gfx: ${inspection.gfxFlagsHex} | .yft: ${inspection.yftEntries.size} | .ytd: ${inspection.ytdEntries.size} | .meta: ${inspection.metaEntries.size}",
                            fontFamily = TelemetryMono,
                            fontSize = 9.5.sp,
                            color = palette.textSecondary
                        )
                        Text(
                            text = inspection.integrityNote,
                            fontSize = 10.5.sp,
                            color = palette.textMuted
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val spawn = inspection.spawnCodeSuggestion.ifBlank { knvj.extraYftResName }
                                    viewModel.knvj.setHandlingVehicleModel(spawn)
                                    viewModel.setDriftVehicleModel(spawn)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("knvj_yft_sync_trainer_btn")
                            ) {
                                Icon(Icons.Rounded.Sync, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Sinkronkan Spawn '${inspection.spawnCodeSuggestion}' ke SIMP Trainer",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Tekan 'Inspeksi & Preview 3D' untuk membaca header RSC7/RPF7 dan memproyeksikan jumlah poligon paket.",
                            fontSize = 10.5.sp,
                            color = palette.textMuted
                        )
                    }
                }
            }
        }

        if (plan != null) {
            item {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(20.dp),
                    containerColor = palette.glassElevated,
                    opacityScale = 0.86f,
                    elevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = if (plan.readyForDirectDlc) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (plan.readyForDirectDlc) palette.success else palette.accent,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Rencana Add-on: ${plan.cleanResName} (${plan.statusCode})",
                                fontFamily = DisplaySans,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                        }
                        Text(plan.statusMessage, fontSize = 11.sp, color = palette.textSecondary)
                        Text(
                            text = "Target: ${plan.targetDisplayPath}\nXML: ${plan.dlclistEntryXml}",
                            fontFamily = TelemetryMono,
                            fontSize = 9.5.sp,
                            color = palette.textMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YftWireframeCanvas(
    inspection: KnvjYftInspectionReport?,
    viewMode: KnvjWireframeViewMode,
    autoSpin: Boolean,
    accent: Color,
    accentSecondary: Color,
    surfaceTint: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    var yawDeg by remember { mutableFloatStateOf(32f) }
    var pitchDeg by remember { mutableFloatStateOf(16f) }

    LaunchedEffect(autoSpin) {
        if (!autoSpin) return@LaunchedEffect
        var lastMs = 0L
        while (true) {
            withInfiniteAnimationFrameMillis { frameMs ->
                if (lastMs != 0L) {
                    val dtSec = ((frameMs - lastMs) / 1000f).coerceIn(0f, 0.08f)
                    yawDeg = (yawDeg + dtSec * 36f) % 360f
                }
                lastMs = frameMs
            }
        }
    }

    // Normalized 3D vehicle structural vertices (chassis, cabin, aero, 4 wheels)
    val vertices = remember {
        listOf(
            // Lower chassis box (0..7)
            floatArrayOf(-1.05f, -0.25f, -0.46f), // 0 FL bottom
            floatArrayOf(1.05f, -0.25f, -0.46f),  // 1 RL bottom
            floatArrayOf(1.05f, -0.25f, 0.46f),   // 2 RR bottom
            floatArrayOf(-1.05f, -0.25f, 0.46f),  // 3 FR bottom
            floatArrayOf(-1.12f, 0.06f, -0.46f),  // 4 FL bumper top
            floatArrayOf(1.08f, 0.14f, -0.45f),   // 5 RL deck top
            floatArrayOf(1.08f, 0.14f, 0.45f),    // 6 RR deck top
            floatArrayOf(-1.12f, 0.06f, 0.46f),   // 7 FR bumper top
            // Cabin / glasshouse (8..11)
            floatArrayOf(-0.36f, 0.36f, -0.35f),  // 8 roof front L
            floatArrayOf(0.46f, 0.34f, -0.34f),   // 9 roof rear L
            floatArrayOf(0.46f, 0.34f, 0.34f),    // 10 roof rear R
            floatArrayOf(-0.36f, 0.36f, 0.35f),   // 11 roof front R
            // Hood / beltline crease (12..13)
            floatArrayOf(-0.56f, 0.15f, -0.42f),  // 12 cowl L
            floatArrayOf(-0.56f, 0.15f, 0.42f),   // 13 cowl R
            // Rear spoiler wing (14..17)
            floatArrayOf(0.95f, 0.30f, -0.44f),   // 14 wing L
            floatArrayOf(1.12f, 0.33f, -0.44f),   // 15 wing rear L
            floatArrayOf(1.12f, 0.33f, 0.44f),    // 16 wing rear R
            floatArrayOf(0.95f, 0.30f, 0.44f)     // 17 wing R
        )
    }

    val chassisEdges = remember {
        listOf(
            0 to 1, 1 to 2, 2 to 3, 3 to 0,
            4 to 12, 12 to 5, 5 to 6, 6 to 13, 13 to 7, 7 to 4,
            0 to 4, 1 to 5, 2 to 6, 3 to 7, 12 to 13
        )
    }
    val glassEdges = remember {
        listOf(
            12 to 8, 8 to 9, 9 to 5,
            13 to 11, 11 to 10, 10 to 6,
            8 to 11, 9 to 10
        )
    }
    val aeroEdges = remember {
        listOf(
            14 to 15, 15 to 16, 16 to 17, 17 to 14,
            5 to 14, 6 to 17
        )
    }
    val wheelCenters = remember {
        listOf(
            floatArrayOf(-0.68f, -0.24f, -0.47f),
            floatArrayOf(-0.68f, -0.24f, 0.47f),
            floatArrayOf(0.68f, -0.24f, -0.47f),
            floatArrayOf(0.68f, -0.24f, 0.47f)
        )
    }

    Box(
        modifier = modifier
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.14f),
                        surfaceTint.copy(alpha = 0.78f)
                    )
                )
            )
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    yawDeg = (yawDeg + dragAmount.x * 0.55f) % 360f
                    pitchDeg = (pitchDeg - dragAmount.y * 0.35f).coerceIn(-48f, 62f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.52f
            val scale = minOf(w, h) * 0.44f

            val radYaw = Math.toRadians(yawDeg.toDouble())
            val radPitch = Math.toRadians(pitchDeg.toDouble())
            val cosY = cos(radYaw).toFloat()
            val sinY = sin(radYaw).toFloat()
            val cosP = cos(radPitch).toFloat()
            val sinP = sin(radPitch).toFloat()

            fun project(x: Float, y: Float, z: Float): Offset {
                val x1 = x * cosY - z * sinY
                val z1 = x * sinY + z * cosY
                val y2 = y * cosP - z1 * sinP
                val z2 = y * sinP + z1 * cosP
                val depth = (3.4f / (3.4f + z2 * 0.55f)).coerceIn(0.65f, 1.4f)
                return Offset(cx + x1 * scale * depth, cy - y2 * scale * depth)
            }

            // Ground grid lines
            val gridColor = textColor.copy(alpha = 0.10f)
            for (g in -3..3) {
                val gx = g * 0.42f
                drawLine(
                    color = gridColor,
                    start = project(gx, -0.34f, -1.2f),
                    end = project(gx, -0.34f, 1.2f),
                    strokeWidth = 1f
                )
                drawLine(
                    color = gridColor,
                    start = project(-1.2f, -0.34f, gx),
                    end = project(1.2f, -0.34f, gx),
                    strokeWidth = 1f
                )
            }

            val projected = vertices.map { v -> project(v[0], v[1], v[2]) }

            fun drawEdgeGroup(edges: List<Pair<Int, Int>>, color: Color, width: Float) {
                edges.forEach { (a, b) ->
                    drawLine(
                        color = color,
                        start = projected[a],
                        end = projected[b],
                        strokeWidth = width,
                        cap = StrokeCap.Round
                    )
                }
            }

            val showChassis = viewMode == KnvjWireframeViewMode.FULL || viewMode == KnvjWireframeViewMode.CHASSIS
            val showGlassAero = viewMode == KnvjWireframeViewMode.FULL || viewMode == KnvjWireframeViewMode.AERO_GLASS

            if (showChassis) {
                drawEdgeGroup(chassisEdges, accent.copy(alpha = 0.92f), 2.3f)
                // Draw wireframe wheel rings
                wheelCenters.forEach { wc ->
                    val segs = 12
                    val r = 0.16f
                    val ringPts = (0 until segs).map { i ->
                        val th = (i.toFloat() / segs) * (2f * Math.PI.toFloat())
                        project(wc[0] + cos(th) * r, wc[1] + sin(th) * r, wc[2])
                    }
                    for (i in 0 until segs) {
                        drawLine(
                            color = accentSecondary.copy(alpha = 0.90f),
                            start = ringPts[i],
                            end = ringPts[(i + 1) % segs],
                            strokeWidth = 1.9f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            } else {
                drawEdgeGroup(chassisEdges, accent.copy(alpha = 0.24f), 1.2f)
            }

            if (showGlassAero) {
                drawEdgeGroup(glassEdges, accentSecondary.copy(alpha = 0.95f), 2.2f)
                drawEdgeGroup(aeroEdges, accent.copy(alpha = 0.95f), 2.4f)
            } else {
                drawEdgeGroup(glassEdges, textColor.copy(alpha = 0.20f), 1.1f)
            }
        }

        // Subtle HUD corner tag inside viewport
        Text(
            text = if (inspection != null) {
                "${inspection.spawnCodeSuggestion.uppercase(Locale.US)} • ${viewMode.label}"
            } else {
                "WIREFRAME STUDIO • ${viewMode.label}"
            },
            fontFamily = TelemetryMono,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = textColor.copy(alpha = 0.72f),
            modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KnvjExtraTurboHandlingPanel(
    knvj: KnvjUiState,
    viewModel: SimpleViewModel,
    onPickGameFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTrainerPalette.current
    val scan = knvj.turboScanReport
    val preset = knvj.handlingPreset
    val stage = knvj.turboKitStage
    val combinedForce = (preset.initialDriveForce * stage.forceMult).coerceIn(0.18f, 0.95f)

    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        item {
            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                containerColor = palette.glassElevated,
                opacityScale = 0.88f,
                elevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Speed, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Turbo Kit & CHandlingData Tuner",
                                fontFamily = DisplaySans,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.titleDisplay
                            )
                            Text(
                                text = "Sesuaikan handling.meta + stage turbo & sinkronkan ke SIMP Trainer",
                                fontFamily = TelemetryMono,
                                fontSize = 9.5.sp,
                                color = palette.textMuted
                            )
                        }
                        if (!knvj.targetReport.detected) {
                            OutlinedButton(
                                onClick = onPickGameFolder,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.FolderOpen, null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Folder", fontSize = 10.sp)
                            }
                        }
                    }

                    KnvjStageStatusBanner(knvj)

                    Button(
                        onClick = { viewModel.knvj.scanTurboAndHandling() },
                        enabled = !knvj.busy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("knvj_scan_turbo_btn")
                    ) {
                        Icon(Icons.Rounded.Search, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pindai handling.meta & Daftar Mobil", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    if (scan != null) {
                        Text(
                            text = scan.summary,
                            fontSize = 10.5.sp,
                            color = palette.textSecondary
                        )
                    }

                    val quickModels = scan?.detectedModels?.take(12)
                        ?: listOf("elegy", "sultanrs", "futo", "banshee2", "jester", "kuruma")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickModels.forEach { model ->
                            val active = knvj.handlingVehicleModel.equals(model, ignoreCase = true)
                            Surface(
                                onClick = { viewModel.knvj.setHandlingVehicleModel(model) },
                                shape = RoundedCornerShape(50),
                                color = if (active) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    width = if (active) 1.2.dp else 0.75.dp,
                                    color = if (active) palette.accent else palette.glassBorderTop.copy(alpha = 0.38f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("knvj_handling_chip_$model")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.DirectionsCar, null, tint = if (active) palette.accent else palette.textSecondary, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = model.uppercase(Locale.US),
                                        fontFamily = TelemetryMono,
                                        fontSize = 10.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) palette.accent else palette.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = knvj.handlingVehicleModel,
                        onValueChange = { viewModel.knvj.setHandlingVehicleModel(it) },
                        label = { Text("Kode Model / Spawn Kendaraan", fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.glassBorderTop.copy(alpha = 0.45f),
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("knvj_handling_model_input")
                    )

                    Text("Preset Karakter Handling:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.titleSection)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KnvjHandlingPreset.entries.forEach { p ->
                            val selected = preset == p
                            Surface(
                                onClick = { viewModel.knvj.setHandlingPreset(p) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) palette.accent.copy(alpha = 0.22f) else palette.glassBase.copy(alpha = 0.50f),
                                border = BorderStroke(
                                    width = if (selected) 1.2.dp else 0.75.dp,
                                    color = if (selected) palette.accent else palette.glassBorderTop.copy(alpha = 0.38f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("knvj_handling_preset_${p.id}")
                            ) {
                                Text(
                                    text = p.label,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.accent else palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Text("Paket Turbo Kit:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.titleSection)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        KnvjTurboKitStage.entries.forEach { st ->
                            val selected = stage == st
                            Surface(
                                onClick = { viewModel.knvj.setTurboKitStage(st) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) palette.accentSecondary.copy(alpha = 0.24f) else palette.glassBase.copy(alpha = 0.50f),
                                border = BorderStroke(
                                    width = if (selected) 1.2.dp else 0.75.dp,
                                    color = if (selected) palette.accentSecondary else palette.glassBorderTop.copy(alpha = 0.38f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("knvj_turbo_stage_${st.id}")
                            ) {
                                Text(
                                    text = st.label,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) palette.accentSecondary else palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Live telemetry summary
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.glassRail.copy(alpha = 0.7f))
                            .border(0.7.dp, palette.glassBorderTop.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = buildString {
                                appendLine("CHandlingData -> ${knvj.handlingVehicleModel.ifBlank { "elegy" }.uppercase(Locale.US)}")
                                appendLine("fInitialDriveForce: ${"%.4f".format(Locale.US, combinedForce)} (${stage.boostPsi.toInt()} PSI)")
                                appendLine("fDriveBiasFront: ${"%.2f".format(Locale.US, preset.driveBiasFront)} • fHandBrakeForce: ${"%.2f".format(Locale.US, preset.handbrakeForce)}")
                                append("fTractionCurveMax: ${"%.2f".format(Locale.US, preset.tractionCurveMax)} • Lateral: ${"%.1f".format(Locale.US, preset.tractionCurveLateral)}°")
                            },
                            fontFamily = TelemetryMono,
                            fontSize = 9.5.sp,
                            lineHeight = 14.sp,
                            color = palette.textSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.knvj.applyHandlingAndTurbo() },
                            enabled = !knvj.busy,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier
                                .weight(1.2f)
                                .heightIn(min = 48.dp)
                                .testTag("knvj_apply_handling_btn")
                        ) {
                            Icon(Icons.Rounded.Tune, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Terapkan Handling + Turbo", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { viewModel.setDriftVehicleModel(knvj.handlingVehicleModel.ifBlank { "elegy" }) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.9.dp, palette.accent.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("knvj_sync_trainer_btn")
                        ) {
                            Icon(Icons.Rounded.Sync, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sinkron ke Trainer", fontSize = 11.sp, color = palette.textPrimary, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GfxOptionToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalTrainerPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(palette.glassBase.copy(alpha = 0.42f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Text(subtitle, fontSize = 9.5.sp, color = palette.textMuted)
        }
        LiquidGlassToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            testTag = testTag
        )
    }
}

@Composable
private fun GfxSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    val palette = LocalTrainerPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
            Text(valueText, fontFamily = TelemetryMono, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
        }
        LiquidGlassSlider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.fillMaxWidth().testTag(testTag)
        )
    }
}
