package pl.rowerowymistrz.app.domain.progress

import java.time.LocalDate
import pl.rowerowymistrz.app.domain.education.GameCourseCatalog
import pl.rowerowymistrz.app.domain.education.Route

// The final exam is a stage. Practice attempts never grant stars.
data class Diploma(val date: LocalDate, val stars: Int) {
    companion object {
        const val FINAL = "stage.6.final_exam"
        fun earned(p: LearningProgress, today: LocalDate = LocalDate.now()): Diploma? {
            val result = p.stageStars[FINAL] ?: return null
            if (GameCourseCatalog.allStages.any { (p.stageStars[it.id] ?: 0) !in 1..3 }) return null
            if (Route.done(p) != Route.total) return null
            return p.diploma ?: Diploma(today, result)
        }

        fun decode(raw: String) = runCatching {
            val stars = raw.substringAfter('|').toInt()
            require(stars in 1..3)
            Diploma(LocalDate.parse(raw.substringBefore('|')), stars)
        }.getOrNull()
    }
}
