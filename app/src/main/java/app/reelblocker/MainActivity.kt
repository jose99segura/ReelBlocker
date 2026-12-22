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
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15 forces edge to edge; doing it everywhere makes older
        // versions look the same instead of showing a coloured status bar.
        enableEdgeToEdge()
        AppClock.load(applicationContext)
        Premium.init(applicationContext)
        Social.init(applicationContext)
        // Invite link (https://bastareels.com/g/<code>). Not on a recreation,
        // which would reopen a sheet the user already dealt with.
        if (savedInstanceState == null) {
            InviteCode.fromUrl(intent?.dataString)?.let { Social.setPendingCode(it) }
        }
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
        // Not over the tutorial: it would cover its very first screen.
        if (!Stats.isOnboardingDone(this)) return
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
                // A new install has nothing to catch up on.
                WhatsNew.markSeen(ctx)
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
    val colors = if (dark) BastaDarkColors else BastaLightColors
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
    // Saved, so rotating, folding or a theme change keeps the user where they were.
    var currentScreen: Screen by rememberSaveable(stateSaver = Screen.Saver) { mutableStateOf<Screen>(Screen.Home) }
    var showPaywall by rememberSaveable { mutableStateOf(false) }
    var pendingGraduation by remember { mutableStateOf<MascotSpecies?>(Collection.pendingGraduation(ctx)) }
    val pendingGraduationVisible = pendingGraduation != null
    // Señal de refresco AppRoot → HomeScreen para forzar relectura en sitio
    // (sin esperar a ON_RESUME) tras consumir una graduación.
    var homeRefresh by remember { mutableIntStateOf(0) }
    // Bumped after the daily tick so the creature in the bottom bar is current.
    var navRefresh by remember { mutableIntStateOf(0) }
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
    val socialScope = rememberCoroutineScope()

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
                navRefresh++
                pendingGraduation = Collection.pendingGraduation(ctx)
                if (pendingGraduation == null) levelUp = Profile.pendingLevelUp(ctx)
                // Pays coins for new levels; the very first call is the welcome grant.
                if (Accessories.syncLevelCoins(ctx) == Accessories.WELCOME_COINS && levelUp == null) welcomeCoinsTick++
                StreakWidget.refresh(ctx)
                // After the tick above, so friends see today's real state.
                socialScope.launch { Social.sync(ctx) }
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    // Opened from an invite link, now or before signing in.
    LaunchedEffect(Unit) {
        Social.pendingCode()?.let { SocialNav.open(SocialNav.Route.Join(it)) }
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

    LaunchedEffect(Unit) {
        val level = Streak.current(ctx).level
        Sprites.prime(
            ctx,
            listOf(Collection.currentSpecies(ctx).spriteRes(level)) +
                (if (Social.available) MascotSpecies.forRooms() else MascotSpecies.available()).map { it.spriteRes(MascotLevel.ADULT) }
        )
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
                    species = remember(navRefresh, homeRefresh, currentScreen) { Collection.currentSpecies(ctx) },
                    streak = remember(navRefresh, homeRefresh, currentScreen) { Streak.current(ctx) },
                    roomsBadge = Social.rooms.values.any { it.needsNextEgg || Social.pendingGraduation(ctx, it) != null },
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
                    // Inner Scaffolds would add the system bars a second time.
                    .consumeWindowInsets(outerPadding)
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
                    is Screen.Rooms -> RoomsScreen(onOpenPaywall = { showPaywall = true })
                    is Screen.Settings -> SettingsScreen(
                        onOpenPaywall = { showPaywall = true },
                        onResetOnboarding = onResetOnboarding
                    )
                    is Screen.Inventory -> InventoryScreen()
                }
            }
        }

        Overlay(BestiaryNav.open, onBack = { BestiaryNav.open = null }) {
            BeastScreen(
                it,
                onOpenPaywall = { showPaywall = true },
                onOpenRooms = {
                    BestiaryNav.open = null
                    currentScreen = Screen.Rooms
                }
            )
        }

        var newsPending by remember { mutableStateOf(WhatsNew.shouldShow(ctx)) }
        val closeNews = {
            WhatsNew.markSeen(ctx)
            newsPending = false
            WhatsNew.open = false
        }
        Overlay(Unit.takeIf { newsPending || WhatsNew.open }, onBack = closeNews) { WhatsNewScreen(onClose = closeNews) }

        SocialHost(onOpenPaywall = { showPaywall = true })

        Overlay(Unit.takeIf { showPaywall }, onBack = { showPaywall = false }) {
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
    val monthBlocks = remember(refreshKey) {
        Stats.readLastDays(ctx, AppClock.today().dayOfMonth).sumOf { it.counts.total }
    }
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
                protected = protecting,
                onOpenPaywall = onOpenPaywall
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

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

            WeekCard(refreshKey)

            // ===== NEST — summary of the rooms with friends, if any =====
            SocialHomeCard()

            MetricsCard(
                record = streakState.record,
                today = today.total,
                monthBlocks = monthBlocks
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

            Spacer(Modifier.height(NavBump))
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

/** Level on the left, protection state on the right. No title: the creature is the title. */
@Composable
private fun HomeTopBar(
    refreshKey: Int,
    isPro: Boolean,
    protected: Boolean,
    onOpenPaywall: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(horizontal = CardMargin),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileLevelChip(refreshKey = refreshKey, showProgressBar = false)
        Spacer(Modifier.weight(1f))
        if (!isPro) BastaChip(
            text = stringResource(R.string.badge_pro),
            icon = Icons.Filled.AutoAwesome,
            container = MaterialTheme.colorScheme.primaryContainer,
            content = MaterialTheme.colorScheme.primary,
            onClick = onOpenPaywall
        )
        if (protected) BastaChip(
            text = stringResource(R.string.home_chip_protected),
            icon = Icons.Outlined.VerifiedUser,
            container = palette.okContainer,
            content = palette.ok
        )
    }
}

// ===== Metrics card =====

/** Three figures under the hero: today, this month, best streak. */
@Composable
private fun MetricsCard(record: Int, today: Int, monthBlocks: Int) {
    SettingsCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetricColumn(today.toString(), stringResource(R.string.home_metric_today))
            MetricVerticalDivider()
            MetricColumn(formatRecovered(monthBlocks.toLong()), stringResource(R.string.home_metric_month))
            MetricVerticalDivider()
            MetricColumn(
                value = if (record == 0) stringResource(R.string.metric_dash)
                        else stringResource(R.string.metric_record_days, record),
                label = stringResource(R.string.home_metric_record)
            )
        }
    }
}

@Composable
private fun RowScope.MetricColumn(value: String, label: String) {
    Column(
        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun MetricVerticalDivider() {
    Box(
        modifier = Modifier
            .height(38.dp)
            .width(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

/** Monday to Sunday of this week: a tick on each protected day, a ring on today. */
@Composable
private fun WeekCard(refreshKey: Int) {
    val ctx = LocalContext.current
    val today = AppClock.today()
    val days = remember(refreshKey, today) {
        streakWeek(today, Streak.lastValidDate(ctx), Streak.current(ctx).count)
    }
    val locale = java.util.Locale.getDefault()
    val scheme = MaterialTheme.colorScheme
    SettingsCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEach { (date, done) ->
                val state = stringResource(if (done) R.string.home_day_protected else R.string.home_day_empty)
                val name = date.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, locale)
                Column(
                    modifier = Modifier.clearAndSetSemantics { contentDescription = "$name: $state" },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = date.dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, locale).uppercase(locale),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (done) palette.okContainer else scheme.surfaceVariant)
                            .then(if (date == today) Modifier.border(2.dp, scheme.primary, CircleShape) else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) Icon(
                            Icons.Outlined.Check, contentDescription = null,
                            tint = palette.ok, modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * The week of [today] with whether each day belongs to the current streak: the
 * [count] days that end on [lastValid].
 */
internal fun streakWeek(
    today: java.time.LocalDate,
    lastValid: java.time.LocalDate?,
    count: Int
): List<Pair<java.time.LocalDate, Boolean>> {
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    return (0L..6L).map { i ->
        val d = monday.plusDays(i)
        d to (lastValid != null && !d.isAfter(lastValid) && d.isAfter(lastValid.minusDays(count.toLong())))
    }
}

// ===== External disable dialog (sigue siendo de home) =====

/**
 * Modal post-fact que aparece al volver a la app tras desactivar el servicio
 * desde fuera (ajustes del sistema). Más fuerte que el banner antiguo:
 * mascota triste, copy emocional con el coste real de la acción.
 */
@Composable
private fun ExternalDisableDialog(info: ExternalDisableInfo, onDismiss: () -> Unit) = BastaSheet(onDismiss) { close ->
    SheetCreature(info.priorLevel, info.priorSpecies, sad = true)
    SheetTitle(
        stringResource(R.string.home_external_disable_title),
        pluralStringResource(
            R.plurals.external_disable_dialog_body, info.priorCount, info.priorCount,
            stringResource(info.priorSpecies.displayNameRes)
        )
    )
    SheetButton(stringResource(R.string.action_dismiss), onClick = close)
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

