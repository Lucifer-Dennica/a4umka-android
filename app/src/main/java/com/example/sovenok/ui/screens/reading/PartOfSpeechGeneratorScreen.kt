package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.PartOfSpeechPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PartOfSpeechGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(PartOfSpeechConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = PartOfSpeechPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })
    val availableCount = PartOfSpeechData.countAvailable()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Части речи") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        config = config.copy(randomSeed = System.currentTimeMillis())
                        refreshTrigger++
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportPartOfSpeech(context, config)
                        scope.launch {
                            if (result != null) snackbarHostState.showSnackbar("Сохранено: $result")
                            else snackbarHostState.showSnackbar("Ошибка сохранения")
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "Сохранить в PDF")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Какие задания", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        PartOfSpeechTaskType.values().forEach { type ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = type == config.taskType,
                                    onClick = { config = config.copy(taskType = type) }
                                )
                                Column {
                                    Text(type.title, fontWeight = FontWeight.Bold)
                                    Text(type.desc, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Сколько заданий", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(6, 9, 12).forEach { count ->
                                FilterChip(
                                    selected = config.tasksCount == count,
                                    onClick = { config = config.copy(tasksCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Листов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..6).forEach { count ->
                                FilterChip(
                                    selected = config.sheetsCount == count,
                                    onClick = { config = config.copy(sheetsCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("На листе: ${minOf(config.tasksCount, availableCount)} заданий, без повторов.", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = config.showMemo,
                                onCheckedChange = { config = config.copy(showMemo = it) }
                            )
                            Text("Добавить памятку на лист")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = config.showAnswers,
                                onCheckedChange = { config = config.copy(showAnswers = it) }
                            )
                            Text("Добавить лист ответов для взрослого")
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) {
                        Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(PartOfSpeechPdfDrawer.PAGE_WIDTH / PartOfSpeechPdfDrawer.PAGE_HEIGHT)
                    ) { page ->
                        if (page < previewPages.size) {
                            ZoomableImage(bitmap = previewPages[page], modifier = Modifier.fillMaxSize())
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        if (showInfoSheet) {
            ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Части речи", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Карточки по частям речи с ответами для домашнего занятия или повторения в классе. " +
                        "Генератор помогает различать три основные группы слов: имя существительное, имя прилагательное и глагол. " +
                        "Можно определить часть речи отдельного слова, распределить слова по группам или подписать их в коротком предложении. " +
                        "Кнопка ↻ выдаёт новый набор.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Как определить часть речи", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Имя существительное называет предмет в широком смысле и отвечает на вопросы «кто?» или «что?». " +
                        "Например, «кот» — кто?, «солнце» — что? Имя прилагательное обозначает признак предмета: какой? какая? какое? какие? " +
                        "Например, «пушистый» — какой?, «новая» — какая? Глагол обозначает действие или состояние: что делает? что делал? что сделает? " +
                        "На карточках этого генератора стоят формы настоящего времени: «пишет», «летает», «улыбается».\n\n" +
                        "Попросите ребёнка сначала поставить вопрос, затем объяснить значение слова. Один только вопрос без смысла и контекста может привести к ошибке. " +
                        "В предложении «Тихая река течёт» слово «тихая» называет признак реки, «река» — предмет, а «течёт» — действие. " +
                        "В этих заданиях части речи подписываются сокращениями «сущ.», «прил.» и «гл.».",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Какие упражнения есть в генераторе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "• Определи часть речи. Запишите вопрос к отдельному слову и название его части речи. " +
                        "Существительные, прилагательные и глаголы представлены в равном количестве.\n" +
                        "• Распредели слова. На каждой карточке даны три перемешанных слова. Запишите их в группы «существительное», «прилагательное» и «глагол».\n" +
                        "• Части речи в предложении. Прочитайте короткое предложение и подпишите над словами сокращения. Можно проговорить вопросы вслух.\n" +
                        "• Вперемешку. Повторите все три вида упражнений на одном листе.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Для какого класса подходят карточки", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Задания ориентированы на 2, 3 и 4 класс, когда дети знакомятся с частями речи и закрепляют различия между ними. " +
                        "Для первого занятия выберите шесть карточек с памяткой. Для повторения возьмите девять или двенадцать и смешанный режим. " +
                        "Учебные программы проходят темы в разном порядке, поэтому ориентируйтесь на уже изученный материал. " +
                        "Содержание листа ограничено существительными, прилагательными и глаголами; местоимений, предлогов, союзов и наречий здесь нет.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Важно различать части речи и члены предложения", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Часть речь и роль слова разбирайте отдельно: задания на члены предложения помогут найти подлежащее и сказуемое. " +
                        "Для работы со значением слов подойдут синонимы и антонимы в контексте. " +
                        "Существительное — часть речи; подлежащее — роль слова в предложении. Эти понятия нельзя подменять друг другом. " +
                        "Наш лист просит определить именно части речи, поэтому обозначения подлежащего и сказуемого здесь не нужны.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Памятка, ответы и печать на A4", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Памятка напоминает значения и вопросы трёх частей речи прямо на листе. Её можно убрать отдельной галочкой. " +
                        "Ответы создаются на другой странице: для одиночных слов указаны вопрос и часть речи, для групп — распределение, для предложений — подписи к каждому слову. " +
                        "Отдайте ребёнку только задания, а ответы оставьте для проверки.\n\n" +
                        "Выберите режим и настройки, затем нажмите ↻ для нового набора. Доступно от 1 до 6 листов — после каждого листа с заданием идёт отдельный лист с ответами. " +
                        "Нажмите кнопку сохранения в верхнем меню, чтобы собрать PDF. Выберите бумагу A4 и масштаб 100%. " +
                        "Перед массовой печатью полезно проверить один лист: хорошо ли читается текст, удобно ли писать и совпадает ли размер шаблонов.",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
