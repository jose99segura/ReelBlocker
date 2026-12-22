package app.reelblocker

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONException
import org.json.JSONObject
import java.security.SecureRandom
import java.time.LocalDate

/**
 * Optional social account (4.0): sign-in, rooms and the daily sync. Without an
 * account nothing here runs and the app behaves exactly as before.
 *
 * State lives in its own prefs file, [PREFS], which Auto Backup does not copy
 * (backup_rules.xml only includes reelblocker_prefs): a session token must not
 * travel to another phone. The last answers are cached so rooms open offline.
 */
object Social {
    private const val TAG = "ReelBlocker.Social"
    private const val PREFS = "social_prefs"
    private const val KEY_TOKEN = "token"
    private const val KEY_ME = "me"
    private const val KEY_DAYS = "days"
    private const val KEY_PENDING_CODE = "pending_invite_code"
    private const val KEY_ROOM = "room_"
    private const val KEY_SEEN_GRADUATIONS = "seen_grads_"

    @Volatile private var app: Context? = null
    @Volatile private var token: String? = null
    private var api: SocialApi? = null
    private val syncLock = Mutex()

    /** False in a release built without a server: every entry point hides. */
    var available by mutableStateOf(false)
        private set
    var signedIn by mutableStateOf(false)
        private set
    var me by mutableStateOf<Me?>(null)
        private set
    /** Suggested display name from the Google account, for the first profile only. */
    var googleName: String? = null
        private set
    val rooms = mutableStateMapOf<String, RoomDetail>()

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Idempotent. Called by the activity and by [StreakWorker] on a cold start. */
    @Synchronized
    fun init(ctx: Context) {
        if (app != null || !Features.SOCIAL) return
        val a = ctx.applicationContext
        app = a
        api = SocialBackend.create(a) { token }
        available = api != null
        if (!available) return
        val p = prefs(a)
        token = p.getString(KEY_TOKEN, null)
        signedIn = token != null
        if (!signedIn) return
        me = parse(p.getString(KEY_ME, null)) { Me.from(it) }
        me?.rooms?.forEach { r ->
            parse(p.getString(KEY_ROOM + r.id, null)) { RoomDetail.from(it) }?.let { rooms[r.id] = it }
        }
    }

    private fun <T> parse(raw: String?, f: (JSONObject) -> T): T? = try {
        raw?.let { f(JSONObject(it)) }
    } catch (e: JSONException) {
        Log.w(TAG, "cached answer unreadable", e)
        null
    }

    /**
     * Runs a call; an expired session returns the app to the signed-out state,
     * and an answer that does not follow the contract counts as a server error.
     */
    private suspend fun <T> call(f: suspend (SocialApi) -> T): T {
        val a = api ?: throw SocialException(SocialException.OFFLINE)
        try {
            return f(a)
        } catch (e: SocialException) {
            if (e.code == SocialException.UNAUTHORIZED) clearLocal()
            throw e
        } catch (e: JSONException) {
            Log.w(TAG, "unexpected answer", e)
            throw SocialException("unavailable")
        } catch (e: java.time.DateTimeException) {
            Log.w(TAG, "unexpected date", e)
            throw SocialException("unavailable")
        }
    }

    // ---- Account ----

    /** Returns false if the user closed Google's dialog. [activity] hosts that dialog. */
    suspend fun signIn(activity: Context): Boolean {
        val ctx = app ?: return false
        val nonce = randomNonce()
        val idToken = if (SocialBackend.isFake) "fake" else googleIdToken(activity, nonce) ?: return false
        val res = call { it.signIn(idToken, nonce) }
        token = res.token
        googleName = res.googleName
        prefs(ctx).edit().putString(KEY_TOKEN, res.token).apply()
        signedIn = true
        // Same id in RevenueCat and on the server, which checks Pro there.
        if (!SocialBackend.isFake) Premium.linkAccount(res.userId)
        try {
            call { storeMe(it.me()) }
        } catch (e: SocialException) {
            // A half-finished sign-in would leave an account with no way forward.
            clearLocal()
            throw e
        }
        sync(ctx)
        return true
    }

    private suspend fun googleIdToken(activity: Context, nonce: String): String? {
        val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID).setNonce(nonce).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        return try {
            val cred = CredentialManager.create(activity).getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
                GoogleIdTokenCredential.createFrom(cred.data).idToken
            else throw SocialException("google_failed")
        } catch (_: GetCredentialCancellationException) {
            null
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Google sign-in failed: ${e.type}")
            throw SocialException("google_failed")
        } catch (_: GoogleIdTokenParsingException) {
            throw SocialException("google_failed")
        }
    }

    private fun randomNonce(): String {
        val bytes = ByteArray(24).also { SecureRandom().nextBytes(it) }
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    suspend fun saveProfile(ctx: Context, displayName: String) {
        call { storeMe(it.putMe(displayName.trim(), Collection.currentSpecies(ctx))) }
        sync(ctx)
    }

    /** The session ends on this phone even if the server cannot be reached. */
    suspend fun signOut() {
        try {
            call { it.signOut() }
        } catch (e: SocialException) {
            Log.w(TAG, "signOut: ${e.code}")
        }
        clearLocal()
    }

    /** Only clears the phone once the server confirms: otherwise the user would believe it is gone. */
    suspend fun deleteAccount() {
        call { it.deleteMe() }
        clearLocal()
    }

    private fun clearLocal() {
        val ctx = app ?: return
        token = null
        signedIn = false
        me = null
        googleName = null
        rooms.clear()
        prefs(ctx).edit().clear().apply()
    }

    private fun storeMe(json: JSONObject) {
        val ctx = app ?: return
        // A sync that was in flight when the user signed out must not bring data back.
        if (!signedIn) return
        val parsed = Me.from(json)
        me = parsed
        val ids = parsed.rooms.map { it.id }.toSet()
        val e = prefs(ctx).edit().putString(KEY_ME, json.toString())
        rooms.keys.filter { it !in ids }.forEach { rooms.remove(it); e.remove(KEY_ROOM + it) }
        e.apply()
    }

    // ---- Daily sync ----

    /**
     * Sends the last days and refreshes rooms. Safe to call often (app open,
     * worker); never throws, so offline is simply "later".
     */
    suspend fun sync(ctx: Context) {
        init(ctx)
        if (!signedIn) return
        syncLock.withLock {
            val days = recordToday(ctx)
            try {
                refreshMe(ctx)
                if (me?.displayName == null) return
                if (days.isNotEmpty()) {
                    val blocks = Stats.readLastDays(ctx, SocialDays.WINDOW_DAYS.toInt()).associate { it.date to it.counts.total }
                    call { it.postStats(SocialDays.payload(days) { d -> blocks[d] ?: 0 }) }
                }
                me?.rooms?.forEach { refreshRoom(it.id) }
            } catch (e: SocialException) {
                Log.d(TAG, "sync: ${e.code}")
            }
        }
    }

    private suspend fun refreshMe(ctx: Context) {
        call { storeMe(it.me()) }
        // The avatar follows the mascot being raised.
        val name = me?.displayName ?: return
        val species = Collection.currentSpecies(ctx)
        if (prefs(ctx).getString("sent_mascot", null) != species.name) {
            call { storeMe(it.putMe(name, species)) }
            prefs(ctx).edit().putString("sent_mascot", species.name).apply()
        }
    }

    private fun recordToday(ctx: Context): Map<LocalDate, SocialDay> {
        val p = prefs(ctx)
        val protecting = Streak.shouldBeProtecting(ctx)
        val log = SocialDays.update(
            log = SocialDays.parse(p.getString(KEY_DAYS, null)),
            today = AppClock.today(),
            protecting = if (!protecting && isServiceKilledBySystem(ctx)) null else protecting,
            streak = Streak.current(ctx).count,
            lastValid = Streak.lastValidDate(ctx)
        )
        p.edit().putString(KEY_DAYS, SocialDays.toJson(log)).apply()
        return log
    }

    // ---- Rooms ----

    private fun today() = AppClock.today().toString()

    suspend fun refreshRoom(id: String) {
        val ctx = app ?: return
        val (json, room) = call { a -> a.room(id, today()).let { it to RoomDetail.from(it) } }
        if (!signedIn) return
        val p = prefs(ctx)
        // First time this phone sees the room (just joined, or a reinstall):
        // whatever it already raised is history, not something to celebrate now.
        if (!p.contains(KEY_SEEN_GRADUATIONS + id)) {
            p.edit().putInt(KEY_SEEN_GRADUATIONS + id, room.bestiary.size).apply()
        }
        p.edit().putString(KEY_ROOM + id, json.toString()).apply()
        rooms[id] = room
    }

    suspend fun week(id: String): RoomWeek = call { RoomWeek.from(it.week(id, today())) }

    suspend fun createRoom(name: String, species: MascotSpecies): String = entered(call { it.createRoom(name.trim(), species) })

    suspend fun joinRoom(code: String): String = entered(call { it.joinRoom(code) }).also { setPendingCode(null) }

    private suspend fun entered(id: String): String {
        call { storeMe(it.me()) }
        refreshRoom(id)
        return id
    }

    suspend fun leaveRoom(id: String) {
        call { it.leaveRoom(id) }
        app?.let { prefs(it).edit().remove(KEY_SEEN_GRADUATIONS + id).apply() }
        call { storeMe(it.me()) }
    }

    suspend fun nextEgg(id: String, species: MascotSpecies) {
        try {
            call { it.nextEgg(id, species) }
        } catch (e: SocialException) {
            // Someone else in the room was faster: show their egg.
            if (e.code != "nest_open") throw e
        }
        refreshRoom(id)
    }

    suspend fun cheer(id: String, toUserId: String) {
        try {
            call { it.cheer(id, toUserId) }
        } catch (e: SocialException) {
            if (e.code != "already_cheered") throw e
        }
        refreshRoom(id)
    }

    /** The creature this room graduated and this phone has not celebrated yet. */
    fun pendingGraduation(ctx: Context, room: RoomDetail): RoomGraduation? =
        room.bestiary.lastOrNull()?.takeIf {
            room.bestiary.size > prefs(ctx).getInt(KEY_SEEN_GRADUATIONS + room.id, room.bestiary.size)
        }

    fun markGraduationSeen(ctx: Context, room: RoomDetail) {
        prefs(ctx).edit().putInt(KEY_SEEN_GRADUATIONS + room.id, room.bestiary.size).apply()
    }

    // ---- Entry points ----

    /** Code of an invite link opened before signing in; survives leaving the app. */
    fun pendingCode(): String? = app?.let { prefs(it).getString(KEY_PENDING_CODE, null) }

    fun setPendingCode(code: String?) {
        app?.let { prefs(it).edit().putString(KEY_PENDING_CODE, code).apply() }
    }
}

/** Social screen on top of the tabs, if any. Same idea as [ShopNav]. */
object SocialNav {
    sealed class Route {
        /** Rooms are part of Pro; shown instead of any other route until the user has it. */
        data object Locked : Route()
        data object SignIn : Route()
        data object Profile : Route()
        data object Create : Route()
        data class Join(val code: String) : Route()
        data class Room(val id: String) : Route()
    }

    var route by mutableStateOf<Route?>(null)

    /** Where to go once signed in with a name; set when a step was missing. */
    private var goal: Route? = null

    /** Opens [target], first asking for whatever is missing (Pro, account, name). */
    fun open(target: Route) {
        goal = target
        route = when {
            !Social.available -> null
            !Premium.isProLive -> Route.Locked
            !Social.signedIn -> Route.SignIn
            Social.me?.displayName == null -> Route.Profile
            else -> target.also { goal = null }
        }
    }

    /** After signing in or choosing a name: carry on to where the user was going. */
    fun proceed() {
        val firstRoom = Social.me?.rooms?.firstOrNull()?.let { Route.Room(it.id) }
        val next = goal
        // Signing back in with a room already there: show it instead of a new one.
        open(if (next == null || next == Route.Create) firstRoom ?: Route.Create else next)
    }

    /** Hides the pitch behind the paywall, keeping where the user was going. */
    fun leaveForPaywall() {
        route = null
    }

    /** Pro has just arrived: carry on to the room the user wanted. */
    fun resume() {
        goal?.let(::open)
    }

    fun close() {
        route = null
        goal = null
        // Closing the sheet of an invite link declines it; do not ask again.
        Social.setPendingCode(null)
    }
}
