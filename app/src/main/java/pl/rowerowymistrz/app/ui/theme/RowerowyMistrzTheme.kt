package pl.rowerowymistrz.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object BrandColors {
    val Forest = Color(0xFF205C46)
    val ForestDark = Color(0xFF123B30)
    val Sunflower = Color(0xFFFFD166)
    val Sky = Color(0xFFBFE4F3)
    val Canvas = Color(0xFFF5F7F1)
    val Ink = Color(0xFF1D2B27)
    val MutedInk = Color(0xFF586760)
    val White = Color(0xFFFFFFFF)

    val GreenTint = Color(0xFFE2F0E6)
    val BlueTint = Color(0xFFE3F2F7)
    val YellowTint = Color(0xFFFFF1C9)
    val BlueAccent = Color(0xFF2B627A)
    val AmberAccent = Color(0xFF8A6720)
    val ErrorBg = Color(0xFFFCE8E6)
    val ErrorInk = Color(0xFF9E1F1F)
    val SignPlateBg = Color(0xFFF1F4EF)
    val SoftCardBg = Color(0xFFEAF0E9)
}

private val RowerowyColorScheme = lightColorScheme(
    primary = BrandColors.Forest,
    onPrimary = BrandColors.White,
    secondary = BrandColors.Sunflower,
    onSecondary = BrandColors.Ink,
    tertiary = BrandColors.Sky,
    onTertiary = BrandColors.Ink,
    background = BrandColors.Canvas,
    onBackground = BrandColors.Ink,
    surface = BrandColors.White,
    onSurface = BrandColors.Ink,
    surfaceVariant = Color(0xFFE7EEE8),
    onSurfaceVariant = BrandColors.MutedInk,
    outline = Color(0xFFCDD8D0),
    error = BrandColors.ErrorInk,
    onError = BrandColors.White
)

private val RowerowyTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.ExtraBold
    ),
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
)

@Composable
fun RowerowyMistrzTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RowerowyColorScheme,
        typography = RowerowyTypography,
        content = content
    )
}
