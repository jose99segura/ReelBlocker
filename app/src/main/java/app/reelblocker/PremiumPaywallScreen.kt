package app.reelblocker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Full-screen Pro paywall.
 *
 * During the Founder window (until [Premium.FOUNDER_CUTOFF_MS]) there is one
 * offer: Pro forever at the Founder price, plus a banner announcing the
 * subscription prices that apply from the cutoff. From the cutoff the user
 * picks the yearly (preselected) or monthly subscription; there is no
 * lifetime plan. Prices come from Play via RevenueCat
 * ([Premium.priceLabel], [Premium.annualPriceLabel], [Premium.monthlyPriceLabel])
 * with constant fallbacks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PremiumPaywallScreen(
    onClose: () -> Unit,
    onContinueFree: () -> Unit,
    onPurchase: (Premium.Plan) -> Unit,
    onRestore: () -> Unit,
    nextFreeSpecies: MascotSpecies? = null
) {
    BackHandler { onClose() }
    val haptic = LocalHapticFeedback.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // Fallback: si no se pasó la especie, leer la actual desde Collection.
    val freeSpecies = nextFreeSpecies ?: Collection.currentSpecies(ctx)
    // 3.0 sells only the Founder purchase; the plan picker returns in 3.1.
    val inFounderWindow = true
    val showFounderBanner = Premium.isFounderWindow(System.currentTimeMillis())
    val founderPrice = Premium.priceLabel ?: Premium.FOUNDER_PRICE
    val annualPrice = Premium.annualPriceLabel ?: Premium.ANNUAL_PRICE
    val monthlyPrice = Premium.monthlyPriceLabel ?: Premium.MONTHLY_PRICE
    // Yearly is preselected after the cutoff; before it, only the Founder offer exists.
    var selectedPlan by remember {
        mutableStateOf(if (inFounderWindow) Premium.Plan.FOUNDER else Premium.Plan.ANNUAL)
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_paywall_close)
                    )
                }
            }
        },
        bottomBar = {
            StickyCta(
                price = when (selectedPlan) {
                    Premium.Plan.ANNUAL -> stringResource(R.string.price_per_year, annualPrice)
                    Premium.Plan.MONTHLY -> stringResource(R.string.price_per_month, monthlyPrice)
                    Premium.Plan.FOUNDER -> founderPrice
                },
                caption = stringResource(
                    when (selectedPlan) {
                        Premium.Plan.ANNUAL -> R.string.paywall_annual_terms
                        Premium.Plan.MONTHLY -> R.string.paywall_monthly_terms
                        Premium.Plan.FOUNDER -> R.string.paywall_one_time
                    }
                ),
                onPurchase = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onPurchase(selectedPlan)
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.ppw_headline),
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.ppw_sub),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // Hero de huevos como PRUEBA visual de lo que promete el sub
            // ("Todas las especies actuales y futuras…") — no como teaser
            // descontextualizado. Por eso va aquí, no arriba del todo.
            Spacer(Modifier.height(20.dp))
            ProMascotHero()

            if (inFounderWindow) {
                // After the cutoff this build still sells the lifetime purchase
                // (3.1 brings the plans), so the dated banner would be stale.
                if (showFounderBanner) {
                    Spacer(Modifier.height(20.dp))
                    FounderAnchorBanner()
                }
            } else {
                Spacer(Modifier.height(20.dp))
                PlanPicker(
                    selected = selectedPlan,
                    annualPrice = annualPrice,
                    monthlyPrice = monthlyPrice,
                    onSelect = { selectedPlan = it }
                )
            }

            Spacer(Modifier.height(28.dp))
            ComparisonCard()

            Spacer(Modifier.height(20.dp))
            PrivacyPromiseBlock()

            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onRestore) {
                Text(text = stringResource(R.string.ppw_restore))
            }
            TextButton(onClick = onContinueFree) {
                Text(
                    text = stringResource(
                        R.string.ppw_secondary_continue_free,
                        stringResource(freeSpecies.displayNameRes)
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProMascotHero() {
    // Glow radial + 3 mascotas Pro en fila escalonada (centro algo más grande).
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        Color.Transparent
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Los 3 huevos PNG (assets 3D) de las especies Pro: verde Tortuga,
            // magma Lobo en el centro (más grande), oscuro Buho. Mismos assets
            // que la Home — usar MascotCanvas dibujaría los huevos primitivos
            // antiguos, no los nuevos diferenciados.
            ProEggImage(species = MascotSpecies.TORTUGA, size = 100.dp)
            ProEggImage(species = MascotSpecies.LOBO, size = 128.dp)
            ProEggImage(species = MascotSpecies.BUHO, size = 100.dp)
        }
    }
}

@Composable
private fun ProEggImage(species: MascotSpecies, size: androidx.compose.ui.unit.Dp) {
    Image(
        painter = painterResource(species.eggRes),
        contentDescription = null,
        modifier = Modifier.size(size),
        contentScale = ContentScale.Fit
    )
}

@Composable
private fun ComparisonCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp, horizontal = 16.dp)) {
            ComparisonHeader()
            ComparisonRow(
                feature = stringResource(R.string.ppw_compare_block),
                freeText = stringResource(R.string.ppw_compare_yes),
                proText = stringResource(R.string.ppw_compare_yes),
                freeIsCheck = true,
                proIsCheck = true
            )
            ComparisonRow(
                feature = stringResource(R.string.ppw_compare_facebook),
                freeText = stringResource(R.string.ppw_compare_no),
                proText = stringResource(R.string.ppw_compare_yes),
                freeIsCheck = false,
                proIsCheck = true
            )
            ComparisonRow(
                feature = stringResource(R.string.ppw_compare_block_whole),
                freeText = stringResource(R.string.ppw_compare_no),
                proText = stringResource(R.string.ppw_compare_yes),
                freeIsCheck = false,
                proIsCheck = true
            )
            ComparisonRow(
                feature = stringResource(R.string.ppw_compare_species),
                freeText = stringResource(R.string.ppw_compare_species_free),
                proText = stringResource(R.string.ppw_compare_species_pro),
                freeIsCheck = false,
                proIsCheck = false
            )
            ComparisonRow(
                feature = stringResource(R.string.ppw_compare_breaks),
                freeText = stringResource(R.string.ppw_compare_no),
                proText = stringResource(R.string.ppw_compare_yes),
                freeIsCheck = false,
                proIsCheck = true
            )
            ComparisonRow(
                feature = stringResource(R.string.ppw_compare_dm),
                freeText = stringResource(R.string.ppw_compare_no),
                proText = stringResource(R.string.ppw_compare_yes),
                freeIsCheck = false,
                proIsCheck = true
            )
            ComparisonRow(
                feature = stringResource(R.string.ppw_compare_stories),
                freeText = stringResource(R.string.ppw_compare_no),
                proText = stringResource(R.string.ppw_compare_yes),
                freeIsCheck = false,
                proIsCheck = true
            )
            ComparisonRow(
                feature = stringResource(R.string.ppw_compare_stats),
                freeText = stringResource(R.string.ppw_compare_no),
                proText = stringResource(R.string.ppw_compare_yes),
                freeIsCheck = false,
                proIsCheck = true
            )
            ComparisonRow(
                feature = stringResource(R.string.ppw_compare_widget),
                freeText = stringResource(R.string.ppw_compare_no),
                proText = stringResource(R.string.ppw_compare_yes),
                freeIsCheck = false,
                proIsCheck = true,
                isLast = true
            )
        }
    }
}

@Composable
private fun ComparisonHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(R.string.ppw_compare_free),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(72.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.ppw_compare_pro),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(72.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ComparisonRow(
    feature: String,
    freeText: String,
    proText: String,
    freeIsCheck: Boolean,
    proIsCheck: Boolean,
    isLast: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (isLast) 8.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = feature,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        ComparisonCell(text = freeText, isCheck = freeIsCheck, accent = false)
        ComparisonCell(text = proText, isCheck = proIsCheck, accent = true)
    }
}

@Composable
private fun ComparisonCell(text: String, isCheck: Boolean, accent: Boolean) {
    Box(
        modifier = Modifier.width(72.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isCheck) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = if (accent) MaterialTheme.colorScheme.primary
                       else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (accent) FontWeight.SemiBold else FontWeight.Normal,
                color = if (accent) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StickyCta(
    price: String,
    caption: String,
    onPurchase: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onPurchase,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Text(
                    text = "${stringResource(R.string.ppw_cta_buy)} · $price",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Anchor banner shown only during the Founder window. Announces the prices
 * from the cutoff (annual or lifetime) against today's Founder price, with no
 * tricks: the cutoff date is public and fixed in [Premium.FOUNDER_CUTOFF_MS].
 */
@Composable
private fun FounderAnchorBanner() {
    val cutoffDate = remember {
        // Formatted in UTC so the date reads the same everywhere; in the
        // device zone, western timezones would see the previous day.
        java.time.Instant.ofEpochMilli(Premium.FOUNDER_CUTOFF_MS)
            .atZone(java.time.ZoneOffset.UTC)
            .toLocalDate()
            .format(
                java.time.format.DateTimeFormatter
                    .ofLocalizedDate(java.time.format.FormatStyle.MEDIUM)
                    .withLocale(java.util.Locale.getDefault())
            )
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Stars,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.paywall_founder_banner_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(
                        R.string.paywall_founder_banner_body,
                        cutoffDate,
                        Premium.ANNUAL_PRICE,
                        Premium.MONTHLY_PRICE,
                        // All three from the same constants so the sentence
                        // never mixes the local currency with euros.
                        Premium.FOUNDER_PRICE
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Promesa de privacidad: encabezado + 3 viñetas. Antes vivía en PaywallSheet.kt
 * (eliminado); re-alojada aquí, el superviviente del paywall.
 */
@Composable
internal fun PrivacyPromiseBlock() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = stringResource(R.string.privacy_promise_heading),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        PaywallPrivacyBullet(stringResource(R.string.privacy_promise_bullet_local))
        PaywallPrivacyBullet(stringResource(R.string.privacy_promise_bullet_no_tracking))
        PaywallPrivacyBullet(stringResource(R.string.privacy_promise_bullet_drive))
    }
}

@Composable
private fun PaywallPrivacyBullet(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "·",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(12.dp),
            textAlign = TextAlign.Center
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Plan choice shown from the cutoff: yearly or monthly subscription. Two
 * selectable cards; the CTA below buys whichever is selected.
 */
@Composable
private fun PlanPicker(
    selected: Premium.Plan,
    annualPrice: String,
    monthlyPrice: String,
    onSelect: (Premium.Plan) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PlanOption(
            title = stringResource(R.string.plan_annual_title),
            price = stringResource(R.string.price_per_year, annualPrice),
            note = stringResource(R.string.plan_annual_note),
            selected = selected == Premium.Plan.ANNUAL,
            onClick = { onSelect(Premium.Plan.ANNUAL) }
        )
        PlanOption(
            title = stringResource(R.string.plan_monthly_title),
            price = stringResource(R.string.price_per_month, monthlyPrice),
            note = stringResource(R.string.plan_monthly_note),
            selected = selected == Premium.Plan.MONTHLY,
            onClick = { onSelect(Premium.Plan.MONTHLY) }
        )
    }
}

@Composable
private fun PlanOption(
    title: String,
    price: String,
    note: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            ),
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                else MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = price,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
