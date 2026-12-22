package app.reelblocker

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.LocalDate

/** Exercises the room rules and, through them, the parsing of every contract shape. */
class FakeSocialApiTest {
    private var saved: String? = null
    private var today = LocalDate.parse("2027-01-20")
    private var pro = true
    private fun api() = FakeSocialApi({ saved }, { saved = it }, { today }, { pro })

    private suspend fun expect(code: String, f: suspend () -> Unit) {
        try {
            f()
        } catch (e: SocialException) {
            assertEquals(code, e.code)
            return
        }
        fail("expected $code")
    }

    private suspend fun signedIn() = api().also {
        it.signIn("t", null)
        it.putMe("Jose", MascotSpecies.CLASICA)
    }

    private suspend fun FakeSocialApi.detail(id: String) = RoomDetail.from(room(id, today.toString()))

    private suspend fun FakeSocialApi.protect(protected: Boolean, streak: Int) =
        postStats(SocialDays.payload(mapOf(today to SocialDay(protected, streak))) { 0 })

    @Test fun `needs a session and then a name`() = runBlocking<Unit> {
        val api = api()
        expect("unauthorized") { api.me() }
        api.signIn("t", null)
        assertEquals(null, Me.from(api.me()).displayName)
        expect("profile_required") { api.createRoom("x", MascotSpecies.DRAGON) }
    }

    @Test fun `creating and joining a room need pro, staying in one does not`() = runBlocking<Unit> {
        pro = false
        val api = signedIn()
        expect("pro_required") { api.createRoom("Piso", MascotSpecies.DRAGON) }
        expect("pro_required") { api.joinRoom("K7Q2MX") }
        pro = true
        assertEquals("join-K7Q2MX", api.joinRoom("K7Q2MX"))
        pro = false // lapsed
        assertEquals("join-K7Q2MX", api.joinRoom("K7Q2MX"))
        pro = true
        assertEquals(MascotSpecies.LOBO, api.detail(api.createRoom("Piso", MascotSpecies.LOBO)).nest.species)
    }

    @Test fun `a missed day never takes nest days away and state survives a restart`() = runBlocking<Unit> {
        val api = signedIn()
        val id = api.createRoom("Piso", MascotSpecies.DRAGON)
        var last = 0
        repeat(12) { i ->
            api.protect(i % 3 != 0, i)
            today = today.plusDays(1)
            val now = api.detail(id).nest.nestDays
            assertTrue(now == last || now == last + 1)
            last = now
        }
        assertTrue(last > 0)
        assertEquals(last, api().detail(id).nest.nestDays)
    }

    @Test fun `graduation opens the next egg and leaves a stamp`() = runBlocking<Unit> {
        val api = signedIn()
        val id = api.createRoom("Piso", MascotSpecies.DRAGON)
        expect("nest_open") { api.nextEgg(id, MascotSpecies.CLASICA) }
        api.devSetNestDays(id, 21)
        val room = api.detail(id)
        assertTrue(room.needsNextEgg)
        assertTrue(room.me!!.userId in room.bestiary.single().memberIds)
        assertEquals("Piso", Me.from(api.me()).stamps.single().roomName)
        // The room egg is offered first, and the next new one once it was raised.
        assertEquals(MascotSpecies.HIDRA, room.suggestedEgg)
        api.nextEgg(id, MascotSpecies.HIDRA)
        assertEquals(0, api.detail(id).nest.nestDays)
        assertEquals(MascotSpecies.HIDRA, api.detail(id).nest.species)
        assertFalse(api.detail(id).needsNextEgg)
        api.devSetNestDays(id, 21)
        assertEquals(MascotSpecies.CLASICA, api.detail(id).suggestedEgg)
        assertTrue(Me.from(api.me()).stamps.any { it.species == MascotSpecies.HIDRA })
    }

    @Test fun `one cheer a day per friend`() = runBlocking<Unit> {
        val api = signedIn()
        val id = api.createRoom("Piso", MascotSpecies.DRAGON)
        while (api.detail(id).feed.none { it is FeedItem.StreakLost }) today = today.plusDays(1)
        val lost = api.detail(id).feed.filterIsInstance<FeedItem.StreakLost>().first()
        api.cheer(id, lost.userId)
        assertTrue(api.detail(id).feed.filterIsInstance<FeedItem.StreakLost>().first { it.userId == lost.userId }.cheeredByMe)
        expect("already_cheered") { api.cheer(id, lost.userId) }
    }

    @Test fun `week shares positions on ties`() = runBlocking<Unit> {
        val api = signedIn()
        val week = RoomWeek.from(api.week(api.createRoom("Piso", MascotSpecies.DRAGON), today.toString()))
        assertEquals(4, week.ranking.size)
        assertEquals(1, week.ranking.first().position)
        week.ranking.zipWithNext().forEach { (a, b) ->
            assertTrue(a.daysProtected >= b.daysProtected)
            assertEquals(a.daysProtected == b.daysProtected, a.position == b.position)
        }
    }

    @Test fun `join errors, room limit, leaving and deleting`() = runBlocking<Unit> {
        val api = signedIn()
        expect("room_not_found") { api.joinRoom("ZZZZZZ") }
        expect("room_full") { api.joinRoom("FFFFFF") }
        val id = api.joinRoom("K7Q2MX")
        api.createRoom("A", MascotSpecies.DRAGON)
        api.createRoom("B", MascotSpecies.DRAGON)
        expect("room_limit") { api.createRoom("C", MascotSpecies.DRAGON) }
        api.leaveRoom(id)
        assertEquals(2, Me.from(api.me()).rooms.size)
        api.deleteMe()
        expect("unauthorized") { api.me() }
    }
}
