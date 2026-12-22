package app.reelblocker

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Shown when the accessibility service is still switched on in settings but is
 * not running: the phone (usually its battery manager) killed it. Unlike
 * [ExternalDisableDialog] the streak is kept, because the user turned nothing
 * off; the sheet explains how to stop it happening again.
 */
@Composable
internal fun ServiceKilledDialog(
    onFixBattery: () -> Unit,
    onReactivate: () -> Unit,
    onDismiss: () -> Unit
) = BastaSheet(onDismiss) { close ->
    SheetIcon(Icons.Outlined.BatteryAlert)
    SheetTitle(stringResource(R.string.service_killed_title), stringResource(R.string.service_killed_body))
    SheetButton(stringResource(R.string.service_killed_battery), onClick = onFixBattery)
    SheetTextButton(stringResource(R.string.service_killed_reactivate), onClick = onReactivate)
    SheetTextButton(stringResource(R.string.action_dismiss), onClick = close)
}
