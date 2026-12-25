package pl.rowerowymistrz.app.domain.education

enum class StageNodeKind {
    LESSON,
    BOSS
}

enum class StageStatus {
    LOCKED,
    UNLOCKED,
    COMPLETED
}

enum class ChapterAccent {
    EMERALD,
    BLUE,
    CORAL,
    VIOLET,
    MAGENTA,
    GOLD
}

data class CourseChapter(
    val id: String,
    val order: Int,
    val titlePl: String,
    val subtitlePl: String,
    val medalTitlePl: String,
    val medalEmoji: String,
    val accentKey: ChapterAccent,
    val stages: List<LearningStage>
)

sealed interface StageStep {
    val id: String
    val isCheckpoint: Boolean

    data class TheoryCard(
        override val id: String,
        val signId: String,
        val headingPl: String,
        val tipPl: String,
        val mistakePl: String
    ) : StageStep {
        override val isCheckpoint: Boolean = false
    }

    data class ChoiceQuestion(
        override val id: String,
        val promptPl: String,
        val options: List<AnswerOption>,
        val correctOptionId: String,
        val explanationPl: String,
        val displaySignId: String? = null,
        override val isCheckpoint: Boolean = false
    ) : StageStep {
        init {
            require(options.size >= 2)
            require(options.any { it.id == correctOptionId })
        }
    }

    data class TrueFalseQuestion(
        override val id: String,
        val promptPl: String,
        val statementIsTrue: Boolean,
        val trueLabelPl: String = "Prawda",
        val falseLabelPl: String = "Fałsz",
        val explanationPl: String,
        val displaySignId: String? = null,
        override val isCheckpoint: Boolean = false
    ) : StageStep

    data class FindSignQuestion(
        override val id: String,
        val promptPl: String,
        val optionSignIds: List<String>,
        val correctSignId: String,
        val explanationPl: String,
        override val isCheckpoint: Boolean = false
    ) : StageStep {
        init {
            require(optionSignIds.size in 2..4)
            require(correctSignId in optionSignIds)
        }
    }

    data class IntersectionChallenge(
        override val id: String,
        val scenarioId: String,
        val promptPl: String,
        override val isCheckpoint: Boolean = true
    ) : StageStep
}

data class LearningStage(
    val id: String,
    val order: Int,
    val titlePl: String,
    val subtitlePl: String,
    val badgeLabelPl: String,
    val estimatedMinutes: Int,
    val kind: StageNodeKind = StageNodeKind.LESSON,
    val steps: List<StageStep>
) {
    val checkpointSteps: List<StageStep>
        get() = steps.filter { it.isCheckpoint }

    val checkpointCount: Int
        get() = checkpointSteps.size
}

data class StageOutcomeSummary(
    val firstTryCorrect: Int,
    val totalCheckpoints: Int,
    val stars: Int,
    val passed: Boolean,
    val percent: Int
)

object StageRules {
    const val MIN_PASS_PERCENT = 50
    const val TWO_STAR_PERCENT = 75
    const val THREE_STAR_PERCENT = 100
    const val POINTS_PER_STAR = 5

    fun statusFor(
        stageIndex: Int,
        stages: List<LearningStage>,
        stageStars: Map<String, Int>
    ): StageStatus {
        val stage = stages.getOrNull(stageIndex) ?: return StageStatus.LOCKED
        val ownStars = stageStars[stage.id] ?: 0
        if (ownStars >= 1) return StageStatus.COMPLETED
        if (stageIndex == 0) return StageStatus.UNLOCKED
        val previous = stages[stageIndex - 1]
        val prevStars = stageStars[previous.id] ?: 0
        return if (prevStars >= 1) StageStatus.UNLOCKED else StageStatus.LOCKED
    }

    fun evaluateCheck(firstTryCorrect: Int, totalCheckpoints: Int): StageOutcomeSummary {
        if (totalCheckpoints <= 0) {
            return StageOutcomeSummary(0, 0, 0, false, 0)
        }
        val clamped = firstTryCorrect.coerceIn(0, totalCheckpoints)
        val percent = (clamped * 100) / totalCheckpoints
        val stars = when {
            percent >= THREE_STAR_PERCENT -> 3
            percent >= TWO_STAR_PERCENT -> 2
            percent >= MIN_PASS_PERCENT -> 1
            else -> 0
        }
        return StageOutcomeSummary(
            firstTryCorrect = clamped,
            totalCheckpoints = totalCheckpoints,
            stars = stars,
            passed = stars >= 1,
            percent = percent
        )
    }

    fun totalStars(
        stageStars: Map<String, Int>,
        stages: List<LearningStage> = GameCourseCatalog.allStages
    ): Int {
        return stages.sumOf { (stageStars[it.id] ?: 0).coerceIn(0, 3) }
    }

    fun completedCount(
        stageStars: Map<String, Int>,
        stages: List<LearningStage> = GameCourseCatalog.allStages
    ): Int {
        return stages.count { (stageStars[it.id] ?: 0) >= 1 }
    }

    fun isChapterCompleted(
        chapter: CourseChapter,
        stageStars: Map<String, Int>
    ): Boolean {
        return chapter.stages.isNotEmpty() && chapter.stages.all { (stageStars[it.id] ?: 0) >= 1 }
    }

    fun completedChaptersCount(
        stageStars: Map<String, Int>,
        chapters: List<CourseChapter> = GameCourseCatalog.chapters
    ): Int {
        return chapters.count { isChapterCompleted(it, stageStars) }
    }

    fun chapterForStage(
        stageId: String,
        chapters: List<CourseChapter> = GameCourseCatalog.chapters
    ): CourseChapter? {
        return chapters.firstOrNull { ch -> ch.stages.any { it.id == stageId } }
    }

    fun nextPlayableStage(
        stageStars: Map<String, Int>,
        stages: List<LearningStage> = GameCourseCatalog.allStages
    ): LearningStage? {
        return stages.withIndex()
            .firstOrNull { (idx, _) -> statusFor(idx, stages, stageStars) == StageStatus.UNLOCKED }
            ?.value
            ?: stages.lastOrNull()
    }
}

/**
 * Full 6-chapter game course ("Trasa wyzwań") with 20 short sequential stages
 * covering road signs, all 10 intersection scenarios, safety rules, equipment, and helmet law.
 */
object GameCourseCatalog {
    const val COURSE_TITLE = "Trasa wyzwań"
    const val COURSE_SUBTITLE =
        "6 rozdziałów, 20 krótkich etapów i 6 medali do zdobycia. Kolejny etap odblokujesz po zaliczeniu sprawdzianu!"

    val chapters: List<CourseChapter> = GameCourseChapters.all
    val allStages: List<LearningStage> = chapters.flatMap { it.stages }
}
