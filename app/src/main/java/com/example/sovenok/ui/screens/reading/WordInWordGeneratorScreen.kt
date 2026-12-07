package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.WordInWordConfig
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.WordInWordPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordInWordGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(WordInWordConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var previewKey by remember { mutableIntStateOf(0) }
    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }

    LaunchedEffect(config, previewKey) {
        delay(300)
        previewPages = WordInWordPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Найди слово в слове") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { previewKey++ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportWordInWord(context, config)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Количество слов", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(6, 8, 10, 12).forEach { count ->
                                FilterChip(
                                    selected = config.wordCount == count,
                                    onClick = { config = config.copy(wordCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                    }
                }
            }

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Сколько листов", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 3, 4, 5, 6).forEach { count ->
                                FilterChip(
                                    selected = config.pagesCount == count,
                                    onClick = { config = config.copy(pagesCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Заданий: ${config.pagesCount * config.wordCount} · на каждый лист — свой лист ответов",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showAnswers, onCheckedChange = { config = config.copy(showAnswers = it) })
                            Text("Добавить лист с ответами")
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onPlayInteractive,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Решать на экране")
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Предпросмотр (4K):", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    if (previewPages.size > 1) {
                        Text("Стр. ${pagerState.currentPage + 1} из ${previewPages.size}", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
                Text("Двумя пальцами можно приблизить лист", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                if (previewPages.isNotEmpty()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().aspectRatio(WordInWordPdfDrawer.PAGE_WIDTH / WordInWordPdfDrawer.PAGE_HEIGHT)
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("Найди слово в слове", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Игра «Найди слово в слове» — это увлекательное задание на чтение для дошкольников, в котором внутри одного длинного слова прячется другое, короткое. Например, в слове КОСА спряталась ОСА, а в имени НИКИТА затаился КИТ. Ребёнок читает слово, находит спрятанное в нём слово и обводит его.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Приложение создаёт готовые листы формата A4: нажмите «Сохранить в PDF» — и получите документ для печати. Кнопка ↻ вверху экрана пересобирает листы без выхода из раздела. Рядом с каждым заданием есть картинка-подсказка спрятанного слова — она помогает понять, что именно нужно искать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что это за задание и в чём его польза", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "«Найди слово в слове» — это разновидность словесных игр, где задача ребёнка — внутри написанного слова увидеть ещё одно, спрятанное. Спрятанное слово всегда состоит из букв, идущих подряд: ВОЛК прячется в слове ВОЛКИ, а УХА — в слове МУХА. Ребёнок учится читать слово целиком, удерживать его в голове и одновременно искать в нём знакомое короткое слово. Польза многогранна: тренируется навык чтения, развиваются внимание и концентрация, расширяется словарный запас и формируются первые навыки звуко-буквенного анализа.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста подходит", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Задание рассчитано на детей 5–7 лет — на тех, кто уже знает буквы и начинает читать по слогам или целыми словами. Малышам 5 лет лучше начинать с коротких слов и опираться на картинку-подсказку. Детям 6–7 лет задание даётся легче.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как пользоваться приложением", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Выберите количество слов на лист (6–12) и сколько листов (1–6).", style = MaterialTheme.typography.bodySmall)
                    Text("2. При желании включите лист с ответами — на каждый лист заданий будет свой лист ответов.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Нажмите «Сохранить в PDF» — откроется документ для печати.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Кнопка ↻ обновляет набор слов без изменения настроек.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Какой навык развивает задание", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главный навык — осознанное чтение. Ребёнок не просто механически складывает буквы, а вчитывается в слово, ищет в нём смысл и замечает знакомые сочетания букв. Кроме чтения развиваются зрительное внимание, наблюдательность и память. А ещё игра учит не сдаваться: иногда спрятанное слово найти непросто, и малыш учится сосредотачиваться и доводить начатое до конца.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "К первому классу ребёнку важно уверенно читать хотя бы по слогам и понимать прочитанное. Эта игра тренирует осознанное чтение и звуко-буквенный анализ — основу будущей грамотности. Регулярные занятия формируют усидчивость и привычку выполнять задания на листе.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы родителям", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Занимайтесь регулярно, но недолго — 10–15 минут в день достаточно.", style = MaterialTheme.typography.bodySmall)
                    Text("• Начинайте с простых слов и постепенно усложняйте.", style = MaterialTheme.typography.bodySmall)
                    Text("• Хвалите ребёнка за каждое найденное слово.", style = MaterialTheme.typography.bodySmall)
                    Text("• Не торопите малыша — дайте время прочитать и подумать.", style = MaterialTheme.typography.bodySmall)
                    Text("• Превращайте поиск в игру: соревнуйтесь, кто быстрее найдёт слово.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где использовать", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• дома для подготовки к школе;", style = MaterialTheme.typography.bodySmall)
                    Text("• в детском саду на занятиях по обучению грамоте;", style = MaterialTheme.typography.bodySmall)
                    Text("• в дороге, в поликлинике или кафе — чтобы занять ребёнка;", style = MaterialTheme.typography.bodySmall)
                    Text("• логопедами и репетиторами для развития чтения и внимания.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
