package pl.rowerowymistrz.app.ui.intersections

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.education.DiagramParticipant
import pl.rowerowymistrz.app.domain.education.IntersectionCatalog
import pl.rowerowymistrz.app.domain.education.IntersectionCategory
import pl.rowerowymistrz.app.domain.education.IntersectionScenario
import pl.rowerowymistrz.app.domain.education.PriorityRoadPattern
import pl.rowerowymistrz.app.domain.education.TurnOrderGameEngine
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.ui.components.CelebrationTrophyIllustration
import pl.rowerowymistrz.app.ui.components.InfoBlockCard
import pl.rowerowymistrz.app.ui.components.ModuleTopBar
import pl.rowerowymistrz.app.ui.theme.BrandColors

@Composable
fun IntersectionLearningScreen(
    progress: LearningProgress,
    onScenarioCompleted: (String) -> Unit,
    onBack: () -> Unit
) {
    val scenarios = IntersectionCatalog.scenarios
    var selectedScenarioId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCategoryName by rememberSaveable { mutableStateOf("ALL") }
    var riding by rememberSaveable { mutableStateOf(false) }

    var clearedPhaseCount by rememberSaveable(selectedScenarioId) { mutableIntStateOf(0) }
    var cyclistStoppedAtLine by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var scenarioSolved by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var awardedPointsThisRun by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var wrongAttemptTick by rememberSaveable(selectedScenarioId) { mutableIntStateOf(0) }
    var lastWrongParticipantId by rememberSaveable(selectedScenarioId) { mutableStateOf<String?>(null) }
    var feedbackMessage by rememberSaveable(selectedScenarioId) { mutableStateOf<String?>(null) }
    var feedbackIsError by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var showSituationDetails by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var showHintOverlay by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var inspectedAnySign by rememberSaveable(selectedScenarioId) { mutableStateOf(false) }
    var replayStepIndex by rememberSaveable(selectedScenarioId) { mutableStateOf<Int?>(null) }
    var replayStepTrigger by rememberSaveable(selectedScenarioId) { mutableIntStateOf(0) }

    val selectedScenario = scenarios.firstOrNull { it.id == selectedScenarioId }

    fun handleBack() {
        if (riding) {
            riding = false
        } else if (selectedScenario != null) {
            selectedScenarioId = null
        } else {
            onBack()
        }
    }

    BackHandler(enabled = riding || selectedScenario != null) { handleBack() }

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
            backLabel = if (!riding && selectedScenario == null) "← Start" else "← Lista",
            badgeText = "${progress.completedScenarioIds.size}/${scenarios.size}",
            badgeBg = BrandColors.BlueTint,
            badgeFg = BrandColors.BlueAccent,
            onBack = { handleBack() }
        )

        if (riding) {
            RiderScreen(progress.completedScenarioIds, onScenarioCompleted) { riding = false }
        } else if (selectedScenario == null) {
            Text(
                text = "Ustal kolejność przejazdu",
                color = BrandColors.Ink,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Sprawdź znaki i światła na mapie z góry, a potem wybieraj po kolei, kto jedzie 1., 2. i 3.",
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
                if (selectedCategoryName == "ALL" || selectedCategoryName == IntersectionCategory.EQUAL.name) {
                    item(key = "rider") {
                        Button(
                            onClick = { riding = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandColors.ForestDark)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                Text("Za kierownicą  →", style = MaterialTheme.typography.titleLarge)
                                Text("Widok z roweru  •  2 misje", color = BrandColors.YellowTint)
                            }
                        }
                    }
                }
                items(visibleScenarios, key = { it.id }) { scenario ->
                    ScenarioListCard(
                        scenario = scenario,
                        completed = scenario.id in progress.completedScenarioIds,
                        onClick = { selectedScenarioId = scenario.id }
                    )
                }
            }
        } else {
            val currentIndex = scenarios.indexOfFirst { it.id == selectedScenario.id }
            val nextScenario = scenarios.getOrNull(currentIndex + 1)
            val requiresStop = TurnOrderGameEngine.requiresStopBeforeMoving(selectedScenario)
            val totalPhases = TurnOrderGameEngine.totalPhases(selectedScenario)
            val clearedOrder = TurnOrderGameEngine.clearedOrderByParticipant(selectedScenario, clearedPhaseCount)
            val promptText = TurnOrderGameEngine.currentPrompt(
                scenario = selectedScenario,
                stoppedAtLine = cyclistStoppedAtLine,
                clearedPhaseCount = clearedPhaseCount
            )

            fun handleStopTap() {
                if (scenarioSolved) return
                val outcome = TurnOrderGameEngine.evaluateStop(selectedScenario, cyclistStoppedAtLine)
                if (outcome.isCorrect) {
                    cyclistStoppedAtLine = true
                    lastWrongParticipantId = null
                    feedbackMessage = outcome.feedbackPl
                    feedbackIsError = false
                }
            }

            fun handleParticipantPick(participantId: String) {
                if (scenarioSolved) return
                val outcome = TurnOrderGameEngine.evaluateParticipantPick(
                    scenario = selectedScenario,
                    stoppedAtLine = cyclistStoppedAtLine,
                    clearedPhaseCount = clearedPhaseCount,
                    participantId = participantId
                )
                if (outcome.isCorrect) {
                    clearedPhaseCount = outcome.nextClearedPhaseCount
                    lastWrongParticipantId = null
                    feedbackMessage = outcome.feedbackPl
                    feedbackIsError = false
                    if (outcome.completedScenario) {
                        awardedPointsThisRun = selectedScenario.id !in progress.completedScenarioIds
                        scenarioSolved = true
                        onScenarioCompleted(selectedScenario.id)
                    }
                } else {
                    wrongAttemptTick++
                    lastWrongParticipantId = participantId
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

                // Interactive step tracker: tap completed pills (1., 2., 3.) to replay that exact vehicle!
                OrderStepTracker(
                    requiresStop = requiresStop,
                    stoppedAtLine = cyclistStoppedAtLine,
                    totalPhases = totalPhases,
                    clearedPhaseCount = clearedPhaseCount,
                    onReplayStep = { stepIdx ->
                        replayStepIndex = stepIdx
                        replayStepTrigger++
                    }
                )

                InteractiveIntersectionMap(
                    spec = selectedScenario.diagram,
                    requiresStop = requiresStop,
                    stoppedAtLine = cyclistStoppedAtLine,
                    clearedPhaseCount = clearedPhaseCount,
                    clearedOrderByParticipant = clearedOrder,
                    completed = scenarioSolved,
                    wrongAttemptTick = wrongAttemptTick,
                    lastWrongParticipantId = lastWrongParticipantId,
                    showHintOverlay = showHintOverlay,
                    externalReplayStepIndex = replayStepIndex,
                    externalReplayTrigger = replayStepTrigger,
                    onStopTapped = ::handleStopTap,
                    onParticipantTapped = ::handleParticipantPick,
                    onSignInspected = { inspectedAnySign = true }
                )

                if (!scenarioSolved) {
                    val hasRightHandRule = selectedScenario.diagram.priorityPattern == PriorityRoadPattern.NONE_EQUAL ||
                        selectedScenario.diagram.priorityPattern == PriorityRoadPattern.BENT_SOUTH_TO_EAST
                    val hasSignsOrSignals = selectedScenario.diagram.signs.isNotEmpty() || selectedScenario.diagram.signals.isNotEmpty()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = showHintOverlay,
                            onClick = { showHintOverlay = !showHintOverlay },
                            label = {
                                Text(
                                    text = if (hasRightHandRule) {
                                        if (showHintOverlay) "✓ Prawa ręka" else "👁 Sprawdź prawą rękę"
                                    } else {
                                        if (showHintOverlay) "✓ Pierwszeństwo" else "👁 Podświetl pierwszeństwo"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                        if (hasSignsOrSignals && !inspectedAnySign) {
                            Surface(
                                color = BrandColors.YellowTint,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, BrandColors.Sunflower)
                            ) {
                                Text(
                                    text = "🔍 Dotknij znaku!",
                                    color = BrandColors.AmberAccent,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        color = BrandColors.BlueTint,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BrandColors.Sky),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = promptText,
                            color = BrandColors.Ink,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }

                    if (requiresStop) {
                        OutlinedButton(
                            onClick = ::handleStopTap,
                            enabled = !cyclistStoppedAtLine,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (cyclistStoppedAtLine) BrandColors.Forest else BrandColors.ErrorInk
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .sizeIn(minHeight = 48.dp)
                        ) {
                            Text(
                                text = if (cyclistStoppedAtLine) "✓ Rower zatrzymany przed linią STOP" else "🛑 Zatrzymaj się przed linią STOP",
                                color = if (cyclistStoppedAtLine) BrandColors.Forest else BrandColors.ErrorInk,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        selectedScenario.diagram.participants.forEach { participant ->
                            ParticipantOrderButton(
                                participant = participant,
                                clearedOrder = clearedOrder[participant.id],
                                onClick = { handleParticipantPick(participant.id) }
                            )
                        }
                    }

                    if (feedbackMessage != null) {
                        InfoBlockCard(
                            title = if (feedbackIsError) "Uważaj — spróbuj jeszcze raz" else "Świetnie!",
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
                            text = if (showSituationDetails) "Ukryj opis sytuacji" else "Pokaż opis sytuacji (dotknij też znak na mapie)",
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
                            CelebrationTrophyIllustration(modifier = Modifier.size(46.dp))
                            Column {
                                Text(
                                    text = if (awardedPointsThisRun) {
                                        "Brawo! Kolejność ustalona (+15 pkt)"
                                    } else {
                                        "Brawo! Kolejność ustalona (powtórka)"
                                    },
                                    color = BrandColors.AmberAccent,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Przejrzyj wyjaśnienie lub naciśnij „Powtórz ruch” na mapie.",
                                    color = BrandColors.Ink,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    InfoBlockCard(
                        title = "Dlaczego taka kolejność?",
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
                                clearedPhaseCount = 0
                                cyclistStoppedAtLine = false
                                scenarioSolved = false
                                awardedPointsThisRun = false
                                wrongAttemptTick = 0
                                lastWrongParticipantId = null
                                feedbackMessage = null
                                feedbackIsError = false
                                showHintOverlay = false
                                replayStepIndex = null
                                replayStepTrigger = 0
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
internal fun OrderStepTracker(
    requiresStop: Boolean,
    stoppedAtLine: Boolean,
    totalPhases: Int,
    clearedPhaseCount: Int,
    onReplayStep: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (requiresStop) {
            StepPill(
                label = if (stoppedAtLine) "STOP ✓" else "STOP",
                done = stoppedAtLine,
                active = !stoppedAtLine,
                modifier = Modifier.weight(1f)
            )
        }
        for (idx in 0 until totalPhases) {
            val done = idx < clearedPhaseCount
            val active = (!requiresStop || stoppedAtLine) && idx == clearedPhaseCount
            StepPill(
                label = if (done) "${idx + 1}. ✓" else "${idx + 1}.",
                done = done,
                active = active,
                onClick = if (done) ({ onReplayStep(idx) }) else null,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StepPill(
    label: String,
    done: Boolean,
    active: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bg = when {
        done -> BrandColors.Forest
        active -> BrandColors.Sunflower
        else -> BrandColors.SoftCardBg
    }
    val fg = when {
        done -> Color.White
        active -> BrandColors.Ink
        else -> BrandColors.MutedInk
    }
    val clickMod = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClickLabel = "Odtwórz krok $label", onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (active) BrandColors.AmberAccent else Color.Transparent),
        modifier = modifier.clip(RoundedCornerShape(50)).then(clickMod)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
internal fun ParticipantOrderButton(
    participant: DiagramParticipant,
    clearedOrder: Int?,
    onClick: () -> Unit
) {
    val isCleared = clearedOrder != null
    val dotColor = participantAccentColor(participant)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 52.dp)
            .clickable(
                enabled = !isCleared,
                role = Role.Button,
                onClickLabel = "Wybierz ${participant.labelPl}",
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isCleared) BrandColors.GreenTint else BrandColors.White
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isCleared) BrandColors.Forest.copy(alpha = 0.55f) else BrandColors.CardBorder
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isCleared) BrandColors.Forest else dotColor)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isCleared) {
                    Text(
                        text = "$clearedOrder",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = participant.labelPl,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isCleared) "Przejeżdża jako $clearedOrder." else participant.turn.labelPl,
                    color = if (isCleared) BrandColors.Forest else BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = if (isCleared) "✓" else "→",
                color = if (isCleared) BrandColors.Forest else BrandColors.BlueAccent,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clearAndSetSemantics {}
            )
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
                    text = if (completed) "Rozwiązano poprawnie" else "${scenario.diagram.participants.size} uczestn. • ustal kolejność",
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
