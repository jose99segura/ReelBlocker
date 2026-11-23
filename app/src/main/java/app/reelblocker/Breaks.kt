package app.reelblocker

import android.content.Context
import android.util.Log
import java.time.LocalDate
import java.time.ZoneId

/**
 * Breaks — Pro feature. Pauses Reels/Shorts blocking for a few minutes without
 * breaking the streak.
 *
 * Strict by default (1 break of 10 minutes per calendar day). Each Pro user can
 * loosen it to up to [MAX_PER_DAY] breaks a day and pick the length from
 * [DURATION_OPTIONS_MIN], so people who find the default too rigid have a way
 * out instead of uninstalling, while those who want a firm hand keep it.
 *
 * Persisted in the same SharedPreferences as [Stats] and [Streak].
 */
object Breaks {
    private const val TAG = "ReelBlocker.Breaks"
    private const val PREFS = "reelblocker_prefs"

    private const val KEY_BREAK_END_MS = "break_end_ms"
    private const val KEY_BREAK_CONSUMED_DATE = "break_consumed_date"
    private const val KEY_BREAK_CONSUMED_COUNT = "break_consumed_count"
    private const val KEY_PER_DAY = "break_per_day"
    private const val KEY_DURATION_MIN = "break_duration_min"

    val PER_DAY_OPTIONS = listOf(1, 2, 3)
    val DURATION_OPTIONS_MIN = listOf(5, 10, 15)
    const val DEFAULT_PER_DAY = 1
    const val DEFAULT_DURATION_MIN = 10
    const val MAX_PER_DAY = 3

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun today(): String =
        LocalDate.now(ZoneId.systemDefault()).toString()

    // ---- Pure rules (unit-tested) ----

    /**
     * Breaks already used on [today]. Installs from before the per-day count
     * only stored the date, so a matching date with no count means one used.
     */
    fun usedOn(today: String, consumedDate: String?, consumedCount: Int?): Int = when {
        consumedDate != today -> 0
        consumedCount == null -> 1
        else -> consumedCount
    }

    fun remaining(perDay: Int, used: Int): Int = (perDay - used).coerceAtLeast(0)

    fun clampPerDay(value: Int): Int =
        if (value in PER_DAY_OPTIONS) value else DEFAULT_PER_DAY

    fun clampDurationMin(value: Int): Int =
        if (value in DURATION_OPTIONS_MIN) value else DEFAULT_DURATION_MIN

    // ---- Settings ----

    fun perDay(ctx: Context): Int =
        clampPerDay(prefs(ctx).getInt(KEY_PER_DAY, DEFAULT_PER_DAY))

    fun durationMin(ctx: Context): Int =
        clampDurationMin(prefs(ctx).getInt(KEY_DURATION_MIN, DEFAULT_DURATION_MIN))

    fun setPerDay(ctx: Context, value: Int) {
        prefs(ctx).edit().putInt(KEY_PER_DAY, clampPerDay(value)).apply()
    }

    fun setDurationMin(ctx: Context, value: Int) {
        prefs(ctx).edit().putInt(KEY_DURATION_MIN, clampDurationMin(value)).apply()
    }

    // ---- State ----

    private fun usedToday(ctx: Context): Int {
        val p = prefs(ctx)
        val count = if (p.contains(KEY_BREAK_CONSUMED_COUNT)) p.getInt(KEY_BREAK_CONSUMED_COUNT, 0) else null
        return usedOn(today(), p.getString(KEY_BREAK_CONSUMED_DATE, null), count)
    }

    /** Breaks still available today. */
    fun remainingToday(ctx: Context): Int = remaining(perDay(ctx), usedToday(ctx))

    /** Is at least one break still available today? */
    fun isAvailableToday(ctx: Context): Boolean = remainingToday(ctx) > 0

    /** Is a break running right now? */
    fun isOnBreak(ctx: Context): Boolean {
        val endMs = prefs(ctx).getLong(KEY_BREAK_END_MS, 0L)
        return System.currentTimeMillis() < endMs
    }

    /** Millis left in the running break, or null if there is none. */
    fun millisRemaining(ctx: Context): Long? {
        val endMs = prefs(ctx).getLong(KEY_BREAK_END_MS, 0L)
        val remaining = endMs - System.currentTimeMillis()
        return if (remaining > 0L) remaining else null
    }

    /**
     * Starts a break of the configured length and counts it against today's
     * quota. Requires Pro. Returns false if the user is not Pro, today's breaks
     * are used up, or a break is already running.
     */
    fun start(ctx: Context): Boolean {
        if (!Premium.isPro(ctx)) {
            Log.d(TAG, "start: not Pro, ignoring")
            return false
        }
        if (isOnBreak(ctx)) {
            Log.d(TAG, "start: already on a break, ignoring")
            return false
        }
        val used = usedToday(ctx)
        if (remaining(perDay(ctx), used) <= 0) {
            Log.d(TAG, "start: no breaks left today, ignoring")
            return false
        }
        val endMs = System.currentTimeMillis() + durationMin(ctx) * 60_000L
        prefs(ctx).edit()
            .putLong(KEY_BREAK_END_MS, endMs)
            .putString(KEY_BREAK_CONSUMED_DATE, today())
            .putInt(KEY_BREAK_CONSUMED_COUNT, used + 1)
            .apply()
        Log.d(TAG, "start: break ${used + 1} started, ends at $endMs")
        return true
    }

    /** Ends the running break early. The break still counts as used. */
    fun endEarly(ctx: Context) {
        prefs(ctx).edit().putLong(KEY_BREAK_END_MS, 0L).apply()
        Log.d(TAG, "endEarly: break ended manually")
    }
}
