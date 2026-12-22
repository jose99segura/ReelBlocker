package app.reelblocker

import androidx.compose.ui.graphics.Color

/** Tier de monetización de una especie. */
enum class Tier { FREE, PRO }

/**
 * Especies coleccionables. Cada una se renderiza con sprites webp (render 3D)
 * por fase de evolución vía [spriteRes]; ya no se dibuja con Canvas.
 */
enum class MascotSpecies(
    val id: String,
    @androidx.annotation.StringRes val displayNameRes: Int,
    /** Color de acento usado en UI (inventario, racha, share, widget…). */
    val accentTint: Color,
    val tier: Tier
) {
    CLASICA(
        id = "clasica",
        displayNameRes = R.string.mascot_species_classic,
        accentTint = Color(0xFFD9A021),
        tier = Tier.FREE
    ),
    DRAGON(
        id = "dragon",
        displayNameRes = R.string.mascot_species_dragon,
        accentTint = Color(0xFF7C4DFF),
        tier = Tier.FREE
    ),
    TORTUGA(
        id = "tortuga",
        displayNameRes = R.string.mascot_species_turtle,
        accentTint = Color(0xFF6B9A2F),
        tier = Tier.PRO
    ),
    LOBO(
        id = "lobo",
        displayNameRes = R.string.mascot_species_wolf,
        accentTint = Color(0xFFE2622B),
        tier = Tier.PRO
    ),
    BUHO(
        id = "buho",
        displayNameRes = R.string.mascot_species_owl,
        accentTint = Color(0xFFA48D3A),
        tier = Tier.PRO
    ),

    // ---- New in 4.0 (Features.NEW_SPECIES). Working names; sprites are
    // placeholders (recolored copies) until the final art lands. ----
    FENIX(
        id = "fenix",
        displayNameRes = R.string.mascot_species_phoenix,
        accentTint = Color(0xFFD0391F),
        tier = Tier.PRO
    ),
    KRAKEN(
        id = "kraken",
        displayNameRes = R.string.mascot_species_kraken,
        accentTint = Color(0xFF1F8A7A),
        tier = Tier.PRO
    ),
    KITSUNE(
        id = "kitsune",
        displayNameRes = R.string.mascot_species_kitsune,
        accentTint = Color(0xFFB14CF0),
        tier = Tier.PRO
    ),

    /** Hatches only in rooms with friends; see [roomOnly]. Placeholder art too. */
    HIDRA(
        id = "hidra",
        displayNameRes = R.string.mascot_species_hydra,
        accentTint = Color(0xFF17A2A2),
        tier = Tier.PRO
    );

    /**
     * Never hatches for one user alone, so it is outside the personal pool,
     * its count and its stars. Raising it in a room leaves a stamp, and the
     * stamp is what discovers it in the Bestiary.
     */
    val roomOnly: Boolean get() = this == HIDRA

    /** One line of story, shown on the creature's page once discovered. */
    @get:androidx.annotation.StringRes
    val loreRes: Int
        get() = when (this) {
            CLASICA -> R.string.mascot_lore_classic
            DRAGON -> R.string.mascot_lore_dragon
            TORTUGA -> R.string.mascot_lore_turtle
            LOBO -> R.string.mascot_lore_wolf
            BUHO -> R.string.mascot_lore_owl
            FENIX -> R.string.mascot_lore_phoenix
            KRAKEN -> R.string.mascot_lore_kraken
            KITSUNE -> R.string.mascot_lore_kitsune
            HIDRA -> R.string.mascot_lore_hydra
        }

    val isPro: Boolean get() = tier == Tier.PRO

    /** Added in 4.0; shown with a "New" badge until collected. */
    val isNew: Boolean get() = this in NEW_IN_40

    /**
     * Sprite webp (render 3D) para esta especie en una fase de evolución.
     * Única fuente de verdad del arte; la consumen [MascotCanvas] y
     * [renderMascotBitmap].
     */
    @androidx.annotation.DrawableRes
    fun spriteRes(level: MascotLevel): Int = when (this) {
        CLASICA -> when (level) {
            MascotLevel.EGG -> R.drawable.mascot_clasica_egg
            MascotLevel.CRACKING -> R.drawable.mascot_clasica_cracking
            MascotLevel.HATCHLING -> R.drawable.mascot_clasica_hatchling
            MascotLevel.ADULT -> R.drawable.mascot_clasica_adult
        }
        DRAGON -> when (level) {
            MascotLevel.EGG -> R.drawable.mascot_dragon_egg
            MascotLevel.CRACKING -> R.drawable.mascot_dragon_cracking
            MascotLevel.HATCHLING -> R.drawable.mascot_dragon_hatchling
            MascotLevel.ADULT -> R.drawable.mascot_dragon_adult
        }
        TORTUGA -> when (level) {
            MascotLevel.EGG -> R.drawable.mascot_tortuga_egg
            MascotLevel.CRACKING -> R.drawable.mascot_tortuga_cracking
            MascotLevel.HATCHLING -> R.drawable.mascot_tortuga_hatchling
            MascotLevel.ADULT -> R.drawable.mascot_tortuga_adult
        }
        LOBO -> when (level) {
            MascotLevel.EGG -> R.drawable.mascot_lobo_egg
            MascotLevel.CRACKING -> R.drawable.mascot_lobo_cracking
            MascotLevel.HATCHLING -> R.drawable.mascot_lobo_hatchling
            MascotLevel.ADULT -> R.drawable.mascot_lobo_adult
        }
        BUHO -> when (level) {
            MascotLevel.EGG -> R.drawable.mascot_buho_egg
            MascotLevel.CRACKING -> R.drawable.mascot_buho_cracking
            MascotLevel.HATCHLING -> R.drawable.mascot_buho_hatchling
            MascotLevel.ADULT -> R.drawable.mascot_buho_adult
        }
        FENIX -> when (level) {
            MascotLevel.EGG -> R.drawable.mascot_fenix_egg
            MascotLevel.CRACKING -> R.drawable.mascot_fenix_cracking
            MascotLevel.HATCHLING -> R.drawable.mascot_fenix_hatchling
            MascotLevel.ADULT -> R.drawable.mascot_fenix_adult
        }
        KRAKEN -> when (level) {
            MascotLevel.EGG -> R.drawable.mascot_kraken_egg
            MascotLevel.CRACKING -> R.drawable.mascot_kraken_cracking
            MascotLevel.HATCHLING -> R.drawable.mascot_kraken_hatchling
            MascotLevel.ADULT -> R.drawable.mascot_kraken_adult
        }
        KITSUNE -> when (level) {
            MascotLevel.EGG -> R.drawable.mascot_kitsune_egg
            MascotLevel.CRACKING -> R.drawable.mascot_kitsune_cracking
            MascotLevel.HATCHLING -> R.drawable.mascot_kitsune_hatchling
            MascotLevel.ADULT -> R.drawable.mascot_kitsune_adult
        }
        HIDRA -> when (level) {
            MascotLevel.EGG -> R.drawable.mascot_hidra_egg
            MascotLevel.CRACKING -> R.drawable.mascot_hidra_cracking
            MascotLevel.HATCHLING -> R.drawable.mascot_hidra_hatchling
            MascotLevel.ADULT -> R.drawable.mascot_hidra_adult
        }
    }

    /** Huevo (nivel EGG) de la especie. Atajo de [spriteRes]. */
    @get:androidx.annotation.DrawableRes
    val eggRes: Int get() = spriteRes(MascotLevel.EGG)

    companion object {
        fun fromIdOrNull(id: String?): MascotSpecies? =
            entries.firstOrNull { it.id == id }

        val DEFAULT: MascotSpecies = CLASICA

        /** The species added in 4.0. */
        val NEW_IN_40: Set<MascotSpecies> get() = setOf(FENIX, KRAKEN, KITSUNE, HIDRA)

        /**
         * Species one user can raise: every entry but the room-only one, minus the 4.0 ones while
         * [Features.NEW_SPECIES] is off. Use this, not `entries`, for pools,
         * counts and grids; `fromIdOrNull` still parses every id.
         */
        fun available(newSpecies: Boolean = Features.NEW_SPECIES): List<MascotSpecies> =
            entries.filter { !it.roomOnly && (newSpecies || it !in NEW_IN_40) }

        /** Eggs a room can pick, the one that only hatches there first. */
        fun forRooms(): List<MascotSpecies> = entries.filter { it.roomOnly } + available()

        fun freeSpecies(): List<MascotSpecies> = available().filter { it.tier == Tier.FREE }
        fun proSpecies(): List<MascotSpecies> = available().filter { it.tier == Tier.PRO }
    }
}
