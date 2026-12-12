package id.attauhid.sholatku.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------- palet
// Zamrud (brand), emas (aksen), krem (latar). Emas terang dipakai untuk teks
// di atas hijau tua; emas gelap dipakai untuk teks di atas latar terang agar
// kontras tetap ≥ 4,5:1 (pedoman aksesibilitas WCAG AA).
val DeepGreen = Color(0xFF0B5D3B)
val DeepGreenDark = Color(0xFF073D27)
val Gold = Color(0xFFC9A227)
val GoldLight = Color(0xFFF0D48A)
val GoldInk = Color(0xFF7A5B00)
val Cream = Color(0xFFFFF9EE)
val SoftGreen = Color(0xFFE3F2E9)
val SoftGold = Color(0xFFF7EAC2)

// ---------------------------------------------------------------- tipografi
// Judul memakai serif sistem (Noto Serif) untuk nuansa tenang-editorial;
// isi memakai sans bawaan agar tetap sangat terbaca di layar kecil.
private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = 52.sp, lineHeight = 58.sp, letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = 44.sp, lineHeight = 50.sp, letterSpacing = (-0.25).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = 36.sp, lineHeight = 42.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = 32.sp, lineHeight = 38.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = 28.sp, lineHeight = 34.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = 24.sp, lineHeight = 30.sp,
    ),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, letterSpacing = 0.2.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 0.4.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.9.sp),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

// ---------------------------------------------------------------- skema warna
private val LightColors = lightColorScheme(
    primary = DeepGreen,
    onPrimary = Color.White,
    primaryContainer = SoftGreen,
    onPrimaryContainer = DeepGreenDark,
    secondary = GoldInk,
    onSecondary = Color.White,
    secondaryContainer = SoftGold,
    onSecondaryContainer = Color(0xFF433200),
    tertiary = Color(0xFF146B4A),
    onTertiary = Color.White,
    background = Cream,
    onBackground = Color(0xFF16241D),
    surface = Color.White,
    onSurface = Color(0xFF16241D),
    surfaceVariant = Color(0xFFEDF2EE),
    onSurfaceVariant = Color(0xFF40554A),
    outline = Color(0xFF71857A),
    outlineVariant = Color(0xFFD5E2D9),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7ED3A8),
    onPrimary = Color(0xFF043021),
    primaryContainer = Color(0xFF1B4A34),
    onPrimaryContainer = Color(0xFFC9EFD9),
    secondary = GoldLight,
    onSecondary = Color(0xFF3A2E00),
    secondaryContainer = Color(0xFF4C3A00),
    onSecondaryContainer = Color(0xFFF7E2A8),
    tertiary = Color(0xFF8CD5B0),
    onTertiary = Color(0xFF043021),
    background = Color(0xFF0C1310),
    onBackground = Color(0xFFE6F0EA),
    surface = Color(0xFF141D18),
    onSurface = Color(0xFFE6F0EA),
    surfaceVariant = Color(0xFF223129),
    onSurfaceVariant = Color(0xFFB9CFC2),
    outline = Color(0xFF8AA295),
    outlineVariant = Color(0xFF33453A),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun PengingatSholatTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
