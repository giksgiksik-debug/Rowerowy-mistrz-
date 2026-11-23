package pl.rowerowymistrz.app.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyModuleTest {
    @Test
    fun moduleIdsAreUniqueAndNonBlank() {
        val ids = StudyModule.entries.map { it.id }

        assertEquals(ids.size, ids.toSet().size)
        assertFalse(ids.any { it.isBlank() })
    }

    @Test
    fun everyModuleHasAUsefulIntroduction() {
        StudyModule.entries.forEach { module ->
            assertFalse(module.title.isBlank())
            assertFalse(module.subtitle.isBlank())
            assertFalse(module.topics.isEmpty())
            assertFalse(module.topics.any { it.title.isBlank() || it.description.isBlank() })
        }
    }

    @Test
    fun practiceTestIsClearlyMarkedAsNonOfficialTraining() {
        val practiceModule = StudyModule.PRACTICE_TEST

        assertEquals("TEST TRENINGOWY • 25 PYTAŃ • 35 MIN", practiceModule.status)
        assertTrue(practiceModule.topics.last().description.contains("oficjalny"))
    }
}
