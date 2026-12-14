package com.mashbox.game.logic

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.mashbox.game.audio.SoundFx
import com.mashbox.game.data.*

enum class Screen { HOME, INVENTORY, EQUIP, PASS, PROFILE, SETTINGS, OPENING, REWARD }

data class Drop(
    val item: Item,
    val isNew: Boolean,
    val count: Int,
    val type: ContainerType,
    val xp: Int,
    val passXp: Int,
    val levelUp: Boolean
)

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)

    var state by mutableStateOf(repo.load())
        private set
    var selected by mutableStateOf(ContainerType.COMMON)
        private set
    var drop by mutableStateOf<Drop?>(null)
        private set
    var welcomeDone by mutableStateOf(false)

    private val stack = mutableStateListOf(Screen.HOME)
    val screen: Screen get() = stack[stack.size - 1]

    init { SoundFx.sync(state.settings) }

    // ---------- навигация ----------
    fun go(s: Screen) { stack.add(s) }
    fun replace(s: Screen) { stack[stack.size - 1] = s }
    fun back() { if (stack.size > 1) stack.removeAt(stack.size - 1) }
    fun goHome() { while (stack.size > 1) stack.removeAt(stack.size - 1) }
    fun onBack() {
        when (screen) {
            Screen.OPENING -> replace(Screen.REWARD)
            Screen.REWARD -> goHome()
            else -> back()
        }
    }

    fun cycle(d: Int) {
        val v = ContainerType.values()
        selected = v[(selected.ordinal + d + v.size) % v.size]
    }

    private fun commit(n: GameState) {
        state = n
        repo.save(n)
        SoundFx.sync(n.settings)
    }

    private fun GameState.progress(id: String, by: Int = 1): GameState {
        val def = Tasks.byId[id] ?: return this
        val cur = taskProgress[id] ?: 0
        return copy(taskProgress = taskProgress + (id to minOf(def.target, cur + by)))
    }

    private fun GameState.addItem(id: String): GameState =
        copy(
            inventory = inventory + (id to ((inventory[id] ?: 0) + 1)),
            stats = stats.copy(itemsTotal = stats.itemsTotal + 1)
        )

    // ---------- открытие контейнера ----------
    fun tryOpen(): Boolean {
        val type = selected
        val s = state
        if (s.coins < type.price) return false
        val item = Catalog.roll(type)
        val had = s.inventory[item.id] ?: 0
        val r = item.rarity
        val bonus = 1.0 + s.luck() / 100.0
        val xpGain = ((20 + r.ordinal * 15 + type.ordinal * 8) * bonus).toInt()
        val passGain = 10 + 5 * r.ordinal + type.ordinal * 2
        val before = levelInfo(s.xp).level

        var n = s.copy(
            coins = s.coins - type.price,
            xp = s.xp + xpGain,
            passXp = minOf(PASS_MAX, s.passXp + passGain)
        ).addItem(item.id)
        n = n.copy(
            stats = n.stats.copy(
                opened = n.stats.opened + 1,
                byType = n.stats.byType + (type.name to ((n.stats.byType[type.name] ?: 0) + 1))
            )
        )
        n = n.progress("open3").progress("open10").progress("open25")
        if (type != ContainerType.COMMON) n = n.progress("nonCommon")
        if (r.ordinal >= Rarity.RARE.ordinal) n = n.progress("rare3")
        if (r.ordinal >= Rarity.EPIC.ordinal) n = n.progress("epic1")
        if (r.ordinal >= Rarity.LEGENDARY.ordinal) n = n.progress("legend1")
        if (had == 0) n = n.progress("collect10")

        commit(n)
        drop = Drop(item, had == 0, had + 1, type, xpGain, passGain, levelInfo(n.xp).level > before)
        return true
    }

    // ---------- задания и MashPass ----------
    fun claimTask(id: String): Boolean {
        val d = Tasks.byId[id] ?: return false
        val s = state
        if (id in s.taskClaimed || (s.taskProgress[id] ?: 0) < d.target) return false
        commit(
            s.copy(
                coins = s.coins + d.coins,
                passXp = minOf(PASS_MAX, s.passXp + d.passXp),
                taskClaimed = s.taskClaimed + id
            )
        )
        SoundFx.claim()
        return true
    }

    fun claimPass(level: Int, premium: Boolean): Boolean {
        val s = state
        if (s.passLevel() < level) return false
        if (premium && !s.premium) return false
        val claimed = if (premium) s.claimedPremium else s.claimedFree
        if (level in claimed) return false
        var n = when (val rw = PassRewards.get(level, premium)) {
            is Reward.Coins -> s.copy(coins = s.coins + rw.n)
            is Reward.ItemR -> s.addItem(rw.itemId)
        }
        n = if (premium) n.copy(claimedPremium = n.claimedPremium + level)
        else n.copy(claimedFree = n.claimedFree + level)
        commit(n)
        SoundFx.claim()
        return true
    }

    fun buyPremium(): Boolean {
        val s = state
        if (s.premium || s.coins < PREMIUM_PRICE) return false
        commit(s.copy(coins = s.coins - PREMIUM_PRICE, premium = true))
        SoundFx.claim()
        return true
    }

    // ---------- снаряжение / инвентарь ----------
    fun equip(id: String) {
        val it = Catalog.byId[id] ?: return
        if ((state.inventory[id] ?: 0) <= 0) return
        commit(state.copy(equipped = state.equipped + (it.category.name to id)).progress("equip"))
    }

    fun unequip(c: Category) {
        commit(state.copy(equipped = state.equipped - c.name))
    }

    fun sell(id: String) {
        val it = Catalog.byId[id] ?: return
        val c = state.inventory[id] ?: 0
        if (c <= 1) return
        commit(
            state.copy(
                coins = state.coins + it.rarity.sell,
                inventory = state.inventory + (id to (c - 1)),
                stats = state.stats.copy(sold = state.stats.sold + 1)
            ).progress("sell")
        )
    }

    // ---------- профиль / настройки ----------
    fun setName(name: String) {
        val n = name.trim().take(14)
        if (n.isNotEmpty()) commit(state.copy(name = n))
    }

    fun setAvatar(i: Int) = commit(state.copy(avatar = i))
    fun updateSettings(f: (GameSettings) -> GameSettings) = commit(state.copy(settings = f(state.settings)))

    fun resetProgress() {
        repo.clear()
        commit(GameState())
        selected = ContainerType.COMMON
        drop = null
        goHome()
    }
}
