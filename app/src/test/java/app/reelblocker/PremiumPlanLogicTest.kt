package app.reelblocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 3.0 sells only the Founder purchase; the announced 2027 prices are display-only. */
class PremiumPlanLogicTest {

    private val cutoff = Premium.FOUNDER_CUTOFF_MS

    @Test
    fun cutoff_is_15_december_2026_utc() {
        assertEquals(java.time.Instant.parse("2026-12-15T00:00:00Z").toEpochMilli(), cutoff)
    }

    @Test
    fun founder_window_ends_exactly_at_cutoff() {
        assertTrue(Premium.isFounderWindow(cutoff - 1))
        assertFalse(Premium.isFounderWindow(cutoff))
    }

    @Test
    fun only_founder_is_sold_in_this_build() {
        assertEquals(listOf(Premium.Plan.FOUNDER), Premium.plansFor(cutoff - 1))
        assertEquals(listOf(Premium.Plan.FOUNDER), Premium.plansFor(cutoff))
    }

    @Test
    fun announced_yearly_price_beats_twelve_months() {
        fun euros(s: String) = s.replace("€", "").trim().replace(",", ".").toDouble()
        assertTrue(euros(Premium.ANNUAL_PRICE) < 12 * euros(Premium.MONTHLY_PRICE))
    }
}
