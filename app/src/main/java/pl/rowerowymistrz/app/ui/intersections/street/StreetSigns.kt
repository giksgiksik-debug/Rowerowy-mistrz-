package pl.rowerowymistrz.app.ui.intersections.street

import android.content.res.AssetManager
import android.graphics.*
import com.caverock.androidsvg.SVG
import pl.rowerowymistrz.app.domain.education.*
import kotlin.math.*

/** Transparent square tiles, projected onto their actual roadside plates. */
internal fun loadPlates(assets: AssetManager): Map<String, Bitmap> {
    val result = mutableMapOf<String,Bitmap>()
    val codes = RiderMission.missions.flatMap { m -> CompassDirection.entries.flatMap(m::signsAt) }.distinct()
    for (code in codes + listOf("S-2","T-6a-left","S-1-green","S-1-red")) {
        val image = Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888)
        val canvas = Canvas(image)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        when (code) {
            "S-1-green", "S-1-red" -> {
                p.color = Color.rgb(25,41,55)
                canvas.drawRoundRect(76f,0f,180f,256f,22f,22f,p)
                for (i in 0..2) {
                    p.color = when {
                        i == 0 && code == "S-1-red" -> Color.rgb(255,60,55)
                        i == 2 && code == "S-1-green" -> Color.rgb(53,255,124)
                        else -> Color.rgb(58,74,89)
                    }
                    canvas.drawCircle(128f,45f+83*i,32f,p)
                }
            }
            "S-2" -> {
                p.color = Color.rgb(28,45,56)
                canvas.drawRoundRect(45f,0f,148f,256f,22f,22f,p)
                canvas.drawRoundRect(125f,170f,232f,255f,17f,17f,p)
                for (i in 0..2) {
                    p.color = if (i==0) Color.rgb(255,60,55) else Color.rgb(62,78,87)
                    canvas.drawCircle(96f,45f+83*i,32f,p)
                }
                p.color = Color.rgb(77,255,124)
                p.strokeWidth = 12f
                p.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(154f,212f,214f,212f,p)
                canvas.drawLine(190f,188f,214f,212f,p)
                canvas.drawLine(190f,236f,214f,212f,p)
            }
            "T-6a", "T-6a-left" -> {
                if (code.endsWith("left")) canvas.scale(-1f,1f,128f,128f)
                canvas.drawRoundRect(0f,0f,256f,256f,14f,14f,p)
                p.color = Color.WHITE
                canvas.drawRoundRect(6f,6f,250f,250f,11f,11f,p)
                p.color = Color.BLACK
                p.strokeWidth = 11f
                canvas.drawLine(128f,22f,128f,142f,p)
                canvas.drawLine(22f,128f,141f,128f,p)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 38f
                canvas.drawPath(Path().apply {
                    moveTo(128f,234f); lineTo(128f,158f); quadTo(128f,128f,158f,128f); lineTo(234f,128f)
                },p)
            }
            else -> {
                val svg = SVG.getFromAsset(assets,requireNotNull(RoadSignSvgAssets.pathFor(code)))
                if (svg.documentViewBox == null) svg.setDocumentViewBox(0f,0f,svg.documentWidth,svg.documentHeight)
                svg.setDocumentWidth(256f)
                svg.setDocumentHeight(256f)
                svg.renderToCanvas(canvas)
            }
        }
        result[code] = image
    }
    return result
}

internal fun World.signs(plates: Map<String, Bitmap>) {
    for (side in CompassDirection.entries) {
        val own = side == CompassDirection.SOUTH
        val codes = if (own && mission.officer?.green != null)
            listOf(if (mission.officer.green) "S-1-green" else "S-1-red") else mission.signsAt(side)
        if (codes.isEmpty()) continue
        val pose = when (side) {
            CompassDirection.SOUTH -> if (mission.officer != null) Pose(3.66, -4.58, 0.0) else Pose(3.98, if (circle) -10.18 else -6.42, 0.0)
            CompassDirection.WEST -> Pose(-10.25,-3.84,PI/2)
            CompassDirection.EAST -> Pose(5.65,3.84,-PI/2)
            CompassDirection.NORTH -> Pose(-3.84,5.75,PI)
        }
        val origin = pose.at(.0,.0)
        val stack = if (own && mission.arrow) listOf("S-2")+codes else codes
        val front = (eyeX-pose.x)*sin(pose.angle)+(eyeZ-pose.z)*cos(pose.angle) < 0
        objectAt(origin,1.25) {
            val scale = (focal/depth(origin)).toFloat()
            val foot = project(origin)
            val cap = project(pose.at(.0,.0,if (stack.size>1) 3.12 else 2.74))
            disk(pose.x,pose.z,.28,.19,0x243849,85)
            line(foot,cap,scale*.107f,0x384E5B)
            line(foot.copy(x=foot.x-scale*.017f),cap.copy(x=cap.x-scale*.017f),scale*.043f,0xBDCDD0)
            val post = project(pose.at(.0,.0,.16))
            canvas.drawRect(foot.x-scale*.09f,post.y,foot.x+scale*.09f,foot.y,fill(0x53636A))
            oval(foot.x,foot.y,scale*.14f,scale*.047f,0x334452)
            oval(foot.x,post.y,scale*.09f,scale*.029f,0x8797A1)
            for ((i,code) in stack.withIndex()) {
                val center = if (stack.size==1) 2.7 else if (i==0) 3.11 else 2.08
                val width = if (code=="S-2") 1.10 else if (i==0) 1.04 else .88
                val half = width/2
                fun corner(dx:Double,dy:Double) = pose.at(dx,if (front) -.07 else .07,center+dy)
                if (front) {
                    val key = if (code=="T-6a" && side==CompassDirection.EAST) "T-6a-left" else code
                    val art = plates[key] ?: continue
                    val x = if (code=="S-2") .13 else .0
                    panel(art,arrayOf(corner(x-half,half),corner(x+half,half),
                        corner(x+half,-half),corner(x-half,-half)))
                } else {
                    val rear = when (code) {
                        "D-1" -> arrayOf(corner(.0,half),corner(half,.0),corner(.0,-half),corner(-half,.0))
                        "A-7" -> arrayOf(corner(-half,.43),corner(half,.43),corner(.0,-.43))
                        else -> arrayOf(corner(-half,half),corner(half,half),corner(half,-half),corner(-half,-half))
                    }
                    face(0x899AA1,*rear)
                    line(project(corner(.0,half*.7)),project(corner(.0,-half*.7)),scale*.06f,0x536773)
                }
            }
        }
    }
}
