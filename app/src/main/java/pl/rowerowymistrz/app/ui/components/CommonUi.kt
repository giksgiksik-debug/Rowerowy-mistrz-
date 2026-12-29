package pl.rowerowymistrz.app.ui.components

import pl.rowerowymistrz.app.ui.theme.*

import android.graphics.Picture
import android.util.LruCache
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caverock.androidsvg.SVG
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pl.rowerowymistrz.app.ui.theme.BrandColors
import kotlin.math.min
import kotlin.math.roundToInt

private object SvgPictureCache {
    private val cache = LruCache<String, Picture>(64)

    fun get(key: String): Picture? = synchronized(cache) { cache.get(key) }

    fun put(key: String, picture: Picture) {
        synchronized(cache) { cache.put(key, picture) }
    }
}

@Composable
internal fun RoadSignSvg(
    assetKey: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    plateColor: Color = BrandColors.SignPlateBg,
    contentPadding: Dp = 6.dp
) {
    if (assetKey != null && (assetKey.startsWith("road_signs/signals/") || assetKey.startsWith("road_signs/markings/"))) {
        RoadPlate(assetKey.substringAfterLast('/').substringBefore('.').replace('_','-').uppercase(), contentDescription, modifier)
        return
    }
    if (assetKey == null) {
        SignImageFallback(
            message = "Grafika w weryfikacji",
            modifier = modifier,
            contentDescription = contentDescription,
            plateColor = plateColor
        )
        return
    }

    val context = LocalContext.current
    val cached = SvgPictureCache.get(assetKey)
    val pictureResult = androidx.compose.runtime.key(assetKey) {
        produceState<Result<Picture>?>(
            initialValue = cached?.let { Result.success(it) },
            key1 = assetKey
        ) {
            if (cached != null) {
                value = Result.success(cached)
                return@produceState
            }
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val svg = SVG.getFromAsset(context.assets, assetKey)
                    val existingBox = svg.documentViewBox
                    if (existingBox == null) {
                        val docW = svg.documentWidth
                        val docH = svg.documentHeight
                        if (docW > 0f && docH > 0f) {
                            svg.setDocumentViewBox(0f, 0f, docW, docH)
                        }
                    }
                    val effectiveBox = svg.documentViewBox
                    val srcW = when {
                        effectiveBox != null && effectiveBox.width() > 0f -> effectiveBox.width()
                        svg.documentWidth > 0f -> svg.documentWidth
                        else -> 512f
                    }
                    val srcH = when {
                        effectiveBox != null && effectiveBox.height() > 0f -> effectiveBox.height()
                        svg.documentHeight > 0f -> svg.documentHeight
                        else -> 512f
                    }
                    val scale = 512f / maxOf(srcW, srcH)
                    val picW = (srcW * scale).roundToInt().coerceAtLeast(1)
                    val picH = (srcH * scale).roundToInt().coerceAtLeast(1)
                    svg.setDocumentWidth(picW.toFloat())
                    svg.setDocumentHeight(picH.toFloat())
                    svg.renderToPicture(picW, picH).also { rendered ->
                        if (rendered.width > 0 && rendered.height > 0) {
                            SvgPictureCache.put(assetKey, rendered)
                        }
                    }
                }
            }
        }.value
    }

    val picture = pictureResult?.getOrNull()
    if (picture == null || picture.width <= 0 || picture.height <= 0) {
        SignImageFallback(
            message = if (pictureResult == null) "Ładowanie…" else "Grafika niedostępna",
            modifier = modifier,
            contentDescription = contentDescription,
            plateColor = plateColor
        )
        return
    }

    val containerModifier = if (plateColor == Color.Transparent) {
        modifier
            .padding(contentPadding)
            .semantics { this.contentDescription = contentDescription }
    } else {
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(plateColor)
            .padding(contentPadding)
            .semantics { this.contentDescription = contentDescription }
    }

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIntoCanvas { composeCanvas ->
                val canvas = composeCanvas.nativeCanvas
                val saveCount = canvas.save()
                val scale = min(size.width / picture.width, size.height / picture.height)
                val drawnW = picture.width * scale
                val drawnH = picture.height * scale
                val left = (size.width - drawnW) / 2f
                val top = (size.height - drawnH) / 2f
                canvas.clipRect(left, top, left + drawnW, top + drawnH)
                canvas.translate(left, top)
                canvas.scale(scale, scale)
                canvas.drawPicture(picture)
                canvas.restoreToCount(saveCount)
            }
        }
    }
}

@Composable
private fun SignImageFallback(
    message: String,
    modifier: Modifier,
    contentDescription: String,
    plateColor: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(plateColor)
            .padding(8.dp)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = BrandColors.MutedInk,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
internal fun ModuleTopBar(
    title: String,
    backLabel: String,
    badgeText: String,
    badgeBg: Color = BrandColors.GreenTint,
    badgeFg: Color = BrandColors.Forest,
    showHome: Boolean = false,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ClayOutlinedButton(
            onClick = onBack,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier.sizeIn(minHeight = 48.dp)
        ) {
            ClayStamp(Stamp.BACK, Modifier.size(16.dp))
            Text(text = backLabel.removePrefix("←").trim(), modifier = Modifier.padding(start = 4.dp), fontWeight = FontWeight.Bold, color = BrandColors.Ink)
        }
        if (showHome) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ClayTextButton(pl.rowerowymistrz.app.LocalShortcuts.current.home,
                    Modifier.testTag("goHome")) { Text("Start") }
                if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >=
                    540 * androidx.compose.ui.platform.LocalDensity.current.fontScale) {
                    Text(title, fontWeight = FontWeight.Bold, color = BrandColors.Ink)
                }
            }
        } else Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ROWEROWY MISTRZ",
                color = BrandColors.MutedInk,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Text(
                text = title,
                color = BrandColors.Ink,
                style = if (title.length > 18) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
            )
        }
        ClaySurface(color = badgeBg, shape = RoundedCornerShape(50)) {
            Text(
                text = badgeText,
                color = badgeFg,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun InfoBlockCard(
    title: String,
    body: String,
    accentColor: Color = BrandColors.Forest,
    containerColor: Color = BrandColors.White
) {
    ClayCard(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, if (containerColor == BrandColors.White) BrandColors.CardBorder else accentColor.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                color = accentColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = body,
                color = BrandColors.Ink,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
internal fun QuizOptionCard(
    text: String,
    chosen: Boolean,
    isCorrectOption: Boolean,
    submitted: Boolean,
    isMultiChoice: Boolean,
    onClick: () -> Unit
) {
    val containerColor = when {
        submitted && isCorrectOption -> BrandColors.GreenTint
        submitted && chosen && !isCorrectOption -> BrandColors.ErrorBg
        chosen -> BrandColors.YellowTint
        else -> BrandColors.White
    }
    val borderColor = when {
        submitted && isCorrectOption -> BrandColors.Forest
        submitted && chosen && !isCorrectOption -> BrandColors.ErrorInk
        chosen -> BrandColors.AmberAccent
        else -> BrandColors.CardBorder
    }
    val indicator = when {
        submitted && isCorrectOption -> "✓"
        submitted && chosen && !isCorrectOption -> "✕"
        isMultiChoice && chosen -> "☑"
        isMultiChoice -> "☐"
        chosen -> "●"
        else -> "○"
    }
    val indicatorColor = when {
        submitted && isCorrectOption -> BrandColors.Forest
        submitted && chosen && !isCorrectOption -> BrandColors.ErrorInk
        else -> BrandColors.Forest
    }
    val statusSuffix = when {
        submitted && isCorrectOption && chosen -> "Poprawna odpowiedź (wybrana)"
        submitted && isCorrectOption -> "Poprawna odpowiedź"
        submitted && chosen && !isCorrectOption -> "Błędna odpowiedź"
        else -> null
    }

    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 52.dp)
            .semantics { selected = chosen }
            .clayTap(
                enabled = !submitted,
                role = if (isMultiChoice) Role.Checkbox else Role.RadioButton,
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, borderColor),
        shape = RoundedCornerShape(15.dp)
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = indicator,
                color = indicatorColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clearAndSetSemantics {}
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = text,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (chosen || (submitted && isCorrectOption)) FontWeight.SemiBold else FontWeight.Normal
                )
                if (statusSuffix != null) {
                    Text(
                        text = statusSuffix,
                        color = indicatorColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

internal fun quizSignContentDescription(prompt: String, signCode: String): String {
    return if (prompt.contains(signCode, ignoreCase = true)) {
        "Ilustracja znaku $signCode"
    } else {
        "Ilustracja znaku drogowego do rozpoznania w pytaniu"
    }
}

/**
 * Playful animated bike-route progress bar with dashed lane markings,
 * emerald-to-gold gradient fill, checkpoint dots, moving cyclist badge,
 * and a checkered finish flag at 100%.
 */
@Composable
internal fun BikeRouteProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    milestones: Int = 0
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "bike_route_progress"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f)
            }
    ) {
        val w = size.width
        val h = size.height
        val padH = 14.dp.toPx()
        val trackLeft = padH
        val trackRight = w - padH
        val trackW = (trackRight - trackLeft).coerceAtLeast(1f)
        val trackH = 14.dp.toPx()
        val trackTop = (h - trackH) / 2f
        val cy = h / 2f
        val corner = CornerRadius(trackH / 2f, trackH / 2f)

        // Outer soft road rim
        drawRoundRect(
            color = BrandColors.CardBorder,
            topLeft = Offset(trackLeft - 1.5.dp.toPx(), trackTop - 1.5.dp.toPx()),
            size = Size(trackW + 3.dp.toPx(), trackH + 3.dp.toPx()),
            cornerRadius = CornerRadius(trackH / 2f + 1.5.dp.toPx(), trackH / 2f + 1.5.dp.toPx())
        )

        // Track background (soft cool slate-mint road)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xff9ABDBD),Color(0xffE6F3E9)),trackTop,trackTop+trackH),
            topLeft = Offset(trackLeft, trackTop),
            size = Size(trackW, trackH),
            cornerRadius = corner
        )

        // Dashed bike-lane center markings
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(trackLeft + 8.dp.toPx(), cy),
            end = Offset(trackRight - 8.dp.toPx(), cy),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()), 0f)
        )

        // Gradient filled route (emerald -> mint -> sunflower gold)
        val fillW = (trackW * animatedProgress).coerceAtLeast(0f)
        if (fillW > 2f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(BrandColors.Forest, BrandColors.MintGlow, BrandColors.Sunflower),
                    startX = trackLeft,
                    endX = trackRight
                ),
                topLeft = Offset(trackLeft, trackTop),
                size = Size(fillW.coerceAtLeast(trackH).coerceAtMost(trackW), trackH),
                cornerRadius = corner
            )
            // Glossy top shine strip
            drawLine(
                color = Color.White.copy(alpha = 0.36f),
                start = Offset(trackLeft + 6.dp.toPx(), trackTop + 3.2.dp.toPx()),
                end = Offset((trackLeft + fillW - 6.dp.toPx()).coerceAtLeast(trackLeft + 6.dp.toPx()), trackTop + 3.2.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Optional checkpoint dots along the track
        if (milestones >= 2) {
            for (i in 1 until milestones) {
                val frac = i.toFloat() / milestones.toFloat()
                val mx = trackLeft + trackW * frac
                val passed = animatedProgress >= frac - 0.005f
                drawCircle(
                    color = if (passed) Color.White else BrandColors.CardBorder,
                    radius = if (passed) 3.2.dp.toPx() else 2.6.dp.toPx(),
                    center = Offset(mx, cy)
                )
            }
        }

        // Checkered finish flag at 100%
        val flagX = trackRight
        val poleTop = cy - 12.dp.toPx()
        val poleBottom = cy + 6.dp.toPx()
        drawLine(
            color = BrandColors.Ink,
            start = Offset(flagX, poleBottom),
            end = Offset(flagX, poleTop),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        val cell = 3.2.dp.toPx()
        for (r in 0..1) {
            for (c in 0..2) {
                val isDark = (r + c) % 2 == 0
                drawRect(
                    color = if (isDark) BrandColors.Ink else Color.White,
                    topLeft = Offset(flagX + 1.dp.toPx() + c * cell, poleTop + r * cell),
                    size = Size(cell, cell)
                )
            }
        }
        drawRect(
            color = BrandColors.Ink,
            topLeft = Offset(flagX + 1.dp.toPx(), poleTop),
            size = Size(cell * 3, cell * 2),
            style = Stroke(width = 0.8.dp.toPx())
        )

        // Leading cyclist helmet / rider marker riding along the route
        val knobX = trackLeft + trackW * animatedProgress
        val knobR = 11.dp.toPx()
        val isComplete = animatedProgress >= 0.99f

        // Soft glow halo (extra golden shine when finished!)
        drawCircle(
            color = (if (isComplete) BrandColors.Sunflower else BrandColors.MintGlow).copy(alpha = if (isComplete) 0.45f else 0.25f),
            radius = knobR + 4.dp.toPx(),
            center = Offset(knobX, cy)
        )
        // Shadow
        drawCircle(
            color = Color.Black.copy(alpha = 0.18f),
            radius = knobR,
            center = Offset(knobX, cy + 1.5.dp.toPx())
        )
        // Body
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isComplete) {
                    listOf(Color(0xFFFFF3A0), BrandColors.Sunflower, Color(0xFFE09700))
                } else {
                    listOf(Color(0xFFFFE57F), BrandColors.Sunflower)
                },
                center = Offset(knobX - 3.dp.toPx(), cy - 3.dp.toPx()),
                radius = knobR * 1.4f
            ),
            radius = knobR,
            center = Offset(knobX, cy)
        )
        // Emerald border ring
        drawCircle(
            color = BrandColors.Forest,
            radius = knobR,
            center = Offset(knobX, cy),
            style = Stroke(width = 2.dp.toPx())
        )
        // Minimal bike icon inside marker (two wheels + frame)
        val wr = 2.4.dp.toPx()
        val wy = cy + 2.2.dp.toPx()
        drawCircle(BrandColors.ForestDark, wr, Offset(knobX - 4.dp.toPx(), wy), style = Stroke(width = 1.3.dp.toPx()))
        drawCircle(BrandColors.ForestDark, wr, Offset(knobX + 4.dp.toPx(), wy), style = Stroke(width = 1.3.dp.toPx()))
        drawLine(BrandColors.ForestDark, Offset(knobX - 4.dp.toPx(), wy), Offset(knobX - 0.5.dp.toPx(), cy - 2.6.dp.toPx()), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
        drawLine(BrandColors.ForestDark, Offset(knobX - 0.5.dp.toPx(), cy - 2.6.dp.toPx()), Offset(knobX + 4.dp.toPx(), wy), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
        drawLine(BrandColors.ForestDark, Offset(knobX - 2.5.dp.toPx(), cy - 3.dp.toPx()), Offset(knobX + 1.5.dp.toPx(), cy - 3.dp.toPx()), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
    }
}
