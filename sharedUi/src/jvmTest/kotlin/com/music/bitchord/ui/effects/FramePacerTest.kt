package com.music.bitchord.ui.effects

import kotlin.math.abs
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FramePacerTest {
    /** Frames drawn in ten seconds on a display of [hz], each up to a millisecond off its time. */
    private fun drawn(maxFps: Int, hz: Int, seconds: Int = 10): Int {
        val pacer = FramePacer(maxFps)
        val random = Random(hz * 31 + maxFps)
        return (0 until hz * seconds).count { frame ->
            pacer.due(1_000_000_000L * frame / hz + random.nextLong(-1_000_000L, 1_000_000L))
        }
    }

    @Test
    fun theLimitHoldsOnEveryDisplay() {
        for (hz in listOf(60, 90, 120, 144)) {
            for (fps in listOf(30, 60)) {
                val rate = drawn(fps, hz) / 10f
                assertTrue("$fps on $hz Hz drew $rate", abs(rate - fps) <= fps * 0.03f)
            }
        }
    }

    @Test
    fun aSlowerDisplayDrawsEveryFrame() {
        assertEquals(480, drawn(maxFps = 60, hz = 48))
    }

    @Test
    fun noLimitDrawsEveryFrame() {
        assertEquals(1200, drawn(maxFps = 0, hz = 120))
    }

    @Test
    fun aPauseIsNotCaughtUpWithABurst() {
        val pacer = FramePacer(30)
        val frame = 1_000_000_000L / 120
        repeat(120) { pacer.due(it * frame) }
        val resumed = 5_000_000_000L
        assertEquals(30, (0 until 120).count { pacer.due(resumed + it * frame) })
    }
}
