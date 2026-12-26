package pl.rowerowymistrz.app.domain.education

enum class RiderPhase { LOOK, PASSING, CLEAR, RIDING, DONE }
enum class RiderDecision { CHECK_BOTH, YIELD, YOUR_TURN, PASS, RIDE, BUSY }

class RiderMission(val scenario: IntersectionScenario) {
    private val car = scenario.diagram.participants.single { it.kind == ParticipantKind.CAR }
    val fromRight = car.from == CompassDirection.EAST
    val hasWarning = scenario.diagram.signs.any {
        it.approach == CompassDirection.SOUTH && it.code == "A-5"
    }

    fun decide(phase: RiderPhase, left: Boolean, right: Boolean, go: Boolean): RiderDecision {
        if (phase == RiderPhase.CLEAR) return if (go) RiderDecision.RIDE else RiderDecision.YOUR_TURN
        if (phase != RiderPhase.LOOK) return RiderDecision.BUSY
        if (!left || !right) return RiderDecision.CHECK_BOTH
        val carFirst = car.id in scenario.diagram.movementPhases.first()
        return when {
            carFirst && go -> RiderDecision.YIELD
            carFirst -> RiderDecision.PASS
            go -> RiderDecision.RIDE
            else -> RiderDecision.YOUR_TURN
        }
    }

    companion object {
        val missions by lazy {
            listOf("intersection.equal_right_hand", "intersection.equal_free_right").map { id ->
                RiderMission(IntersectionCatalog.scenarios.single { it.id == id })
            }
        }
    }
}
