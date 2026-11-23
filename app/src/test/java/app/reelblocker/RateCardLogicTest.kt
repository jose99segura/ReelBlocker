package app.reelblocker

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure tests for [RateCard.shouldShow]: when the home rating card appears. */
class RateCardLogicTest {

    private val now = 1_800_000_000_000L
    private val day = 24L * 60 * 60 * 1000

    private fun show(
        streak: Int = RateCard.MIN_STREAK_DAYS,
        graduated: Boolean = false,
        rated: Boolean = false,
        dismissals: Int = 0,
        lastDismissMs: Long = 0L
    ) = RateCard.shouldShow(streak, graduated, rated, dismissals, lastDismissMs, now)

    @Test
    fun hidden_before_minimum_streak() {
        assertFalse(show(streak = RateCard.MIN_STREAK_DAYS - 1))
    }

    @Test
    fun shown_at_minimum_streak() {
        assertTrue(show())
    }

    @Test
    fun a_graduation_qualifies_even_with_streak_reset() {
        assertTrue(show(streak = 0, graduated = true))
    }

    @Test
    fun rating_hides_it_for_good() {
        assertFalse(show(rated = true))
    }

    @Test
    fun first_dismissal_snoozes_for_thirty_days() {
        assertFalse(show(dismissals = 1, lastDismissMs = now - 29 * day))
        assertTrue(show(dismissals = 1, lastDismissMs = now - 30 * day))
    }

    @Test
    fun second_dismissal_hides_it_for_good() {
        assertFalse(show(dismissals = RateCard.MAX_DISMISSALS, lastDismissMs = now - 365 * day))
    }
}
