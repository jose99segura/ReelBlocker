package app.reelblocker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter

/**
 * Home hero, without card chrome: the creature in its ring and the day count.
 *
 * Tap en la mascota: bounce + wobble + haptic. NO navega.
 */
@Composable
fun StreakCard(
    refreshKey: Int,
    serviceEnabled: Boolean,
    breakRemainingMs: Long? = null,
    modifier: Modifier = Modifier
) {
    val ctx = LocalContext.current
    val state = remember(refreshKey) { Streak.current(ctx) }
    val species = remember(refreshKey) { Collection.currentSpecies(ctx) }
    val haptic = LocalHapticFeedback.current

    var celebrating by remember { mutableStateOf(false) }
    LaunchedEffect(refreshKey) {
        val from = Streak.consumePendingEvolution(ctx)
        if (from != null && from.ordinal < state.level.ordinal) {
            celebrating = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(2500)
            celebrating = false
        }
    }

    // Trigger del bounce — un contador que la mascota observa.
    var tapTrigger by remember { mutableIntStateOf(0) }

    // Auto-wiggle de bienvenida: invita al usuario a tocar la mascota la
    // primera vez que la ve. Se dispara una vez por sesión si la racha es ≤ 1.
    var autoHintFired by remember { mutableStateOf(false) }
    LaunchedEffect(state.count) {
        if (state.count <= 1 && !autoHintFired) {
            delay(1800)
            tapTrigger++
            autoHintFired = true
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Creature inside the ring of its 21 days.
            // El tap aqui dispara solo la animacion de bounce.
            MascotWithRing(
                level = state.level,
                species = species,
                days = state.count,
                goal = MascotLevel.ADULT.minDays,
                animate = state.count > 0 && serviceEnabled,
                tapTrigger = tapTrigger,
                onTap = {
                    tapTrigger++
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            )

            Spacer(Modifier.height(4.dp))

            // Numero gigante (rolodex animation).
            AnimatedContent(
                targetState = state.count,
                transitionSpec = {
                    (slideInVertically { -it } + fadeIn())
                        .togetherWith(slideOutVertically { it } + fadeOut())
                },
                label = "streak-count"
            ) { count ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = count.toString(),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        letterSpacing = (-3).sp,
                        lineHeight = 64.sp
                    )
                    Text(
                        text = pluralStringResource(R.plurals.home_days_in_a_row, count),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            val graduationGoal = MascotLevel.ADULT.minDays
            val subtext: String
            val subtextStyle: androidx.compose.ui.text.TextStyle
            val subtextColor: androidx.compose.ui.graphics.Color
            when {
                breakRemainingMs != null -> {
                    // Estamos en pausa Pro — sustituye el subtexto por countdown.
                    val totalSecs = breakRemainingMs / 1000
                    val mm = totalSecs / 60
                    val ss = totalSecs % 60
                    val mmss = String.format("%d:%02d", mm, ss)
                    subtext = stringResource(R.string.break_home_label, mmss)
                    subtextStyle = MaterialTheme.typography.bodyMedium
                    subtextColor = MaterialTheme.colorScheme.primary
                }
                state.count == 0 && !serviceEnabled -> {
                    subtext = stringResource(R.string.streak_state_service_off)
                    subtextStyle = MaterialTheme.typography.bodyMedium
                    subtextColor = MaterialTheme.colorScheme.onSurfaceVariant
                }
                state.count == 0 -> {
                    subtext = stringResource(R.string.streak_state_new)
                    subtextStyle = MaterialTheme.typography.bodyMedium
                    subtextColor = MaterialTheme.colorScheme.onSurfaceVariant
                }
                state.count >= graduationGoal -> {
                    subtext = stringResource(R.string.streak_state_ready_to_graduate)
                    subtextStyle = MaterialTheme.typography.bodyMedium
                    subtextColor = MaterialTheme.colorScheme.primary
                }
                else -> {
                    val remaining = graduationGoal - state.count
                    subtext = pluralStringResource(
                        R.plurals.home_days_to_graduate, remaining, remaining, stringResource(species.displayNameRes)
                    )
                    subtextStyle = MaterialTheme.typography.bodyMedium
                    subtextColor = MaterialTheme.colorScheme.onSurfaceVariant
                }
            }
            Text(
                text = subtext,
                style = subtextStyle,
                color = subtextColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }

        // Confetti overlay durante la evolucion.
        if (celebrating) {
            KonfettiView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                parties = listOf(
                    Party(
                        speed = 0f,
                        maxSpeed = 30f,
                        damping = 0.9f,
                        spread = 360,
                        colors = listOf(
                            state.level.gradientStart.toArgb(),
                            state.level.gradientEnd.toArgb(),
                            state.level.accentColor.toArgb(),
                            Color(0xFFFCD34D).toArgb()
                        ),
                        emitter = Emitter(duration = 200, TimeUnit.MILLISECONDS).max(80),
                        position = Position.Relative(0.5, 0.3)
                    )
                )
            )
        }
    }
}

@Composable
private fun MascotWithRing(
    level: MascotLevel,
    species: MascotSpecies,
    days: Int,
    goal: Int,
    animate: Boolean,
    tapTrigger: Int,
    onTap: () -> Unit
) {

    // The creature floats gently.
    val mysticTransition = rememberInfiniteTransition(label = "mystic")
    val floatY by mysticTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float-y"
    )
    // Animacion de bounce / wobble — solo afecta a la mascota interna.
    val bounceScale = remember { Animatable(1f) }
    val bounceRotation = remember { Animatable(0f) }
    LaunchedEffect(tapTrigger) {
        if (tapTrigger == 0) return@LaunchedEffect
        launch {
            bounceScale.animateTo(0.88f, tween(80, easing = FastOutSlowInEasing))
            bounceScale.animateTo(1.12f, tween(110, easing = FastOutSlowInEasing))
            bounceScale.animateTo(
                1f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            bounceRotation.animateTo(6f, tween(100, easing = FastOutSlowInEasing))
            bounceRotation.animateTo(-6f, tween(140, easing = FastOutSlowInEasing))
            bounceRotation.animateTo(
                0f,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val mascotTapDescription = stringResource(R.string.cd_mascot_tap)
    val accent = species.accentTint
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(284.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glow in the species colour, then the ring of days.
        Canvas(Modifier.fillMaxSize()) {
            val r = 165.dp.toPx()
            drawCircle(
                Brush.radialGradient(listOf(accent.copy(alpha = 0.26f), Color.Transparent), center, r),
                radius = r
            )
            val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
            val d = 262.dp.toPx()
            val topLeft = Offset(center.x - d / 2, center.y - d / 2)
            drawArc(trackColor, 0f, 360f, false, topLeft, Size(d, d), style = stroke)
            val progress = (days / goal.toFloat()).coerceIn(0f, 1f)
            if (progress > 0f) drawArc(accent, -90f, 360f * progress, false, topLeft, Size(d, d), style = stroke)
        }

        Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
            val accessoriesVersion = Accessories.version.intValue
            val worn = LocalContext.current.let { c -> remember(accessoriesVersion) { Accessories.worn(c) } }
            // Equipped aura replaces the default halo; both float with the mascot.
            if (worn.aura != null) AuraBackdrop(
                aura = worn.aura,
                animate = animate,
                spriteRes = species.spriteRes(level),
                mascotFraction = 200f / 300f,
                modifier = Modifier
                    .requiredSize(300.dp)
                    .graphicsLayer { translationY = floatY.dp.toPx() }
            )

            // La mascota — clickeable, anima con bounce/wobble + flotación mística.
            AnimatedContent(
                targetState = level,
                transitionSpec = {
                    (scaleIn(initialScale = 0.3f, animationSpec = tween(500)) + fadeIn())
                        .togetherWith(fadeOut(animationSpec = tween(150)))
                },
                label = "mascot-evolution"
            ) { currentLevel ->
                val mascotModifier = Modifier
                    .size(200.dp)
                    .graphicsLayer {
                        scaleX = bounceScale.value
                        scaleY = bounceScale.value
                        rotationZ = bounceRotation.value
                        translationY = floatY.dp.toPx()
                    }
                    .semantics {
                        role = Role.Button
                        contentDescription = mascotTapDescription
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onTap
                    )
                MascotCanvas(
                    level = currentLevel,
                    species = species,
                    animate = animate,
                    hat = worn.hat,
                    companion = worn.companion,
                    modifier = mascotModifier
                )
            }
        }
    }
}

internal fun Color.toArgb(): Int {
    val a = (alpha * 255).toInt() and 0xFF
    val r = (red * 255).toInt() and 0xFF
    val g = (green * 255).toInt() and 0xFF
    val b = (blue * 255).toInt() and 0xFF
    return (a shl 24) or (r shl 16) or (g shl 8) or b
}
