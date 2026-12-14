
package com.mashbox.game.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mashbox.game.audio.SoundFx
import com.mashbox.game.data.ContainerType
import com.mashbox.game.data.Rarity
import com.mashbox.game.logic.Drop
import com.mashbox.game.logic.GameViewModel
import com.mashbox.game.logic.Screen
import com.mashbox.game.ui.components.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private val DarkTop = Color(0xFF0E1020)
private val DarkBottom = Color(0xFF1C1F3A)

private fun fxScale(q: Int) = when (q) {
    0 -> 0.3f
    1 -> 0.65f
    else -> 1f
}

private fun particleColors(r: Rarity, t: Float): List<Color> =
    if (r == Rarity.SPECIAL) {
        listOf(
            hsv(0f, .7f, 1f),
            hsv(70f, .7f, 1f),
            hsv(140f, .7f, 1f),
            hsv(210f, .7f, 1f),
            hsv(280f, .7f, 1f),
            Color.White
        )
    } else {
        listOf(r.color, Color.White, lerp(r.color, Color.White, 0.5f))
    }

// ============ АНИМАЦИЯ ОТКРЫТИЯ ============

@Composable
fun OpeningScreen(vm: GameViewModel) {
    val drop = vm.drop

    if (drop == null) {
        LaunchedEffect(Unit) {
            vm.goHome()
        }
    } else {
        OpeningContent(vm, drop)
    }
}

@Composable
private fun OpeningContent(vm: GameViewModel, drop: Drop) {
    val fx = fxScale(vm.state.settings.quality)
    val type = drop.type
    val r = drop.item.rarity
    val timeState = rememberTime()
    val t = timeState.value

    val shake = remember { Animatable(0f) }
    val open = remember { Animatable(0f) }
    val flash = remember { Animatable(0f) }
    val rise = remember { Animatable(0f) }

    var revealAt by remember { mutableStateOf(-1f) }

    LaunchedEffect(Unit) {
        val shakeMs = 1500 + r.ordinal * 300

        launch {
            shake.animateTo(
                1f,
                tween(shakeMs, easing = LinearEasing)
            )
        }

        val ticks = 6 + r.ordinal * 2

        repeat(ticks) { i ->
            SoundFx.tick()
            SoundFx.buzz(20L + i * 4L)
            delay(shakeMs / ticks.toLong())
        }

        SoundFx.whoosh()

        launch {
            flash.animateTo(1f, tween(110))
            flash.animateTo(0f, tween(500))
        }

        launch {
            open.animateTo(
                1f,
                tween(700, easing = FastOutSlowInEasing)
            )
        }

        delay(260)

        revealAt = timeState.value

        SoundFx.reveal(r.ordinal)
        SoundFx.buzz(60L + r.ordinal * 40L)

        rise.animateTo(
            1f,
            tween(900, easing = FastOutSlowInEasing)
        )

        delay(700L + r.ordinal * 120L)
        vm.replace(Screen.REWARD)
    }

    val styleMul = when (type) {
        ContainerType.COMMON -> 1f
        ContainerType.RARE -> 1.2f
        ContainerType.EPIC -> 1.5f
        ContainerType.LEGENDARY -> 1.9f
        ContainerType.UNIQUE -> 2.2f
    }

    val live = r.liveColor(t)

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DarkTop, DarkBottom)
                )
            )
    ) {
        Rays(
            live,
            t,
            12,
            0.35f * open.value * fx,
            Modifier.fillMaxSize()
        )

        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            val cw = minOf(
                maxWidth * 0.9f,
                maxHeight * 0.62f * 0.82f
            )

            val ch = cw / 0.82f

            Box(contentAlignment = Alignment.Center) {
                ContainerArt(
                    type,
                    Modifier
                        .size(cw, ch)
                        .graphicsLayer {
                            val inten = shake.value * (1f - open.value)

                            translationX =
                                sin(t * 55f).toFloat() *
                                inten * 14.dp.toPx() * styleMul

                            translationY =
                                cos(t * 43f).toFloat() *
                                inten * 6.dp.toPx() * styleMul

                            rotationZ =
                                sin(t * 37f).toFloat() *
                                inten * 3.5f * styleMul

                            val sc =
                                1f + 0.08f * shake.value +
                                0.08f * open.value

                            scaleX = sc
                            scaleY = sc
                        },
                    open = open.value,
                    glow =
                        (0.3f + 0.7f * shake.value) *
                        (0.7f + 0.3f * sin(t * 12f).toFloat()),
                    inner = lerp(Color.White, live, 0.6f),
                    phase = t * 0.3f
                )

                if (rise.value > 0f) {
                    ItemIcon(
                        r,
                        drop.item.category,
                        cw * 0.75f,
                        Modifier.graphicsLayer {
                            translationY = -rise.value * ch * 0.45f

                            val sc = 0.3f + rise.value * 0.9f

                            scaleX = sc
                            scaleY = sc

                            alpha = (rise.value * 2f)
                                .coerceIn(0f, 1f)
                        }
                    )
                }
            }
        }

        if (revealAt >= 0f && fx > 0f) {
            ParticleBurst(
                t - revealAt,
                particleColors(r, t),
                (30 + r.ordinal * 35 * fx).toInt(),
                Modifier.fillMaxSize(),
                0.45f
            )
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Color.White.copy(
                        alpha = (flash.value * 0.85f).coerceIn(0f, 1f)
                    )
                )
        )

        Text(
            "Пропустить",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .systemBarsPadding()
                .padding(20.dp)
                .clip(RoundedCornerShape(50))
                .clickable {
                    vm.replace(Screen.REWARD)
                }
                .padding(12.dp)
        )
    }
}

// ============ ЭКРАН НАГРАДЫ ============

@Composable
fun RewardScreen(vm: GameViewModel) {
    val drop = vm.drop

    if (drop == null) {
        LaunchedEffect(Unit) {
            vm.goHome()
        }
    } else {
        RewardContent(vm, drop)
    }
}

@Composable
private fun RewardContent(vm: GameViewModel, drop: Drop) {
    val ctx = LocalContext.current
    val fx = fxScale(vm.state.settings.quality)
    val r = drop.item.rarity
    val t by rememberTime()

    val appear = remember { Animatable(0f) }
    val flash = remember { Animatable(1f) }

    val shakeA = remember {
        Animatable(
            if (r.ordinal >= Rarity.LEGENDARY.ordinal) 1f else 0f
        )
    }

    LaunchedEffect(Unit) {
        launch {
            flash.animateTo(0f, tween(700))
        }

        launch {
            shakeA.animateTo(0f, tween(800))
        }

        appear.animateTo(
            1f,
            spring(
                dampingRatio = 0.45f,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val col = r.liveColor(t)
    val type = vm.selected
    val canAgain = vm.state.coins >= type.price

    Box(
        Modifier
            .fillMaxSize()
            .background(DarkTop)
            .graphicsLayer {
                translationX =
                    sin(t * 70f).toFloat() *
                    shakeA.value * 12.dp.toPx()
            }
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(
                            col.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        Offset(
                            size.width / 2,
                            size.height * 0.36f
                        ),
                        size.maxDimension * 0.7f
                    )
                )
            }
    ) {
        Rays(
            col,
            t,
            6 + r.ordinal * 2,
            (0.12f + 0.04f * r.ordinal) * fx,
            Modifier.fillMaxSize()
        )

        if (fx > 0f) {
            val cnt =
                if (r.ordinal >= Rarity.EPIC.ordinal) {
                    (14 + r.ordinal * 6 * fx).toInt()
                } else {
                    0
                }

            ParticleBurst(
                t,
                particleColors(r, t),
                cnt,
                Modifier.fillMaxSize(),
                0.36f,
                loop = true,
                gravity = 150f
            )

            ParticleBurst(
                t,
                particleColors(r, t),
                (20 + r.ordinal * 25 * fx).toInt(),
                Modifier.fillMaxSize(),
                0.36f
            )
        }

        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                if (drop.isNew) {
                    "НОВИНКА!"
                } else {
                    "Уже в коллекции ×${drop.count}"
                },
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = if (drop.isNew) {
                    Color(0xFFFFE066)
                } else {
                    Color.White.copy(alpha = 0.7f)
                }
            )

            Spacer(Modifier.weight(1f))

            ItemIcon(
                r,
                drop.item.category,
                240.dp,
                Modifier.graphicsLayer {
                    scaleX = appear.value
                    scaleY = appear.value
                    rotationZ = (1f - appear.value) * -25f
                }
            )

            Spacer(Modifier.height(12.dp))

            Text(
                drop.item.name,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(col)
                    .padding(horizontal = 18.dp, vertical = 6.dp)
            ) {
                Text(
                    r.title.uppercase(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                drop.item.category.title,
                fontSize = 15.sp,
                color = Color.White.copy(alpha = 0.6f)
            )

            Spacer(Modifier.height(14.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RewardStat("Сила", "${drop.item.power}")
                RewardStat("Защита", "${drop.item.defense}")
                RewardStat("Удача", "+${drop.item.luck}%")
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "+${drop.xp} опыта   ·   +${drop.passXp} MashPass",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFE066)
            )

            if (drop.levelUp) {
                Spacer(Modifier.height(4.dp))

                Text(
                    "Новый уровень!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF7CFFB2)
                )
            }

            Spacer(Modifier.weight(1f))

            if (canAgain) {
                GameButton(
                    Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    color = type.main,
                    onClick = {
                        if (vm.tryOpen()) {
                            vm.replace(Screen.OPENING)
                        } else {
                            Toast.makeText(
                                ctx,
                                "Не хватает монет",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    Text(
                        if (type.price == 0) {
                            "Открыть ещё (бесплатно)"
                        } else {
                            "Открыть ещё (${type.price})"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(8.dp))
            }

            GameButton(
                Modifier
                    .fillMaxWidth()
                    .height(76.dp),
                color = Color.White,
                onClick = {
                    vm.goHome()
                }
            ) {
                Text(
                    "Забрать",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF14161F)
                )
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Color.White.copy(alpha = flash.value * 0.8f)
                )
        )
    }
}

@Composable
private fun RewardStat(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )

        Text(
            label,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.6f),
            fontWeight = FontWeight.Bold
        )
    }
}
