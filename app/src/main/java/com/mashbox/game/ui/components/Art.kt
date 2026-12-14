package com.mashbox.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mashbox.game.data.Category
import com.mashbox.game.data.ContainerType
import com.mashbox.game.data.Rarity
import com.mashbox.game.ui.Ink
import kotlin.math.cos
import kotlin.math.sin

fun hsv(h: Float, s: Float, v: Float): Color =
    Color(android.graphics.Color.HSVToColor(floatArrayOf(((h % 360f) + 360f) % 360f, s, v)))

/** Для «Особой» редкости цвет переливается. */
fun Rarity.liveColor(t: Float): Color = if (this == Rarity.SPECIAL) hsv(t * 90f, 0.6f, 1f) else color

val AvatarColors = listOf(
    Color(0xFF4F8CFF), Color(0xFFFF6B6B), Color(0xFF2ECC71),
    Color(0xFFFFB400), Color(0xFFB45CFF), Color(0xFF00C2C7)
)

@Composable
fun Avatar(index: Int, dp: Dp, modifier: Modifier = Modifier) {
    val c = AvatarColors[index.mod(AvatarColors.size)]
    Canvas(modifier.size(dp)) {
        val s = size.minDimension
        drawCircle(Brush.verticalGradient(listOf(c.shade(1.2f), c.shade(0.8f))))
        val circle = Path().apply { addOval(Rect(Offset.Zero, Size(s, s))) }
        clipPath(circle) {
            drawCircle(Color.White, s * 0.2f, Offset(s * 0.5f, s * 0.38f))
            drawCircle(Color.White, s * 0.34f, Offset(s * 0.5f, s * 0.98f))
        }
        drawCircle(Ink, s * 0.48f, style = Stroke(s * 0.04f))
    }
}

@Composable
fun ContainerArt(
    type: ContainerType,
    modifier: Modifier = Modifier,
    open: Float = 0f,
    glow: Float = 0f,
    inner: Color = Color.White,
    phase: Float = 0f
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val main = if (type == ContainerType.UNIQUE) hsv(phase * 360f, 0.55f, 0.9f) else type.main
        val dark = main.shade(0.55f)
        val light = main.shade(1.25f)
        val dx = w * 0.12f
        val dy = h * 0.07f
        val fl = w * 0.03f
        val fr = w - dx - w * 0.03f
        val ft = dy + h * 0.02f
        val fb = h * 0.94f
        val fw = fr - fl

        // свечение
        if (glow > 0f) {
            val ctr = Offset(w / 2, h / 2)
            drawCircle(
                Brush.radialGradient(listOf(type.accent.copy(alpha = (0.6f * glow).coerceIn(0f, 1f)), Color.Transparent), center = ctr, radius = w * 0.8f),
                w * 0.8f, ctr
            )
        }
        // тень на земле
        drawOval(Color.Black.copy(alpha = 0.18f), Offset(fl, fb - h * 0.015f), Size(fw + dx, h * 0.06f))

        // верхняя грань
        val top = Path().apply { moveTo(fl, ft); lineTo(fl + dx, ft - dy); lineTo(fr + dx, ft - dy); lineTo(fr, ft); close() }
        drawPath(top, Brush.horizontalGradient(listOf(light, light.shade(1.1f))))
        drawPath(top, dark.shade(0.6f), style = Stroke(w * 0.01f))
        // боковая грань
        val side = Path().apply { moveTo(fr, ft); lineTo(fr + dx, ft - dy); lineTo(fr + dx, fb - dy); lineTo(fr, fb); close() }
        drawPath(side, Brush.verticalGradient(listOf(dark.shade(1.1f), dark.shade(0.7f)), startY = ft - dy, endY = fb))
        drawPath(side, dark.shade(0.5f), style = Stroke(w * 0.01f))

        // внутренность + лучи
        if (open > 0f) {
            drawRect(
                Brush.radialGradient(
                    listOf(Color.White, inner, inner.shade(0.5f)),
                    center = Offset((fl + fr) / 2, (ft + fb) / 2), radius = fw * 0.9f
                ),
                Offset(fl, ft), Size(fw, fb - ft)
            )
        }
        if (open > 0.15f) {
            val cx = (fl + fr) / 2
            val y0 = ft + (fb - ft) * 0.35f
            for (k in -2..2) {
                val p = Path().apply {
                    moveTo(cx - fw * 0.08f, y0)
                    lineTo(cx + k * fw * 0.5f - fw * 0.12f, -h * 0.5f)
                    lineTo(cx + k * fw * 0.5f + fw * 0.12f, -h * 0.5f)
                    lineTo(cx + fw * 0.08f, y0); close()
                }
                drawPath(p, Brush.verticalGradient(listOf(Color.Transparent, inner.copy(alpha = 0.4f * open)), startY = -h * 0.5f, endY = y0))
            }
        }

        // створки
        fun half(x0: Float, wd: Float, ribs: List<Float>, handle: Float) {
            if (wd <= 1f) return
            drawRect(Brush.verticalGradient(listOf(light, main, dark), startY = ft, endY = fb), Offset(x0, ft), Size(wd, fb - ft))
            for (r in ribs) {
                val x = x0 + wd * r
                drawLine(dark.shade(0.7f), Offset(x, ft + h * 0.02f), Offset(x, fb - h * 0.02f), strokeWidth = w * 0.012f)
                drawLine(light.copy(alpha = 0.6f), Offset(x + w * 0.01f, ft + h * 0.02f), Offset(x + w * 0.01f, fb - h * 0.02f), strokeWidth = w * 0.006f)
            }
            val hx = x0 + wd * handle
            drawRoundRect(Color(0xFF222222), Offset(hx - w * 0.012f, ft + (fb - ft) * 0.4f), Size(w * 0.024f, (fb - ft) * 0.2f), CornerRadius(w * 0.01f))
            drawRect(dark.shade(0.6f), Offset(x0, ft), Size(wd, fb - ft), style = Stroke(w * 0.012f))
        }
        val c = 1f - open
        val halfW = fw / 2 * c
        half(fl, halfW, listOf(0.4f, 0.8f), 0.93f)
        half(fr - halfW, halfW, listOf(0.2f, 0.6f), 0.07f)

        // «звёзды» редкости контейнера на верхней балке
        if (open < 0.2f) {
            val n = type.ordinal + 1
            for (i in 0 until n) {
                drawCircle(type.accent, w * 0.014f, Offset((fl + fr) / 2 + (i - (n - 1) / 2f) * w * 0.05f, ft + h * 0.03f))
            }
        }
    }
}

@Composable
fun ItemIcon(rarity: Rarity, category: Category, dp: Dp, modifier: Modifier = Modifier, locked: Boolean = false, glow: Boolean = true) {
    Canvas(modifier.size(dp)) {
        val s = size.minDimension
        fun P(x: Float, y: Float) = Offset(x * s, y * s)
        val brush: Brush = when {
            locked -> SolidColor(Color(0xFFCBD0DB))
            rarity == Rarity.SPECIAL -> Brush.sweepGradient(
                listOf(Color(0xFF00E5FF), Color(0xFFB45CFF), Color(0xFFFF4D6D), Color(0xFFFFB400), Color(0xFF4CD964), Color(0xFF00E5FF)),
                Offset(s / 2, s / 2)
            )
            else -> Brush.verticalGradient(listOf(rarity.color.shade(1.2f), rarity.dark), startY = 0f, endY = s)
        }
        val outline = if (locked) Color(0xFF9AA3AE) else Ink
        val sw = s * 0.03f
        if (glow && !locked) {
            drawCircle(Brush.radialGradient(listOf(rarity.color.copy(alpha = 0.35f), Color.Transparent), center = Offset(s / 2, s / 2), radius = s * 0.5f), s * 0.5f)
        }
        when (category) {
            Category.WEAPON -> rotate(40f, Offset(s / 2, s / 2)) {
                val blade = Path().apply {
                    moveTo(s * .5f, s * .06f); lineTo(s * .6f, s * .2f); lineTo(s * .6f, s * .62f)
                    lineTo(s * .4f, s * .62f); lineTo(s * .4f, s * .2f); close()
                }
                drawPath(blade, brush)
                drawPath(blade, outline, style = Stroke(sw, join = StrokeJoin.Round))
                drawRoundRect(brush, P(.26f, .62f), Size(s * .48f, s * .07f), CornerRadius(s * .03f))
                drawRoundRect(outline, P(.26f, .62f), Size(s * .48f, s * .07f), CornerRadius(s * .03f), style = Stroke(sw))
                drawRect(brush, P(.46f, .69f), Size(s * .08f, s * .17f))
                drawRect(outline, P(.46f, .69f), Size(s * .08f, s * .17f), style = Stroke(sw))
                drawCircle(brush, s * .05f, P(.5f, .9f))
                drawCircle(outline, s * .05f, P(.5f, .9f), style = Stroke(sw))
            }
            Category.ARMOR -> {
                val p = Path().apply {
                    moveTo(s * .2f, s * .15f); lineTo(s * .8f, s * .15f); lineTo(s * .8f, s * .5f)
                    cubicTo(s * .8f, s * .7f, s * .6f, s * .85f, s * .5f, s * .92f)
                    cubicTo(s * .4f, s * .85f, s * .2f, s * .7f, s * .2f, s * .5f); close()
                }
                drawPath(p, brush)
                drawPath(p, outline, style = Stroke(sw, join = StrokeJoin.Round))
                drawLine(outline, P(.5f, .28f), P(.5f, .74f), strokeWidth = s * .05f)
                drawLine(outline, P(.33f, .42f), P(.67f, .42f), strokeWidth = s * .05f)
            }
            Category.GADGET -> {
                drawLine(outline, P(.5f, .25f), P(.5f, .12f), strokeWidth = s * .03f)
                drawCircle(brush, s * .05f, P(.5f, .11f))
                drawRoundRect(brush, P(.2f, .25f), Size(s * .6f, s * .5f), CornerRadius(s * .08f))
                drawRoundRect(outline, P(.2f, .25f), Size(s * .6f, s * .5f), CornerRadius(s * .08f), style = Stroke(sw))
                drawCircle(Color(0xFF1B2030), s * .17f, P(.5f, .5f))
                drawCircle(Color(0xFF6FD0FF), s * .09f, P(.46f, .47f))
                drawCircle(outline, s * .03f, P(.3f, .67f))
                drawCircle(outline, s * .03f, P(.7f, .67f))
            }
            Category.CHARM -> {
                val g = Path().apply {
                    moveTo(s * .3f, s * .25f); lineTo(s * .7f, s * .25f); lineTo(s * .85f, s * .42f)
                    lineTo(s * .5f, s * .85f); lineTo(s * .15f, s * .42f); close()
                }
                drawPath(g, brush)
                drawPath(g, outline, style = Stroke(sw, join = StrokeJoin.Round))
                drawLine(outline, P(.15f, .42f), P(.85f, .42f), strokeWidth = sw)
                drawLine(outline, P(.3f, .25f), P(.4f, .42f), strokeWidth = sw)
                drawLine(outline, P(.4f, .42f), P(.5f, .85f), strokeWidth = sw)
                drawLine(outline, P(.7f, .25f), P(.6f, .42f), strokeWidth = sw)
                drawLine(outline, P(.6f, .42f), P(.5f, .85f), strokeWidth = sw)
            }
        }
    }
}

@Composable
fun Rays(color: Color, t: Float, count: Int, alpha: Float, modifier: Modifier = Modifier) {
    if (alpha <= 0f) return
    Canvas(modifier) {
        val cx = size.width / 2
        val cy = size.height * 0.42f
        val len = size.maxDimension
        val step = 360f / count
        rotate(t * 18f, Offset(cx, cy)) {
            for (i in 0 until count) {
                val a0 = Math.toRadians((i * step).toDouble())
                val a1 = Math.toRadians((i * step + step * 0.45f).toDouble())
                val p = Path().apply {
                    moveTo(cx, cy)
                    lineTo(cx + len * cos(a0).toFloat(), cy + len * sin(a0).toFloat())
                    lineTo(cx + len * cos(a1).toFloat(), cy + len * sin(a1).toFloat())
                    close()
                }
                drawPath(p, Brush.radialGradient(listOf(color.copy(alpha = alpha.coerceIn(0f, 1f)), Color.Transparent), center = Offset(cx, cy), radius = len * 0.8f))
            }
        }
    }
}

private class Particle(val ang: Float, val speed: Float, val life: Float, val sz: Float, val delay: Float, val ci: Int, val spin: Float)

@Composable
fun ParticleBurst(
    t: Float,
    colors: List<Color>,
    count: Int,
    modifier: Modifier = Modifier,
    originY: Float = 0.45f,
    loop: Boolean = false,
    gravity: Float = 500f
) {
    if (count <= 0) return
    val ps = remember(count) {
        val r = java.util.Random(7)
        List(count) {
            Particle(r.nextFloat() * 6.2832f, 150f + r.nextFloat() * 550f, 0.9f + r.nextFloat() * 1.6f,
                4f + r.nextFloat() * 9f, r.nextFloat() * 0.4f, r.nextInt(100), r.nextFloat())
        }
    }
    Canvas(modifier) {
        val d = density
        for (p in ps) {
            var age = t - p.delay
            if (loop) {
                val cycle = p.life + 0.6f
                age = ((age % cycle) + cycle) % cycle
            }
            if (age < 0f || age > p.life) continue
            val x = size.width / 2 + cos(p.ang) * p.speed * d * age * 0.8f
            val y = size.height * originY + sin(p.ang) * p.speed * d * age * 0.8f + 0.5f * gravity * d * age * age
            val a = (1f - age / p.life).coerceIn(0f, 1f)
            val sz = p.sz * d
            rotate(p.spin * age * 360f, Offset(x, y)) {
                drawRect(colors[p.ci % colors.size].copy(alpha = a), Offset(x - sz / 2, y - sz / 2), Size(sz, sz))
            }
        }
    }
}
