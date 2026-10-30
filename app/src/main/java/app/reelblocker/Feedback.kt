package app.reelblocker

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Ideas and bug reports by email, through the user's own mail app. Nothing is
 * sent by Basta! itself: the user sees the whole message, diagnostics
 * included, and decides whether to send it — so the "no data collected"
 * Data safety declaration still holds.
 */
object Feedback {
    const val EMAIL = "senaprojectai@gmail.com"

    enum class Kind { IDEA, PROBLEM }

    fun compose(ctx: Context, kind: Kind) {
        val subject = ctx.getString(
            if (kind == Kind.IDEA) R.string.feedback_subject_idea else R.string.feedback_subject_problem
        )
        val body = when (kind) {
            Kind.IDEA -> ctx.getString(R.string.feedback_body_idea)
            Kind.PROBLEM -> ctx.getString(R.string.feedback_body_problem) + "\n\n\n\n---\n" + diagnostics(ctx)
        }
        // Subject and body go both in the mailto URI and as extras: Gmail reads
        // the extras, some other mail apps only read the URI.
        val uri = Uri.parse("mailto:$EMAIL?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}")
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        try {
            ctx.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            // No mail app: hand over the address so it can be pasted elsewhere.
            val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(EMAIL, EMAIL))
            Toast.makeText(ctx, ctx.getString(R.string.feedback_no_mail_app, EMAIL), Toast.LENGTH_LONG).show()
        }
    }

    /** What a bug report needs to be actionable without a round of questions. */
    private fun diagnostics(ctx: Context): String {
        val version = try {
            val info = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
            @Suppress("DEPRECATION")
            "${info.versionName} (${info.versionCode})"
        } catch (_: Exception) { "?" }
        val apps = Stats.BLOCKABLE_APPS.joinToString(", ") { (pkg, name) ->
            "$name ${if (Stats.effectiveAppEnabled(ctx, pkg)) "on" else "off"}"
        }
        return listOf(
            "App: $version",
            "Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
            "Device: ${Build.MANUFACTURER} ${Build.MODEL}",
            "Accessibility: ${if (isAccessibilityEnabled(ctx)) "on" else "off"}",
            "Apps: $apps",
            "Pro: ${if (Premium.isPro(ctx)) "yes" else "no"}",
            "Language: ${ctx.resources.configuration.locales[0].toLanguageTag()}"
        ).joinToString("\n")
    }
}

/** Bottom sheet: pitch the app as built with its users, then idea or problem. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackSheet(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                text = stringResource(R.string.feedback_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.feedback_sheet_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(onClick = { Feedback.compose(ctx, Feedback.Kind.IDEA) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.feedback_button_idea))
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { Feedback.compose(ctx, Feedback.Kind.PROBLEM) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.BugReport, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.feedback_button_problem))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.feedback_privacy_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
