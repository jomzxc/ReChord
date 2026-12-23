package com.music.bitchord.ui.effects

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.DefaultShadowColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.music.bitchord.data.settings.GraphicsEffects

/** The effects chosen under Graphics quality. Where nothing provides them (the TV app), the default look. */
val LocalGraphicsEffects = staticCompositionLocalOf { GraphicsEffects() }

/** Whether things cast shadows, for a shadow that is drawn by hand. */
val castsShadows: Boolean
    @Composable @ReadOnlyComposable
    get() = LocalGraphicsEffects.current.shadows

/**
 * [Modifier.shadow], for as long as shadows are on. With them off it still clips to [shape] when [clip] asks for
 * it, which is what rounds the corners of whatever is inside.
 */
@Composable
fun Modifier.effectShadow(
    elevation: Dp,
    shape: Shape = RectangleShape,
    clip: Boolean = elevation > 0.dp,
    ambientColor: Color = DefaultShadowColor,
    spotColor: Color = DefaultShadowColor,
): Modifier = when {
    castsShadows -> shadow(elevation, shape, clip, ambientColor, spotColor)
    clip -> clip(shape)
    else -> this
}
