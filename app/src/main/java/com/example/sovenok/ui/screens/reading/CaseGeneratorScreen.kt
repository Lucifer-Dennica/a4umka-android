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
                        "Генератор печатает таблицу падежей русского языка и задания к ней для 3–4 класса. " +
                        "В таблице — шесть падежей с вопросами, словами-помощниками, предлогами и примерами для трёх склонений. " +
                        "К ней — задания «Определи падеж», «Просклоняй слово» и «Определи склонение», каждый раз с новыми предложениями и словами. " +
                        "Ответы — на последнем листе. Формат A4. Кнопка ↻ выдаёт новый набор.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Что в таблице падежей", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Именительный — кто? что? (есть) — мама, слон, мышь.\n" +
                        "Родительный — кого? чего? (нет) — мамы, слона, мыши.\n" +
                        "Дательный — кому? чему? (дать) — маме, слону, мыши.\n" +
                        "Винительный — кого? что? (вижу) — маму, слона, мышь.\n" +
                        "Творительный — кем? чем? (доволен) — мамой, слоном, мышью.\n" +
                        "Предложный — о ком? о чём? (думаю о) — о маме, о слоне, о мыши.\n\n" +
                        "Для каждого падежа указаны предлоги. Ниже — запоминалка «Иван Родил Девочку, Велел Тащить Пёлёнку», " +
                        "признаки трёх склонений и короткая инструкция, как определить падеж за четыре шага.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Задания на падежи", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Определи падеж — 10 предложений, в каждом подчёркнуто существительное. Ребёнок задаёт к нему вопрос и пишет падеж.\n" +
                        "• Просклоняй слово — 3 слова на листе. Слово уже стоит в именительном падеже, остальные пять форм ребёнок вписывает сам.\n" +
                        "• Определи склонение — 18 слов, у каждого нужно обвести 1, 2 или 3.\n" +
                        "Можно выбрать от 1 до 3 листов каждого задания и включить или убрать подсказку над заданием. " +
                        "Ответы печатаются на последнем листе — удобно проверить без учебника.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Для какого класса", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "3 класс — знакомство с падежами: таблица на стену и «Определи падеж» с подсказкой.\n" +
                        "4 класс — склонения и падежные окончания: «Просклоняй слово» и «Определи склонение», задания без подсказки.\n" +
                        "5 класс — повторение перед темой «Склонение существительных».",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как заниматься", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Повесьте таблицу падежей у стола: к ней будут обращаться чаще, чем к учебнику.\n" +
                        "• Сначала задавайте вопрос, потом называйте падеж. Вопрос всегда задаётся от того слова, к которому относится существительное.\n" +
                        "• Если путаются именительный и винительный, используйте слово-помощник: «есть стол» или «вижу стол».\n" +
                        "• Лучше 10 предложений каждый день, чем 50 перед контрольной.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как распечатать или сохранить PDF", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Нажмите кнопку сохранения в верхнем меню. Выберите бумагу A4 и масштаб 100%. " +
                        "Перед массовой печатью проверьте один лист: читается ли текст, удобно ли писать и совпадает ли размер шаблонов.",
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
