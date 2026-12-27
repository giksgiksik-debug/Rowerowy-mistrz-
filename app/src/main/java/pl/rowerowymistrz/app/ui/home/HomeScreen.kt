package pl.rowerowymistrz.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.BuildConfig
import pl.rowerowymistrz.app.ui.garage.GarageLink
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
import pl.rowerowymistrz.app.ui.components.CelebrationStarBurst
import pl.rowerowymistrz.app.ui.components.CelebrationTrophyIllustration
import pl.rowerowymistrz.app.ui.components.HeroCyclistIllustration
import pl.rowerowymistrz.app.ui.components.ModuleVectorIcon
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 620.dp
        val horizontalPadding = if (isWide) 28.dp else 18.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Header(
                points = rankProgress.points,
                onOpenInfo = onOpenInfo
            )

            WelcomeHeroCard(
                hasStarted = progress.hasAnyActivity,
                isWide = isWide,
                modifier = Modifier.fillMaxWidth(),
                onStart = onOpenGameCourse
            )

            GameCoursePromoCard(
                stageStars = progress.stageStars,
                onOpenCourse = onOpenGameCourse
            )

            GarageLink(progress, onOpenGarage)

            NextStepNudgeCard(
                recommendation = recommendation,
                onOpenTarget = { area ->
                    val targetModule = when (area) {
                        RecommendedActionArea.NEXT_LESSON -> StudyModule.ROAD_SIGNS
                        RecommendedActionArea.NEXT_INTERSECTION -> StudyModule.INTERSECTIONS
                        RecommendedActionArea.MISTAKES_REVIEW,
                        RecommendedActionArea.PRACTICE_TEST -> StudyModule.PRACTICE_TEST
                    }
                    onSelectModule(targetModule)
                }
            )

            RankAndProgressCard(
                progress = progress,
                rankProgress = rankProgress,
                totalSigns = totalSigns,
                totalLessons = totalLessons,
                totalScenarios = totalScenarios
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Wybierz swój trening",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandColors.Ink
                    )
                    Text(
                        text = "Zbieraj punkty, odznaki i przygotuj się do karty rowerowej krok po kroku.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandColors.MutedInk
                    )
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModuleCard(
                            module = StudyModule.ROAD_SIGNS,
                            metricBadge = "${progress.completedLessonIds.size}/$totalLessons lekcji",
                            modifier = Modifier.weight(1f),
                            tint = BrandColors.GreenTint,
                            accentColor = BrandColors.Forest,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.INTERSECTIONS,
                            metricBadge = "${progress.completedScenarioIds.size}/$totalScenarios sytuacji",
                            modifier = Modifier.weight(1f),
                            tint = BrandColors.BlueTint,
                            accentColor = BrandColors.BlueAccent,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.PRACTICE_TEST,
                            metricBadge = progress.bestTestPercentage?.let { "Rekord: $it%" } ?: "Symulacja",
                            modifier = Modifier.weight(1f),
                            tint = BrandColors.YellowTint,
                            accentColor = BrandColors.AmberAccent,
                            onClick = onSelectModule
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModuleCard(
                            module = StudyModule.ROAD_SIGNS,
                            metricBadge = "${progress.completedLessonIds.size}/$totalLessons lekcji • ${progress.learnedSignIds.size}/$totalSigns znaków",
                            tint = BrandColors.GreenTint,
                            accentColor = BrandColors.Forest,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.INTERSECTIONS,
                            metricBadge = "${progress.completedScenarioIds.size}/$totalScenarios ukończonych scenariuszy",
                            tint = BrandColors.BlueTint,
                            accentColor = BrandColors.BlueAccent,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.PRACTICE_TEST,
                            metricBadge = progress.bestTestPercentage?.let { "Najlepszy wynik: $it%" } ?: "Symulacja treningowa",
                            tint = BrandColors.YellowTint,
                            accentColor = BrandColors.AmberAccent,
                            onClick = onSelectModule
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val unlockedCount = badges.count { it.unlocked }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Twoje odznaki",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandColors.Ink
                    )
                    Surface(color = BrandColors.YellowTint, shape = RoundedCornerShape(50)) {
                        Text(
                            text = "$unlockedCount / ${badges.size}",
                            color = BrandColors.AmberAccent,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(end = 6.dp)
                ) {
                    items(badges, key = { it.id }) { badge ->
                        AchievementBadgeSticker(
                            badge = badge,
                            onClick = { selectedBadgeId = badge.id }
                        )
                    }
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
private fun Header(
    points: Int,
    onOpenInfo: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BrandColors.Forest),
            contentAlignment = Alignment.Center
        ) {
            CelebrationStarBurst(modifier = Modifier.size(34.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "ROWEROWY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                color = BrandColors.Forest
            )
            Text(
                text = "MISTRZ",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = BrandColors.Ink
            )
        }

        Surface(
            color = BrandColors.YellowTint,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, BrandColors.Sunflower)
        ) {
            Text(
                text = "$points pkt",
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                color = BrandColors.AmberAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Surface(
            color = BrandColors.White,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.5.dp, BrandColors.CardBorder),
            modifier = Modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .clickable(role = Role.Button, onClickLabel = "Informacje o aplikacji", onClick = onOpenInfo)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ŹRÓDŁA",
                    color = BrandColors.Forest,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun WelcomeHeroCard(
    hasStarted: Boolean,
    isWide: Boolean,
    modifier: Modifier = Modifier,
    onStart: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(BrandColors.ForestDark, BrandColors.Forest, Color(0xFF239E68))
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(gradient)
    ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(color = Color(0x33FFFFFF), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "KURS DO KARTY ROWEROWEJ",
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    color = BrandColors.Sunflower,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.6.sp
                                )
                            }
                            Text(
                                text = "Bezpieczna jazda zaczyna się tutaj!",
                                color = BrandColors.White,
                                fontSize = 28.sp,
                                lineHeight = 33.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        HeroCyclistIllustration(
                            modifier = Modifier
                                .size(width = 210.dp, height = 156.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }
                } else {
                    Surface(color = Color(0x33FFFFFF), shape = RoundedCornerShape(50)) {
                        Text(
                            text = "KURS DO KARTY ROWEROWEJ",
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            color = BrandColors.Sunflower,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                    }
                    HeroCyclistIllustration(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(182.dp)
                            .clip(RoundedCornerShape(22.dp))
                    )
                    Text(
                        text = "Bezpieczna jazda zaczyna się tutaj!",
                        color = BrandColors.White,
                        fontSize = 24.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

            Text(
                text = "Poznaj znaki drogowe, przećwicz przejazd przez skrzyżowania i zdobądź wszystkie odznaki.",
                color = Color(0xFFE7F7EE),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp
            )

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandColors.Sunflower,
                    contentColor = BrandColors.Ink
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 52.dp)
            ) {
                Text(
                    text = if (hasStarted) "Kontynuuj trasę wyzwań" else "Zacznij trasę wyzwań",
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "→",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.clearAndSetSemantics {}
                )
            }
        }
    }
}

@Composable
private fun GameCoursePromoCard(
    stageStars: Map<String, Int>,
    onOpenCourse: () -> Unit
) {
    val chapters = GameCourseCatalog.chapters
    val stages = GameCourseCatalog.allStages
    val completed = StageRules.completedCount(stageStars, stages)
    val completedChapters = StageRules.completedChaptersCount(stageStars, chapters)
    val stars = StageRules.totalStars(stageStars, stages)
    val maxStars = stages.size * 3
    val nextStage = StageRules.nextPlayableStage(stageStars, stages)
    val progress = if (stages.isEmpty()) 0f else completed.toFloat() / stages.size.toFloat()

    Surface(
        color = BrandColors.White,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, BrandColors.MintGlow),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Otwórz trasę wyzwań", onClick = onOpenCourse)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = BrandColors.PurpleTint, shape = RoundedCornerShape(50)) {
                    Text(
                        text = "🎮 ${chapters.size} ROZDZIAŁY • 🏅 $completedChapters/${chapters.size}",
                        color = BrandColors.PurpleAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(color = BrandColors.YellowTint, shape = RoundedCornerShape(50)) {
                    Text(
                        text = "★ $stars / $maxStars",
                        color = BrandColors.AmberAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${GameCourseCatalog.COURSE_TITLE}: droga do karty rowerowej",
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = if (completed >= stages.size) {
                        "Wszystkie $completed/${stages.size} etapów zaliczone! Popraw wynik na 3★."
                    } else if (nextStage != null) {
                        "Następny: Etap ${nextStage.order} — ${nextStage.titlePl} ($completed/${stages.size})"
                    } else {
                        "Krótkie etapy z grą i sprawdzianem na końcu."
                    },
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            BikeRouteProgressBar(
                progress = progress,
                milestones = chapters.size
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bez dźwięku • etapy odblokowują się po kolei",
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = if (completed >= stages.size) "Powtórz →" else "Graj →",
                    color = BrandColors.Forest,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold
                )
            }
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
private fun ModuleCard(
    module: StudyModule,
    metricBadge: String,
    modifier: Modifier = Modifier,
    tint: Color,
    accentColor: Color,
    onClick: (StudyModule) -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Otwórz moduł ${module.title}") { onClick(module) },
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(tint)
                        .border(1.dp, accentColor.copy(alpha = 0.22f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    ModuleVectorIcon(
                        module = module,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Surface(color = tint, shape = CircleShape) {
                    Text(
                        text = "↗",
                        color = accentColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .clearAndSetSemantics {}
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = module.title,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = module.subtitle,
                    color = BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 18.sp
                )
            }

            Surface(color = BrandColors.SoftCardBg, shape = RoundedCornerShape(50)) {
                Text(
                    text = metricBadge,
                    color = BrandColors.ForestDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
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
