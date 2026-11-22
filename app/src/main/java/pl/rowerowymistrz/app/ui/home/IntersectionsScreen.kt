package pl.rowerowymistrz.app.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.education.IntersectionApproach
import pl.rowerowymistrz.app.domain.education.IntersectionParticipant
import pl.rowerowymistrz.app.domain.education.IntersectionScenario
import pl.rowerowymistrz.app.domain.education.IntersectionManeuver
import pl.rowerowymistrz.app.domain.education.RoadSignSvgAssets
import pl.rowerowymistrz.app.domain.education.IntersectionLearningCatalog

private val IntersectionBg = Color(0xFFF5F7F1)
private val IntersectionInk = Color(0xFF1D2B27)
private val IntersectionMuted = Color(0xFF64716A)
private val IntersectionGreen = Color(0xFF205C46)
private val IntersectionPaleGreen = Color(0xFFE2F0E6)
private val RoadColor = Color(0xFF66716D)

@Composable
fun IntersectionsScreen(onBack: () -> Unit) {
    var selectedScenarioId by rememberSaveable { mutableStateOf("") }
    var selectedAnswerId by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val scenarios = IntersectionLearningCatalog.scenarios
    val selectedScenario = scenarios.firstOrNull { it.id == selectedScenarioId }

    BackHandler(enabled = selectedScenario != null) {
        selectedScenarioId = ""
        selectedAnswerId = ""
        submitted = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IntersectionBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = {
                if (selectedScenario != null) {
                    selectedScenarioId = ""
                    selectedAnswerId = ""
                    submitted = false
                } else onBack()
            }) {
                Text(if (selectedScenario == null) "← Wróć" else "← Scenariusze")
            }
            Column(Modifier.weight(1f)) {
                Text("ROWEROWY MISTRZ", color = IntersectionMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Skrzyżowania", color = IntersectionInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            }
        }

        if (selectedScenario == null) {
            Text("Ćwicz pierwszeństwo przejazdu", color = IntersectionInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Wybierz sytuację drogową. Najpierw przeanalizuj uczestników i ich kierunki, a następnie wskaż prawidłowe zachowanie.",
                color = IntersectionMuted
            )
            Surface(color = IntersectionPaleGreen, shape = RoundedCornerShape(14.dp)) {
                Text(
                    "Zestaw 1 • ${scenarios.size} scenariusze • reguły oparte na Prawie o ruchu drogowym",
                    modifier = Modifier.padding(12.dp),
                    color = IntersectionGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
            scenarios.forEachIndexed { index, scenario ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedScenarioId = scenario.id
                        selectedAnswerId = ""
                        submitted = false
                    },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(color = IntersectionPaleGreen, shape = RoundedCornerShape(13.dp)) {
                            Text("${index + 1}", modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp), color = IntersectionGreen, fontWeight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(scenario.titlePl, color = IntersectionInk, fontWeight = FontWeight.Bold)
                            Text(scenario.descriptionPl, color = IntersectionMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("›", color = IntersectionGreen, fontSize = 24.sp)
                    }
                }
            }
            Text("Materiał treningowy. Przepisy i wyjaśnienia są podane przy każdym zadaniu.", color = IntersectionMuted, style = MaterialTheme.typography.bodySmall)
        } else {
            ScenarioDetail(
                scenario = selectedScenario,
                selectedAnswerId = selectedAnswerId,
                submitted = submitted,
                onSelectAnswer = { if (!submitted) selectedAnswerId = it },
                onSubmit = { if (selectedAnswerId.isNotBlank()) submitted = true }
            )
        }
    }
}

@Composable
private fun ScenarioDetail(
    scenario: IntersectionScenario,
    selectedAnswerId: String,
    submitted: Boolean,
    onSelectAnswer: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(scenario.titlePl, color = IntersectionInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(scenario.descriptionPl, color = IntersectionMuted)
        IntersectionDiagram(scenario.cyclist, scenario.otherParticipants, scenario.signCodes)
        Text("Co zrobić w tej sytuacji?", color = IntersectionInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        scenario.answers.forEach { answer ->
            val chosen = selectedAnswerId == answer.id
            val correct = answer.id == scenario.correctAnswerId
            Card(
                modifier = Modifier.fillMaxWidth().clickable(enabled = !submitted) { onSelectAnswer(answer.id) },
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        submitted && correct -> IntersectionPaleGreen
                        chosen -> Color(0xFFFFF1C9)
                        else -> Color.White
                    }
                ),
                shape = RoundedCornerShape(15.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (chosen) "●" else "○", color = IntersectionGreen, fontWeight = FontWeight.Bold)
                    Text(answer.textPl, color = IntersectionInk)
                }
            }
        }

        if (!submitted) {
            Button(onClick = onSubmit, enabled = selectedAnswerId.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                Text("Sprawdź odpowiedź")
            }
        } else {
            val isCorrect = selectedAnswerId == scenario.correctAnswerId
            Surface(color = if (isCorrect) IntersectionPaleGreen else Color(0xFFFFF1C9), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (isCorrect) "Dobrze!" else "Warto zapamiętać", color = IntersectionGreen, fontWeight = FontWeight.Bold)
                    Text(scenario.explanationPl, color = IntersectionInk)
                    Text(scenario.legalReference, color = IntersectionGreen, fontWeight = FontWeight.SemiBold)
                    Text("Źródło: ${scenario.sourceUrl}", color = IntersectionMuted, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun IntersectionDiagram(
    cyclist: IntersectionParticipant,
    others: List<IntersectionParticipant>,
    signCodes: List<String>
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFE7EEE8))
    ) {
        Box(
            Modifier
                .align(Alignment.Center)
                .width(112.dp)
                .fillMaxHeight()
                .background(RoadColor)
        )
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(112.dp)
                .background(RoadColor)
        )
        val participants = listOf(cyclist) + others
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val colors = listOf(Color(0xFFFFC857), Color(0xFF45B7D1), Color(0xFFE76F51), Color(0xFF9B72CF))
            participants.forEachIndexed { index, participant ->
                val color = colors[index % colors.size]
                val start = when (participant.approach) {
                    IntersectionApproach.NORTH -> Offset(center.x, 0f)
                    IntersectionApproach.EAST -> Offset(size.width, center.y)
                    IntersectionApproach.SOUTH -> Offset(center.x, size.height)
                    IntersectionApproach.WEST -> Offset(0f, center.y)
                }
                val exit = when (participant.approach) {
                    IntersectionApproach.NORTH -> when (participant.maneuver) {
                        IntersectionManeuver.STRAIGHT -> Offset(center.x, size.height)
                        IntersectionManeuver.LEFT -> Offset(0f, center.y)
                        IntersectionManeuver.RIGHT -> Offset(size.width, center.y)
                    }
                    IntersectionApproach.SOUTH -> when (participant.maneuver) {
                        IntersectionManeuver.STRAIGHT -> Offset(center.x, 0f)
                        IntersectionManeuver.LEFT -> Offset(size.width, center.y)
                        IntersectionManeuver.RIGHT -> Offset(0f, center.y)
                    }
                    IntersectionApproach.EAST -> when (participant.maneuver) {
                        IntersectionManeuver.STRAIGHT -> Offset(0f, center.y)
                        IntersectionManeuver.LEFT -> Offset(center.x, 0f)
                        IntersectionManeuver.RIGHT -> Offset(center.x, size.height)
                    }
                    IntersectionApproach.WEST -> when (participant.maneuver) {
                        IntersectionManeuver.STRAIGHT -> Offset(size.width, center.y)
                        IntersectionManeuver.LEFT -> Offset(center.x, size.height)
                        IntersectionManeuver.RIGHT -> Offset(center.x, 0f)
                    }
                }
                drawLine(color, start, center, strokeWidth = 9f, cap = StrokeCap.Round)
                drawLine(color, center, exit, strokeWidth = 9f, cap = StrokeCap.Round)
                val dx = exit.x - center.x
                val dy = exit.y - center.y
                val length = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                val ux = dx / length
                val uy = dy / length
                val tip = exit
                val base = Offset(tip.x - ux * 20f, tip.y - uy * 20f)
                val wing = 11f
                val left = Offset(base.x - uy * wing, base.y + ux * wing)
                val right = Offset(base.x + uy * wing, base.y - ux * wing)
                val head = Path().apply {
                    moveTo(tip.x, tip.y)
                    lineTo(left.x, left.y)
                    moveTo(tip.x, tip.y)
                    lineTo(right.x, right.y)
                }
                drawPath(head, color, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 7f, cap = StrokeCap.Round))
            }
        }
        if (signCodes.isNotEmpty()) {
            Row(
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                signCodes.forEach { code ->
                    Surface(color = Color.White, shape = RoundedCornerShape(8.dp)) {
                        RoadSignSvg(RoadSignSvgAssets.pathFor(code), code, Modifier.size(42.dp).padding(3.dp))
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                color = Color.White,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Bez znaków pierwszeństwa", modifier = Modifier.padding(6.dp), color = IntersectionInk, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        ParticipantMarker(cyclist, isCyclist = true)
        others.forEach { participant -> ParticipantMarker(participant) }
        Surface(
            modifier = Modifier.align(Alignment.TopEnd).padding(7.dp),
            color = Color(0xCC1D2B27),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                "Schemat poglądowy",
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun BoxScope.ParticipantMarker(
    participant: IntersectionParticipant,
    isCyclist: Boolean = false
) {
    val alignment = when (participant.approach) {
        IntersectionApproach.NORTH -> Alignment.TopCenter
        IntersectionApproach.EAST -> Alignment.CenterEnd
        IntersectionApproach.SOUTH -> Alignment.BottomCenter
        IntersectionApproach.WEST -> Alignment.CenterStart
    }
    Surface(
        modifier = Modifier.align(alignment).padding(8.dp),
        color = if (isCyclist) IntersectionPaleGreen else Color.White,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(horizontal = 8.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(participant.icon, fontSize = 22.sp)
            Text(
                when (participant.maneuver) {
                    pl.rowerowymistrz.app.domain.education.IntersectionManeuver.STRAIGHT -> "↑"
                    pl.rowerowymistrz.app.domain.education.IntersectionManeuver.LEFT -> "↰"
                    pl.rowerowymistrz.app.domain.education.IntersectionManeuver.RIGHT -> "↱"
                },
                color = IntersectionGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                if (isCyclist) "TY" else participant.label.substringBefore(" —"),
                color = if (isCyclist) IntersectionGreen else IntersectionInk,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
