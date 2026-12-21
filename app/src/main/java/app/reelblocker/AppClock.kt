package app.reelblocker

import android.content.Context
import java.time.LocalDate
import java.time.ZoneId

/**
 * The app's notion of "now" for date logic (streak days, daily stats, the
 * Founder cutoff, Wrapped season, reminders). In release builds it is the
 * real clock. Debug builds can shift it by whole days from Settings → Dev
 * tools, to test day 21, the 15 January 2027 switch or a nest without waiting.
 *
 * The offset lives in memory and in its own prefs file (not backed up). It is
 * loaded by [load] when the activity starts, so code running before that (a
 * worker on a cold start, the accessibility service) still sees the real date:
 * a debug-only limitation, good enough for testing screens.
 */
object AppClock {
    private const val PREFS = "debug_clock"
    private const val KEY_OFFSET_DAYS = "offset_days"
    private const val DAY_MS = 24L * 60 * 60 * 1000

    @Volatile
    var offsetDays: Long = 0
        private set

    fun nowMs(): Long = System.currentTimeMillis() + offsetDays * DAY_MS

    fun today(): LocalDate = LocalDate.now(ZoneId.systemDefault()).plusDays(offsetDays)

    fun load(ctx: Context) {
        if (!BuildConfig.DEBUG) return
        offsetDays = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_OFFSET_DAYS, 0)
    }

    /** Debug only: moves the app's date so that today is [date]. */
    fun devSetToday(ctx: Context, date: LocalDate) {
        devSetOffset(ctx, java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(ZoneId.systemDefault()), date))
    }

    fun devSetOffset(ctx: Context, days: Long) {
        if (!BuildConfig.DEBUG) return
        offsetDays = days
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putLong(KEY_OFFSET_DAYS, days).apply()
    }
}
