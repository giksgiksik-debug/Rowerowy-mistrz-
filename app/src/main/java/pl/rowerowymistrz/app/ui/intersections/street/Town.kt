package pl.rowerowymistrz.app.ui.intersections.street

import pl.rowerowymistrz.app.domain.education.*
import kotlin.math.*

private const val ROAD = 0x566373
private const val LINE = 0xFFF9E5
private const val CURB = 0xF6EDD7

internal fun World.town() {
    val index = RiderMission.missions.indexOf(mission).coerceAtLeast(0)
    sky(if (index%3==1) 0x67C7EA else 0x69BEF0,0xF8F3D0)
    val unit = min(w,h)/360f
    val sun = w*(.22f+.08f*(index%4)) - yaw.toFloat()*w*.32f
    dot(sun,h*.154f,39*unit,0xFFF3AC,55)
    dot(sun,h*.154f,27*unit,0xFFF4AE,95)
    dot(sun,h*.154f,20*unit,0xFFF6C5)
    for (i in -4..6) {
        val x = ((i*.42-.15-yaw*.53)*w).toFloat()
        val y = h*(.09f+.047f*((i+4+index)%4))
        for (k in 0..4) {
            val r = (if (k==2) 14 else if (k==1 || k==3) 10 else 6)*unit
            oval(x+14*k*unit,y-r*.65f,r*1.6f,r,0xFFFFF8,215)
        }
    }
    for (i in -7..11) {
        val x = ((i*.22-yaw*.62)*w).toFloat()
        oval(x,horizon+4,w*.23f,h*(.05f+.018f*((i+9)%4)),0x91C9AD)
    }
    // Break up the horizon with a distant, low-contrast town silhouette.
    for (i in -40..55) {
        val x = ((i*.044-yaw*.67)*w).toFloat()
        val y = horizon - (.011f + ((i*17+index*3+800)%13)*.0031f)*h
        canvas.drawRect(x,y,x+w*.039f,horizon,fill(0x779FA4,155))
    }
    canvas.drawRect(0f,horizon,w,h,fill(0x9CCF74))
    val tee = mission.spec.layout == IntersectionLayout.T_JUNCTION
    val end = if (tee) 3.2 else 150.0
    // Pavement, kerb, gutter and lane surface.
    for ((edge,tint) in listOf(5.15 to 0xE2D6BF,3.54 to CURB,3.28 to 0x424F5C,3.12 to ROAD)) {
        slab(tint,-edge,-150.0,edge,end)
        slab(tint,-150.0,-edge,150.0,edge)
    }
    for (i in -20..20) {
        val d = i*2.0
        if (abs(d)<(if (circle) 8 else 4)) continue
        for (k in listOf(-1,1)) {
            slab(0xCDBFA8,d,3.55*k,d+.035,5.15*k)
            if (!tee || d<0) slab(0xCDBFA8,3.55*k,d,5.15*k,d+.035)
        }
        if (i%2 == 0 && abs(d)>=8) {
            slab(LINE,d-1,-.068,d+1,.068)
            if (!tee || d<0) slab(LINE,-.068,d-1,.068,d+1)
        }
    }
    for (i in listOf(-1,1)) for (j in listOf(-1,1)) {
        if (tee && j>0) continue
        slab(0xE2D6BF,3.54*i,3.54*j,4.64*i,4.64*j)
        for ((r,tint) in listOf(1.09 to CURB,1.35 to 0x424F5C,1.51 to ROAD)) {
            val pts = Array(10) { k ->
                val t = (k-1)*PI/16
                if (k==0) Point((4.61-r)*i,(4.61-r)*j) else Point((4.63-r*cos(t))*i,(4.63-r*sin(t))*j)
            }
            face(tint,*pts)
        }
    }
    if (circle) {
        disk(0.0,0.0,7.44,7.44,CURB,count=64)
        disk(0.0,0.0,7.14,7.14,ROAD,count=64)
        for (dir in listOf(-1,1)) {
            slab(ROAD,-3.12,6.1*dir,3.12,7.55*dir)
            slab(ROAD,6.1*dir,-3.12,7.55*dir,3.12)
        }
        disk(0.0,0.0,3.58,3.58,CURB,count=64)
        disk(0.0,0.0,3.23,3.23,0x61B56B,count=64)
        repeat(26) {
            val a = it*PI/13
            tree(Point(cos(a)*2.47,sin(a)*2.47),1.04,it)
        }
        tree(Point(0.0,0.0),4.3,index)
    }
    if (mission.stop) {
        val z = if (mission.arrow) -7.45 else -4.85
        slab(LINE,.03,z,3.14,z+.36)
    } else if ("A-7" in mission.signsAt(CompassDirection.SOUTH)) {
        val z = if (circle) -8.1 else -4.45
        repeat(6) { i ->
            val x = .28+i*.5
            face(LINE,Point(x-.21,z),Point(x+.21,z),Point(x,z-.46))
        }
    }
    if (mission.arrow) repeat(8) { i ->
        slab(LINE,-3.04+i*.79,-6.96,-2.64+i*.79,-4.36)
    }
    if (mission.order.any { it.kind==ParticipantKind.TRAM }) {
        for (e in listOf(-2.3,-.9)) {
            slab(0x2F3743,e-.096,-70.0,e+.096,70.0)
            slab(0xBBC7D3,e-.04,-70.0,e+.04,70.0)
        }
    }
    for (a in listOf(-1,1)) for (b in listOf(-1,1)) {
        for (k in 0..4) {
            val v = 11.5+10*k
            val seed = (index+7+k*3+a+2*b)
            // A park behind the officer keeps the gloves clear of trees and roof lines.
            if (mission.officer != null && a < 0 && b > 0) {
                if (k > 0) house(Point(v*a,11.5*b),seed+1)
                continue
            }
            house(Point(11.5*a,v*b),seed)
            if (k>0) house(Point(v*a,11.5*b),seed+1)
            tree(Point(6.65*a,(v+1)*b),4.2+seed%3*.45,seed)
            tree(Point((v+2)*a,6.45*b),4.6,seed+1)
            if (k < 2) {
                for (j in 0..3) {
                    tree(Point(7.43*a,(v-2.8+j*.92)*b),1.46,seed+j)
                    tree(Point((v-2.8+j*.92)*a,7.43*b),1.46,seed+j)
                }
            }
        }
        if (!circle) tree(Point(6.65*a,6.85*b),3.7,index+a+3)
    }
    if (tee) house(Point(0.0,11.5),index)
}

private fun World.tree(p: Point, height: Double, seed: Int) = objectAt(p,height*.43) {
    val root = project(p)
    val k = (height*focal/depth(p)).toFloat()
    val x = root.x
    val y = root.y
    disk(p.x+.27,p.z,height*.31,height*.23,0x234534,50)
    if (height>1.0) {
        line(root,Screen(x,y-.68f*k),.074f*k,0x71503D)
        line(Screen(x,y-.21f*k),Screen(x+.17f*k,y-.51f*k),.043f*k,0x71503D)
    }
    val amber = seed%5==1 && height>3.0
    val dark = if (amber) 0xBE6333 else if (seed%2==0) 0x217456 else 0x367F50
    val mid = if (amber) 0xE79032 else if (seed%2==0) 0x36A56C else 0x71B840
    val light = if (amber) 0xFFD358 else if (seed%2==0) 0x76CB67 else 0xACD952
    val cy = y-k*(if (height>1.5) .62f else .35f)
    oval(x,cy,k*.306f,k*.365f,dark)
    dot(x-.114f*k,cy-.024f*k,.235f*k,mid)
    dot(x+.082f*k,cy-.115f*k,.216f*k,mid)
    dot(x-.055f*k,cy-.2f*k,.179f*k,light)
    dot(x-.18f*k,cy-.124f*k,.128f*k,light)
    dot(x-.108f*k,cy-.282f*k,.049f*k,0xFFFFAB,100)
    if (height<1.5) {
        dot(x+.082f*k,cy-.07f*k,.068f*k,0xFFEEB4)
        dot(x-.12f*k,cy+.01f*k,.074f*k,0xFF8764)
    }
}

private fun World.house(p: Point,seed: Int) = objectAt(p,6.0) {
    val roof = intArrayOf(0xCC6146,0x337F92,0xA85149,0x486993)[seed%4]
    val wall = intArrayOf(0xFFE1AD,0xFFF3D2,0xF2B69D,0xFFE7B0)[seed%4]
    val top = if (seed%3==1) 5.9 else 3.65
    val dx = if (eyeX>p.x) 1.0 else -1.0
    val dz = if (eyeZ>p.z) 1.0 else -1.0
    fun wallSide(xSide: Boolean) {
        fun pt(u: Double,y: Double,out: Double=0.0): Point =
            if (xSide) Point(p.x+dx*(3.52+out),p.z+u,y) else Point(p.x+u,p.z+dz*(3.52+out),y)
        fun panel(color:Int,l:Double,b:Double,r:Double,t:Double) =
            face(color,pt(l,b),pt(r,b),pt(r,t),pt(l,t))
        panel(if (xSide) 0xE2BA96 else wall,-3.52,0.0,3.52,top)
        panel(0xAD8973,-3.52,0.0,3.52,.32)
        panel(0xB98165,-3.52,top-.24,3.52,top)
        for (row in 0..if(top>4) 1 else 0) for (j in -1..1) {
            val u = j*2.2
            val y = .92+row*2.52
            if (j==0 && row==0) {
                panel(0x744C41,-.57,.0,.57,2.38)
                panel(0x466481,-.4,1.15,.4,2.17)
            } else {
                panel(0xFFF9DA,u-.73,y-.09,u+.73,y+1.6)
                panel(0x43718A,u-.59,y+.055,u+.59,y+1.48)
                panel(0x81B9C9,u-.54,y+.12,u+.54,y+1.06)
                panel(0xFDF4D8,u-.045,y,u+.045,y+1.52)
            }
        }
        face(if (xSide) 0x934F48 else roof,pt(-3.85,top,.33),pt(3.85,top,.33),
            pt(1.82,top+1.72,-1.7),pt(-1.82,top+1.72,-1.7))
        face(0xFFF1CF,pt(-3.85,top,.33),pt(3.85,top,.33),pt(3.85,top-.12,.33),pt(-3.85,top-.12,.33))
    }
    if (abs(eyeX-p.x)>3.52) wallSide(true)
    if (abs(eyeZ-p.z)>3.52) wallSide(false)
}
