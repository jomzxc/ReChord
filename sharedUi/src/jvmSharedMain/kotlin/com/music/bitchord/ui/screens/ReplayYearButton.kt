package com.music.bitchord.ui.screens

import androidx.compose.material3.MaterialTheme
import com.music.bitchord.ui.theme.brand
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.ui.player.PlayerSettings
import kotlin.math.min

/**
 * What Home needs to offer the Replay year story: which year, and what opening it does. Null on Home means no button,
 * and the header is exactly what it was.
 */
@Immutable
class ReplayYearBadge(
    val year: Int,
    val contentDescription: String,
    val onOpen: () -> Unit,
)

/**
 * `Replay'26 ▶`, beside the wordmark on Home.
 *
 * ## The letters
 *
 * Each character is its own glyph and rolls into the pill once: odd ones drop
 * in from above, even ones rise from below, a beat apart, easing to a stop. The
 * pill clips them, so nothing is ever drawn outside it. Then the play mark
 * fades in, and the pill sits still from there on.
 *
 * All of it runs off one timer read in each glyph's layer, so the rolling
 * redraws layers and composes nothing. With animation reduced it is simply
 * there.
 */
@Composable
fun ReplayYearButton(badge: ReplayYearBadge, height: Dp, modifier: Modifier = Modifier) {
    val reduceMotion by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    val glyphs = remember(badge.year) { "Replay'" + (badge.year % 100).toString().padStart(2, '0') }
    val fill = MaterialTheme.brand.inverse
    val ink = MaterialTheme.brand.onInverse

    // Time into the roll-in, in ms.
    val rollIn = remember { Animatable(0f) }
    val inEnd = glyphs.length * GLYPH_STAGGER + GLYPH_MS + PLAY_MS
    LaunchedEffect(reduceMotion, glyphs) {
        if (reduceMotion) {
            rollIn.snapTo(inEnd)
            return@LaunchedEffect
        }
        rollIn.snapTo(0f)
        rollIn.animateTo(inEnd, tween(inEnd.toInt(), easing = LinearEasing))
    }

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.96f else 1f, tween(120), label = "replay-year-press")
    val haptics = LocalHapticFeedback.current
    val fontSize = with(LocalDensity.current) { (height * 0.5f).toSp() }
    val style = MaterialTheme.typography.labelLarge.copy(fontSize = fontSize, fontWeight = FontWeight.W600, color = ink, lineHeight = fontSize)

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = press
                scaleY = press
            }
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(fill)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                badge.onOpen()
            }
            .semantics { contentDescription = badge.contentDescription }
            .clipToBounds()
            .padding(start = height * 0.42f, end = height * 0.3f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        glyphs.forEachIndexed { index, char ->
            // Odd glyphs (counting from one) come from above, even from below.
            val from = if (index % 2 == 0) -1f else 1f
            Text(
                text = char.toString(),
                style = style,
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    val span = size.height + 4.dp.toPx()
                    val p = window(rollIn.value, index * GLYPH_STAGGER, GLYPH_MS)
                    translationY = from * span * (1f - easeOut(p))
                },
            )
        }
        Spacer(Modifier.width(height * 0.16f))
        Box(
            Modifier.graphicsLayer {
                val p = window(rollIn.value, glyphs.length * GLYPH_STAGGER + GLYPH_MS / 2, PLAY_MS)
                val s = 0.6f + 0.4f * easeOut(p)
                scaleX = s
                scaleY = s
                alpha = min(1f, p * 2f)
            },
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = ink,
                modifier = Modifier.size(height * 0.62f),
            )
        }
    }
}

private fun window(t: Float, start: Float, duration: Float): Float =
    ((t - start) / duration).coerceIn(0f, 1f)

private fun easeOut(x: Float): Float {
    val y = x - 1f
    return 1f + y * y * y
}

private const val GLYPH_STAGGER = 45f
private const val GLYPH_MS = 250f
private const val PLAY_MS = 200f
