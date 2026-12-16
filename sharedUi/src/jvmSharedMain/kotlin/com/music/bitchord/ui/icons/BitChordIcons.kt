package com.music.bitchord.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Airplay
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The icons the shared screens and the player draw.
 *
 * Material's filled Rounded set, the one family brand-guide/BRAND.md asks for,
 * plus a few solid shapes of the app's own below where Material has no match.
 * An outline appears only as the "off" half of a pair, such as [Star].
 */
object BitChordIcons {

    val Queue: ImageVector get() = Icons.AutoMirrored.Rounded.QueueMusic
    val LyricsQuote: ImageVector get() = Icons.Rounded.Lyrics
    val TabSearch: ImageVector get() = Icons.Rounded.Search
    val Search: ImageVector get() = Icons.Rounded.Search
    val Explore: ImageVector get() = Icons.Rounded.GridView
    val Shuffle: ImageVector get() = Icons.Rounded.Shuffle
    val Repeat: ImageVector get() = Icons.Rounded.Repeat
    val Infinity: ImageVector get() = Icons.Rounded.AllInclusive
    val MusicNote: ImageVector get() = Icons.Rounded.MusicNote
    val Lyrics: ImageVector get() = Icons.Rounded.Lyrics
    val ChevronRight: ImageVector get() = Icons.Rounded.ChevronRight
    val Heart: ImageVector get() = Icons.Rounded.FavoriteBorder
    val HeartFilled: ImageVector get() = Icons.Rounded.Favorite
    val Star: ImageVector get() = Icons.Rounded.StarBorder
    val StarFilled: ImageVector get() = Icons.Rounded.Star
    val Plus: ImageVector get() = Icons.Rounded.Add
    val Check: ImageVector get() = Icons.Rounded.Check
    val Download: ImageVector get() = Icons.Rounded.Download
    val Clock: ImageVector get() = Icons.Rounded.WatchLater
    val Pin: ImageVector get() = Icons.Rounded.PushPin
    val Performance: ImageVector get() = Icons.Rounded.Speed
    val FrameRate: ImageVector get() = Icons.Rounded.Timer
    val Library: ImageVector get() = Icons.Rounded.LibraryMusic
    val GridView: ImageVector get() = Icons.Rounded.GridView
    val ListView: ImageVector get() = Icons.AutoMirrored.Rounded.ViewList
    val AirPlay: ImageVector get() = Icons.Rounded.Airplay

    private const val STROKE = 2.2f
    private val stroke = SolidColor(Color.Black)

    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "bc_play",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                stroke = stroke,
                strokeLineWidth = STROKE,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                fill = stroke,
            ) {
                moveTo(6.8f, 4.8f)
                lineTo(19.2f, 12f)
                lineTo(6.8f, 19.2f)
                close()
            }
        }.build()
    }

    /**
     * The one solid icon in the set, and the tab bar is why.
     *
     * Selection here is carried by tint alone — see `GlassNavBar`, where the
     * unselected tabs are the same glyph at 65% — so the home tab is the anchor
     * of the bar rather than a state of it, and a filled silhouette reads as
     * that anchor at 24dp where a four-stroke outline reads as detail.
     *
     * Filled *and* stroked, with the same path. The outline of a house is all
     * corners — an apex, two shoulders, two door jambs — and stroking the fill
     * with a round-joined pen is what rounds every one of them at once, for a
     * geometry that stays nine straight lines. The numbers below are therefore
     * inset by half the stroke: the pen puts back what they give up, and the
     * door notch is drawn oversized for the same reason, since the pen closes
     * in on it from both jambs.
     */
    val Home: ImageVector by lazy {
        ImageVector.Builder(
            name = "bc_home",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).apply {
            path(
                fill = stroke,
                stroke = stroke,
                strokeLineWidth = 1.7f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Roof, flush with the walls rather than overhanging them: an
                // eave narrower than the pen it is drawn with comes out as a
                // blob on the corner instead of a ledge.
                moveTo(12f, 4.05f)
                lineTo(19.75f, 11.35f)
                // Right wall, down to the floor
                lineTo(19.75f, 19.65f)
                // Door, cut up out of the bottom edge
                lineTo(14.95f, 19.65f)
                lineTo(14.95f, 15.6f)
                lineTo(9.05f, 15.6f)
                lineTo(9.05f, 19.65f)
                // Left wall, back up to the apex
                lineTo(4.25f, 19.65f)
                lineTo(4.25f, 11.35f)
                close()
            }
        }.build()
    }

    /**
     * The phone tab bar's Explore, Library and Search glyphs: solid-weight
     * iOS shapes rather than this file's stroked family, taken from the
     * outlines of Flutter's cupertino_icons font (MIT) — square_grid_2x2
     * with its four counters dropped so the squares fill solid,
     * square_stack_fill and search.
     *
     * Each is the glyph laid out the way the font sets it: the 512-unit em
     * box is the viewport, the baseline sits at the font's ascent share of
     * it, and the advance is centred. So they keep the font's own optical
     * size and weight against one another at any icon size.
     */
    val TabExplore: ImageVector by lazy {
        fontGlyph(
            "bc_tab_explore",
            "M99.5 230.24Q58.5 230.24 58.5 188.24V93.24Q58.5 51.24 99.5 51.24H197.5Q238.5 51.24 238.5 93.24V188.24Q238.5 230.24 197.5 230.24Z" +
                "M314.5 230.24Q273.5 230.24 273.5 188.24V93.24Q273.5 51.24 314.5 51.24H412.5Q453.5 51.24 453.5 93.24V188.24Q453.5 230.24 412.5 230.24Z" +
                "M99.5 445.24Q58.5 445.24 58.5 403.24V307.24Q58.5 266.24 99.5 266.24H197.5Q238.5 266.24 238.5 307.24V403.24Q238.5 445.24 197.5 445.24Z" +
                "M314.5 445.24Q273.5 445.24 273.5 403.24V307.24Q273.5 266.24 314.5 266.24H412.5Q453.5 266.24 453.5 307.24V403.24Q453.5 445.24 412.5 445.24Z",
        )
    }

    /**
     * Two units lower than the font sets it: the back card's top edge rises
     * just past the em box, and the viewport would clip it flat.
     */
    val TabLibrary: ImageVector by lazy {
        fontGlyph(
            "bc_tab_library",
            "M154 27.24Q156 0.24 185 0.24H322Q352 0.24 353 27.24Z" +
                "M116 87.24Q121 56.24 150 56.24H356Q385 56.24 390 87.24Z" +
                "M133 500.24Q66 500.24 66 434.24V187.24Q66 121.24 133 121.24H378Q446 121.24 446 187.24V434.24Q446 500.24 385 500.24Z",
        )
    }

    val TabRadio: ImageVector by lazy {
        ImageVector.Builder(
            name = "bc_tab_radio",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes(
                "M0,12C0,14.94 1.09,17.67 3.02,19.7C3.4,20.11 3.98,20.1 4.31,19.71C4.64,19.36 4.58,18.84 4.21,18.44C2.6,16.75 1.73,14.48 1.73,12C1.73,9.52 2.6,7.25 4.21,5.56C4.58,5.16 4.64,4.64 4.31,4.28C3.98,3.9 3.4,3.89 3.02,4.3C1.09,6.34 0,9.06 0,12Z" +
                    "M3.26,12C3.26,14.1 4,16.08 5.35,17.55C5.74,17.98 6.34,17.99 6.68,17.59C7.01,17.22 6.94,16.73 6.56,16.31C5.53,15.14 4.98,13.65 4.98,12C4.98,10.36 5.53,8.86 6.56,7.69C6.94,7.27 7.01,6.79 6.68,6.41C6.34,6.01 5.74,6.01 5.35,6.45C4,7.92 3.26,9.9 3.26,12Z" +
                    "M6.51,12C6.51,13.19 6.91,14.33 7.62,15.24C7.98,15.71 8.62,15.72 8.98,15.32C9.31,14.96 9.21,14.51 8.88,14.04C8.46,13.48 8.24,12.79 8.24,12C8.24,11.21 8.46,10.52 8.88,9.96C9.21,9.49 9.31,9.04 8.98,8.68C8.62,8.28 7.98,8.29 7.62,8.76C6.91,9.66 6.51,10.81 6.51,12Z" +
                    "M17.49,12C17.49,10.81 17.09,9.66 16.38,8.76C16.02,8.29 15.38,8.28 15.02,8.68C14.69,9.04 14.78,9.49 15.12,9.96C15.54,10.52 15.76,11.21 15.76,12C15.76,12.79 15.54,13.48 15.12,14.04C14.78,14.51 14.69,14.96 15.02,15.32C15.38,15.72 16.02,15.71 16.38,15.24C17.09,14.33 17.49,13.19 17.49,12Z" +
                    "M20.74,12C20.74,9.9 20,7.92 18.65,6.45C18.26,6.01 17.66,6.01 17.32,6.41C16.98,6.79 17.05,7.27 17.43,7.69C18.47,8.86 19.02,10.36 19.02,12C19.02,13.65 18.47,15.14 17.43,16.31C17.05,16.73 16.98,17.22 17.32,17.59C17.66,17.99 18.26,17.98 18.65,17.55C20,16.08 20.74,14.1 20.74,12Z" +
                    "M24,12C24,9.06 22.91,6.34 20.98,4.3C20.6,3.89 20.02,3.9 19.69,4.28C19.36,4.64 19.41,5.16 19.79,5.56C21.39,7.25 22.27,9.52 22.27,12C22.27,14.48 21.39,16.75 19.79,18.44C19.41,18.84 19.36,19.36 19.69,19.71C20.02,20.1 20.6,20.11 20.98,19.7C22.91,17.67 24,14.94 24,12Z" +
                    "M10.24,12.02C10.24,12.96 11.06,13.75 12.02,13.75C12.97,13.75 13.76,12.96 13.76,12C13.76,11.03 12.99,10.23 12.02,10.23C11.04,10.23 10.24,11.05 10.24,12.02Z",
            ),
            fill = stroke,
        ).build()
    }

    /** A filled glyph outline in the 512-unit em box — see [TabExplore]. */
    private fun fontGlyph(name: String, pathData: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 512f, viewportHeight = 512f,
        ).addPath(pathData = addPathNodes(pathData), fill = stroke).build()

    /**
     * Two beamed notes, filled, sitting level — what the lyrics show through an
     * instrumental section. Apart from [MusicNote], which stays the artwork
     * placeholder elsewhere.
     */
    val Instrumental: ImageVector by lazy {
        ImageVector.Builder(
            name = "bc_instrumental",
            defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes(
                "M19.952 1.651a.75.75 0 0 1 .298.599V16.303a3 3 0 0 1-2.176 2.884l-1.32.377a2.553 2.553 0 1 1-1.403-4.909" +
                    "l2.311-.66a1.5 1.5 0 0 0 1.088-1.442V6.994l-9 2.572v9.737a3 3 0 0 1-2.176 2.884l-1.32.377" +
                    "a2.553 2.553 0 1 1-1.402-4.909l2.31-.66a1.5 1.5 0 0 0 1.088-1.442V5.25a.75.75 0 0 1 .544-.721" +
                    "l10.5-3a.75.75 0 0 1 .658.122Z",
            ),
            pathFillType = PathFillType.EvenOdd,
            fill = stroke,
        ).build()
    }
}
