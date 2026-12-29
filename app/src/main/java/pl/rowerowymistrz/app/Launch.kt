package pl.rowerowymistrz.app

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pl.rowerowymistrz.app.domain.progress.Part.*
import pl.rowerowymistrz.app.domain.progress.SharedPreferencesProgressRepository
import pl.rowerowymistrz.app.domain.progress.kit
import pl.rowerowymistrz.app.ui.garage.Bicycle
import pl.rowerowymistrz.app.ui.theme.BrandColors
import pl.rowerowymistrz.app.ui.theme.clay

private fun loadVisit(context: Context) = SharedPreferencesProgressRepository(context).let {
    it to needsWelcome(it, context)
}

@Composable
internal fun LaunchHost(context: Context, restored: Boolean,
    content: @Composable (SharedPreferencesProgressRepository, Boolean) -> Unit) {
    // Restore in the first composition. Cold starts read local data off the UI thread.
    val initial = remember { if (restored) loadVisit(context) else null }
    val visit by produceState(initial, context) {
        if (value == null) value = withContext(Dispatchers.IO) { loadVisit(context) }
    }
    val motion = remember { Animatable(if (restored || !android.animation.ValueAnimator.areAnimatorsEnabled()) 1f else 0f) }
    LaunchedEffect(motion) {
        if (motion.value < 1f) motion.animateTo(1f, tween(2000, easing = LinearEasing))
    }
    val ready = visit
    if (ready != null && motion.value == 1f) {
        content(ready.first, ready.second)
    } else {
        LaunchArt(if (ready == null) motion.value.coerceAtMost(.88f) else motion.value)
    }
}

@Composable
internal fun LaunchArt(motion: Float) {
    val bike = remember { (CITY.kit() + listOf(BASIC, AMBER, CARRIER, FENDERS, SILVER, BEAMS)).associateBy { it.slot } }
    BoxWithConstraints(Modifier.fillMaxSize().testTag("launch").background(Color(0xffE5F8F0)).safeDrawingPadding(),
        contentAlignment = Alignment.Center) {
        val compact = maxHeight < 420.dp
        val height = minOf(maxWidth * .46f, maxHeight * .42f, 226.dp)
        // The first Compose frame matches the 288 dp system splash drawable.
        val reveal = (motion * 5f).coerceIn(0f, 1f)
        if (reveal < 1f) androidx.compose.foundation.Image(
            androidx.compose.ui.res.painterResource(R.drawable.start_bike), null,
            Modifier.size(288.dp).graphicsLayer { alpha = 1f - reveal })
        Column(Modifier.graphicsLayer {
            alpha = reveal * ((1f - motion) * 9f).coerceIn(0f, 1f)
            scaleX = .72f + reveal * .28f
            scaleY = scaleX
        }, horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 20.dp)) {
            Text("Rowerowy Mistrz", fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                color = BrandColors.ForestDark, fontSize = if (compact) 23.sp else 30.sp)
            Box(Modifier.height(height).aspectRatio(1.75f), contentAlignment = Alignment.Center) {
                Box(Modifier.fillMaxHeight(.90f).aspectRatio(1f).clay(Color(0xffffe39b), CircleShape))
                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height * .16f)
                    .clay(Color.White, RoundedCornerShape(50)))
                Bicycle(bike, Modifier.fillMaxSize().graphicsLayer {
                    translationX = (motion - .5f) * size.width * .26f
                }, wheelDegrees = motion * 88f)
            }
            Text("Ruszamy!", Modifier.clay(BrandColors.ForestDark, CircleShape)
                .padding(horizontal = 24.dp, vertical = 10.dp), color = Color.White,
                fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
    }
}
