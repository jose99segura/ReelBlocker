package app.reelblocker

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * "What's new in 4.0": shown once to people who update, never to new installs
 * (the tutorial already covers it), and reopenable from Settings.
 */
internal object WhatsNew {
    private const val PREFS = "reelblocker_prefs"
    private const val KEY_SEEN = "whats_new_seen"
    private const val VERSION = 40

    var open by mutableStateOf(false)

    fun shouldShow(ctx: Context): Boolean =
        Features.WHATS_NEW_40 && ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_SEEN, 0) < VERSION

    fun markSeen(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_SEEN, VERSION).apply()
    }
}

@Composable
internal fun WhatsNewScreen(onClose: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().wrapContentWidth().widthIn(max = MaxContentWidth).safeDrawingPadding()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        stringResource(R.string.whats_new_version),
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(if (Social.available) R.string.whats_new_title else R.string.whats_new_title_solo),
                        fontSize = 32.sp, lineHeight = 37.sp, fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp, textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() }
                    )
                }
                if (Features.NEW_SPECIES) SettingsCard {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        NewSpeciesRow()
                        NewsText(
                            stringResource(R.string.whats_new_species_title),
                            stringResource(R.string.whats_new_species_body), TextAlign.Center
                        )
                    }
                }
                if (Social.available) IconCard(
                    Icons.Outlined.Groups, stringResource(R.string.whats_new_rooms_title),
                    stringResource(R.string.whats_new_rooms_body)
                )
                IconCard(
                    Icons.Outlined.Pets, stringResource(R.string.whats_new_bestiary_title),
                    stringResource(R.string.whats_new_bestiary_body)
                )
            }
            Button(
                onClick = onClose,
                shape = ButtonShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CardMargin, vertical = 14.dp)
                    .heightIn(min = 54.dp)
            ) { Text(stringResource(R.string.onboarding_start), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

/** The three creatures of 4.0, side by side. Also the hero of the Pro screen. */
@Composable
internal fun NewSpeciesRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(MascotSpecies.FENIX to 104.dp, MascotSpecies.KITSUNE to 128.dp, MascotSpecies.KRAKEN to 104.dp)
            .forEach { (species, size) ->
                MascotCanvas(level = MascotLevel.ADULT, species = species, modifier = Modifier.size(size))
            }
    }
}

@Composable
private fun IconCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) = SettingsCard {
    Row(
        modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = ButtonShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(48.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp))
            }
        }
        NewsText(title, body, null)
    }
}

@Composable
private fun NewsText(title: String, body: String, align: TextAlign?) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
            textAlign = align, modifier = Modifier.fillMaxWidth()
        )
        Text(
            body, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = align, modifier = Modifier.fillMaxWidth()
        )
    }
}
