package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.sovenok.data.CustomImagesRepository
import com.example.sovenok.data.MnemoText

@Composable
fun MnemoImagesEditorDialog(
    texts: List<MnemoText>,
    onDismiss: () -> Unit,
    onChanged: () -> Unit,
    onPickImage: (String, Int) -> Unit,
    onHide: (String, Int) -> Unit,
    onResetCell: (String, Int) -> Unit
) {
    val context = LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    var showActions by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var selectedTextId by remember { mutableStateOf(texts.firstOrNull()?.id) }
    val selectedText = texts.find { it.id == selectedTextId }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Картинки", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                
                if (texts.size > 1) {
                    Spacer(Modifier.height(8.dp))
                    Text("Выберите текст:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(Modifier.height(4.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.heightIn(max = 120.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(texts) { text ->
                            FilterChip(
                                selected = text.id == selectedTextId,
                                onClick = { selectedTextId = text.id },
                                label = { Text(text.title, maxLines = 1, fontSize = 12.sp) }
                            )
                        }
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                Text("Нажми на клеточку, чтобы заменить эмодзи своей картинкой или убрать её.", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(12.dp))
                
                if (selectedText != null) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(selectedText.lines) { index, line ->
                            val value = remember(version, selectedText.id, index) { CustomImagesRepository.getValue(context, selectedText.id, index) }
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF5F5F0))
                                    .clickable { showActions = selectedText.id to index },
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    value == null -> Text(line.emoji, fontSize = 40.sp)
                                    value == "" -> Icon(Icons.Default.Close, contentDescription = "скрыто", tint = Color.Gray)
                                    else -> {
                                        val bmp = remember(version, value) { CustomImagesRepository.loadBitmap(context, value) }
                                        if (bmp != null) Image(bitmap = bmp.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize().padding(6.dp))
                                        else Text(line.emoji, fontSize = 40.sp)
                                    }
                                }
                                Text("${index + 1}", modifier = Modifier.align(Alignment.TopStart).padding(6.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        texts.forEach { text ->
                            CustomImagesRepository.clearText(context, text.id)
                        }
                        version++
                        onChanged()
                    }) { Text("Сбросить всё") }
                    Button(onClick = onDismiss) { Text("Готово") }
                }
            }
        }
    }

    showActions?.let { (textId, idx) ->
        AlertDialog(
            onDismissRequest = { showActions = null },
            title = { Text("Клетка ${idx + 1}") },
            text = { Text("Замените эмодзи своей картинкой или уберите её.") },
            confirmButton = {
                TextButton(onClick = { showActions = null; onPickImage(textId, idx) }) { Text("Загрузить картинку") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showActions = null; onHide(textId, idx); version++ }) { Text("Скрыть") }
                    TextButton(onClick = { showActions = null; onResetCell(textId, idx); version++ }) { Text("Вернуть эмодзи") }
                }
            }
        )
    }
}
