package app.reelblocker

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ============================================================================
// UiKit — lenguaje visual compartido entre pantallas (Home, Ajustes, …).
// Margen lateral de las tarjetas: separarlas del borde da el aire "premium"
// frente a una lista edge-to-edge. Radio común para coherencia.
// ============================================================================

/** On tablets and unfolded phones the content is a centred column this wide. */
internal val MaxContentWidth = 620.dp

internal val CardMargin = 20.dp
internal val CardShape = RoundedCornerShape(22.dp)

/** Contenedor de sección: agrupa filas/contenido en una tarjeta redondeada. */
@Composable
internal fun SettingsCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CardMargin),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column { content() }
    }
}

/** Divisor fino con sangría, entre filas dentro de una misma tarjeta. */
@Composable
internal fun RowDivider(startPadding: Dp = 68.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startPadding, end = 16.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

/** Fila estándar: icono en caja tintada + título/subtítulo + trailing opcional. */
@Composable
internal fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    accent: Boolean = false
) {
    val iconTint = if (accent) MaterialTheme.colorScheme.primary
                   else MaterialTheme.colorScheme.onSurfaceVariant
    val iconBg = if (accent) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                 else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (accent) FontWeight.SemiBold else FontWeight.Normal,
                color = if (accent) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

/**
 * Tarjeta hero de estado de protección, de un vistazo. Tres estados:
 * protegido (verde/tertiary), protegido-pero-batería-en-riesgo (ámbar/secondary),
 * sin proteger (rojo/error). Clicable solo si hay un arreglo de un toque.
 */
@Composable
internal fun StatusHeroCard(
    serviceEnabled: Boolean,
    protecting: Boolean,
    batteryExempt: Boolean,
    onClick: (() -> Unit)?
) {
    // 0 = protegido, 1 = protegido pero batería en riesgo, 2 = sin proteger.
    val state = when {
        !protecting -> 2
        !batteryExempt -> 1
        else -> 0
    }
    // Protegido = verde explícito (no dependemos de tertiary, que con Material
    // You dinámico puede salir morado/azul según el fondo de pantalla).
    val protectedBg = palette.okContainer
    val protectedFg = palette.ok
    val bg = when (state) {
        0 -> protectedBg
        1 -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val fg = when (state) {
        0 -> protectedFg
        1 -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onErrorContainer
    }
    val title = when (state) {
        0 -> stringResource(R.string.settings_status_protected_title)
        1 -> stringResource(R.string.settings_status_battery_title)
        else -> stringResource(R.string.settings_status_off_title)
    }
    val sub = when (state) {
        0 -> stringResource(R.string.settings_status_protected_sub)
        1 -> stringResource(R.string.settings_status_battery_sub)
        else -> if (serviceEnabled) stringResource(R.string.settings_status_off_sub_app)
                else stringResource(R.string.settings_status_off_sub_service)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CardMargin, vertical = 4.dp)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(22.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(fg.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = fg
                )
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = fg.copy(alpha = 0.85f)
                )
            }
            if (onClick != null) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = fg
                )
            }
        }
    }
}

/** Title on the left, actions on the right: the header of every tab. */
@Composable
internal fun ScreenHeader(title: String, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(horizontal = CardMargin, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.5).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        actions()
    }
}

/** Round 44 dp button on the card colour, for headers. */
@Composable
internal fun RoundIconButton(icon: ImageVector, description: String, enabled: Boolean = true, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, modifier = Modifier.size(22.dp))
        }
    }
}

/** Small rounded label with an optional icon; tappable when it has [onClick]. */
@Composable
internal fun BastaChip(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    container: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(container)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = content, maxLines = 1)
    }
}

/** Two or more exclusive options in a pill. */
@Composable
internal fun Segmented(
    options: List<String>,
    selected: Int,
    modifier: Modifier = Modifier,
    trailingIcon: (Int) -> ImageVector? = { null },
    onSelect: (Int) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val haptics = rememberHaptics()
    // On dark, the card colour is darker than the track and would read as a hole.
    val pill = if (isSystemInDarkTheme()) scheme.secondaryContainer else scheme.surfaceContainerHigh
    val style = LocalTextStyle.current.merge(TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold))
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // What each option needs: its label, the padding and the icon.
    val needs = options.mapIndexed { i, label ->
        with(density) { measurer.measure(label, style, maxLines = 1).size.width.toDp() } +
            10.dp + (if (trailingIcon(i) != null) 15.dp else 0.dp)
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(scheme.surfaceVariant)
            .padding(4.dp)
    ) {
        val fits = needs.fold(0.dp) { sum, w -> sum + w } <= maxWidth
        val scroll = rememberScrollState()
        // Small screen or large text: the options scroll instead of being cut.
        LaunchedEffect(selected, fits, scroll.maxValue) {
            if (!fits && scroll.maxValue < Int.MAX_VALUE) {
                scroll.animateScrollTo(scroll.maxValue * selected / (options.size - 1).coerceAtLeast(1))
            }
        }
        Row(
            modifier = Modifier
                .then(if (fits) Modifier.fillMaxWidth() else Modifier.horizontalScroll(scroll))
                .selectableGroup()
        ) {
            options.forEachIndexed { i, label ->
                val on = i == selected
                Row(
                    modifier = Modifier
                        .then(if (fits) Modifier.weight(needs[i].value + 24f) else Modifier)
                        .heightIn(min = 40.dp)
                        .clip(CircleShape)
                        .background(if (on) pill else Color.Transparent)
                        .selectable(selected = on, role = Role.Tab) {
                            if (!on) haptics.tick()
                            onSelect(i)
                        }
                        .padding(horizontal = if (fits) 4.dp else 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = style,
                        color = if (on) scheme.onSurface else scheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                    trailingIcon(i)?.let {
                        Icon(
                            it, contentDescription = null, tint = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 3.dp).size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Soft light in the creature's colour behind it. Draws outside the bounds on purpose. */
internal fun Modifier.creatureGlow(accent: Color, radius: Dp): Modifier = drawBehind {
    val r = radius.toPx()
    drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = 0.28f), Color.Transparent), center, r), r)
}

/** One rounded piece per unit: members of a room, days of a week. */
@Composable
internal fun Segments(filled: Int, total: Int, color: Color, modifier: Modifier = Modifier) {
    val off = MaterialTheme.colorScheme.surfaceVariant
    Canvas(modifier.fillMaxWidth().height(8.dp)) {
        val gap = 4.dp.toPx()
        val w = (size.width - gap * (total - 1)) / total.coerceAtLeast(1)
        repeat(total) { i ->
            // Filled from the reading edge.
            val at = if (layoutDirection == LayoutDirection.Rtl) total - 1 - i else i
            drawRoundRect(
                if (i < filled) color else off,
                topLeft = Offset(at * (w + gap), 0f), size = Size(w, size.height), cornerRadius = CornerRadius(size.height / 2)
            )
        }
    }
}

/** Rounded progress bar without Material's gap and stop dot. Fills up smoothly. */
@Composable
internal fun Track(progress: Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val shown = remember { Animatable(0f) }
    LaunchedEffect(progress) { shown.animateTo(progress.coerceIn(0f, 1f), tween(600, easing = FastOutSlowInEasing)) }
    Canvas(modifier.fillMaxWidth().height(8.dp)) {
        val r = CornerRadius(size.height / 2)
        drawRoundRect(track, cornerRadius = r)
        if (shown.value > 0f) drawRoundRect(
            color, size = Size((size.width * shown.value).coerceAtLeast(size.height), size.height), cornerRadius = r
        )
    }
}

/** Punto de estado verde/rojo (ok / no-ok). */
@Composable
internal fun StatusDot(ok: Boolean) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(
                if (ok) palette.ok
                else MaterialTheme.colorScheme.error
            )
    )
}
