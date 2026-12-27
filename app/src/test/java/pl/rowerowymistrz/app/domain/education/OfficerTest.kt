package pl.rowerowymistrz.app.domain.education

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class OfficerTest {
    @Test fun allTestLengthsAndShuffle() {
        for (mode in listOf(PracticeTestMode.QUICK_10, PracticeTestMode.FULL_20, PracticeTestMode.LONG_30)) {
            repeat(30) { seed ->
                val exam = PracticeTestEngine.selectQuestions(mode, random = Random(seed))
                assertEquals(mode.questionCount, exam.size)
                assertEquals(exam.size, exam.distinctBy { it.promptPl }.size)
                assertEquals(exam.size, exam.distinctBy { it.id }.size)
                assertTrue(exam.any { it.officer != null })
                assertTrue(exam.any { it.diagramSpec != null })
                assertEquals(LearningArea.entries.toSet(), exam.map { it.area }.toSet())
                val answers = exam.mapIndexed { i,q ->
                    assertEquals(QuestionType.SINGLE_CHOICE, q.type)
                    assertTrue(q.explanationPl.isNotBlank())
                    val right = q.correctOptionIds.single()
                    assertEquals(1, q.options.count { it.id == right })
                    q.id to setOf(if (i % 2 == 0) right else q.options.first { it.id != right }.id)
                }.toMap()
                val summary = PracticeTestEngine.evaluateQuiz(exam, answers)
                assertEquals(50, summary.percentage)
                assertEquals(exam.size / 2, summary.score)
                assertEquals(exam.size / 2, summary.missedQuestionIds.size)
                summary.reviewItems.forEach { assertEquals(answers[it.question.id], it.selectedOptionIds) }
            }
        }
    }

    @Test fun decisions() {
        val missions = RiderMission.all.drop(10)
        assertEquals(7, missions.size)
        assertEquals(17, RiderMission.all.map { it.scenario.id }.distinct().size)
        val seen = RiderStep(left = true, right = true)
        for (m in missions) {
            val go = m.officer in listOf(OfficerCase.OPEN, OfficerCase.RED)
            assertEquals(RiderPhase.LOOK, m.choose(seen, if (go) "wait" else "you").phase)
            if (go) assertEquals(RiderPhase.LOOK, m.choose(RiderStep(), "you").phase)
            val chosen = m.choose(seen, if (go) "you" else "wait")
            assertEquals(if (go) RiderPhase.RIDING else RiderPhase.DONE, chosen.phase)
            assertEquals(RiderPhase.DONE, m.finishMotion(chosen).phase)
            assertTrue(m.scenario.sourceIds.all { it in OfficerTraining.sources })
        }
    }
}
