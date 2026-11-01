package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EducationModelsTest {
    private val source = ContentSource(
        id = "source-test",
        title = "Źródło testowe",
        publisher = "Instytucja testowa",
        url = "https://example.gov.pl/test",
        checkedAt = "2026-11-01"
    )

    private val lesson = Lesson(
        id = "lesson-signs-intro",
        area = LearningArea.ROAD_SIGNS,
        titlePl = "Wprowadzenie do znaków",
        summaryPl = "Przykładowa lekcja testowa",
        order = 0,
        sections = listOf(
            LessonSection(
                id = "lesson-signs-intro-section-1",
                headingPl = "Sekcja testowa",
                bodyPl = "Treść testowa"
            )
        )
    )

    @Test
    fun emptyCatalogIsValidUntilReviewedContentIsAdded() {
        assertEquals(0, EducationCatalog.EMPTY.lessons.size)
    }

    @Test
    fun catalogAcceptsStableIdsAndResolvedReferences() {
        val sign = RoadSign(
            id = "sign-test-001",
            code = "TEST-001",
            namePl = "Znak testowy",
            category = RoadSignCategory.INFORMATION,
            explanationPl = "Opis testowy",
            sourceIds = setOf(source.id)
        )
        val rule = RoadRule(
            id = "rule-test-001",
            titlePl = "Reguła testowa",
            explanationPl = "Wyjaśnienie testowe",
            classification = RuleClassification.LEARNING_GUIDANCE,
            sourceIds = setOf(source.id)
        )
        val question = TrainingQuestion(
            id = "question-test-001",
            lessonId = lesson.id,
            type = QuestionType.SINGLE_CHOICE,
            promptPl = "Pytanie testowe?",
            options = listOf(
                AnswerOption("yes", "Tak"),
                AnswerOption("no", "Nie")
            ),
            correctOptionIds = setOf("yes"),
            explanationPl = "Wyjaśnienie odpowiedzi.",
            relatedRuleIds = setOf(rule.id),
            relatedSignIds = setOf(sign.id)
        )

        val catalog = EducationCatalog(
            sources = listOf(source),
            signs = listOf(sign),
            rules = listOf(rule),
            lessons = listOf(
                lesson.copy(
                    sections = listOf(
                        lesson.sections.single().copy(
                            relatedRuleIds = setOf(rule.id),
                            relatedSignIds = setOf(sign.id)
                        )
                    )
                )
            ),
            questions = listOf(question)
        )

        assertEquals(1, catalog.questions.size)
    }

    @Test
    fun catalogRejectsDuplicateStableIds() {
        assertThrows(IllegalArgumentException::class.java) {
            EducationCatalog(sources = listOf(source, source))
        }
    }

    @Test
    fun catalogRejectsUnknownSourceReferences() {
        val invalidSign = RoadSign(
            id = "sign-with-missing-source",
            code = "TEST-002",
            namePl = "Znak bez źródła",
            category = RoadSignCategory.WARNING,
            explanationPl = "Opis testowy",
            sourceIds = setOf("missing-source")
        )

        assertThrows(IllegalArgumentException::class.java) {
            EducationCatalog(signs = listOf(invalidSign))
        }
    }

    @Test
    fun singleChoiceQuestionRequiresExactlyOneCorrectOption() {
        assertThrows(IllegalArgumentException::class.java) {
            TrainingQuestion(
                id = "question-invalid",
                lessonId = lesson.id,
                type = QuestionType.SINGLE_CHOICE,
                promptPl = "Pytanie?",
                options = listOf(AnswerOption("a", "A"), AnswerOption("b", "B")),
                correctOptionIds = setOf("a", "b"),
                explanationPl = "Wyjaśnienie."
            )
        }
    }
}
