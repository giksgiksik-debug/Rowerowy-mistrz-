package pl.rowerowymistrz.app.ui.officer

import android.graphics.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pl.rowerowymistrz.app.R
import pl.rowerowymistrz.app.domain.education.OfficerPose
import pl.rowerowymistrz.app.domain.education.OfficerPose.*

@Composable
internal fun officerArt(): OfficerArt {
    val resources = LocalContext.current.resources
    return remember(resources) { OfficerArt(resources) }
}

// Each image is a whole pose. Scale about the shoe soles, never articulate a flat limb.
internal class OfficerArt(resources: android.content.res.Resources) {
    private val sheet = BitmapFactory.decodeResource(resources, R.drawable.officer_sheet)
    private val palm = BitmapFactory.decodeResource(resources, R.drawable.traffic_stop)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    fun draw(c: android.graphics.Canvas, pose: OfficerPose, x: Float, y: Float, height: Float, otherSide: Boolean = false) {
        val crop = when (pose) {
            FRONT -> Rect(106,0,239,325)
            BACK -> Rect(429,0,570,325)
            SIDE -> if (otherSide) Rect(130,660,220,989) else Rect(781,0,868,325)
            CHANGE -> Rect(130,326,215,655)
            ACROSS -> Rect(340,330,658,655)
            PALM -> Rect(64,0,225,429)
            LEFT -> Rect(390,660,550,990)
            RIGHT -> Rect(656,660,903,990)
        }
        val anchor = when (pose) {
            PALM -> 136
            LEFT -> 503
            RIGHT -> 838
            else -> crop.centerX()
        }
        val scale = height / if (pose == CHANGE) 284f else crop.height().toFloat()
        c.save()
        c.translate(x,y)
        c.scale(scale,scale)
        c.translate(-anchor.toFloat(),-crop.bottom.toFloat())
        c.clipRect(crop)
        if (pose == PALM) {
            // Orient the open glove as a left palm. Keep the sleeve and cuff fixed.
            c.save()
            c.clipOutRect(178,20,220,72)
            c.drawBitmap(palm,0f,0f,paint)
            c.restore()
            c.clipRect(178,20,220,72)
            c.scale(-1f,1f,199f,50f)
            c.drawBitmap(palm,0f,0f,paint)
        } else c.drawBitmap(sheet,0f,0f,paint)
        c.restore()
    }
}

@Composable
internal fun OfficerPicture(pose: OfficerPose, modifier: Modifier, sweep: Float = 0f, otherSide: Boolean = false) {
    val art = officerArt()
    Canvas(modifier.background(Color(0xffDDF4F6), RoundedCornerShape(20.dp))
        .semantics { contentDescription = if (otherSide) "Prawy bok, ręce opuszczone" else pose.description }) {
        val c = drawContext.canvas.nativeCanvas
        val unit = minOf(size.width / 226f, size.height / if (pose == CHANGE) 224f else 202f)
        val y = size.height / 2 + unit * (if (pose == CHANGE) 104 else 90)
        val x = size.width / 2 + if (pose == LEFT || pose == RIGHT) unit * 15 else 0f
        c.drawOval(x-40*unit,y-5*unit,x+40*unit,y+5*unit,Paint().apply { color = 0x29154960 })
        art.draw(c,pose,x,y,unit*180,otherSide)
        if (pose == LEFT || pose == RIGHT) {
            c.save()
            c.translate(x,y)
            c.scale(if (pose == RIGHT) unit else -unit, unit)
            val brush = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3.5f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                color = 0xff006857.toInt()
            }
            val path = Path().apply {
                if (pose == RIGHT) { moveTo(-91f,-111f); quadTo(-24f,-62f,62f,-112f) }
                else { moveTo(-9f,-89f); quadTo(33f,-63f,82f,-108f) }
            }
            val measure = PathMeasure(path,false)
            val point = FloatArray(2)
            measure.getPosTan(measure.length * sweep.coerceIn(0f,1f),point,null)
            c.drawPath(path,brush)
            val arrow = if (pose == RIGHT) 62f else 82f
            val top = if (pose == RIGHT) -112f else -108f
            c.drawLine(arrow-13,top,arrow,top,brush)
            c.drawLine(arrow-4,top+13,arrow,top,brush)
            brush.style = Paint.Style.FILL
            c.drawCircle(point[0],point[1],5f,brush)
            c.restore()
        }
    }
}
