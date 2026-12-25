package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameCourseTest {
    @Test
    fun pilotStagesHaveUniqueIdsAndValidCatalogReferences() {
        val stages = GameCourseCatalog.pilotStages
        assertEquals(4, stages.size)
        assertEquals(stages.size, stages.map { it.id }.toSet().size)

        val allStepIds = stages.flatMap { it.steps }.map { it.id }
        assertEquals(allStepIds.size, allStepIds.toSet().size)

        val scenarioIds = IntersectionCatalog.scenarios.map { it.id }.toSet()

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
                    }
                }
            }
        }
    }

    @Test
    fun stagesUnlockStrictlyInSequentialOrder() {
        val stages = GameCourseCatalog.pilotStages

        // Initially only stage 1 is unlocked.
        assertEquals(StageStatus.UNLOCKED, StageRules.statusFor(0, stages, emptyMap()))
        assertEquals(StageStatus.LOCKED, StageRules.statusFor(1, stages, emptyMap()))
        assertEquals(StageStatus.LOCKED, StageRules.statusFor(2, stages, emptyMap()))
        assertEquals(StageStatus.LOCKED, StageRules.statusFor(3, stages, emptyMap()))

        // Zero stars does NOT unlock stage 2.
        val zeroStars = mapOf(stages[0].id to 0)
        assertEquals(StageStatus.UNLOCKED, StageRules.statusFor(0, stages, zeroStars))
        assertEquals(StageStatus.LOCKED, StageRules.statusFor(1, stages, zeroStars))

        // Completing stage 1 unlocks stage 2 only (3 and 4 remain locked).
        val afterStage1 = mapOf(stages[0].id to 2)
        assertEquals(StageStatus.COMPLETED, StageRules.statusFor(0, stages, afterStage1))
        assertEquals(StageStatus.UNLOCKED, StageRules.statusFor(1, stages, afterStage1))
        assertEquals(StageStatus.LOCKED, StageRules.statusFor(2, stages, afterStage1))
        assertEquals(StageStatus.LOCKED, StageRules.statusFor(3, stages, afterStage1))
        assertEquals(stages[1].id, StageRules.nextPlayableStage(afterStage1, stages)?.id)

        // Completing stage 1 and 2 unlocks stage 3 only.
        val afterStage2 = mapOf(stages[0].id to 3, stages[1].id to 1)
        assertEquals(StageStatus.UNLOCKED, StageRules.statusFor(2, stages, afterStage2))
        assertEquals(StageStatus.LOCKED, StageRules.statusFor(3, stages, afterStage2))
        assertEquals(4, StageRules.totalStars(afterStage2, stages))
        assertEquals(2, StageRules.completedCount(afterStage2, stages))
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
