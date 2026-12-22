package app.reelblocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RedesignTest {
    private val wednesday = LocalDate.of(2026, 12, 23)

    private fun marks(lastValid: LocalDate?, count: Int) =
        streakWeek(wednesday, lastValid, count).joinToString("") { if (it.second) "x" else "." }

    @Test fun `week starts on Monday and marks only the days of the streak`() {
        assertEquals(LocalDate.of(2026, 12, 21), streakWeek(wednesday, null, 0).first().first)
        assertEquals("xxx....", marks(wednesday, 10))
        assertEquals(".xx....", marks(wednesday, 2))
        assertEquals("xx.....", marks(wednesday.minusDays(1), 5))
    }

    @Test fun `week is empty without a streak`() {
        assertEquals(".......", marks(null, 0))
        assertEquals(".......", marks(wednesday, 0))
    }

    @Test fun `week change needs a previous week`() {
        assertNull(weekChange(12, 0))
        assertEquals(-18, weekChange(41, 50))
        assertEquals(0, weekChange(7, 7))
        assertEquals(100, weekChange(8, 4))
    }

    @Test fun `recovered time drops the minutes when they are noise`() {
        assertEquals("0 min", formatRecovered(1))
        assertEquals("46 min", formatRecovered(92))
        assertEquals("1 h", formatRecovered(120))
        assertEquals("4 h 10 min", formatRecovered(500))
        assertEquals("100 h", formatRecovered(12_010))
    }

    private fun beast(species: MascotSpecies, number: Int, active: Boolean = false) =
        BeastEntry(species, number, null, 0, if (active) MascotLevel.EGG else null, 0)

    @Test fun `the path starts with the first creature raised and goes down`() {
        val all = MascotSpecies.available().mapIndexed { i, sp -> beast(sp, i + 1, active = sp == MascotSpecies.BUHO) }
        val order = inPathOrder(all, listOf(MascotSpecies.DRAGON, MascotSpecies.CLASICA, MascotSpecies.DRAGON)).map { it.species }
        assertEquals(
            listOf(MascotSpecies.DRAGON, MascotSpecies.CLASICA, MascotSpecies.BUHO, MascotSpecies.TORTUGA, MascotSpecies.LOBO),
            order.take(5)
        )
        assertEquals(all.size, order.distinct().size)
    }
}
