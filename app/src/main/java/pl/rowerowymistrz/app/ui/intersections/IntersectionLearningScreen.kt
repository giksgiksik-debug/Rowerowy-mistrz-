package pl.rowerowymistrz.app.ui.intersections

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.education.InteractiveMapAction
import pl.rowerowymistrz.app.domain.education.InteractiveMapEngine
import pl.rowerowymistrz.app.domain.education.IntersectionCatalog
import pl.rowerowymistrz.app.domain.education.IntersectionCategory
import pl.rowerowymistrz.app.domain.education.IntersectionScenario
import pl.rowerowymistrz.app.domain.education.MapActionTargetKind
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.ui.components.CelebrationStarBurst
import pl.rowerowymistrz.app.ui.components.InfoBlockCard
import pl.rowerowymistrz.app.ui.components.ModuleTopBar
import pl.rowerowymistrz.app.ui.theme.BrandColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IntersectionLearningScreen(
    progress: LearningProgress,
    onScenarioCompleted: (String) -> Unit,
    onBack: () -> Unit
) {
    val scenarios = IntersectionCatalog.scenarios
    var selectedScenarioId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCategoryName by rememberSaveable { mutableStateOf("ALL") }

    var stepIndex by rememberSaveable(selectedScenarioId) { mutableIntStateOf(0) }
    var cyclistStoppedAtLine by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var scenarioSolved by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var wrongAttemptTick by rememberSaveable(selectedScenarioId) { mutableIntStateOf(0) }
    var lastWrongParticipantId by rememberSaveable(selectedScenarioId) { mutableStateOf<String?>(null) }
    var feedbackMessage by rememberSaveable(selectedScenarioId) { mutableStateOf<String?>(null) }
    var feedbackIsError by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var showSituationDetails by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var awardedPointsThisRun by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }

    val selectedScenario = scenarios.firstOrNull { it.id == selectedScenarioId }

    fun handleBack() {
        if (selectedScenario != null) {
            selectedScenarioId = null
        } else {
            onBack()
        }
    }

    BackHandler(enabled = selectedScenario != null) {
        selectedScenarioId = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ModuleTopBar(
            title = "Skrzyżowania",
            backLabel = if (selectedScenario == null) "← Start" else "← Lista",
            badgeText = "${progress.completedScenarioIds.size}/${scenarios.size}",
            badgeBg = BrandColors.BlueTint,
            badgeFg = BrandColors.BlueAccent,
            onBack = { handleBack() }
        )

        if (selectedScenario == null) {
            Text(
                text = "Analizuj sytuacje na skrzyżowaniach",
                color = BrandColors.Ink,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Sprawdź znaki, światła i kierunek jazdy innych uczestników, zanim zdecydujesz, kto jedzie pierwszy.",
                color = BrandColors.MutedInk,
                style = MaterialTheme.typography.bodyMedium
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategoryName == "ALL",
                        onClick = { selectedCategoryName = "ALL" },
                        label = { Text("Wszystkie (${scenarios.size})") }
                    )
                }
                items(IntersectionCategory.entries) { category ->
                    val count = scenarios.count { it.category == category }
                    if (count > 0) {
                        FilterChip(
                            selected = selectedCategoryName == category.name,
                            onClick = { selectedCategoryName = category.name },
                            label = { Text("${category.labelPl} ($count)") }
                        )
                    }
                }
            }

            val visibleScenarios = scenarios.filter {
                selectedCategoryName == "ALL" || it.category.name == selectedCategoryName
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(visibleScenarios, key = { it.id }) { scenario ->
                    val done = scenario.id in progress.completedScenarioIds
                    ScenarioListCard(
                        scenario = scenario,
                        completed = done,
                        onClick = { selectedScenarioId = scenario.id }
                    )
                }
            }
        } else {
            val currentIndex = scenarios.indexOfFirst { it.id == selectedScenario.id }
            val nextScenario = scenarios.getOrNull(currentIndex + 1)
            val currentStep = selectedScenario.interactiveSteps.getOrNull(stepIndex)

            fun handleMapAction(action: InteractiveMapAction) {
                if (scenarioSolved) return
                val outcome = InteractiveMapEngine.evaluateAction(
                    scenario = selectedScenario,
                    stepIndex = stepIndex,
                    actionId = action.id
                )
                if (outcome.isCorrect) {
                    if (outcome.animateStopAtLine) {
                        cyclistStoppedAtLine = true
                    }
                    stepIndex = outcome.nextStepIndex
                    feedbackMessage = outcome.feedbackPl
                    feedbackIsError = false
                    if (outcome.completedScenario) {
                        awardedPointsThisRun = selectedScenario.id !in progress.completedScenarioIds
                        scenarioSolved = true
                        onScenarioCompleted(selectedScenario.id)
                    }
                } else {
                    wrongAttemptTick++
                    lastWrongParticipantId = action.targetParticipantId
                    feedbackMessage = outcome.feedbackPl
                    feedbackIsError = true
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedScenario.titlePl,
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedScenario.id in progress.completedScenarioIds) {
                        Surface(color = BrandColors.GreenTint, shape = RoundedCornerShape(50)) {
                            Text(
                                text = "✓",
                                color = BrandColors.Forest,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .clearAndSetSemantics {}
                            )
                        }
                    }
                }

                InteractiveIntersectionMap(
                    spec = selectedScenario.diagram,
                    actions = selectedScenario.mapActions,
                    cyclistStoppedAtLine = cyclistStoppedAtLine,
                    completed = scenarioSolved,
                    wrongAttemptTick = wrongAttemptTick,
                    lastWrongParticipantId = lastWrongParticipantId,
                    enabled = !scenarioSolved,
                    onActionSelected = ::handleMapAction
                )

                if (!scenarioSolved) {
                    if (currentStep != null) {
                        Surface(
                            color = BrandColors.BlueTint,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BrandColors.Sky),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = currentStep.promptPl,
                                color = BrandColors.Ink,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Quick-action chips matching the map hotspots for comfortable tapping and TalkBack
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectedScenario.mapActions.forEach { action ->
                            val isCompletedStop = action.kind == MapActionTargetKind.STOP_LINE && cyclistStoppedAtLine
                            OutlinedButton(
                                onClick = { handleMapAction(action) },
                                enabled = !isCompletedStop,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = 1.5.dp,
                                    color = if (isCompletedStop) BrandColors.Forest else BrandColors.CardBorder
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier.sizeIn(minHeight = 48.dp)
                            ) {
                                Text(
                                    text = if (isCompletedStop) "✓ ${action.labelPl}" else action.labelPl,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCompletedStop) BrandColors.Forest else BrandColors.Ink
                                )
                            }
                        }
                    }

                    if (feedbackMessage != null) {
                        InfoBlockCard(
                            title = if (feedbackIsError) "Uważaj — spróbuj jeszcze raz" else "Krok wykonany!",
                            body = feedbackMessage!!,
                            accentColor = if (feedbackIsError) BrandColors.ErrorInk else BrandColors.Forest,
                            containerColor = if (feedbackIsError) BrandColors.ErrorBg else BrandColors.GreenTint
                        )
                    }

                    OutlinedButton(
                        onClick = { showSituationDetails = !showSituationDetails },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrandColors.CardBorder),
                        modifier = Modifier.sizeIn(minHeight = 44.dp)
                    ) {
                        Text(
                            text = if (showSituationDetails) "Ukryj opis i podpowiedź o znakach" else "Pokaż opis sytuacji (dotknij też znak na mapie)",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandColors.MutedInk
                        )
                    }

                    if (showSituationDetails) {
                        InfoBlockCard(
                            title = "Sytuacja na drodze",
                            body = selectedScenario.situationPl,
                            accentColor = BrandColors.BlueAccent
                        )
                    }
                } else {
                    Surface(
                        color = BrandColors.YellowTint,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, BrandColors.Sunflower),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CelebrationStarBurst(modifier = Modifier.size(38.dp))
                            Column {
                                Text(
                                    text = if (awardedPointsThisRun) {
                                        "Brawo! Bezpieczny przejazd (+15 pkt)"
                                    } else {
                                        "Brawo! Bezpieczny przejazd (powtórka)"
                                    },
                                    color = BrandColors.AmberAccent,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Sprawdź powyżej animację lub odtwórz ją ponownie.",
                                    color = BrandColors.Ink,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    InfoBlockCard(
                        title = "Dlaczego tak?",
                        body = selectedScenario.explanationPl + "\n\nPodstawa: ${selectedScenario.legalReference}",
                        accentColor = BrandColors.Forest,
                        containerColor = BrandColors.GreenTint
                    )

                    Card(
                        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
                        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Jak myśleć na skrzyżowaniu?",
                                color = BrandColors.Forest,
                                style = MaterialTheme.typography.titleMedium
                            )
                            selectedScenario.stepByStepPl.forEachIndexed { idx, step ->
                                Text(
                                    text = "${idx + 1}. $step",
                                    color = BrandColors.Ink,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                stepIndex = 0
                                cyclistStoppedAtLine = false
                                scenarioSolved = false
                                awardedPointsThisRun = false
                                wrongAttemptTick = 0
                                lastWrongParticipantId = null
                                feedbackMessage = null
                                feedbackIsError = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .sizeIn(minHeight = 48.dp)
                        ) {
                            Text("Ćwicz jeszcze raz")
                        }
                        if (nextScenario != null) {
                            Button(
                                onClick = { selectedScenarioId = nextScenario.id },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest),
                                modifier = Modifier
                                    .weight(1f)
                                    .sizeIn(minHeight = 48.dp)
                            ) {
                                Text("Następny →")
                            }
                        } else {
                            Button(
                                onClick = { selectedScenarioId = null },
                                modifier = Modifier
                                    .weight(1f)
                                    .sizeIn(minHeight = 48.dp)
                            ) {
                                Text("Wróć do listy")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScenarioListCard(
    scenario: IntersectionScenario,
    completed: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Otwórz scenariusz", onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = BrandColors.White),
        border = BorderStroke(1.5.dp, if (completed) BrandColors.Forest.copy(alpha = 0.35f) else BrandColors.CardBorder),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                    .background(
                        if (completed) BrandColors.GreenTint else BrandColors.BlueTint,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (completed) "✓" else "🚦",
                    color = if (completed) BrandColors.Forest else BrandColors.BlueAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.clearAndSetSemantics {}
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = scenario.category.labelPl.uppercase(),
                    color = BrandColors.BlueAccent,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = scenario.titlePl,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (completed) "Rozwiązano poprawnie" else "Kliknij, aby przeanalizować sytuację",
                    color = if (completed) BrandColors.Forest else BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = "›",
                color = BrandColors.BlueAccent,
                fontSize = 24.sp,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
    }
}
