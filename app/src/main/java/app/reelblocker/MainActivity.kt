package app.reelblocker

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Status bar transparente para que el gradiente del hero "fluya" desde arriba.
        WindowCompat.setDecorFitsSystemWindows(window, true)
        AppClock.load(applicationContext)
        Premium.init(applicationContext)
        Streak.migrateToV21IfNeeded(applicationContext)
        // Avance de racha en segundo plano (independiente de abrir la app).
        StreakWorker.schedule(applicationContext)
        WeeklySummaryWorker.schedule(applicationContext)
        setContent {
            ReelBlockerTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Root()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refrescar los hints de detección desde remoto (throttled internamente).
        HintConfig.maybeFetch(applicationContext)
        // Pedir permiso de notificaciones una vez (Android 13+), para poder
        // avisar si la protección deja de funcionar.
        maybeRequestNotificationPermission()
    }

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) return
        val prefs = getSharedPreferences("reelblocker_prefs", MODE_PRIVATE)
        val lastAsked = prefs.getLong("notif_perm_asked_ms", 0L)
        // Re-preguntar cada 3 días si no se ha concedido, en lugar del
        // one-shot antiguo que dejaba a HealthCheck mudo para siempre.
        if (System.currentTimeMillis() - lastAsked < 3L * 24 * 60 * 60 * 1000) return
        prefs.edit().putLong("notif_perm_asked_ms", System.currentTimeMillis()).apply()
        ActivityCompat.requestPermissions(
            this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        // Solo cerrar Billing cuando la Activity termina de verdad, no en
        // recreaciones por cambio de configuración (rotación, etc.).
        if (isFinishing) Premium.teardown()
    }
}

@Composable
private fun Root() {
    val ctx = LocalContext.current
    var onboardingDone by remember { mutableStateOf(Stats.isOnboardingDone(ctx)) }

    if (!onboardingDone) {
        val actions = remember {
            object : OnboardingActions {
                override fun openAccessibility() {
                    openAccessibilitySettings(ctx)
                }
                override fun requestBatteryExemption() {
                    requestBatteryExemption(ctx)
                }
                override fun isAccessibilityEnabled(): Boolean =
                    app.reelblocker.isAccessibilityEnabled(ctx)
                override fun isBatteryExempt(): Boolean =
                    app.reelblocker.isBatteryExempt(ctx)
            }
        }
        OnboardingScreen(
            actions = actions,
            onFinish = {
                Stats.setOnboardingDone(ctx)
                onboardingDone = true
            }
        )
    } else {
        AppRoot(onResetOnboarding = {
            Stats.setOnboardingDone(ctx, done = false)
            onboardingDone = false
        })
    }
}

@Composable
private fun ReelBlockerTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colors = if (dark) darkColorScheme() else lightColorScheme()
    // On Android 15+ the app draws behind the status bar; keep its icons
    // readable (dark icons on the light theme, light icons on the dark one).
    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = BastaTypography,
        content = content
    )
}

@Composable
private fun AppRoot(onResetOnboarding: () -> Unit) {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var currentScreen: Screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var showPaywall by remember { mutableStateOf(false) }
    var pendingGraduation by remember { mutableStateOf<MascotSpecies?>(Collection.pendingGraduation(ctx)) }
    val pendingGraduationVisible = pendingGraduation != null
    // Señal de refresco AppRoot → HomeScreen para forzar relectura en sitio
    // (sin esperar a ON_RESUME) tras consumir una graduación.
    var homeRefresh by remember { mutableIntStateOf(0) }
    // Estado de "desactivación externa" para el diálogo post-facto.
    var externalDisableInfo by remember { mutableStateOf<ExternalDisableInfo?>(null) }
    // The system killed the accessibility service (streak kept, explain the fix).
    var serviceKilledNotice by remember { mutableStateOf(false) }
    // Subida de nivel de perfil pendiente de celebrar. Se evalúa en ON_RESUME y
    // tras consumir una graduación, nunca a la vez que la ceremonia del día 21.
    var levelUp by remember { mutableStateOf<Profile.LevelUp?>(null) }
    var freezeNoticeTick by remember { mutableIntStateOf(0) }
    var welcomeCoinsTick by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    // ── Lógica de racha / protección (UNIVERSAL, no depende del tab activo) ──
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) {
                val wasProtecting = Streak.wasProtecting(ctx)
                val nowProtecting = Streak.shouldBeProtecting(ctx)
                if (wasProtecting && !nowProtecting && isServiceKilledBySystem(ctx)) {
                    // The phone killed the service; the user turned nothing off.
                    // Keep the streak and explain how to stop it happening.
                    serviceKilledNotice = true
                } else if (wasProtecting && !nowProtecting) {
                    val priorState = Streak.current(ctx)
                    val priorSpecies = Collection.currentSpecies(ctx)
                    Streak.breakStreak(ctx, reason = "strict_disabled")
                    externalDisableInfo = ExternalDisableInfo(
                        priorCount = priorState.count,
                        priorLevel = priorState.level,
                        priorSpecies = priorSpecies
                    )
                } else if (nowProtecting) {
                    Streak.tick(ctx)
                    ReviewPrompt.maybeRequest(ctx)
                }
                // The worker may have spent the freeze while the app was closed.
                if (Streak.consumeFreezeNotice(ctx)) freezeNoticeTick++
                Streak.setProtectingSeen(ctx, nowProtecting)
                pendingGraduation = Collection.pendingGraduation(ctx)
                if (pendingGraduation == null) levelUp = Profile.pendingLevelUp(ctx)
                // Pays coins for new levels; the very first call is the welcome grant.
                if (Accessories.syncLevelCoins(ctx) == Accessories.WELCOME_COINS && levelUp == null) welcomeCoinsTick++
                StreakWidget.refresh(ctx)
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    // Apertura desde el widget bloqueado (no-Pro): abrir directamente el paywall.
    LaunchedEffect(Unit) {
        val act = ctx as? Activity
        if (act?.intent?.getBooleanExtra(StreakWidget.EXTRA_OPEN_PAYWALL, false) == true) {
            act.intent.removeExtra(StreakWidget.EXTRA_OPEN_PAYWALL)
            showPaywall = true
        }
    }

    LaunchedEffect(welcomeCoinsTick) {
        if (welcomeCoinsTick == 0 || !ShopNav.ENABLED) return@LaunchedEffect
        snackbarHostState.showSnackbar(ctx.getString(R.string.shop_welcome_snackbar, Accessories.WELCOME_COINS))
    }

    LaunchedEffect(freezeNoticeTick) {
        if (freezeNoticeTick == 0) return@LaunchedEffect
        snackbarHostState.showSnackbar(ctx.getString(R.string.streak_freeze_used_snackbar))
    }

    // Subidas normales → snackbar discreto; las de rango → RankUpSheet (abajo).
    LaunchedEffect(levelUp) {
        val lu = levelUp ?: return@LaunchedEffect
        if (lu.isRankUp) return@LaunchedEffect
        Profile.markLevelSeen(ctx, lu.toLevel)
        snackbarHostState.showSnackbar(
            if (ShopNav.ENABLED) ctx.getString(
                R.string.profile_level_up_snackbar_coins,
                lu.toLevel, (lu.toLevel - lu.fromLevel) * Accessories.COINS_PER_LEVEL
            ) else ctx.getString(R.string.profile_level_up_snackbar, lu.toLevel)
        )
        levelUp = null
    }

    BackHandler(enabled = currentScreen != Screen.Home && !showPaywall) {
        currentScreen = Screen.Home
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                BottomNavBar(
                    current = currentScreen,
                    inventoryBadge = pendingGraduationVisible,
                    onSelect = { tab -> currentScreen = tab }
                )
            }
        ) { outerPadding ->
            ScreenContainer(
                current = currentScreen,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(outerPadding)
            ) { screen ->
                when (screen) {
                    is Screen.Home -> HomeScreen(
                        onOpenPaywall = { showPaywall = true },
                        onPendingGraduationChanged = { pendingGraduation = it },
                        externalRefresh = homeRefresh,
                        externalDisableInfo = externalDisableInfo,
                        onExternalDisableDismissed = { externalDisableInfo = null }
                    )
                    is Screen.Stats -> StatsScreen(
                        onOpenPaywall = { showPaywall = true }
                    )
                    is Screen.Settings -> SettingsScreen(
                        onOpenPaywall = { showPaywall = true },
                        onResetOnboarding = onResetOnboarding
                    )
                    is Screen.Inventory -> InventoryScreen(
                        onOpenPaywall = { showPaywall = true }
                    )
                }
            }
        }

        if (showPaywall) {
            PremiumPaywallScreen(
                onClose = { showPaywall = false },
                onContinueFree = { showPaywall = false },
                onPurchase = { plan ->
                    (ctx as? Activity)?.let { Premium.launchPurchase(it, plan) }
                    showPaywall = false
                },
                onRestore = {
                    Premium.restore(ctx)
                    Toast.makeText(ctx, ctx.getString(R.string.toast_checking_purchases), Toast.LENGTH_SHORT).show()
                },
                nextFreeSpecies = Collection.currentSpecies(ctx)
            )
        }

        if (ShopNav.open) {
            if (ShopNav.ENABLED) ShopScreen(onClose = { ShopNav.open = false })
        }
        WrappedNav.data?.let { data ->
            WrappedStories(data = data, onClose = { WrappedNav.data = null })
        }

        // Celebración día 21 — sustituye al GraduationDialog modal. Se renderiza
        // al nivel del AppRoot Box para cubrir el bottom nav y dar sensación
        // ceremonial. El consume del flag + posible trigger del paywall sucede
        // dentro del onContinue, no en HomeScreen.
        pendingGraduation?.let { graduated ->
            val actualDays = Streak.current(ctx).count
            val starsBefore = remember(graduated) { Collection.stars(ctx) }
            val newStars = (starsBefore[graduated] ?: 0) + 1
            val levelUpChoices = remember(graduated) { Collection.levelUpChoices(ctx, graduated) }
            GraduationCelebrationScreen(
                graduatedSpecies = graduated,
                daysReached = actualDays,
                newStars = newStars,
                levelUpChoices = levelUpChoices,
                starsAfter = starsBefore + (graduated to newStars),
                onContinue = { chosenNext ->
                    Collection.consumePendingGraduation(ctx, daysReached = actualDays, chosenNext = chosenNext)
                    pendingGraduation = null
                    // La graduación suma XP gordo: suele cruzar un nivel.
                    levelUp = Profile.pendingLevelUp(ctx)
                    // Forzar relectura del Home en sitio: el huevo nuevo entra
                    // animado y la racha baja a 0 sin esperar a un ON_RESUME.
                    homeRefresh++
                    if (Collection.pendingProUnlock(ctx)) {
                        // Consume el flag siempre para que no quede pendiente,
                        // pero el paywall solo se auto-dispara si el throttle
                        // (14 días) lo permite. El usuario sigue pudiendo
                        // abrirlo manualmente desde el chip Upgrade, Bestiario
                        // o Settings.
                        Collection.consumeProUnlock(ctx)
                        if (PaywallThrottle.shouldShow(ctx)) {
                            PaywallThrottle.markShown(ctx)
                            showPaywall = true
                        }
                    }
                }
            )
        }

        if (serviceKilledNotice && pendingGraduation == null && !showPaywall) {
            ServiceKilledDialog(
                onFixBattery = {
                    serviceKilledNotice = false
                    requestBatteryExemption(ctx)
                },
                onReactivate = {
                    serviceKilledNotice = false
                    openAccessibilitySettings(ctx)
                },
                onDismiss = { serviceKilledNotice = false }
            )
        }

        // Subida de rango: espera a que no haya ceremonia ni paywall delante.
        levelUp?.takeIf { it.isRankUp && pendingGraduation == null && !showPaywall }?.let { lu ->
            RankUpSheet(
                levelUp = lu,
                onDismiss = {
                    Profile.markLevelSeen(ctx, lu.toLevel)
                    levelUp = null
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    onOpenPaywall: () -> Unit,
    onPendingGraduationChanged: (MascotSpecies?) -> Unit,
    externalRefresh: Int = 0,
    externalDisableInfo: ExternalDisableInfo? = null,
    onExternalDisableDismissed: () -> Unit = {}
) {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Contador interno (ON_RESUME, countdown) combinado con la señal externa
    // de AppRoot (graduación consumida). Cualquiera de los dos fuerza relectura.
    var localRefresh by remember { mutableIntStateOf(0) }
    val refreshKey = localRefresh + externalRefresh
    var breakRemainingMs by remember { mutableStateOf(Breaks.millisRemaining(ctx)) }
    // La lógica de racha (wasProtecting / nowProtecting / tick / breakStreak)
    // se movió a AppRoot para que funcione en cualquier tab. Aquí solo queda
    // la UI específica de Home: countdown de descanso y refresco de widget.
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) {
                onPendingGraduationChanged(Collection.pendingGraduation(ctx))
                breakRemainingMs = Breaks.millisRemaining(ctx)
                StreakWidget.refresh(ctx)
                localRefresh++
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    // Countdown del descanso — actualiza cada segundo mientras hay pausa.
    LaunchedEffect(breakRemainingMs != null) {
        while (breakRemainingMs != null) {
            kotlinx.coroutines.delay(1000)
            val remaining = Breaks.millisRemaining(ctx)
            if (remaining == null) {
                breakRemainingMs = null
                localRefresh++  // re-leer Streak.current y forzar repaint
                break
            }
            breakRemainingMs = remaining
        }
    }

    val serviceEnabled = remember(refreshKey) { isAccessibilityEnabled(ctx) }
    val batteryExempt = remember(refreshKey) { isBatteryExempt(ctx) }
    // Modelo estricto: protegido = accesibilidad ON y todas las apps activas.
    // fullyProtected añade la exención de batería (estado "sano" del todo).
    val protecting = remember(refreshKey) { Streak.shouldBeProtecting(ctx) }
    val fullyProtected = protecting && batteryExempt
    val isPro = Premium.isProLive
    val streakState = remember(refreshKey) { Streak.current(ctx) }
    val today = remember(refreshKey) { Stats.read(ctx) }
    val totalBlocks = remember(refreshKey) { Stats.totalBlocks(ctx) }
    var showHowItWorks by remember { mutableStateOf(false) }
    var showRateCard by remember(refreshKey) { mutableStateOf(RateCard.isVisible(ctx)) }
    var showFounderCard by remember(refreshKey, isPro) { mutableStateOf(FounderCountdown.isVisible(ctx)) }
    val founderDaysLeft = remember(refreshKey) { FounderCountdown.daysLeft(AppClock.nowMs()) }
    var showFounderNotice by remember(refreshKey, isPro) { mutableStateOf(FounderCountdown.isFounderNoticeVisible(ctx)) }
    var showWrapped by remember(refreshKey) { mutableStateOf(YearWrapped.isVisible(ctx)) }
    // Opened from the "your year is ready" notification: go straight to the stories.
    LaunchedEffect(Unit) {
        val act = ctx as? Activity
        val year = YearWrapped.currentYear()
        if (act?.intent?.getBooleanExtra(Reminders.EXTRA_OPEN_WRAPPED, false) == true && year != null) {
            act.intent.removeExtra(Reminders.EXTRA_OPEN_WRAPPED)
            WrappedNav.data = WrappedData.read(ctx, year)
        }
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                refreshKey = refreshKey,
                isPro = isPro,
                onHowItWorks = { showHowItWorks = true },
                onOpenPaywall = onOpenPaywall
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
            Spacer(Modifier.height(4.dp))

            // ===== ESTADO — tarjeta tonal solo cuando NO está del todo protegido.
            // Sustituye a las dos cards rojas apiladas; comparte el lenguaje de
            // Ajustes (StatusHeroCard). Protegido del todo → nada, aire limpio.
            if (!fullyProtected) {
                val heroClick: (() -> Unit)? = when {
                    !serviceEnabled -> { { openAccessibilitySettings(ctx) } }
                    !protecting -> null            // app apagada → se arregla abajo / en Ajustes
                    else -> { { requestBatteryExemption(ctx) } }  // !batteryExempt
                }
                StatusHeroCard(
                    serviceEnabled = serviceEnabled,
                    protecting = protecting,
                    batteryExempt = batteryExempt,
                    onClick = heroClick
                )
            }
            // ExternalDisableDialog se renderiza al final de HomeScreen como
            // modal — no consume espacio aquí dentro del scroll.

            // ===== HERO — edge-to-edge para que el glow se extienda libremente =====
            StreakCard(
                refreshKey = refreshKey,
                serviceEnabled = serviceEnabled,
                breakRemainingMs = breakRemainingMs
            )

            // ===== MÉTRICAS — tarjeta premium: Récord · Hoy · Recuperado =====
            MetricsCard(
                record = streakState.record,
                today = today.total,
                totalBlocks = totalBlocks
            )

            // ===== FOUNDER COUNTDOWN — last weeks before the 2027 price change =====
            if (showFounderCard && !isPro) {
                FounderCountdownCard(
                    daysLeft = founderDaysLeft,
                    canDismiss = founderDaysLeft > FounderCountdown.ALWAYS_SHOW_DAYS,
                    onBecomeFounder = onOpenPaywall,
                    onDismiss = {
                        FounderCountdown.dismiss(ctx)
                        showFounderCard = false
                    }
                )
            }
            if (showFounderNotice && isPro) {
                FounderNoticeCard(
                    onDismiss = {
                        FounderCountdown.dismissFounderNotice(ctx)
                        showFounderNotice = false
                    }
                )
            }

            // ===== WRAPPED — year-in-review share card, December to early January =====
            val wrappedYear = YearWrapped.currentYear()
            if (showWrapped && wrappedYear != null) {
                YearWrappedCard(
                    year = wrappedYear,
                    onShare = { WrappedNav.data = WrappedData.read(ctx, wrappedYear) },
                    onDismiss = {
                        YearWrapped.dismiss(ctx)
                        showWrapped = false
                    }
                )
            }

            // ===== RATING — our own card, free of the Play review dialog's quota =====
            if (showRateCard) {
                RateAppCard(
                    onRate = {
                        RateCard.rate(ctx)
                        showRateCard = false
                    },
                    onDismiss = {
                        RateCard.dismiss(ctx)
                        showRateCard = false
                    }
                )
            }

            // ===== TIP cita =====
            TipQuote(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 4.dp)
            )

            Spacer(Modifier.height(24.dp))
        }
    }

    // El GraduationDialog antiguo se sustituye por la pantalla ceremonial
    // GraduationCelebrationScreen, renderizada al nivel del AppRoot Box
    // para cubrir el bottom nav. La detección sigue aquí (ON_RESUME →
    // onPendingGraduationChanged), pero el render y consume se mueven arriba.

    externalDisableInfo?.let { info ->
        ExternalDisableDialog(
            info = info,
            onDismiss = onExternalDisableDismissed
        )
    }

    if (showHowItWorks) {
        HowItWorksDialog(onDismiss = { showHowItWorks = false })
    }
}

/**
 * Datos capturados ANTES de romper la racha — para mostrar al usuario
 * exactamente qué perdió cuando vuelve a la app tras desactivar el servicio.
 */
internal data class ExternalDisableInfo(
    val priorCount: Int,
    val priorLevel: MascotLevel,
    val priorSpecies: MascotSpecies
)

// ===== Top bar components =====

/**
 * Home top bar. [CenterAlignedTopAppBar] gives the title only the width left after reserving
 * the WIDER side slot on both sides, so on narrow screens or with a large system font/display
 * size (common on OPPO/Realme/Xiaomi defaults) "Basta!" was squeezed and wrapped onto two lines.
 *
 * The real widths are measured with the user's font scale and locale, then the bar degrades
 * step by step until the wordmark fits on one line:
 *  1. full layout;
 *  2. the Upgrade chip collapses to its icon;
 *  3. the level chip drops its XP micro-bar;
 *  4. as a last resort the wordmark shrinks (never below [MIN_TITLE_SP]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    refreshKey: Int,
    isPro: Boolean,
    onHowItWorks: () -> Unit,
    onOpenPaywall: () -> Unit
) {
    val ctx = LocalContext.current
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val title = stringResource(R.string.home_title)
    val upgradeLabel = stringResource(R.string.chip_upgrade)
    val proLabel = stringResource(R.string.badge_pro)
    val levelLabel = remember(refreshKey) {
        ctx.getString(R.string.profile_level_chip, Profile.current(ctx).level)
    }
    val labelStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
    val titleStyle = TextStyle(
        fontSize = TITLE_SP.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.5).sp
    )

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        fun textDp(text: String, style: TextStyle) =
            with(density) { measurer.measure(text, style, maxLines = 1).size.width.toDp() }

        val titleW = textDp(title, titleStyle)
        val levelTextW = textDp(levelLabel, labelStyle.copy(letterSpacing = 0.5.sp))
        // Mirrors the paddings/sizes of ProfileLevelChip, UpgradeChip and ProBadge.
        val levelFullW = 12.dp + 10.dp + 13.dp + 5.dp + levelTextW + 7.dp + 36.dp + 10.dp
        val levelCompactW = levelFullW - 7.dp - 36.dp
        val trailingW = if (isPro) {
            10.dp + 14.dp + 4.dp + textDp(proLabel, labelStyle) + 10.dp + 12.dp
        } else {
            12.dp + 14.dp + 4.dp + textDp(upgradeLabel, labelStyle) + 12.dp + 4.dp
        }
        val actionsFullW = 48.dp + trailingW
        val actionsCompactW = 48.dp + if (isPro) trailingW else 48.dp
        // 4dp TopAppBar edge padding per side + a little breathing room around the title.
        fun titleRoom(left: Dp, right: Dp) = maxWidth - 8.dp - 16.dp - maxOf(left, right) * 2

        val compactUpgrade = titleRoom(levelFullW, actionsFullW) < titleW
        val actionsW = if (compactUpgrade) actionsCompactW else actionsFullW
        val compactLevel = titleRoom(levelFullW, actionsW) < titleW
        val levelW = if (compactLevel) levelCompactW else levelFullW
        val room = titleRoom(levelW, actionsW)
        val titleSp = if (room >= titleW) TITLE_SP
                      else (TITLE_SP * (room / titleW)).coerceAtLeast(MIN_TITLE_SP)

        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = title,
                    style = titleStyle.copy(fontSize = titleSp.sp),
                    maxLines = 1,
                    softWrap = false
                )
            },
            navigationIcon = {
                // Nivel de perfil arriba a la izquierda, junto al wordmark
                // — libera la fila que antes ocupaba sobre el hero.
                ProfileLevelChip(
                    refreshKey = refreshKey,
                    showProgressBar = !compactLevel,
                    modifier = Modifier.padding(start = 12.dp)
                )
            },
            actions = {
                // Cómo funciona — único atajo a info contextual.
                IconButton(onClick = onHowItWorks) {
                    Icon(
                        Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = stringResource(R.string.cd_how_it_works)
                    )
                }
                when {
                    isPro -> ProBadge()
                    compactUpgrade -> IconButton(onClick = onOpenPaywall) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = upgradeLabel,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    else -> UpgradeChip(onClick = onOpenPaywall)
                }
            },
            // Sin inset extra — el Scaffold padre (con bottomBar) ya
            // reserva el inset de la status bar arriba.
            windowInsets = androidx.compose.foundation.layout.WindowInsets(0)
        )
    }
}

private const val TITLE_SP = 26f
private const val MIN_TITLE_SP = 18f

@Composable
private fun ProBadge() {
    Row(
        modifier = Modifier
            .padding(end = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.WorkspacePremium,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.badge_pro),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun UpgradeChip(onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.padding(end = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.chip_upgrade),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

// ===== Metrics card =====

/**
 * Tarjeta premium de métricas: Récord · Hoy · Recuperado. Números en tamaño
 * héroe (headlineSmall) con separadores verticales finos. Sin navegación.
 */
@Composable
private fun MetricsCard(record: Int, today: Int, totalBlocks: Int) {
    SettingsCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetricColumn(
                value = if (record == 0) stringResource(R.string.metric_dash)
                        else stringResource(R.string.metric_record_days, record),
                label = stringResource(R.string.metric_record)
            )
            MetricVerticalDivider()
            MetricColumn(
                value = today.toString(),
                label = stringResource(R.string.metric_today)
            )
            MetricVerticalDivider()
            MetricColumn(
                value = formatRecoveredShort(totalBlocks),
                label = stringResource(R.string.metric_recovered)
            )
        }
    }
}

@Composable
private fun MetricColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun MetricVerticalDivider() {
    Box(
        modifier = Modifier
            .height(32.dp)
            .width(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    )
}

private fun formatRecoveredShort(blocks: Int): String {
    val totalSeconds = blocks * Stats.SECONDS_PER_BLOCK
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "—"
    }
}

// ===== External disable dialog (sigue siendo de home) =====

/**
 * Modal post-fact que aparece al volver a la app tras desactivar el servicio
 * desde fuera (ajustes del sistema). Más fuerte que el banner antiguo:
 * mascota triste, copy emocional con el coste real de la acción.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExternalDisableDialog(info: ExternalDisableInfo, onDismiss: () -> Unit) {
    val speciesName = stringResource(info.priorSpecies.displayNameRes)
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                MascotCanvas(
                    level = info.priorLevel,
                    species = info.priorSpecies,
                    animate = true,
                    sad = true,
                    modifier = Modifier.size(96.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.home_external_disable_title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = pluralStringResource(
                    R.plurals.external_disable_dialog_body,
                    info.priorCount,
                    info.priorCount,
                    speciesName
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.action_dismiss))
            }
        }
    }
}

// ===== Helpers de servicio/sistema (internal para que las usen otras pantallas) =====

/** Is Basta! switched on in the system's accessibility settings (running or not)? */
internal fun isAccessibilityRegistered(ctx: Context): Boolean {
    val expected = "${ctx.packageName}/${BlockerService::class.java.name}"
    val enabled = Settings.Secure.getString(
        ctx.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    val splitter = TextUtils.SimpleStringSplitter(':')
    splitter.setString(enabled)
    while (splitter.hasNext()) {
        if (splitter.next().equals(expected, ignoreCase = true)) return true
    }
    return false
}

/**
 * Switched on in settings but not actually running: the system or the phone's
 * battery manager killed the service. The user did not turn anything off.
 */
internal fun isServiceKilledBySystem(ctx: Context): Boolean =
    isAccessibilityRegistered(ctx) && !isAccessibilityEnabled(ctx)

internal fun isAccessibilityEnabled(ctx: Context): Boolean {
    if (!isAccessibilityRegistered(ctx)) return false
    // El registro en Ajustes no basta: el sistema puede matar el proceso del
    // servicio sin des-registrarlo. Verificamos que el servicio está realmente
    // corriendo (onServiceConnected reciente) o que la desconexión es tan breve
    // que Android aún no ha terminado de re-levantarlo.
    // Si la clave nunca se ha escrito (p.ej. primera activación, el servicio
    // aún no ha lanzado onServiceConnected), confiamos en el registro del
    // sistema y evitamos un falso negativo temporal.
    val prefs = ctx.getSharedPreferences("reelblocker_prefs", Context.MODE_PRIVATE)
    if (!prefs.contains(BlockerService.KEY_SERVICE_CONNECTED)) return true
    if (prefs.getBoolean(BlockerService.KEY_SERVICE_CONNECTED, false)) {
        // "Connected" is only written on connect/unbind, so a hard kill leaves it
        // stuck at true. A stopped heartbeat is how we tell the service is dead.
        return !HealthCheck.isServiceHeartbeatStale(ctx)
    }
    val disconnectedMs = prefs.getLong(BlockerService.KEY_SERVICE_DISCONNECTED_MS, 0L)
    if (disconnectedMs == 0L) return false
    val now = android.os.SystemClock.elapsedRealtime()
    return now - disconnectedMs < BlockerService.SERVICE_GRACE_MS
}

internal fun isBatteryExempt(ctx: Context): Boolean {
    val pm = ctx.getSystemService(Context.POWER_SERVICE) as PowerManager
    return pm.isIgnoringBatteryOptimizations(ctx.packageName)
}

/**
 * Abre Ajustes de accesibilidad. Suprime el aviso de "protección desactivada"
 * durante unos minutos: si el usuario va a Ajustes y apaga el servicio es una
 * acción deliberada, no un fallo que debamos notificar. (Para activar no pasa
 * nada: no hay onUnbind al encender.)
 */
internal fun openAccessibilitySettings(ctx: Context) {
    HealthCheck.suppressProtectionOffNotice(ctx)
    // Solo la lista general: la ficha del propio servicio
    // (ACTION_ACCESSIBILITY_DETAILS_SETTINGS) exige OPEN_ACCESSIBILITY_DETAILS_SETTINGS,
    // un permiso de sistema que una app de Play no puede tener (SecurityException).
    ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
}

@Suppress("BatteryLife")
internal fun requestBatteryExemption(ctx: Context) {
    try {
        ctx.startActivity(
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                .setData(Uri.parse("package:${ctx.packageName}"))
        )
    } catch (_: Exception) {
        ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }
}

internal fun isAppInstalled(ctx: Context, pkg: String): Boolean = try {
    ctx.packageManager.getPackageInfo(pkg, 0)
    true
} catch (_: PackageManager.NameNotFoundException) {
    false
}

/**
 * Primer paquete instalado de la familia de [pkg] (YouTube oficial o
 * cualquiera de sus forks), o null si no hay ninguno. Con esto la fila de
 * YouTube en Ajustes se muestra y coge el icono correcto aunque el usuario
 * solo tenga ReVanced instalado.
 */
internal fun resolveInstalledVariant(ctx: Context, pkg: String): String? =
    Stats.packageFamily(pkg).firstOrNull { isAppInstalled(ctx, it) }

internal fun loadAppIcon(ctx: Context, pkg: String): Drawable? = try {
    ctx.packageManager.getApplicationIcon(pkg)
} catch (_: PackageManager.NameNotFoundException) {
    null
}

@Composable
private fun BottomNavBar(
    current: Screen,
    inventoryBadge: Boolean,
    onSelect: (Screen) -> Unit
) {
    val inventoryBadgeDescription = stringResource(R.string.cd_inventory_pending_badge)
    val labelHome = stringResource(R.string.nav_home)
    val labelStats = stringResource(R.string.nav_stats)
    val labelInventory = stringResource(R.string.nav_inventory)
    val labelSettings = stringResource(R.string.nav_settings)
    NavigationBar {
        Screen.bottomTabs.forEach { tab ->
            val selected = tab == current
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    val icon = when (tab) {
                        is Screen.Home -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                        is Screen.Stats -> if (selected) Icons.AutoMirrored.Filled.ShowChart
                                        else Icons.AutoMirrored.Outlined.ShowChart
                        is Screen.Inventory -> if (selected) Icons.Filled.Pets else Icons.Outlined.Pets
                        is Screen.Settings -> if (selected) Icons.Filled.Tune else Icons.Outlined.Tune
                    }
                    if (tab is Screen.Inventory && inventoryBadge) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    modifier = Modifier.semantics {
                                        contentDescription = inventoryBadgeDescription
                                    }
                                )
                            }
                        ) {
                            Icon(icon, contentDescription = null)
                        }
                    } else {
                        Icon(icon, contentDescription = null)
                    }
                },
                label = {
                    Text(
                        text = when (tab) {
                            is Screen.Home -> labelHome
                            is Screen.Stats -> labelStats
                            is Screen.Inventory -> labelInventory
                            is Screen.Settings -> labelSettings
                        }
                    )
                },
                colors = NavigationBarItemDefaults.colors()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HowItWorksDialog(onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = stringResource(R.string.howitworks_label),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 3.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.howitworks_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )

            HowSection(
                title = stringResource(R.string.howitworks_section_what_title),
                body = stringResource(R.string.howitworks_section_what_body)
            )
            HowSection(
                title = stringResource(R.string.howitworks_section_streak_title),
                body = stringResource(R.string.howitworks_section_streak_body)
            )
            HowSection(
                title = stringResource(R.string.howitworks_section_grows_title),
                body = stringResource(R.string.howitworks_section_grows_body)
            )
            // Mini-timeline visual de la evolución.
            Spacer(Modifier.height(12.dp))
            EvolutionTimeline()

            HowSection(
                title = stringResource(R.string.howitworks_section_graduation_title),
                body = stringResource(R.string.howitworks_section_graduation_body, MascotSpecies.available().size)
            )
            HowSection(
                title = stringResource(R.string.howitworks_section_inventory_title),
                body = stringResource(R.string.howitworks_section_inventory_body)
            )
            HowSection(
                title = stringResource(R.string.howitworks_section_important_title),
                body = stringResource(R.string.howitworks_section_important_body)
            )

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.action_dismiss))
            }
        }
    }
}

/** Mini-timeline visual de la evolución — se usa dentro del HowItWorksDialog. */
@Composable
private fun EvolutionTimeline() {
    val species = Collection.currentSpecies(LocalContext.current)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        TimelineStep(level = MascotLevel.EGG, dayLabel = "0", species = species)
        TimelineStep(level = MascotLevel.CRACKING, dayLabel = "3", species = species)
        TimelineStep(level = MascotLevel.HATCHLING, dayLabel = "8", species = species)
        TimelineStep(level = MascotLevel.ADULT, dayLabel = "21", species = species, highlight = true)
    }
}

@Composable
private fun TimelineStep(
    level: MascotLevel,
    dayLabel: String,
    species: MascotSpecies,
    highlight: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        MascotCanvas(
            level = level,
            species = species,
            animate = false,
            modifier = Modifier.size(42.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Día $dayLabel",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            color = if (highlight) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HowSection(title: String, body: String) {
    Spacer(Modifier.height(16.dp))
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
