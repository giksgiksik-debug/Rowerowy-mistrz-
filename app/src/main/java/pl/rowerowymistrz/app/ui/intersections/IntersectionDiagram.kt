package pl.rowerowymistrz.app.ui.intersections

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import pl.rowerowymistrz.app.domain.education.CompassDirection
import pl.rowerowymistrz.app.domain.education.DiagramParticipant
import pl.rowerowymistrz.app.domain.education.DiagramSignal
import pl.rowerowymistrz.app.domain.education.DiagramSign
import pl.rowerowymistrz.app.domain.education.IntersectionDiagramSpec
import pl.rowerowymistrz.app.domain.education.IntersectionLayout
import pl.rowerowymistrz.app.domain.education.ParticipantKind
import pl.rowerowymistrz.app.domain.education.PriorityRoadPattern
import pl.rowerowymistrz.app.domain.education.RoadSignSvgAssets
import pl.rowerowymistrz.app.domain.education.TurnIntent
import pl.rowerowymistrz.app.ui.components.RoadSignSvg
import pl.rowerowymistrz.app.ui.theme.BrandColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private val ParkGrass = Color(0xFFCDE9BF)
private val ParkTreeOuter = Color(0xFF83C67C)
private val ParkTreeInner = Color(0xFF5FA859)
private val SidewalkFill = Color(0xFFE2E8EC)
private val CurbLine = Color(0xFFB7C4CB)
private val AsphaltFill = Color(0xFF3E494D)
private val RoadMarkingWhite = Color(0xFFF3F7F5)
private val PriorityEdgeGold = Color(0xFFFFC83D)
private val BikeCrossingRed = Color(0xFFD9534F)
private val TramSleeper = Color(0xFF5A6266)
private val TramRail = Color(0xFFAEB9BD)
private val CarBodyBlue = Color(0xFF2E86C1)
private val CarGlass = Color(0xFFB9E3FA)
private val TramBodyRed = Color(0xFFD9433B)
private val PedCoatOrange = Color(0xFFF28B30)

private data class MotionCurve(
    val start: Offset,
    val control: Offset,
    val end: Offset
)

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

    val activeIds = if (revealSolution && activePhaseIndex in phases.indices) {
        phases[activePhaseIndex]
    } else {
        emptySet()
    }
    val completedIds = if (revealSolution && activePhaseIndex > 0) {
        phases.take(activePhaseIndex).flatten().toSet()
    } else {
        emptySet()
    }

    Surface(
        color = BrandColors.White,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .aspectRatio(1.06f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(ParkGrass)
                    .border(1.5.dp, Color(0xFFB7D6AA), RoundedCornerShape(18.dp))
                    .semantics { contentDescription = accessibilitySummary }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawParkCorners(spec)
                    drawRoadBaseAndSidewalks(spec)
                    drawPriorityEdgeAccents(spec)
                    drawTramRailsIfNeeded(spec)
                    drawCrossingsAndStopLines(spec)
                    drawParticipantTrajectoriesAndVehicles(
                        spec = spec,
                        revealSolution = revealSolution,
                        activePhaseIds = activeIds,
                        completedPhaseIds = completedIds,
                        phaseT = phaseProgress.value
                    )
                }

                // Place actual SVG sign posts in the right-hand corner of each signed approach
                spec.signs.forEach { sign ->
                    RoadsideSignBadge(
                        sign = sign,
                        modifier = Modifier
                            .align(approachCornerAlignment(sign.approach))
                            .padding(8.dp)
                    )
                }

                // Place visual traffic signal mast when present
                spec.signals.forEach { signal ->
                    TrafficLightMastBadge(
                        signal = signal,
                        modifier = Modifier
                            .align(approachCornerAlignment(signal.approach))
                            .padding(8.dp)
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
                            text = if (activeNames.isNotBlank()) {
                                "Krok ${activePhaseIndex + 1}/${phases.size}: jedzie $activeNames"
                            } else {
                                "Kolejność przejazdu"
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

private fun approachCornerAlignment(approach: CompassDirection): Alignment {
    return when (approach) {
        CompassDirection.SOUTH -> Alignment.BottomEnd
        CompassDirection.WEST -> Alignment.BottomStart
        CompassDirection.NORTH -> Alignment.TopStart
        CompassDirection.EAST -> Alignment.TopEnd
    }
}

@Composable
private fun RoadsideSignBadge(
    sign: DiagramSign,
    modifier: Modifier = Modifier
) {
    val codes = sign.code.split(" + ").map { it.trim() }.filter { it.isNotEmpty() }
    Surface(
        color = BrandColors.White.copy(alpha = 0.96f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            codes.forEach { singleCode ->
                val assetKey = RoadSignSvgAssets.pathFor(singleCode)
                if (assetKey != null) {
                    RoadSignSvg(
                        assetKey = assetKey,
                        contentDescription = "Znak $singleCode",
                        plateColor = BrandColors.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Text(
                text = sign.code,
                color = BrandColors.Ink,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun TrafficLightMastBadge(
    signal: DiagramSignal,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFF1F2B28),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, Color(0xFF455752)),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    SignalLamp(color = if (!signal.isGreen) Color(0xFFFF4D4F) else Color(0xFF4D2424))
                    SignalLamp(color = Color(0xFF4A3D1D))
                    SignalLamp(color = if (signal.isGreen) Color(0xFF2FD16B) else Color(0xFF1E402B))
                }
                if (signal.hasGreenArrowRight) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF142E1E))
                            .border(1.dp, Color(0xFF2FD16B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "→",
                            color = Color(0xFF39E67A),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clearAndSetSemantics {}
                        )
                    }
                }
            }
            Text(
                text = if (signal.hasGreenArrowRight) "S-2" else "S-1",
                color = BrandColors.Sunflower,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SignalLamp(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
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
        participant.kind == ParticipantKind.CAR -> CarBodyBlue
        participant.kind == ParticipantKind.TRAM -> TramBodyRed
        participant.kind == ParticipantKind.PEDESTRIAN -> PedCoatOrange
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

private fun DrawScope.drawParkCorners(spec: IntersectionDiagramSpec) {
    val w = size.width
    val h = size.height
    val trees = buildList {
        add(Offset(w * 0.14f, h * 0.14f))
        add(Offset(w * 0.86f, h * 0.14f))
        add(Offset(w * 0.14f, h * 0.86f))
        add(Offset(w * 0.86f, h * 0.86f))
        if (spec.layout == IntersectionLayout.T_JUNCTION) {
            add(Offset(w * 0.50f, h * 0.14f))
        }
    }
    trees.forEach { c ->
        drawCircle(color = ParkTreeOuter, radius = minOf(w, h) * 0.065f, center = c)
        drawCircle(color = ParkTreeInner, radius = minOf(w, h) * 0.040f, center = Offset(c.x - 2f, c.y - 2f))
    }
}

private fun DrawScope.drawRoadBaseAndSidewalks(spec: IntersectionDiagramSpec) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val roadW = minOf(w, h) * 0.30f
    val sidewalkPad = minOf(w, h) * 0.05f
    val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)

    // Sidewalks framing roads
    val vertTopSidewalk = if (spec.layout == IntersectionLayout.T_JUNCTION) cy - roadW / 2f - sidewalkPad else 0f
    drawRect(
        color = SidewalkFill,
        topLeft = Offset(0f, cy - roadW / 2f - sidewalkPad),
        size = Size(w, roadW + sidewalkPad * 2f)
    )
    drawRect(
        color = SidewalkFill,
        topLeft = Offset(cx - roadW / 2f - sidewalkPad, vertTopSidewalk),
        size = Size(roadW + sidewalkPad * 2f, h - vertTopSidewalk)
    )

    // Curb borders
    val topEdge = cy - roadW / 2f - sidewalkPad
    val botEdge = cy + roadW / 2f + sidewalkPad
    val leftEdge = cx - roadW / 2f - sidewalkPad
    val rightEdge = cx + roadW / 2f + sidewalkPad
    if (spec.layout == IntersectionLayout.T_JUNCTION) {
        drawLine(CurbLine, Offset(0f, topEdge), Offset(w, topEdge), strokeWidth = 2.5f)
    } else {
        drawLine(CurbLine, Offset(0f, topEdge), Offset(leftEdge, topEdge), strokeWidth = 2.5f)
        drawLine(CurbLine, Offset(rightEdge, topEdge), Offset(w, topEdge), strokeWidth = 2.5f)
        drawLine(CurbLine, Offset(leftEdge, 0f), Offset(leftEdge, topEdge), strokeWidth = 2.5f)
        drawLine(CurbLine, Offset(rightEdge, 0f), Offset(rightEdge, topEdge), strokeWidth = 2.5f)
    }
    drawLine(CurbLine, Offset(0f, botEdge), Offset(leftEdge, botEdge), strokeWidth = 2.5f)
    drawLine(CurbLine, Offset(rightEdge, botEdge), Offset(w, botEdge), strokeWidth = 2.5f)
    drawLine(CurbLine, Offset(leftEdge, botEdge), Offset(leftEdge, h), strokeWidth = 2.5f)
    drawLine(CurbLine, Offset(rightEdge, botEdge), Offset(rightEdge, h), strokeWidth = 2.5f)

    // Asphalt
    drawRect(
        color = AsphaltFill,
        topLeft = Offset(0f, cy - roadW / 2f),
        size = Size(w, roadW)
    )
    val vertTop = if (spec.layout == IntersectionLayout.T_JUNCTION) cy - roadW / 2f else 0f
    drawRect(
        color = AsphaltFill,
        topLeft = Offset(cx - roadW / 2f, vertTop),
        size = Size(roadW, h - vertTop)
    )

    // Roundabout ring & landscaped central island
    if (spec.layout == IntersectionLayout.ROUNDABOUT) {
        val outerR = roadW * 0.96f
        val innerR = roadW * 0.45f
        drawCircle(color = SidewalkFill, radius = outerR + sidewalkPad * 0.7f, center = Offset(cx, cy))
        drawCircle(color = AsphaltFill, radius = outerR, center = Offset(cx, cy))
        drawCircle(color = SidewalkFill, radius = innerR + 6f, center = Offset(cx, cy))
        drawCircle(color = ParkGrass, radius = innerR, center = Offset(cx, cy))
        drawCircle(color = ParkTreeInner, radius = innerR * 0.48f, center = Offset(cx, cy))
        drawCircle(color = BrandColors.Sunflower, radius = innerR * 0.18f, center = Offset(cx, cy))
        drawCircle(
            color = RoadMarkingWhite.copy(alpha = 0.65f),
            radius = (outerR + innerR) / 2f,
            center = Offset(cx, cy),
            style = Stroke(width = 3f, pathEffect = dash)
        )
    }

    // Center dashed lane lines outside junction center
    val clearGap = if (spec.layout == IntersectionLayout.ROUNDABOUT) roadW * 1.05f else roadW * 0.68f
    drawLine(RoadMarkingWhite, Offset(0f, cy), Offset(cx - clearGap, cy), strokeWidth = 3f, pathEffect = dash)
    drawLine(RoadMarkingWhite, Offset(cx + clearGap, cy), Offset(w, cy), strokeWidth = 3f, pathEffect = dash)
    if (spec.layout != IntersectionLayout.T_JUNCTION) {
        drawLine(RoadMarkingWhite, Offset(cx, 0f), Offset(cx, cy - clearGap), strokeWidth = 3f, pathEffect = dash)
    }
    drawLine(RoadMarkingWhite, Offset(cx, cy + clearGap), Offset(cx, h), strokeWidth = 3f, pathEffect = dash)
}

private fun DrawScope.drawPriorityEdgeAccents(spec: IntersectionDiagramSpec) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val roadW = minOf(w, h) * 0.30f
    val halfRoad = roadW / 2f - 4f

    when (spec.priorityPattern) {
        PriorityRoadPattern.HORIZONTAL_MAIN -> {
            drawLine(PriorityEdgeGold, Offset(0f, cy - halfRoad), Offset(w, cy - halfRoad), strokeWidth = 5f)
            drawLine(PriorityEdgeGold, Offset(0f, cy + halfRoad), Offset(w, cy + halfRoad), strokeWidth = 5f)
        }
        PriorityRoadPattern.VERTICAL_MAIN -> {
            drawLine(PriorityEdgeGold, Offset(cx - halfRoad, 0f), Offset(cx - halfRoad, h), strokeWidth = 5f)
            drawLine(PriorityEdgeGold, Offset(cx + halfRoad, 0f), Offset(cx + halfRoad, h), strokeWidth = 5f)
        }
        PriorityRoadPattern.BENT_SOUTH_TO_EAST -> {
            val outerCorner = Path().apply {
                moveTo(cx - halfRoad, h)
                lineTo(cx - halfRoad, cy - halfRoad)
                lineTo(w, cy - halfRoad)
            }
            val innerCorner = Path().apply {
                moveTo(cx + halfRoad, h)
                lineTo(cx + halfRoad, cy + halfRoad)
                lineTo(w, cy + halfRoad)
            }
            drawPath(outerCorner, PriorityEdgeGold, style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(innerCorner, PriorityEdgeGold, style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        PriorityRoadPattern.NONE_EQUAL,
        PriorityRoadPattern.ROUNDABOUT_CIRCULATING -> Unit
    }
}

private fun DrawScope.drawTramRailsIfNeeded(spec: IntersectionDiagramSpec) {
    if (spec.participants.none { it.kind == ParticipantKind.TRAM }) return
    val cx = size.width / 2f
    val h = size.height
    var y = 6f
    while (y < h) {
        drawLine(TramSleeper, Offset(cx - 12f, y), Offset(cx + 12f, y), strokeWidth = 3f)
        y += 14f
    }
    drawLine(TramRail, Offset(cx - 8f, 0f), Offset(cx - 8f, h), strokeWidth = 3f)
    drawLine(TramRail, Offset(cx + 8f, 0f), Offset(cx + 8f, h), strokeWidth = 3f)
}

private fun DrawScope.drawCrossingsAndStopLines(spec: IntersectionDiagramSpec) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val roadW = minOf(w, h) * 0.30f

    // Stop or yield lines at SOUTH approach when B-20, A-7, or signals are present
    val hasStopSouth = spec.signs.any { it.approach == CompassDirection.SOUTH && it.code.contains("B-20") } ||
        spec.signals.any { it.approach == CompassDirection.SOUTH }
    val hasYieldSouth = spec.signs.any { it.approach == CompassDirection.SOUTH && it.code.contains("A-7") }
    val stopY = cy + roadW * 0.56f
    if (hasStopSouth) {
        drawLine(
            color = RoadMarkingWhite,
            start = Offset(cx + 2f, stopY),
            end = Offset(cx + roadW / 2f - 4f, stopY),
            strokeWidth = 5.5f
        )
    } else if (hasYieldSouth) {
        drawLine(
            color = RoadMarkingWhite,
            start = Offset(cx + 2f, stopY),
            end = Offset(cx + roadW / 2f - 4f, stopY),
            strokeWidth = 4.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
        )
    }

    if (spec.hasPedestrianCrossingSouth) {
        val yStart = cy + roadW * 0.64f
        val stripeCount = 5
        val totalW = roadW * 0.84f
        val stripeW = totalW / (stripeCount * 2 - 1)
        val startX = cx - totalW / 2f
        for (i in 0 until stripeCount) {
            drawRoundRect(
                color = RoadMarkingWhite,
                topLeft = Offset(startX + i * stripeW * 2f, yStart),
                size = Size(stripeW, 20f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }

    if (spec.hasBikeCrossingSouth) {
        val yBike = cy + roadW * 0.86f
        drawRect(
            color = BikeCrossingRed.copy(alpha = 0.85f),
            topLeft = Offset(cx - roadW * 0.44f, yBike),
            size = Size(roadW * 0.88f, 14f)
        )
        drawLine(
            color = RoadMarkingWhite,
            start = Offset(cx - roadW * 0.44f, yBike),
            end = Offset(cx + roadW * 0.44f, yBike),
            strokeWidth = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        )
    }
}

private fun DrawScope.drawParticipantTrajectoriesAndVehicles(
    spec: IntersectionDiagramSpec,
    revealSolution: Boolean,
    activePhaseIds: Set<String>,
    completedPhaseIds: Set<String>,
    phaseT: Float
) {
    val curves = spec.participants.associate { p -> p.id to motionCurveFor(p, spec) }

    // 1. Draw trajectory curves & arrowheads under vehicles
    spec.participants.forEach { p ->
        val curve = curves.getValue(p.id)
        val isActive = p.id in activePhaseIds
        val lineColor = when {
            p.isUserCyclist -> BrandColors.Sunflower
            isActive -> Color(0xFF7CE8A8)
            else -> Color.White.copy(alpha = 0.86f)
        }
        val path = Path().apply {
            moveTo(curve.start.x, curve.start.y)
            quadraticTo(curve.control.x, curve.control.y, curve.end.x, curve.end.y)
        }
        drawPath(
            path = path,
            color = lineColor.copy(alpha = if (isActive || p.isUserCyclist) 0.95f else 0.72f),
            style = Stroke(
                width = if (isActive || p.isUserCyclist) 5.5f else 4f,
                cap = StrokeCap.Round,
                pathEffect = if (p.isUserCyclist || isActive) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )
        )
        val endHeading = tangentAngleDegrees(curve, 0.96f)
        drawArrowHead(tip = curve.end, angleDegrees = endHeading, color = lineColor)
    }

    // 2. Draw vehicles at animated or starting positions
    spec.participants.forEach { p ->
        val curve = curves.getValue(p.id)
        val t = when {
            !revealSolution -> 0f
            p.id in completedPhaseIds -> 1f
            p.id in activePhaseIds -> phaseT
            else -> 0f
        }
        val pos = evalQuadBezier(curve, t)
        val headingDeg = tangentAngleDegrees(curve, t)
        val highlightActive = revealSolution && p.id in activePhaseIds

        if (highlightActive || p.isUserCyclist) {
            drawCircle(
                color = (if (highlightActive) Color(0xFF39E67A) else BrandColors.Sunflower).copy(alpha = 0.28f),
                radius = 27f,
                center = pos
            )
        }

        rotate(degrees = headingDeg, pivot = pos) {
            when (p.kind) {
                ParticipantKind.CYCLIST -> drawTopDownCyclist(pos, p.isUserCyclist)
                ParticipantKind.CAR -> drawTopDownCar(pos)
                ParticipantKind.TRAM -> drawTopDownTram(pos)
                ParticipantKind.PEDESTRIAN -> drawTopDownPedestrian(pos)
            }
        }
    }
}

private fun DrawScope.motionCurveFor(p: DiagramParticipant, spec: IntersectionDiagramSpec): MotionCurve {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val roadW = minOf(w, h) * 0.30f
    val lane = roadW * 0.24f

    if (p.kind == ParticipantKind.PEDESTRIAN) {
        val yCross = cy + roadW * 0.72f
        return MotionCurve(
            start = Offset(cx + roadW * 0.42f, yCross),
            control = Offset(cx, yCross),
            end = Offset(cx - roadW * 0.42f, yCross)
        )
    }

    if (p.kind == ParticipantKind.TRAM && p.from == CompassDirection.NORTH) {
        return MotionCurve(
            start = Offset(cx, h * 0.16f),
            control = Offset(cx, cy),
            end = Offset(cx, h * 0.85f)
        )
    }

    if (spec.layout == IntersectionLayout.ROUNDABOUT) {
        val ringR = roadW * 0.70f
        return if (p.from == CompassDirection.WEST) {
            // Circulating counter-clockwise around the roundabout island
            val sAngle = 165.0 * PI / 180.0
            val cAngle = 95.0 * PI / 180.0
            val eAngle = 25.0 * PI / 180.0
            MotionCurve(
                start = Offset(cx + (ringR * cos(sAngle)).toFloat(), cy + (ringR * sin(sAngle)).toFloat()),
                control = Offset(cx + (ringR * 1.25f * cos(cAngle)).toFloat(), cy + (ringR * 1.25f * sin(cAngle)).toFloat()),
                end = Offset(cx + (ringR * cos(eAngle)).toFloat(), cy + (ringR * sin(eAngle)).toFloat())
            )
        } else {
            MotionCurve(
                start = Offset(cx + lane * 0.8f, h * 0.84f),
                control = Offset(cx + lane * 0.9f, cy + ringR * 0.95f),
                end = Offset(cx + ringR * 0.92f, cy + lane * 0.25f)
            )
        }
    }

    return when (p.from) {
        CompassDirection.SOUTH -> {
            val start = Offset(cx + lane, h * 0.83f)
            when (p.turn) {
                TurnIntent.STRAIGHT -> MotionCurve(start, Offset(cx + lane, cy), Offset(cx + lane, h * 0.14f))
                TurnIntent.RIGHT -> MotionCurve(start, Offset(cx + lane, cy + lane), Offset(w * 0.86f, cy + lane))
                TurnIntent.LEFT -> MotionCurve(start, Offset(cx + lane, cy - lane), Offset(w * 0.14f, cy - lane))
            }
        }
        CompassDirection.NORTH -> {
            val start = Offset(cx - lane, h * 0.17f)
            when (p.turn) {
                TurnIntent.STRAIGHT -> MotionCurve(start, Offset(cx - lane, cy), Offset(cx - lane, h * 0.86f))
                TurnIntent.RIGHT -> MotionCurve(start, Offset(cx - lane, cy - lane), Offset(w * 0.14f, cy - lane))
                TurnIntent.LEFT -> MotionCurve(start, Offset(cx - lane, cy + lane), Offset(w * 0.86f, cy + lane))
            }
        }
        CompassDirection.WEST -> {
            val start = Offset(w * 0.17f, cy + lane)
            when (p.turn) {
                TurnIntent.STRAIGHT -> MotionCurve(start, Offset(cx, cy + lane), Offset(w * 0.86f, cy + lane))
                TurnIntent.RIGHT -> MotionCurve(start, Offset(cx - lane, cy + lane), Offset(cx - lane, h * 0.86f))
                TurnIntent.LEFT -> MotionCurve(start, Offset(cx + lane, cy + lane), Offset(cx + lane, h * 0.14f))
            }
        }
        CompassDirection.EAST -> {
            val start = Offset(w * 0.83f, cy - lane)
            when (p.turn) {
                TurnIntent.STRAIGHT -> MotionCurve(start, Offset(cx, cy - lane), Offset(w * 0.14f, cy - lane))
                TurnIntent.RIGHT -> MotionCurve(start, Offset(cx + lane, cy - lane), Offset(cx + lane, h * 0.14f))
                TurnIntent.LEFT -> MotionCurve(start, Offset(cx - lane, cy - lane), Offset(cx - lane, h * 0.86f))
            }
        }
    }
}

private fun evalQuadBezier(curve: MotionCurve, t: Float): Offset {
    val u = 1f - t
    val x = u * u * curve.start.x + 2f * u * t * curve.control.x + t * t * curve.end.x
    val y = u * u * curve.start.y + 2f * u * t * curve.control.y + t * t * curve.end.y
    return Offset(x, y)
}

private fun tangentAngleDegrees(curve: MotionCurve, t: Float): Float {
    val dx = 2f * (1f - t) * (curve.control.x - curve.start.x) + 2f * t * (curve.end.x - curve.control.x)
    val dy = 2f * (1f - t) * (curve.control.y - curve.start.y) + 2f * t * (curve.end.y - curve.control.y)
    return (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
}

private fun DrawScope.drawArrowHead(tip: Offset, angleDegrees: Float, color: Color) {
    rotate(degrees = angleDegrees, pivot = tip) {
        val head = Path().apply {
            moveTo(tip.x + 4f, tip.y)
            lineTo(tip.x - 10f, tip.y - 7f)
            lineTo(tip.x - 7f, tip.y)
            lineTo(tip.x - 10f, tip.y + 7f)
            close()
        }
        drawPath(head, color = color)
    }
}

/**
 * All top-down vehicles are drawn facing +X (right); caller rotates around center to heading.
 */
private fun DrawScope.drawTopDownCyclist(center: Offset, isUser: Boolean) {
    val frameColor = if (isUser) BrandColors.Sunflower else BrandColors.GreenTint
    // Rear & front wheels along X
    drawRoundRect(
        color = Color(0xFF1A2220),
        topLeft = Offset(center.x - 17f, center.y - 2.5f),
        size = Size(12f, 5f),
        cornerRadius = CornerRadius(2.5f, 2.5f)
    )
    drawRoundRect(
        color = Color(0xFF1A2220),
        topLeft = Offset(center.x + 5f, center.y - 2.5f),
        size = Size(12f, 5f),
        cornerRadius = CornerRadius(2.5f, 2.5f)
    )
    // Frame bar
    drawLine(frameColor, Offset(center.x - 11f, center.y), Offset(center.x + 11f, center.y), strokeWidth = 4f, cap = StrokeCap.Round)
    // Handlebars perpendicular to heading
    drawLine(Color.White, Offset(center.x + 8f, center.y - 10f), Offset(center.x + 8f, center.y + 10f), strokeWidth = 3.5f, cap = StrokeCap.Round)
    // Rider shoulders & helmet
    drawOval(
        color = if (isUser) BrandColors.Forest else BrandColors.BlueAccent,
        topLeft = Offset(center.x - 6f, center.y - 9f),
        size = Size(12f, 18f)
    )
    drawCircle(
        color = if (isUser) BrandColors.Sunflower else Color.White,
        radius = 6.5f,
        center = Offset(center.x + 1f, center.y)
    )
    drawCircle(
        color = BrandColors.ForestDark,
        radius = 6.5f,
        center = Offset(center.x + 1f, center.y),
        style = Stroke(width = 1.8f)
    )
}

private fun DrawScope.drawTopDownCar(center: Offset) {
    // Soft shadow
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.24f),
        topLeft = Offset(center.x - 19f, center.y - 12f),
        size = Size(40f, 26f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    // Body
    drawRoundRect(
        color = CarBodyBlue,
        topLeft = Offset(center.x - 20f, center.y - 13f),
        size = Size(40f, 26f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(center.x - 20f, center.y - 13f),
        size = Size(40f, 26f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 2f)
    )
    // Windshield (+X front) and rear glass
    drawRoundRect(
        color = CarGlass,
        topLeft = Offset(center.x + 3f, center.y - 9f),
        size = Size(9f, 18f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawRoundRect(
        color = CarGlass.copy(alpha = 0.78f),
        topLeft = Offset(center.x - 13f, center.y - 8f),
        size = Size(6f, 16f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    // Headlights at front (+X)
    drawCircle(color = BrandColors.Sunflower, radius = 2.5f, center = Offset(center.x + 18f, center.y - 8f))
    drawCircle(color = BrandColors.Sunflower, radius = 2.5f, center = Offset(center.x + 18f, center.y + 8f))
}

private fun DrawScope.drawTopDownTram(center: Offset) {
    drawRoundRect(
        color = TramBodyRed,
        topLeft = Offset(center.x - 28f, center.y - 13f),
        size = Size(56f, 26f),
        cornerRadius = CornerRadius(7f, 7f)
    )
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(center.x - 28f, center.y - 13f),
        size = Size(56f, 26f),
        cornerRadius = CornerRadius(7f, 7f),
        style = Stroke(width = 2.2f)
    )
    // Front windshield + roof stripe + pantograph diamond
    drawRoundRect(
        color = CarGlass,
        topLeft = Offset(center.x + 16f, center.y - 9f),
        size = Size(8f, 18f),
        cornerRadius = CornerRadius(2.5f, 2.5f)
    )
    drawLine(Color(0xFFFFD8D6), Offset(center.x - 18f, center.y), Offset(center.x + 10f, center.y), strokeWidth = 4f)
    drawCircle(color = BrandColors.Sunflower, radius = 2.5f, center = Offset(center.x + 26f, center.y - 8f))
    drawCircle(color = BrandColors.Sunflower, radius = 2.5f, center = Offset(center.x + 26f, center.y + 8f))
}

private fun DrawScope.drawTopDownPedestrian(center: Offset) {
    drawOval(
        color = PedCoatOrange,
        topLeft = Offset(center.x - 7f, center.y - 11f),
        size = Size(14f, 22f)
    )
    drawOval(
        color = Color.White,
        topLeft = Offset(center.x - 7f, center.y - 11f),
        size = Size(14f, 22f),
        style = Stroke(width = 2f)
    )
    drawCircle(color = Color(0xFFFFDFC4), radius = 6f, center = Offset(center.x + 2f, center.y))
}
