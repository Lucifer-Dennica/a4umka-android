package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.FillwordPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FillwordGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (FillwordConfig) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(FillwordConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = FillwordPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })
    val words = config.getParsedWords()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Филворд из своих слов") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { showInfoSheet = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Справка")
                    }
                    IconButton(onClick = {
                        val result = PdfExporter.exportFillword(context, config)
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
            // БЛОК: Ваши слова
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Ваши слова", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = config.wordsInput,
                            onValueChange = { config = config.copy(wordsInput = it) },
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            placeholder = { Text("МЕДВЕДЬ, ЛИСА, ВОЛК...") }
                        )
                        Text("Слов: ${words.size}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // БЛОК: Размер сетки
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Размер сетки", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.sizeMode == FillwordSizeMode.AUTO, onClick = { config = config.copy(sizeMode = FillwordSizeMode.AUTO) })
                            Text("Автоматически")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.sizeMode == FillwordSizeMode.MANUAL, onClick = { config = config.copy(sizeMode = FillwordSizeMode.MANUAL) })
                            Text("Вручную:")
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedTextField(
                                value = config.manualSize.toString(),
                                onValueChange = {
                                    val num = it.toIntOrNull() ?: 11
                                    config = config.copy(manualSize = num.coerceIn(7, 20))
                                },
                                modifier = Modifier.width(80.dp),
                                singleLine = true
                            )
                            Text(" x ${config.manualSize}", modifier = Modifier.padding(start = 4.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.allowBackwards, onCheckedChange = { config = config.copy(allowBackwards = it) })
                            Text("Разрешить ← и ↑ (сложнее)", fontSize = 14.sp)
                        }
                    }
                }
            }

            // БЛОК: Настройки листа
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Настройки листа", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = config.title,
                            onValueChange = { config = config.copy(title = it) },
                            label = { Text("Заголовок листа") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showNameField, onCheckedChange = { config = config.copy(showNameField = it) })
                            Text("Строка «Имя ____»")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.showWordList, onCheckedChange = { config = config.copy(showWordList = it) })
                            Text("Печатать список слов")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.addAnswers, onCheckedChange = { config = config.copy(addAnswers = it) })
                            Text("Добавить лист ответов")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.addTraps, onCheckedChange = { config = config.copy(addTraps = it) })
                            Text("Ловушки — «почти-слова» в сетке (ЛИСО рядом с ЛИСА)", fontSize = 14.sp)
                        }
                    }
                }
            }

            // БЛОК: Сколько вариантов
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Сколько вариантов", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.variants == FillwordVariants.ONE, onClick = { config = config.copy(variants = FillwordVariants.ONE) }, label = { Text("1") })
                            FilterChip(selected = config.variants == FillwordVariants.TWO, onClick = { config = config.copy(variants = FillwordVariants.TWO) }, label = { Text("2") })
                            FilterChip(selected = config.variants == FillwordVariants.FOUR, onClick = { config = config.copy(variants = FillwordVariants.FOUR) }, label = { Text("4") })
                        }
                    }
                }
            }

            // КНОПКА ИНТЕРАКТИВНОГО РЕЖИМА
            item {
                Button(
                    onClick = { onPlayInteractive(config) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Решать на экране")
                }
            }

            // ПРЕДПРОСМОТР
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(FillwordPdfDrawer.PAGE_WIDTH / FillwordPdfDrawer.PAGE_HEIGHT)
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
                    Text("Филворд из своих слов", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Приложение создаёт филворд из ваших слов и сохраняет его в PDF для печати на A4. Вы вписываете любые слова, а генератор сам прячет их в сетку букв, подбирает размер поля и добавляет второй лист с ответами. Готовых наборов ждать не нужно: слова берутся ваши, поэтому лист получается точно под ваше занятие — словарные слова на неделю, слова на нужный звук, тема утренника или имена гостей на дне рождения.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Обычный филворд — это задание, которое кто-то придумал за вас. Здесь наоборот: задание придумываете вы, а работу по укладке слов, заливке пустых клеток и проверке делает приложение. Всё считается локально, файлы никуда не загружаются, слова остаются у вас.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Зачем составлять филворд самому", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Когда слова свои, задание перестаёт быть «просто головоломкой» и начинает работать на конкретную цель. Ребёнок ищет в сетке именно те слова, которые вам нужно закрепить, — и прочитывает каждое из них по буквам несколько раз, сам того не замечая.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Словарные слова — те самые, что задали на неделю, вместо переписывания в столбик", style = MaterialTheme.typography.bodySmall)
                    Text("• Слова на трудный звук — логопедическая подборка на Р, Л или Ш", style = MaterialTheme.typography.bodySmall)
                    Text("• Тема занятия — животные, космос, профессии, посуда, времена года", style = MaterialTheme.typography.bodySmall)
                    Text("• Иностранные слова русскими буквами — если учите значения", style = MaterialTheme.typography.bodySmall)
                    Text("• Имена — гостей на празднике, героев книги, членов семьи", style = MaterialTheme.typography.bodySmall)
                    Text("• Повторение перед проверочной — термины, которые нужно освежить", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Для какого возраста подходит", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 5 лет. Берите 4–5 коротких слов из трёх-четырёх букв и оставьте сетку маленькой. Ребёнок, который только начал читать, ищет слово по первой букве — и это уже полезная работа. Список слов обязательно оставьте на листе.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• 6 лет. 6–8 слов до шести букв, сетка среднего размера. В этом возрасте дети уже удерживают в голове слово целиком и сравнивают его с буквами в сетке — как раз то, что нужно для беглого чтения перед школой.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• 7 лет и старше. 8–12 слов, сетка побольше, можно включить чтение справа налево и снизу вверх — тогда задание становится по-настоящему взрослым. Школьникам подойдёт вариант без списка слов: известно только их количество.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Как пользоваться приложением", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Впишите слова в поле — через запятую или с новой строки, регистр и пробелы приложение поправит само. Под полем сразу видно, сколько слов принято. Если слово не подошло, приложение скажет об этом прямо, а не подменит его молча.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Что можно настроить", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Размер сетки — подобрать автоматически под ваши слова или задать от 7×7 до 15×15", style = MaterialTheme.typography.bodySmall)
                    Text("• Направления — слова читаются слева направо и сверху вниз, а по галочке ещё и в обратную сторону", style = MaterialTheme.typography.bodySmall)
                    Text("• Заголовок листа — своё название вместо слова «Филворд»", style = MaterialTheme.typography.bodySmall)
                    Text("• Строка «Имя ____» — если раздаёте листы группе", style = MaterialTheme.typography.bodySmall)
                    Text("• Список слов на листе — оставить (проще) или убрать (сложнее)", style = MaterialTheme.typography.bodySmall)
                    Text("• Лист с ответами — отдельной страницей в конце, для взрослого", style = MaterialTheme.typography.bodySmall)
                    Text("• Ловушки — в сетке появляются «почти-слова» вроде ЛИСО рядом с ЛИСА, чтобы ребёнок дочитывал до конца", style = MaterialTheme.typography.bodySmall)
                    Text("• 1, 2 или 4 варианта — те же слова, но другая раскладка, чтобы соседи по парте не списали", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Какой навык развивает", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Филворд — тренажёр не столько ума, сколько внимания и техники чтения. Чтобы найти слово, ребёнок обязан прочитать буквы подряд, а не угадать слово по картинке или по первому слогу. Именно этот навык — читать до конца и не домысливать — потом спасает на диктантах и в задачах, где ответ зависит от одного слова в условии. Заодно тренируется зрительная память на написание слова: ребёнок много раз видит его целиком, правильно и без ошибок.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Подготовка к школе", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Перед первым классом важно не количество прочитанных книг, а способность спокойно работать с текстом пятнадцать минут. Филворд из нужных вам слов даёт эту тренировку в игровой форме: ребёнок не «занимается чтением», а ищет спрятанное. Мы такие листы делали и просто в дорогу — один лист, карандаш, и полчаса тишины в машине.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Советы взрослым", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Начните с малого: 5 слов найти и обвести приятнее, чем застрять на пятнадцати", style = MaterialTheme.typography.bodySmall)
                    Text("• Слова берите знакомые — филворд закрепляет написание, а не учит новым значениям", style = MaterialTheme.typography.bodySmall)
                    Text("• Не смешивайте в одном листе слова разной длины слишком сильно: длинное слово находится первым и обесценивает остальные", style = MaterialTheme.typography.bodySmall)
                    Text("• Если ребёнок застрял, подскажите первую букву и её строку — это не поддавки, а обучение стратегии поиска", style = MaterialTheme.typography.bodySmall)
                    Text("• Сделайте два варианта на одни слова: второй лист через день покажет, закрепилось ли написание", style = MaterialTheme.typography.bodySmall)
                    Text("• Лист с ответами оставьте себе — проверять быстрее, чем искать вместе заново", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Где пригодится", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Домашние занятия и повторение словарных слов", style = MaterialTheme.typography.bodySmall)
                    Text("• Занятие в группе или классе — раздать по варианту на парту", style = MaterialTheme.typography.bodySmall)
                    Text("• Логопедическое домашнее задание на автоматизацию звука", style = MaterialTheme.typography.bodySmall)
                    Text("• Детский праздник: филворд из имён гостей или подарков", style = MaterialTheme.typography.bodySmall)
                    Text("• Дорога, поликлиника, кафе — распечатанный лист работает без интернета", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
