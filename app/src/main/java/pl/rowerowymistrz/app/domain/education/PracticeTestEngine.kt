package pl.rowerowymistrz.app.domain.education

import kotlin.random.Random

enum class PracticeTestMode(
    val id: String,
    val titlePl: String,
    val subtitlePl: String,
    val questionCount: Int
) {
    QUICK_10(
        id = "quick_10",
        titlePl = "Szybki trening (10 pytań)",
        subtitlePl = "Krótki zestaw mieszany ze znaków, zasad i skrzyżowań.",
        questionCount = 10
    ),
    FULL_20(
        id = "full_20",
        titlePl = "Pełny test próbny (20 pytań)",
        subtitlePl = "Przekrojowa symulacja treningowa przygotowująca do egzaminu.",
        questionCount = 20
    ),
    MISTAKES_REVIEW(
        id = "mistakes_review",
        titlePl = "Powtórka trudnych pytań",
        subtitlePl = "Pytania, przy których zdarzyła się pomyłka w poprzednich próbach.",
        questionCount = 15
    )
}

data class PracticeQuestion(
    val id: String,
    val area: LearningArea,
    val type: QuestionType,
    val promptPl: String,
    val options: List<AnswerOption>,
    val correctOptionIds: Set<String>,
    val explanationPl: String,
    val displaySignId: String? = null,
    val diagramSpec: IntersectionDiagramSpec? = null
)

data class PracticeReviewItem(
    val question: PracticeQuestion,
    val selectedOptionIds: Set<String>,
    val isCorrect: Boolean
)

data class PracticeTestSummary(
    val score: Int,
    val total: Int,
    val percentage: Int,
    val reviewItems: List<PracticeReviewItem>,
    val missedQuestionIds: Set<String>,
    val correctlyAnsweredIds: Set<String>
)

object PracticeTestEngine {

    fun allPracticeQuestions(
        catalog: EducationCatalog = RoadSignLearningCatalog.catalog,
        intersections: List<IntersectionScenario> = IntersectionCatalog.scenarios
    ): List<PracticeQuestion> {
        val lessonsById = catalog.lessons.associateBy { it.id }
        val fromLessons = catalog.questions.map { q ->
            PracticeQuestion(
                id = q.id,
                area = lessonsById[q.lessonId]?.area ?: LearningArea.ROAD_SIGNS,
                type = q.type,
                promptPl = q.promptPl,
                options = q.options,
                correctOptionIds = q.correctOptionIds,
                explanationPl = q.explanationPl,
                displaySignId = q.displaySignId,
                diagramSpec = null
            )
        }
        val fromIntersections = intersections.map { scenario ->
            PracticeQuestion(
                id = "q.${scenario.id}",
                area = LearningArea.INTERSECTIONS,
                type = QuestionType.SINGLE_CHOICE,
                promptPl = "${scenario.situationPl}\n\n${scenario.questionPromptPl}",
                options = scenario.options,
                correctOptionIds = scenario.correctOptionIds,
                explanationPl = scenario.explanationPl,
                displaySignId = null,
                diagramSpec = scenario.diagram
            )
        }
        return fromLessons + fromIntersections
    }

    fun selectQuestions(
        mode: PracticeTestMode,
        missedQuestionIds: Set<String> = emptySet(),
        random: Random = Random.Default,
        pool: List<PracticeQuestion> = allPracticeQuestions()
    ): List<PracticeQuestion> {
        if (pool.isEmpty()) return emptyList()
        val candidates = when (mode) {
            PracticeTestMode.MISTAKES_REVIEW -> {
                val missed = pool.filter { it.id in missedQuestionIds }
                if (missed.isNotEmpty()) missed else pool
            }
            PracticeTestMode.QUICK_10,
            PracticeTestMode.FULL_20 -> pool
        }
        return candidates.shuffled(random).take(mode.questionCount.coerceAtMost(candidates.size))
    }

    fun isCorrectSelection(question: PracticeQuestion, selectedIds: Set<String>): Boolean {
        return selectedIds.isNotEmpty() && selectedIds == question.correctOptionIds
    }

    fun evaluateQuiz(
        questions: List<PracticeQuestion>,
        answersByQuestionId: Map<String, Set<String>>
    ): PracticeTestSummary {
        val items = questions.map { question ->
            val selected = answersByQuestionId[question.id].orEmpty()
            val correct = isCorrectSelection(question, selected)
            PracticeReviewItem(
                question = question,
                selectedOptionIds = selected,
                isCorrect = correct
            )
        }
        val score = items.count { it.isCorrect }
        val total = items.size
        val pct = if (total == 0) 0 else (score * 100) / total
        return PracticeTestSummary(
            score = score,
            total = total,
            percentage = pct,
            reviewItems = items,
            missedQuestionIds = items.filterNot { it.isCorrect }.map { it.question.id }.toSet(),
            correctlyAnsweredIds = items.filter { it.isCorrect }.map { it.question.id }.toSet()
        )
    }
}
