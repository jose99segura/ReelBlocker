package app.reelblocker

import android.content.Context

/** Release: only the real server. Without its URL and Google client id, social stays hidden. */
object SocialBackend {
    val isFake: Boolean = false

    fun create(ctx: Context, token: () -> String?): SocialApi? =
        if (BuildConfig.SOCIAL_API_URL.isEmpty() || BuildConfig.GOOGLE_WEB_CLIENT_ID.isEmpty()) null
        else HttpSocialApi(BuildConfig.SOCIAL_API_URL, token)

    fun devAdvanceNest(roomId: String, toDay: Int) = Unit
}
