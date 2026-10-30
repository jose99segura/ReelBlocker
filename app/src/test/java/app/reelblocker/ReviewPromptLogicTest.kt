package app.reelblocker

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure tests for [ReviewPrompt.shouldAsk]: when the Play review dialog may be requested. */
class ReviewPromptLogicTest {

    private val now = 1_800_000_000_000L
    private val day = 24L * 60 * 60 * 1000

    @Test
    fun streak_below_minimum_never_asks() {
        assertFalse(ReviewPrompt.shouldAsk(ReviewPrompt.MIN_STREAK_DAYS - 1, 0, 0L, now))
    }

    @Test
    fun first_ask_at_minimum_streak() {
        assertTrue(ReviewPrompt.shouldAsk(ReviewPrompt.MIN_STREAK_DAYS, 0, 0L, now))
    }

    @Test
    fun retry_waits_for_interval() {
        assertFalse(ReviewPrompt.shouldAsk(10, 1, now - 29 * day, now))
        assertTrue(ReviewPrompt.shouldAsk(10, 1, now - 30 * day, now))
    }

    @Test
    fun legacy_day7_ask_without_timestamp_is_retryable() {
        assertTrue(ReviewPrompt.shouldAsk(5, 1, 0L, now))
    }

    @Test
    fun stops_after_max_asks() {
        assertFalse(ReviewPrompt.shouldAsk(30, ReviewPrompt.MAX_ASKS, 0L, now))
    }
}
