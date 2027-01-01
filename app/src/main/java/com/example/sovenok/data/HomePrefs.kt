package com.example.sovenok.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.homeDataStore by preferencesDataStore(name = "home_layout")

object HomePrefs {
    private val KEY_ORDER = stringPreferencesKey("order")
    private val KEY_HIDDEN = stringPreferencesKey("hidden")
    private val KEY_FAV = stringPreferencesKey("favorites")
    private val KEY_STYLE = stringPreferencesKey("icon_style")
    private val KEY_TASK_ORDER = stringPreferencesKey("task_order")
    private val KEY_HIDDEN_TASKS = stringPreferencesKey("hidden_tasks")
    private val KEY_COMPACT_TASKS = stringPreferencesKey("compact_tasks")
    private val KEY_SEARCH = stringPreferencesKey("search_enabled")

    fun read(context: Context): Flow<HomeLayout> = context.homeDataStore.data.map { p ->
        val known = AppContent.getCategories(LocaleManager.Language.RU).map { it.id }
        val rawOrder = p[KEY_ORDER]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        val order = rawOrder.filter { it in known } + known.filterNot { it in rawOrder }
        val hidden = (p[KEY_HIDDEN]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet())
            .filter { it in known }.toSet()
        val favorites = p[KEY_FAV]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        val style = if (p[KEY_STYLE] == "compact") IconStyle.COMPACT else IconStyle.NORMAL
        val taskOrder = decodeMap(p[KEY_TASK_ORDER] ?: "")
        val hiddenTasks = decodeMap(p[KEY_HIDDEN_TASKS] ?: "").mapValues { it.value.toSet() }
        val compactMap = decodeBoolMap(p[KEY_COMPACT_TASKS] ?: "")
        val search = p[KEY_SEARCH] != "0"
        HomeLayout(order, hidden, favorites, style, taskOrder, hiddenTasks, compactMap, search)
    }

    suspend fun write(context: Context, l: HomeLayout) {
        context.homeDataStore.edit { p ->
            p[KEY_ORDER] = l.order.joinToString(",")
            p[KEY_HIDDEN] = l.hidden.joinToString(",")
            p[KEY_FAV] = l.favorites.joinToString(",")
            p[KEY_STYLE] = if (l.iconStyle == IconStyle.COMPACT) "compact" else "normal"
            p[KEY_TASK_ORDER] = encodeMap(l.taskOrder)
            p[KEY_HIDDEN_TASKS] = encodeMap(l.hiddenTasks.mapValues { it.value.toList() })
            p[KEY_COMPACT_TASKS] = encodeBoolMap(l.compactTasks)
            p[KEY_SEARCH] = if (l.searchEnabled) "1" else "0"
        }
    }

    private fun encodeMap(map: Map<String, List<String>>): String =
        map.entries.joinToString(";") { (k, v) -> "$k:${v.joinToString(",")}" }

    private fun decodeMap(s: String): Map<String, List<String>> {
        if (s.isBlank()) return emptyMap()
        return s.split(";").mapNotNull { part ->
            val idx = part.indexOf(':')
            if (idx < 0) null
            else part.substring(0, idx) to part.substring(idx + 1).split(",").filter { it.isNotBlank() }
        }.toMap()
    }

    private fun encodeBoolMap(map: Map<String, Boolean>): String =
        map.entries.joinToString(";") { (k, v) -> "$k:${if (v) "1" else "0"}" }

    private fun decodeBoolMap(s: String): Map<String, Boolean> {
        if (s.isBlank()) return emptyMap()
        return s.split(";").mapNotNull { part ->
            val idx = part.indexOf(':')
            if (idx < 0) null
            else part.substring(0, idx) to (part.substring(idx + 1) == "1")
        }.toMap()
    }
}
