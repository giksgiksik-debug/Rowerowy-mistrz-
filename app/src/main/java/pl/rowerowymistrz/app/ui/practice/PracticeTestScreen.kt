package pl.rowerowymistrz.app.ui.practice

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.LinearProgressIndicator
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
import pl.rowerowymistrz.app.domain.education.QuestionType
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.ui.components.CelebrationTrophyIllustration
import pl.rowerowymistrz.app.ui.components.InfoBlockCard
import pl.rowerowymistrz.app.ui.components.ModuleTopBar
import pl.rowerowymistrz.app.ui.components.QuizOptionCard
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
    var sessionMissedIds by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedIds by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var answerSubmitted by rememberSaveable { mutableStateOf(false) }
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
            missedQuestionIds = sessionMissedIds,
            random = Random(sessionSeed),
            pool = allQuestionsPool
        )
    }

    fun startTest(mode: PracticeTestMode) {
        activeModeName = mode.name
        sessionSeed++
        sessionMissedIds = progress.missedQuestionIds.intersect(allQuestionIds)
        questionIndex = 0
        selectedIds = emptySet()
        answerSubmitted = false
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
                        body = "Ten moduł służy do ćwiczenia wiedzy przed kartą rowerową. Nie jest oficjalnym arkuszem egzaminacyjnym — po każdym pytaniu zobaczysz wyjaśnienie.",
                        accentColor = BrandColors.AmberAccent,
                        containerColor = BrandColors.YellowTint
                    )

                    Text(
                        text = "Wybierz tryb testu",
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    PracticeTestMode.entries.forEach { mode ->
                        val extraText = if (mode == PracticeTestMode.MISTAKES_REVIEW) {
                            val count = progress.missedQuestionIds.count { it in allQuestionIds }
                            when {
                                count == 0 -> "Brak zaległych pomyłek (użyje zestawu mieszanego)"
                                count > mode.questionCount -> "${mode.questionCount} z $count ${pluralPytania(count)} do powtórki"
                                else -> "$count ${pluralPytania(count)} do powtórki"
                            }
                        } else {
                            "${mode.questionCount} ${pluralPytania(mode.questionCount)} z wyjaśnieniami"
                        }
                        PracticeModeCard(
                            title = mode.titlePl,
                            description = "${mode.subtitlePl}\n$extraText",
                            onClick = { startTest(mode) }
                        )
                    }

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
                    val isMulti = question.type == QuestionType.MULTIPLE_CHOICE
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

                        LinearProgressIndicator(
                            progress = { (questionIndex + 1).toFloat() / activeQuestions.size.coerceAtLeast(1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = BrandColors.Forest,
                            trackColor = BrandColors.GreenTint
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

                        if (question.diagramSpec != null) {
                            IntersectionDiagramCard(
                                spec = question.diagramSpec,
                                revealSolution = answerSubmitted
                            )
                        }

                        Text(
                            text = question.promptPl,
                            color = BrandColors.Ink,
                            style = MaterialTheme.typography.titleLarge
                        )

                        if (isMulti) {
                            Text(
                                text = "Pytanie wielokrotnego wyboru — zaznacz wszystkie poprawne odpowiedzi.",
                                color = BrandColors.BlueAccent,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        question.options.forEach { option ->
                            val chosen = option.id in selectedIds
                            val isCorrectOpt = option.id in question.correctOptionIds
                            QuizOptionCard(
                                text = option.textPl,
                                chosen = chosen,
                                isCorrectOption = isCorrectOpt,
                                submitted = answerSubmitted,
                                isMultiChoice = isMulti,
                                onClick = {
                                    if (!answerSubmitted) {
                                        selectedIds = if (isMulti) {
                                            if (chosen) selectedIds - option.id else selectedIds + option.id
                                        } else {
                                            setOf(option.id)
                                        }
                                    }
                                }
                            )
                        }

                        if (!answerSubmitted) {
                            Button(
                                onClick = {
                                    if (selectedIds.isNotEmpty()) {
                                        answersMap = answersMap + (question.id to selectedIds)
                                        answerSubmitted = true
                                    }
                                },
                                enabled = selectedIds.isNotEmpty(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sizeIn(minHeight = 50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Sprawdź odpowiedź", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            val isRight = PracticeTestEngine.isCorrectSelection(question, selectedIds)
                            InfoBlockCard(
                                title = if (isRight) "Dobrze! Poprawna odpowiedź" else "Warto zapamiętać",
                                body = question.explanationPl,
                                accentColor = if (isRight) BrandColors.Forest else BrandColors.ErrorInk,
                                containerColor = if (isRight) BrandColors.GreenTint else BrandColors.ErrorBg
                            )
                            Button(
                                onClick = {
                                    if (questionIndex + 1 < activeQuestions.size) {
                                        questionIndex++
                                        selectedIds = emptySet()
                                        answerSubmitted = false
                                    } else {
                                        val computed = PracticeTestEngine.evaluateQuiz(activeQuestions, answersMap)
                                        summary = computed
                                        onTestCompleted(
                                            activeMode.id,
                                            computed.score,
                                            computed.total,
                                            computed.correctlyAnsweredIds,
                                            computed.missedQuestionIds
                                        )
                                        stage = PracticeStage.RESULT
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sizeIn(minHeight = 50.dp)
                                    .padding(bottom = 10.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = if (questionIndex + 1 == activeQuestions.size) {
                                        "Zobacz wynik testu"
                                    } else {
                                        "Następne pytanie →"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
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
                                        text = when {
                                            result.percentage >= 85 -> "Świetny wynik! Dobrze rozumiesz znaki i zasady bezpiecznej jazdy."
                                            result.percentage >= 65 -> "Dobry krok naprzód. Przejrzyj poniższe wyjaśnienia przy trudniejszych pytaniach."
                                            else -> "To dobry trening na start. Wróć do lekcji i spróbuj ponownie."
                                        },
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
                                Text("Powtórz test")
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
                                    if (!item.isCorrect && chosenTexts.isNotBlank()) {
                                        Text(
                                            text = "Twoja odpowiedź: $chosenTexts",
                                            color = BrandColors.ErrorInk,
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
