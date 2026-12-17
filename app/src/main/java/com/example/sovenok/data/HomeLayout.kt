package com.example.sovenok.data

enum class IconStyle { NORMAL, COMPACT }

data class HomeLayout(
    val order: List<String>,
    val hidden: Set<String>,
    val favorites: List<String>,
    val iconStyle: IconStyle
) {
    companion object {
        fun default(): HomeLayout = HomeLayout(
            order = AppContent.categories.map { it.id },
            hidden = emptySet(),
            favorites = emptyList(),
            iconStyle = IconStyle.NORMAL
        )
    }
}
