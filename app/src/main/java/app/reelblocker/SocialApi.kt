package app.reelblocker

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

/** Error of the social server. [code] is the contract's `error.code`, or [OFFLINE]. */
class SocialException(val code: String) : Exception(code) {
    companion object {
        const val OFFLINE = "offline"
        const val UNAUTHORIZED = "unauthorized"
    }
}

data class SignIn(val token: String, val userId: String, val googleName: String?)

/**
 * The basta-api contract (basta-api/docs/api.md). Reads return the raw JSON so
 * [Social] can cache it as is; [Me], [RoomDetail] and [RoomWeek] parse it.
 * Every call throws [SocialException].
 */
interface SocialApi {
    suspend fun signIn(idToken: String, nonce: String?): SignIn
    suspend fun signOut()
    suspend fun me(): JSONObject
    suspend fun putMe(displayName: String, mascot: MascotSpecies): JSONObject
    suspend fun deleteMe()
    /** Returns the new room's id. */
    suspend fun createRoom(name: String, species: MascotSpecies): String
    /** Returns the joined room's id. */
    suspend fun joinRoom(code: String): String
    suspend fun leaveRoom(roomId: String)
    suspend fun room(roomId: String, date: String): JSONObject
    suspend fun week(roomId: String, date: String): JSONObject
    suspend fun nextEgg(roomId: String, species: MascotSpecies)
    suspend fun postStats(body: JSONObject)
    suspend fun cheer(roomId: String, toUserId: String)
}

/** Plain HttpURLConnection client: a handful of small JSON calls need no HTTP library. */
class HttpSocialApi(private val baseUrl: String, private val token: () -> String?) : SocialApi {

    override suspend fun signIn(idToken: String, nonce: String?): SignIn {
        val google = JSONObject().put("token", idToken).apply { nonce?.let { put("nonce", it) } }
        val o = call("POST", "/api/auth/sign-in/social", JSONObject().put("provider", "google").put("idToken", google))
        val user = o.getJSONObject("user")
        return SignIn(o.getString("token"), user.getString("id"), user.optString("name").ifBlank { null })
    }

    override suspend fun signOut() { call("POST", "/api/auth/sign-out", JSONObject()) }
    override suspend fun me() = call("GET", "/api/me")
    override suspend fun putMe(displayName: String, mascot: MascotSpecies) =
        call("PUT", "/api/me", JSONObject().put("displayName", displayName).put("mascot", mascot.name))
    override suspend fun deleteMe() { call("DELETE", "/api/me") }

    override suspend fun createRoom(name: String, species: MascotSpecies): String =
        call("POST", "/api/rooms", JSONObject().put("name", name).put("species", species.name))
            .getJSONObject("room").getString("id")

    override suspend fun joinRoom(code: String): String =
        call("POST", "/api/rooms/join", JSONObject().put("code", code)).getJSONObject("room").getString("id")

    override suspend fun leaveRoom(roomId: String) { call("POST", "/api/rooms/$roomId/leave") }
    override suspend fun room(roomId: String, date: String) = call("GET", "/api/rooms/$roomId?date=$date")
    override suspend fun week(roomId: String, date: String) = call("GET", "/api/rooms/$roomId/week?date=$date")
    override suspend fun nextEgg(roomId: String, species: MascotSpecies) {
        call("POST", "/api/rooms/$roomId/next-egg", JSONObject().put("species", species.name))
    }
    override suspend fun postStats(body: JSONObject) { call("POST", "/api/stats", body) }
    override suspend fun cheer(roomId: String, toUserId: String) {
        call("POST", "/api/cheers", JSONObject().put("roomId", roomId).put("toUserId", toUserId))
    }

    private suspend fun call(method: String, path: String, body: JSONObject? = null): JSONObject =
        withContext(Dispatchers.IO) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
                    requestMethod = method
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    useCaches = false
                    instanceFollowRedirects = false
                    setRequestProperty("Accept", "application/json")
                    // Dates joins and cheers: in the Americas, the evening is already tomorrow in UTC.
                    setRequestProperty("X-Local-Date", LocalDate.now().toString())
                    token()?.let { setRequestProperty("Authorization", "Bearer $it") }
                    if (body != null) {
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    }
                }
                body?.let { b -> conn.outputStream.use { it.write(b.toString().toByteArray()) } }
                val status = conn.responseCode
                val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (status !in 200..299) throw SocialException(errorCode(status, text))
                if (text.isBlank()) JSONObject() else JSONObject(text)
            } catch (e: IOException) {
                throw SocialException(SocialException.OFFLINE)
            } catch (e: org.json.JSONException) {
                throw SocialException("unavailable")
            } finally {
                conn?.disconnect()
            }
        }

    companion object {
        /** `error.code` when the body follows the contract, a generic one otherwise. */
        internal fun errorCode(status: Int, body: String): String {
            val code = try {
                JSONObject(body).optJSONObject("error")?.optString("code")?.ifBlank { null }
            } catch (_: org.json.JSONException) {
                null
            }
            return code ?: when (status) {
                401 -> SocialException.UNAUTHORIZED
                429 -> "rate_limited"
                else -> "unavailable"
            }
        }
    }
}
