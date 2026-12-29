package pl.rowerowymistrz.app.ui.course

import pl.rowerowymistrz.app.ui.theme.*

import pl.rowerowymistrz.app.domain.education.Route
import pl.rowerowymistrz.app.domain.education.Stop
import androidx.compose.ui.platform.testTag
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.education.ChapterAccent
import pl.rowerowymistrz.app.domain.education.CourseChapter
import pl.rowerowymistrz.app.domain.education.GameCourseCatalog
import pl.rowerowymistrz.app.domain.education.IntersectionCatalog
import pl.rowerowymistrz.app.domain.education.LearningStage
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.education.StageNodeKind
import pl.rowerowymistrz.app.domain.education.StageOutcomeSummary
import pl.rowerowymistrz.app.domain.education.StageRules
import pl.rowerowymistrz.app.domain.education.StageStatus
import pl.rowerowymistrz.app.domain.education.StageStep
import pl.rowerowymistrz.app.domain.education.TurnOrderGameEngine
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.ui.components.BikeRouteProgressBar
import pl.rowerowymistrz.app.ui.components.CelebrationTrophyIllustration
import pl.rowerowymistrz.app.ui.components.InfoBlockCard
import pl.rowerowymistrz.app.ui.components.ModuleTopBar
import pl.rowerowymistrz.app.ui.components.QuizOptionCard
import pl.rowerowymistrz.app.ui.components.RoadSignSvg
import pl.rowerowymistrz.app.ui.intersections.InteractiveIntersectionMap
import pl.rowerowymistrz.app.ui.intersections.OrderStepTracker
import pl.rowerowymistrz.app.ui.intersections.ParticipantOrderButton
import pl.rowerowymistrz.app.ui.theme.BrandColors

@Composable
fun GameCourseScreen(
    progress: LearningProgress = LearningProgress.EMPTY,
    save: (String, String) -> Unit = { _, _ -> },
    onMaster: (String) -> Unit = {},
    onStudyQuiz: (Int, Int, Set<String>, Set<String>) -> Unit = { _, _, _, _ -> },
    onStageCompleted: (stageId: String, stars: Int) -> Unit = { _, _ -> },
    onScenarioCompleted: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val chapters = GameCourseCatalog.chapters
    val stages = GameCourseCatalog.allStages
    var activeStageId by rememberSaveable { mutableStateOf<String?>(null) }
    var checkpointOnlyRun by rememberSaveable { mutableStateOf(false) }
    var runNonce by rememberSaveable { mutableIntStateOf(0) }

    val activeStageIndex = stages.indexOfFirst { it.id == activeStageId }
    val access = pl.rowerowymistrz.app.LocalAccess.current
    val parent = pl.rowerowymistrz.app.LocalParent.current
    val activeStage = stages.getOrNull(activeStageIndex)?.takeIf { access.stage(it.id) }
    val mapScroll = rememberScrollState()
    var running by rememberSaveable { mutableStateOf(false) }
    var stopId by rememberSaveable { mutableStateOf<String?>(null) }
    var reviewAll by rememberSaveable { mutableStateOf(false) }
    val modules = Route.modules[activeStageId.orEmpty()].orEmpty()
    val stop = modules.find { activeStage != null && it.id == stopId }
    fun playable(stage: LearningStage) = access.stage(stage.id) &&
        StageRules.statusFor(stages.indexOf(stage), stages, progress.stageStars) != StageStatus.LOCKED
    fun leave() {
        activeStageId = null
        stopId = null
        running = false
        reviewAll = false
    }
    fun startUnit(stage: LearningStage, item: Stop?) {
        activeStageId = stage.id
        stopId = item?.id
        running = item == null
        checkpointOnlyRun = false
        runNonce++
        save("last", stage.id)
        save("unit.${stage.id}", item?.id ?: "practice")
    }
    fun enter(stage: LearningStage) {
        if (!access.stage(stage.id)) return parent()
        if (!playable(stage)) return
        val units = Route.modules.getValue(stage.id)
        val pending = progress.bookmarks["unit.${stage.id}"]
        val first = when {
            pending == "practice" && stage.id in progress.bookmarks -> null
            else -> units.find { it.id == pending } ?: units.firstOrNull { it.count(progress) < it.size }
                ?: units.firstOrNull()?.takeIf { stage.id in progress.stageStars }
        }
        startUnit(stage, first)
    }
    if (reviewAll && activeStage == stages.last() && access.premium) {
        pl.rowerowymistrz.app.ui.home.RoadSignLearningScreen(progress, onQuizCompleted = onStudyQuiz,
            reviewAll = true, save = save, onBack = ::leave)
        return
    }
    if (activeStage != null && playable(activeStage) && stop != null) {
        fun next() = startUnit(activeStage, modules.getOrNull(modules.indexOf(stop) + 1))
        androidx.compose.runtime.key(stop.id) {
            if (stop.lesson != null) {
                pl.rowerowymistrz.app.ui.home.RoadSignLearningScreen(progress, stop.id, onMaster, onStudyQuiz,
                    save = save, onContinue = ::next, onBack = ::leave)
            } else {
                BackHandler { leave() }
                StudyDeck(stop, progress, onMaster, save, exit = ::leave, back = ::next)
            }
        }
        return
    }
    BackHandler(enabled = running) { leave() }
    Box(Modifier.fillMaxSize().clayCanvas().windowInsetsPadding(WindowInsets.safeDrawing)) {
        if (!running || activeStage == null || !playable(activeStage)) {
            Trail(progress, mapScroll, onBack, ::playable, ::enter)
        } else {
            val nextStage = stages.getOrNull(activeStageIndex + 1)?.takeIf { access.stage(it.id) }
            val currentChapter = StageRules.chapterForStage(activeStage.id, chapters)
            val isChapterFinalStage = currentChapter?.stages?.lastOrNull()?.id == activeStage.id
            StageRunnerView(
                key = "${activeStage.id}_$runNonce",
                resume = progress.bookmarks[activeStage.id].orEmpty(),
                store = { value -> save(activeStage.id, value) },
                stage = activeStage,
                chapterMedalTitle = if (isChapterFinalStage) currentChapter?.medalTitlePl else null,
                chapterMedalEmoji = if (isChapterFinalStage) currentChapter?.medalEmoji else null,
                checkpointOnly = checkpointOnlyRun,
                nextStageTitle = nextStage?.titlePl,
                previousBestStars = progress.stageStars[activeStage.id] ?: 0,
                onStagePassed = { stars ->
                    save("unit.${activeStage.id}", "")
                    save("last", "")
                    onStageCompleted(activeStage.id, stars)
                },
                onScenarioCompleted = onScenarioCompleted,
                onRetryFullStage = { save(activeStage.id, ""); checkpointOnlyRun = false; runNonce++ },
                onRetryCheckpointOnly = { save(activeStage.id, ""); checkpointOnlyRun = true; runNonce++ },
                onOpenNextStage = nextStage?.let { { enter(it) } },
                review = { reviewAll = true },
                certified = progress.diploma != null,
                onExitToMap = ::leave
            )
        }
    }
}

private fun List<Stop>.meter(p: LearningProgress) = "${sumOf { it.count(p) }}/${sumOf { it.size }}"


private data class ChapterColors(
    val primary: Color,
    val dark: Color,
    val tint: Color,
    val border: Color
)

private fun colorsForChapter(accent: ChapterAccent): ChapterColors = when (accent) {
    ChapterAccent.EMERALD -> ChapterColors(Color(0xFF087453), Color(0xFF145C45), Color(0xFFDFF5E8), Color(0xFF34C78A))
    ChapterAccent.BLUE -> ChapterColors(Color(0xFF1D6FA5), Color(0xFF134B73), Color(0xFFE0F2FE), Color(0xFF38B6FF))
    ChapterAccent.CORAL -> ChapterColors(Color(0xFFD9532F), Color(0xFF9F3519), Color(0xFFFFEAE2), Color(0xFFFF8C42))
    ChapterAccent.VIOLET -> ChapterColors(Color(0xFF6A3CD1), Color(0xFF4A229F), Color(0xFFF0EBFF), Color(0xFF9B6BFF))
    ChapterAccent.MAGENTA -> ChapterColors(Color(0xFFD0297B), Color(0xFF961855), Color(0xFFFFEAF4), Color(0xFFFF5FA2))
    ChapterAccent.GOLD -> ChapterColors(Color(0xFFD98200), Color(0xFF9C5D00), Color(0xFFFFF4CE), Color(0xFFFFB703))
}

@Composable
private fun Trail(p: LearningProgress, scroll: androidx.compose.foundation.ScrollState, home: () -> Unit,
    playable: (LearningStage) -> Boolean, enter: (LearningStage) -> Unit) {
    val allowed = GameCourseCatalog.allStages.filter(playable)
    // A replay bookmark must not move the progress marker backwards.
    val next = allowed.firstOrNull { it.id !in p.stageStars }
        ?: allowed.firstOrNull { s -> Route.modules.getValue(s.id).any { it.count(p) != it.size } }
    val access = pl.rowerowymistrz.app.LocalAccess.current
    val parent = pl.rowerowymistrz.app.LocalParent.current
    val stages = GameCourseCatalog.allStages
    val marker = next ?: allowed.lastOrNull()
    val finished = p.diploma != null
    var blocked by rememberSaveable { mutableStateOf<String?>(null) }
    val target = stages.find { it.id == blocked }
    if (target != null && !playable(target)) {
        val premium = !access.stage(target.id)
        ClayDialog(onDismissRequest = { blocked = null }, title = {
            Text(if (premium) "Premium nieaktywne" else "Jeszcze jeden krok")
        }, text = {
            if (premium) {
                Text("Pierwszy rozdział jest bezpłatny. Po jednorazowym zakupie Premium dostępny będzie cały kurs i wszystkie znaki oraz sygnały w bazie. Etapy nadal zaliczasz po kolei. Twoje postępy zostaną zachowane.")
            } else {
                val previous = stages[stages.indexOf(target) - 1]
                Text("Najpierw zalicz etap ${previous.order} – ${previous.titlePl}. Zdobądź co najmniej jedną gwiazdkę, a ten odcinek się otworzy.")
            }
        }, confirmButton = {
            ClayButton({ blocked = null }, Modifier.testTag("dismissLock")) { Text("Wróć na trasę") }
        }, dismissButton = {
            if (premium) ClayOutlinedButton({ blocked = null; parent() }, Modifier.testTag("parentInfo")) {
                Text("Dla rodzica lub opiekuna")
            }
        })
    }
    val focus = remember { BringIntoViewRequester() }
    var positioned by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        ModuleTopBar("Trasa wyzwań", "Start", "★ ${StageRules.totalStars(p.stageStars)}/60", onBack = home)
        Column(Modifier.weight(1f).widthIn(max = 630.dp).fillMaxWidth().verticalScroll(scroll).padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("START", Modifier.align(Alignment.CenterHorizontally).testTag("routeStart")
                .clay(BrandColors.Sunflower, CircleShape).padding(horizontal = 24.dp, vertical = 7.dp),
                color = BrandColors.Ink, fontWeight = FontWeight.Black)
            GameCourseCatalog.chapters.forEach { ch ->
                val colors = colorsForChapter(ch.accentKey)
                val paid = !access.chapter(ch.order)
                val count = StageRules.completedCount(p.stageStars, ch.stages)
                Column(Modifier.fillMaxWidth().clay(colors.tint, RoundedCornerShape(28.dp))) {
                    Row(Modifier.fillMaxWidth().testTag("chapter${ch.order}")
                        .then(if (paid) Modifier.clayTap(role = Role.Button) { blocked = ch.stages.first().id } else Modifier)
                        .clay(colors.dark, RoundedCornerShape(22.dp)).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ROZDZIAŁ ${ch.order}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(ch.titlePl, color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                        Text(if (paid) "Premium" else "$count / ${ch.stages.size}", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    ch.stages.forEachIndexed { index, stage ->
                        val current = stage == next
                        val finish = stage == ch.stages.last()
                        val stars = p.stageStars[stage.id] ?: 0
                        val locked = !playable(stage)
                        val left = index % 2 == 0
                        val action = when {
                            paid -> "Etap ${stage.order}"
                            locked -> "Po etapie ${stage.order - 1}"
                            current -> if ("unit.${stage.id}" in p.bookmarks) "Kontynuuj →" else "Zacznij →"
                            "unit.${stage.id}" in p.bookmarks -> "Wznów powtórkę"
                            stars > 0 -> "Powtórz"
                            else -> "Zacznij →"
                        }
                        val title = when {
                            stage == GameCourseCatalog.allStages.last() -> "Egzamin końcowy"
                            finish -> "Sprawdzian"
                            else -> stage.titlePl
                        }
                        if (current && !positioned) {
                            val density = androidx.compose.ui.platform.LocalDensity.current
                            androidx.compose.runtime.LaunchedEffect(stage.id) {
                                if (stage.order > 1 && scroll.value == 0) {
                                    val top = with(density) { -57.dp.toPx() }
                                    focus.bringIntoView(androidx.compose.ui.geometry.Rect(0f, top, 1f, with(density) { 140.dp.toPx() }))
                                }
                                positioned = true
                            }
                        }
                        if (stage == marker && !finished) {
                            Box(Modifier.fillMaxWidth().height(57.dp).drawBehind {
                                val center = size.width / 2
                                drawLine(Color.White, Offset(center, 0f), Offset(center, size.height), 29.dp.toPx())
                                drawLine(colors.primary, Offset(center, 0f), Offset(center, size.height), 22.dp.toPx())
                            }, contentAlignment = Alignment.Center) {
                                BikeMarker(stage.order)
                            }
                        }
                        val interact = Modifier.clayTap(role = Role.Button) {
                            if (locked) blocked = stage.id else enter(stage)
                        }
                        Box(Modifier.fillMaxWidth().then(if (current) Modifier.bringIntoViewRequester(focus) else Modifier)
                            .testTag(stage.id).semantics(mergeDescendants = true) { stateDescription = action }
                            .then(interact).drawBehind {
                                val w = size.width
                                val h = size.height
                                val x = if (left) w * .235f else w * .765f
                                val path = Path().apply {
                                    moveTo(w/2, 0f)
                                    cubicTo(if (index == 0 || marker == stage) w/2 else x, h*.21f, x, h*.20f, x, h/2)
                                    cubicTo(x, h*.80f, if (finish || stage.order + 1 == marker?.order) w/2 else x, h*.79f, w/2, h)
                                }
                                drawPath(path, Color.White, style = Stroke(29.dp.toPx()))
                                drawPath(path, if (locked) Color(0xffA2B8BE) else colors.primary, style = Stroke(22.dp.toPx()))
                                drawPath(path, Color.White, style = Stroke(2.dp.toPx(), pathEffect =
                                    PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx()))))
                                val side = if (left) w*.87f else w*.13f
                                drawCircle(colors.border.copy(alpha = .28f), 5.dp.toPx(), Offset(side, h*.12f))
                                drawCircle(Color.White, 3.dp.toPx(), Offset(side + 10.dp.toPx(), h*.17f))
                            }.sizeIn(minHeight = if (current) 134.dp else 108.dp)) {
                            Box(Modifier.align(if (left) Alignment.CenterStart else Alignment.CenterEnd).fillMaxWidth(.47f),
                                contentAlignment = Alignment.Center) {
                                val fill = when {
                                    locked -> Color(0xffDFE9ED)
                                    current -> BrandColors.Sunflower
                                    else -> colors.dark
                                }
                                Box(Modifier.size(if (current) 80.dp else 64.dp)
                                    .clay(Color.White, CircleShape, 5.dp).padding(5.dp)
                                    .clay(fill, CircleShape, 4.dp), contentAlignment = Alignment.Center) {
                                    when {
                                        locked -> ClayStamp(Stamp.LOCK, Modifier.size(26.dp))
                                        finish -> Text("🏁", fontSize = 26.sp)
                                        else -> Text(if (stars > 0) "✓" else stage.order.toString(),
                                            color = if (current) BrandColors.Ink else Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                            Column(Modifier.align(if (left) Alignment.CenterEnd else Alignment.CenterStart)
                                .fillMaxWidth(.54f).padding(horizontal = 8.dp, vertical = 15.dp)
                                .clay(Color.White, RoundedCornerShape(18.dp)).padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(title, color = BrandColors.Ink, textAlign = TextAlign.Center,
                                    fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold)
                                if (finish && stage != GameCourseCatalog.allStages.last()) {
                                    Text(stage.titlePl.substringAfter(": "), color = BrandColors.MutedInk,
                                        fontSize = 12.sp, lineHeight = 14.sp, textAlign = TextAlign.Center)
                                }
                                if (stars > 0) Text("★".repeat(stars), color = colors.dark)
                                Text(action, color = colors.dark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                if (current) Text(Route.modules.getValue(stage.id).meter(p).takeUnless { it == "0/0" }
                                    ?.let { "Materiały $it" } ?: "Etap ${stage.order}", fontSize = 12.sp, color = BrandColors.MutedInk)
                            }
                        }
                    }
                }
            }
            if (finished) Box(Modifier.align(Alignment.CenterHorizontally)) { BikeMarker(21) }
            Text("🏁  META", Modifier.align(Alignment.CenterHorizontally).testTag("routeEnd")
                .clay(BrandColors.Sunflower, CircleShape).padding(horizontal = 24.dp, vertical = 9.dp),
                fontSize = 19.sp, color = BrandColors.Ink, fontWeight = FontWeight.Black)
            Text("Etapy ${StageRules.completedCount(p.stageStars)}/20  •  Materiały ${Route.done(p)}/${Route.total}",
                Modifier.align(Alignment.CenterHorizontally), color = BrandColors.Ink)
        }
    }
}

@Composable
private fun BikeMarker(order: Int) {
    androidx.compose.foundation.Image(
        androidx.compose.ui.res.painterResource(pl.rowerowymistrz.app.R.drawable.module_garage),
        if (order == 21) "Twój rower na mecie" else "Twój rower przy etapie $order",
        Modifier.testTag("bikeMarker$order").size(78.dp, 56.dp)
            .clay(Color.White, RoundedCornerShape(22.dp), 3.dp).scale(1.09f))
}

private data class QueuedStep(
    val step: StageStep,
    val isRetry: Boolean = false
)

private data class RecordedStepAnswer(
    val selectedChoiceId: String? = null,
    val selectedTrueFalse: Boolean? = null,
    val selectedSignId: String? = null,
    val submitted: Boolean = false,
    val isCorrect: Boolean = false,
    val cyclistStoppedAtLine: Boolean = false,
    val clearedPhaseCount: Int = 0,
    val hadIntersectionError: Boolean = false,
    val intersectionFeedback: String? = null,
    val intersectionFeedbackIsError: Boolean = false
)

@Composable
private fun StageRunnerView(
    key: String,
    resume: String,
    store: (String) -> Unit,
    stage: LearningStage,
    chapterMedalTitle: String?,
    chapterMedalEmoji: String?,
    checkpointOnly: Boolean,
    nextStageTitle: String?,
    previousBestStars: Int,
    onStagePassed: (Int) -> Unit,
    onScenarioCompleted: (String) -> Unit,
    onRetryFullStage: () -> Unit,
    onRetryCheckpointOnly: () -> Unit,
    onOpenNextStage: (() -> Unit)?,
    review: () -> Unit,
    certified: Boolean,
    onExitToMap: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val snapshot = remember(key) { runCatching { org.json.JSONObject(resume) }.getOrNull() }
    val finalExam = stage == GameCourseCatalog.allStages.last()
    val chapterEnd = chapterMedalTitle != null
    val only = snapshot?.optBoolean("only") ?: checkpointOnly
    val base = if (only) stage.checkpointSteps else stage.steps
    var queue by remember(key) {
        val retries = snapshot?.optJSONArray("retry")
        mutableStateOf(base.map { QueuedStep(it) } + List(retries?.length() ?: 0) { i ->
            base.getOrNull(retries!!.optInt(i, -1))?.let { QueuedStep(it, true) }
        }.filterNotNull())
    }
    var queueIndex by remember(key) { mutableIntStateOf((snapshot?.optInt("i") ?: 0).coerceIn(queue.indices)) }
    var finished by rememberSaveable(key) { mutableStateOf(false) }
    var checkpointFirstTryCorrect by rememberSaveable(key) { mutableIntStateOf(snapshot?.optInt("score") ?: 0) }
    var outcomeSummary by remember(key) {
        mutableStateOf(if (finished) StageRules.evaluateCheck(checkpointFirstTryCorrect, stage.checkpointCount) else null)
    }
    var currentStreak by remember(key) { mutableIntStateOf(snapshot?.optInt("streak") ?: 0) }
    var bestStreak by rememberSaveable(key) { mutableIntStateOf(snapshot?.optInt("best") ?: 0) }
    var showedCheckpointIntro by remember(key) { mutableStateOf(snapshot?.optBoolean("intro") ?: only) }
    var showingCheckpointIntroCard by remember(key) { mutableStateOf(chapterEnd && (snapshot?.optBoolean("show") ?: (!only && base.first().isCheckpoint))) }
    var stepAnswers by remember(key) {
        mutableStateOf(buildMap<Int, RecordedStepAnswer> {
            queue.indices.forEach { index ->
                val data = snapshot?.optJSONObject(index.toString()) ?: return@forEach
                put(index, RecordedStepAnswer(data.optString("choice").takeIf { it.isNotEmpty() },
                    data.optString("bool").toBooleanStrictOrNull(), data.optString("sign").takeIf { it.isNotEmpty() },
                    data.optBoolean("submitted"), data.optBoolean("correct"), data.optBoolean("stop"),
                    data.optInt("phases"), data.optBoolean("error"), data.optString("feedback").takeIf { it.isNotEmpty() },
                    data.optBoolean("feedbackError")))
            }
        })
    }
    var gradedIndices by remember(key) { mutableStateOf(stepAnswers.filterValues { it.submitted }.keys.toSet()) }
    val serialized = if (finished) "" else org.json.JSONObject().apply {
        put("i", queueIndex).put("only", only).put("score", checkpointFirstTryCorrect)
        put("streak", currentStreak).put("best", bestStreak)
        put("intro", showedCheckpointIntro).put("show", showingCheckpointIntroCard)
        put("retry", org.json.JSONArray(queue.filter { it.isRetry }.map { base.indexOf(it.step) }))
        stepAnswers.forEach { (i, a) ->
            put(i.toString(), org.json.JSONObject().apply {
                put("choice", a.selectedChoiceId).put("bool", a.selectedTrueFalse).put("sign", a.selectedSignId)
                put("submitted", a.submitted).put("correct", a.isCorrect).put("stop", a.cyclistStoppedAtLine)
                put("phases", a.clearedPhaseCount).put("error", a.hadIntersectionError)
                put("feedback", a.intersectionFeedback).put("feedbackError", a.intersectionFeedbackIsError)
            })
        }
    }.toString()
    androidx.compose.runtime.LaunchedEffect(key, serialized) { store(serialized) }

    // Transient intersection animation/hint state
    var wrongAttemptTick by remember(key, queueIndex) { mutableIntStateOf(0) }
    var lastWrongParticipantId by remember(key, queueIndex) { mutableStateOf<String?>(null) }
    var showHintOverlay by remember(key, queueIndex) { mutableStateOf(false) }
    var replayStepIndex by remember(key, queueIndex) { mutableStateOf<Int?>(null) }
    var replayStepTrigger by remember(key, queueIndex) { mutableIntStateOf(0) }

    val currentItem = queue.getOrNull(queueIndex)
    val totalCheckpoints = stage.checkpointCount
    val progressFraction = if (finished) 1f else (queueIndex.toFloat() / queue.size.coerceAtLeast(1).toFloat())

    fun updateAnswer(index: Int, transform: (RecordedStepAnswer) -> RecordedStepAnswer) {
        val prev = stepAnswers[index] ?: RecordedStepAnswer()
        stepAnswers = stepAnswers + (index to transform(prev))
    }

    fun registerGradedResult(index: Int, item: QueuedStep, isCorrect: Boolean) {
        if (index in gradedIndices) return
        gradedIndices = gradedIndices + index
        if (isCorrect) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            currentStreak++
            if (currentStreak > bestStreak) bestStreak = currentStreak
            if (item.step.isCheckpoint && !item.isRetry) {
                checkpointFirstTryCorrect++
            }
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            currentStreak = 0
            if (item.step.isCheckpoint && !item.isRetry && item.step !is StageStep.IntersectionChallenge) {
                queue = queue + QueuedStep(item.step, isRetry = true)
            }
        }
    }

    fun goBackOneStep() {
        if (showingCheckpointIntroCard) {
            showedCheckpointIntro = false
            showingCheckpointIntroCard = false
            queueIndex = (queueIndex - 1).coerceAtLeast(0)
        } else if (queueIndex > 0) {
            queueIndex--
        }
    }

    fun advanceOrFinish() {
        val nextIndex = queueIndex + 1
        if (nextIndex >= queue.size) {
            val summary = StageRules.evaluateCheck(checkpointFirstTryCorrect, totalCheckpoints)
            outcomeSummary = summary
            finished = true
            if (summary.passed) {
                onStagePassed(summary.stars)
            }
        } else {
            val nextItem = queue[nextIndex]
            if (chapterEnd && !showedCheckpointIntro && nextItem.step.isCheckpoint && !nextItem.isRetry) {
                showedCheckpointIntro = true
                showingCheckpointIntroCard = true
            }
            queueIndex = nextIndex
        }
    }

    BackHandler(enabled = !finished && (showingCheckpointIntroCard || queueIndex > 0)) {
        goBackOneStep()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ModuleTopBar(
            title = stage.titlePl,
            backLabel = "Mapa",
            badgeText = if (currentStreak >= 2 && !finished) {
                "🔥 x$currentStreak"
            } else {
                stage.badgeLabelPl
            },
            badgeBg = if (currentStreak >= 2 && !finished) BrandColors.CoralTint else BrandColors.GreenTint,
            badgeFg = if (currentStreak >= 2 && !finished) BrandColors.CoralAccent else BrandColors.Forest,
            showHome = true,
            onBack = onExitToMap
        )

        BikeRouteProgressBar(
            progress = progressFraction,
            milestones = stage.checkpointCount
        )

        if (finished && outcomeSummary != null) {
            StageResultView(
                stage = stage,
                chapterMedalTitle = chapterMedalTitle,
                chapterMedalEmoji = chapterMedalEmoji,
                summary = outcomeSummary!!,
                bestStreak = bestStreak,
                previousBestStars = previousBestStars,
                nextStageTitle = nextStageTitle,
                onRetryCheckpointOnly = onRetryCheckpointOnly,
                onRetryFullStage = onRetryFullStage,
                onOpenNextStage = onOpenNextStage,
                review = review, certified = certified,
                onExitToMap = onExitToMap
            )
        } else if (showingCheckpointIntroCard) {
            CheckpointIntroCard(
                checkpointCount = totalCheckpoints, finalExam = finalExam,
                onBack = ::goBackOneStep,
                onStart = { showingCheckpointIntroCard = false }
            )
        } else if (currentItem != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClaySurface(
                    color = when {
                        currentItem.isRetry -> BrandColors.CoralTint
                        currentItem.step.isCheckpoint -> BrandColors.YellowTint
                        else -> BrandColors.BlueTint
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = when {
                            currentItem.isRetry -> "↻ POWTÓRKA BŁĘDU"
                            currentItem.step.isCheckpoint && finalExam -> "🏁 EGZAMIN"
                            currentItem.step.isCheckpoint && chapterEnd -> "🏁 SPRAWDZIAN"
                            currentItem.step.isCheckpoint -> "★ ĆWICZENIE"
                            currentItem.step is StageStep.TheoryCard -> "📖 KRÓTKA WSKAZÓWKA"
                            else -> "🎯 TRENING"
                        },
                        color = when {
                            currentItem.isRetry -> BrandColors.CoralAccent
                            currentItem.step.isCheckpoint -> BrandColors.AmberAccent
                            else -> BrandColors.BlueAccent
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = "Krok ${queueIndex + 1} / ${queue.size}",
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedContent(
                targetState = queueIndex to currentItem,
                transitionSpec = {
                    val forward = targetState.first >= initialState.first
                    if (forward) {
                        (slideInHorizontally { it / 4 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally { -it / 4 } + fadeOut(tween(180)))
                    } else {
                        (slideInHorizontally { -it / 4 } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally { it / 4 } + fadeOut(tween(180)))
                    }
                },
                modifier = Modifier.weight(1f),
                label = "stage_step_transition"
            ) { (animatedIndex, animatedItem) ->
                val isActiveStep = animatedIndex == queueIndex
                val ans = stepAnswers[animatedIndex] ?: RecordedStepAnswer()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (val step = animatedItem.step) {
                        is StageStep.TheoryCard -> {
                            TheoryStepContent(
                                step = step,
                                onNext = {
                                    if (isActiveStep) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        advanceOrFinish()
                                    }
                                }
                            )
                        }

                        is StageStep.ChoiceQuestion -> {
                            ChoiceStepContent(
                                step = step,
                                selectedOptionId = ans.selectedChoiceId,
                                submitted = ans.submitted,
                                isCorrect = ans.isCorrect,
                                onSelectOption = { optId ->
                                    if (isActiveStep && !ans.submitted) {
                                        val ok = optId == step.correctOptionId
                                        updateAnswer(animatedIndex) {
                                            it.copy(selectedChoiceId = optId, submitted = true, isCorrect = ok)
                                        }
                                        registerGradedResult(animatedIndex, animatedItem, ok)
                                    }
                                },
                                onNext = { if (isActiveStep) advanceOrFinish() }
                            )
                        }

                        is StageStep.TrueFalseQuestion -> {
                            TrueFalseStepContent(
                                step = step,
                                selectedValue = ans.selectedTrueFalse,
                                submitted = ans.submitted,
                                isCorrect = ans.isCorrect,
                                onSelect = { value ->
                                    if (isActiveStep && !ans.submitted) {
                                        val ok = value == step.statementIsTrue
                                        updateAnswer(animatedIndex) {
                                            it.copy(selectedTrueFalse = value, submitted = true, isCorrect = ok)
                                        }
                                        registerGradedResult(animatedIndex, animatedItem, ok)
                                    }
                                },
                                onNext = { if (isActiveStep) advanceOrFinish() }
                            )
                        }

                        is StageStep.FindSignQuestion -> {
                            FindSignStepContent(
                                step = step,
                                selectedSignId = ans.selectedSignId,
                                submitted = ans.submitted,
                                isCorrect = ans.isCorrect,
                                onPickSign = { signId ->
                                    if (isActiveStep && !ans.submitted) {
                                        val ok = signId == step.correctSignId
                                        updateAnswer(animatedIndex) {
                                            it.copy(selectedSignId = signId, submitted = true, isCorrect = ok)
                                        }
                                        registerGradedResult(animatedIndex, animatedItem, ok)
                                    }
                                },
                                onNext = { if (isActiveStep) advanceOrFinish() }
                            )
                        }

                        is StageStep.IntersectionChallenge -> {
                            val scenario = remember(step.scenarioId) {
                                IntersectionCatalog.scenarios.firstOrNull { it.id == step.scenarioId }
                            }
                            if (scenario == null) {
                                InfoBlockCard(
                                    title = "Scenariusz niedostępny",
                                    body = "Nie udało się wczytać mapy skrzyżowania.",
                                    accentColor = BrandColors.ErrorInk,
                                    containerColor = BrandColors.ErrorBg
                                )
                                ClayButton(
                                    onClick = { if (isActiveStep) advanceOrFinish() },
                                    modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 48.dp)
                                ) {
                                    Text("Dalej →")
                                }
                            } else {
                                val requiresStop = TurnOrderGameEngine.requiresStopBeforeMoving(scenario)
                                val totalPhases = TurnOrderGameEngine.totalPhases(scenario)
                                val clearedOrder = TurnOrderGameEngine.clearedOrderByParticipant(scenario, ans.clearedPhaseCount)
                                val dynamicPrompt = TurnOrderGameEngine.currentPrompt(
                                    scenario = scenario,
                                    stoppedAtLine = ans.cyclistStoppedAtLine,
                                    clearedPhaseCount = ans.clearedPhaseCount
                                )

                                fun handleStop() {
                                    if (!isActiveStep || ans.submitted) return
                                    val outcome = TurnOrderGameEngine.evaluateStop(scenario, ans.cyclistStoppedAtLine)
                                    if (outcome.isCorrect) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        lastWrongParticipantId = null
                                        updateAnswer(animatedIndex) {
                                            it.copy(
                                                cyclistStoppedAtLine = true,
                                                intersectionFeedback = outcome.feedbackPl,
                                                intersectionFeedbackIsError = false
                                            )
                                        }
                                    }
                                }

                                fun handlePick(participantId: String) {
                                    if (!isActiveStep || ans.submitted) return
                                    val outcome = TurnOrderGameEngine.evaluateParticipantPick(
                                        scenario = scenario,
                                        stoppedAtLine = ans.cyclistStoppedAtLine,
                                        clearedPhaseCount = ans.clearedPhaseCount,
                                        participantId = participantId
                                    )
                                    if (outcome.isCorrect) {
                                        lastWrongParticipantId = null
                                        if (outcome.completedScenario) {
                                            val flawless = !ans.hadIntersectionError
                                            updateAnswer(animatedIndex) {
                                                it.copy(
                                                    clearedPhaseCount = outcome.nextClearedPhaseCount,
                                                    submitted = true,
                                                    isCorrect = flawless,
                                                    intersectionFeedback = outcome.feedbackPl,
                                                    intersectionFeedbackIsError = false
                                                )
                                            }
                                            onScenarioCompleted(scenario.id)
                                            registerGradedResult(animatedIndex, animatedItem, flawless)
                                        } else {
                                            updateAnswer(animatedIndex) {
                                                it.copy(
                                                    clearedPhaseCount = outcome.nextClearedPhaseCount,
                                                    intersectionFeedback = outcome.feedbackPl,
                                                    intersectionFeedbackIsError = false
                                                )
                                            }
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    } else {
                                        wrongAttemptTick++
                                        lastWrongParticipantId = participantId
                                        updateAnswer(animatedIndex) {
                                            it.copy(
                                                hadIntersectionError = true,
                                                intersectionFeedback = outcome.feedbackPl,
                                                intersectionFeedbackIsError = true
                                            )
                                        }
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                }

                                Text(
                                    text = step.promptPl,
                                    color = BrandColors.Ink,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                OrderStepTracker(
                                    requiresStop = requiresStop,
                                    stoppedAtLine = ans.cyclistStoppedAtLine,
                                    totalPhases = totalPhases,
                                    clearedPhaseCount = ans.clearedPhaseCount,
                                    onReplayStep = { idx ->
                                        replayStepIndex = idx
                                        replayStepTrigger++
                                    }
                                )

                                InteractiveIntersectionMap(
                                    spec = scenario.diagram,
                                    requiresStop = requiresStop,
                                    stoppedAtLine = ans.cyclistStoppedAtLine,
                                    clearedPhaseCount = ans.clearedPhaseCount,
                                    clearedOrderByParticipant = clearedOrder,
                                    completed = ans.submitted,
                                    wrongAttemptTick = wrongAttemptTick,
                                    lastWrongParticipantId = lastWrongParticipantId,
                                    showHintOverlay = showHintOverlay,
                                    externalReplayStepIndex = replayStepIndex,
                                    externalReplayTrigger = replayStepTrigger,
                                    onStopTapped = ::handleStop,
                                    onParticipantTapped = ::handlePick
                                )

                                if (!ans.submitted) {
                                    ClaySurface(
                                        color = BrandColors.BlueTint,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = dynamicPrompt,
                                            color = BrandColors.Ink,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ClayOutlinedButton(
                                            onClick = { showHintOverlay = !showHintOverlay },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.sizeIn(minHeight = 44.dp)
                                        ) {
                                            Text(
                                                text = if (showHintOverlay) "✓ Podpowiedź" else "👁 Podświetl drogę",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (requiresStop) {
                                            ClayOutlinedButton(
                                                onClick = ::handleStop,
                                                enabled = !ans.cyclistStoppedAtLine,
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(
                                                    1.5.dp,
                                                    if (ans.cyclistStoppedAtLine) BrandColors.Forest else BrandColors.ErrorInk
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .sizeIn(minHeight = 44.dp)
                                            ) {
                                                Text(
                                                    text = if (ans.cyclistStoppedAtLine) "STOP ✓" else "🛑 STOP",
                                                    color = if (ans.cyclistStoppedAtLine) BrandColors.Forest else BrandColors.ErrorInk,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        scenario.diagram.participants.forEach { participant ->
                                            ParticipantOrderButton(
                                                participant = participant,
                                                clearedOrder = clearedOrder[participant.id],
                                                onClick = { handlePick(participant.id) }
                                            )
                                        }
                                    }
                                }

                                if (ans.intersectionFeedback != null) {
                                    InfoBlockCard(
                                        title = when {
                                            ans.submitted && !ans.hadIntersectionError -> "Bezbłędny przejazd!"
                                            ans.submitted -> "Dobrze, udało się!"
                                            ans.intersectionFeedbackIsError -> "Spróbuj jeszcze raz"
                                            else -> "Świetny ruch!"
                                        },
                                        body = if (ans.submitted) scenario.explanationPl else ans.intersectionFeedback,
                                        accentColor = if (ans.intersectionFeedbackIsError && !ans.submitted) BrandColors.ErrorInk else BrandColors.Forest,
                                        containerColor = if (ans.intersectionFeedbackIsError && !ans.submitted) BrandColors.ErrorBg else BrandColors.GreenTint
                                    )
                                }

                                if (ans.submitted) {
                                    ClayButton(
                                        onClick = { if (isActiveStep) advanceOrFinish() },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .sizeIn(minHeight = 52.dp)
                                    ) {
                                        Text("Dalej →", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun CheckpointIntroCard(
    finalExam: Boolean,
    checkpointCount: Int,
    onBack: () -> Unit,
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()).padding(vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ClaySurface(
            color = BrandColors.YellowTint,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(2.dp, BrandColors.Sunflower),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (finalExam) "Egzamin końcowy" else "Sprawdzian rozdziału",
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Liczba zadań: $checkpointCount. Zdobądź co najmniej 50%, aby zaliczyć. Za 100% dostaniesz 3 gwiazdki!",
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                ClayButton(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = 52.dp)
                ) {
                    Text(if (finalExam) "Zaczynam egzamin →" else "Zaczynam sprawdzian →", fontWeight = FontWeight.ExtraBold)
                }
                ClayOutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = 48.dp)
                ) {
                    Text("← Wstecz", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TheoryStepContent(
    step: StageStep.TheoryCard,
    onNext: () -> Unit
) {
    val sign = RoadSignLearningCatalog.signById(step.signId)
    ClayCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (sign != null) {
                RoadSignSvg(
                    assetKey = sign.imageAssetKey,
                    contentDescription = "Znak ${sign.code}: ${sign.namePl}",
                    plateColor = BrandColors.SignPlateBg,
                    contentPadding = 12.dp,
                    modifier = Modifier
                        .size(168.dp)
                )
            }
            Text(
                text = step.headingPl,
                color = BrandColors.Ink,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = step.tipPl,
                color = BrandColors.Ink,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                lineHeight = 23.sp
            )
            ClaySurface(
                color = BrandColors.YellowTint,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BrandColors.Sunflower),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Uważaj na częsty błąd",
                        color = BrandColors.AmberAccent,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = step.mistakePl,
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }

    ClayButton(
        onClick = onNext,
        colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 52.dp)
    ) {
        Text("Rozumiem, dalej →", fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun ChoiceStepContent(
    step: StageStep.ChoiceQuestion,
    selectedOptionId: String?,
    submitted: Boolean,
    isCorrect: Boolean,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit
) {
    val displaySign = step.displaySignId?.let { RoadSignLearningCatalog.signById(it) }

    if (displaySign != null) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            RoadSignSvg(
                assetKey = displaySign.imageAssetKey,
                contentDescription = "Ilustracja pytania: znak ${displaySign.code}",
                modifier = Modifier.size(136.dp)
            )
        }
    }

    Text(
        text = step.promptPl,
        color = BrandColors.Ink,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        step.options.forEach { option ->
            QuizOptionCard(
                text = option.textPl,
                chosen = selectedOptionId == option.id,
                isCorrectOption = option.id == step.correctOptionId,
                submitted = submitted,
                isMultiChoice = false,
                onClick = { onSelectOption(option.id) }
            )
        }
    }

    if (submitted) {
        FeedbackAndNext(
            isCorrect = isCorrect,
            explanation = step.explanationPl,
            onNext = onNext
        )
    }
}

@Composable
private fun TrueFalseStepContent(
    step: StageStep.TrueFalseQuestion,
    selectedValue: Boolean?,
    submitted: Boolean,
    isCorrect: Boolean,
    onSelect: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    val displaySign = step.displaySignId?.let { RoadSignLearningCatalog.signById(it) }

    if (displaySign != null) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            RoadSignSvg(
                assetKey = displaySign.imageAssetKey,
                contentDescription = "Ilustracja pytania: znak ${displaySign.code}",
                modifier = Modifier.size(144.dp)
            )
        }
    }

    ClaySurface(
        color = BrandColors.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = step.promptPl,
            color = BrandColors.Ink,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(20.dp)
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TrueFalseButton(
            label = "✓ ${step.trueLabelPl}",
            isOptionTrue = true,
            statementIsTrue = step.statementIsTrue,
            chosen = selectedValue == true,
            submitted = submitted,
            modifier = Modifier.weight(1f),
            onClick = { onSelect(true) }
        )
        TrueFalseButton(
            label = "✗ ${step.falseLabelPl}",
            isOptionTrue = false,
            statementIsTrue = step.statementIsTrue,
            chosen = selectedValue == false,
            submitted = submitted,
            modifier = Modifier.weight(1f),
            onClick = { onSelect(false) }
        )
    }

    if (submitted) {
        FeedbackAndNext(
            isCorrect = isCorrect,
            explanation = step.explanationPl,
            onNext = onNext
        )
    }
}

@Composable
private fun TrueFalseButton(
    label: String,
    isOptionTrue: Boolean,
    statementIsTrue: Boolean,
    chosen: Boolean,
    submitted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isRightOption = isOptionTrue == statementIsTrue
    val bg = when {
        submitted && isRightOption -> BrandColors.GreenTint
        submitted && chosen && !isRightOption -> BrandColors.ErrorBg
        isOptionTrue -> Color(0xFFF0FAF5)
        else -> Color(0xFFFFF3F0)
    }
    val border = when {
        submitted && isRightOption -> BrandColors.Forest
        submitted && chosen && !isRightOption -> BrandColors.ErrorInk
        isOptionTrue -> BrandColors.Forest.copy(alpha = 0.4f)
        else -> BrandColors.CoralAccent.copy(alpha = 0.4f)
    }
    val textColor = when {
        submitted && isRightOption -> BrandColors.ForestDark
        submitted && chosen && !isRightOption -> BrandColors.ErrorInk
        isOptionTrue -> BrandColors.ForestDark
        else -> BrandColors.CoralAccent
    }

    ClaySurface(
        color = bg,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, border),
        modifier = modifier
            .sizeIn(minHeight = 68.dp)
            .clayTap(enabled = !submitted, role = Role.Button, onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = label,
                color = textColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FindSignStepContent(
    step: StageStep.FindSignQuestion,
    selectedSignId: String?,
    submitted: Boolean,
    isCorrect: Boolean,
    onPickSign: (String) -> Unit,
    onNext: () -> Unit
) {
    Text(
        text = step.promptPl,
        color = BrandColors.Ink,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold
    )
    Text(
        text = "Dotknij właściwego znaku na planszy poniżej:",
        color = BrandColors.MutedInk,
        style = MaterialTheme.typography.bodySmall
    )

    val rows = step.optionSignIds.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { signId ->
                    val sign = RoadSignLearningCatalog.signById(signId)
                    val chosen = selectedSignId == signId
                    val isRight = signId == step.correctSignId
                    val bg = when {
                        submitted && isRight -> BrandColors.GreenTint
                        submitted && chosen && !isRight -> BrandColors.ErrorBg
                        else -> BrandColors.White
                    }
                    val border = when {
                        submitted && isRight -> BrandColors.Forest
                        submitted && chosen && !isRight -> BrandColors.ErrorInk
                        else -> BrandColors.CardBorder
                    }

                    ClaySurface(
                        color = bg,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(if (submitted && (isRight || chosen)) 2.5.dp else 1.5.dp, border),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1.20f)
                            .clayTap(
                                enabled = !submitted,
                                role = Role.Button,
                                onClickLabel = "Wybierz znak",
                                onClick = { onPickSign(signId) }
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            RoadSignSvg(
                                assetKey = sign?.imageAssetKey,
                                contentDescription = if (submitted && sign != null) {
                                    "Znak ${sign.code}: ${sign.namePl}"
                                } else {
                                    "Opcja znaku drogowego"
                                },
                                plateColor = Color.Transparent,
                                contentPadding = 4.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                            if (submitted && sign != null) {
                                Text(
                                    text = if (isRight) "✓ ${sign.code}" else sign.code,
                                    color = if (isRight) BrandColors.ForestDark else BrandColors.MutedInk,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    if (submitted) {
        FeedbackAndNext(
            isCorrect = isCorrect,
            explanation = step.explanationPl,
            onNext = onNext
        )
    }
}

@Composable
private fun FeedbackAndNext(
    isCorrect: Boolean,
    explanation: String,
    onNext: () -> Unit
) {
    InfoBlockCard(
        title = if (isCorrect) "Brawo! Dobrze!" else "Ups — zapamiętaj to!",
        body = explanation,
        accentColor = if (isCorrect) BrandColors.Forest else BrandColors.ErrorInk,
        containerColor = if (isCorrect) BrandColors.GreenTint else BrandColors.ErrorBg
    )
    ClayButton(
        onClick = onNext,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isCorrect) BrandColors.Forest else BrandColors.AmberAccent
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 52.dp)
    ) {
        Text("Dalej →", fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun StageResultView(
    stage: LearningStage,
    chapterMedalTitle: String?,
    chapterMedalEmoji: String?,
    summary: StageOutcomeSummary,
    bestStreak: Int,
    previousBestStars: Int,
    nextStageTitle: String?,
    onRetryCheckpointOnly: () -> Unit,
    onRetryFullStage: () -> Unit,
    onOpenNextStage: (() -> Unit)?,
    review: () -> Unit,
    certified: Boolean,
    onExitToMap: () -> Unit
) {
    val newlyEarnedStars = (summary.stars - previousBestStars).coerceAtLeast(0)
    val bonusPoints = newlyEarnedStars * StageRules.POINTS_PER_STAR

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ClaySurface(
            color = if (summary.passed) BrandColors.GreenTint else BrandColors.YellowTint,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(
                2.dp,
                if (summary.passed) BrandColors.Forest else BrandColors.Sunflower
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (summary.passed) {
                    CelebrationTrophyIllustration(modifier = Modifier.size(110.dp))
                } else {
                    Text(
                        text = "💪",
                        fontSize = 52.sp,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (s in 1..3) {
                        ClayStamp(Stamp.STAR, Modifier.size(42.dp), earned = s <= summary.stars)
                    }
                }

                Text(
                    text = when {
                        summary.stars == 3 -> "Perfekcyjnie! 3 gwiazdki!"
                        summary.stars == 2 -> "Świetna robota! Etap zaliczony!"
                        summary.stars == 1 -> "Brawo! Etap zaliczony!"
                        else -> "Spróbuj jeszcze raz!"
                    },
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Za pierwszym razem: ${summary.firstTryCorrect} / ${summary.totalCheckpoints} (${summary.percent}%)" +
                        if (bestStreak >= 2) " • Najlepsza seria: $bestStreak" else "",
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                if (bonusPoints > 0) {
                    ClaySurface(
                        color = BrandColors.YellowTint,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, BrandColors.Sunflower)
                    ) {
                        Text(
                            text = "+$bonusPoints pkt do rangi!",
                            color = BrandColors.AmberAccent,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                if (summary.passed && chapterMedalTitle != null) {
                    ClaySurface(
                        color = BrandColors.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, BrandColors.Sunflower)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = chapterMedalEmoji ?: "🏅",
                                fontSize = 22.sp,
                                modifier = Modifier.clearAndSetSemantics {}
                            )
                            Text(
                                text = if (previousBestStars == 0) {
                                    "Nowy medal rozdziału: $chapterMedalTitle!"
                                } else {
                                    "Medal rozdziału: $chapterMedalTitle"
                                },
                                color = BrandColors.AmberAccent,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                if (!summary.passed) {
                    Text(
                        text = "Aby zaliczyć etap, zdobądź co najmniej 50% w zadaniach z gwiazdką.",
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                } else if (nextStageTitle != null) {
                    Text(
                        text = "🔓 Odblokowano: $nextStageTitle",
                        color = BrandColors.ForestDark,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (stage == GameCourseCatalog.allStages.last()) {
            if (certified) ClayButton(pl.rowerowymistrz.app.LocalShortcuts.current.profile,
                Modifier.fillMaxWidth()) { Text("Mój certyfikat") }
            else if (summary.passed) Text("Dokończ materiały na trasie, aby odebrać certyfikat.")
            ClayTextButton(review, Modifier.testTag("reviewAll")) { Text("Powtórka • 23 pytania") }
        }
        if (summary.passed && onOpenNextStage != null) {
            ClayButton(
                onClick = onOpenNextStage,
                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 52.dp)
            ) {
                Text("Następny etap →", fontWeight = FontWeight.ExtraBold)
            }
        } else if (!summary.passed) {
            ClayButton(
                onClick = onRetryCheckpointOnly,
                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 52.dp)
            ) {
                Text("Powtórz zadania ↻", fontWeight = FontWeight.ExtraBold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClayOutlinedButton(
                onClick = onRetryFullStage,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .sizeIn(minHeight = 48.dp)
            ) {
                Text("Powtórz etap")
            }
            ClayOutlinedButton(
                onClick = onExitToMap,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .sizeIn(minHeight = 48.dp)
            ) {
                Text("Mapa etapów")
            }
        }
    }
}
