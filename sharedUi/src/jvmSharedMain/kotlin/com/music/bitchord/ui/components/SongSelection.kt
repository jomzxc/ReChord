package com.music.bitchord.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.isUnresolvedSpotify

/**
 * Songs picked to be acted on together, from any page: the picks outlive the
 * page they were made on, so one selection can take in Home, an album and a
 * search. Held by the app rather than a screen for that reason.
 *
 * Selecting is having something selected — unticking the last song ends it.
 */
@Stable
class SongSelection {
    /** By video id, in the order they were picked. */
    private var picked by mutableStateOf<Map<String, Song>>(emptyMap())

    /** Derived, so a page that only asks this isn't drawn again for every tick. */
    val selecting: Boolean by derivedStateOf { picked.isNotEmpty() }
    val size: Int get() = picked.size
    val songs: List<Song> get() = picked.values.toList()

    operator fun contains(videoId: String): Boolean = videoId in picked

    /** Whether there is nothing left in [songs] to pick. */
    fun hasAll(songs: List<Song>): Boolean = songs.all { it.videoId in picked || !it.canBePicked }

    fun toggle(song: Song) {
        if (song.videoId in picked) picked = picked - song.videoId else addAll(listOf(song))
    }

    /** Songs already picked keep their place; ones that cannot be acted on are left out. */
    fun addAll(songs: List<Song>) {
        val fresh = songs.filter { it.canBePicked && it.videoId !in picked }
        if (fresh.isNotEmpty()) picked = picked + fresh.associateBy { it.videoId }
    }

    fun remove(videoIds: Set<String>) {
        picked = picked - videoIds
    }

    fun clear() {
        picked = emptyMap()
    }
}

/** A Spotify track with no YouTube Music match yet can't be played, queued or filed. */
val Song.canBePicked: Boolean get() = !isUnresolvedSpotify

/**
 * The selection the song rows and cards on this page answer to. Null where
 * there is none: on the TV, and in a device folder, which has its own.
 */
val LocalSongSelection = staticCompositionLocalOf<SongSelection?> { null }

/** How one row stands in the selection under way, and what a tap on it does. */
@Stable
class SongPick internal constructor(val selected: Boolean, val toggle: () -> Unit)

/**
 * [song]'s place in the selection under way, or null when the row should behave
 * as it always does: nothing is being selected, or it isn't a song that can be.
 */
@Composable
fun songPick(song: Song?): SongPick? {
    val selection = LocalSongSelection.current ?: return null
    if (song == null || !selection.selecting || !song.canBePicked) return null
    // Derived per row, so a tick redraws the row it is on and not every row.
    val picked by remember(selection, song.videoId) { derivedStateOf { song.videoId in selection } }
    return SongPick(picked) { selection.toggle(song) }
}

/**
 * The tick a row or card wears in place of its ⋮ while songs are being
 * selected: filled once picked, an empty ring until then. [onArtwork] sets it
 * on a disc, for a card that draws it over a cover. It also tells a screen
 * reader whether the row is selected, being read as part of it.
 */
@Composable
fun SelectionTick(
    selected: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    ringTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onArtwork: Boolean = false,
) {
    Box(
        modifier = modifier
            .size(if (onArtwork) 26.dp else 22.dp)
            .semantics { this.selected = selected }
            .then(
                if (onArtwork) {
                    Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) tint else ringTint.copy(alpha = 0.55f),
            modifier = Modifier.size(22.dp),
        )
    }
}
