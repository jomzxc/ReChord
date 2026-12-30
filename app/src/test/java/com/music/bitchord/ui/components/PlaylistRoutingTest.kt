package com.music.bitchord.ui.components

import com.music.bitchord.data.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaylistRoutingTest {
    private fun song(id: String, localUri: String? = null) =
        Song(videoId = id, title = id, artist = "", thumbnailUrl = null, fromAutoplay = false, localUri = localUri)

    private val online = song("dQw4w9WgXcQ")
    private val download = song("abcdefghijk", localUri = "content://downloads/1")
    private val file = song("content://media/7", localUri = "content://media/7")
    private val addon = song("src:addon:42")
    private val addonDownload = song("src:addon:43", localUri = "content://downloads/2")

    @Test
    fun filesOnTheDeviceAlwaysGoToItsOwnPlaylists() {
        assertEquals(PlaylistRoute.DEVICE, playlistRoute(listOf(file), accountPlaylists = true))
        assertEquals(PlaylistRoute.DEVICE, playlistRoute(listOf(file), accountPlaylists = false))
    }

    @Test
    fun downloadsGoToTheAccountOnlyWhereThereIsOne() {
        assertEquals(PlaylistRoute.ACCOUNT, playlistRoute(listOf(download), accountPlaylists = true))
        assertEquals(PlaylistRoute.DEVICE, playlistRoute(listOf(download), accountPlaylists = false))
    }

    @Test
    fun downloadsTheAccountCannotTakeGoToTheDevice() {
        assertEquals(PlaylistRoute.DEVICE, playlistRoute(listOf(addonDownload), accountPlaylists = true))
    }

    @Test
    fun nothingIsOfferedWhereNoPlaylistCouldHoldTheSongs() {
        assertNull(playlistRoute(emptyList(), accountPlaylists = true))
        assertNull(playlistRoute(listOf(online), accountPlaylists = false))
        assertNull(playlistRoute(listOf(online, file), accountPlaylists = false))
        assertNull(playlistRoute(listOf(addon), accountPlaylists = true))
    }

    @Test
    fun theAccountIsOnlySentIdsItKnows() {
        val accepted = listOf(online, download, file, addon, addonDownload).filter(PlaylistRoute.ACCOUNT::accepts)
        assertEquals(listOf(online, download), accepted)
    }

    @Test
    fun deviceFilesStaySelectedAfterTheAccountTookTheRest() {
        val kept = keepSelectedAfter(listOf(online, download, file, addon), PlaylistRoute.ACCOUNT, added = 2, failed = 0)
        assertEquals(setOf(file.videoId), kept)
    }

    @Test
    fun aFailedAddKeepsEverySongSelected() {
        val songs = listOf(online, download)
        assertEquals(
            setOf(online.videoId, download.videoId),
            keepSelectedAfter(songs, PlaylistRoute.ACCOUNT, added = 0, failed = 2),
        )
        assertEquals(emptySet<String>(), keepSelectedAfter(songs, PlaylistRoute.DEVICE, added = 2, failed = 0))
    }

    @Test
    fun eachSongIsCountedOnceHoweverManyPlaylists() {
        val ids = setOf("a", "b", "c", "d")
        // a went into both playlists, b into one and failed in the other, c was in both already.
        assertEquals(
            PlaylistAddSummary(added = 2, alreadyThere = 1, failed = 1),
            summarizeAdds(ids, added = setOf("a", "b", "d"), failed = setOf("b")),
        )
    }
}
