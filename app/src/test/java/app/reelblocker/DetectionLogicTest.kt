package app.reelblocker

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The "already handled Reels in this app" latch must expire on its own. */
class DetectionLogicTest {

    private val ig = Stats.PKG_INSTAGRAM
    private val yt = Stats.PKG_YOUTUBE

    @Test
    fun dentro_de_la_ventana_sigue_enganchado() {
        assertTrue(DetectionLogic.isStillLatched(ig, ig, markedAtMs = 10_000L, nowMs = 12_000L))
    }

    @Test
    fun pasada_la_ventana_caduca_y_vuelve_a_bloquear() {
        assertFalse(
            DetectionLogic.isStillLatched(
                ig, ig, markedAtMs = 10_000L,
                nowMs = 10_000L + DetectionLogic.REELS_LATCH_MAX_MS
            )
        )
    }

    @Test
    fun otra_app_no_esta_enganchada() {
        assertFalse(DetectionLogic.isStillLatched(ig, yt, markedAtMs = 10_000L, nowMs = 11_000L))
    }

    @Test
    fun sin_app_marcada_no_esta_enganchado() {
        assertFalse(DetectionLogic.isStillLatched(null, ig, markedAtMs = 0L, nowMs = 1_000L))
    }

    @Test
    fun reloj_que_retrocede_no_deja_enganchado_para_siempre() {
        assertFalse(DetectionLogic.isStillLatched(ig, ig, markedAtMs = 50_000L, nowMs = 1_000L))
    }
}
