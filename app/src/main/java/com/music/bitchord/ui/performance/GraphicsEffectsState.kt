package com.music.bitchord.ui.performance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.GraphicsEffects

/** The effects switched on right now, as Graphics quality sets them. */
@Composable
fun rememberGraphicsEffects(): GraphicsEffects {
    val shadows by AppSettings.graphicsShadows.collectAsStateWithLifecycle()
    val blurReduced by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val lyricsBlur by AppSettings.lyricsBlur.collectAsStateWithLifecycle()
    val blendingOff by AppSettings.disableBlendEffects.collectAsStateWithLifecycle()
    val animatedCovers by AppSettings.animatedCanvas.collectAsStateWithLifecycle()
    val detailedTextures by AppSettings.detailedTextures.collectAsStateWithLifecycle()
    val motionFrameRate by AppSettings.motionFrameRate.collectAsStateWithLifecycle()
    val liquidGlass by AppSettings.liquidGlass.collectAsStateWithLifecycle()
    val progressiveBlur by AppSettings.progressiveBlur.collectAsStateWithLifecycle()
    return GraphicsEffects(
        shadows = shadows,
        blur = !blurReduced,
        lyricsBlur = lyricsBlur,
        colorBlending = !blendingOff,
        animatedCovers = animatedCovers,
        detailedTextures = detailedTextures,
        motionFrameRate = motionFrameRate,
        liquidGlass = liquidGlass,
        progressiveBlur = progressiveBlur,
    )
}
