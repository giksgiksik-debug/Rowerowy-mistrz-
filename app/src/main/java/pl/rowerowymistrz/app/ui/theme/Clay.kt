package pl.rowerowymistrz.app.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

internal object Clay {
    val control = RoundedCornerShape(18.dp)
    val panel = RoundedCornerShape(22.dp)
    val pill = RoundedCornerShape(50)
    val porcelain = Color(0xFFFFFEF8)
    val ice = Color(0xFFD8F1FB)
    val rim = Color(0xFF224B55)
    val focus = Color(0xFF4251BB)
    val disabled = Color(0xFFDCE5E7)
    val disabledInk = Color(0xFF526267)
    const val PRESS_MS = 85
}

internal fun Modifier.clayCanvas() = background(Brush.verticalGradient(
    listOf(Color(0xFFFFF8E8),BrandColors.Canvas,Color(0xFFE0F4EF))))

// Draw the lip and highlight underneath content. No filter touches a sign or illustration.
internal fun Modifier.clay(color: Color, shape: Shape = Clay.panel, depth: Dp = 2.dp, illustrated: Boolean = false) =
    drawWithCache {
        val face = if (color == Color.White) Clay.porcelain else color.compositeOver(Clay.porcelain)
        val outline = shape.createOutline(size,layoutDirection,this)
        val dark = face.luminance() < .32f
        val h = size.height.coerceAtLeast(1f)
        val d = depth.toPx().coerceAtMost(h*.14f)
        val base = lerp(face,if (dark) Color.Black else Clay.rim,if (dark) .25f else .20f)
        val fill = Brush.verticalGradient(
            0f to if (illustrated) face else lerp(face,Color.White,if (dark) .15f else .5f),
            .38f to face,
            .80f to face,
            1f to lerp(face,base,.56f))
        val edge = Brush.verticalGradient(0f to Color.White.copy(alpha = .73f),
            .46f to Color.White.copy(alpha = .12f), 1f to base.copy(alpha = .54f))
        val stroke = Stroke(width = 1.4.dp.toPx())
        onDrawBehind {
            if (size.minDimension > 0) {
                if (d > 0f) {
                    translate(top = d*1.65f) { drawOutline(outline,Clay.rim.copy(alpha = .065f)) }
                    translate(top = d*1.28f) { drawOutline(outline,Clay.rim.copy(alpha = .09f)) }
                    translate(top = d) { drawOutline(outline,base) }
                }
                drawOutline(outline,fill)
                drawOutline(outline,edge,style = stroke)
            }
        }
    }

@Composable
private fun Modifier.motion(source: MutableInteractionSource, shape: Shape): Modifier {
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val amount by animateFloatAsState(if (pressed) 1f else 0f,
        tween(if (pressed) Clay.PRESS_MS else 135),label = "clay press")
    return graphicsLayer {
        translationY = 1.8.dp.toPx()*amount
        scaleX = 1f - .016f*amount
        scaleY = 1f - .028f*amount
    }.then(if (focused) Modifier.border(2.5.dp,Clay.focus,shape) else Modifier)
}

internal fun Modifier.clayTap(enabled: Boolean = true,onClickLabel: String? = null,
    role: Role? = null,onClick: () -> Unit) = composed {
    val source = remember { MutableInteractionSource() }
    motion(source,Clay.control).clickable(source,LocalIndication.current,enabled,onClickLabel,role,onClick)
}

@Composable
internal fun ClayButton(onClick: () -> Unit,modifier: Modifier = Modifier,enabled: Boolean = true,
    shape: Shape = Clay.control,colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp,vertical = 9.dp),
    border: BorderStroke? = null,content: @Composable RowScope.() -> Unit) {
    val source = remember { MutableInteractionSource() }
    val face = if (enabled) colors.containerColor else Clay.disabled
    val clear = colors.copy(containerColor = Color.Transparent,disabledContainerColor = Color.Transparent,
        disabledContentColor = Clay.disabledInk)
    Button(onClick,modifier.heightIn(min = 48.dp).motion(source,shape)
        .padding(bottom = 4.dp).clay(face,shape,if (enabled) 3.dp else 1.dp),
        enabled = enabled,shape = shape,colors = clear,contentPadding = contentPadding,
        border = border,elevation = null,interactionSource = source,content = content)
}

@Composable
internal fun ClayOutlinedButton(onClick: () -> Unit,modifier: Modifier = Modifier,enabled: Boolean = true,
    shape: Shape = Clay.control,colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp,vertical = 8.dp),
    border: BorderStroke? = null,content: @Composable RowScope.() -> Unit) {
    val fill = if (colors.containerColor.alpha == 0f) Clay.ice else colors.containerColor
    ClayButton(onClick,modifier,enabled,shape,colors.copy(containerColor = fill),
        contentPadding,border,content)
}

@Composable
internal fun ClayTextButton(onClick: () -> Unit, modifier: Modifier = Modifier,enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit) {
    ClayButton(onClick,modifier,enabled,Clay.pill,
        ButtonDefaults.buttonColors(containerColor = Clay.porcelain,contentColor = BrandColors.ForestDark),
        PaddingValues(horizontal = 10.dp,vertical = 6.dp),content = content)
}

@Composable
internal fun ClaySurface(modifier: Modifier = Modifier, shape: Shape = Clay.panel,
    color: Color = Clay.porcelain, contentColor: Color = contentColorFor(color),
    border: BorderStroke? = null, shadowElevation: Dp = 0.dp,content: @Composable () -> Unit) {
    Surface(modifier.clay(color,shape,if (shadowElevation.value > 0) 3.dp else 1.6.dp),
        shape = shape,color = Color.Transparent,contentColor = contentColor,border = border,content = content)
}

@Composable
internal fun ClayCard(modifier: Modifier = Modifier,shape: Shape = Clay.panel,
    colors: CardColors = CardDefaults.cardColors(containerColor = Clay.porcelain),
    border: BorderStroke? = null,content: @Composable ColumnScope.() -> Unit) {
    ClaySurface(modifier,shape,colors.containerColor,colors.contentColor,border) {
        Column(content = content)
    }
}

@Composable
internal fun ClayChip(selected: Boolean,onClick: () -> Unit,label: @Composable () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val tone = if (selected) BrandColors.ForestDark else Clay.porcelain
    FilterChip(selected,onClick,label,Modifier.motion(source,Clay.pill)
        .clay(tone,Clay.pill),shape = Clay.pill,border = null,interactionSource = source,
        colors = FilterChipDefaults.filterChipColors(containerColor = Color.Transparent,
            selectedContainerColor = Color.Transparent,labelColor = BrandColors.Ink,selectedLabelColor = Color.White))
}

@Composable
internal fun ClayField(value: String,onValueChange: (String) -> Unit,modifier: Modifier = Modifier,
    enabled: Boolean = true,singleLine: Boolean = true,shape: Shape = Clay.control,
    label: @Composable (() -> Unit)? = null,placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default) {
    val well = modifier.drawWithCache {
        val top = if (label == null) 0f else 8.dp.toPx()*fontScale
        val outline = shape.createOutline(androidx.compose.ui.geometry.Size(size.width,(size.height-top).coerceAtLeast(0f)),layoutDirection,this)
        val fill = Brush.verticalGradient(listOf(Color(0xffC6DCD9),Clay.porcelain),0f,9.dp.toPx())
        onDrawBehind {
            translate(top = top) {
                translate(top = 2.dp.toPx()) { drawOutline(outline,Color.White) }
                drawOutline(outline,fill)
            }
        }
    }
    OutlinedTextField(value,onValueChange,well,enabled = enabled,shape = shape,label = label,
        placeholder = placeholder,singleLine = singleLine,trailingIcon = trailingIcon,
        leadingIcon = if (placeholder != null) { { ClayStamp(Stamp.FIND) } } else null,
        keyboardOptions = keyboardOptions,
        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xff91B5B4),
            focusedBorderColor = BrandColors.Forest,unfocusedContainerColor = Color.Transparent,
            focusedContainerColor = Color.Transparent,focusedLabelColor = BrandColors.ForestDark,
            unfocusedLabelColor = BrandColors.MutedInk))
    if (supportingText != null) ProvideTextStyle(MaterialTheme.typography.bodySmall,supportingText)
}

@Composable
internal fun ClayDialog(onDismissRequest: () -> Unit,confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)? = null,shape: Shape = RoundedCornerShape(26.dp),
    containerColor: Color = Clay.porcelain,title: @Composable () -> Unit,text: @Composable () -> Unit) {
    Dialog(onDismissRequest) {
        ClaySurface(Modifier.fillMaxWidth().padding(vertical = 10.dp),shape,containerColor) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ProvideTextStyle(MaterialTheme.typography.titleLarge,title)
                ProvideTextStyle(MaterialTheme.typography.bodyMedium,text)
                Column(Modifier.fillMaxWidth(),horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    confirmButton()
                    dismissButton?.invoke()
                }
            }
        }
    }
}

internal enum class Stamp { BACK, NEXT, LOCK, FIND, STAR }

// Direction and status stamps are drawn from a 24-unit mould. Labels belong to the parent.
@Composable
internal fun ClayStamp(mark: Stamp, modifier: Modifier = Modifier, ink: Color = BrandColors.Ink, earned: Boolean = true) {
    Canvas(modifier.size(20.dp)) {
        val unit = size.minDimension / 24f
        scale(unit,unit,Offset.Zero) {
            fun bar(x: Float,y: Float,u: Float,v: Float) {
                drawLine(ink,Offset(x,y+1),Offset(u,v+1),4f,StrokeCap.Round)
                drawLine(lerp(ink,Color.White,.14f),Offset(x,y),Offset(u,v),3.7f,StrokeCap.Round)
            }
            when (mark) {
                Stamp.BACK,Stamp.NEXT -> {
                    val left = mark == Stamp.BACK
                    val tip = if (left) 5f else 19f
                    val base = if (left) 13f else 11f
                    bar(base,4f,tip,12f)
                    bar(tip,12f,base,20f)
                    bar(tip,12f,24f-tip,12f)
                }
                Stamp.FIND -> {
                    bar(15f,15f,21f,21f)
                    drawCircle(ink,7f,Offset(10f,10f),style = Stroke(3f))
                    drawCircle(Color.White,2f,Offset(8f,8f))
                }
                Stamp.LOCK -> {
                    drawCircle(ink,5.4f,Offset(12f,8f),style = Stroke(3.2f))
                    drawRoundRect(Brush.verticalGradient(listOf(Color(0xffffed8c),Color(0xffe49120)),9f,22f),
                        Offset(3f,9f),androidx.compose.ui.geometry.Size(18f,14f),androidx.compose.ui.geometry.CornerRadius(4f))
                    drawCircle(ink,2f,Offset(12f,15f))
                    drawLine(ink,Offset(12f,16f),Offset(12f,19f),2.6f,StrokeCap.Round)
                }
                Stamp.STAR -> {
                    val star = Path().apply {
                        moveTo(12f,2f); lineTo(15f,8.5f); lineTo(22f,9f); lineTo(17f,14f)
                        lineTo(18.5f,21f); lineTo(12f,17.5f); lineTo(5.5f,21f); lineTo(7f,14f)
                        lineTo(2f,9f); lineTo(9f,8.5f); close()
                    }
                    drawPath(star,if (earned) Color(0xffc47806) else Color(0xff97afac),style = Stroke(2.4f,join = StrokeJoin.Round))
                    drawPath(star,Brush.verticalGradient(if (earned) listOf(Color(0xffffef86),BrandColors.Sunflower)
                        else listOf(Color.White,Clay.disabled),1f,20f))
                    drawCircle(Color.White,1.3f,Offset(11f,9f))
                }
            }
        }
    }
}
