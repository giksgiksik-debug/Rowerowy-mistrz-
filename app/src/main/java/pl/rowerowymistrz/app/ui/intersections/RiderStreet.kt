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
import kotlin.math.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pl.rowerowymistrz.app.domain.education.*
import pl.rowerowymistrz.app.ui.components.RoadSignSvg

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

private fun DrawScope.handlebars(turn: TurnIntent) {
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
    withTransform({ rotate(when (turn) { TurnIntent.LEFT -> -90f; TurnIntent.RIGHT -> 90f; else -> 0f }, Offset(200f,232f)) }) {
        line(paint, 200f,241f,200f,224f,4f)
        line(paint, 192f,232f,200f,224f,4f)
        line(paint, 208f,232f,200f,224f,4f)
    }
}


// Coordinates are metres east and north of the centre. Project all road edges,
// crossing stripes, signs and moving participants through the same rider camera.
private class StreetCamera(m: RiderMission, view: Float, val ride: Float) {
    val circle = m.spec.layout == IntersectionLayout.ROUNDABOUT
    val start = if (circle) -14f else -10f
    private val direction = when (m.cyclist.turn) {
        TurnIntent.STRAIGHT -> 0
        TurnIntent.LEFT -> -1
        TurnIntent.RIGHT -> 1
    }
    private val entry = if (circle) -7f else -4f
    // At 90° the camera must be on the centre of the outbound lane.
    private val radius = if (direction < 0) 1.6f-entry else -1.6f-entry
    private val theta = ((ride-.34f)/.41f).coerceIn(0f,1f) * 1.5707964f
    private val exit = (ride-.75f).coerceAtLeast(0f)*32
    private val x = 1.6f + direction*(radius*(1-cos(theta))+exit)
    private val z = when {
        direction == 0 -> start + ride*21
        ride < .34f -> start+(entry-start)*ride/.34f
        else -> entry+radius*sin(theta)
    }
    private val yaw = view*.97f + direction*theta
    private val c = cos(yaw)
    private val s = sin(yaw)
    fun depth(e: Float, n: Float) = (e-x)*s + (n-z)*c
    fun project(e: Float, n: Float): Offset {
        val d = depth(e,n).coerceAtLeast(.12f)
        return Offset(200f + 177*((e-x)*c-(n-z)*s)/d, 103f+283/d)
    }
    fun ground(vararg vertices: Float): Path {
        val path = Path()
        var first = true
        fun add(p: Offset) {
            if (first) path.moveTo(p.x,p.y) else path.lineTo(p.x,p.y)
            first = false
        }
        var a = vertices[vertices.size-2]
        var b = vertices.last()
        for (i in vertices.indices step 2) {
            val e = vertices[i]
            val n = vertices[i+1]
            val da = depth(a,b)
            val db = depth(e,n)
            if ((da > .2f) != (db > .2f)) {
                val k = (.2f-da)/(db-da)
                add(project(a+(e-a)*k,b+(n-b)*k))
            }
            if (db > .2f) add(project(e,n))
            a=e
            b=n
        }
        if (!first) path.close()
        return path
    }
}

private fun DrawScope.road(m: RiderMission, cam: StreetCamera) {
    fun rect(c: Color, l: Float, b: Float, r: Float, t: Float) {
        drawPath(cam.ground(l,b,r,b,r,t,l,t),c)
    }
    val tee = m.spec.layout == IntersectionLayout.T_JUNCTION
    val end = if (tee) 3.2f else 120f
    val curb = Color(0xFFF9E5BB)
    rect(curb,-4f,-120f,4f,end)
    rect(curb,-120f,-4f,120f,4f)
    rect(asphalt,-3.2f,-120f,3.2f,end)
    rect(asphalt,-120f,-3.2f,120f,3.2f)
    for (j in -12..12) {
        val v = j*4f
        if (abs(v) < (if (cam.circle) 9f else 6f)) continue
        rect(paint,v-.95f,-.07f,v+.95f,.07f)
        if (!tee || v < 0) rect(paint,-.07f,v-.95f,.07f,v+.95f)
    }
    if (cam.circle) {
        fun disk(r: Float, color: Color) {
            val points = FloatArray(128) { i ->
                val angle = (i/2)*.09817477f
                r * if (i%2 == 0) cos(angle) else sin(angle)
            }
            drawPath(cam.ground(*points), color)
        }
        disk(7.5f,curb)
        disk(7f,asphalt)
        disk(3.55f,paint)
        disk(3.25f,Color(0xFF49A765))
    }
    if (m.stop) rect(paint,.05f,if (m.arrow) -7.3f else -4.7f,3.2f,if (m.arrow) -7f else -4.4f)
    if (m.spec.hasPedestrianCrossingSouth) {
        repeat(8) { i -> rect(paint,-3.1f+i*.8f,-6.45f,-2.68f+i*.8f,-4.35f) }
    }
    if (m.order.any { it.kind == ParticipantKind.TRAM }) {
        for (e in listOf(-2.3f,-.9f)) {
            rect(ink,e-.09f,-55f,e+.09f,55f)
            rect(Color(0xFFB7C7DA),e-.035f,-55f,e+.035f,55f)
        }
    }
}

private fun DrawScope.front(tram: Boolean) {
    val top = if (tram) -118f else -55f
    if (tram) {
        line(ink,-20f,top,9f,top-18,3f)
        line(ink,-9f,top-18,28f,top-18,4f)
    }
    box(ink,-40f,-28f,80f,29f,7f)
    box(if (tram) Color(0xFFFFBB27) else Color(0xFF2688C8),-44f,top,88f,-top-7,10f)
    box(ink,-38f,top+6,76f,-top-33,6f)
    line(glass,-30f,top+15,4f,top+11,4f)
    box(ink,-16f,-20f,32f,9f,2f)
    for (side in listOf(-1f,1f)) drawCircle(paint,5f,Offset(side*32,-17f))
}

private fun DrawScope.walker(x: Float, stride: Float, color: Color) {
    line(ink,x,-24f,x+stride,0f,5f)
    line(ink,x,-24f,x-stride,0f,5f)
    line(color,x,-41f,x,-24f,14f)
    line(color,x,-40f,x+stride,-28f,5f)
    drawCircle(Color(0xFFAB6748),8f,Offset(x,-53f))
    box(ink,x-9,-63f,18f,9f,4f)
}

private fun DrawScope.traffic(m: RiderMission, step: RiderStep, cam: StreetCamera, t: Float, aspect: Float) {
    val active = m.order.getOrNull(step.cleared)
    for (p in m.remaining(step).sortedBy { if (it.from == CompassDirection.NORTH) 0 else 1 }) {
        val u = if (p == active && step.phase == RiderPhase.PASSING) t else 0f
        val pedestrian = p.kind == ParticipantKind.PEDESTRIAN
        val headOn = p.from == CompassDirection.NORTH
        val e = when {
            pedestrian -> 2.1f-6.8f*u
            cam.circle -> -5.3f*cos(min(u/.68f,1f)*2.835f) + (u-.68f).coerceAtLeast(0f)*44
            headOn -> -1.6f
            p.from == CompassDirection.WEST -> -9f + 27*u
            else -> 10f - 28*u
        }
        val n = when {
            pedestrian -> -5.35f
            cam.circle -> -5.3f*sin(min(u/.68f,1f)*2.835f)
            headOn -> 7.5f-22*u
            p.from == CompassDirection.WEST -> -1.6f
            else -> 1.6f
        }
        val depth = cam.depth(e,n)
        if (depth < .8f) continue
        val pos = cam.project(e,n)
        val scale = (if (headOn) 5.4f else if (pedestrian) 4.5f else 6.4f)/depth
        withTransform({
            translate(pos.x,pos.y)
            scale(scale*aspect,scale,Offset.Zero)
        }) {
            when {
                pedestrian -> {
                    walker(-12f,7*sin(28*u),coral)
                    walker(11f,-6*sin(28*u),Color(0xFF127B71))
                }
                headOn -> front(p.kind == ParticipantKind.TRAM)
                else -> withTransform({
                    scale(if (p.from == CompassDirection.WEST) -1f else 1f,1f,Offset.Zero)
                    translate(0f,-18f)
                }) { car() }
            }
        }
    }
}

@Composable
internal fun RiderScene(m: RiderMission, step: RiderStep, view: Float, motion: Float, modifier: Modifier) {
    val t = motion*motion*(3-2*motion)
    val ride = when (step.phase) {
        RiderPhase.DONE -> 1f
        RiderPhase.RIDING -> t
        else -> 0f
    }
    val cam = StreetCamera(m,view,ride)
    BoxWithConstraints(modifier) {
        val w = maxWidth
        val h = maxHeight
        val tile = minOf(w*.16f,h*.165f)
        Canvas(Modifier.fillMaxSize()) {
            val sx = size.width/400f
            val sy = size.height/270f
            val aspect = (sy/sx).coerceIn(.75f,1.32f)
            withTransform({ scale(sx,sy,Offset.Zero) }) {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF75CCFA), Color(0xFFEBFCFF)),endY=114f),
                    size=Size(400f,270f))
                withTransform({ scale(aspect,1f,Offset(226f,43f)) }) {
                    drawCircle(Color(0xFFFFE686),21f,Offset(226f-view*75,43f))
                }
                for (j in -2..4) {
                    val x = j*146f - view*63
                    box(Color.White,x,40f,72f,11f,5f)
                    drawCircle(Color.White,14f,Offset(x+24,36f))
                    drawCircle(Color.White,9f,Offset(x+44,40f))
                    drawCircle(Color(0xFF78BE86),83f,Offset(x,156f))
                }
                box(Color(0xFFA8D777),0f,103f,400f,168f)
                road(m,cam)
                val blocks = buildList {
                    for (a in listOf(-1f,1f)) for (b in listOf(-1f,1f)) {
                        for (v in listOf(10f,20f,31f,45f)) {
                            add(Offset(10f*a,v*b))
                            if (v > 10) add(Offset(v*a,10f*b))
                        }
                    }
                    if (m.spec.layout == IntersectionLayout.T_JUNCTION) add(Offset(0f,11f))
                }
                for (block in blocks.sortedByDescending { cam.depth(it.x,it.y) }) {
                    val depth = cam.depth(block.x,block.y)
                    if (depth < 3f) continue
                    val pos = cam.project(block.x,block.y)
                    val scale = 14f/depth
                    withTransform({
                        translate(pos.x,pos.y)
                        scale(scale*aspect,scale,Offset.Zero)
                    }) {
                        house(-39f,-53f,if (block.x*block.y > 0) coral else Color(0xFF328EA8))
                        tree(if (block.x < 0) 44f else -44f,6f)
                    }
                }
                if (cam.circle && cam.depth(0f,0f)>3) {
                    val point = cam.project(0f,0f)
                    tree(point.x,point.y)
                }
                traffic(m,step,cam,t,aspect)
                withTransform({
                    translate(0f,2f*sin(ride*25f))
                    scale(minOf(1f,aspect),1f,Offset(200f,270f))
                }) { handlebars(if (ride < .8f) m.cyclist.turn else TurnIntent.STRAIGHT) }
            }
        }
        if (ride < .32f) {
            // Front faces belong to the rider. Other approaches are identified
            // separately as a teaching inset, never as commands to the rider.
            val side = when {
                view < -.55f -> CompassDirection.WEST
                view > .55f -> CompassDirection.EAST
                else -> CompassDirection.SOUTH
            }
            val own = side == CompassDirection.SOUTH
            val codes = m.signsAt(side)
            val lateral = if (own) (w*.82f-tile/2) - w*view*.79f + w*ride else 6.dp
            if (codes.isNotEmpty()) {
                Column(Modifier.offset(x = lateral, y = h*.035f),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    if (!own) ApproachLabel(if (view < 0) "Z lewej" else "Z prawej")
                    codes.forEach { code ->
                        RiderPlate(code,side,Modifier.size(tile))
                    }
                    if (own) Canvas(Modifier.width(4.dp).height(h*.33f)) {
                        drawRect(ink, size = Size(size.width, size.height*(if (codes.size > 1) .25f else .68f)))
                    }
                }
            }
            if (own && m.arrow) {
                Canvas(Modifier.offset(x = lateral-tile*1.35f,y = h*.025f).size(tile*1.25f,tile*2.35f)) {
                    val unit = size.height/111
                    withTransform({ scale(unit,unit,Offset.Zero) }) {
                        line(ink,18f,80f,18f,111f,5f)
                        box(ink,0f,0f,36f,84f,8f)
                        box(ink,32f,53f,27f,31f,5f)
                        drawCircle(Color(0xFFFF4538),10f,Offset(18f,15f))
                        for (y in listOf(42f,69f)) drawCircle(Color(0xFF3B5261),10f,Offset(18f,y))
                        val green = Color(0xFF64FF88)
                        line(green,37f,69f,54f,69f,4f)
                        line(green,47f,62f,54f,69f,4f)
                        line(green,47f,76f,54f,69f,4f)
                    }
                }
            }
            if (own && m.signsAt(CompassDirection.NORTH).isNotEmpty()) {
                Column(Modifier.padding(5.dp)) {
                    ApproachLabel("Z naprzeciwka")
                    m.signsAt(CompassDirection.NORTH).forEach {
                        RiderPlate(it, CompassDirection.NORTH, Modifier.size(tile*.85f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ApproachLabel(label: String) {
    androidx.compose.material3.Surface(color = ink, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)) {
        androidx.compose.material3.Text(label, Modifier.padding(4.dp), color = Color.White,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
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
