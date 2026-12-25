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

    fun totalStars(stageStars: Map<String, Int>, stages: List<LearningStage> = GameCourseCatalog.pilotStages): Int {
        return stages.sumOf { (stageStars[it.id] ?: 0).coerceIn(0, 3) }
    }

    fun completedCount(stageStars: Map<String, Int>, stages: List<LearningStage> = GameCourseCatalog.pilotStages): Int {
        return stages.count { (stageStars[it.id] ?: 0) >= 1 }
    }

    fun nextPlayableStage(
        stageStars: Map<String, Int>,
        stages: List<LearningStage> = GameCourseCatalog.pilotStages
    ): LearningStage? {
        return stages.withIndex()
            .firstOrNull { (idx, _) -> statusFor(idx, stages, stageStars) == StageStatus.UNLOCKED }
            ?.value
            ?: stages.lastOrNull()
    }
}

/**
 * Pilot game course ("Trasa wyzwań — etap próbny") covering Chapter 1:
 * warnings, crossings, priority signs, and a 2-intersection boss stage.
 */
object GameCourseCatalog {
    const val PILOT_CHAPTER_TITLE = "Pierwsze metry (etap próbny)"
    const val PILOT_CHAPTER_SUBTITLE =
        "4 krótkie etapy po 2–3 minuty. Kolejny odblokujesz dopiero po zaliczeniu sprawdzianu!"

    val pilotStages: List<LearningStage> = listOf(
        LearningStage(
            id = "stage.1.warnings",
            order = 1,
            titlePl = "Trójkąty ostrzegawcze",
            subtitlePl = "A-5, A-8, A-17 i A-24 — rozpoznawaj zagrożenia wcześniej",
            badgeLabelPl = "ETAP 1",
            estimatedMinutes = 2,
            kind = StageNodeKind.LESSON,
            steps = listOf(
                StageStep.TheoryCard(
                    id = "s1.t1",
                    signId = "pl.sign.a_5",
                    headingPl = "A-5: Skrzyżowanie dróg",
                    tipPl = "Żółty trójkąt z czerwoną obwódką ostrzega. Przed tobą skrzyżowanie równorzędne — działa zasada prawej ręki.",
                    mistakePl = "Znak A-5 nie daje ci pierwszeństwa! Zawsze patrz na prawą stronę."
                ),
                StageStep.TheoryCard(
                    id = "s1.t2",
                    signId = "pl.sign.a_8",
                    headingPl = "A-8: Skrzyżowanie o ruchu okrężnym",
                    tipPl = "Zbliżasz się do ronda. Zwolnij wcześniej i sprawdź znaki pierwszeństwa przed wjazdem.",
                    mistakePl = "Samo A-8 jeszcze nie ustala, kto jedzie pierwszy — szukaj też A-7 i C-12."
                ),
                StageStep.TheoryCard(
                    id = "s1.t3",
                    signId = "pl.sign.a_24",
                    headingPl = "A-24: Rowerzyści",
                    tipPl = "W tym miejscu inni rowerzyści mogą wyjeżdżać na jezdnię lub ją przecinać. Zachowaj czujność.",
                    mistakePl = "Uważaj także na A-17 (dzieci) w pobliżu szkół — wtedy zwolnij jeszcze bardziej."
                ),
                StageStep.FindSignQuestion(
                    id = "s1.p1",
                    promptPl = "Który znak ostrzega o skrzyżowaniu równorzędnym (zasada prawej ręki)?",
                    optionSignIds = listOf("pl.sign.a_5", "pl.sign.a_8", "pl.sign.a_17", "pl.sign.a_24"),
                    correctSignId = "pl.sign.a_5",
                    explanationPl = "To znak A-5 (krzyżyk w trójkącie). Ostrzega o skrzyżowaniu dróg równorzędnych."
                ),
                StageStep.TrueFalseQuestion(
                    id = "s1.p2",
                    promptPl = "Żółty trójkąt z czerwoną obwódką (znak ostrzegawczy A) zawsze oznacza, że masz pierwszeństwo.",
                    statementIsTrue = false,
                    explanationPl = "Fałsz! Znaki ostrzegawcze (A) zapowiadają zagrożenie, żebyś zwolnił i uważał.",
                    displaySignId = "pl.sign.a_5"
                ),
                // Checkpoint
                StageStep.FindSignQuestion(
                    id = "s1.c1",
                    promptPl = "Sprawdzian: dotknij znaku, który zapowiada rondo.",
                    optionSignIds = listOf("pl.sign.a_5", "pl.sign.a_8", "pl.sign.a_16", "pl.sign.a_24"),
                    correctSignId = "pl.sign.a_8",
                    explanationPl = "A-8 przedstawia strzałki w kółko i ostrzega o skrzyżowaniu o ruchu okrężnym.",
                    isCheckpoint = true
                ),
                StageStep.ChoiceQuestion(
                    id = "s1.c2",
                    promptPl = "Sprawdzian: widzisz znak A-5 i nie ma innych znaków. Komu ustępujesz pierwszeństwa?",
                    options = listOf(
                        AnswerOption("a", "Pojazdowi z prawej strony"),
                        AnswerOption("b", "Nikomu — jadę pierwszy"),
                        AnswerOption("c", "Pojazdowi z lewej strony")
                    ),
                    correctOptionId = "a",
                    explanationPl = "Na skrzyżowaniu równorzędnym obowiązuje zasada prawej ręki.",
                    displaySignId = "pl.sign.a_5",
                    isCheckpoint = true
                ),
                StageStep.TrueFalseQuestion(
                    id = "s1.c3",
                    promptPl = "Sprawdzian: ten znak ostrzega o miejscu, w którym mogą pojawiać się dzieci.",
                    statementIsTrue = true,
                    explanationPl = "Tak! To A-17 (dzieci). Zwolnij i bądź gotowy do nagłego zatrzymania.",
                    displaySignId = "pl.sign.a_17",
                    isCheckpoint = true
                ),
                StageStep.FindSignQuestion(
                    id = "s1.c4",
                    promptPl = "Sprawdzian: wskaż znak ostrzegający o rowerzystach.",
                    optionSignIds = listOf("pl.sign.a_16", "pl.sign.a_17", "pl.sign.a_24", "pl.sign.a_8"),
                    correctSignId = "pl.sign.a_24",
                    explanationPl = "A-24 to żółty trójkąt z sylwetką roweru.",
                    isCheckpoint = true
                )
            )
        ),
        LearningStage(
            id = "stage.1.crossings",
            order = 2,
            titlePl = "Przejścia i przejazdy",
            subtitlePl = "D-6, D-6a, D-6b oraz A-16 — gdzie jedziesz, a gdzie prowadzisz rower",
            badgeLabelPl = "ETAP 2",
            estimatedMinutes = 2,
            kind = StageNodeKind.LESSON,
            steps = listOf(
                StageStep.TheoryCard(
                    id = "s2.t1",
                    signId = "pl.sign.d_6",
                    headingPl = "D-6: Przejście dla pieszych",
                    tipPl = "Niebieski kwadrat z samym pieszym oznacza zebrę. Rowerzysta schodzi z roweru i przeprowadza go.",
                    mistakePl = "Nie przejeżdżaj na siodełku przez zwykłe przejście dla pieszych (D-6)!"
                ),
                StageStep.TheoryCard(
                    id = "s2.t2",
                    signId = "pl.sign.d_6a",
                    headingPl = "D-6a: Przejazd dla rowerzystów",
                    tipPl = "Tu widzisz symbol roweru — możesz przejechać przez jezdnię na rowerze, ale najpierw się rozejrzyj.",
                    mistakePl = "D-6a nie zwalnia z patrzenia w lewo i prawo przed wjazdem!"
                ),
                StageStep.TheoryCard(
                    id = "s2.t3",
                    signId = "pl.sign.d_6b",
                    headingPl = "D-6b: Przejście i przejazd razem",
                    tipPl = "Wspólne miejsce dla pieszych i rowerzystów. Jedziesz tylko po części rowerowej (czerwona nawierzchnia lub kwadraty).",
                    mistakePl = "Nie wjeżdżaj na część z białymi pasami dla pieszych."
                ),
                StageStep.TrueFalseQuestion(
                    id = "s2.p1",
                    promptPl = "Możesz przejechać na rowerze przez przejście oznaczone samym znakiem D-6.",
                    statementIsTrue = false,
                    trueLabelPl = "Można",
                    falseLabelPl = "Nie można",
                    explanationPl = "Nie można! Przy D-6 musisz zejść z roweru i go przeprowadzić.",
                    displaySignId = "pl.sign.d_6"
                ),
                StageStep.FindSignQuestion(
                    id = "s2.p2",
                    promptPl = "Dotknij znaku, który oznacza miejsce dla samych rowerzystów (przejazd rowerowy).",
                    optionSignIds = listOf("pl.sign.d_6", "pl.sign.d_6a", "pl.sign.d_6b", "pl.sign.a_16"),
                    correctSignId = "pl.sign.d_6a",
                    explanationPl = "D-6a pokazuje tylko symbol roweru w niebieskim kwadracie."
                ),
                // Checkpoint
                StageStep.ChoiceQuestion(
                    id = "s2.c1",
                    promptPl = "Sprawdzian: widzisz znak D-6b. Jak postępujesz?",
                    options = listOf(
                        AnswerOption("a", "Jadę po części dla rowerzystów i obserwuję jezdnię"),
                        AnswerOption("b", "Jadę po białych pasach między pieszymi"),
                        AnswerOption("c", "Jadę jak najszybciej bez rozglądania się")
                    ),
                    correctOptionId = "a",
                    explanationPl = "D-6b oznacza przejście dla pieszych obok przejazdu rowerowego — trzymasz się części dla rowerów.",
                    displaySignId = "pl.sign.d_6b",
                    isCheckpoint = true
                ),
                StageStep.FindSignQuestion(
                    id = "s2.c2",
                    promptPl = "Sprawdzian: który znak ostrzega kierowcę z daleka (trójkąt), że przed nim jest przejście dla pieszych?",
                    optionSignIds = listOf("pl.sign.d_6", "pl.sign.a_16", "pl.sign.d_6a", "pl.sign.a_24"),
                    correctSignId = "pl.sign.a_16",
                    explanationPl = "A-16 to trójkąt ostrzegawczy przed przejściem dla pieszych. D-6 stoi dopiero przy samej zebrze.",
                    isCheckpoint = true
                ),
                StageStep.TrueFalseQuestion(
                    id = "s2.c3",
                    promptPl = "Sprawdzian: przy znaku D-6a możesz przejechać na rowerze po sprawdzeniu, czy jest bezpiecznie.",
                    statementIsTrue = true,
                    trueLabelPl = "Prawda",
                    falseLabelPl = "Fałsz",
                    explanationPl = "Prawda! D-6a to przejazd przeznaczony dla rowerzystów.",
                    displaySignId = "pl.sign.d_6a",
                    isCheckpoint = true
                )
            )
        ),
        LearningStage(
            id = "stage.1.priority",
            order = 3,
            titlePl = "STOP, ustąp i główna",
            subtitlePl = "A-7, B-20 STOP, D-1, D-2 i tabliczka T-6a",
            badgeLabelPl = "ETAP 3",
            estimatedMinutes = 3,
            kind = StageNodeKind.LESSON,
            steps = listOf(
                StageStep.TheoryCard(
                    id = "s3.t1",
                    signId = "pl.sign.a_7",
                    headingPl = "A-7: Ustąp pierwszeństwa",
                    tipPl = "Odwrócony trójkąt. Zwalniasz i przepuszczasz pojazdy na głównej drodze. Zatrzymujesz się, gdy ktoś jedzie.",
                    mistakePl = "A-7 nie wymaga zawsze pełnego STOP — ale musisz być gotowy zahamować."
                ),
                StageStep.TheoryCard(
                    id = "s3.t2",
                    signId = "pl.sign.b_20",
                    headingPl = "B-20: STOP",
                    tipPl = "Czerwony ośmiokąt! Zawsze zatrzymujesz koła do zera — nawet jeśli droga wygląda na pustą.",
                    mistakePl = "Samo zwolnienie przy STOP jest błędem na egzaminie i na drodze."
                ),
                StageStep.TheoryCard(
                    id = "s3.t3",
                    signId = "pl.sign.d_1",
                    headingPl = "D-1 i D-2: Droga z pierwszeństwem",
                    tipPl = "Żółty romb (D-1) daje ci pierwszeństwo na skrzyżowaniu. Przekreślony romb (D-2) kończy ten przywilej.",
                    mistakePl = "Zawsze patrz, czy pod D-1 nie ma tabliczki T-6a (łamane pierwszeństwo)!"
                ),
                StageStep.TrueFalseQuestion(
                    id = "s3.p1",
                    promptPl = "Przy znaku B-20 STOP wystarczy zwolnić, jeśli nie widzisz żadnego samochodu.",
                    statementIsTrue = false,
                    explanationPl = "Fałsz! Znak STOP zawsze wymaga całkowitego zatrzymania kół.",
                    displaySignId = "pl.sign.b_20"
                ),
                StageStep.FindSignQuestion(
                    id = "s3.p2",
                    promptPl = "Wskaż znak, który kończy drogę z pierwszeństwem.",
                    optionSignIds = listOf("pl.sign.d_1", "pl.sign.d_2", "pl.sign.a_7", "pl.sign.b_20"),
                    correctSignId = "pl.sign.d_2",
                    explanationPl = "D-2 to żółty romb przekreślony czarnym pasem — koniec drogi z pierwszeństwem."
                ),
                // Checkpoint
                StageStep.ChoiceQuestion(
                    id = "s3.c1",
                    promptPl = "Sprawdzian: czym różni się B-20 STOP od trójkąta A-7?",
                    options = listOf(
                        AnswerOption("a", "STOP wymaga zawsze pełnego zatrzymania, a A-7 — wtedy, gdy jadą inne pojazdy"),
                        AnswerOption("b", "Niczym — oba znaczą dokładnie to samo"),
                        AnswerOption("c", "Przy A-7 zatrzymujesz się zawsze, a przy STOP nie musisz")
                    ),
                    correctOptionId = "a",
                    explanationPl = "Dokładnie tak! B-20 = obowiązkowy stop do zera; A-7 = ustąp pierwszeństwa.",
                    displaySignId = "pl.sign.b_20",
                    isCheckpoint = true
                ),
                StageStep.FindSignQuestion(
                    id = "s3.c2",
                    promptPl = "Sprawdzian: dotknij znaku „droga z pierwszeństwem”.",
                    optionSignIds = listOf("pl.sign.a_7", "pl.sign.d_1", "pl.sign.d_2", "pl.sign.t_6a"),
                    correctSignId = "pl.sign.d_1",
                    explanationPl = "D-1 to żółty romb bez przekreślenia.",
                    isCheckpoint = true
                ),
                StageStep.TrueFalseQuestion(
                    id = "s3.c3",
                    promptPl = "Sprawdzian: tabliczka T-6a pod znakiem D-1 pokazuje rzeczywisty przebieg drogi z pierwszeństwem (np. na zakręcie).",
                    statementIsTrue = true,
                    explanationPl = "Prawda! Gruba linia na tabliczce T-6a pokazuje, którędy biegnie główna droga.",
                    displaySignId = "pl.sign.t_6a",
                    isCheckpoint = true
                ),
                StageStep.ChoiceQuestion(
                    id = "s3.c4",
                    promptPl = "Sprawdzian: jedziesz drogą z A-7, z głównej nadjeżdża samochód. Co robisz?",
                    options = listOf(
                        AnswerOption("a", "Zwalniam lub zatrzymuję się i przepuszczam samochód"),
                        AnswerOption("b", "Jadę pierwszy, bo jestem na rowerze"),
                        AnswerOption("c", "Trąbię i przyspieszam")
                    ),
                    correctOptionId = "a",
                    explanationPl = "Przy A-7 ustępujesz pierwszeństwa wszystkim pojazdom na drodze głównej.",
                    displaySignId = "pl.sign.a_7",
                    isCheckpoint = true
                )
            )
        ),
        LearningStage(
            id = "stage.1.boss_intersections",
            order = 4,
            titlePl = "Wyzwanie: Pierwsze skrzyżowania",
            subtitlePl = "Sprawdź znaki na żywych mapach: A-7 vs D-1 oraz B-20 STOP",
            badgeLabelPl = "WYZWANIE",
            estimatedMinutes = 3,
            kind = StageNodeKind.BOSS,
            steps = listOf(
                StageStep.TheoryCard(
                    id = "s4.t1",
                    signId = "pl.sign.b_20",
                    headingPl = "Czas na finał rozdziału!",
                    tipPl = "Na dwóch interaktywnych skrzyżowaniach wskaż prawidłową kolejność. Przy STOP najpierw kliknij linię zatrzymania!",
                    mistakePl = "Dotykaj znaków na mapie, jeśli chcesz sobie przypomnieć ich znaczenie."
                ),
                StageStep.IntersectionChallenge(
                    id = "s4.c1",
                    scenarioId = "intersection.priority_a7_vs_d1",
                    promptPl = "Mapa 1/2: Kto przejedzie pierwszy przy znakach D-1 i A-7?",
                    isCheckpoint = true
                ),
                StageStep.IntersectionChallenge(
                    id = "s4.c2",
                    scenarioId = "intersection.stop_b20",
                    promptPl = "Mapa 2/2: Przed tobą STOP! Najpierw zatrzymaj rower, a potem wskaż kolejność.",
                    isCheckpoint = true
                ),
                StageStep.ChoiceQuestion(
                    id = "s4.c3",
                    promptPl = "Finałowe pytanie: co robisz jako PIERWSZE przed znakiem B-20 STOP?",
                    options = listOf(
                        AnswerOption("a", "Zatrzymuję się całkowicie przed linią zatrzymania"),
                        AnswerOption("b", "Wjeżdżam powoli na środek skrzyżowania"),
                        AnswerOption("c", "Rozpędzam się, żeby szybko przejechać")
                    ),
                    correctOptionId = "a",
                    explanationPl = "Brawo! Zawsze zatrzymujesz koła do zera przed linią i upewniasz się, że droga jest wolna.",
                    displaySignId = "pl.sign.b_20",
                    isCheckpoint = true
                ),
                StageStep.TrueFalseQuestion(
                    id = "s4.c4",
                    promptPl = "Finałowe pytanie: pojazd na drodze z D-1 ma pierwszeństwo przed pojazdem z A-7.",
                    statementIsTrue = true,
                    explanationPl = "Zgadza się! D-1 daje pierwszeństwo, a A-7 nakazuje je ustąpić.",
                    displaySignId = "pl.sign.d_1",
                    isCheckpoint = true
                )
            )
        )
    )
}
