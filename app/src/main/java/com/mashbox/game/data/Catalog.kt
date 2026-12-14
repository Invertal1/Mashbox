package com.mashbox.game.data

import kotlin.random.Random

object Catalog {
    // порядок: оружие, броня, гаджет, талисман
    private val names: Map<Rarity, List<String>> = mapOf(
        Rarity.COMMON to listOf("Ржавый кастет", "Тряпичный жилет", "Мятый фонарик", "Медный жетон"),
        Rarity.UNCOMMON to listOf("Стальной клинок", "Кожаная куртка", "Сканер-пищалка", "Зелёный амулет"),
        Rarity.RARE to listOf("Плазменный нож", "Кевларовый бронежилет", "Дрон-разведчик", "Серебряный брелок"),
        Rarity.EPIC to listOf("Грозовой молот", "Реактивный экзоскелет", "Квантовый переходник", "Фиолетовый кристалл"),
        Rarity.MYTHIC to listOf("Клинок бездны", "Мантия тумана", "Часы времени", "Око Хаоса"),
        Rarity.LEGENDARY to listOf("Золотой разрушитель", "Доспех титана", "Ядро звезды", "Корона Маша"),
        Rarity.SPECIAL to listOf("Радужный лучомёт", "Скафандр Маши", "Портал-генератор", "Сердце контейнера")
    )

    fun itemId(r: Rarity, c: Category) = "${r.name}_${c.name}"

    val items: List<Item> = Rarity.values().flatMap { r ->
        Category.values().mapIndexed { i, c ->
            val m = r.mul
            val (p, d, l, desc) = when (c) {
                Category.WEAPON -> Quad(6 * m, m, 0, "Увеличивает силу атаки.")
                Category.ARMOR -> Quad(m, 6 * m, 0, "Надёжная защита владельца.")
                Category.GADGET -> Quad(2 * m, 2 * m, maxOf(1, m / 2), "Полезная штуковина: понемногу всего.")
                Category.CHARM -> Quad(0, m, m, "Приносит удачу: больше опыта и монет за открытия.")
            }
            Item(itemId(r, c), names.getValue(r)[i], r, c, p, d, l, desc)
        }
    }

    private data class Quad(val a: Int, val b: Int, val c: Int, val d: String)

    val byId: Map<String, Item> = items.associateBy { it.id }

    init {
        // проверка: сумма шансов каждого контейнера ровно 100%
        ContainerType.values().forEach { t ->
            check(t.drops.values.sum() == 10000) { "Шансы ${t.name} != 100%" }
        }
    }

    fun roll(type: ContainerType, rnd: Random = Random.Default): Item {
        var x = rnd.nextInt(10000)
        var chosen = type.drops.keys.first()
        for ((r, bp) in type.drops) {
            if (x < bp) { chosen = r; break }
            x -= bp
        }
        val pool = items.filter { it.rarity == chosen }
        return pool[rnd.nextInt(pool.size)]
    }
}
