package com.example.sovenok.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.RemoveCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sovenok.data.*
import com.example.sovenok.ui.HomeViewModel
import com.example.sovenok.ui.components.YandexBannerAd
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    categoryId: String,
    onTaskClick: (String) -> Unit,
    onBack: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val category = remember(categoryId) { AppContent.categoryById(categoryId) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiLang by LocaleManager.getSectionUiLanguage(categoryId).collectAsState()
    val be = categoryId == "reading-by" && uiLang == LocaleManager.Language.BE
    val allTasks = remember(categoryId, uiLang) { AppContent.tasksFor(categoryId, uiLang) }
    LaunchedEffect(categoryId) { LocaleManager.loadSectionLanguage(context, categoryId) }
    val layout by vm.layout.collectAsState()
    val compact = layout.compactTasks[categoryId] ?: false
    val searchEnabled = layout.searchEnabled

    val savedOrder = layout.taskOrder[categoryId] ?: emptyList()
    val savedHidden = layout.hiddenTasks[categoryId] ?: emptySet()

    var editing by remember { mutableStateOf(false) }
    var draftOrder by remember { mutableStateOf<List<String>>(emptyList()) }
    var draftHidden by remember { mutableStateOf<Set<String>>(emptySet()) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    val visibleTasks: List<TaskItem> = if (editing) {
        draftOrder.mapNotNull { id -> allTasks.find { it.id == id } }
    } else {
        val ordered = savedOrder.mapNotNull { id -> allTasks.find { it.id == id } }
        val rest = allTasks.filterNot { it.id in savedOrder }
        val base = (ordered + rest).filterNot { it.id in savedHidden }
        if (searchQuery.isBlank()) base
        else base.filter { it.title.contains(searchQuery, ignoreCase = true) || it.description.contains(searchQuery, ignoreCase = true) }
    }

    fun startEdit() {
        val ordered = savedOrder.mapNotNull { id -> allTasks.find { it.id == id } }
        val rest = allTasks.filterNot { it.id in savedOrder }
        draftOrder = (ordered + rest).map { it.id }
        draftHidden = savedHidden
        editing = true
    }

    fun moveTask(fromIndex: Int, toIndex: Int) {
        if (toIndex < 0 || toIndex >= draftOrder.size || fromIndex == toIndex) return
        val list = draftOrder.toMutableList()
        val item = list.removeAt(fromIndex)
        list.add(toIndex, item)
        draftOrder = list
    }

    val headerTitle = when {
        be && categoryId == "reading-by" -> "Чытанне (Беларуская мова)"
        !be && categoryId == "reading-by" -> "Чтение (Белорусский язык)"
        else -> category?.title ?: "Раздел"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(headerTitle) },
                navigationIcon = {
                    IconButton(onClick = { if (editing) editing = false else onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (be) "Назад" else "Назад")
                    }
                },
                actions = {                   
                    if (categoryId == "reading-by") {
                        IconButton(onClick = {
                            scope.launch {
                                LocaleManager.setSectionUiLanguage(
                                    context,
                                    categoryId,
                                    if (be) LocaleManager.Language.RU else LocaleManager.Language.BE
                                )
                            }
                        }) {
                            Text(text = if (be) "🇧🇾" else "🇷🇺", fontSize = 20.sp)
                        }
                    }
                    if (editing) {
                        IconButton(onClick = { editing = false }) { Icon(Icons.Default.Close, contentDescription = "Отмена") }
                        IconButton(onClick = { vm.applyTaskDraft(categoryId, draftOrder, draftHidden); editing = false }) {
                            Icon(Icons.Default.Check, contentDescription = "Сохранить")
                        }
                    } else {
                        if (searchEnabled) {
                            IconButton(onClick = { showSearch = !showSearch }) {
                                Icon(if (showSearch) Icons.Default.Close else Icons.Default.Search, contentDescription = "Поиск")
                            }
                        }
                        IconButton(onClick = { vm.toggleCompactTasks(categoryId) }) {
                            Icon(if (compact) Icons.Default.ViewDay else Icons.Default.ViewCompact, contentDescription = "Компактные карточки")
                        }
                        IconButton(onClick = { startEdit() }) { Icon(Icons.Default.Edit, contentDescription = "Редактировать") }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (showSearch && !editing && searchEnabled) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text(if (be) "Пошук па назве..." else "Поиск по названию...") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Close, contentDescription = "Очистить") }
                        }
                    }
                )
            }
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
                itemsIndexed(visibleTasks, key = { _, t -> t.id }) { index, task ->
                    if (editing) {
                        EditableTaskTile(
                            task = task,
                            index = index,
                            total = visibleTasks.size,
                            hidden = task.id in draftHidden,
                            onMove = { delta -> moveTask(index, index + delta) },
                            onToggleHide = { draftHidden = if (task.id in draftHidden) draftHidden - task.id else draftHidden + task.id }
                        )
                    } else {
                        TaskTile(task = task, compact = compact, onClick = { onTaskClick(task.id) })
                    }
                }
            }
            YandexBannerAd(adUnitId = "demo-banner-yandex")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskTile(task: TaskItem, compact: Boolean, onClick: () -> Unit) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (compact) 64.dp else 120.dp)
    ) {
        Row(
            modifier = Modifier.padding(if (compact) 10.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = task.emoji,
                fontSize = if (compact) 28.sp else 32.sp,
                modifier = Modifier.padding(end = if (compact) 10.dp else 12.dp)
            )
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp)
            ) {
                Text(
                    text = task.title,
                    style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = if (compact) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (!compact) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditableTaskTile(
    task: TaskItem,
    index: Int,
    total: Int,
    hidden: Boolean,
    onMove: (Int) -> Unit,
    onToggleHide: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (hidden) Color(0xFFF5F5F5) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(task.emoji, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    task.title,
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
