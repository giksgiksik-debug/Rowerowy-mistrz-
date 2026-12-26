package pl.rowerowymistrz.app.ui.intersections.street

import pl.rowerowymistrz.app.domain.education.*
import kotlin.math.*

private const val RUBBER = 0x1D3040
private const val GLASS = 0x23485D

internal fun World.traffic() {
    val active = mission.order.getOrNull(step.cleared)
    for (p in mission.remaining(step)) {
        val u = if (p==active && step.phase==RiderPhase.PASSING) progress else 0.0
        if (p.kind == ParticipantKind.PEDESTRIAN) {
            walker(Point(1.46-6.5*u,-5.04),1.75,u,false)
            walker(Point(.52-6.55*u,-5.82),1.43,u,true)
            continue
        }
        val tram = p.kind==ParticipantKind.TRAM
        val pose = when {
            circle -> {
                val angle = .62+min(u/.66,1.0)*2.215
                val out = (u-.66).coerceAtLeast(.0)*45
                Pose(-5.3*cos(angle)+out,-5.3*sin(angle),PI-angle+min(out/4,1.0)*(2.835-PI/2))
            }
            p.from==CompassDirection.NORTH -> Pose(-1.6,(if (tram) 10.5 else 6.35)-u*(if (tram) 32 else 23),PI)
            p.from==CompassDirection.EAST -> Pose(6.42-23*u,1.6,-PI/2)
            else -> Pose(-6.05+23*u,-1.6,PI/2)
        }
        val center = pose.at(.0,.0)
        objectAt(center,if (tram) 7.0 else 3.2) {
            vehicle(pose,tram,p.from==CompassDirection.EAST || circle)
        }
    }
}

private fun World.vehicle(pose: Pose, tram: Boolean, red: Boolean) {
    val side = if ((eyeX-pose.x)*cos(pose.angle)-(eyeZ-pose.z)*sin(pose.angle)>0) 1 else -1
    val facing = (eyeX-pose.x)*sin(pose.angle)+(eyeZ-pose.z)*cos(pose.angle)>0
    val body = if (tram) 0xF5B427 else if (red) 0xEB5036 else 0x1678B9
    val lit = if (tram) 0xFFDE63 else if (red) 0xFF8559 else 0x45B9DE
    val shade = if (tram) 0xCB3F2B else if (red) 0xA32E27 else 0x13507E
    val a = if (tram) 1.15 else .91
    val b = if (tram) 6.2 else 2.04
    val end = if (facing) b else -b
    val sill = if (tram) 1.12 else .91
    val roof = if (tram) 3.22 else 1.58
    val roofW = if (tram) 1.13 else .72
    val front = if (tram) b-.22 else .55
    val back = if (tram) -b+.22 else -1.32
    val hood = if (tram) b else 1.26
    val boot = if (tram) -b else -1.84
    fun pt(x:Double,z:Double,y:Double) = pose.at(x,z,y)
    fun edge(z:Double,y:Double) = pt(side*a,z,y)
    fun pane(z:Double,y:Double) = pt(side*(a-(a-roofW)*(y-sill)/(roof-sill)),z,y)
    fun strip(c:Int,z1:Double,z2:Double,y1:Double,y2:Double) =
        face(c,edge(z1,y1),edge(z2,y1),edge(z2,y2),edge(z1,y2))
    fun fascia(c:Int,x1:Double,x2:Double,y1:Double,y2:Double) =
        face(c,pt(x1,end,y1),pt(x2,end,y1),pt(x2,end,y2),pt(x1,end,y2))
    face(0x102236,pt(-a-.12,-b-.14,.0),pt(a+.17,-b-.14,.0),pt(a+.17,b+.1,.0),pt(-a-.12,b+.1,.0),alpha=100)
    // The far tyres remain visible from a head-on view, below the bumper.
    for (wheel in listOf(-b*.66,b*.66)) for (i in listOf(-1,1)) {
        face(RUBBER,pt(i*a,wheel,.0),pt(i*a*.74,wheel,.0),
            pt(i*a*.74,wheel,.54),pt(i*a,wheel,.54))
    }
    face(lit,pt(-a,-b,sill),pt(a,-b,sill),pt(a,b,sill),pt(-a,b,sill))
    strip(body,-b,b,.22,sill)
    strip(shade,-b,b,.19,.36)
    strip(lit,-b,b,sill-.08,sill)
    face(body,edge(boot,sill),edge(hood,sill),pane(front,roof),pane(back,roof))
    if (tram) {
        for (i in 0..6) {
            val z = -5.84+i*1.7
            strip(GLASS,z,z+1.53,1.28,2.88)
            strip(0x48839A,z+.04,z+1.49,2.55,2.81)
        }
        strip(shade,-b,b,.54,.79)
    } else {
        for ((z1,z2,z3,z4) in listOf(doubleArrayOf(-1.69,-.38,-.38,-1.24),
            doubleArrayOf(-.24,1.12,.46,-.24))) {
            face(GLASS,pane(z1,.98),pane(z2,.98),pane(z3,1.49),pane(z4,1.49))
            face(0x5898AB,pane(z1*.3+z4*.7,1.34),pane(z2*.3+z3*.7,1.34),pane(z3,1.46),pane(z4,1.46))
        }
        strip(shade,-.35,-.32,.37,.93)
        strip(0xFFEACD,-.15,.12,.76,.81)
        strip(0xFFEACD,-1.27,-1.0,.76,.81)
    }
    for (z in listOf(-b*.66,b*.66)) {
        fun ring(radius: Double,color: Int) = face(color,*Array(20){ i ->
            val t = i*PI/10
            edge(z+radius*cos(t),.353+radius*sin(t))
        })
        ring(.36,RUBBER)
        ring(.226,0xC5D4D8)
        ring(.142,0x718493)
        ring(.065,0xE2F0EF)
    }
    val wind = if (facing) hood else boot
    val upper = if (facing) front else back
    face(GLASS,pt(-a,wind,sill),pt(a,wind,sill),pt(roofW,upper,roof),pt(-roofW,upper,roof))
    face(0x50859D,pt(-roofW,upper,roof),pt(roofW,upper,roof),pt(roofW,upper*.7+wind*.3,roof*.7+sill*.3))
    face(lit,pt(-roofW,back,roof),pt(roofW,back,roof),pt(roofW,front,roof),pt(-roofW,front,roof))
    fascia(body,-a,a,.21,sill)
    fascia(shade,-a,a,.18,.39)
    fascia(RUBBER,-a*.52,a*.52,.39,.61)
    fascia(0xF2F1E3,-.25,.25,.405,.54)
    for (j in listOf(-1,1)) {
        fascia(if (facing) 0xFFF9B2 else 0xFF3025,j*a*.56,j*a*.95,.58,.82)
        if (!tram) {
            val mirror = project(pt(j*(a+.06),.87,1.02))
            val d = depth(pt(j*(a+.06),.87,1.02))
            if (d>.6) oval(mirror.x,mirror.y,(.12*focal/d).toFloat(),(.078*focal/d).toFloat(),shade)
        }
    }
    if (tram) {
        val k = (focal/depth(pose.at(.0,.0))).toFloat()
        line(project(pt(.0,.0,roof)),project(pt(.0,1.3,4.0)),k*.095f,RUBBER)
        line(project(pt(-.82,1.3,4.0)),project(pt(.82,1.3,4.0)),k*.085f,RUBBER)
        val sign = project(pt(.0,upper,2.87))
        oval(sign.x,sign.y,k*.56f,k*.12f,0xFFCE55)
    }
}

private fun World.walker(p: Point, height: Double, u: Double, child: Boolean) = objectAt(p,.55) {
    val k = (height*focal/depth(p)).toFloat()
    val base = project(p)
    val wave = sin(PI*10*u + if (child) PI+.78 else .78)
    val bob = abs(wave).toFloat()*.024f
    fun at(x:Double,y:Double) = Screen(base.x+k*x.toFloat(),base.y-k*y.toFloat())
    fun limb(a: Screen,b: Screen,r:Float,c:Int) = line(a,b,k*r,c)
    val skin = if (child) 0xA9613D else 0xF6AF78
    val coat = if (child) 0xFFC52E else 0xDF474D
    val hair = if (child) 0x312739 else 0x64382D
    val chest = .719+bob
    val hip = .448+bob
    disk(p.x,p.z,.31,.16,0x132C39,74)
    for (i in listOf(-1,1)) {
        val stride = i*wave
        val knee = at(-stride*.124-.029,.247+max(.0,stride)*.041)
        val foot = at(-stride*.202,.047+max(.0,-stride)*.077)
        val pants = if (i<0) 0x192F49 else 0x305979
        limb(at(.024*i,hip),knee,.096f,pants)
        limb(knee,foot,.078f,pants)
        limb(foot,foot.copy(x=foot.x-.078f*k),.066f,0x172936)
        limb(foot.copy(y=foot.y+.025f*k),foot.copy(x=foot.x-.083f*k,y=foot.y+.025f*k),.019f,0xFFF6DE)
    }
    val farElbow = at(-.095*wave-.055,chest-.122)
    val farHand = at(-.18*wave-.092,chest-.199+abs(wave)*.046)
    limb(at(-.042,chest),farElbow,.078f,if(child) 0xD68620 else 0x9E2639)
    limb(farElbow,farHand,.057f,skin)
    dot(farHand.x,farHand.y,k*.039f,skin)
    limb(at(-.01,chest),at(.012,hip+.035),.206f,coat)
    limb(at(.105,chest-.013),at(.126,hip+.095),.105f,if(child) 0x147889 else 0x583854)
    limb(at(-.018,chest),at(-.035,chest+.105),.085f,skin)
    val elbow = at(.09*wave+.024,chest-.14)
    val hand = at(.19*wave-.037,chest-.23+abs(wave)*.048)
    limb(at(.0,chest),elbow,.083f,if(child) 0xF39729 else 0xB92941)
    limb(elbow,hand,.064f,skin)
    dot(hand.x,hand.y,k*.042f,skin)
    val head = at(-.041,.858+bob)
    dot(head.x,head.y,k*.119f,hair)
    dot(head.x-.026f*k,head.y+.014f*k,k*.101f,skin)
    dot(head.x-.101f*k,head.y+.03f*k,k*.035f,skin)
    dot(head.x-.071f*k,head.y+.009f*k,k*.013f,0x36212B)
    dot(head.x+.046f*k,head.y-.011f*k,k*.071f,hair)
    oval(head.x,head.y-.073f*k,k*.12f,k*.061f,hair)
    if (child) {
        oval(head.x,head.y-.094f*k,k*.131f,k*.065f,0x0B907F)
        limb(at(-.204,.932+bob),at(.02,.932+bob),.032f,0x086B66)
    } else dot(head.x+.113f*k,head.y-.067f*k,k*.066f,hair)
}
