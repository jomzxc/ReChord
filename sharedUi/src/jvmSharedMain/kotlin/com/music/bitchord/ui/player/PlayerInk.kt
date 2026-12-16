package com.music.bitchord.ui.player

import com.music.bitchord.ui.theme.BrandPalette
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** Every word and control in the player: cream, whatever the cover's colours are. */
internal val PlayerInk = BrandPalette.Cream

/** Stands for "this cover gave no colour". A marker, never drawn as it is. */
internal val NoArtworkInk = Color.White

internal fun Color.isNoArtworkInk(): Boolean = this == Color.Unspecified || this == NoArtworkInk

/**
 * The cover's own colour, for what is made from it: the backdrop, the record,
 * the tape. Text and controls use [PlayerInk].
 */
internal val LocalPlayerAccent = compositionLocalOf { NoArtworkInk }

/**
 * Last resolved album ink survives expanded-player disposal during collapse.
 * It is only replaced by actual artwork color, never a loading placeholder.
 */
internal object PlayerAccentMemory {
    var lastResolved by mutableStateOf(NoArtworkInk)
}
