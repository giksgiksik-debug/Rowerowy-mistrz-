package pl.rowerowymistrz.app.ui.garage

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.view.drawToBitmap
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import pl.rowerowymistrz.app.MainActivity
import pl.rowerowymistrz.app.domain.education.GameCourseCatalog
import pl.rowerowymistrz.app.domain.progress.*
import pl.rowerowymistrz.app.domain.progress.Part.*
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class GarageFramesTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @org.junit.Before fun skipWelcome() {
        ui.waitUntil(10000) { ui.onAllNodesWithTag("skipIntro").fetchSemanticsNodes().isNotEmpty() }
        ui.waitForIdle()
        ui.onNodeWithTag("launch").assertDoesNotExist()
        ui.onNodeWithTag("skipIntro").performScrollTo().performClick()
    }

    private fun open(count: Int) {
        val repo = SharedPreferencesProgressRepository(ui.activity)
        GameCourseCatalog.allStages.take(count).forEach { repo.recordStageResult(it.id, 1) }
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("Garaż rowerowy").performScrollTo().performClick()
        ui.onNodeWithTag("bicycle").assertIsDisplayed()
    }

    private fun fit(vararg parts: Part) {
        for (part in parts) {
            ui.onNodeWithTag("slot_${part.slot.name}").performScrollTo().performClick()
            ui.onNodeWithTag("part_${part.name}").performScrollTo().performClick()
        }
    }

    private val sheet by lazy { Bitmap.createBitmap(1600, 4 * 480, Bitmap.Config.ARGB_8888) }
    private var pos = 0

    private fun capture(name: String) {
        ui.mainClock.advanceTimeBy(1100)
        ui.waitForIdle()
        ui.runOnIdle {
            val root = ui.activity.findViewById<android.view.ViewGroup>(android.R.id.content)
            val image = (root.getChildAt(0) as ComposeView).drawToBitmap()
            val out = File("build/rider-frames").apply { mkdirs() }
            if (image.width == 800) {
                val x = pos % 2 * 800
                val y = pos / 2 * 480
                val canvas = Canvas(sheet)
                canvas.clipRect(x, y, x + 800, y + 480)
                canvas.drawBitmap(image, x.toFloat(), y - 48f, null)
                pos++
                if (pos == 8) File(out, "garage-collection.png").outputStream().use {
                    check(sheet.compress(Bitmap.CompressFormat.PNG, 100, it))
                }
            }
            File(out, "garage-$name.png").outputStream().use {
                check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
    }

    @Test @Config(qualifiers = "w800dp-h1100dp-port-mdpi")
    fun builds() {
        open(20)
        fit(CARRIER, FENDERS, SILVER, BEAMS, AMBER)
        capture("city")
        fit(CARRIER, FENDERS, SILVER, BEAMS, AMBER, ROAD, SPEED, DROP, SLIM, CORAL)
        capture("road")
        fit(MTB, FLAT, TRAIL, GRIP, LIME)
        capture("trail")
        fit(BMX, VIOLET)
        capture("bmx")
        fit(CHOPPER, RED)
        capture("chopper")
        fit(FAT, GOLD)
        capture("fat")
        fit(MTB, BALLOON, SWEEP, BAG, BLUE)
        capture("mix")
        fit(ROAD, FENDERS, CRUISE, BEAMS, SOFT, VIOLET)
        capture("tour")
        fit(BMX)
        ui.onNodeWithTag("slot_RACK").performScrollTo().performClick()
        ui.onNodeWithTag("part_BAG").assertIsNotEnabled()
    }

    @Test @Config(qualifiers = "w320dp-h568dp-port-mdpi")
    fun smallPhone() {
        open(2)
        ui.onNodeWithTag("part_ROAD").assertIsNotEnabled()
        capture("first")
        ui.onNodeWithText("Trasa ›").performClick()
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.onNodeWithTag("bicycle").assertIsDisplayed()
        ui.onNodeWithTag("garageBack").performClick()
        ui.onNodeWithText("Skrzyżowania").assertExists()
    }

    @Test @Config(qualifiers = "w640dp-h360dp-land-mdpi")
    fun landscapeReload() {
        open(7)
        fit(ROAD, BLUE, SILVER)
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("bicycle").assertIsDisplayed()
        val repo = SharedPreferencesProgressRepository(ui.activity)
        check(Garage(repo.progress.value).bike.values.containsAll(listOf(ROAD, BLUE, SILVER)))
        capture("landscape")
        ui.onNodeWithTag("assemble").performClick()
        ui.onNodeWithTag("mount_WHEELS").assertIsNotEnabled()
        for (slot in listOf("FRAME", "WHEELS", "BARS", "SEAT", "PEDALS", "BELL")) {
            ui.onNodeWithTag("mount_$slot").performScrollTo().performClick()
            if (slot == "WHEELS") {
                ui.activityRule.scenario.recreate()
                ui.onNodeWithText("Montaż  2 / 6").assertIsDisplayed()
                capture("assembly")
            }
        }
        ui.onNodeWithText("Złóż sam").assertIsDisplayed()
        fit(SILVER)
        ui.onNodeWithTag("part_SILVER").assertIsNotSelected()
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.onNodeWithText("Garaż rowerowy").assertExists()
        repo.resetProgress()
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("Garaż rowerowy").performScrollTo().performClick()
        ui.onNodeWithTag("part_CITY").assertIsNotEnabled()
        capture("empty")
    }

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun cityLandscape() {
        open(20)
        fit(CARRIER, FENDERS, SILVER, BEAMS, AMBER)
        capture("city-wide")
        ui.onNodeWithTag("assemble").performClick()
        ui.onNodeWithTag("mount_FRAME").performScrollTo().performClick()
        capture("frame-wide")
    }

    @Test @Config(qualifiers = "w400dp-h810dp-port-mdpi")
    fun courseAward() {
        open(0)
        val restored = SharedPreferencesProgressRepository(ui.activity)
        restored.bookmark("unit.stage.1.warnings", "practice")
        restored.bookmark("stage.1.warnings", """{"i":0}""")
        ui.activityRule.scenario.recreate()
        fun tap(label: String) {
            val node = ui.onAllNodesWithText(label)[0]
            if (label == "Dalej →") node.performScrollTo()
            node.assertIsDisplayed().performClick()
            ui.mainClock.advanceTimeBy(600)
            ui.waitForIdle()
        }
        fun sign(index: Int) {
            ui.waitUntil(5000) { ui.onAllNodesWithContentDescription("Opcja znaku drogowego")
                .fetchSemanticsNodes().size == 4 }
            ui.onAllNodesWithContentDescription("Opcja znaku drogowego")[index]
                .performScrollTo().performClick()
            tap("Dalej →")
        }
        ui.onNodeWithText("Trasa ›").performClick()
        ui.onNodeWithTag("stage.1.warnings").performScrollTo().performClick()
        capture("theory")
        tap("Rozumiem, dalej →")
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("Krok 2 /", substring = true).assertExists()
        repeat(2) { tap("Rozumiem, dalej →") }
        sign(1)
        tap("✗ Fałsz")
        tap("Dalej →")
        capture("checkpoint")
        ui.onNodeWithText("Zaczynam sprawdzian →").assertDoesNotExist()
        sign(1)
        tap("Pojazdowi z prawej strony")
        tap("Dalej →")
        tap("✓ Prawda")
        tap("Dalej →")
        sign(2)
        ui.onNodeWithText("Rama • Miejska").assertIsDisplayed()
        ui.mainClock.advanceTimeBy(1100)
        ui.runOnIdle {
            val window = android.view.inspector.WindowInspector.getGlobalWindowViews()
                .last { it != ui.activity.window.decorView && it.width > 0 && it.height > 0 }
            File("build/rider-frames/garage-reward.png").outputStream().use {
                check(window.drawToBitmap().compress(Bitmap.CompressFormat.PNG,100,it))
            }
        }
        ui.onNodeWithText("Super!").performClick()
        capture("completed")
        tap("Mapa etapów")
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.onNodeWithTag("part_CITY").assertIsSelected()
        capture("frame-phone")
    }
}
