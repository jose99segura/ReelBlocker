package app.reelblocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pure tests for the 2027 pricing switch in [Premium]. */
class PremiumPlanLogicTest {

    private val cutoff = Premium.FOUNDER_CUTOFF_MS

    @Test
    fun cutoff_is_new_year_2027_utc() {
        assertEquals(
            java.time.Instant.parse("2027-01-01T00:00:00Z").toEpochMilli(),
            cutoff
        )
    }

    @Test
    fun founder_window_ends_exactly_at_cutoff() {
        assertTrue(Premium.isFounderWindow(cutoff - 1))
        assertFalse(Premium.isFounderWindow(cutoff))
    }

    @Test
    fun lifetime_fallback_switches_at_cutoff() {
        assertEquals(Premium.FOUNDER_PRICE, Premium.fallbackPrice(cutoff - 1))
        assertEquals(Premium.LIFETIME_PRICE, Premium.fallbackPrice(cutoff))
    }

    @Test
    fun either_product_grants_pro() {
        assertTrue(Premium.ownsPro(listOf(listOf(Premium.PRO_PRODUCT_ID))))
        assertTrue(Premium.ownsPro(listOf(listOf(Premium.ANNUAL_PRODUCT_ID))))
    }

    @Test
    fun nothing_owned_means_no_pro() {
        assertFalse(Premium.ownsPro(emptyList()))
        assertFalse(Premium.ownsPro(listOf(listOf("some_other_product"))))
    }
}
