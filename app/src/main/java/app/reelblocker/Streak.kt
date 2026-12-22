package app.reelblocker

import android.content.Context
import android.util.Log
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Sistema de racha diaria. Cuenta dias consecutivos con el servicio activo y
 * persiste el estado en el mismo SharedPreferences que [Stats].
 *
 * Reglas:
 * - Si tick() se llama el mismo dia que la ultima actualizacion, no-op.
 * - Si se llama al dia siguiente, racha +1.
 * - Si se llama tras 2+ dias, racha se reinicia a 1 (sin dia de gracia en v1).
 * - Si el servicio se desactiva (detectado externamente o via UI), racha = 0.
 *
 * El flag de evolucion pendiente se activa cuando el nuevo [MascotLevel]
 * es diferente del anterior; la UI lo lee y dispara la celebracion.
 */
object Streak {
    private const val TAG = "ReelBlocker.Streak"
    private const val PREFS = "reelblocker_prefs"

    private const val KEY_COUNT = "streak_count"
    private const val KEY_LAST_DATE = "streak_last_valid_date"
    private const val KEY_RECORD = "streak_record"
    private const val KEY_RECORD_DATE = "streak_record_date"
    private const val KEY_LAST_SEEN_PROTECTING = "streak_last_seen_protecting"
    private const val KEY_PENDING_EVOLUTION_FROM = "streak_pending_evolution_from"
    private const val KEY_PENDING_MILESTONE_DAY = "streak_pending_milestone_day"
    private const val KEY_MIGRATION_V21_DONE = "migration_v21_done"
    /** Month ("2026-12") in which the streak freeze was last spent. */
    private const val KEY_FREEZE_USED_MONTH = "streak_freeze_used_month"
    /** Set when a freeze saved the streak; Home shows a one-time snackbar. */
    private const val KEY_FREEZE_NOTICE = "streak_freeze_notice"
    /** Calendar date on which the day's XP and coins were last paid. */
    private const val KEY_DAY_REWARD_DATE = "day_reward_paid_date"

    /**
     * Días intermedios de la racha que disparan una celebración compartible
     * (no la graduación del día 21 — esa es ceremonial y vive aparte).
     * Pensadas como hooks de virality orgánica: el usuario al día 7 / 14 ve
     * un share-prompt mientras la motivación sigue alta.
     */
    private val MILESTONE_DAYS = setOf(7, 14)

    data class State(
        val count: Int,
        val record: Int,
        val recordDate: String?,
        val level: MascotLevel,
        val daysToNextLevel: Int?,
        val progressInLevel: Float
    )

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun today(): LocalDate = AppClock.today()

    /**
     * Suma un dia si corresponde. Devuelve el contador resultante.
     * Marca evolucion pendiente si el nivel cambia.
     */
    fun tick(ctx: Context): Int {
        val p = prefs(ctx)
        val today = today()
        val lastDateStr = p.getString(KEY_LAST_DATE, null)
        val currentCount = p.getInt(KEY_COUNT, 0)

        var usedFreeze = false
        val newCount = if (lastDateStr == null) {
            1
        } else {
            val lastDate = try { LocalDate.parse(lastDateStr) } catch (_: Exception) { null }
            if (lastDate == null) {
                1
            } else {
                val daysBetween = ChronoUnit.DAYS.between(lastDate, today)
                val freezeAvailable = isFreezeAvailable(p.getString(KEY_FREEZE_USED_MONTH, null), today)
                val (count, freeze) = resolveTick(daysBetween, currentCount, freezeAvailable)
                usedFreeze = freeze
                count
            }
        }

        if (newCount == currentCount && p.getString(KEY_LAST_DATE, null) == today.toString()) {
            return currentCount  // no-op real
        }

        val oldLevel = MascotLevel.forDays(currentCount)
        val newLevel = MascotLevel.forDays(newCount)

        val editor = p.edit()
            .putInt(KEY_COUNT, newCount)
            .putString(KEY_LAST_DATE, today.toString())
        if (usedFreeze) {
            editor.putString(KEY_FREEZE_USED_MONTH, monthKey(today))
                .putBoolean(KEY_FREEZE_NOTICE, true)
            Log.d(TAG, "tick: one missed day covered by the streak freeze")
        }

        // Record historico.
        val record = p.getInt(KEY_RECORD, 0)
        if (newCount > record) {
            editor.putInt(KEY_RECORD, newCount)
            editor.putString(KEY_RECORD_DATE, today.toString())
        }

        // Marcar evolucion pendiente si subio de nivel.
        if (newLevel.ordinal > oldLevel.ordinal) {
            editor.putString(KEY_PENDING_EVOLUTION_FROM, oldLevel.name)
            Log.d(TAG, "tick: evolucion ${oldLevel.name} -> ${newLevel.name} (dia $newCount)")
        }

        // Marcar milestone pendiente solo al cruzar el día por primera vez en
        // esta racha (newCount > currentCount evita re-disparar en mismo día).
        if (newCount > currentCount && newCount in MILESTONE_DAYS) {
            editor.putInt(KEY_PENDING_MILESTONE_DAY, newCount)
            Log.d(TAG, "tick: milestone pendiente día $newCount")
        }

        editor.apply()

        // XP de perfil: hemos pasado el guard de no-op, así que se registra un
        // día protegido nuevo (como mucho una vez por día natural). Suma aunque
        // la racha se haya reiniciado a 1 — cada día activo cuenta de por vida.
        // Day rewards (XP + shop coins) are paid once per calendar date. Without
        // this, turning protection off and on again (which clears the last
        // date) re-paid them on every cycle, and so did the graduation day.
        if (p.getString(KEY_DAY_REWARD_DATE, null) != today.toString()) {
            p.edit().putString(KEY_DAY_REWARD_DATE, today.toString()).apply()
            Profile.addDayXp(ctx)
            Accessories.earn(
                ctx,
                Accessories.COINS_PER_DAY + if (newCount > currentCount) Accessories.milestoneCoins(newCount) else 0
            )
        }

        // Graduación: si acaba de alcanzar ADULT, archivar la mascota.
        // El editor anterior ya está apply'd; markPendingGraduation usa otro write.
        if (newLevel == MascotLevel.ADULT && oldLevel != MascotLevel.ADULT) {
            Collection.markPendingGraduation(ctx, Collection.currentSpecies(ctx))
        }
        Log.d(TAG, "tick: $currentCount -> $newCount (${newLevel.name})")
        return newCount
    }

    /**
     * Dev-only: fija la racha a [days] sin esperar el paso real del tiempo.
     * Actualiza last_valid_date a hoy y marca evolucion/graduacion pendientes
     * igual que hace [tick]. NO llamar desde flujo normal.
     */
    fun devSetDays(ctx: Context, days: Int) {
        val p = prefs(ctx)
        val today = today()
        val currentCount = p.getInt(KEY_COUNT, 0)
        val oldLevel = MascotLevel.forDays(currentCount)
        val newLevel = MascotLevel.forDays(days)
        val editor = p.edit()
            .putInt(KEY_COUNT, days)
            .putString(KEY_LAST_DATE, today.toString())
        val record = p.getInt(KEY_RECORD, 0)
        if (days > record) {
            editor.putInt(KEY_RECORD, days)
                .putString(KEY_RECORD_DATE, today.toString())
        }
        if (newLevel.ordinal > oldLevel.ordinal) {
            editor.putString(KEY_PENDING_EVOLUTION_FROM, oldLevel.name)
        }
        if (days > currentCount && days in MILESTONE_DAYS) {
            editor.putInt(KEY_PENDING_MILESTONE_DAY, days)
        }
        editor.apply()
        if (newLevel == MascotLevel.ADULT && oldLevel != MascotLevel.ADULT) {
            Collection.markPendingGraduation(ctx, Collection.currentSpecies(ctx))
        }
        Log.d(TAG, "devSetDays: $currentCount -> $days (${newLevel.name})")
    }

    // ---- Streak freeze ------------------------------------------------------
    // One per calendar month, automatic, for everyone. It covers exactly one
    // missed day (typically the OS killing the service while the user was not
    // looking). Turning protection off on purpose still breaks the streak via
    // [breakStreak]; the freeze never covers that.

    internal fun monthKey(date: LocalDate): String = date.toString().substring(0, 7)

    /** Pure: the freeze is available unless it was already spent this month. */
    internal fun isFreezeAvailable(usedMonth: String?, today: LocalDate): Boolean =
        usedMonth != monthKey(today)

    /**
     * Pure streak arithmetic for [tick]: (new count, freeze spent).
     * A gap of one missed day (daysBetween == 2) keeps the streak when a freeze
     * is available; the missed day itself is not counted.
     */
    internal fun resolveTick(daysBetween: Long, currentCount: Int, freezeAvailable: Boolean): Pair<Int, Boolean> =
        when {
            daysBetween == 0L -> currentCount to false   // already counted today
            daysBetween == 1L -> currentCount + 1 to false
            daysBetween < 0L -> currentCount to false    // clock went back, do nothing odd
            daysBetween == 2L && freezeAvailable && currentCount > 0 -> currentCount + 1 to true
            else -> 1 to false                            // missed days: restart
        }

    fun isFreezeAvailable(ctx: Context): Boolean =
        isFreezeAvailable(prefs(ctx).getString(KEY_FREEZE_USED_MONTH, null), today())

    /** Reads and clears the "a freeze saved your streak" flag. */
    fun consumeFreezeNotice(ctx: Context): Boolean {
        val p = prefs(ctx)
        if (!p.getBoolean(KEY_FREEZE_NOTICE, false)) return false
        p.edit().remove(KEY_FREEZE_NOTICE).apply()
        return true
    }

    /** Rompe la racha (a 0). Conserva el record. */
    fun breakStreak(ctx: Context, reason: String) {
        val p = prefs(ctx)
        val previous = p.getInt(KEY_COUNT, 0)
        if (previous == 0) return  // nada que romper
        p.edit()
            .putInt(KEY_COUNT, 0)
            .remove(KEY_LAST_DATE)
            .remove(KEY_PENDING_EVOLUTION_FROM)
            .remove(KEY_PENDING_MILESTONE_DAY)
            .apply()
        Log.d(TAG, "breakStreak: $previous -> 0 (motivo: $reason)")
    }

    /** Día del milestone pendiente (7 o 14), o null si no hay. */
    fun pendingMilestone(ctx: Context): Int? {
        val v = prefs(ctx).getInt(KEY_PENDING_MILESTONE_DAY, 0)
        return if (v == 0) null else v
    }

    /** Lee y limpia el milestone pendiente. */
    fun consumePendingMilestone(ctx: Context): Int? {
        val v = pendingMilestone(ctx) ?: return null
        prefs(ctx).edit().remove(KEY_PENDING_MILESTONE_DAY).apply()
        return v
    }

    /** Last day the streak was counted, or null right after a break or a graduation. */
    fun lastValidDate(ctx: Context): LocalDate? =
        prefs(ctx).getString(KEY_LAST_DATE, null)?.let {
            try { LocalDate.parse(it) } catch (_: Exception) { null }
        }

    fun current(ctx: Context): State {
        val p = prefs(ctx)
        val count = p.getInt(KEY_COUNT, 0)
        val record = p.getInt(KEY_RECORD, 0)
        val recordDate = p.getString(KEY_RECORD_DATE, null)
        val level = MascotLevel.forDays(count)
        return State(
            count = count,
            record = record,
            recordDate = recordDate,
            level = level,
            daysToNextLevel = MascotLevel.daysToNext(count),
            progressInLevel = MascotLevel.progressInLevel(count)
        )
    }

    /** Lee y limpia el flag de evolucion pendiente. */
    fun consumePendingEvolution(ctx: Context): MascotLevel? {
        val p = prefs(ctx)
        val fromName = p.getString(KEY_PENDING_EVOLUTION_FROM, null) ?: return null
        p.edit().remove(KEY_PENDING_EVOLUTION_FROM).apply()
        return try { MascotLevel.valueOf(fromName) } catch (_: Exception) { null }
    }

    /**
     * Devuelve true si la app realmente está protegiendo al usuario:
     * servicio de accesibilidad activo Y TODAS las apps instaladas de
     * BLOCKABLE_APPS están habilitadas en los toggles.
     *
     * Modelo estricto per-app: apagar cualquier toggle (IG o YT) ya cuenta
     * como dejar de proteger → la racha se rompe.
     */
    fun shouldBeProtecting(ctx: Context): Boolean {
        if (!isAccessibilityEnabled(ctx)) return false
        // Las apps Pro-only (Facebook) solo cuentan si el usuario es Pro: un
        // usuario Free con Facebook instalado no puede activarlo, así que no
        // debe impedirle proteger ni romperle la racha.
        val installed = Stats.BLOCKABLE_APPS.filter { (pkg, _) ->
            Stats.isAppAvailable(ctx, pkg) &&
                Stats.packageFamily(pkg).any { isAppInstalled(ctx, it) }
        }
        if (installed.isEmpty()) return false
        return installed.all { (pkg, _) -> Stats.isAppEnabled(ctx, pkg) }
    }

    /** Último estado de protección observado, para detectar transiciones. */
    fun wasProtecting(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_LAST_SEEN_PROTECTING, false)

    fun setProtectingSeen(ctx: Context, protecting: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_LAST_SEEN_PROTECTING, protecting).apply()
    }

    /**
     * One-shot al actualizar a la versión que baja la graduación a día 21.
     * Si el usuario ya estaba en una racha ≥ 21 con la regla antigua (30),
     * marca graduación pendiente inmediata para que vea la celebración al
     * abrir la app. Idempotente: se marca un flag en prefs y no vuelve a
     * ejecutarse.
     */
    fun migrateToV21IfNeeded(ctx: Context) {
        val p = prefs(ctx)
        if (p.getBoolean(KEY_MIGRATION_V21_DONE, false)) return
        val count = p.getInt(KEY_COUNT, 0)
        if (count >= MascotLevel.ADULT.minDays && Collection.pendingGraduation(ctx) == null) {
            Collection.markPendingGraduation(ctx, Collection.currentSpecies(ctx))
            Log.d(TAG, "migrateToV21IfNeeded: count=$count → graduación inmediata")
        }
        p.edit().putBoolean(KEY_MIGRATION_V21_DONE, true).apply()
    }
}
