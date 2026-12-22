package app.reelblocker

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** The widget, with Android's own "add to home screen" where the launcher has it. */
@Composable
fun WidgetInfoDialog(onDismiss: () -> Unit) = BastaSheet(onDismiss) { close ->
    val ctx = LocalContext.current
    val canPin = remember { canPinWidget(ctx) }
    Image(
        painter = painterResource(R.drawable.widget_preview),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        // The capture has a light hairline around it: cut it off.
        modifier = Modifier.height(210.dp).clip(RoundedCornerShape(30.dp)).scale(1.03f)
    )
    Spacer(Modifier.height(16.dp))
    SheetTitle(
        stringResource(R.string.widget_info_title),
        // Without the system dialog (Android 7, some launchers), say how to do it by hand.
        stringResource(if (canPin) R.string.widget_info_body else R.string.widget_info_how_to_add_body)
    )
    if (canPin) {
        SheetButton(stringResource(R.string.widget_add_button)) {
            pinWidget(ctx)
            close()
        }
        SheetTextButton(stringResource(R.string.social_not_now), onClick = close)
    } else SheetButton(stringResource(R.string.action_dismiss), onClick = close)
}

private fun canPinWidget(ctx: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        AppWidgetManager.getInstance(ctx)?.isRequestPinAppWidgetSupported == true

private fun pinWidget(ctx: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        AppWidgetManager.getInstance(ctx).requestPinAppWidget(ComponentName(ctx, StreakWidget::class.java), null, null)
    }
}
