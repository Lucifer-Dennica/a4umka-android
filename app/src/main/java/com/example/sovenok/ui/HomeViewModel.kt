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
        viewModelScope.launch {
            HomePrefs.read(getApplication()).collect { _layout.value = it }
        }
    }

    private fun save(new: HomeLayout) {
        _layout.value = new
        viewModelScope.launch { HomePrefs.write(getApplication(), new) }
    }

    fun toggleStyle() = save(
        _layout.value.copy(iconStyle = if (_layout.value.iconStyle == IconStyle.NORMAL) IconStyle.COMPACT else IconStyle.NORMAL)
    )

    fun setStyle(style: IconStyle) = save(_layout.value.copy(iconStyle = style))

    fun toggleHidden(id: String) {
        val cur = _layout.value.hidden
        save(_layout.value.copy(hidden = if (id in cur) cur - id else cur + id))
    }

    fun toggleFavorite(id: String) {
        val cur = _layout.value.favorites
        save(_layout.value.copy(favorites = if (id in cur) cur - id else cur + id))
    }

    fun move(id: String, toIndex: Int) {
        val list = _layout.value.order.toMutableList()
        val from = list.indexOf(id)
        if (from < 0) return
        val target = toIndex.coerceIn(0, list.size - 1)
        val item = list.removeAt(from)
        list.add(target, item)
        save(_layout.value.copy(order = list))
    }

    fun reset() = save(HomeLayout.default())
}
