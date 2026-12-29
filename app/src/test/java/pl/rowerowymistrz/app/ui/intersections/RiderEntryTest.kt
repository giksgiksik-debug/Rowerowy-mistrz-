package pl.rowerowymistrz.app.ui.intersections

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import pl.rowerowymistrz.app.MainActivity

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RiderEntryTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @org.junit.Before fun skipWelcome() {
        ui.waitUntil(10000) { ui.onAllNodesWithTag("skipIntro").fetchSemanticsNodes().isNotEmpty() }
        ui.waitForIdle()
        ui.onNodeWithTag("launch").assertDoesNotExist()
        ui.onNodeWithTag("skipIntro").performScrollTo().performClick()
    }

    private fun tap(tag: String) {
        ui.onNodeWithTag(tag).assertIsDisplayed().performClick()
        ui.mainClock.advanceTimeBy(420)
        ui.waitForIdle()
    }

    private fun enter(landscape: Boolean) {
        ui.onNodeWithText("Skrzyżowania").performScrollTo().performClick()
        ui.waitForIdle()
        checkLayout(landscape)
    }

    private fun checkLayout(landscape: Boolean) {
        val scene = ui.onNodeWithTag("street").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val go = ui.onNodeWithTag("go").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val root = ui.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue(if (landscape) root.width > root.height else root.width < root.height)
        assertTrue(if (landscape) scene.right <= go.left else scene.bottom <= go.top)
        for (tag in listOf("exit", "look0", "look1", "look2", "feedback", "go", "street")) {
            val node = ui.onNodeWithTag(tag).assertIsDisplayed().fetchSemanticsNode()
            assertTrue(tag, node.boundsInRoot.width >= node.size.width - 2f &&
                node.boundsInRoot.height >= node.size.height - 2f)
        }
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun portraitThroughAllMissions() {
        enter(false)
        val toPass = listOf(listOf("car_east"), emptyList(), listOf("car_west"), emptyList(),
            listOf("car_east"), listOf("car_circ"), listOf("ped"), listOf("tram"),
            listOf("car_east"), listOf("car_west", "car_north"))
        toPass.forEachIndexed { index, before ->
            if (index == 3 || index == 6) tap("halt")
            for (id in before + "go") {
                tap("look0")
                tap("look2")
                tap(id)
                ui.mainClock.advanceTimeBy(3100)
                ui.waitForIdle()
            }
            ui.onNodeWithTag("again").assertIsDisplayed()
            if (index < toPass.lastIndex) tap("next")
        }
        tap("exit")
        ui.activityRule.scenario.recreate()
        ui.waitForIdle()
        ui.onNodeWithText("10/17 sytuacji").performScrollTo().assertIsDisplayed()
        enter(false)
        ui.onNodeWithText("11 / 17").assertIsDisplayed()
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.onNodeWithText("Skrzyżowania").assertExists()
    }

    @Test @Config(qualifiers = "w320dp-h568dp-port-mdpi")
    fun changeOrientationWhileCarIsMoving() {
        enter(false)
        tap("look0")
        tap("look2")
        ui.mainClock.autoAdvance = false
        ui.onNodeWithTag("car_east").performClick()
        ui.mainClock.advanceTimeBy(900)
        ui.onNodeWithTag("go").assertIsNotEnabled()
        ui.runOnUiThread { RuntimeEnvironment.setQualifiers("w568dp-h320dp-land-mdpi") }
        ui.activityRule.scenario.recreate()
        ui.mainClock.advanceTimeBy(100)
        ui.onNodeWithTag("go").assertIsNotEnabled()
        ui.mainClock.autoAdvance = true
        ui.mainClock.advanceTimeBy(2500)
        ui.waitForIdle()
        checkLayout(true)
        ui.onNodeWithText("Sprawdź ponownie obie strony.").assertIsDisplayed()
        ui.onNodeWithTag("car_east").assertDoesNotExist()
    }

    @Test @Config(qualifiers = "w640dp-h360dp-land-mdpi")
    fun landscapeAndActivityRecreation() {
        enter(true)
        tap("look0")
        ui.activityRule.scenario.recreate()
        ui.waitForIdle()
        ui.onNodeWithText("✓ Lewo").assertIsDisplayed()
        tap("look2")
        tap("car_east")
        ui.mainClock.advanceTimeBy(2700)
        ui.onNodeWithText("Sprawdź ponownie obie strony.").assertIsDisplayed()
        tap("look0")
        tap("look2")
        tap("go")
        ui.mainClock.advanceTimeBy(3100)
        tap("exit")
        ui.activityRule.scenario.recreate()
        enter(true)
        ui.onNodeWithText("2 / 17").assertIsDisplayed()
        tap("previousMission")
        tap("nextMission")
        ui.onNodeWithText("2 / 17").assertIsDisplayed()
        tap("exit")
    }
}
