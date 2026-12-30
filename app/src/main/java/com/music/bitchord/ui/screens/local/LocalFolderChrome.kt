package com.music.bitchord.ui.screens.local

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.music.bitchord.ui.icons.automirrored.rounded.PlaylistAdd
import com.music.bitchord.ui.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Delete
import com.music.bitchord.ui.icons.rounded.Download
import com.music.bitchord.ui.icons.rounded.ErrorOutline
import com.music.bitchord.ui.icons.rounded.FileUpload
import com.music.bitchord.ui.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.R
import com.music.bitchord.data.local.LocalLibraryIndex
import com.music.bitchord.data.playlists.OfflinePlaylists
import com.music.bitchord.data.playlists.PlaylistFileParser
import com.music.bitchord.data.model.Song
import com.music.bitchord.ui.components.PAGE_GUTTER
import com.music.bitchord.ui.components.glass.rechordGlassCard
import com.music.bitchord.ui.icons.BitChordIcons
import com.music.bitchord.ui.theme.AccentRed
import com.music.bitchord.ui.theme.ArtworkPalette
import kotlinx.coroutines.launch
import com.music.bitchord.ui.components.SelectionAction
import com.music.bitchord.ui.components.SelectionBar
import com.music.bitchord.ui.icons.automirrored.rounded.PlaylistPlay
import com.music.bitchord.ui.icons.rounded.Cached
import com.music.bitchord.ui.icons.rounded.Shuffle
import com.music.bitchord.ui.icons.rounded.StarBorder
import com.music.bitchord.ui.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Share
import dev.chrisbanes.haze.HazeState

/**
 * First-time opt-in view shown before Local Music has been scanned.
 * Features a centered search icon with "Search all folders" and "Search specific
 * folders" actions below it, adapting cleanly to Landscape DAPs and Car Head-Units.
 */
@Composable
internal fun LocalMusicSetupView(
    palette: ArtworkPalette,
    onSearchAll: (() -> Unit)?,
    onSearchSpecific: (() -> Unit)?,
) {
    val scheme = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER, vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        val compactLandscape = maxWidth >= 520.dp
        Column(
            modifier = Modifier
                .widthIn(max = if (compactLandscape) 520.dp else 360.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(if (compactLandscape) 64.dp else 80.dp)
                    .rechordGlassCard(CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.onBackground,
                    modifier = Modifier.size(if (compactLandscape) 32.dp else 40.dp),
                )
            }

            Spacer(Modifier.height(if (compactLandscape) 12.dp else 18.dp))

            Text(
                text = stringResource(R.string.local_setup_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.onBackground,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.local_setup_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onBackgroundVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(if (compactLandscape) 16.dp else 24.dp))

            if (onSearchAll != null) {
                Button(
                    onClick = onSearchAll,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary,
                    ),
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
                ) {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = scheme.onPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.local_search_all_folders),
                        color = scheme.onPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (onSearchSpecific != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .rechordGlassCard(CircleShape)
                        .clickable(role = Role.Button, onClick = onSearchSpecific)
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = palette.onBackground,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.local_search_specific_folders),
                        color = palette.onBackground,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Prominent progress card shown at the top of Local Music while discovering or
 * indexing tracks (e.g. "Adding music 124 out of 2,480"), or when external
 * storage is temporarily unmounted / SAF permissions have expired.
 */
@Composable
internal fun LocalScanProgressBanner(
    progress: LocalLibraryIndex.ScanProgress,
    palette: ArtworkPalette,
    onRetry: (() -> Unit)?,
    onCancel: (() -> Unit)?,
    onManageFolders: (() -> Unit)?,
) {
    val cardShape = RoundedCornerShape(16.dp)
    CompositionLocalProvider(LocalContentColor provides palette.onBackground) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER, vertical = 8.dp)
            .rechordGlassCard(cardShape),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (progress.phase) {
                    LocalLibraryIndex.ScanPhase.DISCOVERING -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = palette.onBackground,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (progress.discovered > 0) {
                                stringResource(R.string.local_scan_discovering, progress.discovered)
                            } else {
                                stringResource(R.string.local_scan_running)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = palette.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    LocalLibraryIndex.ScanPhase.INDEXING -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = palette.onBackground,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(
                                R.string.local_scan_adding_progress,
                                progress.processed.coerceAtLeast(1).coerceAtMost(progress.total.coerceAtLeast(1)),
                                progress.total.coerceAtLeast(1),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = palette.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    LocalLibraryIndex.ScanPhase.BUILDING_INDEX -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = palette.onBackground,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.local_scan_building_index),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = palette.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    LocalLibraryIndex.ScanPhase.UNAVAILABLE -> {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = AccentRed,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.local_scan_unavailable),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = palette.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (onRetry != null) {
                            TextButton(
                                onClick = onRetry,
                                colors = ButtonDefaults.textButtonColors(contentColor = palette.onBackground),
                            ) {
                                Text(
                                    text = stringResource(R.string.retry),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    LocalLibraryIndex.ScanPhase.IDLE -> {
                        if (progress.revokedFolders.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = AccentRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.local_folder_permission_expired),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = palette.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (onManageFolders != null) {
                                TextButton(
                                    onClick = onManageFolders,
                                    colors = ButtonDefaults.textButtonColors(contentColor = palette.onBackground),
                                ) {
                                    Text(
                                        text = stringResource(R.string.local_manage_folders),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                if (progress.isActive && onCancel != null) {
                    TextButton(
                        onClick = onCancel,
                        colors = ButtonDefaults.textButtonColors(contentColor = palette.onBackgroundVariant),
                    ) {
                        Text(
                            text = stringResource(R.string.local_scan_cancel),
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (progress.phase == LocalLibraryIndex.ScanPhase.DISCOVERING ||
                progress.phase == LocalLibraryIndex.ScanPhase.BUILDING_INDEX
            ) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = palette.onBackground,
                    trackColor = palette.onBackground.copy(alpha = 0.18f),
                )
            } else if (progress.phase == LocalLibraryIndex.ScanPhase.INDEXING && progress.total > 0) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (progress.processed.toFloat() / progress.total.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = palette.onBackground,
                    trackColor = palette.onBackground.copy(alpha = 0.18f),
                )
            }
            val bigLibrary = progress.total > 1_000 || progress.discovered > 1_000
            if (bigLibrary && progress.isActive) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.local_scan_large_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.onBackgroundVariant,
                )
            }
        }
    }
    }
}

@Composable
internal fun LocalBackgroundStatusLine(
    palette: ArtworkPalette,
    scanActive: Boolean,
) {
    val isClearing by LocalLibraryIndex.clearing.collectAsStateWithLifecycle()
    val artworkProgress by LocalLibraryIndex.artworkProgress.collectAsStateWithLifecycle()
    val text = when {
        isClearing -> stringResource(R.string.local_clearing_library)
        !scanActive && artworkProgress != null -> {
            val (done, total) = artworkProgress!!
            stringResource(R.string.local_caching_artwork, done, total)
        }
        else -> null
    } ?: return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(12.dp),
            strokeWidth = 1.5.dp,
            color = palette.onBackgroundVariant,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = palette.onBackgroundVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun NewPlaylistRow(palette: ArtworkPalette, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .rechordGlassCard(shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                BitChordIcons.Plus,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = stringResource(R.string.new_playlist),
            style = MaterialTheme.typography.titleMedium,
            color = palette.onBackground,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun ImportPlaylistRow(palette: ArtworkPalette, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .rechordGlassCard(shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.FolderOpen,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.import_playlist),
                style = MaterialTheme.typography.titleMedium,
                color = palette.onBackground,
            )
            Text(
                text = stringResource(R.string.import_playlist_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = palette.onBackgroundVariant,
            )
        }
    }
}

/** Document picker launcher for importing `.m3u`/`.m3u8`/`.pls`/`.xspf`/`.wpl`/`.cue` files. */
@Composable
internal fun rememberLocalPlaylistImportLauncher(): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val message = PlaylistFileParser.importFromUri(context, uri)
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
    return {
        runCatching { launcher.launch(arrayOf("*/*")) }.onFailure {
            Toast.makeText(
                context,
                context.getString(R.string.import_playlist_failed),
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
}

/** SAF Save-document launcher for exporting a local playlist as UTF-8 `.m3u8`. */
@Composable
internal fun rememberLocalPlaylistExportLauncher(): (String, String, List<Song>) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingBrowseId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingName by rememberSaveable { mutableStateOf("Playlist") }
    var pendingFallbackSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("audio/x-mpegurl"),
    ) { uri ->
        val browseId = pendingBrowseId
        val name = pendingName
        val fallbackSongs = pendingFallbackSongs
        pendingBrowseId = null
        pendingFallbackSongs = emptyList()
        if (uri == null) return@rememberLauncherForActivityResult
        // Re-resolve live playlist tracks from OfflinePlaylists so Activity recreation during SAF dialog still exports.
        val songs = browseId?.let { OfflinePlaylists.get(it)?.songs }?.takeIf { it.isNotEmpty() } ?: fallbackSongs
        if (songs.isEmpty()) {
            Toast.makeText(
                context,
                context.getString(R.string.export_playlist_failed),
                Toast.LENGTH_SHORT,
            ).show()
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val ok = PlaylistFileParser.exportToUri(context, uri, songs)
            val msg = if (ok) {
                context.getString(R.string.export_playlist_success, name)
            } else {
                context.getString(R.string.export_playlist_failed)
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }
    return { browseId, title, songs ->
        if (songs.isNotEmpty()) {
            val safeName = title.trim().ifEmpty { "Playlist" }.replace(Regex("[\\\\/:*?\"<>|]"), "_")
            pendingBrowseId = browseId
            pendingName = title.trim().ifEmpty { "Playlist" }
            pendingFallbackSongs = songs
            runCatching { launcher.launch("$safeName.m3u8") }.onFailure {
                pendingBrowseId = null
                pendingFallbackSongs = emptyList()
                Toast.makeText(
                    context,
                    context.getString(R.string.export_playlist_failed),
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }
}

/**
 * The device folder's selection, in the app's one [SelectionBar]: what the
 * folder offers most as buttons, the rest behind its ⋮.
 */
@Composable
internal fun LocalFolderSelectionBar(
    folder: LocalFolder,
    state: LocalFolderState,
    /** Every track in the folder, which the selection is resolved against whichever tab is open. */
    allSongs: List<Song>,
    /** The tracks on show, for Select all. */
    songs: List<Song>,
    compact: Boolean,
    hazeState: HazeState,
) {
    val selectedIds = state.selectedIds
    val chosen = remember(allSongs, selectedIds) { allSongs.filter { it.videoId in selectedIds } }
    // Kept through the bar's way out, when there is nothing selected to count.
    val lastCount = remember { intArrayOf(0) }
    if (selectedIds.isNotEmpty()) lastCount[0] = selectedIds.size
    // Everything but the playlist picker acts at once, so the selection is done with.
    fun act(action: (List<Song>) -> Unit): () -> Unit = {
        state.clear()
        action(chosen)
    }
    val buttons = buildList {
        folder.onAddToPlaylist?.let { add ->
            // Only once they are in: a picker backed out of leaves them selected.
            add(SelectionAction(Icons.AutoMirrored.Rounded.PlaylistAdd, stringResource(R.string.add_to_playlist)) {
                add(chosen, state::keepOnly)
            })
        }
        folder.onAddToQueue?.let {
            add(SelectionAction(Icons.AutoMirrored.Rounded.QueueMusic, stringResource(R.string.add_to_queue), onClick = act(it)))
        }
        folder.onUpload?.let {
            add(SelectionAction(Icons.Rounded.FileUpload, stringResource(R.string.upload_to_webdav), onClick = act(it)))
        }
        folder.onDownload?.let {
            add(SelectionAction(Icons.Rounded.Download, stringResource(R.string.download), onClick = act(it)))
        }
        folder.onRemoveFromCache?.let {
            add(SelectionAction(Icons.Rounded.Delete, stringResource(R.string.cached_song_remove), destructive = true, onClick = act(it)))
        }
        folder.onDelete?.let {
            add(SelectionAction(Icons.Rounded.Delete, stringResource(R.string.delete), destructive = true, onClick = act(it)))
        }
    }
    val overflow = buildList {
        // Invert needs tracks to flip, so it is not offered while albums or artists are selected.
        if (state.selectedGroups.isEmpty() && songs.isNotEmpty()) {
            add(SelectionAction(Icons.Rounded.Cached, stringResource(R.string.local_invert_selection)) { state.invert(songs) })
        }
        folder.onPlayNext?.let {
            add(SelectionAction(Icons.AutoMirrored.Rounded.PlaylistPlay, stringResource(R.string.play_next), onClick = act(it)))
        }
        folder.onShuffleSelected?.let {
            add(SelectionAction(Icons.Rounded.Shuffle, stringResource(R.string.local_shuffle_selected), onClick = act(it)))
        }
        folder.onFavoriteSelected?.let {
            add(SelectionAction(Icons.Rounded.StarBorder, stringResource(R.string.local_favorite_selected), onClick = act(it)))
        }
        folder.onShareSelected?.let {
            add(SelectionAction(Icons.Rounded.Share, stringResource(R.string.local_share_files), onClick = act(it)))
        }
        folder.onRemoveFromLibrary?.let {
            add(SelectionAction(Icons.Rounded.VisibilityOff, stringResource(R.string.local_remove_from_library), onClick = act(it)))
        }
        folder.onDeleteFromDevice?.let {
            add(SelectionAction(Icons.Rounded.Delete, stringResource(R.string.local_delete_from_device), destructive = true, onClick = act(it)))
        }
    }
    SelectionBar(
        count = if (selectedIds.isNotEmpty()) selectedIds.size else lastCount[0],
        onClose = state::clear,
        onSelectAll = { state.selectAll(songs) }.takeIf { songs.isNotEmpty() },
        allSelected = songs.all { it.videoId in selectedIds },
        actions = buttons,
        overflow = overflow,
        compact = compact,
        hazeState = hazeState,
    )
}
