package pl.rowerowymistrz.app.ui.components

import android.graphics.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private const val white = -0x9070a
private val ink = 0xff142638.toInt()
private val steel = 0xff657783.toInt()

private class Plate(val c: android.graphics.Canvas) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeJoin = Paint.Join.ROUND; strokeCap = Paint.Cap.ROUND }
    fun pen(color: Int, w: Float = 0f) = p.apply {
        shader = null
        this.color = color
        style = if (w == 0f) Paint.Style.FILL else Paint.Style.STROKE
        strokeWidth = w
    }
    fun line(x: Float, y: Float, a: Float, b: Float, color: Int, width: Float) =
        c.drawLine(x,y,a,b,pen(color,width))
    fun bike(x: Float, y: Float, scale: Float, color: Int) {
        c.save()
        c.translate(x,y)
        c.scale(scale,scale)
        for (i in listOf(-17f,17f)) c.drawCircle(i,6f,10f,pen(color,3f))
        val frame = Path().apply {
            moveTo(-17f,6f); lineTo(-8f,-8f); lineTo(0f,6f); close()
            lineTo(11f,-8f); lineTo(17f,6f)
            moveTo(0f,6f); lineTo(11f,-8f); lineTo(8f,-16f); lineTo(14f,-16f)
            moveTo(-8f,-8f); lineTo(-10f,-12f); moveTo(-14f,-12f); lineTo(-6f,-12f)
        }
        c.drawPath(frame,pen(color,3f))
        c.restore()
    }
    fun head(code: String) {
        val x = if (code == "S-2") 88f else 128f
        val cyclist = code == "S-6"
        val count = if (cyclist) 2 else 3
        fun casing(mid: Float, top: Float, bottom: Float) {
            c.drawRoundRect(mid-53,top,mid+53,bottom,14f,14f,pen(ink))
            c.drawRoundRect(mid-49,top+3,mid+49,bottom-4,11f,11f,pen(steel).apply {
                shader = LinearGradient(mid-49,0f,mid+49,0f,0xff556679.toInt(),0xff1C2836.toInt(),Shader.TileMode.CLAMP)
            })
        }
        casing(x,0f,count*84f+4f)
        if (code == "S-2") casing(x+98,168f,256f)
        for (i in 0 until count + if (code == "S-2") 1 else 0) {
            val a = if (i == 3) x+98 else x
            val b = 45f+minOf(i,2)*83
            val green = 0xff47ff98.toInt()
            val active = if (code == "S-1-green") 2 else if (cyclist) 1 else 0
            c.drawCircle(a,b,39f,pen(ink))
            c.drawCircle(a,b,34f,pen(0xff081621.toInt()))
            if (i == 3) {
                line(a-21,b,a+20,b,green,8f)
                line(a+20,b,a+4,b-16,green,8f)
                line(a+20,b,a+4,b+16,green,8f)
            } else if (cyclist) bike(a,b,.99f,if (i == active) green else 0xff783239.toInt())
            else {
                val lamp = if (i != active) 0xff394656.toInt() else if (i == 0) 0xffff3737.toInt() else green
                c.drawCircle(a,b,31f,pen(lamp).apply {
                    shader = RadialGradient(a-6,b-4,39f,if (i==active) Color.WHITE else 0xff495868.toInt(),lamp,Shader.TileMode.CLAMP)
                })
            }
            c.drawArc(a-39,b-41,a+39,b+34,196f,148f,false,pen(0xff101E2B.toInt(),7f))
            c.drawArc(a-39,b-43,a+39,b+31,200f,140f,false,pen(0xffA4B5BF.toInt(),2f))
        }
    }

    // Orthogonal road coordinates transformed by one four-point perspective mapping.
    fun scene(code: String) {
        c.clipRect(0f,0f,360f,210f)
        c.drawRect(0f,0f,360f,210f,pen(0xffD3EEE9.toInt()))
        for (i in 0..15) c.drawCircle(i*25f,40f,16f + (i*7%14),pen(if(i%2==0) 0xff7FC484.toInt() else 0xff61AB87.toInt()))
        c.drawRect(0f,42f,360f,210f,pen(0xff9ED176.toInt()))
        c.save()
        if (code.startsWith("S-")) c.translate(if (code == "S-2") -40f else -9f,0f)
        val matrix = Matrix()
        matrix.setPolyToPoly(floatArrayOf(0f,0f,240f,0f,240f,300f,0f,300f),0,
            floatArrayOf(120f,42f,240f,42f,333f,210f,27f,210f),0,4)
        c.concat(matrix)
        fun rect(x: Int, y: Int, u: Int, v: Int, color: Int) =
            c.drawRect(x.toFloat(),y.toFloat(),u.toFloat(),v.toFloat(),pen(color))
        rect(-52,0,292,300,0xffDDD6C1.toInt())
        for (i in 0..14) rect(-52,20*i,292,20*i+1,0xffB9B7AD.toInt())
        rect(-5,0,245,300,white)
        rect(0,0,240,300,0xff495A6B.toInt())
        val red = 0xffBF5044.toInt()
        when(code) {
            "P-10" -> repeat(6) { rect(10+it*40,116,30+it*40,256,white) }
            "P-11" -> {
                rect(-250,132,490,244,red)
                repeat(6) {
                    rect(it*40,132,it*40+20,152,white)
                    rect(it*40,224,it*40+20,244,white)
                }
                bike(119f,187f,1.35f,white)
            }
            "P-13" -> repeat(5) {
                val x = it*23f+134
                c.drawPath(Path().apply { moveTo(x-9,189f); lineTo(x+9,189f); lineTo(x,224f); close() },pen(white))
            }
            "P-23" -> {
                rect(151,0,240,300,red)
                rect(146,0,151,300,white)
                bike(195f,212f,1.25f,white)
            }
        }
        for (i in 0..7) {
            val y = i*40
            val center = if (code == "P-23") 73 else 120
            if (code !in listOf("P-10","P-11") || y < 90 || y > 260) rect(center-2,y,center+2,y+20,white)
        }
        c.restore()
        if (!code.startsWith("S-")) return
        c.translate(if (code == "S-2") -2f else 30f,0f)
        c.drawOval(272f,184f,333f,198f,pen(0x44132331))
        c.drawRect(294f,62f,304f,192f,pen(steel))
        line(296f,66f,296f,190f,white,2f)
        c.drawRoundRect(289f,177f,309f,193f,3f,3f,pen(ink))
        c.save()
        c.translate(299f,7f)
        val k = if (code == "S-2") .38f else .52f
        c.scale(k,k)
        c.translate(if(code=="S-2") -88f else -128f,0f)
        head(code)
        c.restore()
    }
}

internal fun drawSignalHead(canvas: android.graphics.Canvas, code: String) = Plate(canvas).head(code)

@Composable
internal fun RoadPlate(code: String, description: String, modifier: Modifier) {
    Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(androidx.compose.ui.graphics.Color(0xffD3EEE9))
        .semantics { contentDescription = description }) {
        val c = drawContext.canvas.nativeCanvas
        val u = minOf(size.width/360f,size.height/210f)
        c.save()
        c.translate((size.width-360*u)/2,(size.height-210*u)/2)
        c.scale(u,u)
        Plate(c).scene(code)
        c.restore()
    }
}
