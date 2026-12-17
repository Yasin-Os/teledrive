package com.awd.teledrive.ui.livebg

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal interface Scene { fun DrawScope.draw(t: Float) }
internal object NoScene : Scene { override fun DrawScope.draw(t: Float) = Unit }

private fun Color.a(v: Float) = copy(alpha = v.coerceIn(0f, 1f))
private const val TAU = 6.2831855f

/* ───────────────────────── 1. CLOUDS ───────────────────────── */

private fun cloudPath(base: RoundRect, vararg lobes: Triple<Float, Float, Float>) =
    Path().apply {                       // one path, same winding => one uniform union, no double alpha
        addRoundRect(base)
        lobes.forEach { (cx, cy, r) -> addOval(Rect(Offset(cx, cy), r)) }
    }

private val cloudPaths = listOf(  // unit space: width = 1
    cloudPath(RoundRect(0.02f, 0.26f, 0.98f, 0.44f, CornerRadius(0.09f)),
        Triple(0.27f, 0.27f, 0.15f), Triple(0.50f, 0.20f, 0.20f), Triple(0.74f, 0.28f, 0.13f)),
    cloudPath(RoundRect(0.00f, 0.28f, 1.00f, 0.46f, CornerRadius(0.09f)),
        Triple(0.22f, 0.30f, 0.12f), Triple(0.42f, 0.20f, 0.17f),
        Triple(0.62f, 0.24f, 0.15f), Triple(0.82f, 0.31f, 0.11f))
)

internal class CloudsScene(dark: Boolean, private val op: Float) : Scene {
    private class Cloud(
        val y: Float, val w: Float, val x0: Float, val speed: Float,
        val tone: Int, val rel: Float, val variant: Int, val phase: Float
    )

    private val clouds = listOf(
        // far
        Cloud(0.10f, 0.34f, 0.15f, 0.006f, 0, 0.55f, 0, 0.0f),
        Cloud(0.42f, 0.30f, 0.70f, 0.006f, 0, 0.55f, 1, 2.1f),
        // mid
        Cloud(0.22f, 0.46f, 0.55f, 0.010f, 1, 0.80f, 1, 4.0f),
        Cloud(0.60f, 0.44f, 0.20f, 0.009f, 1, 0.80f, 0, 1.3f),
        // near
        Cloud(0.34f, 0.70f, 0.85f, 0.014f, 2, 1.00f, 0, 3.2f),
        Cloud(0.78f, 0.62f, 0.35f, 0.013f, 2, 1.00f, 1, 5.5f),
    )
    private val tones = if (dark)
        listOf(Color(0xFF8FA8D6), Color(0xFFAFC4E8), Color(0xFFC9D8F2))
    else
        listOf(Color(0xFF9FB6DA), Color(0xFF86A2D0), Color(0xFF6F8FC4))
    private val glowColor = if (dark) Color(0xFF1B3A6B) else Color(0xFF8DB1E3)

    override fun DrawScope.draw(t: Float) {
        val w = size.width
        val h = size.height
        drawRect(
            Brush.verticalGradient(
                listOf(glowColor.a(0.5f * op), glowColor.a(0f)), startY = 0f, endY = h * 0.6f
            )
        )
        for (c in clouds) {
            val cw = c.w * w
            val travel = 1f + c.w
            val p = (c.x0 * travel + c.speed * t) % travel      // wraps off-screen to off-screen
            val left = (p - c.w) * w
            val top = c.y * h + sin(t * 0.12f + c.phase) * 0.006f * h
            withTransform({ translate(left, top); scale(cw, cw, Offset.Zero) }) {
                drawPath(cloudPaths[c.variant], tones[c.tone].a(c.rel * op))
            }
        }
    }
}

/* ───────────────────────── 2. AURORA ───────────────────────── */

internal class AuroraScene(dark: Boolean, private val op: Float) : Scene {
    private class Orb(
        val cx: Float, val cy: Float, val ax: Float, val ay: Float,
        val fx: Float, val fy: Float, val phase: Float, val r: Float, val ci: Int
    )

    private val wash = if (dark)
        listOf(Color(0xFF0A1A3A), Color(0xFF0D4256), Color(0xFF11707C))
    else
        listOf(Color(0xFF2B6C9E), Color(0xFF1F8FA0), Color(0xFF21A79B))
    private val orbColors = if (dark)
        listOf(Color(0xFF34E0C0), Color(0xFF55B8F5), Color(0xFF8AA2FF), Color(0xFF1FB5B0), Color(0xFF7BE8E0))
    else
        listOf(Color(0xFF1FA89A), Color(0xFF3B8FD9), Color(0xFF6A82E8), Color(0xFF1A9A9A), Color(0xFF3AB8B0))

    private val orbs = listOf(
        Orb(0.25f, 0.22f, 0.10f, 0.06f, 0.060f, 0.047f, 0.0f, 0.30f, 0),
        Orb(0.78f, 0.30f, 0.09f, 0.07f, 0.048f, 0.061f, 1.7f, 0.26f, 1),
        Orb(0.50f, 0.55f, 0.12f, 0.08f, 0.052f, 0.043f, 3.1f, 0.34f, 2),
        Orb(0.20f, 0.78f, 0.08f, 0.06f, 0.066f, 0.055f, 4.4f, 0.24f, 3),
        Orb(0.82f, 0.85f, 0.07f, 0.05f, 0.044f, 0.058f, 5.6f, 0.28f, 4),
    )

    override fun DrawScope.draw(t: Float) {
        val w = size.width
        val h = size.height
        val s = sin(t * 0.035f)
        drawRect(
            Brush.linearGradient(
                0f to wash[0].a(op),
                (0.5f + 0.2f * sin(t * 0.05f)) to wash[1].a(op),
                1f to wash[2].a(op),
                start = Offset(w * (0.5f + 0.5f * s), 0f),
                end = Offset(w * (0.5f - 0.5f * s), h)
            )
        )
        for (o in orbs) {
            val center = Offset(
                (o.cx + o.ax * sin(t * o.fx + o.phase)) * w,
                (o.cy + o.ay * cos(t * o.fy + o.phase * 1.3f)) * h
            )
            val r = o.r * w * (1f + 0.06f * sin(t * 0.45f + o.phase))
            val c = orbColors[o.ci]
            drawCircle(
                Brush.radialGradient(
                    listOf(c.a(0.9f * op), c.a(0.35f * op), c.a(0f)), center = center, radius = r
                ),
                radius = r, center = center
            )
        }
    }
}

/* ───────────────────────── 3. STARRY NIGHT ───────────────────────── */

internal class StarsScene(
    area: Size, density: Float, dark: Boolean, private val op: Float
) : Scene {
    private class Star(
        val x: Float, val y: Float, val r: Float, val phase: Float,
        val omega: Float, val base: Float, val ci: Int, val bright: Boolean
    )

    private val palette = if (dark)
        listOf(Color.White, Color(0xFFCFE0FF), Color(0xFFFFE8C2))
    else
        listOf(Color(0xFF1F3560), Color(0xFF2C4A85), Color(0xFF3B5A99))
    private val wash: Brush? = if (dark)
        Brush.verticalGradient(listOf(Color(0xFF030816).a(op), Color(0xFF0B1A38).a(op * 0.5f)))
    else null
    private val stars: List<Star>

    init {
        val rnd = Random(42)  // fixed seed: same sky every launch
        val areaDp2 = (area.width / density) * (area.height / density)
        val count = (areaDp2 / 288_000f * 64f).toInt().coerceIn(18, 80)
        stars = List(count) { i ->
            val bright = i % 9 == 0
            Star(
                x = rnd.nextFloat(), y = rnd.nextFloat(),
                r = (if (bright) 1.5f + rnd.nextFloat() * 0.6f else 0.5f + rnd.nextFloat() * 0.9f) * density,
                phase = rnd.nextFloat() * TAU,
                omega = TAU / (3.5f + rnd.nextFloat() * 5.5f),   // 3.5–9 s period
                base = 0.6f + 0.4f * rnd.nextFloat(),
                ci = rnd.nextInt(palette.size),
                bright = bright
            )
        }
    }

    override fun DrawScope.draw(t: Float) {
        wash?.let { drawRect(it) }
        val w = size.width
        val h = size.height
        for (s in stars) {
            val b = 0.5f + 0.5f * sin(t * s.omega + s.phase)
            val alpha = s.base * (0.35f + 0.65f * b) * op
            val c = palette[s.ci]
            val center = Offset(s.x * w, s.y * h)
            val r = s.r * (0.85f + 0.15f * b)
            if (s.bright) {
                val halo = r * 4f
                drawCircle(
                    Brush.radialGradient(listOf(c.a(alpha * 0.5f), c.a(0f)), center, halo),
                    radius = halo, center = center
                )
            }
            drawCircle(c.a(alpha), r, center)
        }
    }
}

/* ───────────────────────── 4. WAVES ───────────────────────── */

internal class WavesScene(
    area: Size, private val density: Float, dark: Boolean, op: Float
) : Scene {
    private class Layer(
        val base: Float, val amp: Float, val wl: Float,
        val speed: Float, val phase: Float, val brush: Brush
    )

    private val path = Path() // reused every frame, no allocations
    private val layers: List<Layer>

    init {
        val colors = if (dark)
            listOf(Color(0xFF2C6FA8), Color(0xFF3A8FC2), Color(0xFF5BB5D6))
        else
            listOf(Color(0xFF3E78A8), Color(0xFF4C93BE), Color(0xFF62AFCF))
        val rel = floatArrayOf(0.50f, 0.70f, 0.95f)
        val base = floatArrayOf(0.800f, 0.855f, 0.910f)
        val ampDp = floatArrayOf(12f, 9f, 7f)
        val wl = floatArrayOf(1.30f, 0.95f, 0.70f)
        val speed = floatArrayOf(0.18f, -0.25f, 0.32f)   // alternating direction
        val phase = floatArrayOf(0f, 1.7f, 3.1f)
        layers = List(3) { i ->
            Layer(
                base[i], ampDp[i] * density, wl[i], speed[i], phase[i],
                Brush.verticalGradient(
                    listOf(colors[i].a(rel[i] * op), colors[i].a(rel[i] * op * 0.35f)),
                    startY = base[i] * area.height - 20f * density,
                    endY = area.height
                )
            )
        }
    }

    override fun DrawScope.draw(t: Float) {
        val w = size.width
        val h = size.height
        val steps = 48
        for (l in layers) {
            val base = l.base * h + sin(t * 0.314f + l.phase) * 7f * density // slow rise & fall (20 s)
            path.rewind()
            for (i in 0..steps) {
                val x = w * i / steps
                val k = TAU * x / (l.wl * w)
                val y = base +
                    l.amp * sin(k + l.speed * t + l.phase) +
                    l.amp * 0.35f * sin(k * 1.9f - l.speed * 0.7f * t + l.phase * 2f)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.lineTo(w, h); path.lineTo(0f, h); path.close()
            drawPath(path, l.brush)
        }
    }
}
