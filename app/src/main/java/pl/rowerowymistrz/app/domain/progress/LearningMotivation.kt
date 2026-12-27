package pl.rowerowymistrz.app.domain.progress

import pl.rowerowymistrz.app.domain.education.IntersectionCatalog
import pl.rowerowymistrz.app.domain.education.IntersectionScenario
import pl.rowerowymistrz.app.domain.education.Lesson
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog

enum class CyclistRank(
    val minPoints: Int,
    val titlePl: String,
    val subtitlePl: String
) {
    START(0, "Start na ścieżce", "Każdy wielki rowerzysta zaczyna od pierwszego znaku!"),
    SCOUT(40, "Odkrywca Znaków", "Świetnie! Rozpoznajesz już pierwsze znaki i zasady."),
    RIDER(120, "Pewny Rowerzysta", "Coraz lepiej orientujesz się na drodze i ścieżkach."),
    NAVIGATOR(230, "Ekspert Skrzyżowań", "Pierwszeństwo i skrzyżowania nie mają przed tobą tajemnic!"),
    MASTER(350, "Rowerowy Mistrz", "Super przygotowanie! Masz wiedzę godną karty rowerowej.");
}

data class RankProgress(
    val currentRank: CyclistRank,
    val nextRank: CyclistRank?,
    val points: Int,
    val pointsToNextRank: Int,
    val progressFraction: Float
)

enum class BadgeKind {
    FIRST_LESSON,
    ALL_LESSONS,
    SIGNS_15,
    SIGNS_50,
    INTERSECTIONS_3,
    INTERSECTIONS_ALL,
    TEST_STAR
}

data class AchievementBadge(
    val id: String,
    val kind: BadgeKind,
    val titlePl: String,
    val requirementPl: String,
    val unlocked: Boolean
)

enum class RecommendedActionArea {
    MISTAKES_REVIEW,
    NEXT_LESSON,
    NEXT_INTERSECTION,
    PRACTICE_TEST
}

data class NextStudyRecommendation(
    val area: RecommendedActionArea,
    val titlePl: String,
    val descriptionPl: String,
    val ctaLabelPl: String
)

object LearningMotivationEngine {

    fun calculatePoints(progress: LearningProgress): Int {
        val lessonPts = progress.completedLessonIds.size * 20
        val signPts = progress.learnedSignIds.size * 2
        val scenarioPts = progress.completedScenarioIds.size * 15
        val bestTestPts = (progress.bestTestPercentage ?: 0) / 2
        val stagePts = progress.stageStars.values.sumOf { it.coerceIn(0, 3) * 5 }
        return lessonPts + signPts + scenarioPts + bestTestPts + stagePts
    }

    fun rankProgress(progress: LearningProgress): RankProgress {
        val points = calculatePoints(progress)
        val ranks = CyclistRank.entries
        val currentIdx = ranks.indexOfLast { points >= it.minPoints }.coerceAtLeast(0)
        val current = ranks[currentIdx]
        val next = ranks.getOrNull(currentIdx + 1)

        if (next == null) {
            return RankProgress(
                currentRank = current,
                nextRank = null,
                points = points,
                pointsToNextRank = 0,
                progressFraction = 1f
            )
        }

        val span = (next.minPoints - current.minPoints).coerceAtLeast(1)
        val gained = (points - current.minPoints).coerceIn(0, span)
        return RankProgress(
            currentRank = current,
            nextRank = next,
            points = points,
            pointsToNextRank = (next.minPoints - points).coerceAtLeast(0),
            progressFraction = gained.toFloat() / span.toFloat()
        )
    }

    fun achievements(
        progress: LearningProgress,
        totalLessons: Int = RoadSignLearningCatalog.lessons.size,
        totalScenarios: Int = IntersectionCatalog.scenarios.size
    ): List<AchievementBadge> {
        val bestPct = progress.bestTestPercentage ?: 0
        return listOf(
            AchievementBadge(
                id = "badge.first_lesson",
                kind = BadgeKind.FIRST_LESSON,
                titlePl = "Pierwszy krok",
                requirementPl = "Ukończ 1 lekcję tematyczną",
                unlocked = progress.completedLessonIds.isNotEmpty()
            ),
            AchievementBadge(
                id = "badge.signs_15",
                kind = BadgeKind.SIGNS_15,
                titlePl = "Łowca znaków",
                requirementPl = "Oznacz 15 poznanych znaków",
                unlocked = progress.learnedSignIds.size >= 15
            ),
            AchievementBadge(
                id = "badge.intersections_3",
                kind = BadgeKind.INTERSECTIONS_3,
                titlePl = "Młody nawigator",
                requirementPl = "Rozwiąż 3 skrzyżowania",
                unlocked = progress.completedScenarioIds.size >= 3
            ),
            AchievementBadge(
                id = "badge.all_lessons",
                kind = BadgeKind.ALL_LESSONS,
                titlePl = "Znawca zasad",
                requirementPl = "Ukończ wszystkie $totalLessons lekcji",
                unlocked = totalLessons > 0 && progress.completedLessonIds.size >= totalLessons
            ),
            AchievementBadge(
                id = "badge.signs_50",
                kind = BadgeKind.SIGNS_50,
                titlePl = "Atlas w głowie",
                requirementPl = "Poznaj 50 znaków drogowych",
                unlocked = progress.learnedSignIds.size >= 50
            ),
            AchievementBadge(
                id = "badge.intersections_all",
                kind = BadgeKind.INTERSECTIONS_ALL,
                titlePl = "Król skrzyżowań",
                requirementPl = "Ukończ podstawowe skrzyżowania ($totalScenarios)",
                unlocked = totalScenarios > 0 && progress.completedScenarioIds.count { !it.startsWith("officer.") } >= totalScenarios
            ),
            AchievementBadge(
                id = "badge.test_star",
                kind = BadgeKind.TEST_STAR,
                titlePl = "Gwiazda testu",
                requirementPl = "Zdobądź min. 85% w teście",
                unlocked = bestPct >= 85
            )
        )
    }

    fun nextRecommendation(
        progress: LearningProgress,
        lessons: List<Lesson> = RoadSignLearningCatalog.lessons,
        scenarios: List<IntersectionScenario> = IntersectionCatalog.scenarios
    ): NextStudyRecommendation {
        if (progress.missedQuestionIds.isNotEmpty() && progress.quizAttempts.isNotEmpty()) {
            val count = progress.missedQuestionIds.size
            return NextStudyRecommendation(
                area = RecommendedActionArea.MISTAKES_REVIEW,
                titlePl = "Powtórz $count ${pluralPytania(count)}",
                descriptionPl = "W poprzednich próbach pojawiły się pomyłki. Szybka powtórka zamieni je w pewne punkty!",
                ctaLabelPl = "Popraw błędy"
            )
        }

        val nextLesson = lessons.sortedBy { it.order }.firstOrNull { it.id !in progress.completedLessonIds }
        if (nextLesson != null) {
            return NextStudyRecommendation(
                area = RecommendedActionArea.NEXT_LESSON,
                titlePl = "Lekcja ${nextLesson.order}: ${nextLesson.titlePl}",
                descriptionPl = nextLesson.summaryPl,
                ctaLabelPl = "Otwórz lekcję"
            )
        }

        val nextScenario = scenarios.firstOrNull { it.id !in progress.completedScenarioIds }
        if (nextScenario != null) {
            return NextStudyRecommendation(
                area = RecommendedActionArea.NEXT_INTERSECTION,
                titlePl = "Skrzyżowanie: ${nextScenario.titlePl}",
                descriptionPl = "Przećwicz ocenę pierwszeństwa na kolejnej sytuacji drogowej.",
                ctaLabelPl = "Ćwicz skrzyżowania"
            )
        }

        return NextStudyRecommendation(
            area = RecommendedActionArea.PRACTICE_TEST,
            titlePl = "Czas na pełny test próbny!",
            descriptionPl = "Masz ukończone lekcje i skrzyżowania. Sprawdź formę w 20-pytaniowej symulacji.",
            ctaLabelPl = "Uruchom test"
        )
    }

    private fun pluralPytania(count: Int): String = when {
        count == 1 -> "pytanie"
        count % 10 in 2..4 && count % 100 !in 12..14 -> "pytania"
        else -> "pytań"
    }
}
