package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameCourseTest {
    @Test
    fun fullCourseHasSixChaptersTwentyUniqueStagesAndCoversAllIntersections() {
        val chapters = GameCourseCatalog.chapters
        val stages = GameCourseCatalog.allStages

        assertEquals(6, chapters.size)
        assertEquals(20, stages.size)
        assertEquals(chapters.size, chapters.map { it.id }.toSet().size)
        assertEquals(stages.size, stages.map { it.id }.toSet().size)
        assertEquals((1..20).toList(), stages.map { it.order })

        val allStepIds = stages.flatMap { it.steps }.map { it.id }
        assertEquals(allStepIds.size, allStepIds.toSet().size)

        val scenarioIds = IntersectionCatalog.scenarios.map { it.id }.toSet()
        val usedScenarioIds = mutableSetOf<String>()

        stages.forEach { stage ->
            assertTrue("Stage ${stage.id} must have learning steps", stage.steps.any { !it.isCheckpoint })
            assertTrue("Stage ${stage.id} must have at least 2 checkpoint steps", stage.checkpointCount >= 2)

            stage.steps.forEach { step ->
                when (step) {
                    is StageStep.TheoryCard -> {
                        val sign = RoadSignLearningCatalog.signById(step.signId)
                        assertNotNull("Missing sign ${step.signId} in ${step.id}", sign)
                        assertNotNull("Missing SVG asset for ${step.signId}", sign?.imageAssetKey)
                    }
                    is StageStep.ChoiceQuestion -> {
                        step.displaySignId?.let { signId ->
                            assertNotNull("Missing displaySignId $signId in ${step.id}", RoadSignLearningCatalog.signById(signId))
                        }
                    }
                    is StageStep.TrueFalseQuestion -> {
                        step.displaySignId?.let { signId ->
                            assertNotNull("Missing displaySignId $signId in ${step.id}", RoadSignLearningCatalog.signById(signId))
                        }
                    }
                    is StageStep.FindSignQuestion -> {
                        assertEquals(step.optionSignIds.size, step.optionSignIds.toSet().size)
                        step.optionSignIds.forEach { signId ->
                            val sign = RoadSignLearningCatalog.signById(signId)
                            assertNotNull("Missing option sign $signId in ${step.id}", sign)
                            assertNotNull("Missing SVG asset for $signId", sign?.imageAssetKey)
                        }
                    }
                    is StageStep.IntersectionChallenge -> {
                        assertTrue("Missing scenario ${step.scenarioId} in ${step.id}", step.scenarioId in scenarioIds)
                        usedScenarioIds.add(step.scenarioId)
                    }
                }
            }
        }

        // All 10 intersection scenarios must be integrated into the game course.
        assertEquals(scenarioIds, usedScenarioIds)
    }

    @Test
    fun stagesUnlockStrictlyInSequentialOrderAcrossChapterBoundaries() {
        val chapters = GameCourseCatalog.chapters
        val stages = GameCourseCatalog.allStages

        assertEquals(StageStatus.UNLOCKED, StageRules.statusFor(0, stages, emptyMap()))
        for (idx in 1 until stages.size) {
            assertEquals("Stage ${idx + 1} must start locked", StageStatus.LOCKED, StageRules.statusFor(idx, stages, emptyMap()))
        }

        // Completing only stage 1 unlocks stage 2 only.
        val afterStage1 = mapOf(stages[0].id to 2)
        assertEquals(StageStatus.COMPLETED, StageRules.statusFor(0, stages, afterStage1))
        assertEquals(StageStatus.UNLOCKED, StageRules.statusFor(1, stages, afterStage1))
        assertEquals(StageStatus.LOCKED, StageRules.statusFor(4, stages, afterStage1))
        assertFalse(StageRules.isChapterCompleted(chapters[0], afterStage1))

        // Completing all 4 stages of Chapter 1 awards Chapter 1 medal and unlocks Stage 5 (Chapter 2 start) only.
        val chapter1Done = chapters[0].stages.associate { it.id to 3 }
        assertTrue(StageRules.isChapterCompleted(chapters[0], chapter1Done))
        assertEquals(1, StageRules.completedChaptersCount(chapter1Done, chapters))
        assertEquals(StageStatus.UNLOCKED, StageRules.statusFor(4, stages, chapter1Done))
        assertEquals(StageStatus.LOCKED, StageRules.statusFor(5, stages, chapter1Done))
        assertEquals(stages[4].id, StageRules.nextPlayableStage(chapter1Done, stages)?.id)
        assertEquals(12, StageRules.totalStars(chapter1Done, stages))
        assertEquals(4, StageRules.completedCount(chapter1Done, stages))
    }

    @Test
    fun checkEvaluationAwardsExpectedStarsAndPassState() {
        val fail = StageRules.evaluateCheck(firstTryCorrect = 1, totalCheckpoints = 4)
        assertFalse(fail.passed)
        assertEquals(0, fail.stars)
        assertEquals(25, fail.percent)

        val oneStar = StageRules.evaluateCheck(firstTryCorrect = 2, totalCheckpoints = 4)
        assertTrue(oneStar.passed)
        assertEquals(1, oneStar.stars)
        assertEquals(50, oneStar.percent)

        val twoStars = StageRules.evaluateCheck(firstTryCorrect = 3, totalCheckpoints = 4)
        assertTrue(twoStars.passed)
        assertEquals(2, twoStars.stars)
        assertEquals(75, twoStars.percent)

        val threeStars = StageRules.evaluateCheck(firstTryCorrect = 4, totalCheckpoints = 4)
        assertTrue(threeStars.passed)
        assertEquals(3, threeStars.stars)
        assertEquals(100, threeStars.percent)
    }
}
