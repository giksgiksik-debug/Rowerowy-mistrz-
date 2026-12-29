package pl.rowerowymistrz.app.ui.home

import pl.rowerowymistrz.app.ui.theme.*

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.R
import pl.rowerowymistrz.app.domain.education.GameCourseCatalog
import pl.rowerowymistrz.app.domain.education.RiderMission
import pl.rowerowymistrz.app.domain.education.StageRules
import pl.rowerowymistrz.app.domain.progress.Garage
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.domain.progress.Part
import pl.rowerowymistrz.app.ui.components.CelebrationTrophyIllustration
import pl.rowerowymistrz.app.ui.theme.BrandColors

private val ink = Color(0xff133749)
private val pine = Color(0xff00564E)
private val gold = Color(0xffffd15a)
private val shape = RoundedCornerShape(24.dp)

@Composable
internal fun Dashboard(
    progress: LearningProgress, points: Int, earned: Int, badgeCount: Int,
    module: (StudyModule) -> Unit, garage: () -> Unit, course: () -> Unit,
    info: () -> Unit, results: () -> Unit, profile: () -> Unit
) {
    val workshop = remember(progress) { Garage(progress) }
    val scale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxSize().clayCanvas().safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter) {
        val width = minOf(maxWidth, 1200.dp)
        val split = width > maxHeight && width >= 510.dp * scale
        val large = minOf(width, maxHeight) >= 600.dp
        val gap = when { large -> 16.dp; width < 360.dp || maxHeight < 400.dp -> 8.dp; else -> 12.dp }
        val single = width < 298.dp * scale
        val short = maxHeight < 600.dp && !large
        val heading = when { large -> 26; short -> 18; else -> 21 }
        val label = when { large -> 21; short -> 15; else -> 17 }
        val footer = if (large) 76.dp else 56.dp
        val room = maxHeight - 48.dp - gap * 3
        val spotlight = if (split) room - gap - footer
            else (room * 0.285f).coerceIn(118.dp, 280.dp)
        val grid = if (split) room else room - spotlight - footer - gap * 2
        val captionHeight = (label + 3 + if (large) 21 else 17).dp * scale + if (large) 18.dp else 9.dp
        val art = ((grid - gap) / 2 - captionHeight)
            .coerceIn(if (short) 54.dp else 70.dp, 280.dp)
        val metrics: @Composable () -> Unit = {
            Row(Modifier.fillMaxWidth().heightIn(min = footer).clay(Color.White,shape).clip(shape)
                .testTag("results").clayTap(role = Role.Button, onClick = results)
                .padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CelebrationTrophyIllustration(Modifier.size(if (large) 52.dp else 36.dp))
                Text("Postępy i odznaki", Modifier.weight(1f), color = ink, fontWeight = FontWeight.Bold,
                    fontSize = (label-1).sp, lineHeight = (label+2).sp)
                Text("$earned/$badgeCount", fontWeight = FontWeight.Bold, color = pine, fontSize = 14.sp)
                Text("›", fontSize = 23.sp, color = pine)
            }
        }
        val tiles: @Composable (Modifier) -> Unit = { modifier ->
            val entries = listOf(
                Tile("signs", "Baza znaków", "i sygnałów",
                    Color(0xffCFF2E4), R.drawable.module_signs_3d, .62f, .50f) { module(StudyModule.ROAD_SIGNS) },
                Tile("crossings", StudyModule.INTERSECTIONS.title,
                    if (progress.completedScenarioIds.size == RiderMission.all.size)
                        "${progress.completedScenarioIds.size}/${RiderMission.all.size} ukończonych scenariuszy"
                    else "${progress.completedScenarioIds.size}/${RiderMission.all.size} sytuacji",
                    Color(0xffDDEFF9), R.drawable.module_intersections_3d, .86f, .58f) { module(StudyModule.INTERSECTIONS) },
                Tile("quiz", StudyModule.PRACTICE_TEST.title,
                    progress.bestTestPercentage?.let { "Rekord $it%" } ?: "Sprawdź się",
                    Color(0xffFDF1CD), R.drawable.module_practice_test_3d, .65f, .74f) { module(StudyModule.PRACTICE_TEST) },
                Tile("garage", "Garaż rowerowy", "${workshop.unlocked.size}/${Part.entries.size} części",
                    Color(0xffE9E3FF), R.drawable.module_garage, .94f, .68f, garage)
            )
            Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
                entries.chunked(if (single) 1 else 2).forEach { pair ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(gap)) {
                        pair.forEach { tile ->
                            TrainingTile(tile, art, label, large, Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }
            }
        }
        Column(Modifier.width(width).verticalScroll(rememberScrollState()).padding(gap),
            verticalArrangement = Arrangement.spacedBy(gap)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val name = remember { LocalName(context).read() }
                var help by rememberSaveable { mutableStateOf(false) }
                if (help) ClayDialog({ help = false }, title = { Text("Jak zacząć?") },
                    text = { Text("Dotknij żółtego kółka na trasie. Idź za strzałkami. Flaga oznacza sprawdzian. Do ukończonej lekcji możesz wrócić.\n\nMapa wraca do etapów, a Start do menu. W Bazie szybko znajdziesz znak.\n\nZaliczaj etapy, by zdobywać części do garażu. W teście wybierz 10, 20 lub 30 pytań. Wyjaśnienia zobaczysz na końcu.") },
                    confirmButton = { ClayButton({ help = false }) { Text("Rozumiem") } })
                Text(if (name.isBlank()) "Cześć!" else "Cześć, $name!", Modifier.weight(1f).padding(start = 4.dp),
                    fontWeight = FontWeight.Black, fontSize = heading.sp,
                    lineHeight = (heading + 2).sp, color = pine)
                Box(Modifier.size(48.dp).testTag("help").clayTap(role = Role.Button) { help = true },
                    contentAlignment = Alignment.Center) {
                    Text("?", Modifier.clay(Color(0xffFFE9A7), CircleShape).padding(horizontal = 11.dp, vertical = 5.dp)
                        .clearAndSetSemantics { contentDescription = "Jak zacząć? Wskazówki" }, color = pine, fontWeight = FontWeight.Black)
                }
                val diploma = progress.diploma != null
                Box(Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).clip(CircleShape).testTag("profile")
                    .clayTap(role = Role.Button, onClick = profile), contentAlignment = Alignment.Center) {
                    Text(if (diploma) "Profil ★" else "Profil", Modifier.clay(Color(0xffCFF2E4), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 7.dp), color = pine, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                if (!diploma && (width >= 480.dp * scale || split)) Box(Modifier.heightIn(min = 48.dp).clip(CircleShape)
                    .clayTap(role = Role.Button, onClick = results), contentAlignment = Alignment.Center) {
                    Row(Modifier.clay(Color(0xffFFE9A7), CircleShape).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        ClayStamp(Stamp.STAR,Modifier.size(16.dp))
                        Text(" $points pkt",
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xff684100))
                    }
                }
                Box(Modifier.size(48.dp).clip(CircleShape).testTag("info")
                    .clayTap(role = Role.Button, onClick = info), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(32.dp).clay(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                        Text("i", Modifier.clearAndSetSemantics { contentDescription = "O aplikacji i źródła" },
                            color = pine, fontWeight = FontWeight.Black, fontSize = 19.sp)
                    }
                }
            }
            if (split) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Column(Modifier.weight(.41f), verticalArrangement = Arrangement.spacedBy(gap)) {
                        CourseTile(progress, spotlight, large, true, course)
                        metrics()
                    }
                    tiles(Modifier.weight(.59f))
                }
            } else {
                CourseTile(progress, spotlight, large, false, course)
                tiles(Modifier.fillMaxWidth())
                metrics()
            }
        }
    }
}

@Composable
private fun CourseTile(progress: LearningProgress, height: Dp, large: Boolean, split: Boolean, open: () -> Unit) {
    val total = GameCourseCatalog.allStages.size
    val done = StageRules.completedCount(progress.stageStars)
    val access = pl.rowerowymistrz.app.LocalAccess.current
    val next = StageRules.nextPlayableStage(progress.stageStars)?.takeIf { access.stage(it.id) }
        val route = pl.rowerowymistrz.app.domain.education.Route
        val complete = route.done(progress) == route.total
        val action = when {
            next == null && !access.premium -> "Mapa"
            done == total && complete -> "Powtórz"
            done == 0 && route.done(progress) == 0 -> "Zacznij"
            else -> "Kontynuuj"
        }
        val label = when (done) {
            0 -> "Karty ${route.done(progress)}/${route.total}"
            total -> if (complete) "Trasa ukończona" else "Karty ${route.done(progress)}/${route.total}"
        else -> if (next != null) "Etap ${next.order} z $total" else "Etapy $done/$total"
    }
    val scale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth().heightIn(min = height).clay(pine,shape,3.dp).clip(shape).testTag("course").clayTap(role = Role.Button, onClick = open)) {
        val narrow = maxWidth < 280.dp
        val stacked = (split && height > maxWidth * 1.18f) || scale > 1.24f
        val size = when { large -> 28; maxWidth < 260.dp -> 16; split || height < 145.dp -> 16; else -> 18 }
        val picture = if (stacked) maxWidth * .746f else 0.dp
        Box(Modifier.matchParentSize(), contentAlignment = if (stacked) Alignment.TopCenter else Alignment.CenterEnd) {
            val region = if (stacked) Modifier.fillMaxWidth().height(picture)
                else Modifier.fillMaxHeight().fillMaxWidth(.56f)
            Box(region.clip(RoundedCornerShape(22.dp)).background(Color(0xff18A08E))) {
                val art = painterResource(R.drawable.hero_cyclist_3d)
                Image(art, null, Modifier.align(Alignment.Center)
                    .aspectRatio(art.intrinsicSize.width / art.intrinsicSize.height)
                    .drawWithContent {
                        drawContent()
                        val edge = Color(0xff18A08E)
                        drawRect(Brush.verticalGradient(0f to edge, .07f to Color.Transparent,
                            .93f to Color.Transparent, 1f to edge))
                    },
                    contentScale = ContentScale.Fit)
            }
        }
        val inset = if (large) 22.dp else 12.dp
        Column(Modifier.align(Alignment.CenterStart)
            .fillMaxWidth(if (stacked) 1f else .44f)
            .padding(start = inset, top = inset + picture, bottom = inset),
            verticalArrangement = Arrangement.spacedBy(if (large) 10.dp else 5.dp)) {
            Text(GameCourseCatalog.COURSE_TITLE, fontSize = size.sp, lineHeight = (size+2).sp,
                color = Color.White, fontWeight = FontWeight.Black)
            Text(label, color = Color.White, fontSize = (size-4).sp, lineHeight = (size-1).sp,
                fontWeight = FontWeight.Medium)
            if (large && next != null && done < total) {
                Text(next.titlePl, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 17.sp)
            }
            if (done > 0) {
                Box(Modifier.fillMaxWidth(.77f).height(5.dp).background(Color(0xff50918A), CircleShape)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(done.toFloat()/total).clay(gold, CircleShape))
                }
            }
            Text(if (narrow) action else "$action  →", Modifier.clay(gold, CircleShape)
                .padding(horizontal = 10.dp, vertical = 7.dp), color = ink,
                fontSize = (if (large) 18 else if (narrow) 12 else 14).sp, fontWeight = FontWeight.Black)
        }
    }
}

private data class Tile(
    val id: String, val title: String, val status: String, val tint: Color,
    val drawable: Int, val subjectWidth: Float, val subjectHeight: Float, val open: () -> Unit
)

@Composable
private fun TrainingTile(tile: Tile, art: Dp, label: Int, large: Boolean, modifier: Modifier) {
    Column(modifier.testTag(tile.id).clayTap(role = Role.Button, onClick = tile.open)
        .clay(tile.tint,shape,3.dp,illustrated = true).clip(shape)
        .padding(bottom = if (large) 18.dp else 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(art).clip(RoundedCornerShape(0.dp))) {
                val painter = painterResource(tile.drawable)
                // Frame the subject, accounting for the individual image's built-in margins.
                Canvas(Modifier.fillMaxSize()) {
                    val side = minOf(size.width * .86f / tile.subjectWidth, size.height * .8f / tile.subjectHeight)
                    translate((size.width-side)/2, (size.height-side)/2) {
                        with(painter) { draw(androidx.compose.ui.geometry.Size(side, side)) }
                    }
                }
        }
        Text(tile.title, color = ink, fontWeight = FontWeight.ExtraBold, fontSize = label.sp,
            lineHeight = (label+3).sp, textAlign = TextAlign.Center)
        Text(tile.status, color = Color(0xff385463), fontWeight = FontWeight.Medium,
            fontSize = (if (large) 16 else 13).sp, lineHeight = (if (large) 21 else 17).sp,
            textAlign = TextAlign.Center)
    }
}
