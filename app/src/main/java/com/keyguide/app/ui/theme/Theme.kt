package com.keyguide.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark theme colors
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7C5CFF),
    primaryContainer = Color(0xFF2B2244),
    secondary = Color(0xFFFFB84D),
    secondaryContainer = Color(0xFF4A3A00),
    tertiary = Color(0xFF4CC36B),
    tertiaryContainer = Color(0xFF0A3A15),
    error = Color(0xFFFF5A6E),
    errorContainer = Color(0xFF4A0A12),
    background = Color(0xFF0E0E15),
    surface = Color(0xFF1A1A24),
    surfaceVariant = Color(0xFF24242F),
    onPrimary = Color.White,
    onPrimaryContainer = Color.White,
    onSecondary = Color.Black,
    onSecondaryContainer = Color.White,
    onTertiary = Color.White,
    onTertiaryContainer = Color.White,
    onError = Color.White,
    onErrorContainer = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFF9E9EAB),
    outline = Color(0xFF3A3A4A),
    outlineVariant = Color(0xFF2A2A36),
    shadow = Color.Black,
    scrim = Color.Black,
    inverseSurface = Color(0xFFE8E8F0),
    inverseOnSurface = Color(0xFF1A1A24),
    inversePrimary = Color(0xFF5A40D6)
)

// Light theme colors (for completeness)
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF5A40D6),
    primaryContainer = Color(0xFFE8E0FF),
    secondary = Color(0xFFB38600),
    secondaryContainer = Color(0xFFFFF3D6),
    tertiary = Color(0xFF006E2A),
    tertiaryContainer = Color(0xFFD6F9DB),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    background = Color(0xFFFCFCFF),
    surface = Color(0xFFFCFCFF),
    surfaceVariant = Color(0xFFE0E0EB),
    onPrimary = Color.White,
    onPrimaryContainer = Color(0xFF1D124A),
    onSecondary = Color.White,
    onSecondaryContainer = Color(0xFF362C00),
    onTertiary = Color.White,
    onTertiaryContainer = Color(0xFF00210A),
    onError = Color.White,
    onErrorContainer = Color(0xFF410002),
    onBackground = Color(0xFF1A1A24),
    onSurface = Color(0xFF1A1A24),
    onSurfaceVariant = Color(0xFF444450),
    outline = Color(0xFF747480),
    outlineVariant = Color(0xFFC4C4D0),
    shadow = Color.Black,
    scrim = Color.Black,
    inverseSurface = Color(0xFF2E2E3A),
    inverseOnSurface = Color(0xFFFCFCFF),
    inversePrimary = Color(0xFFB8ADFF)
)

@Composable
fun KeyGuideTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

// Custom typography
val Typography = androidx.compose.material3.Typography(
    displayLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = -0.5.sp
    ),
    displayMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = -0.25.sp
    ),
    displaySmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    headlineLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    headlineMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    headlineSmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    titleSmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodySmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

// Custom shapes
val Shapes = androidx.compose.material3.Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
)

// Convenience colors for backward compatibility
object KGColors {
    val bg = Color(0xFF0E0E15)
    val card = Color(0xFF1A1A24)
    val cardLight = Color(0xFF24242F)
    val accent = Color(0xFF7C5CFF)
    val accentSoft = Color(0xFF2B2244)
    val amber = Color(0xFFFFB84D)
    val white = Color.White
    val dim = Color(0xFF9E9EAB)
    val keyTop = Color(0xFF3D3D4C)
    val keyFront = Color(0xFF26262F)
    val keyTopLit = Color(0xFF9C82FF)
    val keyFrontLit = Color(0xFF5D45D6)
    val keyTopHold = Color(0xFFFFCE7E)
    val keyFrontHold = Color(0xFFC98A28)
    val keyTopDim = Color(0xFF2A2A36)
    val keyFrontDim = Color(0xFF1D1D26)
    val success = Color(0xFF4CC36B)
    val error = Color(0xFFFF5A6E)
}