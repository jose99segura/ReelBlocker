package app.reelblocker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay

private const val CONFIRM_WAIT_SECONDS = 30

/** Before switching one app off: what is lost, and a wait so it is never an impulse. */
@Composable
fun AppDisableDialog(
    appLabel: String,
    breakAvailable: Boolean,
    onDismiss: () -> Unit,
    onConfirmDisable: () -> Unit,
    onTakeBreak: () -> Unit
) = BastaSheet(onDismiss) { close ->
    val ctx = LocalContext.current
    val streak = remember { Streak.current(ctx) }
    val species = remember { Collection.currentSpecies(ctx) }
    var secondsLeft by remember { mutableIntStateOf(CONFIRM_WAIT_SECONDS) }
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }

    SheetCreature(MascotLevel.forDays(streak.count), species, sad = true)
    SheetTitle(
        stringResource(R.string.app_disable_confirm_title, appLabel),
        if (streak.count == 0) stringResource(R.string.app_disable_no_streak)
        else stringResource(R.string.app_disable_detail_line2, appLabel) + " " +
            stringResource(R.string.app_disable_detail_line3, streak.record)
    )
    SheetButton(stringResource(R.string.app_disable_confirm_keep), onClick = close)
    if (breakAvailable) SheetTextButton(stringResource(R.string.app_disable_confirm_alternative)) {
        onTakeBreak()
        close()
    }
    val disable = stringResource(R.string.app_disable_confirm_disable)
    SheetTextButton(
        text = if (secondsLeft > 0) "$disable · $secondsLeft s" else disable,
        enabled = secondsLeft == 0,
        danger = true,
        onClick = onConfirmDisable
    )
}
