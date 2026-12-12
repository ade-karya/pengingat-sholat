package id.attauhid.sholatku.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DeepGreen = Color(0xFF0B5D3B)
val DeepGreenDark = Color(0xFF073D27)
val Gold = Color(0xFFC9A227)
val Cream = Color(0xFFFFF9EE)
val SoftGreen = Color(0xFFE3F2E9)

private val LightColors = lightColorScheme(
    primary = DeepGreen,
    onPrimary = Color.White,
    secondary = Gold,
    onSecondary = Color(0xFF2A2000),
    background = Cream,
    onBackground = Color(0xFF1C2A23),
    surface = Color.White,
    onSurface = Color(0xFF1C2A23),
    surfaceVariant = SoftGreen,
    onSurfaceVariant = Color(0xFF40554A),
    tertiary = Color(0xFF146B4A),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7ED3A8),
    onPrimary = Color(0xFF06301F),
    secondary = Gold,
    background = Color(0xFF0E1512),
    onBackground = Color(0xFFE6F0EA),
    surface = Color(0xFF18211C),
    onSurface = Color(0xFFE6F0EA),
    surfaceVariant = Color(0xFF223129),
    onSurfaceVariant = Color(0xFFB9CFC2),
)

@Composable
fun PengingatSholatTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}
