package app.reelblocker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** How far the centre button rises over the bar; screens leave this much room at the end. */
internal val NavBump = 28.dp

/**
 * Bottom menu. Home is the user's own creature, at its current phase and inside
 * the ring of its 21 days, raised over the bar; the other tabs sit around it.
 */
@Composable
internal fun BottomNavBar(
    current: Screen,
    species: MascotSpecies,
    streak: Streak.State,
    inventoryBadge: Boolean,
    roomsBadge: Boolean,
    onSelect: (Screen) -> Unit
) {
    val tabs = Screen.bottomTabs
    val haptics = rememberHaptics()
    val select: (Screen) -> Unit = {
        if (it != current) haptics.tick()
        onSelect(it)
    }
    val home = tabs.indexOf(Screen.Home)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(18.dp, NavShape, clip = false, ambientColor = NavShadow, spotColor = NavShadow)
            // Background and not a Surface: a Surface would clip the raised button.
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, NavShape)
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = MaxContentWidth)
                .fillMaxWidth()
                .height(76.dp)
                .padding(horizontal = 6.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.Top
        ) {
            // Each side takes half of what is left, so Home stays centred even
            // in a build without rooms (one tab on the left, two on the right).
            Row(Modifier.weight(2f)) {
                tabs.take(home).forEach { NavTab(it, it == current, badgeFor(it, inventoryBadge, roomsBadge), select) }
            }
            HomeTab(current == Screen.Home, species, streak) { select(Screen.Home) }
            Row(Modifier.weight(2f)) {
                tabs.drop(home + 1).forEach { NavTab(it, it == current, badgeFor(it, inventoryBadge, roomsBadge), select) }
            }
        }
    }
}

private val NavShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val NavShadow = Color(0x661C1A22)

@Composable
private fun badgeFor(tab: Screen, inventory: Boolean, rooms: Boolean): String? = when {
    tab == Screen.Inventory && inventory -> stringResource(R.string.cd_inventory_pending_badge)
    tab == Screen.Rooms && rooms -> stringResource(R.string.cd_rooms_news)
    else -> null
}

@Composable
private fun RowScope.NavTab(tab: Screen, selected: Boolean, badge: String?, onSelect: (Screen) -> Unit) {
    val (labelRes, icon) = tabLook(tab, selected)
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .weight(1f)
            .height(76.dp)
            .clip(RoundedCornerShape(24.dp))
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = { onSelect(tab) }
            )
            .semantics { if (badge != null) stateDescription = badge }
            .padding(top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(width = 54.dp, height = 32.dp)
                .clip(CircleShape)
                .background(if (selected) scheme.primaryContainer else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) scheme.primary else scheme.onSurfaceVariant,
                modifier = Modifier.size(23.dp)
            )
            if (badge != null) Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-11).dp, y = 2.dp)
                    .size(10.dp)
                    .background(scheme.surfaceContainerHigh, CircleShape)
                    .padding(1.5.dp)
                    .background(scheme.primary, CircleShape)
            )
        }
        NavLabel(stringResource(labelRes), selected)
    }
}

private fun tabLook(tab: Screen, selected: Boolean): Pair<Int, ImageVector> = when (tab) {
    is Screen.Stats -> R.string.nav_stats to if (selected) Icons.Filled.BarChart else Icons.Outlined.BarChart
    is Screen.Rooms -> R.string.nav_rooms to if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
    is Screen.Inventory -> R.string.nav_inventory to if (selected) Icons.Filled.Pets else Icons.Outlined.Pets
    is Screen.Settings, is Screen.Home -> R.string.nav_settings to if (selected) Icons.Filled.Tune else Icons.Outlined.Tune
}

@Composable
private fun NavLabel(text: String, selected: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = 3.dp)
    )
}

@Composable
private fun RowScope.HomeTab(selected: Boolean, species: MascotSpecies, streak: Streak.State, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val track = scheme.surfaceVariant
    val progress = (streak.count / MascotLevel.ADULT.minDays.toFloat()).coerceIn(0f, 1f)
    Column(
        modifier = Modifier
            .weight(1f)
            .height(76.dp)
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // 42 dp of layout for a 68 dp circle: the rest of it rises over the bar.
        Box(Modifier.width(68.dp).height(42.dp)) {
            Box(
                modifier = Modifier
                    .wrapContentSize(Alignment.TopCenter, unbounded = true)
                    .offset(y = -NavBump)
                    .size(68.dp)
                    .shadow(8.dp, CircleShape, ambientColor = NavShadow, spotColor = NavShadow)
                    .background(scheme.surfaceContainerHigh, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(60.dp)) {
                    val stroke = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round)
                    val inset = stroke.width / 2
                    val arc = Size(size.width - stroke.width, size.height - stroke.width)
                    drawArc(track, 0f, 360f, false, Offset(inset, inset), arc, style = stroke)
                    if (progress > 0f) {
                        drawArc(StreakGold, -90f, 360f * progress, false, Offset(inset, inset), arc, style = stroke)
                    }
                }
                MascotCanvas(streak.level, Modifier.size(46.dp), animate = selected, species = species)
            }
        }
        NavLabel(stringResource(R.string.nav_home), selected)
    }
}
