package app.reelblocker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** The whole app in one look: the user's creature growing, and three short facts. */
@Composable
internal fun HowItWorksSheet(onDismiss: () -> Unit) = BastaSheet(onDismiss) { close ->
    val ctx = LocalContext.current
    val species = remember { Collection.currentSpecies(ctx) }
    SheetTitle(stringResource(R.string.howitworks_title))
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SheetCard {
            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    MascotLevel.entries.forEach { level -> GrowthStep(level, species, Modifier.weight(1f)) }
                }
                Text(
                    stringResource(R.string.how_grow_title),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center, modifier = Modifier.padding(top = 14.dp)
                )
                Text(
                    stringResource(R.string.how_grow_body),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        SheetCard {
            Column(Modifier.padding(vertical = 6.dp)) {
                Fact(Icons.Outlined.Shield, stringResource(R.string.how_out_title), stringResource(R.string.how_out_body))
                Fact(Icons.Outlined.EventAvailable, stringResource(R.string.how_day_title), stringResource(R.string.how_day_body))
                Fact(Icons.Outlined.Pets, stringResource(R.string.how_collect_title), stringResource(R.string.how_collect_body))
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    SheetButton(stringResource(R.string.action_dismiss), onClick = close)
}

@Composable
private fun GrowthStep(level: MascotLevel, species: MascotSpecies, modifier: Modifier) {
    val last = level == MascotLevel.ADULT
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        MascotCanvas(level, Modifier.size(if (last) 76.dp else 56.dp), animate = false, species = species)
        Text(
            stringResource(R.string.onboarding_day_label, level.minDays),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (last) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Fact(icon: ImageVector, title: String, body: String) = Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.CenterVertically
) {
    Box(
        Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
    }
    Column(Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** White card inside a sheet (the sheet already has the side margins). */
@Composable
internal fun SheetCard(content: @Composable () -> Unit) = Surface(
    shape = CardShape,
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    modifier = Modifier.fillMaxWidth(),
    content = content
)
