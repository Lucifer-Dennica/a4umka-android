package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.sovenok.data.CustomMode
import com.example.sovenok.data.ProverbAge
import com.example.sovenok.data.ProverbConfig
import com.example.sovenok.data.ProverbSortType
import com.example.sovenok.ui.components.ZoomableImage 
import com.example.sovenok.util.PdfExporter
import com.example.sovenok.util.ProverbPdfDrawer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProverbGeneratorScreen(
    onBack: () -> Unit,
    onPlayInteractive: (ProverbConfig) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(ProverbConfig()) }
    var showInfoSheet by remember { mutableStateOf(false) }

    var previewKey by remember { mutableIntStateOf(0) }
    var previewPages by remember { mutableStateOf<List<android.graphics.Bitmap>>(emptyList()) }
    LaunchedEffect(config, previewKey) {
        delay(300)
        previewPages = ProverbPdfDrawer.generatePreview(config, context)
    }

    val pagerState = rememberPagerState(pageCount = { previewPages.size.coerceAtLeast(1) })

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Собери пословицу") },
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
                        val result = PdfExporter.exportProverb(context, config)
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
            // БЛОК: Что расставлять по порядку
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Что расставлять по порядку", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.sortTypes.contains(ProverbSortType.NUMBERS), onCheckedChange = {
                                    config = config.copy(sortTypes = toggle(config.sortTypes, ProverbSortType.NUMBERS))
                                })
                                Text("Числа — от меньшего к большему")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.sortTypes.contains(ProverbSortType.DAYS), onCheckedChange = {
                                    config = config.copy(sortTypes = toggle(config.sortTypes, ProverbSortType.DAYS))
                                })
                                Text("Дни недели — с понедельника")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = config.sortTypes.contains(ProverbSortType.MONTHS), onCheckedChange = {
                                    config = config.copy(sortTypes = toggle(config.sortTypes, ProverbSortType.MONTHS))
                                })
                                Text("Месяцы — с января по декабрь")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = config.sortTypes.contains(ProverbSortType.LETTERS) && config.age == ProverbAge.AGE_6_7,
                                    onCheckedChange = {
                                        if (config.age == ProverbAge.AGE_6_7)
                                            config = config.copy(sortTypes = toggle(config.sortTypes, ProverbSortType.LETTERS))
                                    },
                                    enabled = config.age == ProverbAge.AGE_6_7
                                )
                                Text(
                                    "Буквы — по алфавиту" + if (config.age == ProverbAge.AGE_5_6) " (для 6–7 лет)" else "",
                                    color = if (config.age == ProverbAge.AGE_5_6) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f) else Color.Unspecified
                                )
                            }
                        }
                    }
                }
            }

            // БЛОК: Возраст
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Возраст", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.age == ProverbAge.AGE_5_6, onClick = {
                                    config = config.copy(
                                        age = ProverbAge.AGE_5_6,
                                        sortTypes = config.sortTypes.filter { it != ProverbSortType.LETTERS }.toSet()
                                    )
                                })
                                Text("5–6 лет (короткие фразы)")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = config.age == ProverbAge.AGE_6_7, onClick = {
                                    config = config.copy(age = ProverbAge.AGE_6_7)
                                })
                                Text("6–7 лет (длинные фразы)")
                            }
                        }
                    }
                }
            }

            // БЛОК: Сколько листов
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Сколько листов", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 3, 4, 6).forEach { count ->
                                FilterChip(
                                    selected = config.pagesCount == count,
                                    onClick = { config = config.copy(pagesCount = count) },
                                    label = { Text("$count") }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Заданий: ${config.pagesCount * 2} · ответы переносятся на новый лист автоматически",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // БЛОК: Свои пословицы
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Свои пословицы", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Switch(checked = config.useCustom, onCheckedChange = { config = config.copy(useCustom = it) })
                        }
                        if (config.useCustom) {
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Переключатель режима
                            Text("Режим", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = config.customMode == CustomMode.ONLY_CUSTOM,
                                    onClick = { config = config.copy(customMode = CustomMode.ONLY_CUSTOM) },
                                    label = { Text("Только свои") }
                                )
                                FilterChip(
                                    selected = config.customMode == CustomMode.MIX,
                                    onClick = { config = config.copy(customMode = CustomMode.MIX) },
                                    label = { Text("Микс с банком") }
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            config.customPhrases.forEachIndexed { index, phrase ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = phrase,
                                        onValueChange = { newPhrase ->
                                            val newList = config.customPhrases.toMutableList()
                                            newList[index] = newPhrase
                                            config = config.copy(customPhrases = newList)
                                        },
                                        modifier = Modifier.weight(1f).height(60.dp),
                                        placeholder = { Text("Например: Без труда не вытащишь и рыбку из пруда") }
                                    )
                                    IconButton(onClick = {
                                        val newList = config.customPhrases.toMutableList()
                                        newList.removeAt(index)
                                        config = config.copy(customPhrases = newList)
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            TextButton(onClick = {
                                val newList = config.customPhrases.toMutableList()
                                newList.add("")
                                config = config.copy(customPhrases = newList)
                            }) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Добавить пословицу")
                            }
                            Text(
                                if (config.customMode == CustomMode.MIX) 
                                    "Микс: половина заданий из своих, половина из банка. Слоги приложение разрежет само."
                                else 
                                    "Слоги приложение разрежет само. Фраза должна быть не длиннее 30 слогов.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
            
            // КНОПКА ИНТЕРАКТИВНОГО РЕЖИМА
            item {
                Button(
                    onClick = { onPlayInteractive(config) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    enabled = config.sortTypes.isNotEmpty()
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Решать на экране")
                }
            }

            // ПРЕДПРОСМОТР (4K)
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
                        modifier = Modifier.fillMaxWidth().aspectRatio(ProverbPdfDrawer.PAGE_WIDTH / ProverbPdfDrawer.PAGE_HEIGHT)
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
                        "Собери пословицу",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "На карточках вперемешку месяцы: июль, март, май, апрель… И на каждой карточке слог. Если расставить месяцы по порядку и выписать слоги, получится «Делу время, потехе час». А если где-то ошибся, выйдет бессмыслица, и ребёнок сам это заметит. Приложение создаёт такие задания бесплатно: нажимаете «Сохранить в PDF» — и получаете готовый лист A4, который остаётся только распечатать.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Расставлять можно месяцы, дни недели, числа и буквы по алфавиту. Фразы — народные пословицы, поговорки и скороговорки, их в банке 78. Можно также ввести свою пословицу — приложение само разрежет её на слоги.",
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
                        "Задание пришло из пособий для развивающих занятий: там месяцы нарисованы на осенних листьях, и на каждом листе слог. Одно задание тренирует сразу несколько вещей:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• порядок месяцев и дней недели — то, что дошкольник обычно учит наизусть без опоры;", style = MaterialTheme.typography.bodySmall)
                    Text("• числа: сравнить и расставить от меньшего к большему;", style = MaterialTheme.typography.bodySmall)
                    Text("• алфавит: какая буква раньше, какая позже;", style = MaterialTheme.typography.bodySmall)
                    Text("• чтение по слогам: слоги собираются в слова, слова — во фразу;", style = MaterialTheme.typography.bodySmall)
                    Text("• самопроверку: не сложилась пословица — ищи, где нарушен порядок.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Для какого возраста",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• 5–6 лет: короткие фразы на 5–9 слогов, числа подряд до 10, неделя с понедельника.", style = MaterialTheme.typography.bodySmall)
                    Text("• 6–7 лет: пословицы до 16 слогов, числа вразброс до 30, неделя с любого дня, буквы по алфавиту.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Как пользоваться приложением",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Отметьте, что расставлять по порядку (числа, дни, месяцы, буквы).", style = MaterialTheme.typography.bodySmall)
                    Text("2. Выберите возраст и сколько листов (от 1 до 6).", style = MaterialTheme.typography.bodySmall)
                    Text("3. При желании включите «Своя пословица» и впишите свой текст.", style = MaterialTheme.typography.bodySmall)
                    Text("4. Нажмите «Сохранить в PDF» — откроется документ для печати.", style = MaterialTheme.typography.bodySmall)
                    Text("5. На листе два задания. Под карточками клеточки для слогов: они сгруппированы по словам, так что видно, где кончается одно слово и начинается другое.", style = MaterialTheme.typography.bodySmall)
                    Text("6. Внизу строка, куда записать, что получилось. Последним печатается лист ответов: фраза и порядок карточек.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Что расставлять",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Числа: от меньшего к большему.", style = MaterialTheme.typography.bodySmall)
                    Text("• Дни недели: с понедельника по воскресенье.", style = MaterialTheme.typography.bodySmall)
                    Text("• Месяцы: с января по декабрь, подряд, но не обязательно с января.", style = MaterialTheme.typography.bodySmall)
                    Text("• Буквы: по алфавиту, для 6–7 лет.", style = MaterialTheme.typography.bodySmall)
                                        Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Свои пословицы",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Включите переключатель «Свои пословицы» и добавьте свои фразы кнопкой «Добавить пословицу». Можно добавить сколько угодно — каждая в отдельном поле, ненужные удаляются иконкой корзины.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Два режима работы:",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("• Только свои — все задания на листе будут из ваших фраз. Тип сортировки (числа, месяцы, дни, буквы) подбирается случайно под каждую фразу.", style = MaterialTheme.typography.bodySmall)
                    Text("• Микс с банком — половина заданий из ваших фраз, половина из готового банка. Удобно, когда своих фраз мало, но хочется разнообразия.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Слоги приложение разобьёт само по школьному правилу. Фраза должна быть не длиннее 30 слогов. Если фраз несколько, для каждого задания берётся случайная — поэтому на разных листах они чередуются.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Кнопка обновления ↻ вверху экрана пересобирает листы без выхода из раздела: нажмите, если хотите другой набор заданий с теми же настройками.",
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
                        "Главное — понимание последовательности. Одно дело — отбарабанить «январь, февраль, март», другое — найти среди перемешанных карточек, какой месяц идёт после мая. Задание переводит заученный порядок в умение им пользоваться. А пословица в конце — награда и заодно новое слово в словаре ребёнка.",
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
                        "Дни недели, месяцы и времена года входят в программу подготовки к школе и окружающего мира в первом классе. Алфавит и сравнение чисел — тоже. Здесь всё это тренируется за одно задание, и ребёнку не скучно, ведь в конце его ждёт загадочная фраза.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Советы родителям",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Сначала вспомните порядок вслух: «Какой месяц после марта?»", style = MaterialTheme.typography.bodySmall)
                    Text("• Карточки можно вырезать и разложить на столе — так легче переставлять.", style = MaterialTheme.typography.bodySmall)
                    Text("• Когда пословица сложилась, обсудите, что она значит. Это отдельное удовольствие.", style = MaterialTheme.typography.bodySmall)
                    Text("• Если вышла бессмыслица, не говорите, где ошибка: пусть ребёнок проверит порядок сам.", style = MaterialTheme.typography.bodySmall)
                    Text("• Одного-двух заданий за раз достаточно, два-три раза в неделю.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Где использовать",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• дома и в дороге;", style = MaterialTheme.typography.bodySmall)
                    Text("• на занятиях по подготовке к школе и развитию речи;", style = MaterialTheme.typography.bodySmall)
                    Text("• в детском саду, на занятиях по временам года и календарю;", style = MaterialTheme.typography.bodySmall)
                    Text("• в первом классе, на уроках окружающего мира и литературного чтения.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

private fun toggle(set: Set<ProverbSortType>, type: ProverbSortType): Set<ProverbSortType> {
    val newSet = set.toMutableSet()
    if (newSet.contains(type)) newSet.remove(type) else newSet.add(type)
    return newSet
}
