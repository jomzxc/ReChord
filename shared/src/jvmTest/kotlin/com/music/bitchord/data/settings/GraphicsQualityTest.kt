package com.music.bitchord.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GraphicsQualityTest {
    @Test
    fun everyPresetIsRecognisedFromItsEffects() {
        for (preset in GraphicsQuality.presets(glassSupported = true)) {
            assertEquals(preset, preset.effects!!.quality(glassSupported = true))
        }
        for (preset in GraphicsQuality.presets(glassSupported = false)) {
            assertEquals(preset, preset.effects!!.quality(glassSupported = false))
        }
    }

    @Test
    fun highIsTheDefaultLook() {
        assertEquals(GraphicsQuality.HIGH, GraphicsEffects().quality(glassSupported = true))
        assertEquals(GraphicsQuality.HIGH, GraphicsEffects().quality(glassSupported = false))
    }

    @Test
    fun changingAnyOneEffectOfHighIsCustom() {
        val high = GraphicsEffects()
        val changed = listOf(
            high.copy(shadows = false),
            high.copy(blur = false),
            high.copy(lyricsBlur = false),
            high.copy(colorBlending = false),
            high.copy(animatedCovers = false),
            high.copy(detailedTextures = false),
            high.copy(motionFrameRate = MotionFrameRate.FPS_60),
            high.copy(motionFrameRate = MotionFrameRate.FPS_30),
            high.copy(liquidGlass = true),
        )
        for (effects in changed) {
            assertEquals("$effects", GraphicsQuality.CUSTOM, effects.quality(glassSupported = true))
        }
    }

    @Test
    fun whatThePhoneCannotShowDoesNotCount() {
        val ultra = GraphicsQuality.ULTRA.effects!!
        assertEquals(GraphicsQuality.HIGH, ultra.quality(glassSupported = false))
        assertEquals(
            "Progressive Blur does nothing without Liquid Glass",
            GraphicsQuality.HIGH, GraphicsEffects(progressiveBlur = true).quality(glassSupported = true),
        )
    }

    @Test
    fun animatedCoversDoNotCountOffline() {
        val without = GraphicsEffects(animatedCovers = false)
        assertEquals(GraphicsQuality.CUSTOM, without.quality(glassSupported = true))
        assertEquals(GraphicsQuality.HIGH, without.quality(glassSupported = true, online = false))
        for (preset in GraphicsQuality.presets(glassSupported = true)) {
            assertEquals(preset, preset.effects!!.quality(glassSupported = true, online = false))
        }
    }

    @Test
    fun ultraIsOnlyOfferedWhereItCanBeDrawn() {
        assertTrue(GraphicsQuality.ULTRA in GraphicsQuality.presets(glassSupported = true))
        assertFalse(GraphicsQuality.ULTRA in GraphicsQuality.presets(glassSupported = false))
        assertFalse(GraphicsQuality.CUSTOM in GraphicsQuality.presets(glassSupported = true))
    }
}
