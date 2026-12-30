package com.music.bitchord.ui.components

import com.music.bitchord.data.model.Song
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import com.music.bitchord.data.model.TrackMutationTarget
import com.music.bitchord.data.model.resolveMutationTarget
import com.music.bitchord.ui.components.dialogs.BulkPlaylistPickerState
import com.music.bitchord.ui.components.dialogs.keepSelectedAfter

class BulkPlaylistPickerStateTest {
    private fun download(id: String) = Song(
        videoId = id,
        title = id,
        artist = "Test Artist",
        thumbnailUrl = null,
        localUri = "file:///music/$id.m4a",
    )

    @Test
    fun holdsTheSelectedDownloadsUntilThePickerReportsCompletion() = runTest {
        val picker = BulkPlaylistPickerState()
        val first = download("first")
        val second = download("second")
        val selection = mutableListOf(first, second)

        val completion = async(start = CoroutineStart.UNDISPATCHED) { picker.pick(selection) }
        val request = requireNotNull(picker.request)
        selection.remove(first)
        selection.add(download("unselected"))

        assertEquals(listOf(first, second), request.songs)
        assertFalse(completion.isCompleted)
        assertNull(picker.pick(selection))
        assertSame(request, picker.request)

        request.result.complete(setOf("second"))
        assertEquals(setOf("second"), completion.await())
        assertNull(picker.request)
    }

    @Test
    fun dismissalAndCallerCancellationReleaseThePicker() = runTest {
        val picker = BulkPlaylistPickerState()
        val downloads = listOf(download("first"), download("second"))
        assertNull(picker.pick(emptyList()))
        assertNull(picker.request)

        val dismissed = async(start = CoroutineStart.UNDISPATCHED) { picker.pick(downloads) }
        requireNotNull(picker.request).result.complete(null)
        assertNull(dismissed.await())
        assertNull(picker.request)

        val cancelled = async(start = CoroutineStart.UNDISPATCHED) { picker.pick(downloads) }
        cancelled.cancelAndJoin()
        assertNull(picker.request)
    }

    private val online = Song(videoId = "dQw4w9WgXcQ", title = "Online", artist = "", thumbnailUrl = null)
    private val file = online.copy(videoId = "content://media/7", localUri = "content://media/7")
    private val addon = online.copy(videoId = "src:addon:42")

    private fun kept(songs: List<Song>, target: TrackMutationTarget, added: Int, failed: Int): Set<String> {
        val route = { song: Song -> song.resolveMutationTarget(signedIn = true, localOnlyMode = false) }
        return keepSelectedAfter(songs, songs.filter { route(it) == target }, added, failed, route)
    }

    @Test
    fun deviceFilesStaySelectedAfterTheAccountTookTheRest() {
        assertEquals(
            setOf(file.videoId),
            kept(listOf(online, file, addon), TrackMutationTarget.YOUTUBE, added = 1, failed = 0),
        )
        assertEquals(
            emptySet<String>(),
            kept(listOf(file, addon), TrackMutationTarget.OFFLINE, added = 1, failed = 0),
        )
    }

    @Test
    fun anAddThatFailedOutrightKeepsEverySongSelected() {
        assertEquals(
            setOf(online.videoId, file.videoId),
            kept(listOf(online, file), TrackMutationTarget.YOUTUBE, added = 0, failed = 1),
        )
    }
}
