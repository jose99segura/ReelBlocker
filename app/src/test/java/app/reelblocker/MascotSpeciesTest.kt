package app.reelblocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifica el contrato de tiers Free/Pro de [MascotSpecies]. Es el
 * fundamento del gating de la colección — si alguien cambia el tier de
 * una especie sin querer, la economía free se rompe.
 */
class MascotSpeciesTest {

    @Test
    fun freeSpecies_contiene_exactamente_clasica_y_dragon() {
        val free = MascotSpecies.freeSpecies()
        assertEquals(2, free.size)
        assertTrue(MascotSpecies.CLASICA in free)
        assertTrue(MascotSpecies.DRAGON in free)
    }

    @Test
    fun proSpecies_son_tortuga_lobo_buho_y_las_tres_de_4_0() {
        val pro = MascotSpecies.proSpecies()
        assertEquals(6, pro.size)
        listOf(
            MascotSpecies.TORTUGA, MascotSpecies.LOBO, MascotSpecies.BUHO,
            MascotSpecies.FENIX, MascotSpecies.KRAKEN, MascotSpecies.KITSUNE
        ).forEach { assertTrue(it in pro) }
    }

    @Test
    fun new_species_are_pro_and_marked_new() {
        MascotSpecies.NEW_IN_40.forEach {
            assertTrue(it.isPro)
            assertTrue(it.isNew)
        }
        assertFalse(MascotSpecies.BUHO.isNew)
    }

    @Test
    fun switching_new_species_off_restores_the_five() {
        assertEquals(5, MascotSpecies.available(newSpecies = false).size)
        assertEquals(8, MascotSpecies.available(newSpecies = true).size)
        // Stored ids still parse when the switch is off.
        assertEquals(MascotSpecies.KITSUNE, MascotSpecies.fromIdOrNull("kitsune"))
    }

    @Test
    fun isPro_coincide_con_la_division_de_tiers() {
        assertFalse(MascotSpecies.CLASICA.isPro)
        assertFalse(MascotSpecies.DRAGON.isPro)
        assertTrue(MascotSpecies.TORTUGA.isPro)
        assertTrue(MascotSpecies.LOBO.isPro)
        assertTrue(MascotSpecies.BUHO.isPro)
    }

    @Test
    fun cubrimos_las_8_especies() {
        val total = MascotSpecies.freeSpecies().size + MascotSpecies.proSpecies().size
        assertEquals(MascotSpecies.available().size, total)
        assertEquals(8, total)
    }

    @Test
    fun `the hydra hatches only in rooms`() {
        assertTrue(MascotSpecies.HIDRA.roomOnly)
        assertFalse(MascotSpecies.HIDRA in MascotSpecies.available())
        assertEquals(MascotSpecies.entries.size, MascotSpecies.forRooms().size)
        assertEquals(MascotSpecies.HIDRA, MascotSpecies.forRooms().first())
    }
}
