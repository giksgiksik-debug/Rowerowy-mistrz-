package pl.rowerowymistrz.app.domain.progress

data class QuizAttempt(
    val modeId: String,
    val score: Int,
    val total: Int,
    val timestampEpochMs: Long
) {
    val percentage: Int
        get() = if (total <= 0) 0 else (score * 100) / total
}

data class LearningProgress(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val completedLessonIds: Set<String> = emptySet(),
    val learnedSignIds: Set<String> = emptySet(),
    val completedScenarioIds: Set<String> = emptySet(),
    val missedQuestionIds: Set<String> = emptySet(),
    val quizAttempts: List<QuizAttempt> = emptyList(),
    val stageStars: Map<String, Int> = emptyMap(),
    val bikeParts: Set<String> = emptySet(),
    val masteredCards: Set<String> = emptySet(),
    val bookmarks: Map<String, String> = emptyMap(),
    val diploma: Diploma? = null
) {
    val bestTestPercentage: Int?
        get() = quizAttempts.maxOfOrNull { it.percentage }

    val hasAnyActivity: Boolean
        get() = completedLessonIds.isNotEmpty() ||
            learnedSignIds.isNotEmpty() ||
            completedScenarioIds.isNotEmpty() ||
            quizAttempts.isNotEmpty() ||
            stageStars.isNotEmpty() || masteredCards.isNotEmpty() || bookmarks.isNotEmpty()

    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        val EMPTY = LearningProgress()
    }
}

/**
 * Pure-Kotlin line-structured serializer for LearningProgress.
 * Avoids Android org.json stubs so unit tests run deterministically on any JVM.
 */
object LearningProgressCodec {
    private const val HEADER = "ROWEROWY_PROGRESS_V1"

    fun encode(progress: LearningProgress): String {
        val sb = StringBuilder()
        sb.append(HEADER).append('\n')
        sb.append("schema=").append(progress.schemaVersion).append('\n')
        sb.append("lessons=").append(encodeSet(progress.completedLessonIds)).append('\n')
        sb.append("signs=").append(encodeSet(progress.learnedSignIds)).append('\n')
        sb.append("scenarios=").append(encodeSet(progress.completedScenarioIds)).append('\n')
        sb.append("missed=").append(encodeSet(progress.missedQuestionIds)).append('\n')
        if (progress.stageStars.isNotEmpty()) {
            sb.append("stages=").append(encodeStageStars(progress.stageStars)).append('\n')
        }
        progress.diploma?.let { sb.append("diploma=${it.date}|${it.stars}\n") }
        progress.bookmarks.forEach { (id, value) ->
            sb.append("resume=").append(escapeToken(id)).append('|').append(escapeToken(value)).append('\n')
        }
        if (progress.masteredCards.isNotEmpty()) sb.append("cards=").append(encodeSet(progress.masteredCards)).append('\n')
        if (progress.bikeParts.isNotEmpty()) sb.append("bike=").append(encodeSet(progress.bikeParts)).append('\n')
        progress.quizAttempts.takeLast(50).forEach { attempt ->
            sb.append("attempt=")
                .append(escapeToken(attempt.modeId)).append('|')
                .append(attempt.score).append('|')
                .append(attempt.total).append('|')
                .append(attempt.timestampEpochMs).append('\n')
        }
        return sb.toString()
    }

    fun decode(raw: String?): LearningProgress {
        if (raw.isNullOrBlank()) return LearningProgress.EMPTY
        val lines = raw.lineSequence().map { it.trimEnd('\r') }.toList()
        if (lines.firstOrNull() != HEADER) return LearningProgress.EMPTY

        var schemaVersion = LearningProgress.CURRENT_SCHEMA_VERSION
        var lessons = emptySet<String>()
        var signs = emptySet<String>()
        var scenarios = emptySet<String>()
        var missed = emptySet<String>()
        val bookmarks = mutableMapOf<String, String>()
        var cards = emptySet<String>()
        var diploma: Diploma? = null
        var bikeParts = emptySet<String>()
        var stageStars = emptyMap<String, Int>()
        val attempts = mutableListOf<QuizAttempt>()

        for (line in lines.drop(1)) {
            if (line.isBlank()) continue
            val eqIdx = line.indexOf('=')
            if (eqIdx <= 0) continue
            val key = line.substring(0, eqIdx)
            val value = line.substring(eqIdx + 1)
            when (key) {
                "diploma" -> diploma = Diploma.decode(value)
                "schema" -> schemaVersion = value.toIntOrNull() ?: LearningProgress.CURRENT_SCHEMA_VERSION
                "lessons" -> lessons = decodeSet(value)
                "signs" -> signs = decodeSet(value)
                "scenarios" -> scenarios = decodeSet(value)
                "missed" -> missed = decodeSet(value)
                "resume" -> if ('|' in value) {
                    bookmarks[unescapeToken(value.substringBefore('|'))] = unescapeToken(value.substringAfter('|'))
                }
                "cards" -> cards = decodeSet(value)
                "bike" -> bikeParts = decodeSet(value)
                "stages" -> stageStars = decodeStageStars(value)
                "attempt" -> {
                    val parts = value.split('|')
                    if (parts.size == 4) {
                        val modeId = unescapeToken(parts[0])
                        val score = parts[1].toIntOrNull()
                        val total = parts[2].toIntOrNull()
                        val ts = parts[3].toLongOrNull()
                        if (modeId.isNotBlank() && score != null && total != null && ts != null && total > 0 && score in 0..total) {
                            attempts.add(QuizAttempt(modeId, score, total, ts))
                        }
                    }
                }
            }
        }

        return LearningProgress(
            schemaVersion = schemaVersion,
            completedLessonIds = lessons,
            learnedSignIds = signs,
            completedScenarioIds = scenarios,
            missedQuestionIds = missed,
            quizAttempts = attempts,
            stageStars = stageStars,
            bookmarks = bookmarks,
            diploma = diploma,
            masteredCards = cards,
            bikeParts = bikeParts
        )
    }

    private fun encodeStageStars(items: Map<String, Int>): String {
        return items.entries.asSequence()
            .filter { it.key.isNotBlank() && it.value in 1..3 }
            .sortedBy { it.key }
            .joinToString(",") { "${escapeToken(it.key)}|${it.value}" }
    }

    private fun decodeStageStars(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        val result = linkedMapOf<String, Int>()
        raw.split(',').forEach { entry ->
            val parts = entry.split('|')
            if (parts.size == 2) {
                val id = unescapeToken(parts[0])
                val stars = parts[1].toIntOrNull()
                if (id.isNotBlank() && stars != null && stars in 1..3) {
                    result[id] = stars
                }
            }
        }
        return result
    }

    private fun encodeSet(items: Set<String>): String {
        return items.asSequence()
            .filter { it.isNotBlank() }
            .sorted()
            .joinToString(",") { escapeToken(it) }
    }

    private fun decodeSet(raw: String): Set<String> {
        if (raw.isBlank()) return emptySet()
        return raw.split(',')
            .asSequence()
            .map { unescapeToken(it) }
            .filter { it.isNotBlank() }
            .toSet()
    }

    private fun escapeToken(value: String): String {
        return buildString(value.length) {
            for (ch in value) {
                when (ch) {
                    '%' -> append("%25")
                    ',' -> append("%2C")
                    '|' -> append("%7C")
                    '=' -> append("%3D")
                    '\n' -> append("%0A")
                    '\r' -> append("%0D")
                    else -> append(ch)
                }
            }
        }
    }

    private fun unescapeToken(value: String): String {
        val sb = StringBuilder(value.length)
        var i = 0
        while (i < value.length) {
            val ch = value[i]
            if (ch == '%' && i + 2 < value.length) {
                val hex = value.substring(i + 1, i + 3)
                val decoded = when (hex.uppercase()) {
                    "25" -> '%'
                    "2C" -> ','
                    "7C" -> '|'
                    "3D" -> '='
                    "0A" -> '\n'
                    "0D" -> '\r'
                    else -> null
                }
                if (decoded != null) {
                    sb.append(decoded)
                    i += 3
                    continue
                }
            }
            sb.append(ch)
            i++
        }
        return sb.toString()
    }
}
