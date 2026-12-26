package pl.rowerowymistrz.app.ui.intersections

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import pl.rowerowymistrz.app.domain.education.RiderMission
import pl.rowerowymistrz.app.domain.education.RiderPhase
import kotlin.math.sin

private val asphalt = Color(0xFF526071)
private val paint = Color(0xFFFFF8DD)
private val ink = Color(0xFF183548)
private val glass = Color(0xFF83CFE2)
private val coral = Color(0xFFED593C)

private fun DrawScope.box(c: Color, x: Float, y: Float, w: Float, h: Float, r: Float = 0f) {
    drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r))
}

private fun DrawScope.line(c: Color, x: Float, y: Float, a: Float, b: Float, w: Float) {
    drawLine(c, Offset(x, y), Offset(a, b), w, StrokeCap.Round)
}

private fun DrawScope.poly(c: Color, vararg xy: Float) {
    drawPath(Path().apply {
        moveTo(xy[0], xy[1])
        for (i in 2 until xy.size step 2) lineTo(xy[i], xy[i + 1])
        close()
    }, c)
}

private fun DrawScope.house(x: Float, y: Float, roof: Color) {
    box(Color(0xFFFFE6B1), x, y, 77f, 53f)
    box(Color(0xFFCC956D), x+53, y-21, 10f, 24f)
    poly(roof, x-6, y+5, x+7, y-17, x+68, y-17, x+83, y+5)
    line(paint, x-5, y+6, x+81, y+6, 3f)
    for (dx in listOf(7f, 51f)) {
        box(paint, x+dx, y+15, 19f, 22f, 2f)
        box(glass, x+dx+2, y+17, 15f, 18f)
        line(paint, x+dx+9, y+16, x+dx+9, y+35, 2f)
        box(roof, x+dx-2, y+37, 23f, 4f, 2f)
    }
    box(Color(0xFF965741), x+31, y+24, 15f, 29f, 3f)
    drawCircle(paint, 1.6f, Offset(x+42, y+39))
}

private fun DrawScope.tree(x: Float, y: Float) {
    box(Color(0xFF825538), x-4, y-30, 8f, 30f)
    drawCircle(Color(0xFF25835B), 21f, Offset(x, y-32))
    drawCircle(Color(0xFF53AF54), 19f, Offset(x-4, y-40))
    drawCircle(Color(0xFF94D852), 12f, Offset(x-8, y-46))
}

private fun DrawScope.car() {
    drawOval(ink.copy(alpha = .35f), Offset(-61f, 5f), Size(124f, 14f))
    box(Color(0xFFAA382D), -61f, -18f, 122f, 29f, 10f)
    box(coral, -61f, -21f, 122f, 26f, 10f)
    poly(coral, -37f,-18f, -13f,-42f, 30f,-42f, 53f,-17f)
    poly(ink, -27f,-21f, -10f,-37f, 6f,-37f, 6f,-21f)
    poly(ink, 11f,-21f, 11f,-37f, 28f,-37f, 43f,-21f)
    line(glass, -21f,-23f, -9f,-34f, 3f)
    line(Color(0xFFFFAD7F), -52f,-16f, 49f,-16f, 2f)
    box(paint, -60f,-13f, 12f,7f,3f)
    box(ink, 11f,-12f, 9f,3f,1f)
    for (x in listOf(-36f, 37f)) {
        drawCircle(ink, 13f, Offset(x,6f))
        drawCircle(Color(0xFFACC3D2), 7f, Offset(x,6f))
        drawCircle(ink, 3f, Offset(x,6f))
    }
}

private fun DrawScope.handlebars() {
    line(ink, 200f,290f,200f,236f,13f)
    for (sign in listOf(-1f, 1f)) {
        fun x(d: Int) = 200 + sign*d
        line(ink, 200f,239f,x(85),215f,12f)
        line(ink, x(85),215f,x(154),226f,16f)
        line(Color(0xFF7795AD), x(65),218f,x(89),212f,3f)
        line(ink, x(90),208f,x(132),205f,4f)
        line(Color(0xFFE9A576), x(182),285f,x(127),221f,31f)
        line(Color(0xFF127B71), x(185),288f,x(150),248f,42f)
        line(Color(0xFF1E4D60), x(136),229f,x(121),216f,27f)
        line(Color(0xFFFFCE46), x(140),230f,x(132),237f,5f)
    }
    box(ink, 177f,213f,46f,39f,9f)
    box(Color(0xFF126956), 181f,217f,38f,31f,6f)
    line(paint, 200f,241f,200f,224f,4f)
    line(paint, 192f,232f,200f,224f,4f)
    line(paint, 208f,232f,200f,224f,4f)
}

internal fun DrawScope.drawRiderStreet(mission: RiderMission, view: Float, phase: RiderPhase, t: Float) {
    val ride = when (phase) {
        RiderPhase.RIDING -> t
        RiderPhase.DONE -> 1f
        else -> 0f
    }
    val pan = -view * 204f
    val unit = size.width / 400f
    withTransform({ scale(unit, unit, Offset.Zero) }) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF7ACDFA),Color(0xFFE6F7F9)), endY = 130f),
            size = Size(400f, 272f))
        drawCircle(Color(0xFFFFEB93), 23f, Offset(315f+pan*.25f,40f))
        for (n in -1..3) {
            val x = n*164f + pan*.3f
            box(Color.White, x,40f,78f,14f,7f)
            drawCircle(Color.White, 16f, Offset(x+25,39f))
            drawCircle(Color.White, 10f, Offset(x+49,40f))
        }
        for (n in -2..5) {
            drawCircle(Color(0xFF6FB781), 82f, Offset(n*106f+pan*.5f,165f))
        }
        box(Color(0xFFA8D777), 0f,111f,400f,162f)
        // The curb edges diverge as the cyclist approaches and crosses the road.
        withTransform({ translate(pan, 0f) }) {
            val far = 138f + 158f*ride*ride
            val near = 193f + 440f*ride
            for (side in listOf(-1f, 1f)) {
                for (n in 0..3) {
                    val x = 200f + side*(115f + 117*n)*(1f+ride*1.25f)
                    val y = 124f + 44f*ride
                    withTransform({
                        translate(x,y)
                        scale(1f+ride,1f+ride,Offset.Zero)
                    }) {
                        house(-39f,-53f,if (n%2 == 0) coral else Color(0xFF328EA8))
                        tree(49f,6f)
                    }
                }
            }
            poly(Color(0xFFEEDBB7), 186f,109f,208f,109f,429f,276f,-153f,276f)
            poly(asphalt, 189f,109f,206f,109f,401f,276f,-123f,276f)
            box(Color(0xFFEEDBB7),-225f,far-5,850f,near-far+11)
            box(asphalt,-225f,far,850f,near-far)
            // Keep the road open through the crossing.
            poly(asphalt, 189f,109f,206f,109f,208f+(far-106)*1.17f,far+2,187f-(far-106)*1.86f,far+2)
            if (near < 270f) {
                poly(asphalt, 189f-(near-110)*1.86f,near-1,206f+(near-110)*1.17f,near-1,401f,276f,-123f,276f)
            }
            for (n in 0..6) {
                val p = (n + ride * 3) % 7 / 7f
                val y = 111f + 190f * p * p
                val x = 198f - (y - 109) * .57f
                if (y + 30*p < far - 3 || y > near + 3) {
                    line(paint, x, y, x-17*p, y+30*p, 1+5*p)
                }
            }
            for (j in -8..12) {
                val x = 36f*j
                val middle = (near + far) / 2
                if (x + 18 < 189 - (middle - 109) * 1.86f || x > 206 + (middle - 109) * 1.17f) {
                    line(paint, x, middle, x+18, middle, 3f)
                }
            }
            if (mission.hasWarning && ride < .55f) {
                withTransform({
                    translate(338f+220*ride,184f+145*ride)
                    scale(1f+ride,1f+ride,Offset.Zero)
                }) {
                    line(ink,0f,0f,0f,-85f,5f)
                    poly(Color(0xFFBD2B26),0f,-113f,31f,-59f,-31f,-59f)
                    poly(Color(0xFFFFD83E),0f,-104f,23f,-64f,-23f,-64f)
                    line(ink,-8f,-85f,8f,-69f,4f)
                    line(ink,8f,-85f,-8f,-69f,4f)
                }
            }
            if (mission.fromRight && (phase == RiderPhase.LOOK || phase == RiderPhase.PASSING)) {
                withTransform({ translate(478f - (if (phase == RiderPhase.PASSING) 560*t else 0f), 145f) }) { car() }
            } else if (!mission.fromRight && ride == 0f) {
                withTransform({ translate(-84f,172f); scale(-1f,1f,Offset.Zero) }) { car() }
            }
        }
        withTransform({ translate(0f,2f*sin(ride*25f)) }) { handlebars() }
    }
}
