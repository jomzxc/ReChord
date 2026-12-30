package com.music.bitchord.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.R
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.ui.components.chrome.GLASS_EDGE_WIDTH
import com.music.bitchord.ui.components.chrome.LocalLiquidGlassEnabled
import com.music.bitchord.ui.components.chrome.isGlassSupported
import com.music.bitchord.ui.components.chrome.liquidGlass
import com.music.bitchord.ui.components.chrome.resolveGlassEdgeColor
import com.music.bitchord.ui.components.glass.ReChordGlassDropdownMenu
import com.music.bitchord.ui.theme.LocalAccentStyle
import com.music.bitchord.ui.theme.LocalReChordAccent
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials

/** One thing a [SelectionBar] can do with what is selected. */
class SelectionAction(
    val icon: ImageVector,
    val label: String,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

/** The red a delete is drawn in, in the bar and its menu. */
internal val SELECTION_DESTRUCTIVE = Color(0xFFFF453A)

/** Below these the bar has no room for all its words: the count's in one row, Select all's in two. */
private val COMPACT_WORDS_WIDTH = 560.dp
private val SELECT_ALL_WORDS_WIDTH = 300.dp

private val BAR_SHAPE = RoundedCornerShape(20.dp)

/**
 * What to do with the songs selected, floated above the mini player and tabs:
 * the count with a way out and Select all over a row of actions, or all of it
 * in one row where the screen is short ([compact]).
 *
 * Drawn beside the bars rather than on the page, because the glass and the
 * frost both sample the page and a surface cannot sample the layer it is in.
 */
@Composable
internal fun SelectionBar(
    count: Int,
    onClose: () -> Unit,
    /** Null where the page has no one list to take all of. */
    onSelectAll: (() -> Unit)?,
    allSelected: Boolean,
    actions: List<SelectionAction>,
    overflow: List<SelectionAction>,
    compact: Boolean,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val buttons: @Composable RowScope.() -> Unit = {
        actions.forEach { action ->
            BulkActionButton(
                icon = action.icon,
                label = action.label,
                enabled = count > 0,
                tint = if (action.destructive) SELECTION_DESTRUCTIVE else scheme.onSurface,
                onClick = action.onClick,
            )
        }
        if (overflow.isNotEmpty()) SelectionOverflow(overflow, enabled = count > 0)
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp)
            .clip(BAR_SHAPE)
            .selectionBarSurface(hazeState)
            // Takes the taps that miss a button, so none reaches the list under it.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
    ) {
        if (compact) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CloseButton(onClose)
                SelectionCount(
                    count,
                    words = this@BoxWithConstraints.maxWidth >= COMPACT_WORDS_WIDTH,
                    modifier = Modifier.widthIn(max = 160.dp).padding(end = 4.dp),
                )
                if (onSelectAll != null) SelectAllIcon(onSelectAll, enabled = !allSelected)
                Row(Modifier.weight(1f), verticalAlignment = Alignment.Top, content = buttons)
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)) {
                Row(Modifier.fillMaxWidth().heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                    CloseButton(onClose)
                    SelectionCount(count, words = true, modifier = Modifier.weight(1f))
                    if (onSelectAll != null && this@BoxWithConstraints.maxWidth < SELECT_ALL_WORDS_WIDTH * fontScale) {
                        SelectAllIcon(onSelectAll, enabled = !allSelected)
                    } else if (onSelectAll != null) {
                        TextButton(
                            onClick = onSelectAll,
                            enabled = !allSelected,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = scheme.onSurface,
                                disabledContentColor = scheme.onSurface.copy(alpha = 0.35f),
                            ),
                        ) {
                            Text(
                                stringResource(R.string.select_all),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
                // From the top, so the icons stay level when only some labels take a second line.
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, content = buttons)
            }
        }
    }
}

@Composable
private fun CloseButton(onClose: () -> Unit) {
    IconButton(onClick = onClose) {
        Icon(
            Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cancel),
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SelectAllIcon(onClick: () -> Unit, enabled: Boolean) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(
            Icons.Rounded.Check,
            contentDescription = stringResource(R.string.select_all),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.35f),
            modifier = Modifier.size(20.dp),
        )
    }
}

/** How many are selected; the bare number, still read out in full, where [words] won't fit. */
@Composable
private fun SelectionCount(count: Int, words: Boolean, modifier: Modifier) {
    val label = stringResource(R.string.queue_selected_count, count)
    Text(
        text = if (words) label else count.toString(),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = label
        },
    )
}

/** The actions that don't earn a button of their own. */
@Composable
private fun SelectionOverflow(actions: List<SelectionAction>, enabled: Boolean) {
    val scheme = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    // Lifted level with the other buttons' icons, which sit above their labels.
    Box(Modifier.offset(y = (-5).dp)) {
        IconButton(onClick = { open = true }, enabled = enabled, modifier = Modifier.menuAnchor()) {
            Icon(
                Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.local_more_actions),
                tint = scheme.onSurface.copy(alpha = if (enabled) 1f else 0.35f),
                modifier = Modifier.size(20.dp),
            )
        }
        ReChordGlassDropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            actions.forEach { action ->
                val color = if (action.destructive) SELECTION_DESTRUCTIVE else scheme.onSurface
                DropdownMenuItem(
                    text = { Text(action.label, color = color) },
                    leadingIcon = { Icon(action.icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp)) },
                    onClick = {
                        open = false
                        action.onClick()
                    },
                )
            }
        }
    }
}

/** The tab bar's own material, so the two read as one set of bars. */
@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
private fun Modifier.selectionBarSurface(hazeState: HazeState): Modifier {
    val container = MaterialTheme.colorScheme.surface
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val edge = resolveGlassEdgeColor(LocalReChordAccent.current, LocalAccentStyle.current, container.luminance() <= 0.5f)
    return when {
        reduceDynamicBlur -> background(container).border(1.dp, MaterialTheme.colorScheme.outline, BAR_SHAPE)
        LocalLiquidGlassEnabled.current && isGlassSupported() ->
            liquidGlass(shape = BAR_SHAPE).border(GLASS_EDGE_WIDTH, edge, BAR_SHAPE)
        else -> optimizedHazeEffect(state = hazeState, style = HazeMaterials.regular(container))
            .border(GLASS_EDGE_WIDTH, edge, BAR_SHAPE)
    }
}
