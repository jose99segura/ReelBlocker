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

    // ---- Accessories ----

    @Test
    fun accessories_have_unique_ids_and_increasing_levels() {
        val ids = Accessory.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        val levels = Accessory.entries.map { it.unlockLevel }
        assertEquals(levels.sorted(), levels)
        assertTrue(levels.first() >= 2)
    }

    @Test
    fun both_slots_have_an_early_accessory() {
        Accessory.Slot.entries.forEach { slot ->
            assertTrue(Accessory.entries.any { it.slot == slot && it.unlockLevel <= 5 })
        }
    }

    @Test
    fun unlocked_between_levels() {
        assertEquals(listOf(Accessory.COFFEE), Accessory.unlockedBetween(1, 2))
        assertEquals(listOf(Accessory.COFFEE, Accessory.FLOWER), Accessory.unlockedBetween(1, 3))
        assertTrue(Accessory.unlockedBetween(3, 4).isEmpty())
        assertEquals(Accessory.COFFEE, Accessory.nextLocked(1))
        assertNull(Accessory.nextLocked(99))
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
