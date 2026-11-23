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
        assertEquals(18, catalog.lessons.size)
        assertTrue(catalog.questions.size >= 10)
        assertTrue(catalog.signs.all { it.reviewStatus == ContentReviewStatus.LEGAL_TEXT_REVIEWED })
        assertTrue(catalog.signs.all { it.sourceIds.isNotEmpty() && it.legalReference.isNotBlank() })
    }


    @Test
    fun thematicCurriculumHasEighteenStructuredLessons() {
        val lessons = RoadSignLearningCatalog.catalog.lessons
        assertEquals((1..18).toList(), lessons.map { it.order }.sorted())
        assertTrue(lessons.all { it.sections.size >= 3 })
        assertEquals(lessons.size, lessons.map { it.id }.distinct().size)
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
        listOf("B-9", "B-20", "C-13", "C-13a", "D-6a", "G-1a", "G-1b", "G-1c", "G-3", "G-4", "P-10", "P-11", "P-13", "P-14", "P-23", "S-1", "S-2", "S-6", "R-1", "R-4e")
            .forEach { code ->
                assertNotNull(RowerowyMistrzSignLookup.byCode(code))
            }
    }

    @Test
    fun importedSvgArtworkIsMappedOnlyWhenItsVariantIsConfirmed() {
        val signs = RoadSignLearningCatalog.catalog.signs
        assertEquals(170, signs.count { it.imageAssetKey != null })
        assertEquals(
            setOf(
                "road_signs/source/mandatory/pl_road_sign_c_13_16.svg",
                "road_signs/source/mandatory/pl_road_sign_c_13_16b.svg"
            ),
            signs.filter { it.code.startsWith("C-13 + C-16") }
                .mapNotNull { it.imageAssetKey }.toSet()
        )
        assertTrue(
            signs.filter { it.imageAssetKey != null }
                .all { it.imageAssetKey!!.startsWith("road_signs/") && it.imageAssetKey.endsWith(".svg") }
        )
    }


    @Test
    fun everyCatalogSignHasAtLeastOneRecognitionQuestion() {
        val catalog = RoadSignLearningCatalog.catalog
        val coveredSignIds = catalog.questions.flatMap { it.relatedSignIds }.toSet()

        assertEquals(
            catalog.signs.map { it.id }.toSet(),
            coveredSignIds
        )
    }

    @Test
    fun everyGeneratedSignQuestionHasThreeDistinctOptionsAndOneCorrectAnswer() {
        val catalog = RoadSignLearningCatalog.catalog
        val signIds = catalog.signs.map { it.id }.toSet()
        val coverageQuestions = catalog.questions.filter { it.id.startsWith("q.sign.coverage.") }

        assertTrue(coverageQuestions.isNotEmpty())
        coverageQuestions.forEach { question ->
            assertEquals(3, question.options.size)
            assertEquals(3, question.options.map { it.textPl }.distinct().size)
            assertEquals(1, question.correctOptionIds.size)
            assertTrue(signIds.containsAll(question.relatedSignIds))
        }
    }

    @Test
    fun repealedR2IsNotIncluded() {
        assertTrue(RowerowyMistrzSignLookup.byCode("R-2") == null)
    }
}

private object RowerowyMistrzSignLookup {
    fun byCode(code: String): RoadSign? = RoadSignLearningCatalog.signs.firstOrNull { it.code == code }
}
