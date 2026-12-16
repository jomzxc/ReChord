package com.music.bitchord.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.music.bitchord.sharedui.R

/*
 * The two brand faces. Each is listed at every weight the app asks for, so a
 * weight the brand has no cut of draws the nearest one that exists instead of
 * being faked by the platform.
 *
 * Both cover Latin. Other scripts fall back to the phone's own face, glyph by
 * glyph, which is what the platform does for any family.
 */

/** Names and titles at 22sp and up: screens, songs, albums. Only Medium exists. */
val Outfit = FontFamily(
    listOf(400, 500, 600, 700, 800, 900).map { Font(R.font.outfit_medium, FontWeight(it)) },
)

/** Everything else: lists, buttons, settings, messages. Regular and SemiBold. */
val Figtree = FontFamily(
    listOf(400, 500).map { Font(R.font.figtree_regular, FontWeight(it)) } +
        listOf(600, 700, 800, 900).map { Font(R.font.figtree_semibold, FontWeight(it)) },
)

private fun title(size: Int, tracking: Double, line: TextUnit = TextUnit.Unspecified) = TextStyle(
    fontFamily = Outfit,
    fontWeight = FontWeight.W500,
    fontSize = size.sp,
    lineHeight = line,
    letterSpacing = tracking.em,
)

private fun text(
    size: Int,
    weight: FontWeight = FontWeight.W400,
    line: TextUnit = TextUnit.Unspecified,
) = TextStyle(
    fontFamily = Figtree,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line,
    letterSpacing = 0.em,
)

/** Outfit from 22sp up, Figtree below it, and nothing under 13sp. */
val BrandTypography = Typography(
    displayLarge = title(34, -0.02),
    displayMedium = title(45, -0.02, 52.sp),
    displaySmall = title(36, -0.02, 44.sp),
    headlineLarge = title(30, -0.02),
    headlineMedium = title(22, -0.01),
    headlineSmall = title(24, -0.01, 32.sp),
    titleLarge = title(22, -0.01),
    titleMedium = text(16, FontWeight.W600),
    titleSmall = text(14, FontWeight.W600, 20.sp),
    bodyLarge = text(16),
    bodyMedium = text(14),
    bodySmall = text(13, line = 16.sp),
    labelLarge = text(14, FontWeight.W600, 20.sp),
    labelMedium = text(13, FontWeight.W600),
    labelSmall = text(13, FontWeight.W600),
)

/**
 * The same scale in the phone's own face.
 *
 * Neither brand face has Vietnamese's stacked accents (ạ, ấ, ờ), so with the
 * app in Vietnamese nearly every word would be drawn half in one face and half
 * in another.
 */
private val SystemTypography = with(BrandTypography) {
    fun TextStyle.system() = copy(fontFamily = FontFamily.Default)
    Typography(
        displayLarge.system(), displayMedium.system(), displaySmall.system(),
        headlineLarge.system(), headlineMedium.system(), headlineSmall.system(),
        titleLarge.system(), titleMedium.system(), titleSmall.system(),
        bodyLarge.system(), bodyMedium.system(), bodySmall.system(),
        labelLarge.system(), labelMedium.system(), labelSmall.system(),
    )
}

/** The type scale for an app running in [language], an ISO 639 code. */
fun brandTypography(language: String): Typography =
    if (language == "vi") SystemTypography else BrandTypography
