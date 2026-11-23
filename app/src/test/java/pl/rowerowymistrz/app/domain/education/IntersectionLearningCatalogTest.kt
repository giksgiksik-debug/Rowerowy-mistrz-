package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntersectionLearningCatalogTest {
    @Test
    fun scenariosHaveUniqueIdsAndValidAnswers() {
        val scenarios = IntersectionLearningCatalog.scenarios

        assertTrue(scenarios.size >= 8)
        assertTrue(scenarios.isNotEmpty())
        assertEquals(scenarios.size, scenarios.map { it.id }.toSet().size)
        scenarios.forEach { scenario ->
            assertFalse(scenario.answers.isEmpty())
            assertEquals(scenario.answers.size, scenario.answers.map { it.id }.toSet().size)
            assertTrue(scenario.answers.any { it.id == scenario.correctAnswerId })
            assertTrue(scenario.sourceUrl.startsWith("https://"))
            assertTrue(scenario.legalReference.isNotBlank())
        }
    }


    @Test
    fun scenarioSignCodesResolveToIllustrationsWhenProvided() {
        IntersectionLearningCatalog.scenarios.flatMap { it.signCodes }.distinct().forEach { code ->
            assertTrue(RoadSignSvgAssets.pathFor(code)?.endsWith(".svg") == true)
        }
        assertTrue(IntersectionLearningCatalog.scenarios.any { it.signCodes.isEmpty() })
    }

    @Test
    fun firstIntersectionSetCoversRightHandRuleLeftTurnAndPedestrianCrossing() {
        val scenarios = IntersectionLearningCatalog.scenarios

        assertTrue(scenarios.any { it.legalReference.contains("art. 25 ust. 1") })
        assertTrue(scenarios.any { it.legalReference.contains("art. 26 ust. 2") })
        assertTrue(scenarios.any { it.id.contains("right-hand-rule") })
        assertTrue(scenarios.any { it.id.contains("left-turn") })
        assertTrue(scenarios.any { it.id.contains("pedestrian-crossing") })
        assertTrue(scenarios.any { it.id.contains("roundabout") })
        assertTrue(scenarios.any { it.id.contains("traffic-light") })
        assertTrue(scenarios.any { it.id.contains("traffic-controller") })
        assertTrue(scenarios.any { it.id.contains("tram-priority") })
        assertTrue(scenarios.any { it.id.contains("emergency-vehicle") })
    }
}
