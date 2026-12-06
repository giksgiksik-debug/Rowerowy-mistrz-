package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.assertEquals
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
        }
    }
}
