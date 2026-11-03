package pl.rowerowymistrz.app.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.education.RoadSign
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.education.SignLearningPriority
import pl.rowerowymistrz.app.domain.education.TrainingQuestion

private val LearningBg = Color(0xFFF5F7F1)
private val LearningInk = Color(0xFF1D2B27)
private val LearningMuted = Color(0xFF64716A)
private val LearningGreen = Color(0xFF205C46)
private val LearningPaleGreen = Color(0xFFE2F0E6)
private val LearningYellow = Color(0xFFFFD166)

private enum class LearningPage { HOME, LESSONS, LESSON, SIGNS, SIGN, QUIZ, QUIZ_RESULT }

@Composable
fun RoadSignLearningScreen(onBack: () -> Unit) {
    val catalog = RoadSignLearningCatalog.catalog
    var page by rememberSaveable { mutableStateOf(LearningPage.HOME) }
    var selectedLessonId by rememberSaveable { mutableStateOf("") }
    var selectedSignId by rememberSaveable { mutableStateOf("") }
    var signReturnPage by rememberSaveable { mutableStateOf(LearningPage.SIGNS) }
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOptionId by rememberSaveable { mutableStateOf("") }
    var answerSubmitted by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }

    val selectedLesson = catalog.lessons.firstOrNull { it.id == selectedLessonId }
    val selectedSign = catalog.signs.firstOrNull { it.id == selectedSignId }
    val questions = catalog.questions
    val currentQuestion = questions.getOrNull(questionIndex)

    fun goBack() {
        page = when (page) {
            LearningPage.HOME -> { onBack(); LearningPage.HOME }
            LearningPage.LESSONS, LearningPage.SIGNS -> LearningPage.HOME
            LearningPage.LESSON -> LearningPage.LESSONS
            LearningPage.SIGN -> signReturnPage
            LearningPage.QUIZ -> LearningPage.HOME
            LearningPage.QUIZ_RESULT -> LearningPage.HOME
        }
    }

    BackHandler(enabled = page != LearningPage.HOME) { goBack() }

    Column(
        modifier = Modifier.fillMaxSize().background(LearningBg).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { goBack() }) { Text(if (page == LearningPage.HOME) "← Start" else "← Wróć") }
            Column(modifier = Modifier.weight(1f)) {
                Text("ROWEROWY MISTRZ", color = LearningMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Znaki drogowe", color = LearningInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            }
            Surface(color = LearningPaleGreen, shape = RoundedCornerShape(50)) {
                Text("P1", color = LearningGreen, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontWeight = FontWeight.Bold)
            }
        }

        when (page) {
            LearningPage.HOME -> {
                Text("Wybierz sposób nauki", color = LearningInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Ucz się w krótkich krokach. Każdy znak ma proste objaśnienie i wskazówkę dla rowerzysty.", color = LearningMuted)
                LearningActionCard("📘  Lekcje tematyczne", "${catalog.lessons.size} lekcje • uporządkowana nauka", LearningGreen) { page = LearningPage.LESSONS }
                LearningActionCard("🚦  Katalog znaków", "${catalog.signs.size} znaków • wyszukiwanie według kategorii", Color(0xFF356B83)) { page = LearningPage.SIGNS }
                LearningActionCard("🧠  Test treningowy", "${catalog.questions.size} pytań z wyjaśnieniami", Color(0xFF8A6720)) {
                    questionIndex = 0; score = 0; selectedOptionId = ""; answerSubmitted = false; page = LearningPage.QUIZ
                }
                Text("Materiał treningowy. Nie jest oficjalnym arkuszem egzaminacyjnym.", color = LearningMuted, style = MaterialTheme.typography.bodySmall)
            }
            LearningPage.LESSONS -> {
                Text("Lekcje", color = LearningInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(catalog.lessons, key = { it.id }) { lesson ->
                        LearningActionCard("📗  ${lesson.titlePl}", lesson.summaryPl, LearningGreen) {
                            selectedLessonId = lesson.id; page = LearningPage.LESSON
                        }
                    }
                }
            }
            LearningPage.LESSON -> {
                if (selectedLesson == null) {
                    Text("Nie znaleziono lekcji.")
                } else {
                    Text(selectedLesson.titlePl, color = LearningInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(selectedLesson.summaryPl, color = LearningMuted)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(selectedLesson.sections, key = { it.id }) { section ->
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(section.headingPl, color = LearningInk, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(section.bodyPl, color = LearningMuted)
                                    section.relatedSignIds.mapNotNull { id -> catalog.signs.firstOrNull { it.id == id } }.forEach { sign ->
                                        OutlinedButton(onClick = { selectedSignId = sign.id; signReturnPage = LearningPage.LESSON; page = LearningPage.SIGN }) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                RoadSignSvg(
                                                    assetKey = sign.imageAssetKey,
                                                    contentDescription = sign.code,
                                                    modifier = Modifier.size(48.dp)
                                                )
                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(sign.code, color = LearningGreen, fontWeight = FontWeight.Bold)
                                                    Text(sign.namePl, color = LearningInk, style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            LearningPage.SIGNS -> {
                Text("Katalog znaków", color = LearningInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = selectedCategory == "ALL", onClick = { selectedCategory = "ALL" }, label = { Text("Wszystkie") })
                    FilterChip(selected = selectedCategory == "CORE", onClick = { selectedCategory = "CORE" }, label = { Text("Podstawowe") })
                    FilterChip(selected = selectedCategory == "EXTENDED", onClick = { selectedCategory = "EXTENDED" }, label = { Text("Rozszerzone") })
                }
                val visibleSigns = catalog.signs.filter {
                    selectedCategory == "ALL" ||
                        (selectedCategory == "CORE" && it.priority == SignLearningPriority.CORE) ||
                        (selectedCategory == "EXTENDED" && it.priority != SignLearningPriority.CORE)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(visibleSigns, key = { it.id }) { sign ->
                        SignListCard(sign) { selectedSignId = sign.id; signReturnPage = LearningPage.SIGNS; page = LearningPage.SIGN }
                    }
                }
            }
            LearningPage.SIGN -> {
                if (selectedSign == null) {
                    Text("Nie znaleziono znaku.")
                } else {
                    SignDetail(sign = selectedSign)
                }
            }
            LearningPage.QUIZ -> {
                if (currentQuestion == null) {
                    Text("W tym zestawie nie ma pytań.")
                    OutlinedButton(onClick = { page = LearningPage.HOME }) { Text("Wróć do modułu") }
                } else {
                    QuizContent(
                        question = currentQuestion,
                        relatedSigns = currentQuestion.relatedSignIds.mapNotNull { id -> catalog.signs.firstOrNull { it.id == id } },
                        allSigns = catalog.signs,
                        onOpenSign = { sign ->
                            selectedSignId = sign.id
                            signReturnPage = LearningPage.QUIZ
                            page = LearningPage.SIGN
                        },
                        index = questionIndex,
                        total = questions.size,
                        selectedOptionId = selectedOptionId,
                        submitted = answerSubmitted,
                        onSelect = { if (!answerSubmitted) selectedOptionId = it },
                        onSubmit = {
                            if (!answerSubmitted && selectedOptionId.isNotBlank()) {
                                if (selectedOptionId in currentQuestion.correctOptionIds) score++
                                answerSubmitted = true
                            }
                        },
                        onNext = {
                            if (questionIndex + 1 < questions.size) {
                                questionIndex++; selectedOptionId = ""; answerSubmitted = false
                            } else page = LearningPage.QUIZ_RESULT
                        }
                    )
                }
            }
            LearningPage.QUIZ_RESULT -> {
                Text("Koniec treningu!", color = LearningInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Twój wynik: $score / ${questions.size}", color = LearningGreen, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text("Przejrzyj lekcje i wróć do pytań, aby utrwalić znaki.", color = LearningMuted)
                Button(onClick = { page = LearningPage.HOME }) { Text("Wróć do modułu") }
                OutlinedButton(onClick = { questionIndex = 0; score = 0; selectedOptionId = ""; answerSubmitted = false; page = LearningPage.QUIZ }) { Text("Powtórz test") }
            }
        }
    }
}

@Composable
private fun LearningActionCard(title: String, description: String, accent: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = accent.copy(alpha = 0.12f), shape = CircleShape, modifier = Modifier.size(42.dp)) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Text("›", color = accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = LearningInk, fontWeight = FontWeight.Bold)
                Text(description, color = LearningMuted, style = MaterialTheme.typography.bodySmall)
            }
            Text("→", color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SignListCard(sign: RoadSign, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RoadSignSvg(
                assetKey = sign.imageAssetKey,
                contentDescription = sign.code,
                modifier = Modifier.size(64.dp)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(sign.code, color = LearningGreen, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.labelLarge)
                Text(sign.namePl, color = LearningInk, fontWeight = FontWeight.SemiBold)
                Text(if (sign.priority == SignLearningPriority.CORE) "Podstawowy" else "Rozszerzony", color = LearningMuted, style = MaterialTheme.typography.labelSmall)
            }
            Text("›", color = LearningGreen, fontSize = 24.sp)
        }
    }
}

@Composable
private fun SignDetail(sign: RoadSign) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(color = Color.White, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                RoadSignSvg(
                    assetKey = sign.imageAssetKey,
                    contentDescription = sign.code,
                    modifier = Modifier.size(156.dp)
                )
                Text(sign.code, color = LearningGreen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Text(sign.namePl, color = LearningInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        LearningInfoBlock("Co oznacza?", sign.explanationPl)
        LearningInfoBlock("Jak powinien postąpić rowerzysta?", sign.cyclistActionPl)
        LearningInfoBlock("Częsty błąd", sign.commonMistakePl)
        LearningInfoBlock("Podstawa prawna", sign.legalReference + " • tekst sprawdzony")
        Text("Źródła: ${sign.sourceIds.size} akty prawne / dokumenty", color = LearningMuted, style = MaterialTheme.typography.labelSmall)
    }
}


@Composable
private fun LearningInfoBlock(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = LearningGreen, fontWeight = FontWeight.Bold)
            Text(body, color = LearningInk, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun QuizContent(
    question: TrainingQuestion,
    relatedSigns: List<RoadSign>,
    allSigns: List<RoadSign>,
    onOpenSign: (RoadSign) -> Unit,
    index: Int,
    total: Int,
    selectedOptionId: String,
    submitted: Boolean,
    onSelect: (String) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Pytanie ${index + 1} z $total", color = LearningMuted, fontWeight = FontWeight.SemiBold)
        Text(question.promptPl, color = LearningInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (submitted && relatedSigns.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                relatedSigns.forEach { sign ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenSign(sign) },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RoadSignSvg(
                                assetKey = sign.imageAssetKey,
                                contentDescription = sign.code,
                                modifier = Modifier.size(84.dp)
                            )
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(sign.code, color = LearningGreen, fontWeight = FontWeight.ExtraBold)
                                Text(sign.namePl, color = LearningInk, style = MaterialTheme.typography.bodySmall)
                                Text("Zobacz wyjaśnienie →", color = LearningGreen, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        question.options.forEach { option ->
            val chosen = option.id == selectedOptionId
            val correct = option.id in question.correctOptionIds
            Card(
                modifier = Modifier.fillMaxWidth().clickable(enabled = !submitted) { onSelect(option.id) },
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        submitted && correct -> LearningPaleGreen
                        chosen -> Color(0xFFFFF1C9)
                        else -> Color.White
                    }
                ),
                shape = RoundedCornerShape(15.dp)
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (chosen) "●" else "○", color = LearningGreen, fontWeight = FontWeight.Bold)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(option.textPl, color = LearningInk)
                        val optionSigns = allSigns.filter { sign ->
                            Regex("(?<![A-Za-z0-9])${Regex.escape(sign.code)}(?![A-Za-z0-9])", RegexOption.IGNORE_CASE)
                                .containsMatchIn(option.textPl)
                        }
                        optionSigns.forEach { sign ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenSign(sign) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoadSignSvg(
                                    assetKey = sign.imageAssetKey,
                                    contentDescription = sign.code,
                                    modifier = Modifier.size(58.dp)
                                )
                                Text("${sign.code} • Wyjaśnienie", color = LearningGreen, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
        if (submitted) {
            LearningInfoBlock(if (selectedOptionId in question.correctOptionIds) "Dobrze!" else "Spróbuj zapamiętać", question.explanationPl)
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text(if (index + 1 == total) "Zobacz wynik" else "Następne pytanie")
            }
        } else {
            Button(onClick = onSubmit, enabled = selectedOptionId.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                Text("Sprawdź odpowiedź")
            }
        }
    }
}
