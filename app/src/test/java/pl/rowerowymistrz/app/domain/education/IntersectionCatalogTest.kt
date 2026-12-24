package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IntersectionCatalogTest {
    @Test
    fun allIntersectionScenariosAreUniqueAndValid() {
        val scenarios = IntersectionCatalog.scenarios
        assertTrue(scenarios.size >= 8)

        val ids = scenarios.map { it.id }
        assertEquals(ids.size, ids.toSet().size)

        val validSourceIds = RoadSignLearningCatalog.sources.map { it.id }.toSet()
        scenarios.forEach { scenario ->
            assertTrue("Scenario ${scenario.id} must cite known sources", validSourceIds.containsAll(scenario.sourceIds))
            assertTrue(
                "Scenario ${scenario.id} must have a user cyclist participant",
                scenario.diagram.participants.any { it.isUserCyclist }
            )
            assertTrue("Scenario ${scenario.id} needs step-by-step reasoning", scenario.stepByStepPl.size >= 2)
            val participantIds = scenario.diagram.participants.map { it.id }.toSet()
            assertTrue("Scenario ${scenario.id} needs movementPhases", scenario.diagram.movementPhases.isNotEmpty())
            scenario.diagram.movementPhases.flatten().forEach { pid ->
                assertTrue("Unknown participant $pid in movementPhases of ${scenario.id}", pid in participantIds)
            }
            scenario.diagram.signs.forEach { sign ->
                sign.code.split(" + ").forEach { part ->
                    assertNotNull(
                        "Missing SVG asset for diagram sign $part in ${scenario.id}",
                        RoadSignSvgAssets.pathFor(part.trim())
                    )
                }
            }
            assertTrue("Scenario ${scenario.id} needs interactiveSteps", scenario.interactiveSteps.isNotEmpty())
            assertTrue("Scenario ${scenario.id} needs mapActions", scenario.mapActions.size >= 2)
        }
    }

    @Test
    fun interactiveMapEngineEvaluatesSingleAndMultiStepScenarios() {
        val stopScenario = IntersectionCatalog.scenarios.first { it.id == "intersection.stop_b20" }
        val prematureGo = InteractiveMapEngine.evaluateAction(stopScenario, 0, "go_cyclist")
        assertTrue(!prematureGo.isCorrect && !prematureGo.completedScenario)

        val step1 = InteractiveMapEngine.evaluateAction(stopScenario, 0, "stop_at_line")
        assertTrue(step1.isCorrect && step1.animateStopAtLine && !step1.completedScenario)
        assertEquals(1, step1.nextStepIndex)

        val step2 = InteractiveMapEngine.evaluateAction(stopScenario, step1.nextStepIndex, "go_cyclist")
        assertTrue(step2.isCorrect && step2.completedScenario && step2.animateFullPassage)
    }

    @Test
    fun turnOrderGameEngineHandlesThreeParticipantsAndStopPrerequisite() {
        val equalThree = IntersectionCatalog.scenarios.first { it.id == "intersection.equal_three_vehicles" }
        assertTrue(!TurnOrderGameEngine.requiresStopBeforeMoving(equalThree))
        assertEquals(3, TurnOrderGameEngine.totalPhases(equalThree))

        val wrongFirst = TurnOrderGameEngine.evaluateParticipantPick(equalThree, false, 0, "you")
        assertTrue(!wrongFirst.isCorrect && !wrongFirst.completedScenario)
        assertEquals(0, wrongFirst.nextClearedPhaseCount)

        val step1 = TurnOrderGameEngine.evaluateParticipantPick(equalThree, false, 0, "car_east")
        assertTrue(step1.isCorrect && !step1.completedScenario && step1.nextClearedPhaseCount == 1)
        assertEquals(0, step1.animatedPhaseIndex)

        val wrongSecond = TurnOrderGameEngine.evaluateParticipantPick(equalThree, false, 1, "car_west")
        assertTrue(!wrongSecond.isCorrect && wrongSecond.nextClearedPhaseCount == 1)

        val step2 = TurnOrderGameEngine.evaluateParticipantPick(equalThree, false, 1, "you")
        assertTrue(step2.isCorrect && !step2.completedScenario && step2.nextClearedPhaseCount == 2)

        val step3 = TurnOrderGameEngine.evaluateParticipantPick(equalThree, false, 2, "car_west")
        assertTrue(step3.isCorrect && step3.completedScenario && step3.nextClearedPhaseCount == 3)

        val stopS2 = IntersectionCatalog.scenarios.first { it.id == "intersection.traffic_lights_s2" }
        assertTrue(TurnOrderGameEngine.requiresStopBeforeMoving(stopS2))
        val skipStop = TurnOrderGameEngine.evaluateParticipantPick(stopS2, false, 0, "ped")
        assertTrue(!skipStop.isCorrect && !skipStop.stopCompleted)
        val doStop = TurnOrderGameEngine.evaluateStop(stopS2, false)
        assertTrue(doStop.isCorrect && doStop.stopCompleted)
        val yieldPed = TurnOrderGameEngine.evaluateParticipantPick(stopS2, true, 0, "ped")
        assertTrue(yieldPed.isCorrect && !yieldPed.completedScenario)
        val goYou = TurnOrderGameEngine.evaluateParticipantPick(stopS2, true, 1, "you")
        assertTrue(goYou.isCorrect && goYou.completedScenario)
    }
}
