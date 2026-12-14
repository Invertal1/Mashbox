package com.mashbox.game.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mashbox.game.audio.SoundFx
import com.mashbox.game.ui.Gold
import com.mashbox.game.ui.Ink
import com.mashbox.game.ui.Line
import com.mashbox.game.ui.Muted
import kotlin.math.cos
import kotlin.math.sin

fun Color.shade(f: Float) = Color((red * f).coerceIn(0f, 1f), (green * f).coerceIn(0f, 1f), (blue * f).coerceIn(0f, 1f), alpha)

@Composable
fun rememberTime(): State<Float> = produceState(0f) {
    val start = withFrameNanos { it }
    while (true) {
        withFrameNanos { value = (it - start) / 1_000_000_000f }
    }
}

/** Объёмная кнопка. Обязательно задавай высоту через modifier. */
@Composable
fun GameButton(
    modifier: Modifier = Modifier,
    color: Color = Ink,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateDpAsState(if (pressed) 4.dp else 0.dp, label = "press")
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(interactionSource = src, indication = null, enabled = enabled) {
                SoundFx.tap(); onClick()
            }
    ) {
        Box(Modifier.fillMaxSize().padding(bottom = 5.dp)) {
            Box(Modifier.matchParentSize().offset(y = 5.dp).background(color.shade(0.55f), shape))
            Box(
                Modifier.fillMaxSize().offset(y = press)
                    .background(Brush.verticalGradient(listOf(color.shade(1.12f), color)), shape)
                    .border(2.dp, Ink, shape),
                contentAlignment = Alignment.Center,
                content = content
            )
        }
    }
}

@Composable
fun ProgressBar(fraction: Float, color: Color, height: Dp, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(Line)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction.coerceIn(0f, 1f)).background(color))
    }
}

@Composable
fun BackBar(title: String, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(46.dp).clip(CircleShape).border(2.dp, Ink, CircleShape)
                .clickable { SoundFx.tap(); onBack() },
            contentAlignment = Alignment.Center
        ) { Text("‹", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Ink) }
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Ink, modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier.clip(shape).background(if (selected) Ink else Color.White).border(2.dp, Ink, shape)
            .clickable { SoundFx.tap(); onClick() }.padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Ink) }
}

@Composable
fun StatBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Ink)
        Text(label, fontSize = 12.sp, color = Muted, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CoinIcon(dp: Dp) {
    Canvas(Modifier.size(dp)) {
        val s = size.minDimension
        drawCircle(Ink, s * 0.5f)
        drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFE066), Gold)), s * 0.44f)
        drawCircle(Color(0xFFB36B00), s * 0.28f, style = Stroke(s * 0.06f))
    }
}

@Composable
fun CheckIcon(dp: Dp, color: Color = Color(0xFF1FA84F)) {
    Canvas(Modifier.size(dp)) {
        val s = size.minDimension
        val p = Path().apply {
            moveTo(s * 0.18f, s * 0.54f); lineTo(s * 0.42f, s * 0.76f); lineTo(s * 0.84f, s * 0.26f)
        }
        drawPath(p, color, style = Stroke(s * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun GearIcon(dp: Dp, color: Color = Ink) {
    Canvas(Modifier.size(dp)) {
        val s = size.minDimension
        val c = Offset(s / 2, s / 2)
        val r = s * 0.42f
        val p = Path()
        for (i in 0 until 6) {
            val a = Math.toRadians((60 * i - 90).toDouble())
            val x = c.x + r * cos(a).toFloat()
            val y = c.y + r * sin(a).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        drawPath(p, color, style = Stroke(s * 0.08f, join = StrokeJoin.Round))
        drawCircle(color, s * 0.16f, c, style = Stroke(s * 0.08f))
    }
}

@Composable
fun PassIcon(dp: Dp) {
    Canvas(Modifier.size(dp)) {
        val s = size.minDimension
        val c = Offset(s / 2, s / 2)
        val p = Path()
        for (i in 0 until 10) {
            val rr = if (i % 2 == 0) s * 0.48f else s * 0.21f
            val a = Math.toRadians((36 * i - 90).toDouble())
            val x = c.x + rr * cos(a).toFloat()
            val y = c.y + rr * sin(a).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        drawPath(p, Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFFF8A00))))
        drawPath(p, Ink, style = Stroke(s * 0.06f, join = StrokeJoin.Round))
    }
}

@Composable
fun ShieldIcon(dp: Dp, color: Color = Ink) {
    Canvas(Modifier.size(dp)) {
        val s = size.minDimension
        val p = Path().apply {
            moveTo(s * 0.15f, s * 0.12f); lineTo(s * 0.85f, s * 0.12f); lineTo(s * 0.85f, s * 0.5f)
            cubicTo(s * 0.85f, s * 0.75f, s * 0.62f, s * 0.9f, s * 0.5f, s * 0.96f)
            cubicTo(s * 0.38f, s * 0.9f, s * 0.15f, s * 0.75f, s * 0.15f, s * 0.5f); close()
        }
        drawPath(p, color, style = Stroke(s * 0.08f, join = StrokeJoin.Round))
        drawLine(color, Offset(s * 0.5f, s * 0.3f), Offset(s * 0.5f, s * 0.7f), strokeWidth = s * 0.07f)
        drawLine(color, Offset(s * 0.32f, s * 0.46f), Offset(s * 0.68f, s * 0.46f), strokeWidth = s * 0.07f)
    }
}
