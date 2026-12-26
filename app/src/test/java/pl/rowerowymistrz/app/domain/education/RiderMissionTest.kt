package pl.rowerowymistrz.app.domain.education

import org.junit.Assert.*
import org.junit.Test

class RiderMissionTest {
    private val missions = RiderMission.missions
    private val checked = RiderStep(left = true, right = true)

    @Test fun everyIntersectionHasTheExpectedSignStackAndManeuver() {
        val expected = listOf(
            "equal_right_hand|A-5|STRAIGHT|car_east,you",
            "equal_free_right||STRAIGHT|you,car_west",
            "priority_a7_vs_d1|A-7|RIGHT|car_west,you",
            "stop_b20|B-20|RIGHT|you",
            "bent_priority_t6a|D-1,T-6a|STRAIGHT|car_east,you",
            "roundabout_c12_a7|A-7,C-12|RIGHT|car_circ,you",
            "traffic_lights_s2|D-6|RIGHT|ped,you",
            "tram_and_left_turn|A-21|LEFT|tram,you",
            "equal_three_vehicles|A-5|STRAIGHT|car_east,you,car_west",
            "priority_three_vehicles|A-7|LEFT|car_west,car_north,you"
        )
        assertEquals(expected, missions.map { m ->
            listOf(m.scenario.id.removePrefix("intersection."), m.signsAt(CompassDirection.SOUTH).joinToString(","),
                m.cyclist.turn.name, m.order.joinToString(",") { it.id }).joinToString("|")
        })
        assertEquals(listOf(2, 3, 9), missions.indices.filter { missions[it].signsAt(CompassDirection.WEST) == listOf("D-1") })
        assertEquals(listOf("A-7"), missions.last().signsAt(CompassDirection.NORTH))
        assertEquals(listOf("D-1", "T-6a"), missions[4].signsAt(CompassDirection.EAST))
        assertEquals(IntersectionLayout.T_JUNCTION, missions[3].spec.layout)
        assertEquals(IntersectionLayout.ROUNDABOUT, missions[5].spec.layout)
        assertTrue(missions[6].arrow && missions[6].spec.hasPedestrianCrossingSouth)
        for (m in missions) {
            assertEquals(m.spec.participants.toSet(), m.order.toSet())
            assertEquals(m.spec.participants.size, m.order.size)
            for (side in CompassDirection.entries) {
                val codes = m.signsAt(side)
                assertEquals(codes.distinct(), codes)
                codes.forEach { assertNotNull(it, RoadSignSvgAssets.pathFor(it)) }
            }
        }
    }

    @Test fun noSkippingStopOrLooking() {
        assertEquals(listOf(3, 6), missions.indices.filter { missions[it].stop })
        for (m in missions) {
            if (m.stop) {
                assertEquals(RiderPhase.LOOK, m.choose(checked, m.order.first().id).phase)
                assertEquals(false, m.halt(checked).left)
                assertEquals(false, m.halt(checked).right)
            }
            for (s in listOf(RiderStep(), RiderStep(left = true), RiderStep(right = true))) {
                assertEquals(RiderPhase.LOOK, m.choose(s.copy(stopped = m.stop), m.order.first().id).phase)
            }
        }
    }

    @Test fun exactlyOneCorrectActionAtEachDecisionAndNoDoubleTaps() {
        for (m in missions) {
            var s = m.halt(RiderStep())
            for (p in m.order) {
                s = s.copy(left = true, right = true)
                val options = m.order.filter { m.choose(s, it.id).phase != RiderPhase.LOOK }
                assertEquals(m.scenario.id, listOf(p), options)
                val moving = m.choose(s, p.id)
                assertEquals(moving, m.choose(moving, p.id))
                s = m.finishMotion(moving)
                if (p.isUserCyclist) break
                assertFalse(s.left || s.right)
            }
            assertEquals(RiderPhase.DONE, s.phase)
            assertEquals(s, m.choose(s, m.cyclist.id))
        }
    }

    @Test fun ambiguousApproachesAreDistinguished() {
        val m = missions.last()
        assertTrue(m.choose(checked, "car_north").note.contains("lewej"))
        val after = m.finishMotion(m.choose(checked, "car_west"))
        assertEquals(listOf("car_north"), m.remaining(after).map { it.id })
        assertTrue(m.choose(after.copy(left = true, right = true), "you").note.contains("naprzeciwka"))
        assertTrue(missions[1].observe(checked, 0).contains("bez znaków"))
        assertTrue(missions[6].observe(checked, 0).contains("Piesi"))
    }
}
