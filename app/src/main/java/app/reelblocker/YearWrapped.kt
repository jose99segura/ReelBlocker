package app.reelblocker

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.ZoneId

/**
 * "Basta! Wrapped": a year-in-review share card offered on Home from
 * 1 December to 10 January, when everyone is posting their year. Dismissed
 * once per year.
 */
object YearWrapped {
    private const val PREFS = "reelblocker_prefs"
    private const val KEY_DISMISSED_YEAR = "wrapped_dismissed_year"

    /** Last day of January on which the card is still offered. */
    const val JANUARY_LAST_DAY = 10

    /** The year being reviewed on [date], or null outside the season. Pure. */
    fun seasonYear(date: LocalDate): Int? = when {
        date.monthValue == 12 -> date.year
        date.monthValue == 1 && date.dayOfMonth <= JANUARY_LAST_DAY -> date.year - 1
        else -> null
    }

    /** Pure visibility rule: in season, something to show, not dismissed this season. */
    fun shouldShow(date: LocalDate, lifetimeBlocks: Long, dismissedYear: Int): Boolean {
        val year = seasonYear(date) ?: return false
        return lifetimeBlocks > 0 && dismissedYear != year
    }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun today(): LocalDate = LocalDate.now(ZoneId.systemDefault())

    fun currentYear(): Int? = seasonYear(today())

    fun isVisible(ctx: Context): Boolean =
        shouldShow(today(), Stats.lifetimeBlocks(ctx), prefs(ctx).getInt(KEY_DISMISSED_YEAR, 0))

    fun dismiss(ctx: Context) {
        val year = currentYear() ?: return
        prefs(ctx).edit().putInt(KEY_DISMISSED_YEAR, year).apply()
    }
}

/** Home card that opens the year-in-review share sheet. */
@Composable
internal fun YearWrappedCard(year: Int, onShare: () -> Unit, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CardMargin),
        shape = CardShape,
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Column(modifier = Modifier.padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.wrapped_card_title, year),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f).padding(top = 12.dp)
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.rate_card_dismiss_cd),
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(end = 12.dp)) {
                Text(
                    text = stringResource(R.string.wrapped_card_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(14.dp))
                Button(onClick = onShare, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.wrapped_card_cta))
                }
            }
        }
    }
}
