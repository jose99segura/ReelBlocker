package app.reelblocker

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.Block
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner

import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onOpenPaywall: () -> Unit,
    onResetOnboarding: () -> Unit
) {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPro = Premium.isProLive
    var refreshKey by remember { mutableIntStateOf(0) }
    var showConfirmDisable by remember { mutableStateOf(false) }

    // Refrescar estados en cada ON_RESUME — al volver de los ajustes del
    // sistema (Accesibilidad, batería) el estado debe reflejar el cambio.
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    // Cualquier cambio en Ajustes (toggles, dev tools, preview de huevo) refresca
    // el widget para que refleje el estado al instante.
    LaunchedEffect(refreshKey) { StreakWidget.refresh(ctx) }

    val serviceEnabled = remember(refreshKey) { isAccessibilityEnabled(ctx) }
    val batteryExempt = remember(refreshKey) { isBatteryExempt(ctx) }
    val protecting = remember(refreshKey) { Streak.shouldBeProtecting(ctx) }
    val streakState = remember(refreshKey) { Streak.current(ctx) }
    val currentSpecies = remember(refreshKey) { Collection.currentSpecies(ctx) }
    val breakAvailable = remember(refreshKey) { Breaks.isAvailableToday(ctx) }
    val breakRemainingMs = remember(refreshKey) { Breaks.millisRemaining(ctx) }
    val breakPerDay = remember(refreshKey) { Breaks.perDay(ctx) }
    val breakDurationMin = remember(refreshKey) { Breaks.durationMin(ctx) }
    val breaksLeft = remember(refreshKey) { Breaks.remainingToday(ctx) }
    var showBreakDialog by remember { mutableStateOf(false) }
    var showBreakSettings by remember { mutableStateOf(false) }
    var showWidgetInfo by remember { mutableStateOf(false) }
    var showInvite by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }

    // El hero solo es accionable cuando hay un arreglo de un toque. Si lo que
    // falta es una app apagada, el usuario lo resuelve en la tarjeta de Apps
    // justo debajo, así que no lo hacemos clicable para no confundir.
    val heroClick: (() -> Unit)? = when {
        !serviceEnabled -> {
            { openAccessibilitySettings(ctx) }
        }
        !protecting -> null
        !batteryExempt -> {
            { requestBatteryExemption(ctx) }
        }
        else -> null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                windowInsets = androidx.compose.foundation.layout.WindowInsets(0)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 8.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // ===== Hero de estado: ¿estoy protegido? =====
            StatusHeroCard(
                serviceEnabled = serviceEnabled,
                protecting = protecting,
                batteryExempt = batteryExempt,
                onClick = heroClick
            )

            // ===== Apps a bloquear =====
            SectionHeader(stringResource(R.string.settings_section_apps))
            SettingsCard {
                Stats.BLOCKABLE_APPS.forEachIndexed { index, (pkg, label) ->
                    if (index > 0) RowDivider(startPadding = 72.dp)
                    AppRow(
                        pkg = pkg,
                        label = label,
                        refreshKey = refreshKey,
                        onChanged = { refreshKey++ },
                        isPro = isPro,
                        onOpenPaywall = onOpenPaywall
                    )
                }
            }

            // ===== Sistema (requisitos para que el motor funcione) =====
            SectionHeader(stringResource(R.string.settings_section_protection))
            SettingsCard {
                SettingsRow(
                    icon = Icons.Outlined.Accessibility,
                    title = stringResource(R.string.settings_row_accessibility_title),
                    subtitle = if (serviceEnabled) stringResource(R.string.settings_row_accessibility_subtitle_on)
                               else stringResource(R.string.settings_row_accessibility_subtitle_off),
                    trailing = { StatusDot(ok = serviceEnabled) },
                    onClick = {
                        openAccessibilitySettings(ctx)
                    }
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Outlined.BatteryFull,
                    title = stringResource(R.string.settings_row_battery_title),
                    subtitle = if (batteryExempt) stringResource(R.string.settings_row_battery_subtitle_on)
                               else stringResource(R.string.settings_row_battery_subtitle_off),
                    trailing = { StatusDot(ok = batteryExempt) },
                    onClick = { requestBatteryExemption(ctx) }
                )
            }

            val oem = Build.MANUFACTURER.lowercase()
            val isAggressiveOem = oem in setOf(
                "xiaomi", "redmi", "poco", "huawei", "honor", "samsung", "oppo", "vivo", "realme"
            )
            if (isAggressiveOem && !batteryExempt) {
                Text(
                    text = ctx.getString(R.string.oem_hint, Build.MANUFACTURER),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
            }

            // ===== Basta! Pro — todo lo Pro agrupado (incluido Descanso) =====
            SectionHeader(stringResource(R.string.settings_section_pro))
            if (!isPro) {
                ProUpsellCard(onClick = onOpenPaywall)
                Spacer(Modifier.height(8.dp))
                SettingsCard {
                BreakRow(
                    isPro = false,
                    breakRemainingMs = breakRemainingMs,
                    breakAvailable = breakAvailable,
                    durationMin = Breaks.DEFAULT_DURATION_MIN,
                    breaksLeft = breaksLeft,
                    perDay = Breaks.DEFAULT_PER_DAY,
                    onOpenPaywall = onOpenPaywall,
                    onStartBreak = { showBreakDialog = true },
                    onRefresh = { refreshKey++ }
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Outlined.Dashboard,
                    title = stringResource(R.string.settings_row_widget_title),
                    subtitle = stringResource(R.string.settings_row_widget_subtitle_off),
                    onClick = onOpenPaywall,
                    trailing = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Outlined.Restore,
                    title = stringResource(R.string.settings_row_restore_title),
                    subtitle = stringResource(R.string.settings_row_restore_subtitle),
                    onClick = {
                        Premium.restore(ctx)
                        Toast.makeText(ctx, ctx.getString(R.string.toast_checking_purchases), Toast.LENGTH_SHORT).show()
                    }
                )
            }
            } else {
                val purchaseMs = Premium.purchaseDateMs(ctx)
                val founder = Premium.isFounder(ctx)
                val dateStr = remember(purchaseMs) {
                    purchaseMs?.let {
                        java.time.Instant.ofEpochMilli(it)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                            .format(
                                java.time.format.DateTimeFormatter
                                    .ofLocalizedDate(java.time.format.FormatStyle.MEDIUM)
                                    .withLocale(java.util.Locale.getDefault())
                            )
                    }
                }
                val proSubtitle = when {
                    dateStr == null -> stringResource(R.string.settings_row_pro_on_subtitle_generic)
                    founder -> stringResource(R.string.settings_row_pro_on_subtitle_founder, dateStr)
                    else -> stringResource(R.string.settings_row_pro_on_subtitle, dateStr)
                }
                SettingsCard {
                    SettingsRow(
                        icon = if (founder) Icons.Outlined.Stars else Icons.Outlined.WorkspacePremium,
                        title = if (founder) stringResource(R.string.settings_row_pro_on_title_founder)
                                else stringResource(R.string.settings_row_pro_on_title),
                        subtitle = proSubtitle,
                        accent = true
                    )
                    if (founder) {
                        val shareScope = rememberCoroutineScope()
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Outlined.Share,
                            title = stringResource(R.string.settings_row_founder_share_title),
                            subtitle = stringResource(R.string.settings_row_founder_share_subtitle),
                            onClick = {
                                shareScope.launch {
                                    shareFounderImage(
                                        ctx = ctx,
                                        species = currentSpecies,
                                        level = streakState.level,
                                        sinceText = dateStr ?: "",
                                        lifetimeBlocks = Stats.lifetimeBlocks(ctx)
                                    )
                                }
                            }
                        )
                    }
                    RowDivider()
                    BreakRow(
                        isPro = true,
                        breakRemainingMs = breakRemainingMs,
                        breakAvailable = breakAvailable,
                        durationMin = breakDurationMin,
                        breaksLeft = breaksLeft,
                        perDay = breakPerDay,
                        onOpenPaywall = onOpenPaywall,
                        onStartBreak = { showBreakDialog = true },
                        onRefresh = { refreshKey++ }
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.Tune,
                        title = stringResource(R.string.break_settings_title),
                        subtitle = pluralStringResource(
                            R.plurals.break_settings_summary, breakPerDay, breakPerDay, breakDurationMin
                        ),
                        onClick = { showBreakSettings = true }
                    )
                    RowDivider()
                    SettingsRow(
                        icon = Icons.Outlined.Dashboard,
                        title = stringResource(R.string.settings_row_widget_title),
                        subtitle = stringResource(R.string.settings_row_widget_subtitle),
                        onClick = { showWidgetInfo = true }
                    )
                }
            }

            // ===== Ajustes y ayuda (fusiona Acerca de + privacidad) =====
            SectionHeader(stringResource(R.string.settings_section_about))
            Text(
                text = stringResource(R.string.about_manifesto),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(12.dp))
            val versionName = remember {
                try {
                    ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "1.0"
                } catch (_: Exception) { "1.0" }
            }
            SettingsCard {
                SettingsRow(
                    icon = Icons.Outlined.PersonAdd,
                    title = stringResource(R.string.settings_row_invite_title),
                    subtitle = stringResource(R.string.settings_row_invite_subtitle),
                    onClick = { showInvite = true },
                    accent = true
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Outlined.Feedback,
                    title = stringResource(R.string.settings_row_feedback_title),
                    subtitle = stringResource(R.string.settings_row_feedback_subtitle),
                    onClick = { showFeedback = true }
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Outlined.Info,
                    title = stringResource(R.string.settings_row_version_title),
                    subtitle = stringResource(R.string.settings_row_version_subtitle, versionName)
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Outlined.School,
                    title = stringResource(R.string.settings_row_tutorial_title),
                    subtitle = stringResource(R.string.settings_row_tutorial_subtitle),
                    onClick = onResetOnboarding
                )
                RowDivider()
                SettingsRow(
                    icon = Icons.Outlined.PrivacyTip,
                    title = stringResource(R.string.settings_row_privacy_title),
                    subtitle = stringResource(R.string.settings_row_privacy_subtitle),
                    onClick = {
                        ctx.startActivity(
                            Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://jose99segura.github.io/ReelBlocker/privacy.html"))
                        )
                    }
                )
            }
            // Promesa de privacidad comprimida en una sola línea.
            Text(
                text = stringResource(R.string.privacy_promise_compact),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )

            // Desactivar protección — acción destructiva, de baja jerarquía,
            // al final de todo para que no compita con el resto.
            Spacer(Modifier.height(8.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TextButton(onClick = { showConfirmDisable = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Block,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_row_disable_title),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // ===== Dev tools (solo builds debug) =====
            if (BuildConfig.DEBUG) {
                Spacer(Modifier.height(16.dp))
                SectionHeader("Dev tools")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DevButton("+1 día") {
                        Streak.devSetDays(ctx, streakState.count + 1)
                        refreshKey++
                    }
                    DevButton("+7 días") {
                        Streak.devSetDays(ctx, streakState.count + 7)
                        refreshKey++
                    }
                    DevButton("Forzar día 21 (graduación)") {
                        Streak.devSetDays(ctx, MascotLevel.ADULT.minDays)
                        refreshKey++
                    }
                    DevButton("Reset racha a 0") {
                        Streak.breakStreak(ctx, reason = "dev_reset")
                        refreshKey++
                    }
                    DevButton("Vaciar Pokédex") {
                        Collection.devClear(ctx)
                        refreshKey++
                    }
                    // Fake clock (AppClock): shifts the app's date, not the streak count.
                    DevButton("Fecha: ${AppClock.today()} · +1 día") {
                        AppClock.devSetOffset(ctx, AppClock.offsetDays + 1)
                        refreshKey++
                    }
                    DevButton("Fecha: saltar al 15 ene 2027 (fin Founder)") {
                        AppClock.devSetToday(ctx, java.time.LocalDate.of(2027, 1, 15))
                        refreshKey++
                    }
                    DevButton("Fecha: volver a la real") {
                        AppClock.devSetOffset(ctx, 0)
                        refreshKey++
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Debug: 5 taps abajo en una zona oculta alternan Pro debug.
            if (BuildConfig.DEBUG) {
                var debugTaps by remember { mutableIntStateOf(0) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable {
                            debugTaps++
                            if (debugTaps >= 5) {
                                val v = !Premium.isPro(ctx)
                                Premium.setProDebug(ctx, v)
                                Toast.makeText(
                                    ctx,
                                    if (v) "🔓 Pro activado (debug)" else "🔒 Pro desactivado (debug)",
                                    Toast.LENGTH_SHORT
                                ).show()
                                debugTaps = 0
                            }
                        }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showConfirmDisable) {
        ConfirmDisableDialog(
            streakCount = streakState.count,
            level = streakState.level,
            species = currentSpecies,
            onDismiss = { showConfirmDisable = false },
            onConfirmDisable = {
                // No rompemos la racha aquí. Solo abrimos los ajustes del
                // sistema; si el usuario apaga realmente el servicio, el
                // observer ON_RESUME de HomeScreen detectará la transición
                // enabled→disabled y romperá la racha entonces. Si se
                // arrepiente y vuelve sin tocar nada, la racha sigue intacta.
                showConfirmDisable = false
                openAccessibilitySettings(ctx)
            }
        )
    }

    if (showBreakDialog) {
        val breakScope = rememberCoroutineScope()
        val breakSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showBreakDialog = false },
            sheetState = breakSheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Pause,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = pluralStringResource(R.plurals.break_dialog_title, breakDurationMin, breakDurationMin),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.break_dialog_body),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        Breaks.start(ctx)
                        breakScope.launch { breakSheetState.hide() }.invokeOnCompletion {
                            if (!breakSheetState.isVisible) showBreakDialog = false
                        }
                        refreshKey++
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.break_dialog_confirm))
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        breakScope.launch { breakSheetState.hide() }.invokeOnCompletion {
                            if (!breakSheetState.isVisible) showBreakDialog = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.break_dialog_cancel))
                }
            }
        }
    }

    if (showBreakSettings) {
        BreakSettingsSheet(
            perDay = breakPerDay,
            durationMin = breakDurationMin,
            lockedUntilMs = remember(refreshKey) { Breaks.settingsLockedUntil(ctx) },
            onSave = { perDay, duration ->
                Breaks.saveSettings(ctx, perDay, duration)
                refreshKey++
                showBreakSettings = false
            },
            onDismiss = { showBreakSettings = false }
        )
    }

    if (showWidgetInfo) {
        WidgetInfoDialog(onDismiss = { showWidgetInfo = false })
    }

    if (showInvite) {
        InviteSheet(onDismiss = { showInvite = false })
    }

    if (showFeedback) {
        FeedbackSheet(onDismiss = { showFeedback = false })
    }
}

/** Tarjeta de upsell Pro destacada (cuando el usuario aún no es Pro). */
@Composable
private fun ProUpsellCard(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CardMargin)
            .clickable { onClick() },
        shape = CardShape,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.WorkspacePremium,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_row_pro_off_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(
                        if (Premium.isFounderWindow(AppClock.nowMs())) R.string.settings_row_pro_off_subtitle
                        else R.string.settings_row_pro_off_subtitle_plans
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun DevButton(label: String, onClick: () -> Unit) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

/**
 * Fila de "Descanso" (feature Pro: 1 al día de 10 min sin romper la racha).
 * Vive en la sección Pro y se reutiliza tanto en estado Pro como no-Pro
 * (con candado, que abre el paywall).
 */
@Composable
private fun BreakRow(
    isPro: Boolean,
    breakRemainingMs: Long?,
    breakAvailable: Boolean,
    durationMin: Int,
    breaksLeft: Int,
    perDay: Int,
    onOpenPaywall: () -> Unit,
    onStartBreak: () -> Unit,
    onRefresh: () -> Unit
) {
    val ctx = LocalContext.current
    val breakSubtitle = when {
        breakRemainingMs != null -> {
            val totalSecs = breakRemainingMs / 1000
            val mmss = String.format("%d:%02d", totalSecs / 60, totalSecs % 60)
            stringResource(R.string.settings_row_break_subtitle_in_use, mmss)
        }
        !breakAvailable -> stringResource(R.string.settings_row_break_subtitle_consumed)
        // Non-Pro sees the default offer, not a live count.
        !isPro || perDay == 1 -> stringResource(R.string.settings_row_break_subtitle_available_one, durationMin)
        else -> stringResource(R.string.settings_row_break_subtitle_available_many, durationMin, breaksLeft, perDay)
    }
    SettingsRow(
        icon = Icons.Outlined.Pause,
        title = stringResource(R.string.settings_row_break_title),
        subtitle = breakSubtitle,
        onClick = {
            when {
                !isPro -> onOpenPaywall()
                breakRemainingMs != null -> {
                    // En pausa → terminar.
                    Breaks.endEarly(ctx)
                    onRefresh()
                }
                breakAvailable -> onStartBreak()
                else -> { /* consumido hoy, no hacer nada */ }
            }
        },
        trailing = {
            if (!isPro) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    )
}

@Composable
private fun AppRow(
    pkg: String,
    label: String,
    refreshKey: Int,
    onChanged: () -> Unit,
    isPro: Boolean,
    onOpenPaywall: () -> Unit
) {
    val ctx = LocalContext.current
    // Variante instalada: para YouTube puede ser la oficial o un fork
    // (ReVanced/RVX/Vanced). El toggle sigue guardandose bajo el paquete
    // canonico, asi que uno solo gobierna todas las variantes.
    val variant = remember(refreshKey, pkg) { resolveInstalledVariant(ctx, pkg) }
    val installed = variant != null
    val icon = remember(refreshKey, variant) { variant?.let { loadAppIcon(ctx, it) } }
    // Apps Pro-only (Facebook) para un usuario Free: se muestran bloqueadas con
    // candado y el switch abre el paywall en vez de guardar nada.
    val locked = pkg in Stats.PRO_ONLY_APPS && !isPro
    val enabled = remember(refreshKey, pkg, isPro) { Stats.effectiveAppEnabled(ctx, pkg) }
    val isInstagram = pkg == Stats.PKG_INSTAGRAM
    // Toda app instalada y activada puede desplegar opciones avanzadas (al menos
    // el bloqueo total); Instagram añade además DM/Stories.
    val canExpand = installed && enabled
    // Every app starts collapsed; the "N options" pill makes it obvious which
    // apps have more settings and that the row unfolds.
    var expanded by remember(canExpand) { mutableStateOf(false) }
    val optionCount = if (isInstagram) 3 else 1
    // Confirmación al apagar: el usuario no debería desactivar el bloqueo
    // de una red social sin querer.
    var showDisableConfirm by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    when {
                        locked && installed -> Modifier.clickable { onOpenPaywall() }
                        canExpand -> Modifier.clickable { expanded = !expanded }
                        else -> Modifier
                    }
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIcon(icon = icon, fallbackLetter = label.first().toString(), enabled = installed)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (installed) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    if (locked) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = stringResource(R.string.ig_suboption_pro_cd),
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text(
                    text = when {
                        !installed -> stringResource(R.string.settings_app_status_not_installed)
                        locked -> stringResource(R.string.settings_app_status_pro_only, label)
                        else -> if (enabled) stringResource(
                                    when (pkg) {
                                        Stats.PKG_YOUTUBE -> R.string.settings_app_status_blocking_shorts
                                        Stats.PKG_TIKTOK -> R.string.settings_app_status_blocking_feed
                                        else -> R.string.settings_app_status_blocking
                                    }
                                )
                                else stringResource(R.string.settings_app_status_disabled)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (canExpand) {
                OptionsPill(count = optionCount, expanded = expanded, onClick = { expanded = !expanded })
                Spacer(Modifier.width(10.dp))
            }
            Switch(
                checked = enabled && installed,
                enabled = installed,
                onCheckedChange = { newValue ->
                    if (locked) {
                        onOpenPaywall()
                    } else if (newValue) {
                        // Activar es directo, no requiere advertencia.
                        Stats.setAppEnabled(ctx, pkg, true)
                        onChanged()
                    } else {
                        // Desactivar: pedir confirmación.
                        showDisableConfirm = true
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = canExpand && expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            ) {
            Column(
                modifier = Modifier.padding(start = 14.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
            ) {
                // Si el bloqueo total está activo, la app se cierra entera, así que
                // las opciones finas (DM/Historias) no tienen sentido: se ocultan.
                val wholeBlocked = isPro && Stats.isWholeAppBlocked(ctx, pkg)
                // Bloqueo total: disponible para todas las apps bloqueables.
                IgSubOption(
                    icon = Icons.Outlined.Block,
                    title = stringResource(R.string.suboption_block_whole_title),
                    description = stringResource(R.string.suboption_block_whole_description, label),
                    checked = wholeBlocked,
                    isPro = isPro,
                    onCheckedChange = {
                        Stats.setWholeAppBlocked(ctx, pkg, it)
                        onChanged()
                    },
                    onLockedClick = onOpenPaywall
                )
                // DM/Stories: solo Instagram y solo si NO está el bloqueo total.
                if (isInstagram && !wholeBlocked) {
                    IgSubOption(
                        icon = Icons.Outlined.Forum,
                        title = stringResource(R.string.ig_suboption_dm_title),
                        description = stringResource(R.string.ig_suboption_dm_description),
                        checked = isPro && Stats.isDmReelsAllowed(ctx),
                        isPro = isPro,
                        onCheckedChange = {
                            Stats.setDmReelsAllowed(ctx, it)
                            onChanged()
                        },
                        onLockedClick = onOpenPaywall
                    )
                    IgSubOption(
                        icon = Icons.Outlined.AutoStories,
                        title = stringResource(R.string.ig_suboption_stories_title),
                        description = stringResource(R.string.ig_suboption_stories_description),
                        checked = isPro && Stats.isStoriesBlocked(ctx),
                        isPro = isPro,
                        onCheckedChange = {
                            Stats.setStoriesBlocked(ctx, it)
                            onChanged()
                        },
                        onLockedClick = onOpenPaywall
                    )
                } else if (isInstagram && wholeBlocked) {
                    Text(
                        text = stringResource(R.string.suboption_whole_active_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
                    )
                }
            }
            }
        }
    }

    if (showDisableConfirm) {
        AppDisableDialog(
            appLabel = label,
            breakAvailable = isPro && Breaks.isAvailableToday(ctx) && !Breaks.isOnBreak(ctx),
            onDismiss = { showDisableConfirm = false },
            onConfirmDisable = {
                if (Streak.current(ctx).count > 0) {
                    Streak.breakStreak(ctx, reason = "app_disabled_$pkg")
                }
                Stats.setAppEnabled(ctx, pkg, false)
                onChanged()
                showDisableConfirm = false
            },
            onTakeBreak = {
                Breaks.start(ctx)
                onChanged()
                showDisableConfirm = false
            }
        )
    }
}

/** Tappable "N options ⌄" pill that unfolds an app's extra settings. */
@Composable
private fun OptionsPill(count: Int, expanded: Boolean, onClick: () -> Unit) {
    val rotation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (expanded) 180f else 0f, label = "optionsChevron"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (expanded) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = androidx.compose.ui.res.pluralStringResource(R.plurals.settings_app_options_count, count, count),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = stringResource(
                    if (expanded) R.string.settings_app_status_hide_advanced else R.string.settings_app_status_show_advanced
                ),
                modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = rotation },
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun IgSubOption(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    isPro: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onLockedClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (!isPro) Modifier.clickable { onLockedClick() } else Modifier)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isPro) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                if (!isPro) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = stringResource(R.string.ig_suboption_pro_cd),
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            enabled = isPro,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun AppIcon(icon: android.graphics.drawable.Drawable?, fallbackLetter: String, enabled: Boolean) {
    val alpha = if (enabled) 1f else 0.35f
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (icon == null) MaterialTheme.colorScheme.surfaceVariant
                else Color.Transparent
            ),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            val bitmap = remember(icon) { icon.toBitmap(96, 96).asImageBitmap() }
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp)),
                alpha = alpha
            )
        } else {
            Text(
                text = fallbackLetter,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)
            )
        }
    }
}
