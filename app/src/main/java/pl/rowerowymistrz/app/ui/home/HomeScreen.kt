package pl.rowerowymistrz.app.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import pl.rowerowymistrz.app.domain.education.IntersectionCatalog
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.ui.intersections.IntersectionLearningScreen
import pl.rowerowymistrz.app.ui.practice.PracticeTestScreen
import pl.rowerowymistrz.app.ui.theme.BrandColors

@Composable
fun HomeScreen(
    progress: LearningProgress = LearningProgress.EMPTY,
    onSelectModule: (StudyModule) -> Unit,
    onOpenInfo: () -> Unit = {}
) {
    val totalSigns = RoadSignLearningCatalog.signs.size
    val totalLessons = RoadSignLearningCatalog.lessons.size
    val totalScenarios = IntersectionCatalog.scenarios.size

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 620.dp
        val horizontalPadding = if (isWide) 28.dp else 20.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Header(onOpenInfo = onOpenInfo)

            WelcomeCard(
                hasStarted = progress.hasAnyActivity,
                modifier = Modifier.fillMaxWidth(),
                onStart = { onSelectModule(StudyModule.ROAD_SIGNS) }
            )

            ProgressCard(
                progress = progress,
                totalSigns = totalSigns,
                totalLessons = totalLessons,
                totalScenarios = totalScenarios
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Wybierz swój trening",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrandColors.Ink
                    )
                    Text(
                        text = "Małe kroki prowadzą do wielkich umiejętności.",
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
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.INTERSECTIONS,
                            metricBadge = "${progress.completedScenarioIds.size}/$totalScenarios sytuacji",
                            modifier = Modifier.weight(1f),
                            tint = BrandColors.BlueTint,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.PRACTICE_TEST,
                            metricBadge = progress.bestTestPercentage?.let { "Rekord: $it%" } ?: "Symulacja",
                            modifier = Modifier.weight(1f),
                            tint = BrandColors.YellowTint,
                            onClick = onSelectModule
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModuleCard(
                            module = StudyModule.ROAD_SIGNS,
                            metricBadge = "${progress.completedLessonIds.size}/$totalLessons lekcji • ${progress.learnedSignIds.size}/$totalSigns znaków",
                            tint = BrandColors.GreenTint,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.INTERSECTIONS,
                            metricBadge = "${progress.completedScenarioIds.size}/$totalScenarios ukończonych scenariuszy",
                            tint = BrandColors.BlueTint,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.PRACTICE_TEST,
                            metricBadge = progress.bestTestPercentage?.let { "Najlepszy wynik: $it%" } ?: "Symulacja treningowa",
                            tint = BrandColors.YellowTint,
                            onClick = onSelectModule
                        )
                    }
                }
            }

            Surface(
                color = BrandColors.SoftCardBg,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClickLabel = "Otwórz informacje i źródła", onClick = onOpenInfo)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "💡",
                        fontSize = 24.sp,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Nauka offline i źródła prawne",
                            fontWeight = FontWeight.SemiBold,
                            color = BrandColors.Ink
                        )
                        Text(
                            text = "Aplikacja działa bez internetu i reklam. Kliknij, aby zobaczyć podstawy prawne, zasady prywatności lub wyzerować postępy.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.MutedInk
                        )
                    }
                    Text(
                        text = "›",
                        color = BrandColors.Forest,
                        fontSize = 22.sp,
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
private fun Header(onOpenInfo: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(BrandColors.Forest),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🚲",
                fontSize = 25.sp,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "ROWEROWY",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = BrandColors.MutedInk
            )
            Text(
                text = "MISTRZ",
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                color = BrandColors.Ink
            )
        }

        Surface(
            color = BrandColors.White,
            shape = RoundedCornerShape(50),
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
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun WelcomeCard(
    hasStarted: Boolean,
    modifier: Modifier = Modifier,
    onStart: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(BrandColors.ForestDark)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 20.dp)
                .size(118.dp)
                .clip(CircleShape)
                .background(Color(0xFF255340))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 44.dp, end = 48.dp)
                .size(60.dp)
                .clip(CircleShape)
                .background(Color(0xFF32654D))
        )

        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = Color(0xFF2E5A46), shape = RoundedCornerShape(50)) {
                Text(
                    text = "KURS DO KARTY ROWEROWEJ",
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    color = Color(0xFFD7F0DE),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Text(
                text = "Każda trasa\nzaczyna się od wiedzy.",
                modifier = Modifier.fillMaxWidth(0.88f),
                color = BrandColors.White,
                fontSize = 28.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Ucz się polskich znaków, ćwicz pierwszeństwo na skrzyżowaniach i sprawdź wiedzę w testach treningowych.",
                modifier = Modifier.fillMaxWidth(0.94f),
                color = Color(0xFFE0EBE3),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandColors.Sunflower,
                    contentColor = BrandColors.Ink
                ),
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (hasStarted) "Kontynuuj naukę" else "Zacznij od znaków",
                    modifier = Modifier.padding(vertical = 5.dp),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "→", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProgressCard(
    progress: LearningProgress,
    totalSigns: Int,
    totalLessons: Int,
    totalScenarios: Int
) {
    val totalUnits = totalLessons + totalScenarios
    val doneUnits = progress.completedLessonIds.size + progress.completedScenarioIds.size
    val overallFraction = if (totalUnits <= 0) 0f else (doneUnits.toFloat() / totalUnits).coerceIn(0f, 1f)

    Card(
        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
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
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BrandColors.YellowTint),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🧭",
                        fontSize = 26.sp,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Twoja droga do karty",
                        color = BrandColors.Ink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (progress.hasAnyActivity) {
                            "Ukończono $doneUnits z $totalUnits modułów • poznano ${progress.learnedSignIds.size}/$totalSigns znaków"
                        } else {
                            "Postęp zapisywany lokalnie na tym urządzeniu"
                        },
                        color = BrandColors.MutedInk,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Surface(color = BrandColors.GreenTint, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "${(overallFraction * 100).toInt()}%",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        color = BrandColors.Forest,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LinearProgressIndicator(
                progress = { overallFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = BrandColors.Forest,
                trackColor = BrandColors.GreenTint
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
    onClick: (StudyModule) -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Otwórz moduł ${module.title}") { onClick(module) },
        shape = RoundedCornerShape(22.dp),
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
                        .size(54.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(tint),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = module.emoji,
                        fontSize = 27.sp,
                        modifier = Modifier.clearAndSetSemantics {}
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text("↗", color = BrandColors.MutedInk, fontSize = 22.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = module.title,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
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
                    color = BrandColors.Forest,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
        StudyModule.INTERSECTIONS -> IntersectionLearningScreen(
            progress = progress,
            onScenarioCompleted = onScenarioCompleted,
            onBack = onBack
        )
        StudyModule.PRACTICE_TEST -> PracticeTestScreen(
            progress = progress,
            onTestCompleted = onTestCompleted,
            onBack = onBack
        )
    }
}
