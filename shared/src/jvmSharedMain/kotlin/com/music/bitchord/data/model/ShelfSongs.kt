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
