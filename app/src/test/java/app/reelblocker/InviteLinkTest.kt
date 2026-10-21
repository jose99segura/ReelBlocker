package app.reelblocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder

class InviteLinkTest {

    @Test
    fun store_link_points_at_release_package_with_encoded_referrer() {
        val link = Invite.storeLink(Invite.CAMPAIGN_GRADUATION)
        assertEquals(
            "https://play.google.com/store/apps/details?id=app.reelblocker" +
                "&referrer=utm_source%3Dbasta%26utm_campaign%3Dgraduation",
            link
        )
    }

    @Test
    fun referrer_decodes_back_to_utm_pairs() {
        val raw = Invite.storeLink(Invite.CAMPAIGN_INVITE).substringAfter("&referrer=")
        assertEquals("utm_source=basta&utm_campaign=invite", URLDecoder.decode(raw, "UTF-8"))
    }

    @Test
    fun qr_stays_small_enough_to_scan_on_a_share_card() {
        // The card plate draws the QR in 172 px; at 41 modules (version 6)
        // that is ~4 px per module. A longer link would push it past that.
        for (c in listOf(Invite.CAMPAIGN_GRADUATION, Invite.CAMPAIGN_STATS, Invite.CAMPAIGN_INVITE)) {
            val m = Invite.qrMatrix(Invite.storeLink(c))
            assertTrue("campaign $c → ${m.width} modules", m.width <= 41)
        }
    }
}
