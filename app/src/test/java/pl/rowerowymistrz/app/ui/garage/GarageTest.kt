package pl.rowerowymistrz.app.ui.garage

import org.junit.Assert.*
import org.junit.Test
import pl.rowerowymistrz.app.domain.education.GameCourseCatalog
import pl.rowerowymistrz.app.domain.progress.*
import pl.rowerowymistrz.app.domain.progress.Part.*

class GarageTest {
    private val stages = GameCourseCatalog.allStages

    @Test fun everyStageAndChapterRewardsExactlyOnce() {
        val repo = InMemoryLearningProgressRepository()
        val seen = mutableSetOf<Part>()
        for (stage in stages) {
            repo.recordStageResult(stage.id, 0)
            assertEquals(seen, Garage(repo.progress.value).unlocked.toSet())
            repo.recordStageResult(stage.id, 1)
            val earned = Garage(repo.progress.value).unlocked.toSet()
            assertTrue((earned - seen).any { it.stage == stage.id })
            seen.addAll(earned)
            repo.recordStageResult(stage.id, 3)
            assertEquals(seen, Garage(repo.progress.value).unlocked.toSet())
        }
        assertEquals(Part.entries.toSet(), seen)
        assertEquals((1..6).toSet(), seen.map { it.chapter }.filter { it > 0 }.toSet())
    }

    @Test fun oldProgressPartialChapterAndReset() {
        val old = LearningProgressCodec.decode("ROWEROWY_PROGRESS_V1\nschema=1\n" +
            "scenarios=passed\nstages=stage.1.warnings|1,stage.1.crossings|2,stage.1.boss_intersections|3\n")
        val repo = InMemoryLearningProgressRepository(old)
        assertEquals(setOf(CITY, CLASSIC, SOFT), Garage(old).unlocked.toSet())
        repo.equip(MTB)
        assertEquals(old, repo.progress.value)
        repo.recordStageResult("stage.1.priority", 1)
        repo.equip(CORAL)
        val restored = LearningProgressCodec.decode(LearningProgressCodec.encode(repo.progress.value))
        assertEquals(CORAL, Garage(restored).bike[Slot.PAINT])
        assertEquals(setOf("passed"), restored.completedScenarioIds)
        assertFalse(MTB in Garage(restored.copy(bikeParts = setOf("MTB", "unknown"))).bike.values)
        repo.resetProgress()
        assertEquals(LearningProgress.EMPTY, repo.progress.value)
        assertTrue(Garage(repo.progress.value).bike.isEmpty())
    }
}
