package com.music.bitchord.wear.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Typography
import com.music.bitchord.wear.R

/*
 * ReChorded's dark theme, named as in brand-guide/BRAND.md.
 *
 * A copy of the phone's Brand.kt and BrandType.kt, because the watch app does
 * not carry the phone's shared UI. BrandTokensTest holds both copies to
 * brand-guide/tokens.json. Only this file writes the hex values.
 */
object WearBrand {
    val Bg = Color(0xFF163F47)
    val Surface = Color(0xFF1E4D56)
    val SurfaceSunken = Color(0xFF0F2F36)
    val Text = Color(0xFFF4E9D0)
    val TextMuted = Color(0xFFB4C8C3)
    val Line = Color(0xFF35636B)
    val Accent = Color(0xFFF08A6C)
    val OnAccent = Color(0xFF163F47)
    val AccentStrong = Color(0xFFF9AD94)
    val Butter = Color(0xFFF2C879)
}

/** Names and titles at 22sp and up. */
val Outfit = FontFamily(listOf(400, 500, 600, 700).map { Font(R.font.outfit_medium, FontWeight(it)) })

/**
 * Everything else. Anything outside Latin, a Hindi or Japanese title, falls
 * back to the system face glyph by glyph.
 */
val Figtree = FontFamily(
    listOf(400, 500).map { Font(R.font.figtree_regular, FontWeight(it)) } +
        listOf(600, 700).map { Font(R.font.figtree_semibold, FontWeight(it)) },
)

object WearType {
    val title = TextStyle(fontFamily = Figtree, fontWeight = FontWeight.W600, fontSize = 15.sp)
    val subtitle = TextStyle(fontFamily = Figtree, fontWeight = FontWeight.W400, fontSize = 13.sp)
    val header = TextStyle(fontFamily = Figtree, fontWeight = FontWeight.W700, fontSize = 17.sp)
    val row = TextStyle(fontFamily = Figtree, fontWeight = FontWeight.W600, fontSize = 14.sp)
    val rowSub = TextStyle(fontFamily = Figtree, fontWeight = FontWeight.W400, fontSize = 13.sp)
    val button = TextStyle(fontFamily = Figtree, fontWeight = FontWeight.W600, fontSize = 14.sp)
    val caption = TextStyle(fontFamily = Figtree, fontWeight = FontWeight.W600, fontSize = 12.sp)
}

@Composable
fun BitChordWearTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme(
            primary = WearBrand.Text,
            onPrimary = WearBrand.Bg,
            background = WearBrand.Bg,
            onBackground = WearBrand.Text,
            onSurface = WearBrand.Text,
            onSurfaceVariant = WearBrand.TextMuted,
            surfaceContainer = WearBrand.Surface,
        ),
        typography = Typography(defaultFontFamily = Figtree),
        content = content,
    )
}
