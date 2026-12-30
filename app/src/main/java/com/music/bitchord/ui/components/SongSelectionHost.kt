package com.music.bitchord.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import com.music.bitchord.ui.icons.automirrored.rounded.PlaylistAdd
import com.music.bitchord.ui.icons.automirrored.rounded.QueueMusic
import com.music.bitchord.ui.icons.rounded.Download
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.R
import com.music.bitchord.data.model.BrowseType
import com.music.bitchord.data.model.DetailPage
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.UiState
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.ui.screens.local.LocalFolder
import com.music.bitchord.ui.screens.local.LocalFolderSelectionBar
import com.music.bitchord.ui.screens.local.LocalFolderState
import dev.chrisbanes.haze.HazeState

/** A device folder's own selection, handed from its page to the bar drawn over it. */
class FolderSelection(
    val folder: LocalFolder,
    val state: LocalFolderState,
    val allSongs: List<Song>,
    /** The ones on show, which is what Select all takes. */
    val songs: List<Song>,
)

/**
 * Everything being selected in the app, held above the pages: the songs picked
 * from any of them ([songs]), and the open device folder's own selection
 * ([folder]) — kept apart because that one's actions delete and upload files.
 */
@Stable
class SongSelectionHost {
    val songs = SongSelection()
    var folder by mutableStateOf<FolderSelection?>(null)
        internal set
    val folderSelecting: Boolean by derivedStateOf { folder != null }

    /** The bar's height as drawn, which follows the text size. */
    internal var barHeight by mutableStateOf(0.dp)

    /** Room a page leaves at its foot so its last rows clear the bar. */
    fun bottomSpace(hidden: Boolean): Dp =
        if (folderSelecting || (!hidden && songs.selecting)) barHeight else 0.dp
}

val LocalSongSelectionHost = staticCompositionLocalOf<SongSelectionHost?> { null }

/** Puts a device folder's selection in the bar for as long as it has one. */
@Composable
internal fun PublishFolderSelection(
    folder: LocalFolder?,
    allSongs: List<Song>,
    songs: List<Song>,
) {
    val host = LocalSongSelectionHost.current ?: return
    val state = folder?.state ?: return
    if (!state.selecting) return
    SideEffect { host.folder = FolderSelection(folder, state, allSongs, songs) }
    DisposableEffect(host, state) {
        onDispose { if (host.folder?.state === state) host.folder = null }
    }
}

/** Lets a page's rows answer to the app-wide selection, unless the page is a folder with its own. */
@Composable
internal fun ProvideSongSelection(host: SongSelectionHost, ownSelection: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalSongSelection provides host.songs.takeIf { !ownSelection },
        LocalSongSelectionHost provides host,
        content = content,
    )
}

/**
 * The app-wide selection's housekeeping: Back drops it once there is no page
 * left to go back to, and one account's picks don't follow into another.
 */
@Composable
internal fun SongSelectionEffects(host: SongSelectionHost, backClears: Boolean, account: String?) {
    BackHandler(enabled = backClears && host.songs.selecting, onBack = host.songs::clear)
    val last = remember { arrayOfNulls<String>(1) }
    LaunchedEffect(account) {
        if (account == null) return@LaunchedEffect
        if (last[0] != null && last[0] != account) host.songs.clear()
        last[0] = account
    }
}

/** What Select all takes: the whole of a loaded track list, named after its album, or null where there is none. */
internal fun selectableSongs(page: DetailPage?): List<Song>? {
    if (page == null || page.continuation != null) return null
    val songs = (page.songs as? UiState.Success)?.data ?: return null
    return when (page.type) {
        BrowseType.ALBUM -> songs.map { if (it.albumName == null) it.copy(albumName = page.title) else it }
        BrowseType.PLAYLIST -> songs
        else -> null
    }
}

/** What the bar over an ordinary page needs from the app. */
class SongSelectionBarArgs(
    val hazeState: HazeState,
    val compact: Boolean,
    /** On a page the app-wide selection has no part in; what is picked is kept. */
    val hidden: Boolean,
    /** Whether any of these songs has a playlist it could go in. */
    val canAddToPlaylist: (List<Song>) -> Boolean,
    /** Every song on the page, for Select all, or null where there is no one list. */
    val pageSongs: () -> List<Song>?,
    /** Opens the playlist picker; the second argument gets the ids still to be added, unless it was dismissed. */
    val onAddToPlaylist: (List<Song>, (Set<String>) -> Unit) -> Unit,
    val onAddToQueue: (List<Song>) -> Unit,
    val onDownload: (List<Song>) -> Unit,
)

/** The bar for whichever selection is under way, or nothing. */
@Composable
internal fun SongSelectionBar(host: SongSelectionHost, args: SongSelectionBarArgs) {
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val density = LocalDensity.current
    val folder = host.folder
    val visible = folder != null || (host.songs.selecting && !args.hidden)
    // The bar slides away after the selection it was for has gone, so it goes
    // on showing the last one rather than an empty count.
    val leaving = remember { LastShown() }
    if (visible) {
        leaving.folder = folder
        leaving.songs = host.songs.songs
    }
    AnimatedVisibility(
        visible = visible,
        enter = if (reduceAnimation) EnterTransition.None else expandVertically() + fadeIn(),
        exit = if (reduceAnimation) ExitTransition.None else shrinkVertically() + fadeOut(),
        label = "song-selection-bar",
    ) {
        Box(Modifier.onSizeChanged { host.barHeight = with(density) { it.height.toDp() } }) {
            val shownFolder = leaving.folder
            if (shownFolder != null) {
                LocalFolderSelectionBar(
                    folder = shownFolder.folder,
                    state = shownFolder.state,
                    allSongs = shownFolder.allSongs,
                    songs = shownFolder.songs,
                    compact = args.compact,
                    hazeState = args.hazeState,
                )
            } else {
                PageSelectionBar(host, leaving.songs, args)
            }
        }
    }
}

private class LastShown {
    var folder: FolderSelection? = null
    var songs = emptyList<Song>()
}

@Composable
private fun PageSelectionBar(host: SongSelectionHost, songs: List<Song>, args: SongSelectionBarArgs) {
    val selection = host.songs
    val actions = buildList {
        if (args.canAddToPlaylist(songs)) {
            add(
                SelectionAction(Icons.AutoMirrored.Rounded.PlaylistAdd, stringResource(R.string.add_to_playlist)) {
                    args.onAddToPlaylist(songs) { keep -> selection.remove(songs.mapTo(HashSet()) { it.videoId } - keep) }
                },
            )
        }
        add(
            SelectionAction(Icons.AutoMirrored.Rounded.QueueMusic, stringResource(R.string.add_to_queue)) {
                args.onAddToQueue(songs)
                selection.clear()
            },
        )
        if (songs.any { it.localUri == null }) {
            add(
                SelectionAction(Icons.Rounded.Download, stringResource(R.string.download)) {
                    args.onDownload(songs)
                    selection.clear()
                },
            )
        }
    }
    val pageSongs = args.pageSongs()?.takeIf { it.isNotEmpty() }
    SelectionBar(
        count = songs.size,
        onClose = selection::clear,
        onSelectAll = pageSongs?.let { all -> { selection.addAll(all) } },
        allSelected = pageSongs != null && selection.hasAll(pageSongs),
        actions = actions,
        overflow = emptyList(),
        compact = args.compact,
        hazeState = args.hazeState,
    )
}
