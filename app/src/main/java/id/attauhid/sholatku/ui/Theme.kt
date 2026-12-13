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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.R

// ---------------------------------------------------------------- palet
// Hijau zamrud yang hangat + kuning mangga + biru langit. Warna aksen dibuat
// jenuh seperti aplikasi belajar harian, tetapi teks tetap memakai kontras
// WCAG AA: hijau tua untuk teks di atas putih, putih untuk tombol hijau.
val BrandGreen = Color(0xFF168447)
val BrandGreenDark = Color(0xFF0C6333)
val BrandGreenDeep = Color(0xFF073D21)
val BrandGreenSoft = Color(0xFFDCF5E4)
val LeafGreen = Color(0xFF58CC02)
val BeeGold = Color(0xFFFFC800)
val FoxOrange = Color(0xFFFF9600)
val CardinalRed = Color(0xFFFF4B4B)
val BeetlePurple = Color(0xFFCE82FF)
val MacawBlue = Color(0xFF1CB0F6)
val PeacockTeal = Color(0xFF00CD9C)
val SeaSponge = Color(0xFFD7FFB8)
val BeeSoft = Color(0xFFFFF3C9)
val BeeInk = Color(0xFF6E5200)
val BerryBlue = Color(0xFF2F8FE0)
val BerryBlueSoft = Color(0xFFDDEEFF)
val Mango = Color(0xFFFFC53D)
val Gold = Color(0xFFF5B301)
val GoldLight = Color(0xFFFFE08A)
val MangoInk = Color(0xFF5A3B00)
val MangoSoft = Color(0xFFFFF1C2)
val Coral = Color(0xFFFF6B5E)
val CoralSoft = Color(0xFFFFE4DF)
val Lavender = Color(0xFF7C6AE8)
val LavenderSoft = Color(0xFFECE8FF)
val Ink = Color(0xFF17251C)
val MutedInk = Color(0xFF5D7264)
val CanvasCream = Color(0xFFF6FBF4)
val Paper = Color(0xFFFFFFFF)
val LineSoft = Color(0xFFD7E8D9)
val FlameOrange = Color(0xFFF97316)

// ---------------------------------------------------------------- tipografi
// Nunito dipaketkan di res/font agar tetap luring. Huruf membulat dan tebal
// memberi kesan ramah tanpa mengorbankan keterbacaan.
val AppFont = FontFamily(
    Font(R.font.nunito_400, FontWeight.Normal),
    Font(R.font.nunito_600, FontWeight.SemiBold),
    Font(R.font.nunito_700, FontWeight.Bold),
    Font(R.font.nunito_800, FontWeight.ExtraBold),
    Font(R.font.nunito_900, FontWeight.Black),
)

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Black,
        fontSize = 48.sp, lineHeight = 52.sp, letterSpacing = (-0.8).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Black,
        fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-0.5).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-0.3).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.3).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.2).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp, lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp, lineHeight = 26.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Bold,
        fontSize = 17.sp, lineHeight = 23.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Bold,
        fontSize = 15.sp, lineHeight = 21.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 21.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp, lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Bold,
        fontSize = 12.5.sp, lineHeight = 17.sp, letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.ExtraBold,
        fontSize = 10.5.sp, lineHeight = 14.sp, letterSpacing = 0.7.sp,
    ),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

// ---------------------------------------------------------------- skema warna
private val LightColors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = BrandGreenSoft,
    onPrimaryContainer = BrandGreenDeep,
    secondary = MangoInk,
    onSecondary = Color.White,
    secondaryContainer = MangoSoft,
    onSecondaryContainer = Color(0xFF3F2D00),
    tertiary = Color(0xFF1F6FA8),
    onTertiary = Color.White,
    tertiaryContainer = BerryBlueSoft,
    onTertiaryContainer = Color(0xFF062D4A),
    background = CanvasCream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEDF7EE),
    onSurfaceVariant = MutedInk,
    outline = Color(0xFF9DBEA5),
    outlineVariant = LineSoft,
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFFFE1DE),
    onError = Color.White,
    onErrorContainer = Color(0xFF410002),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6EDB96),
    onPrimary = Color(0xFF04301A),
    primaryContainer = Color(0xFF13502F),
    onPrimaryContainer = Color(0xFFC9F5D7),
    secondary = Color(0xFFFFD166),
    onSecondary = Color(0xFF3D2B00),
    secondaryContainer = Color(0xFF4A3600),
    onSecondaryContainer = Color(0xFFFFE9A8),
    tertiary = Color(0xFF8CCBFF),
    onTertiary = Color(0xFF003353),
    tertiaryContainer = Color(0xFF0D3E5C),
    onTertiaryContainer = Color(0xFFCDE8FF),
    background = Color(0xFF0C1510),
    onBackground = Color(0xFFE6F1E9),
    surface = Color(0xFF142019),
    onSurface = Color(0xFFE6F1E9),
    surfaceVariant = Color(0xFF1E2D24),
    onSurfaceVariant = Color(0xFFB4C9BA),
    outline = Color(0xFF7D9C87),
    outlineVariant = Color(0xFF2D4336),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onError = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFDAD6),
)

// ---------------------------------------------------------------- kontras tinggi (v1.7)
// Varian pekat hitam-putih untuk keterbacaan maksimal; warna merek dipertahankan
// seperlunya (tombol utama tetap hijau, tetapi jauh lebih gelap/terang dari latar).
private val HighContrastLightColors = lightColorScheme(
    primary = Color(0xFF06402A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB9EAC8),
    onPrimaryContainer = Color(0xFF022617),
    secondary = Color(0xFF4A2E00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD98A),
    onSecondaryContainer = Color(0xFF2A1A00),
    tertiary = Color(0xFF003E6B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBFE0FF),
    onTertiaryContainer = Color(0xFF001A30),
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE4E4E4),
    onSurfaceVariant = Color(0xFF1B2A20),
    outline = Color(0xFF2F4D3B),
    outlineVariant = Color(0xFF5F7A69),
    error = Color(0xFF8F0000),
    errorContainer = Color(0xFFFFC9C4),
    onError = Color.White,
    onErrorContainer = Color(0xFF3D0000),
)

private val HighContrastDarkColors = darkColorScheme(
    primary = Color(0xFF9CFFC4),
    onPrimary = Color(0xFF00240F),
    primaryContainer = Color(0xFF0B5C2E),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFFE08A),
    onSecondary = Color(0xFF332000),
    secondaryContainer = Color(0xFF7A5200),
    onSecondaryContainer = Color.White,
    tertiary = Color(0xFFA8DCFF),
    onTertiary = Color(0xFF001F38),
    tertiaryContainer = Color(0xFF0B4A7A),
    onTertiaryContainer = Color.White,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF050505),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFFE8E8E8),
    outline = Color(0xFFB9D8C4),
    outlineVariant = Color(0xFF6E8A78),
    error = Color(0xFFFFDAD6),
    errorContainer = Color(0xFFB30000),
    onError = Color(0xFF3D0000),
    onErrorContainer = Color.White,
)

@Composable
fun PengingatSholatTheme(
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val colors = when {
        highContrast && systemDark -> HighContrastDarkColors
        highContrast -> HighContrastLightColors
        systemDark -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
