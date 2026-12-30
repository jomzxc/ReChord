package com.music.bitchord.ui.components

import com.music.bitchord.data.model.Song
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SongSelectionTest {
    private fun song(id: String) = Song(videoId = id, title = id, artist = "", thumbnailUrl = null, fromAutoplay = false)

    @Test
    fun picksKeepTheOrderTheyWereMadeIn() {
        val selection = SongSelection()
        listOf("c", "a", "b").forEach { selection.toggle(song(it)) }
        selection.addAll(listOf(song("a"), song("d")))
        assertEquals(listOf("c", "a", "b", "d"), selection.songs.map { it.videoId })
    }

    @Test
    fun untickingTheLastSongEndsTheSelection() {
        val selection = SongSelection()
        selection.toggle(song("a"))
        assertTrue(selection.selecting)
        selection.toggle(song("a"))
        assertFalse(selection.selecting)
    }

    @Test
    fun removingWhatWasFiledLeavesTheRest() {
        val selection = SongSelection()
        selection.addAll(listOf(song("a"), song("b"), song("c")))
        selection.remove(setOf("a", "c", "never-picked"))
        assertEquals(listOf("b"), selection.songs.map { it.videoId })
    }

    @Test
    fun anUnmatchedSpotifyTrackCannotBePickedAndDoesNotHoldUpSelectAll() {
        val selection = SongSelection()
        val page = listOf(song("a"), song("sp:123"), song("sp-miss:456"))
        selection.addAll(page)
        assertEquals(listOf("a"), selection.songs.map { it.videoId })
        assertTrue(selection.hasAll(page))
    }
}
