package pl.rowerowymistrz.app.domain.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningProgressTest {
    @Test
    fun codecRoundTripsProgressIncludingSpecialCharacters() {
        val original = LearningProgress(
            schemaVersion = 1,
            completedLessonIds = setOf("lesson.1", "lesson|with=special,chars%"),
            learnedSignIds = setOf("pl.sign.a_7", "pl.sign.b_20"),
            completedScenarioIds = setOf("intersection.equal_right_hand"),
            missedQuestionIds = setOf("q.sign.a7"),
            quizAttempts = listOf(
                QuizAttempt("quick_10", 8, 10, 1700000000000L),
                QuizAttempt("full_20", 19, 20, 1700000050000L)
            )
        )

        val encoded = LearningProgressCodec.encode(original)
        val decoded = LearningProgressCodec.decode(encoded)

        assertEquals(original, decoded)
        assertEquals(95, decoded.bestTestPercentage)
    }

    @Test
    fun codecFallsBackSafelyOnCorruptedOrEmptyInput() {
        assertEquals(LearningProgress.EMPTY, LearningProgressCodec.decode(null))
        assertEquals(LearningProgress.EMPTY, LearningProgressCodec.decode(""))
        assertEquals(LearningProgress.EMPTY, LearningProgressCodec.decode("CORRUPT_HEADER\nlessons=a"))
    }

    @Test
    fun repositoryTracksLessonsSignsScenariosAndMissedQuestions() {
        val repo = InMemoryLearningProgressRepository()
        assertFalse(repo.progress.value.hasAnyActivity)
        assertNull(repo.progress.value.bestTestPercentage)

        repo.toggleLessonCompleted("lesson.1")
        assertTrue("lesson.1" in repo.progress.value.completedLessonIds)
        repo.toggleLessonCompleted("lesson.1")
        assertFalse("lesson.1" in repo.progress.value.completedLessonIds)

        repo.toggleSignLearned("pl.sign.a_7")
        assertTrue("pl.sign.a_7" in repo.progress.value.learnedSignIds)

        repo.markScenarioCompleted("intersection.equal_right_hand")
        assertTrue("intersection.equal_right_hand" in repo.progress.value.completedScenarioIds)

        repo.recordQuizResult(
            modeId = "quick_10",
            score = 7,
            total = 10,
            correctlyAnsweredIds = setOf("q1"),
            missedIds = setOf("q2", "q3"),
            timestampEpochMs = 100L
        )
        assertEquals(setOf("q2", "q3"), repo.progress.value.missedQuestionIds)
        assertEquals(70, repo.progress.value.bestTestPercentage)

        // Fixing q2 removes it from missedQuestionIds while keeping q3
        repo.recordQuizResult(
            modeId = "mistakes_review",
            score = 1,
            total = 2,
            correctlyAnsweredIds = setOf("q2"),
            missedIds = setOf("q3"),
            timestampEpochMs = 200L
        )
        assertEquals(setOf("q3"), repo.progress.value.missedQuestionIds)

        repo.resetProgress()
        assertEquals(LearningProgress.EMPTY, repo.progress.value)
    }
}
