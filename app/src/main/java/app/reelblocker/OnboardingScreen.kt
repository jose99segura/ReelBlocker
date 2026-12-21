package app.reelblocker

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.launch

interface OnboardingActions {
    fun openAccessibility()
    fun requestBatteryExemption()
    fun isAccessibilityEnabled(): Boolean
    fun isBatteryExempt(): Boolean
}

/**
 * Una página del onboarding. Tres tipos via campos opcionales:
 *  - StatPage: si bigNumber != null → muestra dato grande + frase debajo.
 *  - WordmarkPage: si isWordmark == true → muestra "Basta!" gigante.
 *  - ActionPage: si statusContent != null → CTA + estado del permiso.
 *  - Plain: solo title + body (no usado actualmente).
 */
private data class OnboardingPage(
    val title: String,
    val body: String,
    val bigNumber: String? = null,
    val bigNumberLabel: String? = null,
    val source: String? = null,
    val isWordmark: Boolean = false,
    val statusContent: (@Composable (OnboardingActions, Boolean) -> Unit)? = null,
    val isGranted: ((OnboardingActions) -> Boolean)? = null,
    /** Contenido visual custom que se renderiza ENTRE el título y el body. */
    val customContent: (@Composable () -> Unit)? = null
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    actions: OnboardingActions,
    onFinish: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshKey by remember { mutableIntStateOf(0) }
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val accessibilityOn = remember(refreshKey) { actions.isAccessibilityEnabled() }
    // Se marca al pulsar el CTA de accesibilidad: si el usuario vuelve sin
    // activarlo, la página cambia a un segundo intento con más ayuda en vez de
    // enseñarle el mismo muro.
    var accessibilityAttempted by remember { mutableStateOf(false) }
    val batteryOk = remember(refreshKey) { actions.isBatteryExempt() }

    val p3Granted = stringResource(R.string.onboarding_p3_granted)
    val p3Cta = stringResource(R.string.onboarding_p3_cta)
    val p4Granted = stringResource(R.string.onboarding_p4_granted)
    val p4Cta = stringResource(R.string.onboarding_p4_cta)
    val pages = listOf(
        OnboardingPage(
            title = stringResource(R.string.onboarding_p1_title),
            body = stringResource(R.string.onboarding_p1_body),
            isWordmark = true
        ),
        OnboardingPage(
            title = stringResource(R.string.onboarding_life_title),
            // The privacy line lives inside LifeCalculator, above the chips.
            body = "",
            customContent = { LifeCalculator() }
        ),
        OnboardingPage(
            title = stringResource(R.string.onboarding_p2_title),
            body = stringResource(R.string.onboarding_p2_body, MascotSpecies.available().size),
            customContent = { MascotIntroVisual() }
        ),
        OnboardingPage(
            title = stringResource(R.string.onboarding_p3_title),
            body = stringResource(R.string.onboarding_p3_body),
            customContent = { AccessibilityTrustCard() },
            statusContent = { acts, granted ->
                when {
                    granted -> GrantedBadge(p3Granted)
                    accessibilityAttempted -> AccessibilityRetry(
                        onRetry = { acts.openAccessibility() }
                    )
                    else -> Button(onClick = {
                        accessibilityAttempted = true
                        acts.openAccessibility()
                    }) {
                        Text(p3Cta)
                    }
                }
            },
            isGranted = { it.isAccessibilityEnabled() }
        ),
        OnboardingPage(
            title = stringResource(R.string.onboarding_p4_title),
            body = stringResource(R.string.onboarding_p4_body),
            statusContent = { acts, granted ->
                if (granted) GrantedBadge(p4Granted)
                else Button(onClick = { acts.requestBatteryExemption() }) {
                    Text(p4Cta)
                }
            },
            isGranted = { it.isBatteryExempt() }
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex

    LaunchedEffect(accessibilityOn, batteryOk) {
        val current = pages.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
        val granted = current.isGranted?.invoke(actions) == true
        if (granted && pagerState.currentPage < pages.lastIndex) {
            pagerState.animateScrollToPage(pagerState.currentPage + 1)
        }
    }

    // systemBarsPadding: on Android 15+ the content runs edge to edge, and
    // without it "Skip" sat under the status bar where taps don't reach it.
    Column(modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onFinish) { Text(stringResource(R.string.onboarding_skip)) }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { pageIndex ->
            val page = pages[pageIndex]
            val granted = page.isGranted?.invoke(actions) == true

            // Animaciones de entrada — solo wordmark (página 1). Cada elemento
            // sube de 0.88 a 1.0 en escala + fade-in, en cascada: icono → título
            // → tagline. En las demás páginas todos los Animatable se quedan
            // en 1f y no afectan al render.
            val iconScale = remember { Animatable(if (page.isWordmark) 0.88f else 1f) }
            val iconAlpha = remember { Animatable(if (page.isWordmark) 0f else 1f) }
            val titleScale = remember { Animatable(if (page.isWordmark) 0.92f else 1f) }
            val titleAlpha = remember { Animatable(if (page.isWordmark) 0f else 1f) }
            val taglineAlpha = remember { Animatable(if (page.isWordmark) 0f else 1f) }
            LaunchedEffect(pageIndex) {
                if (page.isWordmark) {
                    iconScale.snapTo(0.88f); iconAlpha.snapTo(0f)
                    titleScale.snapTo(0.92f); titleAlpha.snapTo(0f)
                    taglineAlpha.snapTo(0f)
                    scope.launch {
                        iconAlpha.animateTo(1f, tween(500))
                    }
                    scope.launch {
                        iconScale.animateTo(1f, tween(600, easing = EaseOutCubic))
                    }
                    kotlinx.coroutines.delay(180)
                    scope.launch { titleAlpha.animateTo(1f, tween(500)) }
                    scope.launch { titleScale.animateTo(1f, tween(550, easing = EaseOutCubic)) }
                    kotlinx.coroutines.delay(260)
                    taglineAlpha.animateTo(1f, tween(500))
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // Centrado vertical mientras cabe; con scroll cuando no (la página
            // del permiso es más alta que las demás en pantallas pequeñas).
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (page.isWordmark) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            alpha = iconAlpha.value
                            scaleX = iconScale.value
                            scaleY = iconScale.value
                        }
                    ) {
                        BastaIconBadge(size = 96.dp)
                    }
                    Spacer(Modifier.height(24.dp))
                }

                Text(
                    text = page.title,
                    fontSize = if (page.isWordmark) 80.sp else 22.sp,
                    fontWeight = if (page.isWordmark) FontWeight.Black else FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = if (page.isWordmark) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                    lineHeight = if (page.isWordmark) 80.sp else androidx.compose.ui.unit.TextUnit.Unspecified,
                    modifier = if (page.isWordmark) Modifier.graphicsLayer {
                        alpha = titleAlpha.value
                        scaleX = titleScale.value
                        scaleY = titleScale.value
                    } else Modifier
                )

                if (page.isWordmark) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.app_tagline),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                        modifier = Modifier.graphicsLayer { alpha = taglineAlpha.value }
                    )
                    Spacer(Modifier.height(28.dp))
                } else {
                    Spacer(Modifier.height(16.dp))
                }

                if (page.customContent != null) {
                    page.customContent.invoke()
                    Spacer(Modifier.height(20.dp))
                }

                Text(
                    text = if (page.isWordmark) highlightStats(page.body) else buildAnnotatedString { append(page.body) },
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (page.source != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.onboarding_source_prefix, page.source),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }

                if (page.statusContent != null) {
                    Spacer(Modifier.height(24.dp))
                    @Suppress("UNUSED_EXPRESSION") refreshKey
                    page.statusContent.invoke(actions, granted)
                }
            }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            pages.indices.forEach { i ->
                val selected = i == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (selected) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        )
                )
            }
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (isLast) onFinish()
                else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }
        ) {
            Text(if (isLast) stringResource(R.string.onboarding_start) else stringResource(R.string.onboarding_next))
        }
    }
}

/**
 * Life calculator: pick daily short-video time → "X years of your life at this
 * pace" → share card. The answer is saved locally (never leaves the phone).
 */
@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun LifeCalculator() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var minutes by remember { mutableStateOf(LifeCalc.saved(ctx)) }
    var sharing by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.onboarding_life_body),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LifeCalc.MINUTE_OPTIONS.forEachIndexed { i, option ->
                val label = when {
                    i == LifeCalc.MINUTE_OPTIONS.lastIndex -> stringResource(R.string.onboarding_life_option_max, option / 60)
                    option < 60 -> stringResource(R.string.onboarding_life_option_min, option)
                    else -> stringResource(R.string.onboarding_life_option_hours, option / 60)
                }
                androidx.compose.material3.FilterChip(
                    selected = minutes == option,
                    onClick = {
                        minutes = option
                        LifeCalc.save(ctx, option)
                    },
                    label = { Text(label) }
                )
            }
        }

        val m = minutes
        if (m != null) {
            val years = LifeCalc.yearsLost(m)
            Spacer(Modifier.height(24.dp))
            Text(
                text = androidx.compose.ui.res.pluralStringResource(R.plurals.onboarding_life_result, years, years),
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.onboarding_life_result_caption, LifeCalc.HORIZON_YEARS),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.onboarding_life_promise),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                enabled = !sharing,
                onClick = {
                    sharing = true
                    scope.launch {
                        try { shareLifeImage(ctx, m) } finally { sharing = false }
                    }
                }
            ) {
                Text(stringResource(R.string.onboarding_life_share))
            }
        }
    }
}

/**
 * Visual de presentación de la mascota: huevo grande arriba + fila pequeña
 * de evoluciones con flechas, para que el usuario vea de un vistazo que
 * hay progresión.
 */
@Composable
private fun MascotIntroVisual() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Huevo principal — animado (respiración).
        MascotCanvas(
            level = MascotLevel.EGG,
            animate = true,
            modifier = Modifier.size(140.dp)
        )
        Spacer(Modifier.height(16.dp))

        // Previsualización de evolución: huevo → se agrieta → cría → adulto.
        // Termina en ADULT que es el punto de graduación (día 21, donde se crea el hábito).
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            EvolutionPreview(level = MascotLevel.EGG)
            EvolutionArrow()
            EvolutionPreview(level = MascotLevel.CRACKING)
            EvolutionArrow()
            EvolutionPreview(level = MascotLevel.HATCHLING)
            EvolutionArrow()
            EvolutionPreview(level = MascotLevel.ADULT)
        }
    }
}

@Composable
private fun EvolutionPreview(level: MascotLevel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        MascotCanvas(
            level = level,
            animate = false,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = when (level) {
                MascotLevel.EGG -> stringResource(R.string.onboarding_day_label, MascotLevel.EGG.minDays)
                MascotLevel.CRACKING -> stringResource(R.string.onboarding_day_label, MascotLevel.CRACKING.minDays)
                MascotLevel.HATCHLING -> stringResource(R.string.onboarding_day_label, MascotLevel.HATCHLING.minDays)
                MascotLevel.ADULT -> stringResource(R.string.onboarding_day_label, MascotLevel.ADULT.minDays)
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EvolutionArrow() {
    Text(
        text = "→",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    )
}

@Composable
private fun BastaIconBadge(size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.22f))
            .background(Color(0xFF1A1A2E)),
        contentAlignment = Alignment.Center
    ) {
        // Mismo diseno que ic_launcher_foreground.xml: "!" blanco con
        // punto rojo. Viewport 108x108 escalado al tamano del badge.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = this.size.width // asumimos cuadrado
            fun u(v: Float) = v / 108f * s

            // Barra vertical del "!"
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(u(47f), u(24f)),
                size = Size(u(14f), u(38f)),
                cornerRadius = CornerRadius(u(2.5f), u(2.5f))
            )
            // Punto del "!": circulo rojo limpio
            drawCircle(
                color = Color(0xFFDC2626),
                radius = u(7f),
                center = Offset(u(54f), u(73f))
            )
        }
    }
}

/** Resalta digitos + "min" en rojo para impacto visual. */
private fun highlightStats(text: String): AnnotatedString {
    val regex = Regex("""\d+\s*min(?:/dia)?""")
    return androidx.compose.ui.text.buildAnnotatedString {
        var lastEnd = 0
        regex.findAll(text).forEach { match ->
            append(text.substring(lastEnd, match.range.first))
            withStyle(
                SpanStyle(
                    color = Color(0xFFDC2626),
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(match.value)
            }
            lastEnd = match.range.last + 1
        }
        append(text.substring(lastEnd))
    }
}

/**
 * Bloque de confianza + pasos de la página del permiso. Android enseña un
 * aviso genérico ("control total del dispositivo") que asusta; aquí se
 * adelanta con lo que Basta! hace y no hace, y con los pasos exactos.
 * Todo debe seguir siendo cierto: el servicio recibe eventos de todas las
 * apps (no hay packageNames en accessibility_config.xml) y los descarta en
 * código, por eso el texto dice "ignora", no "no puede ver".
 */
@Composable
private fun AccessibilityTrustCard() {
    val green = if (isSystemInDarkTheme()) Color(0xFF66BB6A) else Color(0xFF2E7D32)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.onboarding_p3_trust_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        listOf(
            R.string.onboarding_p3_trust_1,
            R.string.onboarding_p3_trust_2,
            R.string.onboarding_p3_trust_3
        ).forEach { res ->
            Row(modifier = Modifier.padding(vertical = 3.dp)) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = green,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = stringResource(res),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_p3_warning_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )

        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.onboarding_p3_steps_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        listOf(
            R.string.onboarding_p3_step_1,
            R.string.onboarding_p3_step_2,
            R.string.onboarding_p3_step_3
        ).forEachIndexed { i, res ->
            Row(modifier = Modifier.padding(vertical = 3.dp)) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${i + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(Modifier.size(10.dp))
                Text(
                    text = stringResource(res),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Segundo intento: el usuario fue a Ajustes y volvió sin activar el servicio.
 * Tono cálido y la pista de dónde suele esconderse según el fabricante.
 */
@Composable
private fun AccessibilityRetry(onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.onboarding_p3_retry_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.onboarding_p3_retry_body),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(stringResource(R.string.onboarding_p3_retry_cta))
        }
    }
}

@Composable
private fun GrantedBadge(text: String) {
    // Verde "concedido": Material 3 no define un color de éxito, así que es un
    // verde propio, aclarado en dark para que el texto mantenga contraste.
    val green = if (isSystemInDarkTheme()) Color(0xFF66BB6A) else Color(0xFF2E7D32)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(green)
        )
        Spacer(Modifier.size(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = green
        )
    }
}
