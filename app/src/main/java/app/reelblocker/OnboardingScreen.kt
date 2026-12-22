package app.reelblocker

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ============================================================================
// First run: a night that turns into morning in seven steps. The user wakes the
// egg up, meets it, and gives it a shield (the accessibility service).
// ============================================================================

interface OnboardingActions {
    fun openAccessibility()
    fun requestBatteryExemption()
    fun isAccessibilityEnabled(): Boolean
    fun isBatteryExempt(): Boolean
}

private enum class Step(val top: Color, val middle: Color, val bottom: Color) {
    WAKE(Color(0xFF090717), Color(0xFF1A1238), Color(0xFF2B1B52)),
    MEET(Color(0xFF0C0920), Color(0xFF211746), Color(0xFF3A2468)),
    TIME(Color(0xFF120D2C), Color(0xFF2A1C57), Color(0xFF4B2C78)),
    DREAM(Color(0xFF1B1240), Color(0xFF41276F), Color(0xFF7A3F86)),
    SHIELD(Color(0xFF2A1C57), Color(0xFF5D3580), Color(0xFFA85580)),
    BATTERY(Color(0xFFFFD9B8), Color(0xFFF7C6CF), Color(0xFFE6D6FB)),
    DAY_ZERO(Color(0xFFFFF0CF), Color(0xFFFFDCC4), Color(0xFFF8F6FB));

    val night: Boolean get() = this < BATTERY
    val skippable: Boolean get() = this < SHIELD
    val ink: Color get() = if (night) Color.White else Color(0xFF2A1D3F)
    val halo: Color get() = if (night) Color(0xFFFFD56B) else Color(0xFFFFB84D)
}

private val ShieldGreen = Color(0xFF8FF0B4)
private const val TAPS_TO_WAKE = 3

@Composable
fun OnboardingScreen(
    actions: OnboardingActions,
    onFinish: () -> Unit
) {
    val ctx = LocalContext.current
    val haptics = rememberHaptics()
    val lifecycleOwner = LocalLifecycleOwner.current
    // The permissions are granted in system settings: re-read them on return.
    var refreshKey by remember { mutableIntStateOf(0) }
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
    val shielded = remember(refreshKey) { actions.isAccessibilityEnabled() }
    val batteryOk = remember(refreshKey) { actions.isBatteryExempt() }

    var step by rememberSaveable { mutableStateOf(Step.WAKE) }
    var taps by rememberSaveable { mutableIntStateOf(0) }
    var minutes by rememberSaveable { mutableIntStateOf(LifeCalc.saved(ctx) ?: 90) }
    // Set when the user goes to the settings: coming back without the service
    // on shows the detailed steps instead of the same wall.
    var shieldAttempted by rememberSaveable { mutableStateOf(false) }

    fun next() {
        val following = Step.entries.getOrNull(step.ordinal + 1) ?: return onFinish()
        step = if (following == Step.BATTERY && actions.isBatteryExempt()) Step.DAY_ZERO else following
    }

    BackHandler(enabled = step != Step.WAKE) {
        step = Step.entries[step.ordinal - 1]
        if (step == Step.WAKE) taps = 0
    }

    LaunchedEffect(taps) {
        if (step == Step.WAKE && taps >= TAPS_TO_WAKE) {
            delay(1300)
            next()
        }
    }
    LaunchedEffect(shielded, step) {
        if (step == Step.SHIELD && shielded) {
            haptics.confirm()
            delay(1700)
            next()
        }
    }
    LaunchedEffect(batteryOk, step) {
        if (step == Step.BATTERY && batteryOk) next()
    }

    StatusBarIcons(dark = !step.night)

    Sky(step) {
        Column(
            Modifier
                .fillMaxHeight()
                .widthIn(max = MaxContentWidth)
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StarPath(step)
                Spacer(Modifier.weight(1f))
                if (step.skippable) TextButton(onClick = { step = Step.SHIELD }) {
                    Text(stringResource(R.string.onboarding_skip), color = step.ink.copy(alpha = 0.8f))
                }
            }
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(tween(500, delayMillis = 150)) + slideInVertically(tween(600, delayMillis = 150)) { it / 24 }) togetherWith
                        fadeOut(tween(200))
                },
                label = "step",
                modifier = Modifier.weight(1f)
            ) { shown ->
                CompositionLocalProvider(LocalContentColor provides shown.ink) {
                    StepPage(
                        step = shown,
                        taps = taps,
                        onTap = { if (taps < TAPS_TO_WAKE) taps++ },
                        minutes = minutes,
                        onMinutes = { minutes = it },
                        shielded = shielded,
                        shieldAttempted = shieldAttempted
                    )
                }
            }
            StepButtons(
                step = step,
                shielded = shielded,
                shieldAttempted = shieldAttempted,
                onNext = {
                    if (step == Step.TIME) LifeCalc.save(ctx, minutes)
                    next()
                },
                onShield = {
                    shieldAttempted = true
                    actions.openAccessibility()
                },
                onBattery = { actions.requestBatteryExemption() }
            )
        }
    }
}

// ===== Frame =====

@Composable
private fun Sky(step: Step, content: @Composable () -> Unit) {
    val spec = tween<Color>(1200)
    val top by animateColorAsState(step.top, spec, label = "skyTop")
    val middle by animateColorAsState(step.middle, spec, label = "skyMiddle")
    val bottom by animateColorAsState(step.bottom, spec, label = "skyBottom")
    val starlight by animateFloatAsState(if (step.night) 1f else 0f, tween(1200), label = "starlight")
    val twinkle by rememberInfiniteTransition(label = "stars").animateFloat(
        0f, 1f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "twinkle"
    )
    val stars = remember {
        val r = Random(7)
        List(46) { Triple(Offset(r.nextFloat(), r.nextFloat() * 0.62f), 0.6f + r.nextFloat() * 1.3f, r.nextFloat()) }
    }
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(Brush.verticalGradient(0f to top, 0.55f to middle, 1f to bottom))
                if (starlight > 0f) stars.forEach { (at, radius, phase) ->
                    // Neighbouring stars twinkle out of step.
                    val glow = 0.3f + 0.6f * kotlin.math.abs(twinkle - phase)
                    drawCircle(
                        Color.White.copy(alpha = glow * starlight), radius.dp.toPx(),
                        Offset(at.x * size.width, at.y * size.height)
                    )
                }
            },
        contentAlignment = Alignment.TopCenter
    ) { content() }
}

/** Light or dark status bar icons, whatever the system theme; restored on exit. */
@Composable
private fun StatusBarIcons(dark: Boolean) {
    val window = (LocalContext.current as? android.app.Activity)?.window ?: return
    val themeDefault = !isSystemInDarkTheme()
    DisposableEffect(window, dark, themeDefault) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = dark
        controller.isAppearanceLightNavigationBars = dark
        onDispose {
            controller.isAppearanceLightStatusBars = themeDefault
            controller.isAppearanceLightNavigationBars = themeDefault
        }
    }
}

@Composable
private fun StarPath(step: Step) {
    val description = stringResource(R.string.cd_onboarding_step, step.ordinal + 1, Step.entries.size)
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Step.entries.forEach {
            val lit = it <= step
            val tint by animateColorAsState(
                when {
                    !lit -> step.ink.copy(alpha = 0.25f)
                    step.night -> Color(0xFFFFD56B)
                    else -> Color(0xFFC9781A)
                },
                tween(600), label = "star"
            )
            Icon(Icons.Filled.Star, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
        }
    }
}

@Composable
private fun StepButtons(
    step: Step,
    shielded: Boolean,
    shieldAttempted: Boolean,
    onNext: () -> Unit,
    onShield: () -> Unit,
    onBattery: () -> Unit
) {
    val (label, action) = when (step) {
        Step.WAKE -> R.string.onboarding_wake_title_0 to {}
        Step.MEET -> R.string.onboarding_meet_cta to onNext
        Step.TIME -> R.string.onboarding_time_cta to onNext
        Step.DREAM -> R.string.onboarding_dream_cta to onNext
        Step.SHIELD -> when {
            shielded -> R.string.onboarding_shield_done_cta to onNext
            shieldAttempted -> R.string.onboarding_p3_retry_cta to onShield
            else -> R.string.onboarding_shield_cta to onShield
        }
        Step.BATTERY -> R.string.onboarding_battery_cta to onBattery
        Step.DAY_ZERO -> R.string.onboarding_start to onNext
    }
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp).padding(top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // The first step has no button: the egg is the button.
        if (step != Step.WAKE) Button(
            onClick = action,
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (step.night) Color.White else Color(0xFF6750A4),
                contentColor = if (step.night) Color(0xFF221A44) else Color.White
            ),
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
        ) { Text(stringResource(label), fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
        if ((step == Step.SHIELD && !shielded) || step == Step.BATTERY) TextButton(onClick = onNext) {
            Text(stringResource(R.string.onboarding_later), color = step.ink.copy(alpha = 0.85f))
        }
    }
}

// ===== Steps =====

@Composable
private fun StepPage(
    step: Step,
    taps: Int,
    onTap: () -> Unit,
    minutes: Int,
    onMinutes: (Int) -> Unit,
    shielded: Boolean,
    shieldAttempted: Boolean
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Centred while it fits; scrolls on small screens and with large text.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (step) {
                Step.WAKE -> {
                    SleepingEgg(taps, onTap)
                    Title(stringResource(WAKE_TITLES[taps.coerceAtMost(TAPS_TO_WAKE)]), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    Body(stringResource(WAKE_HINTS[taps.coerceAtMost(TAPS_TO_WAKE)]))
                }
                Step.MEET -> {
                    Egg(step.halo)
                    Title(stringResource(R.string.onboarding_meet_title))
                    Body(stringResource(R.string.onboarding_meet_body))
                }
                Step.TIME -> TimePage(minutes, onMinutes)
                Step.DREAM -> {
                    Dream(step.halo)
                    Title(stringResource(R.string.onboarding_dream_title))
                    Body(stringResource(R.string.onboarding_dream_body, MascotLevel.ADULT.minDays))
                }
                Step.SHIELD -> {
                    Egg(step.halo, shield = shielded)
                    Title(stringResource(if (shielded) R.string.onboarding_shield_done_title else R.string.onboarding_shield_title))
                    Body(stringResource(R.string.onboarding_shield_body))
                    if (!shielded) ShieldHelp(startOpen = shieldAttempted)
                }
                Step.BATTERY -> {
                    Egg(step.halo, shield = shielded)
                    Title(stringResource(R.string.onboarding_battery_title))
                    Body(stringResource(R.string.onboarding_battery_body))
                }
                Step.DAY_ZERO -> {
                    Egg(step.halo)
                    Title(stringResource(R.string.onboarding_zero_title))
                    Body(stringResource(R.string.onboarding_zero_body))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

private val WAKE_TITLES = listOf(
    R.string.onboarding_wake_title_0, R.string.onboarding_wake_title_1,
    R.string.onboarding_wake_title_2, R.string.onboarding_wake_title_3
)
private val WAKE_HINTS = listOf(
    R.string.onboarding_wake_hint_0, R.string.onboarding_wake_hint_1,
    R.string.onboarding_wake_hint_2, R.string.onboarding_wake_hint_3
)

@Composable
private fun Title(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 31.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.6).sp,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(top = 18.dp, bottom = 10.dp).semantics { heading() }
    )
}

@Composable
private fun Body(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        textAlign = TextAlign.Center,
        color = LocalContentColor.current.copy(alpha = 0.86f)
    )
}

@Composable
private fun Halo(color: Color, strength: Float) {
    Canvas(Modifier.size(290.dp)) {
        drawCircle(Brush.radialGradient(listOf(color.copy(alpha = strength), Color.Transparent)))
    }
}

/** The egg asleep: a heartbeat, and it answers each tap with a wobble. */
@Composable
private fun SleepingEgg(taps: Int, onTap: () -> Unit) {
    val haptics = rememberHaptics()
    val wobble = remember { Animatable(0f) }
    LaunchedEffect(taps) {
        if (taps > 0) wobble.animateTo(0f, keyframes {
            durationMillis = 620
            val swing = 5f + taps * 4f
            -swing at 90
            swing at 210
            -swing * 0.7f at 330
            swing * 0.4f at 460
        })
    }
    val beat by rememberInfiniteTransition(label = "heart").animateFloat(
        1f, 1f,
        infiniteRepeatable(keyframes {
            durationMillis = 1500
            1f at 0
            1.045f at 140
            1f at 300
            1.03f at 430
            1f at 620
        }),
        label = "beat"
    )
    val light by animateFloatAsState(0.22f + 0.2f * taps, tween(500), label = "light")
    Box(
        modifier = Modifier
            .size(290.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClickLabel = stringResource(R.string.onboarding_wake_hint_0)
            ) {
                if (taps == TAPS_TO_WAKE - 1) haptics.confirm() else haptics.tick()
                onTap()
            },
        contentAlignment = Alignment.Center
    ) {
        Halo(Step.WAKE.halo, light)
        MascotCanvas(
            level = MascotLevel.EGG,
            animate = false,
            modifier = Modifier
                .size(210.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 0.9f)
                    rotationZ = wobble.value
                    scaleX = beat
                    scaleY = beat
                }
        )
    }
}

/** The egg awake, with the shield ring drawing itself once [shield] is on. */
@Composable
private fun Egg(halo: Color, shield: Boolean = false) {
    val ring by animateFloatAsState(if (shield) 1f else 0f, tween(1000), label = "shield")
    Box(Modifier.size(270.dp), contentAlignment = Alignment.Center) {
        Halo(if (shield) ShieldGreen else halo, 0.42f)
        if (ring > 0f) Canvas(Modifier.size(236.dp)) {
            drawArc(
                ShieldGreen, -90f, 360f * ring, false,
                Offset.Zero, Size(size.width, size.height), style = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        MascotCanvas(level = MascotLevel.EGG, modifier = Modifier.size(190.dp))
    }
}

/** What the egg dreams of being: its four phases, one after another. */
@Composable
private fun Dream(halo: Color) {
    val level by produceState(MascotLevel.EGG) {
        while (true) {
            delay(2000)
            value = MascotLevel.entries[(value.ordinal + 1) % MascotLevel.entries.size]
        }
    }
    Box(Modifier.size(270.dp), contentAlignment = Alignment.Center) {
        Halo(halo, 0.42f)
        Crossfade(level, animationSpec = tween(900), label = "dream") {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MascotCanvas(level = it, modifier = Modifier.size(210.dp))
                Text(
                    stringResource(R.string.onboarding_day_label, it.minDays),
                    fontWeight = FontWeight.Bold, color = Step.DREAM.halo
                )
            }
        }
    }
}

/** Life calculator: daily short-video time → years of life. Stays on the phone. */
@Composable
private fun TimePage(minutes: Int, onMinutes: (Int) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var sharing by remember { mutableStateOf(false) }
    val haptics = rememberHaptics()
    val years = LifeCalc.yearsLost(minutes)
    val perDay = if (minutes < 60) stringResource(R.string.onboarding_life_option_min, minutes)
                 else formatTimeSaved(minutes * 60L)

    Title(stringResource(R.string.onboarding_time_title))
    Text(
        text = years.toString(),
        fontSize = 120.sp, lineHeight = 120.sp, fontWeight = FontWeight.Black,
        letterSpacing = (-5).sp, color = Step.TIME.halo
    )
    Text(
        pluralStringResource(R.plurals.onboarding_time_years, years),
        fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(26.dp))
    Text(stringResource(R.string.onboarding_time_per_day, perDay), fontWeight = FontWeight.Bold)
    val sliderName = stringResource(R.string.onboarding_time_title)
    Slider(
        value = minutes.toFloat(),
        onValueChange = {
            val value = (Math.round(it / 15f) * 15).coerceIn(15, 240)
            if (value != minutes) haptics.notch()
            onMinutes(value)
        },
        valueRange = 15f..240f,
        steps = 14,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = Step.TIME.halo,
            inactiveTrackColor = Color.White.copy(alpha = 0.25f),
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent
        ),
        modifier = Modifier.semantics { contentDescription = sliderName }
    )
    Text(
        stringResource(R.string.onboarding_life_body) + " " +
            stringResource(R.string.onboarding_time_horizon, LifeCalc.HORIZON_YEARS),
        fontSize = 13.sp, lineHeight = 18.sp, textAlign = TextAlign.Center,
        color = LocalContentColor.current.copy(alpha = 0.75f)
    )
    TextButton(
        enabled = !sharing,
        onClick = {
            sharing = true
            scope.launch {
                try { shareLifeImage(ctx, minutes) } finally { sharing = false }
            }
        }
    ) { Text(stringResource(R.string.onboarding_life_share), color = Color.White) }
}

/**
 * What Basta! does with the permission and the exact steps to turn it on.
 * Android shows a generic warning ("full control of your device") that scares
 * people off, so this answers it first. It must stay true: the service gets
 * events from every app (there is no packageNames in accessibility_config.xml)
 * and drops them in code, so the copy says "ignores", never "cannot see".
 */
@Composable
private fun ShieldHelp(startOpen: Boolean) {
    var open by remember(startOpen) { mutableStateOf(startOpen) }
    val ink = LocalContentColor.current
    Column(
        modifier = Modifier
            .padding(top = 18.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { open = !open }
                .heightIn(min = 52.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(if (startOpen) R.string.onboarding_p3_retry_title else R.string.onboarding_shield_help),
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
            )
            Icon(if (open) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
        }
        AnimatedVisibility(open) {
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (startOpen) HelpText(stringResource(R.string.onboarding_p3_retry_body))
                HelpTitle(stringResource(R.string.onboarding_p3_steps_title))
                listOf(
                    R.string.onboarding_p3_step_1, R.string.onboarding_p3_step_2, R.string.onboarding_p3_step_3
                ).forEachIndexed { i, res ->
                    Row {
                        Box(
                            Modifier.size(20.dp).background(Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Text("${i + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF221A44)) }
                        Spacer(Modifier.width(10.dp))
                        HelpText(stringResource(res))
                    }
                }
                HelpTitle(stringResource(R.string.onboarding_p3_trust_title))
                listOf(
                    R.string.onboarding_p3_trust_1, R.string.onboarding_p3_trust_2, R.string.onboarding_p3_trust_3
                ).forEach { res ->
                    Row {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = ShieldGreen, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        HelpText(stringResource(res))
                    }
                }
                Text(
                    stringResource(R.string.onboarding_p3_warning_note),
                    fontSize = 13.sp, lineHeight = 18.sp, color = ink.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun HelpTitle(text: String) =
    Text(text, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))

@Composable
private fun HelpText(text: String) = Text(text, style = MaterialTheme.typography.bodyMedium)
