package pl.rowerowymistrz.app.ui.intersections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.education.CompassDirection
import pl.rowerowymistrz.app.domain.education.DiagramParticipant
import pl.rowerowymistrz.app.domain.education.IntersectionDiagramSpec
import pl.rowerowymistrz.app.domain.education.IntersectionLayout
import pl.rowerowymistrz.app.domain.education.ParticipantKind
import pl.rowerowymistrz.app.domain.education.PriorityRoadPattern
import pl.rowerowymistrz.app.domain.education.TurnIntent
import pl.rowerowymistrz.app.ui.theme.BrandColors

private val GrassBg = Color(0xFFDCE8D5)
private val AsphaltColor = Color(0xFF434C4A)
private val LaneLineColor = Color(0xFFE6ECE8)
private val PriorityBandColor = Color(0xFFFFD166)
private val TramRailColor = Color(0xFF98A3A0)
private val CarColor = Color(0xFF3E8CB5)
private val TramColor = Color(0xFFD64545)
private val PedColor = Color(0xFFE58F35)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IntersectionDiagramCard(
    spec: IntersectionDiagramSpec,
    modifier: Modifier = Modifier
) {
    val accessibilitySummary = buildString {
        append("Schemat skrzyżowania. ")
        spec.signs.forEach { append("Znak ${it.code}. ") }
        spec.signals.forEach { append("Sygnalizator: ${it.stateLabelPl}. ") }
        spec.participants.forEach { append("${it.labelPl}: ${it.turn.labelPl}. ") }
    }

    Surface(
        color = BrandColors.White,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .aspectRatio(1.12f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GrassBg)
                    .semantics { contentDescription = accessibilitySummary }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIntersectionBase(spec)
                    drawPriorityHighlight(spec)
                    drawTramRailsIfNeeded(spec)
                    drawCrossings(spec)
                    drawParticipants(spec)
                }

                // Overlay legible sign & signal badges in Compose Text so text scales cleanly
                spec.signs.forEach { sign ->
                    val alignment = when (sign.approach) {
                        CompassDirection.SOUTH -> Alignment.BottomEnd
                        CompassDirection.WEST -> Alignment.BottomStart
                        CompassDirection.NORTH -> Alignment.TopStart
                        CompassDirection.EAST -> Alignment.TopEnd
                    }
                    Surface(
                        color = BrandColors.White,
                        shape = RoundedCornerShape(8.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(alignment)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = sign.code,
                            color = BrandColors.Ink,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                spec.signals.forEach { signal ->
                    Surface(
                        color = BrandColors.Ink,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "🚦 ${signal.stateLabelPl}",
                            color = BrandColors.Sunflower,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
                    ParticipantLegendChip(participant)
                }
            }
        }
    }
}

@Composable
private fun ParticipantLegendChip(participant: DiagramParticipant) {
    val dotColor = when {
        participant.isUserCyclist -> BrandColors.Sunflower
        participant.kind == ParticipantKind.CAR -> CarColor
        participant.kind == ParticipantKind.TRAM -> TramColor
        participant.kind == ParticipantKind.PEDESTRIAN -> PedColor
        else -> BrandColors.Forest
    }
    Surface(
        color = BrandColors.SoftCardBg,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = "${participant.labelPl} • ${participant.turn.labelPl}",
                color = BrandColors.Ink,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (participant.isUserCyclist) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

private fun DrawScope.drawIntersectionBase(spec: IntersectionDiagramSpec) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val roadW = minOf(w, h) * 0.28f
    val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)

    // Horizontal road
    drawRect(
        color = AsphaltColor,
        topLeft = Offset(0f, cy - roadW / 2f),
        size = Size(w, roadW)
    )
    // Vertical road (full for FOUR_WAY/ROUNDABOUT, bottom-only for T_JUNCTION)
    val vertTop = if (spec.layout == IntersectionLayout.T_JUNCTION) cy - roadW / 2f else 0f
    drawRect(
        color = AsphaltColor,
        topLeft = Offset(cx - roadW / 2f, vertTop),
        size = Size(roadW, h - vertTop)
    )

    // Dashed center lines outside intersection box
    drawLine(LaneLineColor, Offset(0f, cy), Offset(cx - roadW * 0.65f, cy), strokeWidth = 3f, pathEffect = dash)
    drawLine(LaneLineColor, Offset(cx + roadW * 0.65f, cy), Offset(w, cy), strokeWidth = 3f, pathEffect = dash)
    if (spec.layout != IntersectionLayout.T_JUNCTION) {
        drawLine(LaneLineColor, Offset(cx, 0f), Offset(cx, cy - roadW * 0.65f), strokeWidth = 3f, pathEffect = dash)
    }
    drawLine(LaneLineColor, Offset(cx, cy + roadW * 0.65f), Offset(cx, h), strokeWidth = 3f, pathEffect = dash)

    if (spec.layout == IntersectionLayout.ROUNDABOUT) {
        val outerR = roadW * 0.92f
        val innerR = roadW * 0.42f
        drawCircle(color = AsphaltColor, radius = outerR, center = Offset(cx, cy))
        drawCircle(color = GrassBg, radius = innerR, center = Offset(cx, cy))
        drawCircle(
            color = PriorityBandColor.copy(alpha = 0.7f),
            radius = (outerR + innerR) / 2f,
            center = Offset(cx, cy),
            style = Stroke(width = 4f, pathEffect = dash)
        )
    }
}

private fun DrawScope.drawPriorityHighlight(spec: IntersectionDiagramSpec) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    when (spec.priorityPattern) {
        PriorityRoadPattern.HORIZONTAL_MAIN -> {
            drawLine(
                color = PriorityBandColor.copy(alpha = 0.45f),
                start = Offset(0f, cy),
                end = Offset(w, cy),
                strokeWidth = 10f
            )
        }
        PriorityRoadPattern.VERTICAL_MAIN -> {
            drawLine(
                color = PriorityBandColor.copy(alpha = 0.45f),
                start = Offset(cx, 0f),
                end = Offset(cx, h),
                strokeWidth = 10f
            )
        }
        PriorityRoadPattern.BENT_SOUTH_TO_EAST -> {
            val path = Path().apply {
                moveTo(cx, h)
                lineTo(cx, cy)
                lineTo(w, cy)
            }
            drawPath(
                path = path,
                color = PriorityBandColor.copy(alpha = 0.65f),
                style = Stroke(width = 11f, cap = StrokeCap.Round)
            )
        }
        PriorityRoadPattern.NONE_EQUAL,
        PriorityRoadPattern.ROUNDABOUT_CIRCULATING -> Unit
    }
}

private fun DrawScope.drawTramRailsIfNeeded(spec: IntersectionDiagramSpec) {
    if (spec.participants.none { it.kind == ParticipantKind.TRAM }) return
    val cx = size.width / 2f
    drawLine(TramRailColor, Offset(cx - 7f, 0f), Offset(cx - 7f, size.height), strokeWidth = 2.5f)
    drawLine(TramRailColor, Offset(cx + 7f, 0f), Offset(cx + 7f, size.height), strokeWidth = 2.5f)
}

private fun DrawScope.drawCrossings(spec: IntersectionDiagramSpec) {
    if (!spec.hasPedestrianCrossingSouth) return
    val cx = size.width / 2f
    val cy = size.height / 2f
    val roadW = minOf(size.width, size.height) * 0.28f
    val yStart = cy + roadW * 0.62f
    val stripeCount = 5
    val stripeWidth = (roadW * 0.78f) / (stripeCount * 2 - 1)
    val startX = cx - roadW * 0.39f
    for (i in 0 until stripeCount) {
        drawRect(
            color = Color.White,
            topLeft = Offset(startX + i * stripeWidth * 2f, yStart),
            size = Size(stripeWidth, 18f)
        )
    }
}

private fun DrawScope.drawParticipants(spec: IntersectionDiagramSpec) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val roadW = minOf(w, h) * 0.28f
    val laneOffset = roadW * 0.24f

    spec.participants.forEach { p ->
        val pos = when (p.from) {
            CompassDirection.SOUTH -> Offset(cx + laneOffset, h * 0.80f)
            CompassDirection.NORTH -> Offset(cx - laneOffset, h * 0.20f)
            CompassDirection.WEST -> Offset(w * 0.20f, cy + laneOffset)
            CompassDirection.EAST -> Offset(w * 0.80f, cy - laneOffset)
        }

        // Draw direction arrow showing intended move
        val forwardVec = when (p.from) {
            CompassDirection.SOUTH -> Offset(0f, -1f)
            CompassDirection.NORTH -> Offset(0f, 1f)
            CompassDirection.WEST -> Offset(1f, 0f)
            CompassDirection.EAST -> Offset(-1f, 0f)
        }
        val rightVec = Offset(-forwardVec.y, forwardVec.x)
        val arrowMid = pos + forwardVec * 38f
        val arrowEnd = when (p.turn) {
            TurnIntent.STRAIGHT -> arrowMid + forwardVec * 28f
            TurnIntent.RIGHT -> arrowMid + rightVec * 28f
            TurnIntent.LEFT -> arrowMid - rightVec * 28f
        }
        val arrowColor = if (p.isUserCyclist) BrandColors.Sunflower else Color.White
        val path = Path().apply {
            moveTo(pos.x, pos.y)
            lineTo(arrowMid.x, arrowMid.y)
            lineTo(arrowEnd.x, arrowEnd.y)
        }
        drawPath(
            path = path,
            color = arrowColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )

        // Draw participant marker
        when (p.kind) {
            ParticipantKind.CYCLIST -> {
                drawCircle(
                    color = if (p.isUserCyclist) BrandColors.Sunflower else BrandColors.GreenTint,
                    radius = 18f,
                    center = pos
                )
                drawCircle(
                    color = BrandColors.ForestDark,
                    radius = 18f,
                    center = pos,
                    style = Stroke(width = 4f)
                )
                drawCircle(color = BrandColors.ForestDark, radius = 6f, center = pos)
            }
            ParticipantKind.CAR -> {
                drawRoundRect(
                    color = CarColor,
                    topLeft = Offset(pos.x - 18f, pos.y - 14f),
                    size = Size(36f, 28f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(pos.x - 18f, pos.y - 14f),
                    size = Size(36f, 28f),
                    cornerRadius = CornerRadius(7f, 7f),
                    style = Stroke(width = 2.5f)
                )
            }
            ParticipantKind.TRAM -> {
                drawRoundRect(
                    color = TramColor,
                    topLeft = Offset(pos.x - 15f, pos.y - 24f),
                    size = Size(30f, 48f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(pos.x - 15f, pos.y - 24f),
                    size = Size(30f, 48f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 2.5f)
                )
            }
            ParticipantKind.PEDESTRIAN -> {
                drawCircle(color = PedColor, radius = 13f, center = pos)
                drawCircle(color = Color.White, radius = 13f, center = pos, style = Stroke(width = 2.5f))
            }
        }
    }
}
