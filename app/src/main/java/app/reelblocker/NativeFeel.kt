package app.reelblocker

import android.content.Context
import android.os.Build
import android.util.LruCache
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ============================================================================
// What makes the app feel like part of Android: system haptics, the predictive
// back gesture, and sprites decoded before a screen needs them.
// ============================================================================

/** The system's own vibration patterns, with fallbacks for older versions. */
internal class Haptics(private val view: View) {
    /** Changing tab, segment or chart bar. */
    fun tick() = perform(HapticFeedbackConstants.CLOCK_TICK)

    /** One notch of a slider. */
    fun notch() = perform(
        if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_FREQUENT_TICK else HapticFeedbackConstants.CLOCK_TICK
    )

    fun toggle(on: Boolean) = perform(
        when {
            Build.VERSION.SDK_INT < 34 -> HapticFeedbackConstants.CLOCK_TICK
            on -> HapticFeedbackConstants.TOGGLE_ON
            else -> HapticFeedbackConstants.TOGGLE_OFF
        }
    )

    /** Something good and final: the egg wakes up, the shield is on. */
    fun confirm() = perform(
        if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS
    )

    private fun perform(effect: Int) { view.performHapticFeedback(effect) }
}

@Composable
internal fun rememberHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { Haptics(view) }
}

/**
 * A full screen over the tabs, shown while [target] is not null. It rises in,
 * shrinks out, and follows the finger during Android's back gesture.
 */
@Composable
internal fun <T : Any> Overlay(target: T?, onBack: () -> Unit, content: @Composable (T) -> Unit) {
    // The last target stays on screen while the exit animation runs.
    var last by remember { mutableStateOf(target) }
    if (target != null) last = target

    AnimatedVisibility(
        visible = target != null,
        enter = fadeIn(tween(200)) + slideInVertically(tween(320, easing = FastOutSlowInEasing)) { it / 14 },
        exit = fadeOut(tween(180)) + scaleOut(tween(220), targetScale = 0.94f)
    ) {
        val drag = remember { Animatable(0f) }
        val scope = rememberCoroutineScope()
        val back by rememberUpdatedState(onBack)
        PredictiveBackHandler(enabled = target != null) { progress ->
            try {
                progress.collect { drag.snapTo(it.progress) }
                back()
            } catch (e: CancellationException) {
                scope.launch { drag.animateTo(0f) }
                throw e
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val p = drag.value
                    scaleX = 1f - 0.1f * p
                    scaleY = scaleX
                    if (p > 0f) {
                        shape = RoundedCornerShape((32 * p).dp)
                        clip = true
                    }
                }
        ) { last?.let { content(it) } }
    }
}

/**
 * Decoded creature sprites (512 px, about 1 MB each). Decoding on first use
 * happens on the main thread and drops frames when eight appear at once, so
 * [prime] loads them in the background as soon as the app opens.
 */
internal object Sprites {
    private val cache = object : LruCache<Int, ImageBitmap>((Runtime.getRuntime().maxMemory() / 8).toInt()) {
        override fun sizeOf(key: Int, value: ImageBitmap) = value.width * value.height * 4
    }

    fun get(ctx: Context, id: Int): ImageBitmap =
        cache.get(id) ?: ImageBitmap.imageResource(ctx.resources, id).also { cache.put(id, it) }

    suspend fun prime(ctx: Context, ids: List<Int>) = withContext(Dispatchers.Default) {
        ids.distinct().forEach { get(ctx, it) }
    }
}
