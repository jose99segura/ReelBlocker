package app.reelblocker

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.getCustomerInfoWith
import com.revenuecat.purchases.getOfferingsWith
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.logInWith
import com.revenuecat.purchases.purchaseWith
import com.revenuecat.purchases.restorePurchasesWith
import com.revenuecat.purchases.syncPurchasesWith

/**
 * "Basta! Pro" state + purchases through RevenueCat (on top of Google Play
 * Billing).
 *
 * RevenueCat is used, rather than BillingClient directly, so subscription and
 * lifetime revenue can be verified by third parties (TrustMRR has no Google
 * Play connector). Play still processes every payment; RevenueCat validates
 * the purchase tokens with Play and exposes one entitlement, [ENTITLEMENT_ID],
 * granted by either product.
 *
 * Two layers:
 *  - SharedPreferences (isPro/grant/revoke): persistent cache. Source of
 *    truth for BlockerService, which must not wait for the network.
 *  - isProLive / price labels: live Compose state so the UI reacts at once.
 *
 * The public API is the same as the BillingClient version it replaced.
 */
object Premium {
    private const val TAG = "BastaBilling"
    private const val PREFS = "reelblocker_prefs"
    private const val KEY_IS_PRO = "is_pro_purchased"
    private const val KEY_PURCHASE_DATE_MS = "pro_purchase_date_ms"
    private const val KEY_IS_FOUNDER = "pro_is_founder"
    // Set once the one-off syncPurchases() after the RevenueCat migration ran.
    private const val KEY_RC_SYNCED = "revenuecat_synced"

    /** One-time Founder price, sold only until [FOUNDER_CUTOFF_MS] (display fallback). */
    const val FOUNDER_PRICE = "5,99 €"

    /**
     * From [FOUNDER_CUTOFF_MS] Pro is subscription-only: yearly or monthly, no
     * lifetime. These are display fallbacks and the anchor in the Founder
     * banner; the real prices come from Play via RevenueCat. Play Console must
     * match them: basta_pro_annual 19,99 €/year, basta_pro_monthly 2,99 €/month.
     * basta_pro (one-time) stops being offered at the cutoff; Founders keep it.
     */
    const val ANNUAL_PRICE = "19,99 €"
    const val MONTHLY_PRICE = "2,99 €"

    /** FOUNDER = one-time, only before the cutoff; ANNUAL/MONTHLY after it. */
    enum class Plan { FOUNDER, ANNUAL, MONTHLY }

    /** Before the cutoff only the Founder one-time offer is sold. */
    fun isFounderWindow(nowMs: Long): Boolean = nowMs < FOUNDER_CUTOFF_MS

    /** Headline price fallback: the Founder price before the cutoff, the yearly one after. */
    fun fallbackPrice(nowMs: Long = AppClock.nowMs()): String =
        if (isFounderWindow(nowMs)) FOUNDER_PRICE else ANNUAL_PRICE

    /** Plans offered at [nowMs]: the Founder one-time before the cutoff, subscriptions after. */
    fun plansFor(nowMs: Long): List<Plan> =
        if (isFounderWindow(nowMs)) listOf(Plan.FOUNDER) else listOf(Plan.ANNUAL, Plan.MONTHLY)

    /** One-time Founder product in Play Console and RevenueCat (sold until the cutoff). */
    const val PRO_PRODUCT_ID = "basta_pro"

    /** Annual subscription in Play Console (base plan, auto-renewing). */
    const val ANNUAL_PRODUCT_ID = "basta_pro_annual"

    /** Monthly subscription in Play Console (base plan, auto-renewing). */
    const val MONTHLY_PRODUCT_ID = "basta_pro_monthly"

    /** RevenueCat entitlement granted by both products. */
    const val ENTITLEMENT_ID = "pro"

    /**
     * Founder Edition cutoff. Any Pro purchase before this instant marks the
     * user as a permanent Founder (badge in Settings, "Founder · Pro since X").
     * 1_799_971_200_000L = 2027-01-15 00:00:00 UTC, the day the big 3.x update
     * (new creatures + social features) and the subscription ship. Moved from
     * 2027-01-01 to 2026-12-15 on 2026-12-02 and from there to 2027-01-15 on
     * 2026-12-13. Shown in the paywall, the Home countdown, the Founder notice
     * and the reminders.
     */
    const val FOUNDER_CUTOFF_MS = 1_799_971_200_000L

    /** "15 January" in the device locale, read in UTC like the paywall. */
    fun cutoffDayLabel(locale: java.util.Locale = java.util.Locale.getDefault()): String =
        dayLabel(FOUNDER_CUTOFF_MS, locale)

    /** The last day the Founder price is on sale ("14 January"). */
    fun lastFounderDayLabel(locale: java.util.Locale = java.util.Locale.getDefault()): String =
        dayLabel(FOUNDER_CUTOFF_MS - 24L * 60 * 60 * 1000, locale)

    private fun dayLabel(ms: Long, locale: java.util.Locale): String {
        val pattern = android.text.format.DateFormat.getBestDateTimePattern(locale, "dMMMM")
        return java.time.Instant.ofEpochMilli(ms).atZone(java.time.ZoneOffset.UTC).toLocalDate()
            .format(java.time.format.DateTimeFormatter.ofPattern(pattern, locale))
    }

    // ---- Pure rules (unit-tested) ----

    /** Pro is owned when the RevenueCat entitlement is among the active ones. */
    fun hasPro(activeEntitlementIds: Set<String>): Boolean = ENTITLEMENT_ID in activeEntitlementIds

    /** RevenueCat public Google API keys start with "goog_". */
    fun isApiKeyValid(key: String): Boolean = key.startsWith("goog_") && key.length > 10

    // ---- Live state ----

    var isProLive by mutableStateOf(false)
        private set
    /** Founder one-time price from Play, formatted. */
    var priceLabel by mutableStateOf<String?>(null)
        private set
    /** Annual subscription price from Play, formatted (per year). */
    var annualPriceLabel by mutableStateOf<String?>(null)
        private set
    /** Monthly subscription price from Play, formatted (per month). */
    var monthlyPriceLabel by mutableStateOf<String?>(null)
        private set

    private var founderPackage: Package? = null
    private var annualPackage: Package? = null
    private var monthlyPackage: Package? = null
    private var appContext: Context? = null
    // False only during the launch that runs the one-off migration sync.
    private var allowRevoke = true

    // ---- Persistent cache (what BlockerService reads) ----

    fun isPro(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_IS_PRO, false)

    /** Epoch millis when the user first got Pro. Null if never. */
    fun purchaseDateMs(ctx: Context): Long? {
        val ms = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_PURCHASE_DATE_MS, 0L)
        return if (ms == 0L) null else ms
    }

    /** True if the first Pro grant fell inside the Founder window. Permanent. */
    fun isFounder(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_IS_FOUNDER, false)

    private fun setProPersisted(ctx: Context, value: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_IS_PRO, value).apply()
    }

    /** Debug toggle only. Never in release. */
    fun setProDebug(ctx: Context, value: Boolean) {
        setProPersisted(ctx, value)
        isProLive = value
        StreakWidget.refresh(ctx)
    }

    // ---- RevenueCat ----

    private val customerInfoListener = UpdatedCustomerInfoListener { info -> applyCustomerInfo(info) }

    /** Call once from MainActivity.onCreate with the applicationContext. */
    fun init(appContext: Context) {
        this.appContext = appContext
        // Initial state from the cache so the UI does not flicker.
        isProLive = isPro(appContext)
        if (Purchases.isConfigured) return

        val key = BuildConfig.REVENUECAT_API_KEY
        if (!isApiKeyValid(key)) {
            // Release builds cannot be produced without a key (app/build.gradle
            // refuses), so this only happens in a debug build missing
            // local.properties. Run without billing (cached Pro state only)
            // instead of crashing, so the rest of the app can still be tested.
            Log.e(TAG, "RevenueCat API key missing or invalid: set revenuecat.apiKey in local.properties. Billing disabled.")
            return
        }

        if (BuildConfig.DEBUG) Purchases.logLevel = LogLevel.DEBUG
        Purchases.configure(PurchasesConfiguration.Builder(appContext, key).build())
        Purchases.sharedInstance.updatedCustomerInfoListener = customerInfoListener

        migrateExistingBuyersOnce(appContext)
        loadOfferings()
        refreshCustomerInfo()
    }

    /**
     * Before RevenueCat, purchases went straight to Play and RevenueCat has
     * never seen them. syncPurchases() sends the device's Play purchases to
     * RevenueCat once, so existing buyers (all Founders) keep the entitlement
     * and their revenue shows up. Runs on the first launch after the update.
     */
    private fun migrateExistingBuyersOnce(ctx: Context) {
        val p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (p.getBoolean(KEY_RC_SYNCED, false)) return
        // The CustomerInfo fetched right after configure() may predate the
        // sync; never revoke in this process so a buyer doesn't lose Pro for a
        // moment. The sync result arrives through the update listener.
        allowRevoke = false
        Purchases.sharedInstance.syncPurchases()
        p.edit().putBoolean(KEY_RC_SYNCED, true).apply()
        Log.d(TAG, "syncPurchases: existing Play purchases sent to RevenueCat")
    }

    /** Kept for the MainActivity call site; RevenueCat manages its own connection. */
    fun teardown() = Unit

    private fun loadOfferings() {
        Purchases.sharedInstance.getOfferingsWith(
            onError = { e -> Log.w(TAG, "getOfferings failed: ${e.message}") },
            onSuccess = { offerings -> applyOfferings(offerings) }
        )
    }

    private fun applyOfferings(offerings: Offerings) {
        val current = offerings.current ?: run {
            Log.w(TAG, "No current offering configured in RevenueCat")
            return
        }
        // The Founder one-time product is the offering's lifetime package.
        founderPackage = current.lifetime
        annualPackage = current.annual
        monthlyPackage = current.monthly
        priceLabel = current.lifetime?.product?.price?.formatted
        annualPriceLabel = current.annual?.product?.price?.formatted
        monthlyPriceLabel = current.monthly?.product?.price?.formatted
        Log.d(TAG, "Offerings: founder=$priceLabel annual=$annualPriceLabel monthly=$monthlyPriceLabel")
    }

    private fun refreshCustomerInfo() {
        Purchases.sharedInstance.getCustomerInfoWith(
            onError = { e -> Log.w(TAG, "getCustomerInfo failed: ${e.message}") },
            onSuccess = { info -> applyCustomerInfo(info) }
        )
    }

    /**
     * Single place that turns RevenueCat's answer into our cache. Only called
     * with a successful CustomerInfo, so a network error never revokes Pro.
     */
    private fun applyCustomerInfo(info: CustomerInfo) {
        val ctx = appContext ?: return
        when {
            hasPro(info.entitlements.active.keys) -> grantPro(ctx)
            allowRevoke -> revokePro(ctx)
            else -> Log.d(TAG, "No entitlement yet; not revoking during the first sync")
        }
    }

    /**
     * Starts the purchase flow. Returns true if it was launched, false if not
     * ready yet (SDK not configured or offerings not loaded), so the UI can
     * keep the paywall open instead of closing it silently.
     */
    fun launchPurchase(activity: Activity, plan: Plan = Plan.FOUNDER): Boolean {
        if (!Purchases.isConfigured) {
            Log.w(TAG, "launchPurchase: RevenueCat not configured")
            return false
        }
        val pkg = when (plan) {
            Plan.FOUNDER -> founderPackage
            Plan.ANNUAL -> annualPackage
            Plan.MONTHLY -> monthlyPackage
        } ?: run {
            Log.w(TAG, "launchPurchase: no $plan package loaded")
            loadOfferings()
            return false
        }
        Purchases.sharedInstance.purchaseWith(
            PurchaseParams.Builder(activity, pkg).build(),
            onError = { e, userCancelled ->
                if (!userCancelled) Log.w(TAG, "purchase failed: ${e.message}")
            },
            onSuccess = { _, info -> applyCustomerInfo(info) }
        )
        return true
    }

    /** "Restore purchases" button. */
    fun restore(ctx: Context) {
        if (!Purchases.isConfigured) return
        Purchases.sharedInstance.restorePurchasesWith(
            onError = { e -> Log.w(TAG, "restore failed: ${e.message}") },
            onSuccess = { info -> applyCustomerInfo(info) }
        )
    }

    /**
     * Makes RevenueCat use the social account's id, so the server can check Pro
     * (basta-api/docs/api.md, "Pro verification"). A buyer whose purchase is
     * still under the previous id gets it moved with syncPurchases; Pro is never
     * revoked while that is in flight.
     *
     * Signing out deliberately keeps this id: Purchases.logOut() would start an
     * anonymous user without purchases and take Pro away from someone who paid.
     */
    fun linkAccount(userId: String) {
        if (!Purchases.isConfigured || Purchases.sharedInstance.appUserID == userId) return
        val ctx = appContext ?: return
        val wasPro = isPro(ctx)
        val revokeBefore = allowRevoke
        allowRevoke = false
        Purchases.sharedInstance.logInWith(
            userId,
            onError = { e ->
                allowRevoke = revokeBefore
                Log.w(TAG, "logIn failed: ${e.message}")
            },
            onSuccess = { info, _ ->
                if (hasPro(info.entitlements.active.keys) || !wasPro) {
                    allowRevoke = revokeBefore
                    applyCustomerInfo(info)
                } else {
                    Purchases.sharedInstance.syncPurchasesWith(
                        onError = { e -> Log.w(TAG, "sync after logIn failed: ${e.message}") },
                        onSuccess = { synced ->
                            allowRevoke = revokeBefore
                            applyCustomerInfo(synced)
                        }
                    )
                }
            }
        )
    }

    private fun grantPro(ctx: Context) {
        setProPersisted(ctx, true)
        // Stamp purchase date + founder flag exactly once, on the first grant.
        // Restores and re-queries must not overwrite it.
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getLong(KEY_PURCHASE_DATE_MS, 0L) == 0L) {
            val now = System.currentTimeMillis()
            prefs.edit()
                .putLong(KEY_PURCHASE_DATE_MS, now)
                .putBoolean(KEY_IS_FOUNDER, now < FOUNDER_CUTOFF_MS)
                .apply()
        }
        isProLive = true
        // Unlock the Pro widget at once.
        StreakWidget.refresh(ctx)
    }

    private fun revokePro(ctx: Context) {
        setProPersisted(ctx, false)
        isProLive = false
        StreakWidget.refresh(ctx)
    }
}

/**
 * Cooldown for the post-graduation auto-trigger of the paywall. Without it, a
 * free user cycling the 2 free species would get the paywall every 30 days.
 *
 * Only the graduation auto-trigger goes through this; manual entries (Upgrade
 * chip, Pro slot in the Bestiary, Pro row in Settings) always work.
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
