package pl.rowerowymistrz.app.ui.home

import android.graphics.Bitmap
import androidx.activity.compose.setContent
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
import pl.rowerowymistrz.app.domain.education.Route
import pl.rowerowymistrz.app.domain.education.reading
import pl.rowerowymistrz.app.domain.progress.SharedPreferencesProgressRepository
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = pl.rowerowymistrz.app.TestShop::class)
class DashboardTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @get:Rule val testName = org.junit.rules.TestName()

    @org.junit.Before fun skipWelcome() {
        ui.waitUntil(10000) { ui.onAllNodesWithTag("skipIntro").fetchSemanticsNodes().isNotEmpty() }
        ui.waitForIdle()
        ui.onNodeWithTag("launch").assertDoesNotExist()
        if (testName.methodName.startsWith("welcome")) return
        ui.onNodeWithTag("skipIntro").performScrollTo().performClick()
    }

    private fun waitForArtwork() {
        ui.waitForIdle()
        ui.waitUntil(10000) {
            ui.onAllNodesWithText("Ładowanie…", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
        }
        ui.onNodeWithText("Grafika niedostępna", useUnmergedTree = true).assertDoesNotExist()
        ui.onNodeWithText("Grafika w weryfikacji", useUnmergedTree = true).assertDoesNotExist()
    }

    private fun capture(name: String, dialog: Boolean = false) {
        waitForArtwork()
        ui.runOnIdle {
            val root = ui.activity.findViewById<android.view.ViewGroup>(android.R.id.content)
            val image = if (dialog) {
                val window = android.view.inspector.WindowInspector.getGlobalWindowViews()
                    .last { it != root.rootView && it.width > 0 && it.height > 0 }
                window.drawToBitmap()
            } else (root.getChildAt(0) as ComposeView).drawToBitmap()
            val out = File("build/rider-frames").apply { mkdirs() }
            File(out, "home-$name.png").outputStream().use {
                check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
    }

    private fun sections(layout: String) {
        open("profile")
        ui.onNodeWithTag("saveName").assertIsNotEnabled()
        capture("empty-profile-$layout")
        back()
        open("info")
        capture("info-$layout")
        ui.onNodeWithText("Wyzeruj zapisane postępy").performScrollTo().performClick()
        ui.onNodeWithText("Wyzerować postępy nauki?").assertExists()
        capture("reset-$layout",dialog = true)
        ui.onNodeWithText("Anuluj").performScrollTo().performClick()
        back()
        open("results")
        capture("achievements-$layout")
        ui.onNodeWithText("Pierwszy krok").performScrollTo().performClick()
        ui.onNodeWithText("Super!").assertExists()
        capture("medal-$layout",dialog = true)
        ui.onNodeWithText("Super!").performScrollTo().performClick()
        back()
        open("signs")
        ui.onNodeWithText("Katalog znaków pionowych",substring = true).performScrollTo().performClick()
        ui.onNodeWithText("Podstawowe P1").performClick()
        capture("filters-$layout")
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun morePhone() {
        started()
        sections("phone")
    }

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun moreWide() {
        started()
        sections("wide")
    }

    private fun visible() {
        for (tag in listOf("course", "results", "info", "garage", "quiz", "signs", "crossings")) {
            val node = ui.onNodeWithTag(tag).assertIsDisplayed().fetchSemanticsNode()
            check(node.boundsInRoot.width >= node.size.width - 1f &&
                node.boundsInRoot.height >= node.size.height - 1f) { "Clipped tile: $tag" }
        }
    }

    private fun route(prefix: String) {
        open("course")
        capture("$prefix-map")
        open("stage.1.warnings")
        capture("$prefix-lesson")
        fun up() {
            ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
            ui.waitForIdle()
        }

        val stop = pl.rowerowymistrz.app.domain.education.Route.stops.first { it.id.startsWith("pack.") }
        fun answer(label: String) {
            ui.onNodeWithText(label).performScrollTo().performClick()
            ui.waitForIdle()
        }
        val parts = Route.pages(Route.stops.first().lesson!!)
        parts.forEachIndexed { index, _ ->
            if (index == 1) {
                up()
                open("stage.1.warnings")
                ui.onNodeWithText("2 / ${parts.size}").assertExists()
                capture("$prefix-section")
                ui.onNodeWithTag("lessonPrev").performClick()
                ui.onNodeWithText("1 / ${parts.size}").assertExists()
                ui.onNodeWithTag("lessonNext").performClick()
            }
            ui.onNodeWithText(parts[index].title).assertExists()
            if (index < 5) capture("$prefix-reading-$index")
            ui.onNodeWithTag("lessonNext").performClick()
            ui.waitForIdle()
        }
        check(Route.done(SharedPreferencesProgressRepository(ui.activity).progress.value) == 0)
        val questions = pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog.questions
            .filter { it.lessonId == Route.stops.first().id }
        questions.forEachIndexed { index, question ->
            question.options.filter { it.id in question.correctOptionIds }.forEach { answer(it.textPl) }
            answer("Sprawdź odpowiedź")
            if (index == 0) capture("$prefix-review")
            answer(if (index == questions.lastIndex) "Dalej →" else "Następne pytanie →")
        }
        capture("$prefix-lesson-result")
        open("quizContinue")
        stop.cards.forEachIndexed { index, card ->
            ui.onNodeWithText(card.title).assertExists()
            capture("$prefix-deck-$index")
            ui.onNodeWithTag("lessonNext").performClick()
            ui.waitForIdle()
        }
        capture("$prefix-card")
        val task = stop.cards.first()
        open("choice" + task.choices.indexOf(task.answer))
        capture("$prefix-feedback")
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("cardNext").assertExists()
        check(task.id in SharedPreferencesProgressRepository(ui.activity).progress.value.learnedSignIds)
        up()
        capture("$prefix-progress")
        open("stage.1.warnings")
        ui.onNodeWithTag("cardNext").assertExists()
        open("cardNext")
        stop.cards.drop(1).forEachIndexed { i, card ->
            if (i == 0) {
                open("choice" + card.choices.indexOfFirst { it != card.answer })
                open("cardNext")
            }
            open("choice" + card.choices.indexOf(card.answer))
            open("cardNext")
        }
        ui.onNodeWithText("Za pierwszym razem: 4 / 5").assertExists()
        capture("$prefix-deck-result")
        open("deckContinue")
        up()
        back()
        val repo = SharedPreferencesProgressRepository(ui.activity)
        GameCourseCatalog.allStages.take(19).forEach { repo.recordStageResult(it.id, 2) }
        repo.bookmark("unit.stage.5.equal_pair", "officer")
        repo.bookmark("unit.stage.1.boss_intersections", "practice")
        repo.bookmark("stage.1.boss_intersections", """{"i":0}""")
        ui.activityRule.scenario.recreate()
        open("course")
        open("stage.5.equal_pair")
        capture("$prefix-gesture")
        up()
        open("stage.1.boss_intersections")
        answer("Rozumiem, dalej →")
        ui.onNodeWithText("Sprawdzian rozdziału").assertExists()
        capture("$prefix-check")
        answer("Zaczynam sprawdzian →")
        capture("$prefix-check-task")
        ui.onNodeWithTag("goHome").performClick()
        open("course")
        ui.onNodeWithTag("routeEnd").performScrollTo()
        capture("$prefix-meta")
        open("stage.6.final_exam")
        answer("Rozumiem, dalej →")
        ui.onNodeWithText("Egzamin końcowy").assertExists()
        capture("$prefix-final")
        ui.onNodeWithTag("goHome").performClick()
        open("signs")
        ui.onNodeWithText("Lekcje tematyczne").assertDoesNotExist()
        ui.onNodeWithTag("lookup").performTextInput("S-2")
        ui.onNodeWithText("S-2 • Sygnalizator świetlny").assertExists()
        capture("$prefix-search")
        for (direction in listOf("lewo", "prawo")) {
            val label = "Skręt w $direction"
            ui.onNodeWithTag("lookup").performTextReplacement(label)
            ui.onNodeWithContentDescription(label).performScrollTo()
            capture("$prefix-$direction")
        }
        for (code in listOf("P-10","P-11","P-23","S-1","S-2","S-6")) {
            ui.onNodeWithTag("lookup").performTextReplacement(code)
            ui.onNodeWithTag("road.$code").performScrollTo()
            capture("$prefix-$code")
        }
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun portraitCourse() = route("port")

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun landscapeCourse() = route("land")

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun signAtlas() {
        val catalog = pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
        val entries = catalog.signs.map { it.code to it.imageAssetKey } +
            catalog.auxiliaryElements.map { it.code to it.imageAssetKey }
        val bitmap = Bitmap.createBitmap(1100, 11 * 120, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        canvas.drawColor(android.graphics.Color.WHITE)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 13f
            textAlign = android.graphics.Paint.Align.CENTER
        }
        entries.forEachIndexed { index, (code, asset) ->
            val svg = com.caverock.androidsvg.SVG.getFromAsset(ui.activity.assets, requireNotNull(asset))
            if (svg.documentViewBox == null) svg.setDocumentViewBox(0f, 0f, svg.documentWidth, svg.documentHeight)
            svg.setDocumentWidth(90f)
            svg.setDocumentHeight(90f)
            canvas.save()
            canvas.translate((index % 10)*110f + 10f, (index / 10)*120f + 5f)
            svg.renderToCanvas(canvas)
            canvas.drawText(code.substringBefore(" ("), 45f, 107f, paint)
            canvas.restore()
        }
        val out = File("build/rider-frames").apply { mkdirs() }
        File(out, "atlas.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    private fun started() {
        val repo = SharedPreferencesProgressRepository(ui.activity)
        GameCourseCatalog.allStages.take(8).forEach { repo.recordStageResult(it.id, 2) }
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("Etap 9 z 20").assertExists()
    }

    private fun back() {
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.waitForIdle()
        ui.onNodeWithTag("course").assertExists()
    }

    private fun open(tag: String) {
        ui.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()
        ui.waitForIdle()
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun phone() {
        visible()
        capture("phone")
        started()
        visible()
        capture("resume")
        open("signs")
        ui.onNodeWithText("Baza znaków i sygnałów").assertExists()
        back()
        open("quiz")
        ui.onNodeWithText("Symulacja treningowa").assertExists()
        back()
        open("info")
        ui.onNodeWithText("O aplikacji i źródła").assertExists()
        back()
        open("course")
        ui.onNodeWithTag("chapter6").assertExists()
        back()
        open("results")
        ui.onNodeWithText("Twoje odznaki").assertExists()
        capture("results")
        ui.onNodeWithText("Pierwszy krok").performScrollTo().performClick()
        ui.onNodeWithText("Super!").performClick()
        back()
    }

    @Test @Config(qualifiers = "w320dp-h568dp-port-mdpi")
    fun small() {
        started()
        visible()
        capture("small")
        sizeCheck("small")
    }

    private fun sizeCheck(layout: String) {
        open("crossings")
        for (tag in listOf("street","previousMission","nextMission","look0","look1","look2","feedback","go")) {
            val node = ui.onNodeWithTag(tag).assertIsDisplayed().fetchSemanticsNode()
            check(node.boundsInRoot.height >= node.size.height - 1f && node.boundsInRoot.width >= node.size.width - 1f) { "Clipped control $tag on $layout" }
        }
        capture("road-$layout")
        back()
        open("course")
        capture("map-$layout")
        back()
        open("garage")
        capture("garage-$layout")
        back()
    }

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun landscape() {
        started()
        visible()
        capture("landscape")
        open("garage")
        ui.onNodeWithTag("bicycle").assertIsDisplayed()
        back()
    }

    @Test @Config(qualifiers = "w800dp-h1100dp-port-mdpi")
    fun tablet() {
        started()
        visible()
        capture("tablet")
        sizeCheck("tablet")
    }

    @Test @Config(qualifiers = "w1100dp-h800dp-land-mdpi")
    fun wideTablet() {
        started()
        visible()
        capture("wide")
        sizeCheck("wide")
    }

    @Test @Config(qualifiers = "w568dp-h320dp-land-mdpi")
    fun narrowLandscape() {
        started()
        visible()
        capture("compact")
        sizeCheck("compact")
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun enlargedText() {
        org.robolectric.RuntimeEnvironment.setFontScale(1.4f)
        started()
        capture("scaled")
        open("garage")
        ui.onNodeWithTag("bicycle").assertExists()
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun localProfile() {
        open("profile")
        ui.onNodeWithTag("export").assertDoesNotExist()
        ui.onNodeWithTag("saveName").assertIsNotEnabled()
        val nickname = "Łucja Żółć"
        ui.onNodeWithTag("nickname").performTextReplacement(nickname)
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("nickname").assertTextContains(nickname)
        open("saveName")
        check(LocalName(ui.activity).read() == nickname)
        capture("profile")
        back()
        ui.onNodeWithText("Cześć, $nickname!").assertExists()
        val repo = SharedPreferencesProgressRepository(ui.activity)
        GameCourseCatalog.allStages.forEach { repo.recordStageResult(it.id, 2) }
        pl.rowerowymistrz.app.domain.education.Route.stops.forEach { stop ->
            stop.lesson?.let { repo.master(it.id) }
            stop.cards.forEach { repo.master(it.id) }
        }
        ui.activityRule.scenario.recreate()
        open("profile")
        ui.onNodeWithTag("diploma").assertExists()
        ui.onNodeWithTag("print").assertIsEnabled()
        ui.onNodeWithTag("export").assertIsEnabled()
        capture("award")
        val award = checkNotNull(SharedPreferencesProgressRepository(ui.activity).progress.value.diploma)
        check(award.stars == 2)
        open("forget")
        ui.onNodeWithTag("print").assertDoesNotExist()
        check(LocalName(ui.activity).read().isEmpty())
        val longName = "Александр Щербакович".repeat(3)
        check(cleanName(longName).length == 36 && cleanName("   ").isEmpty())
        ui.onNodeWithTag("nickname").performTextReplacement(longName)
        open("saveName")
        ui.runOnUiThread { org.robolectric.RuntimeEnvironment.setQualifiers("w740dp-h360dp-land-mdpi") }
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("diploma").performScrollTo()
        val preview = ui.onNodeWithTag("diploma").fetchSemanticsNode()
        check(preview.boundsInRoot.height >= preview.size.height - 1f)
        capture("award-wide")
        check(SharedPreferencesProgressRepository(ui.activity).progress.value.diploma == award)
        check(LocalName(ui.activity).read() == cleanName(longName))
        check(ui.activity.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP == 0)
    }

    @Test
    fun pdfPreview() {
        val award = pl.rowerowymistrz.app.domain.progress.Diploma(java.time.LocalDate.of(2026,12,28), 2)
        val pdf = Certificate(ui.activity,award,"Łucja Żółć i Маша").pdf()
        check(pdf.take(4).toByteArray().decodeToString() == "%PDF")
        org.apache.pdfbox.pdmodel.PDDocument.load(pdf).use { doc ->
            check(doc.numberOfPages == 1)
            val bounds = doc.getPage(0).mediaBox
            check(bounds.width == 842f && bounds.height == 595f)
            val renderer = org.apache.pdfbox.rendering.PDFRenderer(doc)
            // Java desktop classes are available on the host JVM only.
            val rendered = renderer.javaClass.getMethod("renderImageWithDPI", Integer.TYPE, java.lang.Float.TYPE)
                .invoke(renderer,0,144f)
            val out = File("build/rider-frames").apply { mkdirs() }
            val writer = Class.forName("javax.imageio.ImageIO").getMethod("write",
                Class.forName("java.awt.image.RenderedImage"),String::class.java,File::class.java)
            check(writer.invoke(null,rendered,"png",File(out,"certificate.png")) == true)
        }
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun accessPolicy() = accessScreens("phone")

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun accessWide() = accessScreens("wide")

    private fun accessScreens(layout: String) {
        val shop = ui.activity.application as pl.rowerowymistrz.app.TestShop
        shop.state.value = pl.rowerowymistrz.app.Access()
        SharedPreferencesProgressRepository(ui.activity).bookmark("last","stage.2.ddr")
        ui.activityRule.scenario.recreate()
        capture("fresh-free-$layout")
        open("course")
        open("stage.1.warnings")
        ui.onNodeWithTag("goHome").assertExists()
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.waitForIdle()
        ui.onNodeWithTag("stage.1.warnings").assertExists()
        capture("free-map-$layout")
        open("stage.2.ddr")
        ui.onNodeWithText("Premium nieaktywne").assertExists()
        capture("premium-lock-$layout", true)
        ui.onNodeWithTag("dismissLock").performScrollTo().performClick()
        open("chapter2")
        ui.onNodeWithTag("parentInfo").performScrollTo().performClick()
        ui.onNodeWithTag("restore").assertDoesNotExist()
        capture("gate-$layout")
        ui.onNodeWithTag("gateAnswer").performScrollTo().performTextReplacement("0")
        open("adult")
        ui.onNodeWithTag("buy").assertDoesNotExist()
        capture("gate-error-$layout")
        val challenge = ui.onNodeWithTag("challenge").fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.Text].first().text
        val numbers = Regex("[0-9]+").findAll(challenge).map { it.value.toInt() }.toList()
        ui.onNodeWithTag("gateAnswer").performScrollTo().performTextReplacement((numbers[0]*numbers[1]).toString())
        open("adult")
        ui.onNodeWithTag("restore").assertExists()
        ui.onNodeWithTag("buy").assertDoesNotExist()
        ui.onNodeWithTag("restore").performScrollTo()
        capture("parent-$layout")
        fun up() {
            ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
            ui.waitForIdle()
        }
        up()
        ui.onNodeWithTag("stage.2.ddr").assertExists()
        back()
        open("signs")
        ui.onNodeWithTag("referenceAccess").assertExists()
        capture("free-base-$layout")
        ui.onNodeWithTag("lookup").performTextReplacement("B-9")
        ui.onNodeWithText("Brak wyników. Spróbuj krótszej nazwy.").assertExists()
        shop.state.value = pl.rowerowymistrz.app.Access(true)
        ui.waitForIdle()
        ui.onNodeWithTag("referenceAccess").assertDoesNotExist()
        ui.onNodeWithTag("lookup").performTextClearance()
        capture("full-base-$layout")
        back()
        open("course")
        open("stage.2.ddr")
        ui.onNodeWithText("Jeszcze jeden krok").assertExists()
        ui.onNodeWithTag("parentInfo").assertDoesNotExist()
        ui.onNodeWithTag("dismissLock").performScrollTo().performClick()
        ui.onNodeWithTag("stage.2.ddr").performScrollTo()
        capture("full-map-$layout")
        back()
        val previous = SharedPreferencesProgressRepository(ui.activity)
        GameCourseCatalog.allStages.take(4).forEach { previous.recordStageResult(it.id, 2) }
        ui.activityRule.scenario.recreate()
        open("course")
        open("stage.2.ddr")
        ui.onNodeWithTag("lessonNext").assertExists()
        shop.state.value = pl.rowerowymistrz.app.Access()
        ui.waitForIdle()
        ui.onNodeWithTag("lessonNext").assertDoesNotExist()
        ui.onNodeWithTag("stage.2.ddr").assertHasClickAction()
        ui.onNodeWithTag("chapter2").assertExists()
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun welcomePhone() = firstRun("phone")

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun welcomeWide() = firstRun("wide")

    @Test @Config(qualifiers = "w800dp-h1100dp-port-mdpi")
    fun welcomeTablet() = firstRun("tablet")

    @Test @Config(qualifiers = "w1100dp-h800dp-land-mdpi")
    fun welcomeTabletWide() = firstRun("tablet-wide")

    private fun firstRun(size: String) {
        (ui.activity.application as pl.rowerowymistrz.app.TestShop).state.value = pl.rowerowymistrz.app.Access()
        capture("welcome-$size")
        val name = if (size == "wide") "Aleksandra Katarzyna Żółć Маша" else "Łucja"
        ui.onNodeWithTag("firstName").performTextReplacement(name)
        ui.activityRule.scenario.recreate()
        ui.onNodeWithTag("firstName").assertTextContains(name)
        open("begin")
        ui.waitUntil(5000) { ui.onAllNodesWithTag("course").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Cześć, $name!").assertExists()
        capture("greeting-$size")
        open("help")
        capture("tips-$size", dialog = true)
        ui.onNodeWithText("Rozumiem").performScrollTo().performClick()
        open("course")
        capture("simple-$size")
        ui.onNodeWithTag("routeStart").assertExists()
        ui.onNodeWithTag("bikeMarker1", useUnmergedTree = true).assertExists()
        open("stage.1.priority")
        ui.onNodeWithText("Jeszcze jeden krok").assertExists()
        ui.onNodeWithTag("parentInfo").assertDoesNotExist()
        capture("stage-lock-$size", true)
        ui.onNodeWithTag("dismissLock").performScrollTo().performClick()
        open("stage.1.warnings")
        capture("direct-$size")
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.waitForIdle()
        ui.onNodeWithTag("stage.1.warnings").assertHasClickAction()
        capture("resume-$size")
        open("stage.1.warnings")
        ui.onNodeWithTag("goHome").performClick()
        ui.onNodeWithText("Cześć, $name!").assertExists()
        SharedPreferencesProgressRepository(ui.activity).recordStageResult("stage.1.warnings", 2)
        ui.activityRule.scenario.recreate()
        open("course")
        ui.onNodeWithTag("stage.1.crossings").performScrollTo()
        ui.onNodeWithTag("bikeMarker2").assertIsDisplayed()
        ui.onNodeWithTag("stage.1.crossings").assertTextContains("Zacznij →")
        capture("moved-$size")
        ui.onNodeWithTag("routeEnd").performScrollTo()
        capture("end-$size")
    }

    @Test fun welcomeMigration() {
        val ctx = ui.activity
        val repo = SharedPreferencesProgressRepository(ctx)
        check(pl.rowerowymistrz.app.needsWelcome(repo, ctx))
        LocalName(ctx).write("Łucja")
        check(!pl.rowerowymistrz.app.needsWelcome(repo, ctx))
        LocalName(ctx).write("")
        repo.recordStageResult("stage.1.warnings", 2)
        val restored = SharedPreferencesProgressRepository(ctx)
        check(!pl.rowerowymistrz.app.needsWelcome(restored, ctx))
        check(restored.progress.value.stageStars["stage.1.warnings"] == 2)
    }

    @Test fun skipPersists() {
        check(!pl.rowerowymistrz.app.needsWelcome(SharedPreferencesProgressRepository(ui.activity), ui.activity))
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("Cześć!").assertExists()
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun welcomeLaunchPhone() = launchFrames("phone")

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun welcomeLaunchWide() = launchFrames("wide")

    private fun launchFrames(size: String) {
        // The real cold start has already reached Welcome. Sample the same renderer
        // at fixed positions without slowing down the application for screenshots.
        ui.onNodeWithTag("skipIntro").assertExists()
        ui.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        ui.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
        ui.onNodeWithTag("launch").assertDoesNotExist()
        ui.onNodeWithTag("skipIntro").assertExists()
        val position = androidx.compose.runtime.mutableFloatStateOf(0f)
        ui.runOnUiThread {
            ui.activity.setContent {
                pl.rowerowymistrz.app.ui.theme.RowerowyMistrzTheme {
                    pl.rowerowymistrz.app.LaunchArt(position.floatValue)
                }
            }
        }
        capture("system-art-$size")
        ui.runOnIdle { position.floatValue = .22f }
        capture("launch-$size")
        ui.runOnIdle { position.floatValue = .85f }
        capture("rolling-$size")
    }

    @Test @Config(qualifiers = "w360dp-h740dp-port-mdpi")
    fun pagesPhone() = pageSheets("port")

    @Test @Config(qualifiers = "w740dp-h360dp-land-mdpi")
    fun pagesWide() = pageSheets("land")

    private fun pageSheets(label: String) {
        val pages = Route.stops.flatMap { it.cards }.map { it.reading() }
        val current = androidx.compose.runtime.mutableStateOf(pages.first())
        ui.runOnUiThread {
            ui.activity.setContent {
                pl.rowerowymistrz.app.ui.theme.RowerowyMistrzTheme {
                    pl.rowerowymistrz.app.ui.course.ReadingStep(current.value, false, false, {}, {})
                }
            }
        }
        val cols = if (label == "port") 5 else 3
        pages.chunked(15).forEachIndexed { group, batch ->
            val w = if (cols == 5) 180 else 370
            val h = if (cols == 5) 370 else 180
            val sheet = Bitmap.createBitmap(cols*w, h*((batch.size+cols-1)/cols), Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(sheet)
            canvas.drawColor(android.graphics.Color.WHITE)
            batch.forEachIndexed { i, page ->
                ui.runOnIdle { current.value = page }
                waitForArtwork()
                ui.onNodeWithText(page.title).assertExists()
                ui.runOnIdle {
                    val root = ui.activity.findViewById<android.view.ViewGroup>(android.R.id.content)
                    val bitmap = (root.getChildAt(0) as ComposeView).drawToBitmap()
                    val x = i%cols*w
                    val y = i/cols*h
                    canvas.drawBitmap(bitmap, null, android.graphics.Rect(x+1,y+1,x+w-1,y+h-1),
                        android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
                    bitmap.recycle()
                }
            }
            val out = File("build/rider-frames").apply { mkdirs() }
            File(out, "home-pages-$label-$group.png").outputStream().use {
                check(sheet.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            sheet.recycle()
        }
    }
}
