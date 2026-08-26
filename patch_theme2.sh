cat << 'INNER_EOF' > app/src/main/java/com/example/ui/theme/Theme.kt
package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun ClockAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = DarkPrimary,
            onPrimary = Color.Black,
            primaryContainer = DarkSurfaceVariant,
            onPrimaryContainer = DarkTextPrimary,
            secondary = DarkSurfaceVariant,
            onSecondary = Color.Black,
            secondaryContainer = DarkSurfaceVariant,
            onSecondaryContainer = DarkTextPrimary,
            background = DarkBackground,
            onBackground = DarkTextPrimary,
            surface = DarkSurface,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextSecondary,
            outline = DarkDivider,
            outlineVariant = DarkDivider
        )
    } else {
        lightColorScheme(
            primary = LightPrimarySlate,
            onPrimary = LightOnPrimary,
            primaryContainer = LightPrimaryContainer,
            onPrimaryContainer = LightOnPrimaryContainer,
            secondary = LightSecondarySlate,
            onSecondary = LightOnSecondary,
            secondaryContainer = LightSecondaryContainer,
            onSecondaryContainer = LightOnSecondaryContainer,
            background = LightNeumorphicBackground,
            onBackground = LightPrimarySlate,
            surface = LightNeumorphicSurface,
            onSurface = LightPrimarySlate,
            surfaceVariant = LightNeumorphicSurfaceVariant,
            onSurfaceVariant = LightTextSecondary,
            outline = LightDividerColor,
            outlineVariant = LightDividerColor
        )
    }

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
INNER_EOF
