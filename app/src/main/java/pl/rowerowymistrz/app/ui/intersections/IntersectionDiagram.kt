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
import kotlin.math.roundToInt
import kotlin.math.sin

private val DioramaSkyTop = Color(0xFFDDF2FF)
private val DioramaSkyBottom = Color(0xFFF3FAFE)
private val SlabEarthFront = Color(0xFF8C6E54)
private val SlabEarthSide = Color(0xFF735842)
private val ParkGrassTop = Color(0xFFAEE08E)
private val SidewalkTop = Color(0xFFE7EDF1)
private val CurbWallFront = Color(0xFFC0CCD4)
private val CurbWallSide = Color(0xFFAAB8C1)
private val AsphaltSurface = Color(0xFF434E52)
private val AsphaltCenterTint = Color(0xFF3B4549)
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
 * 2.5D tilted isometric projector keeping SOUTH at bottom, NORTH at top, WEST on left, EAST on right.
 */
private class IsoProjector(
    private val centerX: Float,
    private val centerY: Float,
    private val scale: Float
) {
    private val cosYaw = 0.96126f // ~16 deg yaw
    private val sinYaw = 0.27564f
    private val pitchY = 0.62f
    private val heightScale = 0.85f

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
        append("Izometryczny schemat skrzyżowania. ")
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
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .aspectRatio(1.06f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(DioramaSkyTop, DioramaSkyBottom)))
                    .border(1.5.dp, BrandColors.Sky, RoundedCornerShape(18.dp))
                    .semantics { contentDescription = accessibilitySummary }
            ) {
                val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
                val iso = remember(widthPx, heightPx) {
                    IsoProjector(
                        centerX = widthPx * 0.50f,
                        centerY = heightPx * 0.54f,
                        scale = minOf(widthPx, heightPx) * 0.37f
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIsometricDioramaBase(iso, spec)
                    drawPriorityHighlights(iso, spec)
                    drawTramRails(iso, spec)
                    drawCrossingsAndStopLines(iso, spec)
                    drawSceneryAndSignPosts(iso, spec)
                    drawTrajectoriesAnd3DParticipants(
                        iso = iso,
                        spec = spec,
                        revealSolution = revealSolution,
                        activeIds = activeIds,
                        completedIds = completedIds,
                        phaseT = phaseProgress.value
                    )
                }

                // Overlay crisp SVG road signs anchored near their 3D poles
                spec.signs.forEach { sign ->
                    val polePos = signPoleWorldPos(sign.approach)
                    val anchor = iso.project(polePos.x, polePos.y, 0.25f)
                    RoadsideSignBadge(
                        sign = sign,
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (anchor.x - 26.dp.toPx()).roundToInt().coerceIn(8, (widthPx - 70.dp.toPx()).roundToInt().coerceAtLeast(8)),
                                y = (anchor.y - 34.dp.toPx()).roundToInt().coerceIn(8, (heightPx - 68.dp.toPx()).roundToInt().coerceAtLeast(8))
                            )
                        }
                    )
                }

                // Overlay crisp 3D traffic light box anchored near its pole
                spec.signals.forEach { signal ->
                    val poleTop = iso.project(signPoleWorldPos(signal.approach).x, signPoleWorldPos(signal.approach).y, 0.26f)
                    TrafficLightMastBadge(
                        signal = signal,
                        modifier = Modifier.offset {
                            IntOffset(
                                x = (poleTop.x - 24.dp.toPx()).roundToInt().coerceIn(8, (widthPx - 66.dp.toPx()).roundToInt().coerceAtLeast(8)),
                                y = (poleTop.y - 36.dp.toPx()).roundToInt().coerceIn(8, (heightPx - 68.dp.toPx()).roundToInt().coerceAtLeast(8))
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

private fun signPoleWorldPos(approach: CompassDirection): Offset {
    return when (approach) {
        CompassDirection.SOUTH -> Offset(0.46f, 0.56f)
        CompassDirection.WEST -> Offset(-0.58f, 0.46f)
        CompassDirection.NORTH -> Offset(-0.46f, -0.56f)
        CompassDirection.EAST -> Offset(0.58f, -0.46f)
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
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.5.dp, BrandColors.CardBorder),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            codes.forEach { singleCode ->
                val assetKey = RoadSignSvgAssets.pathFor(singleCode)
                if (assetKey != null) {
                    RoadSignSvg(
                        assetKey = assetKey,
                        contentDescription = "Znak $singleCode",
                        plateColor = BrandColors.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Text(
                text = sign.code,
                color = BrandColors.Ink,
                fontSize = 9.sp,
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
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.5.dp, Color(0xFF455752)),
        shadowElevation = 4.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                    SignalLamp(color = if (!signal.isGreen) Color(0xFFFF4D4F) else Color(0xFF4D2424))
                    SignalLamp(color = Color(0xFF4A3D1D))
                    SignalLamp(color = if (signal.isGreen) Color(0xFF2FD16B) else Color(0xFF1E402B))
                }
                if (signal.hasGreenArrowRight) {
                    Box(
                        modifier = Modifier
                            .size(15.dp)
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
            Text(
                text = if (signal.hasGreenArrowRight) "S-2" else "S-1",
                color = BrandColors.Sunflower,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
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
    // South-facing front wall (y = maxY)
    drawIsoQuad(
        iso,
        WorldPoint(minX, maxY, baseZ),
        WorldPoint(maxX, maxY, baseZ),
        WorldPoint(maxX, maxY, topZ),
        WorldPoint(minX, maxY, topZ),
        southWallColor
    )
    // East-facing side wall (x = maxX)
    drawIsoQuad(
        iso,
        WorldPoint(maxX, minY, baseZ),
        WorldPoint(maxX, maxY, baseZ),
        WorldPoint(maxX, maxY, topZ),
        WorldPoint(maxX, minY, topZ),
        eastWallColor
    )
    // Top face
    drawIsoQuad(
        iso,
        WorldPoint(minX, minY, topZ),
        WorldPoint(maxX, minY, topZ),
        WorldPoint(maxX, maxY, topZ),
        WorldPoint(minX, maxY, topZ),
        topColor
    )
}

private fun DrawScope.drawIsometricDioramaBase(iso: IsoProjector, spec: IntersectionDiagramSpec) {
    val roadHalf = 0.28f
    val curbPad = 0.08f
    val blockEdge = roadHalf + curbPad
    val slabDepth = -0.10f
    val curbHeight = 0.032f

    // 1. 3D Tabletop Diorama Base Slab [-1..1] x [-1..1]
    drawIsoExtrudedBlock(
        iso = iso,
        minX = -1.0f,
        maxX = 1.0f,
        minY = -1.0f,
        maxY = 1.0f,
        baseZ = slabDepth,
        topZ = 0f,
        topColor = AsphaltSurface,
        southWallColor = SlabEarthFront,
        eastWallColor = SlabEarthSide
    )

    // Subtle darker center junction asphalt patch
    drawIsoQuad(
        iso,
        WorldPoint(-roadHalf, -roadHalf, 0f),
        WorldPoint(roadHalf, -roadHalf, 0f),
        WorldPoint(roadHalf, roadHalf, 0f),
        WorldPoint(-roadHalf, roadHalf, 0f),
        AsphaltCenterTint
    )

    // 2. Raised 3D Sidewalk + Grass Park Corner Blocks
    if (spec.layout == IntersectionLayout.T_JUNCTION) {
        // Full northern park strip (since there is no north road leg)
        drawIsoExtrudedBlock(
            iso, -1.0f, 1.0f, -1.0f, -roadHalf,
            baseZ = 0f, topZ = curbHeight,
            topColor = SidewalkTop, southWallColor = CurbWallFront, eastWallColor = CurbWallSide
        )
        drawIsoQuad(
            iso,
            WorldPoint(-0.97f, -0.97f, curbHeight + 0.002f),
            WorldPoint(0.97f, -0.97f, curbHeight + 0.002f),
            WorldPoint(0.97f, -blockEdge, curbHeight + 0.002f),
            WorldPoint(-0.97f, -blockEdge, curbHeight + 0.002f),
            ParkGrassTop
        )
    } else {
        // NW park block
        drawParkCornerBlock(iso, -1.0f, -roadHalf, -1.0f, -roadHalf, -blockEdge, -blockEdge, isWest = true, isNorth = true, curbHeight = curbHeight)
        // NE park block
        drawParkCornerBlock(iso, roadHalf, 1.0f, -1.0f, -roadHalf, blockEdge, -blockEdge, isWest = false, isNorth = true, curbHeight = curbHeight)
    }
    // SW park block
    drawParkCornerBlock(iso, -1.0f, -roadHalf, roadHalf, 1.0f, -blockEdge, blockEdge, isWest = true, isNorth = false, curbHeight = curbHeight)
    // SE park block
    drawParkCornerBlock(iso, roadHalf, 1.0f, roadHalf, 1.0f, blockEdge, blockEdge, isWest = false, isNorth = false, curbHeight = curbHeight)

    // 3. Roundabout asphalt ring & 3D central landscaped island
    if (spec.layout == IntersectionLayout.ROUNDABOUT) {
        val outerR = 0.56f
        val innerR = 0.25f
        drawIsoDisc(iso, 0f, 0f, 0.001f, outerR, AsphaltCenterTint)
        drawIsoRingOutline(iso, 0f, 0f, 0.003f, (outerR + innerR) / 2f, MarkingWhite.copy(alpha = 0.6f), dashed = true)

        // 3D central island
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
        drawIsoTree(iso, 0f, 0f, curbHeight + 0.014f, scale = 0.85f)
    }

    // 4. Road lane dashed center lines
    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
    val gap = if (spec.layout == IntersectionLayout.ROUNDABOUT) 0.58f else 0.36f
    drawIsoLine(iso, WorldPoint(-0.96f, 0f, 0.002f), WorldPoint(-gap, 0f, 0.002f), MarkingWhite, 2.8f, dash)
    drawIsoLine(iso, WorldPoint(gap, 0f, 0.002f), WorldPoint(0.96f, 0f, 0.002f), MarkingWhite, 2.8f, dash)
    if (spec.layout != IntersectionLayout.T_JUNCTION) {
        drawIsoLine(iso, WorldPoint(0f, -0.96f, 0.002f), WorldPoint(0f, -gap, 0.002f), MarkingWhite, 2.8f, dash)
    }
    drawIsoLine(iso, WorldPoint(0f, gap, 0.002f), WorldPoint(0f, 0.96f, 0.002f), MarkingWhite, 2.8f, dash)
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
    val gMinX = if (isWest) minX + 0.02f else grassEdgeX
    val gMaxX = if (isWest) grassEdgeX else maxX - 0.02f
    val gMinY = if (isNorth) minY + 0.02f else grassEdgeY
    val gMaxY = if (isNorth) grassEdgeY else maxY - 0.02f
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
            drawIsoLine(iso, WorldPoint(-0.98f, -edge, 0.004f), WorldPoint(0.98f, -edge, 0.004f), PriorityGold, 4.5f)
            drawIsoLine(iso, WorldPoint(-0.98f, edge, 0.004f), WorldPoint(0.98f, edge, 0.004f), PriorityGold, 4.5f)
        }
        PriorityRoadPattern.VERTICAL_MAIN -> {
            drawIsoLine(iso, WorldPoint(-edge, -0.98f, 0.004f), WorldPoint(-edge, 0.98f, 0.004f), PriorityGold, 4.5f)
            drawIsoLine(iso, WorldPoint(edge, -0.98f, 0.004f), WorldPoint(edge, 0.98f, 0.004f), PriorityGold, 4.5f)
        }
        PriorityRoadPattern.BENT_SOUTH_TO_EAST -> {
            val outer = listOf(
                iso.project(-edge, 0.98f, 0.004f),
                iso.project(-edge, -edge, 0.004f),
                iso.project(0.98f, -edge, 0.004f)
            )
            val inner = listOf(
                iso.project(edge, 0.98f, 0.004f),
                iso.project(edge, edge, 0.004f),
                iso.project(0.98f, edge, 0.004f)
            )
            listOf(outer, inner).forEach { pts ->
                val path = Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    lineTo(pts[1].x, pts[1].y)
                    lineTo(pts[2].x, pts[2].y)
                }
                drawPath(path, PriorityGold, style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        PriorityRoadPattern.NONE_EQUAL,
        PriorityRoadPattern.ROUNDABOUT_CIRCULATING -> Unit
    }
}

private fun DrawScope.drawTramRails(iso: IsoProjector, spec: IntersectionDiagramSpec) {
    if (spec.participants.none { it.kind == ParticipantKind.TRAM }) return
    var y = -0.94f
    while (y <= 0.94f) {
        drawIsoLine(iso, WorldPoint(-0.06f, y, 0.002f), WorldPoint(0.06f, y, 0.002f), Color(0xFF5D666A), 3f)
        y += 0.11f
    }
    drawIsoLine(iso, WorldPoint(-0.04f, -0.98f, 0.004f), WorldPoint(-0.04f, 0.98f, 0.004f), Color(0xFFC2CDD1), 2.8f)
    drawIsoLine(iso, WorldPoint(0.04f, -0.98f, 0.004f), WorldPoint(0.04f, 0.98f, 0.004f), Color(0xFFC2CDD1), 2.8f)
}

private fun DrawScope.drawCrossingsAndStopLines(iso: IsoProjector, spec: IntersectionDiagramSpec) {
    val hasStopSouth = spec.signs.any { it.approach == CompassDirection.SOUTH && it.code.contains("B-20") } ||
        spec.signals.any { it.approach == CompassDirection.SOUTH }
    val hasYieldSouth = spec.signs.any { it.approach == CompassDirection.SOUTH && it.code.contains("A-7") }

    val stopY = 0.35f
    if (hasStopSouth) {
        drawIsoLine(iso, WorldPoint(0.02f, stopY, 0.004f), WorldPoint(0.25f, stopY, 0.004f), MarkingWhite, 5f)
    } else if (hasYieldSouth) {
        drawIsoLine(
            iso,
            WorldPoint(0.02f, stopY, 0.004f),
            WorldPoint(0.25f, stopY, 0.004f),
            MarkingWhite,
            4f,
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

    // Put lush 3D trees in corners that aren't occupied by a sign post
    if (CompassDirection.NORTH !in signedApproaches) {
        drawIsoTree(iso, -0.74f, -0.72f, curbZ, scale = 1.0f)
    }
    if (CompassDirection.EAST !in signedApproaches) {
        drawIsoTree(iso, 0.74f, -0.72f, curbZ, scale = 0.95f)
    }
    if (CompassDirection.WEST !in signedApproaches) {
        drawIsoTree(iso, -0.74f, 0.74f, curbZ, scale = 0.95f)
    }
    if (CompassDirection.SOUTH !in signedApproaches) {
        drawIsoTree(iso, 0.76f, 0.74f, curbZ, scale = 0.9f)
    }

    // Draw 3D signpost poles at signed/signaled approaches
    signedApproaches.forEach { approach ->
        val pos = signPoleWorldPos(approach)
        val base = iso.project(pos.x, pos.y, curbZ)
        val top = iso.project(pos.x, pos.y, 0.25f)
        drawOval(
            color = Color.Black.copy(alpha = 0.18f),
            topLeft = Offset(base.x - 8f, base.y - 4f),
            size = Size(16f, 8f)
        )
        drawLine(Color(0xFF6B7B82), base, top, strokeWidth = 5f, cap = StrokeCap.Round)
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
        topLeft = Offset(shadowCenter.x - 16f * scale, shadowCenter.y - 8f * scale),
        size = Size(32f * scale, 16f * scale)
    )
    val trunkBottom = iso.project(wx, wy, baseZ)
    val trunkTop = iso.project(wx, wy, baseZ + 0.07f * scale)
    drawLine(TreeTrunk, trunkBottom, trunkTop, strokeWidth = 6f * scale, cap = StrokeCap.Round)

    val canopyLow = iso.project(wx, wy, baseZ + 0.11f * scale)
    val canopyHigh = iso.project(wx, wy, baseZ + 0.16f * scale)
    drawCircle(color = TreeLeafDark, radius = 15f * scale, center = canopyLow)
    drawCircle(color = TreeLeafLight, radius = 12f * scale, center = canopyHigh)
}

private fun DrawScope.drawTrajectoriesAnd3DParticipants(
    iso: IsoProjector,
    spec: IntersectionDiagramSpec,
    revealSolution: Boolean,
    activeIds: Set<String>,
    completedIds: Set<String>,
    phaseT: Float
) {
    val curves = spec.participants.associate { p -> p.id to worldCurveFor(p, spec) }

    // 1. Projected smooth trajectory curves on the road surface
    spec.participants.forEach { p ->
        val curve = curves.getValue(p.id)
        val isActive = p.id in activeIds
        val lineColor = when {
            p.isUserCyclist -> PriorityGold
            isActive -> Color(0xFF4BE88D)
            else -> Color.White.copy(alpha = 0.85f)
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
                width = if (isActive || p.isUserCyclist) 5f else 3.6f,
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

    // 2. Depth-sort 3D participants back-to-front by screen Y for proper isometric occlusion!
    val positioned = spec.participants.map { p ->
        val curve = curves.getValue(p.id)
        val t = when {
            !revealSolution -> 0f
            p.id in completedIds -> 1f
            p.id in activeIds -> phaseT
            else -> 0f
        }
        val pos = evalWorldCurve(curve, t)
        val heading = worldTangentAngle(curve, t)
        val depthScreenY = iso.project(pos.x, pos.y, 0f).y
        Triple(p, pos to heading, depthScreenY)
    }.sortedBy { it.third }

    positioned.forEach { (p, posHeading, _) ->
        val (worldPos, headingRad) = posHeading
        val isActive = revealSolution && p.id in activeIds
        val groundCenter = iso.project(worldPos.x, worldPos.y, 0.005f)
        if (p.isUserCyclist || isActive) {
            drawOval(
                color = (if (isActive) Color(0xFF39E67A) else PriorityGold).copy(alpha = 0.30f),
                topLeft = Offset(groundCenter.x - 24f, groundCenter.y - 14f),
                size = Size(48f, 28f)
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
            start = Offset(0f, -0.76f),
            control = Offset(0f, 0f),
            end = Offset(0f, 0.78f)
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
                start = Offset(lane * 0.85f, 0.78f),
                control = Offset(lane * 0.95f, ringR * 0.98f),
                end = Offset(ringR * 0.92f, lane * 0.25f)
            )
        }
    }

    return when (p.from) {
        CompassDirection.SOUTH -> {
            val s = Offset(lane, 0.76f)
            when (p.turn) {
                TurnIntent.STRAIGHT -> WorldCurve(s, Offset(lane, 0f), Offset(lane, -0.78f))
                TurnIntent.RIGHT -> WorldCurve(s, Offset(lane, lane), Offset(0.78f, lane))
                TurnIntent.LEFT -> WorldCurve(s, Offset(lane, -lane), Offset(-0.78f, -lane))
            }
        }
        CompassDirection.NORTH -> {
            val s = Offset(-lane, -0.76f)
            when (p.turn) {
                TurnIntent.STRAIGHT -> WorldCurve(s, Offset(-lane, 0f), Offset(-lane, 0.78f))
                TurnIntent.RIGHT -> WorldCurve(s, Offset(-lane, -lane), Offset(-0.78f, -lane))
                TurnIntent.LEFT -> WorldCurve(s, Offset(-lane, lane), Offset(0.78f, lane))
            }
        }
        CompassDirection.WEST -> {
            val s = Offset(-0.76f, lane)
            when (p.turn) {
                TurnIntent.STRAIGHT -> WorldCurve(s, Offset(0f, lane), Offset(0.78f, lane))
                TurnIntent.RIGHT -> WorldCurve(s, Offset(-lane, lane), Offset(-lane, 0.78f))
                TurnIntent.LEFT -> WorldCurve(s, Offset(lane, lane), Offset(lane, -0.78f))
            }
        }
        CompassDirection.EAST -> {
            val s = Offset(0.76f, -lane)
            when (p.turn) {
                TurnIntent.STRAIGHT -> WorldCurve(s, Offset(0f, -lane), Offset(-0.78f, -lane))
                TurnIntent.RIGHT -> WorldCurve(s, Offset(lane, -lane), Offset(lane, -0.78f))
                TurnIntent.LEFT -> WorldCurve(s, Offset(-lane, -lane), Offset(-lane, 0.78f))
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
        val p0 = pt(4f, 0f)
        val p1 = pt(-9f, -6f)
        val p2 = pt(-6f, 0f)
        val p3 = pt(-9f, 6f)
        moveTo(p0.x, p0.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(head, color = color)
}

/**
 * Draws an oriented 3D isometric box in world space, sorting side faces automatically by screen Y.
 */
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
    drawOval(color = Color.Black.copy(alpha = 0.25f), topLeft = Offset(shadow.x - 18f, shadow.y - 10f), size = Size(36f, 20f))

    // Lower body
    drawOrientedIsoBox(
        iso = iso, cx = wx, cy = wy, headingRad = headingRad,
        halfLen = 0.115f, halfWid = 0.068f, baseZ = 0.012f, topZ = 0.062f,
        topColor = CarTopBlue, wallColorA = CarSideBlue, wallColorB = Color(0xFF1F5D8C)
    )
    // Cabin roof
    drawOrientedIsoBox(
        iso = iso, cx = wx - cos(headingRad) * 0.012f, cy = wy - sin(headingRad) * 0.012f, headingRad = headingRad,
        halfLen = 0.065f, halfWid = 0.056f, baseZ = 0.062f, topZ = 0.105f,
        topColor = CarRoofBlue, wallColorA = CarGlass, wallColorB = Color(0xFFA2D4F5)
    )
    // Headlights at front
    val ch = cos(headingRad)
    val sh = sin(headingRad)
    val hl1 = iso.project(wx + 0.115f * ch - 0.04f * sh, wy + 0.115f * sh + 0.04f * ch, 0.04f)
    val hl2 = iso.project(wx + 0.115f * ch + 0.04f * sh, wy + 0.115f * sh - 0.04f * ch, 0.04f)
    drawCircle(PriorityGold, 2.8f, hl1)
    drawCircle(PriorityGold, 2.8f, hl2)
}

private fun DrawScope.drawIsoTram(iso: IsoProjector, wx: Float, wy: Float, headingRad: Float) {
    val shadow = iso.project(wx, wy, 0.003f)
    drawOval(color = Color.Black.copy(alpha = 0.25f), topLeft = Offset(shadow.x - 18f, shadow.y - 14f), size = Size(36f, 28f))

    drawOrientedIsoBox(
        iso = iso, cx = wx, cy = wy, headingRad = headingRad,
        halfLen = 0.175f, halfWid = 0.068f, baseZ = 0.014f, topZ = 0.115f,
        topColor = TramTopRed, wallColorA = TramSideRed, wallColorB = Color(0xFF912722)
    )
    // Cream roof stripe / AC unit
    drawOrientedIsoBox(
        iso = iso, cx = wx, cy = wy, headingRad = headingRad,
        halfLen = 0.12f, halfWid = 0.040f, baseZ = 0.115f, topZ = 0.132f,
        topColor = Color(0xFFFFEFEA), wallColorA = Color(0xFFE3C8C2), wallColorB = Color(0xFFCBB0AA)
    )
    val ch = cos(headingRad)
    val sh = sin(headingRad)
    val hl1 = iso.project(wx + 0.175f * ch - 0.04f * sh, wy + 0.175f * sh + 0.04f * ch, 0.045f)
    val hl2 = iso.project(wx + 0.175f * ch + 0.04f * sh, wy + 0.175f * sh - 0.04f * ch, 0.045f)
    drawCircle(PriorityGold, 3f, hl1)
    drawCircle(PriorityGold, 3f, hl2)
}

private fun DrawScope.drawIsoCyclist(
    iso: IsoProjector,
    wx: Float,
    wy: Float,
    headingRad: Float,
    isUser: Boolean
) {
    val shadow = iso.project(wx, wy, 0.003f)
    drawOval(color = Color.Black.copy(alpha = 0.22f), topLeft = Offset(shadow.x - 13f, shadow.y - 7f), size = Size(26f, 14f))

    val ch = cos(headingRad)
    val sh = sin(headingRad)
    val rearWheel = iso.project(wx - 0.055f * ch, wy - 0.055f * sh, 0.025f)
    val frontWheel = iso.project(wx + 0.055f * ch, wy + 0.055f * sh, 0.025f)
    val frameColor = if (isUser) PriorityGold else BrandColors.GreenTint

    drawCircle(Color(0xFF1A2220), 6.2f, rearWheel)
    drawCircle(Color.White, 6.2f, rearWheel, style = Stroke(1.6f))
    drawCircle(Color(0xFF1A2220), 6.2f, frontWheel)
    drawCircle(Color.White, 6.2f, frontWheel, style = Stroke(1.6f))

    val frameCenter = iso.project(wx, wy, 0.045f)
    val handleCenter = iso.project(wx + 0.045f * ch, wy + 0.045f * sh, 0.068f)
    drawLine(frameColor, rearWheel, frameCenter, strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(frameColor, frameCenter, handleCenter, strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawLine(frameColor, handleCenter, frontWheel, strokeWidth = 3.5f, cap = StrokeCap.Round)

    // Handlebars
    val hL = iso.project(wx + 0.045f * ch - 0.04f * sh, wy + 0.045f * sh + 0.04f * ch, 0.072f)
    val hR = iso.project(wx + 0.045f * ch + 0.04f * sh, wy + 0.045f * sh - 0.04f * ch, 0.072f)
    drawLine(Color.White, hL, hR, strokeWidth = 3f, cap = StrokeCap.Round)

    // Rider torso & bright yellow helmet
    val torso = iso.project(wx - 0.01f * ch, wy - 0.01f * sh, 0.078f)
    val head = iso.project(wx + 0.005f * ch, wy + 0.005f * sh, 0.118f)
    drawCircle(if (isUser) BrandColors.Forest else BrandColors.BlueAccent, 7.5f, torso)
    drawCircle(if (isUser) PriorityGold else Color.White, 6.5f, head)
    drawCircle(BrandColors.ForestDark, 6.5f, head, style = Stroke(1.8f))
}

private fun DrawScope.drawIsoPedestrian(iso: IsoProjector, wx: Float, wy: Float) {
    val shadow = iso.project(wx, wy, 0.003f)
    drawOval(color = Color.Black.copy(alpha = 0.22f), topLeft = Offset(shadow.x - 9f, shadow.y - 5f), size = Size(18f, 10f))

    val legs = iso.project(wx, wy, 0.025f)
    val torso = iso.project(wx, wy, 0.065f)
    val head = iso.project(wx, wy, 0.105f)
    drawLine(Color(0xFF284866), shadow, torso, strokeWidth = 5f, cap = StrokeCap.Round)
    drawCircle(PedOrange, 7f, torso)
    drawCircle(Color.White, 7f, torso, style = Stroke(1.6f))
    drawCircle(PedSkin, 5.2f, head)
    drawCircle(BrandColors.Ink, 5.2f, head, style = Stroke(1.2f))
    // Keep legs variable used cleanly for stride visual
    drawCircle(Color(0xFF284866), 2.5f, legs)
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
