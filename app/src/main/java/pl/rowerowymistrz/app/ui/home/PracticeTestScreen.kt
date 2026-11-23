package pl.rowerowymistrz.app.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import pl.rowerowymistrz.app.domain.education.AnswerOption
import pl.rowerowymistrz.app.domain.education.IntersectionLearningCatalog
import pl.rowerowymistrz.app.domain.education.IntersectionScenario
import pl.rowerowymistrz.app.domain.education.RoadSign
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.education.TrainingQuestion

private val PracticeBg = Color(0xFFF5F7F1)
private val PracticeInk = Color(0xFF1D2B27)
private val PracticeMuted = Color(0xFF64716A)
private val PracticeGreen = Color(0xFF205C46)
private val PracticePaleGreen = Color(0xFFE2F0E6)

private data class PracticeTestItem(
    val id: String,
    val prompt: String,
    val options: List<AnswerOption>,
    val correctOptionId: String,
    val explanation: String,
    val signs: List<RoadSign> = emptyList(),
    val intersection: IntersectionScenario? = null
)

@Composable
fun PracticeTestScreen(onBack: () -> Unit) {
    val catalog = RoadSignLearningCatalog.catalog
    val items = remember(catalog.questions) {
        val signItems = catalog.questions.mapNotNull { question ->
            val relatedSigns = question.relatedSignIds.mapNotNull { id -> catalog.signs.firstOrNull { it.id == id } }
            PracticeTestItem(
                id = question.id,
                prompt = question.promptPl,
                options = question.options,
                correctOptionId = question.correctOptionIds.first(),
                explanation = question.explanationPl,
                signs = relatedSigns
            )
        }
        val intersectionItems = IntersectionLearningCatalog.scenarios.map { scenario ->
            PracticeTestItem(
                id = scenario.id,
                prompt = scenario.questionPl,
                options = scenario.answers.map { AnswerOption(it.id, it.textPl) },
                correctOptionId = scenario.correctAnswerId,
                explanation = "${scenario.explanationPl} (${scenario.legalReference})",
                intersection = scenario
            )
        }
        signItems + intersectionItems
    }

    var sessionIds by rememberSaveable { mutableStateOf("") }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var remainingSeconds by rememberSaveable { mutableIntStateOf(35 * 60) }
    var selectedOptionId by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var wrongIds by rememberSaveable { mutableStateOf("") }
    var showReview by rememberSaveable { mutableStateOf(false) }
    val session = sessionIds.split("|").filter { it.isNotBlank() }.mapNotNull { id -> items.firstOrNull { it.id == id } }
    val current = session.getOrNull(questionIndex)
    val inSession = sessionIds.isNotBlank()

    LaunchedEffect(inSession, finished) {
        while (inSession && !finished && remainingSeconds > 0) {
            delay(1_000)
            remainingSeconds--
        }
        if (inSession && !finished && remainingSeconds == 0) {
            finished = true
        }
    }

    BackHandler(enabled = inSession) {
        sessionIds = ""
        questionIndex = 0
        remainingSeconds = 35 * 60
        selectedOptionId = ""
        submitted = false
        score = 0
        finished = false
        wrongIds = ""
        showReview = false
    }

    Column(
        modifier = Modifier.fillMaxSize().background(PracticeBg).verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = {
                if (inSession) {
                    sessionIds = ""
                    questionIndex = 0
                    selectedOptionId = ""
                    submitted = false
                    score = 0
                    finished = false
                    wrongIds = ""
                    showReview = false
                } else onBack()
            }) {
                Text(if (inSession) "← Zakończ" else "← Wróć")
            }
            Column(Modifier.weight(1f)) {
                Text("ROWEROWY MISTRZ", color = PracticeMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Test próbny", color = PracticeInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            }
        }

        if (!inSession) {
            Text("Sprawdź wiedzę z całego kursu", color = PracticeInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Test łączy pytania o znaki drogowe i sytuacje na skrzyżowaniach. Bez podpowiedzi w trakcie — wynik i omówienie błędów dopiero na końcu.",
                color = PracticeMuted
            )
            Surface(color = PracticePaleGreen, shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("25 pytań • 35 minut • próg treningowy 20/25", color = PracticeGreen, fontWeight = FontWeight.Bold)
                    Text("${catalog.signs.size} znaków w katalogu • ${IntersectionLearningCatalog.scenarios.size} scenariusze skrzyżowań • pytania wybierane losowo", color = PracticeInk, style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(
                onClick = {
                    sessionIds = items.shuffled().take(minOf(25, items.size)).joinToString("|") { it.id }
                    remainingSeconds = 35 * 60
                    questionIndex = 0
                    selectedOptionId = ""
                    submitted = false
                    score = 0
                    finished = false
                    wrongIds = ""
                    showReview = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Rozpocznij test")
            }
            Text("To symulacja treningowa w formacie 25/35/20. W szkole podstawowej sposób przeprowadzenia egzaminu określa dyrektor szkoły.", color = PracticeMuted, style = MaterialTheme.typography.bodySmall)
        } else if (finished || current == null) {
            Text("Test zakończony", color = PracticeInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Poprawne odpowiedzi: $score", color = PracticeGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Błędy: ${session.size - score}", color = PracticeInk, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Wynik: $score / ${session.size}", color = PracticeMuted)
            OutlinedButton(onClick = { showReview = !showReview }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showReview) "Ukryj omówienie błędów" else "Omów błędne odpowiedzi (${wrongIds.split("|").count { it.isNotBlank() }})")
            }
            if (showReview) {
                session.filter { it.id in wrongIds.split("|") }.forEach { failed ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(failed.prompt, color = PracticeInk, fontWeight = FontWeight.Bold)
                            Text("Prawidłowa odpowiedź: ${failed.options.firstOrNull { it.id == failed.correctOptionId }?.textPl.orEmpty()}", color = PracticeGreen, fontWeight = FontWeight.SemiBold)
                            Text(failed.explanation, color = PracticeMuted)
                        }
                    }
                }
            }
            Text("Każda nowa sesja losuje inny zestaw pytań.", color = PracticeMuted)
            Button(onClick = {
                sessionIds = ""
                questionIndex = 0
                selectedOptionId = ""
                submitted = false
                score = 0
                finished = false
                wrongIds = ""
                showReview = false
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Wróć")
            }
            OutlinedButton(onClick = {
                sessionIds = items.shuffled().take(minOf(25, items.size)).joinToString("|") { it.id }
                questionIndex = 0
                selectedOptionId = ""
                submitted = false
                score = 0
                finished = false
                wrongIds = ""
                showReview = false
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Nowy test")
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Pytanie ${questionIndex + 1} z ${session.size}", color = PracticeMuted, fontWeight = FontWeight.SemiBold)
                val minutes = remainingSeconds / 60
                val seconds = remainingSeconds % 60
                Text("Pozostało %02d:%02d".format(minutes, seconds), color = if (remainingSeconds <= 300) Color(0xFFB3261E) else PracticeGreen, fontWeight = FontWeight.Bold)
            }
            Text(current.prompt, color = PracticeInk, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            if (current.signs.isNotEmpty()) {
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        current.signs.forEach { sign ->
                            RoadSignSvg(sign.imageAssetKey, sign.code, Modifier.size(if (current.signs.size > 1) 64.dp else 84.dp))
                        }
                    }
                }
            }
            current.intersection?.let { scenario ->
                Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("${scenario.cyclist.icon} TY  •  ${scenario.cyclist.label}", color = PracticeGreen, fontWeight = FontWeight.Bold)
                        scenario.otherParticipants.forEach { participant ->
                            Text("${participant.icon}  ${participant.label}", color = PracticeInk)
                        }
                        Text(scenario.descriptionPl, color = PracticeMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            current.options.forEach { option ->
                val chosen = option.id == selectedOptionId
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = !submitted) { selectedOptionId = option.id },
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            chosen -> Color(0xFFFFF1C9)
                            else -> Color.White
                        }
                    ),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (chosen) "●" else "○", color = PracticeGreen, fontWeight = FontWeight.Bold)
                        Text(option.textPl, color = PracticeInk)
                    }
                }
            }

            if (!submitted) {
                Button(
                    onClick = {
                        if (selectedOptionId == current.correctOptionId) score++ else wrongIds = (wrongIds + "|" + current.id).trimStart('|')
                        submitted = true
                    },
                    enabled = selectedOptionId.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sprawdź odpowiedź")
                }
            } else {
                Button(onClick = {
                    if (questionIndex + 1 < session.size) {
                        questionIndex++
                        selectedOptionId = ""
                        submitted = false
                    } else {
                        finished = true
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (questionIndex + 1 == session.size) "Zakończ test" else "Następne pytanie")
                }
            }
        }
    }
}
