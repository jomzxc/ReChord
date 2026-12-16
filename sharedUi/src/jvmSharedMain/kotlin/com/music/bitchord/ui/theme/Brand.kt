package com.music.bitchord.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * ReChorded's colours, named as they are in brand-guide/BRAND.md.
 *
 * This file is the only place the brand's hex values are written. Everything
 * else asks for a colour by its job: `MaterialTheme.brand.accent`, or the
 * Material role that [materialScheme] maps onto a token. BrandTokensTest holds
 * the values here to brand-guide/tokens.json.
 */

/** The colours that never change between themes. */
object BrandPalette {
    val Teal = Color(0xFF163F47)
    val Cream = Color(0xFFF4E9D0)
    val Coral = Color(0xFFF08A6C)
    val Mint = Color(0xFF9CCFC1)
    val Butter = Color(0xFFF2C879)
}

/** One theme's worth of brand tokens. */
@Immutable
data class BrandColors(
    val isDark: Boolean,
    /** App background. */
    val bg: Color,
    /** Anything that sits above the background: cards, sheets, menus. */
    val surface: Color,
    /** Anything set into the background: inputs, progress tracks. */
    val surfaceSunken: Color,
    val text: Color,
    /** Artist names, times, captions. */
    val textMuted: Color,
    /** Decorative dividers only, not control borders. */
    val line: Color,
    /** Borders people need to see: inputs, checkboxes. */
    val border: Color,
    /** Fill of the one main action on a screen, with [onAccent] on top. */
    val accent: Color,
    val onAccent: Color,
    /** Orange-family text, links, progress fills and small icons. */
    val accentStrong: Color,
    /** A block in the opposite colour, such as a toast. */
    val inverse: Color,
    val onInverse: Color,
    val focus: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
)

val LightBrand = BrandColors(
    isDark = false,
    bg = Color(0xFFF4E9D0),
    surface = Color(0xFFFBF5E7),
    surfaceSunken = Color(0xFFE9DCBE),
    text = Color(0xFF163F47),
    textMuted = Color(0xFF48605F),
    line = Color(0xFFCFC09C),
    border = Color(0xFF6F7F79),
    accent = Color(0xFFF08A6C),
    onAccent = Color(0xFF163F47),
    accentStrong = Color(0xFFA8401F),
    inverse = Color(0xFF163F47),
    onInverse = Color(0xFFF4E9D0),
    focus = Color(0xFF163F47),
    success = Color(0xFF2B6139),
    warning = Color(0xFF785000),
    error = Color(0xFF9C1F33),
)

val DarkBrand = BrandColors(
    isDark = true,
    bg = Color(0xFF163F47),
    surface = Color(0xFF1E4D56),
    surfaceSunken = Color(0xFF0F2F36),
    text = Color(0xFFF4E9D0),
    textMuted = Color(0xFFB4C8C3),
    line = Color(0xFF35636B),
    border = Color(0xFF8CABA8),
    accent = Color(0xFFF08A6C),
    onAccent = Color(0xFF163F47),
    accentStrong = Color(0xFFF9AD94),
    inverse = Color(0xFFF4E9D0),
    onInverse = Color(0xFF163F47),
    focus = Color(0xFFF4E9D0),
    success = Color(0xFFA6DBA9),
    warning = Color(0xFFF2C879),
    error = Color(0xFFFFB3BC),
)

/** The layer that goes between a cover and the words or controls on it. */
val ArtScrim = DarkBrand.surfaceSunken

/**
 * The AMOLED setting: the dark theme with its three backgrounds switched off.
 * The one agreed exception to the guide's "no pure black".
 */
val AmoledBrand = DarkBrand.copy(
    bg = Color.Black,
    surface = Color.Black,
    surfaceSunken = Color.Black,
)

val LocalBrandColors = staticCompositionLocalOf { DarkBrand }

/** The current theme's brand tokens. */
val MaterialTheme.brand: BrandColors
    @Composable
    @ReadOnlyComposable
    get() = LocalBrandColors.current

/**
 * The Material roles the app already draws with, filled from the tokens.
 *
 * `primary` is the text colour and not coral: it is the app's everyday ink, on
 * icons, labels and selected states all over a screen, and the guide allows
 * coral on one thing per screen. That one thing asks for [BrandColors.accent].
 */
fun BrandColors.materialScheme(): ColorScheme =
    (if (isDark) darkColorScheme() else lightColorScheme()).copy(
        primary = text,
        onPrimary = onInverse,
        primaryContainer = surfaceSunken,
        onPrimaryContainer = text,
        inversePrimary = onInverse,
        secondary = textMuted,
        onSecondary = onInverse,
        secondaryContainer = surfaceSunken,
        onSecondaryContainer = text,
        tertiary = textMuted,
        onTertiary = onInverse,
        tertiaryContainer = surfaceSunken,
        onTertiaryContainer = text,
        background = bg,
        onBackground = text,
        surface = surface,
        onSurface = text,
        surfaceVariant = surfaceSunken,
        onSurfaceVariant = textMuted,
        // A raised surface is told apart by its token, not by a tint over it.
        surfaceTint = surface,
        inverseSurface = inverse,
        inverseOnSurface = onInverse,
        error = error,
        onError = onInverse,
        errorContainer = surfaceSunken,
        onErrorContainer = error,
        outline = line,
        outlineVariant = line,
        scrim = DarkBrand.surfaceSunken,
        surfaceBright = surface,
        surfaceDim = surfaceSunken,
        surfaceContainerLowest = bg,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = surfaceSunken,
    )

/** For text whose digits change in place, such as playback times. */
const val TABULAR_NUMBERS = "tnum"

/** How long a fade, slide or colour change takes, in ms, always easing out. */
object BrandMotion {
    const val QUICK = 150
    const val STANDARD = 200
    const val SLOW = 250
}
