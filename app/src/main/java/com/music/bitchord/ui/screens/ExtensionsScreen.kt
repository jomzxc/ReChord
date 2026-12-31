package com.music.bitchord.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.BuildConfig
import com.music.bitchord.R
import com.music.bitchord.extension.ExtensionManager
import com.music.bitchord.extension.ExtensionPage
import com.music.bitchord.extension.ExtensionPages
import com.music.bitchord.extension.ExtensionProblem
import com.music.bitchord.extension.InstallException
import com.music.bitchord.extension.InstallProblem
import com.music.bitchord.extension.InstalledExtension
import com.music.bitchord.extension.PendingInstall
import com.music.bitchord.ui.components.chrome.IosSwitch
import com.music.bitchord.ui.components.dialogs.ConfirmationAlert
import com.music.bitchord.ui.components.dialogs.InfoAlert
import com.music.bitchord.ui.components.dialogs.TextValueAlert
import com.music.bitchord.ui.components.glass.ReChordSubpageScaffold
import com.music.bitchord.ui.extension.ExtensionSlot
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics
import com.music.bitchord.ui.icons.SfIcons
import com.music.bitchord.ui.screens.settings.ICON_GAP
import com.music.bitchord.ui.screens.settings.ICON_SIZE
import com.music.bitchord.ui.screens.settings.ROW_INSET
import com.music.bitchord.ui.screens.settings.RowDivider
import com.music.bitchord.ui.screens.settings.SearchableSettingsGroup
import com.music.bitchord.ui.screens.settings.SettingsGroup
import com.music.bitchord.ui.screens.settings.SettingsPageTitle
import com.music.bitchord.ui.screens.settings.SettingsRow
import com.music.bitchord.ui.screens.settings.SettingsSearch
import com.rechord.extension.UiSlot
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

/** Which of the Extensions page's alerts is up. Held at the activity, where [ExtensionAlertsHost] draws them. */
@Stable
class ExtensionAlerts {
    internal var turningOn by mutableStateOf(false)

    /** What is typed in the link field, or null when it isn't up. */
    internal var link by mutableStateOf<String?>(null)

    /** Why the link just tried didn't work. */
    internal var linkProblem by mutableStateOf<String?>(null)

    /** Looked at and waiting for a yes. */
    internal var pending by mutableStateOf<PendingInstall?>(null)
    internal var removing by mutableStateOf<InstalledExtension?>(null)
    internal var problem by mutableStateOf<String?>(null)

    /** A file is being fetched, looked at or put in place. */
    internal var busy by mutableStateOf(false)

    internal val isAnyUp get() = turningOn || link != null || pending != null || removing != null || problem != null

    /** Runs [work] unless something else is, and hands anything that stopped it to [onProblem]. */
    internal suspend fun run(onProblem: (Throwable) -> Unit, work: suspend () -> Unit) {
        if (busy) return
        busy = true
        try {
            work()
        } catch (failure: InstallException) {
            onProblem(failure)
        } finally {
            busy = false
        }
    }
}

/** The main Settings page's way here, with whatever extensions have put on that page under it. */
@Composable
internal fun ExtensionsSettingsGroup(onClick: () -> Unit) {
    val state by ExtensionManager.state.collectAsStateWithLifecycle()
    SettingsGroup {
        SettingsRow(
            icon = SfIcons.Extension,
            title = stringResource(R.string.extensions),
            value = stringResource(if (state.isOn) R.string.extensions_on else R.string.off),
            onClick = onClick,
        )
    }
    ExtensionSlot(UiSlot.SETTINGS)
}

/** The same row where Settings is being searched. */
@Composable
internal fun ExtensionsSearchGroup(search: SettingsSearch, onClick: () -> Unit) {
    SearchableSettingsGroup(search) {
        row(stringResource(R.string.extensions), "extension", "add-on", "plugin", "mod") {
            SettingsRow(icon = SfIcons.Extension, title = stringResource(R.string.extensions), onClick = onClick)
        }
    }
}

@Composable
fun ExtensionsScreen(
    alerts: ExtensionAlerts,
    onOpenPage: (extensionId: String, pageId: String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val state by ExtensionManager.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        ExtensionManager.attach(context)
        ExtensionManager.refresh()
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { source ->
        if (source == null) return@rememberLauncherForActivityResult
        scope.launch {
            alerts.run({ alerts.problem = context.installProblem(it) }) {
                alerts.pending = ExtensionManager.openFile(source)
            }
        }
    }
    // On asks first; off never does.
    val toggle: (Boolean) -> Unit = { on ->
        haptics.play(if (on) Haptic.ToggleOn else Haptic.ToggleOff)
        if (on) alerts.turningOn = true else scope.launch { ExtensionManager.setOn(false) }
    }

    ReChordSubpageScaffold(
        modifier = modifier,
        contentPadding = contentPadding,
    ) {
        SettingsPageTitle(stringResource(R.string.extensions))
        SettingsGroup(
            footer = stringResource(if (state.stoppedItself) R.string.extensions_stopped else R.string.extensions_footer),
            topSpacing = 0.dp,
        ) {
            SettingsRow(
                icon = SfIcons.Extension,
                title = stringResource(R.string.extensions_use),
                titleMaxLines = 2,
                trailing = { IosSwitch(checked = state.isOn, onCheckedChange = toggle) },
                onClick = { toggle(!state.isOn) },
            )
        }
        // Also while they are off: that is when one that breaks the app can be taken out.
        if (state.isOn || state.installed.isNotEmpty()) {
            SettingsGroup(header = stringResource(R.string.extensions_added)) {
                state.installed.forEachIndexed { index, extension ->
                    if (index > 0) RowDivider()
                    ExtensionRow(
                        extension = extension,
                        onEnable = { on ->
                            haptics.play(if (on) Haptic.ToggleOn else Haptic.ToggleOff)
                            scope.launch { ExtensionManager.setEnabled(extension.id, on) }
                        },
                        onRemove = { alerts.removing = extension },
                    )
                    ExtensionPages.all.filter { it.extensionId == extension.id }.forEach { page ->
                        RowDivider()
                        PageRow(page) { onOpenPage(page.extensionId, page.id) }
                    }
                }
                if (!state.isOn) return@SettingsGroup
                if (state.installed.isNotEmpty()) RowDivider()
                AddRow(
                    icon = SfIcons.Add,
                    title = stringResource(R.string.extension_add_link),
                    detail = stringResource(R.string.extension_add_link_detail),
                    enabled = !alerts.busy,
                    onClick = {
                        alerts.linkProblem = null
                        alerts.link = ""
                    },
                )
                RowDivider()
                AddRow(
                    icon = SfIcons.Folder,
                    title = stringResource(if (alerts.busy) R.string.extension_adding else R.string.extension_add_file),
                    detail = stringResource(R.string.extension_add_file_detail),
                    enabled = !alerts.busy,
                    // Every type: file managers disagree on what an APK's is, and would grey some out.
                    onClick = {
                        try {
                            filePicker.launch(arrayOf("*/*"))
                        } catch (_: ActivityNotFoundException) {
                            // Some car units and music players ship without one.
                            alerts.problem = context.getString(R.string.extension_error_no_picker)
                        }
                    },
                )
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

/** Draws whichever of [alerts] is up, over the whole app, for the reason `DriveBackupAlertsHost` gives. */
@Composable
fun ExtensionAlertsHost(
    alerts: ExtensionAlerts,
    hazeState: HazeState,
    onOpenPage: (extensionId: String, pageId: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { ExtensionPages.toOpen.collect { onOpenPage(it.extensionId, it.id) } }

    if (alerts.turningOn) {
        ConfirmationAlert(
            hazeState = hazeState,
            title = stringResource(R.string.extensions_warning_title),
            description = stringResource(R.string.extensions_warning_body),
            confirmLabel = stringResource(R.string.extensions_turn_on),
            onConfirm = {
                alerts.turningOn = false
                scope.launch { ExtensionManager.setOn(true) }
            },
            onDismiss = { alerts.turningOn = false },
        )
    }

    alerts.link?.let { link ->
        TextValueAlert(
            hazeState = hazeState,
            title = stringResource(R.string.extension_add_link),
            message = alerts.linkProblem ?: stringResource(R.string.extension_add_link_detail),
            placeholder = "https://",
            value = link,
            onValueChange = { alerts.link = it },
            saveLabel = stringResource(if (alerts.busy) R.string.extension_adding else R.string.extension_add),
            saveEnabled = link.isNotBlank() && !alerts.busy,
            onSave = {
                scope.launch {
                    alerts.run({
                        // The field may have been closed while this was still downloading.
                        val problem = context.installProblem(it)
                        if (alerts.link == null) alerts.problem = problem else alerts.linkProblem = problem
                    }) {
                        alerts.pending = ExtensionManager.openLink(link)
                        alerts.link = null
                    }
                }
            },
            onDismiss = { alerts.link = null },
        )
    }

    alerts.pending?.let { pending ->
        InstallAlert(
            pending = pending,
            askedBy = null,
            hazeState = hazeState,
            onConfirm = {
                alerts.pending = null
                scope.launch {
                    alerts.run({ alerts.problem = context.installProblem(it) }) { ExtensionManager.install(pending) }
                }
            },
            onDismiss = {
                alerts.pending = null
                ExtensionManager.discard(pending)
            },
        )
    }

    alerts.removing?.let { extension ->
        ConfirmationAlert(
            hazeState = hazeState,
            title = stringResource(R.string.extension_remove_title, extension.name),
            description = stringResource(R.string.extension_remove_body),
            confirmLabel = stringResource(R.string.remove),
            onConfirm = {
                alerts.removing = null
                scope.launch { ExtensionManager.remove(extension.id) }
            },
            onDismiss = { alerts.removing = null },
        )
    }

    alerts.problem?.let { problem ->
        InfoAlert(
            hazeState = hazeState,
            title = stringResource(R.string.extension_error_title),
            description = problem,
            onDismiss = { alerts.problem = null },
        )
    }

    // After any of the user's own.
    val request by ExtensionManager.installRequests.asking.collectAsStateWithLifecycle()
    request?.takeUnless { alerts.isAnyUp }?.let { asked ->
        InstallAlert(
            pending = asked.pending,
            askedBy = asked.askedBy,
            hazeState = hazeState,
            onConfirm = { asked.answer(true) },
            onDismiss = { asked.answer(false) },
        )
    }
}

/** The last question before an extension is added. [askedBy] is the one that wants it, or null for the user. */
@Composable
private fun InstallAlert(
    pending: PendingInstall,
    askedBy: String?,
    hazeState: HazeState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val about = stringResource(
        R.string.extension_install_body,
        pending.item.version,
        pending.site ?: stringResource(R.string.extension_from_file),
        // Enough of the fingerprint to compare with one its author has published.
        pending.item.signers.joinToString { it.take(16).chunked(4).joinToString(" ") },
    )
    ConfirmationAlert(
        hazeState = hazeState,
        title = stringResource(
            if (pending.replaces == null) R.string.extension_install_title else R.string.extension_update_title,
            pending.item.name,
        ),
        description = if (askedBy == null) about else "${stringResource(R.string.extension_asked_by, askedBy)}\n\n$about",
        confirmLabel = stringResource(if (pending.replaces == null) R.string.extension_add else R.string.extension_update),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        // An extension can ask at any time, also while the player or a sheet is open.
        inOwnWindow = askedBy != null,
    )
}

/** A page an extension has added, or nothing once the extension is gone: [onGone] then leaves it. */
@Composable
internal fun ExtensionPageHost(extensionId: String, pageId: String, contentPadding: PaddingValues, onGone: () -> Unit) {
    val page = ExtensionPages.find(extensionId, pageId)
    if (page == null) LaunchedEffect(Unit) { onGone() } else page.content(contentPadding)
}

private fun Context.installProblem(error: Throwable): String = getString(
    when ((error as? InstallException)?.problem) {
        InstallProblem.UNREACHABLE -> R.string.extension_error_unreachable
        InstallProblem.TOO_LARGE -> R.string.extension_error_too_large
        InstallProblem.NOT_AN_EXTENSION -> R.string.extension_error_invalid
        InstallProblem.UNSIGNED -> R.string.extension_error_unsigned
        InstallProblem.TOO_NEW -> R.string.extension_error_too_new
        InstallProblem.WRONG_VERSION -> R.string.extension_wrong_version
        InstallProblem.OTHER_SIGNER -> R.string.extension_error_signer
        InstallProblem.STORAGE, null -> R.string.extension_error_storage
    },
)

@Composable
private fun ExtensionRow(extension: InstalledExtension, onEnable: (Boolean) -> Unit, onRemove: () -> Unit) {
    val problem = when {
        extension.problem == ExtensionProblem.FAILED -> stringResource(R.string.extension_problem_failed)
        extension.problem == ExtensionProblem.CRASHED -> stringResource(R.string.extension_problem_crashed)
        extension.problem == ExtensionProblem.CHANGED -> stringResource(R.string.extension_problem_changed)
        !extension.runsOn(BuildConfig.VERSION_CODE) -> stringResource(R.string.extension_wrong_version)
        else -> null
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(start = ROW_INSET, end = ROW_INSET, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = extension.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = problem ?: stringResource(R.string.extension_version, extension.version),
                style = MaterialTheme.typography.bodyMedium,
                color = if (problem == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
            )
            // For whoever wrote it: this is all anyone has to go on without a computer attached.
            extension.problemDetail?.let { detail ->
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        IconButton(onClick = onRemove) {
            Icon(
                SfIcons.Trash,
                contentDescription = "${stringResource(R.string.remove)}: ${extension.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(4.dp))
        IosSwitch(
            checked = extension.enabled,
            onCheckedChange = onEnable,
            modifier = Modifier.semantics { contentDescription = extension.name },
        )
    }
}

@Composable
private fun PageRow(page: ExtensionPage, onClick: () -> Unit) {
    SettingsRow(title = page.title, onClick = onClick, titleMaxLines = 2)
}

@Composable
private fun AddRow(icon: ImageVector, title: String, detail: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(horizontal = ROW_INSET, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(ICON_SIZE),
        )
        Spacer(Modifier.width(ICON_GAP))
        Column(Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
