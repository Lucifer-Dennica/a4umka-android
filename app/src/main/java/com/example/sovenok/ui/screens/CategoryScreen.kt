package com.example.sovenok.ui.screens

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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

    val savedOrder = layout.taskOrder[categoryId] ?: emptyList()
    val savedHidden = layout.hiddenTasks[categoryId] ?: emptySet()

    var editing by remember { mutableStateOf(false) }
    var draftOrder by remember { mutableStateOf<List<String>>(emptyList()) }
    var draftHidden by remember { mutableStateOf<Set<String>>(emptySet()) }

    val gridState = rememberLazyGridState()
    var dragId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var dragStartScrollOffset by remember { mutableFloatStateOf(0f) }

    val visibleTasks: List<TaskItem> = if (editing) {
        draftOrder.mapNotNull { id -> allTasks.find { it.id == id } }
    } else {
        val ordered = savedOrder.mapNotNull { id -> allTasks.find { it.id == id } }
        val rest = allTasks.filterNot { it.id in savedOrder }
        (ordered + rest).filterNot { it.id in savedHidden }
    }

    fun startEdit() {
        val ordered = savedOrder.mapNotNull { id -> allTasks.find { it.id == id } }
        val rest = allTasks.filterNot { it.id in savedOrder }
        draftOrder = (ordered + rest).map { it.id }
        draftHidden = savedHidden
        editing = true
    }

    fun handleDragMove(info: List<LazyGridItemInfo>, draggedIndex: Int, offset: Offset) {
        val dragged = info.firstOrNull { it.index == draggedIndex } ?: return
        val centerX = dragged.offset.x + dragged.size.width / 2 + offset.x
        val centerY = dragged.offset.y + dragged.size.height / 2 + offset.y
        val target = info.firstOrNull { it.index != draggedIndex &&
            centerX >= it.offset.x && centerX <= it.offset.x + it.size.width &&
            centerY >= it.offset.y && centerY <= it.offset.y + it.size.height } ?: return
        val targetIndex = target.index
        if (targetIndex == draggedIndex) return
        val list = draftOrder.toMutableList()
        val item = list.removeAt(draggedIndex)
        list.add(targetIndex, item)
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
                        IconButton(onClick = { vm.toggleCompactTasks() }) {
                            Icon(if (compact) Icons.Default.ViewDay else Icons.Default.ViewCompact,
                                contentDescription = "Компактные карточки")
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
                "Зажми карточку и перетащи. Красный круг — скрыть, зелёный — вернуть. Сохрани галочкой.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(visibleTasks, key = { _, t -> t.id }) { index, task ->
                val isDragging = dragId == task.id
                if (editing) {
                    EditableTaskTile(
                        task = task,
                        hidden = task.id in draftHidden,
                        isDragging = isDragging,
                        dragOffset = if (isDragging) dragOffset else Offset.Zero,
                        onToggleHide = {
                            draftHidden = if (task.id in draftHidden) draftHidden - task.id else draftHidden + task.id
                        },
                        dragModifier = Modifier.pointerInput(task.id) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    dragId = task.id
                                    dragOffset = Offset.Zero
                                    dragStartScrollOffset = gridState.firstVisibleItemScrollOffset.toFloat()
                                },
                                onDragEnd = { dragId = null; dragOffset = Offset.Zero },
                                onDragCancel = { dragId = null; dragOffset = Offset.Zero },
                                onDrag = { change, amount ->
                                    change.consume()
                                    val currentScroll = gridState.firstVisibleItemScrollOffset.toFloat()
                                    val scrollDelta = currentScroll - dragStartScrollOffset
                                    dragOffset += amount
                                    val info = gridState.layoutInfo.visibleItemsInfo
                                    val idx = draftOrder.indexOf(task.id)
                                    if (idx >= 0) handleDragMove(info, idx, dragOffset - Offset(0f, scrollDelta))
                                }
                            )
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
    isDragging: Boolean,
    dragOffset: Offset,
    onToggleHide: () -> Unit,
    dragModifier: Modifier
) {
    val shape = MaterialTheme.shapes.medium
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 90.dp)
            .then(dragModifier)
            .graphicsLayer {
                if (isDragging) {
                    translationX = dragOffset.x
                    translationY = dragOffset.y
                    scaleX = 1.05f; scaleY = 1.05f; alpha = 0.9f
                }
            }
            .shadow(if (isDragging) 12.dp else 0.dp, shape, clip = false),
        shape = shape,
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (hidden) MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            Column(modifier = Modifier.fillMaxWidth().align(Alignment.CenterStart)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (task.emoji.isNotEmpty()) Text(task.emoji, fontSize = 16.sp, modifier = Modifier.padding(end = 6.dp))
                    Text(task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (!hidden && task.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(task.description, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 11.sp)
                }
            }
            if (task.isInteractive) {
                Icon(Icons.Default.PhoneAndroid, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.TopEnd).size(16.dp))
            }
            FilledIconButton(
                onClick = onToggleHide,
                modifier = Modifier.size(28.dp).align(Alignment.BottomEnd),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (hidden) GreenCircle else RedCircle,
                    contentColor = Color.White
                )
            ) {
                Icon(if (hidden) Icons.Default.Add else Icons.Default.Remove,
                    contentDescription = if (hidden) "Вернуть" else "Скрыть",
                    modifier = Modifier.size(16.dp))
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
                Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (task.isInteractive) Icon(Icons.Default.PhoneAndroid, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
        } else {
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                if (task.isInteractive) {
                    Icon(Icons.Default.PhoneAndroid, contentDescription = "Можно играть на телефоне",
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.TopEnd).size(20.dp))
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(end = if (task.isInteractive) 24.dp else 0.dp)) {
                        if (task.emoji.isNotEmpty()) Text(task.emoji, fontSize = 18.sp, modifier = Modifier.padding(end = 6.dp, top = 2.dp))
                        Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                            maxLines = 3, overflow = TextOverflow.Ellipsis, lineHeight = 18.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(task.description, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        maxLines = 4, overflow = TextOverflow.Ellipsis, lineHeight = 14.sp)
                }
            }
        }
    }
}
