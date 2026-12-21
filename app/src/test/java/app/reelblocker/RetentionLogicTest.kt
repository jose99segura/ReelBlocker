package app.reelblocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime

/** Pure tests for accessories, the year-in-review window, the weekly timing and the streak freeze. */
class RetentionLogicTest {

    // ---- Shop ----

    @Test
    fun shop_items_have_unique_keys_and_positive_prices() {
        val all = ShopItem.auras + ShopItem.accessories
        assertEquals(all.size, all.map { it.key }.toSet().size)
        assertTrue(all.all { it.price > 0 })
    }

    @Test
    fun a_first_item_is_affordable_with_the_welcome_coins() {
        val cheapest = (ShopItem.auras + ShopItem.accessories).minOf { it.price }
        assertTrue(cheapest <= Accessories.WELCOME_COINS)
    }

    @Test
    fun streak_milestones_pay_coins() {
        assertEquals(30, Accessories.milestoneCoins(7))
        assertEquals(60, Accessories.milestoneCoins(14))
        assertEquals(120, Accessories.milestoneCoins(21))
        assertEquals(0, Accessories.milestoneCoins(8))
    }

    @Test
    fun hat_anchor_finds_head_between_horns() {
        // 20x20 figure: two horns at the top corners, head starting lower in the middle.
        val w = 20; val h = 20
        val mask = Array(h) { y -> BooleanArray(w) { x ->
            (y in 2..6 && (x in 3..4 || x in 15..16)) || (y >= 6 && x in 4..15)
        } }
        val a = Accessories.hatAnchorFromMask(mask, w, h)
        assertEquals(6f / h, a.topY, 0.001f)
        assertEquals(0.45f, a.centerX, 0.06f)
    }

    @Test
    fun peak_hour_needs_enough_data() {
        val few = IntArray(24).also { it[22] = 5 }
        assertNull(WrappedData.peakHour(few))
        val many = IntArray(24).also { it[22] = 30; it[9] = 4 }
        assertEquals(22, WrappedData.peakHour(many))
    }

    // ---- Year in review ----

    @Test
    fun wrapped_season_is_december_to_january_10() {
        assertNull(YearWrapped.seasonYear(LocalDate.of(2026, 11, 30)))
        assertEquals(2026, YearWrapped.seasonYear(LocalDate.of(2026, 12, 1)))
        assertEquals(2026, YearWrapped.seasonYear(LocalDate.of(2027, 1, 10)))
        assertNull(YearWrapped.seasonYear(LocalDate.of(2027, 1, 11)))
    }

    @Test
    fun wrapped_needs_blocks_and_respects_dismissal_per_year() {
        val dec = LocalDate.of(2026, 12, 15)
        assertFalse(YearWrapped.shouldShow(dec, 0, 0))
        assertTrue(YearWrapped.shouldShow(dec, 10, 0))
        assertFalse(YearWrapped.shouldShow(dec, 10, 2026))
        assertTrue(YearWrapped.shouldShow(LocalDate.of(2027, 12, 2), 10, 2026))
    }

    @Test
    fun wrapped_is_hidden_when_3_1_ships() {
        // 4.0 goes live on 15 Jan 2027; Wrapped must already be out of season
        // without a flag (docs/BUILD-4.0.md, M0).
        assertFalse(YearWrapped.shouldShow(LocalDate.of(2027, 1, 15), 10, 0))
    }

    // ---- Weekly summary timing ----

    @Test
    fun next_sunday_19() {
        val wed = LocalDateTime.of(2026, 12, 2, 15, 0)
        val target = wed.plusNanos(WeeklySummary.millisUntilNextSunday19(wed) * 1_000_000)
        assertEquals(DayOfWeek.SUNDAY, target.dayOfWeek)
        assertEquals(19, target.hour)
        assertEquals(LocalDate.of(2026, 12, 6), target.toLocalDate())
        // Sunday after 19:00 goes to the following Sunday.
        val sunLate = LocalDateTime.of(2026, 12, 6, 20, 0)
        val next = sunLate.plusNanos(WeeklySummary.millisUntilNextSunday19(sunLate) * 1_000_000)
        assertEquals(LocalDate.of(2026, 12, 13), next.toLocalDate())
    }

    // ---- Streak freeze ----

    @Test
    fun tick_without_gap_is_unchanged() {
        assertEquals(5 to false, Streak.resolveTick(0, 5, true))
        assertEquals(6 to false, Streak.resolveTick(1, 5, true))
        assertEquals(5 to false, Streak.resolveTick(-1, 5, true))
    }

    @Test
    fun freeze_covers_exactly_one_missed_day() {
        assertEquals(6 to true, Streak.resolveTick(2, 5, true))
        assertEquals(1 to false, Streak.resolveTick(2, 5, false))
        assertEquals(1 to false, Streak.resolveTick(3, 5, true))
        assertEquals(1 to false, Streak.resolveTick(2, 0, true))
    }

    @Test
    fun freeze_is_monthly() {
        val dec = LocalDate.of(2026, 12, 20)
        assertTrue(Streak.isFreezeAvailable(null, dec))
        assertFalse(Streak.isFreezeAvailable("2026-12", dec))
        assertTrue(Streak.isFreezeAvailable("2026-12", LocalDate.of(2027, 1, 1)))
    }

    // ---- Reminders ----

    @Test
    fun founder_reminders_fire_twice_at_most_and_never_for_pro() {
        assertNull(Reminders.founderReminderDue(true, 5, false, false))
        assertNull(Reminders.founderReminderDue(false, 8, false, false))
        assertEquals(Reminders.FounderReminder.SEVEN_DAYS, Reminders.founderReminderDue(false, 7, false, false))
        assertNull(Reminders.founderReminderDue(false, 5, true, false))
        assertEquals(Reminders.FounderReminder.LAST_DAY, Reminders.founderReminderDue(false, 1, true, false))
        assertEquals(Reminders.FounderReminder.LAST_DAY, Reminders.founderReminderDue(false, 1, false, false))
        assertNull(Reminders.founderReminderDue(false, 1, true, true))
        assertNull(Reminders.founderReminderDue(false, 0, false, false))
    }

    @Test
    fun evolution_reminder_only_the_day_before_a_level() {
        assertEquals(MascotLevel.CRACKING, Reminders.evolutionTomorrow(true, 2))
        assertEquals(MascotLevel.HATCHLING, Reminders.evolutionTomorrow(true, 7))
        assertEquals(MascotLevel.ADULT, Reminders.evolutionTomorrow(true, 20))
        assertNull(Reminders.evolutionTomorrow(true, 5))
        assertNull(Reminders.evolutionTomorrow(false, 7))
        assertNull(Reminders.evolutionTomorrow(true, 0))
    }

    @Test
    fun reminders_stay_out_of_the_night() {
        assertFalse(Reminders.isDaytime(java.time.LocalTime.of(9, 59)))
        assertTrue(Reminders.isDaytime(java.time.LocalTime.of(10, 0)))
        assertTrue(Reminders.isDaytime(java.time.LocalTime.of(20, 59)))
        assertFalse(Reminders.isDaytime(java.time.LocalTime.of(21, 0)))
    }
}
