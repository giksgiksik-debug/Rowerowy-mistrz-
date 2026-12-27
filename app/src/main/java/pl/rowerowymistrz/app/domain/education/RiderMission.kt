package pl.rowerowymistrz.app.domain.education

enum class RiderPhase { LOOK, PASSING, RIDING, DONE }

data class RiderStep(
    val phase: RiderPhase = RiderPhase.LOOK,
    val cleared: Int = 0,
    val stopped: Boolean = false,
    val left: Boolean = false,
    val right: Boolean = false,
    val note: String = ""
)

class RiderMission(val scenario: IntersectionScenario, val officer: OfficerCase? = null) {
    val spec = scenario.diagram
    val cyclist = spec.participants.single { it.isUserCyclist }
    val order = spec.movementPhases.map { phase -> spec.participants.single { it.id == phase.single() } }
    val stop = TurnOrderGameEngine.requiresStopBeforeMoving(scenario)
    val arrow = spec.signals.any { it.approach == CompassDirection.SOUTH && it.hasGreenArrowRight }
    val turn = when {
        spec.layout == IntersectionLayout.ROUNDABOUT -> "Pierwszy zjazd →"
        cyclist.turn == TurnIntent.LEFT -> "Skręcasz w lewo ←"
        cyclist.turn == TurnIntent.RIGHT -> "Skręcasz w prawo →"
        else -> "Jedziesz prosto ↑"
    }

    fun signsAt(side: CompassDirection) = spec.signs.filter { it.approach == side }
        .flatMap { it.code.split(" + ") }

    fun remaining(step: RiderStep) = order.drop(step.cleared).filterNot { it.isUserCyclist }

    fun label(p: DiagramParticipant) = when {
        p.isUserCyclist -> "Ty"
        p.kind == ParticipantKind.PEDESTRIAN -> "Piesi"
        p.kind == ParticipantKind.TRAM -> "Tramwaj"
        spec.layout == IntersectionLayout.ROUNDABOUT -> "Auto na rondzie"
        p.from == CompassDirection.NORTH -> "Auto z naprzeciwka"
        p.from == CompassDirection.WEST -> "Auto z lewej"
        else -> "Auto z prawej"
    }

    fun observe(step: RiderStep, view: Int): String {
        if (officer != null && view == 0) return officer.prompt
        val side = when (view) {
            -1 -> CompassDirection.WEST
            1 -> CompassDirection.EAST
            else -> CompassDirection.NORTH
        }
        val traffic = remaining(step).firstOrNull {
            if (it.kind == ParticipantKind.PEDESTRIAN) view == 0 else it.from == side
        }
        val signs = signsAt(if (view == 0) CompassDirection.SOUTH else side)
        val cue = when {
            view == 0 && arrow -> "S-2: czerwone i zielona strzałka w prawo."
            view == 0 && "T-6a" in signs -> "D-1 z T-6a: główna skręca w prawo."
            view == 0 && "A-5" in signs -> "A-5 ostrzega o skrzyżowaniu równorzędnym."
            view == 0 && "C-12" in signs -> "A-7 i C-12. Sprawdź, kto już jedzie po rondzie."
            view == 0 && "A-7" in signs -> "A-7: ustąp pierwszeństwa. Sprawdź drogę główną."
            view == 0 && "B-20" in signs -> "B-20: STOP. Co robisz przed linią?"
            view == 0 && "A-21" in signs -> "A-21: uwaga na tory."
            view == 0 && signs.isEmpty() -> "Równorzędne bez znaków. Sprawdź obie strony."
            view == 0 -> signs.joinToString(" + ") + "."
            signs.isNotEmpty() -> "Na bocznym wlocie: " + signs.joinToString(" + ") + "."
            else -> ""
        }
        val who = when {
            traffic != null -> label(traffic) + when {
                traffic.kind == ParticipantKind.PEDESTRIAN -> " na pasach."
                traffic.kind == ParticipantKind.TRAM -> " jedzie prosto."
                order.indexOf(traffic) > order.indexOf(cyclist) -> " czeka."
                else -> " jedzie."
            }
            view == 0 -> ""
            view < 0 -> "Z lewej wolne."
            else -> "Z prawej wolne."
        }
        return "$cue $who".trim()
    }

    fun halt(s: RiderStep): RiderStep {
        if (!stop || s.stopped || s.phase != RiderPhase.LOOK) return s
        return s.copy(stopped = true, left = false, right = false, note = "Koła stoją. Sprawdź obie strony.")
    }

    fun choose(s: RiderStep, id: String): RiderStep {
        if (s.phase != RiderPhase.LOOK) return s
        if (officer != null) {
            if (id !in setOf("wait", cyclist.id)) return s
            if (id !in scenario.correctOptionIds) return s.copy(note = officer.explanation)
            if (!officer.enter) return s.copy(phase = RiderPhase.DONE, note = "")
            if (!s.left || !s.right) return s.copy(note = "Przed wjazdem sprawdź obie strony.")
            return s.copy(phase = RiderPhase.RIDING, note = "")
        }
        if (order.none { it.id == id }) return s
        if (stop && !s.stopped) return s.copy(note = if (arrow)
            "Zatrzymaj się przed sygnalizatorem S-2." else "B-20: zatrzymaj się przed linią.")
        if (!s.left || !s.right) return s.copy(note = when {
            !s.left && !s.right -> "Spójrz w lewo i w prawo."
            !s.left -> "Spójrz jeszcze w lewo."
            else -> "Spójrz jeszcze w prawo."
        })
        val result = TurnOrderGameEngine.evaluateParticipantPick(scenario, s.stopped, s.cleared, id)
        if (!result.isCorrect) {
            val next = order[s.cleared]
            return s.copy(note = when {
                next.isUserCyclist -> "Teraz twoja kolej. Sprawdź, czy droga jest wolna."
                next.kind == ParticipantKind.PEDESTRIAN -> "Przepuść pieszych. Strzałka nie daje pierwszeństwa."
                next.kind == ParticipantKind.TRAM -> "Przed skrętem przepuść tramwaj."
                next.from == CompassDirection.NORTH -> "Skręcasz w lewo. Przepuść auto z naprzeciwka."
                spec.layout == IntersectionLayout.ROUNDABOUT -> "Ustąp autu jadącemu po rondzie."
                next.from == CompassDirection.WEST -> "Auto z lewej jest na drodze z pierwszeństwem."
                else -> "Przepuść auto z prawej."
            })
        }
        return s.copy(phase = if (id == cyclist.id) RiderPhase.RIDING else RiderPhase.PASSING, note = "")
    }

    fun finishMotion(s: RiderStep) = when (s.phase) {
        RiderPhase.PASSING -> RiderStep(cleared = s.cleared + 1, stopped = s.stopped,
            note = "Sprawdź ponownie obie strony.")
        RiderPhase.RIDING -> s.copy(phase = RiderPhase.DONE, cleared = order.size)
        else -> s
    }

    companion object {
        val missions by lazy { IntersectionCatalog.scenarios.map { RiderMission(it) } }
        val all by lazy { missions + OfficerCase.entries.map { RiderMission(it.scenario(), it) } }
    }
}
