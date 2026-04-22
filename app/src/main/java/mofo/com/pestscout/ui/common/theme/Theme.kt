package mofo.com.pestscout.ui.common.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── Brand Colors ──
val PestGreen = Color(0xFF2E7D32)
val PestGreenLight = Color(0xFF4CAF50)
val PestGreenDark = Color(0xFF1B5E20)
val PestAmber = Color(0xFFF57F17)
val PestRed = Color(0xFFD32F2F)
val PestBackground = Color(0xFFF5F8F5)
val PestSurface = Color(0xFFFFFFFF)
val PestOnPrimary = Color(0xFFFFFFFF)

// Severity palette (matches SeverityLevel.java)
val SeverityZero = Color(0xFF2ECC71)
val SeverityLow = Color(0xFFF1C40F)
val SeverityModerate = Color(0xFFE67E22)
val SeverityHigh = Color(0xFFE74C3C)
val SeverityVeryHigh = Color(0xFFC0392B)
val SeverityEmergency = Color(0xFF7F0000)

fun severityColor(level: String): Color = when (level.uppercase()) {
    "ZERO" -> SeverityZero
    "LOW" -> SeverityLow
    "MODERATE" -> SeverityModerate
    "HIGH" -> SeverityHigh
    "VERY_HIGH" -> SeverityVeryHigh
    "EMERGENCY" -> SeverityEmergency
    else -> Color.Gray
}

fun severityColorFromCount(count: Int): Color = when {
    count == 0 -> SeverityZero
    count in 1..5 -> SeverityLow
    count in 6..10 -> SeverityModerate
    count in 11..20 -> SeverityHigh
    count in 21..30 -> SeverityVeryHigh
    else -> SeverityEmergency
}

private val LightColorScheme = lightColorScheme(
    primary = PestGreen,
    onPrimary = PestOnPrimary,
    primaryContainer = Color(0xFFC8E6C9),
    secondary = PestAmber,
    tertiary = Color(0xFF6D4C41),
    background = PestBackground,
    surface = PestSurface,
    error = PestRed,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
)

private val DarkColorScheme = darkColorScheme(
    primary = PestGreenLight,
    onPrimary = Color(0xFF003300),
    primaryContainer = PestGreenDark,
    secondary = Color(0xFFFFD54F),
    tertiary = Color(0xFFBCAAA4),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    error = Color(0xFFEF5350),
)

@Composable
fun PestScoutTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp),
            headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
            titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
            titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
            bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal),
            bodyMedium = TextStyle(fontSize = 14.sp),
            labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
            labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
        ),
        content = content
    )
}
