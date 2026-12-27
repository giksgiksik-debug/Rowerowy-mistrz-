package pl.rowerowymistrz.app.ui.garage

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import pl.rowerowymistrz.app.domain.progress.Part
import pl.rowerowymistrz.app.domain.progress.Part.*
import pl.rowerowymistrz.app.domain.progress.Slot
import kotlin.math.min

internal fun enamel(part: Part?) = when (part) {
    CORAL -> 0xFFFF7354
    BLUE -> 0xFF2081EE
    VIOLET -> 0xFF9450D7
    LIME -> 0xFF8DC629
    RED -> 0xFFD72957
    GOLD -> 0xFFFFAE1D
    else -> 0xFF00B698
}.toInt()

@Composable
internal fun Bicycle(build: Map<Slot, Part>, modifier: Modifier) {
    Canvas(modifier) {
        val scale = min(size.width / 400f, size.height / 236f)
        val canvas = drawContext.canvas.nativeCanvas
        canvas.save()
        canvas.translate((size.width - 400 * scale) / 2, (size.height - 236 * scale) / 2)
        canvas.scale(scale, scale)
        BikePainter(canvas, build).draw()
        canvas.restore()
    }
}

// One side elevation. Both forks end on the hubs, and all frames use the
// same seat tube, head tube and bottom bracket, even in the assembly guide.
private class BikePainter(val c: Canvas, val bike: Map<Slot, Part>) {
    private val ink = 0xff19344A.toInt()
    private val rubber = 0xff122237.toInt()
    private val steel = 0xff7796A8.toInt()
    private val white = 0xffF8FFFF.toInt()
    private val honey = 0xffFFB536.toInt()
    private val ghost = 0x3571A7AA
    private val accent = enamel(bike[Slot.PAINT])
    private val frame = if (Slot.FRAME in bike) accent else ghost
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun pen(color: Int, w: Int = 0) = paint.apply {
        this.color = color
        style = if (w == 0) Paint.Style.FILL else Paint.Style.STROKE
        strokeWidth = w.toFloat()
    }
    private fun line(color: Int, w: Int, x: Int, y: Int, u: Int, v: Int) =
        c.drawLine(x.toFloat(), y.toFloat(), u.toFloat(), v.toFloat(), pen(color, w))

    private fun disc(x: Int, y: Int, r: Int, color: Int, w: Int = 0) =
        c.drawCircle(x.toFloat(), y.toFloat(), r.toFloat(), pen(color, w))

    private fun box(x: Int, y: Int, w: Int, h: Int, color: Int, radius: Float = 3f) =
        c.drawRoundRect(x.toFloat(), y.toFloat(), (x+w).toFloat(), (y+h).toFloat(),
            radius, radius, pen(color))

    private fun wheel(x: Int) {
        val type = bike[Slot.WHEELS]
        if (type == null) {
            disc(x, 146, 65, ghost, 5)
            return
        }
        c.save()
        c.translate(x.toFloat(), 146f)
        repeat(if (type == SPEED) 5 else 24) {
            line(if (type == SPEED) ink else steel, if (type == SPEED) 5 else 1, 0, 0, 0, -60)
            c.rotate(if (type == SPEED) 72f else 15f)
        }
        if (type == TRAIL) repeat(44) {
            box(-3, -69, 6, 6, rubber, 1f)
            c.rotate(360f / 44)
        }
        val width = when (type) { SPEED -> 5; TRAIL -> 12; else -> 8 }
        disc(0, 0, 68 - width / 2, rubber, width)
        disc(0, 0, 67 - width, if (type == CLASSIC) 0xffE6B476.toInt() else accent, 3)
        disc(0, 0, 64 - width, if (type == SPEED) ink else steel, if (type == SPEED) 6 else 2)
        if (AMBER in bike.values) {
            c.rotate(if (x == 94) 40f else -65f)
            for (y in listOf(-45, 37)) {
                box(-10, y, 20, 8, ink)
                box(-9, y + 1, 18, 6, honey)
            }
        }
        disc(0, 0, 9, ink)
        c.restore()
    }

    private fun guards() {
        val full = bike[Slot.GUARDS] == FENDERS
        if (Slot.GUARDS !in bike) return
        for (x in listOf(94, 307)) {
            val a = x.toFloat()
            val start = if (full) { if (x == 94) 182f else 205f } else 218f
            c.drawArc(a-74, 72f, a+74, 220f, start, if (full) 123f else 62f, false, pen(ink, 5))
            c.drawArc(a-75, 71f, a+75, 221f, start, if (full) 123f else 62f, false, pen(if (full) steel else accent, 2))
            if (full) line(steel, 2, x, 146, x-70, 122)
        }
        line(ink, 3, 135, 85, 155, 87)
    }

    private fun chassis() {
        fun tube(x: Int, y: Int, u: Int, v: Int, width: Int) {
            if (frame != ghost) line(ink, width+3, x, y, u, v)
            line(frame, width, x, y, u, v)
        }
        tube(94, 146, 186, 153, 5)
        tube(94, 146, 157, 89, 5)
        tube(151, 74, 186, 153, 8)
        tube(269, 94, 307, 146, 7)
        tube(260, 61, 270, 96, 10)
        when (bike[Slot.FRAME]) {
            ROAD -> {
                tube(155, 79, 263, 71, 7)
                tube(186, 153, 268, 91, 10)
                line(white, 4, 216, 130, 239, 113)
            }
            MTB -> {
                tube(163, 103, 262, 68, 11)
                tube(186, 153, 268, 91, 13)
                line(ink, 7, 169, 104, 210, 135)
                line(honey, 9, 181, 113, 197, 125)
                line(steel, 10, 274, 101, 298, 134)
                line(ink, 13, 288, 120, 302, 139)
                line(accent, 6, 291, 124, 297, 132)
            }
            else -> {
                val step = Path().apply {
                    moveTo(178f, 136f)
                    cubicTo(226f, 143f, 241f, 102f, 265f, 78f)
                }
                if (frame != ghost) c.drawPath(step, pen(ink, 15))
                c.drawPath(step, pen(frame, 12))
                tube(186, 153, 268, 94, 4)
            }
        }
        if (frame != ghost) {
            line(white, 4, 161, 98, 165, 107)
            line(ink, 3, 167, 112, 168, 114)
            line(ink, 3, 254, 61, 266, 58)
            for (x in listOf(94, 307)) {
                disc(x, 146, 6, ink)
                disc(x, 146, 3, white)
            }
        }
    }

    private fun drivetrain() {
        if (Slot.PEDALS !in bike) {
            disc(186, 153, 14, ghost, 4)
            return
        }
        val grip = GRIP in bike.values
        line(ink, 2, 94, 139, 186, 137)
        line(ink, 2, 94, 153, 186, 169)
        disc(186, 153, 17, ink)
        disc(186, 153, 12, steel, 2)
        line(ink, 6, 167, 134, 205, 172)
        disc(186, 153, 4, white)
        for ((x,y) in listOf(167 to 134, 205 to 172)) {
            box(x-12, y-4, 24, 9, rubber)
            box(x-9, y-2, 18, 4, if (grip) accent else honey)
            if (grip) for (i in -1..1) line(ink, 2, x+i*6, y-4, x+i*6, y+3)
        }
    }

    private fun cockpit() {
        val bars = bike[Slot.BARS]
        val color = if (bars == null) ghost else ink
        line(color, 6, 259, 59, 254, 40)
        line(color, 6, 254, 40, 275, 34)
        when (bars) {
            DROP -> {
                val hook = Path().apply {
                    moveTo(275f, 34f)
                    cubicTo(307f, 28f, 303f, 60f, 287f, 60f)
                    lineTo(279f, 60f)
                }
                c.drawPath(hook, pen(ink, 8))
                line(accent, 6, 281, 60, 287, 60)
                line(ink, 5, 292, 36, 296, 28)
            }
            FLAT -> {
                line(ink, 6, 261, 38, 300, 31)
                line(rubber, 10, 286, 33, 302, 30)
                line(accent, 3, 300, 26, 302, 34)
            }
            else -> {
                line(color, 6, 275, 34, 252, 22)
                line(if (bars == null) ghost else 0xff9A522D.toInt(), 10, 252, 22, 231, 25)
            }
        }
        if (SILVER in bike.values) {
            line(ink, 4, 275, 33, 275, 25)
            disc(275, 23, 8, ink)
            disc(275, 23, 6, steel)
            disc(273, 21, 2, white)
        }
        val seat = bike[Slot.SEAT]
        val soft = seat == SOFT
        val leather = if (seat == null) ghost else ink
        line(leather, 7, 151, 74, 141, 51)
        line(leather, 5, 133, 57, 153, 55)
        box(116, 44, 53, if (soft) 12 else 8, leather, 6f)
        if (soft) {
            box(113, 41, 31, 17, ink, 8f)
            line(0xffB66A39.toInt(), 7, 119, 47, 140, 47)
        } else if (seat != null) line(accent, 3, 121, 46, 146, 46)
    }

    private fun accessories() {
        if (Slot.RACK in bike) {
            line(ink, 3, 94, 146, 57, 61)
            line(ink, 3, 94, 146, 120, 61)
            line(ink, 3, 116, 61, 152, 78)
            line(ink, 6, 46, 61, 124, 61)
            if (BAG in bike.values) {
                box(48, 62, 70, 52, ink, 10f)
                box(51, 65, 64, 46, accent, 8f)
                box(50, 64, 66, 20, ink, 7f)
                box(76, 80, 14, 8, honey)
                box(58, 101, 19, 4, white)
            }
        }
        if (BEAMS in bike.values) {
            line(ink, 4, 262, 69, 286, 76)
            box(278, 68, 20, 15, ink, 6f)
            box(291, 70, 6, 11, honey)
            line(ink, 4, 145, 66, 136, 69)
            box(129, 63, 12, 12, ink)
            box(129, 65, 7, 8, 0xffFF4353.toInt())
            for (dy in listOf(-7, 0, 7)) line(honey, 2, 302, 76+dy, 312, 76+2*dy)
        }
    }

    fun draw() {
        c.drawOval(13f, 207f, 387f, 224f, pen(0x19034350))
        wheel(94)
        wheel(307)
        guards()
        chassis()
        cockpit()
        drivetrain()
        accessories()
    }
}
