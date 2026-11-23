package app.reelblocker

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Home-screen card that asks for a Play Store rating and links straight to the
 * listing.
 *
 * Complements [ReviewPrompt]: the in-app review dialog is rationed by Google and
 * gives no signal whether it was shown, so most eligible users never see it.
 * This card is ours, so it is visible every time the user opens Home until they
 * act on it. Rules, kept gentle on purpose:
 * - appears from day [MIN_STREAK_DAYS] of the streak, or once any mascot has
 *   graduated (the most satisfied moment);
 * - tapping "Rate" hides it for good;
 * - closing it hides it for [SNOOZE_MS]; a second close hides it for good.
 */
object RateCard {

    const val MIN_STREAK_DAYS = 3
    const val MAX_DISMISSALS = 2
    const val SNOOZE_MS = 30L * 24 * 60 * 60 * 1000

    private const val PREFS = "reelblocker_prefs"
    private const val KEY_RATED = "rate_card_rated"
    private const val KEY_DISMISS_COUNT = "rate_card_dismiss_count"
    private const val KEY_LAST_DISMISS_MS = "rate_card_last_dismiss_ms"

    /** Pure visibility rule, kept free of Context so it can be unit-tested. */
    fun shouldShow(
        streakDays: Int,
        hasGraduated: Boolean,
        rated: Boolean,
        dismissals: Int,
        lastDismissMs: Long,
        nowMs: Long
    ): Boolean =
        !rated &&
            dismissals < MAX_DISMISSALS &&
            (streakDays >= MIN_STREAK_DAYS || hasGraduated) &&
            (dismissals == 0 || nowMs - lastDismissMs >= SNOOZE_MS)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isVisible(ctx: Context): Boolean {
        val p = prefs(ctx)
        return shouldShow(
            streakDays = Streak.current(ctx).count,
            hasGraduated = Collection.read(ctx).isNotEmpty(),
            rated = p.getBoolean(KEY_RATED, false),
            dismissals = p.getInt(KEY_DISMISS_COUNT, 0),
            lastDismissMs = p.getLong(KEY_LAST_DISMISS_MS, 0L),
            nowMs = System.currentTimeMillis()
        )
    }

    /** Marks the card done for good and opens the Play listing. */
    fun rate(ctx: Context) {
        prefs(ctx).edit().putBoolean(KEY_RATED, true).apply()
        openPlayListing(ctx)
    }

    fun dismiss(ctx: Context) {
        val p = prefs(ctx)
        p.edit()
            .putInt(KEY_DISMISS_COUNT, p.getInt(KEY_DISMISS_COUNT, 0) + 1)
            .putLong(KEY_LAST_DISMISS_MS, System.currentTimeMillis())
            .apply()
    }

    private fun openPlayListing(ctx: Context) {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${Invite.PLAY_PACKAGE}"))
            .setPackage("com.android.vending")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            ctx.startActivity(market)
        } catch (_: ActivityNotFoundException) {
            ctx.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=${Invite.PLAY_PACKAGE}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}

private val StarGold = Color(0xFFF2C14E)

@Composable
internal fun RateAppCard(onRate: () -> Unit, onDismiss: () -> Unit) {
    SettingsCard {
        Column(modifier = Modifier.padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.weight(1f).padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(5) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = StarGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.rate_card_dismiss_cd),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(end = 12.dp)) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.rate_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.rate_card_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Button(onClick = onRate, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.rate_card_button))
                }
            }
        }
    }
}
