package com.music.bitchord.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.R
import com.music.bitchord.data.settings.AppMode
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.GraphicsEffects
import com.music.bitchord.data.settings.GraphicsQuality
import com.music.bitchord.data.settings.MotionFrameRate
import com.music.bitchord.ui.components.IosSwitch
import com.music.bitchord.ui.components.isGlassSupported
import com.music.bitchord.ui.icons.SfIcons
import com.music.bitchord.ui.performance.rememberGraphicsEffects

/** Settings > Performance > Graphics quality: a preset, then each effect it decides. */
@Composable
internal fun GraphicsQualityPage(localOnly: Boolean) {
    val effects = rememberGraphicsEffects()
    val glassSupported = isGlassSupported()
    val quality = effects.quality(glassSupported, online = !localOnly)
    ChoiceGroup(
        // Best first, as on the other quality pages. Custom is always there, so that the switches below stay
        // put when one of them is changed; it lights up by itself and can't be picked.
        options = GraphicsQuality.presets(glassSupported).reversed() + GraphicsQuality.CUSTOM,
        selected = quality,
        label = { it.localizedLabel() },
        detail = { it.description() },
        enabled = { it.effects != null || it == quality },
        footer = stringResource(R.string.graphics_quality_footer),
    ) { chosen -> chosen.effects?.let(AppSettings::applyGraphicsEffects) }
    GraphicsEffectSwitches(effects, localOnly)
    MotionFrameRateGroup(effects.motionFrameRate)
    LiquidGlassGroup(effects, glassSupported)
}

@Composable
private fun GraphicsEffectSwitches(effects: GraphicsEffects, localOnly: Boolean) {
    SettingsGroup(header = stringResource(R.string.graphics_effects)) {
        EffectSwitch(
            SfIcons.Album, R.string.graphics_shadows, R.string.graphics_shadows_subtitle,
            effects.shadows, AppSettings::setGraphicsShadows,
        )
        RowDivider()
        EffectSwitch(
            SfIcons.BlurOn, R.string.graphics_blur, R.string.graphics_blur_subtitle,
            effects.blur, onChange = { AppSettings.setReduceDynamicBlur(!it) },
        )
        RowDivider()
        EffectSwitch(
            SfIcons.Notes, R.string.blur_unfocused_lyrics, R.string.blur_unfocused_lyrics_subtitle,
            effects.lyricsBlur, AppSettings::setLyricsBlur,
        )
        RowDivider()
        EffectSwitch(
            SfIcons.Gradient, R.string.graphics_color_blending, R.string.graphics_color_blending_subtitle,
            effects.colorBlending, onChange = { AppSettings.setDisableBlendEffects(!it) },
        )
        // Animated covers come from the internet.
        if (!localOnly) {
            RowDivider()
            EffectSwitch(
                SfIcons.Video, R.string.animated_cover_art, R.string.animated_cover_art_subtitle,
                effects.animatedCovers, AppSettings::setAnimatedCanvas,
            )
        }
        RowDivider()
        EffectSwitch(
            SfIcons.Appearance, R.string.graphics_detailed_textures, R.string.graphics_detailed_textures_subtitle,
            effects.detailedTextures, AppSettings::setDetailedTextures,
        )
    }
}

@Composable
private fun EffectSwitch(
    icon: ImageVector,
    @StringRes title: Int,
    @StringRes subtitle: Int,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    SettingsRow(
        icon = icon,
        title = stringResource(title),
        subtitle = stringResource(subtitle),
        enabled = enabled,
        trailing = { IosSwitch(checked = checked, onCheckedChange = onChange, enabled = enabled) },
        onClick = { onChange(!checked) },
        titleMaxLines = 3,
    )
}

@Composable
private fun MotionFrameRateGroup(selected: MotionFrameRate) {
    SettingsGroup {
        SettingsRow(
            icon = SfIcons.FrameRate,
            title = stringResource(R.string.graphics_frame_rate),
            subtitle = stringResource(R.string.graphics_frame_rate_subtitle),
            titleMaxLines = 3,
        )
        SegmentedControl(
            options = MotionFrameRate.entries.map {
                if (it == MotionFrameRate.DISPLAY) stringResource(R.string.graphics_frame_rate_max) else "${it.maxFps}"
            },
            selectedIndex = MotionFrameRate.entries.indexOf(selected),
            onSelect = { AppSettings.setMotionFrameRate(MotionFrameRate.entries[it]) },
            modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
        )
    }
}

@Composable
private fun LiquidGlassGroup(effects: GraphicsEffects, supported: Boolean) {
    val glassPerformance by AppSettings.glassPerformance.collectAsStateWithLifecycle()
    SettingsGroup {
        EffectSwitch(
            SfIcons.AutoAwesome,
            R.string.liquid_glass,
            if (supported) R.string.liquid_glass_subtitle else R.string.liquid_glass_unavailable,
            effects.liquidGlass,
            AppSettings::setLiquidGlass,
            enabled = supported,
        )
        // One line each, and only while Liquid Glass is on: they qualify the glass rather than standing on
        // their own. Progressive Blur has its own switch because it costs frames of its own.
        if (effects.liquidGlass && supported) {
            SettingsSubRow(
                icon = SfIcons.Performance,
                title = stringResource(R.string.glass_performance),
                checked = glassPerformance,
                onCheckedChange = AppSettings::setGlassPerformance,
                titleMaxLines = 3,
            )
            SettingsSubRow(
                icon = SfIcons.BlurOn,
                title = stringResource(R.string.progressive_blur),
                checked = effects.progressiveBlur,
                onCheckedChange = AppSettings::setProgressiveBlur,
                titleMaxLines = 3,
            )
        }
    }
}

/** The row that opens the page, naming the preset in use. */
@Composable
internal fun GraphicsQualityRow(onOpen: () -> Unit) {
    val appMode by AppSettings.appMode.collectAsStateWithLifecycle()
    SettingsRow(
        icon = SfIcons.Sliders,
        title = stringResource(R.string.graphics_quality),
        subtitle = rememberGraphicsEffects()
            .quality(isGlassSupported(), online = appMode != AppMode.LOCAL_ONLY)
            .localizedLabel(),
        titleMaxLines = 2,
        onClick = onOpen,
    )
}

/** What the page holds, for the settings search: each of these opens it. */
@Composable
internal fun SettingsGroupScope.GraphicsSearchRows(onOpenChoice: (SettingsChoiceKind) -> Unit) {
    val page = stringResource(R.string.graphics_quality)
    for ((option, keywords) in GRAPHICS_SEARCH) {
        key(option) {
            val title = stringResource(option)
            row(title, *keywords.toTypedArray(), key = "graphics_opt_$option", searchOnly = true) {
                SettingsRow(
                    icon = SfIcons.Sliders,
                    title = title,
                    subtitle = page,
                    onClick = { onOpenChoice(SettingsChoiceKind.GRAPHICS_QUALITY) },
                )
            }
        }
    }
}

private val GRAPHICS_SEARCH = listOf(
    R.string.graphics_shadows to listOf("shadow", "depth"),
    R.string.graphics_blur to listOf("reduce dynamic blur", "frosted", "glass"),
    R.string.graphics_color_blending to listOf("blend effects", "blending", "colour", "color", "tint", "menu"),
    R.string.graphics_detailed_textures to listOf("texture", "vinyl", "tape", "speaker", "grain", "grooves"),
    R.string.graphics_frame_rate to listOf("fps", "frame rate", "motion", "smooth"),
    R.string.liquid_glass to listOf("glass", "blur", "refraction"),
    R.string.glass_performance to listOf("glass", "refraction", "frosted", "lag"),
    R.string.progressive_blur to listOf("blur", "status bar", "top"),
)

@Composable
private fun GraphicsQuality.localizedLabel(): String = stringResource(
    when (this) {
        GraphicsQuality.LOW -> R.string.low
        GraphicsQuality.MEDIUM -> R.string.medium
        GraphicsQuality.HIGH -> R.string.high
        GraphicsQuality.ULTRA -> R.string.graphics_ultra
        GraphicsQuality.CUSTOM -> R.string.graphics_custom
    },
)

@Composable
private fun GraphicsQuality.description(): String = stringResource(
    when (this) {
        GraphicsQuality.LOW -> R.string.graphics_low_subtitle
        GraphicsQuality.MEDIUM -> R.string.graphics_medium_subtitle
        GraphicsQuality.HIGH -> R.string.graphics_high_subtitle
        GraphicsQuality.ULTRA -> R.string.graphics_ultra_subtitle
        GraphicsQuality.CUSTOM -> R.string.graphics_custom_subtitle
    },
)
