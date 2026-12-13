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
// Arah visual baru: "Zamrud Senja" — zamrud tua yang tenang dipadukan kuningan
// (brass) yang lembut di atas latar gading hangat. Warna-warna lama yang jenuh
// (hijau limau, emas neon, biru langit) diturunkan kejenuhannya menjadi nuansa
// tanah yang sama-sama kalem, agar aksen tetap punya makna tanpa berteriak.
// Nama konstanta dipertahankan agar seluruh layar ikut berubah serentak.
val BrandGreen = Color(0xFF175C3F)
val BrandGreenDark = Color(0xFF0F442E)
val BrandGreenDeep = Color(0xFF0A2E1F)
val BrandGreenSoft = Color(0xFFDCE9DE)
val LeafGreen = Color(0xFF6FA287)
val BeeGold = Color(0xFFD9B45B)
val FoxOrange = Color(0xFFC47A4A)
val CardinalRed = Color(0xFFB8554D)
val BeetlePurple = Color(0xFF8A7CA8)
val MacawBlue = Color(0xFF6E93B8)
val PeacockTeal = Color(0xFF5E9C8F)
val SeaSponge = Color(0xFFE3EAD9)
val BeeSoft = Color(0xFFF4EAD0)
val BeeInk = Color(0xFF57451A)
val BerryBlue = Color(0xFF527A9E)
val BerryBlueSoft = Color(0xFFE1EAF2)
val Mango = Color(0xFFD9AE5F)
val Gold = Color(0xFFB9975B)
val GoldLight = Color(0xFFE6CF9A)
val MangoInk = Color(0xFF5C4A22)
val MangoSoft = Color(0xFFF4EAD0)
val Coral = Color(0xFFC47A6B)
val CoralSoft = Color(0xFFF3E2DC)
val Lavender = Color(0xFF8A7CA8)
val LavenderSoft = Color(0xFFEAE6F2)
val Ink = Color(0xFF1E2A23)
val MutedInk = Color(0xFF68766C)
val CanvasCream = Color(0xFFF8F4EC)
val Paper = Color(0xFFFFFEFB)
val LineSoft = Color(0xFFE5DFCF)
val FlameOrange = Color(0xFFC47A4A)

// ---------------------------------------------------------------- tipografi
// Serif sistem untuk judul & angka waktu (kesan editorial yang elegan,
// selaras dengan teks Arab yang memang serif), Nunito untuk isi — huruf
// bulatnya dipertahankan demi keterbacaan, tetapi bobot Black diturunkan
// menjadi Bold/ExtraBold dan leading diperlebar agar terasa lapang.
val AppFont = FontFamily(
    Font(R.font.nunito_400, FontWeight.Normal),
    Font(R.font.nunito_600, FontWeight.SemiBold),
    Font(R.font.nunito_700, FontWeight.Bold),
    Font(R.font.nunito_800, FontWeight.ExtraBold),
    Font(R.font.nunito_900, FontWeight.Black),
)

val SerifFont = FontFamily.Serif

private fun serif(weight: FontWeight, size: Int, line: Int, spacing: Double = 0.0) = TextStyle(
    fontFamily = SerifFont,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp,
)

private fun sans(weight: FontWeight, size: Int, line: Int, spacing: Double = 0.0) = TextStyle(
    fontFamily = AppFont,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp,
)

private val AppTypography = Typography(
    displayLarge = serif(FontWeight.Bold, 46, 54, -0.4),
    displayMedium = serif(FontWeight.Bold, 38, 45, -0.3),
    displaySmall = serif(FontWeight.Bold, 32, 39, -0.2),
    headlineLarge = serif(FontWeight.Bold, 28, 35, -0.2),
    headlineMedium = serif(FontWeight.Bold, 24, 30),
    headlineSmall = serif(FontWeight.Bold, 21, 27),
    titleLarge = sans(FontWeight.ExtraBold, 19, 25),
    titleMedium = sans(FontWeight.Bold, 16, 22),
    titleSmall = sans(FontWeight.Bold, 14, 20),
    bodyLarge = sans(FontWeight.Normal, 16, 25),
    bodyMedium = sans(FontWeight.Normal, 14, 22),
    bodySmall = sans(FontWeight.Normal, 12, 18),
    labelLarge = sans(FontWeight.ExtraBold, 14, 19, 0.3),
    labelMedium = sans(FontWeight.Bold, 12, 16, 0.4),
    labelSmall = sans(FontWeight.Bold, 10, 14, 1.0),
)

// Sudut yang lebih terkendali: kartu membulat halus, bukan gelembung.
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

// ---------------------------------------------------------------- skema warna
private val LightColors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = BrandGreenSoft,
    onPrimaryContainer = BrandGreenDeep,
    secondary = Color(0xFF8A6D3B),
    onSecondary = Color.White,
    secondaryContainer = MangoSoft,
    onSecondaryContainer = Color(0xFF4A3A14),
    tertiary = Color(0xFF47617A),
    onTertiary = Color.White,
    tertiaryContainer = BerryBlueSoft,
    onTertiaryContainer = Color(0xFF22384C),
    background = CanvasCream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF1EDE3),
    onSurfaceVariant = MutedInk,
    outline = Color(0xFFB4AC97),
    outlineVariant = LineSoft,
    error = Color(0xFF9E3B34),
    errorContainer = Color(0xFFF6E3DF),
    onError = Color.White,
    onErrorContainer = Color(0xFF5C1A15),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FC7A6),
    onPrimary = Color(0xFF0B3320),
    primaryContainer = Color(0xFF1B4530),
    onPrimaryContainer = Color(0xFFCDEBD8),
    secondary = Color(0xFFDCC08A),
    onSecondary = Color(0xFF3D2E0D),
    secondaryContainer = Color(0xFF43381C),
    onSecondaryContainer = Color(0xFFF0E2BC),
    tertiary = Color(0xFF9DBBD6),
    onTertiary = Color(0xFF16334C),
    tertiaryContainer = Color(0xFF263B4F),
    onTertiaryContainer = Color(0xFFD2E4F2),
    background = Color(0xFF0E130F),
    onBackground = Color(0xFFE8EDE6),
    surface = Color(0xFF171E19),
    onSurface = Color(0xFFE8EDE6),
    surfaceVariant = Color(0xFF212A23),
    onSurfaceVariant = Color(0xFFA9B8AC),
    outline = Color(0xFF72816F),
    outlineVariant = Color(0xFF2C362E),
    error = Color(0xFFF0B8B2),
    errorContainer = Color(0xFF6E2A25),
    onError = Color(0xFF4A120E),
    onErrorContainer = Color(0xFFF6D4CF),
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
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = when {
        highContrast && darkTheme -> HighContrastDarkColors
        highContrast -> HighContrastLightColors
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
