package com.example.sovenok.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sovenok.data.HomeLayout
import com.example.sovenok.data.HomePrefs
import com.example.sovenok.data.IconStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val _layout = MutableStateFlow(HomeLayout.default())
    val layout: StateFlow<HomeLayout> = _layout.asStateFlow()

    init {
        viewModelScope.launch { HomePrefs.read(getApplication()).collect { _layout.value = it } }
    }

    private fun save(new: HomeLayout) {
        _layout.value = new
        viewModelScope.launch { HomePrefs.write(getApplication(), new) }
    }

    fun toggleStyle() = save(
        _layout.value.copy(iconStyle = if (_layout.value.iconStyle == IconStyle.NORMAL) IconStyle.COMPACT else IconStyle.NORMAL)
    )
    fun toggleHidden(id: String) {
        val cur = _layout.value.hidden
        save(_layout.value.copy(hidden = if (id in cur) cur - id else cur + id))
    }
    fun moveCategory(id: String, toIndex: Int) {
        val list = _layout.value.order.toMutableList()
        val from = list.indexOf(id); if (from < 0) return
        list.add(toIndex.coerceIn(0, list.size - 1), list.removeAt(from))
        save(_layout.value.copy(order = list))
    }

    fun toggleCompactTasks(categoryId: String) {
        val current = _layout.value.compactTasks[categoryId] ?: false
        save(_layout.value.copy(compactTasks = _layout.value.compactTasks + (categoryId to !current)))
    }
    fun toggleSearchEnabled() = save(_layout.value.copy(searchEnabled = !_layout.value.searchEnabled))

    fun applyTaskDraft(categoryId: String, order: List<String>, hidden: Set<String>) {
        save(
            _layout.value.copy(
                taskOrder = _layout.value.taskOrder + (categoryId to order),
                hiddenTasks = _layout.value.hiddenTasks + (categoryId to hidden)
            )
        )
    }

    fun applyCategoryDraft(order: List<String>, hidden: Set<String>) {
        save(_layout.value.copy(order = order, hidden = hidden))
    }

    fun toggleFavorite(id: String) {
        val cur = _layout.value.favorites
        save(_layout.value.copy(favorites = if (id in cur) cur - id else cur + id))
    }

    fun reset() = save(HomeLayout.default())
}
