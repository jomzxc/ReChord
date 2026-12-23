package com.music.bitchord

import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.NowPlayingLayout
import com.music.bitchord.data.settings.PlayerTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutSettingsWiringTest {

    @Test
    fun `applyNowPlayingLayoutSettings updates effectiveSpotifyCanvasAutoHide live`() {
        val prefsField = AppSettings::class.java.getDeclaredField("prefs").apply { isAccessible = true }
        val prevPrefs = runCatching { prefsField.get(AppSettings) }.getOrNull()
        val prevLayout = AppSettings.nowPlayingLayout.value
        val prevAutoHide = AppSettings.spotifyCanvasAutoHide.value
        val prevEffective = AppSettings.effectiveSpotifyCanvasAutoHide.value
        val prevDisable = AppSettings.disableSpotifyCanvas.value
        val prevFullBleed = AppSettings.fullBleedArtwork.value
        val prevTheme = AppSettings.playerTheme.value
        val prevCellular = AppSettings.canvasOverCellular.value
        try {
            prefsField.set(AppSettings, MemoryPrefs())
            AppSettings.disableSpotifyCanvas.value = false

            AppSettings.applyNowPlayingLayoutSettings(
                layout = NowPlayingLayout.DEFAULT,
                defaultHideVolume = false,
                vinylHideVolume = false,
                posterHideVolume = false,
                fullBleed = true,
                theme = PlayerTheme.DEFAULT,
                coverOverCellular = false,
                canvasAutoHide = false,
            )
            assertFalse(AppSettings.spotifyCanvasAutoHide.value)
            assertFalse(AppSettings.effectiveSpotifyCanvasAutoHide.value)

            AppSettings.applyNowPlayingLayoutSettings(
                layout = NowPlayingLayout.DEFAULT,
                defaultHideVolume = false,
                vinylHideVolume = false,
                posterHideVolume = false,
                fullBleed = true,
                theme = PlayerTheme.DEFAULT,
                coverOverCellular = false,
                canvasAutoHide = true,
            )
            assertTrue(AppSettings.spotifyCanvasAutoHide.value)
            assertTrue(AppSettings.effectiveSpotifyCanvasAutoHide.value)
        } finally {
            if (prevPrefs != null) prefsField.set(AppSettings, prevPrefs)
            AppSettings.nowPlayingLayout.value = prevLayout
            AppSettings.spotifyCanvasAutoHide.value = prevAutoHide
            AppSettings.effectiveSpotifyCanvasAutoHide.value = prevEffective
            AppSettings.disableSpotifyCanvas.value = prevDisable
            AppSettings.fullBleedArtwork.value = prevFullBleed
            AppSettings.playerTheme.value = prevTheme
            AppSettings.canvasOverCellular.value = prevCellular
        }
    }

    @Test
    fun `tape deck volume preference persists independently of vinyl and speaker`() {
        val prefsField = AppSettings::class.java.getDeclaredField("prefs").apply { isAccessible = true }
        val previousPrefs = runCatching { prefsField.get(AppSettings) }.getOrNull()
        val previousTapeDeck = AppSettings.hideTapeDeckVolumeBar.value
        val previousVinyl = AppSettings.hideVinylVolumeBar.value
        val previousSpeaker = AppSettings.hideSpeakerVolumeBar.value
        val previousLayout = AppSettings.nowPlayingLayout.value
        val previousDefault = AppSettings.hideVolumeBar.value
        val previousPoster = AppSettings.hidePosterVolumeBar.value
        val previousFullBleed = AppSettings.fullBleedArtwork.value
        val previousTheme = AppSettings.playerTheme.value
        val previousCellular = AppSettings.canvasOverCellular.value
        val previousAutoHide = AppSettings.spotifyCanvasAutoHide.value
        val previousEffectiveAutoHide = AppSettings.effectiveSpotifyCanvasAutoHide.value
        val prefs = MemoryPrefs()
        try {
            prefsField.set(AppSettings, prefs)
            AppSettings.applyNowPlayingLayoutSettings(
                layout = NowPlayingLayout.TAPE_DECK,
                defaultHideVolume = false,
                vinylHideVolume = false,
                posterHideVolume = false,
                fullBleed = false,
                theme = PlayerTheme.DEFAULT,
                coverOverCellular = false,
                canvasAutoHide = false,
                tapeDeckHideVolume = true,
            )
            assertTrue(AppSettings.hideTapeDeckVolumeBar.value)
            assertFalse(AppSettings.hideVinylVolumeBar.value)
            assertTrue(prefs.getBoolean("hide_tape_deck_volume_bar", false))
            assertFalse(prefs.getBoolean("hide_vinyl_volume_bar", true))

            AppSettings.applyNowPlayingLayoutSettings(
                layout = NowPlayingLayout.VINYL,
                defaultHideVolume = false,
                vinylHideVolume = true,
                posterHideVolume = false,
                fullBleed = false,
                theme = PlayerTheme.DEFAULT,
                coverOverCellular = false,
                canvasAutoHide = false,
            )
            assertTrue(AppSettings.hideTapeDeckVolumeBar.value)
            assertTrue(AppSettings.hideVinylVolumeBar.value)
            assertTrue(prefs.getBoolean("hide_tape_deck_volume_bar", false))
            assertFalse(AppSettings.hideSpeakerVolumeBar.value)

            AppSettings.applyNowPlayingLayoutSettings(
                layout = NowPlayingLayout.SPEAKER,
                defaultHideVolume = false,
                vinylHideVolume = false,
                posterHideVolume = false,
                fullBleed = false,
                theme = PlayerTheme.DEFAULT,
                coverOverCellular = false,
                canvasAutoHide = false,
                speakerHideVolume = true,
            )
            assertTrue(AppSettings.hideSpeakerVolumeBar.value)
            assertFalse(AppSettings.hideVinylVolumeBar.value)
            assertTrue(prefs.getBoolean("hide_speaker_volume_bar", false))
        } finally {
            if (previousPrefs != null) prefsField.set(AppSettings, previousPrefs)
            AppSettings.hideTapeDeckVolumeBar.value = previousTapeDeck
            AppSettings.hideVinylVolumeBar.value = previousVinyl
            AppSettings.hideSpeakerVolumeBar.value = previousSpeaker
            AppSettings.nowPlayingLayout.value = previousLayout
            AppSettings.hideVolumeBar.value = previousDefault
            AppSettings.hidePosterVolumeBar.value = previousPoster
            AppSettings.fullBleedArtwork.value = previousFullBleed
            AppSettings.playerTheme.value = previousTheme
            AppSettings.canvasOverCellular.value = previousCellular
            AppSettings.spotifyCanvasAutoHide.value = previousAutoHide
            AppSettings.effectiveSpotifyCanvasAutoHide.value = previousEffectiveAutoHide
        }
    }
}
