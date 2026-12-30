package com.music.bitchord.ui.app

import com.music.bitchord.data.playlists.toGroup
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.session.MediaController
import com.music.bitchord.R
import com.music.bitchord.auth.DiscordOAuthFlow
import com.music.bitchord.auth.WebSessionMode
import com.music.bitchord.data.local.LocalGroups
import com.music.bitchord.data.playlists.OfflinePlaylists
import com.music.bitchord.data.playlists.PlaylistSnapshotCache
import com.music.bitchord.data.YtMusicRepository
import com.music.bitchord.data.innertube.InnertubeParser
import com.music.bitchord.data.listentogether.ListenTogether
import com.music.bitchord.data.model.Account
import com.music.bitchord.data.model.BrowseType
import com.music.bitchord.data.model.DetailPage
import com.music.bitchord.data.model.EntityType
import com.music.bitchord.data.model.HomeSections
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.PlaybackSourceType
import com.music.bitchord.data.model.SearchHistoryEntity
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.TopPick
import com.music.bitchord.data.model.TopPickKind
import com.music.bitchord.data.model.TrackMutationTarget
import com.music.bitchord.data.model.UiState
import com.music.bitchord.data.model.UserPlaylist
import com.music.bitchord.data.model.isMatchPending
import com.music.bitchord.data.model.isUnresolvedSpotify
import com.music.bitchord.data.model.resolveMutationTarget
import com.music.bitchord.data.model.withoutVideos
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.LibraryViewType
import com.music.bitchord.data.settings.LocalMusicScanMode
import com.music.bitchord.data.settings.LocalMusicSort
import com.music.bitchord.data.settings.SongSort
import com.music.bitchord.data.sources.SourceRegistry
import com.music.bitchord.data.spotify.LocalPlaylist
import com.music.bitchord.data.spotify.LocalPlaylistStore
import com.music.bitchord.data.spotify.SPOTIFY_PAGE_PREFIX
import com.music.bitchord.data.spotify.SpotifySnapshotCache
import com.music.bitchord.data.stats.ReplayPeriod
import com.music.bitchord.download.Downloads
import com.music.bitchord.download.SavedCollection
import com.music.bitchord.inPageOrder
import com.music.bitchord.playback.PlayerReads
import com.music.bitchord.playback.queue.QueueShuffle
import com.music.bitchord.playback.QueueSource
import com.music.bitchord.playback.cast.CastController
import com.music.bitchord.playback.contextEntryKey
import com.music.bitchord.playback.syncPlaylistQueueReorder
import com.music.bitchord.ui.MainViewModel
import com.music.bitchord.ui.SearchSource
import com.music.bitchord.ui.components.dialogs.BrowseTarget
import com.music.bitchord.ui.components.chrome.GlassMotion
import com.music.bitchord.ui.components.LocalPlayingBarsMotion
import com.music.bitchord.ui.components.ReorderPlaylistPage
import com.music.bitchord.ui.components.backdrop.backdrops.LayerBackdrop
import com.music.bitchord.ui.components.backdrop.backdrops.layerBackdrop
import com.music.bitchord.ui.components.chrome.horizontalSafeInsets
import com.music.bitchord.ui.components.rememberRemoteArtworkUrl
import com.music.bitchord.ui.components.chrome.topBarHeight
import com.music.bitchord.ui.navigation.AppDestination
import com.music.bitchord.ui.navigation.AppRoute
import com.music.bitchord.ui.navigation.RouteEntry
import com.music.bitchord.ui.replay.ReplayHeroCard
import com.music.bitchord.ui.replay.ReplayState
import com.music.bitchord.ui.replay.ReplayStoryPage
import com.music.bitchord.ui.replay.ReplayScreen
import com.music.bitchord.ui.screens.integrations.AccountAndScrobblingScreen
import com.music.bitchord.ui.screens.detail.DetailScreen
import com.music.bitchord.ui.screens.integrations.DiscordScreen
import com.music.bitchord.ui.screens.integrations.DriveBackupScreen
import com.music.bitchord.ui.screens.integrations.DriveDevicesScreen
import com.music.bitchord.ui.screens.EqualizerPresetPage
import com.music.bitchord.ui.screens.EqualizerScreen
import com.music.bitchord.ui.screens.ExploreScreen
import com.music.bitchord.ui.screens.HistoryScreen
import com.music.bitchord.ui.screens.HomeScreen
import com.music.bitchord.ui.screens.LibraryGridPage
import com.music.bitchord.ui.screens.LibraryReplayEntry
import com.music.bitchord.ui.screens.LibraryScreen
import com.music.bitchord.ui.screens.ListenTogetherScreen
import com.music.bitchord.ui.screens.local.LocalFolderHostCallbacks
import com.music.bitchord.ui.screens.MixesScreen
import com.music.bitchord.ui.screens.MoodGenrePlaylistsScreen
import com.music.bitchord.ui.screens.MoodGridPage
import com.music.bitchord.ui.screens.ReplayYearBadge
import com.music.bitchord.ui.screens.SearchElsewhere
import com.music.bitchord.ui.screens.SearchScreen
import com.music.bitchord.ui.screens.settings.SegmentedControl
import com.music.bitchord.ui.screens.settings.SettingsChoicePage
import com.music.bitchord.ui.screens.settings.SettingsChoiceKind
import com.music.bitchord.ui.screens.settings.SettingsScreen
import com.music.bitchord.ui.screens.integrations.SourcesScreen
import com.music.bitchord.ui.screens.integrations.SpotifyLibraryScreen
import com.music.bitchord.ui.screens.settings.WearOsScreen
import com.music.bitchord.ui.screens.libraryDeviceItems
import com.music.bitchord.ui.screens.libraryFavoriteLocalArtistItems
import com.music.bitchord.ui.screens.libraryLinks
import com.music.bitchord.ui.screens.local.rememberLocalFolderConfig
import com.music.bitchord.ui.screens.detail.detailSortKey
import com.music.bitchord.ui.screens.detail.songSortForBrowseId
import com.music.bitchord.ui.components.dialogs.DownloadManagerPage
import com.music.bitchord.ui.theme.ArtworkPalette
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import androidx.compose.runtime.Stable

@Composable
internal fun AppReleaseDetailPage(
    page: DetailPage,
    shell: AppShellState,
    viewModel: MainViewModel,
    actions: AppPlaybackActions,
    player: PlayerReads,
    controller: MediaController?,
    windowWidth: Dp,
    windowHeight: Dp,
    signedIn: Boolean,
    localOnly: Boolean,
    activeLocalPage: DetailPage?,
    detailActiveShelf: HomeShelf?,
    pageDetailListState: LazyListState,
    artistShelfGridState: LazyGridState?,
    artistShelfListState: LazyListState?,
    detailSongSorts: Map<String, SongSort>,
    folderSortOf: (String) -> LocalMusicSort,
    folderViewTypeOf: (String) -> LibraryViewType,
    importLocalPlaylist: () -> Unit,
    launchMediaPermission: () -> Unit,
    listPadding: PaddingValues,
) {
    val localMusicScanMode by AppSettings.localMusicScanMode.collectAsStateWithLifecycle()
    val webdavUrl by AppSettings.webdavUrl.collectAsStateWithLifecycle()
    val savedCollections by Downloads.collections.collectAsStateWithLifecycle()
    val offlinePlaylists by OfflinePlaylists.playlists.collectAsStateWithLifecycle()
    val offlinePlaylistGroups = remember(offlinePlaylists) { offlinePlaylists.map { it.toGroup() } }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navigator = viewModel.navigator
    val releaseLibrary by viewModel.releaseLibrary.collectAsStateWithLifecycle()

    val folder = if (page.browseId.isDeviceFolder()) {
        rememberLocalFolderConfig(
            context = context,
            scope = scope,
            page = page,
            localFolderStates = shell.localFolderStates,
            savedCollections = savedCollections,
            offlinePlaylistGroups = offlinePlaylistGroups,
            localMusicScanMode = localMusicScanMode,
            webdavUrl = webdavUrl,
            folderSort = folderSortOf(page.browseId),
            folderViewType = folderViewTypeOf(page.browseId),
            viewModel = viewModel,
            callbacks = LocalFolderHostCallbacks(
                openBrowseMenu = shell::openBrowseMenu,
                uploadToWebDav = actions::uploadToWebDav,
                downloadFromCache = actions::downloadFromCache,
                removeFromCache = actions::removeFromCache,
                onCreateOfflinePlaylist = { shell.creatingOfflinePlaylist = true },
                importLocalPlaylist = importLocalPlaylist,
                onRequestAllFoldersScanPermission = {
                    shell.pendingLocalScan = Triple(
                        LocalMusicScanMode.ALL_FOLDERS,
                        AppSettings.localMusicFolders.value,
                        AppSettings.localMusicExcludedFolders.value,
                    )
                    launchMediaPermission()
                },
                onOpenFolderPicker = { shell.showLocalFolderPicker = true },
                playSongsNext = actions::playSongsNext,
                addSongsToQueue = actions::addSongsToQueue,
                accountPlaylists = signedIn && !localOnly,
                onOpenPlaylistPicker = actions::openBulkPlaylistPicker,
                playFrom = { songs, idx, src -> actions.playFrom(songs, idx, src) },
                showQueueNotice = shell::showQueueNotice,
            ),
        )
    } else {
        null
    }
    val withAlbum: (Song) -> Song = { song ->
        if (page.type == BrowseType.ALBUM) {
            song.copy(albumName = song.albumName ?: page.title)
        } else {
            song
        }
    }
    val playDetailSongs: (List<Song>, Int) -> Unit = { songs, index ->
        playDetailPageSongs(
            page = page,
            songs = songs,
            index = index,
            withAlbum = withAlbum,
            viewModel = viewModel,
            actions = actions,
        )
    }
    val reordering = shell.reorderTarget?.takeIf {
        it.playlistId.removePrefix(CUSTOM_ORDER_PLAYLIST_PREFIX) == page.browseId ||
            it.effectiveBrowseId() == page.browseId
    }
    val artistAllSongsLoading by viewModel.artistAllSongsLoading.collectAsStateWithLifecycle()
    DetailScreen(
        page = page,
        currentSong = player.song,
        isPlaying = player.isPlaying,
        listState = pageDetailListState,
        shelfGridState = artistShelfGridState,
        shelfListState = artistShelfListState,
        activeShelf = detailActiveShelf,
        onActiveShelfChange = { shelf ->
            if (shelf != null) navigator.push(AppRoute.ArtistShelf(page.browseId, shelf))
            else navigator.pop()
        },
        allArtistSongsLoading = page.browseId in artistAllSongsLoading,
        onLoadAllArtistSongs = { viewModel.loadAllArtistSongs(page.browseId) },
        onSongClick = { songs, index ->
            val clicked = songs.getOrNull(index)
            if (clicked?.videoId?.startsWith(com.music.bitchord.data.model.SPOTIFY_MISSING_PREFIX) == true &&
                SpotifySnapshotCache.isSpotifyPlaylist(page.browseId)
            ) {
                shell.showQueueNotice(context.getString(R.string.retrying_match))
                viewModel.retrySpotifyTrackMatch(page.browseId, clicked) { result ->
                    result.fold(
                        onSuccess = { matched ->
                            if (matched == null) {
                                shell.showQueueNotice(context.getString(R.string.match_retry_not_found))
                            }
                        },
                        onFailure = {
                            shell.showQueueNotice(context.getString(R.string.failed))
                        },
                    )
                }
            } else if (clicked?.isMatchPending == true && SpotifySnapshotCache.isSpotifyPlaylist(page.browseId)) {
                if (ListenTogether.state.value.controlsLocked) {
                    actions.refusedByHost()
                } else {
                    val expectedGen = ++shell.playRequestGeneration
                    val expectedBrowseId = page.browseId
                    viewModel.retrySpotifyTrackMatch(expectedBrowseId, clicked) { result ->
                        if (shell.playRequestGeneration != expectedGen ||
                            viewModel.detailStack.value.lastOrNull()?.browseId != expectedBrowseId ||
                            ListenTogether.state.value.controlsLocked
                        ) {
                            return@retrySpotifyTrackMatch
                        }
                        result.fold(
                            onSuccess = { matched ->
                                if (matched != null) {
                                    val latestSongs = (viewModel.takePlaybackContext(expectedBrowseId)?.songs as? UiState.Success)
                                        ?.data
                                        .orEmpty()
                                    val matchedIndex = latestSongs.indexOfFirst { it.videoId == matched.videoId }
                                    if (matchedIndex >= 0) {
                                        playDetailSongs(latestSongs, matchedIndex)
                                    } else {
                                        playDetailSongs(listOf(matched), 0)
                                    }
                                } else {
                                    shell.showQueueNotice(context.getString(R.string.match_retry_not_found))
                                }
                            },
                            onFailure = {
                                shell.showQueueNotice(context.getString(R.string.failed))
                            },
                        )
                    }
                }
            } else {
                playDetailSongs(songs, index)
            }
        },
        onSongLongPress = { shell.openSongMenu(withAlbum(it)) },
        onSongSwipe = { actions.onSongSwipe(withAlbum(it)) },
        onPlay = { songs ->
            val playableIndex = firstPlayableDetailIndex(songs, shuffle = false)
            if (playableIndex != null) {
                QueueShuffle.disableForNextQueue()
                playDetailSongs(songs, playableIndex)
            } else {
                val pending = songs.firstOrNull { it.isMatchPending }
                if (pending != null && SpotifySnapshotCache.isSpotifyPlaylist(page.browseId)) {
                    if (ListenTogether.state.value.controlsLocked) {
                        actions.refusedByHost()
                    } else {
                        val expectedGen = ++shell.playRequestGeneration
                        val expectedBrowseId = page.browseId
                        viewModel.retrySpotifyTrackMatch(expectedBrowseId, pending) { result ->
                            if (shell.playRequestGeneration != expectedGen ||
                                viewModel.detailStack.value.lastOrNull()?.browseId != expectedBrowseId ||
                                ListenTogether.state.value.controlsLocked
                            ) {
                                return@retrySpotifyTrackMatch
                            }
                            result.fold(
                                onSuccess = { matched ->
                                    if (matched != null) {
                                        QueueShuffle.disableForNextQueue()
                                        val latestSongs = (viewModel.takePlaybackContext(expectedBrowseId)?.songs as? UiState.Success)
                                            ?.data
                                            .orEmpty()
                                        val matchedIndex = latestSongs.indexOfFirst { it.videoId == matched.videoId }
                                        if (matchedIndex >= 0) {
                                            playDetailSongs(latestSongs, matchedIndex)
                                        } else {
                                            playDetailSongs(listOf(matched), 0)
                                        }
                                    } else {
                                        shell.showQueueNotice(context.getString(R.string.match_retry_not_found))
                                    }
                                },
                                onFailure = {
                                    shell.showQueueNotice(context.getString(R.string.failed))
                                },
                            )
                        }
                    }
                }
            }
        },
        onShuffle = { songs ->
            val playableIndex = firstPlayableDetailIndex(songs, shuffle = true)
            if (playableIndex != null) {
                QueueShuffle.enableForNextQueue()
                playDetailSongs(songs, playableIndex)
            } else {
                val pending = songs.filter { it.isMatchPending }.randomOrNull()
                if (pending != null && SpotifySnapshotCache.isSpotifyPlaylist(page.browseId)) {
                    if (ListenTogether.state.value.controlsLocked) {
                        actions.refusedByHost()
                    } else {
                        val expectedGen = ++shell.playRequestGeneration
                        val expectedBrowseId = page.browseId
                        viewModel.retrySpotifyTrackMatch(expectedBrowseId, pending) { result ->
                            if (shell.playRequestGeneration != expectedGen ||
                                viewModel.detailStack.value.lastOrNull()?.browseId != expectedBrowseId ||
                                ListenTogether.state.value.controlsLocked
                            ) {
                                return@retrySpotifyTrackMatch
                            }
                            result.fold(
                                onSuccess = { matched ->
                                    if (matched != null) {
                                        QueueShuffle.enableForNextQueue()
                                        val latestSongs = (viewModel.takePlaybackContext(expectedBrowseId)?.songs as? UiState.Success)
                                            ?.data
                                            .orEmpty()
                                        val matchedIndex = latestSongs.indexOfFirst { it.videoId == matched.videoId }
                                        if (matchedIndex >= 0) {
                                            playDetailSongs(latestSongs, matchedIndex)
                                        } else {
                                            playDetailSongs(listOf(matched), 0)
                                        }
                                    } else {
                                        shell.showQueueNotice(context.getString(R.string.match_retry_not_found))
                                    }
                                },
                                onFailure = {
                                    shell.showQueueNotice(context.getString(R.string.failed))
                                },
                            )
                        }
                    }
                }
            }
        },
        onSectionItemClick = { item ->
            val video = actions.shelfSong(item)?.takeIf { item.browseId == null }
            if (video != null) {
                actions.playRadio(video, QueueSource(page.title, PlaybackSourceType.BROWSE, page.browseId))
            } else {
                item.browseId?.let { id ->
                    viewModel.openDetail(
                        browseId = id,
                        title = item.title,
                        subtitle = item.subtitle,
                        thumbnailUrl = item.thumbnailUrl,
                        type = BrowseType.ALBUM,
                    )
                }
            }
        },
        onSectionItemLongPress = actions::onShelfLongPress,
        searching = shell.detailSearching && page.browseId == activeLocalPage?.browseId,
        onSearchingChange = { shell.detailSearching = it },
        onArtistClick = { id, name -> viewModel.openDetail(id, name, "Artist", null, BrowseType.ARTIST) },
        onAddSuggested = { song -> viewModel.addSuggestedSong(page.browseId, song) },
        onToggleLibrary = if (signedIn) { { viewModel.toggleLibrary(page.browseId) } } else null,
        onToggleSubscription = when {
            LocalGroups.isArtist(page.browseId) -> { { viewModel.toggleLocalArtistFavorite(page.browseId) } }
            signedIn -> { { viewModel.toggleSubscription(page.browseId) } }
            else -> null
        },
        releaseLibrary = releaseLibrary,
        onLoadReleaseLibrary = viewModel::loadReleaseLibrary,
        onToggleReleaseLibrary = if (signedIn) viewModel::toggleReleaseLibrary else null,
        songSort = songSortForBrowseId(
            detailSortKey(
                browseId = page.browseId,
                activeShelf = detailActiveShelf,
                isLocalArtist = LocalGroups.isArtist(page.browseId),
            ),
            detailSongSorts,
        ),
        folder = folder,
        contentPadding = listPadding,
        floatingBarsHeightPx = { railBarsPx(windowWidth, windowHeight, shell.floatingBarsHeight.intValue) },
        onRefreshPlaylist = if (
            PlaylistSnapshotCache.isPlaylist(page.browseId) ||
            SpotifySnapshotCache.isSpotifyPlaylist(page.browseId)
        ) {
            { viewModel.refreshPlaylist(page.browseId) }
        } else null,
        onOpenLocalGroup = { group ->
            if (group.songs.isEmpty()) {
                viewModel.openDetail(
                    browseId = group.browseId,
                    title = group.title,
                    subtitle = group.subtitle,
                    thumbnailUrl = group.thumbnailUrl,
                    type = group.type,
                )
            } else {
                viewModel.openLocalGroup(group)
            }
        },
        onLocalGroupLongPress = { group ->
            shell.openBrowseMenu(
                BrowseTarget(
                    browseId = group.browseId,
                    title = group.title,
                    subtitle = group.subtitle,
                    thumbnailUrl = group.thumbnailUrl,
                    type = group.type,
                    songs = group.songs,
                    downloadId = group.downloadId,
                ),
            )
        },
        reorder = if (reordering != null) {
            { palette ->
                DetailReorderContent(
                    reordering = reordering,
                    reorderEntries = shell.reorderEntries,
                    reorderSaving = shell.reorderSaving,
                    palette = palette,
                    bottomPadding = listPadding.calculateBottomPadding(),
                    viewModel = viewModel,
                    onSetSaving = { shell.reorderSaving = it },
                    onClearIfSame = { if (shell.reorderTarget == reordering) shell.reorderTarget = null },
                    onClose = { shell.reorderTarget = null },
                    onNotice = shell::showQueueNotice,
                    onReordered = { browseId, ordered ->
                        controller?.syncPlaylistQueueReorder(browseId, ordered.map { it.videoId })
                    },
                )
            }
        } else {
            null
        },
    )
}

internal fun firstPlayableDetailIndex(
    songs: List<Song>,
    shuffle: Boolean,
    randomIndex: (Int) -> Int = { kotlin.random.Random.nextInt(it) },
): Int? {
    if (songs.isEmpty()) return null
    if (!shuffle) {
        return songs.indexOfFirst { !it.isUnresolvedSpotify }.takeIf { it >= 0 }
    }
    val resolvedIndices = songs.indices.filter { !songs[it].isUnresolvedSpotify }
    if (resolvedIndices.isEmpty()) return null
    return resolvedIndices[randomIndex(resolvedIndices.size).coerceIn(resolvedIndices.indices)]
}

private fun playDetailPageSongs(
    page: DetailPage,
    songs: List<Song>,
    index: Int,
    withAlbum: (Song) -> Song,
    viewModel: MainViewModel,
    actions: AppPlaybackActions,
) {
    if (ListenTogether.state.value.controlsLocked) {
        actions.refusedByHost()
        return
    }
    val source = QueueSource(page.title, PlaybackSourceType.BROWSE, page.browseId)
    val selected = songs.getOrNull(index)
    val canUseBounded = (page.type == BrowseType.ALBUM || page.type == BrowseType.PLAYLIST) &&
        !page.browseId.startsWith("local:") &&
        !CastController.state.value.casting
    val useBounded = if (canUseBounded) {
        val pageKeys = (page.songs as? UiState.Success)?.data.orEmpty().map { it.contextEntryKey() }
        selected?.contextEntryKey()?.let(pageKeys.toHashSet()::contains) == true &&
            inPageOrder(songs.map { it.contextEntryKey() }, pageKeys)
    } else {
        false
    }
    val latestPage = if (useBounded) viewModel.takePlaybackContext(page.browseId) else null
    val latestSongs = latestPage
        ?.let { (it.songs as? UiState.Success)?.data.orEmpty() }
        ?.let { if (page.type == BrowseType.ALBUM) it.map(withAlbum) else it }
        ?.takeIf { it.isNotEmpty() }
    val selectedKey = selected?.contextEntryKey()
    val matchedLatestIndex = if (latestSongs != null && selectedKey != null) {
        if (latestSongs.getOrNull(index)?.contextEntryKey() == selectedKey) {
            index
        } else {
            latestSongs.indexOfFirst { it.contextEntryKey() == selectedKey }.takeIf { it >= 0 }
        }
    } else {
        null
    }
    // Only bind latestSongs when the tapped song is actually found in it; otherwise
    // keep the displayed songs list so raw index fallback never starts a different song.
    val queue = if (latestSongs != null && matchedLatestIndex != null) {
        latestSongs
    } else {
        if (page.type == BrowseType.ALBUM) songs.map(withAlbum) else songs
    }
    if (queue.isEmpty()) return
    val queueIndex = matchedLatestIndex ?: index
    actions.playFrom(
        queue,
        queueIndex.coerceIn(queue.indices),
        source,
        boundedContext = useBounded && (latestSongs == null || matchedLatestIndex != null),
        continuationToken = latestPage?.continuation ?: page.continuation,
    )
}

/** Returns a synthetic reorder target for Liked Music (`VLLM`) when signed in. */
internal fun likedReorderPlaylist(
    target: BrowseTarget,
    signedIn: Boolean,
    context: Context,
): UserPlaylist? {
    if (!signedIn || target.browseId != YtMusicRepository.LIKED_MUSIC) return null
    return UserPlaylist(
        playlistId = "LM",
        title = target.title.ifBlank { context.getString(R.string.auto_liked) },
        subtitle = target.subtitle,
        thumbnailUrl = target.thumbnailUrl,
    )
}


@Composable
internal fun DetailReorderContent(
    reordering: UserPlaylist,
    reorderEntries: UiState<List<Song>>,
    reorderSaving: Boolean,
    palette: ArtworkPalette,
    bottomPadding: Dp,
    viewModel: MainViewModel,
    onSetSaving: (Boolean) -> Unit,
    onClearIfSame: () -> Unit,
    onClose: () -> Unit,
    onNotice: (String) -> Unit,
    onReordered: (String, List<Song>) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    ReorderPlaylistPage(
        playlist = reordering,
        entries = reorderEntries,
        saving = reorderSaving,
        palette = palette,
        contentPadding = PaddingValues(bottom = bottomPadding),
        onClose = onClose,
        onResetOrder = when {
            reordering.browseId == YtMusicRepository.LIKED_MUSIC && viewModel.hasCustomLikedOrder() -> {
                {
                    onSetSaving(true)
                    viewModel.resetLikedOrder(
                        onOrderRestored = { natural ->
                            onReordered(YtMusicRepository.LIKED_MUSIC, natural)
                        },
                    ) {
                        onSetSaving(false)
                        onClearIfSame()
                    }
                }
            }
            viewModel.hasCustomPlaylistOrder(reordering.customOrderBrowseId()) -> {
                {
                    val browseId = reordering.customOrderBrowseId()
                    onSetSaving(true)
                    viewModel.resetCustomPlaylistOrder(
                        browseId = browseId,
                        onOrderRestored = { natural ->
                            onReordered(browseId, natural)
                        },
                    ) {
                        onSetSaving(false)
                        onClearIfSame()
                    }
                }
            }
            else -> null
        },
        onSave = { original, reordered ->
            val browseId = reordering.customOrderBrowseId()
            val isLocalCustomOrder =
                SpotifySnapshotCache.isSpotifyPlaylist(browseId) ||
                    reordering.playlistId.startsWith(CUSTOM_ORDER_PLAYLIST_PREFIX)
            if (OfflinePlaylists.isOfflinePlaylist(reordering.playlistId)) {
                onSetSaving(true)
                scope.launch {
                    val saved = withContext(Dispatchers.Default) {
                        OfflinePlaylists.reorder(reordering.playlistId, reordered, originalSnapshot = original)
                    }
                    onSetSaving(false)
                    onNotice(context.getString(if (saved) R.string.playlist_reordered else R.string.reorder_failed))
                    if (saved) {
                        onReordered(browseId, reordered)
                        onClearIfSame()
                    }
                }
            } else if (LocalPlaylistStore.isImportedPlaylist(reordering.playlistId)) {
                onSetSaving(true)
                scope.launch {
                    val saved = withContext(Dispatchers.Default) {
                        LocalPlaylistStore.reorder(
                            id = reordering.playlistId,
                            reordered = reordered,
                            originalSnapshot = original,
                        )
                    }
                    onSetSaving(false)
                    onNotice(context.getString(if (saved) R.string.playlist_reordered else R.string.reorder_failed))
                    if (saved) {
                        onReordered(browseId, reordered)
                        onClearIfSame()
                    }
                }
            } else if (isLocalCustomOrder) {
                onSetSaving(true)
                viewModel.saveCustomPlaylistOrder(browseId, reordered) { saved ->
                    onSetSaving(false)
                    onNotice(context.getString(if (saved) R.string.playlist_reordered else R.string.reorder_failed))
                    if (saved) {
                        onReordered(browseId, reordered)
                        onClearIfSame()
                    }
                }
            } else {
                onSetSaving(true)
                viewModel.reorderPlaylist(reordering, original, reordered) { saved ->
                    onSetSaving(false)
                    onNotice(context.getString(if (saved) R.string.playlist_reordered else R.string.reorder_failed))
                    if (saved) {
                        onReordered(browseId, reordered)
                        onClearIfSame()
                    }
                }
            }
        },
    )
}

internal const val CUSTOM_ORDER_PLAYLIST_PREFIX = "custom_order:"

internal fun UserPlaylist.customOrderBrowseId(): String =
    if (playlistId.startsWith(CUSTOM_ORDER_PLAYLIST_PREFIX)) {
        playlistId.removePrefix(CUSTOM_ORDER_PLAYLIST_PREFIX)
    } else {
        effectiveBrowseId()
    }

internal fun localReorderTarget(
    target: BrowseTarget,
    importEditable: LocalPlaylist?,
): Pair<UserPlaylist, List<Song>>? {
    val offline = OfflinePlaylists.get(target.browseId)?.takeIf { it.songs.size > 1 }
    if (offline != null) {
        return UserPlaylist(
            playlistId = offline.browseId,
            title = offline.title,
            subtitle = "",
            thumbnailUrl = target.thumbnailUrl,
        ) to offline.songs
    }
    val imported = importEditable?.takeIf { it.songs.size > 1 }
    if (imported != null) {
        return UserPlaylist(
            playlistId = imported.browseId,
            title = imported.title,
            subtitle = "",
            thumbnailUrl = target.thumbnailUrl,
        ) to imported.songs
    }
    val browseId = target.browseId ?: return null
    val isCustomOrderEligible = target.type == BrowseType.PLAYLIST &&
        target.songs.size > 1 &&
        (SpotifySnapshotCache.isSpotifyPlaylist(browseId) ||
            PlaylistSnapshotCache.isPlaylist(browseId))
    if (!isCustomOrderEligible) return null
    return UserPlaylist(
        playlistId = "$CUSTOM_ORDER_PLAYLIST_PREFIX$browseId",
        title = target.title,
        subtitle = target.subtitle,
        thumbnailUrl = target.thumbnailUrl,
    ) to target.songs
}
