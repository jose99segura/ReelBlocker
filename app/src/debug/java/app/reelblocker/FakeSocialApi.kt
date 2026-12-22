package app.reelblocker

import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * In-app stand-in for basta-api, debug builds only. Speaks the same JSON as the
 * contract (basta-api/docs/api.md) and applies its rules: strict majority
 * (one is enough in a room of two), no reset on a missed day, graduation at 21, Pro eggs, one cheer a day.
 *
 * Every room has three made-up friends whose days are a fixed function of the
 * date, so moving the debug clock always tells the same story.
 */
class FakeSocialApi(
    private val load: () -> String?,
    private val save: (String) -> Unit,
    private val today: () -> LocalDate,
    private val isPro: () -> Boolean,
    private val latencyMs: Long = 0
) : SocialApi {
    private class Friend(val id: String, val name: String, val mascot: MascotSpecies, val missEvery: Int, val offset: Int)

    private val friends = listOf(
        Friend("f_lucia", "Lucía", MascotSpecies.DRAGON, 9, 2),
        Friend("f_marcos", "Marcos", MascotSpecies.LOBO, 6, 1),
        Friend("f_ana", "Ana", MascotSpecies.BUHO, 5, 4)
    )

    private val lock = Mutex()
    private val state: JSONObject by lazy { JSONObject(load() ?: "{}") }

    private suspend fun <T> tx(f: () -> T): T {
        delay(latencyMs)
        return lock.withLock { f().also { save(state.toString()) } }
    }

    private fun fail(code: String): Nothing = throw SocialException(code)
    private fun rooms(): JSONObject = state.optJSONObject("rooms") ?: JSONObject().also { state.put("rooms", it) }
    private fun days(): JSONObject = state.optJSONObject("days") ?: JSONObject().also { state.put("days", it) }
    private fun stamps(): JSONArray = state.optJSONArray("stamps") ?: JSONArray().also { state.put("stamps", it) }
    private fun requireSignedIn() { if (!state.optBoolean("signedIn")) fail(SocialException.UNAUTHORIZED) }
    private fun requireProfile() { requireSignedIn(); if (!state.has("name")) fail("profile_required") }
    private fun roomOf(id: String): JSONObject {
        requireProfile()
        return (rooms().optJSONObject(id) ?: fail("room_not_found")).also(::settle)
    }

    override suspend fun signIn(idToken: String, nonce: String?) = tx {
        state.put("signedIn", true)
        SignIn("fake-token", ME, "Jose")
    }

    override suspend fun signOut() = tx { state.put("signedIn", false); Unit }

    override suspend fun me() = tx { requireSignedIn(); meJson() }

    override suspend fun putMe(displayName: String, mascot: MascotSpecies) = tx {
        requireSignedIn()
        if (displayName.trim().length !in 1..24) fail("invalid_request")
        state.put("name", displayName.trim()).put("mascot", mascot.name)
        meJson()
    }

    override suspend fun deleteMe() = tx {
        requireSignedIn()
        state.keys().asSequence().toList().forEach { state.remove(it) }
    }

    override suspend fun createRoom(name: String, species: MascotSpecies) = tx {
        requireProfile()
        if (name.trim().length !in 1..40) fail("invalid_request")
        if (!isPro()) fail("pro_required")
        addRoom("room-" + (state.optInt("seq") + 1), name.trim(), species)
    }

    /** Any well-formed code opens a room that is already 8 days in; ZZZZZZ is unknown, FFFFFF is full. */
    override suspend fun joinRoom(code: String) = tx {
        requireProfile()
        val c = InviteCode.clean(code)
        val known = rooms().keys().asSequence().firstOrNull { rooms().getJSONObject(it).getString("code") == c }
        when {
            known != null -> known
            !isPro() -> fail("pro_required")
            c.length != InviteCode.LENGTH || c == "ZZZZZZ" -> fail("room_not_found")
            c == "FFFFFF" -> fail("room_full")
            else -> addRoom("join-$c", "Sala $c", MascotSpecies.DRAGON, code = c, nestDays = 8)
        }
    }

    private fun addRoom(id: String, name: String, species: MascotSpecies, code: String? = null, nestDays: Int = 0): String {
        if (rooms().length() >= 3) fail("room_limit")
        val seq = state.optInt("seq") + 1
        state.put("seq", seq)
        rooms().put(
            id,
            JSONObject()
                .put("name", name)
                .put("code", code ?: "K7Q2M" + "ABCDEFGHJKMNPQRSTUVWXYZ"[seq % 23])
                .put("species", species.name)
                .put("nestDays", nestDays)
                .put("settled", today().minusDays(1).toString())
                .put("sad", false)
                .put("needsNextEgg", false)
                .put("bestiary", JSONArray())
                .put("log", JSONArray())
                .put("cheers", JSONObject())
        )
        return id
    }

    override suspend fun leaveRoom(roomId: String) = tx { roomOf(roomId); rooms().remove(roomId); Unit }

    override suspend fun room(roomId: String, date: String) = tx { roomJson(roomId, roomOf(roomId)) }

    override suspend fun week(roomId: String, date: String) = tx {
        roomOf(roomId)
        val monday = today().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val rows = weekRows(monday)
        val last = weekRows(monday.minusDays(7))
        val best = last.maxOf { it.getInt("daysProtected") }
        JSONObject()
            .put("weekStart", monday.toString())
            .put("weekEnd", monday.plusDays(6).toString())
            .put("ranking", JSONArray(rows))
            .put("lastWeekWinners", JSONArray(last.filter { best > 0 && it.getInt("daysProtected") == best }))
    }

    private fun weekRows(monday: LocalDate): List<JSONObject> {
        val week = (0L..6L).map { monday.plusDays(it) }.filter { !it.isAfter(today()) }
        val rows = members().map { (id, name, mascot) ->
            JSONObject().put("userId", id).put("displayName", name).put("mascot", mascot).put("isMe", id == ME)
                .put("daysProtected", week.count { stateOn(id, it) == "protected" })
        }.sortedByDescending { it.getInt("daysProtected") }
        val scores = rows.map { it.getInt("daysProtected") }.distinct()
        return rows.onEach { it.put("position", scores.indexOf(it.getInt("daysProtected")) + 1) }
    }

    override suspend fun nextEgg(roomId: String, species: MascotSpecies) = tx {
        val r = roomOf(roomId)
        if (!r.getBoolean("needsNextEgg")) fail("nest_open")
        if (species.isPro && !isPro()) fail("species_not_allowed")
        r.put("species", species.name).put("nestDays", 0).put("needsNextEgg", false).put("sad", false)
            .put("settled", today().minusDays(1).toString())
        Unit
    }

    override suspend fun postStats(body: JSONObject) = tx {
        requireProfile()
        val list = body.getJSONArray("days")
        if (list.length() !in 1..7) fail("invalid_request")
        for (i in 0 until list.length()) list.getJSONObject(i).let { days().put(it.getString("date"), it) }
    }

    override suspend fun cheer(roomId: String, toUserId: String) = tx {
        val cheers = roomOf(roomId).getJSONObject("cheers")
        val key = "${today()}|$toUserId"
        if (cheers.has(key)) fail("already_cheered")
        cheers.put(key, true)
        Unit
    }

    fun devSetNestDays(roomId: String, days: Int) {
        val r = rooms().optJSONObject(roomId) ?: return
        r.put("nestDays", days.coerceAtMost(GRADUATION))
        if (days >= GRADUATION && !r.getBoolean("needsNextEgg")) graduate(r)
        save(state.toString())
    }

    // ---- Rules ----

    private fun members(): List<Triple<String, String, String>> =
        listOf(Triple(ME, state.optString("name"), state.optString("mascot"))) +
            friends.map { Triple(it.id, it.name, it.mascot.name) }

    private fun friendProtected(f: Friend, d: LocalDate) = Math.floorMod(d.toEpochDay() + f.offset, f.missEvery.toLong()) != 0L

    private fun stateOn(id: String, d: LocalDate): String {
        if (id == ME) {
            val day = days().optJSONObject(d.toString()) ?: return "pending"
            return if (day.getBoolean("protected")) "protected" else "fell"
        }
        val f = friends.first { it.id == id }
        return when {
            !friendProtected(f, d) -> "fell"
            d == today() && f.id == "f_marcos" -> "pending"
            else -> "protected"
        }
    }

    private fun friendStreak(f: Friend): Int = generateSequence(today()) { it.minusDays(1) }
        .takeWhile { friendProtected(f, it) }.count()

    private fun needed(members: Int) = if (members == 2) 1 else members / 2 + 1

    private fun settle(r: JSONObject) {
        var d = LocalDate.parse(r.getString("settled")).plusDays(1)
        while (d.isBefore(today()) && !r.getBoolean("needsNextEgg")) {
            val counted = members().count { stateOn(it.first, d) == "protected" } >= needed(members().size)
            if (counted) r.put("nestDays", r.getInt("nestDays") + 1)
            r.put("sad", !counted).put("settled", d.toString())
            log(r, JSONObject().put("type", if (counted) "day_counted" else "day_missed").put("nestDays", r.getInt("nestDays")))
            if (r.getInt("nestDays") >= GRADUATION) graduate(r)
            d = d.plusDays(1)
        }
    }

    private fun graduate(r: JSONObject) {
        r.put("needsNextEgg", true).put("sad", false)
        r.getJSONArray("bestiary").put(
            JSONObject().put("species", r.getString("species")).put("memberIds", JSONArray(members().map { it.first }))
        )
        stamps().put(
            JSONObject().put("roomName", r.getString("name")).put("species", r.getString("species")).put("date", today().toString())
        )
        log(r, JSONObject().put("type", "graduated").put("species", r.getString("species")))
    }

    private fun log(r: JSONObject, item: JSONObject) { r.getJSONArray("log").put(item) }

    // ---- JSON of the contract ----

    private fun meJson(): JSONObject = JSONObject()
        .put("user", JSONObject().put("id", ME).put("email", "jose@example.com"))
        .put(
            "profile",
            if (!state.has("name")) JSONObject.NULL
            else JSONObject().put("displayName", state.getString("name")).put("mascot", state.getString("mascot")).put("isPro", isPro())
        )
        .put("rooms", JSONArray(rooms().keys().asSequence().toList().map { id ->
            val r = rooms().getJSONObject(id).also(::settle)
            JSONObject().put("id", id).put("name", r.getString("name"))
                .put("nestDays", r.getInt("nestDays")).put("species", r.getString("species"))
        }))
        .put("stamps", stamps())

    private fun roomJson(id: String, r: JSONObject): JSONObject {
        val now = today()
        val members = members().map { (uid, name, mascot) ->
            JSONObject().put("userId", uid).put("displayName", name).put("mascot", mascot).put("isMe", uid == ME)
                .put("streak", if (uid == ME) days().optJSONObject(now.toString())?.optInt("streak") ?: 0
                               else friendStreak(friends.first { it.id == uid }))
                .put("today", stateOn(uid, now))
        }
        val feed = JSONArray()
        friends.filter { !friendProtected(it, now) }.forEach { f ->
            feed.put(
                JSONObject().put("type", "streak_lost").put("userId", f.id).put("displayName", f.name)
                    .put("lostStreak", f.missEvery - 1)
                    .put("cheeredByMe", r.getJSONObject("cheers").has("$now|${f.id}"))
            )
        }
        if (stateOn(ME, now) == "fell") feed.put(
            JSONObject().put("type", "cheer").put("fromUserId", "f_lucia").put("fromDisplayName", "Lucía")
                .put("toUserId", ME).put("toDisplayName", state.getString("name"))
        )
        val log = r.getJSONArray("log")
        for (i in log.length() - 1 downTo maxOf(0, log.length() - 14)) feed.put(log.getJSONObject(i))
        val allowed = MascotSpecies.forRooms().filter { !it.isPro || isPro() }.map { it.name }
        return JSONObject()
            .put("room", JSONObject().put("id", id).put("name", r.getString("name")).put("inviteCode", r.getString("code"))
                .put("inviteUrl", "https://bastareels.com/g/" + r.getString("code")))
            .put("nest", JSONObject().put("species", r.getString("species")).put("nestDays", r.getInt("nestDays"))
                .put("graduationDays", GRADUATION).put("sad", r.getBoolean("sad")))
            .put("needsNextEgg", r.getBoolean("needsNextEgg"))
            .put("allowedSpecies", JSONArray(allowed))
            .put("today", JSONObject().put("date", now.toString()).put("members", members.size)
                .put("protected", members.count { it.getString("today") == "protected" })
                .put("pending", members.count { it.getString("today") == "pending" })
                .put("needed", needed(members.size)))
            .put("members", JSONArray(members))
            .put("feed", feed)
            .put("bestiary", r.getJSONArray("bestiary"))
    }

    companion object {
        const val ME = "u_me"
        private const val GRADUATION = 21
    }
}
