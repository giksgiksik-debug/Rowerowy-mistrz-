package pl.rowerowymistrz.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.R
import pl.rowerowymistrz.app.domain.progress.AchievementBadge
import pl.rowerowymistrz.app.domain.progress.BadgeKind
import pl.rowerowymistrz.app.ui.home.StudyModule
import pl.rowerowymistrz.app.ui.theme.BrandColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun HeroCyclistIllustration(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.hero_cyclist_3d),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.clearAndSetSemantics {}
    )
}

@Composable
internal fun ModuleVectorIcon(
    module: StudyModule,
    modifier: Modifier = Modifier
) {
    if (module == StudyModule.ROAD_SIGNS) {
        Image(
            painter = painterResource(id = R.drawable.module_signs_3d),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .fillMaxSize()
                .clearAndSetSemantics {}
        )
        return
    }

    Canvas(modifier = modifier.padding(6.dp).clearAndSetSemantics {}) {
        val w = size.width
        val h = size.height
        when (module) {
            StudyModule.ROAD_SIGNS -> Unit
            StudyModule.INTERSECTIONS -> {
                // Glossy 3D isometric junction tile
                val slab = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.90f, h * 0.42f)
                    lineTo(w * 0.50f, h * 0.72f)
                    lineTo(w * 0.10f, h * 0.42f)
                    close()
                }
                val earthLeft = Path().apply {
                    moveTo(w * 0.10f, h * 0.42f)
                    lineTo(w * 0.50f, h * 0.72f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.10f, h * 0.56f)
                    close()
                }
                val earthRight = Path().apply {
                    moveTo(w * 0.50f, h * 0.72f)
                    lineTo(w * 0.90f, h * 0.42f)
                    lineTo(w * 0.90f, h * 0.56f)
                    lineTo(w * 0.50f, h * 0.86f)
                    close()
                }
                drawPath(earthLeft, color = Color(0xFF7B5D45))
                drawPath(earthRight, color = Color(0xFF937359))
                drawPath(
                    slab,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF4F5D62), Color(0xFF344044)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )
                // Green park triangles on corners
                val northCorner = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.64f, h * 0.26f)
                    lineTo(w * 0.50f, h * 0.36f)
                    lineTo(w * 0.36f, h * 0.26f)
                    close()
                }
                drawPath(northCorner, color = Color(0xFF72C96B))
                // Mini crosswalk stripes
                drawLine(Color.White, Offset(w * 0.42f, h * 0.52f), Offset(w * 0.50f, h * 0.58f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.48f, h * 0.48f), Offset(w * 0.56f, h * 0.54f), strokeWidth = 4f, cap = StrokeCap.Round)

                // Glossy 3D blue car & yellow cyclist orbs
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF6BC0FF), Color(0xFF1D6FA5)),
                        center = Offset(w * 0.30f, h * 0.40f),
                        radius = w * 0.14f
                    ),
                    radius = w * 0.10f,
                    center = Offset(w * 0.32f, h * 0.43f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFE57F), Color(0xFFE09E00)),
                        center = Offset(w * 0.62f, h * 0.42f),
                        radius = w * 0.13f
                    ),
                    radius = w * 0.09f,
                    center = Offset(w * 0.64f, h * 0.45f)
                )
                // Mini traffic light glow
                drawRoundRect(
                    color = Color(0xFF1F2B28),
                    topLeft = Offset(w * 0.68f, h * 0.12f),
                    size = Size(w * 0.14f, h * 0.24f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawCircle(Color(0xFF39E67A), radius = w * 0.042f, center = Offset(w * 0.75f, h * 0.28f))
            }
            StudyModule.PRACTICE_TEST -> {
                // Soft shadow under 3D quiz card
                drawRoundRect(
                    color = Color(0x22000000),
                    topLeft = Offset(w * 0.22f, h * 0.18f),
                    size = Size(w * 0.58f, h * 0.70f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF3F6F8))),
                    topLeft = Offset(w * 0.18f, h * 0.12f),
                    size = Size(w * 0.58f, h * 0.70f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = Color(0xFFE5B84B),
                    topLeft = Offset(w * 0.18f, h * 0.12f),
                    size = Size(w * 0.58f, h * 0.70f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 3f)
                )
                drawStar3D(
                    center = Offset(w * 0.47f, h * 0.40f),
                    outerRadius = w * 0.18f,
                    innerRadius = w * 0.085f
                )
                drawLine(
                    color = BrandColors.Forest,
                    start = Offset(w * 0.30f, h * 0.66f),
                    end = Offset(w * 0.56f, h * 0.66f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
                // Glossy emerald checkmark sphere
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF47D188), BrandColors.Forest),
                        center = Offset(w * 0.72f, h * 0.68f),
                        radius = w * 0.20f
                    ),
                    radius = w * 0.16f,
                    center = Offset(w * 0.74f, h * 0.72f)
                )
                val check = Path().apply {
                    moveTo(w * 0.67f, h * 0.72f)
                    lineTo(w * 0.72f, h * 0.78f)
                    lineTo(w * 0.82f, h * 0.66f)
                }
                drawPath(check, color = Color.White, style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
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
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .width(128.dp)
            .border(1.5.dp, border, RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (badge.unlocked) {
                            Brush.radialGradient(listOf(Color(0xFFFFE98A), BrandColors.Sunflower, Color(0xFFE09F1F)))
                        } else {
                            Brush.radialGradient(listOf(Color(0xFFE8EEEC), Color(0xFFD5E0DC)))
                        }
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (badge.unlocked) Color(0xFFE39E14) else Color(0xFFC8D5D0),
                        shape = CircleShape
                    ),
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
                            drawLine(Color.White, Offset(size.width * 0.36f, size.height * 0.40f), Offset(size.width * 0.64f, size.height * 0.40f), strokeWidth = 3f, cap = StrokeCap.Round)
                            drawLine(Color.White, Offset(size.width * 0.36f, size.height * 0.56f), Offset(size.width * 0.58f, size.height * 0.56f), strokeWidth = 3f, cap = StrokeCap.Round)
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
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BrandColors.Sunflower.copy(alpha = 0.45f), BrandColors.Sunflower.copy(alpha = 0.0f)),
                center = c,
                radius = size.minDimension * 0.50f
            ),
            radius = size.minDimension * 0.50f,
            center = c
        )
        drawStar3D(
            center = c,
            outerRadius = size.minDimension * 0.37f,
            innerRadius = size.minDimension * 0.18f
        )
    }
}

private fun DrawScope.drawStar3D(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float
) {
    // Drop shadow
    drawStar(
        center = Offset(center.x, center.y + outerRadius * 0.12f),
        outerRadius = outerRadius,
        innerRadius = innerRadius,
        color = Color(0x40B06A00)
    )
    val path = buildStarPath(center, outerRadius, innerRadius)
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF0A3), BrandColors.Sunflower, Color(0xFFE09700)),
            center = Offset(center.x - outerRadius * 0.2f, center.y - outerRadius * 0.25f),
            radius = outerRadius * 1.4f
        )
    )
}

private fun DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    drawPath(buildStarPath(center, outerRadius, innerRadius), color = color)
}

private fun buildStarPath(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float
): Path {
    val path = Path()
    for (i in 0 until 10) {
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
