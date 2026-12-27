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
    LONG_30("long_30", "Długi test (30 pytań)", "Pełny przekrój tematów.", 30),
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
    val diagramSpec: IntersectionDiagramSpec? = null,
    val officer: OfficerPose? = null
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
        return fromLessons + fromIntersections + OfficerTraining.questions
    }

    fun selectQuestions(
        mode: PracticeTestMode,
        missedQuestionIds: Set<String> = emptySet(),
        random: Random = Random.Default,
        pool: List<PracticeQuestion> = allPracticeQuestions()
    ): List<PracticeQuestion> {
        val bank = pool.distinctBy { it.id }.distinctBy { it.promptPl.trim() }.shuffled(random)
        val missed = bank.filter { it.id in missedQuestionIds }
        val candidates = if (mode == PracticeTestMode.MISTAKES_REVIEW && missed.isNotEmpty()) {
            missed
        } else {
            // Reserve one place per topic before filling the remaining places at random.
            val topics = bank.groupBy { it.officer?.let { "POLICE" } ?: it.area.name }
            val first = topics.values.map { it.first() }
            first + (bank - first.toSet())
        }
        return candidates.take(mode.questionCount).shuffled(random).map {
            val single = forOneTap(it)
            single.copy(options = single.options.shuffled(random))
        }
    }

    // The lesson quiz retains its multiple-choice tasks. The simulation asks
    // for a single decision using the same learning objective and stable ID.
    private fun forOneTap(q: PracticeQuestion): PracticeQuestion = when (q.id) {
        "q.safety.equipment_multi" -> q.copy(type = QuestionType.SINGLE_CHOICE,
            promptPl = "Który zestaw zawiera wyłącznie obowiązkowe elementy zwykłego roweru?",
            options = listOf(AnswerOption("a", "Sprawny hamulec i czerwony tylny odblask inny niż trójkątny."),
                AnswerOption("b", "Bagażnik i licznik."), AnswerOption("c", "Koszyk i dzwonek.")),
            correctOptionIds = setOf("a"),
            explanationPl = "Potrzebujesz m.in. sprawnego hamulca i czerwonego tylnego odblasku innego niż trójkątny. Koszyk, licznik i bagażnik są opcjonalne.")
        "q.safety.sidewalk_multi" -> q.copy(type = QuestionType.SINGLE_CHOICE,
            promptPl = "Kiedy rowerzysta może wyjątkowo jechać po drodze dla pieszych?",
            options = listOf(AnswerOption("a", "Gdy opiekuje się dziewięciolatkiem jadącym rowerem."),
                AnswerOption("b", "Zawsze, gdy się spieszy."), AnswerOption("c", "Żeby ominąć czerwone światło.")),
            correctOptionIds = setOf("a"),
            explanationPl = "Opieka nad dzieckiem do 10 lat jadącym rowerem jest jednym z wyjątków. Jedź z prędkością zbliżoną do pieszego i ustępuj pieszym.")
        else -> q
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
