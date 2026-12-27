package pl.rowerowymistrz.app.ui.practice

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.key
import androidx.compose.ui.platform.testTag
import pl.rowerowymistrz.app.ui.officer.OfficerPicture
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
import pl.rowerowymistrz.app.domain.education.LearningArea
import pl.rowerowymistrz.app.domain.education.PracticeQuestion
import pl.rowerowymistrz.app.domain.education.PracticeTestEngine
import pl.rowerowymistrz.app.domain.education.PracticeTestMode
import pl.rowerowymistrz.app.domain.education.PracticeTestSummary
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.ui.components.BikeRouteProgressBar
import pl.rowerowymistrz.app.ui.components.CelebrationTrophyIllustration
import pl.rowerowymistrz.app.ui.components.InfoBlockCard
import pl.rowerowymistrz.app.ui.components.ModuleTopBar
import pl.rowerowymistrz.app.ui.components.RoadSignSvg
import pl.rowerowymistrz.app.ui.components.quizSignContentDescription
import pl.rowerowymistrz.app.ui.intersections.IntersectionDiagramCard
import pl.rowerowymistrz.app.ui.theme.BrandColors

private enum class PracticeStage { MENU, ACTIVE, RESULT }

private val AnswersMapSaver: Saver<Map<String, Set<String>>, HashMap<String, ArrayList<String>>> =
    Saver(
        save = { map ->
            HashMap<String, ArrayList<String>>(map.size).apply {
                map.forEach { (key, values) -> put(key, ArrayList(values)) }
            }
        },
        restore = { saved ->
            saved.mapValues { (_, values) -> values.toSet() }
        }
    )

private fun pluralPytania(count: Int): String = when {
    count == 1 -> "pytanie"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "pytania"
    else -> "pytań"
}

@Composable
fun PracticeTestScreen(
    progress: LearningProgress,
    onTestCompleted: (
        modeId: String,
        score: Int,
        total: Int,
        correctIds: Set<String>,
        missedIds: Set<String>
    ) -> Unit,
    onBack: () -> Unit
) {
    var stage by rememberSaveable { mutableStateOf(PracticeStage.MENU) }
    var activeModeName by rememberSaveable { mutableStateOf(PracticeTestMode.QUICK_10.name) }
    var sessionSeed by rememberSaveable { mutableIntStateOf(0) }
    var sessionMissedIds by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    val scope = rememberCoroutineScope()
    var locked by remember { mutableStateOf(false) }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var answersMap by rememberSaveable(stateSaver = AnswersMapSaver) {
        mutableStateOf<Map<String, Set<String>>>(emptyMap())
    }
    var summary by remember { mutableStateOf<PracticeTestSummary?>(null) }

    val allQuestionsPool = remember { PracticeTestEngine.allPracticeQuestions() }
    val allQuestionIds = remember(allQuestionsPool) { allQuestionsPool.map { it.id }.toSet() }

    val activeMode = PracticeTestMode.entries.firstOrNull { it.name == activeModeName }
        ?: PracticeTestMode.QUICK_10

    val activeQuestions: List<PracticeQuestion> = remember(activeMode, sessionSeed, sessionMissedIds, allQuestionsPool) {
        PracticeTestEngine.selectQuestions(
            mode = activeMode,
            missedQuestionIds = sessionMissedIds.toSet(),
            random = Random(sessionSeed),
            pool = allQuestionsPool
        )
    }

    fun startTest(mode: PracticeTestMode) {
        activeModeName = mode.name
        sessionSeed = Random.nextInt()
        sessionMissedIds = ArrayList(progress.missedQuestionIds.intersect(allQuestionIds))
        locked = false
        questionIndex = 0
        answersMap = emptyMap()
        summary = null
        stage = PracticeStage.ACTIVE
    }

    fun handleBack() {
        when (stage) {
            PracticeStage.MENU -> onBack()
            PracticeStage.ACTIVE,
            PracticeStage.RESULT -> stage = PracticeStage.MENU
        }
    }

    BackHandler(enabled = stage != PracticeStage.MENU) {
        handleBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ModuleTopBar(
            title = "Test próbny",
            backLabel = if (stage == PracticeStage.MENU) "← Start" else "← Wybór",
            badgeText = "TRENING",
            badgeBg = BrandColors.YellowTint,
            badgeFg = BrandColors.AmberAccent,
            onBack = { handleBack() }
        )

        when (stage) {
            PracticeStage.MENU -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoBlockCard(
                        title = "Symulacja treningowa",
                        body = "To trening, a nie oficjalny egzamin. Dotknij jednej odpowiedzi, aby przejść dalej. Wynik i wyjaśnienia zobaczysz na końcu.",
                        accentColor = BrandColors.AmberAccent,
                        containerColor = BrandColors.YellowTint
                    )

                    Text(
                        text = "Ile pytań wybierasz?",
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PracticeTestMode.entries.filterNot { it == PracticeTestMode.MISTAKES_REVIEW }.forEach { mode ->
                            Button(onClick = { startTest(mode) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(6.dp),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.weight(1f).sizeIn(minHeight = 78.dp).testTag(mode.id)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(mode.questionCount.toString(), style = MaterialTheme.typography.headlineMedium)
                                    Text("pytań")
                                }
                            }
                        }
                    }
                    val review = PracticeTestMode.MISTAKES_REVIEW
                    val count = progress.missedQuestionIds.count { it in allQuestionIds }
                    PracticeModeCard(review.titlePl, if (count == 0) "Brak pomyłek. Możesz przećwiczyć zestaw mieszany."
                        else "Do powtórki: ${minOf(count, review.questionCount)} z $count") { startTest(review) }

                    if (progress.quizAttempts.isNotEmpty()) {
                        Text(
                            text = "Ostatnie wyniki",
                            color = BrandColors.Ink,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        progress.quizAttempts.asReversed().take(5).forEach { attempt ->
                            val modeLabel = PracticeTestMode.entries.firstOrNull { it.id == attempt.modeId }?.titlePl
                                ?: "Trening"
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BrandColors.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = modeLabel,
                                        color = BrandColors.Ink,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = if (attempt.percentage >= 80) BrandColors.GreenTint else BrandColors.YellowTint,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "${attempt.score}/${attempt.total} (${attempt.percentage}%)",
                                            color = if (attempt.percentage >= 80) BrandColors.Forest else BrandColors.AmberAccent,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            PracticeStage.ACTIVE -> {
                val question = activeQuestions.getOrNull(questionIndex)
                if (question == null) {
                    Text("Brak pytań w zestawie.", color = BrandColors.Ink)
                    OutlinedButton(onClick = { stage = PracticeStage.MENU }) {
                        Text("Wróć")
                    }
                } else {
                    key(question.id) {
                    val displaySign = question.displaySignId?.let { RoadSignLearningCatalog.signById(it) }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pytanie ${questionIndex + 1} z ${activeQuestions.size}",
                                color = BrandColors.MutedInk,
                                fontWeight = FontWeight.SemiBold
                            )
                            Surface(color = BrandColors.SoftCardBg, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = when (question.area) {
                                        LearningArea.ROAD_SIGNS -> "Znaki drogowe"
                                        LearningArea.INTERSECTIONS -> "Skrzyżowania"
                                        LearningArea.ROAD_SAFETY -> "Zasady jazdy"
                                    },
                                    color = BrandColors.Forest,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        BikeRouteProgressBar(
                            progress = (questionIndex + 1).toFloat() / activeQuestions.size.coerceAtLeast(1),
                            milestones = activeQuestions.size.coerceAtMost(10),
                            modifier = Modifier.fillMaxWidth()
                        )

                        question.officer?.let { OfficerPicture(it, Modifier.fillMaxWidth().height(170.dp)) }
                        if (displaySign != null) {
                            RoadSignSvg(
                                assetKey = displaySign.imageAssetKey,
                                contentDescription = quizSignContentDescription(question.promptPl, displaySign.code),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                            )
                        }

                        if (question.diagramSpec != null) {
                            IntersectionDiagramCard(
                                spec = question.diagramSpec,
                                revealSolution = false
                            )
                        }

                        Text(
                            text = question.promptPl,
                            color = BrandColors.Ink,
                            style = MaterialTheme.typography.titleLarge
                        )

                        question.options.forEachIndexed { index, option ->
                            Surface(color = BrandColors.White, shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, BrandColors.CardBorder),
                                modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 54.dp)
                                    .testTag("answer$index").clickable(role = Role.Button, enabled = !locked) {
                                        if (locked || stage != PracticeStage.ACTIVE ||
                                            activeQuestions.getOrNull(questionIndex)?.id != question.id) return@clickable
                                        locked = true
                                        scope.launch {
                                            kotlinx.coroutines.delay(330)
                                            locked = false
                                        }
                                        val answers = answersMap + (question.id to setOf(option.id))
                                        answersMap = answers
                                        if (questionIndex < activeQuestions.lastIndex) {
                                            questionIndex++
                                        } else {
                                            val computed = PracticeTestEngine.evaluateQuiz(activeQuestions, answers)
                                            summary = computed
                                            stage = PracticeStage.RESULT
                                            onTestCompleted(activeMode.id, computed.score, computed.total,
                                                computed.correctlyAnsweredIds, computed.missedQuestionIds)
                                        }
                                    }) {
                                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(('A' + index).toString(), color = BrandColors.Forest, fontWeight = FontWeight.Black)
                                    Text(option.textPl, color = BrandColors.Ink, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                    }
                }
            }

            PracticeStage.RESULT -> {
                val result = summary ?: if (activeQuestions.isNotEmpty()) {
                    PracticeTestEngine.evaluateQuiz(activeQuestions, answersMap)
                } else {
                    null
                }
                if (result == null) {
                    stage = PracticeStage.MENU
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                CelebrationTrophyIllustration(modifier = Modifier.size(72.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "KONIEC SYMULACJI TRENINGOWEJ",
                                        color = BrandColors.Sunflower,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "${result.score} / ${result.total} (${result.percentage}%)",
                                        color = BrandColors.White,
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                    Text(
                                        text = "Porównaj swoje odpowiedzi z rozwiązaniami poniżej.",
                                        color = BrandColors.GreenTint,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { startTest(activeMode) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                                modifier = Modifier
                                    .weight(1f)
                                    .sizeIn(minHeight = 48.dp)
                            ) {
                                Text("Nowy test")
                            }
                            OutlinedButton(
                                onClick = { stage = PracticeStage.MENU },
                                modifier = Modifier
                                    .weight(1f)
                                    .sizeIn(minHeight = 48.dp)
                            ) {
                                Text("Inny tryb")
                            }
                        }

                        Text(
                            text = "Przegląd odpowiedzi (${result.reviewItems.size})",
                            color = BrandColors.Ink,
                            style = MaterialTheme.typography.titleLarge
                        )

                        result.reviewItems.forEachIndexed { idx, item ->
                            val correctTexts = item.question.options
                                .filter { it.id in item.question.correctOptionIds }
                                .joinToString("; ") { it.textPl }
                            val chosenTexts = item.question.options
                                .filter { it.id in item.selectedOptionIds }
                                .joinToString("; ") { it.textPl }

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.isCorrect) BrandColors.White else BrandColors.ErrorBg
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = if (item.isCorrect) "✓ Pytanie ${idx + 1} — poprawnie" else "✕ Pytanie ${idx + 1} — do powtórki",
                                        color = if (item.isCorrect) BrandColors.Forest else BrandColors.ErrorInk,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.question.promptPl,
                                        color = BrandColors.Ink,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    item.question.officer?.let { OfficerPicture(it, Modifier.fillMaxWidth().height(132.dp)) }
                                    item.question.displaySignId?.let { RoadSignLearningCatalog.signById(it) }?.let {
                                        RoadSignSvg(it.imageAssetKey, it.code, Modifier.fillMaxWidth().height(110.dp))
                                    }
                                    item.question.diagramSpec?.let { IntersectionDiagramCard(spec = it, revealSolution = true) }
                                    if (chosenTexts.isNotBlank()) {
                                        Text(
                                            text = "Twoja odpowiedź: $chosenTexts",
                                            color = if (item.isCorrect) BrandColors.Ink else BrandColors.ErrorInk,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Text(
                                        text = "Poprawnie: $correctTexts",
                                        color = BrandColors.Forest,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = item.question.explanationPl,
                                        color = BrandColors.MutedInk,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeModeCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Rozpocznij test", onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = description,
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text("→", color = BrandColors.AmberAccent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}
