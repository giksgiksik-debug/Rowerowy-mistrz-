package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.*
import org.junit.Test
import pl.rowerowymistrz.app.domain.progress.*

class RouteTest {
    @Test fun chapterFinishes() {
        val ends = GameCourseCatalog.chapters.map { it.stages.last() }
        assertEquals(listOf(4,7,10,13,17,20), ends.map { it.order })
        assertTrue(ends.all { it.checkpointCount > 0 && it.kind == StageNodeKind.BOSS })
        assertEquals(Diploma.FINAL, ends.last().id)
        assertEquals(20, GameCourseCatalog.allStages.size)
    }

    @Test fun individualPages() {
        RoadSignLearningCatalog.lessons.forEach { lesson ->
            val pages = Route.pages(lesson)
            assertEquals(pages.size, pages.distinctBy { it.id }.size)
            assertTrue(pages.all { it.title.isNotBlank() && it.body.isNotBlank() })
            assertEquals(lesson.sections.flatMap { it.relatedSignIds }.toSet(),
                pages.mapNotNull { it.illustration?.id }.toSet())
            lesson.sections.forEach { section ->
                assertTrue(pages.any { it.id == section.id })
                assertTrue(section.relatedRuleIds.all { id -> pages.any { it.id == id } })
            }
        }
    }

    @Test fun coverage() {
        val catalog = RoadSignLearningCatalog
        val stops = Route.stops
        assertEquals(GameCourseCatalog.allStages.map { it.id }, Route.modules.keys.toList())
        assertEquals(130, Route.total)
        val lessons = stops.mapNotNull { it.lesson }
        assertEquals(catalog.lessons, lessons)
        assertEquals(14, lessons.sumOf { it.sections.size })
        val questions = lessons.flatMap { lesson -> catalog.questions.filter { it.lessonId == lesson.id } }
        assertEquals(23, questions.size)
        assertEquals(catalog.questions.toSet(), questions.toSet())
        assertEquals(stops.size, stops.distinctBy { it.id }.size)
        assertEquals((1..6).toSet(), stops.map { it.chapter }.toSet())
        assertTrue(stops.all { it.size in 1..5 })
        val cards = stops.flatMap { it.cards }
        assertEquals(cards.size, cards.distinctBy { it.id }.size)
        cards.forEach {
            assertTrue(it.title, it.choices.size >= 2 && it.choices.distinct().size == it.choices.size)
            if (it.asset != null) assertEquals(it.title, 3, it.choices.size)
            assertTrue(it.body.isNotBlank() && it.source.isNotBlank())
        }
        assertEquals(102, catalog.signs.size)
        assertEquals(7, catalog.auxiliaryElements.size)
        val assets = (catalog.signs.map { it.id to it.imageAssetKey } +
            catalog.auxiliaryElements.map { it.id to it.imageAssetKey }).toMap()
        assertTrue(assets.values.none { it.isNullOrBlank() })
        assertEquals(assets, cards.filter { it.asset != null }.associate { it.id to it.asset })
        assertEquals(9, gestures.size)
        assertEquals(gestures.map { it.pose }.sortedBy { it.name }, cards.mapNotNull { it.pose }.sortedBy { it.name })
        gestures.forEach { g -> assertEquals(1, cards.count { it.body == g.body && it.pose == g.pose }) }
        val rules = lessons.flatMap { it.sections }.flatMap { it.relatedRuleIds } +
            cards.map { it.id }.filter { it.startsWith("pl.rule.") }
        assertEquals(catalog.rules.map { it.id }.toSet(), rules.toSet())
        assertEquals(17, RiderMission.all.size)
    }

    @Test fun previousSaveAndReplay() {
        val stars = GameCourseCatalog.allStages.associate { it.id to 3 }
        val old = LearningProgress(stageStars = stars, learnedSignIds = setOf("pl.sign.a_1"),
            completedLessonIds = setOf(RoadSignLearningCatalog.lessons.first().id),
            bikeParts = setOf(Part.entries.first().name), missedQuestionIds = setOf("q.sign.stop"),
            quizAttempts = listOf(QuizAttempt("quick_10", 8, 10, 123L)))
        val restored = LearningProgressCodec.decode(LearningProgressCodec.encode(old))
        assertEquals(2, Route.done(restored))
        val repo = InMemoryLearningProgressRepository(restored)
        repeat(2) { repo.master("gesture.front") }
        val after = LearningProgressCodec.decode(LearningProgressCodec.encode(repo.progress.value))
        assertEquals(old.copy(masteredCards = setOf("gesture.front")), after)
        assertEquals(3, Route.done(after))
        assertEquals(Garage(old).unlocked, Garage(after).unlocked)
        assertEquals(Garage(old).bike, Garage(after).bike)
        Route.stops.forEach { stop ->
            stop.lesson?.let { repo.master(it.id) }
            stop.cards.forEach { repo.master(it.id) }
        }
        assertEquals(Route.total, Route.done(repo.progress.value))
        assertNull(Route.next(repo.progress.value))
        assertNull(Diploma.earned(old))
        val full = repo.progress.value
        val training = full.copy(stageStars = full.stageStars - Diploma.FINAL,
            quizAttempts = listOf(QuizAttempt("long_30",30,30,123L)))
        assertNull(Diploma.earned(training))
        assertNull(Diploma.earned(training.copy(stageStars = training.stageStars + (Diploma.FINAL to 0))))
        assertNull(Diploma.earned(full.copy(completedLessonIds = emptySet())))
        assertNull(Diploma.earned(full.copy(stageStars = full.stageStars - GameCourseCatalog.allStages.first().id)))
        val award = Diploma.earned(full, java.time.LocalDate.of(2026,12,28))!!
        assertEquals(3, award.stars)
        val issued = LearningProgressCodec.decode(LearningProgressCodec.encode(full.copy(diploma = award)))
        assertEquals(award,Diploma.earned(issued,award.date.plusDays(12)))
        repo.resetProgress()
        assertEquals(LearningProgress.EMPTY, repo.progress.value)
    }
}
