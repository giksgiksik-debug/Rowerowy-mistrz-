package pl.rowerowymistrz.app.ui.officer

import android.graphics.Bitmap
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.drawToBitmap
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import pl.rowerowymistrz.app.MainActivity
import pl.rowerowymistrz.app.domain.education.OfficerCase
import pl.rowerowymistrz.app.domain.progress.SharedPreferencesProgressRepository
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = pl.rowerowymistrz.app.TestShop::class)
class OfficerFramesTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @org.junit.Before fun skipWelcome() {
        ui.waitUntil(10000) { ui.onAllNodesWithTag("skipIntro").fetchSemanticsNodes().isNotEmpty() }
        ui.waitForIdle()
        ui.onNodeWithTag("launch").assertDoesNotExist()
        ui.onNodeWithTag("skipIntro").performScrollTo().performClick()
    }

    private fun capture(name: String) {
        ui.waitForIdle()
        ui.runOnIdle {
            val root = ui.activity.findViewById<android.view.ViewGroup>(android.R.id.content)
            val image = (root.getChildAt(0) as ComposeView).drawToBitmap()
            val out = File("build/rider-frames").apply { mkdirs() }
            File(out, "police-$name.png").outputStream().use {
                check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
    }

    private fun tap(tag: String) {
        ui.onNodeWithTag(tag).performClick()
        ui.mainClock.advanceTimeBy(460)
        ui.waitForIdle()
    }

    private fun back() {
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.waitForIdle()
    }

    private fun scenes(prefix: String) {
        tap("signs")
        ui.onNodeWithText("Sygnały osoby kierującej ruchem").performScrollTo().performClick()
        repeat(9) {
            capture("$prefix-lesson-$it")
            if (it < 8) tap("poseNext")
        }
        back()
        back()
        tap("crossings")
        repeat(10) { tap("nextMission") }
        OfficerCase.entries.forEachIndexed { index, case ->
            ui.onNodeWithText("${11+index} / 17").assertIsDisplayed()
            capture("$prefix-street-$index")
            if (case.enter) {
                tap("look0")
                capture("$prefix-left-$index")
                tap("look2")
                capture("$prefix-right-$index")
                tap("look1")
            }
            tap(if (case.enter) "go" else "wait")
            ui.mainClock.advanceTimeBy(3200)
            ui.onNodeWithTag("again").assertIsDisplayed()
            if (index < 6) tap("next")
        }
        tap("exit")
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("7/17 sytuacji").assertExists()
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun portrait() = scenes("port")

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun landscape() = scenes("land")

    private fun exam(count: Int, mode: String, prefix: String) {
        tap("quiz")
        capture("$prefix-menu")
        ui.onNodeWithTag(mode).performScrollTo().performClick()
        repeat(count) { i ->
            ui.waitForIdle()
            ui.mainClock.advanceTimeBy(550)
            ui.onNodeWithText("Pytanie ${i+1} z $count").assertExists()
            ui.onNodeWithText("Poprawnie:", substring = true).assertDoesNotExist()
            ui.onNodeWithText("Twoja odpowiedź:", substring = true).assertDoesNotExist()
            check(SharedPreferencesProgressRepository(ui.activity).progress.value.quizAttempts.isEmpty())
            if (i == 0) capture("$prefix-question")
            if (count != 30 && ui.onAllNodesWithContentDescription("Policjant", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()) capture("$prefix-officer-$i")
            if (i == 2 && count == 30) {
                val before = ui.onNodeWithTag("answer0").fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text]
                ui.runOnUiThread { RuntimeEnvironment.setQualifiers("w740dp-h360dp-land-mdpi") }
                ui.activityRule.scenario.recreate()
                ui.mainClock.advanceTimeBy(500)
                ui.onNodeWithText("Pytanie 3 z 30").assertExists()
                check(before == ui.onNodeWithTag("answer0").fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text])
            }
            ui.onNodeWithTag("answer0").assertIsEnabled().performScrollTo().assertIsDisplayed().performClick()
            if (i == 0) {
                ui.onNodeWithTag("answer0").assertIsNotEnabled().performClick()
                ui.onNodeWithText("Pytanie 2 z $count").assertExists()
            }
        }
        ui.waitForIdle()
        val attempt = SharedPreferencesProgressRepository(ui.activity).progress.value.quizAttempts.single()
        check(attempt.total == count)
        ui.onNodeWithText("${attempt.score} / $count (${attempt.percentage}%)").assertExists()
        capture("$prefix-result")
        ui.onAllNodesWithText("Twoja odpowiedź:", substring = true).assertCountEquals(count)
        ui.onAllNodesWithText("Poprawnie:", substring = true).assertCountEquals(count)
        ui.onAllNodesWithText("Poprawnie:", substring = true)[0].performScrollTo()
        capture("$prefix-review")
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("Przegląd odpowiedzi ($count)").assertExists()
        ui.onNodeWithText("Nowy test").performScrollTo().performClick()
        ui.onNodeWithText("Pytanie 1 z $count").assertExists()
        back()
        back()
        ui.onNodeWithTag("quiz").assertExists()
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun quick() = exam(10, "quick_10", "port")

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun full() = exam(20, "full_20", "land")

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun rotation() = exam(30, "long_30", "rotate")
}
