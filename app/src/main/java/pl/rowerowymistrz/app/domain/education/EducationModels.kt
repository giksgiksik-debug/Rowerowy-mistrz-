package pl.rowerowymistrz.app.domain.education

/**
 * Domain-only educational content models.
 *
 * IDs are stable, language-independent keys. Never use translated titles as IDs.
 * Legal facts must reference a source whose URL and checked date are recorded.
 */
enum class LearningArea {
    ROAD_SIGNS,
    INTERSECTIONS,
    ROAD_SAFETY
}

enum class RuleClassification {
    LEGAL_REQUIREMENT,
    SAFETY_RECOMMENDATION,
    LEARNING_GUIDANCE
}

enum class RoadSignCategory(val labelPl: String) {
    WARNING("Ostrzegawcze (A)"),
    PROHIBITION("Zakazu (B)"),
    ORDER("Nakazu (C)"),
    INFORMATION("Informacyjne (D)"),
    DIRECTION("Kierunku (E)"),
    SUPPLEMENTARY("Uzupełniające i tabliczki (F, T)"),
    RAILWAY_CROSSING("Przed przejazdami (G)"),
    BICYCLE_ROUTE("Szlaki rowerowe (R)"),
    TRAM_SPECIAL("Tramwajowe (AT, BT)"),
    MILITARY_SPECIAL("Wojskowe (W)")
}

enum class SignLearningPriority {
    CORE,
    EXTENDED,
    SPECIALIST
}

enum class ContentReviewStatus {
    DRAFT,
    LEGAL_TEXT_REVIEWED,
    READY
}

enum class QuestionType {
    SINGLE_CHOICE,
    MULTIPLE_CHOICE
}

enum class AuxiliaryElementKind(val labelPl: String) {
    TRAFFIC_SIGNAL("Sygnalizator świetlny"),
    ROAD_MARKING("Znak poziomy")
}

data class ContentSource(
    val id: String,
    val title: String,
    val publisher: String,
    val url: String,
    /** ISO-8601 calendar date, for example 2026-11-01. */
    val checkedAt: String
) {
    init {
        require(id.isNotBlank()) { "Source ID must not be blank" }
        require(title.isNotBlank()) { "Source title must not be blank" }
        require(publisher.isNotBlank()) { "Source publisher must not be blank" }
        require(url.startsWith("https://")) { "Source URL must use HTTPS" }
        require(checkedAt.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
            "Source checkedAt must use ISO-8601 yyyy-MM-dd format"
        }
    }
}

data class RoadSign(
    val id: String,
    val code: String,
    val namePl: String,
    val category: RoadSignCategory,
    val explanationPl: String,
    val sourceIds: Set<String>,
    val priority: SignLearningPriority = SignLearningPriority.EXTENDED,
    val cyclistActionPl: String = "Zachowaj ostrożność i zastosuj się do znaku.",
    val commonMistakePl: String = "Nie zakładaj, że znak dotyczy tylko samochodów.",
    val legalReference: String = "",
    val reviewStatus: ContentReviewStatus = ContentReviewStatus.DRAFT,
    /** Optional drawable/asset key; this is not a filesystem path. */
    val imageAssetKey: String? = null
) {
    init {
        require(id.isNotBlank() && code.isNotBlank())
        require(namePl.isNotBlank() && explanationPl.isNotBlank())
        require(sourceIds.isNotEmpty()) { "A road sign must cite at least one source" }
    }
}

/**
 * Traffic lights (S) and road markings (P) kept separate from vertical road signs (A-G, R, T)
 * in accordance with Polish road-sign classification.
 */
data class AuxiliaryTrafficElement(
    val id: String,
    val code: String,
    val namePl: String,
    val kind: AuxiliaryElementKind,
    val explanationPl: String,
    val cyclistActionPl: String,
    val legalReference: String,
    val sourceIds: Set<String>,
    val imageAssetKey: String? = null
) {
    init {
        require(id.isNotBlank() && code.isNotBlank())
        require(namePl.isNotBlank() && explanationPl.isNotBlank() && cyclistActionPl.isNotBlank())
        require(sourceIds.isNotEmpty()) { "An auxiliary element must cite at least one source" }
    }
}

data class RoadRule(
    val id: String,
    val titlePl: String,
    val explanationPl: String,
    val classification: RuleClassification,
    val sourceIds: Set<String>,
    val legalReference: String = ""
) {
    init {
        require(id.isNotBlank())
        require(titlePl.isNotBlank() && explanationPl.isNotBlank())
        require(sourceIds.isNotEmpty()) { "A road rule must cite at least one source" }
    }
}

data class LessonSection(
    val id: String,
    val headingPl: String,
    val bodyPl: String,
    val relatedRuleIds: Set<String> = emptySet(),
    val relatedSignIds: Set<String> = emptySet()
) {
    init {
        require(id.isNotBlank())
        require(headingPl.isNotBlank() && bodyPl.isNotBlank())
    }
}

data class Lesson(
    val id: String,
    val area: LearningArea,
    val titlePl: String,
    val summaryPl: String,
    val order: Int,
    val sections: List<LessonSection>
) {
    init {
        require(id.isNotBlank())
        require(titlePl.isNotBlank() && summaryPl.isNotBlank())
        require(order >= 0)
        require(sections.isNotEmpty()) { "A lesson must contain at least one section" }
        require(sections.map { it.id }.distinct().size == sections.size) {
            "Lesson section IDs must be unique within a lesson"
        }
    }
}

data class AnswerOption(
    val id: String,
    val textPl: String
) {
    init {
        require(id.isNotBlank() && textPl.isNotBlank())
    }
}

data class TrainingQuestion(
    val id: String,
    val lessonId: String,
    val type: QuestionType,
    val promptPl: String,
    val options: List<AnswerOption>,
    val correctOptionIds: Set<String>,
    val explanationPl: String,
    val relatedRuleIds: Set<String> = emptySet(),
    val relatedSignIds: Set<String> = emptySet(),
    /** Optional sign ID whose SVG can be shown in the question card without revealing the answer. */
    val displaySignId: String? = null
) {
    init {
        require(id.isNotBlank() && lessonId.isNotBlank())
        require(promptPl.isNotBlank() && explanationPl.isNotBlank())
        require(options.size >= 2) { "A question must have at least two options" }
        require(options.map { it.id }.distinct().size == options.size) {
            "Answer option IDs must be unique within a question"
        }
        val optionIds = options.map { it.id }.toSet()
        require(correctOptionIds.isNotEmpty() && optionIds.containsAll(correctOptionIds)) {
            "Correct answers must reference existing options"
        }
        when (type) {
            QuestionType.SINGLE_CHOICE -> require(correctOptionIds.size == 1) {
                "A single-choice question must have exactly one correct answer"
            }
            QuestionType.MULTIPLE_CHOICE -> require(correctOptionIds.size >= 2) {
                "A multiple-choice question must have at least two correct answers"
            }
        }
    }
}

/**
 * Validated in-memory catalog. It contains no sample/legal claims by default:
 * verified content is added only after editorial and source review.
 */
data class EducationCatalog(
    val sources: List<ContentSource> = emptyList(),
    val signs: List<RoadSign> = emptyList(),
    val rules: List<RoadRule> = emptyList(),
    val lessons: List<Lesson> = emptyList(),
    val questions: List<TrainingQuestion> = emptyList(),
    val auxiliaryElements: List<AuxiliaryTrafficElement> = emptyList()
) {
    init {
        requireUniqueIds("source", sources.map { it.id })
        requireUniqueIds("sign", signs.map { it.id })
        requireUniqueIds("rule", rules.map { it.id })
        requireUniqueIds("lesson", lessons.map { it.id })
        requireUniqueIds("question", questions.map { it.id })
        requireUniqueIds("auxiliaryElement", auxiliaryElements.map { it.id })

        val sourceIds = sources.map { it.id }.toSet()
        val signIds = signs.map { it.id }.toSet()
        val ruleIds = rules.map { it.id }.toSet()
        val lessonIds = lessons.map { it.id }.toSet()

        signs.forEach { sign ->
            require(sourceIds.containsAll(sign.sourceIds)) {
                "Road sign ${sign.id} references an unknown source"
            }
        }
        auxiliaryElements.forEach { element ->
            require(sourceIds.containsAll(element.sourceIds)) {
                "Auxiliary element ${element.id} references an unknown source"
            }
        }
        rules.forEach { rule ->
            require(sourceIds.containsAll(rule.sourceIds)) {
                "Road rule ${rule.id} references an unknown source"
            }
        }
        lessons.forEach { lesson ->
            lesson.sections.forEach { section ->
                require(ruleIds.containsAll(section.relatedRuleIds)) {
                    "Lesson section ${section.id} references an unknown rule"
                }
                require(signIds.containsAll(section.relatedSignIds)) {
                    "Lesson section ${section.id} references an unknown sign"
                }
            }
        }
        questions.forEach { question ->
            require(question.lessonId in lessonIds) {
                "Question ${question.id} references an unknown lesson"
            }
            require(ruleIds.containsAll(question.relatedRuleIds)) {
                "Question ${question.id} references an unknown rule"
            }
            require(signIds.containsAll(question.relatedSignIds)) {
                "Question ${question.id} references an unknown sign"
            }
            if (question.displaySignId != null) {
                require(question.displaySignId in signIds) {
                    "Question ${question.id} references unknown displaySignId ${question.displaySignId}"
                }
            }
        }
    }

    private fun requireUniqueIds(kind: String, ids: List<String>) {
        require(ids.all { it.isNotBlank() }) { "${kind.replaceFirstChar { it.uppercase() }} IDs must not be blank" }
        require(ids.distinct().size == ids.size) { "${kind.replaceFirstChar { it.uppercase() }} IDs must be unique" }
    }

    companion object {
        val EMPTY = EducationCatalog()
    }
}
