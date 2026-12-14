package com.mashbox.game.data

import androidx.compose.ui.graphics.Color

enum class Rarity(val title: String, val color: Color, val dark: Color, val sell: Int, val mul: Int) {
    COMMON("Обычная", Color(0xFF9AA3AE), Color(0xFF5B6470), 10, 1),
    UNCOMMON("Необычная", Color(0xFF4CD964), Color(0xFF1E7A33), 25, 2),
    RARE("Редкая", Color(0xFF3FA2FF), Color(0xFF1B5FA8), 60, 4),
    EPIC("Эпическая", Color(0xFFB45CFF), Color(0xFF6A2AAE), 150, 7),
    MYTHIC("Мифическая", Color(0xFFFF4D6D), Color(0xFF9B1B38), 350, 11),
    LEGENDARY("Легендарная", Color(0xFFFFB400), Color(0xFFB36B00), 800, 16),
    SPECIAL("Особая", Color(0xFF00E5FF), Color(0xFF0077B6), 1500, 22)
}

enum class Category(val title: String) {
    WEAPON("Оружие"), ARMOR("Броня"), GADGET("Гаджет"), CHARM("Талисман")
}

data class Item(
    val id: String,
    val name: String,
    val rarity: Rarity,
    val category: Category,
    val power: Int,
    val defense: Int,
    val luck: Int,
    val desc: String
)

/** Шансы заданы в сотых долях процента (basis points): сумма каждой таблицы = 10000 = 100.00% */
enum class ContainerType(
    val title: String,
    val price: Int,
    val main: Color,
    val dark: Color,
    val accent: Color,
    val blurb: String,
    val drops: Map<Rarity, Int>
) {
    COMMON(
        "Обычный контейнер", 0, Color(0xFF6B7A8F), Color(0xFF3A4556), Color(0xFFB8C4D6),
        "Простой стальной ящик. Всегда бесплатный.",
        linkedMapOf(Rarity.COMMON to 6000, Rarity.UNCOMMON to 3000, Rarity.RARE to 900, Rarity.EPIC to 100)
    ),
    RARE(
        "Редкий контейнер", 150, Color(0xFF2F80ED), Color(0xFF1A4C99), Color(0xFF8CC8FF),
        "Синий контейнер с хорошими шансами на редкое.",
        linkedMapOf(Rarity.COMMON to 2000, Rarity.UNCOMMON to 4000, Rarity.RARE to 3200, Rarity.EPIC to 700, Rarity.MYTHIC to 100)
    ),
    EPIC(
        "Эпический контейнер", 400, Color(0xFF9B51E0), Color(0xFF55238F), Color(0xFFE0B3FF),
        "Фиолетовый контейнер: эпика почти каждый третий раз.",
        linkedMapOf(Rarity.UNCOMMON to 2000, Rarity.RARE to 4000, Rarity.EPIC to 3300, Rarity.MYTHIC to 600, Rarity.LEGENDARY to 100)
    ),
    LEGENDARY(
        "Легендарный контейнер", 900, Color(0xFFF2994A), Color(0xFF9C5A10), Color(0xFFFFE08A),
        "Золотой контейнер. Шанс на особый предмет.",
        linkedMapOf(Rarity.RARE to 2000, Rarity.EPIC to 4000, Rarity.MYTHIC to 3000, Rarity.LEGENDARY to 950, Rarity.SPECIAL to 50)
    ),
    UNIQUE(
        "Уникальный «Радуга»", 1500, Color(0xFF16C79A), Color(0xFF0B6B58), Color(0xFFFF6BD6),
        "Переливающийся контейнер. Только топовые предметы.",
        linkedMapOf(Rarity.EPIC to 2500, Rarity.MYTHIC to 4000, Rarity.LEGENDARY to 2500, Rarity.SPECIAL to 1000)
    )
}

fun Int.pct(): String = String.format(java.util.Locale.getDefault(), "%.2f%%", this / 100.0)

data class TaskDef(val id: String, val title: String, val target: Int, val passXp: Int, val coins: Int)

object Tasks {
    val all = listOf(
        TaskDef("open3", "Открой 3 контейнера", 3, 40, 50),
        TaskDef("open10", "Открой 10 контейнеров", 10, 100, 150),
        TaskDef("open25", "Открой 25 контейнеров", 25, 200, 400),
        TaskDef("nonCommon", "Открой 2 контейнера выше обычного", 2, 60, 100),
        TaskDef("rare3", "Получи 3 предмета редкости «Редкая» и выше", 3, 80, 120),
        TaskDef("epic1", "Получи предмет «Эпическая» или выше", 1, 100, 200),
        TaskDef("legend1", "Получи «Легендарную» или «Особую» редкость", 1, 200, 500),
        TaskDef("collect10", "Собери 10 разных предметов", 10, 120, 200),
        TaskDef("equip", "Экипируй любой предмет", 1, 30, 30),
        TaskDef("sell", "Продай дубликат предмета", 1, 30, 30)
    )
    val byId = all.associateBy { it.id }
}

sealed class Reward {
    data class Coins(val n: Int) : Reward()
    data class ItemR(val itemId: String) : Reward()
}

const val PASS_LEVELS = 20
const val PASS_STEP = 100
const val PASS_MAX = PASS_LEVELS * PASS_STEP
const val PREMIUM_PRICE = 2000

object PassRewards {
    fun get(level: Int, premium: Boolean): Reward =
        if (!premium) {
            when (level) {
                5 -> Reward.ItemR(Catalog.itemId(Rarity.UNCOMMON, Category.GADGET))
                10 -> Reward.ItemR(Catalog.itemId(Rarity.RARE, Category.CHARM))
                15 -> Reward.ItemR(Catalog.itemId(Rarity.EPIC, Category.ARMOR))
                20 -> Reward.ItemR(Catalog.itemId(Rarity.MYTHIC, Category.WEAPON))
                else -> Reward.Coins(40 + level * 10)
            }
        } else {
            when (level) {
                3 -> Reward.ItemR(Catalog.itemId(Rarity.RARE, Category.WEAPON))
                6 -> Reward.ItemR(Catalog.itemId(Rarity.RARE, Category.ARMOR))
                9 -> Reward.ItemR(Catalog.itemId(Rarity.EPIC, Category.GADGET))
                12 -> Reward.ItemR(Catalog.itemId(Rarity.EPIC, Category.CHARM))
                15 -> Reward.ItemR(Catalog.itemId(Rarity.MYTHIC, Category.ARMOR))
                18 -> Reward.ItemR(Catalog.itemId(Rarity.LEGENDARY, Category.WEAPON))
                20 -> Reward.ItemR(Catalog.itemId(Rarity.SPECIAL, Category.CHARM))
                else -> Reward.Coins(100 + level * 20)
            }
        }
}
