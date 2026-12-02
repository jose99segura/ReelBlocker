package app.reelblocker

import android.content.Context
import kotlin.math.roundToInt

/**
 * Onboarding "life calculator": turns the user's daily short-video time into
 * years of life at that pace. The "aha" moment competitors use before the
 * permission request (BackToLife's life-in-weeks grid, Opal's "17 years").
 *
 * Kept honest and simple: no age question, a fixed horizon of [HORIZON_YEARS]
 * years, and the copy says "at this pace" so it reads as a projection.
 */
object LifeCalc {

    /** Answer chips, in minutes per day. The last one means "4 h or more". */
    val MINUTE_OPTIONS = listOf(30, 60, 120, 180, 240)

    const val HORIZON_YEARS = 60

    private const val PREFS = "reelblocker_prefs"
    private const val KEY_MINUTES = "onboarding_scroll_minutes"

    /** Whole years spent on short video over [horizonYears] at [minutesPerDay]. */
    fun yearsLost(minutesPerDay: Int, horizonYears: Int = HORIZON_YEARS): Int =
        (minutesPerDay / 60.0 / 24.0 * horizonYears).roundToInt()

    /** Days per year spent on short video at [minutesPerDay]. */
    fun daysPerYear(minutesPerDay: Int): Int =
        (minutesPerDay * 365 / 60.0 / 24.0).roundToInt()

    fun save(ctx: Context, minutesPerDay: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(KEY_MINUTES, minutesPerDay).apply()
    }

    fun saved(ctx: Context): Int? {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (p.contains(KEY_MINUTES)) p.getInt(KEY_MINUTES, 0) else null
    }
}

/**
 * Home card counting down to the end of the Founder window
 * ([Premium.FOUNDER_CUTOFF_MS]). The deadline is public and fixed, so the
 * urgency is honest. Only for non-Pro users, only in the last
 * [SHOW_FROM_DAYS] days; closing it snoozes it for [SNOOZE_MS] except in the
 * final [ALWAYS_SHOW_DAYS] days.
 */
object FounderCountdown {

    const val SHOW_FROM_DAYS = 31
    const val ALWAYS_SHOW_DAYS = 3
    const val SNOOZE_MS = 3L * 24 * 60 * 60 * 1000
    private const val DAY_MS = 24L * 60 * 60 * 1000

    private const val PREFS = "reelblocker_prefs"
    private const val KEY_DISMISSED_MS = "founder_countdown_dismissed_ms"

    /** Days left until the cutoff, rounded up (1 on the last day), 0 once passed. */
    fun daysLeft(nowMs: Long, cutoffMs: Long = Premium.FOUNDER_CUTOFF_MS): Int {
        val left = cutoffMs - nowMs
        return if (left <= 0) 0 else ((left + DAY_MS - 1) / DAY_MS).toInt()
    }

    /** Pure visibility rule, kept free of Context so it can be unit-tested. */
    fun shouldShow(isPro: Boolean, nowMs: Long, dismissedMs: Long, cutoffMs: Long = Premium.FOUNDER_CUTOFF_MS): Boolean {
        if (isPro) return false
        val days = daysLeft(nowMs, cutoffMs)
        if (days == 0 || days > SHOW_FROM_DAYS) return false
        if (days <= ALWAYS_SHOW_DAYS) return true
        return dismissedMs == 0L || nowMs - dismissedMs >= SNOOZE_MS
    }

    fun isVisible(ctx: Context): Boolean = shouldShow(
        isPro = Premium.isPro(ctx),
        nowMs = System.currentTimeMillis(),
        dismissedMs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_DISMISSED_MS, 0L)
    )

    fun dismiss(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(KEY_DISMISSED_MS, System.currentTimeMillis()).apply()
    }

    // ---- Notice for people who already bought: "3.0 brings a yearly price, you keep Pro forever" ----

    private const val KEY_FOUNDER_NOTICE_DISMISSED = "founder_notice_dismissed"

    /**
     * Founders see one reassuring card before the price change: the paid plan
     * becomes yearly, they keep Pro forever. Closing it hides it for good.
     */
    fun shouldShowFounderNotice(isFounder: Boolean, nowMs: Long, dismissed: Boolean, cutoffMs: Long = Premium.FOUNDER_CUTOFF_MS): Boolean =
        isFounder && !dismissed && daysLeft(nowMs, cutoffMs) in 1..SHOW_FROM_DAYS

    fun isFounderNoticeVisible(ctx: Context): Boolean = shouldShowFounderNotice(
        isFounder = Premium.isPro(ctx) && Premium.isFounder(ctx),
        nowMs = System.currentTimeMillis(),
        dismissed = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_FOUNDER_NOTICE_DISMISSED, false)
    )

    fun dismissFounderNotice(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_FOUNDER_NOTICE_DISMISSED, true).apply()
    }
}
