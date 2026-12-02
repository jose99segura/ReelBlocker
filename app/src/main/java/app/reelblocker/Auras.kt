package app.reelblocker

import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import androidx.annotation.StringRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated glow behind the mascot, bought with coins in the shop. Drawn entirely in
 * code, so every aura works on every species and stage with no extra art.
 *
 * [sweep] adds a slowly rotating colour band; [particles] adds embers or petals
 * that rise ([Particles.RISE]) or stars that twinkle in place ([Particles.TWINKLE]).
 */
enum class Aura(
    val id: String,
    /** Price in coins in the shop ([Shop]). */
    val price: Int,
    @StringRes val nameRes: Int,
    val colors: List<Color>,
    val sweep: Boolean = false,
    val particles: Particles = Particles.NONE,
    val particleColor: Color = Color.White,
    /** Slowly turning light beams (the showier auras). */
    val rays: Boolean = false
) {
    EMBER("ember", 50, R.string.aura_ember,
        listOf(Color(0xFFFF8A3D), Color(0xFFE5391F)), particles = Particles.RISE, particleColor = Color(0xFFFFC07A)),
    OCEAN("ocean", 200, R.string.aura_ocean,
        listOf(Color(0xFF38D3E8), Color(0xFF2563EB), Color(0xFF14B8A6)), sweep = true),
    VIOLET("violet", 200, R.string.aura_violet,
        listOf(Color(0xFFB57BFF), Color(0xFF7C3AED))),
    SAKURA("sakura", 300, R.string.aura_sakura,
        listOf(Color(0xFFFFB3D1), Color(0xFFF472B6)), particles = Particles.RISE, particleColor = Color(0xFFFFD6E7)),
    GOLD("gold", 600, R.string.aura_gold,
        listOf(Color(0xFFFFE08A), Color(0xFFF5B301), Color(0xFFFFF4CC)), sweep = true,
        particles = Particles.TWINKLE, particleColor = Color(0xFFFFF4CC), rays = true),
    AURORA("aurora", 800, R.string.aura_aurora,
        listOf(Color(0xFF34F5A4), Color(0xFF22D3EE), Color(0xFF8B5CF6), Color(0xFF34F5A4)), sweep = true),
    GALAXY("galaxy", 1200, R.string.aura_galaxy,
        listOf(Color(0xFF6366F1), Color(0xFF1E1B4B), Color(0xFFC026D3)), sweep = true,
        particles = Particles.TWINKLE),
    PRISM("prism", 2500, R.string.aura_prism,
        listOf(Color(0xFFFF5E5E), Color(0xFFFFC145), Color(0xFF4ADE80), Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFFFF5E5E)),
        sweep = true, particles = Particles.TWINKLE, rays = true);

    enum class Particles { NONE, RISE, TWINKLE }

    companion object {
        fun byId(id: String?): Aura? = entries.firstOrNull { it.id == id }
    }
}

private const val PARTICLE_COUNT = 14

/** Deterministic pseudo-random in 0..1 for particle [i] and channel [k]. */
private fun rnd(i: Int, k: Int): Float {
    val x = sin((i * 12.9898 + k * 78.233)) * 43758.5453
    return (x - kotlin.math.floor(x)).toFloat()
}

/**
 * Soft silhouette of a sprite (alpha only, heavily blurred by down- then
 * up-scaling), so the aura hugs the creature instead of being a disc.
 */
private val glowMasks = HashMap<Int, android.graphics.Bitmap>()

fun auraGlowMask(ctx: android.content.Context, spriteRes: Int): android.graphics.Bitmap =
    glowMasks.getOrPut(spriteRes) {
        val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
        val src = android.graphics.BitmapFactory.decodeResource(ctx.resources, spriteRes, opts)
        // Work at 64 px with padding so the blur can spread past the outline.
        val n = 64
        val pad = 10
        val small = android.graphics.Bitmap.createScaledBitmap(src, n - 2 * pad, n - 2 * pad, true)
        src.recycle()
        val inner = IntArray((n - 2 * pad) * (n - 2 * pad))
        small.getPixels(inner, 0, n - 2 * pad, 0, 0, n - 2 * pad, n - 2 * pad)
        small.recycle()
        var alpha = FloatArray(n * n)
        for (y in 0 until n - 2 * pad) for (x in 0 until n - 2 * pad) {
            alpha[(y + pad) * n + (x + pad)] = (inner[y * (n - 2 * pad) + x] ushr 24) / 255f
        }
        // Three separable box-blur passes approximate a Gaussian: smooth, no steps.
        repeat(3) { alpha = boxBlur(alpha, n, 3) }
        val px = IntArray(n * n) { i ->
            val a = (alpha[i] * 1.8f).coerceAtMost(1f)
            ((a * 255).toInt() shl 24) or 0x00FFFFFF
        }
        val blurred = android.graphics.Bitmap.createBitmap(px, n, n, android.graphics.Bitmap.Config.ARGB_8888)
        android.graphics.Bitmap.createScaledBitmap(blurred, 256, 256, true).also { blurred.recycle() }
    }

/** Fraction of the mask that is padding around the sprite (see [auraGlowMask]). */
private const val MASK_PAD_FRACTION = 64f / 44f

private fun boxBlur(src: FloatArray, n: Int, r: Int): FloatArray {
    val tmp = FloatArray(n * n)
    val out = FloatArray(n * n)
    val span = 2 * r + 1
    for (y in 0 until n) for (x in 0 until n) {
        var sum = 0f
        for (k in -r..r) sum += src[y * n + (x + k).coerceIn(0, n - 1)]
        tmp[y * n + x] = sum / span
    }
    for (y in 0 until n) for (x in 0 until n) {
        var sum = 0f
        for (k in -r..r) sum += tmp[(y + k).coerceIn(0, n - 1) * n + x]
        out[y * n + x] = sum / span
    }
    return out
}

/**
 * Animated aura; size it larger than the mascot so the glow spills around it.
 * With [spriteRes] it also glows along the creature's silhouette;
 * [mascotFraction] is the mascot's size relative to this backdrop.
 */
@Composable
fun AuraBackdrop(
    aura: Aura,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    spriteRes: Int? = null,
    mascotFraction: Float = 0.62f
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val mask = androidx.compose.runtime.remember(spriteRes) {
        spriteRes?.let { auraGlowMask(ctx, it).asImageBitmap() }
    }
    val t = rememberInfiniteTransition(label = "aura")
    val pulse by t.animateFloat(
        initialValue = 0.8f, targetValue = if (animate) 1f else 0.8f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "aura-pulse"
    )
    val spin by t.animateFloat(
        initialValue = 0f, targetValue = if (animate) 360f else 0f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing)),
        label = "aura-spin"
    )
    val time by t.animateFloat(
        initialValue = 0f, targetValue = if (animate) 1f else 0.35f,
        animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing)),
        label = "aura-time"
    )
    Canvas(modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        drawAura(aura, pulse, spin, time, mask, mascotFraction)
    }
}

private fun DrawScope.drawAura(
    aura: Aura, pulse: Float, spin: Float, time: Float,
    mask: androidx.compose.ui.graphics.ImageBitmap?, mascotFraction: Float
) {
    val c = center
    val r = size.minDimension / 2f
    val colors = aura.colors
    // 1) Irregular haze: three soft blobs drifting around the centre, so the
    //    outline keeps changing shape instead of reading as a disc.
    for (i in 0 until 3) {
        val ang = Math.toRadians((spin * 0.5f + i * 120f).toDouble())
        val wobble = 0.16f + 0.06f * sin(time * 2 * PI + i * 2.1).toFloat()
        val bc = Offset(c.x + (cos(ang) * r * wobble).toFloat(), c.y + (sin(ang) * r * wobble * 0.8f).toFloat())
        val br = r * (0.62f + 0.06f * sin(time * 2 * PI * 1.3 + i).toFloat())
        val col = colors[i % colors.size]
        drawCircle(
            brush = Brush.radialGradient(
                0f to col.copy(alpha = 0.42f * pulse),
                0.6f to col.copy(alpha = 0.16f * pulse),
                1f to Color.Transparent,
                center = bc, radius = br
            ),
            radius = br, center = bc
        )
    }
    // 2) Light beams for the showiest auras.
    if (aura.rays) {
        rotate(spin * 0.6f, c) {
            for (k in 0 until 12) {
                rotate(k * 30f, c) {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(c.x, c.y)
                        lineTo(c.x - r * 0.07f, c.y - r)
                        lineTo(c.x + r * 0.07f, c.y - r)
                        close()
                    }
                    drawPath(path, colors[k % colors.size].copy(alpha = 0.22f * pulse))
                }
            }
        }
    }
    // 3) Rotating colour band.
    if (aura.sweep) {
        rotate(spin, c) {
            drawCircle(
                brush = Brush.sweepGradient(colors + colors.first(), center = c),
                radius = r, center = c, alpha = 0.3f * pulse
            )
        }
    }
    // Feather everything above into an organic falloff (no hard rim).
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color.Black, 0.4f to Color.Black.copy(alpha = 0.8f),
            0.72f to Color.Black.copy(alpha = 0.25f), 1f to Color.Transparent,
            center = c, radius = r
        ),
        radius = r, center = c, blendMode = BlendMode.DstIn
    )
    // 4) Glow hugging the creature's silhouette: a wide halo and a tight rim.
    if (mask != null) {
        val layers = listOf(
            Triple(1.18f + 0.04f * pulse, colors.getOrElse(1) { colors.first() }, 0.45f * pulse),
            Triple(1.04f, colors.first(), 0.6f * pulse)
        )
        for ((scale, color, alpha) in layers) {
            val s = size.minDimension * mascotFraction * scale * MASK_PAD_FRACTION
            drawImage(
                image = mask,
                srcOffset = androidx.compose.ui.unit.IntOffset.Zero,
                srcSize = androidx.compose.ui.unit.IntSize(mask.width, mask.height),
                dstOffset = androidx.compose.ui.unit.IntOffset((c.x - s / 2).toInt(), (c.y - s / 2).toInt()),
                dstSize = androidx.compose.ui.unit.IntSize(s.toInt(), s.toInt()),
                alpha = alpha,
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(color, BlendMode.SrcIn)
            )
        }
    }
    // 5) Particles on top, crisp.
    when (aura.particles) {
        Aura.Particles.NONE -> Unit
        Aura.Particles.RISE -> for (i in 0 until PARTICLE_COUNT) {
            val progress = (time * (0.6f + rnd(i, 1) * 0.8f) + rnd(i, 2)) % 1f
            val x = c.x + (rnd(i, 3) - 0.5f) * r * 1.6f + sin((progress * 2 * PI + i).toFloat()) * r * 0.06f
            val y = c.y + r * 0.75f - progress * r * 1.6f
            val a = sin(progress * PI).toFloat()
            drawCircle(aura.particleColor.copy(alpha = 0.9f * a), radius = r * (0.014f + rnd(i, 4) * 0.02f), center = Offset(x, y))
        }
        Aura.Particles.TWINKLE -> for (i in 0 until PARTICLE_COUNT) {
            val ang = rnd(i, 1) * 2 * PI
            val dist = r * (0.4f + rnd(i, 2) * 0.55f)
            val x = c.x + (cos(ang) * dist).toFloat()
            val y = c.y + (sin(ang) * dist).toFloat()
            val a = abs(sin((time * (1f + rnd(i, 3) * 2f) + rnd(i, 4)) * 2 * PI)).toFloat()
            drawStar(Offset(x, y), r * (0.025f + rnd(i, 5) * 0.03f) * (0.5f + 0.5f * a), aura.particleColor.copy(alpha = 0.95f * a))
        }
    }
}

/** Static aura for share cards (Android Canvas, no Compose). */
fun drawAuraStatic(
    canvas: android.graphics.Canvas, aura: Aura, cx: Float, cy: Float, r: Float,
    mask: android.graphics.Bitmap? = null, mascotPx: Float = 0f
) {
    val colors = aura.colors
    val layer = canvas.saveLayer(cx - r, cy - r, cx + r, cy + r, null)
    // Three offset blobs, like the animated haze frozen in time.
    for (i in 0 until 3) {
        val ang = Math.toRadians((40.0 + i * 120.0))
        val bx = cx + (cos(ang) * r * 0.17f).toFloat()
        val by = cy + (sin(ang) * r * 0.14f).toFloat()
        val br = r * 0.64f
        val col = colors[i % colors.size]
        canvas.drawCircle(bx, by, br, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                bx, by, br,
                intArrayOf(col.copy(alpha = 0.5f).toArgb(), col.copy(alpha = 0.18f).toArgb(), 0),
                floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP
            )
        })
    }
    if (aura.rays) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        for (k in 0 until 12) {
            canvas.save()
            canvas.rotate(k * 30f + 10f, cx, cy)
            p.color = colors[k % colors.size].copy(alpha = 0.22f).toArgb()
            canvas.drawPath(android.graphics.Path().apply {
                moveTo(cx, cy); lineTo(cx - r * 0.07f, cy - r); lineTo(cx + r * 0.07f, cy - r); close()
            }, p)
            canvas.restore()
        }
    }
    if (aura.sweep) {
        val cols = (colors + colors.first()).map { it.copy(alpha = 0.35f).toArgb() }.toIntArray()
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = SweepGradient(cx, cy, cols, null) })
    }
    canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
        shader = RadialGradient(
            cx, cy, r, intArrayOf(0xFF000000.toInt(), 0xCC000000.toInt(), 0x40000000, 0),
            floatArrayOf(0f, 0.4f, 0.72f, 1f), Shader.TileMode.CLAMP
        )
    })
    canvas.restoreToCount(layer)
    // Silhouette glow around the creature.
    if (mask != null && mascotPx > 0f) {
        listOf(1.18f to colors.getOrElse(1) { colors.first() }, 1.04f to colors.first()).forEach { (scale, col) ->
            val s = mascotPx * scale * MASK_PAD_FRACTION
            canvas.drawBitmap(
                mask, null, android.graphics.RectF(cx - s / 2, cy - s / 2, cx + s / 2, cy + s / 2),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = android.graphics.PorterDuffColorFilter(col.copy(alpha = 0.7f).toArgb(), PorterDuff.Mode.SRC_IN)
                }
            )
        }
    }
    if (aura.particles != Aura.Particles.NONE) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until PARTICLE_COUNT) {
            val ang = rnd(i, 1) * 2 * PI
            val dist = r * (0.4f + rnd(i, 2) * 0.55f)
            p.color = aura.particleColor.copy(alpha = 0.45f + 0.5f * rnd(i, 4)).toArgb()
            canvas.drawCircle(
                cx + (cos(ang) * dist).toFloat(), cy + (sin(ang) * dist).toFloat(),
                r * (0.012f + rnd(i, 5) * 0.016f), p
            )
        }
    }
}
