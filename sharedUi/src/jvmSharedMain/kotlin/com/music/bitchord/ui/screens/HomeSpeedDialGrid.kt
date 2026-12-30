package com.music.bitchord.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import com.music.bitchord.ui.components.glass.ReChordGlassModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.home_speed_dial
import com.music.bitchord.sharedui.resources.more
import com.music.bitchord.sharedui.resources.pinned
import com.music.bitchord.sharedui.resources.play_next
import com.music.bitchord.sharedui.resources.speed_dial_pin
import com.music.bitchord.sharedui.resources.speed_dial_unpin
import com.music.bitchord.ui.components.PAGE_GUTTER
import com.music.bitchord.ui.components.SearchPlayingBars
import com.music.bitchord.ui.components.SelectionTick
import com.music.bitchord.ui.components.songPick
import com.music.bitchord.ui.components.contextClick
import com.music.bitchord.ui.components.glass.GlassSurfaceRole
import com.music.bitchord.ui.components.glass.rechordGlassArtworkOverlay
import com.music.bitchord.ui.components.glass.rememberGlassSurfaceSpec
import com.music.bitchord.ui.player.rememberRemoteArtworkUrl
import com.music.bitchord.ui.effects.tactileCardPress
import com.music.bitchord.ui.graphics.rememberCompactArtworkRequest
import com.music.bitchord.ui.icons.BitChordIcons
import com.music.bitchord.ui.icons.rounded.PlaylistPlay
import com.music.bitchord.ui.theme.reChordAccentOr
import org.jetbrains.compose.resources.stringResource

private val SpeedDialTileShape = RoundedCornerShape(12.dp)
private val SpeedDialGridGap = 10.dp
private val SpeedDialLandscapeTileSize = 112.dp
private const val SPEED_DIAL_COLUMNS = 3

/**
 * Home Speed Dial section:
 * - Portrait: static `Column` of up to 3 `Row`s x 3 square tiles (never a
 *   nested lazy grid inside Home's `LazyColumn`).
 * - Landscape (`isLandscape`): compact horizontal `LazyRow` strip.
 * - Long-pressing any tile opens a safe-inset action sheet for Pin/Unpin,
 *   Play Next, and optional full track menu.
 * - Hidden completely when [songs] is empty.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeSpeedDialGrid(
    songs: List<Song>,
    pinnedIds: Set<String>,
    currentSong: Song?,
    isPlaying: Boolean,
    isLandscape: Boolean,
    onSongClick: (Song) -> Unit,
    onTogglePin: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onMoreOptions: ((Song) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (songs.isEmpty()) return
    var menuSong by remember { mutableStateOf<Song?>(null) }

    Column(modifier = modifier.padding(bottom = 24.dp)) {
        SectionHeader(stringResource(Res.string.home_speed_dial))
        if (isLandscape) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                horizontalArrangement = Arrangement.spacedBy(SpeedDialGridGap),
            ) {
                items(songs, key = { "speed-dial:${it.videoId}" }) { song ->
                    SpeedDialTile(
                        song = song,
                        isPinned = song.videoId in pinnedIds,
                        isCurrent = currentSong?.videoId == song.videoId,
                        isPlaying = isPlaying,
                        onClick = { onSongClick(song) },
                        onLongPress = { menuSong = song },
                        modifier = Modifier.size(SpeedDialLandscapeTileSize),
                    )
                }
            }
        } else {
            val rows = remember(songs) { songs.chunked(SPEED_DIAL_COLUMNS) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PAGE_GUTTER),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SpeedDialGridGap),
                ) {
                    rows.forEach { rowSongs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SpeedDialGridGap),
                        ) {
                            rowSongs.forEach { song ->
                                SpeedDialTile(
                                    song = song,
                                    isPinned = song.videoId in pinnedIds,
                                    isCurrent = currentSong?.videoId == song.videoId,
                                    isPlaying = isPlaying,
                                    onClick = { onSongClick(song) },
                                    onLongPress = { menuSong = song },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                                )
                            }
                            repeat(SPEED_DIAL_COLUMNS - rowSongs.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    menuSong?.let { target ->
        val pinned = target.videoId in pinnedIds
        SpeedDialActionSheet(
            song = target,
            isPinned = pinned,
            onDismiss = { menuSong = null },
            onTogglePin = {
                menuSong = null
                onTogglePin(target)
            },
            onPlayNext = {
                menuSong = null
                onPlayNext(target)
            },
            onMoreOptions = onMoreOptions?.let { openMenu ->
                {
                    menuSong = null
                    openMenu(target)
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpeedDialTile(
    song: Song,
    isPinned: Boolean,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pick = songPick(song)
    val interactionSource = remember { MutableInteractionSource() }
    val isRemoteFile = song.videoId.startsWith("smb:") || song.videoId.startsWith("webdav:")
    val artModel: Any? = if (song.localUri != null && !isRemoteFile) {
        val localUrl = song.localAlbumArtwork?.takeIf(String::isNotBlank) ?: song.thumbnailUrl
        rememberCompactArtworkRequest(
            localUrl,
            CARD_ART_PX,
            opaque = localUrl?.startsWith("localcover:") == true,
        )
    } else {
        rememberCompactArtworkRequest(
            rememberRemoteArtworkUrl(song)?.artworkAt(CARD_ART_PX) ?: song.thumbnailUrl.artworkAt(CARD_ART_PX),
            CARD_ART_PX,
        )
    }

    val cardSpec = rememberGlassSurfaceSpec(role = GlassSurfaceRole.CARD)
    Box(
        modifier = modifier
            .tactileCardPress(interactionSource)
            .clip(SpeedDialTileShape)
            .background(cardSpec.fillColor, SpeedDialTileShape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = pick?.toggle ?: onClick,
                onLongClick = pick?.toggle ?: onLongPress,
            )
            .contextClick(pick?.toggle ?: onLongPress),
    ) {
        AsyncImage(
            model = artModel,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Transparent,
                            0.48f to Color.Black.copy(alpha = 0.14f),
                            1.00f to Color.Black.copy(alpha = 0.80f),
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .rechordGlassArtworkOverlay(SpeedDialTileShape),
        )
        if (pick != null) {
            // In the pin's corner, whose place it takes while songs are being selected.
            SelectionTick(
                selected = pick.selected,
                onArtwork = true,
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
            )
        } else if (isPinned) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.56f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = BitChordIcons.Pin,
                    contentDescription = stringResource(Res.string.pinned),
                    tint = Color.White,
                    modifier = Modifier.size(11.dp),
                )
            }
        }
        if (isCurrent) {
            SearchPlayingBars(
                modifier = Modifier.align(Alignment.Center),
                isPlaying = isPlaying,
            )
        }
        Text(
            text = song.title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedDialActionSheet(
    song: Song,
    isPinned: Boolean,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onPlayNext: () -> Unit,
    onMoreOptions: (() -> Unit)?,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = reChordAccentOr(MaterialTheme.colorScheme.primary)
    val isRemoteFile = song.videoId.startsWith("smb:") || song.videoId.startsWith("webdav:")
    val artModel: Any? = if (song.localUri != null && !isRemoteFile) {
        val localUrl = song.localAlbumArtwork?.takeIf(String::isNotBlank) ?: song.thumbnailUrl
        rememberCompactArtworkRequest(localUrl, ROW_ART_PX, opaque = localUrl?.startsWith("localcover:") == true)
    } else {
        rememberCompactArtworkRequest(
            rememberRemoteArtworkUrl(song)?.artworkAt(ROW_ART_PX) ?: song.thumbnailUrl.artworkAt(ROW_ART_PX),
            ROW_ART_PX,
        )
    }

    // Outer horizontal + top safe insets keep the sheet clear of cutouts/landscape nav bars;
    // bottom navigationBars inset sits inside the centered sheet column per ReChord inset rules.
    ReChordGlassModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        modifier = Modifier.windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
        ),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                .padding(bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PAGE_GUTTER, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = artModel,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (song.artist.isNotBlank()) {
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = PAGE_GUTTER),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            )
            SpeedDialActionRow(
                icon = BitChordIcons.Pin,
                label = stringResource(if (isPinned) Res.string.speed_dial_unpin else Res.string.speed_dial_pin),
                tint = if (isPinned) accent else MaterialTheme.colorScheme.onBackground,
                onClick = onTogglePin,
            )
            SpeedDialActionRow(
                icon = Icons.Rounded.PlaylistPlay,
                label = stringResource(Res.string.play_next),
                tint = MaterialTheme.colorScheme.onBackground,
                onClick = onPlayNext,
            )
            if (onMoreOptions != null) {
                SpeedDialActionRow(
                    icon = Icons.Rounded.MoreVert,
                    label = stringResource(Res.string.more),
                    tint = MaterialTheme.colorScheme.onBackground,
                    onClick = onMoreOptions,
                )
            }
        }
    }
}

@Composable
private fun SpeedDialActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = PAGE_GUTTER, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
