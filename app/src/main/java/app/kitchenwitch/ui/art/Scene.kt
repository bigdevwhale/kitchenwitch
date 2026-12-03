package app.kitchenwitch.ui.art

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.runtime.withFrameMillis
import app.kitchenwitch.BuildConfig
import app.kitchenwitch.domain.Rand
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin

/** The light outside: 0 night, 1 day; in between at dawn and dusk. */
fun daylight(now: Long, sunrise: Long, sunset: Long): Float {
    val h = java.time.LocalTime.now().let { it.hour + it.minute / 60f }
    if (sunrise <= 0 || sunset <= 0) return when { h < 6 || h >= 18.5f -> 0f; h < 7.5f -> (h - 6) / 1.5f; h > 17 -> (18.5f - h) / 1.5f; else -> 1f }
    val hour = 3600_000f
    return when {
        now < sunrise - hour / 2 || now > sunset + hour / 2 -> 0f
        now < sunrise + hour -> ((now - (sunrise - hour / 2)) / (1.5f * hour)).coerceIn(0f, 1f)
        now > sunset - hour -> (((sunset + hour / 2) - now) / (1.5f * hour)).coerceIn(0f, 1f)
        else -> 1f
    }
}

/** Seconds since the scene appeared; frozen at 0 in screenshot builds. */
@Composable
fun clock(): Float {
    val t by produceState(0f) { if (BuildConfig.SHOTS) return@produceState; val start = withFrameMillis { it }; while (true) withFrameMillis { value = (it - start) / 1000f } }
    return t
}

/**
 * The kitchen window: a painted arched frame onto a painted pine forest, under the real moon and the real weather drawn in
 * code, fog drifting, fireflies at night. Sky, forest and weather are drawn into the panes only (art_window_mask). On the
 * sill, between the painted rosemary and books: candles, a cauldron that glows and steams, a jar of fireflies.
 * Drawn in a 360 × 262 space and scaled to the width.
 */
@Composable
fun WindowScene(phase: Double, weather: String, light: Float, modifier: Modifier = Modifier) {
    val t = clock()
    val stars = remember { val q = Rand(7); List(44) { floatArrayOf(44 + q.next() * 272, 14 + q.next() * 110, .4f + q.next(), q.next() * 6f) } }
    val flies = remember { val q = Rand(3); List(9) { floatArrayOf(60 + q.next() * 240, 140 + q.next() * 70, q.next() * 6f, 4 + q.next() * 4) } }
    val drops = remember { val q = Rand(5); List(70) { floatArrayOf(q.next() * 360, q.next() * 240, .6f + q.next() * .6f) } }
    Canvas(modifier.fillMaxWidth().aspectRatio(360f / 262f)) {
        val k = size.width / 360f
        val night = 1f - light
        val grey = when (weather) { "OVERCAST", "RAIN", "STORM" -> .55f; "CLOUDY", "SNOW" -> .3f; "FOG" -> .45f; else -> 0f }
        drawIntoCanvas { it.saveLayer(Rect(Offset.Zero, size), Paint()) }
        scale(k, k, Offset.Zero) {
            val skyTop = lerp(lerp(Color(0xFF06110D), Color(0xFF5E8270), light), Color(0xFF5A665E), grey * light)
            val skyBot = lerp(lerp(Color(0xFF1A3A30), Color(0xFFE2C98E), light), Color(0xFFA0A89A), grey * light)
            drawRect(Brush.verticalGradient(listOf(skyTop, skyBot), 0f, 236f), Offset.Zero, Size(360f, 262f))
            if (night > .3f && grey < .5f) stars.forEach { s -> drawCircle(Color.White.copy(alpha = (night * (.35f + .45f * (.5f + .5f * sin(t * 1.3f + s[3])))).coerceIn(0f, 1f)), s[2], Offset(s[0], s[1])) }
            if (grey < .5f) {
                drawCircle(Brush.radialGradient(listOf(Color(0xFFF4ECD0).copy(alpha = .35f * (.4f + .6f * night)), Color.Transparent), Offset(248f, 62f), 56f), 56f, Offset(248f, 62f))
                moon(Offset(248f, 62f), 20f, phase, Color(0xFFF4ECD0), lerp(Color(0xFF1D3A30), Color(0xFF7E9A86), light))
            }
            if (grey > 0f) for (i in 0 until 5) {
                val cx = ((i * 83f + t * (4 + i)) % 420f) - 30f; val cy = 30f + (i * 23) % 60
                drawOval(Color(0xFFCAD3CC).copy(alpha = grey * (.35f + .25f * light)), Offset(cx - 60, cy - 14), Size(120f, 28f))
            }
            val fog = if (weather == "FOG") 2.2f else 1f
            drawOval(Color(0xFFD8EADF).copy(alpha = (.12f + .1f * light) * fog), Offset(-10f + 30 * sin(t / 7f), 150f), Size(300f, 20f))
            // the forest, darkened by night and greyed by bad weather
            val shade = lerp(Color(0xFF0E2A20), Color(0xFF5A665E), grey * light).copy(alpha = (.78f * night + .25f * grey * light).coerceIn(0f, .85f))
            picture(Images.forest, Offset(0f, -4f), Size(360f, 240f), shade = shade)
            if (night > .4f && weather !in setOf("RAIN", "STORM", "SNOW")) flies.forEach { f ->
                val a = (.5f + .5f * sin(t * 2 * PI.toFloat() / f[3] + f[2])).coerceIn(0f, 1f) * night
                val p = Offset(f[0] + 6 * sin(t / f[3] * 2 + f[2]), f[1] - 8 * sin(t / f[3] * 1.3f + f[2]))
                drawCircle(Color(0xFFFFE39A).copy(alpha = a * .35f), 5f, p); drawCircle(Color(0xFFFFE39A).copy(alpha = a), 1.6f, p)
            }
            drawOval(Color(0xFFD8EADF).copy(alpha = (.14f + .14f * light) * fog), Offset(-20f + 40 * sin(t / 9f + 1), 204f), Size(400f, 30f))
            drawOval(Color(0xFFD8EADF).copy(alpha = (.08f + .08f * light) * fog), Offset(-40f + 30 * sin(t / 5f), 190f), Size(200f, 18f))
            when (weather) {
                "RAIN", "STORM" -> drops.forEach { d -> val y = (d[1] + t * 220 * d[2]) % 250f; val x = d[0] - y * .12f
                    drawLine(Color(0xFFCFE0E8).copy(alpha = .35f), Offset(x, y), Offset(x - 2.4f, y + 10f), 1f) }
                "SNOW" -> drops.forEach { d -> val y = (d[1] + t * 18 * d[2]) % 250f; val x = d[0] + 6 * sin(t * d[2] + d[1])
                    drawCircle(Color.White.copy(alpha = .8f), 1.1f + d[2], Offset(x, y)) }
            }
            if (weather == "STORM" && (t % 9f) in 4.0f..4.12f) drawRect(Color.White.copy(alpha = .35f), Offset.Zero, Size(360f, 262f))
        }
        picture(Images.windowMask, blend = BlendMode.DstIn)
        drawIntoCanvas { it.restore() }
        picture(Images.window)
        scale(k, k, Offset.Zero) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFFF2B45A).copy(alpha = .22f), Color.Transparent), Offset(180f, 230f), 90f), 90f, Offset(180f, 230f))
            candles(90f, t); cauldron(180f, t); fireflyJar(240f, t, night)
        }
    }
}

private fun DrawScope.flame(cx: Float, base: Float, t: Float, seed: Float, s: Float = 1f) {
    val f = 1f + .08f * sin(t * 9 + seed) + .05f * sin(t * 23 + seed * 2)
    val sway = 1.2f * sin(t * 5 + seed)
    val h = 12f * s * f
    val p = Path().apply { moveTo(cx + sway, base - h); cubicTo(cx + 3.9f * s, base - h * .5f, cx + 3.9f * s, base - 1, cx, base); cubicTo(cx - 3.9f * s, base - 1, cx - 3.9f * s, base - h * .5f, cx + sway, base - h) }
    drawPath(p, Color(0xFFFFC760))
    drawCircle(Color(0xFFFFF4CC), 1.6f * s, Offset(cx, base - 3.5f * s))
}

/** Where the painted sill's top is, in the scene's 360 × 262 space. */
private const val SILL = 231f

/** Three painted candles of falling height; the flames and their light are drawn live on the wicks. */
private fun DrawScope.candles(x: Float, t: Float) {
    val pulse = .85f + .15f * sin(t * 3)
    drawCircle(Brush.radialGradient(listOf(Color(0xFFF2B45A).copy(alpha = .45f * pulse), Color.Transparent), Offset(x + 16, 198f), 42f), 42f, Offset(x + 16, 198f))
    val img = Images.candle; val aspect = img.width.toFloat() / img.height * 1.15f
    var cx = x
    listOf(30f, 24f, 19f).forEachIndexed { i, h ->
        val w = h * aspect
        picture(img, Offset(cx, SILL - h), Size(w, h))
        flame(cx + w / 2, SILL - h + 1f, t, i * 1.7f)
        cx += w + 1.5f
    }
}

/** The painted cauldron; its brew breathes green light, bubbles and steams. */
private fun DrawScope.cauldron(x: Float, t: Float) {
    val pulse = .7f + .3f * sin(t * 2)
    val img = Images.cauldron; val w = 66f; val h = w * img.height / img.width; val top = SILL + 6f - h
    val brew = top + h * .12f
    drawOval(Brush.radialGradient(listOf(Color(0xFF9DF0B4).copy(alpha = .5f * pulse), Color.Transparent), Offset(x, brew), 44f), Offset(x - 44, brew - 16), Size(88f, 32f))
    picture(img, Offset(x - w / 2, top), Size(w, h))
    drawOval(Color(0xFFB8F5C8).copy(alpha = .12f + .12f * pulse), Offset(x - 22, brew - 3), Size(44f, 6f))
    for (i in 0 until 3) {
        val ph = ((t + i * 1.2f) % 3.6f) / 3.6f
        val a = (if (ph < .3f) ph / .3f else (1 - ph) / .7f) * .35f
        val dx = -10f + i * 11f; val y = brew - 2f - ph * 26f
        drawPath(Path().apply { moveTo(x + dx, y); quadraticTo(x + dx - 6, y - 8, x + dx, y - 16); quadraticTo(x + dx + 6, y - 24, x + dx, y - 32) },
            Color(0xFFDFEEE4).copy(alpha = a), style = Stroke(3f, cap = StrokeCap.Round))
    }
    for (i in 0 until 2) { val ph = ((t + i * 1.1f) % 2.4f) / 2.4f; drawCircle(Color(0xFFC8F5D4).copy(alpha = if (ph < .5f) ph * 2 else (1 - ph) * 2), 2f - i * .4f, Offset(x - 8 + i * 17, brew + 1 - ph * 8)) }
}

/** The shelf's painted jar with fireflies blinking inside. */
private fun DrawScope.fireflyJar(x: Float, t: Float, night: Float) {
    val glow = .5f + .5f * night
    val img = Images.jar; val w = 25f; val h = w * img.height / img.width; val top = SILL - h
    drawCircle(Brush.radialGradient(listOf(Color(0xFFF2B45A).copy(alpha = .4f * glow), Color.Transparent), Offset(x + w / 2, top + h * .65f), 28f), 28f, Offset(x + w / 2, top + h * .65f))
    listOf(Triple(.3f, .62f, 0f), Triple(.66f, .78f, 1.4f), Triple(.55f, .5f, 2.6f)).forEach { (fx, fy, d) ->
        val a = (.2f + .8f * (.5f + .5f * sin(t * 1.3f + d))) * glow
        val p = Offset(x + fx * w + 2 * sin(t + d), top + fy * h - 2 * sin(t * .8f + d))
        drawCircle(Color(0xFFFFE39A).copy(alpha = a * .4f), 4f, p); drawCircle(Color(0xFFFFE39A).copy(alpha = a), 1.5f, p)
    }
    picture(img, Offset(x, top), Size(w, h))
}

/** Fireflies drifting over the whole screen, and two slow bands of mist. Purely decoration; it never takes a touch. */
@Composable
fun Fireflies(modifier: Modifier = Modifier) {
    val t = clock()
    val flies = remember { val q = Rand(31); List(7) { floatArrayOf(q.next(), q.next(), 6 + q.next() * 6, q.next() * 7, q.next() * 60 - 30, -q.next() * 60) } }
    Canvas(modifier) {
        drawOval(Brush.radialGradient(listOf(Color(0xFFCFE6D8).copy(alpha = .05f), Color.Transparent)), Offset(-size.width * .3f + size.width * .18f * sin(t / 22f), size.height * .1f), Size(size.width * 1.6f, 140f))
        drawOval(Brush.radialGradient(listOf(Color(0xFFCFE6D8).copy(alpha = .05f), Color.Transparent)), Offset(-size.width * .3f - size.width * .18f * sin(t / 30f), size.height * .6f), Size(size.width * 1.6f, 140f))
        flies.forEach { f ->
            // Each one glows for a moment while it drifts, then goes fully dark for the rest of its cycle.
            val ph = ((t + f[3]) % (f[2] * 1.6f)) / f[2]
            if (ph >= 1f) return@forEach
            val a = sin(ph * PI.toFloat()).let { it * it }
            val p = Offset(f[0] * size.width + f[4] * density * ph, f[1] * size.height + f[5] * density * ph)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFD27A).copy(alpha = a * .45f), Color.Transparent), p, 9f * density), 9f * density, p)
            drawCircle(Color(0xFFFFF1C2).copy(alpha = a), 1.8f * density, p)
        }
    }
}
