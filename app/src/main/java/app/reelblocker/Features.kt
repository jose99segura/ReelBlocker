package app.reelblocker

/**
 * Release switches for 4.0 (see docs/BUILD-4.0.md). Each new or hidden area
 * reads one flag here, so a piece that is not solid at the feature freeze can
 * be turned off without touching its code paths.
 */
object Features {
    /**
     * Coin shop, coin UI, auras, hats and companions. Off in 4.0 to keep the
     * release focused; coins still accrue silently and owned items are kept,
     * so turning it back on restores everything.
     */
    const val SHOP = false

    /** Optional Google sign-in, rooms, the shared nest and the weekly ranking. */
    const val SOCIAL = true

    /** The 6th–8th mascot species (all Pro). */
    const val NEW_SPECIES = true

    /**
     * "Your year with Basta!" card, notification and stories. Off in 4.0, which
     * ships in January; turn it back on for December 2027.
     */
    const val WRAPPED = false

    /** One-time "What's new in 4.0" screen after updating. */
    const val WHATS_NEW_40 = true
}
