package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.*
import org.junit.Test

class RiderMissionTest {
    @Test fun bothDirectionsRequired() {
        for (mission in RiderMission.missions) {
            for (go in listOf(true, false)) {
                for ((left, right) in listOf(false to false, false to true, true to false)) {
                    assertEquals(RiderDecision.CHECK_BOTH, mission.decide(RiderPhase.LOOK, left, right, go))
                }
            }
        }
    }

    @Test fun yieldToRightThenRide() {
        val mission = RiderMission.missions.first()
        assertTrue(mission.fromRight && mission.hasWarning)
        assertEquals(RiderDecision.YIELD, mission.decide(RiderPhase.LOOK, true, true, true))
        assertEquals(RiderDecision.PASS, mission.decide(RiderPhase.LOOK, true, true, false))
        assertEquals(RiderDecision.RIDE, mission.decide(RiderPhase.CLEAR, true, true, true))
    }

    @Test fun carOnLeftWaits() {
        val mission = RiderMission.missions.last()
        assertFalse(mission.fromRight)
        assertEquals(RiderDecision.YOUR_TURN, mission.decide(RiderPhase.LOOK, true, true, false))
        assertEquals(RiderDecision.RIDE, mission.decide(RiderPhase.LOOK, true, true, true))
    }

    @Test fun ignoreActionsDuringMotionAndAfterCompletion() {
        for (phase in listOf(RiderPhase.PASSING, RiderPhase.RIDING, RiderPhase.DONE)) {
            for (go in listOf(true, false)) {
                assertEquals(RiderDecision.BUSY, RiderMission.missions.first().decide(phase, true, true, go))
            }
        }
    }
}
