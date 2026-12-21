package app.reelblocker

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime

/**
 * Contador persistente con historial diario. Se guarda como JSON en
 * SharedPreferences: { "yyyy-MM-dd": { "t": total, "ig": instagram, "yt": youtube, "tt": tiktok, "fb": facebook }, ... }
 *
 * Los dias mas antiguos que MAX_HISTORY_DAYS se purgan al escribir.
 */
object Stats {
    private const val PREFS = "reelblocker_prefs"
    private const val KEY_HISTORY = "history_json"
    private const val KEY_ONBOARDING_DONE = "onboarding_done"
    // Contador acumulado que NUNCA se purga (a diferencia del historial de
    // 30 días). Respalda la métrica Pro "bloqueos de por vida".
    private const val KEY_LIFETIME_TOTAL = "lifetime_blocks"
    // Histograma de por vida por hora del día (24 enteros separados por comas).
    // Respalda la métrica Pro "hora punta"; no se purga.
    private const val KEY_HOURLY = "hourly_blocks"
    private const val MAX_HISTORY_DAYS = 30L

    fun isOnboardingDone(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_ONBOARDING_DONE, false)

    fun setOnboardingDone(ctx: Context, done: Boolean = true) {
        prefs(ctx).edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    const val PKG_INSTAGRAM = "com.instagram.android"
    const val PKG_YOUTUBE = "com.google.android.youtube"
    const val PKG_FACEBOOK = "com.facebook.katana"
    const val PKG_TIKTOK = "com.zhiliaoapp.musically"

    /**
     * Forks de YouTube que el usuario instala en lugar de la app oficial
     * (ReVanced non-root, ReVanced Extended, Vanced). Son la MISMA app
     * repackageada: conservan los resource-ids (`reel_watch_player`, ...), asi
     * que los hints de Shorts funcionan sin tocar. Lo unico que cambia es el
     * nombre de paquete, y eso bastaba para que el servicio los ignorara.
     *
     * Esta lista es la que se usa para cosas que necesitan un nombre concreto
     * (visibilidad en <queries>, icono, "esta instalada?"). Para la deteccion
     * en caliente manda [canonicalPackage], que ademas cubre builds renombradas
     * a mano.
     */
    val YOUTUBE_VARIANTS = listOf(
        PKG_YOUTUBE,
        "app.revanced.android.youtube",
        "app.rvx.android.youtube",
        "com.vanced.android.youtube"
    )

    /**
     * Segmentos que descartan un paquete con "youtube" dentro: son apps
     * distintas (YouTube Music, Kids, Studio, YouTube TV) que no tienen
     * superficie de Shorts y que no deben caer bajo el toggle de YouTube —
     * importa sobre todo con el bloqueo total Pro, que dispara HOME.
     */
    private val YOUTUBE_EXCLUDED_SEGMENTS =
        setOf("music", "kids", "creator", "studio", "unplugged", "tv", "go")

    /**
     * Normaliza el paquete de un evento al paquete "canonico" que conoce el
     * resto de la app (toggles, stats, hints). Cualquier variante de YouTube
     * -> [PKG_YOUTUBE]; el resto se devuelve tal cual.
     *
     * Heuristica por segmentos (no substring: "com.google..." contiene "go")
     * para cubrir tambien forks renombrados que no estan en [YOUTUBE_VARIANTS].
     */
    fun canonicalPackage(pkg: String): String {
        if (pkg in YOUTUBE_VARIANTS) return PKG_YOUTUBE
        val segments = pkg.lowercase().split('.')
        if (segments.contains("youtube") &&
            segments.none { it in YOUTUBE_EXCLUDED_SEGMENTS }) return PKG_YOUTUBE
        return pkg
    }

    /**
     * Todos los paquetes que representan a [pkg] en el dispositivo. Para
     * YouTube son la oficial + los forks; para las demas, el propio paquete.
     */
    fun packageFamily(pkg: String): List<String> =
        if (pkg == PKG_YOUTUBE) YOUTUBE_VARIANTS else listOf(pkg)

    /**
     * Segundos estimados recuperados por cada bloqueo, usado para la métrica
     * "tiempo recuperado". Si cambias este valor, actualiza también la caption
     * `stats_metric_time_recovered_caption` en strings.xml (EN + ES).
     */
    const val SECONDS_PER_BLOCK = 30L

    /** Apps que el usuario puede activar o desactivar desde la UI. */
    val BLOCKABLE_APPS = listOf(
        PKG_INSTAGRAM to "Instagram",
        PKG_YOUTUBE to "YouTube",
        PKG_TIKTOK to "TikTok",
        PKG_FACEBOOK to "Facebook"
    )

    /**
     * Apps cuyo bloqueo es una función Pro. El núcleo gratuito (IG/YT/TikTok)
     * nunca va detrás del paywall; Facebook se añadió después como expansión.
     * Para un usuario Free estas apps no bloquean ni cuentan para la racha.
     */
    val PRO_ONLY_APPS = setOf(PKG_FACEBOOK)

    /** True si [pkg] está disponible para este usuario (no Pro-only, o es Pro). */
    fun isAppAvailable(ctx: Context, pkg: String): Boolean =
        pkg !in PRO_ONLY_APPS || Premium.isPro(ctx)

    private fun appEnabledKey(pkg: String) = "app_enabled_$pkg"

    fun isAppEnabled(ctx: Context, pkg: String): Boolean =
        prefs(ctx).getBoolean(appEnabledKey(pkg), true)

    /**
     * Valor EFECTIVO del toggle por app: el switch ON y, si la app es Pro-only,
     * ser Pro. El servicio y la racha consultan este, no la pref pelada.
     */
    fun effectiveAppEnabled(ctx: Context, pkg: String): Boolean =
        isAppAvailable(ctx, pkg) && isAppEnabled(ctx, pkg)

    fun setAppEnabled(ctx: Context, pkg: String, enabled: Boolean) {
        prefs(ctx).edit().putBoolean(appEnabledKey(pkg), enabled).apply()
    }

    private const val KEY_ALLOW_IG_DM = "allow_ig_dm_reels"

    fun isDmReelsAllowed(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_ALLOW_IG_DM, true)

    fun setDmReelsAllowed(ctx: Context, allowed: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_ALLOW_IG_DM, allowed).apply()
    }

    private const val KEY_BLOCK_IG_STORIES = "block_ig_stories"

    fun isStoriesBlocked(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_BLOCK_IG_STORIES, false)

    fun setStoriesBlocked(ctx: Context, blocked: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_BLOCK_IG_STORIES, blocked).apply()
    }

    /**
     * Valor EFECTIVO del DM bypass: requiere ser Pro Y tener el switch ON.
     * El servicio consulta este, no la pref pelada (que es lo que muestra la UI).
     */
    fun effectiveDmAllowed(ctx: Context): Boolean =
        Premium.isPro(ctx) && isDmReelsAllowed(ctx)

    /**
     * Valor EFECTIVO de bloquear stories: requiere ser Pro Y tener el switch ON.
     */
    fun effectiveStoriesBlocked(ctx: Context): Boolean =
        Premium.isPro(ctx) && isStoriesBlocked(ctx)

    // --- Bloqueo total por app (también Pro) ---
    // En vez de cerrar solo la superficie de Reels/Shorts, cierra la app entera
    // en cuanto se abre. Por app, clave "block_whole_<pkg>".
    private fun wholeAppKey(pkg: String) = "block_whole_$pkg"

    fun isWholeAppBlocked(ctx: Context, pkg: String): Boolean =
        prefs(ctx).getBoolean(wholeAppKey(pkg), false)

    fun setWholeAppBlocked(ctx: Context, pkg: String, blocked: Boolean) {
        prefs(ctx).edit().putBoolean(wholeAppKey(pkg), blocked).apply()
    }

    /**
     * Valor EFECTIVO del bloqueo total: requiere ser Pro Y tener el switch ON.
     * El servicio consulta este, no la pref pelada (que es lo que muestra la UI).
     */
    fun effectiveWholeAppBlocked(ctx: Context, pkg: String): Boolean =
        Premium.isPro(ctx) && isWholeAppBlocked(ctx, pkg)

    data class Counts(
        val total: Int,
        val instagram: Int,
        val youtube: Int,
        val tiktok: Int = 0,
        val facebook: Int = 0
    ) {
        companion object { val ZERO = Counts(0, 0, 0, 0, 0) }
    }

    data class DayCounts(val date: LocalDate, val counts: Counts)

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun loadHistory(p: SharedPreferences): JSONObject {
        val raw = p.getString(KEY_HISTORY, null) ?: return JSONObject()
        return try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
    }

    private fun purgeOld(history: JSONObject): JSONObject {
        val cutoff = AppClock.today().minusDays(MAX_HISTORY_DAYS)
        val keysToRemove = mutableListOf<String>()
        val iter = history.keys()
        while (iter.hasNext()) {
            val key = iter.next()
            try {
                if (LocalDate.parse(key).isBefore(cutoff)) keysToRemove += key
            } catch (_: Exception) {
                keysToRemove += key
            }
        }
        keysToRemove.forEach { history.remove(it) }
        return history
    }

    private fun JSONObject.toCounts(): Counts = Counts(
        total = optInt("t"),
        instagram = optInt("ig"),
        youtube = optInt("yt"),
        tiktok = optInt("tt"),
        facebook = optInt("fb")
    )

    fun increment(ctx: Context, pkg: String) {
        val p = prefs(ctx)
        val history = purgeOld(loadHistory(p))
        val today = AppClock.today().toString()
        val entry = history.optJSONObject(today) ?: JSONObject()

        entry.put("t", entry.optInt("t") + 1)
        when (pkg) {
            PKG_INSTAGRAM -> entry.put("ig", entry.optInt("ig") + 1)
            PKG_YOUTUBE -> entry.put("yt", entry.optInt("yt") + 1)
            PKG_FACEBOOK -> entry.put("fb", entry.optInt("fb") + 1)
            PKG_TIKTOK -> entry.put("tt", entry.optInt("tt") + 1)
        }
        history.put(today, entry)

        // Contador de por vida: se siembra con la suma del historial vivo la
        // primera vez (para que usuarios existentes no empiecen en 0) y luego
        // crece monotónicamente, ajeno a la purga del historial.
        val prior = if (p.contains(KEY_LIFETIME_TOTAL)) p.getLong(KEY_LIFETIME_TOTAL, 0)
                    else sumTotals(history) - 1   // history ya incluye el +1 de hoy
        val hourly = readHourly(p)
        hourly[LocalTime.now().hour]++
        p.edit()
            .putString(KEY_HISTORY, history.toString())
            .putLong(KEY_LIFETIME_TOTAL, prior + 1)
            .putString(KEY_HOURLY, hourly.joinToString(","))
            .apply()

        // XP de perfil: cada bloqueo suma, con tope diario (ver Profile).
        Profile.addBlockXp(ctx, blocksToday = entry.optInt("t"))
    }

    /** Contadores del dia de hoy. */
    fun read(ctx: Context): Counts {
        val history = loadHistory(prefs(ctx))
        val today = AppClock.today().toString()
        val entry = history.optJSONObject(today) ?: return Counts.ZERO
        return entry.toCounts()
    }

    /** Suma todos los bloqueos en la historia (ultimos MAX_HISTORY_DAYS). */
    fun totalBlocks(ctx: Context): Int {
        val history = loadHistory(prefs(ctx))
        var sum = 0
        val iter = history.keys()
        while (iter.hasNext()) {
            sum += history.optJSONObject(iter.next())?.optInt("t") ?: 0
        }
        return sum
    }

    private fun sumTotals(history: JSONObject): Long {
        var sum = 0L
        val iter = history.keys()
        while (iter.hasNext()) {
            sum += history.optJSONObject(iter.next())?.optInt("t") ?: 0
        }
        return sum
    }

    /**
     * Bloqueos acumulados de por vida. A diferencia de [totalBlocks] (limitado a
     * los últimos [MAX_HISTORY_DAYS] días vivos), este contador no se purga.
     * Se siembra de forma perezosa con la suma del historial actual para que los
     * usuarios existentes no arranquen en 0.
     */
    fun lifetimeBlocks(ctx: Context): Long {
        val p = prefs(ctx)
        if (p.contains(KEY_LIFETIME_TOTAL)) return p.getLong(KEY_LIFETIME_TOTAL, 0)
        val seed = sumTotals(loadHistory(p))
        p.edit().putLong(KEY_LIFETIME_TOTAL, seed).apply()
        return seed
    }

    /**
     * Bloqueos acumulados por hora del día (índice 0..23, hora local). Solo
     * cuenta desde que existe el registro horario: no se reconstruye del
     * historial diario, que no guarda la hora.
     */
    fun hourlyBlocks(ctx: Context): IntArray = readHourly(prefs(ctx))

    private fun readHourly(p: SharedPreferences): IntArray {
        val parts = p.getString(KEY_HOURLY, null)?.split(',')
        if (parts == null || parts.size != 24) return IntArray(24)
        return IntArray(24) { parts[it].toIntOrNull() ?: 0 }
    }

    /**
     * Devuelve los ultimos N dias incluyendo hoy, en orden cronologico
     * ascendente. Dias sin datos rellenan con ceros.
     */
    fun readLastDays(ctx: Context, days: Int): List<DayCounts> {
        val history = loadHistory(prefs(ctx))
        val today = AppClock.today()
        return (days - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val counts = history.optJSONObject(date.toString())?.toCounts() ?: Counts.ZERO
            DayCounts(date, counts)
        }
    }
}
