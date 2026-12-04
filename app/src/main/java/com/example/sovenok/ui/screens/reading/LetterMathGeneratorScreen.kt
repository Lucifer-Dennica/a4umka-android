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
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Checkbox
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.LetterMathBg
import com.example.sovenok.data.LetterMathConfig
import com.example.sovenok.data.LetterMathDifficulty
import com.example.sovenok.data.LetterMathHint
import com.example.sovenok.ui.components.ZoomableImage
import com.example.sovenok.util.LetterMathPdfDrawer
import com.example.sovenok.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LetterMathGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (LetterMathConfig) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(LetterMathConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config) {
        delay(300)
        previewPages = LetterMathPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Сложи слово") },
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
                        val result = PdfExporter.exportLetterMath(context, config)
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
            // БЛОК: Сложность
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Сложность", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.difficulty == LetterMathDifficulty.EASY, onClick = { config = config.copy(difficulty = LetterMathDifficulty.EASY) })
                            Text("Лёгкие (3–4 буквы, 1 лишняя)")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.difficulty == LetterMathDifficulty.MEDIUM, onClick = { config = config.copy(difficulty = LetterMathDifficulty.MEDIUM) })
                            Text("Средние (4–5 букв, 2 лишние)")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.difficulty == LetterMathDifficulty.HARD, onClick = { config = config.copy(difficulty = LetterMathDifficulty.HARD) })
                            Text("Трудные (5–7 букв, 3 лишние)")
                        }
                    }
                }
            }

            // БЛОК: Картинка-подсказка
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Картинка-подсказка", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.hint == LetterMathHint.NONE, onClick = { config = config.copy(hint = LetterMathHint.NONE) })
                            Text("Без картинки (сложнее)")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = config.hint == LetterMathHint.PICTURE, onClick = { config = config.copy(hint = LetterMathHint.PICTURE) })
                            Text("С картинкой (подсказка)")
                        }
                    }
                }
            }

            // БЛОК: Фон листа
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Фон листа", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = config.background == LetterMathBg.WHITE, onClick = { config = config.copy(background = LetterMathBg.WHITE) }, label = { Text("Белый") })
                            FilterChip(selected = config.background == LetterMathBg.PEACH, onClick = { config = config.copy(background = LetterMathBg.PEACH) }, label = { Text("Персиковый") })
                        }
                    }
                }
            }
            
            // БЛОК: Сколько листов и интерактивный режим
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Сколько листов", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 3).forEach { count ->
                                FilterChip(
                                    selected = config.pagesCount == count,
                                    onClick = { config = config.copy(pagesCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = config.mirrorAnswers, onCheckedChange = { config = config.copy(mirrorAnswers = it) })
                            Text("1 лист заданий = 1 лист ответов", fontSize = 14.sp)
                        }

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
                        modifier = Modifier.fillMaxWidth().aspectRatio(LetterMathPdfDrawer.PAGE_WIDTH / LetterMathPdfDrawer.PAGE_HEIGHT)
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
                    Text(
                        "Примеры с буквами",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "СУ + Р + Ж + О − Ж − У − С + СТ = ? Похоже на пример по математике, только вместо чисел буквы. Прибавить — значит дописать буквы в конец, вычесть — вычеркнуть их. Если всё сделать правильно, получится настоящее слово: РОСТ.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "У этого задания есть редкое свойство: оно проверяет само себя. Если в конце вышло «РСОТ» или «РОСУТ», ребёнок сам видит, что такого слова нет, и ищет, где ошибся. Взрослому не нужно говорить «неправильно», это и так понятно.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Что это такое и в чём польза",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Такие цепочки встречаются в пособиях по развитию речи и подготовке к школе. В каждом примере слово разрезано на кусочки, а между ними вставлены лишние буквы, которые потом надо вычеркнуть. Задания тренируют:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• чтение: каждый шаг — новое сочетание букв, которое хочется прочитать вслух;", style = MaterialTheme.typography.bodySmall)
                    Text("• внимание: вычеркнуть нужную букву, а не соседнюю;", style = MaterialTheme.typography.bodySmall)
                    Text("• рабочую память: держать в голове, что получилось на прошлом шаге;", style = MaterialTheme.typography.bodySmall)
                    Text("• порядок действий: шаги выполняются строго слева направо, как в математике;", style = MaterialTheme.typography.bodySmall)
                    Text("• самопроверку: вышла бессмыслица — значит, где-то ошибка.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Для какого возраста",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 5–6 лет, читающим по слогам: лёгкие примеры, слова из 3–4 букв и одна лишняя буква. Можно включить картинку-подсказку.", style = MaterialTheme.typography.bodySmall)
                    Text("• 6–7 лет: средние примеры, слова из 4–5 букв и две лишние вставки.", style = MaterialTheme.typography.bodySmall)
                    Text("• Первый класс: трудные примеры, слова из 5–7 букв, три вставки, а лишний слог иногда вычитается по одной букве.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как пользоваться приложением",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Выберите сложность, нужна ли картинка-подсказка, и сколько листов.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Нажмите «Сохранить в PDF» — откроется документ для печати или сохранения.", style = MaterialTheme.typography.bodySmall)
                    Text("3. Под каждым примером клеточки для ответа, по числу букв в слове, и строка-черновик для промежуточных шагов.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Последним печатается лист ответов: слово, картинка и все шаги, например КЕ → КЕБ → КЕБКС → КЕКС.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Уровни сложности",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Лёгкие: «Л + ЕТ + Н + О − Н = ЛЕТО». Одно вычитание.", style = MaterialTheme.typography.bodySmall)
                    Text("• Средние: две лишние вставки, иногда приклеенные к кусочку слова.", style = MaterialTheme.typography.bodySmall)
                    Text("• Трудные: три вставки и вычитание слога по буквам, как в «СУ + Р + Ж + О − Ж − У − С + СТ».", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В банке более 80 слов: КОТ, ЛИСТ, ГРИБ, КОШКА, ЗВЕЗДА, САМОЛЁТ и другие. Каждое вычитание однозначное: вычеркнуть можно только то, что встречается в строке один раз.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Какой навык развивает",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Главное — внимательная работа с буквами. Ребёнок не угадывает слово по первым буквам, а честно проходит все шаги. Это полезно тем, кто при чтении «додумывает» окончания: здесь додумать не получится. Плюс знакомство с идеей порядка действий, которая пригодится в математике.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Подготовка к школе",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "В первом классе ребёнку понадобится и уверенное чтение, и умение действовать по шагам, и привычка проверять себя. Примеры с буквами тренируют всё это сразу и воспринимаются как игра: в конце ждёт слово-сюрприз.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Советы родителям",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Первые примеры решайте вместе: пишите каждый шаг в черновике.", style = MaterialTheme.typography.bodySmall)
                    Text("• Если ребёнок ещё не пишет, выкладывайте кусочки из магнитных букв или карточек и убирайте лишние руками.", style = MaterialTheme.typography.bodySmall)
                    Text("• Не подсказывайте ответ: пусть ребёнок сам заметит, что слово не получилось, и вернётся на шаг назад.", style = MaterialTheme.typography.bodySmall)
                    Text("• Включите картинку-подсказку, если задание пока трудное.", style = MaterialTheme.typography.bodySmall)
                    Text("• Три-четыре примера за раз достаточно, два-три раза в неделю.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Где использовать",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• дома и в дороге;", style = MaterialTheme.typography.bodySmall)
                    Text("• на занятиях по подготовке к школе и развитию речи;", style = MaterialTheme.typography.bodySmall)
                    Text("• в первом классе для закрепления чтения;", style = MaterialTheme.typography.bodySmall)
                    Text("• на празднике: кто быстрее сложит слово.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}
