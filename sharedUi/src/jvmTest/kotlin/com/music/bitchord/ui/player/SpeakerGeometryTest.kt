package com.music.bitchord.ui.player

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.music.bitchord.data.settings.NowPlayingLayout
import com.music.bitchord.data.settings.SpeakerAppearance
import com.music.bitchord.data.settings.SpeakerColorMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeakerGeometryTest {

    @Test
    fun theArcMapsProgressBothWays() {
        for (step in 0..20) {
            val p = step / 20f
            assertEquals(p, speakerAngleToProgress(speakerProgressToAngle(p)), 0.0001f)
        }
        val g = SpeakerGeometry(Size(393f, 600f))
        for (step in 0..10) {
            val p = step / 10f
            assertEquals(p, g.progressAt(g.knob(p)), 0.001f)
            assertTrue("The knob is on the arc", g.onArc(g.knob(p), 1f))
        }
    }

    @Test
    fun touchesOffTheArcHoldToItsEnds() {
        assertEquals(0f, speakerAngleToProgress(0f), 0f)
        assertEquals(0f, speakerAngleToProgress(-60f), 0f)
        assertEquals(1f, speakerAngleToProgress(179f), 0f)
        assertEquals("Past the bottom, on the hidden side", 1f, speakerAngleToProgress(-150f), 0f)
    }

    @Test
    fun theArcStaysOnTheVisibleSide() {
        val g = SpeakerGeometry(Size(393f, 600f), maxDiscBottom = 520f)
        for (step in 0..10) {
            val knob = g.knob(step / 10f)
            assertTrue("Right of the centre", knob.x > g.center.x)
            assertTrue("Inside the screen", knob.x in 0f..393f)
        }
        val far = g.knob(0.5f)
        assertFalse("Far from the arc", g.onArc(g.center, 23f))
        assertTrue(g.onArc(far, 23f))
    }

    @Test
    fun theSongChangePowersDownThenThumps() {
        var lastOut = 1f
        for (step in 0..100) {
            val swap = SpeakerSwap(step / 100f)
            assertTrue("The old cover only shrinks", swap.coverOut <= lastOut + 1e-6f)
            lastOut = swap.coverOut
            assertTrue(swap.glow in 0.39f..1f)
            assertTrue("A little overshoot at most", swap.coverIn in 0f..1.08f)
        }
        assertEquals(1f, SpeakerSwap(0.76f).coverIn, 0.0001f)
        assertEquals(0f, SpeakerSwap(SpeakerSwap.LANDS - 0.01f).thump, 0f)
        assertEquals(1f, SpeakerSwap(SpeakerSwap.LANDS).thump, 0.0001f)
        val seated = SpeakerSwap(1f)
        assertEquals(0f, seated.coverOut, 0.0001f)
        assertEquals(1f, seated.coverIn, 0.0001f)
        assertEquals(1f, seated.glow, 0.0001f)
        assertEquals(1f, seated.powerDown, 0f)
        assertTrue(kotlin.math.abs(seated.thump) < 0.06f)
        assertEquals("Fully powered down before the swap", 0f, SpeakerSwap(0.35f).powerDown, 0.0001f)
    }

    @Test
    fun theFallbackPulseBeatsSteadily() {
        val period = 60f / SPEAKER_FALLBACK_BPM
        var peaks = 0
        var previous = speakerFallbackPulse(0f)
        var rising = true
        var t = 0.001f
        while (t < period * 4f) {
            val v = speakerFallbackPulse(t)
            assertTrue(v in 0f..SPEAKER_FALLBACK_PEAK)
            if (rising && v < previous) { peaks++; rising = false }
            if (v > previous) rising = true
            previous = v
            t += 0.002f
        }
        assertEquals(4, peaks)
    }

    @Test
    fun theBassIsTheLoudestLowBand() {
        val bands = FloatArray(24)
        bands[2] = 0.5f
        bands[10] = 1f
        assertEquals(0.575f, speakerBass(bands), 0.0001f)
        bands[0] = 1f
        assertEquals(1f, speakerBass(bands), 0f)
    }

    @Test
    fun speakerColoursFollowTheChoice() {
        val graphite = speakerColors(SpeakerAppearance(), Color.Red)
        val album = speakerColors(SpeakerAppearance(colorMode = SpeakerColorMode.ALBUM), Color.Red)
        assertNotEquals(graphite.cone, album.cone)
        assertEquals(graphite.cone, speakerColors(SpeakerAppearance(), Color.Blue).cone)
    }

    @Test
    fun theSpeakerIsADeckThatHoldsStill() {
        assertTrue(isDeck(NowPlayingLayout.SPEAKER))
        assertTrue(isDeck(NowPlayingLayout.VINYL))
        assertTrue(isDeck(NowPlayingLayout.CASSETTE))
        assertFalse(isDeck(NowPlayingLayout.POSTER))
        assertFalse(isDeck(NowPlayingLayout.DEFAULT))
        assertTrue(deckHoldsStill(NowPlayingLayout.SPEAKER))
        assertTrue(deckHoldsStill(NowPlayingLayout.CASSETTE))
        assertFalse(deckHoldsStill(NowPlayingLayout.VINYL))
        assertTrue("Plays while play is pressed", deckTurns(NowPlayingLayout.SPEAKER, wantsPlayback = true, isPlaying = false))
    }
}
