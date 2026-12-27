package pl.rowerowymistrz.app.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.BuildConfig
import pl.rowerowymistrz.app.domain.education.GameCourseCatalog
import pl.rowerowymistrz.app.domain.education.IntersectionCatalog
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.education.StageRules
import pl.rowerowymistrz.app.domain.progress.CyclistRank
import pl.rowerowymistrz.app.domain.progress.LearningMotivationEngine
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.domain.progress.NextStudyRecommendation
import pl.rowerowymistrz.app.domain.progress.RankProgress
import pl.rowerowymistrz.app.domain.progress.RecommendedActionArea
import pl.rowerowymistrz.app.ui.components.AchievementBadgeSticker
import pl.rowerowymistrz.app.ui.components.BadgeDetailDialog
import pl.rowerowymistrz.app.ui.components.BikeRouteProgressBar
import pl.rowerowymistrz.app.ui.components.CelebrationTrophyIllustration
import pl.rowerowymistrz.app.ui.intersections.RiderScreen
import pl.rowerowymistrz.app.ui.practice.PracticeTestScreen
import pl.rowerowymistrz.app.ui.theme.BrandColors

@Composable
fun HomeScreen(
    progress: LearningProgress = LearningProgress.EMPTY,
    onSelectModule: (StudyModule) -> Unit,
    onOpenGarage: () -> Unit = {},
    onOpenGameCourse: () -> Unit = {},
    onOpenInfo: () -> Unit = {}
) {
    val totalSigns = RoadSignLearningCatalog.signs.size
    val totalLessons = RoadSignLearningCatalog.lessons.size
    val totalScenarios = IntersectionCatalog.scenarios.size

    val rankProgress = LearningMotivationEngine.rankProgress(progress)
    val badges = LearningMotivationEngine.achievements(
        progress = progress,
        totalLessons = totalLessons,
        totalScenarios = totalScenarios
    )
    val recommendation = LearningMotivationEngine.nextRecommendation(progress)
    var selectedBadgeId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedBadge = badges.firstOrNull { it.id == selectedBadgeId }

    if (selectedBadge != null) {
        BadgeDetailDialog(
            badge = selectedBadge,
            onDismiss = { selectedBadgeId = null }
        )
    }

    var details by rememberSaveable { mutableStateOf(false) }
    if (!details) {
        Dashboard(progress, rankProgress.points, badges.count { it.unlocked }, badges.size,
            onSelectModule, onOpenGarage, onOpenGameCourse, onOpenInfo, { details = true })
        return
    }

    BackHandler { details = false }
    BoxWithConstraints(Modifier.fillMaxSize().background(BrandColors.Canvas)
        .windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 12.dp)) {
        val columns = (maxWidth / (144.dp * LocalDensity.current.fontScale)).toInt().coerceIn(1, 4)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { details = false }) { Text("← Start") }
                Text("Postępy i odznaki", fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge, color = BrandColors.Ink)
            }
            val stages = GameCourseCatalog.allStages
            val stars = progress.stageStars
            val next = StageRules.nextPlayableStage(stars)
            val done = StageRules.completedCount(stars)
            Surface(color = BrandColors.GreenTint, shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth().clickable(role = Role.Button) {
                    details = false
                    onOpenGameCourse()
                }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Trasa wyzwań • $done/${stages.size}", fontWeight = FontWeight.Bold)
                    Text("Rozdziały ${StageRules.completedChaptersCount(stars)}/${GameCourseCatalog.chapters.size}   ★ ${StageRules.totalStars(stars)}/${3*stages.size}")
                    Text(if (done == stages.size) "Trasa ukończona! Powtórz etap →"
                        else "Dalej: ${next?.titlePl} →")
                    Text("Bez dźwięku • etapy odblokowują się po kolei", style = MaterialTheme.typography.bodySmall)
                }
            }

            NextStepNudgeCard(
                recommendation = recommendation,
                onOpenTarget = { area ->
                    val targetModule = when (area) {
                        RecommendedActionArea.NEXT_LESSON -> StudyModule.ROAD_SIGNS
                        RecommendedActionArea.NEXT_INTERSECTION -> StudyModule.INTERSECTIONS
                        RecommendedActionArea.MISTAKES_REVIEW,
                        RecommendedActionArea.PRACTICE_TEST -> StudyModule.PRACTICE_TEST
                    }
                    details = false
                    onSelectModule(targetModule)
                }
            )

            RankAndProgressCard(
                progress = progress,
                rankProgress = rankProgress,
                totalSigns = totalSigns,
                totalLessons = totalLessons,
                totalScenarios = pl.rowerowymistrz.app.domain.education.RiderMission.all.size
            )


            Text("Twoje odznaki", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            badges.chunked(columns).forEach { group ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    group.forEach { badge ->
                        AchievementBadgeSticker(badge, { selectedBadgeId = badge.id },
                            Modifier.weight(1f).testTag("badge_${badge.id}"))
                    }
                    repeat(columns - group.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Surface(
                color = BrandColors.White,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, BrandColors.CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClickLabel = "Otwórz informacje i źródła", onClick = onOpenInfo)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrandColors.BlueTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "§",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandColors.BlueAccent,
                            modifier = Modifier.clearAndSetSemantics {}
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Nauka offline i źródła prawne",
                            fontWeight = FontWeight.Bold,
                            color = BrandColors.Ink
                        )
                        Text(
                            text = "Bez reklam i internetu. Kliknij, aby zobaczyć podstawy prawne lub wyzerować postępy.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.MutedInk
                        )
                    }
                    Text(
                        text = "›",
                        color = BrandColors.Forest,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                }
            }

            Text(
                text = "ROWEROWY MISTRZ • WERSJA ${BuildConfig.VERSION_NAME}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                color = BrandColors.MutedInk,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                letterSpacing = 1.4.sp
            )
        }
    }
}

@Composable
private fun NextStepNudgeCard(
    recommendation: NextStudyRecommendation,
    onOpenTarget: (RecommendedActionArea) -> Unit
) {
    val container = when (recommendation.area) {
        RecommendedActionArea.MISTAKES_REVIEW -> BrandColors.CoralTint
        RecommendedActionArea.NEXT_LESSON -> BrandColors.GreenTint
        RecommendedActionArea.NEXT_INTERSECTION -> BrandColors.BlueTint
        RecommendedActionArea.PRACTICE_TEST -> BrandColors.YellowTint
    }
    val accent = when (recommendation.area) {
        RecommendedActionArea.MISTAKES_REVIEW -> BrandColors.CoralAccent
        RecommendedActionArea.NEXT_LESSON -> BrandColors.Forest
        RecommendedActionArea.NEXT_INTERSECTION -> BrandColors.BlueAccent
        RecommendedActionArea.PRACTICE_TEST -> BrandColors.AmberAccent
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = recommendation.ctaLabelPl) {
                onOpenTarget(recommendation.area)
            }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "NASTĘPNY KROK",
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = recommendation.titlePl,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = recommendation.descriptionPl,
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Surface(color = accent, shape = RoundedCornerShape(14.dp)) {
                Text(
                    text = recommendation.ctaLabelPl,
                    color = BrandColors.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
private fun RankAndProgressCard(
    progress: LearningProgress,
    rankProgress: RankProgress,
    totalSigns: Int,
    totalLessons: Int,
    totalScenarios: Int
) {
    val totalUnits = totalLessons + totalScenarios
    val doneUnits = progress.completedLessonIds.size + progress.completedScenarioIds.size

    Card(
        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BrandColors.YellowTint)
                        .border(1.dp, BrandColors.Sunflower.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CelebrationTrophyIllustration(modifier = Modifier.fillMaxSize())
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Ranga: ${rankProgress.currentRank.titlePl}",
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (rankProgress.nextRank != null) {
                            "Jeszcze ${rankProgress.pointsToNextRank} pkt do rangi „${rankProgress.nextRank.titlePl}”"
                        } else {
                            rankProgress.currentRank.subtitlePl
                        },
                        color = BrandColors.MutedInk,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(color = BrandColors.GreenTint, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = "${(rankProgress.progressFraction * 100).toInt()}%",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        color = BrandColors.Forest,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            BikeRouteProgressBar(
                progress = rankProgress.progressFraction,
                milestones = 4,
                modifier = Modifier.fillMaxWidth()
            )

            // 5-rank journey checkpoints (Start -> Rowerowy Mistrz)
            val ranks = CyclistRank.entries
            val currentIdx = ranks.indexOf(rankProgress.currentRank).coerceAtLeast(0)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ranks.forEachIndexed { idx, _ ->
                    val reached = idx < currentIdx
                    val isCurrent = idx == currentIdx
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    reached -> BrandColors.Forest
                                    isCurrent -> BrandColors.Sunflower
                                    else -> BrandColors.SoftCardBg
                                }
                            )
                            .border(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = when {
                                    reached -> BrandColors.Forest
                                    isCurrent -> BrandColors.AmberAccent
                                    else -> BrandColors.CardBorder
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (reached) "✓" else "${idx + 1}",
                            color = when {
                                reached -> Color.White
                                isCurrent -> BrandColors.Ink
                                else -> BrandColors.MutedInk
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (idx < ranks.lastIndex) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (idx < currentIdx) BrandColors.Forest else BrandColors.CardBorder
                                )
                        )
                    }
                }
            }

            Text(
                text = "Ukończono $doneUnits/$totalUnits lekcji i skrzyżowań • poznano ${progress.learnedSignIds.size}/$totalSigns znaków",
                color = BrandColors.MutedInk,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
fun ModuleScreen(
    module: StudyModule,
    progress: LearningProgress = LearningProgress.EMPTY,
    onToggleLessonCompleted: (String) -> Unit = {},
    onToggleSignLearned: (String) -> Unit = {},
    onScenarioCompleted: (String) -> Unit = {},
    onTestCompleted: (modeId: String, score: Int, total: Int, correctIds: Set<String>, missedIds: Set<String>) -> Unit = { _, _, _, _, _ -> },
    onBack: () -> Unit
) {
    when (module) {
        StudyModule.ROAD_SIGNS -> RoadSignLearningScreen(
            progress = progress,
            onToggleLessonCompleted = onToggleLessonCompleted,
            onToggleSignLearned = onToggleSignLearned,
            onQuizCompleted = { score, total, correctIds, missedIds ->
                onTestCompleted("signs_quiz", score, total, correctIds, missedIds)
            },
            onBack = onBack
        )
        StudyModule.INTERSECTIONS -> RiderScreen(
            completed = progress.completedScenarioIds,
            onComplete = onScenarioCompleted,
            onExit = onBack
        )
        StudyModule.PRACTICE_TEST -> PracticeTestScreen(
            progress = progress,
            onTestCompleted = onTestCompleted,
            onBack = onBack
        )
    }
}
