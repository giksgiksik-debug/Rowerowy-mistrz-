package pl.rowerowymistrz.app.domain.progress

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface LearningProgressRepository {
    val progress: StateFlow<LearningProgress>

    fun toggleLessonCompleted(lessonId: String)
    fun markLessonCompleted(lessonId: String)
    fun toggleSignLearned(signId: String)
    fun markScenarioCompleted(scenarioId: String)
    fun recordQuizResult(
        modeId: String,
        score: Int,
        total: Int,
        correctlyAnsweredIds: Set<String>,
        missedIds: Set<String>,
        timestampEpochMs: Long = System.currentTimeMillis()
    )
    fun recordStageResult(stageId: String, stars: Int)
    fun resetProgress()
}

open class InMemoryLearningProgressRepository(
    initial: LearningProgress = LearningProgress.EMPTY
) : LearningProgressRepository {
    private val _progress = MutableStateFlow(initial)
    override val progress: StateFlow<LearningProgress> = _progress.asStateFlow()

    protected open fun persist(updated: LearningProgress) {}

    private fun updateState(transform: (LearningProgress) -> LearningProgress) {
        var latest: LearningProgress? = null
        _progress.update { current ->
            transform(current).also { latest = it }
        }
        latest?.let { persist(it) }
    }

    override fun toggleLessonCompleted(lessonId: String) {
        if (lessonId.isBlank()) return
        updateState { current ->
            val updated = if (lessonId in current.completedLessonIds) {
                current.completedLessonIds - lessonId
            } else {
                current.completedLessonIds + lessonId
            }
            current.copy(completedLessonIds = updated)
        }
    }

    override fun markLessonCompleted(lessonId: String) {
        if (lessonId.isBlank()) return
        updateState { current ->
            current.copy(completedLessonIds = current.completedLessonIds + lessonId)
        }
    }

    override fun toggleSignLearned(signId: String) {
        if (signId.isBlank()) return
        updateState { current ->
            val updated = if (signId in current.learnedSignIds) {
                current.learnedSignIds - signId
            } else {
                current.learnedSignIds + signId
            }
            current.copy(learnedSignIds = updated)
        }
    }

    override fun markScenarioCompleted(scenarioId: String) {
        if (scenarioId.isBlank()) return
        updateState { current ->
            current.copy(completedScenarioIds = current.completedScenarioIds + scenarioId)
        }
    }

    override fun recordQuizResult(
        modeId: String,
        score: Int,
        total: Int,
        correctlyAnsweredIds: Set<String>,
        missedIds: Set<String>,
        timestampEpochMs: Long
    ) {
        if (total <= 0) return
        val clampedScore = score.coerceIn(0, total)
        updateState { current ->
            val newMissed = (current.missedQuestionIds - correctlyAnsweredIds) + missedIds
            val newAttempts = (current.quizAttempts + QuizAttempt(modeId, clampedScore, total, timestampEpochMs))
                .takeLast(50)
            current.copy(
                missedQuestionIds = newMissed,
                quizAttempts = newAttempts
            )
        }
    }

    override fun recordStageResult(stageId: String, stars: Int) {
        if (stageId.isBlank() || stars <= 0) return
        val clamped = stars.coerceIn(1, 3)
        updateState { current ->
            val previous = current.stageStars[stageId] ?: 0
            if (clamped <= previous) {
                current
            } else {
                current.copy(stageStars = current.stageStars + (stageId to clamped))
            }
        }
    }

    internal fun issueDiploma() {
        updateState { progress -> progress.copy(diploma = Diploma.earned(progress)) }
    }

    internal fun bookmark(id: String, data: String) {
        if (progress.value.bookmarks[id].orEmpty() == data) return
        updateState { current ->
            current.copy(bookmarks = if (data.isEmpty()) current.bookmarks - id else current.bookmarks + (id to data))
        }
    }

    internal fun master(id: String) {
        updateState { current ->
            when {
                id.startsWith("pl.sign.") -> current.copy(learnedSignIds = current.learnedSignIds + id)
                id.startsWith("lesson.") -> current.copy(completedLessonIds = current.completedLessonIds + id)
                else -> current.copy(masteredCards = current.masteredCards + id)
            }
        }
    }

    internal fun equip(part: Part?) {
        updateState { current ->
            if (part != null && !part.earned(current.stageStars)) current
            else current.copy(bikeParts = Garage(current).select(part))
        }
    }

    override fun resetProgress() {
        updateState { LearningProgress.EMPTY }
    }
}

class SharedPreferencesProgressRepository(context: Context) : InMemoryLearningProgressRepository(
    initial = loadInitial(context)
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun returning() = prefs.contains(KEY_PROGRESS) || prefs.getBoolean("introduced", false)
    fun introduced() = prefs.edit().putBoolean("introduced", true).apply()

    override fun persist(updated: LearningProgress) {
        prefs.edit().putString(KEY_PROGRESS, LearningProgressCodec.encode(updated)).apply()
    }

    companion object {
        private const val PREFS_NAME = "rowerowy_mistrz_progress"
        private const val KEY_PROGRESS = "progress_v1"

        private fun loadInitial(context: Context): LearningProgress {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return LearningProgressCodec.decode(prefs.getString(KEY_PROGRESS, null))
        }
    }
}
