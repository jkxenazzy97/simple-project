package com.example.data

enum class EnbGroup(val title: String, val subtitle: String) {
    MAIN("Main", "Master enable, quality, mix & split preview"),
    COLOR("Color Grading", "Exposure, gamma, contrast & white balance"),
    RGB("RGB Balance", "Per-channel gain, offset & gamma"),
    TONE("Tone Mapping", "Operator curve, toe, shoulder & lift"),
    BLOOM("Bloom & Glare", "Bloom threshold, radius, sun glare & god rays"),
    VIGNETTE("Vignette & Lens", "Chromatic aberration, lens dirt & distortion"),
    DOF("DOF & Motion Blur", "Depth focus band, bokeh & motion streaks"),
    FILM("Film / Stylize", "Monochrome, sepia, letterbox & smoothing"),
    DETAIL("Detail", "Sharpen, clarity, local contrast & deband"),
    GRAIN("Grain & Dither", "Film grain response & color dithering")
}

sealed interface EnbControlItem {
    val key: String
    val group: EnbGroup
    val label: String
    val command: String
}

data class EnbSliderItem(
    override val key: String,
    override val group: EnbGroup,
    override val label: String,
    override val command: String,
    val min: Float,
    val max: Float,
    val step: Float,
    val defaultValue: Float
) : EnbControlItem

data class EnbToggleItem(
    override val key: String,
    override val group: EnbGroup,
    override val label: String,
    override val command: String,
    val defaultValue: Boolean
) : EnbControlItem

data class EnbOptionItem(
    override val key: String,
    override val group: EnbGroup,
    override val label: String,
    override val command: String,
    val options: List<String>,
    val defaultIndex: Int = 0
) : EnbControlItem

object EnbCatalog {
    val options: List<EnbOptionItem> = listOf(
        EnbOptionItem("ext_enb_preset", EnbGroup.MAIN, "Active Preset", "ext_enb_preset", listOf("Vanilla+", "Cinematic", "Cyber Night", "Natural HDR", "Golden Hour", "Custom"), 1),
        EnbOptionItem("ext_enb_quality", EnbGroup.MAIN, "ENB Quality", "ext_enb_quality", listOf("Performance", "Balanced", "Quality", "Ultra"), 2),
        EnbOptionItem("ext_enb_tone_op", EnbGroup.TONE, "Tone Operator", "ext_enb_tone", listOf("ACES Filmic", "Reinhard", "Uncharted 2", "AgX"), 0),
        EnbOptionItem("ext_enb_bloom_quality", EnbGroup.BLOOM, "Bloom Quality", "ext_enb_bloom_quality", listOf("Low", "Medium", "High", "Ultra"), 2),
        EnbOptionItem("ext_enb_dof_quality", EnbGroup.DOF, "DOF Quality", "ext_enb_dof_quality", listOf("Fast", "Balanced", "Cinema"), 1)
    )

    val toggles: List<EnbToggleItem> = listOf(
        EnbToggleItem("ext_enb_enabled", EnbGroup.MAIN, "Enable ENB", "ext_enb_", true),
        EnbToggleItem("ext_enb_bypass", EnbGroup.MAIN, "Before / After Bypass", "ext_enb_param", false),
        EnbToggleItem("ext_enb_weather_link", EnbGroup.MAIN, "Link Weather Profile", "ext_enb_weather", true),
        EnbToggleItem("ext_enb_bloom_t", EnbGroup.BLOOM, "Bloom", "ext_enb_bloom", true),
        EnbToggleItem("ext_enb_godrays_t", EnbGroup.BLOOM, "God Rays", "ext_enb_stage", true),
        EnbToggleItem("ext_enb_corona_t", EnbGroup.BLOOM, "Corona Glow", "ext_enb_param", false),
        EnbToggleItem("ext_enb_vignette_t", EnbGroup.VIGNETTE, "Vignette", "ext_enb_vignette", true),
        EnbToggleItem("ext_enb_chromatic_t", EnbGroup.VIGNETTE, "Chromatic Aberration", "ext_enb_chromatic", false),
        EnbToggleItem("ext_enb_lens_dirt_t", EnbGroup.VIGNETTE, "Lens Dirt", "ext_enb_lens_dirt", true),
        EnbToggleItem("ext_enb_dof_t", EnbGroup.DOF, "Depth of Field (DOF)", "ext_enb_dof", false),
        EnbToggleItem("ext_enb_motion_t", EnbGroup.DOF, "Motion Blur", "ext_enb_stage", true),
        EnbToggleItem("ext_enb_scanlines_t", EnbGroup.FILM, "Subtle Scanlines", "ext_enb_scanlines", false),
        EnbToggleItem("ext_enb_sharpen_t", EnbGroup.DETAIL, "Sharpen", "ext_enb_sharpen", true),
        EnbToggleItem("ext_enb_grain_t", EnbGroup.GRAIN, "Film Grain", "ext_enb_grain", false),
        EnbToggleItem("ext_enb_dither_t", EnbGroup.GRAIN, "Dithering", "ext_enb_dithering", true)
    )

    // Complete 75 ENB sliders from audit 04_FITUR_TRAINER.md / PESAN_GOOGLE_AI_STUDIO.md
    val sliders: List<EnbSliderItem> = listOf(
        // MAIN (2)
        s("mix", EnbGroup.MAIN, "Effect Strength", 0f, 1f, 0.01f, 0.85f),
        s("split", EnbGroup.MAIN, "Split Preview", 0f, 1f, 0.01f, 0f),

        // COLOR GRADING (10)
        s("brightness", EnbGroup.COLOR, "Brightness", -1f, 1f, 0.01f, 0.04f),
        s("exposure", EnbGroup.COLOR, "Exposure", -2f, 2f, 0.05f, 0.10f),
        s("gamma", EnbGroup.COLOR, "Gamma", 0.5f, 2.2f, 0.02f, 1.0f),
        s("contrast", EnbGroup.COLOR, "Contrast", 0.5f, 2.0f, 0.02f, 1.08f),
        s("saturation", EnbGroup.COLOR, "Saturation", 0f, 2f, 0.02f, 1.12f),
        s("vibrance", EnbGroup.COLOR, "Vibrance", -1f, 1f, 0.02f, 0.22f),
        s("temperature", EnbGroup.COLOR, "Temperature", -1f, 1f, 0.02f, 0.05f),
        s("tint", EnbGroup.COLOR, "Tint", -1f, 1f, 0.02f, 0f),
        s("white_point", EnbGroup.COLOR, "White Point", 0.5f, 2f, 0.02f, 1.02f),
        s("black_point", EnbGroup.COLOR, "Black Point", -0.5f, 0.5f, 0.01f, 0.0f),

        // RGB (9)
        s("r_gain", EnbGroup.RGB, "Red Gain", 0f, 2f, 0.02f, 1.0f),
        s("g_gain", EnbGroup.RGB, "Green Gain", 0f, 2f, 0.02f, 1.0f),
        s("b_gain", EnbGroup.RGB, "Blue Gain", 0f, 2f, 0.02f, 1.02f),
        s("r_offset", EnbGroup.RGB, "Red Offset", -0.5f, 0.5f, 0.01f, 0f),
        s("g_offset", EnbGroup.RGB, "Green Offset", -0.5f, 0.5f, 0.01f, 0f),
        s("b_offset", EnbGroup.RGB, "Blue Offset", -0.5f, 0.5f, 0.01f, 0f),
        s("r_gamma", EnbGroup.RGB, "Red Gamma", 0.5f, 2f, 0.02f, 1.0f),
        s("g_gamma", EnbGroup.RGB, "Green Gamma", 0.5f, 2f, 0.02f, 1.0f),
        s("b_gamma", EnbGroup.RGB, "Blue Gamma", 0.5f, 2f, 0.02f, 1.0f),

        // TONE MAPPING (5)
        s("tone_strength", EnbGroup.TONE, "Tone Strength", 0f, 1f, 0.02f, 0.78f),
        s("toe_strength", EnbGroup.TONE, "Toe Strength", 0f, 1f, 0.02f, 0.35f),
        s("shoulder_strength", EnbGroup.TONE, "Shoulder Strength", 0f, 1f, 0.02f, 0.42f),
        s("highlight_comp", EnbGroup.TONE, "Highlight Compression", 0f, 1f, 0.02f, 0.28f),
        s("shadow_lift", EnbGroup.TONE, "Shadow Lift", -0.5f, 0.5f, 0.01f, 0.04f),

        // BLOOM & GLARE (9)
        s("bloom_threshold", EnbGroup.BLOOM, "Bloom Threshold", 0f, 2f, 0.02f, 0.85f),
        s("bloom_intensity", EnbGroup.BLOOM, "Bloom Intensity", 0f, 2f, 0.02f, 0.52f),
        s("bloom_radius", EnbGroup.BLOOM, "Bloom Radius", 0f, 4f, 0.05f, 1.35f),
        s("bloom_softness", EnbGroup.BLOOM, "Bloom Softness", 0f, 1f, 0.02f, 0.65f),
        s("bloom_tint", EnbGroup.BLOOM, "Bloom Warmth", -1f, 1f, 0.02f, 0.1f),
        s("sun_glare", EnbGroup.BLOOM, "Sun Glare", 0f, 2f, 0.02f, 0.45f),
        s("god_rays", EnbGroup.BLOOM, "God Rays", 0f, 2f, 0.02f, 0.38f),
        s("god_rays_len", EnbGroup.BLOOM, "God Rays Length", 0f, 2f, 0.02f, 0.72f),
        s("corona_bright", EnbGroup.BLOOM, "Corona Brightness", 0f, 2f, 0.02f, 0.60f),

        // VIGNETTE & LENS (8)
        s("vig_amount", EnbGroup.VIGNETTE, "Vignette Amount", 0f, 1f, 0.02f, 0.24f),
        s("vig_radius", EnbGroup.VIGNETTE, "Vignette Radius", 0.2f, 1.5f, 0.02f, 0.82f),
        s("vig_smooth", EnbGroup.VIGNETTE, "Vignette Smoothness", 0.05f, 1f, 0.02f, 0.55f),
        s("chroma_amt", EnbGroup.VIGNETTE, "Chromatic Amount", 0f, 1f, 0.01f, 0.08f),
        s("chroma_edge", EnbGroup.VIGNETTE, "Chromatic Edge Falloff", 0f, 1f, 0.02f, 0.40f),
        s("lens_dirt_int", EnbGroup.VIGNETTE, "Lens Dirt Intensity", 0f, 1f, 0.02f, 0.18f),
        s("lens_dirt_scale", EnbGroup.VIGNETTE, "Lens Dirt Scale", 0.5f, 2f, 0.05f, 1.0f),
        s("lens_distort", EnbGroup.VIGNETTE, "Lens Distortion", -0.5f, 0.5f, 0.01f, 0f),

        // DOF & MOTION BLUR (12)
        s("focus_center", EnbGroup.DOF, "Focus Band Center", 0f, 1f, 0.01f, 0.50f),
        s("focus_width", EnbGroup.DOF, "Focus Band Width", 0.05f, 1f, 0.01f, 0.35f),
        s("dof_blur_amt", EnbGroup.DOF, "DOF Blur Amount", 0f, 1f, 0.02f, 0.25f),
        s("dof_blur_rad", EnbGroup.DOF, "DOF Blur Radius", 0f, 5f, 0.1f, 1.6f),
        s("dof_lower_blur", EnbGroup.DOF, "Lower Blur", 0f, 1f, 0.02f, 0.12f),
        s("dof_upper_blur", EnbGroup.DOF, "Upper Blur", 0f, 1f, 0.02f, 0.18f),
        s("bokeh_str", EnbGroup.DOF, "Bokeh Strength", 0f, 2f, 0.05f, 0.5f),
        s("bokeh_rad", EnbGroup.DOF, "Bokeh Aperture", 0.5f, 2f, 0.05f, 1.0f),
        s("mb_amount", EnbGroup.DOF, "Motion Blur Amount", 0f, 1f, 0.02f, 0.20f),
        s("mb_horiz", EnbGroup.DOF, "Horizontal Streak", 0f, 1f, 0.02f, 0.10f),
        s("mb_zoom", EnbGroup.DOF, "Zoom Streak", 0f, 1f, 0.02f, 0.08f),
        s("mb_radial", EnbGroup.DOF, "Radial Blur", 0f, 1f, 0.02f, 0.05f),

        // FILM / STYLIZE (6)
        s("monochrome", EnbGroup.FILM, "Monochrome", 0f, 1f, 0.02f, 0f),
        s("sepia", EnbGroup.FILM, "Sepia", 0f, 1f, 0.02f, 0f),
        s("letterbox", EnbGroup.FILM, "Letterbox", 0f, 0.25f, 0.01f, 0f),
        s("edge_smooth", EnbGroup.FILM, "Edge Smoothing", 0f, 1f, 0.02f, 0.22f),
        s("scan_density", EnbGroup.FILM, "Scanline Density", 0f, 1f, 0.02f, 0f),
        s("bleach_bypass", EnbGroup.FILM, "Bleach Bypass", 0f, 1f, 0.02f, 0.10f),

        // DETAIL (8)
        s("sharpen_amt", EnbGroup.DETAIL, "Sharpen Amount", 0f, 2f, 0.02f, 0.42f),
        s("sharpen_rad", EnbGroup.DETAIL, "Sharpen Radius", 0.2f, 3f, 0.05f, 1.0f),
        s("clarity", EnbGroup.DETAIL, "Clarity", -1f, 1f, 0.02f, 0.24f),
        s("local_contrast", EnbGroup.DETAIL, "Local Contrast", 0f, 1f, 0.02f, 0.30f),
        s("detail_amt", EnbGroup.DETAIL, "Detail Amount", 0f, 1f, 0.02f, 0.35f),
        s("micro_contrast", EnbGroup.DETAIL, "Micro Contrast", 0f, 1f, 0.02f, 0.18f),
        s("deband", EnbGroup.DETAIL, "Deband Strength", 0f, 1f, 0.02f, 0.28f),
        s("aa_hint", EnbGroup.DETAIL, "Soft AA Hint", 0f, 1f, 0.02f, 0.15f),

        // GRAIN & DITHER (6)
        s("grain_amt", EnbGroup.GRAIN, "Film Grain Amount", 0f, 1f, 0.01f, 0.06f),
        s("grain_size", EnbGroup.GRAIN, "Film Grain Size", 0.5f, 3f, 0.05f, 1.15f),
        s("grain_response", EnbGroup.GRAIN, "Film Grain Response", 0f, 1f, 0.02f, 0.50f),
        s("grain_color", EnbGroup.GRAIN, "Chroma Grain", 0f, 1f, 0.02f, 0.12f),
        s("dither_amt", EnbGroup.GRAIN, "Dithering Amount", 0f, 1f, 0.02f, 0.25f),
        s("dither_spread", EnbGroup.GRAIN, "Dither Spread", 0f, 1f, 0.02f, 0.40f)
    )

    private fun s(
        id: String,
        group: EnbGroup,
        label: String,
        min: Float,
        max: Float,
        step: Float,
        default: Float
    ) = EnbSliderItem(
        key = "ext_enb_$id",
        group = group,
        label = label,
        command = "ext_enb_param",
        min = min,
        max = max,
        step = step,
        defaultValue = default
    )

    fun presetValues(presetIndex: Int): Map<String, Float> {
        val base = sliders.associate { it.key to it.defaultValue }.toMutableMap()
        when (presetIndex) {
            0 -> { // Vanilla+
                base["ext_enb_contrast"] = 1.04f
                base["ext_enb_saturation"] = 1.02f
                base["ext_enb_bloom_intensity"] = 0.25f
                base["ext_enb_vig_amount"] = 0.08f
            }
            1 -> Unit // Cinematic (default)
            2 -> { // Cyber Night
                base["ext_enb_temperature"] = -0.32f
                base["ext_enb_tint"] = 0.18f
                base["ext_enb_saturation"] = 1.32f
                base["ext_enb_b_gain"] = 1.20f
                base["ext_enb_bloom_intensity"] = 0.95f
                base["ext_enb_chroma_amt"] = 0.24f
            }
            3 -> { // Natural HDR
                base["ext_enb_exposure"] = 0.16f
                base["ext_enb_vibrance"] = 0.35f
                base["ext_enb_highlight_comp"] = 0.55f
                base["ext_enb_clarity"] = 0.40f
                base["ext_enb_vig_amount"] = 0.12f
            }
            4 -> { // Golden Hour
                base["ext_enb_temperature"] = 0.42f
                base["ext_enb_r_gain"] = 1.15f
                base["ext_enb_sun_glare"] = 0.92f
                base["ext_enb_god_rays"] = 0.85f
                base["ext_enb_bloom_tint"] = 0.60f
            }
        }
        return base
    }
}
