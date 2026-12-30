package com.music.bitchord.ui.components

import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.hasYouTubeId

/** Whose playlists a selection is added to. */
enum class PlaylistRoute { ACCOUNT, DEVICE }

/**
 * What came of a trip through the playlist picker: the songs, by video id, that
 * are worth leaving selected — every one after an add that failed outright, and
 * the device's own files after one to the account's playlists, which can't hold
 * them. A picker that was dismissed has no result at all.
 */
class PlaylistPick(val keepSelected: Set<String>)

/** Match MainActivity's existing single-song dispatcher, not generic locality. */
internal fun usesDevicePlaylist(song: Song): Boolean = song.localUri != null &&
    (song.videoId.startsWith("content://") || song.videoId.startsWith("file://"))

/** Whether [song] can go in a playlist on [this] side. */
internal fun PlaylistRoute.accepts(song: Song): Boolean = when (this) {
    PlaylistRoute.DEVICE -> song.localUri != null
    // One id YouTube doesn't know can fail the whole batch it is sent in.
    PlaylistRoute.ACCOUNT -> song.hasYouTubeId
}

/**
 * Which playlists [songs] can be added to: the device's own for files on it, or
 * for downloads the account can't take; the account's otherwise. Null where
 * there is neither.
 */
internal fun playlistRoute(songs: List<Song>, accountPlaylists: Boolean): PlaylistRoute? = when {
    songs.isEmpty() -> null
    songs.all(::usesDevicePlaylist) -> PlaylistRoute.DEVICE
    accountPlaylists && songs.any(PlaylistRoute.ACCOUNT::accepts) -> PlaylistRoute.ACCOUNT
    songs.all { it.localUri != null } -> PlaylistRoute.DEVICE
    else -> null
}

/** What to leave selected after [songs] went to playlists on [route]. */
internal fun keepSelectedAfter(songs: List<Song>, route: PlaylistRoute, added: Int, failed: Int): Set<String> = when {
    failed > 0 && added == 0 -> songs.mapTo(HashSet()) { it.videoId }
    else -> songs.filter { !route.accepts(it) && PlaylistRoute.DEVICE.accepts(it) }.mapTo(HashSet()) { it.videoId }
}

/** How a batch went, each song counted once however many playlists it was for. */
data class PlaylistAddSummary(val added: Int, val alreadyThere: Int, val failed: Int)

/**
 * Folds a batch's per-playlist results into one count per song. A song that
 * failed anywhere counts as failed, since that is the one worth another try.
 */
internal fun summarizeAdds(ids: Set<String>, added: Set<String>, failed: Set<String>): PlaylistAddSummary {
    val failures = ids.count { it in failed }
    val additions = ids.count { it in added && it !in failed }
    return PlaylistAddSummary(additions, ids.size - failures - additions, failures)
}
