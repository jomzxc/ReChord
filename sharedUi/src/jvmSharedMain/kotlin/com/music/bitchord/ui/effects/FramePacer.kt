package com.music.bitchord.ui.effects

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private const val SECOND_NS = 1_000_000_000L

/** How early a frame may come and still count: displays are never exactly on time. */
private const val EARLY_NS = 2_000_000L

/**
 * Thins a continuous animation out to at most [maxFps] frames a second (0 for no limit). Only what the animation
 * writes makes the screen draw again, so a frame it skips costs next to nothing.
 *
 * Each frame is due a fixed time after the last one was *due*, not after it was drawn. 60 on a 90 Hz display then
 * draws two frames of every three; counting from the last drawn one would leave every other frame, or 45.
 */
class FramePacer(maxFps: Int) {
    private val interval: Long = if (maxFps <= 0) 0L else SECOND_NS / maxFps
    private var due = Long.MIN_VALUE

    /** Whether to draw the frame at [now]. Call it once a frame. */
    fun due(now: Long): Boolean {
        if (interval == 0L) return true
        if (due != Long.MIN_VALUE && now < due - EARLY_NS) return false
        // After a pause there is nothing to catch up on: carry on from this frame.
        due = if (due == Long.MIN_VALUE || now - due > interval) now + interval else due + interval
        return true
    }

    /** Waits for the next frame to draw, and returns its time. */
    suspend fun awaitFrame(): Long {
        while (true) {
            val now = withInfiniteAnimationFrameNanos { it }
            if (due(now)) return now
        }
    }
}

/** A pacer for the frame rate chosen under Graphics quality, and never above [limit] where one is given. */
@Composable
fun rememberFramePacer(limit: Int = 0): FramePacer {
    val chosen = LocalGraphicsEffects.current.motionFrameRate.maxFps
    val maxFps = if (chosen <= 0 || limit in 1 until chosen) limit else chosen
    return remember(maxFps) { FramePacer(maxFps) }
}
