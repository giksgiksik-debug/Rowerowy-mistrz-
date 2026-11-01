package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadSignLearningCatalogTest {
    @Test
    fun starterCatalogContainsReviewedSignRecordsAndLessons() {
        val catalog = RoadSignLearningCatalog.catalog
        assertTrue(catalog.signs.size >= 40)
        assertEquals(2, catalog.lessons.size)
        assertTrue(catalog.questions.size >= 10)
        assertTrue(catalog.signs.all { it.reviewStatus == ContentReviewStatus.LEGAL_TEXT_REVIEWED })
        assertTrue(catalog.signs.all { it.sourceIds.isNotEmpty() && it.legalReference.isNotBlank() })
    }

    @Test
    fun everyQuestionAndLessonReferenceResolves() {
        val catalog = RoadSignLearningCatalog.catalog
        val signIds = catalog.signs.map { it.id }.toSet()
        catalog.lessons.flatMap { it.sections }.forEach { section ->
            assertTrue(signIds.containsAll(section.relatedSignIds))
        }
        catalog.questions.forEach { question ->
            assertTrue(signIds.containsAll(question.relatedSignIds))
        }
    }

    @Test
    fun importantCyclingSignsArePresent() {
        listOf("B-9", "B-20", "C-13", "C-13a", "D-6a", "G-3", "G-4", "R-1", "R-4e")
            .forEach { code ->
                assertNotNull(RowerowyMistrzSignLookup.byCode(code))
            }
    }

    @Test
    fun importedSvgArtworkIsMappedOnlyWhenItsVariantIsConfirmed() {
        val signs = RoadSignLearningCatalog.catalog.signs
        assertEquals(54, signs.count { it.imageAssetKey != null })
        assertNotNull(signs.first { it.code == "C-13 + C-16 (uklad poziomy)" }.imageAssetKey)
        assertTrue(signs.first { it.code == "C-13 + C-16 (uklad pionowy)" }.imageAssetKey == null)
    }

    @Test
    fun repealedR2IsNotIncluded() {
        assertTrue(RowerowyMistrzSignLookup.byCode("R-2") == null)
    }
}

private object RowerowyMistrzSignLookup {
    fun byCode(code: String): RoadSign? = RoadSignLearningCatalog.signs.firstOrNull { it.code == code }
}
