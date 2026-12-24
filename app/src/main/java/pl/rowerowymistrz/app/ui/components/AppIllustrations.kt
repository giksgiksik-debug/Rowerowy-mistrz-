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
    val drawableRes = when (module) {
        StudyModule.ROAD_SIGNS -> R.drawable.module_signs_3d
        StudyModule.INTERSECTIONS -> R.drawable.module_intersections_3d
        StudyModule.PRACTICE_TEST -> R.drawable.module_practice_test_3d
    }
    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics {}
    )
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
internal fun CelebrationTrophyIllustration(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.celebration_trophy_3d),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clearAndSetSemantics {}
    )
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
        drawStar(
            center = Offset(c.x, c.y + size.minDimension * 0.045f),
            outerRadius = size.minDimension * 0.37f,
            innerRadius = size.minDimension * 0.18f,
            color = Color(0x40B06A00)
        )
        drawPath(
            path = buildStarPath(c, size.minDimension * 0.37f, size.minDimension * 0.18f),
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF0A3), BrandColors.Sunflower, Color(0xFFE09700)),
                center = Offset(c.x - size.minDimension * 0.07f, c.y - size.minDimension * 0.09f),
                radius = size.minDimension * 0.52f
            )
        )
    }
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
