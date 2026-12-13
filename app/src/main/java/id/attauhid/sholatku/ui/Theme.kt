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
// Bahasa visual template Fitness App (mitesh77/Best-Flutter-UI-Templates),
// diterapkan persis di Compose: latar biru-abu terang #F2F3F8, aksen biru
// #00B6F0 dan biru tua #2633C5, kartu putih, teks biru-abu gelap. Skema gelap
// adalah turunan navy dari biru yang sama (template asli hanya terang).
// Nama konstanta lama dipertahankan agar seluruh layar ikut berubah serentak.
val BrandGreen = Color(0xFF2633C5)
val BrandGreenDark = Color(0xFF1B268F)
val BrandGreenDeep = Color(0xFF141C66)
val BrandGreenSoft = Color(0xFFDCE6FF)
val LeafGreen = Color(0xFF00B6F0)
val BeeGold = Color(0xFF00B6F0)
val FoxOrange = Color(0xFF00C2A8)
val CardinalRed = Color(0xFF6366D8)
val BeetlePurple = Color(0xFF7C6AE8)
val MacawBlue = Color(0xFF4FC3F7)
val PeacockTeal = Color(0xFF38B2AC)
val SeaSponge = Color(0xFFDFF3FD)
val BeeSoft = Color(0xFFE1F6FE)
val BeeInk = Color(0xFF075E82)
val BerryBlue = Color(0xFF2633C5)
val BerryBlueSoft = Color(0xFFDFF3FD)
val Mango = Color(0xFF38BDF8)
val Gold = Color(0xFF00B6F0)
val GoldLight = Color(0xFF8FE3FF)
val MangoInk = Color(0xFF075E82)
val MangoSoft = Color(0xFFE1F6FE)
val Coral = Color(0xFF7AA5E8)
val CoralSoft = Color(0xFFE2EBFD)
val Lavender = Color(0xFF9DA8E8)
val LavenderSoft = Color(0xFFE6E9FB)
val Ink = Color(0xFF17262A)
val MutedInk = Color(0xFF4A6572)
val CanvasCream = Color(0xFFF2F3F8)
val Paper = Color(0xFFFFFFFF)
val LineSoft = Color(0xFFDFE3EE)
val FlameOrange = Color(0xFF00A6E6)

// ---------------------------------------------------------------- tipografi
// Template Fitness App memakai Roboto di semua teks; di Compose itu adalah
// FontFamily.Default (sans bawaan Android = Roboto). Tipografi: judul Bold,
// isi regular, leading lapang seperti aslinya.
val AppFont = FontFamily.Default

val SerifFont = FontFamily.Default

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
    secondary = Color(0xFF00B6F0),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9F2FE),
    onSecondaryContainer = Color(0xFF075E82),
    tertiary = Color(0xFF0080C8),
    onTertiary = Color.White,
    tertiaryContainer = BerryBlueSoft,
    onTertiaryContainer = Color(0xFF053A5C),
    background = CanvasCream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE9EDF5),
    onSurfaceVariant = MutedInk,
    outline = Color(0xFF9AA7B8),
    outlineVariant = LineSoft,
    error = Color(0xFF9E3B34),
    errorContainer = Color(0xFFF6E3DF),
    onError = Color.White,
    onErrorContainer = Color(0xFF5C1A15),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF04263B),
    primaryContainer = Color(0xFF1B268F),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFF00B6F0),
    onSecondary = Color(0xFF04263B),
    secondaryContainer = Color(0xFF0B3A54),
    onSecondaryContainer = Color(0xFFA5E9FF),
    tertiary = Color(0xFF7DD3FC),
    onTertiary = Color(0xFF04263B),
    tertiaryContainer = Color(0xFF123B54),
    onTertiaryContainer = Color(0xFFCDEFFB),
    background = Color(0xFF0D1626),
    onBackground = Color(0xFFEAF1F8),
    surface = Color(0xFF16233C),
    onSurface = Color(0xFFEAF1F8),
    surfaceVariant = Color(0xFF1E2C48),
    onSurfaceVariant = Color(0xFFA9BBD4),
    outline = Color(0xFF5B7292),
    outlineVariant = Color(0xFF2A3A57),
    error = Color(0xFFF0B8B2),
    errorContainer = Color(0xFF6E2A25),
    onError = Color(0xFF4A120E),
    onErrorContainer = Color(0xFFF6D4CF),
)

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
