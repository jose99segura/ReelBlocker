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
        accentTint = Color(0xFFFB923C),
        tier = Tier.FREE
    ),
    DRAGON(
        id = "dragon",
        displayNameRes = R.string.mascot_species_dragon,
        accentTint = Color(0xFF7C3AED),
        tier = Tier.FREE
    ),
    TORTUGA(
        id = "tortuga",
        displayNameRes = R.string.mascot_species_turtle,
        accentTint = Color(0xFF059669),
        tier = Tier.PRO
    ),
    LOBO(
        id = "lobo",
        displayNameRes = R.string.mascot_species_wolf,
        accentTint = Color(0xFF475569),
        tier = Tier.PRO
    ),
    BUHO(
        id = "buho",
        displayNameRes = R.string.mascot_species_owl,
        accentTint = Color(0xFFA16207),
        tier = Tier.PRO
    ),

    // ---- New in 4.0 (Features.NEW_SPECIES). Working names; sprites are
    // placeholders (recolored copies) until the final art lands. ----
    FENIX(
        id = "fenix",
        displayNameRes = R.string.mascot_species_phoenix,
        accentTint = Color(0xFFE11D48),
        tier = Tier.PRO
    ),
    KRAKEN(
        id = "kraken",
        displayNameRes = R.string.mascot_species_kraken,
        accentTint = Color(0xFF0891B2),
        tier = Tier.PRO
    ),
    KITSUNE(
        id = "kitsune",
        displayNameRes = R.string.mascot_species_kitsune,
        accentTint = Color(0xFFC026D3),
        tier = Tier.PRO
    );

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
    }

    /** Huevo (nivel EGG) de la especie. Atajo de [spriteRes]. */
    @get:androidx.annotation.DrawableRes
    val eggRes: Int get() = spriteRes(MascotLevel.EGG)

    companion object {
        fun fromIdOrNull(id: String?): MascotSpecies? =
            entries.firstOrNull { it.id == id }

        val DEFAULT: MascotSpecies = CLASICA

        /** The species added in 4.0. */
        val NEW_IN_40: Set<MascotSpecies> get() = setOf(FENIX, KRAKEN, KITSUNE)

        /**
         * Species that exist for the user: every entry, minus the 4.0 ones while
         * [Features.NEW_SPECIES] is off. Use this, not `entries`, for pools,
         * counts and grids; `fromIdOrNull` still parses every id.
         */
        fun available(newSpecies: Boolean = Features.NEW_SPECIES): List<MascotSpecies> =
            entries.filter { newSpecies || it !in NEW_IN_40 }

        fun freeSpecies(): List<MascotSpecies> = available().filter { it.tier == Tier.FREE }
        fun proSpecies(): List<MascotSpecies> = available().filter { it.tier == Tier.PRO }
    }
}
