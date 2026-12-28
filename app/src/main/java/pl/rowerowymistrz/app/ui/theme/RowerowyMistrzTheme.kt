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
    val Forest = Color(0xFF087453)
    val ForestDark = Color(0xFF085C50)
    val MintGlow = Color(0xFF2EB67D)
    val Sunflower = Color(0xFFFFC83D)
    val Sky = Color(0xFFB8E3FF)
    val Canvas = Color(0xFFF5F9F3)
    val Ink = Color(0xFF173844)
    val MutedInk = Color(0xFF49616A)
    val White = Color(0xFFFFFFFF)

    val GreenTint = Color(0xFFDFF5E8)
    val BlueTint = Color(0xFFE0F2FE)
    val YellowTint = Color(0xFFFFF4CE)
    val CoralTint = Color(0xFFFFEAE2)
    val PurpleTint = Color(0xFFF0EBFF)

    val BlueAccent = Color(0xFF1D6FA5)
    val AmberAccent = Color(0xFF865104)
    val CoralAccent = Color(0xFFAE381D)
    val PurpleAccent = Color(0xFF5B42A8)

    val ErrorBg = Color(0xFFFEE8E6)
    val ErrorInk = Color(0xFFB42318)
    val SignPlateBg = Color(0xFFF2F6F4)
    val SoftCardBg = Color(0xFFEAF3EE)
    val CardBorder = Color(0xFFC4DBD8)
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
    surfaceVariant = Color(0xFFEAF2F5),
    onSurfaceVariant = BrandColors.MutedInk,
    outline = BrandColors.CardBorder,
    error = BrandColors.ErrorInk,
    onError = BrandColors.White
)

private val RowerowyTypography = Typography(
    labelLarge = TextStyle(fontWeight = FontWeight.Bold,fontSize = 15.sp,lineHeight = 19.sp),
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
        shapes = androidx.compose.material3.Shapes(small = Clay.control,medium = Clay.panel,large = Clay.panel),
        content = content
    )
}
