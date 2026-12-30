package com.example.sovenok.data

enum class IconStyle { NORMAL, COMPACT }

data class HomeLayout(
    val order: List<String>,
    val hidden: Set<String>,
    val favorites: List<String>,
    val iconStyle: IconStyle,
    val taskOrder: Map<String, List<String>> = emptyMap(),
    val hiddenTasks: Map<String, Set<String>> = emptyMap(),
    val compactTasks: Map<String, Boolean> = emptyMap(),
    val searchEnabled: Boolean = true
) {
    companion object {
        fun default(): HomeLayout = HomeLayout(
            order = AppContent.getCategories(LocaleManager.Language.RU).map { it.id },
            hidden = emptySet(),
            favorites = emptyList(),
            iconStyle = IconStyle.NORMAL
        )
    }
}
