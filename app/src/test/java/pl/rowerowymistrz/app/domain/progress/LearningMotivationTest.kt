package pl.rowerowymistrz.app.domain.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.rowerowymistrz.app.domain.education.IntersectionCatalog
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog

class LearningMotivationTest {
    @Test
    fun emptyProgressStartsAtStartRankWithZeroUnlockedBadges() {
        val rank = LearningMotivationEngine.rankProgress(LearningProgress.EMPTY)
        assertEquals(CyclistRank.START, rank.currentRank)
        assertEquals(CyclistRank.SCOUT, rank.nextRank)
        assertEquals(0, rank.points)
        assertEquals(40, rank.pointsToNextRank)

        val badges = LearningMotivationEngine.achievements(LearningProgress.EMPTY)
        assertEquals(7, badges.size)
        assertTrue(badges.none { it.unlocked })
    }

    @Test
    fun completingLessonsSignsScenariosAndHighScoreAdvancesRankAndUnlocksBadges() {
        val allLessons = RoadSignLearningCatalog.lessons.map { it.id }.toSet()
        val allScenarios = IntersectionCatalog.scenarios.map { it.id }.toSet()
        val fiftySigns = RoadSignLearningCatalog.signs.take(50).map { it.id }.toSet()

        val advanced = LearningProgress(
            completedLessonIds = allLessons,
            learnedSignIds = fiftySigns,
            completedScenarioIds = allScenarios,
            quizAttempts = listOf(QuizAttempt("full_20", 18, 20, 1000L))
        )

        val rank = LearningMotivationEngine.rankProgress(advanced)
        assertEquals(CyclistRank.MASTER, rank.currentRank)
        assertNull(rank.nextRank)
        assertEquals(1f, rank.progressFraction)

        val badges = LearningMotivationEngine.achievements(advanced)
        assertTrue(badges.all { it.unlocked })
    }

    @Test
    fun recommendationPrioritizesMistakesThenLessonsThenIntersectionsThenTest() {
        val withMistake = LearningProgress(
            missedQuestionIds = setOf("q.sign.a7"),
            quizAttempts = listOf(QuizAttempt("quick_10", 9, 10, 100L))
        )
        assertEquals(
            RecommendedActionArea.MISTAKES_REVIEW,
            LearningMotivationEngine.nextRecommendation(withMistake).area
        )

        val noMistake = LearningProgress.EMPTY
        assertEquals(
            RecommendedActionArea.NEXT_LESSON,
            LearningMotivationEngine.nextRecommendation(noMistake).area
        )

        val lessonsDone = LearningProgress(
            completedLessonIds = RoadSignLearningCatalog.lessons.map { it.id }.toSet()
        )
        assertEquals(
            RecommendedActionArea.NEXT_INTERSECTION,
            LearningMotivationEngine.nextRecommendation(lessonsDone).area
        )

        val allDone = lessonsDone.copy(
            completedScenarioIds = IntersectionCatalog.scenarios.map { it.id }.toSet()
        )
        assertEquals(
            RecommendedActionArea.PRACTICE_TEST,
            LearningMotivationEngine.nextRecommendation(allDone).area
        )
        assertFalse(LearningMotivationEngine.nextRecommendation(allDone).titlePl.isBlank())
    }
}
