package app.reelblocker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlinx.coroutines.launch

/** One creature's page: portrait, story, phases and, once raised, how it went. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BeastScreen(species: MascotSpecies, onOpenPaywall: () -> Unit, onOpenRooms: () -> Unit) {
    val ctx = LocalContext.current
    val beasts = remember { readBestiary(ctx).sortedBy { it.number } }
    val index = beasts.indexOfFirst { it.species == species }.coerceAtLeast(0)
    val beast = beasts[index]
    val close = { BestiaryNav.open = null }
    fun step(by: Int) { BestiaryNav.open = beasts[(index + by + beasts.size) % beasts.size].species }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().wrapContentWidth().widthIn(max = MaxContentWidth).safeDrawingPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = CardMargin),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundIconButton(Icons.Outlined.Close, stringResource(R.string.cd_paywall_close), onClick = close)
                Text(
                    beastNumber(beast.number),
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                )
                RoundIconButton(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, stringResource(R.string.bestiary_previous)) { step(-1) }
                RoundIconButton(Icons.AutoMirrored.Outlined.KeyboardArrowRight, stringResource(R.string.bestiary_next)) { step(1) }
            }
            // key: every creature starts at the top of its page.
            androidx.compose.runtime.key(species) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Portrait(beast)
                    Identity(beast)
                    PhasesCard(beast)
                    val collected = beast.collected
                    when {
                        collected != null -> RaisedDetails(beast, collected)
                        beast.stamp != null -> RoomRaisedDetails(beast.stamp)
                        beast.active -> Unit
                        else -> HowToGetIt(beast, onOpenPaywall, onOpenRooms)
                    }
                }
            }
        }
    }
}

@Composable
private fun Portrait(beast: BeastEntry) {
    val accent = beast.species.accentTint
    Box(Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = 165.dp.toPx()
            drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = 0.28f), Color.Transparent), center, r), r)
        }
        MascotCanvas(
            level = beast.shownLevel,
            species = beast.species,
            animate = !beast.silhouette,
            silhouetteColor = if (beast.silhouette) silhouetteColor() else null,
            modifier = Modifier.size(230.dp).starAura(beast.stars, accent)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Identity(beast: BeastEntry) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (beast.named) stringResource(beast.species.displayNameRes) else stringResource(R.string.bestiary_unknown),
            fontSize = 32.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp,
            modifier = Modifier.semantics { heading() }
        )
        FlowRow(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BastaChip(stringResource(if (beast.species.isPro) R.string.badge_pro else R.string.bestiary_free))
            if (beast.species.roomOnly) BastaChip(stringResource(R.string.bestiary_room_only))
            if (beast.species.isNew) BastaChip(
                stringResource(R.string.bestiary_new), container = scheme.primaryContainer, content = scheme.primary
            )
            if (beast.active) BastaChip(
                stringResource(R.string.inventory_active_day_progress, beast.activeDays, MascotLevel.ADULT.minDays),
                container = palette.okContainer, content = palette.ok
            )
            if (beast.stars > 0) BastaChip(
                stringResource(R.string.cd_mascot_stars, beast.stars.coerceAtMost(Collection.MAX_STARS), Collection.MAX_STARS),
                icon = Icons.Outlined.Star
            )
        }
        Text(
            text = stringResource(
                if (beast.discovered || beast.species.isNew) beast.species.loreRes else R.string.bestiary_story_locked
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PhasesCard(beast: BeastEntry) = SettingsCard {
    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        MascotLevel.entries.forEach { level ->
            // The egg is never a secret; the rest shows as the user gets there.
            val seen = beast.discovered || level == MascotLevel.EGG ||
                (beast.activeLevel != null && level <= beast.activeLevel)
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                MascotCanvas(
                    level = level, species = beast.species, animate = false,
                    silhouetteColor = if (seen) null else silhouetteColor(),
                    modifier = Modifier.size(62.dp)
                )
                Text(
                    text = if (level == MascotLevel.EGG) stringResource(R.string.mascot_level_egg)
                           else stringResource(R.string.onboarding_day_label, level.minDays),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun RaisedDetails(beast: BeastEntry, collected: Collection.CollectedMascot) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var sharing by remember { mutableStateOf(false) }
    // Creatures archived before these were stored fall back to lifetime figures.
    val seconds = if (collected.secondsSaved > 0) collected.secondsSaved
                  else Stats.lifetimeBlocks(ctx) * Stats.SECONDS_PER_BLOCK
    val record = if (collected.streakRecord > 0) collected.streakRecord else Streak.current(ctx).record
    val rooms = Social.me?.stamps.orEmpty().filter { it.species == beast.species }.map { it.roomName }.distinct()

    SettingsCard {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            DetailRow(stringResource(R.string.bestiary_raised_on), formatAcquired(collected.acquiredDate))
            RowDivider(0.dp)
            DetailRow(stringResource(R.string.bestiary_best_streak), stringResource(R.string.share_card_streak_value, record))
            RowDivider(0.dp)
            DetailRow(stringResource(R.string.bestiary_time), formatTimeSaved(seconds))
            if (rooms.isNotEmpty()) {
                RowDivider(0.dp)
                DetailRow(stringResource(R.string.bestiary_with), rooms.joinToString(", "))
            }
        }
    }
    FilledTonalButton(
        onClick = {
            sharing = true
            scope.launch {
                try {
                    shareGraduationImage(
                        ctx = ctx, species = beast.species, daysReached = collected.daysToReach,
                        secondsSaved = seconds, streakRecord = record, stars = beast.stars
                    )
                } finally {
                    sharing = false
                }
            }
        },
        enabled = !sharing,
        shape = ButtonShape,
        modifier = Modifier.fillMaxWidth().padding(horizontal = CardMargin).heightIn(min = 54.dp)
    ) {
        Icon(Icons.Outlined.IosShare, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            stringResource(if (sharing) R.string.share_card_preparing else R.string.inventory_share_button),
            fontSize = 16.sp, fontWeight = FontWeight.Bold
        )
    }
}

/** A creature raised in a room: when and with whom. */
@Composable
private fun RoomRaisedDetails(stamp: Stamp) = SettingsCard {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        DetailRow(stringResource(R.string.bestiary_raised_on), formatAcquired(stamp.date))
        RowDivider(0.dp)
        DetailRow(stringResource(R.string.bestiary_with), stamp.roomName)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun HowToGetIt(beast: BeastEntry, onOpenPaywall: () -> Unit, onOpenRooms: () -> Unit) {
    // The Rooms tab explains Pro itself, so this one always leads there.
    val inRoom = beast.species.roomOnly
    val locked = !inRoom && beast.species.isPro && !Premium.isProLive
    if (locked || inRoom) Button(
        onClick = if (inRoom) onOpenRooms else onOpenPaywall,
        shape = ButtonShape,
        modifier = Modifier.fillMaxWidth().padding(horizontal = CardMargin).heightIn(min = 54.dp)
    ) { Text(stringResource(if (inRoom) R.string.bestiary_go_rooms else R.string.inventory_slot_pro_caption), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
    if (locked) return
    Text(
        stringResource(if (inRoom) R.string.bestiary_hint_room else R.string.bestiary_hint_next),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 32.dp)
    )
}

private fun formatAcquired(iso: String): String = try {
    LocalDate.parse(iso).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault()))
} catch (_: Exception) {
    iso
}
