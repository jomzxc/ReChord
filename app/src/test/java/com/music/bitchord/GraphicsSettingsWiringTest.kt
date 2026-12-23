package com.music.bitchord

import android.content.ContextWrapper
import android.content.SharedPreferences
import com.music.bitchord.auth.AuthStore
import com.music.bitchord.auth.EncryptedPrefs
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.GraphicsEffects
import com.music.bitchord.data.settings.GraphicsQuality
import com.music.bitchord.data.settings.MotionFrameRate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GraphicsSettingsWiringTest {
    private val prefsField = AppSettings::class.java.getDeclaredField("prefs").apply { isAccessible = true }
    private val authField = AppSettings::class.java.getDeclaredField("authStore").apply { isAccessible = true }
    private var previousPrefs: Any? = null
    private var previousAuth: Any? = null
    private lateinit var prefs: MemoryPrefs

    @Before
    fun useFreshPrefs() {
        previousPrefs = prefsField.get(AppSettings)
        previousAuth = authField.get(AppSettings)
        // Reading the settings back also asks the login store for its secrets: give it an empty one.
        authField.set(AppSettings, emptyAuthStore())
        prefs = MemoryPrefs()
        prefsField.set(AppSettings, prefs)
        AppSettings.reload()
    }

    @After
    fun restorePrefs() {
        prefsField.set(AppSettings, MemoryPrefs())
        AppSettings.reload()
        prefsField.set(AppSettings, previousPrefs)
        authField.set(AppSettings, previousAuth)
    }

    @Suppress("UNCHECKED_CAST")
    private fun emptyAuthStore(): AuthStore {
        val name = "bitchord_auth"
        val opened = EncryptedPrefs::class.java.getDeclaredField("opened").apply { isAccessible = true }
            .get(EncryptedPrefs) as HashMap<String, SharedPreferences>
        val previous = opened.put(name, MemoryPrefs())
        try {
            return AuthStore(ContextWrapper(null))
        } finally {
            if (previous == null) opened.remove(name) else opened[name] = previous
        }
    }

    private fun current() = GraphicsEffects(
        shadows = AppSettings.graphicsShadows.value,
        blur = !AppSettings.reduceDynamicBlur.value,
        lyricsBlur = AppSettings.lyricsBlur.value,
        colorBlending = !AppSettings.disableBlendEffects.value,
        animatedCovers = AppSettings.animatedCanvas.value,
        detailedTextures = AppSettings.detailedTextures.value,
        motionFrameRate = AppSettings.motionFrameRate.value,
        liquidGlass = AppSettings.liquidGlass.value,
        progressiveBlur = AppSettings.progressiveBlur.value,
    )

    @Test
    fun `nothing saved is the high preset`() {
        assertEquals(GraphicsQuality.HIGH, current().quality(glassSupported = true))
    }

    @Test
    fun `every preset survives a restart`() {
        for (preset in GraphicsQuality.presets(glassSupported = true)) {
            AppSettings.applyGraphicsEffects(preset.effects!!)
            assertEquals(preset.effects, current())
            AppSettings.reload()
            assertEquals("$preset after a restart", preset.effects, current())
        }
    }

    @Test
    fun `a backup carries the effects to another phone`() {
        AppSettings.applyGraphicsEffects(GraphicsQuality.LOW.effects!!)
        val backup = AppSettings.exportPrefs()

        prefsField.set(AppSettings, MemoryPrefs())
        AppSettings.reload()
        assertEquals(GraphicsQuality.HIGH, current().quality(glassSupported = true))

        AppSettings.importPrefs(backup)
        assertEquals(GraphicsQuality.LOW, current().quality(glassSupported = true))
    }

    @Test
    fun `low turns high performance mode off and leaves reduce animation alone`() {
        AppSettings.setHighPerformanceMode(true)
        AppSettings.applyGraphicsEffects(GraphicsQuality.LOW.effects!!)
        assertFalse(AppSettings.highPerformanceMode.value)
        AppSettings.reload()
        assertFalse(AppSettings.highPerformanceMode.value)
        assertTrue(AppSettings.reduceDynamicBlur.value)

        AppSettings.setReduceAnimation(true)
        AppSettings.applyGraphicsEffects(GraphicsQuality.HIGH.effects!!)
        assertTrue(AppSettings.reduceAnimation.value)
    }

    @Test
    fun `an unknown saved frame rate falls back to the display's own`() {
        prefs.edit().putString("motion_frame_rate", "FPS_9000").apply()
        AppSettings.reload()
        assertEquals(MotionFrameRate.DISPLAY, AppSettings.motionFrameRate.value)
    }
}
