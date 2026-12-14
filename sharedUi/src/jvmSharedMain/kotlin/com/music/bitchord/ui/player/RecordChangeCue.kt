package com.music.bitchord.ui.player

/**
 * Hint from the playback layer that the queue moved on by itself (the previous song
 * ran to its end), so the Vinyl layout can play its full record change instead of the quick
 * skip swap.
 *
 * The controller reports a transition before the `onEvents` that publishes the new song, so the
 * value is always written before [AlternateTrackSwipe.update] reads it for that song. Every
 * transition overwrites it (with `null` for a skip), so it is only read, never cleared: several
 * swipe states (Vinyl, Default cover) may check the same change. It is a plain field rather than
 * a flow on purpose: nothing should recompose when it changes.
 */
object RecordChangeCue {
    @Volatile
    private var autoAdvancedTo: String? = null

    /** Records that playback advanced by itself to the item with [mediaId]; `null` clears it. */
    fun markAutoAdvance(mediaId: String?) {
        autoAdvancedTo = mediaId
    }

    /** True if the most recent track change was playback advancing by itself to [mediaId]. */
    internal fun advancedTo(mediaId: String): Boolean = autoAdvancedTo == mediaId
}
