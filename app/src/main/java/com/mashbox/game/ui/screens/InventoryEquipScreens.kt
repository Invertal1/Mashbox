package com.mashbox.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mashbox.game.audio.SoundFx
import com.mashbox.game.data.*
import com.mashbox.game.logic.GameViewModel
import com.mashbox.game.logic.Screen
import com.mashbox.game.ui.*
import com.mashbox.game.ui.components.*

@Composable
fun InventoryScreen(vm: GameViewModel) {
    val s = vm.state
    var cat by remember { mutableStateOf<Category?>(null) }
    var sort by remember { mutableStateOf(0) }
    var onlyOwned by remember { mutableStateOf(true) }
    var detail by remember { mutableStateOf<Item?>(null) }

    val filtered = Catalog.items.filter { (cat == null || it.category == cat) && (!onlyOwned || (s.inventory[it.id] ?: 0) > 0) }
    val list = when (sort) {
        0 -> filtered.sortedByDescending { it.rarity.ordinal }
        1 -> filtered.sortedBy { it.rarity.ordinal }
        else -> filtered.sortedBy { it.name }
    }

    Column(Modifier.fillMaxSize().background(Paper).systemBarsPadding()) {
        BackBar("Инвентарь", { vm.back() })
        Text("Собрано ${s.owned()} из ${Catalog.items.size} · всего предметов ${s.inventory.values.sum()}",
            Modifier.padding(horizontal = 16.dp), fontSize = 14.sp, color = Muted, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("Все", cat == null) { cat = null }
            Category.values().forEach { c -> Chip(c.title, cat == c) { cat = c } }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("Редкость ↓", sort == 0) { sort = 0 }
            Chip("Редкость ↑", sort == 1) { sort = 1 }
            Chip("По имени", sort == 2) { sort = 2 }
            Chip(if (onlyOwned) "Только мои" else "Показать все", false) { onlyOwned = !onlyOwned }
        }
        Spacer(Modifier.height(8.dp))
        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("Здесь пока пусто.\nОткрывай контейнеры, чтобы собрать коллекцию!", textAlign = TextAlign.Center, fontSize = 16.sp, color = Muted)
            }
        } else {
            LazyVerticalGrid(
                GridCells.Adaptive(104.dp), Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(list, key = { it.id }) { item ->
                    ItemCard(item, s.inventory[item.id] ?: 0, s.equipped[item.category.name] == item.id) { detail = item }
                }
            }
        }
    }
    detail?.let { ItemDetailDialog(vm, it) { detail = null } }
}

@Composable
private fun ItemCard(item: Item, count: Int, equipped: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val locked = count == 0
    Box(
        Modifier.clip(shape).background(Color.White)
            .border(if (equipped) 3.dp else 2.dp, if (locked) Line else if (equipped) Ink else item.rarity.color, shape)
            .clickable { SoundFx.tap(); onClick() }.padding(8.dp)
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ItemIcon(item.rarity, item.category, 72.dp, locked = locked)
            Spacer(Modifier.height(4.dp))
            Text(if (locked) "???" else item.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink,
                maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, minLines = 2)
            Text(item.rarity.title, fontSize = 11.sp, fontWeight = FontWeight.Black, color = if (locked) Muted else item.rarity.color)
        }
        if (count > 1) {
            Text("×$count", Modifier.align(Alignment.TopEnd).clip(RoundedCornerShape(50)).background(Ink).padding(horizontal = 7.dp, vertical = 2.dp),
                fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Black)
        }
        if (equipped) {
            Text("надето", Modifier.align(Alignment.TopStart).clip(RoundedCornerShape(50)).background(Gold).padding(horizontal = 7.dp, vertical = 2.dp),
                fontSize = 10.sp, color = Ink, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun EquipmentScreen(vm: GameViewModel) {
    val s = vm.state
    var sel by remember { mutableStateOf(Category.WEAPON) }
    var detail by remember { mutableStateOf<Item?>(null) }
    val available = Catalog.items.filter { it.category == sel && (s.inventory[it.id] ?: 0) > 0 }.sortedByDescending { it.rarity.ordinal }

    Column(Modifier.fillMaxSize().background(Paper).systemBarsPadding()) {
        BackBar("Снаряжение", { vm.back() }) {
            Chip("Инвентарь", false) { vm.go(Screen.INVENTORY) }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatBadge("Сила", "${s.totalPower()}", Modifier.weight(1f))
            StatBadge("Защита", "${s.totalDefense()}", Modifier.weight(1f))
            StatBadge("Удача", "+${s.luck()}%", Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Category.values().toList().chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { c ->
                        val eq = s.equipped[c.name]?.let { Catalog.byId[it] }
                        val shape = RoundedCornerShape(18.dp)
                        Row(
                            Modifier.weight(1f).clip(shape).background(Color.White)
                                .border(if (sel == c) 3.dp else 2.dp, if (sel == c) Gold else Line, shape)
                                .clickable { SoundFx.tap(); sel = c }.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (eq != null) ItemIcon(eq.rarity, eq.category, 52.dp)
                            else Box(Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Paper), contentAlignment = Alignment.Center) {
                                Text("+", fontSize = 26.sp, color = Muted, fontWeight = FontWeight.Black)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(c.title, fontSize = 12.sp, color = Muted, fontWeight = FontWeight.Bold)
                                Text(eq?.name ?: "Пусто", fontSize = 13.sp, color = Ink, fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Доступно: ${sel.title}", Modifier.padding(horizontal = 16.dp), fontSize = 18.sp, fontWeight = FontWeight.Black, color = Ink)
        if (available.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.TopCenter) {
                Text("Нет предметов в этой категории.\nОткрывай контейнеры!", textAlign = TextAlign.Center, color = Muted, fontSize = 15.sp)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(available, key = { it.id }) { item ->
                    val on = s.equipped[item.category.name] == item.id
                    val shape = RoundedCornerShape(18.dp)
                    Row(
                        Modifier.fillMaxWidth().clip(shape).background(Color.White).border(2.dp, item.rarity.color, shape)
                            .clickable { SoundFx.tap(); detail = item }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ItemIcon(item.rarity, item.category, 60.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.name, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.rarity.title + " · ×${s.inventory[item.id]}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = item.rarity.color)
                            Text("Сила ${item.power} · Защита ${item.defense} · Удача +${item.luck}%", fontSize = 12.sp, color = Muted)
                        }
                        Spacer(Modifier.width(8.dp))
                        GameButton(Modifier.width(96.dp).height(50.dp), color = if (on) Color.White else Ink, onClick = {
                            if (on) vm.unequip(item.category) else vm.equip(item.id)
                        }) {
                            Text(if (on) "Снять" else "Надеть", fontSize = 14.sp, fontWeight = FontWeight.Black, color = if (on) Ink else Color.White)
                        }
                    }
                }
            }
        }
    }
    detail?.let { ItemDetailDialog(vm, it) { detail = null } }
}
