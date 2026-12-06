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
}
