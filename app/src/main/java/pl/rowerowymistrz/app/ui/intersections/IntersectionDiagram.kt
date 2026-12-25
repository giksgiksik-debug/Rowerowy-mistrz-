package pl.rowerowymistrz.app.ui.intersections

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.graphics.drawscope.rotate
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
import pl.rowerowymistrz.app.domain.education.IntersectionDiagramSpec
import pl.rowerowymistrz.app.domain.education.IntersectionLayout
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

private val GrassColor = Color(0xFF96DC79)
private val GrassLight = Color(0xFFB5EC94)
private val GrassCornerDetail = Color(0xFF83CE68)
private val SidewalkColor = Color(0xFFF3EFE6)
private val SidewalkTile = Color(0xFFE3DDD0)
private val CurbColor = Color(0xFFC7C0B3)
private val AsphaltColor = Color(0xFF465259)
private val AsphaltCenter = Color(0xFF3E4950)
private val BikeLaneRed = Color(0xFFD9584C)
private val MarkingWhite = Color(0xFFFCFDFB)
private val PriorityGold = Color(0xFFFFC83D)
private val TreeLeaf = Color(0xFF56C261)
private val TreeLeafLight = Color(0xFF82DB79)
private val TreeLeafDark = Color(0xFF379647)
private val TramRail = Color(0xFF9BA9B2)
private val TramTie = Color(0xFF6B533E)
private val CarGlass = Color(0xFFC6ECFF)
private val CarHeadlight = Color(0xFFFFF5B8)
private val CarTaillight = Color(0xFFFF595E)
private val BikeJersey = Color(0xFF19955A)
private val BikeHelmet = Color(0xFFFFC83D)
private val PedSkin = Color(0xFFFFDFC4)
private val WaterBlue = Color(0xFF5AC2F2)
private val WaterDeep = Color(0xFF2E95D6)

private const val ROAD_HALF = 0.19f
private const val SIDEWALK_HALF = 0.235f
private const val LANE_OFFSET = 0.095f
private const val ROUNDABOUT_OUTER_R = 0.285f
private const val ROUNDABOUT_INNER_R = 0.135f

private data class NormCurve(
    val start: Offset,
    val control: Offset,
    val end: Offset
)

internal fun participantAccentColor(participant: DiagramParticipant): Color = when {
    participant.isUserCyclist -> BikeHelmet
    participant.kind == ParticipantKind.TRAM -> Color(0xFFD93F3C)
    participant.kind == ParticipantKind.PEDESTRIAN -> Color(0xFFF58D2D)
    participant.kind == ParticipantKind.CAR -> when (participant.from) {
        CompassDirection.EAST -> Color(0xFFE86F38)
        CompassDirection.WEST -> Color(0xFF2F86D6)
        CompassDirection.NORTH -> Color(0xFF1A9E8F)
        CompassDirection.SOUTH -> Color(0xFF7B61FF)
    }
    else -> BrandColors.Forest
}

/**
 * Clean 2D top-down interactive intersection map designed for turn-by-turn
 * right-of-way gameplay: tap STOP (when required), then tap participants in order (1., 2., 3.).
 */
private data class SignTooltipData(
    val codes: List<String>,
    val title: String,
    val tip: String
)

@Composable
internal fun InteractiveIntersectionMap(
    spec: IntersectionDiagramSpec,
    requiresStop: Boolean,
    stoppedAtLine: Boolean,
    clearedPhaseCount: Int,
    clearedOrderByParticipant: Map<String, Int>,
    completed: Boolean,
    wrongAttemptTick: Int,
    lastWrongParticipantId: String?,
    showHintOverlay: Boolean = false,
    externalReplayStepIndex: Int? = null,
    externalReplayTrigger: Int = 0,
    onStopTapped: () -> Unit,
    onParticipantTapped: (String) -> Unit,
    onSignInspected: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var replayTrigger by remember(spec) { mutableIntStateOf(0) }
    var inspectedTooltip by remember(spec) { mutableStateOf<SignTooltipData?>(null) }
    var inspectedKeys by remember(spec) { mutableStateOf<Set<String>>(emptySet()) }

    val phaseProgress = remember(spec) { Animatable(0f) }
    val stopProgress = remember(spec) { Animatable(0f) }
    val wrongShake = remember(spec) { Animatable(0f) }
    val nearMissAnim = remember(spec) { Animatable(0f) }
    val headLook = remember(spec) { Animatable(0f) }
    var activePhaseIndex by remember(spec) { mutableIntStateOf(-1) }
    var lastAnimatedClearedCount by remember(spec) { mutableIntStateOf(clearedPhaseCount) }
    var isSingleStepReplay by remember(spec) { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "map_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_value"
    )
    val blinker by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480),
            repeatMode = RepeatMode.Reverse
        ),
        label = "turn_blinker"
    )
    val sway by pulseTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "town_sway"
    )
    val dashPhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arrow_dash"
    )
    val blinkOn = blinker > 0.45f

    // Animate cyclist pulling up to the stop line and looking left-right!
    LaunchedEffect(spec, stoppedAtLine) {
        if (stoppedAtLine) {
            stopProgress.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
            headLook.snapTo(0f)
            headLook.animateTo(-36f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
            delay(120L)
            headLook.animateTo(36f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
            delay(120L)
            headLook.animateTo(0f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
        } else {
            stopProgress.snapTo(0f)
            headLook.snapTo(0f)
        }
    }

    // Playful near-miss brake lunge + bounce + shake when wrong participant is tapped
    LaunchedEffect(wrongAttemptTick) {
        if (wrongAttemptTick > 0) {
            nearMissAnim.snapTo(0f)
            wrongShake.snapTo(0f)
            nearMissAnim.animateTo(1f, tween(durationMillis = 190, easing = FastOutSlowInEasing))
            wrongShake.animateTo(1f, tween(durationMillis = 80))
            wrongShake.animateTo(-1f, tween(durationMillis = 80))
            wrongShake.animateTo(0.55f, tween(durationMillis = 70))
            wrongShake.animateTo(0f, tween(durationMillis = 70))
            delay(180L)
            nearMissAnim.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
    }

    // Animate just-cleared phase immediately as the learner selects each participant
    val phases = spec.movementPhases
    LaunchedEffect(spec, clearedPhaseCount) {
        if (clearedPhaseCount == 0) {
            lastAnimatedClearedCount = 0
            activePhaseIndex = -1
            isSingleStepReplay = false
            phaseProgress.snapTo(0f)
            return@LaunchedEffect
        }
        if (clearedPhaseCount > lastAnimatedClearedCount) {
            isSingleStepReplay = false
            val targetIdx = (clearedPhaseCount - 1).coerceIn(0, phases.lastIndex)
            activePhaseIndex = targetIdx
            phaseProgress.snapTo(0f)
            phaseProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing)
            )
            lastAnimatedClearedCount = clearedPhaseCount
        }
    }

    // Single-step replay when user taps a completed pill (1., 2., 3.)
    LaunchedEffect(spec, externalReplayTrigger) {
        val target = externalReplayStepIndex
        if (externalReplayTrigger == 0 || target == null || target !in phases.indices) return@LaunchedEffect
        isSingleStepReplay = true
        activePhaseIndex = target
        phaseProgress.snapTo(0f)
        delay(80L)
        phaseProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
        )
    }

    // Full sequential replay (1 -> 2 -> 3) when the user taps "Powtórz ruch"
    LaunchedEffect(spec, replayTrigger) {
        if (replayTrigger == 0 || phases.isEmpty()) return@LaunchedEffect
        isSingleStepReplay = false
        for (idx in phases.indices) {
            activePhaseIndex = idx
            phaseProgress.snapTo(0f)
            delay(140L)
            phaseProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing)
            )
            delay(180L)
        }
        lastAnimatedClearedCount = clearedPhaseCount
    }

    val pendingNewPhase = !isSingleStepReplay && replayTrigger == 0 && clearedPhaseCount > lastAnimatedClearedCount && phases.isNotEmpty()
    val effectiveActiveIndex = if (pendingNewPhase) {
        (clearedPhaseCount - 1).coerceIn(0, phases.lastIndex)
    } else {
        activePhaseIndex
    }
    val effectiveProgress = if (pendingNewPhase) 0f else phaseProgress.value

    val activeIds = when {
        (replayTrigger > 0 || isSingleStepReplay) && activePhaseIndex in phases.indices -> phases[activePhaseIndex]
        effectiveActiveIndex in phases.indices && effectiveProgress < 1f -> phases[effectiveActiveIndex]
        else -> emptySet()
    }
    val finishedIds = when {
        isSingleStepReplay && activePhaseIndex >= 0 -> phases.take(activePhaseIndex).flatten().toSet()
        replayTrigger > 0 && activePhaseIndex >= 0 -> phases.take(activePhaseIndex).flatten().toSet()
        else -> clearedOrderByParticipant.keys - activeIds
    }

    val accessibilitySummary = buildString {
        append("Schemat skrzyżowania z góry. ")
        spec.signs.forEach { append("Znak ${it.code}. ") }
        spec.signals.forEach { append("Sygnalizator: ${it.stateLabelPl}. ") }
        spec.participants.forEach { append("${it.labelPl}: ${it.turn.labelPl}. ") }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, Color(0xFFB5DFB1), RoundedCornerShape(24.dp))
                .background(GrassColor)
                .semantics { contentDescription = accessibilitySummary }
        ) {
            val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
            val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
            val curves = remember(spec) {
                spec.participants.associate { p -> p.id to curveFor(p, spec) }
            }
            val stopLineY = if (spec.hasPedestrianCrossingSouth) 0.785f else 0.705f

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawTopDownRoadsAndGrass(spec, sway)
                drawTopDownPriorityRibbon(
                    spec = spec,
                    pulseBoost = if (showHintOverlay) (0.75f + 0.25f * pulse) else 1f
                )
                drawTopDownTramRails(spec)
                drawTopDownMarkingsAndCrossings(
                    spec = spec,
                    stopLineY = stopLineY,
                    highlightStop = requiresStop && !stoppedAtLine && !completed,
                    stopDone = stoppedAtLine,
                    pulse = pulse
                )
                drawTopDownCornerDecor(spec, sway)

                // Interactive right-hand rule sightline hint
                if (showHintOverlay && !completed) {
                    drawRightHandHintOverlay(
                        spec = spec,
                        curves = curves,
                        clearedIds = clearedOrderByParticipant.keys
                    )
                }

                // Animated marching trajectory arrows underneath vehicles
                spec.participants.forEach { participant ->
                    val curve = curves[participant.id] ?: return@forEach
                    val isDone = participant.id in finishedIds
                    if (!isDone) {
                        drawTrajectoryArrow(
                            curve = curve,
                            color = participantAccentColor(participant),
                            emphasize = participant.isUserCyclist || participant.id in activeIds,
                            dashPhase = dashPhase
                        )
                    }
                }

                // Celebration burst + fading trail behind launching participant
                spec.participants.forEach { participant ->
                    val curve = curves[participant.id] ?: return@forEach
                    if (participant.id in activeIds && effectiveProgress > 0f && effectiveProgress < 1f) {
                        drawLaunchBurst(
                            curve = curve,
                            progress = effectiveProgress,
                            color = participantAccentColor(participant)
                        )
                    }
                }

                // Draw vehicles / cyclist / tram / pedestrian
                spec.participants.forEach { participant ->
                    val curve = curves[participant.id] ?: return@forEach
                    val isActive = participant.id in activeIds
                    val isDone = participant.id in finishedIds
                    val isWrongTarget = participant.id == lastWrongParticipantId && nearMissAnim.value > 0.01f
                    val isShaking = participant.id == lastWrongParticipantId && wrongShake.value != 0f
                    val waitingSelectable = !completed && (!requiresStop || stoppedAtLine) && participant.id !in clearedOrderByParticipant

                    if (!isDone) {
                        val baseT = when {
                            isActive -> effectiveProgress
                            participant.isUserCyclist && requiresStop -> stopProgress.value * 0.14f
                            else -> 0f
                        }
                        val t = if (isWrongTarget && !isActive) {
                            (baseT + nearMissAnim.value * 0.11f).coerceIn(0f, 0.95f)
                        } else {
                            baseT
                        }
                        val shakePx = if (isShaking) wrongShake.value * size.width * 0.016f else 0f
                        drawTopDownParticipant(
                            participant = participant,
                            curve = curve,
                            t = t,
                            shakeOffsetX = shakePx,
                            showSelectableRing = waitingSelectable && !isActive,
                            showWrongRing = isWrongTarget || isShaking,
                            pulse = pulse,
                            blinkOn = blinkOn,
                            sway = sway,
                            headLookDeg = if (participant.isUserCyclist) headLook.value else 0f,
                            isBraking = isWrongTarget,
                            nearMissAlpha = if (isWrongTarget) nearMissAnim.value else 0f
                        )
                    }
                }
            }

            // Road signs in clean corner grass spots (tap to inspect meaning)
            spec.signs.forEach { sign ->
                val anchor = signCornerPos(sign.approach)
                val codes = sign.code.split(" + ").map { it.trim() }.filter { it.isNotEmpty() }
                val signSize = 36.dp
                val boxHeight = (codes.size * 38).dp.coerceAtLeast(48.dp)
                val signKey = "sign:${sign.approach.name}:${sign.code}"
                val isInspected = signKey in inspectedKeys
                val borderColor = when {
                    isInspected -> BrandColors.Forest.copy(alpha = 0.55f)
                    showHintOverlay -> PriorityGold
                    else -> BrandColors.BlueAccent.copy(alpha = 0.55f + 0.35f * (pulse - 0.85f).coerceAtLeast(0f))
                }

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (anchor.x * widthPx - 24.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 52.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                y = (anchor.y * heightPx - boxHeight.toPx() / 2f).roundToInt().coerceIn(4, (heightPx - boxHeight.toPx() - 4.dp.toPx()).roundToInt().coerceAtLeast(4))
                            )
                        }
                        .size(width = 48.dp, height = boxHeight)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.94f))
                        .border(if (isInspected) 1.5.dp else 2.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClickLabel = "Sprawdź znak ${sign.code}") {
                            inspectedKeys = inspectedKeys + signKey
                            onSignInspected()
                            inspectedTooltip = buildSignTooltip(codes)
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
                                contentPadding = 1.dp,
                                modifier = Modifier.size(signSize)
                            )
                        }
                    }
                }
            }

            // Traffic lights in clean corner grass spots (tap to inspect state)
            spec.signals.forEach { signal ->
                val anchor = signCornerPos(signal.approach)
                val sigKey = "signal:${signal.approach.name}"
                TopDownTrafficLight(
                    signal = signal,
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (anchor.x * widthPx - 24.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 52.dp.toPx()).roundToInt().coerceAtLeast(4)),
                            y = (anchor.y * heightPx - 24.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 52.dp.toPx()).roundToInt().coerceAtLeast(4))
                        )
                    },
                    onClick = {
                        inspectedKeys = inspectedKeys + sigKey
                        onSignInspected()
                        inspectedTooltip = if (signal.hasGreenArrowRight) {
                            SignTooltipData(
                                codes = listOf("S-2"),
                                title = "Sygnalizator S-2 (zielona strzałka)",
                                tip = "Najpierw całkowicie zatrzymaj się przed linią, ustąp pieszym i innym pojazdom, potem skręć w prawo."
                            )
                        } else {
                            SignTooltipData(
                                codes = listOf("S-1"),
                                title = "Sygnalizator S-1",
                                tip = signal.stateLabelPl
                            )
                        }
                    }
                )
            }

            // STOP line interactive badge (locked green once confirmed)
            if (requiresStop) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (0.595f * widthPx - 30.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 64.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                y = (stopLineY * heightPx - 22.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 48.dp.toPx()).roundToInt().coerceAtLeast(4))
                            )
                        }
                        .size(width = 60.dp, height = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            enabled = !stoppedAtLine && !completed,
                            role = Role.Button,
                            onClickLabel = "Zatrzymaj się przed linią STOP",
                            onClick = onStopTapped
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = if (stoppedAtLine) BrandColors.Forest else BrandColors.ErrorInk,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, Color.White),
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = if (stoppedAtLine) "STOP ✓" else "STOP",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Interactive touch zones over participants + numbered badges once cleared (1 ✓, 2 ✓, 3 ✓)
            spec.participants.forEach { participant ->
                val curve = curves[participant.id] ?: return@forEach
                val clearedOrder = clearedOrderByParticipant[participant.id]
                val isClickable = !completed && clearedOrder == null && participant.id !in activeIds

                val badgePos = curve.start
                if (clearedOrder != null) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (badgePos.x * widthPx - 16.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 36.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                    y = (badgePos.y * heightPx - 16.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 36.dp.toPx()).roundToInt().coerceAtLeast(4))
                                )
                            }
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BrandColors.Forest)
                            .border(2.dp, Color.White, CircleShape)
                            .semantics { contentDescription = "${participant.labelPl}: przejeżdża jako $clearedOrder" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$clearedOrder",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else if (isClickable) {
                    val tapPos = if (participant.isUserCyclist && requiresStop && stoppedAtLine) {
                        evalNormCurve(curve, 0.14f)
                    } else {
                        curve.start
                    }
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (tapPos.x * widthPx - 28.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 60.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                    y = (tapPos.y * heightPx - 28.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 60.dp.toPx()).roundToInt().coerceAtLeast(4))
                                )
                            }
                            .size(56.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = "Wybierz: ${participant.labelPl}"
                            ) {
                                onParticipantTapped(participant.id)
                            }
                    )
                }
            }

            // Rich floating tooltip card when child taps a sign or signal
            if (inspectedTooltip != null) {
                val tipData = inspectedTooltip!!
                Surface(
                    color = BrandColors.White,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, BrandColors.BlueAccent),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .fillMaxWidth()
                        .clickable { inspectedTooltip = null }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val firstCode = tipData.codes.firstOrNull()
                        if (firstCode != null && RoadSignSvgAssets.pathFor(firstCode) != null) {
                            RoadSignSvg(
                                assetKey = RoadSignSvgAssets.pathFor(firstCode),
                                contentDescription = tipData.title,
                                plateColor = BrandColors.SignPlateBg,
                                contentPadding = 2.dp,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = tipData.title,
                                color = BrandColors.Ink,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = tipData.tip,
                                color = BrandColors.MutedInk,
                                style = MaterialTheme.typography.labelSmall,
                                lineHeight = 15.sp
                            )
                        }
                        Text(
                            text = "✕",
                            color = BrandColors.MutedInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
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
                        text = if (activeNames.isNotBlank() && (replayTrigger > 0 || isSingleStepReplay)) {
                            "Kolejność ${activePhaseIndex + 1}/${phases.size}: jedzie $activeNames"
                        } else {
                            "Dotknij kroku 1–${phases.size} lub odtwórz cały przejazd!"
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
 * Clean 2D top-down diagram card used inside PracticeTestScreen (preserves test flow).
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
            delay(180L)
            phaseProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing)
            )
            delay(200L)
        }
    }

    val activeIds = if (revealSolution && activePhaseIndex in phases.indices) phases[activePhaseIndex] else emptySet()
    val finishedIds = if (revealSolution && activePhaseIndex > 0) phases.take(activePhaseIndex).flatten().toSet() else emptySet()

    val accessibilitySummary = buildString {
        append("Schemat skrzyżowania. ")
        spec.signs.forEach { append("Znak ${it.code}. ") }
        spec.signals.forEach { append("Sygnalizator: ${it.stateLabelPl}. ") }
        spec.participants.forEach { append("${it.labelPl}: ${it.turn.labelPl}. ") }
    }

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
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, BrandColors.CardBorder, RoundedCornerShape(16.dp))
                    .background(GrassColor)
                    .semantics { contentDescription = accessibilitySummary }
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
                val curves = remember(spec) {
                    spec.participants.associate { p -> p.id to curveFor(p, spec) }
                }
                val stopLineY = if (spec.hasPedestrianCrossingSouth) 0.785f else 0.705f

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawTopDownRoadsAndGrass(spec)
                    drawTopDownPriorityRibbon(spec)
                    drawTopDownTramRails(spec)
                    drawTopDownMarkingsAndCrossings(spec, stopLineY, highlightStop = false, stopDone = false, pulse = 1f)
                    drawTopDownCornerDecor(spec)

                    spec.participants.forEach { participant ->
                        val curve = curves[participant.id] ?: return@forEach
                        if (participant.id !in finishedIds) {
                            drawTrajectoryArrow(
                                curve = curve,
                                color = participantAccentColor(participant),
                                emphasize = participant.isUserCyclist || participant.id in activeIds
                            )
                        }
                    }

                    spec.participants.forEach { participant ->
                        val curve = curves[participant.id] ?: return@forEach
                        if (participant.id !in finishedIds) {
                            val t = if (participant.id in activeIds) phaseProgress.value else 0f
                            drawTopDownParticipant(
                                participant = participant,
                                curve = curve,
                                t = t,
                                shakeOffsetX = 0f,
                                showSelectableRing = false,
                                showWrongRing = false,
                                pulse = 1f
                            )
                        }
                    }
                }

                spec.signs.forEach { sign ->
                    val anchor = signCornerPos(sign.approach)
                    val codes = sign.code.split(" + ").map { it.trim() }.filter { it.isNotEmpty() }
                    val boxHeight = (codes.size * 34).dp.coerceAtLeast(36.dp)
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (anchor.x * widthPx - 20.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 44.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                    y = (anchor.y * heightPx - boxHeight.toPx() / 2f).roundToInt().coerceIn(4, (heightPx - boxHeight.toPx() - 4.dp.toPx()).roundToInt().coerceAtLeast(4))
                                )
                            }
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.88f))
                            .border(1.dp, BrandColors.CardBorder, RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            codes.forEach { singleCode ->
                                RoadSignSvg(
                                    assetKey = RoadSignSvgAssets.pathFor(singleCode),
                                    contentDescription = "Znak $singleCode",
                                    plateColor = Color.Transparent,
                                    contentPadding = 0.dp,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }

                spec.signals.forEach { signal ->
                    val anchor = signCornerPos(signal.approach)
                    TopDownTrafficLight(
                        signal = signal,
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (anchor.x * widthPx - 22.dp.toPx()).roundToInt().coerceIn(4, (widthPx - 48.dp.toPx()).roundToInt().coerceAtLeast(4)),
                                y = (anchor.y * heightPx - 22.dp.toPx()).roundToInt().coerceIn(4, (heightPx - 48.dp.toPx()).roundToInt().coerceAtLeast(4))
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

private fun buildSignTooltip(codes: List<String>): SignTooltipData {
    val found = codes.mapNotNull { code ->
        RoadSignLearningCatalog.signs.firstOrNull { it.code == code }
    }
    val title = if (found.isNotEmpty()) {
        found.joinToString(" + ") { "${it.code} (${it.namePl})" }
    } else {
        codes.joinToString(" + ")
    }
    val tip = found.firstOrNull()?.cyclistActionPl
        ?: "Obserwuj znaki i dostosuj jazdę do sytuacji na skrzyżowaniu."
    return SignTooltipData(codes = codes, title = title, tip = tip)
}

private fun signCornerPos(approach: CompassDirection): Offset = when (approach) {
    CompassDirection.SOUTH -> Offset(0.81f, 0.81f)
    CompassDirection.WEST -> Offset(0.18f, 0.81f)
    CompassDirection.NORTH -> Offset(0.19f, 0.19f)
    CompassDirection.EAST -> Offset(0.82f, 0.19f)
}

@Composable
private fun TopDownTrafficLight(
    signal: DiagramSignal,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val boxModifier = if (onClick != null) {
        modifier
            .size(48.dp)
            .clickable(role = Role.Button, onClickLabel = "Sprawdź sygnalizator", onClick = onClick)
    } else {
        modifier.size(44.dp)
    }

    Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
        Surface(
            color = Color(0xFF1F2B28),
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(1.5.dp, Color(0xFF536660)),
            shadowElevation = 3.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SignalLamp(if (!signal.isGreen) Color(0xFFFF4D4F) else Color(0xFF4D2424))
                    SignalLamp(Color(0xFF4A3D1D))
                    SignalLamp(if (signal.isGreen) Color(0xFF2FD16B) else Color(0xFF1E402B))
                }
                if (signal.hasGreenArrowRight) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF142E1E))
                            .border(1.dp, Color(0xFF2FD16B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "→",
                            color = Color(0xFF39E67A),
                            fontSize = 9.sp,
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
            .size(9.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun ParticipantLegendChip(
    participant: DiagramParticipant,
    isMovingNow: Boolean
) {
    val dotColor = participantAccentColor(participant)
    Surface(
        color = when {
            isMovingNow -> BrandColors.GreenTint
            participant.isUserCyclist -> BrandColors.YellowTint
            else -> BrandColors.SoftCardBg
        },
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            1.dp,
            when {
                isMovingNow -> BrandColors.Forest
                participant.isUserCyclist -> BrandColors.Sunflower
                else -> BrandColors.CardBorder
            }
        )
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

private fun DrawScope.drawTopDownRoadsAndGrass(
    spec: IntersectionDiagramSpec,
    sway: Float = 0f
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val rHalf = w * ROAD_HALF
    val sHalf = w * SIDEWALK_HALF
    val hasNorth = spec.layout != IntersectionLayout.T_JUNCTION

    // Sunlit lawn gradient
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(GrassLight, GrassColor, GrassCornerDetail),
            start = Offset.Zero,
            end = Offset(w, h)
        ),
        size = Size(w, h)
    )
    // Subtle diagonal mowed-lawn stripes
    val stripeW = w * 0.09f
    var sx = -h
    while (sx < w + h) {
        val stripe = Path().apply {
            moveTo(sx, 0f)
            lineTo(sx + stripeW * 0.5f, 0f)
            lineTo(sx + stripeW * 0.5f - h * 0.45f, h)
            lineTo(sx - h * 0.45f, h)
            close()
        }
        drawPath(stripe, Color.White.copy(alpha = 0.07f))
        sx += stripeW * 1.45f
    }

    // Cozy warm sidewalks with curb border
    drawRect(CurbColor, Offset(0f, cy - sHalf - 2f), Size(w, sHalf * 2f + 4f))
    val vTop = if (hasNorth) 0f else cy - sHalf - 2f
    drawRect(CurbColor, Offset(cx - sHalf - 2f, vTop), Size(sHalf * 2f + 4f, h - vTop))

    drawRect(SidewalkColor, Offset(0f, cy - sHalf), Size(w, sHalf * 2f))
    val vInnerTop = if (hasNorth) 0f else cy - sHalf
    drawRect(SidewalkColor, Offset(cx - sHalf, vInnerTop), Size(sHalf * 2f, h - vInnerTop))

    // Subtle sidewalk paving stone joints
    val tileStep = w * 0.055f
    var tx = tileStep
    while (tx < w) {
        drawLine(SidewalkTile, Offset(tx, cy - sHalf), Offset(tx, cy + sHalf), strokeWidth = 1.2f)
        tx += tileStep
    }
    var ty = vInnerTop + tileStep
    while (ty < h) {
        drawLine(SidewalkTile, Offset(cx - sHalf, ty), Offset(cx + sHalf, ty), strokeWidth = 1.2f)
        ty += tileStep
    }

    if (spec.layout == IntersectionLayout.ROUNDABOUT) {
        drawCircle(CurbColor, radius = w * (ROUNDABOUT_OUTER_R + 0.042f), center = Offset(cx, cy))
        drawCircle(SidewalkColor, radius = w * (ROUNDABOUT_OUTER_R + 0.036f), center = Offset(cx, cy))
    }

    // Soft curb shadows next to asphalt
    drawRect(Color.Black.copy(alpha = 0.14f), Offset(0f, cy - rHalf - 3.5f), Size(w, rHalf * 2f + 7f))
    val roadVTop = if (hasNorth) 0f else cy - rHalf - 3.5f
    drawRect(Color.Black.copy(alpha = 0.14f), Offset(cx - rHalf - 3.5f, roadVTop), Size(rHalf * 2f + 7f, h - roadVTop))

    // Asphalt
    drawRect(AsphaltColor, Offset(0f, cy - rHalf), Size(w, rHalf * 2f))
    val asphaltVTop = if (hasNorth) 0f else cy - rHalf
    drawRect(AsphaltColor, Offset(cx - rHalf, asphaltVTop), Size(rHalf * 2f, h - asphaltVTop))

    if (spec.layout == IntersectionLayout.ROUNDABOUT) {
        drawCircle(CurbColor, radius = w * ROUNDABOUT_OUTER_R + 3f, center = Offset(cx, cy))
        drawCircle(AsphaltCenter, radius = w * ROUNDABOUT_OUTER_R, center = Offset(cx, cy))
        // Charming town fountain + flower garden inside roundabout
        drawCircle(SidewalkColor, radius = w * (ROUNDABOUT_INNER_R + 0.020f), center = Offset(cx, cy))
        drawCircle(CurbColor, radius = w * (ROUNDABOUT_INNER_R + 0.009f), center = Offset(cx, cy))
        drawCircle(GrassColor, radius = w * ROUNDABOUT_INNER_R, center = Offset(cx, cy))
        drawCircle(GrassLight, radius = w * (ROUNDABOUT_INNER_R * 0.80f), center = Offset(cx, cy))

        // Flower ring around fountain
        val flowerColors = listOf(Color(0xFFFF7AA2), Color(0xFFFFD166), Color(0xFFFFFFFF), Color(0xFFFF9F68))
        val ringR = w * (ROUNDABOUT_INNER_R * 0.78f)
        for (i in 0 until 8) {
            val ang = i * (PI / 4.0)
            val fx = cx + (ringR * cos(ang)).toFloat()
            val fy = cy + (ringR * sin(ang)).toFloat()
            drawCircle(flowerColors[i % flowerColors.size], radius = w * 0.013f, center = Offset(fx, fy))
            drawCircle(PriorityGold, radius = w * 0.005f, center = Offset(fx, fy))
        }
        // Fountain basin & gently rippling water
        drawCircle(CurbColor, radius = w * 0.068f, center = Offset(cx, cy))
        drawCircle(WaterDeep, radius = w * 0.058f, center = Offset(cx, cy))
        drawCircle(WaterBlue, radius = w * 0.048f, center = Offset(cx - w * 0.004f, cy - w * 0.004f))
        val rippleR = w * (0.022f + 0.012f * ((sway + 1f) * 0.5f))
        drawCircle(Color.White.copy(alpha = 0.55f), radius = rippleR, center = Offset(cx, cy), style = Stroke(width = w * 0.005f))
        drawCircle(Color.White, radius = w * 0.012f, center = Offset(cx, cy))

        drawRoundaboutDirectionArrows(cx, cy, w * ((ROUNDABOUT_OUTER_R + ROUNDABOUT_INNER_R) * 0.5f))
    } else {
        drawRect(AsphaltCenter, Offset(cx - rHalf, cy - rHalf), Size(rHalf * 2f, rHalf * 2f))
    }
}

private fun DrawScope.drawRoundaboutDirectionArrows(cx: Float, cy: Float, r: Float) {
    val angles = listOf(35.0, 155.0, 275.0)
    val arcStroke = Stroke(width = size.width * 0.010f, cap = StrokeCap.Round)
    for (deg in angles) {
        val sweepDeg = 42.0
        drawArc(
            color = MarkingWhite.copy(alpha = 0.65f),
            startAngle = deg.toFloat(),
            sweepAngle = -sweepDeg.toFloat(),
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2f, r * 2f),
            style = arcStroke
        )
        // Arrowhead pointing counterclockwise (decreasing angle)
        val tipRad = (deg - sweepDeg) * PI / 180.0
        val tipX = cx + (r * cos(tipRad)).toFloat()
        val tipY = cy + (r * sin(tipRad)).toFloat()
        val tangentAngle = tipRad - PI / 2.0
        val headLen = size.width * 0.025f
        val p1 = Offset(
            tipX - (headLen * cos(tangentAngle - 0.55)).toFloat(),
            tipY - (headLen * sin(tangentAngle - 0.55)).toFloat()
        )
        val p2 = Offset(
            tipX - (headLen * cos(tangentAngle + 0.55)).toFloat(),
            tipY - (headLen * sin(tangentAngle + 0.55)).toFloat()
        )
        val path = Path().apply {
            moveTo(tipX, tipY)
            lineTo(p1.x, p1.y)
            moveTo(tipX, tipY)
            lineTo(p2.x, p2.y)
        }
        drawPath(path, MarkingWhite.copy(alpha = 0.72f), style = Stroke(width = size.width * 0.010f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawTopDownPriorityRibbon(
    spec: IntersectionDiagramSpec,
    pulseBoost: Float = 1f
) {
    val w = size.width
    val h = size.height
    val ribbonWidth = w * 0.018f * pulseBoost
    val gold = PriorityGold.copy(alpha = (0.85f * pulseBoost).coerceIn(0f, 1f))
    when (spec.priorityPattern) {
        PriorityRoadPattern.HORIZONTAL_MAIN -> {
            drawLine(gold, Offset(0f, h * (0.5f - ROAD_HALF + 0.01f)), Offset(w, h * (0.5f - ROAD_HALF + 0.01f)), ribbonWidth)
            drawLine(gold, Offset(0f, h * (0.5f + ROAD_HALF - 0.01f)), Offset(w, h * (0.5f + ROAD_HALF - 0.01f)), ribbonWidth)
        }
        PriorityRoadPattern.VERTICAL_MAIN -> {
            drawLine(gold, Offset(w * (0.5f - ROAD_HALF + 0.01f), 0f), Offset(w * (0.5f - ROAD_HALF + 0.01f), h), ribbonWidth)
            drawLine(gold, Offset(w * (0.5f + ROAD_HALF - 0.01f), 0f), Offset(w * (0.5f + ROAD_HALF - 0.01f), h), ribbonWidth)
        }
        PriorityRoadPattern.BENT_SOUTH_TO_EAST -> {
            val bend = Path().apply {
                moveTo(w * 0.5f, h)
                lineTo(w * 0.5f, h * 0.56f)
                quadraticTo(w * 0.5f, h * 0.5f, w * 0.56f, h * 0.5f)
                lineTo(w, h * 0.5f)
            }
            drawPath(
                bend,
                color = PriorityGold.copy(alpha = (0.30f * pulseBoost).coerceIn(0f, 0.5f)),
                style = Stroke(width = w * (ROAD_HALF * 1.9f), cap = StrokeCap.Butt, join = StrokeJoin.Round)
            )
            drawPath(
                bend,
                color = gold,
                style = Stroke(width = w * 0.028f * pulseBoost, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        PriorityRoadPattern.ROUNDABOUT_CIRCULATING -> {
            drawCircle(
                color = gold.copy(alpha = (0.55f * pulseBoost).coerceIn(0f, 0.95f)),
                radius = w * (ROUNDABOUT_OUTER_R - 0.014f),
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = ribbonWidth)
            )
        }
        PriorityRoadPattern.NONE_EQUAL -> Unit
    }
}

/**
 * Draws visual right-hand sightline arcs for waiting vehicles when the learner enables the hint:
 * bright emerald if their right approach is clear, amber if another vehicle is still on their right.
 */
private fun DrawScope.drawRightHandHintOverlay(
    spec: IntersectionDiagramSpec,
    curves: Map<String, NormCurve>,
    clearedIds: Set<String>
) {
    if (spec.priorityPattern != PriorityRoadPattern.NONE_EQUAL &&
        spec.priorityPattern != PriorityRoadPattern.BENT_SOUTH_TO_EAST
    ) {
        return
    }
    val w = size.width
    val h = size.height
    val waiting = spec.participants.filter { it.id !in clearedIds && it.kind != ParticipantKind.PEDESTRIAN }
    val waitingByApproach = waiting.groupBy { it.from }

    waiting.forEach { participant ->
        val rightApproach = when (participant.from) {
            CompassDirection.SOUTH -> CompassDirection.EAST
            CompassDirection.EAST -> CompassDirection.NORTH
            CompassDirection.NORTH -> CompassDirection.WEST
            CompassDirection.WEST -> CompassDirection.SOUTH
        }
        val start = curves[participant.id]?.start ?: return@forEach
        val rightAnchor = when (rightApproach) {
            CompassDirection.SOUTH -> Offset(0.56f, 0.80f)
            CompassDirection.EAST -> Offset(0.80f, 0.44f)
            CompassDirection.NORTH -> Offset(0.44f, 0.20f)
            CompassDirection.WEST -> Offset(0.20f, 0.56f)
        }
        val blocked = waitingByApproach[rightApproach].orEmpty().isNotEmpty()
        val lineColor = if (blocked) Color(0xFFFFA726) else Color(0xFF2FE06E)
        val p0 = Offset(start.x * w, start.y * h)
        val p1 = Offset(rightAnchor.x * w, rightAnchor.y * h)
        val ctrl = Offset(w * 0.5f, h * 0.5f)
        val arc = Path().apply {
            moveTo(p0.x, p0.y)
            quadraticTo(ctrl.x, ctrl.y, p1.x, p1.y)
        }
        drawPath(
            arc,
            color = lineColor.copy(alpha = 0.88f),
            style = Stroke(
                width = w * 0.015f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.025f, w * 0.018f), 0f)
            )
        )
        drawCircle(lineColor, radius = w * 0.024f, center = p1)
        drawCircle(Color.White, radius = w * 0.010f, center = p1)
    }
}

private fun DrawScope.drawLaunchBurst(
    curve: NormCurve,
    progress: Float,
    color: Color
) {
    val w = size.width
    val h = size.height
    // Fading motion trail behind the moving vehicle
    val trail = Path().apply {
        val tailStart = (progress - 0.28f).coerceAtLeast(0f)
        val sPt = evalNormCurve(curve, tailStart)
        moveTo(sPt.x * w, sPt.y * h)
        var step = tailStart + 0.04f
        while (step <= progress) {
            val pt = evalNormCurve(curve, step)
            lineTo(pt.x * w, pt.y * h)
            step += 0.04f
        }
        val endPt = evalNormCurve(curve, progress)
        lineTo(endPt.x * w, endPt.y * h)
    }
    drawPath(
        trail,
        color = color.copy(alpha = 0.42f * (1f - progress * 0.5f)),
        style = Stroke(width = w * 0.036f, cap = StrokeCap.Round)
    )

    // Expanding celebration ring & sparkle dots at start position
    if (progress < 0.72f) {
        val localT = (progress / 0.72f).coerceIn(0f, 1f)
        val origin = Offset(curve.start.x * w, curve.start.y * h)
        val alpha = 1f - localT
        drawCircle(
            color = Color(0xFF2FE06E).copy(alpha = alpha * 0.75f),
            radius = w * (0.045f + 0.095f * localT),
            center = origin,
            style = Stroke(width = w * 0.012f * alpha.coerceAtLeast(0.15f))
        )
        for (i in 0 until 6) {
            val angle = i * (PI / 3.0) + localT * 0.4
            val dist = w * (0.055f + 0.085f * localT)
            val pt = Offset(origin.x + (dist * cos(angle)).toFloat(), origin.y + (dist * sin(angle)).toFloat())
            val dotColor = if (i % 2 == 0) PriorityGold else Color(0xFF39E67A)
            drawCircle(dotColor.copy(alpha = alpha), radius = w * 0.016f * (1f - localT * 0.4f), center = pt)
        }
    }
}

private fun DrawScope.drawTopDownTramRails(spec: IntersectionDiagramSpec) {
    val hasTram = spec.participants.any { it.kind == ParticipantKind.TRAM }
    if (!hasTram) return
    val w = size.width
    val h = size.height
    val cx = w * 0.405f
    val tieStep = h * 0.038f
    var y = 0f
    while (y <= h) {
        drawLine(TramTie, Offset(cx - w * 0.048f, y), Offset(cx + w * 0.048f, y), strokeWidth = h * 0.008f)
        y += tieStep
    }
    drawLine(TramRail, Offset(cx - w * 0.034f, 0f), Offset(cx - w * 0.034f, h), strokeWidth = w * 0.009f)
    drawLine(TramRail, Offset(cx + w * 0.034f, 0f), Offset(cx + w * 0.034f, h), strokeWidth = w * 0.009f)
}

private fun DrawScope.drawTopDownMarkingsAndCrossings(
    spec: IntersectionDiagramSpec,
    stopLineY: Float,
    highlightStop: Boolean,
    stopDone: Boolean,
    pulse: Float
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val rHalf = w * ROAD_HALF
    val dash = PathEffect.dashPathEffect(floatArrayOf(w * 0.035f, w * 0.03f), 0f)
    val lineStroke = w * 0.008f
    val hasNorth = spec.layout != IntersectionLayout.T_JUNCTION

    if (spec.layout != IntersectionLayout.ROUNDABOUT) {
        drawLine(MarkingWhite.copy(alpha = 0.80f), Offset(0f, cy), Offset(cx - rHalf - w * 0.015f, cy), lineStroke, pathEffect = dash)
        drawLine(MarkingWhite.copy(alpha = 0.80f), Offset(cx + rHalf + w * 0.015f, cy), Offset(w, cy), lineStroke, pathEffect = dash)
        drawLine(MarkingWhite.copy(alpha = 0.80f), Offset(cx, cy + rHalf + h * 0.015f), Offset(cx, h), lineStroke, pathEffect = dash)
        if (hasNorth) {
            drawLine(MarkingWhite.copy(alpha = 0.80f), Offset(cx, 0f), Offset(cx, cy - rHalf - h * 0.015f), lineStroke, pathEffect = dash)
        }
    }

    // Polish red bicycle crossing strip (P-11)
    if (spec.hasBikeCrossingSouth) {
        val bikeTop = h * 0.635f
        val bikeH = h * 0.048f
        drawRect(
            color = BikeLaneRed.copy(alpha = 0.90f),
            topLeft = Offset(cx - rHalf, bikeTop),
            size = Size(rHalf * 2f, bikeH)
        )
        val sqStep = w * 0.034f
        var bx = cx - rHalf + sqStep * 0.35f
        while (bx < cx + rHalf - sqStep * 0.35f) {
            drawRect(MarkingWhite, Offset(bx, bikeTop + 2f), Size(sqStep * 0.55f, 3.5f))
            drawRect(MarkingWhite, Offset(bx, bikeTop + bikeH - 5.5f), Size(sqStep * 0.55f, 3.5f))
            bx += sqStep
        }
    }

    // Zebra crossing on South approach (P-10)
    if (spec.hasPedestrianCrossingSouth) {
        val zebraTop = h * 0.695f
        val zebraH = h * 0.072f
        val stripes = 7
        val totalW = rHalf * 1.92f
        val startX = cx - totalW / 2f
        val step = totalW / stripes
        for (i in 0 until stripes) {
            drawRoundRect(
                color = MarkingWhite.copy(alpha = 0.94f),
                topLeft = Offset(startX + i * step + step * 0.16f, zebraTop),
                size = Size(step * 0.62f, zebraH),
                cornerRadius = CornerRadius(2.5f, 2.5f)
            )
        }
    }

    // Solid white stop / yield line on south right-hand approach lane
    val stopColor = when {
        stopDone -> BrandColors.Forest
        highlightStop -> PriorityGold
        else -> MarkingWhite
    }
    val stopWidth = if (highlightStop) w * 0.020f * (0.9f + pulse * 0.12f) else w * 0.013f
    drawLine(
        color = stopColor,
        start = Offset(cx + w * 0.012f, h * stopLineY),
        end = Offset(cx + rHalf - w * 0.01f, h * stopLineY),
        strokeWidth = stopWidth,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawTopDownCornerDecor(
    spec: IntersectionDiagramSpec,
    sway: Float = 0f
) {
    val w = size.width
    val h = size.height
    val swayPx = sway * w * 0.0055f

    // Cozy miniature town houses tucked cleanly into the far corners (clear of road signs)
    drawMiniHouse(Offset(0.085f, 0.085f), 0.115f, 0.092f, Color(0xFFEF6C57), Color(0xFFC84B38), rotationDeg = 0f)
    drawMiniHouse(Offset(0.915f, 0.085f), 0.110f, 0.090f, Color(0xFF53A8E8), Color(0xFF2D7EC0), rotationDeg = 0f)
    drawMiniHouse(Offset(0.085f, 0.915f), 0.115f, 0.092f, Color(0xFFF5C156), Color(0xFFD19522), rotationDeg = 0f)
    drawMiniHouse(Offset(0.915f, 0.915f), 0.108f, 0.088f, Color(0xFF9C7CE0), Color(0xFF704EBA), rotationDeg = 0f)

    // Tiny park benches near sidewalks (far from sign plates)
    drawParkBench(Offset(0.35f, 0.055f), 0.068f, 0.022f)
    drawParkBench(Offset(0.65f, 0.945f), 0.068f, 0.022f)

    // Colorful flower bushes around the lawn
    val flowerSpots = listOf(
        Offset(0.22f, 0.055f) to Color(0xFFFF7AA2),
        Offset(0.78f, 0.055f) to Color(0xFFFFD166),
        Offset(0.05f, 0.22f) to Color(0xFFFF9F68),
        Offset(0.95f, 0.22f) to Color(0xFFFFFFFF),
        Offset(0.05f, 0.78f) to Color(0xFFFFD166),
        Offset(0.95f, 0.78f) to Color(0xFFFF7AA2),
        Offset(0.22f, 0.945f) to Color(0xFFFFFFFF),
        Offset(0.78f, 0.945f) to Color(0xFFFF9F68)
    )
    flowerSpots.forEach { (pt, fColor) ->
        val c = Offset(pt.x * w, pt.y * h)
        drawCircle(TreeLeafDark.copy(alpha = 0.22f), w * 0.026f, c + Offset(1.5f, 2f))
        drawCircle(TreeLeaf, w * 0.022f, c)
        drawCircle(fColor, w * 0.008f, c + Offset(-w * 0.006f, -w * 0.004f))
        drawCircle(fColor, w * 0.007f, c + Offset(w * 0.007f, w * 0.005f))
    }

    // Swaying layered cartoon trees
    val trees = mutableListOf(
        Offset(0.045f, 0.165f) to 0.036f,
        Offset(0.185f, 0.048f) to 0.033f,
        Offset(0.815f, 0.048f) to 0.034f,
        Offset(0.955f, 0.165f) to 0.033f,
        Offset(0.045f, 0.835f) to 0.034f,
        Offset(0.955f, 0.835f) to 0.035f
    )
    if (spec.layout == IntersectionLayout.T_JUNCTION) {
        trees.add(Offset(0.50f, 0.11f) to 0.052f)
        trees.add(Offset(0.37f, 0.135f) to 0.040f)
        trees.add(Offset(0.63f, 0.135f) to 0.040f)
        trees.add(Offset(0.43f, 0.075f) to 0.032f)
        trees.add(Offset(0.57f, 0.075f) to 0.032f)
    }
    trees.forEachIndexed { idx, (pt, rFrac) ->
        val sign = if (idx % 2 == 0) 1f else -1f
        val center = Offset(pt.x * w + swayPx * sign, pt.y * h + swayPx * 0.35f)
        val r = rFrac * w
        drawCircle(TreeLeafDark.copy(alpha = 0.22f), r * 1.12f, center + Offset(r * 0.22f, r * 0.26f))
        drawCircle(TreeLeafDark, r, center)
        drawCircle(TreeLeaf, r * 0.82f, center - Offset(r * 0.08f, r * 0.10f))
        drawCircle(TreeLeafLight, r * 0.44f, center - Offset(r * 0.24f, r * 0.26f))
    }
}

private fun DrawScope.drawMiniHouse(
    centerNorm: Offset,
    widthNorm: Float,
    heightNorm: Float,
    roofLight: Color,
    roofDark: Color,
    rotationDeg: Float
) {
    val w = size.width
    val h = size.height
    val c = Offset(centerNorm.x * w, centerNorm.y * h)
    val hw = widthNorm * w
    val hh = heightNorm * h
    rotate(rotationDeg, pivot = c) {
        val topLeft = Offset(c.x - hw / 2f, c.y - hh / 2f)
        // Soft ground shadow
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.18f),
            topLeft = topLeft + Offset(hw * 0.09f, hh * 0.13f),
            size = Size(hw, hh),
            cornerRadius = CornerRadius(hw * 0.12f, hw * 0.12f)
        )
        // Lower roof half
        drawRoundRect(
            color = roofDark,
            topLeft = topLeft,
            size = Size(hw, hh),
            cornerRadius = CornerRadius(hw * 0.12f, hw * 0.12f)
        )
        // Sunlit upper roof slope
        drawRoundRect(
            color = roofLight,
            topLeft = topLeft,
            size = Size(hw, hh * 0.52f),
            cornerRadius = CornerRadius(hw * 0.12f, hw * 0.12f)
        )
        // Roof ridge line
        drawLine(
            color = Color.White.copy(alpha = 0.55f),
            start = Offset(topLeft.x + hw * 0.06f, c.y),
            end = Offset(topLeft.x + hw * 0.94f, c.y),
            strokeWidth = hw * 0.055f,
            cap = StrokeCap.Round
        )
        // Tiny chimney
        drawRoundRect(
            color = Color(0xFFEBE6DC),
            topLeft = Offset(c.x + hw * 0.16f, topLeft.y + hh * 0.16f),
            size = Size(hw * 0.16f, hh * 0.22f),
            cornerRadius = CornerRadius(2f, 2f)
        )
        drawRect(
            color = Color(0xFF4F5659),
            topLeft = Offset(c.x + hw * 0.19f, topLeft.y + hh * 0.20f),
            size = Size(hw * 0.10f, hh * 0.14f)
        )
    }
}

private fun DrawScope.drawParkBench(
    centerNorm: Offset,
    widthNorm: Float,
    heightNorm: Float
) {
    val w = size.width
    val h = size.height
    val c = Offset(centerNorm.x * w, centerNorm.y * h)
    val bw = widthNorm * w
    val bh = heightNorm * h
    val topLeft = Offset(c.x - bw / 2f, c.y - bh / 2f)
    drawRoundRect(Color.Black.copy(alpha = 0.16f), topLeft + Offset(1.5f, 2f), Size(bw, bh), CornerRadius(3f, 3f))
    drawRoundRect(Color(0xFFB37645), topLeft, Size(bw, bh), CornerRadius(3f, 3f))
    drawLine(Color(0xFF7C4D27), Offset(topLeft.x, c.y), Offset(topLeft.x + bw, c.y), strokeWidth = 1.5f)
}

private fun DrawScope.drawTrajectoryArrow(
    curve: NormCurve,
    color: Color,
    emphasize: Boolean,
    dashPhase: Float = 0f
) {
    val w = size.width
    val h = size.height
    val p0 = Offset(curve.start.x * w, curve.start.y * h)
    val pc = Offset(curve.control.x * w, curve.control.y * h)
    val p1 = Offset(curve.end.x * w, curve.end.y * h)

    val path = Path().apply {
        moveTo(p0.x, p0.y)
        quadraticTo(pc.x, pc.y, p1.x, p1.y)
    }
    val strokeW = if (emphasize) w * 0.018f else w * 0.013f
    val dashLen = w * 0.032f
    val gapLen = w * 0.024f
    val phasePx = -(dashLen + gapLen) * dashPhase
    drawPath(
        path = path,
        color = color.copy(alpha = if (emphasize) 0.94f else 0.72f),
        style = Stroke(
            width = strokeW,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLen, gapLen), phasePx)
        )
    )

    // Arrowhead at t = 0.88 so it never clips off edge
    val tipNorm = evalNormCurve(curve, 0.88f)
    val prevNorm = evalNormCurve(curve, 0.80f)
    val tip = Offset(tipNorm.x * w, tipNorm.y * h)
    val angle = atan2((tipNorm.y - prevNorm.y).toDouble(), (tipNorm.x - prevNorm.x).toDouble())
    val headLen = w * 0.040f
    val left = Offset(tip.x - (headLen * cos(angle - 0.55)).toFloat(), tip.y - (headLen * sin(angle - 0.55)).toFloat())
    val right = Offset(tip.x - (headLen * cos(angle + 0.55)).toFloat(), tip.y - (headLen * sin(angle + 0.55)).toFloat())
    val head = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(left.x, left.y)
        moveTo(tip.x, tip.y)
        lineTo(right.x, right.y)
    }
    drawPath(head, color.copy(alpha = 0.96f), style = Stroke(width = strokeW, cap = StrokeCap.Round))
}

private fun DrawScope.drawTopDownParticipant(
    participant: DiagramParticipant,
    curve: NormCurve,
    t: Float,
    shakeOffsetX: Float,
    showSelectableRing: Boolean,
    showWrongRing: Boolean,
    pulse: Float,
    blinkOn: Boolean = false,
    sway: Float = 0f,
    headLookDeg: Float = 0f,
    isBraking: Boolean = false,
    nearMissAlpha: Float = 0f
) {
    val w = size.width
    val h = size.height
    val posNorm = evalNormCurve(curve, t.coerceIn(0f, 1f))
    val aheadNorm = evalNormCurve(curve, (t + 0.05f).coerceAtMost(1f))
    val behindNorm = evalNormCurve(curve, (t - 0.05f).coerceAtLeast(0f))
    val angleDeg = Math.toDegrees(
        atan2((aheadNorm.y - behindNorm.y).toDouble(), (aheadNorm.x - behindNorm.x).toDouble())
    ).toFloat()

    // Gentle idle breathing offset for lively cartoon feel
    val idleBob = if (t == 0f) sway * w * 0.0025f else 0f
    val center = Offset(posNorm.x * w + shakeOffsetX, posNorm.y * h + idleBob)
    val accent = participantAccentColor(participant)

    if (showWrongRing) {
        drawCircle(
            color = BrandColors.ErrorInk.copy(alpha = 0.30f + 0.15f * nearMissAlpha),
            radius = w * 0.098f,
            center = center
        )
        drawCircle(
            color = BrandColors.ErrorInk,
            radius = w * 0.098f,
            center = center,
            style = Stroke(width = w * 0.013f)
        )
    } else if (showSelectableRing) {
        drawCircle(
            color = Color.White.copy(alpha = 0.42f * pulse),
            radius = w * 0.076f * (0.92f + 0.10f * pulse),
            center = center,
            style = Stroke(width = w * 0.011f)
        )
    }

    rotate(degrees = angleDeg, pivot = center) {
        // Playful white brake-smoke puffs behind vehicle on wrong pick
        if (isBraking && nearMissAlpha > 0.05f) {
            val puffBase = Offset(center.x - w * 0.078f, center.y)
            for (i in 0..2) {
                val spread = (i - 1) * w * 0.024f
                val puffR = w * (0.015f + 0.015f * nearMissAlpha)
                drawCircle(
                    color = Color.White.copy(alpha = (0.82f * nearMissAlpha).coerceIn(0f, 0.85f)),
                    radius = puffR,
                    center = puffBase + Offset(-w * 0.018f * i * nearMissAlpha, spread)
                )
            }
        }

        when (participant.kind) {
            ParticipantKind.CAR -> {
                val len = w * 0.132f
                val wid = w * 0.072f
                val topLeft = Offset(center.x - len / 2f, center.y - wid / 2f)

                // Soft headlight light beams ahead of car
                val beamLeft = Path().apply {
                    moveTo(center.x + len * 0.44f, center.y - wid * 0.27f)
                    lineTo(center.x + len * 0.96f, center.y - wid * 0.56f)
                    lineTo(center.x + len * 0.96f, center.y + wid * 0.02f)
                    close()
                }
                val beamRight = Path().apply {
                    moveTo(center.x + len * 0.44f, center.y + wid * 0.27f)
                    lineTo(center.x + len * 0.96f, center.y - wid * 0.02f)
                    lineTo(center.x + len * 0.96f, center.y + wid * 0.56f)
                    close()
                }
                drawPath(beamLeft, CarHeadlight.copy(alpha = 0.18f))
                drawPath(beamRight, CarHeadlight.copy(alpha = 0.18f))

                // Soft drop shadow
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.28f),
                    topLeft = topLeft + Offset(2.5f, 4.5f),
                    size = Size(len, wid),
                    cornerRadius = CornerRadius(wid * 0.34f, wid * 0.34f)
                )
                // Side mirrors
                drawRoundRect(accent, Offset(center.x + len * 0.14f, center.y - wid * 0.59f), Size(len * 0.09f, wid * 0.14f), CornerRadius(3f, 3f))
                drawRoundRect(accent, Offset(center.x + len * 0.14f, center.y + wid * 0.45f), Size(len * 0.09f, wid * 0.14f), CornerRadius(3f, 3f))
                // Body
                drawRoundRect(
                    color = accent,
                    topLeft = topLeft,
                    size = Size(len, wid),
                    cornerRadius = CornerRadius(wid * 0.34f, wid * 0.34f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.88f),
                    topLeft = topLeft,
                    size = Size(len, wid),
                    cornerRadius = CornerRadius(wid * 0.34f, wid * 0.34f),
                    style = Stroke(width = w * 0.0055f)
                )
                // Windshield & rear glass
                drawRoundRect(
                    color = CarGlass,
                    topLeft = Offset(center.x - len * 0.28f, center.y - wid * 0.39f),
                    size = Size(len * 0.60f, wid * 0.78f),
                    cornerRadius = CornerRadius(wid * 0.20f, wid * 0.20f)
                )
                // Roof & top gloss stripe
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(center.x - len * 0.16f, center.y - wid * 0.33f),
                    size = Size(len * 0.32f, wid * 0.66f),
                    cornerRadius = CornerRadius(wid * 0.14f, wid * 0.14f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.26f),
                    topLeft = Offset(center.x - len * 0.12f, center.y - wid * 0.26f),
                    size = Size(len * 0.24f, wid * 0.16f),
                    cornerRadius = CornerRadius(wid * 0.08f, wid * 0.08f)
                )
                // Headlights & glowing brake taillights
                drawCircle(CarHeadlight, wid * 0.12f, Offset(center.x + len * 0.44f, center.y - wid * 0.27f))
                drawCircle(CarHeadlight, wid * 0.12f, Offset(center.x + len * 0.44f, center.y + wid * 0.27f))
                val tailR = if (isBraking) wid * 0.19f else wid * 0.10f
                val tailAlpha = if (isBraking) 0.95f else 1f
                if (isBraking) {
                    drawCircle(CarTaillight.copy(alpha = 0.45f), wid * 0.30f, Offset(center.x - len * 0.46f, center.y - wid * 0.27f))
                    drawCircle(CarTaillight.copy(alpha = 0.45f), wid * 0.30f, Offset(center.x - len * 0.46f, center.y + wid * 0.27f))
                }
                drawCircle(CarTaillight.copy(alpha = tailAlpha), tailR, Offset(center.x - len * 0.45f, center.y - wid * 0.27f))
                drawCircle(CarTaillight.copy(alpha = tailAlpha), tailR, Offset(center.x - len * 0.45f, center.y + wid * 0.27f))

                // Blinking amber turn signals when turning LEFT (-y) or RIGHT (+y)
                if (blinkOn && participant.turn != TurnIntent.STRAIGHT) {
                    val sideY = if (participant.turn == TurnIntent.LEFT) -wid * 0.48f else wid * 0.48f
                    val blinkColor = Color(0xFFFFB300)
                    drawCircle(blinkColor.copy(alpha = 0.45f), wid * 0.26f, Offset(center.x + len * 0.36f, center.y + sideY))
                    drawCircle(blinkColor, wid * 0.13f, Offset(center.x + len * 0.36f, center.y + sideY))
                }
            }

            ParticipantKind.TRAM -> {
                val len = w * 0.22f
                val wid = w * 0.078f
                val topLeft = Offset(center.x - len / 2f, center.y - wid / 2f)
                // Headlight cone
                val beam = Path().apply {
                    moveTo(center.x + len * 0.46f, center.y)
                    lineTo(center.x + len * 0.85f, center.y - wid * 0.55f)
                    lineTo(center.x + len * 0.85f, center.y + wid * 0.55f)
                    close()
                }
                drawPath(beam, CarHeadlight.copy(alpha = 0.16f))
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.28f),
                    topLeft = topLeft + Offset(2.5f, 4.5f),
                    size = Size(len, wid),
                    cornerRadius = CornerRadius(wid * 0.32f, wid * 0.32f)
                )
                drawRoundRect(
                    color = accent,
                    topLeft = topLeft,
                    size = Size(len, wid),
                    cornerRadius = CornerRadius(wid * 0.32f, wid * 0.32f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = topLeft,
                    size = Size(len, wid),
                    cornerRadius = CornerRadius(wid * 0.32f, wid * 0.32f),
                    style = Stroke(width = w * 0.005f)
                )
                // Cream roof band + windows
                drawRoundRect(
                    color = Color(0xFFFFF6E8),
                    topLeft = Offset(center.x - len * 0.40f, center.y - wid * 0.32f),
                    size = Size(len * 0.80f, wid * 0.64f),
                    cornerRadius = CornerRadius(wid * 0.14f, wid * 0.14f)
                )
                drawRoundRect(
                    color = CarGlass,
                    topLeft = Offset(center.x + len * 0.32f, center.y - wid * 0.26f),
                    size = Size(len * 0.10f, wid * 0.52f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                // Pantograph diamond
                val p = Path().apply {
                    moveTo(center.x + len * 0.10f, center.y)
                    lineTo(center.x, center.y - wid * 0.22f)
                    lineTo(center.x - len * 0.10f, center.y)
                    lineTo(center.x, center.y + wid * 0.22f)
                    close()
                }
                drawPath(p, Color(0xFF3E4A4F), style = Stroke(width = w * 0.006f))
                drawCircle(CarHeadlight, wid * 0.12f, Offset(center.x + len * 0.45f, center.y))
            }

            ParticipantKind.CYCLIST -> {
                val r = w * 0.048f
                // Soft shadow
                drawOval(
                    color = Color.Black.copy(alpha = 0.22f),
                    topLeft = Offset(center.x - r * 1.1f, center.y - r * 0.5f + 3f),
                    size = Size(r * 2.2f, r * 1.1f)
                )
                // Bike wheels & frame
                drawLine(Color(0xFF1F2B28), Offset(center.x - r * 1.2f, center.y), Offset(center.x + r * 1.2f, center.y), strokeWidth = w * 0.014f, cap = StrokeCap.Round)
                // Handlebars
                drawLine(Color(0xFF1F2B28), Offset(center.x + r * 0.55f, center.y - r * 0.78f), Offset(center.x + r * 0.55f, center.y + r * 0.78f), strokeWidth = w * 0.013f, cap = StrokeCap.Round)
                // Rider shoulders (vibrant green jersey)
                drawOval(
                    color = BikeJersey,
                    topLeft = Offset(center.x - r * 0.58f, center.y - r * 0.85f),
                    size = Size(r * 1.08f, r * 1.70f)
                )
                // Turning yellow helmet (looks left-right at STOP!)
                rotate(degrees = headLookDeg, pivot = center) {
                    drawCircle(Color.Black.copy(alpha = 0.24f), r * 0.64f, center + Offset(1.5f, 2.5f))
                    drawCircle(BikeHelmet, r * 0.64f, center)
                    // Helmet racing stripe facing forward
                    drawLine(
                        color = Color.White,
                        start = Offset(center.x - r * 0.34f, center.y),
                        end = Offset(center.x + r * 0.45f, center.y),
                        strokeWidth = r * 0.19f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color.White.copy(alpha = 0.92f), r * 0.64f, center, style = Stroke(width = w * 0.0055f))
                }
            }

            ParticipantKind.PEDESTRIAN -> {
                val r = w * 0.038f
                val stepShift = if (t > 0.02f) sin((t * 20f).toDouble()).toFloat() * r * 0.35f else 0f
                drawCircle(Color.Black.copy(alpha = 0.22f), r * 1.05f, center + Offset(1.5f, 2.5f))
                // Little swinging arms
                drawCircle(accent, r * 0.34f, center + Offset(stepShift, -r * 0.95f))
                drawCircle(accent, r * 0.34f, center + Offset(-stepShift, r * 0.95f))
                drawOval(
                    color = accent,
                    topLeft = Offset(center.x - r * 0.72f, center.y - r * 1.02f),
                    size = Size(r * 1.44f, r * 2.04f)
                )
                drawCircle(PedSkin, r * 0.54f, center)
                drawCircle(Color.White, r * 1.08f, center, style = Stroke(width = w * 0.005f))
            }
        }
    }

    // Playful floating "!" alert bubble upright above braking vehicle on wrong pick
    if (isBraking && nearMissAlpha > 0.15f) {
        val bubbleR = w * 0.044f * (0.85f + 0.2f * nearMissAlpha)
        val bubbleCenter = Offset(center.x, center.y - w * 0.095f)
        drawCircle(Color.White, bubbleR * 1.15f, bubbleCenter)
        drawCircle(BrandColors.ErrorInk.copy(alpha = nearMissAlpha.coerceIn(0f, 1f)), bubbleR, bubbleCenter)
        // Exclamation mark "!"
        drawLine(
            color = Color.White,
            start = Offset(bubbleCenter.x, bubbleCenter.y - bubbleR * 0.52f),
            end = Offset(bubbleCenter.x, bubbleCenter.y + bubbleR * 0.12f),
            strokeWidth = bubbleR * 0.30f,
            cap = StrokeCap.Round
        )
        drawCircle(Color.White, bubbleR * 0.16f, Offset(bubbleCenter.x, bubbleCenter.y + bubbleR * 0.45f))
    }
}

private fun curveFor(p: DiagramParticipant, spec: IntersectionDiagramSpec): NormCurve {
    if (p.kind == ParticipantKind.PEDESTRIAN) {
        return NormCurve(
            start = Offset(0.73f, 0.732f),
            control = Offset(0.50f, 0.732f),
            end = Offset(0.25f, 0.732f)
        )
    }

    if (spec.layout == IntersectionLayout.ROUNDABOUT) {
        return if (p.isUserCyclist) {
            NormCurve(
                start = Offset(0.595f, 0.87f),
                control = Offset(0.64f, 0.70f),
                end = Offset(0.89f, 0.595f)
            )
        } else {
            // Circulating counterclockwise past the south entry
            NormCurve(
                start = Offset(0.295f, 0.56f),
                control = Offset(0.50f, 0.83f),
                end = Offset(0.715f, 0.56f)
            )
        }
    }

    val southStartY = if (spec.hasPedestrianCrossingSouth) 0.885f else 0.855f
    return when (p.from) {
        CompassDirection.SOUTH -> when (p.turn) {
            TurnIntent.STRAIGHT -> NormCurve(Offset(0.5f + LANE_OFFSET, southStartY), Offset(0.5f + LANE_OFFSET, 0.5f), Offset(0.5f + LANE_OFFSET, 0.11f))
            TurnIntent.RIGHT -> NormCurve(Offset(0.5f + LANE_OFFSET, southStartY), Offset(0.5f + LANE_OFFSET, 0.5f + LANE_OFFSET), Offset(0.89f, 0.5f + LANE_OFFSET))
            TurnIntent.LEFT -> NormCurve(Offset(0.5f + LANE_OFFSET, southStartY), Offset(0.5f + LANE_OFFSET, 0.5f - LANE_OFFSET), Offset(0.11f, 0.5f - LANE_OFFSET))
        }
        CompassDirection.EAST -> when (p.turn) {
            TurnIntent.STRAIGHT -> NormCurve(Offset(0.855f, 0.5f - LANE_OFFSET), Offset(0.5f, 0.5f - LANE_OFFSET), Offset(0.11f, 0.5f - LANE_OFFSET))
            TurnIntent.RIGHT -> NormCurve(Offset(0.855f, 0.5f - LANE_OFFSET), Offset(0.5f + LANE_OFFSET, 0.5f - LANE_OFFSET), Offset(0.5f + LANE_OFFSET, 0.11f))
            TurnIntent.LEFT -> NormCurve(Offset(0.855f, 0.5f - LANE_OFFSET), Offset(0.5f - LANE_OFFSET, 0.5f - LANE_OFFSET), Offset(0.5f - LANE_OFFSET, 0.89f))
        }
        CompassDirection.NORTH -> when (p.turn) {
            TurnIntent.STRAIGHT -> NormCurve(Offset(0.5f - LANE_OFFSET, 0.145f), Offset(0.5f - LANE_OFFSET, 0.5f), Offset(0.5f - LANE_OFFSET, 0.89f))
            TurnIntent.RIGHT -> NormCurve(Offset(0.5f - LANE_OFFSET, 0.145f), Offset(0.5f - LANE_OFFSET, 0.5f - LANE_OFFSET), Offset(0.11f, 0.5f - LANE_OFFSET))
            TurnIntent.LEFT -> NormCurve(Offset(0.5f - LANE_OFFSET, 0.145f), Offset(0.5f - LANE_OFFSET, 0.5f + LANE_OFFSET), Offset(0.89f, 0.5f + LANE_OFFSET))
        }
        CompassDirection.WEST -> when (p.turn) {
            TurnIntent.STRAIGHT -> NormCurve(Offset(0.145f, 0.5f + LANE_OFFSET), Offset(0.5f, 0.5f + LANE_OFFSET), Offset(0.89f, 0.5f + LANE_OFFSET))
            TurnIntent.RIGHT -> NormCurve(Offset(0.145f, 0.5f + LANE_OFFSET), Offset(0.5f - LANE_OFFSET, 0.5f + LANE_OFFSET), Offset(0.5f - LANE_OFFSET, 0.89f))
            TurnIntent.LEFT -> NormCurve(Offset(0.145f, 0.5f + LANE_OFFSET), Offset(0.5f + LANE_OFFSET, 0.5f + LANE_OFFSET), Offset(0.5f + LANE_OFFSET, 0.11f))
        }
    }
}

private fun evalNormCurve(curve: NormCurve, t: Float): Offset {
    val u = 1f - t
    return Offset(
        x = u * u * curve.start.x + 2f * u * t * curve.control.x + t * t * curve.end.x,
        y = u * u * curve.start.y + 2f * u * t * curve.control.y + t * t * curve.end.y
    )
}
