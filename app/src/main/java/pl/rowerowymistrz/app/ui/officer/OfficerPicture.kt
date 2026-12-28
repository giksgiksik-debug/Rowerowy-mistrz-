package pl.rowerowymistrz.app.ui.officer

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.LinearGradient
import android.graphics.Path
import androidx.core.graphics.PathParser
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pl.rowerowymistrz.app.domain.education.OfficerPose
import pl.rowerowymistrz.app.domain.education.OfficerPose.*
import kotlin.math.min

@Composable
internal fun OfficerPicture(pose: OfficerPose, modifier: Modifier, sweep: Float = 0f) {
    Canvas(modifier.background(Color(0xffDDF4F6), RoundedCornerShape(20.dp))
        .semantics { contentDescription = pose.description }) {
        val c = drawContext.canvas.nativeCanvas
        val scale = min(size.width / 204f, size.height / 246f)
        val y = size.height / 2 + scale * (if (pose == CHANGE) 109 else 92)
        val x = size.width / 2
        c.drawOval(x-52*scale, y-5*scale, x+52*scale, y+7*scale, Paint().apply { color = 0x27144B5F })
        drawOfficer(c, pose, x, y, scale*180, sweep)
        // Trace the sweep on the teaching plate only. Screen right is the officer's left.
        if (pose == RIGHT || pose == LEFT) {
            c.save()
            c.translate(x, y)
            c.scale(if (pose == RIGHT) scale else -scale, scale)
            val guide = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.8f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                color = 0xff007467.toInt()
            }
            val arc = if (pose == RIGHT) "M-80 -111 Q-17 -69 51 -107 M35 -109 L51 -107 L45 -93"
                else "M-4 -99 Q31 -79 76 -114 M60 -114 L76 -114 L71 -100"
            c.drawPath(requireNotNull(PathParser.createPathFromPathData(arc)), guide)
            c.restore()
        }
    }
}

// Reusable outlines in a 180-unit figure space. The street projects the sole, not the centre.
private val outlines = android.util.LruCache<String, Path>(120)

internal fun drawOfficer(c: AndroidCanvas, pose: OfficerPose, x: Float, y: Float, height: Float, sweep: Float = 0f) {
    val ink = 0xFF10213A.toInt()
    val blue = 0xFF355687.toInt()
    val shade = 0xFF1A3257.toInt()
    val white = 0xFFFAFFFF.toInt()
    val silver = 0xFFB4CCDA.toInt()
    val lemon = 0xFFEEFF4A.toInt()
    val green = 0xFFA3C820.toInt()
    val skin = 0xFFFFC48F.toInt()
    val tan = 0xFFD68055.toInt()
    val side = pose == SIDE || pose == CHANGE || pose == PALM || pose == LEFT
    val back = pose == BACK
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    fun path(d: String, fill: Int, line: Float = 0f, end: Int = fill, width: Float = 10f) {
        val shape = outlines.get(d) ?: requireNotNull(PathParser.createPathFromPathData(d)).also { outlines.put(d, it) }
        paint.color = fill
        if (fill != end) paint.shader = LinearGradient(-width, 0f, width, 0f,
            intArrayOf(end, fill, fill, end), floatArrayOf(0f,.26f,.54f,1f), Shader.TileMode.CLAMP)
        paint.style = Paint.Style.FILL
        c.drawPath(shape, paint)
        paint.shader = null
        if (line > 0) {
            paint.style = Paint.Style.STROKE
            paint.color = ink
            paint.strokeWidth = line
            c.drawPath(shape, paint)
            paint.style = Paint.Style.FILL
        }
    }
    fun at(dx: Float, dy: Float, angle: Float = 0f, mirror: Boolean = false, draw: () -> Unit) {
        c.save()
        c.translate(dx,dy)
        c.rotate(angle)
        if (mirror) c.scale(-1f,1f)
        draw()
        c.restore()
    }
    fun foot(far: Boolean) {
        path("M-7 -91 Q-12 -76 -9 -59 L-10 -45 L-8 -42 Q-10 -35 -7 -12 L-8 -7 L7 -7 L8 -17 L7 -36 L9 -44 L8 -51 Q12 -72 9 -88Z",
            if (far) shade else blue, 1.6f, ink)
        path("M-8 -71 L1 -69 L1 -57 L-8 -58Z", shade, 1f)
        path("M-7 -69 L1 -68 L-1 -65 L-7 -66Z M-7 -46 L6 -48 L-5 -43 L5 -41 L-8 -42Z", ink)
        path("M-8 -26 Q0 -23 7 -26 L7 -20 Q0 -18 -8 -20Z", white, .8f, silver)
        path("M-7 -13 L6 -13 L8 -5 L8 -1 L-14 -1 Q-16 -6 -11 -7 L-8 -9Z", shade, 1.5f, ink)
        path("M-14 -4 L8 -4 L8 0 L-14 0Z", ink)
        path("M-10 -8 L-5 -8 L-4 -7 L-10 -7Z M-8 -11 L-3 -11 L-3 -10 L-8 -10Z", silver)
    }
    fun glove(open: Boolean) {
        if (open) {
            path("M-5 0 Q-6 4 -9 10 C-10 13 -8 14 -6 11 L-5 10 L-5 18 Q-4 21 -2.6 19 L-2.6 12 L-2.3 20 Q-1 22 .2 20 L.2 12 L.5 19 Q2 21 3 19 L3 11 L3.4 16 Q5 19 6 16 L6 8 L5 0Z",
                white, 1.35f, silver, 7f)
            path("M-5 5 Q-2 6 -1 11 Q-1 7 -5 5 M-3 10 L5 9 L4 10Z", 0xFF7E9BAB.toInt())
        } else {
            path("M-4 -1 L4 -1 Q6 5 5 10 L2 15 Q-2 17 -4 13 L-5 7 Q-7 9 -7 6 L-6 2Z", white, 1.3f, silver, 6f)
            path("M-3 9 L-1 14 L-2 9Z M0 9 L1 14 L1 9Z M2 8 L3 13 L3 8Z", blue)
        }
    }
    // Segment angles are measured clockwise from a relaxed, downward-pointing arm.
    fun arm(sx: Float, sy: Float, upper: Float, lower: Float, hand: Float = lower,
        open: Boolean = false, depth: Float = 1f, flip: Boolean = false) {
        at(sx,sy,upper) {
            c.scale(1f,depth)
            path("M-8 1 Q-9 -8 0 -8 Q8 -8 8 2 L7 13 L8 20 L6 28 L-6 28 L-8 24 L-7 13Z", blue, 1.55f, ink, 8f)
            path("M-8 4 Q0 6 8 4 L8 10 Q0 12 -8 10Z", lemon, .65f, green)
            path("M-7 13 Q0 15 7 13 L7 17 Q0 19 -7 17Z", white, .6f, silver)
            path("M-7 20 L3 24 L-7 22Z", ink)
            at(0f,26f,lower-upper) {
                path("M-6 -2 Q0 -5 6 -2 L7 6 L5 23 L-5 23 L-7 7Z", blue, 1.4f, ink, 7f)
                path("M-7 8 Q0 10 7 8 L6 24 Q0 26 -6 24Z", white, 1.25f, silver, 7f)
                path("M-6 12 L6 12 L6 14 L-6 14Z", silver)
                at(0f,24f,hand-lower,flip) {
                    c.scale(1f,1f/depth)
                    glove(open)
                }
            }
        }
    }
    c.save()
    c.translate(x,y)
    c.scale(height/180f,height/180f)
    path("M-17 -98 Q-22 -88 -17 -70 L0 -77 L17 -70 Q21 -84 17 -98Z", shade, 1f)
    val stance = if (pose == LEFT) listOf(1,-1) else listOf(-1,1)
    for (s in stance) at(s*8f,-84f,-s*6f,!side && s > 0) {
        c.translate(0f,84f)
        foot(side && s == stance.first())
    }
    if (side) when (pose) {
        CHANGE -> arm(-7f,-134f,139f,179f,180f,true,flip = true)
        LEFT -> arm(-9f,-134f,85f,96f)
        else -> arm(-9f,-134f,20f,4f)
    }
    at(0f,0f) {
        if (side) c.scale(.75f,1f)
        path("M-8 -145 L-22 -139 Q-25 -125 -19 -105 L-20 -91 Q0 -85 20 -91 L19 -105 Q25 -125 22 -139 L8 -145Z", lemon, 1.8f, green, 22f)
        path("M-19 -109 Q0 -106 19 -109 L19 -103 Q0 -100 -19 -103Z M-20 -99 Q0 -96 20 -99 L20 -94 Q0 -91 -20 -94Z", white, .55f, silver, 19f)
        path("M-19 -92 Q0 -89 19 -92 L20 -85 Q0 -82 -20 -85Z", ink, 1f)
        path("M-5 -90 L5 -90 L5 -85 L-5 -85Z", silver, .9f)
        path("M-19 -94 L-10 -93 L-10 -82 L-20 -83Z M11 -93 L19 -94 L20 -83 L11 -82Z", shade, 1.2f)
        if (!side) {
            for (s in listOf(-1,1)) at(0f,0f,mirror = s < 0) {
                path("M10 -144 L16 -141 L14 -110 L9 -110Z", white, .6f, silver)
                path("M9 -143 L20 -140 L19 -137 L9 -139Z", shade, .7f)
            }
            if (!back) path("M-10 -144 L0 -124 L10 -144 L5 -147 L-5 -147Z M-1 -125 L1 -125 L1 -91 L-1 -91Z", shade)
            path("M-18 -125 L18 -125 L18 -113 L-18 -113Z", shade, .9f)
            paint.color = white
            paint.textSize = 7.7f
            paint.isFakeBoldText = true
            paint.textAlign = Paint.Align.CENTER
            c.drawText("POLICJA",0f,-116f,paint)
        }
    }
    path("M-7 -156 L7 -156 L8 -144 L0 -137 L-8 -144Z", skin, 1f, tan)
    path("M-10 -146 L0 -139 L10 -146 L9 -140 L0 -132 L-9 -140Z", shade, 1f)
    if (side && pose != LEFT) {
        path("M-12 -169 Q0 -176 12 -167 L11 -151 L5 -145 L-5 -145 Q-11 -144 -12 -149 L-12 -152 L-15 -153 L-12 -159Z", skin, 1.25f, tan, 14f)
        path("M-9 -169 L12 -170 Q16 -158 10 -150 L5 -148 L4 -155 L-1 -156 L-3 -163Z", ink)
        path("M-1 -157 C7 -162 6 -151 0 -152Z", skin, .7f)
        path("M-12 -161 Q-9 -163 -6 -160 L-12 -160Z M-11 -158 Q-9 -161 -9 -156 Q-11 -155 -11 -158Z M-12 -150 L-7 -151 Q-9 -149 -12 -150Z", ink)
    } else if (back) {
        path("M-13 -166 Q-15 -142 0 -145 Q15 -142 13 -166Z", ink, 1f)
        path("M-11 -161 L-9 -150 L-3 -148 L-6 -157Z", shade)
    } else {
        path("M-12 -164 Q-18 -163 -13 -155 L-11 -154 Q-10 -146 -3 -145 L3 -145 Q10 -146 11 -154 Q17 -160 13 -163 L11 -170 L-11 -170Z", skin, 1.25f, tan, 12f)
        for (s in listOf(-1,1)) at(0f,0f,mirror = s < 0) {
            path("M2 -160 Q5 -163 9 -161 L9 -160 Q6 -161 2 -159Z", ink)
            path("M3 -157 Q6 -161 8 -157 Q5 -155 3 -157Z", white)
            path("M4 -158 Q6 -160 7 -158 Q7 -155 5 -155 Q4 -155 4 -158Z", ink)
            path("M10 -165 L13 -165 L11 -156Z", ink)
        }
        path("M0 -158 L-2 -153 L2 -153 L0 -154Z", tan)
        path("M-5 -151 Q0 -149 5 -151 Q1 -146 -5 -151Z", ink)
    }
    path("M-14 -165 L-17 -173 Q-14 -180 0 -180 Q14 -180 17 -173 L14 -165Z", white, 1.45f, silver, 17f)
    path("M-14 -170 Q0 -172 14 -170 L14 -165 L-14 -165Z", shade, 1f)
    if (!back) {
        path(if (side && pose != LEFT) "M-14 -166 L5 -166 L-10 -162 L-24 -162Z"
            else "M-14 -166 L14 -166 Q11 -161 0 -163 Q-11 -161 -14 -166Z", ink, 1f)
        at(if (side && pose != LEFT) -9f else 0f, -171f) {
            path("M-4 -3 L4 -3 L3 2 L0 5 L-3 2Z", blue, .9f)
            path("M0 -2 L1 -1 L3 -2 L2 1 L0 3 L-2 1 L-3 -2 L-1 -1Z", white)
        }
    }
    when (pose) {
        FRONT, BACK -> {
            arm(-21f,-133f,11f,3f)
            arm(21f,-133f,-11f,-3f,flip = true)
        }
        ACROSS -> {
            arm(-21f,-133f,90f,90f)
            arm(21f,-133f,-90f,-90f,flip = true)
        }
        PALM -> arm(4f,-132f,-90f,180f,180f,true)
        LEFT -> {
            // Forearm swings towards the far wrist, foreshortened as it points at the viewer.
            arm(6f,-128f,76f,97f,90f,depth = .31f + .66f*sweep)
        }
        RIGHT -> {
            arm(21f,-133f,-11f,-3f,flip = true)
            val a = (Math.PI * sweep).toFloat()
            val extent = kotlin.math.cos(a)
            val angle = 90f * extent / (kotlin.math.abs(extent) + .08f)
            arm(-21f,-131f,angle,angle,angle,depth = .32f + .68f*kotlin.math.abs(extent))
        }
        else -> arm(5f,-132f,-15f,3f,flip = true)
    }
    c.restore()
}
