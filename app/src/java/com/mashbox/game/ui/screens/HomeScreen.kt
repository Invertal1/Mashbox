package com.mashbox.game.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mashbox.game.audio.SoundFx
import com.mashbox.game.data.levelInfo
import com.mashbox.game.logic.GameViewModel
import com.mashbox.game.logic.Screen
import com.mashbox.game.ui.*
import com.mashbox.game.ui.components.*
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun HomeScreen(vm: GameViewModel) {
    val s = vm.state
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val t by rememberTime()
    val type = vm.selected
    var showOdds by remember { mutableStateOf(false) }
    val wiggle = remember { Animatable(0f) }
    val li = levelInfo(s.xp)

    Column(Modifier.fillMaxSize().background(Paper).systemBarsPadding()) {
        // ---- верхняя панель ----
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(s.avatar, 78.dp, Modifier.clickable { SoundFx.tap(); vm.go(Screen.PROFILE) })
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(s.name, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Уровень ${li.level}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Muted)
                Spacer(Modifier.height(6.dp))
                ProgressBar(li.cur / li.need.toFloat(), Gold, 8.dp, Modifier.fillMaxWidth(0.85f))
            }
            Spacer(Modifier.width(8.dp))
            GameButton(Modifier.width(140.dp).height(86.dp), color = Color.White, onClick = { vm.go(Screen.PASS) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    PassIcon(34.dp)
                    Text("MashPass", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Ink)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(Ink))

        // ---- контейнер ----
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.BottomCenter) {
            val cw = minOf(maxWidth * 0.82f, maxHeight * 0.96f * 0.82f)
            ContainerArt(
                type,
                Modifier.size(cw, cw / 0.82f)
                    .graphicsLayer {
                        translationY = sin(t * 2f) * 6.dp.toPx()
                        rotationZ = wiggle.value
                    }
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        SoundFx.tick(); SoundFx.buzz(15)
                        scope.launch {
                            wiggle.animateTo(5f, tween(60)); wiggle.animateTo(-5f, tween(90)); wiggle.animateTo(0f, spring())
                        }
                    },
                glow = 0.25f + 0.12f * sin(t * 2.5f),
                phase = t * 0.12f
            )
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(Ink))

        // ---- выбор контейнера ----
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundArrow("‹") { vm.cycle(-1) }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(type.title, fontSize = 22.sp, fontWeight = FontWeight.Black, color = type.dark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (type.price == 0) {
                            Text("Бесплатно", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Muted)
                        } else {
                            CoinIcon(18.dp)
                            Spacer(Modifier.width(4.dp))
                            Text("${type.price}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (s.coins >= type.price) Muted else Color(0xFFD64545))
                        }
                    }
                }
                RoundArrow("›") { vm.cycle(1) }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.clip(RoundedCornerShape(50)).border(2.dp, Ink, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoinIcon(20.dp); Spacer(Modifier.width(6.dp))
                    Text("${s.coins}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Ink)
                }
                Spacer(Modifier.width(10.dp))
                Chip("Шансы", false) { showOdds = true }
            }
        }

        // ---- нижние кнопки ----
        Row(Modifier.fillMaxWidth().padding(16.dp).height(100.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GameButton(Modifier.width(118.dp).fillMaxHeight(), color = Color.White, onClick = { vm.go(Screen.EQUIP) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    ShieldIcon(38.dp)
                    Text("Снаряжение", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Ink, maxLines = 1)
                }
            }
            GameButton(Modifier.weight(1f).fillMaxHeight(), color = type.main, onClick = {
                if (vm.tryOpen()) vm.go(Screen.OPENING)
                else Toast.makeText(ctx, "Не хватает монет", Toast.LENGTH_SHORT).show()
            }) {
                Text("Играть", fontSize = 42.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }
    }
    if (showOdds) OddsDialog(type) { showOdds = false }
}

@Composable
private fun RoundArrow(text: String, onClick: () -> Unit) {
    Box(
        Modifier.size(52.dp).clip(CircleShape).border(2.dp, Ink, CircleShape).clickable { SoundFx.tap(); onClick() },
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 32.sp, fontWeight = FontWeight.Black, color = Ink) }
}
