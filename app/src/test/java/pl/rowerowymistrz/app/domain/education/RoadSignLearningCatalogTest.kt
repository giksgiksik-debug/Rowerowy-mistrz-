package pl.rowerowymistrz.app.domain.education

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadSignLearningCatalogTest {
    @Test
    fun catalogContainsExpandedSignRecordsLessonsRulesAndQuestions() {
        val catalog = RoadSignLearningCatalog.catalog
        assertTrue(catalog.signs.size >= 90)
        assertTrue(catalog.lessons.size >= 5)
        assertTrue(catalog.questions.size >= 23)
        assertTrue(catalog.rules.size >= 6)
        assertTrue(catalog.auxiliaryElements.size >= 7)
        assertTrue(catalog.signs.all { it.reviewStatus == ContentReviewStatus.LEGAL_TEXT_REVIEWED })
        assertTrue(catalog.signs.all { it.sourceIds.isNotEmpty() && it.legalReference.isNotBlank() })
    }

    @Test
    fun everyQuestionRuleAndLessonReferenceResolves() {
        val catalog = RoadSignLearningCatalog.catalog
        val signIds = catalog.signs.map { it.id }.toSet()
        val ruleIds = catalog.rules.map { it.id }.toSet()
        catalog.lessons.flatMap { it.sections }.forEach { section ->
            assertTrue(signIds.containsAll(section.relatedSignIds))
            assertTrue(ruleIds.containsAll(section.relatedRuleIds))
        }
        catalog.questions.forEach { question ->
            assertTrue(signIds.containsAll(question.relatedSignIds))
            assertTrue(ruleIds.containsAll(question.relatedRuleIds))
            if (question.displaySignId != null) {
                assertTrue(question.displaySignId in signIds)
            }
        }
    }

    @Test
    fun importantCyclingSignsArePresent() {
        listOf(
            "A-5", "A-7", "B-9", "B-20", "C-1", "C-12", "C-13", "C-13a",
            "D-1", "D-6", "D-6a", "D-40", "D-47", "G-1a", "G-3", "G-4",
            "R-1", "R-4e", "T-6a", "T-22"
        ).forEach { code ->
            assertNotNull("Missing sign $code", RowerowyMistrzSignLookup.byCode(code))
        }
    }

    @Test
    fun compoundC13C16VariantsMapToVerifiedHorizontalAndVerticalSvgs() {
        val horizontal = RowerowyMistrzSignLookup.byCode("C-13 + C-16 (układ poziomy)")
        val verticalBikeLeft = RowerowyMistrzSignLookup.byCode("C-13 + C-16 (układ pionowy)")
        val verticalPedLeft = RowerowyMistrzSignLookup.byCode("C-13 + C-16 (układ pionowy — piesi po lewej)")

        assertNotNull(horizontal)
        assertNotNull(verticalBikeLeft)
        assertNotNull(verticalPedLeft)

        assertEquals("road_signs/source/mandatory/pl_road_sign_c_13_16.svg", horizontal?.imageAssetKey)
        assertEquals("road_signs/source/mandatory/pl_road_sign_c_13_16a.svg", verticalBikeLeft?.imageAssetKey)
        assertEquals("road_signs/source/mandatory/pl_road_sign_c_13_16b.svg", verticalPedLeft?.imageAssetKey)
    }

    @Test
    fun everySignAndAuxiliaryAssetKeyPointsToExistingSvgFile() {
        val catalog = RoadSignLearningCatalog.catalog
        assertEquals(catalog.signs.size, catalog.signs.count { it.imageAssetKey != null })
        assertEquals(catalog.auxiliaryElements.size, catalog.auxiliaryElements.count { it.imageAssetKey != null })

        val allKeys = catalog.signs.mapNotNull { it.imageAssetKey } +
            catalog.auxiliaryElements.mapNotNull { it.imageAssetKey }

        allKeys.forEach { key ->
            assertTrue("Expected SVG path for $key", key.startsWith("road_signs/") && key.endsWith(".svg"))
            val directFile = File("src/main/assets/$key")
            val repoRootFile = File("app/src/main/assets/$key")
            assertTrue("Missing asset file on disk: $key", directFile.isFile || repoRootFile.isFile)
        }
    }

    @Test
    fun repealedR2IsNotIncluded() {
        assertNull(RowerowyMistrzSignLookup.byCode("R-2"))
    }

    @Test
    fun signalsAndMarkingsStaySeparateFromVerticalSigns() {
        val signCodes = RoadSignLearningCatalog.signs.map { it.code }.toSet()
        RoadSignLearningCatalog.auxiliaryElements.forEach { element ->
            assertTrue("${element.code} must not be mixed into vertical signs", element.code !in signCodes)
        }
    }

    @Test
    fun noOrphanedSvgFilesRemainInAssets() {
        val catalog = RoadSignLearningCatalog.catalog
        val referencedKeys = (catalog.signs.mapNotNull { it.imageAssetKey } +
            catalog.auxiliaryElements.mapNotNull { it.imageAssetKey }).toSet()

        val assetsDir = File("src/main/assets").takeIf { it.isDirectory }
            ?: File("app/src/main/assets")
        val roadSignsDir = File(assetsDir, "road_signs")
        assertTrue("road_signs asset directory must exist", roadSignsDir.isDirectory)

        val actualKeys = roadSignsDir.walkTopDown()
            .filter { it.isFile }
            .map { file ->
                file.relativeTo(assetsDir).path.replace(File.separatorChar, '/')
            }
            .toSet()

        val orphaned = actualKeys - referencedKeys
        assertEquals("Unexpected unreferenced assets in road_signs: $orphaned", emptySet<String>(), orphaned)
    }

    @Test
    fun under16HelmetRuleIsLegalRequirementBackedBy2025Amendment() {
        val catalog = RoadSignLearningCatalog.catalog
        val helmetRule = catalog.rules.firstOrNull { it.id == "pl.rule.helmet_safety_recommendation" }
        assertNotNull(helmetRule)
        assertEquals(RuleClassification.LEGAL_REQUIREMENT, helmetRule?.classification)
        assertTrue("Expected Dz.U. 2025 poz. 1676 source", "pl-traffic-law-helmet-2025-1676" in helmetRule!!.sourceIds)
        assertTrue("Expected Art. 33 PoRD legal reference", helmetRule.legalReference.contains("Art. 33"))
        assertTrue(catalog.questions.any { it.id == "q.safety.helmet" && "pl.rule.helmet_safety_recommendation" in it.relatedRuleIds })
    }
}

private object RowerowyMistrzSignLookup {
    fun byCode(code: String): RoadSign? = RoadSignLearningCatalog.signs.firstOrNull { it.code == code }
}
