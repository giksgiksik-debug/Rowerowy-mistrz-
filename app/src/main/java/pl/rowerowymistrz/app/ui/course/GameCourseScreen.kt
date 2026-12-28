package pl.rowerowymistrz.app.ui.course

import pl.rowerowymistrz.app.domain.education.Route
import pl.rowerowymistrz.app.domain.education.Stop
import androidx.compose.ui.platform.testTag
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
    val activeStage = stages.getOrNull(activeStageIndex)
    val mapScroll = rememberScrollState()
    val holder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    var stopId by rememberSaveable { mutableStateOf<String?>(null) }
    var reviewAll by rememberSaveable { mutableStateOf(false) }
    if (reviewAll) {
        pl.rowerowymistrz.app.ui.home.RoadSignLearningScreen(progress, onQuizCompleted = onStudyQuiz,
            reviewAll = true, onBack = { reviewAll = false })
        return
    }
    val stop = Route.stops.find { it.id == stopId }
    if (stop != null) {
        if (stop.lesson != null) {
            pl.rowerowymistrz.app.ui.home.RoadSignLearningScreen(progress, stop.id, onMaster, onStudyQuiz) { stopId = null }
        } else {
            BackHandler { stopId = null }
            StudyDeck(stop, progress, onMaster) { stopId = null }
        }
        return
    }
    BackHandler(enabled = activeStage != null) {
        activeStageId = null
        checkpointOnlyRun = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (activeStage == null) {
            holder.SaveableStateProvider("map") { CourseMapView(
                chapters = chapters,
                stages = stages,
                progress = progress,
                mapScroll = mapScroll,
                onStudy = { stopId = it.id },
                onReview = { reviewAll = true },
                onSelectStage = { stage ->
                    activeStageId = stage.id
                    checkpointOnlyRun = false
                    runNonce++
                },
                onBack = onBack
            ) }
        } else {
            val nextStage = stages.getOrNull(activeStageIndex + 1)
            val currentChapter = StageRules.chapterForStage(activeStage.id, chapters)
            val isChapterFinalStage = currentChapter?.stages?.lastOrNull()?.id == activeStage.id
            StageRunnerView(
                key = "${activeStage.id}_$runNonce",
                stage = activeStage,
                chapterMedalTitle = if (isChapterFinalStage) currentChapter?.medalTitlePl else null,
                chapterMedalEmoji = if (isChapterFinalStage) currentChapter?.medalEmoji else null,
                checkpointOnly = checkpointOnlyRun,
                nextStageTitle = nextStage?.titlePl,
                previousBestStars = progress.stageStars[activeStage.id] ?: 0,
                onStagePassed = { stars -> onStageCompleted(activeStage.id, stars) },
                onScenarioCompleted = onScenarioCompleted,
                onRetryFullStage = {
                    checkpointOnlyRun = false
                    runNonce++
                },
                onRetryCheckpointOnly = {
                    checkpointOnlyRun = true
                    runNonce++
                },
                onOpenNextStage = if (nextStage != null) {
                    {
                        activeStageId = nextStage.id
                        checkpointOnlyRun = false
                        runNonce++
                    }
                } else {
                    null
                },
                onExitToMap = {
                    activeStageId = null
                    checkpointOnlyRun = false
                }
            )
        }
    }
}

private data class ChapterColors(
    val primary: Color,
    val dark: Color,
    val tint: Color,
    val border: Color
)

private fun colorsForChapter(accent: ChapterAccent): ChapterColors = when (accent) {
    ChapterAccent.EMERALD -> ChapterColors(Color(0xFF1D8A56), Color(0xFF145C45), Color(0xFFDFF5E8), Color(0xFF34C78A))
    ChapterAccent.BLUE -> ChapterColors(Color(0xFF1D6FA5), Color(0xFF134B73), Color(0xFFE0F2FE), Color(0xFF38B6FF))
    ChapterAccent.CORAL -> ChapterColors(Color(0xFFD9532F), Color(0xFF9F3519), Color(0xFFFFEAE2), Color(0xFFFF8C42))
    ChapterAccent.VIOLET -> ChapterColors(Color(0xFF6A3CD1), Color(0xFF4A229F), Color(0xFFF0EBFF), Color(0xFF9B6BFF))
    ChapterAccent.MAGENTA -> ChapterColors(Color(0xFFD0297B), Color(0xFF961855), Color(0xFFFFEAF4), Color(0xFFFF5FA2))
    ChapterAccent.GOLD -> ChapterColors(Color(0xFFD98200), Color(0xFF9C5D00), Color(0xFFFFF4CE), Color(0xFFFFB703))
}

@Composable
private fun CourseMapView(
    chapters: List<CourseChapter>,
    stages: List<LearningStage>,
    progress: LearningProgress,
    mapScroll: androidx.compose.foundation.ScrollState,
    onStudy: (Stop) -> Unit,
    onReview: () -> Unit,
    onSelectStage: (LearningStage) -> Unit,
    onBack: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val completedCount = StageRules.completedCount(progress.stageStars, stages)
    val completedChapters = StageRules.completedChaptersCount(progress.stageStars, chapters)
    val earnedStars = StageRules.totalStars(progress.stageStars, stages)
    val maxStars = stages.size * 3
    var lockedNotice by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ModuleTopBar(
            title = GameCourseCatalog.COURSE_TITLE,
            backLabel = "Start",
            badgeText = "$completedCount/${stages.size} etapów",
            badgeBg = BrandColors.YellowTint,
            badgeFg = BrandColors.AmberAccent,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(mapScroll),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Course overview banner
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = BrandColors.ForestDark,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.linearGradient(
                            listOf(BrandColors.ForestDark, BrandColors.Forest, BrandColors.MintGlow)
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = Color(0x33FFFFFF), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "${chapters.size} ROZDZIAŁÓW • ${stages.size} ETAPÓW",
                                    color = BrandColors.Sunflower,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(color = Color(0x33FFFFFF), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "★ $earnedStars / $maxStars",
                                    color = BrandColors.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Text(
                            text = "Twoja droga do karty rowerowej",
                            color = BrandColors.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Karty i lekcje • ${Route.done(progress)}/${Route.total}  ·  Etapy dają gwiazdki i części do roweru.",
                            color = Color(0xFFE7F7EE),
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 19.sp
                        )
                        BikeRouteProgressBar(
                            progress = (completedCount + Route.done(progress)).toFloat() / (stages.size + Route.total),
                            milestones = chapters.size
                        )
                        val next = Route.next(progress)
                        val stage = StageRules.nextPlayableStage(progress.stageStars)
                        if (next != null || completedCount < stages.size) {
                            val study = next != null && (completedCount == stages.size || stage == null ||
                                next.chapter <= (StageRules.chapterForStage(stage.id, chapters)?.order ?: 1))
                            Button(onClick = {
                                if (study) onStudy(next) else if (stage != null) onSelectStage(stage)
                            }, modifier = Modifier.fillMaxWidth().testTag("resumeRoute"),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Sunflower, contentColor = BrandColors.Ink)) {
                                Text("Dalej • " + if (study) next?.title.orEmpty() else stage?.titlePl.orEmpty())
                            }
                        }
                    }
                }
            }

            // Chapter medals trophy shelf
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Medale rozdziałów",
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(color = BrandColors.YellowTint, shape = RoundedCornerShape(50)) {
                        Text(
                            text = "$completedChapters / ${chapters.size}",
                            color = BrandColors.AmberAccent,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(chapters, key = { it.id }) { chapter ->
                        val unlocked = StageRules.isChapterCompleted(chapter, progress.stageStars)
                        val c = colorsForChapter(chapter.accentKey)
                        Surface(
                            color = if (unlocked) c.tint else Color(0xFFF3F6F5),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(
                                width = if (unlocked) 2.dp else 1.dp,
                                color = if (unlocked) c.border else BrandColors.CardBorder
                            ),
                            modifier = Modifier.width(126.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) c.primary else Color(0xFFDDE5E2))
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unlocked) chapter.medalEmoji else "🔒",
                                        fontSize = 20.sp,
                                        modifier = Modifier.clearAndSetSemantics {}
                                    )
                                }
                                Text(
                                    text = chapter.medalTitlePl,
                                    color = if (unlocked) c.dark else BrandColors.MutedInk,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                                Text(
                                    text = "Rozdział ${chapter.order}",
                                    color = BrandColors.MutedInk,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            if (lockedNotice != null) {
                InfoBlockCard(
                    title = "Etap jest jeszcze zamknięty",
                    body = lockedNotice!!,
                    accentColor = BrandColors.AmberAccent,
                    containerColor = BrandColors.YellowTint
                )
            }

            // Chapters and winding stage nodes
            var globalOffset = 0
            chapters.forEachIndexed { chapterIdx, chapter ->
                val chColors = colorsForChapter(chapter.accentKey)
                val chDone = StageRules.completedCount(progress.stageStars, chapter.stages)
                val chStars = StageRules.totalStars(progress.stageStars, chapter.stages)
                val chMaxStars = chapter.stages.size * 3
                val chCompleted = StageRules.isChapterCompleted(chapter, progress.stageStars)

                Surface(
                    color = chColors.tint,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, chColors.border.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(chColors.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chapter.medalEmoji,
                                    fontSize = 20.sp,
                                    modifier = Modifier.clearAndSetSemantics {}
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ROZDZIAŁ ${chapter.order}",
                                    color = chColors.dark,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = chapter.titlePl,
                                    color = BrandColors.Ink,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Surface(color = Color.White, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = if (chCompleted) "🏅 $chDone/${chapter.stages.size}" else "★ $chStars/$chMaxStars",
                                    color = chColors.dark,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = chapter.subtitlePl,
                            color = BrandColors.MutedInk,
                            style = MaterialTheme.typography.bodySmall
                        )
                        BikeRouteProgressBar(
                            progress = if (chapter.stages.isEmpty()) 0f else chDone.toFloat() / chapter.stages.size.toFloat(),
                            milestones = chapter.stages.size
                        )
                    }
                }

                StudyStops(chapter.order, progress, chColors.dark, onStudy)
                if (chapter == chapters.last()) {
                    OutlinedButton(onClick = onReview, modifier = Modifier.fillMaxWidth().testTag("reviewAll")) {
                        Text("Powtórka • wszystkie ${pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog.questions.size} pytania z lekcji")
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    chapter.stages.forEachIndexed { localIdx, stage ->
                        val globalIdx = globalOffset + localIdx
                        val status = StageRules.statusFor(globalIdx, stages, progress.stageStars)
                        val stars = progress.stageStars[stage.id] ?: 0
                        val isLeftAligned = globalIdx % 2 == 0

                        StagePathNodeRow(
                            stage = stage,
                            status = status,
                            stars = stars,
                            alignLeft = isLeftAligned,
                            onClick = {
                                if (status == StageStatus.LOCKED) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val prev = stages.getOrNull(globalIdx - 1)
                                    lockedNotice = if (prev != null) {
                                        "Zalicz sprawdzian w etapie ${prev.order}: „${prev.titlePl}”, aby otworzyć „${stage.titlePl}”."
                                    } else {
                                        "Ten etap nie jest jeszcze dostępny."
                                    }
                                } else {
                                    lockedNotice = null
                                    onSelectStage(stage)
                                }
                            }
                        )

                        if (localIdx < chapter.stages.lastIndex) {
                            val nextUnlocked = StageRules.statusFor(globalIdx + 1, stages, progress.stageStars) != StageStatus.LOCKED
                            StageConnectorPath(
                                fromLeft = isLeftAligned,
                                unlocked = nextUnlocked
                            )
                        }
                    }
                }
                globalOffset += chapter.stages.size

                if (chapterIdx < chapters.lastIndex) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            if (completedCount == stages.size && stages.isNotEmpty() && Route.next(progress) == null) {
                Surface(
                    color = BrandColors.GreenTint,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, BrandColors.Forest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CelebrationTrophyIllustration(modifier = Modifier.size(64.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Brawo! Ukończyłeś całą trasę!",
                                color = BrandColors.ForestDark,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Zdobyłeś $completedChapters/${chapters.size} medali i $earnedStars/$maxStars gwiazdek. Możesz poprawić dowolny etap na 3★!",
                                color = BrandColors.Ink,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StageConnectorPath(
    fromLeft: Boolean,
    unlocked: Boolean
) {
    val lineColor = if (unlocked) BrandColors.MintGlow else BrandColors.CardBorder
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        val startX = if (fromLeft) size.width * 0.24f else size.width * 0.76f
        val endX = if (fromLeft) size.width * 0.76f else size.width * 0.24f
        val path = Path().apply {
            moveTo(startX, 0f)
            cubicTo(
                startX, size.height * 0.55f,
                endX, size.height * 0.45f,
                endX, size.height
            )
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(
                width = 6.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
            )
        )
    }
}

@Composable
private fun StagePathNodeRow(
    stage: LearningStage,
    status: StageStatus,
    stars: Int,
    alignLeft: Boolean,
    onClick: () -> Unit
) {
    val isUnlocked = status == StageStatus.UNLOCKED
    val isCompleted = status == StageStatus.COMPLETED
    val isBoss = stage.kind == StageNodeKind.BOSS

    val pulseTransition = rememberInfiniteTransition(label = "stage_pulse_${stage.id}")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val nodeBg = when {
        isCompleted && isBoss -> BrandColors.Sunflower
        isCompleted -> BrandColors.Forest
        isUnlocked && isBoss -> BrandColors.CoralAccent
        isUnlocked -> BrandColors.MintGlow
        else -> Color(0xFFDDE6E3)
    }
    val nodeBorder = when {
        isCompleted && isBoss -> BrandColors.AmberAccent
        isCompleted -> BrandColors.ForestDark
        isUnlocked -> BrandColors.Sunflower
        else -> Color(0xFFC3D0CC)
    }
    val cardBg = when {
        isCompleted -> BrandColors.GreenTint
        isUnlocked -> BrandColors.White
        else -> Color(0xFFF1F5F4)
    }
    val cardBorder = when {
        isCompleted -> BrandColors.Forest.copy(alpha = 0.45f)
        isUnlocked -> BrandColors.Forest
        else -> BrandColors.CardBorder
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(if (isUnlocked) 2.dp else 1.5.dp, cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClickLabel = if (status == StageStatus.LOCKED) {
                    "Etap zablokowany: ${stage.titlePl}"
                } else {
                    "Rozpocznij etap ${stage.order}: ${stage.titlePl}"
                },
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val circleNode = @Composable {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .scale(if (isUnlocked) pulseScale else 1f)
                            .clip(CircleShape)
                            .background(nodeBg)
                            .border(3.dp, nodeBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                status == StageStatus.LOCKED -> "🔒"
                                isCompleted && isBoss -> "🏆"
                                isCompleted -> "✓"
                                isBoss -> "🚦"
                                else -> "${stage.order}"
                            },
                            color = if (isCompleted && isBoss) BrandColors.Ink else BrandColors.White,
                            fontSize = if (status == StageStatus.LOCKED || isBoss) 24.sp else 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clearAndSetSemantics {}
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (s in 1..3) {
                            Text(
                                text = "★",
                                fontSize = 13.sp,
                                color = if (s <= stars) Color(0xFFFFB703) else Color(0xFFCAD5D1),
                                modifier = Modifier.clearAndSetSemantics {}
                            )
                        }
                    }
                }
            }

            val textBlock = @Composable { modifier: Modifier ->
                Column(
                    modifier = modifier,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = when {
                                isBoss && status != StageStatus.LOCKED -> BrandColors.CoralTint
                                isUnlocked -> BrandColors.YellowTint
                                isCompleted -> BrandColors.White
                                else -> Color(0xFFE3EAE8)
                            },
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = stage.badgeLabelPl,
                                color = when {
                                    isBoss && status != StageStatus.LOCKED -> BrandColors.CoralAccent
                                    isUnlocked -> BrandColors.AmberAccent
                                    isCompleted -> BrandColors.Forest
                                    else -> BrandColors.MutedInk
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "~${stage.estimatedMinutes} min",
                            color = BrandColors.MutedInk,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Text(
                        text = stage.titlePl,
                        color = if (status == StageStatus.LOCKED) BrandColors.MutedInk else BrandColors.Ink,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = stage.subtitlePl,
                        color = BrandColors.MutedInk,
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = when (status) {
                            StageStatus.LOCKED -> "Najpierw ukończ etap ${stage.order - 1}"
                            StageStatus.UNLOCKED -> "Dotknij, aby zacząć →"
                            StageStatus.COMPLETED -> "Ukończono • dotknij, aby powtórzyć"
                        },
                        color = when (status) {
                            StageStatus.LOCKED -> BrandColors.MutedInk
                            StageStatus.UNLOCKED -> BrandColors.Forest
                            StageStatus.COMPLETED -> BrandColors.ForestDark
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (alignLeft) {
                circleNode()
                textBlock(Modifier.weight(1f))
            } else {
                textBlock(Modifier.weight(1f))
                circleNode()
            }
        }
    }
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
    onExitToMap: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val initialQueue = remember(key) {
        val base = if (checkpointOnly) stage.checkpointSteps else stage.steps
        base.map { QueuedStep(it, isRetry = false) }
    }

    var queue by remember(key) { mutableStateOf(initialQueue) }
    var queueIndex by remember(key) { mutableIntStateOf(0) }
    var finished by remember(key) { mutableStateOf(false) }
    var outcomeSummary by remember(key) { mutableStateOf<StageOutcomeSummary?>(null) }

    var checkpointFirstTryCorrect by remember(key) { mutableIntStateOf(0) }
    var currentStreak by remember(key) { mutableIntStateOf(0) }
    var bestStreak by remember(key) { mutableIntStateOf(0) }
    var showedCheckpointIntro by remember(key) { mutableStateOf(checkpointOnly) }
    var showingCheckpointIntroCard by remember(key) { mutableStateOf(false) }

    // Preserved per-step answer state so navigating back restores previous answers without double-scoring
    var stepAnswers by remember(key) { mutableStateOf<Map<Int, RecordedStepAnswer>>(emptyMap()) }
    var gradedIndices by remember(key) { mutableStateOf<Set<Int>>(emptySet()) }

    // Transient intersection animation/hint state
    var wrongAttemptTick by remember(key, queueIndex) { mutableIntStateOf(0) }
    var lastWrongParticipantId by remember(key, queueIndex) { mutableStateOf<String?>(null) }
    var showHintOverlay by remember(key, queueIndex) { mutableStateOf(false) }
    var replayStepIndex by remember(key, queueIndex) { mutableStateOf<Int?>(null) }
    var replayStepTrigger by remember(key, queueIndex) { mutableIntStateOf(0) }

    val currentItem = queue.getOrNull(queueIndex)
    val currentAnswer = stepAnswers[queueIndex] ?: RecordedStepAnswer()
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
            if (!showedCheckpointIntro && nextItem.step.isCheckpoint && !nextItem.isRetry) {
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
                onExitToMap = onExitToMap
            )
        } else if (showingCheckpointIntroCard) {
            CheckpointIntroCard(
                checkpointCount = totalCheckpoints,
                onBack = ::goBackOneStep,
                onStart = { showingCheckpointIntroCard = false }
            )
        } else if (currentItem != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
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
                            currentItem.step.isCheckpoint -> "🏁 SPRAWDZIAN ETAPU"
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
                                Button(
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
                                    Surface(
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
                                        OutlinedButton(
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
                                            OutlinedButton(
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
                                    Button(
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

            // Pinned step navigation bar (Wstecz / Dalej)
            val canGoNext = currentItem.step is StageStep.TheoryCard || currentAnswer.submitted
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = ::goBackOneStep,
                    enabled = queueIndex > 0,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (queueIndex > 0) BrandColors.Forest.copy(alpha = 0.55f) else BrandColors.CardBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                ) {
                    Text(
                        text = "← Wstecz",
                        color = if (queueIndex > 0) BrandColors.ForestDark else BrandColors.MutedInk,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = ::advanceOrFinish,
                    enabled = canGoNext,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 48.dp)
                ) {
                    Text(
                        text = if (queueIndex == queue.lastIndex) "Zakończ →" else "Dalej →",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckpointIntroCard(
    checkpointCount: Int,
    onBack: () -> Unit,
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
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
                    text = "🏁",
                    fontSize = 48.sp,
                    modifier = Modifier.clearAndSetSemantics {}
                )
                Text(
                    text = "Czas na sprawdzian etapu!",
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Przed tobą $checkpointCount krótkie zadania. Wynik co najmniej 50% odblokuje kolejny etap, a 100% da ci 3 złote gwiazdki!",
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = 52.dp)
                ) {
                    Text("Zaczynam sprawdzian →", fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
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
    Card(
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
            Surface(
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

    Button(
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

    Surface(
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

    Surface(
        color = bg,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, border),
        modifier = modifier
            .sizeIn(minHeight = 68.dp)
            .clickable(enabled = !submitted, role = Role.Button, onClick = onClick)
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

                    Surface(
                        color = bg,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(if (submitted && (isRight || chosen)) 2.5.dp else 1.5.dp, border),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clickable(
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
    Button(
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
        Surface(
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
                        Text(
                            text = "★",
                            fontSize = 40.sp,
                            color = if (s <= summary.stars) Color(0xFFFFB703) else Color(0xFFD0DBD7),
                            modifier = Modifier.clearAndSetSemantics {}
                        )
                    }
                }

                Text(
                    text = when {
                        summary.stars == 3 -> "Perfekcyjnie! 3 gwiazdki!"
                        summary.stars == 2 -> "Świetna robota! Etap zaliczony!"
                        summary.stars == 1 -> "Brawo! Etap zaliczony!"
                        else -> "Jeszcze chwila — powtórz sprawdzian!"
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
                    Surface(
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
                    Surface(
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
                        text = "Aby odblokować kolejny etap, zdobądź co najmniej 50% w sprawdzianie końcowym.",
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

        if (summary.passed && onOpenNextStage != null) {
            Button(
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
            Button(
                onClick = onRetryCheckpointOnly,
                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 52.dp)
            ) {
                Text("Powtórz sprawdzian ↻", fontWeight = FontWeight.ExtraBold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRetryFullStage,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .sizeIn(minHeight = 48.dp)
            ) {
                Text("Powtórz etap")
            }
            OutlinedButton(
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
