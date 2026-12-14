package com.mashbox.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mashbox.game.data.*
import com.mashbox.game.logic.GameViewModel
import com.mashbox.game.ui.Ink
import com.mashbox.game.ui.Muted

@Composable
fun ItemDetailDialog(vm: GameViewModel, item: Item, onDismiss: () -> Unit) {
    val s = vm.state
    val count = s.inventory[item.id] ?: 0
    val equipped = s.equipped[item.category.name] == item.id
    val shape = RoundedCornerShape(28.dp)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.clip(shape).background(Color.White).border(3.dp, item.rarity.color, shape).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ItemIcon(item.rarity, item.category, 140.dp, locked = count == 0)
            Spacer(Modifier.height(8.dp))
            Text(item.name, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Ink, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Box(Modifier.clip(RoundedCornerShape(50)).background(item.rarity.color).padding(horizontal = 14.dp, vertical = 4.dp)) {
                Text(item.rarity.title.uppercase(), fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
            Spacer(Modifier.height(6.dp))
            Text("${item.category.title} · ${item.desc}", fontSize = 14.sp, color = Muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatBadge("Сила", "${item.power}")
                StatBadge("Защита", "${item.defense}")
                StatBadge("Удача", "+${item.luck}%")
            }
            Spacer(Modifier.height(8.dp))
            Text(if (count > 0) "В коллекции: ×$count" else "Ещё не получен", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
            if (count > 0) {
                Spacer(Modifier.height(12.dp))
                GameButton(Modifier.fillMaxWidth().height(60.dp), color = if (equipped) Color.White else Ink, onClick = {
                    if (equipped) vm.unequip(item.category) else vm.equip(item.id)
                }) {
                    Text(if (equipped) "Снять" else "Экипировать", fontSize = 20.sp, fontWeight = FontWeight.Black, color = if (equipped) Ink else Color.White)
                }
                if (count > 1) {
                    Spacer(Modifier.height(8.dp))
                    GameButton(Modifier.fillMaxWidth().height(52.dp), color = Color(0xFFFFB400), onClick = { vm.sell(item.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Продать дубликат  +${item.rarity.sell} ", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Ink)
                            CoinIcon(20.dp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Закрыть", Modifier.clip(CircleShape).clickable { onDismiss() }.padding(12.dp),
                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Muted)
        }
    }
}

@Composable
fun OddsDialog(type: ContainerType, onDismiss: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Dialog(onDismissRequest = onDismiss) {
        Column(Modifier.clip(shape).background(Color.White).border(3.dp, type.main, shape).padding(20.dp)) {
            Text(type.title, fontSize = 22.sp, fontWeight = FontWeight.Black, color = Ink)
            Text(type.blurb, fontSize = 14.sp, color = Muted)
            Spacer(Modifier.height(12.dp))
            Text("Шансы выпадения", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(6.dp))
            type.drops.filter { it.value > 0 }.forEach { (r, bp) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(14.dp).clip(CircleShape).background(r.color))
                    Spacer(Modifier.width(10.dp))
                    Text(r.title, Modifier.weight(1f), fontSize = 16.sp, color = Ink, fontWeight = FontWeight.Medium)
                    Text(bp.pct(), fontSize = 16.sp, fontWeight = FontWeight.Black, color = Ink)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth()) {
                Text("Итого", Modifier.weight(1f), fontSize = 14.sp, color = Muted, fontWeight = FontWeight.Bold)
                Text(type.drops.values.sum().pct(), fontSize = 14.sp, color = Muted, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Text("Закрыть", Modifier.align(Alignment.CenterHorizontally).clip(CircleShape).clickable { onDismiss() }.padding(12.dp),
                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Muted)
        }
    }
}

@Composable
fun TextInputDialog(title: String, initial: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Black) },
        text = {
            OutlinedTextField(value = text, onValueChange = { if (it.length <= 14) text = it }, singleLine = true)
        },
        confirmButton = {
            TextButton(onClick = { if (text.isNotBlank()) { onConfirm(text); onDismiss() } }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
