package pl.rowerowymistrz.app.ui.intersections

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import pl.rowerowymistrz.app.domain.education.*
import pl.rowerowymistrz.app.ui.components.RoadSignSvg
import pl.rowerowymistrz.app.ui.intersections.street.*
import kotlin.math.*

private val paint = Color(0xFFFFF8DD)
private val ink = Color(0xFF183548)

private fun DrawScope.box(c: Color, x: Float, y: Float, w: Float, h: Float, r: Float = 0f) {
    drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r))
}

private fun DrawScope.line(c: Color, x: Float, y: Float, a: Float, b: Float, w: Float) {
    drawLine(c, Offset(x, y), Offset(a, b), w, StrokeCap.Round)
}

private fun DrawScope.handlebars(turn: TurnIntent) {
    for (side in listOf(-1f, 1f)) {
        drawPath(Path().apply {
            moveTo(200f+side*84,219f)
            cubicTo(200f+side*64,239f,200f-side*32,238f,200f+side*18,282f)
        },ink,style=androidx.compose.ui.graphics.drawscope.Stroke(2.6f))
    }
    line(ink, 200f,290f,200f,236f,13f)
    for (sign in listOf(-1f, 1f)) {
        fun x(d: Int) = 200 + sign*d
        line(ink, 200f,239f,x(85),215f,12f)
        line(Color(0xFF628399), 200f,235f,x(85),212f,3f)
        line(ink, x(85),215f,x(154),226f,16f)
        line(Color(0xFF7795AD), x(65),218f,x(89),212f,3f)
        line(ink, x(90),208f,x(132),205f,4f)
        line(Color(0xFFE9A576), x(182),285f,x(127),221f,31f)
        line(Color(0xFF127B71), x(185),288f,x(150),248f,42f)
        line(Color(0xFF1E4D60), x(136),229f,x(121),216f,27f)
        for (i in 0..2) line(Color(0xFF386476),x(123+i*5),212f+i*2,x(118+i*5),220f+i*3,3f)
        line(Color(0xFFFFCE46), x(140),230f,x(132),237f,5f)
    }
    box(ink, 177f,213f,46f,39f,9f)
    box(Color(0xFF126956), 181f,217f,38f,31f,6f)
    withTransform({ rotate(when (turn) { TurnIntent.LEFT -> -90f; TurnIntent.RIGHT -> 90f; else -> 0f }, Offset(200f,232f)) }) {
        line(paint, 200f,241f,200f,224f,4f)
        line(paint, 192f,232f,200f,224f,4f)
        line(paint, 208f,232f,200f,224f,4f)
    }
}

@Composable
internal fun RiderScene(m: RiderMission, step: RiderStep, view: Float, motion: Float, modifier: Modifier) {
    val assets = LocalContext.current.assets
    val officerArt = if (m.officer != null) pl.rowerowymistrz.app.ui.officer.officerArt() else null
    val plates = remember(assets) { loadPlates(assets) }
    Canvas(modifier.fillMaxSize()) {
        val t = motion.toDouble().coerceIn(0.0,1.0)
        val world = World(drawContext.canvas.nativeCanvas, size.width, size.height, m, step,
            view.toDouble(), t*t*(3-2*t))
        world.town()
        world.signs(plates)
        world.traffic()
        m.officer?.let { officer ->
            val base = Point(.36, -1.70)
            world.objectAt(base, 1.0) {
                val foot = world.project(base)
                world.disk(base.x, base.z, .55, .28, 0x132A47, 105)
                officerArt?.draw(world.canvas, officer.pose, foot.x, foot.y,
                    (1.84 * world.focal / world.depth(base)).toFloat(), officer == pl.rowerowymistrz.app.domain.education.OfficerCase.RED)
            }
        }
        world.compose()
        val unit = min(size.width / 400f, size.height / 258f)
        withTransform({
            translate(size.width / 2 - 200*unit,
                size.height - (270f - 1.6f*sin(world.ride*PI*10).toFloat())*unit)
            scale(unit,unit,Offset.Zero)
        }) {
            handlebars(if (world.ride < .8) m.cyclist.turn else TurnIntent.STRAIGHT)
        }
    }
}

@Composable
internal fun RiderPlate(code: String, side: CompassDirection, modifier: Modifier) {
    if (code != "T-6a") {
        RoadSignSvg(RoadSignSvgAssets.pathFor(code), code, modifier, Color.Transparent, 0.dp)
        return
    }
    Canvas(modifier) {
        val u = size.width/50
        withTransform({ scale(u,u,Offset.Zero) }) {
            box(ink,0f,0f,50f,50f,4f)
            box(Color.White,1.5f,1.5f,47f,47f,3f)
            val end = if (side == CompassDirection.EAST) 7f else 43f
            line(Color.Black,25f,5f,25f,28f,2f)
            line(Color.Black,50f-end,25f,25f,25f,2f)
            drawPath(Path().apply {
                moveTo(25f,44f)
                lineTo(25f,30f)
                quadraticTo(25f,25f,if (end < 25f) 20f else 30f,25f)
                lineTo(end,25f)
            },Color.Black,style=androidx.compose.ui.graphics.drawscope.Stroke(7f))
        }
    }
}
