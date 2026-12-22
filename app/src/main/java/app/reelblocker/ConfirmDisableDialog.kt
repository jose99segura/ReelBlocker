package app.reelblocker

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

/** Before switching the protection off from inside the app: the sad creature and what is lost. */
@Composable
fun ConfirmDisableDialog(
    streakCount: Int,
    level: MascotLevel,
    species: MascotSpecies = MascotSpecies.CLASICA,
    onDismiss: () -> Unit,
    onConfirmDisable: () -> Unit
) = BastaSheet(onDismiss) { close ->
    val bold = SpanStyle(fontWeight = FontWeight.Bold)
    val days = pluralStringResource(R.plurals.plural_days_count, streakCount, streakCount)
    val levelName = stringResource(level.displayNameRes)
    val before = stringResource(R.string.confirm_disable_body_part1)
    val between = stringResource(R.string.confirm_disable_body_part2)
    val after = stringResource(R.string.confirm_disable_body_part3)
    SheetCreature(level, species, sad = true)
    SheetTitle(
        stringResource(R.string.confirm_disable_title),
        buildAnnotatedString {
            append(before)
            withStyle(bold) { append(days) }
            append(between)
            withStyle(bold) { append(levelName) }
            append(after)
        }
    )
    // Staying is the primary button on purpose.
    SheetButton(stringResource(R.string.confirm_disable_keep), onClick = close)
    SheetTextButton(stringResource(R.string.confirm_disable_action), danger = true, onClick = onConfirmDisable)
}
