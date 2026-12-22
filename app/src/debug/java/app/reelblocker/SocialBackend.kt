package app.reelblocker

import android.content.Context

/**
 * Debug: the real server when social.apiUrl and google.webClientId are set in
 * local.properties, otherwise [FakeSocialApi] running on the phone.
 */
object SocialBackend {
    val isFake: Boolean
        get() = BuildConfig.SOCIAL_API_URL.isEmpty() || BuildConfig.GOOGLE_WEB_CLIENT_ID.isEmpty()

    private var fake: FakeSocialApi? = null

    fun create(ctx: Context, token: () -> String?): SocialApi {
        if (!isFake) return HttpSocialApi(BuildConfig.SOCIAL_API_URL, token)
        val app = ctx.applicationContext
        val prefs = app.getSharedPreferences("social_fake", Context.MODE_PRIVATE)
        return FakeSocialApi(
            load = { prefs.getString("state", null) },
            save = { prefs.edit().putString("state", it).apply() },
            today = { AppClock.today() },
            isPro = { Premium.isPro(app) },
            latencyMs = 350
        ).also { fake = it }
    }

    /** Dev tools: moves the fake nest to [toDay]; 21 graduates it. */
    fun devAdvanceNest(roomId: String, toDay: Int) { fake?.devSetNestDays(roomId, toDay) }
}
