package com.tuckpro.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkMode
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * TuckPro Light Color Scheme
 * Professional colors for the light theme
 */
private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = TextOnPrimary,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = Primary,
    secondary = Secondary,
    onSecondary = TextOnPrimary,
    secondaryContainer = SecondaryLight,
    onSecondaryContainer = Secondary,
    tertiary = Tertiary,
    onTertiary = TextOnPrimary,
    tertiaryContainer = TertiaryLight,
    onTertiaryContainer = Tertiary,
    error = Error,
    onError = TextOnPrimary,
    errorContainer = ErrorContainer,
    onErrorContainer = Error_Light,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = Gray,
    outlineVariant = LightGray,
    scrim = Overlay
)

/**
 * TuckPro Dark Color Scheme
 * Professional colors for the dark theme
 */
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryLight,
    onPrimary = PrimaryDark,
    primaryContainer = Primary,
    onPrimaryContainer = PrimaryLight,
    secondary = SecondaryLight,
    onSecondary = SecondaryDark,
    secondaryContainer = Secondary,
    onSecondaryContainer = SecondaryLight,
    tertiary = TertiaryLight,
    onTertiary = TertiaryDark,
    tertiaryContainer = Tertiary,
    onTertiaryContainer = TertiaryLight,
    error = Error_Light,
    onError = Error,
    errorContainer = Error,
    onErrorContainer = Error_Light,
    background = DarkGray,
    onBackground = White,
    surface = Color(0xFF1F1F1F),
    onSurface = White,
    surfaceVariant = Color(0xFF2F2F2F),
    onSurfaceVariant = LightGray,
    outline = Gray,
    outlineVariant = Color(0xFF424242),
    scrim = Overlay
)

/**
 * TuckPro Theme Composable
 * Applies the professional TuckPro theme to the entire application
 *
 * @param darkTheme Whether to use dark theme (defaults to system setting)
 * @param dynamicColor Whether to use dynamic colors (Android 12+ Material You)
 * @param content The composable content to apply the theme to
 */
@Composable
fun TuckProTheme(
    darkTheme: Boolean = isSystemInDarkMode(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TuckProTypography,
        content = content
    )
}
