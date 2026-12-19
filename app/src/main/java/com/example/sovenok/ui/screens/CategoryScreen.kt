package com.example.sovenok.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sovenok.data.AppContent
import com.example.sovenok.data.TaskItem
import com.example.sovenok.ui.HomeViewModel

private val RedCircle = Color(0xFFD32F2F)
private val GreenCircle = Color(0xFF2E7D32)
private val ArrowDisabled = Color(0xFFBDBDBD)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    categoryId: String,
    onTaskClick: (String) -> Unit,
    onBack: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val category = remember(categoryId) { AppContent.categoryById(categoryId) }
    val allTasks = remember(categoryId) { AppContent.tasksFor(categoryId) }
    val layout by vm.layout.collectAsState()
    val compact = layout.compactTasks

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(category?.title ?: "Раздел") },
                navigationIcon = {
                    IconButton(onClick = { if (editing) editing = false else onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (editing) {
                        IconButton(onClick = { editing = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Отмена")
                        }
                        IconButton(onClick = {
                            vm.applyTaskDraft(categoryId, draftOrder, draftHidden)
                            editing = false
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Сохранить")
                        }
                    } else {
                        IconButton(onClick = { showSearch = !showSearch }) {
                            Icon(
                                if (showSearch) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Поиск"
                            )
                        }
                        IconButton(onClick = { vm.toggleCompactTasks() }) {
                            Icon(
                                if (compact) Icons.Default.ViewDay else Icons.Default.ViewCompact,
                                contentDescription = "Компактные карточки"
                            )
                        }
                        IconButton(onClick = { startEdit() }) {
                            Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (showSearch && !editing) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Поиск по названию...") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Очистить")
                        }
                    }
                }
            )
        }
        if (editing) {
            Text(
                "Стрелки — переместить иконку. Красный круг — скрыть, зелёный — вернуть. Сохрани галочкой.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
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
                        onToggleHide = {
                            draftHidden = if (task.id in draftHidden) draftHidden - task.id else draftHidden + task.id
                        }
                    )
                } else {
                    TaskTile(task = task, compact = compact, onClick = { onTaskClick(task.id) })
                }
            }
        }
    }
}

@Composable
private fun EditableTaskTile(
    task: TaskItem,
    index: Int,
    total: Int,
    hidden: Boolean,
    onMove: (Int) -> Unit,
    onToggleHide: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (hidden) MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(modifier = Modifier.fillMaxWidth().align(Alignment.CenterStart)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (task.emoji.isNotEmpty()) Text(task.emoji, fontSize = 16.sp, modifier = Modifier.padding(end = 6.dp))
                    Text(
                        task.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(end = 70.dp) // место под блок стрелок
                    )
                }
                if (task.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 11.sp
                    )
                }
            }
            if (task.isInteractive) {
                Icon(
                    Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.TopEnd).size(16.dp)
                )
            }
            // Блок 4 стрелок 2x2 в правом верхнем углу
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    ArrowButton(
                        icon = Icons.Default.KeyboardArrowUp,
                        enabled = index >= 2,
                        onClick = { onMove(-2) }
                    )
                    ArrowButton(
                        icon = Icons.Default.KeyboardArrowRight,
                        enabled = index % 2 == 0 && index + 1 < total,
                        onClick = { onMove(1) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    ArrowButton(
                        icon = Icons.Default.KeyboardArrowLeft,
                        enabled = index % 2 == 1 && index - 1 >= 0,
                        onClick = { onMove(-1) }
                    )
                    ArrowButton(
                        icon = Icons.Default.KeyboardArrowDown,
                        enabled = index + 2 < total,
                        onClick = { onMove(2) }
                    )
                }
            }
            // Кнопка скрытия/возврата в правом нижнем углу
            FilledIconButton(
                onClick = onToggleHide,
                modifier = Modifier.size(30.dp).align(Alignment.BottomEnd),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (hidden) GreenCircle else RedCircle,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    if (hidden) Icons.Default.Add else Icons.Default.Remove,
                    contentDescription = if (hidden) "Вернуть" else "Скрыть",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ArrowButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(26.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = if (enabled) MaterialTheme.colorScheme.primary else ArrowDisabled
        )
    }
}

@Composable
private fun TaskTile(task: TaskItem, compact: Boolean, onClick: () -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = if (compact) 64.dp else 130.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
        onClick = onClick
    ) {
        if (compact) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (task.emoji.isNotEmpty()) Text(task.emoji, fontSize = 18.sp, modifier = Modifier.padding(end = 8.dp))
                Text(
                    task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (task.isInteractive) {
                    Icon(
                        Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                if (task.isInteractive) {
                    Icon(
                        Icons.Default.PhoneAndroid,
                        contentDescription = "Можно играть на телефоне",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.TopEnd).size(20.dp)
                    )
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(end = if (task.isInteractive) 24.dp else 0.dp)) {
                        if (task.emoji.isNotEmpty()) Text(task.emoji, fontSize = 18.sp, modifier = Modifier.padding(end = 6.dp, top = 2.dp))
                        Text(
                            task.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}
