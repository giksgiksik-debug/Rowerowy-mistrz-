package pl.rowerowymistrz.app.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.education.AuxiliaryTrafficElement
import pl.rowerowymistrz.app.domain.education.QuestionType
import pl.rowerowymistrz.app.domain.education.RoadSign
import pl.rowerowymistrz.app.domain.education.RoadSignCategory
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.education.RuleClassification
import pl.rowerowymistrz.app.domain.education.SignLearningPriority
import pl.rowerowymistrz.app.domain.education.TrainingQuestion
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.ui.components.BikeRouteProgressBar
import pl.rowerowymistrz.app.ui.components.CelebrationTrophyIllustration
import pl.rowerowymistrz.app.ui.components.InfoBlockCard
import pl.rowerowymistrz.app.ui.components.ModuleTopBar
import pl.rowerowymistrz.app.ui.components.QuizOptionCard
import pl.rowerowymistrz.app.ui.components.RoadSignSvg
import pl.rowerowymistrz.app.ui.components.quizSignContentDescription
import pl.rowerowymistrz.app.ui.theme.BrandColors

private enum class LearningPage {
    HOME,
    LESSONS,
    LESSON,
    SIGNS,
    SIGN,
    OFFICER,
    SIGNALS_AND_MARKINGS,
    QUIZ,
    QUIZ_RESULT
}

@Composable
fun RoadSignLearningScreen(
    progress: LearningProgress = LearningProgress.EMPTY,
    onToggleLessonCompleted: (String) -> Unit = {},
    onToggleSignLearned: (String) -> Unit = {},
    onQuizCompleted: (score: Int, total: Int, correctIds: Set<String>, missedIds: Set<String>) -> Unit = { _, _, _, _ -> },
    onBack: () -> Unit
) {
    val catalog = RoadSignLearningCatalog.catalog
    val rulesById = remember(catalog) { catalog.rules.associateBy { it.id } }
    val sourcesById = remember(catalog) { catalog.sources.associateBy { it.id } }

    var page by rememberSaveable { mutableStateOf(LearningPage.HOME) }
    var returnFromSignPage by rememberSaveable { mutableStateOf(LearningPage.SIGNS) }
    var selectedLessonId by rememberSaveable { mutableStateOf("") }
    var selectedSignId by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOptionIds by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var answerSubmitted by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var correctIdsInRun by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var missedIdsInRun by rememberSaveable { mutableStateOf(emptySet<String>()) }

    val selectedLesson = catalog.lessons.firstOrNull { it.id == selectedLessonId }
    val selectedSign = catalog.signs.firstOrNull { it.id == selectedSignId }
    val questions = catalog.questions
    val currentQuestion = questions.getOrNull(questionIndex)

    val visibleSigns = remember(catalog.signs, selectedFilter, searchQuery, progress.learnedSignIds) {
        val query = searchQuery.trim().lowercase()
        catalog.signs.filter { sign ->
            val matchesFilter = when (selectedFilter) {
                "ALL" -> true
                "CORE" -> sign.priority == SignLearningPriority.CORE
                "EXTENDED" -> sign.priority != SignLearningPriority.CORE
                "LEARNED" -> sign.id in progress.learnedSignIds
                else -> sign.category.name == selectedFilter
            }
            val matchesQuery = query.isEmpty() ||
                sign.code.lowercase().contains(query) ||
                sign.namePl.lowercase().contains(query) ||
                sign.explanationPl.lowercase().contains(query)
            matchesFilter && matchesQuery
        }
    }

    fun startQuiz() {
        questionIndex = 0
        score = 0
        selectedOptionIds = emptySet()
        answerSubmitted = false
        correctIdsInRun = emptySet()
        missedIdsInRun = emptySet()
        page = LearningPage.QUIZ
    }

    fun goBack() {
        page = when (page) {
            LearningPage.HOME -> {
                onBack()
                LearningPage.HOME
            }
            LearningPage.LESSONS,
            LearningPage.SIGNS,
            LearningPage.OFFICER,
            LearningPage.SIGNALS_AND_MARKINGS,
            LearningPage.QUIZ,
            LearningPage.QUIZ_RESULT -> LearningPage.HOME
            LearningPage.LESSON -> LearningPage.LESSONS
            LearningPage.SIGN -> returnFromSignPage
        }
    }

    BackHandler(enabled = page != LearningPage.HOME) { goBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ModuleTopBar(
            title = "Znaki i zasady",
            backLabel = if (page == LearningPage.HOME) "← Start" else "← Wróć",
            badgeText = "${progress.learnedSignIds.size}/${catalog.signs.size}",
            badgeBg = BrandColors.GreenTint,
            badgeFg = BrandColors.Forest,
            onBack = { goBack() }
        )

        when (page) {
            LearningPage.OFFICER -> pl.rowerowymistrz.app.ui.officer.OfficerLesson()
            LearningPage.HOME -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Wybierz sposób nauki",
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Ucz się w krótkich krokach. Każdy znak ma ilustrację, proste objaśnienie i wskazówkę dla rowerzysty.",
                        color = BrandColors.MutedInk,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    LearningActionCard(
                        title = "📘  Lekcje tematyczne",
                        description = "${catalog.lessons.size} lekcji • ukończono ${progress.completedLessonIds.size} z ${catalog.lessons.size}",
                        accent = BrandColors.Forest
                    ) { page = LearningPage.LESSONS }

                    LearningActionCard(
                        title = "Sygnały osoby kierującej ruchem",
                        description = "Policjant na skrzyżowaniu • poznaj postawy i gesty",
                        accent = BrandColors.Forest
                    ) { page = LearningPage.OFFICER }

                    LearningActionCard(
                        title = "🚦  Katalog znaków pionowych",
                        description = "${catalog.signs.size} znaków (A, B, C, D, G, R, T, E, F) • szukaj i filtruj",
                        accent = BrandColors.BlueAccent
                    ) { page = LearningPage.SIGNS }

                    LearningActionCard(
                        title = "🛣️  Sygnalizatory i znaki poziome",
                        description = "${catalog.auxiliaryElements.size} oznaczeń (S-1, S-2, S-6, P-10, P-11, P-13, P-23)",
                        accent = Color(0xFF4B6B5A)
                    ) { page = LearningPage.SIGNALS_AND_MARKINGS }

                    LearningActionCard(
                        title = "🧠  Quiz ze znaków i zasad",
                        description = "${catalog.questions.size} pytań z ilustracjami i wyjaśnieniami",
                        accent = BrandColors.AmberAccent
                    ) { startQuiz() }

                    Text(
                        text = "Materiał treningowy oparty na polskich przepisach ruchu drogowego. Nie jest oficjalnym arkuszem egzaminacyjnym.",
                        color = BrandColors.MutedInk,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                    )
                }
            }

            LearningPage.LESSONS -> {
                Text(
                    text = "Lekcje tematyczne",
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.headlineSmall
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(catalog.lessons, key = { it.id }) { lesson ->
                        val completed = lesson.id in progress.completedLessonIds
                        LearningActionCard(
                            title = if (completed) "✓  ${lesson.titlePl}" else "📗  ${lesson.titlePl}",
                            description = lesson.summaryPl,
                            accent = if (completed) BrandColors.Forest else BrandColors.BlueAccent
                        ) {
                            selectedLessonId = lesson.id
                            page = LearningPage.LESSON
                        }
                    }
                }
            }

            LearningPage.LESSON -> {
                if (selectedLesson == null) {
                    Text("Nie znaleziono lekcji.", color = BrandColors.Ink)
                } else {
                    val isDone = selectedLesson.id in progress.completedLessonIds
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = selectedLesson.titlePl,
                                    color = BrandColors.Ink,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = selectedLesson.summaryPl,
                                    color = BrandColors.MutedInk,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        items(selectedLesson.sections, key = { it.id }) { section ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BrandColors.White),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = section.headingPl,
                                        color = BrandColors.Ink,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = section.bodyPl,
                                        color = BrandColors.MutedInk,
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    section.relatedRuleIds.mapNotNull { rulesById[it] }.forEach { rule ->
                                        val isLegal = rule.classification == RuleClassification.LEGAL_REQUIREMENT
                                        Surface(
                                            color = if (isLegal) BrandColors.SoftCardBg else BrandColors.YellowTint,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = if (isLegal) "OBOWIĄZEK PRAWNY • ${rule.titlePl}" else "ZALECENIE BEZPIECZEŃSTWA • ${rule.titlePl}",
                                                    color = if (isLegal) BrandColors.Forest else BrandColors.AmberAccent,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = rule.explanationPl,
                                                    color = BrandColors.Ink,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                                if (rule.legalReference.isNotBlank()) {
                                                    Text(
                                                        text = "Podstawa: ${rule.legalReference}",
                                                        color = BrandColors.MutedInk,
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    val linkedSigns = section.relatedSignIds.mapNotNull { id ->
                                        catalog.signs.firstOrNull { it.id == id }
                                    }
                                    if (linkedSigns.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            linkedSigns.forEach { sign ->
                                                Surface(
                                                    color = BrandColors.SignPlateBg,
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable(role = Role.Button) {
                                                            selectedSignId = sign.id
                                                            returnFromSignPage = LearningPage.LESSON
                                                            page = LearningPage.SIGN
                                                        }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        RoadSignSvg(
                                                            assetKey = sign.imageAssetKey,
                                                            contentDescription = "Znak ${sign.code}: ${sign.namePl}",
                                                            modifier = Modifier.size(44.dp),
                                                            plateColor = BrandColors.White
                                                        )
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = sign.code,
                                                                color = BrandColors.Forest,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.ExtraBold
                                                            )
                                                            Text(
                                                                text = sign.namePl,
                                                                color = BrandColors.Ink,
                                                                style = MaterialTheme.typography.bodySmall
                                                            )
                                                        }
                                                        Text(
                                                            text = "›",
                                                            color = BrandColors.Forest,
                                                            fontSize = 20.sp,
                                                            modifier = Modifier.clearAndSetSemantics {}
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = { onToggleLessonCompleted(selectedLesson.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDone) BrandColors.GreenTint else BrandColors.Forest,
                                    contentColor = if (isDone) BrandColors.Forest else BrandColors.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sizeIn(minHeight = 50.dp)
                            ) {
                                Text(
                                    text = if (isDone) "✓ Lekcja ukończona (kliknij, aby cofnąć)" else "Oznacz lekcję jako ukończoną",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            LearningPage.SIGNS -> {
                Text(
                    text = "Katalog znaków (${visibleSigns.size})",
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.headlineSmall
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = { Text("Szukaj kodu lub nazwy, np. A-7, rower, stop") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            TextButton(onClick = { searchQuery = "" }) {
                                Text("Wyczyść")
                            }
                        }
                    }
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFilter == "ALL",
                            onClick = { selectedFilter = "ALL" },
                            label = { Text("Wszystkie") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedFilter == "CORE",
                            onClick = { selectedFilter = "CORE" },
                            label = { Text("Podstawowe P1") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedFilter == "LEARNED",
                            onClick = { selectedFilter = "LEARNED" },
                            label = { Text("Poznane (${progress.learnedSignIds.size})") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedFilter == "EXTENDED",
                            onClick = { selectedFilter = "EXTENDED" },
                            label = { Text("Rozszerzone") }
                        )
                    }
                    items(RoadSignCategory.entries.filter { cat ->
                        catalog.signs.any { it.category == cat }
                    }) { category ->
                        FilterChip(
                            selected = selectedFilter == category.name,
                            onClick = { selectedFilter = category.name },
                            label = { Text(category.labelPl) }
                        )
                    }
                }

                if (visibleSigns.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Brak znaków pasujących do wyszukiwania",
                                color = BrandColors.Ink,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedButton(onClick = {
                                searchQuery = ""
                                selectedFilter = "ALL"
                            }) {
                                Text("Pokaż wszystkie znaki")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(visibleSigns, key = { it.id }) { sign ->
                            SignListCard(
                                sign = sign,
                                learned = sign.id in progress.learnedSignIds
                            ) {
                                selectedSignId = sign.id
                                returnFromSignPage = LearningPage.SIGNS
                                page = LearningPage.SIGN
                            }
                        }
                    }
                }
            }

            LearningPage.SIGN -> {
                if (selectedSign == null) {
                    Text("Nie znaleziono znaku.", color = BrandColors.Ink)
                } else {
                    val activeList = if (visibleSigns.any { it.id == selectedSign.id }) visibleSigns else catalog.signs
                    val idx = activeList.indexOfFirst { it.id == selectedSign.id }
                    val prevSign = if (idx > 0) activeList[idx - 1] else null
                    val nextSign = if (idx >= 0 && idx + 1 < activeList.size) activeList[idx + 1] else null

                    SignDetail(
                        sign = selectedSign,
                        learned = selectedSign.id in progress.learnedSignIds,
                        sourceTitles = selectedSign.sourceIds.mapNotNull { sourcesById[it]?.title },
                        onToggleLearned = { onToggleSignLearned(selectedSign.id) },
                        onPrev = prevSign?.let { { selectedSignId = it.id } },
                        onNext = nextSign?.let { { selectedSignId = it.id } }
                    )
                }
            }

            LearningPage.SIGNALS_AND_MARKINGS -> {
                Text(
                    text = "Sygnalizatory i znaki poziome",
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Zgodnie z przepisami sygnały świetlne (S) oraz znaki na jezdni (P) stanowią odrębną grupę od znaków pionowych.",
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodySmall
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 14.dp)
                ) {
                    items(catalog.auxiliaryElements, key = { it.id }) { item ->
                        AuxiliaryElementCard(item)
                    }
                }
            }

            LearningPage.QUIZ -> {
                if (currentQuestion == null) {
                    Text("W tym zestawie nie ma pytań.", color = BrandColors.Ink)
                    OutlinedButton(onClick = { page = LearningPage.HOME }) { Text("Wróć do modułu") }
                } else {
                    SignQuizContent(
                        question = currentQuestion,
                        index = questionIndex,
                        total = questions.size,
                        selectedOptionIds = selectedOptionIds,
                        submitted = answerSubmitted,
                        onToggleOption = { optionId ->
                            if (!answerSubmitted) {
                                selectedOptionIds = if (currentQuestion.type == QuestionType.MULTIPLE_CHOICE) {
                                    if (optionId in selectedOptionIds) selectedOptionIds - optionId else selectedOptionIds + optionId
                                } else {
                                    setOf(optionId)
                                }
                            }
                        },
                        onSubmit = {
                            if (!answerSubmitted && selectedOptionIds.isNotEmpty()) {
                                val correct = selectedOptionIds == currentQuestion.correctOptionIds
                                if (correct) {
                                    score++
                                    correctIdsInRun = correctIdsInRun + currentQuestion.id
                                } else {
                                    missedIdsInRun = missedIdsInRun + currentQuestion.id
                                }
                                answerSubmitted = true
                            }
                        },
                        onNext = {
                            if (questionIndex + 1 < questions.size) {
                                questionIndex++
                                selectedOptionIds = emptySet()
                                answerSubmitted = false
                            } else {
                                onQuizCompleted(score, questions.size, correctIdsInRun, missedIdsInRun)
                                page = LearningPage.QUIZ_RESULT
                            }
                        }
                    )
                }
            }

            LearningPage.QUIZ_RESULT -> {
                val pct = if (questions.isEmpty()) 0 else (score * 100) / questions.size
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = BrandColors.ForestDark,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CelebrationTrophyIllustration(modifier = Modifier.size(66.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "WYNIK QUIZU TRENINGOWEGO",
                                    color = BrandColors.Sunflower,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "$score / ${questions.size} ($pct%)",
                                    color = BrandColors.White,
                                    style = MaterialTheme.typography.headlineLarge
                                )
                                Text(
                                    text = if (pct >= 80) {
                                        "Brawo! Znasz znaki i zasady jak prawdziwy rowerzysta."
                                    } else {
                                        "Przejrzyj lekcje lub katalog znaków, aby utrwalić trudniejsze pytania."
                                    },
                                    color = BrandColors.GreenTint,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { startQuiz() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Powtórz quiz", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { page = LearningPage.HOME },
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Wróć do modułu")
                    }
                }
            }
        }
    }
}

@Composable
private fun LearningActionCard(
    title: String,
    description: String,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        colors = CardDefaults.cardColors(containerColor = BrandColors.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "›",
                        color = accent,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = BrandColors.Ink, fontWeight = FontWeight.Bold)
                Text(description, color = BrandColors.MutedInk, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = "→",
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
    }
}

@Composable
private fun SignListCard(
    sign: RoadSign,
    learned: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Zobacz szczegóły znaku", onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
        border = BorderStroke(1.5.dp, if (learned) BrandColors.Forest.copy(alpha = 0.35f) else BrandColors.CardBorder),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoadSignSvg(
                assetKey = sign.imageAssetKey,
                contentDescription = "Znak ${sign.code}: ${sign.namePl}",
                modifier = Modifier.size(66.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = sign.code,
                        color = BrandColors.Forest,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    if (learned) {
                        Surface(color = BrandColors.GreenTint, shape = RoundedCornerShape(50)) {
                            Text(
                                text = "✓ Znam",
                                color = BrandColors.Forest,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(sign.namePl, color = BrandColors.Ink, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${sign.category.labelPl} • ${
                        when (sign.priority) {
                            SignLearningPriority.CORE -> "Podstawowy"
                            SignLearningPriority.EXTENDED -> "Rozszerzony"
                            SignLearningPriority.SPECIALIST -> "Specjalistyczny"
                        }
                    }",
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Text(
                text = "›",
                color = BrandColors.Forest,
                fontSize = 24.sp,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
    }
}

@Composable
private fun SignDetail(
    sign: RoadSign,
    learned: Boolean,
    sourceTitles: List<String>,
    onToggleLearned: () -> Unit,
    onPrev: (() -> Unit)?,
    onNext: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = BrandColors.White,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RoadSignSvg(
                    assetKey = sign.imageAssetKey,
                    contentDescription = "Znak ${sign.code}: ${sign.namePl}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
                Text(
                    text = sign.code,
                    color = BrandColors.Forest,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = sign.namePl,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.titleLarge
                )
                Surface(color = BrandColors.SoftCardBg, shape = RoundedCornerShape(50)) {
                    Text(
                        text = sign.category.labelPl,
                        color = BrandColors.Forest,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Button(
            onClick = onToggleLearned,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (learned) BrandColors.GreenTint else BrandColors.Forest,
                contentColor = if (learned) BrandColors.Forest else BrandColors.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .sizeIn(minHeight = 48.dp)
        ) {
            Text(
                text = if (learned) "✓ Znam ten znak (kliknij, aby odznaczyć)" else "Oznacz jako poznany",
                fontWeight = FontWeight.Bold
            )
        }

        InfoBlockCard("Co oznacza?", sign.explanationPl)
        InfoBlockCard("Jak powinien postąpić rowerzysta?", sign.cyclistActionPl)
        InfoBlockCard("Częsty błąd", sign.commonMistakePl, accentColor = BrandColors.AmberAccent)
        InfoBlockCard(
            title = "Podstawa prawna",
            body = buildString {
                append(sign.legalReference)
                append(" • opis zweryfikowany tekstowo")
                if (sourceTitles.isNotEmpty()) {
                    append("\n\nŹródła:\n• ")
                    append(sourceTitles.joinToString("\n• "))
                }
            }
        )

        if (onPrev != null || onNext != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onPrev?.invoke() },
                    enabled = onPrev != null,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                ) {
                    Text("← Poprzedni")
                }
                OutlinedButton(
                    onClick = { onNext?.invoke() },
                    enabled = onNext != null,
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                ) {
                    Text("Następny →")
                }
            }
        }
    }
}

@Composable
private fun AuxiliaryElementCard(element: AuxiliaryTrafficElement) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RoadSignSvg(
                    assetKey = element.imageAssetKey,
                    contentDescription = "${element.kind.labelPl} ${element.code}: ${element.namePl}",
                    modifier = Modifier.size(72.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "${element.code} • ${element.kind.labelPl}",
                        color = BrandColors.Forest,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = element.namePl,
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = element.legalReference,
                        color = BrandColors.MutedInk,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            Text(element.explanationPl, color = BrandColors.Ink, style = MaterialTheme.typography.bodyMedium)
            Surface(color = BrandColors.GreenTint, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Dla rowerzysty: ${element.cyclistActionPl}",
                    color = BrandColors.ForestDark,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun SignQuizContent(
    question: TrainingQuestion,
    index: Int,
    total: Int,
    selectedOptionIds: Set<String>,
    submitted: Boolean,
    onToggleOption: (String) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit
) {
    val isMulti = question.type == QuestionType.MULTIPLE_CHOICE
    val displaySign = question.displaySignId?.let { RoadSignLearningCatalog.signById(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Pytanie ${index + 1} z $total",
            color = BrandColors.MutedInk,
            fontWeight = FontWeight.SemiBold
        )
        BikeRouteProgressBar(
            progress = (index + 1).toFloat() / total.coerceAtLeast(1),
            milestones = total.coerceAtMost(10),
            modifier = Modifier.fillMaxWidth()
        )

        if (displaySign != null) {
            RoadSignSvg(
                assetKey = displaySign.imageAssetKey,
                contentDescription = quizSignContentDescription(question.promptPl, displaySign.code),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            )
        }

        Text(
            text = question.promptPl,
            color = BrandColors.Ink,
            style = MaterialTheme.typography.headlineSmall
        )

        if (isMulti) {
            Text(
                text = "Zaznacz wszystkie poprawne odpowiedzi.",
                color = BrandColors.BlueAccent,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        question.options.forEach { option ->
            val chosen = option.id in selectedOptionIds
            val correct = option.id in question.correctOptionIds
            QuizOptionCard(
                text = option.textPl,
                chosen = chosen,
                isCorrectOption = correct,
                submitted = submitted,
                isMultiChoice = isMulti,
                onClick = { onToggleOption(option.id) }
            )
        }

        if (submitted) {
            val isRight = selectedOptionIds == question.correctOptionIds
            InfoBlockCard(
                title = if (isRight) "Dobrze!" else "Spróbuj zapamiętać",
                body = question.explanationPl,
                accentColor = if (isRight) BrandColors.Forest else BrandColors.ErrorInk,
                containerColor = if (isRight) BrandColors.GreenTint else BrandColors.ErrorBg
            )
            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 50.dp)
                    .padding(bottom = 10.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (index + 1 == total) "Zobacz wynik" else "Następne pytanie →",
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Button(
                onClick = onSubmit,
                enabled = selectedOptionIds.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 50.dp)
                    .padding(bottom = 10.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Sprawdź odpowiedź", fontWeight = FontWeight.Bold)
            }
        }
    }
}
