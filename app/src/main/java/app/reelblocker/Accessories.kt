package app.reelblocker

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.mutableIntStateOf

/**
 * Accessories for the active mascot, pre-rendered in the sprites' 3D style.
 * Two slots: [Slot.HEAD] items sit on the head ([Accessories.hatAnchor]);
 * [Slot.COMPANION] items float beside the mascot with their own small
 * animation ([Effect]). Both kinds work on every egg and creature.
 * Bought with coins in the shop, like [Aura]s.
 */
enum class Accessory(
    val id: String,
    @DrawableRes val drawableRes: Int,
    /** Price in coins in the shop. */
    val price: Int,
    @StringRes val nameRes: Int,
    val slot: Slot,
    val effect: Effect = Effect.NONE,
    /** HEAD only: width as a multiple of the measured head width. */
    val widthFactor: Float = 1f,
    /** HEAD only: fraction of the item's height that sinks onto the head. */
    val overlap: Float = 0f
) {
    FLOWER("flower", R.drawable.acc_flower, 120, R.string.accessory_flower, Slot.HEAD, widthFactor = 0.92f, overlap = 0.55f),
    COFFEE("coffee", R.drawable.acc_coffee, 150, R.string.accessory_coffee, Slot.COMPANION, Effect.STEAM),
    BOOK("book", R.drawable.acc_book, 250, R.string.accessory_book, Slot.COMPANION),
    BONSAI("bonsai", R.drawable.acc_bonsai, 350, R.string.accessory_bonsai, Slot.COMPANION),
    LANTERN("lantern", R.drawable.acc_lantern, 450, R.string.accessory_lantern, Slot.COMPANION, Effect.WARM_GLOW),
    CRYSTAL("crystal", R.drawable.acc_crystal, 800, R.string.accessory_crystal, Slot.COMPANION, Effect.SPARKLE),
    CROWN("crown", R.drawable.acc_crown, 1500, R.string.accessory_crown, Slot.HEAD, widthFactor = 0.62f, overlap = 0.30f);

    enum class Slot { HEAD, COMPANION }

    /** Small animation drawn with a companion: rising steam, a flickering glow, twinkles. */
    enum class Effect { NONE, STEAM, WARM_GLOW, SPARKLE }

    companion object {
        fun byId(id: String?): Accessory? = entries.firstOrNull { it.id == id }
    }
}

/** Anything sold in the shop. The key is what is stored in the owned set. */
sealed class ShopItem(val key: String, val price: Int, @StringRes val nameRes: Int) {
    class AuraItem(val aura: Aura) : ShopItem("aura:${aura.id}", aura.price, aura.nameRes)
    class AccessoryItem(val accessory: Accessory) : ShopItem("acc:${accessory.id}", accessory.price, accessory.nameRes)

    override fun equals(other: Any?): Boolean = other is ShopItem && other.key == key
    override fun hashCode(): Int = key.hashCode()

    companion object {
        val auras: List<ShopItem> get() = Aura.entries.map { AuraItem(it) }
        val accessories: List<ShopItem> get() = Accessory.entries.map { AccessoryItem(it) }
    }
}

/**
 * Coins, owned items and what the mascot wears, all in `reelblocker_prefs`.
 *
 * Coins are earned, never sold: a protected day, each level, and the streak
 * milestones (7, 14, 21 days). Free and Pro alike; the shop is cosmetic only
 * and never touches the free/Pro split.
 */
object Accessories {
    private const val PREFS = "reelblocker_prefs"
    private const val KEY_HAT = "accessory_head"
    private const val KEY_AURA = "accessory_aura"
    private const val KEY_COMPANION = "accessory_companion"
    private const val KEY_COINS = "coins_balance"
    private const val KEY_OWNED = "shop_owned"
    private const val KEY_LEVEL_REWARDED = "coins_level_rewarded"

    const val COINS_PER_DAY = 5
    const val COINS_PER_LEVEL = 25
    /** First-time grant so everyone can buy a first item right away. */
    const val WELCOME_COINS = 50

    const val MILESTONE_7 = 30
    const val MILESTONE_14 = 60
    const val MILESTONE_21 = 120

    /** Coins for reaching [day] of a streak (0 if it is not a milestone). Pure. */
    fun milestoneCoins(day: Int): Int = when (day) {
        7 -> MILESTONE_7
        14 -> MILESTONE_14
        21 -> MILESTONE_21
        else -> 0
    }

    /** Bumped on every change so composables reading coins or worn items recompose. */
    val version = mutableIntStateOf(0)

    data class Worn(val aura: Aura?, val hat: Accessory?, val companion: Accessory?)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ---- Coins ---------------------------------------------------------------

    fun coins(ctx: Context): Int = prefs(ctx).getInt(KEY_COINS, 0)

    fun earn(ctx: Context, amount: Int) {
        if (amount <= 0) return
        val p = prefs(ctx)
        p.edit().putInt(KEY_COINS, p.getInt(KEY_COINS, 0) + amount).apply()
        version.intValue++
    }

    /**
     * Pays [COINS_PER_LEVEL] for every level not yet rewarded and returns how
     * many coins that was. Waits for [Profile]'s one-time XP seed, so an
     * upgrading user's seeded levels are not paid as a windfall. The first
     * call ever pays [WELCOME_COINS] and marks
     * the current level as rewarded, so existing users get a fair start
     * without a windfall for levels earned before the shop existed.
     */
    fun syncLevelCoins(ctx: Context): Int {
        val p = prefs(ctx)
        val level = Profile.current(ctx).level
        if (!Profile.isSeedWritten(ctx)) return 0
        if (!p.contains(KEY_LEVEL_REWARDED)) {
            p.edit().putInt(KEY_LEVEL_REWARDED, level).apply()
            earn(ctx, WELCOME_COINS)
            return WELCOME_COINS
        }
        val rewarded = p.getInt(KEY_LEVEL_REWARDED, level)
        if (level <= rewarded) return 0
        val amount = (level - rewarded) * COINS_PER_LEVEL
        p.edit().putInt(KEY_LEVEL_REWARDED, level).apply()
        earn(ctx, amount)
        return amount
    }

    // ---- Owning --------------------------------------------------------------

    private fun owned(ctx: Context): Set<String> = prefs(ctx).getStringSet(KEY_OWNED, emptySet()) ?: emptySet()

    fun isOwned(ctx: Context, item: ShopItem): Boolean = item.key in owned(ctx)

    /** Buys [item] if affordable and not owned, then wears it. False if not bought. */
    fun buy(ctx: Context, item: ShopItem): Boolean {
        val p = prefs(ctx)
        val balance = p.getInt(KEY_COINS, 0)
        val have = owned(ctx)
        if (item.key in have || balance < item.price) return false
        p.edit()
            .putInt(KEY_COINS, balance - item.price)
            .putStringSet(KEY_OWNED, have + item.key)
            .apply()
        equip(ctx, item)
        return true
    }

    // ---- Wearing -------------------------------------------------------------

    /**
     * Worn items, only if owned (a restored or edited pref can't fake one).
     * Nothing is worn while the shop is switched off ([Features.SHOP]); the
     * choice stays saved and comes back with the shop.
     */
    fun worn(ctx: Context): Worn {
        if (!Features.SHOP) return Worn(aura = null, hat = null, companion = null)
        val p = prefs(ctx)
        val have = owned(ctx)
        fun acc(key: String, slot: Accessory.Slot) = Accessory.byId(p.getString(key, null))
            ?.takeIf { it.slot == slot && ShopItem.AccessoryItem(it).key in have }
        return Worn(
            aura = Aura.byId(p.getString(KEY_AURA, null))?.takeIf { ShopItem.AuraItem(it).key in have },
            hat = acc(KEY_HAT, Accessory.Slot.HEAD),
            companion = acc(KEY_COMPANION, Accessory.Slot.COMPANION)
        )
    }

    fun isWorn(ctx: Context, item: ShopItem): Boolean {
        val w = worn(ctx)
        return when (item) {
            is ShopItem.AuraItem -> w.aura == item.aura
            is ShopItem.AccessoryItem -> w.hat == item.accessory || w.companion == item.accessory
        }
    }

    private fun slotKey(item: ShopItem): String = when (item) {
        is ShopItem.AuraItem -> KEY_AURA
        is ShopItem.AccessoryItem -> if (item.accessory.slot == Accessory.Slot.HEAD) KEY_HAT else KEY_COMPANION
    }

    /** Wears an owned item (replacing the one in its slot). */
    fun equip(ctx: Context, item: ShopItem) {
        val id = when (item) {
            is ShopItem.AuraItem -> item.aura.id
            is ShopItem.AccessoryItem -> item.accessory.id
        }
        prefs(ctx).edit().putString(slotKey(item), id).apply()
        version.intValue++
    }

    fun unequip(ctx: Context, item: ShopItem) {
        prefs(ctx).edit().remove(slotKey(item)).apply()
        version.intValue++
    }

    // ---- Head anchor ---------------------------------------------------------

    /**
     * Where a hat sits on a sprite, as fractions of the sprite size: the
     * horizontal centre of the head, the top of the head, and the hat width.
     * Found from the sprite's alpha so it works for every species and stage,
     * including future ones: the top of the head is the first opaque pixel in
     * the central columns, which lands between horns and ears.
     */
    data class HatAnchor(val centerX: Float, val topY: Float, val width: Float)

    private val anchorCache = HashMap<Int, HatAnchor>()

    fun hatAnchor(ctx: Context, @DrawableRes spriteRes: Int): HatAnchor =
        anchorCache.getOrPut(spriteRes) {
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            val bmp = BitmapFactory.decodeResource(ctx.resources, spriteRes, opts)
            try { computeHatAnchor(bmp) } finally { bmp.recycle() }
        }

    private fun computeHatAnchor(bmp: Bitmap): HatAnchor {
        val w = bmp.width
        val h = bmp.height
        val alpha = Array(h) { y -> BooleanArray(w) { x -> (bmp.getPixel(x, y) ushr 24) > 96 } }
        return hatAnchorFromMask(alpha, w, h)
    }

    /**
     * Pure: anchor from an opacity mask. [HatAnchor.width] is the head width
     * (widest opaque run through the head centre in the upper part of the
     * figure); each [Accessory] scales itself from it.
     */
    fun hatAnchorFromMask(opaque: Array<BooleanArray>, w: Int, h: Int): HatAnchor {
        val top = (0 until h).firstOrNull { y -> opaque[y].any { it } } ?: return HatAnchor(0.5f, 0.1f, 0.4f)
        val bottom = (h - 1 downTo 0).first { y -> opaque[y].any { it } }
        // Horizontal centre from the upper quarter of the figure (wings and
        // tails below would pull it sideways).
        val band = top..(top + (bottom - top) / 4)
        var minX = w; var maxX = 0
        for (y in band) for (x in 0 until w) if (opaque[y][x]) { if (x < minX) minX = x; if (x > maxX) maxX = x }
        val cx = (minX + maxX) / 2
        val half = maxOf(1, w / 30)
        val headTop = (0 until h).firstOrNull { y -> (cx - half..cx + half).any { x -> x in 0 until w && opaque[y][x] } } ?: top
        val figure = bottom - top
        var best = 0
        for (dy in (figure * 8 / 100)..(figure * 22 / 100)) {
            val y = (headTop + dy).coerceAtMost(h - 1)
            if (!opaque[y][cx]) continue
            var l = cx; var r = cx
            while (l > 0 && opaque[y][l - 1]) l--
            while (r < w - 1 && opaque[y][r + 1]) r++
            best = maxOf(best, r - l + 1)
        }
        val headW = (maxOf(best, w / 5).toFloat() / w).coerceAtMost(0.62f)
        return HatAnchor(cx.toFloat() / w, headTop.toFloat() / h, headW)
    }
}
