package com.mashbox.game.data

import org.json.JSONArray
import org.json.JSONObject

data class GameSettings(
    val sound: Boolean = true,
    val music: Boolean = true,
    val vibration: Boolean = true,
    val quality: Int = 2 // 0 низкое, 1 среднее, 2 высокое
)

data class Stats(
    val opened: Int = 0,
    val byType: Map<String, Int> = emptyMap(),
    val itemsTotal: Int = 0,
    val sold: Int = 0
)

data class GameState(
    val name: String = "Игрок",
    val avatar: Int = 0,
    val xp: Int = 0,
    val coins: Int = 300,
    val passXp: Int = 0,
    val premium: Boolean = false,
    val claimedFree: Set<Int> = emptySet(),
    val claimedPremium: Set<Int> = emptySet(),
    val inventory: Map<String, Int> = emptyMap(),
    val equipped: Map<String, String> = emptyMap(),
    val stats: Stats = Stats(),
    val taskProgress: Map<String, Int> = emptyMap(),
    val taskClaimed: Set<String> = emptySet(),
    val settings: GameSettings = GameSettings()
)

data class LevelInfo(val level: Int, val cur: Int, val need: Int)

fun levelInfo(xp: Int): LevelInfo {
    var l = 1
    var r = xp
    while (r >= 100 * l) { r -= 100 * l; l++ }
    return LevelInfo(l, r, 100 * l)
}

fun GameState.passLevel(): Int = minOf(PASS_LEVELS, passXp / PASS_STEP)
private fun GameState.eq() = equipped.values.mapNotNull { Catalog.byId[it] }
fun GameState.totalPower() = eq().sumOf { it.power }
fun GameState.totalDefense() = eq().sumOf { it.defense }
fun GameState.luck() = eq().sumOf { it.luck }
fun GameState.owned() = inventory.count { it.value > 0 }

object GameStateJson {
    private fun mapJson(m: Map<String, Int>) = JSONObject().also { o -> m.forEach { (k, v) -> o.put(k, v) } }
    private fun intMap(o: JSONObject?): Map<String, Int> {
        if (o == null) return emptyMap()
        val r = HashMap<String, Int>()
        o.keys().forEach { k -> r[k] = o.getInt(k) }
        return r
    }
    private fun intSet(o: JSONObject, key: String): Set<Int> {
        val a = o.optJSONArray(key) ?: return emptySet()
        return (0 until a.length()).map { a.getInt(it) }.toSet()
    }
    private fun strSet(o: JSONObject, key: String): Set<String> {
        val a = o.optJSONArray(key) ?: return emptySet()
        return (0 until a.length()).map { a.getString(it) }.toSet()
    }

    fun toJson(s: GameState): String {
        val o = JSONObject()
        o.put("name", s.name); o.put("avatar", s.avatar); o.put("xp", s.xp); o.put("coins", s.coins)
        o.put("passXp", s.passXp); o.put("premium", s.premium)
        o.put("claimedFree", JSONArray(s.claimedFree.toList()))
        o.put("claimedPremium", JSONArray(s.claimedPremium.toList()))
        o.put("inventory", mapJson(s.inventory))
        o.put("equipped", JSONObject().also { j -> s.equipped.forEach { (k, v) -> j.put(k, v) } })
        o.put("stats", JSONObject().also {
            it.put("opened", s.stats.opened); it.put("itemsTotal", s.stats.itemsTotal)
            it.put("sold", s.stats.sold); it.put("byType", mapJson(s.stats.byType))
        })
        o.put("taskProgress", mapJson(s.taskProgress))
        o.put("taskClaimed", JSONArray(s.taskClaimed.toList()))
        o.put("settings", JSONObject().also {
            it.put("sound", s.settings.sound); it.put("music", s.settings.music)
            it.put("vibration", s.settings.vibration); it.put("quality", s.settings.quality)
        })
        return o.toString()
    }

    fun parse(text: String): GameState {
        val o = JSONObject(text)
        val st = o.optJSONObject("stats")
        val se = o.optJSONObject("settings")
        val eqObj = o.optJSONObject("equipped")
        val eq = HashMap<String, String>()
        eqObj?.keys()?.forEach { k -> eq[k] = eqObj.getString(k) }
        val d = GameState()
        return GameState(
            name = o.optString("name", d.name),
            avatar = o.optInt("avatar", 0),
            xp = o.optInt("xp", 0),
            coins = o.optInt("coins", d.coins),
            passXp = o.optInt("passXp", 0),
            premium = o.optBoolean("premium", false),
            claimedFree = intSet(o, "claimedFree"),
            claimedPremium = intSet(o, "claimedPremium"),
            inventory = intMap(o.optJSONObject("inventory")).filter { Catalog.byId.containsKey(it.key) },
            equipped = eq.filter { Catalog.byId.containsKey(it.value) },
            stats = Stats(
                opened = st?.optInt("opened", 0) ?: 0,
                byType = intMap(st?.optJSONObject("byType")),
                itemsTotal = st?.optInt("itemsTotal", 0) ?: 0,
                sold = st?.optInt("sold", 0) ?: 0
            ),
            taskProgress = intMap(o.optJSONObject("taskProgress")),
            taskClaimed = strSet(o, "taskClaimed"),
            settings = GameSettings(
                sound = se?.optBoolean("sound", true) ?: true,
                music = se?.optBoolean("music", true) ?: true,
                vibration = se?.optBoolean("vibration", true) ?: true,
                quality = se?.optInt("quality", 2) ?: 2
            )
        )
    }
}

class Repository(ctx: android.content.Context) {
    private val sp = ctx.getSharedPreferences("mashbox_save", android.content.Context.MODE_PRIVATE)

    fun load(): GameState = try {
        sp.getString("state", null)?.let { GameStateJson.parse(it) } ?: GameState()
    } catch (e: Exception) {
        GameState()
    }

    fun save(s: GameState) {
        try { sp.edit().putString("state", GameStateJson.toJson(s)).commit() } catch (e: Exception) { /* ignore */ }
    }

    fun clear() {
        try { sp.edit().clear().commit() } catch (e: Exception) { /* ignore */ }
    }
}
