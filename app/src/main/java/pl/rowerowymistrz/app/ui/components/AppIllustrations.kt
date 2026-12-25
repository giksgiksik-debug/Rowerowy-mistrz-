package pl.rowerowymistrz.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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

private data class BadgePalette(
    val cardTop: Color,
    val cardBottom: Color,
    val border: Color,
    val medalTop: Color,
    val medalBottom: Color,
    val rim: Color,
    val chipBg: Color,
    val chipFg: Color,
    val lockedCardBg: Color,
    val lockedBorder: Color,
    val sparkle: Color
)

private fun paletteForBadge(kind: BadgeKind): BadgePalette = when (kind) {
    BadgeKind.FIRST_LESSON -> BadgePalette(
        cardTop = Color(0xFFE5FFF2),
        cardBottom = Color(0xFFC5F6DF),
        border = Color(0xFF34C78A),
        medalTop = Color(0xFF47E6A3),
        medalBottom = Color(0xFF0E8E5F),
        rim = Color(0xFF0B6F4A),
        chipBg = Color(0xFF129A67),
        chipFg = Color.White,
        lockedCardBg = Color(0xFFF0FAF5),
        lockedBorder = Color(0xFFCCE8DA),
        sparkle = Color(0xFFFFC83D)
    )
    BadgeKind.SIGNS_15 -> BadgePalette(
        cardTop = Color(0xFFE6F5FF),
        cardBottom = Color(0xFFC8E9FF),
        border = Color(0xFF38B6FF),
        medalTop = Color(0xFF63CCFF),
        medalBottom = Color(0xFF1773C8),
        rim = Color(0xFF105698),
        chipBg = Color(0xFF1A7AD4),
        chipFg = Color.White,
        lockedCardBg = Color(0xFFF1F8FD),
        lockedBorder = Color(0xFFCCE2F3),
        sparkle = Color(0xFFFFD54F)
    )
    BadgeKind.INTERSECTIONS_3 -> BadgePalette(
        cardTop = Color(0xFFFFF0E6),
        cardBottom = Color(0xFFFFD8C2),
        border = Color(0xFFFF8C42),
        medalTop = Color(0xFFFFAA66),
        medalBottom = Color(0xFFE04F26),
        rim = Color(0xFFB53B19),
        chipBg = Color(0xFFE0572C),
        chipFg = Color.White,
        lockedCardBg = Color(0xFFFFF6F0),
        lockedBorder = Color(0xFFF3D8C8),
        sparkle = Color(0xFFFFE169)
    )
    BadgeKind.ALL_LESSONS -> BadgePalette(
        cardTop = Color(0xFFF3ECFF),
        cardBottom = Color(0xFFE0D1FF),
        border = Color(0xFF9B6BFF),
        medalTop = Color(0xFFB991FF),
        medalBottom = Color(0xFF6234C9),
        rim = Color(0xFF4A229F),
        chipBg = Color(0xFF6A3CD1),
        chipFg = Color.White,
        lockedCardBg = Color(0xFFF7F4FD),
        lockedBorder = Color(0xFFDFD4F5),
        sparkle = Color(0xFFFFD166)
    )
    BadgeKind.SIGNS_50 -> BadgePalette(
        cardTop = Color(0xFFE3FAFA),
        cardBottom = Color(0xFFBFF1F1),
        border = Color(0xFF20C5C3),
        medalTop = Color(0xFF4CE5E2),
        medalBottom = Color(0xFF0D7F8C),
        rim = Color(0xFF095F69),
        chipBg = Color(0xFF0F8B99),
        chipFg = Color.White,
        lockedCardBg = Color(0xFFF0FAFA),
        lockedBorder = Color(0xFFC8E8E8),
        sparkle = Color(0xFFFFE066)
    )
    BadgeKind.INTERSECTIONS_ALL -> BadgePalette(
        cardTop = Color(0xFFFFEAF4),
        cardBottom = Color(0xFFFFCCE4),
        border = Color(0xFFFF5FA2),
        medalTop = Color(0xFFFF86BC),
        medalBottom = Color(0xFFC62472),
        rim = Color(0xFF961855),
        chipBg = Color(0xFFD0297B),
        chipFg = Color.White,
        lockedCardBg = Color(0xFFFDF3F8),
        lockedBorder = Color(0xFFF0CFE0),
        sparkle = Color(0xFFFFDF5E)
    )
    BadgeKind.TEST_STAR -> BadgePalette(
        cardTop = Color(0xFFFFF8DC),
        cardBottom = Color(0xFFFFE899),
        border = Color(0xFFFFB703),
        medalTop = Color(0xFFFFEA70),
        medalBottom = Color(0xFFE88D08),
        rim = Color(0xFFB86B00),
        chipBg = Color(0xFFD98200),
        chipFg = Color.White,
        lockedCardBg = Color(0xFFFFFBEF),
        lockedBorder = Color(0xFFF0E1B0),
        sparkle = Color(0xFF2ED18E)
    )
}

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
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = paletteForBadge(badge.kind)
    val bgBrush = if (badge.unlocked) {
        Brush.verticalGradient(listOf(palette.cardTop, palette.cardBottom))
    } else {
        Brush.verticalGradient(listOf(Color.White, palette.lockedCardBg))
    }
    val borderColor = if (badge.unlocked) palette.border else palette.lockedBorder
    val shape = RoundedCornerShape(22.dp)

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClickLabel = "Zobacz odznakę ${badge.titlePl}", onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        color = if (badge.unlocked) palette.cardTop else Color.White,
        shape = shape,
        shadowElevation = if (badge.unlocked) 2.dp else 0.dp,
        modifier = modifier
            .width(136.dp)
            .clip(shape)
            .border(if (badge.unlocked) 2.dp else 1.5.dp, borderColor, shape)
            .then(clickableModifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            BadgeMedallion(
                kind = badge.kind,
                unlocked = badge.unlocked,
                size = 58.dp
            )

            Text(
                text = badge.titlePl,
                color = if (badge.unlocked) BrandColors.Ink else BrandColors.MutedInk,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Surface(
                color = if (badge.unlocked) palette.chipBg else palette.lockedCardBg,
                shape = RoundedCornerShape(50),
                border = if (badge.unlocked) null else BorderStroke(1.dp, palette.lockedBorder)
            ) {
                Text(
                    text = if (badge.unlocked) "★ ZDOBYTO" else "Do zdobycia",
                    color = if (badge.unlocked) palette.chipFg else BrandColors.MutedInk,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
internal fun BadgeDetailDialog(
    badge: AchievementBadge,
    onDismiss: () -> Unit
) {
    val palette = paletteForBadge(badge.kind)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (badge.unlocked) palette.cardTop else Color.White,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BadgeMedallion(
                    kind = badge.kind,
                    unlocked = badge.unlocked,
                    size = 92.dp
                )
                Surface(
                    color = if (badge.unlocked) palette.chipBg else palette.lockedCardBg,
                    shape = RoundedCornerShape(50),
                    border = if (badge.unlocked) null else BorderStroke(1.dp, palette.lockedBorder)
                ) {
                    Text(
                        text = if (badge.unlocked) "★ ODBLOKOWANO!" else "JESZCZE CHWILA",
                        color = if (badge.unlocked) palette.chipFg else BrandColors.MutedInk,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = badge.titlePl,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Text(
                text = if (badge.unlocked) {
                    "Świetna robota! Udało Ci się: ${badge.requirementPl.lowercase()}."
                } else {
                    "Aby zdobyć tę kolorową odznakę: ${badge.requirementPl}."
                },
                color = BrandColors.Ink,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (badge.unlocked) palette.chipBg else BrandColors.Forest
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Super!", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun BadgeMedallion(
    kind: BadgeKind,
    unlocked: Boolean,
    size: Dp
) {
    val palette = paletteForBadge(kind)
    Box(
        modifier = Modifier
            .size(size)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val c = Offset(w / 2f, h / 2f)
            val r = minOf(w, h) * 0.42f

            // Floating mini sparkles for unlocked medals
            if (unlocked) {
                drawCircle(palette.sparkle, r * 0.14f, Offset(w * 0.14f, h * 0.18f))
                drawStar(Offset(w * 0.86f, h * 0.20f), r * 0.22f, r * 0.10f, palette.sparkle)
                drawCircle(palette.border, r * 0.11f, Offset(w * 0.86f, h * 0.78f))
                drawStar(Offset(w * 0.14f, h * 0.76f), r * 0.16f, r * 0.07f, Color.White)
            }

            // Ground shadow
            drawCircle(
                color = if (unlocked) palette.rim.copy(alpha = 0.26f) else Color(0x18000000),
                radius = r * 1.02f,
                center = Offset(c.x, c.y + r * 0.10f)
            )

            // Scalloped / glowing outer ring
            drawCircle(
                brush = if (unlocked) {
                    Brush.verticalGradient(listOf(palette.medalTop, palette.medalBottom))
                } else {
                    Brush.verticalGradient(listOf(palette.border.copy(alpha = 0.38f), palette.medalBottom.copy(alpha = 0.30f)))
                },
                radius = r,
                center = c
            )

            // Glossy white rim highlight
            drawCircle(
                color = Color.White.copy(alpha = if (unlocked) 0.90f else 0.75f),
                radius = r * 0.92f,
                center = c,
                style = Stroke(width = w * 0.04f)
            )

            // Soft glossy top shine crescent
            drawArc(
                color = Color.White.copy(alpha = if (unlocked) 0.35f else 0.20f),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.74f, c.y - r * 0.74f),
                size = Size(r * 1.48f, r * 1.48f),
                style = Stroke(width = w * 0.05f, cap = StrokeCap.Round)
            )

            // Distinct colorful emblem per badge kind
            val fg = if (unlocked) Color.White else Color.White.copy(alpha = 0.85f)
            when (kind) {
                BadgeKind.FIRST_LESSON -> {
                    // Open book with yellow bookmark dot
                    drawRoundRect(fg, Offset(c.x - r * 0.44f, c.y - r * 0.34f), Size(r * 0.88f, r * 0.70f), CornerRadius(r * 0.12f, r * 0.12f))
                    drawLine(palette.medalBottom, Offset(c.x, c.y - r * 0.30f), Offset(c.x, c.y + r * 0.32f), strokeWidth = w * 0.032f)
                    drawCircle(Color(0xFFFFD166), r * 0.14f, Offset(c.x + r * 0.24f, c.y - r * 0.12f))
                }
                BadgeKind.SIGNS_15 -> {
                    // Bright Polish warning triangle
                    val tri = Path().apply {
                        moveTo(c.x, c.y - r * 0.50f)
                        lineTo(c.x + r * 0.52f, c.y + r * 0.38f)
                        lineTo(c.x - r * 0.52f, c.y + r * 0.38f)
                        close()
                    }
                    drawPath(tri, color = if (unlocked) Color(0xFFFFD94A) else Color(0xFFEBE4B8))
                    drawPath(tri, color = if (unlocked) Color(0xFFE53935) else Color(0xFFD88B8A), style = Stroke(width = w * 0.065f, join = StrokeJoin.Round))
                    drawLine(BrandColors.Ink, Offset(c.x, c.y - r * 0.18f), Offset(c.x, c.y + r * 0.12f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                    drawCircle(BrandColors.Ink, w * 0.032f, Offset(c.x, c.y + r * 0.25f))
                }
                BadgeKind.INTERSECTIONS_3 -> {
                    // Mini crossroads + glowing traffic dots
                    drawRoundRect(Color(0xFF2B383B), Offset(c.x - r * 0.18f, c.y - r * 0.50f), Size(r * 0.36f, r * 1.0f), CornerRadius(r * 0.06f, r * 0.06f))
                    drawRoundRect(Color(0xFF2B383B), Offset(c.x - r * 0.50f, c.y - r * 0.18f), Size(r * 1.0f, r * 0.36f), CornerRadius(r * 0.06f, r * 0.06f))
                    drawCircle(Color(0xFF47E6A3), r * 0.14f, c)
                    drawCircle(Color.White, r * 0.06f, Offset(c.x, c.y - r * 0.34f))
                    drawCircle(Color.White, r * 0.06f, Offset(c.x, c.y + r * 0.34f))
                }
                BadgeKind.ALL_LESSONS -> {
                    // Royal shield with golden star
                    val shield = Path().apply {
                        moveTo(c.x, c.y - r * 0.52f)
                        lineTo(c.x + r * 0.44f, c.y - r * 0.34f)
                        lineTo(c.x + r * 0.36f, c.y + r * 0.16f)
                        lineTo(c.x, c.y + r * 0.50f)
                        lineTo(c.x - r * 0.36f, c.y + r * 0.16f)
                        lineTo(c.x - r * 0.44f, c.y - r * 0.34f)
                        close()
                    }
                    drawPath(shield, fg)
                    drawStar(c, r * 0.30f, r * 0.14f, if (unlocked) Color(0xFFFFC83D) else palette.medalBottom.copy(alpha = 0.6f))
                }
                BadgeKind.SIGNS_50 -> {
                    // Glossy blue bicycle emblem (C-13 style)
                    drawCircle(if (unlocked) Color(0xFF1464B8) else palette.medalBottom.copy(alpha = 0.55f), r * 0.54f, c)
                    drawCircle(fg, r * 0.50f, c, style = Stroke(width = w * 0.04f))
                    drawCircle(fg, r * 0.17f, Offset(c.x - r * 0.24f, c.y + r * 0.14f), style = Stroke(width = w * 0.036f))
                    drawCircle(fg, r * 0.17f, Offset(c.x + r * 0.24f, c.y + r * 0.14f), style = Stroke(width = w * 0.036f))
                    drawLine(fg, Offset(c.x - r * 0.24f, c.y + r * 0.14f), Offset(c.x, c.y - r * 0.12f), strokeWidth = w * 0.036f, cap = StrokeCap.Round)
                    drawLine(fg, Offset(c.x, c.y - r * 0.12f), Offset(c.x + r * 0.24f, c.y + r * 0.14f), strokeWidth = w * 0.036f, cap = StrokeCap.Round)
                    drawLine(fg, Offset(c.x - r * 0.08f, c.y - r * 0.18f), Offset(c.x + r * 0.08f, c.y - r * 0.18f), strokeWidth = w * 0.036f, cap = StrokeCap.Round)
                }
                BadgeKind.INTERSECTIONS_ALL -> {
                    // Checkered champion flag/diamond with star
                    val diamond = Path().apply {
                        moveTo(c.x, c.y - r * 0.52f)
                        lineTo(c.x + r * 0.52f, c.y)
                        lineTo(c.x, c.y + r * 0.52f)
                        lineTo(c.x - r * 0.52f, c.y)
                        close()
                    }
                    drawPath(diamond, if (unlocked) Color(0xFFFFD84D) else Color(0xFFEEE5CC))
                    drawPath(diamond, fg, style = Stroke(width = w * 0.048f, join = StrokeJoin.Round))
                    drawStar(c, r * 0.28f, r * 0.13f, if (unlocked) Color(0xFFC62472) else palette.medalBottom.copy(alpha = 0.6f))
                }
                BadgeKind.TEST_STAR -> {
                    // Giant golden star with white inner gleam
                    drawStar(Offset(c.x, c.y + r * 0.05f), r * 0.56f, r * 0.26f, Color(0x358E5000))
                    drawStar(c, r * 0.55f, r * 0.26f, fg)
                    drawStar(c, r * 0.28f, r * 0.13f, if (unlocked) Color(0xFFFFD54F) else palette.medalBottom.copy(alpha = 0.5f))
                }
            }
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
