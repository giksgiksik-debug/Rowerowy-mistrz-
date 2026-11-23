package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadSignLearningCatalogTest {
    @Test
    fun starterCatalogContainsReviewedSignRecordsAndLessons() {
        val catalog = RoadSignLearningCatalog.catalog
        assertEquals(228, catalog.signs.size)
        assertEquals(18, catalog.lessons.size)
        assertTrue(catalog.questions.size >= 10)
        assertTrue(catalog.signs.all { it.reviewStatus == ContentReviewStatus.DRAFT })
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
        assertEquals(171, signs.count { it.imageAssetKey != null })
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
    fun gliwiceSchoolSignScopeIsCoveredExceptTwoObsoleteRouteCodes() {
        val requiredCodes = """
            A-1 A-2 A-3 A-4 A-5 A-6a A-6b A-6c A-6d A-7 A-8 A-9 A-10 A-11 A-11a A-12a A-12b A-13 A-14 A-15 A-16 A-17 A-18a A-18b A-20 A-21 A-22 A-23 A-24 A-25 A-27 A-28 A-29 A-30 A-31 A-32 A-34
            B-1 B-2 B-9 B-10 B-20 B-21 B-22 B-23 B-24 B-29 B-30 B-31 B-35 B-36 B-37 B-38 B-40 B-42
            C-1 C-2 C-3 C-4 C-5 C-6 C-7 C-8 C-9 C-10 C-11 C-12 C-13 C-13a C-16 C-16a
            D-1 D-2 D-3 D-4a D-4b D-5 D-6 D-6a D-6b D-7 D-9 D-11 D-12 D-13 D-14 D-15 D-16 D-17 D-19 D-20 D-21a D-22 D-24 D-25 D-26a D-26c D-26d D-27 D-28 D-29 D-30 D-31 D-32 D-33 D-34 D-37 D-40 D-41 D-42 D-43 D-46 D-47 D-48
            E-1 E-1a E-2a E-2b E-3 E-4 E-5 E-6b E-7 E-8 E-9 E-10 E-11 E-12a E-13 E-14 E-15a E-17a E-18a E-21 E-22a E-22b E-22c
            F-1 F-2 F-3 F-4 F-6 F-7 F-8 F-9 F-10 F-11 F-15 F-16 F-18 F-19
            G-1a G-1b G-1c G-1d G-1e G-1f G-2 G-3 G-4
            P-1 P-2 P-3 P-4 P-5 P-6 P-7a P-7b P-8a P-8b P-8c P-9 P-10 P-11 P-12 P-13 P-14 P-15 P-16 P-17 P-21 P-22 P-23 P-24 P-25
            R-1 R-1a R-1b R-2 R-2a R-3
            T-1 T-2 T-3 T-4 T-5 T-6a T-7 T-10 T-13 T-14 T-15 T-16 T-17 T-18 T-19 T-20 T-21 T-22 T-25a T-25b T-25c T-27 T-29
        """.trimIndent().split(Regex("\\s+")).toSet()
        val activeCodes = RoadSignLearningCatalog.catalog.signs.map { it.code }.toSet()

        assertEquals(setOf("R-2", "R-2a"), requiredCodes - activeCodes)
    }

    @Test
    fun repealedR2IsNotIncluded() {
        assertTrue(RowerowyMistrzSignLookup.byCode("R-2") == null)
    }
}

private object RowerowyMistrzSignLookup {
    fun byCode(code: String): RoadSign? = RoadSignLearningCatalog.signs.firstOrNull { it.code == code }
}
