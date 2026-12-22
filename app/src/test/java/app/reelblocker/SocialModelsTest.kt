package app.reelblocker

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SocialModelsTest {
    private val today = LocalDate.parse("2027-01-20")

    private fun update(
        log: Map<LocalDate, SocialDay> = emptyMap(),
        protecting: Boolean? = true,
        streak: Int = 0,
        lastValid: LocalDate? = null,
        now: LocalDate = today
    ) = SocialDays.update(log, now, protecting, streak, lastValid)

    @Test fun `first sync backfills only the days the streak proves`() {
        val out = update(streak = 3, lastValid = today)
        assertEquals(
            mapOf(
                today.minusDays(2) to SocialDay(true, 1),
                today.minusDays(1) to SocialDay(true, 2),
                today to SocialDay(true, 3)
            ), out
        )
    }

    @Test fun `long streak fills exactly the window the server accepts`() {
        val out = update(streak = 40, lastValid = today)
        assertEquals(7, out.size)
        assertEquals(SocialDay(true, 34), out[today.minusDays(6)])
    }

    @Test fun `graduation resets the counter but the day stays protected`() {
        val before = update(streak = 21, lastValid = today)
        val after = update(log = before, streak = 0, lastValid = null)
        assertEquals(SocialDay(true, 21), after[today])
        val next = update(log = after, streak = 1, lastValid = today.plusDays(1), now = today.plusDays(1))
        assertEquals(SocialDay(true, 21), next[today])
        assertEquals(SocialDay(true, 1), next[today.plusDays(1)])
    }

    @Test fun `switching protection off marks today as not protected`() {
        val before = update(streak = 5, lastValid = today)
        assertEquals(SocialDay(false, 0), update(log = before, protecting = false)[today])
    }

    @Test fun `service killed by the system does not count as a fall`() {
        assertTrue(today !in update(protecting = null))
        val before = update(streak = 5, lastValid = today)
        assertEquals(SocialDay(true, 5), update(log = before, protecting = null, streak = 5, lastValid = today)[today])
    }

    @Test fun `days missed while the log was running are sent as not protected`() {
        val log = mapOf(today.minusDays(3) to SocialDay(true, 9))
        val out = update(log = log, streak = 1, lastValid = today)
        assertEquals(SocialDay(false, 0), out[today.minusDays(2)])
        assertEquals(SocialDay(false, 0), out[today.minusDays(1)])
        assertEquals(SocialDay(true, 1), out[today])
        assertNull(out[today.minusDays(4)])
    }

    @Test fun `a frozen day is not reported as protected`() {
        val log = mapOf(today.minusDays(2) to SocialDay(true, 9))
        // Freeze: day -1 skipped, count goes 9 -> 10 today.
        val out = update(log = log, streak = 10, lastValid = today)
        assertEquals(false, out[today.minusDays(1)]?.protected)
        assertEquals(SocialDay(true, 10), out[today])
    }

    @Test fun `old days leave the log and it survives a round trip`() {
        val out = update(log = mapOf(today.minusDays(7) to SocialDay(true, 1)), streak = 2, lastValid = today)
        // The gap since that day is known to be unprotected, so it is still sent.
        assertEquals((0L..6L).map { today.minusDays(it) }.toSet(), out.keys)
        assertEquals(2, out.values.count { it.protected })
        assertEquals(out, SocialDays.parse(SocialDays.toJson(out)))
        assertEquals(emptyMap<LocalDate, SocialDay>(), SocialDays.parse("not json"))
    }

    @Test fun `payload carries only the four agreed fields`() {
        val day = SocialDays.payload(mapOf(today to SocialDay(true, 4))) { 10 }.getJSONArray("days").getJSONObject(0)
        assertEquals(setOf("date", "protected", "streak", "minutesRecovered"), day.keys().asSequence().toSet())
        assertEquals(5, day.getInt("minutesRecovered"))
    }

    @Test fun `invite codes come from our links only`() {
        assertEquals("K7Q2MX", InviteCode.fromUrl("https://bastareels.com/g/k7q2mx"))
        assertEquals("K7Q2MX", InviteCode.fromUrl("https://www.bastareels.com/g/K7Q2MX/?a=1"))
        assertNull(InviteCode.fromUrl("https://bastareels.com.evil.com/g/K7Q2MX"))
        assertNull(InviteCode.fromUrl("https://bastareels.com/g/K7Q"))
        assertNull(InviteCode.fromUrl("https://bastareels.com/g/K7Q0MX")) // 0 is never in a code
        assertNull(InviteCode.fromUrl(null))
        assertEquals("K7Q2MX", InviteCode.clean(" k7q-2mx "))
    }

    @Test fun `error codes fall back on the status`() {
        assertEquals("room_full", HttpSocialApi.errorCode(409, """{"error":{"code":"room_full","message":"x"}}"""))
        assertEquals("unauthorized", HttpSocialApi.errorCode(401, ""))
        assertEquals("unavailable", HttpSocialApi.errorCode(502, "<html>"))
    }

    @Test fun `unknown feed items are skipped`() {
        assertNull(FeedItem.from(JSONObject("""{"type":"something_new"}""")))
    }

    @Test fun `people tied share a step of the podium`() {
        fun row(position: Int, days: Int) = RankRow(position, "x$position$days", MascotSpecies.CLASICA, false, days)
        val ranking = listOf(row(1, 6), row(1, 6), row(2, 4), row(3, 2), row(4, 0))
        assertEquals(listOf(2, 1, 1), podiumSteps(ranking).map { it.size })
        // Everybody level, or nobody protected yet: no podium, only the list.
        assertEquals(0, podiumSteps(listOf(row(1, 3), row(1, 3))).size)
        assertEquals(0, podiumSteps(listOf(row(1, 0))).size)
        // Nobody stands on a step with zero days.
        assertEquals(1, podiumSteps(listOf(row(1, 2), row(2, 0))).size)
    }
}
