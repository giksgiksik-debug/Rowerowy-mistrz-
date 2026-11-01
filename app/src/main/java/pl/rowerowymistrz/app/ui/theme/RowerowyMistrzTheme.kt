package pl.rowerowymistrz.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Forest = Color(0xFF205C46)
private val ForestDark = Color(0xFF123B30)
private val Sunflower = Color(0xFFFFD166)
private val Sky = Color(0xFFBFE4F3)
private val Canvas = Color(0xFFF5F7F1)
private val Ink = Color(0xFF1D2B27)
private val MutedInk = Color(0xFF586760)
private val White = Color(0xFFFFFFFF)

private val RowerowyColorScheme = lightColorScheme(
    primary = Forest,
    onPrimary = White,
    secondary = Sunflower,
    onSecondary = Ink,
    tertiary = Sky,
    onTertiary = Ink,
    background = Canvas,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE7EEE8),
    onSurfaceVariant = MutedInk,
    outline = Color(0xFFCDD8D0)
)

@Composable
fun RowerowyMistrzTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RowerowyColorScheme,
        content = content
    )
}
