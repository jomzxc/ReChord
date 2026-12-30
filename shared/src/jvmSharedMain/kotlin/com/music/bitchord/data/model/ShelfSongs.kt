package com.music.bitchord.data.model

import com.music.bitchord.data.innertube.InnertubeParser

/**
 * The track a song card stands for, or null if the card is a collection.
 *
 * The card's own subtitle is billed as "Song • Chelsea Wolfe"; only the
 * credit belongs in the field the player, mini player and everything
 * downstream read.
 */
fun ShelfItem.toSong(): Song? = videoId?.let { id ->
    Song(
        videoId = id,
        title = title,
        artist = InnertubeParser.artistFromSubtitle(subtitle),
        thumbnailUrl = thumbnailUrl,
        isVideo = isVideo,
    )
}

private val YOUTUBE_VIDEO_ID = Regex("[A-Za-z0-9_-]{11}")

/**
 * Whether YouTube Music knows this track by its id, so it can go in one of the
 * account's playlists. An add-on's track, a file on this device or a server,
 * and a Spotify track still being matched all carry ids of their own.
 */
val Song.hasYouTubeId: Boolean get() = YOUTUBE_VIDEO_ID.matches(videoId)
