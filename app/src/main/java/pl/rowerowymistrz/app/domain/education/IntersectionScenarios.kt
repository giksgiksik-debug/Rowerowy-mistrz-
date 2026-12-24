package pl.rowerowymistrz.app.domain.education

enum class IntersectionCategory(val labelPl: String) {
    EQUAL("Równorzędne"),
    PRIORITY_SIGNS("Znaki pierwszeństwa"),
    ROUNDABOUT("Rondo"),
    TRAFFIC_LIGHTS("Sygnalizacja i tramwaj"),
    CYCLIST_MANEUVERS("Manewry rowerzysty")
}

enum class IntersectionLayout {
    FOUR_WAY,
    T_JUNCTION,
    ROUNDABOUT
}

enum class CompassDirection {
    SOUTH,
    EAST,
    NORTH,
    WEST
}

enum class TurnIntent(val labelPl: String) {
    STRAIGHT("jedzie prosto"),
    LEFT("skręca w lewo"),
    RIGHT("skręca w prawo")
}

enum class ParticipantKind(val labelPl: String) {
    CYCLIST("Rowerzysta"),
    CAR("Samochód"),
    TRAM("Tramwaj"),
    PEDESTRIAN("Pieszy")
}

enum class PriorityRoadPattern {
    NONE_EQUAL,
    VERTICAL_MAIN,
    HORIZONTAL_MAIN,
    BENT_SOUTH_TO_EAST,
    ROUNDABOUT_CIRCULATING
}

data class DiagramParticipant(
    val id: String,
    val kind: ParticipantKind,
    val from: CompassDirection,
    val turn: TurnIntent,
    val labelPl: String,
    val isUserCyclist: Boolean = false
)

data class DiagramSign(
    val approach: CompassDirection,
    val code: String
)

data class DiagramSignal(
    val approach: CompassDirection,
    val stateLabelPl: String,
    val isGreen: Boolean,
    val hasGreenArrowRight: Boolean = false
)

enum class MapActionTargetKind {
    STOP_LINE,
    PARTICIPANT,
    CYCLIST_GO
}

data class InteractiveMapAction(
    val id: String,
    val kind: MapActionTargetKind,
    val targetParticipantId: String? = null,
    val labelPl: String
)

data class InteractiveMapStep(
    val promptPl: String,
    val correctActionId: String,
    val wrongFeedbackByActionId: Map<String, String> = emptyMap(),
    val stopsCyclistAtLine: Boolean = false
)

data class MapActionOutcome(
    val isCorrect: Boolean,
    val completedScenario: Boolean,
    val nextStepIndex: Int,
    val feedbackPl: String,
    val animateStopAtLine: Boolean,
    val animateFullPassage: Boolean
)

data class IntersectionDiagramSpec(
    val layout: IntersectionLayout,
    val priorityPattern: PriorityRoadPattern,
    val participants: List<DiagramParticipant>,
    val signs: List<DiagramSign> = emptyList(),
    val signals: List<DiagramSignal> = emptyList(),
    val hasPedestrianCrossingSouth: Boolean = false,
    val hasBikeCrossingSouth: Boolean = false,
    /** Ordered sets of participant IDs showing who proceeds first, then next. */
    val movementPhases: List<Set<String>> = emptyList()
)

data class IntersectionScenario(
    val id: String,
    val titlePl: String,
    val category: IntersectionCategory,
    val situationPl: String,
    val diagram: IntersectionDiagramSpec,
    val questionPromptPl: String,
    val options: List<AnswerOption>,
    val correctOptionIds: Set<String>,
    val stepByStepPl: List<String>,
    val explanationPl: String,
    val legalReference: String,
    val sourceIds: Set<String>,
    val mapActions: List<InteractiveMapAction> = emptyList(),
    val interactiveSteps: List<InteractiveMapStep> = emptyList()
) {
    init {
        require(id.isNotBlank() && titlePl.isNotBlank() && situationPl.isNotBlank())
        require(questionPromptPl.isNotBlank() && explanationPl.isNotBlank())
        require(options.size >= 2)
        require(options.map { it.id }.distinct().size == options.size)
        val optionIds = options.map { it.id }.toSet()
        require(correctOptionIds.size == 1 && optionIds.containsAll(correctOptionIds))
        require(stepByStepPl.isNotEmpty())
        require(sourceIds.isNotEmpty())
        val actionIds = mapActions.map { it.id }.toSet()
        require(actionIds.size == mapActions.size) { "Duplicate map action IDs in $id" }
        val participantIds = diagram.participants.map { it.id }.toSet()
        mapActions.forEach { action ->
            if (action.targetParticipantId != null) {
                require(action.targetParticipantId in participantIds) {
                    "Unknown participant ${action.targetParticipantId} in action ${action.id}"
                }
            }
        }
        interactiveSteps.forEach { step ->
            require(step.correctActionId in actionIds) {
                "Unknown correctActionId ${step.correctActionId} in $id"
            }
            require(actionIds.containsAll(step.wrongFeedbackByActionId.keys)) {
                "Unknown wrongFeedback action key in $id"
            }
        }
    }
}

object InteractiveMapEngine {
    fun evaluateAction(
        scenario: IntersectionScenario,
        stepIndex: Int,
        actionId: String
    ): MapActionOutcome {
        val step = scenario.interactiveSteps.getOrNull(stepIndex)
            ?: return MapActionOutcome(
                isCorrect = false,
                completedScenario = false,
                nextStepIndex = stepIndex,
                feedbackPl = scenario.explanationPl,
                animateStopAtLine = false,
                animateFullPassage = false
            )

        if (actionId == step.correctActionId) {
            val isLast = stepIndex + 1 >= scenario.interactiveSteps.size
            return MapActionOutcome(
                isCorrect = true,
                completedScenario = isLast,
                nextStepIndex = if (isLast) stepIndex else stepIndex + 1,
                feedbackPl = if (isLast) {
                    scenario.explanationPl
                } else {
                    "Świetnie! Rower zatrzymany przed linią. Teraz wykonaj kolejny krok na mapie."
                },
                animateStopAtLine = step.stopsCyclistAtLine,
                animateFullPassage = isLast
            )
        }

        val specificFeedback = step.wrongFeedbackByActionId[actionId]
            ?: scenario.explanationPl
        return MapActionOutcome(
            isCorrect = false,
            completedScenario = false,
            nextStepIndex = stepIndex,
            feedbackPl = specificFeedback,
            animateStopAtLine = false,
            animateFullPassage = false
        )
    }
}

data class TurnOrderOutcome(
    val isCorrect: Boolean,
    val completedScenario: Boolean,
    val nextClearedPhaseCount: Int,
    val stopCompleted: Boolean,
    val feedbackPl: String,
    val newlyClearedParticipantIds: Set<String> = emptySet(),
    val animatedPhaseIndex: Int? = null
)

/**
 * Turn-by-turn game engine where the learner taps STOP (when required) and then
 * picks participants in exact legal right-of-way order (1., 2., 3.).
 */
object TurnOrderGameEngine {
    fun requiresStopBeforeMoving(scenario: IntersectionScenario): Boolean {
        return scenario.interactiveSteps.any { it.stopsCyclistAtLine }
    }

    fun totalPhases(scenario: IntersectionScenario): Int {
        return scenario.diagram.movementPhases.size
    }

    fun clearedOrderByParticipant(
        scenario: IntersectionScenario,
        clearedPhaseCount: Int
    ): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        scenario.diagram.movementPhases.take(clearedPhaseCount).forEachIndexed { idx, ids ->
            ids.forEach { pid -> result[pid] = idx + 1 }
        }
        return result
    }

    fun currentPrompt(
        scenario: IntersectionScenario,
        stoppedAtLine: Boolean,
        clearedPhaseCount: Int
    ): String {
        if (requiresStopBeforeMoving(scenario) && !stoppedAtLine) {
            return scenario.interactiveSteps.firstOrNull { it.stopsCyclistAtLine }?.promptPl
                ?: "Najpierw zatrzymaj się przed linią STOP!"
        }
        val phases = totalPhases(scenario)
        if (clearedPhaseCount >= phases) {
            return "Brawo! Wszyscy przejechali bezpiecznie."
        }
        if (scenario.diagram.participants.size == 1) {
            return "Droga wolna — dotknij swojego roweru lub przycisku poniżej, aby ruszyć!"
        }
        val ordinal = clearedPhaseCount + 1
        return "Kto jedzie jako $ordinal.? Dotknij pojazdu na mapie lub poniżej!"
    }

    fun evaluateStop(
        scenario: IntersectionScenario,
        alreadyStopped: Boolean
    ): TurnOrderOutcome {
        if (!requiresStopBeforeMoving(scenario) || alreadyStopped) {
            return TurnOrderOutcome(
                isCorrect = false,
                completedScenario = false,
                nextClearedPhaseCount = 0,
                stopCompleted = alreadyStopped,
                feedbackPl = "Rower jest już zatrzymany przed linią. Teraz wybierz, kto jedzie pierwszy."
            )
        }
        return TurnOrderOutcome(
            isCorrect = true,
            completedScenario = false,
            nextClearedPhaseCount = 0,
            stopCompleted = true,
            feedbackPl = "Świetnie! Koła zatrzymane przed linią. Teraz wskaż, kto jedzie jako 1."
        )
    }

    fun evaluateParticipantPick(
        scenario: IntersectionScenario,
        stoppedAtLine: Boolean,
        clearedPhaseCount: Int,
        participantId: String
    ): TurnOrderOutcome {
        val phases = scenario.diagram.movementPhases
        if (clearedPhaseCount >= phases.size) {
            return TurnOrderOutcome(
                isCorrect = false,
                completedScenario = true,
                nextClearedPhaseCount = clearedPhaseCount,
                stopCompleted = stoppedAtLine,
                feedbackPl = scenario.explanationPl
            )
        }

        if (requiresStopBeforeMoving(scenario) && !stoppedAtLine) {
            val stopStep = scenario.interactiveSteps.firstOrNull { it.stopsCyclistAtLine }
            val matchingAction = scenario.mapActions.firstOrNull { it.targetParticipantId == participantId }
            val hint = matchingAction?.let { stopStep?.wrongFeedbackByActionId?.get(it.id) }
                ?: "Najpierw musisz zatrzymać się przed linią STOP!"
            return TurnOrderOutcome(
                isCorrect = false,
                completedScenario = false,
                nextClearedPhaseCount = clearedPhaseCount,
                stopCompleted = false,
                feedbackPl = hint
            )
        }

        val currentPhaseIds = phases[clearedPhaseCount]
        val participant = scenario.diagram.participants.firstOrNull { it.id == participantId }
        val clearedMap = clearedOrderByParticipant(scenario, clearedPhaseCount)

        if (participantId in clearedMap) {
            return TurnOrderOutcome(
                isCorrect = false,
                completedScenario = false,
                nextClearedPhaseCount = clearedPhaseCount,
                stopCompleted = stoppedAtLine,
                feedbackPl = "${participant?.labelPl ?: "Ten uczestnik"} już przejechał jako ${clearedMap[participantId]}."
            )
        }

        if (participantId in currentPhaseIds) {
            val nextCount = clearedPhaseCount + 1
            val isDone = nextCount >= phases.size
            val orderNum = clearedPhaseCount + 1
            val label = participant?.labelPl ?: "Uczestnik"
            val msg = when {
                isDone -> scenario.explanationPl
                else -> "Dobrze! Jako $orderNum. przejeżdża: $label. Teraz wskaż, kto jedzie jako ${orderNum + 1}."
            }
            return TurnOrderOutcome(
                isCorrect = true,
                completedScenario = isDone,
                nextClearedPhaseCount = nextCount,
                stopCompleted = stoppedAtLine,
                feedbackPl = msg,
                newlyClearedParticipantIds = currentPhaseIds,
                animatedPhaseIndex = clearedPhaseCount
            )
        }

        val matchingAction = scenario.mapActions.firstOrNull { it.targetParticipantId == participantId }
        val stepSpecific = if (clearedPhaseCount == 0) {
            scenario.interactiveSteps.firstOrNull { !it.stopsCyclistAtLine }
                ?.wrongFeedbackByActionId
                ?.get(matchingAction?.id)
        } else {
            null
        }
        val fallbackHint = stepSpecific
            ?: "Jeszcze nie teraz! ${participant?.labelPl ?: "Ten uczestnik"} musi ustąpić pierwszeństwa — sprawdź znaki i zasadę prawej ręki."

        return TurnOrderOutcome(
            isCorrect = false,
            completedScenario = false,
            nextClearedPhaseCount = clearedPhaseCount,
            stopCompleted = stoppedAtLine,
            feedbackPl = fallbackHint
        )
    }
}

object IntersectionCatalog {
    private val sourceIds = setOf("pl-traffic-law-pord", "pl-road-sign-regulation")

    val scenarios: List<IntersectionScenario> = listOf(
        IntersectionScenario(
            id = "intersection.equal_right_hand",
            titlePl = "Skrzyżowanie równorzędne — pojazd z prawej",
            category = IntersectionCategory.EQUAL,
            situationPl = "Dojeżdżasz rowerem od dołu (z południa) do skrzyżowania równorzędnego (znak A-5, brak znaków D-1/A-7). Chcesz jechać prosto. Z twojej prawej strony nadjeżdża samochód.",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.FOUR_WAY,
                priorityPattern = PriorityRoadPattern.NONE_EQUAL,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.STRAIGHT, "Ty (rower)", isUserCyclist = true),
                    DiagramParticipant("car_east", ParticipantKind.CAR, CompassDirection.EAST, TurnIntent.STRAIGHT, "Auto z prawej")
                ),
                signs = listOf(DiagramSign(CompassDirection.SOUTH, "A-5")),
                movementPhases = listOf(setOf("car_east"), setOf("you"))
            ),
            questionPromptPl = "Kto przejedzie przez skrzyżowanie jako pierwszy?",
            options = listOf(
                AnswerOption("car", "Samochód nadjeżdżający z prawej strony"),
                AnswerOption("cyclist", "Ty na rowerze, bo jedziesz prosto"),
                AnswerOption("both", "Oba pojazdy wjeżdżają jednocześnie")
            ),
            correctOptionIds = setOf("car"),
            stepByStepPl = listOf(
                "Sprawdź znaki: brak znaków D-1, A-7 i B-20 — to skrzyżowanie równorzędne.",
                "Zastosuj regułę prawej ręki: ustępujesz pojazdom nadjeżdżającym z twojej prawej strony.",
                "Samochód ze wschodu jest po twojej prawej stronie, więc przejeżdża pierwszy."
            ),
            explanationPl = "Na skrzyżowaniu równorzędnym obowiązuje zasada prawej ręki (Art. 25 ust. 1 PoRD). Ponieważ samochód nadjeżdża z twojej prawej strony, musisz mu ustąpić pierwszeństwa.",
            legalReference = "Art. 25 ust. 1 PoRD; § 5 rozporządzenia o znakach",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("yield_car_east", MapActionTargetKind.PARTICIPANT, "car_east", "Przepuść auto z prawej"),
                InteractiveMapAction("go_cyclist", MapActionTargetKind.CYCLIST_GO, "you", "Jedź pierwszy")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Dotknij na mapie, kto powinien przejechać pierwszy!",
                    correctActionId = "yield_car_east",
                    wrongFeedbackByActionId = mapOf(
                        "go_cyclist" to "Uwaga! To skrzyżowanie równorzędne — samochód nadjeżdża z twojej prawej strony, więc musisz go przepuścić."
                    )
                )
            )
        ),
        IntersectionScenario(
            id = "intersection.equal_free_right",
            titlePl = "Skrzyżowanie równorzędne — wolna prawa strona",
            category = IntersectionCategory.EQUAL,
            situationPl = "Jesteś na skrzyżowaniu równorzędnym i jedziesz prosto od dołu. Z twojej lewej strony (z zachodu) nadjeżdża samochód, a z prawej strony droga jest pusta.",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.FOUR_WAY,
                priorityPattern = PriorityRoadPattern.NONE_EQUAL,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.STRAIGHT, "Ty (rower)", isUserCyclist = true),
                    DiagramParticipant("car_west", ParticipantKind.CAR, CompassDirection.WEST, TurnIntent.STRAIGHT, "Auto z lewej")
                ),
                movementPhases = listOf(setOf("you"), setOf("car_west"))
            ),
            questionPromptPl = "Kto ma pierwszeństwo w tej sytuacji?",
            options = listOf(
                AnswerOption("cyclist", "Ty na rowerze — masz wolną prawą stronę"),
                AnswerOption("car", "Samochód, bo jest większy od roweru"),
                AnswerOption("wait", "Rowerzysta zawsze ustępuje samochodom")
            ),
            correctOptionIds = setOf("cyclist"),
            stepByStepPl = listOf(
                "To skrzyżowanie równorzędne bez znaków pierwszeństwa i bez świateł.",
                "Dla samochodu nadjeżdżającego z lewej strony to TY znajdujesz się po jego prawej stronie.",
                "Upewnij się wzrokowo, że kierowca zwalnia, i przejedź pierwszy."
            ),
            explanationPl = "Na skrzyżowaniu równorzędnym rowerzysta ma takie same prawa jak kierowca samochodu. Samochód ma cię po swojej prawej stronie, więc musi ustąpić ci pierwszeństwa.",
            legalReference = "Art. 25 ust. 1 PoRD",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("go_cyclist", MapActionTargetKind.CYCLIST_GO, "you", "Jedź pierwszy"),
                InteractiveMapAction("yield_car_west", MapActionTargetKind.PARTICIPANT, "car_west", "Przepuść auto z lewej")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Dotknij na mapie, kto ma pierwszeństwo i rusza pierwszy!",
                    correctActionId = "go_cyclist",
                    wrongFeedbackByActionId = mapOf(
                        "yield_car_west" to "Nie musisz ustępować! Masz wolną prawą stronę — to kierowca z lewej ma cię po swojej prawej stronie."
                    )
                )
            )
        ),
        IntersectionScenario(
            id = "intersection.priority_a7_vs_d1",
            titlePl = "Znak A-7 przed drogą z pierwszeństwem (D-1)",
            category = IntersectionCategory.PRIORITY_SIGNS,
            situationPl = "Dojeżdżasz rowerem od dołu i przed sobą widzisz znak A-7 (ustąp pierwszeństwa). Drogą poprzeczną z znakiem D-1 nadjeżdża samochód z lewej strony.",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.FOUR_WAY,
                priorityPattern = PriorityRoadPattern.HORIZONTAL_MAIN,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.RIGHT, "Ty (rower)", isUserCyclist = true),
                    DiagramParticipant("car_west", ParticipantKind.CAR, CompassDirection.WEST, TurnIntent.STRAIGHT, "Auto na D-1")
                ),
                signs = listOf(
                    DiagramSign(CompassDirection.SOUTH, "A-7"),
                    DiagramSign(CompassDirection.WEST, "D-1")
                ),
                movementPhases = listOf(setOf("car_west"), setOf("you"))
            ),
            questionPromptPl = "Jak powinien zachować się rowerzysta przed wjazdem na skrzyżowanie?",
            options = listOf(
                AnswerOption("yield", "Zwolnić i ustąpić pierwszeństwa samochodowi na drodze z D-1"),
                AnswerOption("go", "Jechać pierwszy, bo samochód jest z lewej strony"),
                AnswerOption("stop_always", "Zatrzymać się zawsze, nawet gdy droga jest zupełnie pusta")
            ),
            correctOptionIds = setOf("yield"),
            stepByStepPl = listOf(
                "Znaki pierwszeństwa są ważniejsze niż reguła prawej ręki.",
                "Masz znak A-7 — ustępujesz wszystkim pojazdom na drodze z pierwszeństwem (z lewej i z prawej).",
                "Przepuść auto jadące po drodze z D-1 i wjedź dopiero, gdy pas jest wolny."
            ),
            explanationPl = "Gdy przed wlotem stoi znak A-7, nie stosujesz reguły prawej ręki — ustępujesz pojazdom na drodze z pierwszeństwem niezależnie od tego, czy jadą z lewej, czy z prawej strony.",
            legalReference = "Art. 5 PoRD; § 5 rozporządzenia o znakach",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("yield_car_west", MapActionTargetKind.PARTICIPANT, "car_west", "Przepuść auto na D-1"),
                InteractiveMapAction("go_cyclist", MapActionTargetKind.CYCLIST_GO, "you", "Jedź pierwszy")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Masz znak A-7 — wskaż na mapie, kto przejeżdża pierwszy!",
                    correctActionId = "yield_car_west",
                    wrongFeedbackByActionId = mapOf(
                        "go_cyclist" to "Uwaga na znak A-7! Przed wlotem ustępujesz pojazdom jadącym drogą z pierwszeństwem (D-1)."
                    )
                )
            )
        ),
        IntersectionScenario(
            id = "intersection.stop_b20",
            titlePl = "Znak B-20 STOP przed wjazdem na skrzyżowanie",
            category = IntersectionCategory.PRIORITY_SIGNS,
            situationPl = "Przed skrzyżowaniem na twoim wlocie stoi ośmiokątny znak B-20 STOP. Z daleka widzisz, że droga poprzeczna (D-1) wydaje się pusta.",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.T_JUNCTION,
                priorityPattern = PriorityRoadPattern.HORIZONTAL_MAIN,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.RIGHT, "Ty (rower)", isUserCyclist = true)
                ),
                signs = listOf(
                    DiagramSign(CompassDirection.SOUTH, "B-20"),
                    DiagramSign(CompassDirection.WEST, "D-1")
                ),
                movementPhases = listOf(setOf("you"))
            ),
            questionPromptPl = "Co musisz zrobić przed wjazdem na skrzyżowanie?",
            options = listOf(
                AnswerOption("full_stop", "Całkowicie zatrzymać rower, rozejrzeć się i upewnić, że droga jest wolna"),
                AnswerOption("slow_down", "Wystarczy lekko zwolnić i przejechać bez zatrzymania"),
                AnswerOption("bell", "Zadzwonić dzwonkiem i wjechać")
            ),
            correctOptionIds = setOf("full_stop"),
            stepByStepPl = listOf(
                "Znak B-20 STOP oznacza bezwzględny zakaz wjazdu na skrzyżowanie bez zatrzymania się.",
                "Zatrzymaj koła roweru przed linią zatrzymania (lub w miejscu dobrej widoczności).",
                "Upewnij się w obu kierunkach i rusz bezpiecznie."
            ),
            explanationPl = "Znak B-20 STOP zawsze wymaga całkowitego zatrzymania pojazdu — nawet wtedy, gdy na drodze poprzecznej nie widać samochodów.",
            legalReference = "§ 21 rozporządzenia o znakach",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("stop_at_line", MapActionTargetKind.STOP_LINE, null, "Zatrzymaj się przed linią"),
                InteractiveMapAction("go_cyclist", MapActionTargetKind.CYCLIST_GO, "you", "Jedź w prawo")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Krok 1/2: Widzisz znak B-20 STOP. Co robisz przed wjazdem? Dotknij linii na drodze!",
                    correctActionId = "stop_at_line",
                    wrongFeedbackByActionId = mapOf(
                        "go_cyclist" to "STOP! Znak B-20 wymaga bezwzględnego zatrzymania kół przed linią, nawet gdy droga poprzeczna jest pusta."
                    ),
                    stopsCyclistAtLine = true
                ),
                InteractiveMapStep(
                    promptPl = "Krok 2/2: Koła zatrzymane i droga wolna — dotknij swojego roweru lub strzałki, aby pojechać!",
                    correctActionId = "go_cyclist"
                )
            )
        ),
        IntersectionScenario(
            id = "intersection.bent_priority_t6a",
            titlePl = "Łamane pierwszeństwo — tabliczka T-6a",
            category = IntersectionCategory.PRIORITY_SIGNS,
            situationPl = "Jedziesz od dołu drogą z pierwszeństwem (D-1), ale pod znakiem wisi tabliczka T-6a pokazująca, że droga z pierwszeństwem skręca w prawo (na wschód). Ty chcesz jechać prosto. Ze wschodu (z prawej) nadjeżdża samochód i też jedzie po drodze z pierwszeństwem prosto (na zachód).",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.FOUR_WAY,
                priorityPattern = PriorityRoadPattern.BENT_SOUTH_TO_EAST,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.STRAIGHT, "Ty (prosto z D-1)", isUserCyclist = true),
                    DiagramParticipant("car_east", ParticipantKind.CAR, CompassDirection.EAST, TurnIntent.STRAIGHT, "Auto z D-1 (z prawej)")
                ),
                signs = listOf(
                    DiagramSign(CompassDirection.SOUTH, "D-1 + T-6a"),
                    DiagramSign(CompassDirection.EAST, "D-1 + T-6a")
                ),
                movementPhases = listOf(setOf("car_east"), setOf("you"))
            ),
            questionPromptPl = "Kto ma pierwszeństwo między tobą a autem z prawej strony?",
            options = listOf(
                AnswerOption("car", "Samochód z prawej strony — obydwoje jesteście na drodze z pierwszeństwem, więc działa reguła prawej ręki"),
                AnswerOption("cyclist", "Ty, bo jedziesz prosto"),
                AnswerOption("nobody", "Nikt nie ma pierwszeństwa")
            ),
            correctOptionIds = setOf("car"),
            stepByStepPl = listOf(
                "Obaj uczestnicy znajdują się na drodze z pierwszeństwem (gruba linia na T-6a łączy dół i prawo).",
                "Między dwoma pojazdami na drodze z pierwszeństwem obowiązuje zasada prawej ręki.",
                "Auto nadjeżdża z twojej prawej strony, więc przejeżdża przed tobą."
            ),
            explanationPl = "Gdy obaj kierujący wjeżdżają z odcinków oznaczonych jako droga z pierwszeństwem (gruba linia na T-6a), o kolejności między nimi decyduje zasada prawej ręki.",
            legalReference = "§ 2 ust. 5 i § 43 rozporządzenia o znakach; Art. 25 PoRD",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("yield_car_east", MapActionTargetKind.PARTICIPANT, "car_east", "Przepuść auto z prawej"),
                InteractiveMapAction("go_cyclist", MapActionTargetKind.CYCLIST_GO, "you", "Jedź pierwszy")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Obaj jesteście na drodze z pierwszeństwem (T-6a). Dotknij na mapie, kto jedzie pierwszy!",
                    correctActionId = "yield_car_east",
                    wrongFeedbackByActionId = mapOf(
                        "go_cyclist" to "Między dwoma pojazdami na drodze z pierwszeństwem działa reguła prawej ręki — auto z prawej jedzie pierwsze."
                    )
                )
            )
        ),
        IntersectionScenario(
            id = "intersection.roundabout_c12_a7",
            titlePl = "Rondo ze znakami C-12 i A-7",
            category = IntersectionCategory.ROUNDABOUT,
            situationPl = "Zbliżasz się rowerem do ronda oznaczonego znakami C-12 (ruch okrężny) oraz A-7 (ustąp pierwszeństwa). Po obwiedni ronda z twojej lewej strony jedzie już samochód.",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.ROUNDABOUT,
                priorityPattern = PriorityRoadPattern.ROUNDABOUT_CIRCULATING,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.RIGHT, "Ty (przed rondem)", isUserCyclist = true),
                    DiagramParticipant("car_circ", ParticipantKind.CAR, CompassDirection.WEST, TurnIntent.STRAIGHT, "Auto na rondzie")
                ),
                signs = listOf(DiagramSign(CompassDirection.SOUTH, "C-12 + A-7")),
                movementPhases = listOf(setOf("car_circ"), setOf("you"))
            ),
            questionPromptPl = "Kto ma pierwszeństwo przed wjazdem na rondo?",
            options = listOf(
                AnswerOption("on_roundabout", "Samochód znajdujący się już na rondzie"),
                AnswerOption("entering", "Rowerzysta wjeżdżający na rondo"),
                AnswerOption("turn_left", "Rowerzysta może wjechać na rondo pod prąd w lewo")
            ),
            correctOptionIds = setOf("on_roundabout"),
            stepByStepPl = listOf(
                "Znak A-7 przed rondem oznacza, że wjeżdżający ustępuje pojazdom już jadącym po rondzie.",
                "Po rondzie zawsze poruszamy się w kierunku przeciwnym do ruchu wskazówek zegara (w prawo wokół wyspy).",
                "Przepuść auto z lewej strony i dopiero wtedy wjedź na rondo."
            ),
            explanationPl = "Kombinacja C-12 + A-7 oznacza, że pierwszeństwo mają pojazdy znajdujące się już na skrzyżowaniu o ruchu okrężnym. Zawsze jedziesz w prawo wokół wyspy.",
            legalReference = "§ 5 i § 36 rozporządzenia o znakach",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("yield_car_circ", MapActionTargetKind.PARTICIPANT, "car_circ", "Przepuść auto na rondzie"),
                InteractiveMapAction("go_cyclist", MapActionTargetKind.CYCLIST_GO, "you", "Wjedź pierwszy na rondo")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Przed rondem stoją C-12 i A-7. Dotknij na mapie, kto ma pierwszeństwo!",
                    correctActionId = "yield_car_circ",
                    wrongFeedbackByActionId = mapOf(
                        "go_cyclist" to "Uwaga na A-7 przed rondem! Wjeżdżający na rondo ustępuje pojazdom, które już po nim jadą."
                    )
                )
            )
        ),
        IntersectionScenario(
            id = "intersection.traffic_lights_s2",
            titlePl = "Sygnalizacja świetlna i zielona strzałka S-2",
            category = IntersectionCategory.TRAFFIC_LIGHTS,
            situationPl = "Dojeżdżasz do skrzyżowania ze światłami. Na sygnalizatorze pali się czerwone światło, ale świeci się też zielona strzałka warunkowa S-2 w prawo. Przed pasami idą piesi.",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.FOUR_WAY,
                priorityPattern = PriorityRoadPattern.NONE_EQUAL,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.RIGHT, "Ty (skręt w prawo)", isUserCyclist = true),
                    DiagramParticipant("ped", ParticipantKind.PEDESTRIAN, CompassDirection.EAST, TurnIntent.LEFT, "Piesi na przejściu")
                ),
                signals = listOf(
                    DiagramSignal(CompassDirection.SOUTH, "Czerwone + S-2 ↗", isGreen = false, hasGreenArrowRight = true)
                ),
                hasPedestrianCrossingSouth = true,
                movementPhases = listOf(setOf("ped"), setOf("you"))
            ),
            questionPromptPl = "Co musisz zrobić przy zielonej strzałce S-2?",
            options = listOf(
                AnswerOption("stop_yield", "Zatrzymać się przed sygnalizatorem, ustąpić pieszym i innym pojazdom, a potem skręcić"),
                AnswerOption("go_no_stop", "Skręcić od razu bez zatrzymywania się"),
                AnswerOption("go_straight", "Można też jechać prosto mimo czerwonego światła")
            ),
            correctOptionIds = setOf("stop_yield"),
            stepByStepPl = listOf(
                "Zielona strzałka S-2 zezwala na skręt tylko w kierunku strzałki i nie daje pierwszeństwa.",
                "Najpierw musisz całkowicie zatrzymać się przed sygnalizatorem.",
                "Następnie ustępujesz pieszym na przejściu oraz pojazdom mającym zielone światło."
            ),
            explanationPl = "Sygnalizator S-2 z zieloną strzałką wymaga bezwzględnego zatrzymania się przed sygnalizatorem i ustąpienia pierwszeństwa pieszym oraz pojazdom, dla których ruch jest otwarty.",
            legalReference = "§ 96 rozporządzenia o znakach i sygnałach drogowych",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("stop_at_line", MapActionTargetKind.STOP_LINE, null, "Zatrzymaj się przed linią"),
                InteractiveMapAction("yield_ped", MapActionTargetKind.PARTICIPANT, "ped", "Przepuść pieszych"),
                InteractiveMapAction("go_cyclist", MapActionTargetKind.CYCLIST_GO, "you", "Skręć od razu")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Krok 1/2: Pali się czerwone + zielona strzałka S-2. Co robisz najpierw? Dotknij linii zatrzymania!",
                    correctActionId = "stop_at_line",
                    wrongFeedbackByActionId = mapOf(
                        "go_cyclist" to "Przy zielonej strzałce S-2 musisz najpierw zatrzymać się przed sygnalizatorem!",
                        "yield_ped" to "Dobrze myślisz o pieszych, ale przed strzałką S-2 najpierw musisz zatrzymać się przed linią!"
                    ),
                    stopsCyclistAtLine = true
                ),
                InteractiveMapStep(
                    promptPl = "Krok 2/2: Zatrzymałeś się! Teraz wskaż na mapie, komu ustępujesz przed skrętem w prawo!",
                    correctActionId = "yield_ped",
                    wrongFeedbackByActionId = mapOf(
                        "go_cyclist" to "Nie jedź jeszcze! Na pasach idą piesi — przy strzałce S-2 mają pierwszeństwo."
                    )
                )
            )
        ),
        IntersectionScenario(
            id = "intersection.tram_and_left_turn",
            titlePl = "Tramwaj i skręt w lewo na skrzyżowaniu",
            category = IntersectionCategory.TRAFFIC_LIGHTS,
            situationPl = "Na skrzyżowaniu równorzędnym (bez działających świateł i bez znaków pierwszeństwa) jedziesz rowerem od dołu i chcesz skręcić w lewo. Z naprzeciwka (z północy) jedzie tramwaj prosto.",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.FOUR_WAY,
                priorityPattern = PriorityRoadPattern.NONE_EQUAL,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.LEFT, "Ty (skręt w lewo)", isUserCyclist = true),
                    DiagramParticipant("tram", ParticipantKind.TRAM, CompassDirection.NORTH, TurnIntent.STRAIGHT, "Tramwaj z naprzeciwka")
                ),
                signs = listOf(DiagramSign(CompassDirection.SOUTH, "A-21")),
                movementPhases = listOf(setOf("tram"), setOf("you"))
            ),
            questionPromptPl = "Kto ma pierwszeństwo przed skrętem w lewo?",
            options = listOf(
                AnswerOption("tram", "Tramwaj jadący z naprzeciwka — musisz go przepuścić"),
                AnswerOption("cyclist", "Rowerzysta skręcający w lewo"),
                AnswerOption("faster", "Ten, kto szybciej wjedzie na tory")
            ),
            correctOptionIds = setOf("tram"),
            stepByStepPl = listOf(
                "Skręcając w lewo, przecinasz tor ruchu pojazdów nadjeżdżających z przeciwka — musisz im ustąpić (Art. 25 ust. 1 PoRD).",
                "Dodatkowo tramwaj ma bardzo długą drogę hamowania, a na skrzyżowaniu równorzędnym ma pierwszeństwo przed innymi pojazdami.",
                "Zatrzymaj się bezpiecznie przed torowiskiem, przepuść tramwaj i dopiero potem dokończ skręt."
            ),
            explanationPl = "Skręcając w lewo, ustępujesz pojazdom jadącym z przeciwnego kierunku na wprost lub w prawo. Ponadto tramwaj na skrzyżowaniu równorzędnym ma pierwszeństwo bez względu na stronę, z której nadjeżdża.",
            legalReference = "Art. 25 ust. 1 i 2 PoRD",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("yield_tram", MapActionTargetKind.PARTICIPANT, "tram", "Przepuść tramwaj"),
                InteractiveMapAction("go_cyclist", MapActionTargetKind.CYCLIST_GO, "you", "Skręć pierwszy w lewo")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Skręcasz w lewo przed torem tramwaju. Dotknij na mapie, kto przejeżdża pierwszy!",
                    correctActionId = "yield_tram",
                    wrongFeedbackByActionId = mapOf(
                        "go_cyclist" to "Niebezpiecznie! Skręcając w lewo, ustępujesz pojazdom z przeciwka — a tramwaj ma pierwszeństwo i długą drogę hamowania."
                    )
                )
            )
        ),
        IntersectionScenario(
            id = "intersection.equal_three_vehicles",
            titlePl = "Równorzędne — ustal kolejność trzech pojazdów",
            category = IntersectionCategory.EQUAL,
            situationPl = "Skrzyżowanie równorzędne ze znakiem A-5. Od dołu (z południa) jedziesz prosto. Z twojej prawej (ze wschodu) i z lewej (z zachodu) nadjeżdżają dwa samochody prosto. Północny wlot jest pusty.",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.FOUR_WAY,
                priorityPattern = PriorityRoadPattern.NONE_EQUAL,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.STRAIGHT, "Ty (rower)", isUserCyclist = true),
                    DiagramParticipant("car_east", ParticipantKind.CAR, CompassDirection.EAST, TurnIntent.STRAIGHT, "Auto z prawej"),
                    DiagramParticipant("car_west", ParticipantKind.CAR, CompassDirection.WEST, TurnIntent.STRAIGHT, "Auto z lewej")
                ),
                signs = listOf(DiagramSign(CompassDirection.SOUTH, "A-5")),
                movementPhases = listOf(setOf("car_east"), setOf("you"), setOf("car_west"))
            ),
            questionPromptPl = "W jakiej kolejności przejadą pojazdy?",
            options = listOf(
                AnswerOption("e_y_w", "1. Auto z prawej, 2. Ty na rowerze, 3. Auto z lewej"),
                AnswerOption("y_e_w", "1. Ty na rowerze, 2. Auto z prawej, 3. Auto z lewej"),
                AnswerOption("w_y_e", "1. Auto z lewej, 2. Ty na rowerze, 3. Auto z prawej")
            ),
            correctOptionIds = setOf("e_y_w"),
            stepByStepPl = listOf(
                "Szukamy pojazdu z wolną prawą stroną — to auto ze wschodu (północ jest pusta). Jedzie jako 1.",
                "Gdy auto ze wschodu odjedzie, twoja prawa strona robi się wolna — jedziesz jako 2.",
                "Auto z zachodu ustępowało tobie po swojej prawej stronie, więc przejeżdża jako 3."
            ),
            explanationPl = "Na skrzyżowaniu równorzędnym zawsze szukaj uczestnika, który ma wolną prawą stronę: 1. auto ze wschodu, 2. ty na rowerze, 3. auto z zachodu.",
            legalReference = "Art. 25 ust. 1 PoRD; § 5 rozporządzenia o znakach",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("pick_east", MapActionTargetKind.PARTICIPANT, "car_east", "Auto z prawej"),
                InteractiveMapAction("pick_you", MapActionTargetKind.CYCLIST_GO, "you", "Ty (rower)"),
                InteractiveMapAction("pick_west", MapActionTargetKind.PARTICIPANT, "car_west", "Auto z lewej")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Kto jedzie jako 1.? Szukaj wolnej prawej strony!",
                    correctActionId = "pick_east",
                    wrongFeedbackByActionId = mapOf(
                        "pick_you" to "Po twojej prawej stronie stoi jeszcze auto ze wschodu — musisz je przepuścić.",
                        "pick_west" to "Auto z zachodu ma po swojej prawej stronie ciebie! Poszukaj pojazdu z pustą prawą stroną."
                    )
                )
            )
        ),
        IntersectionScenario(
            id = "intersection.priority_three_vehicles",
            titlePl = "Znaki D-1 i A-7 — kolejność trzech pojazdów",
            category = IntersectionCategory.PRIORITY_SIGNS,
            situationPl = "Pozioma droga ma pierwszeństwo (D-1). Zarówno ty (od dołu, skręt w lewo), jak i auto z naprzeciwka (od góry, prosto) macie znak A-7. Z lewej strony po drodze z D-1 jedzie auto prosto.",
            diagram = IntersectionDiagramSpec(
                layout = IntersectionLayout.FOUR_WAY,
                priorityPattern = PriorityRoadPattern.HORIZONTAL_MAIN,
                participants = listOf(
                    DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.LEFT, "Ty (skręt w lewo)", isUserCyclist = true),
                    DiagramParticipant("car_west", ParticipantKind.CAR, CompassDirection.WEST, TurnIntent.STRAIGHT, "Auto na D-1"),
                    DiagramParticipant("car_north", ParticipantKind.CAR, CompassDirection.NORTH, TurnIntent.STRAIGHT, "Auto z naprzeciwka")
                ),
                signs = listOf(
                    DiagramSign(CompassDirection.SOUTH, "A-7"),
                    DiagramSign(CompassDirection.NORTH, "A-7"),
                    DiagramSign(CompassDirection.WEST, "D-1")
                ),
                movementPhases = listOf(setOf("car_west"), setOf("car_north"), setOf("you"))
            ),
            questionPromptPl = "W jakiej kolejności przejadą pojazdy?",
            options = listOf(
                AnswerOption("w_n_y", "1. Auto na D-1, 2. Auto z naprzeciwka, 3. Ty (skręt w lewo)"),
                AnswerOption("w_y_n", "1. Auto na D-1, 2. Ty (skręt w lewo), 3. Auto z naprzeciwka"),
                AnswerOption("y_n_w", "1. Ty na rowerze, 2. Auto z naprzeciwka, 3. Auto na D-1")
            ),
            correctOptionIds = setOf("w_n_y"),
            stepByStepPl = listOf(
                "Najpierw jedzie pojazd na drodze z pierwszeństwem (D-1) — to auto z lewej. Jedzie jako 1.",
                "Ty i auto z naprzeciwka oboje macie A-7. Skręcając w lewo, przecinasz jego tor jazdy — musisz je przepuścić.",
                "Dlatego auto z naprzeciwka jedzie jako 2., a ty skręcasz w lewo jako 3."
            ),
            explanationPl = "Kolejność: 1. auto na drodze z D-1, 2. auto z naprzeciwka jadące prosto (ma też A-7, ale nie skręca w lewo), 3. ty skręcając w lewo (Art. 25 ust. 1 PoRD).",
            legalReference = "Art. 25 ust. 1 PoRD; § 5 i § 43 rozporządzenia o znakach",
            sourceIds = sourceIds,
            mapActions = listOf(
                InteractiveMapAction("pick_west", MapActionTargetKind.PARTICIPANT, "car_west", "Auto na D-1"),
                InteractiveMapAction("pick_north", MapActionTargetKind.PARTICIPANT, "car_north", "Auto z naprzeciwka"),
                InteractiveMapAction("pick_you", MapActionTargetKind.CYCLIST_GO, "you", "Ty (skręt w lewo)")
            ),
            interactiveSteps = listOf(
                InteractiveMapStep(
                    promptPl = "Kto jedzie jako 1.? Sprawdź, kto ma znak D-1!",
                    correctActionId = "pick_west",
                    wrongFeedbackByActionId = mapOf(
                        "pick_you" to "Masz znak A-7 — najpierw musi przejechać auto na drodze z pierwszeństwem (D-1).",
                        "pick_north" to "Auto z naprzeciwka też ma znak A-7 — ustępujecie drodze z D-1."
                    )
                )
            )
        )
    )
}
