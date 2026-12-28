package pl.rowerowymistrz.app.ui.course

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
import androidx.compose.ui.geometry.Offset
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
internal fun StudyStops(chapter: Int, progress: LearningProgress, accent: Color, open: (Stop) -> Unit) {
    val stops = Route.stops.filter { it.chapter == chapter }
    val count = stops.sumOf { it.count(progress) }
    val total = stops.sumOf { it.size }
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(22.dp)).padding(12.dp)) {
        Row(Modifier.fillMaxWidth().testTag("chapter$chapter").clickable(role = Role.Button) { expanded = !expanded }
            .heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
            RoadSignSvg(stops.flatMap { it.cards }.firstOrNull { it.asset != null }?.asset
                ?: RoadSignLearningCatalog.signs.first { it.code == "C-13" }.imageAssetKey,
                "Rozdział $chapter", Modifier.size(42.dp))
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text("Karty i lekcje", color = accent, fontWeight = FontWeight.Bold)
                Text(if (expanded) "Zwiń" else "Otwórz • $count / $total", color = BrandColors.Ink)
            }
            Text(if (expanded) "−" else "+", color = accent, fontSize = 24.sp)
        }
        LinearProgressIndicator(progress = { count.toFloat() / total }, color = accent,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        if (expanded) stops.forEach { stop ->
            val done = stop.count(progress)
            Row(Modifier.fillMaxWidth().testTag(stop.id).clickable(role = Role.Button) { open(stop) }
                .heightIn(min = 54.dp).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                val first = stop.cards.firstOrNull()
                when {
                    first?.asset != null -> RoadSignSvg(first.asset, first.title, Modifier.size(38.dp))
                    first?.pose != null -> OfficerPicture(first.pose, Modifier.size(40.dp))
                    else -> Text(if (stop.lesson != null) "📖" else if (chapter == 6) "🩹" else "🚲", fontSize = 22.sp)
                }
                Text(stop.title, Modifier.weight(1f), color = BrandColors.Ink)
                Text(if (done == stop.size) "✓" else "$done/${stop.size} ›", color = accent, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun HandSignal(card: CardTask, reference: Boolean = true) {
    val left = card.id == "hand.left"
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.fillMaxWidth().height(135.dp).background(BrandColors.BlueTint, RoundedCornerShape(18.dp))
            .semantics { contentDescription = "Rowerzysta od tyłu. " + card.title }) {
            val u = minOf(size.width / 168f, size.height / 136f)
            fun pt(x: Int, y: Int) = center + Offset((if (left) x else -x)*u, y*u)
            fun bar(x: Int, y: Int, a: Int, b: Int, w: Int, color: Color) =
                drawLine(color, pt(x,y), pt(a,b), w*u, StrokeCap.Round)
            val navy = BrandColors.Ink
            val skin = Color(0xffC87D52)
            bar(-32,0,32,0,5,navy)
            bar(0,30,0,60,8,navy)
            bar(-7,12,-12,47,12,navy)
            bar(7,12,12,34,12,navy)
            bar(-13,-22,-62,-22,9,skin)
            bar(-58,-22,-71,-22,6,skin)
            bar(14,-22,29,-1,10,skin)
            bar(-26,-22,17,-22,17,BrandColors.Forest)
            bar(0,-19,0,7,36,BrandColors.Forest)
            bar(-14,-4,14,-4,6,BrandColors.Sunflower)
            drawCircle(navy,15*u,pt(0,-40))
            bar(-9,-47,9,-47,16,Color(0xffF66C3C))
            bar(-3,-48,3,-48,4,Color.White)
            bar(0,35,0,38,5,Color.Red)
        }
        if (reference) {
            Text(card.title, fontWeight = FontWeight.Bold)
            Text(card.body)
            Text(card.source, color = BrandColors.Forest)
        }
    }
}

@Composable
internal fun StudyDeck(stop: Stop, progress: LearningProgress, master: (String) -> Unit, back: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(stop.cards.indexOfFirst { !it.learned(progress) }.coerceAtLeast(0)) }
    val task = stop.cards[index]
    Column(Modifier.fillMaxSize().background(BrandColors.Canvas).safeDrawingPadding().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ModuleTopBar(title = "Trasa wyzwań", backLabel = "← Mapa", badgeText = "${index+1} / ${stop.size}",
            badgeBg = BrandColors.GreenTint, badgeFg = BrandColors.Forest, onBack = back)
        key(task.id) {
            var answer by rememberSaveable { mutableStateOf<String?>(null) }
            val right = answer == task.answer
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val wide = maxWidth > maxHeight && maxWidth > 480.dp
                val picture: @Composable () -> Unit = {
                    val canvas = Modifier.fillMaxWidth().height(if (wide) minOf(205.dp, maxHeight) else 162.dp)
                    when {
                        task.asset != null -> RoadSignSvg(task.asset, task.title, canvas)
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
                                    OutlinedButton({ answer = option; if (option == task.answer) master(task.id) },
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
                                Button({
                                    if (!right) answer = null else if (next != null) index = next else back()
                                }, Modifier.fillMaxWidth().testTag("cardNext")) {
                                    Text(if (!right) "Spróbuj jeszcze raz" else if (next != null) "Dalej →" else "Wróć do mapy")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
