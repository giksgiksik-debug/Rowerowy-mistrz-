package pl.rowerowymistrz.app.ui.intersections

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import pl.rowerowymistrz.app.domain.education.CompassDirection
import pl.rowerowymistrz.app.domain.education.DiagramParticipant
import pl.rowerowymistrz.app.domain.education.DiagramSignal
import pl.rowerowymistrz.app.domain.education.DiagramSign
import pl.rowerowymistrz.app.domain.education.InteractiveMapAction
import pl.rowerowymistrz.app.domain.education.IntersectionDiagramSpec
import pl.rowerowymistrz.app.domain.education.IntersectionLayout
import pl.rowerowymistrz.app.domain.education.MapActionTargetKind
import pl.rowerowymistrz.app.domain.education.ParticipantKind
import pl.rowerowymistrz.app.domain.education.PriorityRoadPattern
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.education.RoadSignSvgAssets
import pl.rowerowymistrz.app.domain.education.TurnIntent
import pl.rowerowymistrz.app.ui.components.RoadSignSvg
import pl.rowerowymistrz.app.ui.theme.BrandColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val DioramaSkyTop = Color(0xFFD9EFFC)
private val DioramaSkyBottom = Color(0xFFEEF8FE)
private val ParkGrassTop = Color(0xFFA7DE86)
private val SidewalkTop = Color(0xFFE7EDF1)
private val CurbWallFront = Color(0xFFB9C6CE)
private val CurbWallSide = Color(0xFFA4B3BC)
private val AsphaltSurface = Color(0xFF424E52)
private val AsphaltCenterTint = Color(0xFF394347)
private val MarkingWhite = Color(0xFFF6FAF8)
private val PriorityGold = Color(0xFFFFC83D)
private val BikeLaneRed = Color(0xFFD9534F)
private val TreeTrunk = Color(0xFF7B5438)
private val TreeLeafLight = Color(0xFF5DC168)
private val TreeLeafDark = Color(0xFF3D9A4D)
private val CarTopBlue = Color(0xFF3E9CE0)
private val CarSideBlue = Color(0xFF2874AD)
private val CarRoofBlue = Color(0xFF6AB8F0)
private val CarGlass = Color(0xFFCBEBFF)
private val TramTopRed = Color(0xFFE5534B)
private val TramSideRed = Color(0xFFB5352E)
private val PedOrange = Color(0xFFF58D2D)
private val PedSkin = Color(0xFFFFDFC4)

private data class WorldPoint(val x: Float, val y: Float, val z: Float = 0f)

private data class WorldCurve(
    val start: Offset,
    val control: Offset,
    val end: Offset
)

/**
 * Close-up 2.5D isometric projector keeping SOUTH at bottom, NORTH at top, WEST on left, EAST on right.
 */
private class IsoProjector(
    private val centerX: Float,
    private val centerY: Float,
    private val scale: Float
) {
    private val cosYaw = 0.96126f // ~16 deg yaw
    private val sinYaw = 0.27564f
    private val pitchY = 0.64f
    private val heightScale = 0.88f

    fun project(wx: Float, wy: Float, wz: Float = 0f): Offset {
        val rx = wx * cosYaw - wy * sinYaw
        val ry = wx * sinYaw + wy * cosYaw
        return Offset(
            x = centerX + rx * scale,
            y = centerY + ry * scale * pitchY - wz * scale * heightScale
        )
    }

    fun project(pt: WorldPoint): Offset = project(pt.x, pt.y, pt.z)
}

/**
 * Full-bleed, zoomed-in interactive isometric intersection map where children act directly on vehicles,
 * the stop line, or their own cyclist/route arrow, and can tap signs to inspect their meanings.
 */
@Composable
internal fun InteractiveIntersectionMap(
    spec: IntersectionDiagramSpec,
    actions: List<InteractiveMapAction>,
    cyclistStoppedAtLine: Boolean,
    completed: Boolean,
    wrongAttemptTick: Int,
    lastWrongParticipantId: String?,
    enabled: Boolean,
    onActionSelected: (InteractiveMapAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var replayTrigger by remember(spec) { mutableIntStateOf(0) }
    var inspectedSignInfo by remember(spec) { mutableStateOf<String?>(null) }

    val phaseProgress = remember(spec) { Animatable(0f) }
    val stopProgress = remember(spec) { Animatable(0f) }
    val wrongNudge = remember(spec) { Animatable(0f) }
    var activePhaseIndex by remember(spec) { mutableIntStateOf(-1) }

    val pulseTransition = rememberInfiniteTransition(label = "hotspot_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    // Animate cyclist approaching and stopping at the white stop line
    LaunchedEffect(spec, cyclistStoppedAtLine, completed) {
        if (cyclistStoppedAtLine && !completed) {
            stopProgress.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
        } else if (!cyclistStoppedAtLine) {
            stopProgress.snapTo(0f)
        }
    }

    // Animate brief warning nudge + return when an unsafe move is tapped
    LaunchedEffect(wrongAttemptTick) {
        if (wrongAttemptTick > 0 && !completed) {
            wrongNudge.snapTo(0f)
            wrongNudge.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
            delay(180L)
            wrongNudge.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
    }

    val phases = spec.movementPhases
    LaunchedEffect(spec, completed, replayTrigger) {
        if (!completed || phases.isEmpty()) {
            activePhaseIndex = -1
            phaseProgress.snapTo(0f)
            return@LaunchedEffect
        }
        for (idx in phases.indices) {
            activePhaseIndex = idx
            phaseProgress.snapTo(0f)
            delay(180L)
            phaseProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
            )
            delay(220L)
        }
    }

    val activeIds = if (completed && activePhaseIndex in phases.indices) phases[activePhaseIndex] else emptySet()
    val completedIds = if (completed && activePhaseIndex > 0) phases.take(activePhaseIndex).flatten().toSet() else emptySet()

    val accessibilitySummary = buildString {
        append("Interaktywna mapa skrzyżowania. ")
        spec.signs.forEach { append("Znak ${it.code}. ") }
        spec.signals.forEach { append("Sygnalizator: ${it.stateLabelPl}. ") }
        spec.participants.forEach { append("${it.labelPl}: ${it.turn.labelPl}. ") }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.96f)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(DioramaSkyTop, DioramaSkyBottom)))
                .semantics { contentDescription = accessibilitySummary }
        ) {
            val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
            val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
            val iso = remember(widthPx, heightPx) {
                IsoProjector(
                    centerX = widthPx * 0.50f,
                    centerY = heightPx * 0.52f,
                    scale = minOf(widthPx, heightPx) * 0.50f
                )
            }

            val curves = remember(spec) {
                spec.participants.associate { p -> p.id to worldCurveFor(p, spec) }
            }

            val hasStopAction = actions.any { it.kind == MapActionTargetKind.STOP_LINE }
            val stopLineCenter = iso.project(0.135f, 0.35f, 0.01f)

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawIsometricCloseUpBase(iso, spec)
                drawPriorityHighlights(iso, spec)
                drawTramRails(iso, spec)
                drawCrossingsAndStopLines(
                    iso = iso,
                    spec = spec,
                    highlightStopLine = enabled && !completed && hasStopAction && !cyclistStoppedAtLine,
                    stopConfirmed = cyclistStoppedAtLine,
                    pulse = pulseScale
                )
                drawSceneryAndSignPosts(iso, spec)
                drawTrajectoriesAnd3DParticipants(
                    iso = iso,
                    spec = spec,
                    curves = curves,
                    completed = completed,
                    cyclistStoppedAtLine = cyclistStoppedAtLine,
                    stopT = stopProgress.value,
                    wrongNudgeT = wrongNudge.value,
                    lastWrongParticipantId = lastWrongParticipantId,
                    activeIds = activeIds,
                    completedIds = completedIds,
                    phaseT = phaseProgress.value,
                    showInteractivePulse = enabled && !completed,
                    pulseScale = pulseScale
                )
            }

            // Frameless SVG road signs mounted directly on top of their 3D poles (tap to inspect)
            spec.signs.forEach { sign ->
                val polePos = signPoleWorldPos(sign.approach)
                val poleTop = iso.project(polePos.x, polePos.y, 0.25f)
                val codes = sign.code.split(" + ").map { it.trim() }.filter { it.isNotEmpty() }
                val stackHeight = (codes.size * 38).dp

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (poleTop.x - 24.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 52.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                y = (poleTop.y - stackHeight.toPx() + 4.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 52.dp.toPx()).roundToInt().coerceAtLeast(4))
                            )
                        }
                        .size(width = 48.dp, height = stackHeight.coerceAtLeast(48.dp))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Sprawdź znak ${sign.code}"
                        ) {
                            inspectedSignInfo = describeSignCodes(codes)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        codes.forEach { singleCode ->
                            RoadSignSvg(
                                assetKey = RoadSignSvgAssets.pathFor(singleCode),
                                contentDescription = "Znak $singleCode na skrzyżowaniu",
                                plateColor = Color.Transparent,
                                contentPadding = 0.dp,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }
            }

            // Slender 3D traffic signal housing mounted directly on top of its pole (tap to inspect)
            spec.signals.forEach { signal ->
                val polePos = signPoleWorldPos(signal.approach)
                val poleTop = iso.project(polePos.x, polePos.y, 0.27f)
                SlenderTrafficLightOnPole(
                    signal = signal,
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (poleTop.x - 24.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 52.dp.toPx()).roundToInt().coerceAtLeast(4)),
                            y = (poleTop.y - 46.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 54.dp.toPx()).roundToInt().coerceAtLeast(4))
                        )
                    },
                    onClick = {
                        inspectedSignInfo = if (signal.hasGreenArrowRight) {
                            "S-2 (zielona strzałka): najpierw zatrzymaj się przed sygnalizatorem, ustąp pieszym i innym pojazdom, potem skręć w prawo."
                        } else {
                            "Sygnalizator S-1: ${signal.stateLabelPl}."
                        }
                    }
                )
            }

            // Interactive touch hotspots directly over map objects (minimum 52-60dp touch targets)
            if (enabled && !completed) {
                actions.forEach { action ->
                    when (action.kind) {
                        MapActionTargetKind.STOP_LINE -> {
                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = (stopLineCenter.x - 30.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 64.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                            y = (stopLineCenter.y - 26.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 56.dp.toPx()).roundToInt().coerceAtLeast(4))
                                        )
                                    }
                                    .size(width = 60.dp, height = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(
                                        enabled = !cyclistStoppedAtLine,
                                        role = Role.Button,
                                        onClickLabel = action.labelPl
                                    ) {
                                        onActionSelected(action)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = if (cyclistStoppedAtLine) BrandColors.Forest else BrandColors.ErrorInk,
                                    shape = RoundedCornerShape(8.dp),
                                    shadowElevation = 2.dp
                                ) {
                                    Text(
                                        text = if (cyclistStoppedAtLine) "STOP ✓" else "STOP",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        MapActionTargetKind.PARTICIPANT -> {
                            val participant = spec.participants.firstOrNull { it.id == action.targetParticipantId }
                            val curve = participant?.let { curves[it.id] }
                            if (curve != null) {
                                val screenPos = iso.project(curve.start.x, curve.start.y, 0.05f)
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                x = (screenPos.x - 30.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 64.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                                y = (screenPos.y - 30.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 64.dp.toPx()).roundToInt().coerceAtLeast(4))
                                            )
                                        }
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button, onClickLabel = action.labelPl) {
                                            onActionSelected(action)
                                        }
                                )
                            }
                        }
                        MapActionTargetKind.CYCLIST_GO -> {
                            val cyclist = spec.participants.firstOrNull { it.isUserCyclist }
                            val curve = cyclist?.let { curves[it.id] }
                            if (curve != null) {
                                val tPos = if (cyclistStoppedAtLine) 0.26f else 0f
                                val bikeWorld = evalWorldCurve(curve, tPos)
                                val bikeScreen = iso.project(bikeWorld.x, bikeWorld.y, 0.06f)
                                val arrowWorld = evalWorldCurve(curve, 0.72f)
                                val arrowScreen = iso.project(arrowWorld.x, arrowWorld.y, 0.02f)

                                listOf(bikeScreen, arrowScreen).forEach { pt ->
                                    Box(
                                        modifier = Modifier
                                            .offset {
                                                IntOffset(
                                                    x = (pt.x - 30.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 64.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                                    y = (pt.y - 30.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 64.dp.toPx()).roundToInt().coerceAtLeast(4))
                                                )
                                            }
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .clickable(role = Role.Button, onClickLabel = action.labelPl) {
                                                onActionSelected(action)
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Optional floating tooltip when child taps a road sign or signal
            if (inspectedSignInfo != null) {
                Surface(
                    color = BrandColors.Ink.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(10.dp)
                        .clickable { inspectedSignInfo = null }
                ) {
                    Text(
                        text = "${inspectedSignInfo!!}  ✕",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (completed && phases.isNotEmpty()) {
            val activeNames = spec.participants
                .filter { it.id in activeIds }
                .joinToString(", ") { it.labelPl }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = BrandColors.GreenTint,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (activeNames.isNotBlank()) {
                            "Krok ${activePhaseIndex + 1}/${phases.size}: jedzie $activeNames"
                        } else {
                            "Bezpieczny przejazd!"
                        },
                        color = BrandColors.ForestDark,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
                OutlinedButton(
                    onClick = { replayTrigger++ },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = "↺ Powtórz ruch",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Diagram card preserved for PracticeTestScreen (no changes to practice test behavior).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IntersectionDiagramCard(
    spec: IntersectionDiagramSpec,
    revealSolution: Boolean = false,
    modifier: Modifier = Modifier
) {
    var replayTrigger by remember(spec) { mutableIntStateOf(0) }
    val phaseProgress = remember(spec) { Animatable(0f) }
    var activePhaseIndex by remember(spec) { mutableIntStateOf(-1) }

    val phases = spec.movementPhases
    LaunchedEffect(spec, revealSolution, replayTrigger) {
        if (!revealSolution || phases.isEmpty()) {
            activePhaseIndex = -1
            phaseProgress.snapTo(0f)
            return@LaunchedEffect
        }
        for (idx in phases.indices) {
            activePhaseIndex = idx
            phaseProgress.snapTo(0f)
            delay(220L)
            phaseProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
            )
            delay(260L)
        }
    }

    val accessibilitySummary = buildString {
        append("Schemat skrzyżowania. ")
        spec.signs.forEach { append("Znak ${it.code}. ") }
        spec.signals.forEach { append("Sygnalizator: ${it.stateLabelPl}. ") }
        spec.participants.forEach { append("${it.labelPl}: ${it.turn.labelPl}. ") }
    }

    val activeIds = if (revealSolution && activePhaseIndex in phases.indices) phases[activePhaseIndex] else emptySet()
    val completedIds = if (revealSolution && activePhaseIndex > 0) phases.take(activePhaseIndex).flatten().toSet() else emptySet()

    Surface(
        color = BrandColors.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .aspectRatio(1.06f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(DioramaSkyTop, DioramaSkyBottom)))
                    .semantics { contentDescription = accessibilitySummary }
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
                val iso = remember(widthPx, heightPx) {
                    IsoProjector(
                        centerX = widthPx * 0.50f,
                        centerY = heightPx * 0.52f,
                        scale = minOf(widthPx, heightPx) * 0.48f
                    )
                }
                val curves = remember(spec) {
                    spec.participants.associate { p -> p.id to worldCurveFor(p, spec) }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIsometricCloseUpBase(iso, spec)
                    drawPriorityHighlights(iso, spec)
                    drawTramRails(iso, spec)
                    drawCrossingsAndStopLines(iso, spec, highlightStopLine = false, stopConfirmed = false, pulse = 1f)
                    drawSceneryAndSignPosts(iso, spec)
                    drawTrajectoriesAnd3DParticipants(
                        iso = iso,
                        spec = spec,
                        curves = curves,
                        completed = revealSolution,
                        cyclistStoppedAtLine = false,
                        stopT = 0f,
                        wrongNudgeT = 0f,
                        lastWrongParticipantId = null,
                        activeIds = activeIds,
                        completedIds = completedIds,
                        phaseT = phaseProgress.value,
                        showInteractivePulse = false,
                        pulseScale = 1f
                    )
                }

                spec.signs.forEach { sign ->
                    val polePos = signPoleWorldPos(sign.approach)
                    val poleTop = iso.project(polePos.x, polePos.y, 0.25f)
                    val codes = sign.code.split(" + ").map { it.trim() }.filter { it.isNotEmpty() }
                    val stackHeight = (codes.size * 32).dp
                    Column(
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (poleTop.x - 16.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 40.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                y = (poleTop.y - stackHeight.toPx() + 4.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 40.dp.toPx()).roundToInt().coerceAtLeast(4))
                            )
                        },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        codes.forEach { singleCode ->
                            RoadSignSvg(
                                assetKey = RoadSignSvgAssets.pathFor(singleCode),
                                contentDescription = "Znak $singleCode",
                                plateColor = Color.Transparent,
                                contentPadding = 0.dp,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                spec.signals.forEach { signal ->
                    val polePos = signPoleWorldPos(signal.approach)
                    val poleTop = iso.project(polePos.x, polePos.y, 0.27f)
                    SlenderTrafficLightOnPole(
                        signal = signal,
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (poleTop.x - 18.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 44.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                y = (poleTop.y - 42.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 48.dp.toPx()).roundToInt().coerceAtLeast(4))
                            )
                        }
                    )
                }
            }

            if (revealSolution && phases.isNotEmpty()) {
                val activeNames = spec.participants
                    .filter { it.id in activeIds }
                    .joinToString(", ") { it.labelPl }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = BrandColors.GreenTint,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (activeNames.isNotBlank()) "Krok ${activePhaseIndex + 1}/${phases.size}: jedzie $activeNames" else "Kolejność przejazdu",
                            color = BrandColors.ForestDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = { replayTrigger++ },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("↺ Powtórz ruch", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                spec.participants.forEach { participant ->
                    ParticipantLegendChip(
                        participant = participant,
                        isMovingNow = participant.id in activeIds
                    )
                }
            }
        }
    }
}

private fun describeSignCodes(codes: List<String>): String {
    return codes.joinToString(" • ") { code ->
        val sign = RoadSignLearningCatalog.signs.firstOrNull { it.code == code }
        if (sign != null) "$code (${sign.namePl})" else code
    }
}

private fun signPoleWorldPos(approach: CompassDirection): Offset {
    return when (approach) {
        CompassDirection.SOUTH -> Offset(0.40f, 0.44f)
        CompassDirection.WEST -> Offset(-0.46f, 0.40f)
        CompassDirection.NORTH -> Offset(-0.40f, -0.44f)
        CompassDirection.EAST -> Offset(0.46f, -0.40f)
    }
}

@Composable
private fun SlenderTrafficLightOnPole(
    signal: DiagramSignal,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val boxModifier = if (onClick != null) {
        modifier
            .size(width = 48.dp, height = 48.dp)
            .clickable(role = Role.Button, onClickLabel = "Sprawdź sygnalizator", onClick = onClick)
    } else {
        modifier
    }

    Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
        Surface(
            color = Color(0xFF1F2B28),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color(0xFF4B5E58)),
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SignalLamp(color = if (!signal.isGreen) Color(0xFFFF4D4F) else Color(0xFF4D2424))
                    SignalLamp(color = Color(0xFF4A3D1D))
                    SignalLamp(color = if (signal.isGreen) Color(0xFF2FD16B) else Color(0xFF1E402B))
                }
                if (signal.hasGreenArrowRight) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF142E1E))
                            .border(1.dp, Color(0xFF2FD16B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "→",
                            color = Color(0xFF39E67A),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clearAndSetSemantics {}
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SignalLamp(color: Color) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun ParticipantLegendChip(
    participant: DiagramParticipant,
    isMovingNow: Boolean
) {
    val dotColor = when {
        participant.isUserCyclist -> BrandColors.Sunflower
        participant.kind == ParticipantKind.CAR -> CarTopBlue
        participant.kind == ParticipantKind.TRAM -> TramTopRed
        participant.kind == ParticipantKind.PEDESTRIAN -> PedOrange
        else -> BrandColors.Forest
    }
    val bgColor = when {
        isMovingNow -> BrandColors.GreenTint
        participant.isUserCyclist -> BrandColors.YellowTint
        else -> BrandColors.SoftCardBg
    }
    val border = when {
        isMovingNow -> BrandColors.Forest
        participant.isUserCyclist -> BrandColors.Sunflower
        else -> BrandColors.CardBorder
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
                    .border(1.dp, BrandColors.Ink.copy(alpha = 0.25f), CircleShape)
            )
            Text(
                text = "${participant.labelPl} • ${participant.turn.labelPl}",
                color = BrandColors.Ink,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (participant.isUserCyclist || isMovingNow) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

private fun DrawScope.drawIsoQuad(
    iso: IsoProjector,
    p0: WorldPoint,
    p1: WorldPoint,
    p2: WorldPoint,
    p3: WorldPoint,
    color: Color
) {
    val a = iso.project(p0)
    val b = iso.project(p1)
    val c = iso.project(p2)
    val d = iso.project(p3)
    val path = Path().apply {
        moveTo(a.x, a.y)
        lineTo(b.x, b.y)
        lineTo(c.x, c.y)
        lineTo(d.x, d.y)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawIsoExtrudedBlock(
    iso: IsoProjector,
    minX: Float,
    maxX: Float,
    minY: Float,
    maxY: Float,
    baseZ: Float,
    topZ: Float,
    topColor: Color,
    southWallColor: Color,
    eastWallColor: Color
) {
    drawIsoQuad(
        iso,
        WorldPoint(minX, maxY, baseZ),
        WorldPoint(maxX, maxY, baseZ),
        WorldPoint(maxX, maxY, topZ),
        WorldPoint(minX, maxY, topZ),
        southWallColor
    )
    drawIsoQuad(
        iso,
        WorldPoint(maxX, minY, baseZ),
        WorldPoint(maxX, maxY, baseZ),
        WorldPoint(maxX, maxY, topZ),
        WorldPoint(maxX, minY, topZ),
        eastWallColor
    )
    drawIsoQuad(
        iso,
        WorldPoint(minX, minY, topZ),
        WorldPoint(maxX, minY, topZ),
        WorldPoint(maxX, maxY, topZ),
        WorldPoint(minX, maxY, topZ),
        topColor
    )
}

private fun DrawScope.drawIsometricCloseUpBase(iso: IsoProjector, spec: IntersectionDiagramSpec) {
    val roadHalf = 0.28f
    val curbPad = 0.08f
    val blockEdge = roadHalf + curbPad
    val worldSpan = 1.25f
    val curbHeight = 0.032f

    // Continuous asphalt street ground filling close-up viewport
    drawIsoQuad(
        iso,
        WorldPoint(-worldSpan, -worldSpan, 0f),
        WorldPoint(worldSpan, -worldSpan, 0f),
        WorldPoint(worldSpan, worldSpan, 0f),
        WorldPoint(-worldSpan, worldSpan, 0f),
        AsphaltSurface
    )

    drawIsoQuad(
        iso,
        WorldPoint(-roadHalf, -roadHalf, 0f),
        WorldPoint(roadHalf, -roadHalf, 0f),
        WorldPoint(roadHalf, roadHalf, 0f),
        WorldPoint(-roadHalf, roadHalf, 0f),
        AsphaltCenterTint
    )

    if (spec.layout == IntersectionLayout.T_JUNCTION) {
        drawIsoExtrudedBlock(
            iso, -worldSpan, worldSpan, -worldSpan, -roadHalf,
            baseZ = 0f, topZ = curbHeight,
            topColor = SidewalkTop, southWallColor = CurbWallFront, eastWallColor = CurbWallSide
        )
        drawIsoQuad(
            iso,
            WorldPoint(-worldSpan, -worldSpan, curbHeight + 0.002f),
            WorldPoint(worldSpan, -worldSpan, curbHeight + 0.002f),
            WorldPoint(worldSpan, -blockEdge, curbHeight + 0.002f),
            WorldPoint(-worldSpan, -blockEdge, curbHeight + 0.002f),
            ParkGrassTop
        )
    } else {
        drawParkCornerBlock(iso, -worldSpan, -roadHalf, -worldSpan, -roadHalf, -blockEdge, -blockEdge, isWest = true, isNorth = true, curbHeight = curbHeight)
        drawParkCornerBlock(iso, roadHalf, worldSpan, -worldSpan, -roadHalf, blockEdge, -blockEdge, isWest = false, isNorth = true, curbHeight = curbHeight)
    }
    drawParkCornerBlock(iso, -worldSpan, -roadHalf, roadHalf, worldSpan, -blockEdge, blockEdge, isWest = true, isNorth = false, curbHeight = curbHeight)
    drawParkCornerBlock(iso, roadHalf, worldSpan, roadHalf, worldSpan, blockEdge, blockEdge, isWest = false, isNorth = false, curbHeight = curbHeight)

    if (spec.layout == IntersectionLayout.ROUNDABOUT) {
        val outerR = 0.56f
        val innerR = 0.25f
        drawIsoDisc(iso, 0f, 0f, 0.001f, outerR, AsphaltCenterTint)
        drawIsoRingOutline(iso, 0f, 0f, 0.003f, (outerR + innerR) / 2f, MarkingWhite.copy(alpha = 0.6f), dashed = true)

        drawIsoExtrudedCylinder(
            iso = iso,
            cx = 0f,
            cy = 0f,
            baseZ = 0f,
            topZ = curbHeight + 0.01f,
            radius = innerR,
            topColor = SidewalkTop,
            wallColor = CurbWallFront
        )
        drawIsoDisc(iso, 0f, 0f, curbHeight + 0.012f, innerR * 0.80f, ParkGrassTop)
        drawIsoTree(iso, 0f, 0f, curbHeight + 0.014f, scale = 0.90f)
    }

    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
    val gap = if (spec.layout == IntersectionLayout.ROUNDABOUT) 0.58f else 0.36f
    drawIsoLine(iso, WorldPoint(-1.15f, 0f, 0.002f), WorldPoint(-gap, 0f, 0.002f), MarkingWhite, 3.2f, dash)
    drawIsoLine(iso, WorldPoint(gap, 0f, 0.002f), WorldPoint(1.15f, 0f, 0.002f), MarkingWhite, 3.2f, dash)
    if (spec.layout != IntersectionLayout.T_JUNCTION) {
        drawIsoLine(iso, WorldPoint(0f, -1.15f, 0.002f), WorldPoint(0f, -gap, 0.002f), MarkingWhite, 3.2f, dash)
    }
    drawIsoLine(iso, WorldPoint(0f, gap, 0.002f), WorldPoint(0f, 1.15f, 0.002f), MarkingWhite, 3.2f, dash)
}

private fun DrawScope.drawParkCornerBlock(
    iso: IsoProjector,
    minX: Float,
    maxX: Float,
    minY: Float,
    maxY: Float,
    grassEdgeX: Float,
    grassEdgeY: Float,
    isWest: Boolean,
    isNorth: Boolean,
    curbHeight: Float
) {
    drawIsoExtrudedBlock(
        iso = iso,
        minX = minX,
        maxX = maxX,
        minY = minY,
        maxY = maxY,
        baseZ = 0f,
        topZ = curbHeight,
        topColor = SidewalkTop,
        southWallColor = CurbWallFront,
        eastWallColor = CurbWallSide
    )
    val gMinX = if (isWest) minX else grassEdgeX
    val gMaxX = if (isWest) grassEdgeX else maxX
    val gMinY = if (isNorth) minY else grassEdgeY
    val gMaxY = if (isNorth) grassEdgeY else maxY
    drawIsoQuad(
        iso,
        WorldPoint(gMinX, gMinY, curbHeight + 0.002f),
        WorldPoint(gMaxX, gMinY, curbHeight + 0.002f),
        WorldPoint(gMaxX, gMaxY, curbHeight + 0.002f),
        WorldPoint(gMinX, gMaxY, curbHeight + 0.002f),
        ParkGrassTop
    )
}

private fun DrawScope.drawPriorityHighlights(iso: IsoProjector, spec: IntersectionDiagramSpec) {
    val edge = 0.255f
    when (spec.priorityPattern) {
        PriorityRoadPattern.HORIZONTAL_MAIN -> {
            drawIsoLine(iso, WorldPoint(-1.15f, -edge, 0.004f), WorldPoint(1.15f, -edge, 0.004f), PriorityGold, 5f)
            drawIsoLine(iso, WorldPoint(-1.15f, edge, 0.004f), WorldPoint(1.15f, edge, 0.004f), PriorityGold, 5f)
        }
        PriorityRoadPattern.VERTICAL_MAIN -> {
            drawIsoLine(iso, WorldPoint(-edge, -1.15f, 0.004f), WorldPoint(-edge, 1.15f, 0.004f), PriorityGold, 5f)
            drawIsoLine(iso, WorldPoint(edge, -1.15f, 0.004f), WorldPoint(edge, 1.15f, 0.004f), PriorityGold, 5f)
        }
        PriorityRoadPattern.BENT_SOUTH_TO_EAST -> {
            val outer = listOf(
                iso.project(-edge, 1.15f, 0.004f),
                iso.project(-edge, -edge, 0.004f),
                iso.project(1.15f, -edge, 0.004f)
            )
            val inner = listOf(
                iso.project(edge, 1.15f, 0.004f),
                iso.project(edge, edge, 0.004f),
                iso.project(1.15f, edge, 0.004f)
            )
            listOf(outer, inner).forEach { pts ->
                val path = Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    lineTo(pts[1].x, pts[1].y)
                    lineTo(pts[2].x, pts[2].y)
                }
                drawPath(path, PriorityGold, style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        PriorityRoadPattern.NONE_EQUAL,
        PriorityRoadPattern.ROUNDABOUT_CIRCULATING -> Unit
    }
}

private fun DrawScope.drawTramRails(iso: IsoProjector, spec: IntersectionDiagramSpec) {
    if (spec.participants.none { it.kind == ParticipantKind.TRAM }) return
    var y = -1.10f
    while (y <= 1.10f) {
        drawIsoLine(iso, WorldPoint(-0.06f, y, 0.002f), WorldPoint(0.06f, y, 0.002f), Color(0xFF5D666A), 3.2f)
        y += 0.11f
    }
    drawIsoLine(iso, WorldPoint(-0.04f, -1.15f, 0.004f), WorldPoint(-0.04f, 1.15f, 0.004f), Color(0xFFC2CDD1), 3f)
    drawIsoLine(iso, WorldPoint(0.04f, -1.15f, 0.004f), WorldPoint(0.04f, 1.15f, 0.004f), Color(0xFFC2CDD1), 3f)
}

private fun DrawScope.drawCrossingsAndStopLines(
    iso: IsoProjector,
    spec: IntersectionDiagramSpec,
    highlightStopLine: Boolean,
    stopConfirmed: Boolean,
    pulse: Float
) {
    val hasStopSouth = spec.signs.any { it.approach == CompassDirection.SOUTH && it.code.contains("B-20") } ||
        spec.signals.any { it.approach == CompassDirection.SOUTH }
    val hasYieldSouth = spec.signs.any { it.approach == CompassDirection.SOUTH && it.code.contains("A-7") }

    val stopY = 0.35f
    if (hasStopSouth) {
        val lineColor = when {
            stopConfirmed -> Color(0xFF39E67A)
            highlightStopLine -> PriorityGold
            else -> MarkingWhite
        }
        drawIsoLine(iso, WorldPoint(0.02f, stopY, 0.004f), WorldPoint(0.25f, stopY, 0.004f), lineColor, if (highlightStopLine) 7f else 5.5f)
        if (highlightStopLine) {
            val mid = iso.project(0.135f, stopY, 0.006f)
            drawCircle(PriorityGold.copy(alpha = 0.25f), radius = 26f * pulse, center = mid)
        }
    } else if (hasYieldSouth) {
        drawIsoLine(
            iso,
            WorldPoint(0.02f, stopY, 0.004f),
            WorldPoint(0.25f, stopY, 0.004f),
            MarkingWhite,
            4.5f,
            PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
        )
    }

    if (spec.hasPedestrianCrossingSouth) {
        val y0 = 0.38f
        val y1 = 0.54f
        val stripeCount = 5
        val span = 0.44f
        val step = span / (stripeCount * 2 - 1)
        val startX = -span / 2f
        for (i in 0 until stripeCount) {
            val sx = startX + i * step * 2f
            drawIsoQuad(
                iso,
                WorldPoint(sx, y0, 0.003f),
                WorldPoint(sx + step, y0, 0.003f),
                WorldPoint(sx + step, y1, 0.003f),
                WorldPoint(sx, y1, 0.003f),
                MarkingWhite
            )
        }
    }

    if (spec.hasBikeCrossingSouth) {
        drawIsoQuad(
            iso,
            WorldPoint(-0.26f, 0.56f, 0.002f),
            WorldPoint(0.26f, 0.56f, 0.002f),
            WorldPoint(0.26f, 0.68f, 0.002f),
            WorldPoint(-0.26f, 0.68f, 0.002f),
            BikeLaneRed.copy(alpha = 0.85f)
        )
    }
}

private fun DrawScope.drawSceneryAndSignPosts(iso: IsoProjector, spec: IntersectionDiagramSpec) {
    val curbZ = 0.034f
    val signedApproaches = (spec.signs.map { it.approach } + spec.signals.map { it.approach }).toSet()

    if (CompassDirection.NORTH !in signedApproaches) {
        drawIsoTree(iso, -0.62f, -0.58f, curbZ, scale = 1.05f)
    }
    if (CompassDirection.EAST !in signedApproaches) {
        drawIsoTree(iso, 0.62f, -0.56f, curbZ, scale = 1.0f)
    }
    if (CompassDirection.WEST !in signedApproaches) {
        drawIsoTree(iso, -0.62f, 0.58f, curbZ, scale = 1.0f)
    }
    if (CompassDirection.SOUTH !in signedApproaches) {
        drawIsoTree(iso, 0.62f, 0.58f, curbZ, scale = 0.95f)
    }

    signedApproaches.forEach { approach ->
        val pos = signPoleWorldPos(approach)
        val base = iso.project(pos.x, pos.y, curbZ)
        val top = iso.project(pos.x, pos.y, 0.25f)
        drawOval(
            color = Color.Black.copy(alpha = 0.20f),
            topLeft = Offset(base.x - 8f, base.y - 4f),
            size = Size(16f, 8f)
        )
        drawLine(Color(0xFF5D6D73), base, top, strokeWidth = 5.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawIsoTree(
    iso: IsoProjector,
    wx: Float,
    wy: Float,
    baseZ: Float,
    scale: Float
) {
    val shadowCenter = iso.project(wx + 0.03f, wy + 0.02f, baseZ)
    drawOval(
        color = Color.Black.copy(alpha = 0.14f),
        topLeft = Offset(shadowCenter.x - 18f * scale, shadowCenter.y - 9f * scale),
        size = Size(36f * scale, 18f * scale)
    )
    val trunkBottom = iso.project(wx, wy, baseZ)
    val trunkTop = iso.project(wx, wy, baseZ + 0.075f * scale)
    drawLine(TreeTrunk, trunkBottom, trunkTop, strokeWidth = 6.5f * scale, cap = StrokeCap.Round)

    val canopyLow = iso.project(wx, wy, baseZ + 0.115f * scale)
    val canopyHigh = iso.project(wx, wy, baseZ + 0.165f * scale)
    drawCircle(color = TreeLeafDark, radius = 17f * scale, center = canopyLow)
    drawCircle(color = TreeLeafLight, radius = 13.5f * scale, center = canopyHigh)
}

private fun DrawScope.drawTrajectoriesAnd3DParticipants(
    iso: IsoProjector,
    spec: IntersectionDiagramSpec,
    curves: Map<String, WorldCurve>,
    completed: Boolean,
    cyclistStoppedAtLine: Boolean,
    stopT: Float,
    wrongNudgeT: Float,
    lastWrongParticipantId: String?,
    activeIds: Set<String>,
    completedIds: Set<String>,
    phaseT: Float,
    showInteractivePulse: Boolean,
    pulseScale: Float
) {
    spec.participants.forEach { p ->
        val curve = curves.getValue(p.id)
        val isActive = p.id in activeIds
        val lineColor = when {
            p.isUserCyclist -> PriorityGold
            isActive -> Color(0xFF4BE88D)
            else -> Color.White.copy(alpha = 0.88f)
        }
        val path = Path()
        val steps = 20
        for (i in 0..steps) {
            val pt = evalWorldCurve(curve, i.toFloat() / steps)
            val screen = iso.project(pt.x, pt.y, 0.006f)
            if (i == 0) path.moveTo(screen.x, screen.y) else path.lineTo(screen.x, screen.y)
        }
        drawPath(
            path = path,
            color = lineColor.copy(alpha = if (isActive || p.isUserCyclist) 0.96f else 0.72f),
            style = Stroke(
                width = if (isActive || p.isUserCyclist) 5.5f else 4f,
                cap = StrokeCap.Round,
                pathEffect = if (p.isUserCyclist || isActive) null else PathEffect.dashPathEffect(floatArrayOf(11f, 9f), 0f)
            )
        )

        val endWorld = evalWorldCurve(curve, 1f)
        val preEndWorld = evalWorldCurve(curve, 0.93f)
        val tipScreen = iso.project(endWorld.x, endWorld.y, 0.007f)
        val prevScreen = iso.project(preEndWorld.x, preEndWorld.y, 0.007f)
        val screenAngle = (atan2((tipScreen.y - prevScreen.y).toDouble(), (tipScreen.x - prevScreen.x).toDouble()) * 180.0 / PI).toFloat()
        drawScreenArrowHead(tipScreen, screenAngle, lineColor)
    }

    val positioned = spec.participants.map { p ->
        val curve = curves.getValue(p.id)
        val baseStopOffset = if (p.isUserCyclist && cyclistStoppedAtLine) 0.26f * stopT else 0f
        val wrongBoost = if (!completed && wrongNudgeT > 0f && (p.id == lastWrongParticipantId || p.isUserCyclist)) {
            0.20f * wrongNudgeT
        } else {
            0f
        }
        val t = when {
            !completed -> (baseStopOffset + wrongBoost).coerceIn(0f, 0.95f)
            p.id in completedIds -> 1f
            p.id in activeIds -> (baseStopOffset + (1f - baseStopOffset) * phaseT).coerceIn(0f, 1f)
            else -> baseStopOffset
        }
        val pos = evalWorldCurve(curve, t)
        val heading = worldTangentAngle(curve, t)
        val depthScreenY = iso.project(pos.x, pos.y, 0f).y
        Triple(p, pos to heading, depthScreenY)
    }.sortedBy { it.third }

    positioned.forEach { (p, posHeading, _) ->
        val (worldPos, headingRad) = posHeading
        val isActive = completed && p.id in activeIds
        val isWrongFlash = !completed && wrongNudgeT > 0.1f && (p.id == lastWrongParticipantId || p.isUserCyclist)
        val groundCenter = iso.project(worldPos.x, worldPos.y, 0.005f)

        if (isWrongFlash) {
            drawOval(
                color = BrandColors.ErrorInk.copy(alpha = 0.42f),
                topLeft = Offset(groundCenter.x - 30f, groundCenter.y - 18f),
                size = Size(60f, 36f)
            )
        } else if (p.isUserCyclist || isActive || showInteractivePulse) {
            val haloColor = when {
                isActive -> Color(0xFF39E67A)
                p.isUserCyclist -> PriorityGold
                else -> Color.White
            }
            val rScale = if (showInteractivePulse) pulseScale else 1f
            drawOval(
                color = haloColor.copy(alpha = if (showInteractivePulse) 0.28f else 0.34f),
                topLeft = Offset(groundCenter.x - 26f * rScale, groundCenter.y - 15f * rScale),
                size = Size(52f * rScale, 30f * rScale)
            )
        }

        when (p.kind) {
            ParticipantKind.CYCLIST -> drawIsoCyclist(iso, worldPos.x, worldPos.y, headingRad, p.isUserCyclist)
            ParticipantKind.CAR -> drawIsoCar(iso, worldPos.x, worldPos.y, headingRad)
            ParticipantKind.TRAM -> drawIsoTram(iso, worldPos.x, worldPos.y, headingRad)
            ParticipantKind.PEDESTRIAN -> drawIsoPedestrian(iso, worldPos.x, worldPos.y)
        }
    }
}

private fun worldCurveFor(p: DiagramParticipant, spec: IntersectionDiagramSpec): WorldCurve {
    val lane = 0.145f
    if (p.kind == ParticipantKind.PEDESTRIAN) {
        return WorldCurve(
            start = Offset(0.24f, 0.46f),
            control = Offset(0f, 0.46f),
            end = Offset(-0.24f, 0.46f)
        )
    }
    if (p.kind == ParticipantKind.TRAM && p.from == CompassDirection.NORTH) {
        return WorldCurve(
            start = Offset(0f, -0.68f),
            control = Offset(0f, 0f),
            end = Offset(0f, 0.72f)
        )
    }
    if (spec.layout == IntersectionLayout.ROUNDABOUT) {
        val ringR = 0.405f
        return if (p.from == CompassDirection.WEST) {
            val sA = 165.0 * PI / 180.0
            val cA = 95.0 * PI / 180.0
            val eA = 25.0 * PI / 180.0
            WorldCurve(
                start = Offset((ringR * cos(sA)).toFloat(), (ringR * sin(sA)).toFloat()),
                control = Offset((ringR * 1.25f * cos(cA)).toFloat(), (ringR * 1.25f * sin(cA)).toFloat()),
                end = Offset((ringR * cos(eA)).toFloat(), (ringR * sin(eA)).toFloat())
            )
        } else {
            WorldCurve(
                start = Offset(lane * 0.85f, 0.72f),
                control = Offset(lane * 0.95f, ringR * 0.98f),
                end = Offset(ringR * 0.92f, lane * 0.25f)
            )
        }
    }

    return when (p.from) {
        CompassDirection.SOUTH -> {
            val s = Offset(lane, 0.68f)
            when (p.turn) {
                TurnIntent.STRAIGHT -> WorldCurve(s, Offset(lane, 0f), Offset(lane, -0.72f))
                TurnIntent.RIGHT -> WorldCurve(s, Offset(lane, lane), Offset(0.72f, lane))
                TurnIntent.LEFT -> WorldCurve(s, Offset(lane, -lane), Offset(-0.72f, -lane))
            }
        }
        CompassDirection.NORTH -> {
            val s = Offset(-lane, -0.68f)
            when (p.turn) {
                TurnIntent.STRAIGHT -> WorldCurve(s, Offset(-lane, 0f), Offset(-lane, 0.72f))
                TurnIntent.RIGHT -> WorldCurve(s, Offset(-lane, -lane), Offset(-0.72f, -lane))
                TurnIntent.LEFT -> WorldCurve(s, Offset(-lane, lane), Offset(0.72f, lane))
            }
        }
        CompassDirection.WEST -> {
            val s = Offset(-0.68f, lane)
            when (p.turn) {
                TurnIntent.STRAIGHT -> WorldCurve(s, Offset(0f, lane), Offset(0.72f, lane))
                TurnIntent.RIGHT -> WorldCurve(s, Offset(-lane, lane), Offset(-lane, 0.72f))
                TurnIntent.LEFT -> WorldCurve(s, Offset(lane, lane), Offset(lane, -0.72f))
            }
        }
        CompassDirection.EAST -> {
            val s = Offset(0.68f, -lane)
            when (p.turn) {
                TurnIntent.STRAIGHT -> WorldCurve(s, Offset(0f, -lane), Offset(-0.72f, -lane))
                TurnIntent.RIGHT -> WorldCurve(s, Offset(lane, -lane), Offset(lane, -0.72f))
                TurnIntent.LEFT -> WorldCurve(s, Offset(-lane, -lane), Offset(-lane, 0.72f))
            }
        }
    }
}

private fun evalWorldCurve(curve: WorldCurve, t: Float): Offset {
    val u = 1f - t
    return Offset(
        x = u * u * curve.start.x + 2f * u * t * curve.control.x + t * t * curve.end.x,
        y = u * u * curve.start.y + 2f * u * t * curve.control.y + t * t * curve.end.y
    )
}

private fun worldTangentAngle(curve: WorldCurve, t: Float): Float {
    val dx = 2f * (1f - t) * (curve.control.x - curve.start.x) + 2f * t * (curve.end.x - curve.control.x)
    val dy = 2f * (1f - t) * (curve.control.y - curve.start.y) + 2f * t * (curve.end.y - curve.control.y)
    return atan2(dy.toDouble(), dx.toDouble()).toFloat()
}

private fun DrawScope.drawScreenArrowHead(tip: Offset, angleDeg: Float, color: Color) {
    val rad = angleDeg * PI / 180.0
    val cosA = cos(rad).toFloat()
    val sinA = sin(rad).toFloat()
    fun pt(lx: Float, ly: Float) = Offset(tip.x + lx * cosA - ly * sinA, tip.y + lx * sinA + ly * cosA)
    val head = Path().apply {
        val p0 = pt(5f, 0f)
        val p1 = pt(-10f, -7f)
        val p2 = pt(-7f, 0f)
        val p3 = pt(-10f, 7f)
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(head, color = color)
}

private fun DrawScope.drawOrientedIsoBox(
    iso: IsoProjector,
    cx: Float,
    cy: Float,
    headingRad: Float,
    halfLen: Float,
    halfWid: Float,
    baseZ: Float,
    topZ: Float,
    topColor: Color,
    wallColorA: Color,
    wallColorB: Color
) {
    val ch = cos(headingRad)
    val sh = sin(headingRad)
    fun corner(fwd: Float, side: Float, z: Float): Offset {
        val wx = cx + fwd * ch - side * sh
        val wy = cy + fwd * sh + side * ch
        return iso.project(wx, wy, z)
    }

    val b0 = corner(-halfLen, -halfWid, baseZ)
    val b1 = corner(halfLen, -halfWid, baseZ)
    val b2 = corner(halfLen, halfWid, baseZ)
    val b3 = corner(-halfLen, halfWid, baseZ)

    val t0 = corner(-halfLen, -halfWid, topZ)
    val t1 = corner(halfLen, -halfWid, topZ)
    val t2 = corner(halfLen, halfWid, topZ)
    val t3 = corner(-halfLen, halfWid, topZ)

    data class Face(val pts: List<Offset>, val avgY: Float, val color: Color)
    val sideFaces = listOf(
        Face(listOf(b0, b1, t1, t0), (b0.y + b1.y) / 2f, wallColorA),
        Face(listOf(b1, b2, t2, t1), (b1.y + b2.y) / 2f, wallColorB),
        Face(listOf(b2, b3, t3, t2), (b2.y + b3.y) / 2f, wallColorA),
        Face(listOf(b3, b0, t0, t3), (b3.y + b0.y) / 2f, wallColorB)
    ).sortedBy { it.avgY }.takeLast(2)

    sideFaces.forEach { f ->
        val path = Path().apply {
            moveTo(f.pts[0].x, f.pts[0].y)
            lineTo(f.pts[1].x, f.pts[1].y)
            lineTo(f.pts[2].x, f.pts[2].y)
            lineTo(f.pts[3].x, f.pts[3].y)
            close()
        }
        drawPath(path, f.color)
    }

    val topPath = Path().apply {
        moveTo(t0.x, t0.y)
        lineTo(t1.x, t1.y)
        lineTo(t2.x, t2.y)
        lineTo(t3.x, t3.y)
        close()
    }
    drawPath(topPath, topColor)
}

private fun DrawScope.drawIsoCar(iso: IsoProjector, wx: Float, wy: Float, headingRad: Float) {
    val shadow = iso.project(wx, wy, 0.003f)
    drawOval(color = Color.Black.copy(alpha = 0.25f), topLeft = Offset(shadow.x - 22f, shadow.y - 12f), size = Size(44f, 24f))

    drawOrientedIsoBox(
        iso = iso, cx = wx, cy = wy, headingRad = headingRad,
        halfLen = 0.125f, halfWid = 0.072f, baseZ = 0.012f, topZ = 0.066f,
        topColor = CarTopBlue, wallColorA = CarSideBlue, wallColorB = Color(0xFF1F5D8C)
    )
    drawOrientedIsoBox(
        iso = iso, cx = wx - cos(headingRad) * 0.012f, cy = wy - sin(headingRad) * 0.012f, headingRad = headingRad,
        halfLen = 0.070f, halfWid = 0.058f, baseZ = 0.066f, topZ = 0.112f,
        topColor = CarRoofBlue, wallColorA = CarGlass, wallColorB = Color(0xFFA2D4F5)
    )
    val ch = cos(headingRad)
    val sh = sin(headingRad)
    val hl1 = iso.project(wx + 0.125f * ch - 0.042f * sh, wy + 0.125f * sh + 0.042f * ch, 0.042f)
    val hl2 = iso.project(wx + 0.125f * ch + 0.042f * sh, wy + 0.125f * sh - 0.042f * ch, 0.042f)
    drawCircle(PriorityGold, 3.2f, hl1)
    drawCircle(PriorityGold, 3.2f, hl2)
}

private fun DrawScope.drawIsoTram(iso: IsoProjector, wx: Float, wy: Float, headingRad: Float) {
    val shadow = iso.project(wx, wy, 0.003f)
    drawOval(color = Color.Black.copy(alpha = 0.25f), topLeft = Offset(shadow.x - 22f, shadow.y - 16f), size = Size(44f, 32f))

    drawOrientedIsoBox(
        iso = iso, cx = wx, cy = wy, headingRad = headingRad,
        halfLen = 0.185f, halfWid = 0.070f, baseZ = 0.014f, topZ = 0.120f,
        topColor = TramTopRed, wallColorA = TramSideRed, wallColorB = Color(0xFF912722)
    )
    drawOrientedIsoBox(
        iso = iso, cx = wx, cy = wy, headingRad = headingRad,
        halfLen = 0.125f, halfWid = 0.042f, baseZ = 0.120f, topZ = 0.138f,
        topColor = Color(0xFFFFEFEA), wallColorA = Color(0xFFE3C8C2), wallColorB = Color(0xFFCBB0AA)
    )
    val ch = cos(headingRad)
    val sh = sin(headingRad)
    val hl1 = iso.project(wx + 0.185f * ch - 0.042f * sh, wy + 0.185f * sh + 0.042f * ch, 0.048f)
    val hl2 = iso.project(wx + 0.185f * ch + 0.042f * sh, wy + 0.185f * sh - 0.042f * ch, 0.048f)
    drawCircle(PriorityGold, 3.5f, hl1)
    drawCircle(PriorityGold, 3.5f, hl2)
}

private fun DrawScope.drawIsoCyclist(
    iso: IsoProjector,
    wx: Float,
    wy: Float,
    headingRad: Float,
    isUser: Boolean
) {
    val shadow = iso.project(wx, wy, 0.003f)
    drawOval(color = Color.Black.copy(alpha = 0.22f), topLeft = Offset(shadow.x - 16f, shadow.y - 8f), size = Size(32f, 16f))

    val ch = cos(headingRad)
    val sh = sin(headingRad)
    val rearWheel = iso.project(wx - 0.060f * ch, wy - 0.060f * sh, 0.028f)
    val frontWheel = iso.project(wx + 0.060f * ch, wy + 0.060f * sh, 0.028f)
    val frameColor = if (isUser) PriorityGold else BrandColors.GreenTint

    drawCircle(Color(0xFF1A2220), 7.2f, rearWheel)
    drawCircle(Color.White, 7.2f, rearWheel, style = Stroke(1.8f))
    drawCircle(Color(0xFF1A2220), 7.2f, frontWheel)
    drawCircle(Color.White, 7.2f, frontWheel, style = Stroke(1.8f))

    val frameCenter = iso.project(wx, wy, 0.050f)
    val handleCenter = iso.project(wx + 0.048f * ch, wy + 0.048f * sh, 0.074f)
    drawLine(frameColor, rearWheel, frameCenter, strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(frameColor, frameCenter, handleCenter, strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(frameColor, handleCenter, frontWheel, strokeWidth = 4f, cap = StrokeCap.Round)

    val hL = iso.project(wx + 0.048f * ch - 0.045f * sh, wy + 0.048f * sh + 0.045f * ch, 0.078f)
    val hR = iso.project(wx + 0.048f * ch + 0.045f * sh, wy + 0.048f * sh - 0.045f * ch, 0.078f)
    drawLine(Color.White, hL, hR, strokeWidth = 3.5f, cap = StrokeCap.Round)

    val torso = iso.project(wx - 0.01f * ch, wy - 0.01f * sh, 0.086f)
    val head = iso.project(wx + 0.005f * ch, wy + 0.005f * sh, 0.130f)
    drawCircle(if (isUser) BrandColors.Forest else BrandColors.BlueAccent, 9f, torso)
    drawCircle(if (isUser) PriorityGold else Color.White, 7.5f, head)
    drawCircle(BrandColors.ForestDark, 7.5f, head, style = Stroke(2f))
}

private fun DrawScope.drawIsoPedestrian(iso: IsoProjector, wx: Float, wy: Float) {
    val shadow = iso.project(wx, wy, 0.003f)
    drawOval(color = Color.Black.copy(alpha = 0.22f), topLeft = Offset(shadow.x - 11f, shadow.y - 6f), size = Size(22f, 12f))

    val legs = iso.project(wx, wy, 0.028f)
    val torso = iso.project(wx, wy, 0.072f)
    val head = iso.project(wx, wy, 0.118f)
    drawLine(Color(0xFF284866), shadow, torso, strokeWidth = 6f, cap = StrokeCap.Round)
    drawCircle(PedOrange, 8.5f, torso)
    drawCircle(Color.White, 8.5f, torso, style = Stroke(1.8f))
    drawCircle(PedSkin, 6.2f, head)
    drawCircle(BrandColors.Ink, 6.2f, head, style = Stroke(1.4f))
    drawCircle(Color(0xFF284866), 3f, legs)
}

private fun DrawScope.drawIsoDisc(
    iso: IsoProjector,
    cx: Float,
    cy: Float,
    wz: Float,
    radius: Float,
    color: Color
) {
    val segments = 32
    val path = Path()
    for (i in 0 until segments) {
        val a = (2.0 * PI * i) / segments
        val pt = iso.project(cx + (radius * cos(a)).toFloat(), cy + (radius * sin(a)).toFloat(), wz)
        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
    }
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawIsoRingOutline(
    iso: IsoProjector,
    cx: Float,
    cy: Float,
    wz: Float,
    radius: Float,
    color: Color,
    dashed: Boolean
) {
    val segments = 32
    val path = Path()
    for (i in 0 until segments) {
        val a = (2.0 * PI * i) / segments
        val pt = iso.project(cx + (radius * cos(a)).toFloat(), cy + (radius * sin(a)).toFloat(), wz)
        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
    }
    path.close()
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = 3f,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f) else null
        )
    )
}

private fun DrawScope.drawIsoExtrudedCylinder(
    iso: IsoProjector,
    cx: Float,
    cy: Float,
    baseZ: Float,
    topZ: Float,
    radius: Float,
    topColor: Color,
    wallColor: Color
) {
    val halfSegs = 16
    val wallPath = Path()
    for (i in 0..halfSegs) {
        val a = (PI * i) / halfSegs
        val pt = iso.project(cx + (radius * cos(a)).toFloat(), cy + (radius * sin(a)).toFloat(), topZ)
        if (i == 0) wallPath.moveTo(pt.x, pt.y) else wallPath.lineTo(pt.x, pt.y)
    }
    for (i in halfSegs downTo 0) {
        val a = (PI * i) / halfSegs
        val pt = iso.project(cx + (radius * cos(a)).toFloat(), cy + (radius * sin(a)).toFloat(), baseZ)
        wallPath.lineTo(pt.x, pt.y)
    }
    wallPath.close()
    drawPath(wallPath, wallColor)
    drawIsoDisc(iso, cx, cy, topZ, radius, topColor)
}

private fun DrawScope.drawIsoLine(
    iso: IsoProjector,
    start: WorldPoint,
    end: WorldPoint,
    color: Color,
    strokeWidth: Float,
    pathEffect: PathEffect? = null
) {
    drawLine(
        color = color,
        start = iso.project(start),
        end = iso.project(end),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
        pathEffect = pathEffect
    )
}
