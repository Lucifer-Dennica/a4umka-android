package com.example.sovenok.ui.screens.reading

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
    text: MnemoText,
    onDismiss: () -> Unit,
    onChanged: () -> Unit
) {
    val context = LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    var showActions by remember { mutableStateOf<Int?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Картинки: ${text.title}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text("Нажми на клеточку, чтобы заменить эмодзи своей картинкой или убрать её.", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(text.lines) { index, line ->
                        val value = remember(version, text.id, index) { CustomImagesRepository.getValue(context, text.id, index) }
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF5F5F0))
                                .clickable { showActions = index },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                value == null -> Text(line.emoji, fontSize = 40.sp)
                                value == "" -> Icon(Icons.Default.Close, contentDescription = "скрыто", tint = Color.Gray)
                                else -> {
                                    val bmp = remember(version, value) { CustomImagesRepository.loadBitmap(context, value) }
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize().padding(6.dp)
                                        )
                                    } else Text(line.emoji, fontSize = 40.sp)
                                }
                            }
                            Text("${index + 1}", modifier = Modifier.align(Alignment.TopStart).padding(6.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        CustomImagesRepository.clearText(context, text.id)
                        version++
                        onChanged()
                    }) { Text("Сбросить всё") }
                    Button(onClick = onDismiss) { Text("Готово") }
                }
            }
        }
    }

    if (showActions != null) {
        val idx = showActions!!
        AlertDialog(
            onDismissRequest = { showActions = null },
            title = { Text("Клетка ${idx + 1}") },
            text = { Text("Что сделать с этой картинкой?") },
            confirmButton = {},
            dismissButton = {},
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {}
        showActions = null
    }
}

@Composable
fun MnemoImagesEditorDialog(
    text: MnemoText,
    onDismiss: () -> Unit,
    onChanged: () -> Unit,
    onPickImage: (Int) -> Unit,
    onHide: (Int) -> Unit,
    onResetCell: (Int) -> Unit
) {
    val context = LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    var showActions by remember { mutableStateOf<Int?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Картинки: ${text.title}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text("Нажми на клеточку, чтобы заменить эмодзи своей картинкой или убрать её.", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(text.lines) { index, line ->
                        val value = remember(version, text.id, index) { CustomImagesRepository.getValue(context, text.id, index) }
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF5F5F0))
                                .clickable { showActions = index },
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
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        CustomImagesRepository.clearText(context, text.id)
                        version++
                        onChanged()
                    }) { Text("Сбросить всё") }
                    Button(onClick = onDismiss) { Text("Готово") }
                }
            }
        }
    }

    showActions?.let { idx ->
        AlertDialog(
            onDismissRequest = { showActions = null },
            title = { Text("Клетка ${idx + 1}") },
            text = { Text("Замените эмодзи своей картинкой или уберите её.") },
            confirmButton = {
                TextButton(onClick = { showActions = null; onPickImage(idx) }) { Text("Загрузить картинку") }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showActions = null; onHide(idx); version++ }) { Text("Скрыть") }
                    TextButton(onClick = { showActions = null; onResetCell(idx); version++ }) { Text("Вернуть эмодзи") }
                }
            }
        )
    }
}
