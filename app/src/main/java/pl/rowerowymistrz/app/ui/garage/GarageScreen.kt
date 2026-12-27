package pl.rowerowymistrz.app.ui.garage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import pl.rowerowymistrz.app.domain.progress.*

private val navy = Color(0xff133447)
private val jade = Color(0xff00725D)
private val mint = Color(0xffD2F6E9)
private val snow = Color(0xffF3F8F8)
private val rounded = RoundedCornerShape(20.dp)

@Composable
internal fun GarageLink(progress: LearningProgress, open: () -> Unit) {
    val garage = Garage(progress)
    Row(Modifier.fillMaxWidth().clip(rounded).background(navy)
        .clickable(role = Role.Button, onClick = open).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Garaż rowerowy", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("Zdobyte części  ${garage.unlocked.size} / ${Part.entries.size}", color = mint, fontSize = 14.sp)
        }
        Bicycle(garage.bike, Modifier.width(94.dp).height(58.dp).background(mint, rounded))
        Text("  ›", color = Color.White, fontSize = 26.sp)
    }
}

@Composable
internal fun GarageScreen(progress: LearningProgress, equip: (Part?) -> Unit,
                          back: () -> Unit, course: () -> Unit) {
    val garage = remember(progress) { Garage(progress) }
    var slot by rememberSaveable { mutableStateOf(Slot.FRAME) }
    Column(Modifier.fillMaxSize().background(snow).safeDrawingPadding().padding(horizontal = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = back, modifier = Modifier.testTag("garageBack")) {
                Text("← Start", color = jade)
            }
            Text("Garaż rowerowy", Modifier.weight(1f), color = navy,
                fontSize = 17.sp, fontWeight = FontWeight.Bold)
            TextButton(onClick = course) { Text("Trasa ›", color = jade) }
        }
        BoxWithConstraints(Modifier.fillMaxSize().padding(bottom = 8.dp)) {
            val previewHeight = minOf(maxWidth * 0.72f, maxHeight * 0.46f)
            val wide = maxWidth > maxHeight && maxWidth >= 500.dp
            val preview: @Composable (Modifier) -> Unit = { modifier ->
                Preview(garage, modifier)
            }
            val parts: @Composable (Modifier) -> Unit = { modifier ->
                Parts(garage, slot, { slot = it }, equip, modifier)
            }
            if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    preview(Modifier.weight(1f).fillMaxHeight())
                    parts(Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    preview(Modifier.fillMaxWidth().height(previewHeight))
                    parts(Modifier.fillMaxWidth().weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Preview(garage: Garage, modifier: Modifier) {
    val missing = Part.entries.take(5).firstOrNull { it !in garage.unlocked }
    Column(modifier.clip(rounded).background(Brush.verticalGradient(listOf(Color(0xffC6F2F1), Color(0xffEFFDE3))))
        .padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("MÓJ ROWER", Modifier.weight(1f), color = jade, fontSize = 12.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("${garage.unlocked.size} / ${Part.entries.size} części",
                Modifier.background(Color.White, CircleShape).padding(horizontal = 10.dp, vertical = 3.dp),
                color = navy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        val bounce = remember { Animatable(1f) }
        LaunchedEffect(garage.bike) {
            bounce.snapTo(0.94f)
            bounce.animateTo(1f, spring(dampingRatio = 0.48f))
        }
        Bicycle(garage.bike, Modifier.weight(1f).fillMaxWidth().scale(bounce.value)
            .testTag("bicycle").semantics {
                contentDescription = "Mój rower. " + garage.bike.values.joinToString { it.slot.label + " " + it.title }
            })
        Text(if (missing != null) "${missing.requirement} • ${missing.slot.label}"
            else "Rower złożony • Wybierz swój styl", color = navy,
            fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
private fun Parts(garage: Garage, slot: Slot, choose: (Slot) -> Unit, equip: (Part?) -> Unit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Slot.entries.forEach { item ->
                val active = slot == item
                Box(Modifier.heightIn(min = 48.dp).clip(CircleShape)
                    .background(if (active) navy else Color.White)
                    .testTag("slot_${item.name}").semantics { selected = active }
                    .clickable(role = Role.Tab) { choose(item) }.padding(horizontal = 15.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center) {
                    Text(item.label, color = if (active) Color.White else navy,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        key(slot) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (slot == Slot.PAINT) Option(garage, slot, null, equip)
                Part.entries.filter { it.slot == slot }.forEach { Option(garage, slot, it, equip) }
            }
        }
    }
}

@Composable
private fun Option(garage: Garage, slot: Slot, part: Part?, equip: (Part?) -> Unit) {
    val conflict = part?.restriction(garage.bike[Slot.FRAME])
    val owned = (part == null || part in garage.unlocked) && conflict == null
    val current = garage.bike[slot] == part
    val available = owned && (!current || slot.optional)
    val caption = when {
        part != null && part !in garage.unlocked -> part.requirement
        conflict != null -> conflict
        current && slot.optional -> "✓ Na rowerze • Zdejmij"
        current -> "✓ Na rowerze"
        slot == Slot.FRAME -> "Załóż zestaw"
        else -> "Załóż"
    }
    Row(Modifier.fillMaxWidth().clip(rounded)
        .background(if (current) mint else Color.White)
        .border(if (current) 2.dp else 1.dp, if (current) jade else Color(0xffD6E4E6), rounded)
        .testTag("part_${part?.name ?: "TEAL"}").semantics { selected = current }
        .clickable(enabled = available, role = Role.Button) { equip(part) }
        .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (slot == Slot.PAINT) {
            Box(Modifier.size(44.dp).background(Color(enamel(part)), CircleShape))
        } else {
            val frame = if (slot == Slot.FRAME) part else garage.bike[Slot.FRAME] ?: Part.CITY
            val sample = (Part.entries.take(5) + garage.bike.values + requireNotNull(part).kit())
                .filter { it.restriction(frame) == null }.associateBy { it.slot }
            Bicycle(sample, Modifier.width(90.dp).height(56.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(part?.title ?: "Mięta", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = navy)
            Text(caption, color = if (owned) jade else Color(0xff516577), fontSize = 13.sp, lineHeight = 17.sp)
        }
        if (!owned) Text("🔒", Modifier.semantics { contentDescription = "Zablokowane" }, fontSize = 15.sp)
    }
}

@Composable
internal fun RewardDialog(parts: List<Part>, dismiss: () -> Unit) {
    Dialog(onDismissRequest = dismiss) {
        val pop = remember { Animatable(0.65f) }
        LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.52f)) }
        Column(Modifier.scale(pop.value).background(mint, rounded).verticalScroll(rememberScrollState())
            .padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("★   Garaż rowerowy   ★", color = jade, fontWeight = FontWeight.Bold)
            Text("Zdobywasz!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = navy)
            val frame = parts.find { it.slot == Slot.FRAME } ?: Part.CITY
            val sample = (Part.entries.take(5) + frame.kit() + parts).associateBy { it.slot }
            Bicycle(sample, Modifier.fillMaxWidth().height(116.dp))
            for (part in parts) {
                Text("${part.slot.label} • ${part.title}", color = navy, fontSize = 18.sp)
            }
            Button(onClick = dismiss, colors = ButtonDefaults.buttonColors(containerColor = jade)) {
                Text("Super!")
            }
        }
    }
}
