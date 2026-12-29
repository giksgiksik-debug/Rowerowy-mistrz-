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
internal fun Bicycle(build: Map<Slot, Part>, modifier: Modifier, wheelDegrees: Float = 0f) {
    Canvas(modifier) {
        val scale = min(size.width / 400f, size.height / 236f)
        val canvas = drawContext.canvas.nativeCanvas
        canvas.save()
        canvas.translate((size.width - 400 * scale) / 2, (size.height - 236 * scale) / 2)
        canvas.scale(scale, scale)
        BikePainter(canvas, build, wheelDegrees).draw()
        canvas.restore()
    }
}

// Side elevation. The guides and the fitted parts use the same local anchors.
private class BikePainter(val c: Canvas, val bike: Map<Slot, Part>, val wheelDegrees: Float) {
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

    private val style = bike[Slot.FRAME]
    private val rear = when (style) { BMX -> 113; CHOPPER -> 77; FAT -> 87; else -> 94 }
    private val front = when (style) { BMX -> 299; CHOPPER -> 325; FAT -> 320; else -> 319 }
    private val radius = when (style) { BMX -> 51; CHOPPER -> 57; FAT -> 71; else -> 68 }
    // Offset the seat post and the top of the steering tube as a single unit with their fittings.
    private val sx = when (style) { BMX -> 7; CHOPPER -> -17; FAT -> -5; else -> 0 }
    private val sy = when (style) { BMX -> 29; CHOPPER -> 25; MTB -> 5; else -> 0 }
    private val hx = when (style) { BMX -> -11; CHOPPER -> -16; FAT -> -3; else -> 0 }
    private val hy = when (style) { BMX -> 12; CHOPPER -> -3; MTB, FAT -> -3; else -> 0 }

    private fun wheel(x: Int) {
        val type = bike[Slot.WHEELS]
        if (type == null) {
            disc(x, 146, radius-3, ghost, 5)
            return
        }
        c.save()
        c.translate(x.toFloat(), 146f)
        c.scale(radius / 68f, radius / 68f)
        c.rotate(wheelDegrees)
        val fat = type == BALLOON
        val tread = type == TRAIL || fat
        val width = when (type) { SPEED -> 4; TRAIL -> 12; BALLOON -> 23; else -> 8 }
        val inner = 68 - width
        val count = when (type) { SPEED -> 16; BALLOON -> 8; else -> 24 }
        repeat(count) {
            line(if (fat) ink else steel, if (fat) 5 else 1, 0, 0, 0, -inner)
            c.rotate(360f / count)
        }
        if (tread) repeat(if (fat) 32 else 40) {
            box(-3, -69, if (fat) 9 else 6, 6, rubber, 1f)
            c.rotate(if (fat) 11.25f else 9f)
        }
        disc(0, 0, 68 - width/2 - if (tread) 2 else 0, rubber, width)
        if (tread) {
            disc(0, 0, inner+3, 0xff304459.toInt(), 2)
            c.drawArc(-63f, -63f, 63f, 63f, 213f, 92f, false, pen(0xff45596E.toInt(), 2))
        }
        disc(0, 0, inner, if (type == CLASSIC) 0xffE6B476.toInt() else accent, if (type == SPEED) 1 else 3)
        disc(0, 0, inner-2, if (type == SPEED) ink else steel, 2)
        if (fat) repeat(24) {
            disc(0, -50, 2, steel)
            c.rotate(15f)
        }
        if (AMBER in bike.values) {
            c.rotate(if (x == rear) 40f else -65f)
            val offset = if (fat) 32 else 41
            for (y in listOf(-offset-4, offset-4)) {
                box(-10, y, 20, 8, ink)
                box(-9, y + 1, 18, 6, honey)
            }
        }
        disc(0, 0, if (tread) 13 else 9, ink)
        if (tread) disc(0, 0, 10, steel, 2)
        c.restore()
    }

    private fun guards() {
        val full = bike[Slot.GUARDS] == FENDERS
        if (Slot.GUARDS !in bike) return
        for (x in listOf(rear, front)) {
            val a = x.toFloat()
            val r = radius + 6f
            val start = if (full) { if (x == rear) 182f else 205f } else 218f
            val sweep = if (full) 123f else 62f
            c.drawArc(a-r, 146-r, a+r, 146+r, start, sweep, false, pen(ink, 5))
            c.drawArc(a-r, 145-r, a+r, 145+r, start, sweep, false, pen(if (full) steel else accent, 2))
            // The front arc starts at 205°. Anchor both stays on the arc at 210°.
            if (full) line(steel, 2, x, 146, x - (0.866f*r).toInt(), 146 - (0.5f*r).toInt())
        }
        line(ink, 3, rear+39, 150-radius, 155+sx, 87+sy)
    }

    private fun chassis() {
        fun tube(x: Int, y: Int, u: Int, v: Int, width: Int) {
            if (frame != ghost) line(ink, width+3, x, y, u, v)
            line(frame, width, x, y, u, v)
            if (width >= 7 && frame != ghost) {
                line(0x50000000, 2, x+1, y+2, u+1, v+2)
                line(0x80FFFFFF.toInt(), 2, x-1, y-2, u-1, v-2)
            }
        }
        tube(rear, 146, 186, 153, 5)
        tube(rear, 146, 157+sx, 89+sy, 5)
        tube(151+sx, 74+sy, 186, 153, if (style == FAT) 12 else 8)
        val forkY = when (style) {
            MTB, FAT -> 83
            CHOPPER, BMX -> 94 + hy
            else -> 88
        }
        if (style == CITY || style == null) {
            val blade = Path().apply {
                moveTo(269f, forkY.toFloat())
                cubicTo(281f, 119f, 289f, 141f, front.toFloat(), 146f)
            }
            if (frame != ghost) c.drawPath(blade, pen(ink, 11))
            c.drawPath(blade, pen(frame, 8))
            if (frame != ghost) c.drawPath(blade, pen(0x70FFFFFF, 2))
        } else tube(269+hx, forkY, front, 146, if (style == FAT) 12 else 7)
        tube(260+hx, 61+hy, 269+hx, forkY, 10)
        when (style) {
            BMX -> {
                tube(161, 110, 251, 80, 7)
                tube(186, 153, 258, 105, 8)
                for (x in listOf(front, rear)) box(x-12, 141, 24, 10, rubber)
            }
            CHOPPER -> {
                val arch = Path().apply {
                    moveTo(77f, 146f)
                    cubicTo(130f, 56f, 186f, 121f, 248f, 68f)
                }
                c.drawPath(arch, pen(ink, 12))
                c.drawPath(arch, pen(accent, 9))
                c.drawPath(arch, pen(0x65FFFFFF, 2))
                tube(186, 153, 253, 90, 8)
                line(steel, 4, 242, 64, 323, 146)
                line(white, 1, 242, 64, 323, 146)
                line(ink, 4, 250, 86, 260, 82)
            }
            ROAD -> {
                tube(155, 79, 263, 71, 7)
                tube(186, 153, 266, 85, 10)
                line(white, 4, 216, 128, 239, 108)
            }
            FAT -> {
                tube(155, 91, 260, 68, 13)
                tube(186, 153, 265, 81, 18)
                for (x in 211..239 step 9) line(ink, 4, x, 126-(x-211)*9/10, x+1, 134-(x-211)*9/10)
                line(ink, 16, 288, 109, 312, 137)
                line(steel, 3, 288, 107, 311, 134)
            }
            MTB -> {
                tube(163, 103, 262, 66, 11)
                tube(186, 153, 267, 81, 13)
                line(ink, 7, 169, 104, 210, 135)
                line(honey, 9, 181, 113, 197, 125)
                line(steel, 10, 274, 89, 301, 123)
                line(white, 2, 273, 90, 299, 123)
                line(ink, 13, 290, 109, 313, 138)
                line(accent, 6, 295, 115, 303, 125)
            }
            else -> {
                val step = Path().apply {
                moveTo(185f, 150f)
                cubicTo(225f, 150f, 232f, 117f, 264f, 73f)
            }
            if (frame != ghost) c.drawPath(step, pen(ink, 17))
            c.drawPath(step, pen(frame, 14))
            if (frame != ghost) {
                c.save()
                c.translate(-1f,-3f)
                c.drawPath(step, pen(0x70FFFFFF, 3))
                c.restore()
                line(ink, 3, 145, 74, 156, 69)
            }
            }
        }
        if (frame != ghost) {
            line(ink, 3, 254+hx, 61+hy, 266+hx, 58+hy)
            line(ink, 3, 263+hx, forkY+2, 275+hx, forkY-2)
            for (x in listOf(rear, front)) {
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
        if (style == CITY) {
            val cover = Path().apply {
                moveTo(rear.toFloat(), 138f)
                lineTo(184f, 134f)
                cubicTo(212f, 133f, 214f, 171f, 186f, 172f)
                lineTo(rear.toFloat(), 154f)
                quadTo(rear-13f,146f,rear.toFloat(),138f)
                close()
            }
            c.drawPath(cover, pen(ink, 4))
            c.drawPath(cover, pen(accent))
            line(0x70FFFFFF, 2, rear+4, 141, 181, 138)
            line(ink, 3, rear+16, 148, 157, 151)
            disc(rear,146,5,ink)
        } else {
            line(ink, 2, rear, 139, 186, 137)
            line(ink, 2, rear, 153, 186, 169)
        }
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
        c.save()
        c.translate(hx.toFloat(), hy.toFloat())
        val bars = bike[Slot.BARS]
        val color = if (bars == null) ghost else ink
        line(color, 6, 259, 59, 254, 40)
        line(color, 6, 254, 40, 275, 34)
        when (bars) {
            HIGH -> {
                line(ink, 6, 275, 34, 262, 1)
                line(ink, 5, 258, 20, 270, 20)
                line(ink, 5, 254, 40, 260, 2)
                line(rubber, 10, 261, 1, 237, 1)
                line(accent, 3, 240, -3, 240, 5)
            }
            SWEEP -> {
                val sweep = Path().apply {
                    moveTo(275f, 34f)
                    cubicTo(274f, -8f, 240f, 5f, 220f, 25f)
                }
                c.drawPath(sweep, pen(ink, 7))
                c.drawPath(sweep, pen(steel, 3))
                line(rubber, 10, 222, 23, 205, 40)
                line(accent, 3, 203, 35, 210, 41)
            }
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
        c.restore()
        c.save()
        c.translate(sx.toFloat(), sy.toFloat())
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
        c.restore()
    }

    private fun accessories() {
        if (Slot.RACK in bike) {
            line(ink, 3, rear, 146, 57, 61)
            line(ink, 3, rear, 146, 120, 61)
            line(ink, 3, 116, 61, 152+sx, 78+sy)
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
            c.save()
            c.translate(hx.toFloat(), hy.toFloat() + if (DROP in bike.values) 16f else 0f)
            line(ink, 4, 260, 58, 277, 51)
            box(269, 44, 13, 13, ink, 5f)
            box(278, 46, 5, 9, honey)
            for (dy in listOf(-4, 0, 4)) line(honey, 2, 286, 51+dy, 293, 51+dy)
            c.restore()
            c.save()
            c.translate(sx.toFloat(), sy.toFloat())
            line(ink, 4, 145, 66, 136, 69)
            box(129, 63, 12, 12, ink)
            box(129, 65, 7, 8, 0xffFF4353.toInt())
            c.restore()
        }
    }

    fun draw() {
        val floor = 146f + radius
        c.translate(0f, if (HIGH in bike.values || SWEEP in bike.values) 10f else 0f)
        if (style == BMX) c.scale(1.09f, 1.09f, 200f, 110f)
        c.drawOval(rear-60f, floor-6, front+60f, floor+8, pen(0x19034350))
        for (x in listOf(rear, front)) {
            c.drawOval(x-31f, floor-2, x+31f, floor+3, pen(0x26034350))
            wheel(x)
        }
        guards()
        chassis()
        cockpit()
        drivetrain()
        accessories()
    }
}
