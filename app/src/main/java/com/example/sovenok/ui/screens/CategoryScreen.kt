package com.example.sovenok.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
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

    val savedHidden = layout.hiddenTasks[categoryId] ?: emptySet()

    var editing by remember { mutableStateOf(false) }
    var draftHidden by remember { mutableStateOf<Set<String>>(savedHidden) }

    // вне редактирования — только видимые; в режиме правки — видимые сверху, скрытые затемнённые снизу
    val visibleTasks = allTasks.filterNot { it.id in savedHidden }
    val hiddenTasks = allTasks.filter { it.id in savedHidden }
    val shownTasks = if (editing) visibleTasks + hiddenTasks else visibleTasks

    fun startEdit() {
        draftHidden = savedHidden
        editing = true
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
                            vm.applyTaskDraft(categoryId, draftHidden)
                            editing = false
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Сохранить")
                        }
                    } else {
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
        if (editing) {
            Text(
                "Красный круг — скрыть иконку, зелёный — вернуть. Сохрани галочкой.",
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
            items(shownTasks, key = { it.id }) { task ->
                if (editing) {
                    EditableTaskTile(
                        task = task,
                        hidden = task.id in draftHidden,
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
    hidden: Boolean,
    onToggleHide: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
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
                        overflow = TextOverflow.Ellipsis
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
