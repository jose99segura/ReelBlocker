package app.reelblocker

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * A companion accessory floating beside the mascot: it bobs gently on its own
 * rhythm and draws its [Accessory.Effect] (steam over the coffee, a warm
 * flicker behind the lantern, twinkles around the crystal).
 */
@Composable
fun CompanionItem(accessory: Accessory, modifier: Modifier = Modifier, animate: Boolean = true) {
    val t = rememberInfiniteTransition(label = "companion")
    val time by t.animateFloat(
        initialValue = 0f, targetValue = if (animate) 1f else 0.3f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "companion-time"
    )
    val bob = sin(time * 2 * PI).toFloat()
    Box(modifier.graphicsLayer { translationY = bob * size.height * 0.04f }) {
        if (accessory.effect == Accessory.Effect.WARM_GLOW || accessory.effect == Accessory.Effect.SPARKLE) {
            Canvas(Modifier.fillMaxSize()) { drawGlow(accessory.effect, time) }
        }
        Image(
            painter = painterResource(accessory.drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.BottomCenter)
        )
        when (accessory.effect) {
            Accessory.Effect.STEAM -> Canvas(Modifier.fillMaxSize()) { drawSteam(time) }
            Accessory.Effect.SPARKLE -> Canvas(Modifier.fillMaxSize()) { drawTwinkles(time) }
            else -> Unit
        }
    }
}

private fun DrawScope.drawGlow(effect: Accessory.Effect, time: Float) {
    // Candle-like flicker: two sines at odd speeds instead of a steady pulse.
    val flicker = 0.75f + 0.15f * sin(time * 2 * PI * 3).toFloat() + 0.1f * sin(time * 2 * PI * 7.3).toFloat()
    val color = if (effect == Accessory.Effect.WARM_GLOW) Color(0xFFFFB347) else Color(0xFFFF8FC8)
    val r = size.minDimension * 0.75f
    drawCircle(
        brush = Brush.radialGradient(listOf(color.copy(alpha = 0.55f * flicker), Color.Transparent), center = center, radius = r),
        radius = r, center = center
    )
}

/** Three soft wisps rising from the top of the mug, each on its own phase. */
private fun DrawScope.drawSteam(time: Float) {
    val w = size.width
    val h = size.height
    for (i in 0 until 3) {
        val phase = (time + i / 3f) % 1f
        val baseX = w * (0.36f + i * 0.1f)
        val startY = h * 0.18f
        val rise = h * 0.42f
        val path = Path()
        val steps = 12
        for (s in 0..steps) {
            val f = s / steps.toFloat()
            val y = startY - f * rise - phase * h * 0.12f
            val x = baseX + sin((f * 2.2f + phase * 2f + i) * PI).toFloat() * w * 0.05f
            if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        val alpha = sin(phase * PI).toFloat() * 0.55f
        drawPath(
            path, Color.White.copy(alpha = alpha),
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawTwinkles(time: Float) {
    val spots = listOf(Offset(0.12f, 0.2f), Offset(0.88f, 0.28f), Offset(0.2f, 0.85f), Offset(0.82f, 0.8f), Offset(0.5f, 0.02f))
    spots.forEachIndexed { i, o ->
        val a = abs(sin((time * 2f + i * 0.37f) * 2 * PI)).toFloat()
        drawStar(Offset(o.x * size.width, o.y * size.height), size.minDimension * 0.06f * (0.6f + 0.4f * a), Color.White.copy(alpha = a))
    }
}

/** Four-point sparkle. */
internal fun DrawScope.drawStar(c: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y - r)
        quadraticBezierTo(c.x, c.y, c.x + r, c.y)
        quadraticBezierTo(c.x, c.y, c.x, c.y + r)
        quadraticBezierTo(c.x, c.y, c.x - r, c.y)
        quadraticBezierTo(c.x, c.y, c.x, c.y - r)
        close()
    }
    drawPath(p, color)
}
