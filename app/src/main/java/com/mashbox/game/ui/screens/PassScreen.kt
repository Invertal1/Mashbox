package com.mashbox.game.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mashbox.game.audio.SoundFx
import com.mashbox.game.data.*
import com.mashbox.game.logic.GameViewModel
import com.mashbox.game.ui.*
import com.mashbox.game.ui.components.*

private val PremiumColor = Color(0xFFFF8A00)

@Composable
fun PassScreen(vm: GameViewModel) {
    val s = vm.state
    val ctx = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    val pl = s.passLevel()
    val inLevel = if (pl >= PASS_LEVELS) PASS_STEP else s.passXp % PASS_STEP

    Column(Modifier.fillMaxSize().background(Paper).systemBarsPadding()) {
        BackBar("MashPass", { vm.back() }) {
            CoinIcon(22.dp); Spacer(Modifier.width(6.dp))
            Text("${s.coins}", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Ink)
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PassIcon(46.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Уровень $pl / $PASS_LEVELS", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Ink)
                    Text(if (pl >= PASS_LEVELS) "Максимальный уровень" else "$inLevel / $PASS_STEP до следующего", fontSize = 13.sp, color = Muted, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            ProgressBar(inLevel / PASS_STEP.toFloat(), PremiumColor, 12.dp)
            Spacer(Modifier.height(10.dp))
            if (s.premium) {
                Text("★ Премиум-ветка активна", fontSize = 15.sp, fontWeight = FontWeight.Black, color = PremiumColor)
            } else {
                GameButton(Modifier.fillMaxWidth().height(56.dp), color = PremiumColor, onClick = {
                    if (!vm.buyPremium()) Toast.makeText(ctx, "Нужно $PREMIUM_PRICE монет", Toast.LENGTH_SHORT).show()
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Открыть премиум-ветку  $PREMIUM_PRICE ", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                        CoinIcon(22.dp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("Награды", tab == 0) { tab = 0 }
                Chip("Задания", tab == 1) { tab = 1 }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (tab == 0) RewardsTab(vm) else TasksTab(vm)
    }
}

@Composable
private fun RewardsTab(vm: GameViewModel) {
    val s = vm.state
    val pl = s.passLevel()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(Modifier.fillMaxWidth()) {
                Text("Бесплатно", Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Black, color = Ink)
                Spacer(Modifier.width(52.dp))
                Text("Премиум", Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Black, color = PremiumColor)
            }
        }
        items((1..PASS_LEVELS).toList()) { lvl ->
            Row(Modifier.fillMaxWidth().height(96.dp), verticalAlignment = Alignment.CenterVertically) {
                RewardCell(vm, lvl, false, Modifier.weight(1f))
                Box(
                    Modifier.padding(horizontal = 6.dp).size(40.dp).clip(CircleShape)
                        .background(if (pl >= lvl) Ink else Line),
                    contentAlignment = Alignment.Center
                ) { Text("$lvl", fontSize = 15.sp, fontWeight = FontWeight.Black, color = if (pl >= lvl) Color.White else Muted) }
                RewardCell(vm, lvl, true, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RewardCell(vm: GameViewModel, lvl: Int, premium: Boolean, modifier: Modifier) {
    val s = vm.state
    val reward = PassRewards.get(lvl, premium)
    val claimed = lvl in (if (premium) s.claimedPremium else s.claimedFree)
    val reached = s.passLevel() >= lvl
    val unlocked = reached && (!premium || s.premium)
    val available = unlocked && !claimed
    val shape = RoundedCornerShape(18.dp)
    val accent = if (premium) PremiumColor else Ink
    Box(
        modifier.fillMaxHeight().clip(shape)
            .background(if (available) accent.copy(alpha = 0.12f) else Color.White)
            .border(if (available) 3.dp else 2.dp, if (available) accent else Line, shape)
            .alpha(if (unlocked || claimed) 1f else 0.6f)
            .clickable(enabled = available) { vm.claimPass(lvl, premium) }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            when (reward) {
                is Reward.Coins -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinIcon(30.dp); Spacer(Modifier.width(6.dp))
                        Text("${reward.n}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Ink)
                    }
                }
                is Reward.ItemR -> {
                    val it = Catalog.byId.getValue(reward.itemId)
                    ItemIcon(it.rarity, it.category, 44.dp)
                    Text(it.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = it.rarity.color, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(2.dp))
            when {
                claimed -> Row(verticalAlignment = Alignment.CenterVertically) { CheckIcon(16.dp); Text(" Получено", fontSize = 11.sp, color = Muted, fontWeight = FontWeight.Bold) }
                available -> Text("ЗАБРАТЬ", fontSize = 12.sp, fontWeight = FontWeight.Black, color = accent)
                premium && !s.premium -> Text("Нужен премиум", fontSize = 11.sp, color = Muted, fontWeight = FontWeight.Bold)
                else -> Text("Уровень $lvl", fontSize = 11.sp, color = Muted, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TasksTab(vm: GameViewModel) {
    val s = vm.state
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(Tasks.all, key = { it.id }) { task ->
            val prog = s.taskProgress[task.id] ?: 0
            val done = prog >= task.target
            val claimed = task.id in s.taskClaimed
            val shape = RoundedCornerShape(18.dp)
            Row(
                Modifier.fillMaxWidth().clip(shape).background(Color.White).border(2.dp, if (done && !claimed) Gold else Line, shape).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(task.title, fontSize = 15.sp, fontWeight = FontWeight.Black, color = Ink)
                    Spacer(Modifier.height(6.dp))
                    ProgressBar(prog / task.target.toFloat(), Gold, 8.dp)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$prog / ${task.target}  ·  +${task.passXp} MashPass  ·  +${task.coins} ", fontSize = 12.sp, color = Muted, fontWeight = FontWeight.Bold)
                        CoinIcon(14.dp)
                    }
                }
                Spacer(Modifier.width(10.dp))
                when {
                    claimed -> CheckIcon(32.dp)
                    done -> GameButton(Modifier.width(92.dp).height(48.dp), color = Gold, onClick = { vm.claimTask(task.id) }) {
                        Text("Забрать", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Ink)
                    }
                    else -> Text("В процессе", fontSize = 12.sp, color = Muted, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
