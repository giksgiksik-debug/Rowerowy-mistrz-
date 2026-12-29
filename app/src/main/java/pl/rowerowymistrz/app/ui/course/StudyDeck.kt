package pl.rowerowymistrz.app.ui.course

import pl.rowerowymistrz.app.ui.theme.*

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.education.*
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.ui.components.*
import pl.rowerowymistrz.app.ui.officer.OfficerPicture
import pl.rowerowymistrz.app.ui.theme.BrandColors

@Composable
internal fun HandSignal(card: CardTask, reference: Boolean = true) {
    val left = card.id == "hand.left"
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Image(androidx.compose.ui.res.painterResource(pl.rowerowymistrz.app.R.drawable.bike_hand),
            if (reference) card.title else "Rowerzysta widziany od tyłu",
            Modifier.fillMaxWidth().height(190.dp).background(BrandColors.BlueTint, RoundedCornerShape(18.dp))
                .graphicsLayer { scaleX = if (left) 1f else -1f })
        if (reference) {
            Text(card.title, fontWeight = FontWeight.Bold)
            Text(card.body)
            Text(card.source, color = BrandColors.Forest)
        }
    }
}

@Composable
internal fun StudyDeck(stop: Stop, progress: LearningProgress, master: (String) -> Unit,
    save: (String, String) -> Unit, exit: () -> Unit, back: () -> Unit) {
    val saved = remember(stop.id) { progress.bookmarks[stop.id] }
    var index by rememberSaveable { mutableIntStateOf(stop.cards.indexOfFirst { it.id == saved?.substringBefore('|') }
        .takeIf { it >= 0 } ?: stop.cards.indexOfFirst { !it.learned(progress) }.coerceAtLeast(0)) }
    val task = stop.cards[index]
    Column(Modifier.fillMaxSize().clayCanvas().safeDrawingPadding().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ModuleTopBar(title = "Trasa wyzwań", backLabel = "← Etap", badgeText = "${index+1} / ${stop.size}",
            badgeBg = BrandColors.GreenTint, badgeFg = BrandColors.Forest, showHome = true, onBack = exit)
        key(task.id) {
            var answer by rememberSaveable { mutableStateOf(saved?.takeIf { it.startsWith(task.id + "|") }
                ?.substringAfter('|')?.toIntOrNull()?.let { task.choices.getOrNull(it) }) }
            LaunchedEffect(task.id, answer) { save(stop.id, task.id + "|" + task.choices.indexOf(answer.orEmpty())) }
            val right = answer == task.answer
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val wide = maxWidth > maxHeight && maxWidth > 480.dp
                val picture: @Composable () -> Unit = {
                    val canvas = Modifier.fillMaxWidth().height(if (wide) minOf(205.dp, maxHeight) else 162.dp)
                    when {
                        task.asset != null -> RoadSignSvg(task.asset, if (answer == null) "Ilustracja do pytania" else task.title, canvas)
                        task.pose != null -> {
                            val sweep = remember { Animatable(0f) }
                            LaunchedEffect(task.id) {
                                if (task.pose in listOf(OfficerPose.LEFT, OfficerPose.RIGHT)) repeat(3) {
                                    sweep.snapTo(0f)
                                    sweep.animateTo(1f, tween(1250))
                                    kotlinx.coroutines.delay(600)
                                }
                            }
                            OfficerPicture(task.pose, canvas, sweep.value)
                        }
                        task.id.startsWith("hand.") -> HandSignal(task, false)
                        else -> Box(canvas.background(BrandColors.GreenTint, RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center) {
                            Text(when (task.id) {
                                "aid.call" -> "☎ 112"
                                "aid.safe" -> "⚠"
                                "aid.breath" -> "♥ AED"
                                "safety.card" -> "🚲 10+"
                                else -> "🚦"
                            }, fontSize = 44.sp, color = BrandColors.Forest)
                        }
                    }
                }
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (wide) Box(Modifier.fillMaxWidth(.35f)) { picture() }
                    key(answer) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            if (!wide) picture()
                            if (answer == null) {
                                Text(task.prompt, color = BrandColors.Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                task.choices.forEachIndexed { i, option ->
                                    ClayOutlinedButton({ answer = option; if (option == task.answer) master(task.id) },
                                        Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("choice$i"),
                                        shape = RoundedCornerShape(16.dp)) { Text(option, color = BrandColors.Ink) }
                                }
                            } else {
                                Text(if (right) "✓ Dobrze!" else "Spróbuj ponownie • $answer", fontWeight = FontWeight.Bold,
                                    color = if (right) BrandColors.Forest else BrandColors.ErrorInk)
                                Text(task.title, fontWeight = FontWeight.Bold, color = BrandColors.Ink, fontSize = 19.sp)
                                Text(task.body, color = BrandColors.Ink)
                                Text(task.source, color = BrandColors.Forest, fontSize = 13.sp)
                                val next = (1..stop.size).map { (index + it) % stop.size }
                                    .firstOrNull { it != index && !stop.cards[it].learned(progress) }
                                    ?: (index + 1).takeIf { it < stop.size }
                                ClayButton({
                                    if (!right) answer = null else if (next != null) index = next else { save(stop.id, ""); back() }
                                }, Modifier.fillMaxWidth().testTag("cardNext")) {
                                    Text(if (!right) "Spróbuj jeszcze raz" else if (next != null) "Dalej →" else "Wróć do etapu")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
