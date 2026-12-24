package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Gold500,
    onPrimary = Emerald950,
    primaryContainer = Emerald800,
    onPrimaryContainer = Gold300,
    secondary = Emerald500,
    onSecondary = Color.White,
    secondaryContainer = Emerald850,
    onSecondaryContainer = Emerald100,
    tertiary = Gold400,
    onTertiary = Emerald950,
    tertiaryContainer = Color(0xFF332A10),
    onTertiaryContainer = Gold300,
    background = Emerald950,
    onBackground = Color(0xFFF3EFE6),
    surface = Emerald900,
    onSurface = Color(0xFFF3EFE6),
    surfaceVariant = Emerald850,
    onSurfaceVariant = Emerald200,
    surfaceContainerLowest = Emerald950,
    surfaceContainerLow = Color(0xFF061B15),
    surfaceContainer = Emerald900,
    surfaceContainerHigh = Emerald850,
    surfaceContainerHighest = Color(0xFF10372C),
    outline = Color(0xFF285346),
    outlineVariant = Color(0xFF17382F),
    error = ErrorRedDark,
    onError = Color(0xFF3A0B08),
    errorContainer = SoftErrorContainerDark,
    onErrorContainer = ErrorRedDark
)

private val LightColorScheme = lightColorScheme(
    primary = Emerald800,
    onPrimary = Color.White,
    primaryContainer = Emerald50,
    onPrimaryContainer = Emerald900,
    secondary = Gold600,
    onSecondary = Color.White,
    secondaryContainer = Gold100,
    onSecondaryContainer = Gold700,
    tertiary = Gold500,
    onTertiary = Emerald950,
    tertiaryContainer = Gold100,
    onTertiaryContainer = Color(0xFF5D460B),
    background = IvoryBackground,
    onBackground = InkPrimary,
    surface = IvorySurface,
    onSurface = InkPrimary,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCF9F3),
    surfaceContainer = IvorySurface,
    surfaceContainerHigh = IvorySurfaceVariant,
    surfaceContainerHighest = Color(0xFFE6DFD2),
    outline = IvoryOutline,
    outlineVariant = Color(0xFFE8E2D5),
    error = ErrorRedLight,
    onError = Color.White,
    errorContainer = SoftErrorContainerLight,
    onErrorContainer = ErrorRedLight
)

val RafeeqShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class AppThemeMode(val labelAr: String) {
    EMERALD_DARK("زمردي داكن"),
    LIGHT("فاتح هادئ"),
    SYSTEM("تلقائي")
}

@Composable
fun RafeeqTheme(
    themeMode: AppThemeMode = AppThemeMode.EMERALD_DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.EMERALD_DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme

    // Force authentic RTL direction everywhere across the entire app.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = RafeeqShapes,
            content = content
        )
    }
}
