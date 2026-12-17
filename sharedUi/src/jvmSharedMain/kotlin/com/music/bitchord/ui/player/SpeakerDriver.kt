package com.music.bitchord.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.settings.NowPlayingLayout
import com.music.bitchord.data.settings.SpeakerAppearance
import com.music.bitchord.data.settings.SpeakerColorMode
import com.music.bitchord.data.settings.SpeakerConeFinish
import com.music.bitchord.data.settings.SpeakerCover
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

// Shares of the speaker's frame radius, measured on the mockup.
internal const val SPEAKER_SCREW_FRACTION = 0.962f
internal const val SPEAKER_ARC_FRACTION = 0.915f
private const val SPEAKER_GASKET_FRACTION = 0.885f
private const val SPEAKER_SURROUND_OUTER = 0.86f
internal const val SPEAKER_CONE_FRACTION = 0.72f
internal const val SPEAKER_CAP_FRACTION = 0.33f
private const val SPEAKER_RIDGES = 14

// The seek arc runs clockwise from 12 o'clock, through the right-hand side that is always on screen.
internal const val SPEAKER_ARC_START = 20f
internal const val SPEAKER_ARC_END = 165f

// Screws round the frame, in degrees clockwise from 12 o'clock.
private val SPEAKER_SCREWS = floatArrayOf(-10f, 35f, 80f, 125f, 170f, 215f, 260f, 305f)

// How far a full beat pushes the cone toward the listener, as a share of its size.
private const val CONE_TRAVEL = 0.035f

// The steady pulse used when the music's bass cannot be heard.
internal const val SPEAKER_FALLBACK_BPM = 118f
internal const val SPEAKER_FALLBACK_PEAK = 0.55f

// Length of the "power down, then thump" played when the song changes.
private const val SWAP_MS = 820f
private const val MAX_SWAP_STEP_MS = 34f

// After this long without a spectrum frame, the cone falls back to the steady pulse.
private const val SPECTRUM_STALE_NS = 400_000_000L

private const val RIPPLE_NS = 600_000_000L
private const val RIPPLE_THRESHOLD = 0.5f

/** Whether [layout] is one of the deck layouts built on the Vinyl frame: a record, a tape or a speaker. */
internal fun isDeck(layout: NowPlayingLayout): Boolean =
    layout == NowPlayingLayout.VINYL || layout == NowPlayingLayout.CASSETTE || layout == NowPlayingLayout.SPEAKER

/** Deck layouts that stay put on a swipe and play their own song change instead of sliding. */
internal fun deckHoldsStill(layout: NowPlayingLayout): Boolean =
    layout == NowPlayingLayout.CASSETTE || layout == NowPlayingLayout.SPEAKER

/** Where on the seek arc [progress] (0 to 1) sits, in degrees clockwise from 12 o'clock. */
internal fun speakerProgressToAngle(progress: Float): Float =
    SPEAKER_ARC_START + progress.coerceIn(0f, 1f) * (SPEAKER_ARC_END - SPEAKER_ARC_START)

/** The progress (0 to 1) at [angle] degrees clockwise from 12 o'clock, held to the ends of the arc. */
internal fun speakerAngleToProgress(angle: Float): Float {
    // Angles past the bottom of the arc, on the hidden left side, belong to its end; the rest to its start.
    val a = if (angle < -90f) angle + 360f else angle
    return ((a - SPEAKER_ARC_START) / (SPEAKER_ARC_END - SPEAKER_ARC_START)).coerceIn(0f, 1f)
}

/** The bass the cone follows: the loudest of the lowest spectrum bands. */
internal fun speakerBass(bands: FloatArray): Float {
    var bass = 0f
    for (i in 0 until minOf(4, bands.size)) if (bands[i] > bass) bass = bands[i]
    return (bass * 1.15f).coerceIn(0f, 1f)
}

/** A steady beat for when the music's bass cannot be heard: a sharp push then a slow return, [seconds] in. */
internal fun speakerFallbackPulse(seconds: Float): Float {
    val period = 60f / SPEAKER_FALLBACK_BPM
    val phase = (seconds % period) / period
    val envelope = if (phase < 0.08f) phase / 0.08f else exp(-(phase - 0.08f) * 6f)
    return (envelope * SPEAKER_FALLBACK_PEAK).coerceIn(0f, SPEAKER_FALLBACK_PEAK)
}

private fun easeInOut(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/**
 * The beats of the Speaker layout's song change at [t] (0 to 1): the cone powers down and its rings dim, the old
 * cover shrinks into the cap, the new one grows out of it with a little overshoot, then one strong push lands.
 */
internal class SpeakerSwap(t: Float) {
    private val time = t.coerceIn(0f, 1f)

    /** How much of the music's movement still reaches the cone. */
    val powerDown: Float = if (time >= LANDS) 1f else 1f - easeInOut(time / DIMMED)

    /** How bright the rings and the seek arc are. */
    val glow: Float = when {
        time < DIMMED -> 1f - 0.6f * easeInOut(time / DIMMED)
        time < LANDS -> 0.4f
        else -> 0.4f + 0.6f * easeInOut((time - LANDS) / (1f - LANDS))
    }

    /** The old cover's size in the cap. */
    val coverOut: Float = 1f - easeInOut((time - OUT_FROM) / (OUT_TO - OUT_FROM))

    /** The new cover's size in the cap, overshooting a little before it settles. */
    val coverIn: Float = run {
        val u = (time - IN_FROM) / (LANDS - IN_FROM)
        when {
            u <= 0f -> 0f
            u >= 1f -> 1f
            else -> {
                // A back-out curve: up to about 1.06 and back to 1.
                val s = 1.2f
                val v = u - 1f
                1f + (s + 1f) * v * v * v + s * v * v
            }
        }
    }

    /** The thump: a push of the cone as the new cover lands, ringing out. */
    val thump: Float = if (time < LANDS) 0f else {
        val v = (time - LANDS) / (1f - LANDS)
        exp(-3f * v) * cos(v * PI.toFloat() * 2.2f)
    }

    companion object {
        const val DIMMED = 240f / SWAP_MS
        const val OUT_FROM = 120f / SWAP_MS
        const val OUT_TO = 380f / SWAP_MS
        const val IN_FROM = 340f / SWAP_MS
        const val LANDS = 600f / SWAP_MS
    }
}

/**
 * Pure layout of the Speaker layout's driver. It sits where the Vinyl record sits ([RecordGeometry]), so it crops
 * and sizes the same way, or in the middle of its box when [centered] (the appearance page's preview).
 */
internal class SpeakerGeometry(
    size: Size,
    mountTopInset: Int = 0,
    maxDiscBottom: Float? = null,
    landscape: Boolean = false,
    whole: Boolean = false,
    centered: Boolean = false,
) {
    val radius: Float
    val center: Offset

    init {
        if (centered) {
            radius = size.minDimension * 0.46f
            center = Offset(size.width / 2f, size.height / 2f)
        } else {
            val record = RecordGeometry(size, mountTopInset, maxDiscBottom, landscape, whole)
            radius = record.radius
            center = record.center
        }
    }

    val arcRadius get() = radius * SPEAKER_ARC_FRACTION
    val coneRadius get() = radius * SPEAKER_CONE_FRACTION
    val capRadius get() = radius * SPEAKER_CAP_FRACTION

    /** The point [distance] from the centre at [angle] degrees clockwise from 12 o'clock. */
    fun pointAt(angle: Float, distance: Float): Offset {
        val rad = angle / 180f * PI.toFloat()
        return Offset(center.x + sin(rad) * distance, center.y - cos(rad) * distance)
    }

    fun knob(progress: Float): Offset = pointAt(speakerProgressToAngle(progress), arcRadius)

    /** The angle of [point] in degrees clockwise from 12 o'clock, from -180 to 180. */
    fun angleOf(point: Offset): Float =
        atan2(point.x - center.x, -(point.y - center.y)) * 180f / PI.toFloat()

    fun progressAt(point: Offset): Float = speakerAngleToProgress(angleOf(point))

    /** Whether [point] is on the seek arc, within [tolerance] of it. */
    fun onArc(point: Offset, tolerance: Float): Boolean {
        val d = point - center
        val distance = sqrt(d.x * d.x + d.y * d.y)
        if (abs(distance - arcRadius) > tolerance) return false
        val angle = angleOf(point)
        return angle >= SPEAKER_ARC_START - 12f && angle <= SPEAKER_ARC_END + 12f
    }
}

/** The colours of the speaker's parts. */
internal class SpeakerColors(
    val frameLight: Color,
    val frameDark: Color,
    val surround: Color,
    val cone: Color,
    val coneDeep: Color,
    val screw: Color,
)

internal fun speakerColors(appearance: SpeakerAppearance, palette: Color): SpeakerColors {
    val usablePalette = palette.takeUnless { it == Color.Unspecified || it == Color.White } ?: Color(0xFF5E5F70)
    val tone = when (appearance.colorMode) {
        SpeakerColorMode.GRAPHITE -> Color(0xFF5E5F70)
        SpeakerColorMode.ALBUM -> lerp(Color(0xFF3A3B48), usablePalette, 0.6f)
        SpeakerColorMode.CUSTOM -> Color(appearance.customColor)
    }
    val cone = when (appearance.finish) {
        SpeakerConeFinish.ALUMINUM -> lerp(Color(0xFFA9ABB6), tone, 0.35f)
        SpeakerConeFinish.WOVEN -> lerp(Color(0xFF3C3D48), tone, 0.55f)
        SpeakerConeFinish.PAPER -> tone
    }
    return SpeakerColors(
        frameLight = lerp(Color(0xFF3B3C4A), tone, 0.22f),
        frameDark = lerp(Color(0xFF1C1D25), tone, 0.10f),
        surround = lerp(Color(0xFF17181F), tone, 0.10f),
        cone = cone,
        coneDeep = lerp(cone, Color(0xFF15161C), 0.45f),
        screw = Color(0xFF8E909C),
    )
}

/** Remembers the last seated speaker's cover, so the next song's speaker can swap it out of the cap. */
private object SpeakerDeckMemory {
    var trackKey: String? = null
    var artwork: Any? = null
}

/** Shared by the speaker and its seek arc: how bright the rings are, dimmed through a song change. */
internal object SpeakerStage {
    val glow = mutableFloatStateOf(1f)
}

/** Up to three rings of air pushed out from the cap on strong beats. */
private class SpeakerRipples {
    val start = LongArray(3)
    val strength = FloatArray(3)
    private var next = 0

    fun emit(now: Long, power: Float) {
        start[next] = now
        strength[next] = power.coerceIn(0f, 1f)
        next = (next + 1) % start.size
    }

    fun alive(now: Long): Boolean = start.indices.any { start[it] != 0L && now - start[it] < RIPPLE_NS }
}

/** Lets what lies under this show through it, fading it out toward its round edge. */
private fun Modifier.speakerPrint(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithCache {
        val mask = Brush.radialGradient(
            0f to Color.Black, 0.86f to Color.Black, 0.95f to Color.Black.copy(alpha = 0.55f), 1f to Color.Transparent,
            center = Offset(size.width / 2f, size.height / 2f), radius = size.minDimension / 2f,
        )
        onDrawWithContent {
            drawContent()
            drawRect(mask, blendMode = BlendMode.DstIn)
        }
    }

/** The frame, gasket, screws and rubber surround: everything of the speaker that does not move. */
private fun DrawScope.drawSpeakerFrame(g: SpeakerGeometry, colors: SpeakerColors, shadow: Boolean) {
    val r = g.radius
    val c = g.center
    if (shadow) {
        drawCircle(
            Brush.radialGradient(
                0.70f to Color.Black.copy(alpha = 0.55f), 0.88f to Color.Black.copy(alpha = 0.22f), 1f to Color.Transparent,
                center = c + Offset(r * 0.06f, r * 0.24f), radius = r * 1.22f,
            ),
            r * 1.22f, c + Offset(r * 0.06f, r * 0.24f),
        )
    }
    drawCircle(
        Brush.linearGradient(listOf(colors.frameLight, colors.frameDark), c - Offset(r, r), c + Offset(r, r)),
        r, c,
    )
    drawCircle(Color.White.copy(alpha = 0.06f), r * 0.995f, c, style = Stroke(r * 0.008f))
    // The slot between the frame and the surround.
    drawCircle(Color.Black.copy(alpha = 0.55f), r * SPEAKER_GASKET_FRACTION, c, style = Stroke(r * 0.022f))
    for (angle in SPEAKER_SCREWS) {
        val at = g.pointAt(angle, r * SPEAKER_SCREW_FRACTION)
        val sr = r * 0.022f
        drawCircle(
            Brush.radialGradient(listOf(Color.White.copy(alpha = 0.9f), colors.screw, Color(0xFF3A3B44)), at - Offset(sr * 0.4f, sr * 0.4f), sr * 1.4f),
            sr, at,
        )
        drawCircle(Color(0xFF22232A), sr * 0.42f, at)
    }
    // The rubber surround, lit from the top left.
    val surroundMid = (SPEAKER_SURROUND_OUTER + SPEAKER_CONE_FRACTION) / 2f * r
    val surroundWidth = (SPEAKER_SURROUND_OUTER - SPEAKER_CONE_FRACTION) * r
    drawCircle(colors.surround, surroundMid, c, style = Stroke(surroundWidth))
    drawCircle(
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, Color.Black.copy(alpha = 0.35f)),
            c - Offset(r, r), c + Offset(r, r),
        ),
        surroundMid, c, style = Stroke(surroundWidth * 0.62f),
    )
}

/** The cone at [c], [rc] across, with its ridges and finish. */
private fun DrawScope.drawSpeakerCone(
    c: Offset,
    rc: Float,
    colors: SpeakerColors,
    finish: SpeakerConeFinish,
    weave: Path?,
    ridgeAlpha: Float = 1f,
) {
    if (ridgeAlpha >= 1f) {
        drawCircle(
            Brush.radialGradient(
                0f to colors.coneDeep, SPEAKER_CAP_FRACTION / SPEAKER_CONE_FRACTION to colors.coneDeep, 1f to colors.cone,
                center = c, radius = rc,
            ),
            rc, c,
        )
    }
    val capR = rc * SPEAKER_CAP_FRACTION / SPEAKER_CONE_FRACTION
    val light = Brush.linearGradient(
        listOf(Color.Black.copy(alpha = 0.16f * ridgeAlpha), Color.White.copy(alpha = 0.10f * ridgeAlpha)),
        c - Offset(rc, rc), c + Offset(rc, rc),
    )
    val step = (rc - capR) / (SPEAKER_RIDGES + 1)
    for (i in 1..SPEAKER_RIDGES) {
        drawCircle(light, capR + step * i, c, style = Stroke(step * 0.42f))
    }
    when (finish) {
        SpeakerConeFinish.WOVEN -> if (weave != null) {
            val clip = Path().apply { addOval(Rect(c, rc)) }
            clipPath(clip) { drawPath(weave, Color.White.copy(alpha = 0.06f * ridgeAlpha), style = Stroke(1f)) }
        }
        SpeakerConeFinish.ALUMINUM -> drawCircle(
            Brush.sweepGradient(
                listOf(
                    Color.White.copy(alpha = 0.18f), Color.Transparent, Color.White.copy(alpha = 0.10f),
                    Color.Transparent, Color.White.copy(alpha = 0.18f),
                ),
                c,
            ),
            rc, c, alpha = ridgeAlpha,
        )
        SpeakerConeFinish.PAPER -> Unit
    }
    // The cone meets the surround in a soft shadow.
    drawCircle(
        Brush.radialGradient(0.9f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.35f), center = c, radius = rc),
        rc, c,
    )
}

private fun weavePath(size: Size, spacing: Float): Path = Path().apply {
    val span = size.width + size.height
    var d = -size.height
    while (d < span) {
        moveTo(d, 0f); lineTo(d + size.height, size.height)
        moveTo(d + size.height, 0f); lineTo(d, size.height)
        d += spacing
    }
}

/**
 * The Speaker layout's driver, drawn in place of [VinylDisc] with the same contract. While [spin] is on, the cone
 * pumps with the bass of what is playing (or a steady pulse when that can't be heard). When it becomes the
 * [current] speaker on a song change ([dropElevation] raised), it powers down, swaps the cover in its cap, and
 * lands the new song with a thump.
 */
@Composable
internal fun SpeakerDriver(
    artwork: Any?,
    trackKey: String,
    palette: Color,
    spin: Boolean,
    modifier: Modifier,
    labelPlacement: ((LayoutCoordinates, () -> Float) -> Unit)?,
    coverAlpha: () -> Float,
    mountTopInset: Int,
    maxDiscBottom: Float?,
    landscape: Boolean,
    dropElevation: () -> Float,
    whole: Boolean,
    current: Boolean,
    /** A look to show instead of the saved one (the appearance page's preview). */
    appearance: SpeakerAppearance? = null,
    /** Centre the speaker in its box (the appearance page's preview). */
    centered: Boolean = false,
) {
    val savedLook by PlayerSettings.speakerAppearance.collectAsStateWithLifecycle()
    val reduced by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    val look = appearance ?: savedLook
    val foreground = com.music.bitchord.ui.rememberIsForeground()
    val colors = remember(look, palette) { speakerColors(look, palette) }
    val beat = remember(trackKey) { mutableFloatStateOf(0f) }
    val ripples = remember(trackKey) { SpeakerRipples() }
    val rippleTick = remember(trackKey) { mutableLongStateOf(0L) }
    // The old song's cover, while this speaker swaps it out; decided when this one becomes the current speaker.
    val swapFrom = remember(trackKey, current) {
        val memory = SpeakerDeckMemory
        if (current && !reduced && memory.trackKey != null && memory.trackKey != trackKey && dropElevation() > 0.3f) {
            SwapStart(memory.artwork)
        } else {
            null
        }
    }
    val swapT = remember(trackKey, current) { mutableFloatStateOf(if (swapFrom != null) 0f else 1f) }
    val swapping by remember(trackKey, current) { derivedStateOf { swapT.floatValue < 1f } }
    val latestSpin by rememberUpdatedState(spin)

    LaunchedEffect(trackKey, current, swapFrom) {
        if (swapFrom == null) return@LaunchedEffect
        // A song change can stall the first frames while the new track loads; start once frames flow again.
        var last = withFrameNanos { it }
        var smooth = 0
        while (smooth < 3) {
            val now = withFrameNanos { it }
            smooth = if (now - last < 50_000_000L) smooth + 1 else 0
            last = now
        }
        var t = 0f
        var thumped = false
        try {
            while (t < 1f) {
                val now = withFrameNanos { it }
                val stepMs = ((now - last) / 1_000_000f).coerceIn(0f, MAX_SWAP_STEP_MS)
                last = now
                t = (t + stepMs / SWAP_MS).coerceAtMost(1f)
                swapT.floatValue = t
                SpeakerStage.glow.floatValue = SpeakerSwap(t).glow
                if (!thumped && t >= SpeakerSwap.LANDS) {
                    thumped = true
                    ripples.emit(now, 1f)
                    rippleTick.longValue = now
                }
                if (ripples.alive(now)) rippleTick.longValue = now
            }
        } finally {
            swapT.floatValue = 1f
            SpeakerStage.glow.floatValue = 1f
        }
    }

    val motionAllowed = look.moveWithMusic && !reduced
    val listening = spin && motionAllowed && current && foreground
    if (listening) {
        DisposableEffect(Unit) {
            PlayerPlatform.host.setVisualizerActive(true)
            onDispose { PlayerPlatform.host.setVisualizerActive(false) }
        }
    }
    // Keyed on spin too, so a pause lets the cone settle and then stops the clock.
    LaunchedEffect(spin, motionAllowed, foreground, current, trackKey) {
        if (!foreground || !motionAllowed) {
            beat.floatValue = 0f
            return@LaunchedEffect
        }
        val bands = FloatArray(24)
        var previous = withInfiniteAnimationFrameNanos { it }
        var lastHeard = 0L
        var seconds = 0f
        var lastPull = 0f
        while (true) {
            val now = withInfiniteAnimationFrameNanos { it }
            val dt = ((now - previous) / 1e9f).coerceIn(0f, 0.05f)
            previous = now
            seconds += dt
            val playing = latestSpin
            val pull = if (!playing) 0f else {
                if (current && PlayerPlatform.host.readVisualizerSpectrum(bands)) lastHeard = now
                if (lastHeard != 0L && now - lastHeard < SPECTRUM_STALE_NS) speakerBass(bands) else speakerFallbackPulse(seconds)
            }
            val cur = beat.floatValue
            val k = 1f - exp(-dt * if (pull > cur) 30f else 9f)
            val next = cur + (pull - cur) * k
            beat.floatValue = if (next < 0.002f) 0f else next
            if (pull > RIPPLE_THRESHOLD && lastPull <= RIPPLE_THRESHOLD) ripples.emit(now, pull)
            lastPull = pull
            if (ripples.alive(now)) rippleTick.longValue = now
            if (!playing && beat.floatValue == 0f && !ripples.alive(now)) break
        }
    }

    if (current && !swapping) SideEffect {
        SpeakerDeckMemory.trackKey = trackKey
        SpeakerDeckMemory.artwork = artwork
    }

    val excursion: () -> Float = {
        val swap = SpeakerSwap(swapT.floatValue)
        beat.floatValue * swap.powerDown + swap.thump
    }
    val density = LocalDensity.current
    BoxWithConstraints(modifier) {
        val g = with(density) {
            SpeakerGeometry(Size(maxWidth.toPx(), maxHeight.toPx()), mountTopInset, maxDiscBottom, landscape, whole, centered)
        }
        Box(
            Modifier.fillMaxSize().drawWithCache {
                val frame = SpeakerGeometry(size, mountTopInset, maxDiscBottom, landscape, whole, centered)
                onDrawBehind {
                    if (frame.radius > 0f) drawSpeakerFrame(frame, colors, shadow = !centered)
                }
            },
        )
        Box(
            Modifier.fillMaxSize().drawWithCache {
                val frame = SpeakerGeometry(size, mountTopInset, maxDiscBottom, landscape, whole, centered)
                onDrawBehind {
                    if (frame.radius <= 0f) return@onDrawBehind
                    // The surround's highlight brightens as the cone pushes out.
                    val glow = SpeakerStage.glow.floatValue.takeIf { current } ?: 1f
                    val push = excursion().coerceIn(-1f, 1f)
                    val mid = (SPEAKER_SURROUND_OUTER + SPEAKER_CONE_FRACTION) / 2f * frame.radius
                    drawCircle(
                        Color.White.copy(alpha = (0.03f + 0.07f * push.coerceAtLeast(0f)) * glow),
                        mid, frame.center, style = Stroke((SPEAKER_SURROUND_OUTER - SPEAKER_CONE_FRACTION) * frame.radius * 0.3f),
                    )
                }
            },
        )
        if (g.radius > 0f) {
            val coneR = with(density) { g.coneRadius.toDp() }
            val capR = with(density) { g.capRadius.toDp() }
            val coneLeft = with(density) { (g.center.x - g.coneRadius).toDp() }
            val coneTop = with(density) { (g.center.y - g.coneRadius).toDp() }
            Box(
                Modifier
                    .offset(x = coneLeft, y = coneTop)
                    .wrapContentSize(Alignment.TopStart, unbounded = true)
                    .requiredSize(coneR * 2)
                    .graphicsLayer {
                        val s = 1f + CONE_TRAVEL * excursion()
                        scaleX = s
                        scaleY = s
                    },
            ) {
                val wholeCone = look.cover == SpeakerCover.WHOLE_CONE
                Box(
                    Modifier.fillMaxSize().drawWithCache {
                        val weave = if (look.finish == SpeakerConeFinish.WOVEN) weavePath(size, 4.dp.toPx()) else null
                        val c = Offset(size.width / 2f, size.height / 2f)
                        onDrawBehind { if (!wholeCone) drawSpeakerCone(c, size.minDimension / 2f, colors, look.finish, weave) }
                    },
                )
                val coverSize = if (wholeCone) coneR * 2 else capR * 2
                // The old cover, shrinking into the cap through a song change.
                if (swapping && swapFrom != null) {
                    Box(
                        Modifier.align(Alignment.Center).requiredSize(coverSize).graphicsLayer {
                            val out = SpeakerSwap(swapT.floatValue).coverOut
                            scaleX = out
                            scaleY = out
                            alpha = out
                        }.clip(CircleShape).then(if (wholeCone) Modifier.speakerPrint() else Modifier),
                    ) { LayoutArtwork(swapFrom.artwork, Modifier.fillMaxSize()) }
                }
                Box(
                    Modifier.align(Alignment.Center).requiredSize(coverSize)
                        .then(
                            if (labelPlacement == null) Modifier else Modifier.onGloballyPositioned { labelPlacement(it, FlatCap) },
                        )
                        .graphicsLayer {
                            val grow = SpeakerSwap(swapT.floatValue).coverIn
                            scaleX = grow
                            scaleY = grow
                            alpha = coverAlpha()
                        }
                        .clip(CircleShape)
                        .then(if (wholeCone) Modifier.speakerPrint() else Modifier),
                ) { LayoutArtwork(artwork, Modifier.fillMaxSize()) }
                Box(
                    Modifier.fillMaxSize().drawWithCache {
                        val weave = if (wholeCone && look.finish == SpeakerConeFinish.WOVEN) weavePath(size, 4.dp.toPx()) else null
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val rc = size.minDimension / 2f
                        val cap = rc * SPEAKER_CAP_FRACTION / SPEAKER_CONE_FRACTION
                        val gloss = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                            c - Offset(cap * 0.45f, cap * 0.5f), cap * 0.9f,
                        )
                        val dome = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.10f), Color.Black.copy(alpha = 0.30f)), c - Offset(cap * 0.3f, cap * 0.3f), cap * 1.3f,
                        )
                        onDrawBehind {
                            // Over a whole-cone cover, the ridges show through a little and the cap is a plain dome.
                            if (wholeCone) {
                                drawSpeakerCone(c, rc, colors, look.finish, weave, ridgeAlpha = 0.35f)
                                drawCircle(dome, cap, c)
                            }
                            drawCircle(Color.Black.copy(alpha = 0.55f), cap, c, style = Stroke(rc * 0.018f))
                            drawCircle(gloss, cap, c)
                            val now = rippleTick.longValue
                            if (now == 0L) return@onDrawBehind
                            for (i in ripples.start.indices) {
                                val start = ripples.start[i]
                                if (start == 0L) continue
                                val age = (now - start).toFloat() / RIPPLE_NS
                                if (age < 0f || age >= 1f) continue
                                drawCircle(
                                    Color.White.copy(alpha = 0.22f * ripples.strength[i] * (1f - age)),
                                    cap + (rc - cap) * age, c, style = Stroke(2.dp.toPx() * (1f - age * 0.5f)),
                                )
                            }
                        }
                    },
                )
            }
        }
    }
}

private class SwapStart(val artwork: Any?)

// The cap does not turn, so the cover flying to the mini player leaves it upright.
private val FlatCap: () -> Float = { 0f }

/** A small speaker in [appearance]'s colours and finish, for the appearance page's finish tiles. */
@Composable
internal fun SpeakerFinishSwatch(appearance: SpeakerAppearance, palette: Color, modifier: Modifier) {
    val colors = remember(appearance, palette) { speakerColors(appearance, palette) }
    Box(
        modifier.drawWithCache {
            val g = SpeakerGeometry(size, centered = true)
            val weave = if (appearance.finish == SpeakerConeFinish.WOVEN) weavePath(size, 2.dp.toPx()) else null
            onDrawBehind {
                drawSpeakerFrame(g, colors, shadow = false)
                drawSpeakerCone(g.center, g.coneRadius, colors, appearance.finish, weave)
                drawCircle(Color(0xFF1A1B22), g.capRadius, g.center)
            }
        },
    )
}

/**
 * The Speaker layout's seek arc, drawn in place of the tonearm: a track round the frame with the song's progress
 * and a knob. Dragging along it seeks; the time shows beside its end.
 */
@Composable
internal fun SpeakerScrubber(
    shown: () -> Float,
    onScrub: ((Float) -> Unit)?,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    onSeeking: (Boolean) -> Unit,
    reduced: Boolean,
    modifier: Modifier,
    durationMs: Long,
    mountTopInset: Int,
    maxDiscBottom: Float?,
    landscape: Boolean,
    recordLanded: Boolean,
    onNeedleSeated: (Boolean) -> Unit,
    whole: Boolean,
) {
    val reportSeated by rememberUpdatedState(onNeedleSeated)
    LaunchedEffect(recordLanded, reduced) { reportSeated(recordLanded || reduced) }
    var seeking by remember { mutableStateOf(false) }
    val knobGrow by animateFloatAsState(
        if (seeking) 1f else 0f,
        animationSpec = if (reduced) snap() else tween(180),
        label = "speakerKnob",
    )
    val accent = LocalPlayerAccent.current
    val arcColor = remember(accent) { lerp(lerp(Color(0xFFC9C6F2), accent, 0.35f), Color.White, 0.2f) }
    val measurer = rememberTextMeasurer()
    val timeStyle = MaterialTheme.typography.labelLarge.copy(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        shadow = Shadow(Color.Black.copy(alpha = 0.6f), blurRadius = 6f),
    )
    val gesture = Modifier.seekArtwork(
        shown, onScrub, onFinish, onCancel, claimDown = true,
        accepts = { bounds, down, tolerance, _ ->
            SpeakerGeometry(bounds, mountTopInset, maxDiscBottom, landscape, whole).onArc(down, tolerance * 1.25f)
        },
        along = { _, _, _ -> true },
        fraction = { bounds, _, current, _ ->
            SpeakerGeometry(bounds, mountTopInset, maxDiscBottom, landscape, whole).progressAt(current)
        },
        onDragging = { seeking = it; onSeeking(it) },
    )
    Box(
        modifier.then(gesture).drawBehind {
            val g = SpeakerGeometry(size, mountTopInset, maxDiscBottom, landscape, whole)
            if (g.radius <= 0f) return@drawBehind
            val glow = SpeakerStage.glow.floatValue
            val r = g.arcRadius
            val topLeft = g.center - Offset(r, r)
            val box = Size(r * 2f, r * 2f)
            val start = SPEAKER_ARC_START - 90f
            val sweep = SPEAKER_ARC_END - SPEAKER_ARC_START
            drawArc(
                Color.Black.copy(alpha = 0.5f), start, sweep, useCenter = false, topLeft = topLeft, size = box,
                style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round),
            )
            val progress = shown().coerceIn(0f, 1f)
            if (progress > 0f) {
                drawArc(
                    arcColor.copy(alpha = 0.25f * glow), start, sweep * progress, useCenter = false, topLeft = topLeft,
                    size = box, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    arcColor.copy(alpha = glow.coerceAtLeast(0.5f)), start, sweep * progress, useCenter = false,
                    topLeft = topLeft, size = box, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            val knob = g.knob(progress)
            drawCircle(Color.Black.copy(alpha = 0.35f), (7.dp + 3.dp * knobGrow).toPx(), knob + Offset(0f, 1.dp.toPx()))
            drawCircle(lerp(arcColor, Color.White, 0.5f), (6.dp + 3.dp * knobGrow).toPx(), knob)
            if (durationMs > 0L) {
                val end = g.pointAt(SPEAKER_ARC_END, r)
                val left = end.x + 14.dp.toPx()
                val room = size.width - left - 8.dp.toPx()
                val elapsed = formatTime((durationMs * progress).toLong())
                // Where both times don't fit beside the arc (a narrow pane, large text, long songs), show only the elapsed one.
                val label = measurer.measure("$elapsed / ${formatTime(durationMs)}", timeStyle)
                    .takeIf { it.size.width <= room } ?: measurer.measure(elapsed, timeStyle)
                val pad = Offset(8.dp.toPx(), 3.dp.toPx())
                val at = Offset(
                    left.coerceAtMost(size.width - label.size.width - pad.x - 4.dp.toPx()),
                    (end.y - label.size.height / 2f).coerceIn(pad.y, (size.height - label.size.height - pad.y).coerceAtLeast(pad.y)),
                )
                // Over a light cone or colour, the time sits on a dark pill so it stays readable.
                val pill = Size(label.size.width + pad.x * 2f, label.size.height + pad.y * 2f)
                drawRoundRect(
                    Color.Black.copy(alpha = 0.42f), at - pad, pill,
                    androidx.compose.ui.geometry.CornerRadius(pill.height / 2f),
                )
                drawText(label, Color.White.copy(alpha = 0.9f), topLeft = at)
            }
        },
    )
}
