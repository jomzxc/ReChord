package com.music.bitchord.data.settings

/** How often continuous animations (a turning record, moving lyrics) may draw. */
enum class MotionFrameRate(
    /** Frames a second, or 0 for as many as the display shows. */
    val maxFps: Int,
) {
    FPS_30(30),
    FPS_60(60),
    DISPLAY(0),
}

/** Every effect a graphics preset decides. The defaults are how the app looks out of the box. */
data class GraphicsEffects(
    val shadows: Boolean = true,
    val blur: Boolean = true,
    val lyricsBlur: Boolean = true,
    val colorBlending: Boolean = true,
    val animatedCovers: Boolean = true,
    val detailedTextures: Boolean = true,
    val motionFrameRate: MotionFrameRate = MotionFrameRate.DISPLAY,
    val liquidGlass: Boolean = false,
    /** Only has an effect along with [liquidGlass]. */
    val progressiveBlur: Boolean = false,
) {
    /**
     * The preset these effects amount to, or [GraphicsQuality.CUSTOM]. It is always worked out and never saved,
     * so it can't disagree with the switches. What can't be shown doesn't count: Liquid Glass where the phone
     * lacks it ([glassSupported]), and animated covers without an online library ([online]).
     */
    fun quality(glassSupported: Boolean, online: Boolean = true): GraphicsQuality {
        val seen = visible(glassSupported, online)
        return GraphicsQuality.entries.firstOrNull { it.effects?.visible(glassSupported, online) == seen }
            ?: GraphicsQuality.CUSTOM
    }

    private fun visible(glassSupported: Boolean, online: Boolean): GraphicsEffects {
        val glass = liquidGlass && glassSupported
        return copy(
            liquidGlass = glass,
            progressiveBlur = progressiveBlur && glass,
            animatedCovers = animatedCovers && online,
        )
    }
}

/** Graphics presets, lightest first. The order matters: where two look the same, the lighter one is named. */
enum class GraphicsQuality(
    /** What choosing this preset switches on and off; null for a mix that is no preset. */
    val effects: GraphicsEffects?,
) {
    LOW(
        GraphicsEffects(
            shadows = false,
            blur = false,
            lyricsBlur = false,
            colorBlending = false,
            animatedCovers = false,
            detailedTextures = false,
            motionFrameRate = MotionFrameRate.FPS_30,
        ),
    ),
    MEDIUM(GraphicsEffects(lyricsBlur = false, motionFrameRate = MotionFrameRate.FPS_60)),
    HIGH(GraphicsEffects()),
    ULTRA(GraphicsEffects(liquidGlass = true, progressiveBlur = true)),
    CUSTOM(null),
    ;

    companion object {
        /** The presets to offer. Ultra is Liquid Glass, so it needs a phone that can draw it. */
        fun presets(glassSupported: Boolean): List<GraphicsQuality> =
            entries.filter { it.effects != null && (it != ULTRA || glassSupported) }
    }
}
