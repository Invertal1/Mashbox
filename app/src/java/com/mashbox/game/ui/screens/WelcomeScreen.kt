package com.mashbox.game.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mashbox.game.audio.SoundFx
import com.mashbox.game.data.ContainerType
import com.mashbox.game.ui.Ink
import com.mashbox.game.ui.components.ContainerArt
import com.mashbox.game.ui.components.GearIcon
import com.mashbox.game.ui.components.rememberTime
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun WelcomeScreen(offset: Animatable<Float, AnimationVector1D>, widthPx: Float, onDone: () -> Unit, onSettings: () -> Unit) {
    val scope = rememberCoroutineScope()
    val t by rememberTime()
    Box(
        Modifier.fillMaxSize()
            .graphicsLayer { translationX = offset.value }
            .background(Color.White)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (offset.value < -widthPx * 0.28f) {
                                SoundFx.whoosh()
                                offset.animateTo(-widthPx, tween(280, easing = FastOutSlowInEasing))
                                onDone()
                            } else {
                                offset.animateTo(0f, spring())
                            }
                        }
                    },
                    onDragCancel = { scope.launch { offset.animateTo(0f, spring()) } },
                    onHorizontalDrag = { change, dx ->
                        change.consume()
                        scope.launch { offset.snapTo((offset.value + dx).coerceIn(-widthPx, 0f)) }
                    }
                )
            }
            .systemBarsPadding()
    ) {
        // кнопка настроек (шестиугольник) — правый верхний угол
        val shape = RoundedCornerShape(10.dp)
        Box(
            Modifier.align(Alignment.TopEnd).padding(16.dp).size(58.dp).clip(shape)
                .border(3.dp, Ink, shape).clickable { SoundFx.tap(); onSettings() },
            contentAlignment = Alignment.Center
        ) { GearIcon(36.dp) }

        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val cw = minOf(maxWidth * 0.62f, maxHeight * 0.4f * 0.82f)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                ContainerArt(
                    ContainerType.COMMON,
                    Modifier.size(cw, cw / 0.82f).graphicsLayer {
                        translationY = sin(t * 2f) * 6.dp.toPx()
                    },
                    glow = 0.15f
                )
                Box(Modifier.width(cw * 1.6f).height(3.dp).background(Ink))
                Spacer(Modifier.height(28.dp))
                Text(
                    "Свайпни влево",
                    fontSize = 34.sp, fontWeight = FontWeight.Black, color = Ink, letterSpacing = 2.sp,
                    modifier = Modifier.graphicsLayer { translationX = -sin(t * 4f).coerceAtLeast(0f) * 14.dp.toPx() }
                )
                Spacer(Modifier.height(6.dp))
                Text("←  ←  ←", fontSize = 22.sp, color = Ink.copy(alpha = 0.5f), modifier = Modifier.alpha(0.5f + 0.5f * sin(t * 4f).coerceAtLeast(0f)))
            }
        }
    }
}
