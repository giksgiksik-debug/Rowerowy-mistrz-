package pl.rowerowymistrz.app.ui.home

import android.graphics.Picture
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.caverock.androidsvg.SVG
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

@Composable
internal fun RoadSignSvg(
    assetKey: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (assetKey == null) {
        SignImageFallback(
            message = "Grafika w weryfikacji",
            modifier = modifier,
            contentDescription = contentDescription
        )
        return
    }

    val context = LocalContext.current
    val pictureResult = produceState<Result<Picture>?>(initialValue = null, assetKey) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                SVG.getFromAsset(context.assets, assetKey).renderToPicture()
            }
        }
    }.value
    val picture = pictureResult?.getOrNull()

    if (picture == null || picture.width <= 0 || picture.height <= 0) {
        SignImageFallback(
            message = if (pictureResult == null) "Ładowanie grafiki…" else "Grafika niedostępna",
            modifier = modifier,
            contentDescription = contentDescription
        )
        return
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF0F3EF))
            .border(1.dp, Color(0xFFD6DED8), RoundedCornerShape(12.dp))
            .semantics { this.contentDescription = contentDescription }
    ) {
        drawIntoCanvas { composeCanvas ->
            val canvas = composeCanvas.nativeCanvas
            val saveCount = canvas.save()
            // Keep a visible neutral frame around the complete sign; SVGs must not touch the edges.
            val inset = 0.12f
            val availableWidth = size.width * (1f - inset * 2f)
            val availableHeight = size.height * (1f - inset * 2f)
            val scale = min(availableWidth / picture.width, availableHeight / picture.height)
            val left = (size.width - picture.width * scale) / 2f
            val top = (size.height - picture.height * scale) / 2f
            canvas.translate(left, top)
            canvas.scale(scale, scale)
            canvas.drawPicture(picture)
            canvas.restoreToCount(saveCount)
        }
    }
}

@Composable
private fun SignImageFallback(
    message: String,
    modifier: Modifier,
    contentDescription: String
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF2F5F1))
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = Color(0xFF64716A),
            style = MaterialTheme.typography.labelSmall
        )
    }
}
