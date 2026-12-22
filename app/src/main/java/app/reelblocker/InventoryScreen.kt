package app.reelblocker

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

// ============================================================================
// The Bestiary: a map seen from above, or a grid of numbered cards. Either way
// a creature opens its own page (BeastScreen), rendered over the tabs.
// ============================================================================

/** Which creature page is open over the tabs; null for none. */
internal object BestiaryNav {
    var open by mutableStateOf<MascotSpecies?>(null)
}

/** All that the Bestiary knows about one species, for this user. */
internal class BeastEntry(
    val species: MascotSpecies,
    /** 1-based number in the Bestiary. */
    val number: Int,
    val collected: Collection.CollectedMascot?,
    val stars: Int,
    /** Current phase when this is the creature being raised now. */
    val activeLevel: MascotLevel?,
    val activeDays: Int,
    /** The latest time a room of the user raised it; only read for room-only species. */
    val stamp: Stamp? = null
) {
    val discovered: Boolean get() = collected != null || stamp != null
    val active: Boolean get() = activeLevel != null

    /** Undiscovered species stay unnamed, except the one at home and the new ones we announce. */
    val named: Boolean get() = discovered || active || species.isNew

    /** The phase to show on the map and the cards. */
    val shownLevel: MascotLevel get() = if (discovered) MascotLevel.ADULT else activeLevel ?: MascotLevel.ADULT
    val silhouette: Boolean get() = !discovered && !active
}

internal fun readBestiary(ctx: android.content.Context): List<BeastEntry> {
    val entries = Collection.read(ctx)
    val stars = Collection.starsFrom(entries)
    val current = Collection.currentSpecies(ctx)
    val streak = Streak.current(ctx)
    val beasts = MascotSpecies.available().mapIndexed { i, sp ->
        BeastEntry(
            species = sp,
            number = i + 1,
            collected = entries.firstOrNull { it.species == sp },
            stars = stars[sp] ?: 0,
            activeLevel = streak.level.takeIf { sp == current },
            activeDays = streak.count
        )
    }
    // Last, and only in builds with rooms: elsewhere nobody could ever raise it.
    val fromRooms = if (!Social.available) emptyList() else MascotSpecies.entries.filter { it.roomOnly }.mapIndexed { i, sp ->
        BeastEntry(
            sp, beasts.size + i + 1, collected = null, stars = 0, activeLevel = null, activeDays = 0,
            stamp = Social.me?.stamps?.filter { it.species == sp }?.maxByOrNull { it.date }
        )
    }
    return inPathOrder(beasts, entries.map { it.species }) + fromRooms
}

/**
 * First the creatures raised, oldest first, then the one being raised now and
 * then the rest by number. [raised] is in the order they graduated.
 */
internal fun inPathOrder(beasts: List<BeastEntry>, raised: List<MascotSpecies>): List<BeastEntry> =
    beasts.sortedBy {
        val i = raised.indexOf(it.species)
        when {
            i >= 0 -> i
            it.active -> 1_000
            else -> 1_000 + it.number
        }
    }

@Composable
internal fun beastNumber(n: Int): String = stringResource(R.string.bestiary_number, n)

@Composable
internal fun silhouetteColor(): Color =
    if (isSystemInDarkTheme()) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.24f)

@Composable
fun InventoryScreen() {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshKey by remember { mutableIntStateOf(0) }
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val beasts = remember(refreshKey, Social.me) { readBestiary(ctx) }
    var view by rememberSaveable { mutableIntStateOf(0) }
    val scroll = rememberScrollState()

    // Fly to the creature being raised the first time the path shows up.
    var mapTop by remember { mutableFloatStateOf(-1f) }
    var mapHeight by remember { mutableIntStateOf(0) }
    var flown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(mapHeight) {
        if (view != 0 || flown || mapHeight == 0) return@LaunchedEffect
        flown = true
        val i = beasts.indexOfFirst { it.active }.takeIf { it >= 0 } ?: return@LaunchedEffect
        val y = mapTop + mapHeight * (i + 0.5f) / beasts.size - scroll.viewportSize / 2f
        scroll.animateScrollTo(y.toInt().coerceAtLeast(0), androidx.compose.animation.core.tween(1100))
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.nav_inventory)) { if (ShopNav.ENABLED) CoinChip() }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // The room creature is extra: nobody needs friends to complete the Bestiary.
            val own = beasts.filter { !it.species.roomOnly }
            BestiaryProgress(own.count { it.discovered }, own.size)
            Segmented(
                options = listOf(stringResource(R.string.bestiary_view_map), stringResource(R.string.bestiary_view_cards)),
                selected = view,
                modifier = Modifier.padding(horizontal = CardMargin),
                onSelect = { view = it }
            )
            if (view == 0) BestiaryPath(
                beasts = beasts,
                modifier = Modifier.onPlaced {
                    mapTop = it.positionInParent().y
                    mapHeight = it.size.height
                },
                onOpen = { BestiaryNav.open = it }
            ) else {
                BeastGrid(beasts) { BestiaryNav.open = it }
                // Creatures raised in a room with friends (social account only).
                Social.me?.stamps?.takeIf { it.isNotEmpty() }?.let { StampsCard(it) }
            }
            Spacer(Modifier.height(NavBump))
        }
    }
}

@Composable
private fun BestiaryProgress(found: Int, total: Int) {
    val left = total - found
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CardMargin),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = buildAnnotatedString {
                append(found.toString())
                withStyle(
                    SpanStyle(fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ) { append(" / $total") }
            },
            fontSize = 32.sp,
            fontWeight = FontWeight.Black
        )
        Column(Modifier.weight(1f)) {
            Track(found / total.toFloat())
            Text(
                text = if (left == 0) stringResource(R.string.bestiary_complete)
                       else pluralStringResource(R.plurals.bestiary_left, left, left),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 5.dp)
            )
        }
    }
}

@Composable
private fun BeastGrid(beasts: List<BeastEntry>, onOpen: (MascotSpecies) -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = CardMargin),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        beasts.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { BeastCard(it, Modifier.weight(1f), onOpen) }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BeastCard(beast: BeastEntry, modifier: Modifier, onOpen: (MascotSpecies) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val accent = beast.species.accentTint
    Surface(
        onClick = { onOpen(beast.species) },
        shape = CardShape,
        color = scheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .then(
                    if (beast.silhouette) Modifier
                    else Modifier.background(Brush.verticalGradient(0f to accent.copy(alpha = 0.24f), 0.72f to Color.Transparent))
                )
                .padding(12.dp)
        ) {
            Row(Modifier.heightIn(min = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    beastNumber(beast.number),
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                    color = scheme.onSurfaceVariant, modifier = Modifier.weight(1f)
                )
                if (beast.active) MiniTag(stringResource(R.string.bestiary_active), palette.okContainer, palette.ok)
                else if (beast.species.isNew && !beast.discovered && !beast.species.roomOnly) {
                    MiniTag(stringResource(R.string.bestiary_new), scheme.primaryContainer, scheme.primary)
                }
            }
            MascotCanvas(
                level = beast.shownLevel,
                species = beast.species,
                animate = false,
                silhouetteColor = if (beast.silhouette) silhouetteColor() else null,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .size(112.dp)
                    .align(Alignment.CenterHorizontally)
                    .starAura(beast.stars, accent)
            )
            Text(
                text = if (beast.discovered || beast.active) stringResource(beast.species.displayNameRes)
                       else stringResource(R.string.bestiary_unknown),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            when {
                beast.species.roomOnly -> Text(
                    stringResource(R.string.bestiary_room_only),
                    style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = scheme.primary
                )
                beast.discovered -> StarRow(beast.stars, StreakGold, starSize = 14.dp)
                else -> Text(
                    text = when {
                        beast.active -> stringResource(
                            R.string.inventory_active_day_progress, beast.activeDays, MascotLevel.ADULT.minDays
                        )
                        beast.species.isPro && !Premium.isProLive -> stringResource(R.string.bestiary_pro_species)
                        else -> stringResource(R.string.bestiary_to_raise)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MiniTag(text: String, container: Color, content: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = content,
        maxLines = 1,
        modifier = Modifier
            .background(container, ButtonShape)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    )
}
