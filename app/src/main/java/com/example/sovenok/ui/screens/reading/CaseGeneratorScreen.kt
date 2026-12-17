package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.CasePdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CaseGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(CaseConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = CasePdfDrawer.generatePreview(config, context)
    }
    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Падежи") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад") } },
                actions = {
                    IconButton(onClick = { config = config.copy(randomSeed = System.currentTimeMillis()); refreshTrigger++ }) { Icon(Icons.Default.Refresh, contentDescription = "Обновить") }
                    IconButton(onClick = { showInfoSheet = true }) { Icon(Icons.Default.Info, contentDescription = "Справка") }
                    IconButton(onClick = {
                        val result = PdfExporter.exportCase(context, config)
                        scope.launch { snackbarHostState.showSnackbar(if (result != null) "Сохранено: $result" else "Ошибка сохранения") }
                    }) { Icon(Icons.Default.Save, contentDescription = "Сохранить в PDF") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                OutlinedCard(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Что печатаем (можно несколько)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        CheckRow("Таблица падежей", "памятка на стену или в тетрадь", config.printTable) { config = config.copy(printTable = it) }
                        CheckRow("Определи падеж", "10 предложений на листе", config.printIdentify) { config = config.copy(printIdentify = it) }
                        CheckRow("Просклоняй слово", "3 слова на листе", config.printDecline) { config = config.copy(printDecline = it) }
                        CheckRow("Определи склонение", "18 слов на листе", config.printGender) { config = config.copy(printGender = it) }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Сколько листов каждого задания", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..3).forEach { count ->
                                FilterChip(selected = config.sheetsCount == count, onClick = { config = config.copy(sheetsCount = count) }, label = { Text("$count") })
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        CheckRow("Подсказка над заданием", "вопросы и слова-помощники", config.showHint) { config = config.copy(showHint = it) }

                        Spacer(modifier = Modifier.height(8.dp))
                        CheckRow("Лист ответов", "один лист в конце со всеми заданиями", config.showAnswers) { config = config.copy(showAnswers = it) }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                }
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = Color.Gray)
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().aspectRatio(CasePdfDrawer.PAGE_WIDTH / CasePdfDrawer.PAGE_HEIGHT)) { page ->
                        if (page < previewPages.size) ZoomableImage(bitmap = previewPages[page], modifier = Modifier.fillMaxSize())
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        if (showInfoSheet) {
            ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Падежи", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Таблица падежей с вопросами, словами-помощниками и предлогами и задания к ней: определи падеж, просклоняй слово, определи склонение. " +
                        "Каждый раз новые предложения и слова, ответы на последнем листе. Кнопка ↻ выдаёт новый набор.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Что можно выбрать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Таблица падежей — памятка на стену или в тетрадь.\n" +
                        "• Определи падеж — 10 предложений на листе.\n" +
                        "• Просклоняй слово — 3 слова на листе.\n" +
                        "• Определи склонение — 18 слов на листе.\n" +
                        "• От 1 до 3 листов каждого задания.\n" +
                        "• Подсказка над заданием: вопросы и слова-помощники.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как определить падеж", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "1. Найди слово, от которого зависит существительное: подошёл к окну.\n" +
                        "2. Задай от него вопрос: подошёл к чему? — к окну.\n" +
                        "3. Найди вопрос в таблице или подставь слово-помощник: дать окну.\n" +
                        "4. Проверь предлог: к бывает только с дательным. Значит, дательный падеж.\n" +
                        "Именительный и винительный у неживых предметов совпадают: что? — стол. Различай по смыслу: стол стоит (И. п.), вижу стол (В. п.).",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Запоминалка", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Иван Родил Девочку, Велел Тащить Пёлёнку — первые буквы слов по порядку падежей: Именительный, Родительный, Дательный, Винительный, Творительный, Предложный.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun CheckRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Column {
            Text(title, fontWeight = FontWeight.Bold)
            Text(desc, fontSize = 12.sp, color = Color.Gray)
        }
    }
}
