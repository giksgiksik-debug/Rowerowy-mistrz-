package pl.rowerowymistrz.app.ui.officer

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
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
    }
}

// Shoe soles at (0,0), cap at -180. The same local joints are used for street and lesson.
internal fun drawOfficer(c: AndroidCanvas, pose: OfficerPose, x: Float, y: Float, height: Float, sweep: Float = 0f) {
    val ink = 0xff10263E.toInt()
    val uniform = 0xff254979.toInt()
    val face = 0xffEEAB7C.toInt()
    val lime = 0xffD8F341.toInt()
    val white = 0xffF7FFFF.toInt()
    val side = pose in listOf(SIDE, CHANGE, PALM, LEFT)
    val back = pose == BACK
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    fun rect(x: Int, y: Int, w: Int, h: Int, color: Int, r: Float = 3f) {
        p.color = color
        c.drawRoundRect(x.toFloat(), y.toFloat(), (x+w).toFloat(), (y+h).toFloat(), r, r, p)
    }
    fun line(x: Int, y: Int, a: Int, b: Int, width: Int, color: Int) {
        p.color = color
        p.strokeWidth = width.toFloat()
        c.drawLine(x.toFloat(),y.toFloat(),a.toFloat(),b.toFloat(),p)
    }
    fun dot(x: Int, y: Int, r: Int, color: Int) {
        p.color = color
        c.drawCircle(x.toFloat(), y.toFloat(), r.toFloat(), p)
    }
    fun sleeve(x: Int, y: Int, ex: Int, ey: Int, hx: Int, hy: Int) {
        line(x,y,ex,ey,16,ink)
        line(ex,ey,hx,hy,14,ink)
        line(x,y,ex,ey,12,uniform)
        line(ex,ey,hx,hy,10,uniform)
        line((x+ex)/2,(y+ey)/2,(x*2+ex)/3,(y*2+ey)/3,12,lime)
        line((ex+hx*3)/4,(ey+hy*3)/4,hx,hy,11,white)
        dot(hx,hy,7,ink)
        dot(hx,hy,5,white)
    }
    fun palm(x: Int, y: Int) {
        rect(x-10,y-19,20,25,ink,7f)
        rect(x-8,y-17,16,21,white,6f)
        for (i in -1..1) line(x+i*4,y-15,x+i*4,y-9,1,0xff8496AA.toInt())
        line(x-6,y-2,x-11,y-9,6,ink)
        line(x-6,y-2,x-11,y-9,4,white)
    }
    c.save()
    c.translate(x,y)
    c.scale(height/180f,height/180f)
    for (s in listOf(-1,1)) {
        val foot = if (side) s*14 else s*19
        line(s*8,-81,s*12,-46,19,ink)
        line(s*12,-46,foot,-10,17,ink)
        line(s*8,-78,s*12,-45,13,uniform)
        line(s*12,-45,foot,-12,11,uniform)
        rect(foot-8,-24,16,6,white,1f)
        rect(foot-(if (side || s<0) 15 else 8),-12,23,12,ink,5f)
    }
    if (side) when (pose) {
        CHANGE -> {
            sleeve(-9,-125,-23,-161,-24,-201)
            palm(-24,-201)
        }
        LEFT -> sleeve(-12,-124,-47,-124,-80,-124)
        else -> sleeve(-10,-124,-20,-98,-21,-73)
    }
    val half = if (side) 16 else 23
    rect(-half,-134,half*2,57,ink,10f)
    rect(-half+2,-132,half*2-4,47,lime,8f)
    line(-half+4,-98,half-4,-98,6,white)
    if (!side) {
        for (s in listOf(-1,1)) line(s*13,-129,s*13,-102,5,white)
        if (!back) line(0,-131,0,-87,2,ink)
        rect(-21,-120,42,14,uniform)
        p.color = white
        p.textSize = 9f
        p.textAlign = Paint.Align.CENTER
        p.isFakeBoldText = true
        c.drawText("POLICJA",0f,-110f,p)
    }
    rect(-half,-86,half*2,8,ink)
    rect(half-10,-90,12,15,ink)
    rect(-8,-145,16,14,face)
    rect(-18,-171,36,37,ink,14f)
    if (!back) {
        rect(-16,-167,if (side) 25 else 32,32,face,12f)
        if (side) {
            dot(-16,-148,4,face)
            dot(7,-149,5,face)
        }
        dot(if (side) -11 else -7,-153,2,ink)
        if (!side) dot(7,-153,2,ink)
        line(if (side) -14 else -4,-142,if (side) -9 else 4,-142,2,ink)
    }
    rect(-21,-180,42,19,ink,8f)
    rect(-20,-179,40,12,white,7f)
    rect(if (side) -29 else -18,-165,if (side) 28 else 36,6,ink)
    if (!back) dot(if (side) -12 else 0,-170,4,uniform)
    when (pose) {
        FRONT, BACK -> for (s in listOf(-1,1)) sleeve(s*23,-123,s*29,-97,s*30,-72)
        ACROSS -> for (s in listOf(-1,1)) sleeve(s*23,-124,s*52,-124,s*81,-124)
        PALM -> {
            sleeve(3,-124,33,-124,33,-154)
            palm(33,-154)
        }
        RIGHT -> {
            sleeve(23,-123,29,-97,30,-72)
            val arc = Math.PI * sweep
            val hx = -22 - (58 * kotlin.math.cos(arc)).toInt()
            val hy = -123 + (11 * kotlin.math.sin(arc)).toInt()
            sleeve(-22,-123,(-22+hx)/2,hy,hx,hy)
        }
        LEFT -> {
            val hand = (15 - sweep*77).toInt()
            sleeve(7,-120,(hand+10)/2,-111,hand,-115)
        }
        else -> sleeve(6,-124,13,-97,16,-72)
    }
    c.restore()
}
