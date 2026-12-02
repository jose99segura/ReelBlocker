package app.reelblocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure tests for the 3.0 growth features: life calculator and Founder countdown. */
class GrowthLogicTest {

    private val day = 24L * 60 * 60 * 1000
    private val cutoff = Premium.FOUNDER_CUTOFF_MS

    @Test
    fun life_calculator_years() {
        assertEquals(1, LifeCalc.yearsLost(30))   // 1.25
        assertEquals(3, LifeCalc.yearsLost(60))   // 2.5 rounds up
        assertEquals(5, LifeCalc.yearsLost(120))
        assertEquals(10, LifeCalc.yearsLost(240))
    }

    @Test
    fun life_calculator_days_per_year() {
        assertEquals(15, LifeCalc.daysPerYear(60))  // 15.2
        assertEquals(30, LifeCalc.daysPerYear(120)) // 30.4
    }

    @Test
    fun days_left_rounds_up_and_stops_at_zero() {
        assertEquals(1, FounderCountdown.daysLeft(cutoff - 1))
        assertEquals(1, FounderCountdown.daysLeft(cutoff - day))
        assertEquals(2, FounderCountdown.daysLeft(cutoff - day - 1))
        assertEquals(0, FounderCountdown.daysLeft(cutoff))
        assertEquals(0, FounderCountdown.daysLeft(cutoff + day))
    }

    @Test
    fun countdown_hidden_for_pro_and_outside_window() {
        assertFalse(FounderCountdown.shouldShow(isPro = true, nowMs = cutoff - 5 * day, dismissedMs = 0L))
        assertFalse(FounderCountdown.shouldShow(isPro = false, nowMs = cutoff - 40 * day, dismissedMs = 0L))
        assertFalse(FounderCountdown.shouldShow(isPro = false, nowMs = cutoff + 1, dismissedMs = 0L))
        assertTrue(FounderCountdown.shouldShow(isPro = false, nowMs = cutoff - 20 * day, dismissedMs = 0L))
    }

    @Test
    fun founder_notice_only_for_founders_until_cutoff_and_closable_for_good() {
        val now = cutoff - 10 * day
        assertTrue(FounderCountdown.shouldShowFounderNotice(isFounder = true, nowMs = now, dismissed = false))
        assertFalse(FounderCountdown.shouldShowFounderNotice(isFounder = false, nowMs = now, dismissed = false))
        assertFalse(FounderCountdown.shouldShowFounderNotice(isFounder = true, nowMs = now, dismissed = true))
        assertFalse(FounderCountdown.shouldShowFounderNotice(isFounder = true, nowMs = cutoff, dismissed = false))
        assertFalse(FounderCountdown.shouldShowFounderNotice(isFounder = true, nowMs = cutoff - 40 * day, dismissed = false))
    }

    @Test
    fun dismiss_snoozes_except_in_the_final_days() {
        val now = cutoff - 20 * day
        assertFalse(FounderCountdown.shouldShow(false, now, dismissedMs = now - day))
        assertTrue(FounderCountdown.shouldShow(false, now, dismissedMs = now - 3 * day))
        val lastDays = cutoff - 2 * day
        assertTrue(FounderCountdown.shouldShow(false, lastDays, dismissedMs = lastDays - 1))
    }
}
