package pl.rowerowymistrz.app.ui.intersections

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.drawToBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import pl.rowerowymistrz.app.MainActivity
import java.io.File

/** Native Android rasterization of the real screen, including controls and camera pans. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class RiderFramesTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @org.junit.Before fun skipWelcome() {
        ui.waitUntil(10000) { ui.onAllNodesWithTag("skipIntro").fetchSemanticsNodes().isNotEmpty() }
        ui.waitForIdle()
        ui.onNodeWithTag("launch").assertDoesNotExist()
        ui.onNodeWithTag("skipIntro").performScrollTo().performClick()
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun portrait() = capture("portrait", 5)

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun landscape() = capture("landscape", 2)

    private fun capture(name: String, columns: Int) {
        ui.onNodeWithText("Skrzyżowania").performScrollTo().performClick()
        ui.waitForIdle()
        val out = File("build/rider-frames").apply { mkdirs() }
        val boards = mutableMapOf<String, Bitmap>()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = 16f }
        fun snap(type: String, index: Int, full: Boolean = false) {
            ui.waitForIdle()
            val node = if (full) ui.onRoot() else ui.onNodeWithTag("street")
            val bounds = node.fetchSemanticsNode().boundsInRoot
            val image = ui.runOnIdle {
                val container = ui.activity.findViewById<android.view.ViewGroup>(android.R.id.content)
                val root = container.getChildAt(0) as ComposeView
                val bitmap = root.drawToBitmap()
                Bitmap.createBitmap(bitmap, bounds.left.toInt(), bounds.top.toInt(),
                    bounds.width.toInt(), bounds.height.toInt())
            }
            val w = image.width + 8
            val h = image.height + 30
            val board = boards.getOrPut(type) {
                Bitmap.createBitmap(w * columns, h * (10 / columns), Bitmap.Config.ARGB_8888)
                    .apply { eraseColor(Color.rgb(25, 45, 54)) }
            }
            val x = (index % columns * w + 4).toFloat()
            val y = (index / columns * h).toFloat()
            val canvas = Canvas(board)
            canvas.drawText("${index + 1}   $type", x + 5, y + 19, paint)
            canvas.drawBitmap(image, x, y + 25, null)
        }
        fun tap(tag: String) {
            ui.onNodeWithTag(tag).performClick()
            ui.mainClock.advanceTimeBy(450)
            ui.waitForIdle()
        }
        val before = listOf(listOf("car_east"), emptyList(), listOf("car_west"), emptyList(),
            listOf("car_east"), listOf("car_circ"), listOf("ped"), listOf("tram"),
            listOf("car_east"), listOf("car_west", "car_north"))
        before.forEachIndexed { index, ids ->
            ui.mainClock.advanceTimeBy(350)
            snap("front", index, true)
            if (index == 3 || index == 6) tap("halt")
            for ((n, id) in (ids + "go").withIndex()) {
                tap("look0")
                if (n == 0) snap("left", index)
                tap("look2")
                if (n == 0) snap("right", index)
                ui.mainClock.autoAdvance = false
                ui.onNodeWithTag(id).performClick()
                ui.mainClock.advanceTimeBy(if (id == "go") 1630 else 1160)
                snap(if (id == "go") "ride" else "traffic", index)
                if (id == "go") {
                    ui.mainClock.advanceTimeBy(460)
                    snap("exit", index)
                }
                ui.mainClock.autoAdvance = true
                ui.mainClock.advanceTimeBy(2600)
                ui.waitForIdle()
            }
            ui.onNodeWithTag("again").assertIsDisplayed()
            if (index < 9) tap("next")
        }
        for ((key, bitmap) in boards) {
            File(out, "$name-$key.png").outputStream().use {
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            bitmap.recycle()
        }
    }
}
