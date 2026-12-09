package cz.nebezpecnelatky.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CC2FF),
    onPrimary = Color(0xFF0A2547),
    primaryContainer = Color(0xFF1F3A5F),
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = Color(0xFFFFB066),
    onSecondary = Color(0xFF3A1D00),
    tertiary = Color(0xFFFF8A65),
    error = Color(0xFFFF6B5E),
    onError = Color(0xFF3B0A06),
    errorContainer = Color(0xFF5A1D18),
    onErrorContainer = Color(0xFFFFDAD5),
    background = Color(0xFF0F1722),
    onBackground = Color(0xFFE6EBF2),
    surface = Color(0xFF0F1722),
    onSurface = Color(0xFFE6EBF2),
    surfaceVariant = Color(0xFF1B2838),
    onSurfaceVariant = Color(0xFFB4C0D0),
    surfaceContainer = Color(0xFF16212F),
    surfaceContainerHigh = Color(0xFF1B2838),
    outline = Color(0xFF5B6B80),
    outlineVariant = Color(0xFF2E3D52)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F3A5F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E6FF),
    onPrimaryContainer = Color(0xFF0A2547),
    secondary = Color(0xFFC25A00),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFFB3261E),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD5),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF111A26),
    surface = Color(0xFFF4F6FA),
    onSurface = Color(0xFF111A26),
    surfaceVariant = Color(0xFFE3E9F1),
    onSurfaceVariant = Color(0xFF44546A),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEAEFF6),
    outline = Color(0xFF74839A),
    outlineVariant = Color(0xFFCBD4E0)
)

@Composable
fun HazardTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
