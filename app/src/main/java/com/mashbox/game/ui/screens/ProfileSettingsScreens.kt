package com.mashbox.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mashbox.game.audio.SoundFx
import com.mashbox.game.data.*
import com.mashbox.game.logic.GameViewModel
import com.mashbox.game.logic.Screen
import com.mashbox.game.ui.*
import com.mashbox.game.ui.components.*

@Composable
fun ProfileScreen(vm: GameViewModel) {
    val s = vm.state
    val li = levelInfo(s.xp)
    var editName by remember { mutableStateOf(false) }
    var detail by remember { mutableStateOf<Item?>(null) }
    val rare = Catalog.items.filter { it.rarity.ordinal >= Rarity.EPIC.ordinal && (s.inventory[it.id] ?: 0) > 0 }
        .sortedByDescending { it.rarity.ordinal }

    Column(Modifier.fillMaxSize().background(Paper).systemBarsPadding()) {
        BackBar("Профиль", { vm.back() }) {
            Chip("Настройки", false) { vm.go(Screen.SETTINGS) }
        }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(s.avatar, 110.dp)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.clip(RoundedCornerShape(50)).clickable { SoundFx.tap(); editName = true }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(s.name, fontSize = 28.sp, fontWeight = FontWeight.Black, color = Ink)
                Text("  ✎", fontSize = 20.sp, color = Muted)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AvatarColors.indices.forEach { i ->
                    Box(
                        Modifier.clip(CircleShape).border(if (s.avatar == i) 3.dp else 0.dp, if (s.avatar == i) Ink else Color.Transparent, CircleShape)
                            .padding(3.dp).clickable { SoundFx.tap(); vm.setAvatar(i) }
                    ) { Avatar(i, 42.dp) }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Уровень ${li.level}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Ink)
            Spacer(Modifier.height(6.dp))
            ProgressBar(li.cur / li.need.toFloat(), Gold, 12.dp)
            Text("Опыт: ${li.cur} / ${li.need}", fontSize = 13.sp, color = Muted, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))

            Card {
                Text("Статистика", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Ink)
                Spacer(Modifier.height(8.dp))
                StatRow("Открыто контейнеров", "${s.stats.opened}")
                ContainerType.values().forEach { t -> StatRow("   ${t.title}", "${s.stats.byType[t.name] ?: 0}") }
                StatRow("Получено предметов", "${s.stats.itemsTotal}")
                StatRow("Уникальных в коллекции", "${s.owned()} / ${Catalog.items.size}")
                StatRow("Продано дубликатов", "${s.stats.sold}")
                StatRow("Монеты", "${s.coins}")
                StatRow("Уровень MashPass", "${s.passLevel()} / $PASS_LEVELS")
            }
            Spacer(Modifier.height(12.dp))
            Card {
                Text("Коллекция редких наград", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Ink)
                Text("Эпические и выше", fontSize = 12.sp, color = Muted)
                Spacer(Modifier.height(8.dp))
                if (rare.isEmpty()) {
                    Text("Пока пусто. Открывай контейнеры повыше классом!", fontSize = 14.sp, color = Muted)
                } else {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rare.forEach { item ->
                            Column(Modifier.clickable { SoundFx.tap(); detail = item }, horizontalAlignment = Alignment.CenterHorizontally) {
                                ItemIcon(item.rarity, item.category, 64.dp)
                                Text("×${s.inventory[item.id]}", fontSize = 12.sp, fontWeight = FontWeight.Black, color = item.rarity.color)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (editName) TextInputDialog("Имя игрока", s.name, { vm.setName(it) }) { editName = false }
    detail?.let { ItemDetailDialog(vm, it) { detail = null } }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(Color.White).border(2.dp, Line, shape).padding(16.dp), content = content)
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, Modifier.weight(1f), fontSize = 15.sp, color = Muted, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Black)
    }
}

@Composable
fun SettingsScreen(vm: GameViewModel) {
    val s = vm.state
    var editName by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Paper).systemBarsPadding()) {
        BackBar("Настройки", { vm.back() })
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Card {
                ToggleRow("Звуки", s.settings.sound) { v -> vm.updateSettings { it.copy(sound = v) } }
                ToggleRow("Музыка", s.settings.music) { v -> vm.updateSettings { it.copy(music = v) } }
                ToggleRow("Вибрация", s.settings.vibration) { v ->
                    vm.updateSettings { it.copy(vibration = v) }
                    if (v) SoundFx.buzz(40)
                }
            }
            Spacer(Modifier.height(12.dp))
            Card {
                Text("Качество эффектов", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Ink)
                Text("Влияет на частицы и лучи при открытии", fontSize = 12.sp, color = Muted)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Низкое", "Среднее", "Высокое").forEachIndexed { i, name ->
                        Chip(name, s.settings.quality == i) { vm.updateSettings { it.copy(quality = i) } }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card {
                Text("Игрок", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Ink)
                Spacer(Modifier.height(8.dp))
                GameButton(Modifier.fillMaxWidth().height(56.dp), color = Color.White, onClick = { editName = true }) {
                    Text("Сменить имя  (${s.name})", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Ink)
                }
            }
            Spacer(Modifier.height(12.dp))
            Card {
                Text("Сброс прогресса", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Ink)
                Text("Удалит предметы, уровень, MashPass и статистику.", fontSize = 12.sp, color = Muted)
                Spacer(Modifier.height(8.dp))
                GameButton(Modifier.fillMaxWidth().height(56.dp), color = Color(0xFFD64545), onClick = { confirmReset = true }) {
                    Text("Сбросить прогресс", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (editName) TextInputDialog("Новое имя", s.name, { vm.setName(it) }) { editName = false }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Сбросить прогресс?", fontWeight = FontWeight.Black) },
            text = { Text("Все предметы, уровень, монеты и MashPass будут удалены. Это действие нельзя отменить.") },
            confirmButton = { TextButton(onClick = { confirmReset = false; vm.resetProgress() }) { Text("Сбросить", color = Color(0xFFD64545)) } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun ToggleRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
        Switch(
            checked = value, onCheckedChange = { onChange(it) },
            colors = SwitchDefaults.colors(checkedTrackColor = Ink, checkedThumbColor = Color.White)
        )
    }
}
