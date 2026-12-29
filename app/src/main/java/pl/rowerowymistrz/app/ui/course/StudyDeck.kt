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
private fun Illustration(task: CardTask, height: androidx.compose.ui.unit.Dp, question: Boolean) {
    val canvas = Modifier.fillMaxWidth().height(height)
    when {
        task.asset != null -> RoadSignSvg(task.asset, if (question) "Ilustracja do pytania" else task.title, canvas)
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

@Composable
internal fun ReadingStep(page: Reading, first: Boolean, last: Boolean, previous: () -> Unit, next: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        key(page.id) {
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val wide = maxWidth > maxHeight && maxWidth > 480.dp
                val art: @Composable () -> Unit = {
                    if (page.illustration != null) {
                        Illustration(page.illustration, if (wide) minOf(240.dp, maxHeight) else minOf(228.dp, maxHeight * .38f), false)
                    } else {
                        Image(androidx.compose.ui.res.painterResource(pl.rowerowymistrz.app.R.drawable.module_garage),
                            null, Modifier.fillMaxWidth().height(minOf(158.dp, maxHeight)))
                    }
                }
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (wide) Box(Modifier.fillMaxWidth(.37f).align(Alignment.CenterVertically)) { art() }
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 5.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (!wide) art()
                        Text(page.title, color = BrandColors.ForestDark, fontWeight = FontWeight.Black,
                            fontSize = 21.sp, lineHeight = 25.sp)
                        val parts = page.body.split("\n\n", limit = 2)
                        Text(parts.first(), color = BrandColors.Ink, fontSize = 17.sp, lineHeight = 23.sp)
                        if (parts.size == 2) {
                            Column(Modifier.fillMaxWidth().clay(BrandColors.GreenTint).padding(14.dp)) {
                                Text("Na rowerze", fontWeight = FontWeight.Bold, color = BrandColors.Forest)
                                Text(parts.last(), color = BrandColors.Ink)
                            }
                        }
                        if (page.context.isNotEmpty()) Text(page.context, color = BrandColors.MutedInk)
                        if (page.source.isNotBlank()) Text(page.source, fontSize = 13.sp, color = BrandColors.Forest)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ClayOutlinedButton(previous, Modifier.weight(1f).testTag("lessonPrev"), enabled = !first) { Text("Wstecz") }
            ClayButton(next, Modifier.weight(1.3f).testTag("lessonNext")) {
                Text(if (last) "Krótki test →" else "Dalej →")
            }
        }
    }
}

@Composable
internal fun StudyDeck(stop: Stop, progress: LearningProgress, master: (String) -> Unit,
    save: (String, String) -> Unit, exit: () -> Unit, back: () -> Unit) {
    val saved = remember(stop.id) { progress.bookmarks[stop.id]?.split('|').orEmpty() }
    val start = stop.cards.indexOfFirst { it.id == saved.firstOrNull() }
    var index by rememberSaveable { mutableIntStateOf(start.coerceAtLeast(0)) }
    var phase by rememberSaveable { mutableStateOf(when {
        start < 0 || saved.getOrNull(1) == "read" -> "read"
        saved.getOrNull(1) == "done" -> "done"
        else -> "test" // including saved answers from #190
    }) }
    var mistakes by rememberSaveable {
        val oldAnswer = saved.getOrNull(1)?.toIntOrNull()?.let { stop.cards[index].choices.getOrNull(it) }
        val fallback = if (oldAnswer != null && oldAnswer != stop.cards[index].answer) 1 shl index else 0
        mutableIntStateOf(saved.getOrNull(2)?.toIntOrNull() ?: fallback)
    }
    var chosen by rememberSaveable { mutableIntStateOf(saved.getOrNull(1)?.toIntOrNull() ?: -1) }
    val task = stop.cards[index]
    val answer = task.choices.getOrNull(chosen)
    fun update(i: Int, mode: String, choice: Int = -1) {
        index = i
        phase = mode
        chosen = choice
        val code = if (mode == "test") choice.toString() else mode
        save(stop.id, "${stop.cards[i].id}|$code|$mistakes")
    }
    Column(Modifier.fillMaxSize().clayCanvas().safeDrawingPadding().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ModuleTopBar(title = if (phase == "read") "Trasa wyzwań" else "Krótki test", backLabel = "← Mapa",
            badgeText = (if (phase == "test") "Test " else "") + "${index+1} / ${stop.size}",
            badgeBg = BrandColors.GreenTint, badgeFg = BrandColors.Forest, showHome = true, onBack = exit)
        if (phase == "read") {
            ReadingStep(task.reading(), index == 0, index == stop.cards.lastIndex,
                previous = { update(index - 1, "read") },
                next = { if (index == stop.cards.lastIndex) update(0, "test") else update(index + 1, "read") })
        } else if (phase == "done") {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                CelebrationTrophyIllustration(Modifier.size(100.dp))
                Text("Brawo! Krótki test ukończony.", fontWeight = FontWeight.Bold, color = BrandColors.Forest)
                Text("Za pierwszym razem: ${stop.size - mistakes.countOneBits()} / ${stop.size}")
                ClayButton({ save(stop.id, ""); back() }, Modifier.fillMaxWidth().testTag("deckContinue")) { Text("Dalej →") }
            }
        } else key(task.id) {
            val right = answer == task.answer
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val wide = maxWidth > maxHeight && maxWidth > 480.dp
                val picture: @Composable () -> Unit = {
                    Illustration(task, if (wide) minOf(205.dp, maxHeight) else 162.dp, answer == null)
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
                                    ClayOutlinedButton({ if (option == task.answer) master(task.id)
                                        else mistakes = mistakes or (1 shl index)
                                        update(index, "test", i) },
                                        Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("choice$i"),
                                        shape = RoundedCornerShape(16.dp)) { Text(option, color = BrandColors.Ink) }
                                }
                            } else {
                                Text(if (right) "✓ Dobrze!" else "Spróbuj ponownie • $answer", fontWeight = FontWeight.Bold,
                                    color = if (right) BrandColors.Forest else BrandColors.ErrorInk)
                                Text(task.title, fontWeight = FontWeight.Bold, color = BrandColors.Ink, fontSize = 19.sp)
                                Text(task.body, color = BrandColors.Ink)
                                Text(task.source, color = BrandColors.Forest, fontSize = 13.sp)
                                ClayButton({
                                    when {
                                        !right -> update(index, "test")
                                        index < stop.cards.lastIndex -> update(index + 1, "test")
                                        else -> update(index, "done")
                                    }
                                }, Modifier.fillMaxWidth().testTag("cardNext")) {
                                    Text(if (!right) "Spróbuj jeszcze raz" else "Dalej →")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
