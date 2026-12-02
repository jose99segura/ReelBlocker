package app.reelblocker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Posts a plain local notification that opens the app. Shared by the reminders. */
object Notifier {
    private const val TAG = "ReelBlocker.Notifier"

    fun post(
        ctx: Context,
        channelId: String,
        channelName: String,
        channelDesc: String,
        id: Int,
        title: String,
        body: String,
        extra: String? = null
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = ctx.getSystemService(NotificationManager::class.java)
            if (mgr != null && mgr.getNotificationChannel(channelId) == null) {
                mgr.createNotificationChannel(
                    NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_DEFAULT)
                        .apply { description = channelDesc }
                )
            }
        }
        val launch = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            extra?.let { putExtra(it, true) }
        }
        val pending = launch?.let {
            PendingIntent.getActivity(ctx, id, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val notif = NotificationCompat.Builder(ctx, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .apply { pending?.let { setContentIntent(it) } }
            .build()
        try {
            NotificationManagerCompat.from(ctx).notify(id, notif)
        } catch (e: SecurityException) {
            Log.d(TAG, "notify failed: ${e.message}")
        }
    }
}

/**
 * Two low-frequency reminders, checked from [StreakWorker] (every ~6 h):
 *  - Founder deadline, free users only: once at 7 days left, once on the last day.
 *    Two notifications in total, ever.
 *  - Evolution tomorrow: the day before the mascot cracks (3), hatches (8) or
 *    graduates (21). Three per 21-day cycle, only while protecting.
 * Never at night, and both live in their own "Reminders" channel so they can
 * be switched off without losing the protection alerts.
 */
object Reminders {
    private const val PREFS = "reelblocker_prefs"
    private const val KEY_FOUNDER_7_SENT = "reminder_founder_7_sent"
    private const val KEY_FOUNDER_LAST_SENT = "reminder_founder_last_sent"
    private const val KEY_EVOLUTION_SENT_FOR = "reminder_evolution_sent_for"
    private const val KEY_WRAPPED_SENT_YEAR = "reminder_wrapped_sent_year"
    const val EXTRA_OPEN_WRAPPED = "open_wrapped"
    private const val NOTIF_WRAPPED = 4303

    private const val CHANNEL_ID = "reminders"
    private const val NOTIF_FOUNDER = 4301
    private const val NOTIF_EVOLUTION = 4302

    /** Notifications only go out between 10:00 and 20:59 local time. */
    const val FIRST_HOUR = 10
    const val LAST_HOUR = 20

    enum class FounderReminder { SEVEN_DAYS, LAST_DAY }

    fun isDaytime(time: LocalTime): Boolean = time.hour in FIRST_HOUR..LAST_HOUR

    /** Pure: which Founder reminder is due, if any. */
    fun founderReminderDue(isPro: Boolean, daysLeft: Int, sevenSent: Boolean, lastSent: Boolean): FounderReminder? =
        when {
            isPro || daysLeft <= 0 -> null
            daysLeft == 1 && !lastSent -> FounderReminder.LAST_DAY
            daysLeft in 2..7 && !sevenSent && !lastSent -> FounderReminder.SEVEN_DAYS
            else -> null
        }

    /** Pure: the level reached tomorrow, if tomorrow is an evolution day. */
    fun evolutionTomorrow(protecting: Boolean, streakCount: Int): MascotLevel? {
        if (!protecting || streakCount <= 0) return null
        if (MascotLevel.daysToNext(streakCount) != 1) return null
        return MascotLevel.forDays(streakCount + 1)
    }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun check(ctx: Context) {
        val now = java.time.LocalDateTime.now(ZoneId.systemDefault())
        if (!isDaytime(now.toLocalTime())) return
        checkFounder(ctx)
        checkEvolution(ctx, now.toLocalDate())
        checkWrapped(ctx)
    }

    private fun checkFounder(ctx: Context) {
        val p = prefs(ctx)
        val daysLeft = FounderCountdown.daysLeft(System.currentTimeMillis())
        val due = founderReminderDue(
            Premium.isPro(ctx), daysLeft,
            p.getBoolean(KEY_FOUNDER_7_SENT, false), p.getBoolean(KEY_FOUNDER_LAST_SENT, false)
        ) ?: return
        val (title, body) = when (due) {
            FounderReminder.SEVEN_DAYS -> ctx.getString(R.string.reminder_founder_7_title) to
                ctx.getString(
                    R.string.reminder_founder_7_body, Premium.FOUNDER_PRICE, Premium.ANNUAL_PRICE,
                    Premium.lastFounderDayLabel(), Premium.cutoffDayLabel()
                )
            FounderReminder.LAST_DAY -> ctx.getString(R.string.reminder_founder_last_title) to
                ctx.getString(R.string.reminder_founder_last_body, Premium.FOUNDER_PRICE, Premium.ANNUAL_PRICE)
        }
        post(ctx, NOTIF_FOUNDER, title, body)
        p.edit().putBoolean(
            if (due == FounderReminder.SEVEN_DAYS) KEY_FOUNDER_7_SENT else KEY_FOUNDER_LAST_SENT, true
        ).apply()
    }

    private fun checkEvolution(ctx: Context, today: LocalDate) {
        val p = prefs(ctx)
        val tomorrow = today.plusDays(1).toString()
        if (p.getString(KEY_EVOLUTION_SENT_FOR, null) == tomorrow) return
        val level = evolutionTomorrow(Streak.shouldBeProtecting(ctx), Streak.current(ctx).count) ?: return
        val species = ctx.getString(Collection.currentSpecies(ctx).displayNameRes)
        val body = when (level) {
            MascotLevel.CRACKING -> ctx.getString(R.string.reminder_evolution_cracking, species)
            MascotLevel.HATCHLING -> ctx.getString(R.string.reminder_evolution_hatchling, species)
            MascotLevel.ADULT -> ctx.getString(R.string.reminder_evolution_adult, species)
            else -> return
        }
        post(ctx, NOTIF_EVOLUTION, ctx.getString(R.string.reminder_evolution_title), body)
        p.edit().putString(KEY_EVOLUTION_SENT_FOR, tomorrow).apply()
    }

    /**
     * Once per season: "your year is ready". Runs from the worker, so it also
     * fires shortly after the update that brings the feature lands.
     */
    private fun checkWrapped(ctx: Context) {
        val p = prefs(ctx)
        val year = YearWrapped.currentYear() ?: return
        if (p.getInt(KEY_WRAPPED_SENT_YEAR, 0) == year || !YearWrapped.isVisible(ctx)) return
        post(
            ctx, NOTIF_WRAPPED,
            ctx.getString(R.string.reminder_wrapped_title, year),
            ctx.getString(R.string.reminder_wrapped_body),
            EXTRA_OPEN_WRAPPED
        )
        p.edit().putInt(KEY_WRAPPED_SENT_YEAR, year).apply()
    }

    private fun post(ctx: Context, id: Int, title: String, body: String, extra: String? = null) = Notifier.post(
        ctx, CHANNEL_ID,
        ctx.getString(R.string.reminders_channel_name),
        ctx.getString(R.string.reminders_channel_desc),
        id, title, body, extra
    )
}
