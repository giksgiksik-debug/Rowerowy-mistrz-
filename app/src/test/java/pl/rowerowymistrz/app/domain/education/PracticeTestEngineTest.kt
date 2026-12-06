package pl.rowerowymistrz.app.domain.education

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeTestEngineTest {
    @Test
    fun allPracticeQuestionsHaveUniqueIdsAcrossLessonsAndIntersections() {
        val pool = PracticeTestEngine.allPracticeQuestions()
        assertTrue(pool.size >= 31)
        assertTrue(pool.any { it.id == "q.safety.helmet" })
        assertEquals(pool.size, pool.map { it.id }.toSet().size)
        assertTrue(pool.any { it.area == LearningArea.ROAD_SIGNS })
        assertTrue(pool.any { it.area == LearningArea.INTERSECTIONS })
        assertTrue(pool.any { it.area == LearningArea.ROAD_SAFETY })
        assertTrue(pool.any { it.type == QuestionType.MULTIPLE_CHOICE })
    }

    @Test
    fun selectionIsDeterministicWithSeedAndRespectsModes() {
        val q1 = PracticeTestEngine.selectQuestions(PracticeTestMode.QUICK_10, random = Random(42))
        val q2 = PracticeTestEngine.selectQuestions(PracticeTestMode.QUICK_10, random = Random(42))
        assertEquals(10, q1.size)
        assertEquals(q1.map { it.id }, q2.map { it.id })

        val full = PracticeTestEngine.selectQuestions(PracticeTestMode.FULL_20, random = Random(7))
        assertEquals(20, full.size)

        val pool = PracticeTestEngine.allPracticeQuestions()
        val missed = setOf(pool.first().id, pool.last().id)
        val review = PracticeTestEngine.selectQuestions(
            mode = PracticeTestMode.MISTAKES_REVIEW,
            missedQuestionIds = missed,
            random = Random(1),
            pool = pool
        )
        assertEquals(missed, review.map { it.id }.toSet())
    }

    @Test
    fun multipleChoiceValidationRequiresExactCorrectSet() {
        val multi = PracticeTestEngine.allPracticeQuestions().first { it.type == QuestionType.MULTIPLE_CHOICE }
        assertTrue(PracticeTestEngine.isCorrectSelection(multi, multi.correctOptionIds))
        assertFalse(PracticeTestEngine.isCorrectSelection(multi, emptySet()))
        assertFalse(PracticeTestEngine.isCorrectSelection(multi, setOf(multi.correctOptionIds.first())))
        val allIds = multi.options.map { it.id }.toSet()
        if (allIds != multi.correctOptionIds) {
            assertFalse(PracticeTestEngine.isCorrectSelection(multi, allIds))
        }
    }

    @Test
    fun evaluateQuizComputesScorePercentageAndMissedTracking() {
        val questions = PracticeTestEngine.selectQuestions(PracticeTestMode.QUICK_10, random = Random(99))
        val answers = questions.mapIndexed { index, question ->
            if (index < 8) {
                question.id to question.correctOptionIds
            } else {
                val wrong = question.options.first { it.id !in question.correctOptionIds }.id
                question.id to setOf(wrong)
            }
        }.toMap()

        val summary = PracticeTestEngine.evaluateQuiz(questions, answers)
        assertEquals(8, summary.score)
        assertEquals(10, summary.total)
        assertEquals(80, summary.percentage)
        assertEquals(8, summary.correctlyAnsweredIds.size)
        assertEquals(2, summary.missedQuestionIds.size)
    }
}
