package pl.rowerowymistrz.app.ui.garage

import android.graphics.Bitmap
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

    private fun capture(name: String) {
        ui.mainClock.advanceTimeBy(1100)
        ui.waitForIdle()
        ui.runOnIdle {
            val root = ui.activity.findViewById<android.view.ViewGroup>(android.R.id.content)
            val image = (root.getChildAt(0) as ComposeView).drawToBitmap()
            val out = File("build/rider-frames").apply { mkdirs() }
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
    }
}
