package pl.rowerowymistrz.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.progress.AchievementBadge
import pl.rowerowymistrz.app.domain.progress.BadgeKind
import pl.rowerowymistrz.app.ui.home.StudyModule
import pl.rowerowymistrz.app.ui.theme.BrandColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun HeroCyclistIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.clearAndSetSemantics {}) {
        val w = size.width
        val h = size.height

        // Warm glowing sun
        drawCircle(
            color = BrandColors.Sunflower.copy(alpha = 0.22f),
            radius = w * 0.25f,
            center = Offset(w * 0.78f, h * 0.28f)
        )
        drawCircle(
            color = BrandColors.Sunflower,
            radius = w * 0.14f,
            center = Offset(w * 0.78f, h * 0.28f)
        )

        // Rolling green hills
        val backHill = Path().apply {
            moveTo(0f, h * 0.78f)
            quadraticTo(w * 0.35f, h * 0.56f, w * 0.72f, h * 0.74f)
            quadraticTo(w * 0.88f, h * 0.80f, w, h * 0.70f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backHill, color = Color(0xFF1E7558))

        // Bike path ribbon
        drawRoundRect(
            color = Color(0xFF28916C),
            topLeft = Offset(0f, h * 0.80f),
            size = Size(w, h * 0.20f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawLine(
            color = Color(0xFF9BE7C4),
            start = Offset(w * 0.08f, h * 0.90f),
            end = Offset(w * 0.92f, h * 0.90f),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
            cap = StrokeCap.Round
        )

        // Stylized bicycle & kid rider in helmet
        val rearWheel = Offset(w * 0.28f, h * 0.76f)
        val frontWheel = Offset(w * 0.64f, h * 0.76f)
        val wheelR = w * 0.125f

        listOf(rearWheel, frontWheel).forEach { center ->
            drawCircle(color = Color(0xFF103E31), radius = wheelR, center = center)
            drawCircle(
                color = BrandColors.White,
                radius = wheelR,
                center = center,
                style = Stroke(width = 4.5f)
            )
            drawCircle(color = BrandColors.Sunflower, radius = wheelR * 0.28f, center = center)
        }

        // Frame
        val bottomBracket = Offset(w * 0.44f, h * 0.76f)
        val seatPost = Offset(w * 0.37f, h * 0.57f)
        val headTube = Offset(w * 0.56f, h * 0.56f)
        val frameStroke = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val framePath = Path().apply {
            moveTo(rearWheel.x, rearWheel.y)
            lineTo(bottomBracket.x, bottomBracket.y)
            lineTo(headTube.x, headTube.y)
            lineTo(seatPost.x, seatPost.y)
            close()
            moveTo(headTube.x, headTube.y)
            lineTo(frontWheel.x, frontWheel.y)
        }
        drawPath(framePath, color = BrandColors.Sunflower, style = frameStroke)

        // Handlebars
        drawLine(
            color = BrandColors.White,
            start = headTube,
            end = Offset(w * 0.54f, h * 0.49f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = BrandColors.White,
            start = Offset(w * 0.54f, h * 0.49f),
            end = Offset(w * 0.59f, h * 0.49f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )

        // Rider torso, arms, head & bright helmet
        val hip = Offset(w * 0.36f, h * 0.51f)
        val shoulder = Offset(w * 0.45f, h * 0.36f)
        drawLine(Color(0xFF70D6FF), hip, shoulder, strokeWidth = 10f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFD8BE), shoulder, Offset(w * 0.57f, h * 0.48f), strokeWidth = 5.5f, cap = StrokeCap.Round)

        val headCenter = Offset(w * 0.47f, h * 0.24f)
        drawCircle(color = Color(0xFFFFD8BE), radius = w * 0.068f, center = headCenter)
        // Bright protective helmet
        drawArc(
            color = BrandColors.Sunflower,
            startAngle = 185f,
            sweepAngle = 175f,
            useCenter = true,
            topLeft = Offset(headCenter.x - w * 0.08f, headCenter.y - w * 0.085f),
            size = Size(w * 0.16f, w * 0.14f)
        )
    }
}

@Composable
internal fun ModuleVectorIcon(
    module: StudyModule,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.clearAndSetSemantics {}) {
        val w = size.width
        val h = size.height
        when (module) {
            StudyModule.ROAD_SIGNS -> {
                // Warning triangle + blue bike sign duo
                val tri = Path().apply {
                    moveTo(w * 0.36f, h * 0.18f)
                    lineTo(w * 0.62f, h * 0.62f)
                    lineTo(w * 0.10f, h * 0.62f)
                    close()
                }
                drawPath(tri, color = BrandColors.Sunflower)
                drawPath(tri, color = BrandColors.ErrorInk, style = Stroke(width = 4.5f, join = StrokeJoin.Round))

                drawCircle(
                    color = BrandColors.BlueAccent,
                    radius = w * 0.22f,
                    center = Offset(w * 0.68f, h * 0.64f)
                )
                drawCircle(
                    color = BrandColors.White,
                    radius = w * 0.22f,
                    center = Offset(w * 0.68f, h * 0.64f),
                    style = Stroke(width = 2.5f)
                )
                drawCircle(
                    color = BrandColors.White,
                    radius = w * 0.07f,
                    center = Offset(w * 0.68f, h * 0.64f),
                    style = Stroke(width = 2f)
                )
            }
            StudyModule.INTERSECTIONS -> {
                // Mini top-down junction
                drawRoundRect(
                    color = Color(0xFF3E4E4A),
                    topLeft = Offset(w * 0.34f, h * 0.12f),
                    size = Size(w * 0.32f, h * 0.76f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF3E4E4A),
                    topLeft = Offset(w * 0.12f, h * 0.34f),
                    size = Size(w * 0.76f, h * 0.32f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawCircle(color = BrandColors.Sunflower, radius = w * 0.09f, center = Offset(w * 0.56f, h * 0.72f))
                drawCircle(color = Color(0xFF56B4E9), radius = w * 0.08f, center = Offset(w * 0.28f, h * 0.56f))
            }
            StudyModule.PRACTICE_TEST -> {
                // Quiz card with golden star
                drawRoundRect(
                    color = BrandColors.White,
                    topLeft = Offset(w * 0.20f, h * 0.14f),
                    size = Size(w * 0.60f, h * 0.72f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = BrandColors.AmberAccent,
                    topLeft = Offset(w * 0.20f, h * 0.14f),
                    size = Size(w * 0.60f, h * 0.72f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 3f)
                )
                drawStar(
                    center = Offset(w * 0.50f, h * 0.44f),
                    outerRadius = w * 0.17f,
                    innerRadius = w * 0.08f,
                    color = BrandColors.Sunflower
                )
                drawLine(
                    color = BrandColors.Forest,
                    start = Offset(w * 0.32f, h * 0.70f),
                    end = Offset(w * 0.68f, h * 0.70f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
internal fun AchievementBadgeSticker(
    badge: AchievementBadge,
    modifier: Modifier = Modifier
) {
    val bg = if (badge.unlocked) BrandColors.YellowTint else BrandColors.SignPlateBg
    val border = if (badge.unlocked) BrandColors.Sunflower else BrandColors.CardBorder
    val iconColor = if (badge.unlocked) BrandColors.ForestDark else Color(0xFF9AA8A3)

    Surface(
        color = bg,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .width(126.dp)
            .border(1.5.dp, border, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (badge.unlocked) BrandColors.Sunflower else Color(0xFFE1E8E5)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(28.dp).clearAndSetSemantics {}) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension * 0.42f
                    when (badge.kind) {
                        BadgeKind.FIRST_LESSON,
                        BadgeKind.ALL_LESSONS -> {
                            drawRoundRect(
                                color = iconColor,
                                topLeft = Offset(size.width * 0.22f, size.height * 0.18f),
                                size = Size(size.width * 0.56f, size.height * 0.64f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawLine(
                                color = Color.White,
                                start = Offset(size.width * 0.36f, size.height * 0.40f),
                                end = Offset(size.width * 0.64f, size.height * 0.40f),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color.White,
                                start = Offset(size.width * 0.36f, size.height * 0.56f),
                                end = Offset(size.width * 0.58f, size.height * 0.56f),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                        }
                        BadgeKind.SIGNS_15,
                        BadgeKind.SIGNS_50 -> {
                            val tri = Path().apply {
                                moveTo(c.x, c.y - r)
                                lineTo(c.x + r, c.y + r * 0.8f)
                                lineTo(c.x - r, c.y + r * 0.8f)
                                close()
                            }
                            drawPath(tri, color = Color.White)
                            drawPath(tri, color = iconColor, style = Stroke(width = 4f, join = StrokeJoin.Round))
                        }
                        BadgeKind.INTERSECTIONS_3,
                        BadgeKind.INTERSECTIONS_ALL -> {
                            drawCircle(color = iconColor, radius = r * 0.9f, center = c, style = Stroke(width = 3.5f))
                            drawLine(iconColor, Offset(c.x, c.y - r * 0.9f), Offset(c.x, c.y + r * 0.9f), strokeWidth = 3f)
                            drawLine(iconColor, Offset(c.x - r * 0.9f, c.y), Offset(c.x + r * 0.9f, c.y), strokeWidth = 3f)
                        }
                        BadgeKind.TEST_STAR -> {
                            drawStar(c, r, r * 0.46f, iconColor)
                        }
                    }
                }
            }
            Text(
                text = badge.titlePl,
                color = if (badge.unlocked) BrandColors.Ink else BrandColors.MutedInk,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (badge.unlocked) "Odblokowano!" else badge.requirementPl,
                color = if (badge.unlocked) BrandColors.Forest else BrandColors.MutedInk,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun CelebrationStarBurst(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.clearAndSetSemantics {}) {
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = BrandColors.Sunflower.copy(alpha = 0.22f), radius = size.minDimension * 0.48f, center = c)
        drawStar(
            center = c,
            outerRadius = size.minDimension * 0.36f,
            innerRadius = size.minDimension * 0.17f,
            color = BrandColors.Sunflower
        )
    }
}

private fun DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path()
    for (i in 0 until 10) {
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}
