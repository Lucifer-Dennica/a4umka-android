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
import com.example.sovenok.data.StressSyllablesConfig
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.StressSyllablesPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StressSyllablesGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(StressSyllablesConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, refreshTrigger) {
        delay(300)
        previewPages = StressSyllablesPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ударение и слоги") },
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
                        val result = PdfExporter.exportStressSyllables(context, config)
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
                        Text("Сколько слов на листе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(6, 8, 10).forEach { count ->
                                FilterChip(
                                    selected = config.wordsCount == count,
                                    onClick = { config = config.copy(wordsCount = count) },
                                    label = { Text("$count слов") }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Сколько листов", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = config.showAnswers,
                                onCheckedChange = { config = config.copy(showAnswers = it) }
                            )
                            Text("Добавить страницу с ответами")
                        }
                        if (config.showAnswers) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = config.compactAnswers,
                                    onCheckedChange = { config = config.copy(compactAnswers = it) }
                                )
                                Column {
                                    Text("Экономия места на листах с ответами")
                                    Text("2 листа заданий = 1 лист ответов", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(StressSyllablesPdfDrawer.PAGE_WIDTH / StressSyllablesPdfDrawer.PAGE_HEIGHT)
                    ) { page ->
                        if (page < previewPages.size) {
                            ZoomableImage(
                                bitmap = previewPages[page],
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        if (showInfoSheet) {
            ModalBottomSheet(onDismissRequest = { showInfoSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp).verticalScroll(rememberScrollState())) {
                    Text("Ударение и слоги", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Умение разделить слово на слоги и услышать ударный — фундамент грамотного чтения и письма. " +
                        "Генератор собирает листы A4: под картинкой дано слово в клеточках, ребёнок делит его на слоги, считает их и ставит знак ударения над нужной гласной. " +
                        "Кнопка ↻ вверху выдаёт новый набор слов.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Как пользоваться", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "1. Выберите количество слов на листе (6, 8 или 10) и число листов (1–6).\n" +
                        "2. Кнопка ↻ вверху генерирует новый случайный набор слов.\n" +
                        "3. Нажмите «Сохранить в PDF» — листы готовы к печати на A4 (цветной или ч/б принтер).\n" +
                        "4. Включите «Ответы» — после каждого листа задания пойдёт лист-ключ со слогами, ударением и числом слогов.\n" +
                        "5. Галочка «Экономия места» сжимает ответы: два листа заданий помещаются на одном листе ответов.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Что на листе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• Раздели на слоги — ребёнок проводит чёрточки между слогами (МА|ШИ|НА) и вписывает их число в кружок.\n" +
                        "• Поставь ударение — произнеси слово и поставь значок над ударной гласной.\n" +
                        "• Чередуйте задания: так занятие не надоедает, а звуковой анализ закрепляется с разных сторон.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Для какого возраста", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Задания рассчитаны на детей 5–7 лет — старшая и подготовительная группы и первый класс.\n\n" +
                        "• 5 лет — короткие слова из одного-двух слогов. Делите вслух вместе, хлопая в ладоши на каждый слог.\n" +
                        "• 6 лет — трёхсложные слова, просите самостоятельно ставить ударение, проговаривая слово с «вопросом» (маши́на или ма́шина?).\n" +
                        "• 7 лет — давайте лист целиком и просите объяснять, почему ударение именно здесь.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Что развивают эти листы", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• Фонематический слух — слышать, из каких частей состоит слово и где падает голос.\n" +
                        "• Слоговой анализ — делить слово на слоги, без чего трудно научиться плавному чтению.\n" +
                        "• Чувство ударения — основу правильного произношения и будущей орфографии (безударные гласные).\n" +
                        "• Внимание и счёт — ребёнок считает слоги и вписывает число, соединяя речь и математику.\n" +
                        "• Мелкую моторику — проведение чёрточек и постановка значка готовят руку к письму.\n" +
                        "• Самоконтроль — пробуя разные варианты, ребёнок учится проверять себя на слух.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Деление на слоги и постановка ударения входят в программу обучения грамоте с первого класса. " +
                        "На собеседовании ребёнка часто просят разделить слово на слоги и назвать ударный — регулярная работа с листами снимает этот вопрос. " +
                        "Плюс формируются учебные привычки: понять инструкцию, выполнить её и проверить себя по листу-ответу.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• Хлопайте по слогам. Сколько хлопков — столько слогов.\n" +
                        "• «Позовите» слово. Протяжно позовите его, будто оно далеко — голос сам выделит ударный слог.\n" +
                        "• Не торопите. Пусть ребёнок сам поделит и поставит значок — подсказывайте наводящими вопросами.\n" +
                        "• Хвалите за попытку. Даже если ударение не там, отметьте, что ребёнок рассуждал.\n" +
                        "• Оптимально — 2–3 коротких занятия в неделю по 10–15 минут, один лист за раз.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Где использовать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "• Дома — для регулярных занятий по обучению грамоте.\n" +
                        "• В детском саду — распечатать разные варианты на всю группу за минуту.\n" +
                        "• У логопеда и на развивающих занятиях — готовый материал на слоговой анализ.\n" +
                        "• В дороге и на даче — листы не требуют интернета и экрана.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
