package com.music.bitchord.ui.components.dialogs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.music.bitchord.R
import com.music.bitchord.data.playlists.OfflinePlaylists
import com.music.bitchord.data.playlists.PlaylistMembershipIndex
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.TrackMutationTarget
import com.music.bitchord.data.model.UserPlaylist
import com.music.bitchord.data.model.hasYouTubeIdentity
import com.music.bitchord.data.model.resolveMutationTarget
import com.music.bitchord.data.settings.AppMode
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.ui.MainViewModel
import kotlinx.coroutines.CompletableDeferred

@Stable
internal class BulkPlaylistPickerState {
    var request by mutableStateOf<Request?>(null)
        private set

    /**
     * Waits for [songs] to be filed and answers with the ids worth leaving
     * selected (see [keepSelectedAfter]), or null when the picker was dismissed.
     * [deviceOnly] files into this device's playlists even with an account.
     */
    suspend fun pick(songs: List<Song>, deviceOnly: Boolean = false): Set<String>? {
        if (songs.isEmpty() || request != null) return null
        val active = Request(songs.toList(), deviceOnly)
        request = active
        return try {
            active.result.await()
        } finally {
            request = null
        }
    }

    class Request(val songs: List<Song>, val deviceOnly: Boolean = false) {
        val result = CompletableDeferred<Set<String>?>()
    }
}

/**
 * What to leave selected after the [sent] part of [songs] went to playlists:
 * every one when the add failed outright, so it can be tried again, and
 * otherwise those that belong in the other kind of playlist, which [target]
 * still has a place for.
 */
internal fun keepSelectedAfter(
    songs: List<Song>,
    sent: List<Song>,
    added: Int,
    failed: Int,
    target: (Song) -> TrackMutationTarget,
): Set<String> {
    if (failed > 0 && added == 0) return songs.mapTo(HashSet()) { it.videoId }
    val sentIds = sent.mapTo(HashSet()) { it.videoId }
    return songs.filter { it.videoId !in sentIds && target(it) != TrackMutationTarget.NONE }
        .mapTo(HashSet()) { it.videoId }
}

/**
 * One picker transaction over a frozen track selection. Submission removes the
 * sheet, not this host: only an acknowledged result calls [onComplete]. The
 * base sheet's asynchronous hide callback must never turn submission into a
 * cancellation while account writes are still in flight.
 */
@Composable
internal fun BulkPlaylistPicker(
    songs: List<Song>,
    viewModel: MainViewModel,
    onNotice: (String) -> Unit,
    /** Gets the ids worth leaving selected — see [keepSelectedAfter]. */
    onComplete: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
    deviceOnly: Boolean = false,
) {
    val context = LocalContext.current
    val selected = songs
    val signedIn = remember { viewModel.signedIn.value }
    val localOnly = remember { AppSettings.appMode.value == AppMode.LOCAL_ONLY }
    val targets = remember(selected, signedIn, localOnly, deviceOnly) {
        selected.map { it to it.resolveMutationTarget(signedIn = signedIn && !deviceOnly, localOnlyMode = localOnly) }
    }
    val youtubeEligible = remember(targets) {
        targets.filter { it.second == TrackMutationTarget.YOUTUBE }.map { it.first }
    }
    val offlineEligible = remember(targets) {
        targets.filter { it.second == TrackMutationTarget.OFFLINE }.map { it.first }
    }
    // Route to YouTube when signed in & online and at least one selected track targets YouTube;
    // otherwise route offline-eligible tracks to device playlists.
    val device = remember(youtubeEligible, offlineEligible) {
        youtubeEligible.isEmpty() && offlineEligible.isNotEmpty()
    }
    val compatible = remember(device, youtubeEligible, offlineEligible) {
        if (device) offlineEligible else youtubeEligible
    }
    val incompatible = selected.size - compatible.size
    var submitted by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    val cancel: () -> Unit = {
        if (!submitted && !finished) {
            finished = true
            onDismiss()
        }
    }
    val complete: (Int, Int, Int) -> Unit = { added, alreadyThere, failed ->
        if (!finished) {
            finished = true
            val base = context.getString(R.string.queue_playlist_added, added, selected.size)
            onNotice(
                if (incompatible == 0 && alreadyThere == 0 && failed == 0) base else context.getString(
                    R.string.queue_playlist_partial, base, incompatible, alreadyThere, failed,
                ),
            )
            onComplete(
                keepSelectedAfter(selected, compatible, added, failed) { song ->
                    song.resolveMutationTarget(signedIn = signedIn && !deviceOnly, localOnlyMode = localOnly)
                },
            )
        }
    }

    LaunchedEffect(Unit) {
        when {
            selected.isEmpty() -> cancel()
            compatible.isEmpty() -> {
                if (!signedIn && !localOnly && selected.any { it.hasYouTubeIdentity() }) {
                    onNotice(context.getString(R.string.sign_in_youtube_music))
                } else {
                    val base = context.getString(R.string.queue_playlist_added, 0, selected.size)
                    onNotice(context.getString(R.string.queue_playlist_partial, base, incompatible, 0, 0))
                }
                cancel()
            }
            !device -> viewModel.loadPlaylists()
        }
    }
    // Keep the transaction composed even though the picker is no longer drawn.
    if (finished || selected.isEmpty() || compatible.isEmpty()) return

    val offlinePlaylists by OfflinePlaylists.playlists.collectAsState()
    val membershipKeys by PlaylistMembershipIndex.memberKeys.collectAsState()
    val choices = if (device) {
        remember(offlinePlaylists, context) {
            offlinePlaylists.map { playlist ->
                UserPlaylist(
                    playlistId = playlist.id,
                    title = playlist.title,
                    subtitle = context.resources.getQuantityString(
                        R.plurals.song_count_plural, playlist.songs.size, playlist.songs.size,
                    ),
                    thumbnailUrl = playlist.songs.firstNotNullOfOrNull { it.thumbnailUrl }
                        .takeUnless { playlist.isLiked },
                )
            }
        }
    } else {
        viewModel.editablePickerPlaylists.collectAsState().value
    }
    val loading = if (device) false else viewModel.playlistsLoading.collectAsState().value
    val alreadyContainsIds = remember(device, choices, offlinePlaylists, compatible, membershipKeys) {
        if (device) {
            PlaylistMembershipIndex.offlinePlaylistsContainingAny(
                playlists = offlinePlaylists,
                songs = compatible,
                includeLiked = true,
            )
        } else {
            viewModel.onlineDuplicatePlaylistIds(choices, compatible)
        }
    }
    val confirmDuplicateIds = remember(device, alreadyContainsIds) {
        if (device) alreadyContainsIds - OfflinePlaylists.LIKED_ID else alreadyContainsIds
    }

    PlaylistPickerSheet(
        playlists = choices,
        loading = loading,
        songs = selected,
        offline = device,
        alreadyContainsIds = alreadyContainsIds,
        confirmDuplicateIds = confirmDuplicateIds,
        onDismiss = cancel,
        onAdd = { picked, allowDuplicates, finish ->
            if (!submitted && !finished) {
                submitted = true
                when {
                    compatible.isEmpty() -> { complete(0, 0, 0); finish() }
                    device -> {
                        val counts = addToDevicePlaylists(picked, compatible, allowDuplicates = allowDuplicates)
                        complete(counts.first, counts.second, counts.third)
                        finish()
                    }
                    else -> viewModel.addSongsToPlaylists(
                        playlists = picked,
                        songs = compatible,
                        allowDuplicates = allowDuplicates,
                    ) { added, already, failed ->
                        complete(added, already, failed)
                        finish()
                    }
                }
            }
        },
        onCreate = { title, privacy, finish ->
            if (!submitted && !finished) {
                submitted = true
                when {
                    compatible.isEmpty() -> {
                        complete(0, 0, 0)
                        finish()
                    }
                    device -> {
                        // A new playlist holds each track once; split .cue tracks use their full likeKey.
                        val created = runCatching { OfflinePlaylists.create(title, compatible) }.isSuccess
                        val distinct = compatible.distinctBy { OfflinePlaylists.likeKey(it) ?: it.localUri }.size
                        if (created) complete(distinct, compatible.size - distinct, 0)
                        else complete(0, 0, compatible.size)
                        finish()
                    }
                    else -> viewModel.createPlaylist(title, privacy, compatible) { added, already, failed ->
                        complete(added, already, failed)
                        finish()
                    }
                }
            } else {
                finish()
            }
        },
    )
}

/**
 * Adds [songs] to the device playlists picked, counting songs rather than
 * playlists: one every picked playlist already held is already there, and a
 * repeated track in the selection counts once.
 */
private fun addToDevicePlaylists(
    picked: List<UserPlaylist>,
    songs: List<Song>,
    allowDuplicates: Boolean = false,
): Triple<Int, Int, Int> {
    val ids = picked.map { it.playlistId }.distinct()
    if (ids.isEmpty()) return Triple(0, 0, songs.size)
    val selectedPlaylists = OfflinePlaylists.playlists.value.filter { it.id in ids }
    val distinct = songs.distinctBy { OfflinePlaylists.likeKey(it) ?: it.localUri }
    val alreadyThere = if (allowDuplicates && selectedPlaylists.any { !it.isLiked }) {
        0
    } else {
        val held = selectedPlaylists.map { playlist ->
            playlist.songs.mapNotNullTo(HashSet()) { OfflinePlaylists.likeKey(it) }
        }
        distinct.count { song ->
            val key = OfflinePlaylists.likeKey(song)
            key != null && held.isNotEmpty() && held.all { key in it }
        }
    }
    if (runCatching { OfflinePlaylists.add(ids, songs, allowDuplicates = allowDuplicates) }.isFailure) {
        return Triple(0, 0, songs.size)
    }
    return Triple(distinct.size - alreadyThere, alreadyThere + songs.size - distinct.size, 0)
}
