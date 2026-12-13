package app.reelblocker

/**
 * Pure decision logic for [BlockerService], kept free of Android types so it
 * can be unit-tested on the JVM.
 */
object DetectionLogic {

    /**
     * After we decide a Reels/Shorts surface is open in an app we fire BACK and
     * remember that app ("latched") so the burst of events that follows does not
     * fire BACK again. The latch used to live until the app reported a screen
     * without Reels. If that event never came (BACK failed, the user left the
     * app from inside Reels and came back into it) the service stayed convinced
     * it had already handled it and silently stopped blocking in that app. The
     * latch now expires on its own.
     */
    const val REELS_LATCH_MAX_MS = 5_000L

    fun isStillLatched(
        latchedPkg: String?,
        pkg: String,
        markedAtMs: Long,
        nowMs: Long
    ): Boolean =
        latchedPkg == pkg && nowMs - markedAtMs in 0 until REELS_LATCH_MAX_MS
}
