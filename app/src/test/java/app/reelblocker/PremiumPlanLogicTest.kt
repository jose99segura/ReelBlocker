package app.reelblocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure tests for the 2027 pricing switch in [Premium]. */
class PremiumPlanLogicTest {

    private val cutoff = Premium.FOUNDER_CUTOFF_MS

    @Test
    fun cutoff_is_15_december_2026_utc() {
        assertEquals(
            java.time.Instant.parse("2026-12-15T00:00:00Z").toEpochMilli(),
            cutoff
        )
    }

    @Test
    fun founder_window_ends_exactly_at_cutoff() {
        assertTrue(Premium.isFounderWindow(cutoff - 1))
        assertFalse(Premium.isFounderWindow(cutoff))
    }

    @Test
    fun headline_fallback_switches_from_founder_to_yearly_at_cutoff() {
        assertEquals(Premium.FOUNDER_PRICE, Premium.fallbackPrice(cutoff - 1))
        assertEquals(Premium.ANNUAL_PRICE, Premium.fallbackPrice(cutoff))
    }

    @Test
    fun founder_only_before_cutoff_then_yearly_and_monthly_no_lifetime() {
        assertEquals(listOf(Premium.Plan.FOUNDER), Premium.plansFor(cutoff - 1))
        assertEquals(listOf(Premium.Plan.ANNUAL, Premium.Plan.MONTHLY), Premium.plansFor(cutoff))
    }

    @Test
    fun yearly_price_beats_twelve_months() {
        fun euros(s: String) = s.replace("€", "").trim().replace(",", ".").toDouble()
        assertTrue(euros(Premium.ANNUAL_PRICE) < 12 * euros(Premium.MONTHLY_PRICE))
    }

    @Test
    fun pro_entitlement_grants_pro() {
        assertTrue(Premium.hasPro(setOf(Premium.ENTITLEMENT_ID)))
        assertTrue(Premium.hasPro(setOf("other", Premium.ENTITLEMENT_ID)))
    }

    @Test
    fun no_pro_entitlement_means_no_pro() {
        assertFalse(Premium.hasPro(emptySet()))
        assertFalse(Premium.hasPro(setOf("some_other_entitlement")))
    }

    @Test
    fun only_google_public_keys_are_accepted() {
        assertTrue(Premium.isApiKeyValid("goog_AbCdEfGhIjKlMnOp"))
        assertFalse(Premium.isApiKeyValid(""))
        assertFalse(Premium.isApiKeyValid("appl_AbCdEfGhIjKlMnOp"))
        assertFalse(Premium.isApiKeyValid("goog_"))
    }
}
