package com.example.edutrack.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


private val DarkScheme = darkColorScheme(
    primary = Color(0xFF9D8CFF), onPrimary = Color(0xFF1B1066),
    primaryContainer = Color(0xFF3B2FA6), onPrimaryContainer = Color(0xFFE7E0FF),
    secondary = Color(0xFF2EE6C5), onSecondary = Color(0xFF00382F),
    secondaryContainer = Color(0xFF0C4F45), onSecondaryContainer = Color(0xFFB4FFF0),
    tertiary = Color(0xFFFF80C8), onTertiary = Color(0xFF4A0030),
    tertiaryContainer = Color(0xFF6B1F4E), onTertiaryContainer = Color(0xFFFFD8EE),
    background = Color(0xFF0A0A1F), onBackground = Color(0xFFEDEBFF),
    surface = Color(0xFF12122B), onSurface = Color(0xFFEDEBFF),
    surfaceVariant = Color(0xFF23224A), onSurfaceVariant = Color(0xFFBDBAE6),
    surfaceContainerLow = Color(0xFF14142E), surfaceContainer = Color(0xFF181838),
    surfaceContainerHigh = Color(0xFF1F1F45), surfaceContainerHighest = Color(0xFF28285A),
    outline = Color(0xFF7471AB), outlineVariant = Color(0xFF34325F),
    error = Color(0xFFFF6B8A), onError = Color(0xFF4D0016)
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF5B47E0), onPrimary = Color.White,
    primaryContainer = Color(0xFFE5DFFF), onPrimaryContainer = Color(0xFF1B0A6B),
    secondary = Color(0xFF00A58E), onSecondary = Color.White,
    secondaryContainer = Color(0xFFB4FFF0), onSecondaryContainer = Color(0xFF00382F),
    tertiary = Color(0xFFD6338F), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD8EE), onTertiaryContainer = Color(0xFF4A0030),
    background = Color(0xFFF4F2FF), onBackground = Color(0xFF15122E),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF15122E),
    surfaceVariant = Color(0xFFE6E2FA), onSurfaceVariant = Color(0xFF494566),
    surfaceContainerLow = Color(0xFFF8F6FF), surfaceContainer = Color(0xFFF0EDFF),
    surfaceContainerHigh = Color(0xFFEAE6FF), surfaceContainerHighest = Color(0xFFE2DDFB),
    outline = Color(0xFF7B779E), outlineVariant = Color(0xFFCFCAEC),
    error = Color(0xFFBA1A3D), onError = Color.White
)

/** Extra colours that Material's ColorScheme has no slot for. */
@Immutable
data class EduColors(
    val isDark: Boolean,
    val glass: Color,
    val glassBorder: Color,
    val flameStart: Color,
    val flameEnd: Color,
    val gold: Color
)

private val DarkEdu = EduColors(
    isDark = true,
    glass = Color.White.copy(alpha = 0.07f),
    glassBorder = Color.White.copy(alpha = 0.16f),
    flameStart = Color(0xFFFFB86B), flameEnd = Color(0xFFFF5E7E), gold = Color(0xFFFFD166)
)
private val LightEdu = EduColors(
    isDark = false,
    glass = Color.White.copy(alpha = 0.75f),
    glassBorder = Color(0xFF5B47E0).copy(alpha = 0.14f),
    flameStart = Color(0xFFFF9A3D), flameEnd = Color(0xFFE5305A), gold = Color(0xFFE0A100)
)

val LocalEduColors = staticCompositionLocalOf { DarkEdu }

object Edu {
    val colors: EduColors
        @Composable @ReadOnlyComposable get() = LocalEduColors.current
}

private val EduTypography = Typography(
    displayMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 44.sp, lineHeight = 48.sp, letterSpacing = (-1).sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, letterSpacing = 0.2.sp)
)

private val EduShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun EduTrackTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalEduColors provides if (darkTheme) DarkEdu else LightEdu) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = EduTypography,
            shapes = EduShapes,
            content = content
        )
    }
}

/** Palette offered when tagging a subject with a colour. */
val SubjectPalette: List<Color> = listOf(
    Color(0xFF9D8CFF), Color(0xFF2EE6C5), Color(0xFFFF80C8), Color(0xFFFFB86B), Color(0xFF6BA8FF),
    Color(0xFF7BE87B), Color(0xFFFF6B6B), Color(0xFFE0A3FF), Color(0xFF4DD0E1), Color(0xFFFFD166)
)
