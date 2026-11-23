package app.reelblocker

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pure tests for the configurable Pro break quota in [Breaks]. */
class BreaksLogicTest {

    private val today = "2026-11-18"

    @Test
    fun nothing_used_on_a_new_day() {
        assertEquals(0, Breaks.usedOn(today, "2026-11-17", 2))
        assertEquals(0, Breaks.usedOn(today, null, null))
    }

    @Test
    fun legacy_date_without_count_means_one_used() {
        assertEquals(1, Breaks.usedOn(today, today, null))
    }

    @Test
    fun counts_breaks_used_today() {
        assertEquals(2, Breaks.usedOn(today, today, 2))
    }

    @Test
    fun remaining_never_goes_negative() {
        assertEquals(1, Breaks.remaining(perDay = 3, used = 2))
        assertEquals(0, Breaks.remaining(perDay = 1, used = 1))
        // User lowered the quota after using more breaks today.
        assertEquals(0, Breaks.remaining(perDay = 1, used = 3))
    }

    @Test
    fun default_is_strict() {
        assertEquals(1, Breaks.DEFAULT_PER_DAY)
        assertEquals(10, Breaks.DEFAULT_DURATION_MIN)
        assertEquals(1, Breaks.remaining(Breaks.DEFAULT_PER_DAY, Breaks.usedOn(today, null, null)))
    }

    @Test
    fun out_of_range_settings_fall_back_to_defaults() {
        assertEquals(Breaks.DEFAULT_PER_DAY, Breaks.clampPerDay(0))
        assertEquals(Breaks.DEFAULT_PER_DAY, Breaks.clampPerDay(9))
        assertEquals(3, Breaks.clampPerDay(3))
        assertEquals(Breaks.DEFAULT_DURATION_MIN, Breaks.clampDurationMin(60))
        assertEquals(5, Breaks.clampDurationMin(5))
    }
}
