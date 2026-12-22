package app.reelblocker

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ============================================================================
// Estadísticas — cuatro pestañas. "Resumen" es gratis; "Tendencias", "Apps" y
// "Hábitos" son Pro. Un usuario Free ve esas pestañas con una vista previa
// difuminada (datos de ejemplo, nunca los suyos) y una tarjeta de desbloqueo.
// ============================================================================

enum class StatsTab(@StringRes val labelRes: Int, val proOnly: Boolean) {
    OVERVIEW(R.string.stats_tab_overview, false),
    TRENDS(R.string.stats_tab_trends, true),
    APPS(R.string.stats_tab_apps, true),
    HABITS(R.string.stats_tab_habits, true)
}

/** Instantánea de todo lo que pintan las pestañas; se recalcula en ON_RESUME. */
private class StatsData(
    val history30: List<Stats.DayCounts>,
    val lifetime: Long,
    val hourly: IntArray,
    val record: Int,
    val recordDate: String?
) {
    val sum30: Int get() = history30.sumOf { it.counts.total }
    val week: List<Stats.DayCounts> get() = history30.takeLast(7)
    val sum7: Int get() = week.sumOf { it.counts.total }
    val previous7: Int get() = history30.dropLast(7).takeLast(7).sumOf { it.counts.total }
}

@Composable
fun StatsScreen(onOpenPaywall: () -> Unit) {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPro = Premium.isProLive
    var refreshKey by remember { mutableIntStateOf(0) }

    // Blocks happen in other apps: re-read every time the user comes back.
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) refreshKey++
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val data = remember(refreshKey) {
        val streak = Streak.current(ctx)
        StatsData(
            history30 = Stats.readLastDays(ctx, 30),
            lifetime = Stats.lifetimeBlocks(ctx),
            hourly = Stats.hourlyBlocks(ctx),
            record = streak.record,
            recordDate = streak.recordDate
        )
    }
    var tab by rememberSaveable { mutableStateOf(StatsTab.OVERVIEW) }
    var showShare by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.nav_stats)) {
            // Exporting is a Pro feature.
            if (isPro) RoundIconButton(Icons.Outlined.IosShare, stringResource(R.string.stats_export_button)) {
                showShare = true
            }
        }
        Segmented(
            options = StatsTab.entries.map { stringResource(it.labelRes) },
            selected = tab.ordinal,
            modifier = Modifier.padding(horizontal = 14.dp),
            trailingIcon = { i -> Icons.Outlined.Lock.takeIf { !isPro && StatsTab.entries[i].proOnly } },
            onSelect = { tab = StatsTab.entries[it] }
        )
        Crossfade(targetState = tab, label = "statsTab", modifier = Modifier.weight(1f)) { t ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 18.dp, bottom = NavBump + 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when {
                    t == StatsTab.OVERVIEW -> OverviewTab(data, isPro, onOpenPaywall)
                    !isPro -> LockedTab(t, onOpenPaywall)
                    else -> ProTab(t, data)
                }
            }
        }
    }

    if (showShare) ShareStatsSheet(data) { showShare = false }
}

@Composable
private fun ProTab(tab: StatsTab, data: StatsData) = when (tab) {
    StatsTab.TRENDS -> TrendsTab(data)
    StatsTab.APPS -> AppsTab(data)
    else -> HabitsTab(data)
}

/** Every tab opens with its conclusion, in words; the charts below are the proof. */
@Composable
private fun Headline(value: String, caption: String) {
    Column(Modifier.padding(horizontal = 24.dp)) {
        Text(
            text = value,
            fontSize = if (value.length > 9) 40.sp else 52.sp,
            lineHeight = if (value.length > 9) 44.sp else 56.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-1.5).sp,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ===== Overview (free) =====

@Composable
private fun OverviewTab(data: StatsData, isPro: Boolean, onOpenPaywall: () -> Unit) {
    val locale = Locale.getDefault()
    val today = AppClock.today()
    var picked by remember(data) { mutableStateOf<Int?>(null) }

    Headline(
        formatRecovered(data.sum7.toLong()),
        stringResource(if (data.sum7 > 0) R.string.stats_overview_caption else R.string.stats_no_history)
    )

    StatCard {
        ColumnChart(
            values = data.week.map { it.counts.total.toFloat() },
            labels = data.week.map {
                if (it.date == today) stringResource(R.string.stats_chart_today)
                else it.date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale).uppercase(locale)
            },
            highlighted = picked ?: data.week.lastIndex,
            onPick = { picked = if (picked == it) null else it }
        )
        Caption(stringResource(R.string.stats_blocks_per_day), Modifier.padding(top = 10.dp))
    }

    // Follows the bar the user tapped; the whole week otherwise.
    val shown = picked?.let { data.week[it] }
    val counts = shown?.let { listOf(it.counts) } ?: data.week.map { it.counts }
    val total = counts.sumOf { it.total }
    if (data.sum7 > 0) StatCard {
        CardTitle(stringResource(R.string.stats_where_title))
        if (shown != null) Caption(formatDate(shown.date))
        Spacer(Modifier.height(6.dp))
        appSeries(counts).forEach { (_, name, series) ->
            val n = series.sum()
            Row(Modifier.padding(top = 10.dp, bottom = 5.dp)) {
                Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(n.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
            Track(if (total == 0) 0f else n / total.toFloat())
        }
    }

    StatCard(padding = 0.dp) {
        FactRow(Icons.Outlined.Schedule, stringResource(R.string.stats_total_time), formatRecovered(data.lifetime))
        RowDivider(startPadding = 16.dp)
        FactRow(
            Icons.Outlined.EmojiEvents,
            stringResource(R.string.stats_metric_record),
            stringResource(
                if (data.record == 1) R.string.stats_metric_record_value_singular else R.string.stats_metric_record_value_plural,
                data.record
            ),
            data.recordDate?.let { iso ->
                runCatching { LocalDate.parse(iso) }.getOrNull()
                    ?.let { stringResource(R.string.stats_metric_record_caption, formatDate(it)) }
            }
        )
    }

    if (!isPro) SettingsCard {
        SettingsRow(
            icon = Icons.Outlined.AutoAwesome,
            title = stringResource(R.string.stats_advanced_locked_title),
            subtitle = stringResource(R.string.stats_advanced_locked_body),
            accent = true,
            onClick = onOpenPaywall
        )
    }
}

@Composable
private fun FactRow(icon: ImageVector, label: String, value: String, note: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(23.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (note != null) Caption(note)
        }
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
    }
}

// ===== Trends (Pro) =====

@Composable
private fun TrendsTab(data: StatsData) {
    val change = weekChange(data.sum7, data.previous7)
    when {
        change == null -> Headline(data.sum7.toString(), stringResource(R.string.stats_trend_no_base))
        change < 0 -> Headline(signedPercent(change), stringResource(R.string.stats_trend_less))
        change > 0 -> Headline(signedPercent(change), stringResource(R.string.stats_trend_more))
        else -> Headline(signedPercent(0), stringResource(R.string.stats_trend_same))
    }

    val days = data.history30
    val average = data.sum30 / days.size.toFloat()
    var picked by remember(data) { mutableStateOf<Int?>(null) }
    StatCard {
        CardTitle(stringResource(R.string.stats_section_monthly))
        Caption(
            picked?.let { formatDate(days[it].date) + ": " + stringResource(R.string.stats_day_blocks, days[it].counts.total) }
                ?: stringResource(R.string.stats_trend_chart_caption)
        )
        Spacer(Modifier.height(16.dp))
        ThinBars(
            values = days.map { it.counts.total.toFloat() },
            height = 150.dp,
            description = stringResource(R.string.stats_section_monthly) + ": " +
                stringResource(R.string.stats_day_blocks, data.sum30),
            highlight = { i -> picked?.let { it == i } ?: (i >= days.size - 7) },
            average = average,
            onPick = { picked = if (picked == it) null else it }
        )
        AxisLabels(
            listOf(formatShort(days.first().date), formatShort(days[days.size / 2].date), stringResource(R.string.stats_chart_today))
        )
        Caption("- - " + stringResource(R.string.stats_chart_avg_legend, formatAverage(average)), Modifier.padding(top = 8.dp))
    }

    KpiRow {
        Kpi(formatRecovered(data.sum30.toLong()), stringResource(R.string.stats_kpi_time_30))
        Kpi(formatCount(data.sum30.toLong()), stringResource(R.string.stats_kpi_blocks_30))
    }
    KpiRow {
        Kpi(formatRecovered(data.lifetime), stringResource(R.string.stats_kpi_time_total))
        Kpi(formatCount(data.lifetime), stringResource(R.string.stats_kpi_blocks_total))
    }
}

// ===== Apps (Pro) =====

@Composable
private fun AppsTab(data: StatsData) {
    val ctx = LocalContext.current
    val apps = appSeries(data.history30.map { it.counts }).sortedByDescending { it.series.sum() }
    val grand = apps.sumOf { it.series.sum() }
    if (grand == 0) {
        Headline("0", stringResource(R.string.stats_apps_empty))
        return
    }
    val top = apps.first()
    Headline(top.name, stringResource(R.string.stats_apps_top, percent(top.series.sum(), grand)))

    val max = apps.maxOf { it.series.max() }.toFloat()
    apps.forEach { app ->
        val total = app.series.sum()
        StatCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = remember(app.pkg) { resolveInstalledVariant(ctx, app.pkg)?.let { loadAppIcon(ctx, it) } }
                AppIcon(icon = icon, fallbackLetter = app.name.take(1), enabled = true)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    CardTitle(app.name)
                    trendText(app.series.takeLast(7).sum(), app.series.dropLast(7).takeLast(7).sum())?.let { Caption(it) }
                }
                Column(horizontalAlignment = Alignment.End) {
                    CardTitle(formatCount(total.toLong()))
                    Caption(percent(total, grand))
                }
            }
            Spacer(Modifier.height(12.dp))
            // Same scale in every card, so a short chart really means fewer blocks.
            val appMax = app.series.max()
            ThinBars(
                values = app.series.map { it.toFloat() },
                height = (72 * appMax / max).coerceAtLeast(10f).dp,
                description = app.name + ": " + stringResource(R.string.stats_day_blocks, total),
                highlight = { false }
            )
        }
    }
    Caption(
        stringResource(R.string.stats_apps_scale_note),
        Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        TextAlign.Center
    )
}

// ===== Habits (Pro) =====

@Composable
private fun HabitsTab(data: StatsData) {
    val locale = Locale.getDefault()
    val weekday = remember(data) {
        List(7) { d ->
            data.history30.filter { it.date.dayOfWeek.value == d + 1 }.map { it.counts.total }.average().toFloat()
        }
    }
    val hourly = data.hourly
    val hourlySum = hourly.sum()
    if (hourlySum == 0) {
        Headline("--:--", stringResource(R.string.stats_habits_hour_empty))
        return
    }
    val peak = hourly.indices.maxBy { hourly[it] }
    val toughest = weekday.indices.maxBy { weekday[it] }.takeIf { weekday[it] > 0f }
    Headline(
        formatHour(peak),
        listOfNotNull(
            stringResource(R.string.stats_habits_headline),
            toughest?.let {
                stringResource(R.string.stats_habits_headline_day, DayOfWeek.of(it + 1).getDisplayName(TextStyle.FULL, locale))
            }
        ).joinToString(" ")
    )

    var picked by remember(data) { mutableStateOf<Int?>(null) }
    StatCard {
        CardTitle(stringResource(R.string.stats_habits_by_hour))
        Caption(
            picked?.let { formatHour(it) + ": " + stringResource(R.string.stats_day_blocks, hourly[it]) }
                ?: stringResource(R.string.stats_habits_by_hour_caption)
        )
        Spacer(Modifier.height(16.dp))
        ThinBars(
            values = hourly.map { it.toFloat() },
            height = 120.dp,
            description = stringResource(R.string.stats_habits_peak_hour) + ": " + formatHour(peak),
            highlight = { it == (picked ?: peak) },
            onPick = { picked = if (picked == it) null else it }
        )
        AxisLabels(listOf("00", "06", "12", "18", "23"))
    }

    StatCard {
        val night = (22..23).sumOf { hourly[it] } + (0..5).sumOf { hourly[it] }
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.NightsStay, contentDescription = null, modifier = Modifier.size(23.dp))
            Column {
                Text(
                    stringResource(R.string.stats_night_share, percent(night, hourlySum)),
                    style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold
                )
                Caption(stringResource(R.string.stats_night_hours))
            }
        }
    }

    if (toughest != null) StatCard {
        CardTitle(stringResource(R.string.stats_habits_by_weekday))
        Caption(stringResource(R.string.stats_habits_by_weekday_caption))
        Spacer(Modifier.height(14.dp))
        ColumnChart(
            values = weekday,
            labels = List(7) { DayOfWeek.of(it + 1).getDisplayName(TextStyle.NARROW, locale).uppercase(locale) },
            highlighted = toughest,
            // Averages are often under 1: rounded, the tallest bar would read "0".
            format = { if (it == 0f) "0" else formatAverage(it) }
        )
    }
}

// ===== Locked tabs (Free) =====

@Composable
private fun LockedTab(tab: StatsTab, onOpenPaywall: () -> Unit) {
    val sample = remember { sampleStatsData() }
    // blur() only exists from Android 12; below it, fade the sample more so
    // nobody reads it as their own data.
    val previewAlpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.7f else 0.15f
    Box(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(430.dp).clipToBounds()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(Alignment.Top, unbounded = true)
                    .blur(8.dp)
                    .alpha(previewAlpha)
                    .clearAndSetSemantics { },
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) { ProTab(tab, sample) }
            // Swallows touches: the preview is not interactive.
            Box(
                Modifier
                    .matchParentSize()
                    .pointerInput(Unit) { detectTapGestures { onOpenPaywall() } }
            )
        }
        LockedCard(tab, onOpenPaywall, Modifier.padding(top = 190.dp))
    }
}

@Composable
private fun LockedCard(tab: StatsTab, onUnlock: () -> Unit, modifier: Modifier) {
    val (titleRes, bodyRes) = when (tab) {
        StatsTab.TRENDS -> R.string.stats_locked_trends_title to R.string.stats_locked_trends_body
        StatsTab.APPS -> R.string.stats_locked_apps_title to R.string.stats_locked_apps_body
        else -> R.string.stats_locked_habits_title to R.string.stats_locked_habits_body
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CardMargin),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BastaChip(
                text = stringResource(R.string.badge_pro),
                icon = Icons.Outlined.Lock,
                container = MaterialTheme.colorScheme.primaryContainer,
                content = MaterialTheme.colorScheme.primary
            )
            Text(
                stringResource(titleRes),
                fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
            )
            Text(
                stringResource(bodyRes),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onUnlock,
                shape = ButtonShape,
                modifier = Modifier
                    .padding(top = 16.dp, bottom = 10.dp)
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
            ) { Text(stringResource(R.string.see_basta_pro), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            Caption(stringResource(R.string.stats_locked_free_note), align = TextAlign.Center)
        }
    }
}

/** Datos de ejemplo, deterministas, para la vista previa difuminada de Free. */
private fun sampleStatsData(): StatsData {
    val today = AppClock.today()
    val pattern = intArrayOf(
        6, 9, 4, 11, 7, 14, 12, 5, 8, 10, 6, 13, 9, 7, 4,
        8, 11, 6, 9, 12, 15, 7, 5, 8, 6, 10, 9, 4, 7, 5
    )
    val history = pattern.mapIndexed { i, t ->
        val ig = t * (4 + i % 3) / 10
        val yt = t * 3 / 10
        Stats.DayCounts(
            today.minusDays((pattern.size - 1 - i).toLong()),
            Stats.Counts(t, ig, yt, t - ig - yt)
        )
    }
    val hourly = intArrayOf(3, 1, 0, 0, 0, 0, 1, 2, 4, 3, 2, 3, 5, 4, 3, 3, 4, 6, 7, 8, 10, 12, 14, 9)
    return StatsData(history, 1240, hourly, 18, null)
}

// ===== Share =====

/** Shows the exact image that will be shared. */
@Composable
private fun ShareStatsSheet(data: StatsData, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var sharing by remember { mutableStateOf(false) }
    val species = remember { Collection.currentSpecies(ctx) }
    val level = remember { Streak.current(ctx).level }
    val preview by produceState<ImageBitmap?>(null) {
        value = withContext(Dispatchers.Default) {
            buildStatsShareBitmap(ctx, species, level, data.lifetime, data.record).asImageBitmap()
        }
    }
    BastaSheet(onDismiss) {
        SheetTitle(stringResource(R.string.stats_share_title))
        Box(Modifier.height(420.dp), contentAlignment = Alignment.Center) {
            val image = preview
            if (image == null) CircularProgressIndicator()
            else Image(image, contentDescription = null, modifier = Modifier.clip(RoundedCornerShape(26.dp)))
        }
        Spacer(Modifier.height(18.dp))
        SheetButton(
            stringResource(if (sharing) R.string.share_card_preparing else R.string.stats_export_button),
            enabled = !sharing && preview != null
        ) {
            sharing = true
            scope.launch {
                try { shareStatsImage(ctx, species, level, data.lifetime, data.record) } finally { sharing = false }
            }
        }
    }
}

// ===== Charts =====
// One hue: muted for context, primary for the bar the sentence talks about.

/** 0 → 1 the first time a chart shows, for the bars to rise. */
@Composable
private fun rememberRise(): Animatable<Float, AnimationVector1D> {
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) { rise.animateTo(1f, tween(550, easing = FastOutSlowInEasing)) }
    return rise
}

/** A few wide bars with their value on top and a label below. */
@Composable
private fun ColumnChart(
    values: List<Float>,
    labels: List<String>,
    highlighted: Int,
    format: (Float) -> String = { Math.round(it).toString() },
    onPick: ((Int) -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val max = values.max().takeIf { it > 0f } ?: 1f
    val rise = rememberRise()
    val haptics = rememberHaptics()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { i, v ->
            val on = i == highlighted
            val number = format(v)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .then(if (onPick != null) Modifier.clickable { haptics.tick(); onPick(i) } else Modifier)
                    .semantics(mergeDescendants = true) { },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Bar and number share the box, so the numbers sit on their bars.
                Box(Modifier.height(130.dp), contentAlignment = Alignment.BottomCenter) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(number, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Spacer(Modifier.height(4.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height((104 * v / max).coerceAtLeast(3f).dp)
                                .graphicsLayer {
                                    scaleY = rise.value
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                }
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(if (on) scheme.primary else palette.bar)
                        )
                    }
                }
                Text(
                    text = labels[i],
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    color = if (on) scheme.onSurface else scheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

/** Many thin bars over a baseline; [average] is a dashed line. Tapping reports the bar. */
@Composable
private fun ThinBars(
    values: List<Float>,
    height: Dp,
    description: String,
    highlight: (Int) -> Boolean,
    average: Float? = null,
    onPick: ((Int) -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val bar = palette.bar
    val max = values.max().coerceAtLeast(1f)
    val pick by rememberUpdatedState(onPick)
    val rise = rememberRise()
    val haptics = rememberHaptics()
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .semantics { contentDescription = description }
            .then(
                if (onPick == null) Modifier else Modifier.pointerInput(values.size) {
                    detectTapGestures { pos ->
                        haptics.tick()
                        pick?.invoke((pos.x / size.width * values.size).toInt().coerceIn(values.indices))
                    }
                }
            )
    ) {
        val gap = 2.dp.toPx()
        val w = (size.width - gap * (values.size - 1)) / values.size
        val r = CornerRadius(minOf(3.dp.toPx(), w / 2))
        values.forEachIndexed { i, v ->
            val h = (size.height * v / max * rise.value).coerceAtLeast(2.dp.toPx())
            val rect = Rect(Offset(i * (w + gap), size.height - h), Size(w, h))
            drawPath(
                Path().apply { addRoundRect(RoundRect(rect, topLeft = r, topRight = r)) },
                if (highlight(i)) scheme.primary else bar
            )
        }
        drawLine(scheme.outlineVariant, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
        if (average != null && average > 0f) {
            val y = size.height * (1 - average / max)
            drawLine(
                scheme.onSurfaceVariant, Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
            )
        }
    }
}

// ===== Shared pieces =====

@Composable
private fun StatCard(padding: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CardMargin),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
private fun KpiRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CardMargin)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun RowScope.Kpi(value: String, label: String) {
    Surface(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp, maxLines = 1)
            Caption(label)
        }
    }
}

@Composable
private fun CardTitle(text: String) {
    Text(text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
}

@Composable
private fun Caption(text: String, modifier: Modifier = Modifier, align: TextAlign? = null) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = align,
        modifier = modifier
    )
}

@Composable
private fun AxisLabels(labels: List<String>) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        labels.forEach { Caption(it) }
    }
}

private class AppSeries(val pkg: String, val name: String, val series: List<Int>) {
    operator fun component1() = pkg
    operator fun component2() = name
    operator fun component3() = series
}

/** Facebook is Pro-only: without blocks it is left out instead of an empty row. */
@Composable
private fun appSeries(days: List<Stats.Counts>): List<AppSeries> = listOf(
    AppSeries(Stats.PKG_INSTAGRAM, stringResource(R.string.stats_distribution_instagram), days.map { it.instagram }),
    AppSeries(Stats.PKG_YOUTUBE, stringResource(R.string.stats_distribution_youtube), days.map { it.youtube }),
    AppSeries(Stats.PKG_TIKTOK, stringResource(R.string.stats_distribution_tiktok), days.map { it.tiktok }),
    AppSeries(Stats.PKG_FACEBOOK, stringResource(R.string.stats_distribution_facebook), days.map { it.facebook })
).filter { it.pkg != Stats.PKG_FACEBOOK || it.series.sum() > 0 }

// ===== Formatting =====

/** Percentage change against the previous week; null without a week to compare with. */
internal fun weekChange(current: Int, previous: Int): Int? =
    if (previous <= 0) null else Math.round((current - previous) * 100f / previous)

@Composable
private fun trendText(current: Int, previous: Int): String? {
    val pct = weekChange(current, previous) ?: return null
    return when {
        pct > 0 -> stringResource(R.string.stats_app_trend_more, percentText(pct))
        pct < 0 -> stringResource(R.string.stats_app_trend_less, percentText(-pct))
        else -> stringResource(R.string.stats_trend_flat)
    }
}

/** "18 %" or "18%", as the language writes it. */
private fun percentText(value: Int): String = NumberFormat.getPercentInstance(Locale.getDefault()).format(value / 100.0)

private fun signedPercent(value: Int): String =
    (if (value < 0) "\u2212" else if (value > 0) "+" else "") + percentText(kotlin.math.abs(value))

private fun percent(part: Int, whole: Int): String =
    percentText(if (whole <= 0) 0 else Math.round(part * 100f / whole))

private fun formatCount(value: Long): String = NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)

private fun formatAverage(value: Float): String =
    if (value < 10f) String.format(Locale.getDefault(), "%.1f", value)
    else Math.round(value).toString()

private fun formatHour(hour: Int): String = String.format(Locale.getDefault(), "%02d:00", hour)

/** Time given back by [blocks], as "46 min" or "4 h 10 min". */
internal fun formatRecovered(blocks: Long): String {
    val minutes = blocks * Stats.SECONDS_PER_BLOCK / 60
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0L -> "$m min"
        // From 100 hours the minutes are noise and do not fit.
        m == 0L || h >= 100 -> "$h h"
        else -> "$h h $m min"
    }
}

private fun formatDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault()))

private fun formatShort(date: LocalDate): String {
    val locale = Locale.getDefault()
    return date.format(
        DateTimeFormatter.ofPattern(android.text.format.DateFormat.getBestDateTimePattern(locale, "dMMM"), locale)
    )
}
