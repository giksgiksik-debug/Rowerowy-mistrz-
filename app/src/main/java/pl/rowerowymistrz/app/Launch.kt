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
    Box(Modifier.fillMaxSize()) {
        visit?.let { content(it.first, it.second) }
        AnimatedVisibility(visible = visit == null, enter = EnterTransition.None,
            exit = fadeOut(tween(340)) + slideOutHorizontally(tween(340)) { it / 8 }) {
            val motion = remember { Animatable(0f) }
            LaunchedEffect(Unit) { motion.animateTo(1f, tween(800, easing = LinearEasing)) }
            LaunchArt(motion.value)
        }
    }
}

@Composable
internal fun LaunchArt(motion: Float) {
    val bike = remember { (CITY.kit() + listOf(BASIC, AMBER, CARRIER, FENDERS, SILVER, BEAMS)).associateBy { it.slot } }
    BoxWithConstraints(Modifier.fillMaxSize().testTag("launch").background(Color(0xffE5F8F0)).safeDrawingPadding(),
        contentAlignment = Alignment.Center) {
        val compact = maxHeight < 420.dp
        val height = minOf(maxWidth * .52f, maxHeight * .42f, 226.dp)
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 20.dp)) {
            Text("Rowerowy Mistrz", fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                color = BrandColors.ForestDark, fontSize = if (compact) 23.sp else 30.sp)
            Box(Modifier.height(height).aspectRatio(1.75f), contentAlignment = Alignment.Center) {
                Box(Modifier.fillMaxHeight(.90f).aspectRatio(1f).clay(Color(0xffffe39b), CircleShape))
                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height * .16f)
                    .clay(Color.White, RoundedCornerShape(50)))
                Bicycle(bike, Modifier.fillMaxSize().graphicsLayer {
                    translationX = (motion - .5f) * size.width * .2f
                }, wheelDegrees = motion * 69f)
            }
            Text("Ruszamy!", Modifier.clay(BrandColors.ForestDark, CircleShape)
                .padding(horizontal = 24.dp, vertical = 10.dp), color = Color.White,
                fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
    }
}
