package pl.rowerowymistrz.app.ui.officer

import pl.rowerowymistrz.app.ui.theme.*

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.rowerowymistrz.app.domain.education.OfficerPose
import pl.rowerowymistrz.app.domain.education.OfficerTraining
import pl.rowerowymistrz.app.ui.theme.BrandColors


@Composable
internal fun OfficerLesson(start: Int = 0) {
    val pages = pl.rowerowymistrz.app.LocalAccess.current.poses
    var current by rememberSaveable { mutableIntStateOf(start) }
    val index = current.coerceIn(pages.indices)
    val page = pages[index]
    val uri = LocalUriHandler.current
    val hand = remember { Animatable(0f) }
    val turning = page.pose == OfficerPose.LEFT || page.pose == OfficerPose.RIGHT
    LaunchedEffect(index) {
        if (turning) repeat(3) {
            hand.snapTo(0f)
            hand.animateTo(1f, tween(1250))
            kotlinx.coroutines.delay(600)
        }
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val wide = maxWidth > 455.dp && maxWidth > maxHeight
            val picture: @Composable (Modifier) -> Unit = {
                OfficerPicture(page.pose, it, if (turning) hand.value else 0f)
            }
            val lesson: @Composable () -> Unit = {
                Text(page.title, style = MaterialTheme.typography.titleLarge, color = BrandColors.Ink, fontWeight = FontWeight.Bold)
                Text(page.body, style = MaterialTheme.typography.bodyLarge, color = BrandColors.Ink)
                Text(page.rule, style = MaterialTheme.typography.labelMedium, color = BrandColors.Forest)
                if (turning) Text("Obserwuj ruch ręki, nie tylko końcową pozycję.", color = BrandColors.MutedInk)
                if (index == pages.lastIndex) {
                    Text("Źródła • otwierają się w przeglądarce", fontWeight = FontWeight.Bold)
                    OfficerTraining.sources.values.forEach { (name, url) ->
                        ClayTextButton(onClick = { uri.openUri(url) }) { Text(name) }
                    }
                }
            }
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                if (wide) picture(Modifier.fillMaxWidth(.39f).fillMaxHeight())
                key(index) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!wide) picture(Modifier.fillMaxWidth().height(205.dp))
                        lesson()
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            ClayOutlinedButton({ current = index - 1 }, enabled = index > 0) { Text("Wstecz") }
            Text("${index+1} / ${pages.size}")
            ClayButton({ current = (index+1) % pages.size }, Modifier.testTag("poseNext"),
                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest)) {
                Text(if (index == pages.lastIndex) "Powtórz" else "Dalej")
            }
        }
    }
}
