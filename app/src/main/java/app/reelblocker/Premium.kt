package app.reelblocker

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams

/**
 * Estado de la compra "Basta! Pro" + wrapper de Google Play Billing.
 *
 * Doble naturaleza:
 *  - SharedPreferences (isPro/grant/revoke): cache persistente. Es la
 *    fuente de verdad para BlockerService, que corre como servicio aparte.
 *  - isProLive / priceLabel: estado Compose vivo para que la UI reaccione
 *    al instante a una compra.
 *
 * Verificacion local (sin backend): queryPurchasesAsync solo devuelve
 * compras que Google ya valido. Acknowledge local. Suficiente para esta app.
 */
object Premium {
    private const val TAG = "BastaBilling"
    private const val PREFS = "reelblocker_prefs"
    private const val KEY_IS_PRO = "is_pro_purchased"
    private const val KEY_PURCHASE_DATE_MS = "pro_purchase_date_ms"
    private const val KEY_IS_FOUNDER = "pro_is_founder"

    /** Lifetime price during the Founder window (display fallback). */
    const val FOUNDER_PRICE = "5,99 €"

    /**
     * From [FOUNDER_CUTOFF_MS] Pro is sold two ways: an annual subscription
     * and the existing one-time product at a higher lifetime price. These are
     * display fallbacks and the anchor in the Founder banner; the real prices
     * come from Play Billing. Play Console must match them: basta_pro goes to
     * 24,99 € on 2027-01-01 and basta_pro_annual is created at 14,99 €/year.
     */
    const val LIFETIME_PRICE = "24,99 €"
    const val ANNUAL_PRICE = "14,99 €"

    /** The two ways to buy Pro once the Founder window has closed. */
    enum class Plan { ANNUAL, LIFETIME }

    /** Before the cutoff only the Founder one-time offer is sold. */
    fun isFounderWindow(nowMs: Long): Boolean = nowMs < FOUNDER_CUTOFF_MS

    /** Lifetime fallback: the Founder price before the cutoff, the full one after. */
    fun fallbackPrice(nowMs: Long = System.currentTimeMillis()): String =
        if (isFounderWindow(nowMs)) FOUNDER_PRICE else LIFETIME_PRICE

    /** One-time product (lifetime Pro) configured in Play Console. */
    const val PRO_PRODUCT_ID = "basta_pro"

    /** Annual subscription configured in Play Console (base plan, auto-renewing). */
    const val ANNUAL_PRODUCT_ID = "basta_pro_annual"

    /**
     * Founder Edition cutoff. Cualquier compra de Pro antes de este instante
     * marca al usuario como Founder permanente (badge en Ajustes, copy
     * "Founder · Pro since X" en lugar de "Pro since X"). Crea urgencia
     * legítima al lanzamiento sin truco — la fecha es pública y fija.
     *
     * 1_798_761_600_000L = 2027-01-01 00:00:00 UTC (the price rises from
     * this instant on). Adjust before release if the launch moves.
     * Sin servidor, esto es lo más honesto que se puede hacer.
     *
     * Verificación rápida del valor:
     *   [DateTimeOffset]::FromUnixTimeMilliseconds(1798761600000).UtcDateTime
     */
    const val FOUNDER_CUTOFF_MS = 1_798_761_600_000L

    /** Estado vivo para Compose. */
    var isProLive by mutableStateOf(false)
        private set
    /** Lifetime (one-time) price from Play, formatted. */
    var priceLabel by mutableStateOf<String?>(null)
        private set
    /** Annual subscription price from Play, formatted (per year). */
    var annualPriceLabel by mutableStateOf<String?>(null)
        private set

    private var billingClient: BillingClient? = null
    private var productDetails: ProductDetails? = null
    private var annualDetails: ProductDetails? = null
    private var appContext: Context? = null

    // ---- Cache persistente (lo que lee BlockerService) ----

    fun isPro(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_IS_PRO, false)

    /** Millis epoch de cuando el usuario activó Pro. Null si nunca compró. */
    fun purchaseDateMs(ctx: Context): Long? {
        val ms = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_PURCHASE_DATE_MS, 0L)
        return if (ms == 0L) null else ms
    }

    /** True si la compra cayó dentro de la ventana Founder. Permanente. */
    fun isFounder(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_IS_FOUNDER, false)

    private fun setProPersisted(ctx: Context, value: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_IS_PRO, value).apply()
    }

    /** Solo para el toggle de debug. NO usar en release. */
    fun setProDebug(ctx: Context, value: Boolean) {
        setProPersisted(ctx, value)
        isProLive = value
        StreakWidget.refresh(ctx)
    }

    // ---- Billing ----

    private val purchasesListener = PurchasesUpdatedListener { result, purchases ->
        if (result.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            purchases.forEach { handlePurchase(it) }
        } else {
            Log.d(TAG, "PurchasesUpdated: code=${result.responseCode}")
        }
    }

    /** Llamar una vez en MainActivity.onCreate con applicationContext. */
    fun init(appContext: Context) {
        this.appContext = appContext
        // Estado inicial desde la cache, para que la UI no parpadee.
        isProLive = isPro(appContext)
        if (billingClient?.isReady == true) return

        val client = BillingClient.newBuilder(appContext)
            .setListener(purchasesListener)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .build()
        billingClient = client

        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Billing conectado")
                    queryProductDetails()
                    refreshPurchases(appContext)
                } else {
                    Log.w(TAG, "Billing setup fallo: ${result.responseCode}")
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.d(TAG, "Billing desconectado")
            }
        })
    }

    /**
     * Cierra la conexión de Billing. Llamar cuando la app termina de verdad
     * (Activity.isFinishing), no en recreaciones por rotación. Evita dejar
     * abierta la conexión al servicio de Google Play.
     */
    fun teardown() {
        billingClient?.endConnection()
        billingClient = null
    }

    private fun queryProductDetails() {
        val client = billingClient ?: return
        // One query per product type: Play rejects lists that mix INAPP and SUBS.
        // Billing 8+: the callback delivers a QueryProductDetailsResult, which
        // also carries the products Play could not fetch, instead of a bare list.
        client.queryProductDetailsAsync(productQuery(PRO_PRODUCT_ID, BillingClient.ProductType.INAPP)) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val details = queryResult.productDetailsList.firstOrNull()
                productDetails = details
                // getOneTimePurchaseOfferDetailsList() is the Billing 8+ shape;
                // the singular getter stays as a fallback for simple products.
                priceLabel = details?.oneTimePurchaseOfferDetailsList?.firstOrNull()?.formattedPrice
                    ?: details?.oneTimePurchaseOfferDetails?.formattedPrice
                Log.d(TAG, "ProductDetails lifetime: precio=$priceLabel")
            } else {
                Log.w(TAG, "queryProductDetails INAPP fallo: ${result.responseCode}")
            }
        }
        client.queryProductDetailsAsync(productQuery(ANNUAL_PRODUCT_ID, BillingClient.ProductType.SUBS)) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val details = queryResult.productDetailsList.firstOrNull()
                annualDetails = details
                // The base plan's last pricing phase is the recurring price
                // (earlier phases would be intro offers, which we don't run).
                annualPriceLabel = baseOffer(details)?.pricingPhases?.pricingPhaseList
                    ?.lastOrNull()?.formattedPrice
                Log.d(TAG, "ProductDetails annual: precio=$annualPriceLabel")
            } else {
                Log.w(TAG, "queryProductDetails SUBS fallo: ${result.responseCode}")
            }
        }
    }

    private fun productQuery(id: String, type: String) =
        QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(id)
                        .setProductType(type)
                        .build()
                )
            )
            .build()

    /** The auto-renewing base plan offer (no offer id), else whatever Play returned first. */
    private fun baseOffer(details: ProductDetails?): ProductDetails.SubscriptionOfferDetails? {
        val offers = details?.subscriptionOfferDetails ?: return null
        return offers.firstOrNull { it.offerId == null } ?: offers.firstOrNull()
    }

    /**
     * Pure ownership rule. Pro is owned if either the lifetime product or the
     * annual subscription shows up as purchased. A lapsed subscription simply
     * stops being returned by Play, so it drops out on its own.
     */
    fun ownsPro(purchased: List<List<String>>): Boolean =
        purchased.any { products -> PRO_PRODUCT_ID in products || ANNUAL_PRODUCT_ID in products }

    /**
     * Queries existing purchases of both types. Restores Pro if either is
     * owned; revokes it only when both queries succeeded and neither is, so a
     * failed SUBS query can never strip a lifetime buyer (or the reverse).
     */
    fun refreshPurchases(ctx: Context) {
        val client = billingClient ?: return
        val inappParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        client.queryPurchasesAsync(inappParams) { inappResult, inapp ->
            if (inappResult.responseCode != BillingClient.BillingResponseCode.OK) return@queryPurchasesAsync
            client.queryPurchasesAsync(subsParams) { subsResult, subs ->
                if (subsResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    // Still honour a lifetime purchase even if SUBS failed.
                    inapp.forEach { handlePurchase(it) }
                    return@queryPurchasesAsync
                }
                val all = inapp + subs
                val owned = ownsPro(
                    all.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                        .map { it.products }
                )
                if (owned) {
                    all.forEach { handlePurchase(it) }
                } else {
                    revokePro(ctx)
                }
            }
        }
    }

    /**
     * Lanza el flujo de compra. Devuelve true si Play aceptó abrir el diálogo,
     * false si todavía no está listo (billing sin conectar, ProductDetails sin
     * cargar, o el propio launchBillingFlow rechaza). La UI usa el bool para
     * mantener el paywall abierto y enseñar feedback en lugar de cerrarlo en
     * silencio.
     */
    fun launchPurchase(activity: Activity, plan: Plan = Plan.LIFETIME): Boolean {
        val client = billingClient ?: run {
            Log.w(TAG, "launchPurchase: BillingClient no inicializado")
            return false
        }
        val productParams = when (plan) {
            Plan.LIFETIME -> {
                val details = productDetails ?: run {
                    Log.w(TAG, "launchPurchase: lifetime ProductDetails aun no cargado")
                    return false
                }
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(details)
                    .build()
            }
            Plan.ANNUAL -> {
                val details = annualDetails ?: run {
                    Log.w(TAG, "launchPurchase: annual ProductDetails aun no cargado")
                    return false
                }
                // Subscriptions must name the offer (base plan) being bought.
                val offerToken = baseOffer(details)?.offerToken ?: run {
                    Log.w(TAG, "launchPurchase: annual sin offerToken")
                    return false
                }
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(details)
                    .setOfferToken(offerToken)
                    .build()
            }
        }
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        val result = client.launchBillingFlow(activity, params)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            Log.w(TAG, "launchBillingFlow rechazado: code=${result.responseCode}")
            return false
        }
        return true
    }

    /** Para el boton "Restaurar compras". */
    fun restore(ctx: Context) = refreshPurchases(ctx)

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return
        // Conceder Pro en cuanto la compra llega (cubre el flujo en vivo desde
        // PurchasesUpdatedListener, no solo el restore al arrancar).
        appContext?.let { grantPro(it) }
        if (!purchase.isAcknowledged) {
            val client = billingClient ?: return
            val ack = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            client.acknowledgePurchase(ack) {
                Log.d(TAG, "Compra acknowledged")
            }
        }
    }

    private fun grantPro(ctx: Context) {
        setProPersisted(ctx, true)
        // Stamp purchase date + founder flag una sola vez, en la primera
        // concesión. Restores y re-queries no deben pisarlo.
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getLong(KEY_PURCHASE_DATE_MS, 0L) == 0L) {
            val now = System.currentTimeMillis()
            prefs.edit()
                .putLong(KEY_PURCHASE_DATE_MS, now)
                .putBoolean(KEY_IS_FOUNDER, now < FOUNDER_CUTOFF_MS)
                .apply()
        }
        isProLive = true
        // Desbloquea el widget Pro al instante.
        StreakWidget.refresh(ctx)
    }

    private fun revokePro(ctx: Context) {
        setProPersisted(ctx, false)
        isProLive = false
        StreakWidget.refresh(ctx)
    }
}

/**
 * Cooldown del auto-trigger del paywall post-graduación. Sin esto, un free
 * user que cicla repeticiones de las 2 especies free recibe paywall cada
 * 30 días (día 60, 90, 120…). Demasiado agresivo. Apps premium tipo
 * Opal/One Sec lo hacen con cooldown.
 *
 * Solo aplica al auto-trigger del flujo de graduación. Las entradas
 * manuales (chip Upgrade en Home, slot Pro del Bestiario, fila Pro en
 * Settings) NO pasan por este filtro — siempre funcionan.
 */
internal object PaywallThrottle {
    private const val PREFS = "reelblocker_prefs"
    private const val KEY_LAST_SHOWN_MS = "paywall_last_shown_ms"
    private const val COOLDOWN_DAYS = 14L
    private const val COOLDOWN_MS = COOLDOWN_DAYS * 24L * 60L * 60L * 1000L

    fun shouldShow(ctx: Context): Boolean {
        val last = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_SHOWN_MS, 0L)
        return (System.currentTimeMillis() - last) >= COOLDOWN_MS
    }

    fun markShown(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putLong(KEY_LAST_SHOWN_MS, System.currentTimeMillis()).apply()
    }
}
