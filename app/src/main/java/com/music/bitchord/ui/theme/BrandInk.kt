package com.music.bitchord.ui.theme

import androidx.compose.ui.graphics.toArgb

/*
 * The brand's fixed colours for what is painted on a Canvas to be shared: the
 * Replay posters and the lyrics cards, which are artwork and have no theme.
 */

/** Cream at [alpha], 0..255. */
internal fun creamInk(alpha: Int): Int = BrandPalette.Cream.copy(alpha = alpha / 255f).toArgb()

/** The layer under words on a cover, at [alpha], 0..255. */
internal fun scrimInk(alpha: Int): Int = ArtScrim.copy(alpha = alpha / 255f).toArgb()
