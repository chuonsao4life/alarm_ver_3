cat << 'INNER_EOF' > app/src/main/java/com/example/ui/theme/Color.kt
package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Sophisticated Dark Neumorphic Design Tokens (#E0E5EC base with #7485A9 ink & #5A698F accent)
val LightNeumorphicBackground = Color(0xFFE0E5EC)
val LightNeumorphicSurface = Color(0xFFE0E5EC)
val LightNeumorphicSurfaceContainer = Color(0xFFE0E5EC)
val LightNeumorphicSurfaceVariant = Color(0xFFD1D8E2)
val LightNeumorphicSurfaceContainerHigh = Color(0xFFE8EDF4)
val LightNeumorphicSurfaceContainerLow = Color(0xFFD8DFE8)

// Sophisticated Slate & Ink Palette
val LightPrimarySlate = Color(0xFF5A698F)       // Deep sophisticated slate accent / active
val LightPrimaryInk = Color(0xFF7485A9)         // Signature ink tone for text & hands
val LightSecondarySlate = Color(0xFF7485A9)     // Secondary ink tone
val LightPrimaryContainer = Color(0xFF5A698F)
val LightOnPrimaryContainer = Color(0xFFFFFFFF)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFD1D8E2)
val LightOnSecondary = Color(0xFF5A698F)
val LightOnSecondaryContainer = Color(0xFF5A698F)
val LightTextPrimary = Color(0xFF5A698F)
val LightTextSecondary = Color(0xFF7485A9)
val LightTextMuted = Color(0xFF9AA8C2)
val LightDividerColor = Color(0xFFCAD2DE)

// Neumorphic Shadow Colors for #E0E5EC
val LightShadowLight = Color(0xFFFFFFFF)
val LightShadowDark = Color(0xFFB8BEC7)
val LightShadowInsetDark = Color(0xFFB8BEC7)
val LightShadowInsetLight = Color(0xFFFFFFFF)

// Dark Mode Palette
val DarkBackground = Color(0xFF22272E) // Image is very dark gray #22272E
val DarkSurface = Color(0xFF2C323A)
val DarkSurfaceContainer = Color(0xFF2C323A)
val DarkSurfaceVariant = Color(0xFF373E47)
val DarkPrimary = Color(0xFF8BA6DF) // Light blue accent as seen in the image
val DarkTextPrimary = Color(0xFFE0E5EC)
val DarkTextSecondary = Color(0xFFA5B4CB)
val DarkTextMuted = Color(0xFF7485A9)
val DarkDivider = Color(0xFF3C4450)
val DarkShadowLight = Color(0x0CFFFFFF)
val DarkShadowDark = Color(0x990E1217)
val DarkShadowInsetDark = Color(0x990E1217)
val DarkShadowInsetLight = Color(0x0CFFFFFF)

val NeumorphicBackground: Color @Composable get() = if (isSystemInDarkTheme()) DarkBackground else LightNeumorphicBackground
val NeumorphicSurface: Color @Composable get() = if (isSystemInDarkTheme()) DarkSurface else LightNeumorphicSurface
val NeumorphicSurfaceContainer: Color @Composable get() = if (isSystemInDarkTheme()) DarkSurfaceContainer else LightNeumorphicSurfaceContainer
val NeumorphicSurfaceVariant: Color @Composable get() = if (isSystemInDarkTheme()) DarkSurfaceVariant else LightNeumorphicSurfaceVariant
val NeumorphicSurfaceContainerHigh: Color @Composable get() = if (isSystemInDarkTheme()) DarkSurface else LightNeumorphicSurfaceContainerHigh
val NeumorphicSurfaceContainerLow: Color @Composable get() = if (isSystemInDarkTheme()) DarkSurface else LightNeumorphicSurfaceContainerLow

val PrimarySlate: Color @Composable get() = if (isSystemInDarkTheme()) DarkPrimary else LightPrimarySlate
val PrimaryInk: Color @Composable get() = if (isSystemInDarkTheme()) DarkPrimary else LightPrimaryInk
val SecondarySlate: Color @Composable get() = if (isSystemInDarkTheme()) DarkPrimary else LightSecondarySlate
val PrimaryContainer: Color @Composable get() = if (isSystemInDarkTheme()) DarkSurfaceVariant else LightPrimaryContainer
val OnPrimaryContainer: Color @Composable get() = if (isSystemInDarkTheme()) DarkTextPrimary else LightOnPrimaryContainer
val OnPrimary: Color @Composable get() = if (isSystemInDarkTheme()) Color.Black else LightOnPrimary
val SecondaryContainer: Color @Composable get() = if (isSystemInDarkTheme()) DarkSurfaceVariant else LightSecondaryContainer
val OnSecondary: Color @Composable get() = if (isSystemInDarkTheme()) Color.Black else LightOnSecondary
val OnSecondaryContainer: Color @Composable get() = if (isSystemInDarkTheme()) DarkTextPrimary else LightOnSecondaryContainer

val TextPrimary: Color @Composable get() = if (isSystemInDarkTheme()) DarkTextPrimary else LightTextPrimary
val TextSecondary: Color @Composable get() = if (isSystemInDarkTheme()) DarkTextSecondary else LightTextSecondary
val TextMuted: Color @Composable get() = if (isSystemInDarkTheme()) DarkTextMuted else LightTextMuted
val DividerColor: Color @Composable get() = if (isSystemInDarkTheme()) DarkDivider else LightDividerColor

val ShadowLight: Color @Composable get() = if (isSystemInDarkTheme()) DarkShadowLight else LightShadowLight
val ShadowDark: Color @Composable get() = if (isSystemInDarkTheme()) DarkShadowDark else LightShadowDark
val ShadowInsetDark: Color @Composable get() = if (isSystemInDarkTheme()) DarkShadowInsetDark else LightShadowInsetDark
val ShadowInsetLight: Color @Composable get() = if (isSystemInDarkTheme()) DarkShadowInsetLight else LightShadowInsetLight
INNER_EOF
