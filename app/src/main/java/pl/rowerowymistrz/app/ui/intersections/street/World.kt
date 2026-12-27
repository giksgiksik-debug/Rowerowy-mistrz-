package pl.rowerowymistrz.app.ui.intersections.street

import android.graphics.*
import pl.rowerowymistrz.app.domain.education.*
import kotlin.math.*

internal data class Point(val x: Double, val z: Double, val h: Double = 0.0)
internal data class Screen(val x: Float, val y: Float)
internal class Pose(val x: Double, val z: Double, val angle: Double) {
    private val sin = sin(angle)
    private val cos = cos(angle)
    fun at(right: Double, forward: Double, up: Double = 0.0) =
        Point(x + cos*right + sin*forward, z - sin*right + cos*forward, up)
}

// Metres east, north and above the roadway. A single focal length keeps circles
// circular across aspect ratios. The near plane clips surfaces before projection.
internal class World(
    val canvas: Canvas, val w: Float, val h: Float, val mission: RiderMission,
    val step: RiderStep, val view: Double, val progress: Double
) {
    val circle = mission.spec.layout == IntersectionLayout.ROUNDABOUT
    val ride = when (step.phase) {
        RiderPhase.DONE -> if (mission.officer?.enter == false) 0.0 else 1.0
        RiderPhase.RIDING -> progress
        else -> 0.0
    }
    private val turn = when (mission.cyclist.turn) {
        TurnIntent.LEFT -> -1
        TurnIntent.RIGHT -> 1
        else -> 0
    }
    private val start = if (circle) -14.0 else if (mission.officer != null) -8.7 else -10.0
    private val entry = if (circle) -7.0 else -4.0
    private val radius = if (turn < 0) 1.6-entry else -1.6-entry
    private val theta = ((ride-.34)/.41).coerceIn(0.0,1.0)*PI/2
    private val exit = (ride-.75).coerceAtLeast(0.0)*32
    val eyeX = 1.6 + turn*(radius*(1-cos(theta))+exit) + view*.18
    val eyeZ = when {
        turn == 0 -> start + ride*21
        ride < .34 -> start+(entry-start)*ride/.34
        else -> entry+radius*sin(theta)
    } + abs(view)*.28
    val yaw = view*(if (view > 0) .68 else .83)+turn*theta
    private val c = cos(yaw)
    private val s = sin(yaw)
    val horizon = h*.42f
    // Fit the top of the combined S-2 / D-6 installation in a short viewport.
    val focal = if (mission.officer == null) min(w*.554, h*.65)
        else min(w*(if (mission.officer.green != null || mission.officer.priority) .74 else 1.23), h*1.17)
    private val eyeHeight = 1.62 + .016*sin(ride*PI*10)
    private val brush = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val path = Path()
    private val layers = mutableListOf<Pair<Double, () -> Unit>>()
    fun depth(p: Point) = (p.x-eyeX)*s + (p.z-eyeZ)*c
    fun project(p: Point): Screen {
        val scale = focal/depth(p).coerceAtLeast(.18)
        return Screen((w*.5 + ((p.x-eyeX)*c-(p.z-eyeZ)*s)*scale).toFloat(),
            (horizon + (eyeHeight-p.h)*scale).toFloat())
    }
    fun objectAt(p: Point, radius: Double, draw: () -> Unit) {
        val d = depth(p)
        if (d < .22) return
        val x = project(p).x
        if (x + radius*focal/d >= 0 && x - radius*focal/d < w) layers.add(d to draw)
    }
    fun compose() { layers.sortByDescending { it.first }; layers.forEach { it.second() } }
    fun fill(color: Int, alpha: Int = 255): Paint {
        brush.shader = null
        brush.style = Paint.Style.FILL
        brush.color = color or 0xff000000.toInt()
        brush.alpha = alpha
        return brush
    }
    fun sky(top: Int, bottom: Int) {
        val p = fill(top)
        p.shader = LinearGradient(0f,0f,0f,horizon,p.color,bottom or 0xff000000.toInt(),Shader.TileMode.CLAMP)
        canvas.drawRect(0f,0f,w,horizon+2,p)
    }
    fun dot(x: Float, y: Float, r: Float, color: Int, alpha: Int = 255) {
        canvas.drawCircle(x,y,r,fill(color,alpha))
    }
    fun oval(x: Float,y: Float,rx: Float,ry: Float,color: Int,alpha: Int = 255) {
        canvas.drawOval(x-rx,y-ry,x+rx,y+ry,fill(color,alpha))
    }
    fun line(a: Screen,b: Screen,width: Float,color: Int,alpha: Int = 255) {
        val paint = fill(color,alpha)
        paint.strokeWidth = width
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(a.x,a.y,b.x,b.y,paint)
    }
    fun face(color: Int,vararg points: Point, alpha: Int = 255) {
        path.rewind()
        var a = points.last()
        var da = depth(a)
        var empty = true
        fun vertex(p: Point) {
            val v = project(p)
            if (empty) path.moveTo(v.x,v.y) else path.lineTo(v.x,v.y)
            empty = false
        }
        for (b in points) {
            val db = depth(b)
            if ((da > .2) != (db > .2)) {
                val k = (.2-da)/(db-da)
                vertex(Point(a.x+k*(b.x-a.x),a.z+k*(b.z-a.z),a.h+k*(b.h-a.h)))
            }
            if (db>.2) vertex(b)
            a=b
            da=db
        }
        if (!empty) {
            path.close()
            canvas.drawPath(path,fill(color,alpha))
        }
    }
    fun slab(color: Int, x: Double,z: Double,x2: Double,z2: Double,y: Double=0.0) =
        face(color,Point(x,z,y),Point(x2,z,y),Point(x2,z2,y),Point(x,z2,y))
    fun disk(x: Double,z: Double,rx: Double,rz: Double,color: Int,alpha: Int=255, count: Int=24) {
        face(color,*Array(count) { i ->
            val t = i*2*PI/count
            Point(x+rx*cos(t),z+rz*sin(t))
        },alpha=alpha)
    }
    fun panel(bitmap: Bitmap, corners: Array<Point>) {
        if (corners.any { depth(it) < .24 }) return
        val target = FloatArray(8)
        corners.forEachIndexed { i,p ->
            val v = project(p)
            target[i*2] = v.x
            target[i*2+1] = v.y
        }
        val a = bitmap.width.toFloat()
        val b = bitmap.height.toFloat()
        val matrix = Matrix()
        if (matrix.setPolyToPoly(floatArrayOf(0f,0f,a,0f,a,b,0f,b),0,target,0,4))
            canvas.drawBitmap(bitmap,matrix,fill(0xffffff))
    }
}
