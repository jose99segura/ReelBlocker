package app.reelblocker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import java.util.concurrent.TimeUnit

/**
 * Sunday-evening summary notification: blocks this week, time won back and the
 * current streak. A blocker that works is an app nobody opens; this is the
 * weekly reminder of what it did. Skipped while protection is off (HealthCheck
 * already warns about that) and in the user's first week.
 */
class WeeklySummaryWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        if (!Streak.shouldBeProtecting(ctx)) {
            Log.d(TAG, "doWork: not protecting, no summary")
            return Result.success()
        }
        val blocks = Stats.readLastDays(ctx, 7).sumOf { it.counts.total }
        val streak = Streak.current(ctx).count
        if (blocks == 0 && streak < 7) {
            Log.d(TAG, "doWork: nothing to report yet")
            return Result.success()
        }
        val body = WeeklySummary.body(ctx, blocks, streak)
        post(ctx, ctx.getString(R.string.weekly_summary_title), body)
        return Result.success()
    }

    private fun post(ctx: Context, title: String, body: String) = Notifier.post(
        ctx, CHANNEL_ID,
        ctx.getString(R.string.weekly_summary_channel_name),
        ctx.getString(R.string.weekly_summary_channel_desc),
        NOTIF_ID, title, body
    )

    companion object {
        private const val TAG = "ReelBlocker.Weekly"
        private const val UNIQUE_NAME = "weekly_summary"
        private const val CHANNEL_ID = "weekly_summary"
        private const val NOTIF_ID = 4201

        /**
         * Weekly, first run next Sunday at 19:00. KEEP so opening the app does
         * not push the first run back every time.
         */
        fun schedule(ctx: Context) {
            val request = PeriodicWorkRequestBuilder<WeeklySummaryWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(WeeklySummary.millisUntilNextSunday19(LocalDateTime.now()), TimeUnit.MILLISECONDS)
                .build()
            WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
                UNIQUE_NAME, ExistingPeriodicWorkPolicy.KEEP, request
            )
        }
    }
}

/** Text and timing for [WeeklySummaryWorker]; the timing part is pure. */
object WeeklySummary {
    fun millisUntilNextSunday19(now: LocalDateTime): Long {
        var target = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            .withHour(19).withMinute(0).withSecond(0).withNano(0)
        if (!target.isAfter(now)) target = target.plusWeeks(1)
        return Duration.between(now, target).toMillis()
    }

    fun body(ctx: Context, blocks: Int, streak: Int): String {
        val streakText = ctx.resources.getQuantityString(R.plurals.weekly_summary_streak, streak, streak)
        return if (blocks > 0) {
            ctx.resources.getQuantityString(
                R.plurals.weekly_summary_body, blocks, blocks,
                formatTimeSaved(blocks * Stats.SECONDS_PER_BLOCK)
            ) + " " + streakText
        } else {
            ctx.getString(R.string.weekly_summary_body_clean) + " " + streakText
        }
    }
}
