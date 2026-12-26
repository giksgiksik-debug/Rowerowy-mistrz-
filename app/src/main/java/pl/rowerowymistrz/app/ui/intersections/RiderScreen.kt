package pl.rowerowymistrz.app.ui.intersections

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.rowerowymistrz.app.domain.education.RiderDecision
import pl.rowerowymistrz.app.domain.education.RiderMission
import pl.rowerowymistrz.app.domain.education.RiderPhase
import pl.rowerowymistrz.app.ui.theme.BrandColors

@Composable
internal fun RiderScreen(completed: Set<String>, onComplete: (String) -> Unit, onExit: () -> Unit) {
    val missions = RiderMission.missions
    var index by rememberSaveable {
        mutableIntStateOf(missions.indexOfFirst { it.scenario.id !in completed }.coerceAtLeast(0))
    }
    var attempt by rememberSaveable { mutableIntStateOf(0) }
    key(index, attempt) {
        val mission = missions[index]
        var phase by rememberSaveable { mutableStateOf(RiderPhase.LOOK) }
        var view by rememberSaveable { mutableIntStateOf(0) }
        var left by rememberSaveable { mutableStateOf(false) }
        var right by rememberSaveable { mutableStateOf(false) }
        var note by rememberSaveable { mutableStateOf("") }
        val camera by animateFloatAsState(view.toFloat(), tween(340), label = "look")
        val motion = remember(phase) { Animatable(0f) }
        val moving = phase == RiderPhase.PASSING || phase == RiderPhase.RIDING
        val done = phase == RiderPhase.DONE
        val carHere = phase == RiderPhase.LOOK && view == (if (mission.fromRight) 1 else -1)
        val observation = when {
            view == 0 -> if (mission.hasWarning) "Znak A-5. Skrzyżowanie równorzędne." else "Skrzyżowanie równorzędne bez znaków."
            carHere && view > 0 -> "Z prawej nadjeżdża samochód."
            carHere -> "Auto z lewej zatrzymało się przed skrzyżowaniem."
            view < 0 -> "Z lewej droga wolna."
            else -> "Z prawej droga wolna."
        }
        fun look(direction: Int) {
            if (phase != RiderPhase.LOOK && phase != RiderPhase.CLEAR) return
            view = direction
            note = ""
        }
        // Count only a completed pan, not a quick tap on the way to the other side.
        LaunchedEffect(camera, view, phase) {
            if (phase == RiderPhase.LOOK && camera == view.toFloat()) {
                if (view < 0) left = true
                if (view > 0) right = true
            }
        }
        LaunchedEffect(phase) {
            if (!moving) return@LaunchedEffect
            kotlinx.coroutines.delay(360)
            motion.animateTo(1f, tween(if (phase == RiderPhase.PASSING) 1900 else 2200))
            if (phase == RiderPhase.PASSING) {
                phase = RiderPhase.CLEAR
            } else {
                phase = RiderPhase.DONE
                onComplete(mission.scenario.id)
            }
        }
        fun choose(go: Boolean) {
            when (mission.decide(phase, left, right, go)) {
                RiderDecision.CHECK_BOTH -> note = when {
                    !left && !right -> "Najpierw spójrz w lewo i w prawo."
                    !left -> "Spójrz jeszcze w lewo."
                    else -> "Spójrz jeszcze w prawo."
                }
                RiderDecision.YIELD -> {
                    look(1)
                    note = "Poczekaj! Auto z prawej ma pierwszeństwo."
                }
                RiderDecision.YOUR_TURN -> note = if (phase == RiderPhase.CLEAR)
                    "Auto już przejechało. Możesz ruszyć." else
                    "Auto z lewej czeka. Masz wolną prawą stronę i możesz jechać."
                RiderDecision.PASS -> { view = 0; phase = RiderPhase.PASSING; note = "" }
                RiderDecision.RIDE -> { view = 0; phase = RiderPhase.RIDING; note = "" }
                RiderDecision.BUSY -> Unit
            }
        }
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("ZA KIEROWNICĄ   •   ${index + 1} / ${missions.size}", color = BrandColors.ForestDark,
                style = MaterialTheme.typography.labelLarge)
            Text(if (done) "Brawo! Bezpieczny przejazd" else "Jedziesz prosto",
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (!done) Text("Rozejrzyj się przyciskami lub przesuń palcem po widoku.",
                style = MaterialTheme.typography.bodyMedium)
            Canvas(Modifier.fillMaxWidth().aspectRatio(1.48f).clip(RoundedCornerShape(22.dp))
                .semantics { contentDescription = if (done) "Za skrzyżowaniem" else observation }
                .pointerInput(phase, view) {
                    var dx = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dx = 0f },
                        onDragEnd = {
                            if (kotlin.math.abs(dx) > 32.dp.toPx()) {
                                look((view + if (dx < 0) 1 else -1).coerceIn(-1, 1))
                            }
                        }
                    ) { _, delta -> dx += delta }
                }) {
                drawRiderStreet(mission, camera, phase, motion.value)
            }
            if (!done) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Lewo", "Prosto", "Prawo").forEachIndexed { n, label ->
                        val seen = (n == 0 && left) || (n == 2 && right)
                        val direction = n - 1
                        val active = view == direction
                        FilledTonalButton(
                            onClick = { look(direction) }, enabled = !moving,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).semantics { selected = active },
                            contentPadding = PaddingValues(4.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (active) BrandColors.Sunflower else BrandColors.BlueTint,
                                contentColor = BrandColors.Ink)
                        ) { Text(if (seen) "✓ $label" else label) }
                    }
                }
            }
            val message = when {
                done -> mission.scenario.explanationPl
                phase == RiderPhase.PASSING -> "Czekasz, aż samochód przejedzie…"
                phase == RiderPhase.RIDING -> "Przejeżdżasz przez skrzyżowanie…"
                note.isNotEmpty() -> note
                phase == RiderPhase.CLEAR && view == 0 -> "Auto przejechało. Droga wolna."
                else -> observation
            }
            Surface(color = if (note.isEmpty()) BrandColors.GreenTint else BrandColors.YellowTint,
                shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Text(message, Modifier.padding(14.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    color = BrandColors.Ink)
            }
            if (done) {
                Button(onClick = { index = (index + 1) % missions.size }, modifier = Modifier.fillMaxWidth()) {
                    Text("Kolejna misja  →")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { attempt++ }, modifier = Modifier.weight(1f)) { Text("Powtórz") }
                    OutlinedButton(onClick = onExit, modifier = Modifier.weight(1f)) { Text("Lista") }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { choose(false) }, enabled = !moving, modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandColors.ForestDark)) { Text("Czekam") }
                    Button(onClick = { choose(true) }, enabled = !moving, modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandColors.ForestDark)) { Text("Jadę ↑") }
                }
            }
        }
    }
}
