package com.music.bitchord.ui.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.model.DetailPage
import com.music.bitchord.data.model.TrackMutationTarget
import com.music.bitchord.data.model.UiState
import com.music.bitchord.data.model.resolveMutationTarget
import com.music.bitchord.ui.MainViewModel
import com.music.bitchord.ui.components.SongSelectionBar
import com.music.bitchord.ui.components.SongSelectionBarArgs
import com.music.bitchord.ui.components.selectableSongs
import com.music.bitchord.ui.navigation.AppRoute
import com.music.bitchord.ui.screens.CACHE_FOLDER_BROWSE_ID
import com.music.bitchord.ui.screens.local.LocalFolderTab

/** Whether this device folder's rows are selected for its own actions, rather than the app's. */
internal fun String?.hasOwnSelection(): Boolean =
    this == "local:downloads" || this == CACHE_FOLDER_BROWSE_ID || this == "local:all" ||
        LocalFolderTab.fromCategoryBrowseId(this) != null

/** Whether the page open has no part in the app-wide selection, whose picks are kept but not shown there. */
internal fun hidesSongSelection(activeLocalPage: DetailPage?, route: AppRoute?): Boolean =
    activeLocalPage?.browseId.hasOwnSelection() || isSettingsOrIntegrationRoute(route)

/** What a page leaves clear at its foot for the tabs, and the mini player when there is one. */
internal fun floatingBarsPadding(hasMiniPlayer: Boolean): Dp = if (hasMiniPlayer) 210.dp else 140.dp

/** The bar for the songs being selected, over the mini player and tabs. */
@Composable
internal fun AppSongSelectionBar(
    shell: AppShellState,
    viewModel: MainViewModel,
    actions: AppPlaybackActions,
    route: AppRoute?,
    detail: DetailPage?,
    hidden: Boolean,
    signedIn: Boolean,
    localOnly: Boolean,
    compact: Boolean,
) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    SongSelectionBar(
        shell.songSelection,
        SongSelectionBarArgs(
            hazeState = shell.hazeState,
            compact = compact,
            hidden = hidden,
            canAddToPlaylist = { songs ->
                songs.any {
                    it.resolveMutationTarget(signedIn = signedIn, localOnlyMode = localOnly) != TrackMutationTarget.NONE
                }
            },
            // Not over a filtered list, where it would take rows nobody can see.
            pageSongs = {
                when {
                    route == AppRoute.History -> (history as? UiState.Success)?.data
                    shell.detailSearching -> null
                    else -> selectableSongs(detail)
                }
            },
            onAddToPlaylist = { songs, onKept -> actions.openBulkPlaylistPicker(songs, onKept = onKept) },
            onAddToQueue = actions::addSongsToQueue,
            onDownload = { songs -> actions.startDownload(songs.filter { it.localUri == null }, null) },
        ),
    )
}
