package com.music.bitchord

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.music.bitchord.ui.theme.AmoledBrand
import com.music.bitchord.ui.theme.BrandColors
import com.music.bitchord.ui.theme.BrandPalette
import com.music.bitchord.ui.theme.DarkBrand
import com.music.bitchord.ui.theme.LightBrand
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Holds every copy of the brand's colours to brand-guide/tokens.json, and its text pairs to 4.5:1. */
class BrandTokensTest {
    private val root = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "brand-guide/tokens.json").exists() }

    /** Token name to its light and dark hex, as the guide writes them. */
    private val guide: Map<String, Pair<String, String>> =
        Json.parseToJsonElement(File(root, "brand-guide/tokens.json").readText())
            .jsonObject.getValue("color").jsonObject.getValue("tokens").jsonArray
            .associate { token ->
                val value = token.jsonObject.getValue("value").jsonObject
                fun hex(theme: String) = value.getValue(theme).jsonPrimitive.content.uppercase()
                token.jsonObject.getValue("name").jsonPrimitive.content to (hex("light") to hex("dark"))
            }

    private fun hex(color: Color) = "#%06X".format(color.toArgb() and 0xFFFFFF)

    private fun named(colors: BrandColors) = mapOf(
        "bg" to colors.bg,
        "surface" to colors.surface,
        "surface-sunken" to colors.surfaceSunken,
        "text" to colors.text,
        "text-muted" to colors.textMuted,
        "line" to colors.line,
        "border" to colors.border,
        "accent" to colors.accent,
        "on-accent" to colors.onAccent,
        "accent-strong" to colors.accentStrong,
        "inverse" to colors.inverse,
        "on-inverse" to colors.onInverse,
        "focus" to colors.focus,
        "success" to colors.success,
        "warning" to colors.warning,
        "error" to colors.error,
    )

    private val fixed = mapOf(
        "teal" to BrandPalette.Teal,
        "cream" to BrandPalette.Cream,
        "coral" to BrandPalette.Coral,
        "mint" to BrandPalette.Mint,
        "butter" to BrandPalette.Butter,
    )

    @Test
    fun phoneAndTvTokens_matchTheGuide() {
        assertEquals(guide.mapValues { it.value.first }, (fixed + named(LightBrand)).mapValues { hex(it.value) })
        assertEquals(guide.mapValues { it.value.second }, (fixed + named(DarkBrand)).mapValues { hex(it.value) })
    }

    @Test
    fun watchTokens_matchTheGuide() {
        val source = File(root, "wearos/src/main/java/com/music/bitchord/wear/ui/Theme.kt").readText()
        val watch = Regex("""val (\w+) = Color\(0xFF([0-9A-F]{6})\)""").findAll(source)
            .associate { it.groupValues[1].replace(Regex("(?<=.)([A-Z])"), "-$1").lowercase() to "#" + it.groupValues[2] }
        assertTrue(watch.isNotEmpty())
        watch.forEach { (name, value) -> assertEquals(name, guide.getValue(name).second, value) }
    }

    @Test
    fun resourceColours_matchTheGuide() {
        listOf(
            "app/src/main/res/values/colors.xml" to false,
            "app/src/main/res/values-night/colors.xml" to true,
            "wearos/src/main/res/values/colors.xml" to true,
        ).forEach { (path, dark) ->
            Regex("""name="brand_(\w+)">(?:#(?:FF)?([0-9A-Fa-f]{6})|@color/brand_(\w+))<""")
                .findAll(File(root, path).readText())
                .forEach {
                    val (name, literal, reference) = it.destructured
                    val expected = guide.getValue(name).let { pair -> if (dark) pair.second else pair.first }
                    val value = if (literal.isNotEmpty()) "#${literal.uppercase()}" else guide.getValue(reference).first
                    assertEquals("$path: $name", expected, value)
                }
        }
    }

    @Test
    fun textPairs_reachReadableContrast() {
        fun ratio(a: Color, b: Color): Float {
            val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
            return (light + 0.05f) / (dark + 0.05f)
        }
        listOf("light" to LightBrand, "dark" to DarkBrand, "amoled" to AmoledBrand).forEach { (theme, c) ->
            val text = mapOf(
                "text" to c.text, "textMuted" to c.textMuted, "accentStrong" to c.accentStrong,
                "success" to c.success, "warning" to c.warning, "error" to c.error,
            )
            val grounds = mapOf("bg" to c.bg, "surface" to c.surface)
            val pairs = text.flatMap { (t, ink) -> grounds.map { (g, ground) -> "$t on $g" to (ink to ground) } } + listOf(
                "text on surfaceSunken" to (c.text to c.surfaceSunken),
                "textMuted on surfaceSunken" to (c.textMuted to c.surfaceSunken),
                "onAccent on accent" to (c.onAccent to c.accent),
                "onInverse on inverse" to (c.onInverse to c.inverse),
                "teal on mint" to (BrandPalette.Teal to BrandPalette.Mint),
                "teal on butter" to (BrandPalette.Teal to BrandPalette.Butter),
            )
            pairs.forEach { (name, pair) ->
                val found = ratio(pair.first, pair.second)
                assertTrue("$theme: $name is %.2f:1".format(found), found >= 4.5f)
            }
        }
    }
}
