package app.reelblocker

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.mutableIntStateOf

/**
 * Cosmetic accessories for the active mascot, unlocked by profile level
 * ([Profile]). Earned, never sold: the level only rises with protected days,
 * so every accessory is a reward for the habit. Free and Pro alike.
 *
 * Drawn as emoji over the species sprite (no extra art per species), one per
 * [Slot]: something on the head, something held beside it.
 */
enum class Accessory(
    val id: String,
    val emoji: String,
    val slot: Slot,
    val unlockLevel: Int,
    @StringRes val nameRes: Int
) {
    COFFEE("coffee", "☕", Slot.SIDE, 2, R.string.accessory_coffee),
    FLOWER("flower", "🌸", Slot.HEAD, 3, R.string.accessory_flower),
    BALLOON("balloon", "🎈", Slot.SIDE, 5, R.string.accessory_balloon),
    CAP("cap", "🧢", Slot.HEAD, 7, R.string.accessory_cap),
    TOP_HAT("top_hat", "🎩", Slot.HEAD, 10, R.string.accessory_top_hat),
    BOOKS("books", "📚", Slot.SIDE, 12, R.string.accessory_books),
    GRAD_CAP("grad_cap", "🎓", Slot.HEAD, 15, R.string.accessory_grad_cap),
    PLANT("plant", "🪴", Slot.SIDE, 18, R.string.accessory_plant),
    CROWN("crown", "👑", Slot.HEAD, 20, R.string.accessory_crown),
    TROPHY("trophy", "🏆", Slot.SIDE, 25, R.string.accessory_trophy);

    enum class Slot { HEAD, SIDE }

    fun isUnlocked(level: Int): Boolean = level >= unlockLevel

    companion object {
        fun byId(id: String?): Accessory? = entries.firstOrNull { it.id == id }

        /** Accessories that unlock when going from [fromLevel] to [toLevel]. */
        fun unlockedBetween(fromLevel: Int, toLevel: Int): List<Accessory> =
            entries.filter { it.unlockLevel in (fromLevel + 1)..toLevel }

        /** The next accessory still locked at [level], or null if all are open. */
        fun nextLocked(level: Int): Accessory? =
            entries.filter { !it.isUnlocked(level) }.minByOrNull { it.unlockLevel }
    }
}

/** Which accessory is worn in each slot, persisted in `reelblocker_prefs`. */
object Accessories {
    private const val PREFS = "reelblocker_prefs"
    private const val KEY_HEAD = "accessory_head"
    private const val KEY_SIDE = "accessory_side"

    /** Bumped on every change so composables reading [equipped] recompose. */
    val version = mutableIntStateOf(0)

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun key(slot: Accessory.Slot) = if (slot == Accessory.Slot.HEAD) KEY_HEAD else KEY_SIDE

    /**
     * Worn accessories, filtered by the current level so a restored backup or
     * a hand-edited pref can never show something not yet earned.
     */
    fun equipped(ctx: Context): List<Accessory> {
        val level = Profile.current(ctx).level
        val p = prefs(ctx)
        return Accessory.Slot.entries.mapNotNull { slot ->
            Accessory.byId(p.getString(key(slot), null))
                ?.takeIf { it.slot == slot && it.isUnlocked(level) }
        }
    }

    /** Wears [accessory] in its slot, or takes it off if it is already worn. */
    fun toggle(ctx: Context, accessory: Accessory) {
        val p = prefs(ctx)
        val k = key(accessory.slot)
        val worn = p.getString(k, null) == accessory.id
        p.edit().apply { if (worn) remove(k) else putString(k, accessory.id) }.apply()
        version.intValue++
    }

    /** Auto-wears a newly unlocked accessory if that slot is still empty. */
    fun wearIfSlotEmpty(ctx: Context, accessory: Accessory) {
        val p = prefs(ctx)
        val k = key(accessory.slot)
        if (p.getString(k, null) != null) return
        p.edit().putString(k, accessory.id).apply()
        version.intValue++
    }
}
