package pl.rowerowymistrz.app.ui.intersections

import pl.rowerowymistrz.app.ui.theme.*

import android.app.Activity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import pl.rowerowymistrz.app.domain.education.*
import pl.rowerowymistrz.app.ui.theme.BrandColors

private val stepSaver = listSaver<RiderStep, Any>(
    save = { listOf(it.phase.name, it.cleared, it.stopped, it.left, it.right, it.note) },
    restore = { RiderStep(RiderPhase.valueOf(it[0] as String), it[1] as Int, it[2] as Boolean,
        it[3] as Boolean, it[4] as Boolean, it[5] as String) }
)

@Composable
private fun RideLabel(text: String, modifier: Modifier = Modifier, lines: Int = 1, big: Boolean = false) {
    BasicText(text, modifier, style = TextStyle(color = LocalContentColor.current,
        fontWeight = if (big) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.Center),
        maxLines = lines, autoSize = TextAutoSize.StepBased(10.sp, if (big) 21.sp else 16.sp))
}

@Composable
private fun RideButton(text: String, tag: String, modifier: Modifier, active: Boolean = false,
                       enabled: Boolean = true, action: () -> Unit) {
    val yielding = active && tag !in setOf("go","next","halt") && !tag.startsWith("look")
    ClayButton(onClick = action, enabled = enabled, modifier = modifier.fillMaxHeight().testTag(tag).semantics {
            if (tag == "previousMission") contentDescription = "Poprzednia sytuacja"
            if (tag == "nextMission") contentDescription = "Następna sytuacja"
        },
        contentPadding = PaddingValues(3.dp), shape = RoundedCornerShape(15.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                tag == "halt" -> BrandColors.ErrorInk
                yielding -> BrandColors.Sunflower
                tag == "go" || tag == "next" -> BrandColors.Forest
                else -> if (active) BrandColors.ForestDark else BrandColors.BlueTint
            },
            contentColor = if (active && !yielding) BrandColors.White else BrandColors.Ink)
    ) {
        when (tag) {
            "previousMission" -> ClayStamp(Stamp.BACK)
            "nextMission" -> ClayStamp(Stamp.NEXT)
            "exit" -> { ClayStamp(Stamp.BACK, Modifier.size(16.dp)); RideLabel("Start", Modifier.padding(start = 4.dp)) }
            else -> RideLabel(text, lines = 2)
        }
    }
}

@Composable
internal fun RiderScreen(completed: Set<String>, onComplete: (String) -> Unit, onExit: () -> Unit) {
    val viewHost = LocalView.current
    DisposableEffect(viewHost) {
        val window = (viewHost.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, viewHost) }
        val bars = WindowInsetsCompat.Type.systemBars()
        val previous = controller?.systemBarsBehavior
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(bars)
        onDispose {
            controller?.show(bars)
            if (previous != null) controller.systemBarsBehavior = previous
        }
    }
    val missions = RiderMission.all
    var index by rememberSaveable {
        mutableIntStateOf(missions.indexOfFirst { it.scenario.id !in completed }.coerceAtLeast(0))
    }
    var attempt by rememberSaveable { mutableIntStateOf(0) }
    key(index, attempt) {
        val mission = missions[index]
        var step by rememberSaveable(stateSaver = stepSaver) { mutableStateOf(RiderStep()) }
        var view by rememberSaveable { mutableIntStateOf(0) }
        var motion by rememberSaveable { mutableFloatStateOf(0f) }
        val camera by animateFloatAsState(view.toFloat(), tween(320), label = "look")
        val moving = step.phase == RiderPhase.PASSING || step.phase == RiderPhase.RIDING
        val done = step.phase == RiderPhase.DONE
        val ready = !moving && camera == view.toFloat()
        fun look(direction: Int) {
            if (step.phase != RiderPhase.LOOK) return
            view = direction
            step = step.copy(note = "")
        }
        LaunchedEffect(camera == view.toFloat(), view, step.phase) {
            if (ready && !done) step = step.copy(left = step.left || view == -1, right = step.right || view == 1)
        }
        LaunchedEffect(step.phase) {
            if (!moving) return@LaunchedEffect
            if (motion == 0f) kotlinx.coroutines.delay(330)
            val duration = if (step.phase == RiderPhase.RIDING) 2400 else 1950
            val start = withFrameNanos { it }
            val initial = motion
            while (motion < 1f) {
                val elapsed = withFrameNanos { it } - start
                motion = (initial + elapsed / (duration * 1_000_000f)).coerceAtMost(1f)
            }
            step = mission.finishMotion(step)
            motion = 0f
            if (step.phase == RiderPhase.DONE) onComplete(mission.scenario.id)
        }
        fun pick(id: String) {
            if (!ready) return
            step = mission.choose(step, id)
            if (step.phase != RiderPhase.LOOK) view = 0
            if (step.phase == RiderPhase.DONE) onComplete(mission.scenario.id)
        }
        val others = mission.remaining(step)
        val message = when {
            done -> mission.scenario.explanationPl
            step.phase == RiderPhase.PASSING -> mission.label(mission.order[step.cleared]) + " — czekasz…"
            moving -> "Przejeżdżasz przez skrzyżowanie…"
            step.note.isNotEmpty() -> step.note
            else -> mission.observe(step, view)
        }
        val gap = Arrangement.spacedBy(6.dp)
        val scene: @Composable (Modifier) -> Unit = { modifier ->
            RiderScene(mission, step, camera, motion, modifier.clip(RoundedCornerShape(18.dp))
                .testTag("street").semantics { contentDescription = listOfNotNull(mission.officer?.pose?.description, message).joinToString(" ") }
                .pointerInput(step.phase, view) {
                    var dx = 0f
                    detectHorizontalDragGestures(onDragStart = { dx = 0f }, onDragEnd = {
                        if (kotlin.math.abs(dx) > 32.dp.toPx())
                            look((view + if (dx < 0) 1 else -1).coerceIn(-1, 1))
                    }) { _, delta -> dx += delta }
                })
        }
        val controls: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier, verticalArrangement = gap, horizontalAlignment = Alignment.CenterHorizontally) {
                RideLabel(when {
                    mission.officer != null -> if (done) "Brawo!" else "Policjant kieruje ruchem"
                    done -> "Brawo! Kolejność przejazdu"
                    else -> mission.turn
                },
                    Modifier.fillMaxWidth().height(29.dp), big = true)
                if (done) {
                    RideLabel(mission.officer?.pose?.description ?: mission.order.joinToString(" → ") { mission.label(it) },
                        Modifier.fillMaxWidth().height(41.dp), lines = 2)
                } else {
                    Row(Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = gap) {
                        listOf("Lewo", "Prosto", "Prawo").forEachIndexed { n, name ->
                            val seen = (n == 0 && step.left) || (n == 2 && step.right)
                            RideButton(if (seen) "✓ $name" else name, "look$n",
                                Modifier.weight(1f).semantics { selected = view == n-1 },
                                view == n-1, !moving) { look(n-1) }
                        }
                    }
                }
                ClaySurface(Modifier.fillMaxWidth().weight(1f).testTag("feedback"),
                    color = if (step.note.isEmpty()) BrandColors.GreenTint else BrandColors.YellowTint,
                    contentColor = BrandColors.Ink, shape = RoundedCornerShape(16.dp)) {
                    Box(Modifier.padding(horizontal = 7.dp, vertical = 2.dp), contentAlignment = Alignment.Center) {
                        RideLabel(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, lines = 12)
                    }
                }
                Row(Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = gap) {
                    if (done) {
                        RideButton("Powtórz", "again", Modifier.weight(1f)) { attempt++ }
                        RideButton("Dalej →", "next", Modifier.weight(1f), true) { index = (index+1)%missions.size }
                    } else {
                        if (mission.officer != null) {
                            RideButton("Czekam", "wait", Modifier.weight(1f), true, ready) { pick("wait") }
                        } else if (mission.stop && !step.stopped) {
                            RideButton("STOP", "halt", Modifier.weight(1f), true, ready) {
                                view = 0
                                step = mission.halt(step)
                            }
                        } else {
                            others.forEach { other ->
                                val title = if (others.size == 1) "Czekam" else
                                    if (other.from == CompassDirection.NORTH) "Puszczam z przodu"
                                    else if (other.from == CompassDirection.WEST) "Puszczam z lewej" else "Puszczam z prawej"
                                RideButton(title, other.id, Modifier.weight(1f), true, ready) { pick(other.id) }
                            }
                        }
                        RideButton("Jadę", "go", Modifier.weight(1f), true, ready) { pick(mission.cyclist.id) }
                    }
                }
            }
        }
        Surface(color = BrandColors.Canvas, contentColor = BrandColors.Ink) {
            BoxWithConstraints(Modifier.fillMaxSize().clayCanvas().windowInsetsPadding(WindowInsets.safeDrawing).padding(6.dp)) {
                val width = maxWidth
                val height = maxHeight
                val wide = width > height && width >= 490.dp
                val header: @Composable () -> Unit = {
                    Row(Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = gap,
                        verticalAlignment = Alignment.CenterVertically) {
                        RideButton("← Start", "exit", Modifier.weight(1.35f), action = onExit)
                        RideButton("◀", "previousMission", Modifier.width(48.dp), enabled = !moving) {
                            index = (index + missions.size - 1) % missions.size
                        }
                        RideLabel("${index+1} / ${missions.size}", Modifier.weight(1f))
                        RideButton("▶", "nextMission", Modifier.width(48.dp), enabled = !moving) {
                            index = (index+1)%missions.size
                        }
                    }
                }
                if (wide && height < 330.dp) {
                    Row(Modifier.fillMaxSize(), horizontalArrangement = gap) {
                        Column(Modifier.weight(1f), verticalArrangement = gap) {
                            header()
                            scene(Modifier.fillMaxWidth().weight(1f))
                        }
                        controls(Modifier.width((width*.43f).coerceIn(230.dp, 380.dp)).fillMaxHeight())
                    }
                } else if (wide) {
                    Row(Modifier.fillMaxSize(), horizontalArrangement = gap) {
                        scene(Modifier.weight(1f).fillMaxHeight())
                        Column(Modifier.width((width*.39f).coerceIn(250.dp, 420.dp)), verticalArrangement = gap) {
                            header()
                            controls(Modifier.weight(1f))
                        }
                    }
                } else {
                    Column(Modifier.fillMaxSize(), verticalArrangement = gap) {
                        header()
                        scene(Modifier.fillMaxWidth().weight(1f))
                        controls(Modifier.fillMaxWidth().height((height*.36f).coerceIn(
                            if (done) 262.dp else 218.dp, 330.dp)))
                    }
                }
            }
        }
    }
}
