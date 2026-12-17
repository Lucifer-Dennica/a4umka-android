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

    fun read(context: Context): Flow<HomeLayout> = context.homeDataStore.data.map { prefs ->
        val known = AppContent.categories.map { it.id }
        val rawOrder = prefs[KEY_ORDER]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        val order = rawOrder.filter { it in known } + known.filterNot { it in rawOrder }
        val hidden = (prefs[KEY_HIDDEN]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet())
            .filter { it in known }.toSet()
        val favorites = prefs[KEY_FAV]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        val style = if (prefs[KEY_STYLE] == "compact") IconStyle.COMPACT else IconStyle.NORMAL
        HomeLayout(order, hidden, favorites, style)
    }

    suspend fun write(context: Context, layout: HomeLayout) {
        context.homeDataStore.edit { prefs ->
            prefs[KEY_ORDER] = layout.order.joinToString(",")
            prefs[KEY_HIDDEN] = layout.hidden.joinToString(",")
            prefs[KEY_FAV] = layout.favorites.joinToString(",")
            prefs[KEY_STYLE] = if (layout.iconStyle == IconStyle.COMPACT) "compact" else "normal"
        }
    }
}
