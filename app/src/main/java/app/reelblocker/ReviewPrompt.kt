package app.reelblocker

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.review.ReviewManagerFactory

private const val TAG = "ReelBlocker.Review"

/**
 * Google Play in-app review prompt.
 *
 * Asks once the current streak reaches [MIN_STREAK_DAYS]: by then the blocker
 * has demonstrably worked for several days, and it is early enough that most
 * users who stick around get asked. The first version waited for day 7 and
 * asked exactly once, which left the store listing below Play's minimum
 * rating count — few users reach day 7 of a strict streak with the app in the
 * foreground, and a single attempt swallowed by Google's quota was final.
 *
 * Google's ReviewManager gives no signal about whether the dialog was shown
 * (it has its own quota/cooldown), so every launch counts as an attempt.
 * Attempts are capped at [MAX_ASKS] and spaced [RETRY_INTERVAL_MS] apart, so a
 * user whose first prompt was suppressed gets another chance later without
 * being nagged. Never fires while the day-21 graduation screen is pending.
 *
 * Must be called from a live Activity context (UI thread, post-resume) —
 * never from [StreakWorker], which has no Activity to attach the flow to.
 */
object ReviewPrompt {

    const val MIN_STREAK_DAYS = 3
    const val MAX_ASKS = 3
    const val RETRY_INTERVAL_MS = 30L * 24 * 60 * 60 * 1000

    private const val PREFS = "reelblocker_prefs"
    private const val KEY_ASK_COUNT = "review_ask_count"
    private const val KEY_LAST_ASK_MS = "review_last_ask_ms"
    // Written by the day-7 version (2.0.4–2.0.6). Read only to migrate.
    private const val KEY_LEGACY_REQUESTED = "review_requested"

    /** Pure eligibility rule, kept free of Context so it can be unit-tested. */
    fun shouldAsk(streakDays: Int, asks: Int, lastAskMs: Long, nowMs: Long): Boolean =
        streakDays >= MIN_STREAK_DAYS &&
            asks < MAX_ASKS &&
            (asks == 0 || nowMs - lastAskMs >= RETRY_INTERVAL_MS)

    fun maybeRequest(ctx: Context) {
        // The old day-7 trigger left this flag behind; nothing else reads it.
        Streak.consumePendingMilestone(ctx)

        val activity = ctx as? Activity ?: return
        if (Collection.pendingGraduation(ctx) != null) return

        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        // An install already asked at day 7 counts as one attempt made long ago,
        // so it becomes eligible for a retry right away.
        val asks = if (p.contains(KEY_ASK_COUNT)) p.getInt(KEY_ASK_COUNT, 0)
            else if (p.getBoolean(KEY_LEGACY_REQUESTED, false)) 1 else 0
        val lastAskMs = p.getLong(KEY_LAST_ASK_MS, 0L)
        val now = System.currentTimeMillis()
        if (!shouldAsk(Streak.current(ctx).count, asks, lastAskMs, now)) return

        p.edit()
            .putInt(KEY_ASK_COUNT, asks + 1)
            .putLong(KEY_LAST_ASK_MS, now)
            .apply()

        try {
            val manager = ReviewManagerFactory.create(activity)
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    manager.launchReviewFlow(activity, task.result)
                    Log.d(TAG, "maybeRequest: review flow launched (attempt ${asks + 1})")
                } else {
                    Log.d(TAG, "maybeRequest: requestReviewFlow failed", task.exception)
                }
            }
        } catch (e: Exception) {
            // Nunca debe tumbar la app por un fallo de una API opcional.
            Log.d(TAG, "maybeRequest: unexpected error", e)
        }
    }
}
