package app.reelblocker

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

// ============================================================================
// Shapes of the basta-api contract (basta-api/docs/api.md), parsed with
// org.json. Pure Kotlin: unit-tested on the JVM against the fake server.
// ============================================================================

/** Species travel as enum names ("DRAGON"); an unknown one falls back to the default. */
internal fun speciesOf(name: String?): MascotSpecies =
    MascotSpecies.entries.firstOrNull { it.name == name } ?: MascotSpecies.DEFAULT

private fun JSONObject.strOrNull(key: String): String? = if (isNull(key)) null else optString(key)

private inline fun <T> JSONArray?.mapObjects(f: (JSONObject) -> T): List<T> =
    if (this == null) emptyList() else (0 until length()).map { f(getJSONObject(it)) }

private fun JSONArray?.strings(): List<String> =
    if (this == null) emptyList() else (0 until length()).map { getString(it) }

data class Me(
    val userId: String,
    val displayName: String?,
    val isPro: Boolean,
    val rooms: List<RoomSummary>,
    val stamps: List<Stamp>
) {
    companion object {
        fun from(o: JSONObject): Me {
            val profile = o.optJSONObject("profile")
            return Me(
                userId = o.getJSONObject("user").getString("id"),
                displayName = profile?.getString("displayName"),
                isPro = profile?.optBoolean("isPro") ?: false,
                rooms = o.optJSONArray("rooms").mapObjects {
                    RoomSummary(it.getString("id"), it.getString("name"), it.getInt("nestDays"), speciesOf(it.optString("species")))
                },
                stamps = o.optJSONArray("stamps").mapObjects {
                    Stamp(it.getString("roomName"), speciesOf(it.optString("species")), it.getString("date"))
                }
            )
        }
    }
}

data class RoomSummary(val id: String, val name: String, val nestDays: Int, val species: MascotSpecies)

data class Stamp(val roomName: String, val species: MascotSpecies, val date: String)

data class Nest(val species: MascotSpecies, val nestDays: Int, val graduationDays: Int, val sad: Boolean) {
    val level: MascotLevel get() = MascotLevel.forDays(nestDays)
    val progress: Float get() = (nestDays.toFloat() / graduationDays).coerceIn(0f, 1f)
}

enum class DayState { PROTECTED, PENDING, FELL }

data class Member(
    val userId: String,
    val displayName: String,
    val mascot: MascotSpecies,
    val isMe: Boolean,
    val streak: Int,
    val today: DayState
)

sealed class FeedItem {
    data class DayCounted(val nestDays: Int) : FeedItem()
    data object DayMissed : FeedItem()
    data class StreakLost(val userId: String, val name: String, val lostStreak: Int, val cheeredByMe: Boolean) : FeedItem()
    data class Cheer(val fromUserId: String, val from: String, val toUserId: String, val to: String) : FeedItem()
    data class Joined(val name: String) : FeedItem()
    data class Left(val name: String) : FeedItem()
    data class Graduated(val species: MascotSpecies) : FeedItem()

    companion object {
        /** Null for types this version does not know: the contract says to skip them. */
        fun from(o: JSONObject): FeedItem? = when (o.optString("type")) {
            "day_counted" -> DayCounted(o.getInt("nestDays"))
            "day_missed" -> DayMissed
            "streak_lost" -> StreakLost(
                o.getString("userId"), o.getString("displayName"),
                o.getInt("lostStreak"), o.optBoolean("cheeredByMe")
            )
            "cheer" -> Cheer(
                o.getString("fromUserId"), o.getString("fromDisplayName"),
                o.getString("toUserId"), o.getString("toDisplayName")
            )
            "member_joined" -> Joined(o.getString("displayName"))
            "member_left" -> Left(o.getString("displayName"))
            "graduated" -> Graduated(speciesOf(o.optString("species")))
            else -> null
        }
    }
}

data class RoomGraduation(val species: MascotSpecies, val memberIds: List<String>)

data class RoomDetail(
    val id: String,
    val name: String,
    val inviteCode: String,
    val inviteUrl: String,
    val nest: Nest,
    val needsNextEgg: Boolean,
    val allowedSpecies: Set<MascotSpecies>,
    val todayMembers: Int,
    val todayProtected: Int,
    val todayNeeded: Int,
    val members: List<Member>,
    val feed: List<FeedItem>,
    val bestiary: List<RoomGraduation>
) {
    val me: Member? get() = members.firstOrNull { it.isMe }

    /** Preselected next egg: one the room has not raised yet, if any is left. */
    val suggestedEgg: MascotSpecies
        get() {
            val options = MascotSpecies.forRooms().filter { it in allowedSpecies }
            return options.firstOrNull { sp -> bestiary.none { it.species == sp } }
                ?: options.firstOrNull() ?: MascotSpecies.DEFAULT
        }

    companion object {
        const val MAX_MEMBERS = 10

        fun from(o: JSONObject): RoomDetail {
            val room = o.getJSONObject("room")
            val nest = o.getJSONObject("nest")
            val today = o.getJSONObject("today")
            return RoomDetail(
                id = room.getString("id"),
                name = room.getString("name"),
                inviteCode = room.getString("inviteCode"),
                inviteUrl = room.getString("inviteUrl"),
                nest = Nest(
                    species = speciesOf(nest.optString("species")),
                    nestDays = nest.getInt("nestDays"),
                    graduationDays = nest.optInt("graduationDays", MascotLevel.ADULT.minDays).coerceAtLeast(1),
                    sad = nest.optBoolean("sad")
                ),
                needsNextEgg = o.optBoolean("needsNextEgg"),
                allowedSpecies = o.optJSONArray("allowedSpecies").strings()
                    .mapNotNull { name -> MascotSpecies.forRooms().firstOrNull { it.name == name } }.toSet(),
                todayMembers = today.getInt("members"),
                todayProtected = today.getInt("protected"),
                todayNeeded = today.getInt("needed"),
                members = o.optJSONArray("members").mapObjects {
                    Member(
                        userId = it.getString("userId"),
                        displayName = it.getString("displayName"),
                        mascot = speciesOf(it.optString("mascot")),
                        isMe = it.optBoolean("isMe"),
                        streak = it.optInt("streak"),
                        today = when (it.optString("today")) {
                            "protected" -> DayState.PROTECTED
                            "fell" -> DayState.FELL
                            else -> DayState.PENDING
                        }
                    )
                },
                feed = o.optJSONArray("feed").mapObjects { FeedItem.from(it) }.filterNotNull(),
                bestiary = o.optJSONArray("bestiary").mapObjects {
                    RoomGraduation(speciesOf(it.optString("species")), it.optJSONArray("memberIds").strings())
                }
            )
        }
    }
}

data class RankRow(
    val position: Int,
    val displayName: String,
    val mascot: MascotSpecies,
    val isMe: Boolean,
    val daysProtected: Int
)

data class RoomWeek(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val ranking: List<RankRow>,
    val lastWinners: List<String>,
    val lastWinnersDays: Int
) {
    companion object {
        fun from(o: JSONObject): RoomWeek {
            val winners = o.optJSONArray("lastWeekWinners")
            return RoomWeek(
                weekStart = LocalDate.parse(o.getString("weekStart")),
                weekEnd = LocalDate.parse(o.getString("weekEnd")),
                ranking = o.optJSONArray("ranking").mapObjects {
                    RankRow(
                        it.getInt("position"), it.getString("displayName"),
                        speciesOf(it.optString("mascot")), it.optBoolean("isMe"), it.getInt("daysProtected")
                    )
                },
                lastWinners = winners.mapObjects { it.getString("displayName") },
                lastWinnersDays = winners.mapObjects { it.getInt("daysProtected") }.firstOrNull() ?: 0
            )
        }
    }
}

/** What the app remembers of one day to send to the server. Nothing else ever leaves the phone. */
data class SocialDay(val protected: Boolean, val streak: Int)

/**
 * Per-day "was I protected" log. The app only stores a streak counter, not a
 * history, so while signed in this keeps the last days the server asks for.
 */
object SocialDays {
    const val WINDOW_DAYS = 7L

    /**
     * Pure: folds the current streak into [log] and drops days outside the window.
     *
     * @param protecting null when unknown (the system killed the service): today
     *   is then left as it was, so friends do not see a fall nobody caused.
     */
    fun update(
        log: Map<LocalDate, SocialDay>,
        today: LocalDate,
        protecting: Boolean?,
        streak: Int,
        lastValid: LocalDate?
    ): Map<LocalDate, SocialDay> {
        val start = today.minusDays(WINDOW_DAYS - 1)
        val out = log.filterKeys { !it.isBefore(start) && !it.isAfter(today) }.toSortedMap()
        // Days already covered by the streak: first sync after signing in, or a
        // background tick that this log did not see.
        fun fromStreak(d: LocalDate): SocialDay? {
            if (lastValid == null || d.isAfter(lastValid)) return null
            val s = streak - java.time.temporal.ChronoUnit.DAYS.between(d, lastValid).toInt()
            return if (s >= 1) SocialDay(true, s) else null
        }

        val firstKnown = log.keys.minOrNull()
        var d = start
        while (d.isBefore(today)) {
            if (d !in out) {
                val derived = fromStreak(d)
                val prev = out[d.minusDays(1)]
                // A streak freeze keeps the count but skips one day: the derived
                // number then fails to grow over the day before. That day is a miss.
                val missedByFreeze = derived != null && prev?.protected == true && derived.streak <= prev.streak
                when {
                    derived != null && !missedByFreeze -> out[d] = derived
                    firstKnown != null && d.isAfter(firstKnown) -> out[d] = SocialDay(false, 0)
                }
            }
            d = d.plusDays(1)
        }
        when {
            protecting == true && lastValid == today -> out[today] = SocialDay(true, streak.coerceAtLeast(1))
            protecting == false -> out[today] = SocialDay(false, 0)
        }
        return out
    }

    fun toJson(log: Map<LocalDate, SocialDay>): String = JSONObject().apply {
        log.forEach { (d, v) -> put(d.toString(), JSONObject().put("p", v.protected).put("s", v.streak)) }
    }.toString()

    fun parse(raw: String?): Map<LocalDate, SocialDay> = try {
        val o = JSONObject(raw ?: "{}")
        o.keys().asSequence().associate { k ->
            val v = o.getJSONObject(k)
            LocalDate.parse(k) to SocialDay(v.getBoolean("p"), v.getInt("s"))
        }
    } catch (_: Exception) {
        emptyMap()
    }

    /** Body of `POST /api/stats`. */
    fun payload(log: Map<LocalDate, SocialDay>, blocksOn: (LocalDate) -> Int): JSONObject {
        val days = JSONArray()
        log.toSortedMap().forEach { (d, v) ->
            days.put(
                JSONObject()
                    .put("date", d.toString())
                    .put("protected", v.protected)
                    .put("streak", v.streak)
                    .put("minutesRecovered", (blocksOn(d) * Stats.SECONDS_PER_BLOCK / 60).coerceIn(0, 1440))
            )
        }
        return JSONObject().put("days", days)
    }
}

/** Invite codes: 6 characters without 0/O/1/I/L. */
object InviteCode {
    const val LENGTH = 6
    private const val ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    /** Keeps what can be part of a code, so "k7q-2mx" pastes fine. */
    fun clean(input: String): String =
        input.uppercase(java.util.Locale.ROOT).filter { it in ALPHABET }.take(LENGTH)

    /** Code of a `https://bastareels.com/g/<code>` link, or null. */
    fun fromUrl(url: String?): String? {
        val m = Regex("^https://(?:www\\.)?bastareels\\.com/g/([A-Za-z0-9]{$LENGTH})/?(?:[?#].*)?$").find(url ?: return null)
        return m?.groupValues?.get(1)?.let(::clean)?.takeIf { it.length == LENGTH }
    }
}
