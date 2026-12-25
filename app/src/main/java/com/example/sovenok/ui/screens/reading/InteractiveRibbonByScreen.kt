package com.example.sovenok.ui.screens.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sovenok.data.*
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InteractiveRibbonByScreen(
    onBack: () -> Unit
) {
    val currentLang by LocaleManager.getSectionUiLanguage("reading-by").collectAsState()

    var config by remember { mutableStateOf(RibbonByConfig(mode = RibbonByMode.MISSING, missingCount = MissingByCount.EIGHT)) }
    
    val userAnswers = remember { mutableStateMapOf<String, Boolean>() }
    
    var activeLetter by remember { mutableStateOf<RibbonByLetter?>(null) }
    var options by remember { mutableStateOf<List<String>>(emptyList()) }
    var errorOption by remember { mutableStateOf<String?>(null) }
    var showSuccess by remember { mutableStateOf(false) }

    val missingLetters = remember(config.seed) {
        val allLetters = (RibbonByData.topVowels + RibbonByData.bottomVowels + RibbonByData.topConsonants + RibbonByData.bottomConsonants)
        val countToHide = when(config.missingCount) {
            MissingByCount.EIGHT -> 8
            MissingByCount.SIXTEEN -> 16
            MissingByCount.ALL -> allLetters.size
        }
        val random = Random(config.seed)
        allLetters.shuffled(random).take(countToHide).toSet()
    }

    LaunchedEffect(userAnswers.size) {
        if (userAnswers.isNotEmpty() && userAnswers.values.all { it } && userAnswers.size == missingLetters.size) {
            showSuccess = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(LocalizedStrings.get(currentLang, "interactive_ribbon_title")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = LocalizedStrings.get(currentLang, "back"))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = LocalizedStrings.get(currentLang, "interactive_ribbon_hint"),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            InteractiveByGrid(
                missingLetters = missingLetters,
                userAnswers = userAnswers,
                onCellClick = { letterObj ->
                    activeLetter = letterObj
                    errorOption = null
                    val allLetters = (RibbonByData.topVowels + RibbonByData.bottomVowels + RibbonByData.topConsonants + RibbonByData.bottomConsonants).map { it.char }
                    val wrongOptions = allLetters.filter { it != letterObj.char }.shuffled().take(3)
                    options = (wrongOptions + letterObj.char).shuffled()
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (showSuccess) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = LocalizedStrings.get(currentLang, "interactive_ribbon_success"),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp).fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = { 
                    config = config.copy(seed = System.currentTimeMillis())
                    userAnswers.clear()
                    showSuccess = false
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(LocalizedStrings.get(currentLang, "interactive_ribbon_new_variant"))
            }
        }

        if (activeLetter != null) {
            AlertDialog(
                onDismissRequest = { activeLetter = null },
                title = { Text(LocalizedStrings.get(currentLang, "interactive_ribbon_question")) },
                text = {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            options.forEach { option ->
                                val isError = errorOption == option
                                Button(
                                    onClick = {
                                        if (option == activeLetter?.char) {
                                            userAnswers[activeLetter!!.char] = true
                                            activeLetter = null
                                        } else {
                                            errorOption = option
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isError) Color.Red else MaterialTheme.colorScheme.secondary
                                    )
                                ) {
                                    Text(text = option, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        if (errorOption != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = LocalizedStrings.get(currentLang, "interactive_ribbon_try_again"),
                                color = Color.Red,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeLetter = null }) {
                        Text(LocalizedStrings.get(currentLang, "interactive_ribbon_cancel"))
                    }
                }
            )
        }
    }
}

@Composable
fun InteractiveByGrid(
    missingLetters: Set<RibbonByLetter>,
    userAnswers: Map<String, Boolean>,
    onCellClick: (RibbonByLetter) -> Unit
) {
    @Composable
    fun Cell(letterObj: RibbonByLetter) {
        val letterChar = letterObj.char
        val isMissing = missingLetters.any { it.char == letterChar }
        val isAnswered = userAnswers[letterChar] == true
        
        val baseColor = when (letterObj.color) {
            RibbonByColor.RED -> Color(0xFFEF5350)
            RibbonByColor.BLUE -> Color(0xFF42A5F5)
            RibbonByColor.GREEN -> Color(0xFF66BB6A)
            RibbonByColor.WHITE -> Color.White
            RibbonByColor.BOTH -> Color(0xFF42A5F5)
        }

        val bgColor = when {
            isAnswered -> Color(0xFF81C784)
            isMissing -> baseColor
            else -> Color.LightGray
        }
        
        val text = if (isMissing && !isAnswered) "?" else letterChar
        val textColor = if (isMissing && !isAnswered) Color.White else if (isAnswered) Color.White else Color.Black
        
        Box(
            modifier = Modifier
                .size(34.dp)
                .padding(1.dp)
                .background(bgColor, RoundedCornerShape(4.dp))
                .border(1.dp, Color.DarkGray, RoundedCornerShape(4.dp))
                .clickable(enabled = isMissing && !isAnswered) { onCellClick(letterObj) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row { RibbonByData.topVowels.forEach { Cell(it) } }
        Row { RibbonByData.bottomVowels.forEach { Cell(it) } }
        Spacer(modifier = Modifier.height(8.dp))
        
        Row { RibbonByData.topConsonants.forEach { Cell(it) } }
        Row { RibbonByData.bottomConsonants.forEach { Cell(it) } }
        Spacer(modifier = Modifier.height(8.dp))
        
        Row { RibbonByData.signs.forEach { Cell(it) } }
    }
}
