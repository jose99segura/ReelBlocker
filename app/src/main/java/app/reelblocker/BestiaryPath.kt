package app.reelblocker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The Bestiary as a path that goes down from the first creature raised to the
 * ones still to come. It lies on the app's own background: the creatures are
 * the only colour, and the line is purple as far as the user has got.
 */
internal object BestiaryPath {
    /** Height of one place on the path. Any number of them fits. */
    val Step = 132.dp
    val Disc = 104.dp

    /** Horizontal centre of place [i], as a fraction of the width. */
    fun x(i: Int): Float = if (i % 2 == 0) 0.25f else 0.75f
}

@Composable
internal fun BestiaryPath(beasts: List<BeastEntry>, modifier: Modifier = Modifier, onOpen: (MascotSpecies) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // The room creature waits at the end: having it does not mean having walked there.
    val here = beasts.indexOfLast { !it.silhouette && !it.species.roomOnly }
    BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = CardMargin)) {
        // With enlarged text or a very narrow screen the labels keep half the width.
        val disc = BestiaryPath.Disc.coerceAtMost(maxWidth * 0.36f)
        Column(
            Modifier.drawWithCache {
                val step = BestiaryPath.Step.toPx()
                fun spot(i: Int) = Offset(
                    size.width * BestiaryPath.x(i).let { if (rtl) 1 - it else it }, step * (i + 0.5f)
                )
                fun trail(from: Int, to: Int) = Path().apply {
                    if (to <= from) return@apply
                    spot(from).let { moveTo(it.x, it.y) }
                    for (i in from until to) {
                        val a = spot(i)
                        val b = spot(i + 1)
                        val middle = (a.y + b.y) / 2
                        cubicTo(a.x, middle, b.x, middle, b.x, b.y)
                    }
                }
                val stroke = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                val ahead = trail(here.coerceAtLeast(0), beasts.lastIndex)
                val walked = trail(0, here)
                onDrawBehind {
                    drawPath(ahead, scheme.surfaceVariant, style = stroke)
                    drawPath(walked, scheme.primary.copy(alpha = 0.55f), style = stroke)
                }
            }
        ) {
            beasts.forEachIndexed { i, beast -> PathRow(beast, left = i % 2 == 0, disc) { onOpen(beast.species) } }
        }
    }
}

@Composable
private fun PathRow(beast: BeastEntry, left: Boolean, disc: androidx.compose.ui.unit.Dp, onOpen: () -> Unit) {
    val description = if (beast.silhouette) stringResource(R.string.cd_bestiary_undiscovered, beast.number)
                      else stringResource(beast.species.displayNameRes)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(BestiaryPath.Step)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null, role = Role.Button, onClick = onOpen
            )
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically
    ) {
        val creature: @Composable () -> Unit = {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { CreatureDisc(beast, disc) }
        }
        val label: @Composable () -> Unit = {
            // On the page's colour, so the line never crosses the words.
            Box(Modifier.weight(1f), contentAlignment = if (left) Alignment.CenterStart else Alignment.CenterEnd) {
                PathLabel(beast, left)
            }
        }
        if (left) { creature(); label() } else { label(); creature() }
    }
}

/** The creature on its disc: tinted once raised, with its 21-day ring while it grows. */
@Composable
private fun CreatureDisc(beast: BeastEntry, disc: androidx.compose.ui.unit.Dp) {
    val scheme = MaterialTheme.colorScheme
    val fill = if (beast.silhouette) scheme.surfaceContainerHigh
               else beast.species.accentTint.copy(alpha = 0.22f).compositeOver(scheme.surfaceContainerHigh)
    val progress = beast.activeDays / MascotLevel.ADULT.minDays.toFloat()
    val track = scheme.surfaceVariant
    Box(
        modifier = Modifier
            .size(disc)
            // A gap between the line and the disc.
            .background(scheme.background, CircleShape)
            .padding(4.dp)
            .background(fill, CircleShape)
            .drawBehind {
                if (!beast.active) return@drawBehind
                val w = 5.dp.toPx()
                val box = Size(size.width - w, size.height - w)
                val at = Offset(w / 2, w / 2)
                drawArc(track, 0f, 360f, false, at, box, style = Stroke(w))
                drawArc(StreakGold, -90f, 360f * progress.coerceIn(0f, 1f), false, at, box, style = Stroke(w, cap = StrokeCap.Round))
            },
        contentAlignment = Alignment.Center
    ) {
        MascotCanvas(
            level = beast.shownLevel,
            species = beast.species,
            animate = beast.active,
            silhouetteColor = if (beast.silhouette) silhouetteColor() else null,
            modifier = Modifier.size(disc * 0.74f)
        )
    }
}

@Composable
private fun PathLabel(beast: BeastEntry, left: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .heightIn(max = BestiaryPath.Step)
            .background(scheme.background)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = if (left) Alignment.Start else Alignment.End,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            beastNumber(beast.number),
            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = scheme.onSurfaceVariant
        )
        Text(
            text = if (beast.discovered || beast.active) stringResource(beast.species.displayNameRes)
                   else stringResource(R.string.bestiary_unknown),
            fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
            color = if (beast.silhouette) scheme.onSurfaceVariant else scheme.onSurface,
            textAlign = if (left) TextAlign.Start else TextAlign.End
        )
        if (beast.discovered && !beast.species.roomOnly) StarRow(beast.stars, StreakGold, starSize = 14.dp)
        else Text(
            text = when {
                beast.species.roomOnly -> stringResource(R.string.bestiary_room_only)
                beast.active -> stringResource(
                    R.string.inventory_active_day_progress, beast.activeDays, MascotLevel.ADULT.minDays
                )
                beast.species.isNew -> stringResource(R.string.bestiary_new)
                beast.species.isPro && !Premium.isProLive -> stringResource(R.string.bestiary_pro_species)
                else -> stringResource(R.string.bestiary_to_raise)
            },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (beast.species.isNew) FontWeight.Bold else FontWeight.Normal,
            color = if (beast.species.roomOnly || (beast.species.isNew && beast.silhouette)) scheme.primary else scheme.onSurfaceVariant,
            textAlign = if (left) TextAlign.Start else TextAlign.End
        )
    }
}
