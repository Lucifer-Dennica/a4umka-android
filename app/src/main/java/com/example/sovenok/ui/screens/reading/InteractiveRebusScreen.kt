package com.example.sovenok.ui.screens.reading

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.RebusData

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InteractiveRebusScreen(
    words: List<String>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var currentIndex by remember { mutableIntStateOf(0) }
    val currentWord = words.getOrNull(currentIndex) ?: ""
    // ★ пересчитываем при смене слова ИЛИ при обновлении рандомного набора
    val rebuses = remember(currentWord, RebusData.randomSeed) {
        RebusData.getRebusWordsForWord(currentWord)
    }
    val answers = remember(currentWord) { mutableStateListOf(*Array(currentWord.length) { "" }) }
    var isSolved by remember(currentWord) { mutableStateOf(false) }

    fun check() {
        var allCorrect = true
        for (i in currentWord.indices) {
            val char = currentWord[i]
            if (char == ' ') continue
            val input = answers[i].uppercase()
            val rebus = rebuses[i]
            // ★ для готовой буквы ожидаем саму букву, для картинки — первую букву слова
            val expected = if (rebus != null && !rebus.isReadyLetter) {
                rebus.word.first().uppercaseChar().toString()
            } else {
                char.toString()
            }
            if (input != expected) allCorrect = false
        }
        if (allCorrect) isSolved = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Решаем ребус") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        for (i in answers.indices) answers[i] = ""
                        isSolved = false
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Заново")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Слово ${currentIndex + 1} из ${words.size}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Назови картинку и запиши первую букву:",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in currentWord.indices) {
                    val char = currentWord[i]
                    if (char == ' ') continue
                    val rebus = rebuses[i]
                    Card(
                        modifier = Modifier.width(90.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (rebus != null) {
                                // ★ грузим картинку из assets по assetPath
                                val bitmap = remember(rebus.assetPath) {
                                    try {
                                        context.assets.open(rebus.assetPath).use { ins ->
                                            BitmapFactory.decodeStream(ins)?.asImageBitmap()
                                        }
                                    } catch (e: Exception) {
                                        null
                                    }
                                }
                                if (bitmap != null) {
                                    Image(
                                        bitmap = bitmap,
                                        contentDescription = rebus.word,
                                        modifier = Modifier.size(48.dp)
                                    )
                                } else {
                                    // fallback, если картинка не нашлась
                                    Text(
                                        text = char.toString(),
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = answers[i],
                                    onValueChange = {
                                        answers[i] = it.take(1).uppercase()
                                        isSolved = false
                                    },
                                    modifier = Modifier.width(50.dp).height(50.dp),
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 20.sp, textAlign = TextAlign.Center)
                                )
                            } else {
                                Text(
                                    text = char.toString(),
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("(готовая)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            if (isSolved) {
                Text(
                    text = "🎉 Молодец! Слово разгадано: $currentWord",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (currentIndex < words.size - 1) {
                    Button(
                        onClick = { currentIndex++ },
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Далее (Слово ${currentIndex + 2})")
                    }
                } else {
                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Text("Закончить")
                    }
                }
            } else {
                Button(onClick = { check() }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("Проверить")
                }
            }
        }
    }
}
