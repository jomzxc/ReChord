package com.music.bitchord.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.ui.player.PlayerSettings
import kotlin.math.cos
import kotlin.math.sin

/*
 * Two reels joined by one line of tape, in the units brand-guide/logos draws
 * them in. The mark's box is 75 x 76 around (47, 50).
 */
private val TAPE_FROM = Offset(55.44f, 25.95f)
private val TAPE_TO = Offset(80.03f, 66.64f)
private const val TAPE_WIDTH = 3.4f
private val BIG = Offset(35.5f, 38f)
private const val BIG_RADIUS = 25f
private const val BIG_HUB = 6.5f
private val SMALL = Offset(69.5f, 73f)
private const val SMALL_RADIUS = 14f
private const val SMALL_HOLE = 4.5f
private val MARK_CENTER = Offset(47f, 50f)

/** The square the mark sits in, as `ic_logo` frames it. */
private const val LOGO_BOX = 106f

/** A reel with everything in [holes] cut out of it. */
private fun reel(center: Offset, radius: Float, holes: List<Pair<Offset, Float>>) = Path().apply {
    fillType = PathFillType.EvenOdd
    addOval(Rect(center, radius))
    holes.forEach { (at, r) -> addOval(Rect(at, r)) }
}

/** Draws [content], written in the guide's units, with [box] of them across the canvas. */
private fun DrawScope.inMarkUnits(box: Float, content: DrawScope.() -> Unit) {
    val scale = size.minDimension / box
    withTransform({
        translate(size.width / 2f, size.height / 2f)
        scale(scale, scale, pivot = Offset.Zero)
        translate(-MARK_CENTER.x, -MARK_CENTER.y)
    }, content)
}

/**
 * The ReChorded mark in its two colours: reels in the theme's text colour,
 * coral hub. Framed like `ic_logo`, so one can stand in for the other. Where a
 * single colour is wanted, tint `ic_logo` instead.
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    reels: Color = MaterialTheme.brand.text,
) {
    val small = remember { reel(SMALL, SMALL_RADIUS, listOf(SMALL to SMALL_HOLE)) }
    val named = if (contentDescription == null) modifier else {
        modifier.semantics { this.contentDescription = contentDescription }
    }
    Canvas(named.size(LOGO_BOX.dp)) {
        inMarkUnits(LOGO_BOX) {
            drawLine(reels, TAPE_FROM, TAPE_TO, TAPE_WIDTH)
            drawCircle(reels, BIG_RADIUS, BIG)
            drawPath(small, reels)
            drawCircle(BrandPalette.Coral, BIG_HUB, BIG)
        }
    }
}

/** Below this the reels' windows close up, so a plain ring turns instead. */
private val SMALLEST_REELS = 24.dp

/** One turn of the large reel. The small one turns faster by their radii, as tape would drive it. */
private const val TURN_MS = 2_400

/**
 * The app's waiting sign: the two reels turning at a steady speed.
 *
 * The same size as the Material spinner it replaces. The reels have windows
 * cut in them, which the logo does not, because a plain disc turning looks
 * exactly like one standing still. They stay still when animations are reduced.
 */
@Composable
fun ReelLoader(modifier: Modifier = Modifier, color: Color = LocalContentColor.current) {
    val reduceAnimation by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    val big = remember { reel(BIG, BIG_RADIUS, windows(BIG, 14.5f, 5.2f) + (BIG to BIG_HUB)) }
    val small = remember { reel(SMALL, SMALL_RADIUS, windows(SMALL, 8.8f, 2.6f) + (SMALL to 3.4f)) }
    val turn: State<Float> = if (reduceAnimation) {
        remember { mutableFloatStateOf(0f) }
    } else {
        rememberInfiniteTransition(label = "reels").animateFloat(
            initialValue = 0f,
            // Whole turns of both reels, so the loop has no seam: 14 of the
            // large one is 25 of the small.
            targetValue = 14f * 360f,
            animationSpec = infiniteRepeatable(tween(14 * TURN_MS, easing = LinearEasing)),
            label = "turn",
        )
    }
    Canvas(modifier.progressSemantics().size(40.dp)) {
        val angle = turn.value
        if (size.minDimension < SMALLEST_REELS.toPx()) {
            val width = size.minDimension * 0.12f
            drawArc(
                color = color,
                startAngle = angle * 2f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(width / 2f, width / 2f),
                size = Size(size.width - width, size.height - width),
                style = Stroke(width, cap = StrokeCap.Round),
            )
        } else {
            inMarkUnits(76f) {
                drawLine(color, TAPE_FROM, TAPE_TO, TAPE_WIDTH)
                rotate(angle, BIG) { drawPath(big, color) }
                rotate(angle * BIG_RADIUS / SMALL_RADIUS, SMALL) { drawPath(small, color) }
            }
        }
    }
}

/** Three round windows, evenly spaced [distance] from a reel's middle. */
private fun windows(center: Offset, distance: Float, radius: Float): List<Pair<Offset, Float>> =
    List(3) {
        val at = it * 2.0 * Math.PI / 3.0
        Offset(center.x + distance * cos(at).toFloat(), center.y + distance * sin(at).toFloat()) to radius
    }
