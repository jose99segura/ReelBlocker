package app.reelblocker

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.net.URLEncoder

/**
 * Store links that carry where an install came from, plus the QR code drawn
 * from them. The `referrer` query parameter is handed by Play to the installed
 * app (Install Referrer API) and attributes the install in Play Console, so a
 * future invite reward can recognise installs that came from a share.
 */
object Invite {
    /** Hard-coded rather than packageName: debug builds add a ".debug" suffix. */
    const val PLAY_PACKAGE = "app.reelblocker"
    const val UTM_SOURCE = "basta"

    const val CAMPAIGN_GRADUATION = "graduation"
    const val CAMPAIGN_STATS = "stats"
    const val CAMPAIGN_INVITE = "invite"
    const val CAMPAIGN_LIFE = "life"
    const val CAMPAIGN_FOUNDER = "founder"
    const val CAMPAIGN_WRAPPED = "wrapped"

    fun storeLink(campaign: String): String {
        val referrer = "utm_source=$UTM_SOURCE&utm_campaign=$campaign"
        return "https://play.google.com/store/apps/details?id=$PLAY_PACKAGE" +
            "&referrer=" + URLEncoder.encode(referrer, "UTF-8")
    }

    /** QR modules for [content] with no quiet zone; callers draw their own margin. */
    fun qrMatrix(content: String): BitMatrix =
        QRCodeWriter().encode(
            content, BarcodeFormat.QR_CODE, 0, 0,
            mapOf(
                EncodeHintType.MARGIN to 0,
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L
            )
        )

    /** One pixel per module; scale it up with nearest-neighbour filtering. */
    fun qrBitmap(content: String, dark: Int = 0xFF050507.toInt(), light: Int = 0xFFFFFFFF.toInt()): Bitmap {
        val m = qrMatrix(content)
        val pixels = IntArray(m.width * m.height) { i ->
            if (m.get(i % m.width, i / m.width)) dark else light
        }
        return Bitmap.createBitmap(pixels, m.width, m.height, Bitmap.Config.ARGB_8888)
    }

    fun shareLink(ctx: Context) {
        val text = ctx.getString(R.string.invite_share_text) + "\n" + storeLink(CAMPAIGN_INVITE)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        ctx.startActivity(Intent.createChooser(send, ctx.getString(R.string.invite_share_chooser)))
    }
}

/** Bottom sheet with a QR a friend can scan from this screen, plus a share-link button. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InviteSheet(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val qr = remember { Invite.qrBitmap(Invite.storeLink(Invite.CAMPAIGN_INVITE)).asImageBitmap() }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.invite_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.invite_sheet_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            // White plate in both themes: scanners need dark modules on light.
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(20.dp)
            ) {
                Image(
                    bitmap = qr,
                    contentDescription = stringResource(R.string.invite_qr_description),
                    filterQuality = FilterQuality.None,
                    modifier = Modifier.size(220.dp)
                )
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = { Invite.shareLink(ctx) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.invite_share_button))
            }
        }
    }
}
