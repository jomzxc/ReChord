package com.music.bitchord.ui.tv.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ColorScheme
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.TvSettings
import com.music.bitchord.ui.theme.ArtScrim
import com.music.bitchord.ui.theme.BrandPalette
import com.music.bitchord.ui.theme.DarkBrand
import com.music.bitchord.ui.theme.Figtree
import com.music.bitchord.ui.theme.Outfit
import com.music.bitchord.ui.theme.brandTypography
import java.util.Locale

// ─────────────────────────────────────────────────────────────────────────────
// Immutable palette data class — one instance per theme variant
// ─────────────────────────────────────────────────────────────────────────────

@Immutable
data class TvColorPalette(
    // Accents
    val accent: Color,
    val accentSoft: Color,

    // Canvas & surfaces
    val background: Color,
    val backgroundElevated: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val surfaceFocused: Color,
    val surfaceSelected: Color,

    // Text hierarchy
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,

    // Borders & focus
    val borderSubtle: Color,
    val borderFocused: Color,
    val borderFocusedWhite: Color,

    // Overlays & scrims
    val scrimDark: Color,
    val glassOverlay: Color,
    val glassOverlayFocused: Color,

    // Background gradient
    val backgroundGradient: Brush,

    // Whether this is a dark palette
    val isDark: Boolean,

    // tvOS canvas: the two ends of the screen-filling background gradient
    val canvasTop: Color = DarkBrand.bg,
    val canvasBottom: Color = DarkBrand.surfaceSunken,
    // Whether the canvas picks up a tint from the playing song's artwork
    val tintsCanvas: Boolean = true,
)

// ─────────────────────────────────────────────────────────────────────────────
// 1. Dark Palette (Dynamic Artwork luxury dark canvas)
// ─────────────────────────────────────────────────────────────────────────────

val TvDarkPalette = TvColorPalette(
    accent = DarkBrand.text,
    accentSoft = DarkBrand.textMuted,

    background = DarkBrand.bg,
    backgroundElevated = DarkBrand.surface,
    surface = DarkBrand.surface,
    surfaceVariant = DarkBrand.surfaceSunken,
    surfaceFocused = DarkBrand.line,
    surfaceSelected = DarkBrand.surface,

    textPrimary = DarkBrand.text,
    textSecondary = DarkBrand.textMuted,
    textMuted = DarkBrand.border,

    borderSubtle = DarkBrand.line,
    borderFocused = DarkBrand.focus,
    borderFocusedWhite = DarkBrand.focus,

    scrimDark = ArtScrim.copy(alpha = 0.85f),
    glassOverlay = DarkBrand.surfaceSunken.copy(alpha = 0.20f),
    glassOverlayFocused = DarkBrand.text.copy(alpha = 0.27f),

    backgroundGradient = Brush.verticalGradient(listOf(DarkBrand.bg, DarkBrand.surfaceSunken)),

    isDark = true,
)

// ─────────────────────────────────────────────────────────────────────────────
// 2. Pure Black OLED Palette (True #000000 Canvas for 100% OLED Pixel Shutdown)
// ─────────────────────────────────────────────────────────────────────────────

val TvOledPalette = TvColorPalette(
    accent = DarkBrand.text,
    accentSoft = DarkBrand.textMuted,

    background = Color(0xFF000000),
    backgroundElevated = Color(0xFF080808),
    surface = Color(0xFF0E0E0E),
    surfaceVariant = Color(0xFF161616),
    surfaceFocused = Color(0xFF282828),
    surfaceSelected = Color(0xFF202020),

    textPrimary = DarkBrand.text,
    textSecondary = DarkBrand.textMuted,
    textMuted = DarkBrand.border,

    borderSubtle = Color(0xFF1A1A1A),
    borderFocused = DarkBrand.focus,
    borderFocusedWhite = DarkBrand.focus,

    scrimDark = Color(0xFA000000),
    glassOverlay = Color(0xFF161616).copy(alpha = 0.20f),
    glassOverlayFocused = DarkBrand.text.copy(alpha = 0.27f),

    backgroundGradient = Brush.verticalGradient(listOf(Color.Black, Color.Black)),

    isDark = true,
    canvasTop = Color.Black,
    canvasBottom = Color.Black,
    tintsCanvas = false,
)

// ─────────────────────────────────────────────────────────────────────────────
// 3. Midnight: a theme people picked for its navy canvas, so only the text and
//    accents follow the brand
// ─────────────────────────────────────────────────────────────────────────────

val TvMidnightPalette = TvColorPalette(
    accent = DarkBrand.text,
    accentSoft = DarkBrand.textMuted,

    background = Color(0xFF070B14),
    backgroundElevated = Color(0xFF0D1424),
    surface = Color(0xFF121B30),
    surfaceVariant = Color(0xFF1B2844),
    surfaceFocused = Color(0xFF283B64),
    surfaceSelected = Color(0xFF172B4D),

    textPrimary = DarkBrand.text,
    textSecondary = DarkBrand.textMuted,
    textMuted = DarkBrand.border,

    borderSubtle = Color(0xFF1E2E50),
    borderFocused = DarkBrand.focus,
    borderFocusedWhite = DarkBrand.focus,

    scrimDark = Color(0xCC000000),
    glassOverlay = Color(0xFF1B2844).copy(alpha = 0.20f),
    glassOverlayFocused = DarkBrand.text.copy(alpha = 0.27f),

    backgroundGradient = Brush.verticalGradient(listOf(Color(0xFF0D162B), Color(0xFF080D1A), Color(0xFF050810))),

    isDark = true,
    canvasTop = Color(0xFF18213A),
    canvasBottom = Color(0xFF070A12),
)



// ─────────────────────────────────────────────────────────────────────────────
// CompositionLocal & Static Accessors
// ─────────────────────────────────────────────────────────────────────────────

val LocalTvColors = compositionLocalOf { TvDarkPalette }

object TvColors {
    val Accent: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.accent

    val Background: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.background

    val BackgroundElevated: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.backgroundElevated

    val Surface: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.surface

    val SurfaceVariant: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.surfaceVariant

    val SurfaceFocused: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.surfaceFocused

    val SurfaceSelected: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.surfaceSelected

    val TextPrimary: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.textPrimary

    val TextSecondary: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.textSecondary

    val TextMuted: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.textMuted

    val BorderSubtle: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.borderSubtle

    val BorderFocused: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.borderFocused

    val BorderFocusedWhite: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.borderFocusedWhite

    val ScrimDark: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.scrimDark

    val GlassOverlay: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.glassOverlay

    val GlassOverlayFocused: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.glassOverlayFocused

    val BackgroundGradient: Brush
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current.backgroundGradient
}

object TvThemeColors {
    val current: TvColorPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalTvColors.current
}

// ─────────────────────────────────────────────────────────────────────────────
// Font family
// ─────────────────────────────────────────────────────────────────────────────

/** The brand text face, and in Vietnamese the TV's own: see [brandTypography]. */
val TvTextFamily: FontFamily
    get() = if (Locale.getDefault().language == "vi") FontFamily.Default else Figtree

/** The brand title face, for 22sp and up. */
val TvTitleFamily: FontFamily
    get() = if (Locale.getDefault().language == "vi") FontFamily.Default else Outfit

// ─────────────────────────────────────────────────────────────────────────────
// 10-foot TV typography scale
// ─────────────────────────────────────────────────────────────────────────────

fun createTvTypography(palette: TvColorPalette): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = TvTitleFamily,
        fontWeight = FontWeight.W500,
        fontSize = 37.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.01).em,
        color = palette.textPrimary,
    ),
    displayMedium = TextStyle(
        fontFamily = TvTitleFamily,
        fontWeight = FontWeight.W500,
        fontSize = 31.sp,
        lineHeight = 37.sp,
        letterSpacing = (-0.01).em,
        color = palette.textPrimary,
    ),
    displaySmall = TextStyle(
        fontFamily = TvTitleFamily,
        fontWeight = FontWeight.W500,
        fontSize = 24.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.01).em,
        color = palette.textPrimary,
    ),
    headlineLarge = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W600,
        fontSize = 20.sp,
        lineHeight = 27.sp,
        color = palette.textPrimary,
    ),
    headlineMedium = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W600,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = palette.textPrimary,
    ),
    headlineSmall = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W600,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = palette.textPrimary,
    ),
    titleLarge = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W600,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = palette.textPrimary,
    ),
    titleMedium = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W600,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        color = palette.textPrimary,
    ),
    titleSmall = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W600,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = palette.textSecondary,
    ),
    bodyLarge = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W400,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = palette.textPrimary,
    ),
    bodyMedium = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W400,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = palette.textSecondary,
    ),
    bodySmall = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W400,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = palette.textMuted,
    ),
    labelLarge = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W600,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        color = palette.textPrimary,
    ),
    labelMedium = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W600,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        color = palette.textSecondary,
    ),
    labelSmall = TextStyle(
        fontFamily = TvTextFamily,
        fontWeight = FontWeight.W600,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = palette.textMuted,
    ),
)

object TvDimensions {
    val SafeMarginHorizontal = 38.dp
    val SafeMarginVertical = 22.dp
    val CardSpacing = 16.dp
    val ShelfSpacing = 24.dp
    val TopNavBarHeight = 51.dp

    /** Where scrolling content starts so its first row clears the floating tab bar. */
    val ContentTop = 69.dp

    val NavigationRailWidth = 61.dp
    val NavigationRailExpandedWidth = 176.dp
}

/**
 * tvOS "materials" on a dark canvas. Everything is cream at an alpha so the same
 * values read correctly on every theme, and nothing here needs a theme lookup.
 */
object TvGlass {
    /** Resting fill for buttons, rows, the tab bar's capsule. */
    val Fill = BrandPalette.Cream.copy(alpha = 0.10f)
    /** Resting fill for a primary button, a touch brighter than [Fill]. */
    val FillStrong = BrandPalette.Cream.copy(alpha = 0.18f)
    /** The selected-but-unfocused tab or segment. */
    val FillSelected = BrandPalette.Cream.copy(alpha = 0.28f)
    /** The tab bar's own capsule. */
    val Bar = BrandPalette.Cream.copy(alpha = 0.08f)
    /** Placeholder behind artwork that hasn't loaded. */
    val Placeholder = DarkBrand.surface
    val Hairline = BrandPalette.Cream.copy(alpha = 0.10f)

    /** The focused platter: a focused control inverts to cream. */
    val Platter = BrandPalette.Cream
    val OnPlatter = BrandPalette.Teal
    val OnPlatterSecondary = BrandPalette.Teal.copy(alpha = 0.74f)

    val TextPrimary = BrandPalette.Cream
    val TextSecondary = BrandPalette.Cream.copy(alpha = 0.74f)
    val TextTertiary = BrandPalette.Cream.copy(alpha = 0.55f)

    /** Dialog and sheet bodies, nearly solid over whatever is behind. */
    val Sheet = DarkBrand.surfaceSunken.copy(alpha = 0.97f)

    /** The one main action on a screen, with [OnAccent] on it. */
    val Accent = DarkBrand.accent
    val OnAccent = DarkBrand.onAccent
    /** Accent-coloured text and small marks: what is playing, whose album it is. */
    val AccentText = DarkBrand.accentStrong
    val Destructive = DarkBrand.error
}

/** The 10-foot type ramp, in the dp space of a 1080p panel (960 × 540 dp). */
object TvType {
    val LargeTitle = TextStyle(fontFamily = TvTitleFamily, fontWeight = FontWeight.W500, fontSize = 29.sp, lineHeight = 34.sp, letterSpacing = (-0.01).em)
    val Title = TextStyle(fontFamily = TvTitleFamily, fontWeight = FontWeight.W500, fontSize = 22.sp, lineHeight = 27.sp, letterSpacing = (-0.01).em)
    val Headline = TextStyle(fontFamily = TvTextFamily, fontWeight = FontWeight.W600, fontSize = 16.sp, lineHeight = 20.sp)
    val Body = TextStyle(fontFamily = TvTextFamily, fontWeight = FontWeight.W600, fontSize = 14.sp, lineHeight = 18.sp)
    val Callout = TextStyle(fontFamily = TvTextFamily, fontWeight = FontWeight.W400, fontSize = 13.sp, lineHeight = 18.sp)
    val CardTitle = TextStyle(fontFamily = TvTextFamily, fontWeight = FontWeight.W600, fontSize = 12.sp, lineHeight = 15.sp)
    val Caption = TextStyle(fontFamily = TvTextFamily, fontWeight = FontWeight.W400, fontSize = 11.sp, lineHeight = 14.sp)
    val Tab = TextStyle(fontFamily = TvTextFamily, fontWeight = FontWeight.W600, fontSize = 13.sp, lineHeight = 17.sp)
}

// ─────────────────────────────────────────────────────────────────────────────
// Theme wrapper — reacts directly to TvSettings.tvTheme
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun BitChordTvTheme(
    content: @Composable () -> Unit,
) {
    val tvThemeId by TvSettings.tvTheme.collectAsState()
    val tvUiScale by TvSettings.tvUiScale.collectAsState()

    val palette = when (tvThemeId.lowercase()) {
        "pure_black", "oled", "pure_black_oled" -> TvOledPalette
        "midnight" -> TvMidnightPalette
        else -> TvDarkPalette // Dynamic Artwork (default) — light/white mode removed
    }

    val colorScheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = BrandPalette.Teal,
        primaryContainer = palette.surfaceVariant,
        onPrimaryContainer = palette.textPrimary,
        secondary = palette.accentSoft,
        onSecondary = BrandPalette.Teal,
        background = palette.background,
        onBackground = palette.textPrimary,
        surface = palette.surface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.surfaceVariant,
        onSurfaceVariant = palette.textSecondary,
        border = palette.borderSubtle,
    )

    val typography = remember(palette) {
        createTvTypography(palette)
    }

    // Apply user DPI scale by overriding LocalDensity for the entire TV UI tree
    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, tvUiScale) {
        Density(density = baseDensity.density * tvUiScale, fontScale = baseDensity.fontScale * tvUiScale)
    }

    CompositionLocalProvider(
        LocalTvColors provides palette,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
