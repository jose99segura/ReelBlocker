package app.reelblocker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onOpenPaywall: () -> Unit = {}
) {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Refresca al volver a la app (incluido tras consumir una graduación
    // mientras el Bestiario sigue siendo la pantalla actual). Mismo patrón
    // que HomeScreen en MainActivity.kt.
    var refreshKey by remember { mutableIntStateOf(0) }
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val entries = remember(refreshKey) { Collection.read(ctx) }
    val firstByMember: Map<MascotSpecies, Collection.CollectedMascot> = remember(refreshKey) {
        entries.groupBy { it.species }.mapValues { it.value.first() }
    }
    val uniqueCount = firstByMember.size
    val stars = remember(refreshKey) { Collection.starsFrom(entries) }
    val totalSpecies = MascotSpecies.available().size
    val currentSpecies = remember(refreshKey) { Collection.currentSpecies(ctx) }
    val streakState = remember(refreshKey) { Streak.current(ctx) }
    val isPro = Premium.isProLive
    val haptic = LocalHapticFeedback.current

    // Ficha de re-compartir: al tocar una mascota graduada se abre un sheet
    // con sus stats y un botón Compartir que regenera la imagen premium.
    var detail by remember { mutableStateOf<Collection.CollectedMascot?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.nav_inventory),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black
                    )
                },
                actions = { if (ShopNav.ENABLED) CoinChip(Modifier.padding(end = 12.dp)) },
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            HeroCount(unique = uniqueCount, total = totalSpecies)

            Constellation(
                activeSpecies = currentSpecies,
                activeLevel = streakState.level,
                activeDays = streakState.count,
                firstByMember = firstByMember,
                stars = stars,
                isPro = isPro,
                onProTap = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenPaywall()
                },
                onCollectedTap = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    detail = it
                }
            )

            // Teaser for the next species drop. New species are Pro (see the
            // Free/Pro split rule), so Free users get a way into the paywall.
            SettingsCard {
                SettingsRow(
                    icon = Icons.Outlined.AutoAwesome,
                    title = stringResource(R.string.inventory_coming_title),
                    subtitle = stringResource(
                        if (isPro) R.string.inventory_coming_subtitle_pro
                        else R.string.inventory_coming_subtitle_free
                    ),
                    onClick = if (isPro) null else onOpenPaywall,
                    accent = true
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    detail?.let { collected ->
        GraduatedMascotSheet(
            collected = collected,
            stars = stars[collected.species] ?: 1,
            onDismiss = { detail = null }
        )
    }
}

@Composable
private fun HeroCount(unique: Int, total: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.inventory_hero_label),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.inventory_hero_value, unique, total),
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
            color = if (unique == 0)
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            else
                MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = if (unique == total)
                stringResource(R.string.inventory_hero_subtitle_complete, MascotSpecies.available().size)
            else
                stringResource(R.string.inventory_hero_subtitle_progress),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Constelación orgánica: el huevo activo en el centro, las otras 4 especies
 * orbitando en posiciones ligeramente aleatorias con un punto de rotación.
 * El seed se calcula una vez por (especie activa + colección) para que los
 * tiles no salten en cada recomposición, pero se reordenen al cambiar de
 * mascota o al desbloquear una nueva.
 */
@Composable
private fun Constellation(
    activeSpecies: MascotSpecies,
    activeLevel: MascotLevel,
    activeDays: Int,
    firstByMember: Map<MascotSpecies, Collection.CollectedMascot>,
    stars: Map<MascotSpecies, Int>,
    isPro: Boolean,
    onProTap: () -> Unit,
    onCollectedTap: (Collection.CollectedMascot) -> Unit
) {
    // Si la especie activa YA está graduada (firstByMember la contiene), el
    // usuario está en una repetición. En ese caso ELLA TAMBIÉN debe aparecer
    // como satélite (con su fecha original) — si no, su graduación previa
    // queda invisible. Si es ciclo virgen, mantenemos los 4 satélites del
    // diseño original (no metemos un slot "?" redundante junto al centro).
    val activeIsRepeat = activeSpecies in firstByMember
    val satellitesSpecies = if (activeIsRepeat) {
        MascotSpecies.available()
    } else {
        MascotSpecies.available().filter { it != activeSpecies }
    }

    // From 4.0 there can be 7–8 satellites: they go on an ellipse around the
    // centre with smaller tiles. Up to 5 keeps the hand-placed layouts below.
    val compact = satellitesSpecies.size > 5
    // Anclas: 4 (quincuncio asimétrico) para ciclo virgen, 5 (pentagonal)
    // cuando la activa es repetición.
    val anchors = if (compact) {
        ellipseAnchors(satellitesSpecies.size)
    } else if (activeIsRepeat) {
        listOf(
            DpPoint(x = 0.dp, y = (-135).dp),
            DpPoint(x = 130.dp, y = (-45).dp),
            DpPoint(x = 85.dp, y = 115.dp),
            DpPoint(x = (-85).dp, y = 115.dp),
            DpPoint(x = (-130).dp, y = (-45).dp)
        )
    } else {
        listOf(
            DpPoint(x = (-100).dp, y = (-115).dp),
            DpPoint(x = 100.dp, y = (-105).dp),
            DpPoint(x = (-110).dp, y = 95.dp),
            DpPoint(x = 105.dp, y = 110.dp)
        )
    }

    val placements = remember(activeSpecies, firstByMember.size, activeIsRepeat) {
        val r = Random(System.nanoTime())
        satellitesSpecies.shuffled(r).mapIndexed { i, sp ->
            val base = anchors[i]
            val jitter = if (compact) 12f else 24f
            TilePlacement(
                species = sp,
                x = base.x + (r.nextFloat() * jitter - jitter / 2).dp,
                y = base.y + (r.nextFloat() * jitter - jitter / 2).dp,
                rotation = r.nextFloat() * 10f - 5f
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 520.dp else 420.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Active tile en el centro — el huevo/criatura en curso, con su
        // nivel actual. Si es una repetición, la versión graduada ya está
        // visible como satélite (no se duplica info en el centro).
        ActiveFeaturedTile(
            species = activeSpecies,
            level = activeLevel,
            days = activeDays,
            compact = compact,
            // En una repetición, la graduación en curso dará la siguiente estrella.
            nextStar = stars[activeSpecies]
                ?.takeIf { it < Collection.MAX_STARS }
                ?.let { it + 1 }
        )

        // Tiles satélite — colocados con offset + rotación aleatoria.
        placements.forEach { p ->
            val collected = firstByMember[p.species]
            SatelliteTile(
                species = p.species,
                collected = collected,
                stars = stars[p.species] ?: 0,
                isPro = isPro,
                onProTap = onProTap,
                onCollectedTap = onCollectedTap,
                compact = compact,
                modifier = Modifier
                    .offset(x = p.x, y = p.y)
                    .graphicsLayer { rotationZ = p.rotation }
            )
        }
    }
}

private data class DpPoint(val x: Dp, val y: Dp)

/**
 * [n] anchors evenly spaced on an ellipse around the centre tile, starting at
 * the top. Sized for compact tiles (72 dp) on a 328 dp-wide box: the ellipse
 * clears the 120 dp centre tile at every angle for n = 7 and 8.
 */
private fun ellipseAnchors(n: Int, rx: Float = 126f, ry: Float = 185f): List<DpPoint> =
    List(n) { i ->
        val a = -Math.PI / 2 + 2 * Math.PI * i / n
        DpPoint(x = (rx * kotlin.math.cos(a)).toFloat().dp, y = (ry * kotlin.math.sin(a)).toFloat().dp)
    }

private data class TilePlacement(
    val species: MascotSpecies,
    val x: Dp,
    val y: Dp,
    val rotation: Float
)

@Composable
private fun ActiveFeaturedTile(
    species: MascotSpecies,
    level: MascotLevel,
    days: Int,
    nextStar: Int?,
    compact: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(if (compact) 120.dp else 150.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            species.accentTint.copy(alpha = 0.32f),
                            species.accentTint.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(
                    width = 2.dp,
                    color = species.accentTint,
                    shape = RoundedCornerShape(28.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            MascotCanvas(
                level = level,
                species = species,
                animate = true,
                modifier = Modifier.size(if (compact) 100.dp else 126.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (nextStar != null)
                "$days / ${MascotLevel.ADULT.minDays}  →  ★$nextStar"
            else
                "$days / ${MascotLevel.ADULT.minDays}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = species.accentTint
        )
    }
}

@Composable
private fun SatelliteTile(
    species: MascotSpecies,
    collected: Collection.CollectedMascot?,
    stars: Int,
    isPro: Boolean,
    onProTap: () -> Unit,
    onCollectedTap: (Collection.CollectedMascot) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val unlocked = collected != null
    val tileSize = if (compact) 72.dp else 96.dp
    val spriteSize = if (compact) 60.dp else 82.dp
    val corner = if (compact) 16.dp else 20.dp
    // Pro-locked: especie Pro y el usuario es free. El usuario VE el slot con
    // candado (sin revelar especie concreta) — comunica "esto existe,
    // está disponible, paga para coleccionarla".
    val proLocked = !isPro && species.isPro && !unlocked
    val lockedCd = stringResource(R.string.cd_inventory_slot_locked_pro_generic)

    val tileModifier = when {
        // Mascota graduada → tocable para abrir la ficha de re-compartir.
        collected != null -> modifier.clickable { onCollectedTap(collected) }
        proLocked -> modifier
            .clickable(onClick = onProTap)
            .semantics { contentDescription = lockedCd }
        else -> modifier
    }

    Column(
        modifier = tileModifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(tileSize)
                .clip(RoundedCornerShape(corner))
                .background(
                    when {
                        unlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        proLocked -> species.accentTint.copy(alpha = 0.10f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f)
                    }
                )
                .then(
                    if (proLocked) Modifier.border(
                        width = 1.dp,
                        color = species.accentTint.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(corner)
                    ) else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                unlocked -> MascotCanvas(
                    level = MascotLevel.ADULT,
                    species = species,
                    animate = false,
                    modifier = Modifier
                        .size(spriteSize)
                        .starAura(stars, species.accentTint)
                )
                proLocked -> {
                    MascotCanvas(
                        level = MascotLevel.ADULT,
                        species = species,
                        animate = false,
                        silhouetteColor = species.accentTint.copy(alpha = 0.55f),
                        modifier = Modifier.size(spriteSize)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(species.accentTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                else -> MascotCanvas(
                    level = MascotLevel.ADULT,
                    species = species,
                    animate = false,
                    silhouetteColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.size(spriteSize)
                )
            }
            // 4.0 species not collected yet: a small "New" badge.
            if (species.isNew && !unlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    Text(
                        text = stringResource(R.string.inventory_slot_new_badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFDC2626))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
        if (collected != null) {
            Spacer(Modifier.height(6.dp))
            StarRow(stars = stars, accent = species.accentTint)
            Spacer(Modifier.height(2.dp))
            Text(
                text = formatAcquired(collected.acquiredDate),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        } else if (proLocked) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.inventory_slot_pro_caption),
                style = MaterialTheme.typography.labelSmall,
                color = species.accentTint.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun formatAcquired(isoDate: String): String {
    return try {
        val date = LocalDate.parse(isoDate)
        val fmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
        date.format(fmt)
    } catch (_: Exception) {
        isoDate
    }
}

/**
 * Ficha de una mascota graduada: stats del periodo + botón para re-compartir
 * la imagen premium. Resuelve el momento perdido si el usuario se saltó la
 * pantalla de graduación. Para mascotas archivadas antes de que se guardaran
 * las stats del periodo ([Collection.CollectedMascot.secondsSaved] == 0), cae
 * a stats de por vida para no mostrar ceros.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GraduatedMascotSheet(
    collected: Collection.CollectedMascot,
    stars: Int,
    onDismiss: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()
    var sharing by remember { mutableStateOf(false) }
    val accent = collected.species.accentTint

    val secs = if (collected.secondsSaved > 0)
        collected.secondsSaved
    else
        Stats.totalBlocks(ctx) * Stats.SECONDS_PER_BLOCK
    val record = if (collected.streakRecord > 0)
        collected.streakRecord
    else
        Streak.current(ctx).record

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.32f),
                                accent.copy(alpha = 0.08f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                MascotCanvas(
                    level = MascotLevel.ADULT,
                    species = collected.species,
                    animate = true,
                    modifier = Modifier
                        .size(126.dp)
                        .starAura(stars, accent)
                )
            }

            Spacer(Modifier.height(12.dp))
            StarRow(stars = stars, accent = accent, starSize = 20.dp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(collected.species.displayNameRes),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (stars > 1)
                    pluralStringResource(R.plurals.inventory_detail_graduations, stars, stars)
                else
                    stringResource(R.string.inventory_detail_acquired, formatAcquired(collected.acquiredDate)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailStat(
                    label = stringResource(R.string.share_card_stat_time_label),
                    value = formatTimeSaved(secs),
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
                DetailStat(
                    label = stringResource(R.string.share_card_stat_streak_label),
                    value = stringResource(R.string.share_card_streak_value, record),
                    accent = accent,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    if (sharing) return@Button
                    sharing = true
                    scope.launch {
                        try {
                            shareGraduationImage(
                                ctx = ctx,
                                species = collected.species,
                                daysReached = collected.daysToReach,
                                secondsSaved = secs,
                                streakRecord = record
                            )
                        } finally {
                            sharing = false
                        }
                    }
                },
                enabled = !sharing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                if (sharing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        text = stringResource(R.string.share_card_preparing),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                } else {
                    Text(
                        text = stringResource(R.string.inventory_share_button),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(accent.copy(alpha = 0.10f))
            .padding(vertical = 16.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

