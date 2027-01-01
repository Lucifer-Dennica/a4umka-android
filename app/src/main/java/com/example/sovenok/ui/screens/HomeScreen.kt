package com.example.sovenok.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sovenok.data.AppContent
import com.example.sovenok.data.Category
import com.example.sovenok.data.IconStyle
import com.example.sovenok.data.LocaleManager
import com.example.sovenok.ui.HomeViewModel
import com.example.sovenok.ui.components.YandexBannerAd

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCategoryClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val layout by vm.layout.collectAsState()
    val compact = layout.iconStyle == IconStyle.COMPACT

    val currentLang by LocaleManager.getLanguageFlow(context).collectAsState(initial = LocaleManager.Language.RU)
    val be = currentLang == LocaleManager.Language.BE

    val allCategories = remember(currentLang) { AppContent.getCategories(currentLang) }
    val categories = remember(layout, currentLang) {
        allCategories
            .filterNot { layout.hidden.contains(it.id) }
            .sortedBy { layout.order.indexOf(it.id) }
    }

    var editing by remember { mutableStateOf(false) }
    var draftHidden by remember { mutableStateOf<Set<String>>(emptySet()) }
    var draftOrder by remember { mutableStateOf<List<String>>(emptyList()) }

    fun startEdit() {
        draftOrder = allCategories.sortedBy { layout.order.indexOf(it.id) }.map { it.id }
        draftHidden = layout.hidden
        editing = true
    }

    fun moveCategory(fromIndex: Int, toIndex: Int) {
        if (toIndex < 0 || toIndex >= draftOrder.size || fromIndex == toIndex) return
        val list = draftOrder.toMutableList()
        val item = list.removeAt(fromIndex)
        list.add(toIndex, item)
        draftOrder = list
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Совёнок") },
                actions = {
                    if (editing) {
                        IconButton(onClick = { editing = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Отмена")
                        }
                        IconButton(onClick = {
                            vm.applyCategoryDraft(draftOrder, draftHidden)
                            editing = false
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Сохранить")
                        }
                    } else {
                        IconButton(onClick = { vm.toggleStyle() }) {
                            Icon(
                                if (compact) Icons.Default.ViewDay else Icons.Default.ViewCompact,
                                contentDescription = if (compact) "Обычные иконки" else "Уменьшенные иконки"
                            )
                        }
                        IconButton(onClick = { startEdit() }) {
                            Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                        }
                        IconButton(onClick = onSettingsClick) {
                            Icon(Icons.Default.Settings, contentDescription = "Настройки")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (editing) {
                Text(
                    if (be) "Стрэлкі — перамясціць іконку. Чырвоны круг — схаваць, зялёны — вярнуць. Захавай галачкай."
                    else "Стрелки — переместить иконку. Красный круг — скрыть, зелёный — вернуть. Сохрани галочкой.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(
                    if (editing) draftOrder.mapNotNull { id -> allCategories.find { it.id == id } }
                    else categories,
                    key = { _, c -> c.id }
                ) { index, category ->
                    if (editing) {
                        EditableCategoryTile(
                            category = category,
                            index = index,
                            total = draftOrder.size,
                            hidden = category.id in draftHidden,
                            onMove = { delta -> moveCategory(index, index + delta) },
                            onToggleHide = {
                                draftHidden = if (category.id in draftHidden) draftHidden - category.id else draftHidden + category.id
                            }
                        )
                    } else {
                        CategoryTile(category = category, compact = compact, onClick = { onCategoryClick(category.id) })
                    }
                }
            }
            YandexBannerAd(adUnitId = "demo-banner-yandex")
        }
    }
}

@Composable
private fun CategoryTile(category: Category, compact: Boolean, onClick: () -> Unit) {
    val enabled = category.isReady
    val disabledColor = Color(0xFFBDBDBD)
    val badgeColor = Color(0xFFFF9800)

    if (compact) {
        ElevatedCard(
            onClick = { if (enabled) onClick() },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = if (enabled) MaterialTheme.colorScheme.primary else disabledColor
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (enabled) MaterialTheme.colorScheme.onSurface else disabledColor
                    )
                }
                if (!enabled) {
                    Text(
                        text = "Скоро",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(badgeColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    } else {
        ElevatedCard(
            onClick = { if (enabled) onClick() },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(140.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = if (enabled) MaterialTheme.colorScheme.primary else disabledColor
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        color = if (enabled) MaterialTheme.colorScheme.onSurface else disabledColor
                    )
                }
                if (!enabled) {
                    Text(
                        text = "Скоро",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(badgeColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EditableCategoryTile(
    category: Category,
    index: Int,
    total: Int,
    hidden: Boolean,
    onMove: (Int) -> Unit,
    onToggleHide: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (hidden) Color(0xFFF5F5F5) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = if (hidden) Color(0xFF9E9E9E) else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleHide) {
                    Icon(
                        if (hidden) Icons.Default.CheckCircle else Icons.Default.RemoveCircle,
                        contentDescription = null,
                        tint = if (hidden) Color(0xFF4CAF50) else Color(0xFFE53935)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = { onMove(-1) }, enabled = index > 0) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null)
                }
                IconButton(onClick = { onMove(-2) }, enabled = index >= 2) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = null)
                }
                IconButton(onClick = { onMove(2) }, enabled = index + 2 < total) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                }
                IconButton(onClick = { onMove(1) }, enabled = index < total - 1) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                }
            }
        }
    }
}
