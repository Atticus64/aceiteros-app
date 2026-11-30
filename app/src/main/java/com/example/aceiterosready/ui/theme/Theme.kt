package com.example.aceiterosready.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Tema oscuro: Catppuccin Mocha.
 */
private val MochaColorScheme = darkColorScheme(
    primary = mauve,
    onPrimary = crust,
    primaryContainer = surface1,
    onPrimaryContainer = text,
    inversePrimary = blue,
    secondary = lavender,
    onSecondary = crust,
    secondaryContainer = surface1,
    onSecondaryContainer = text,
    tertiary = pink,
    onTertiary = crust,
    tertiaryContainer = surface1,
    onTertiaryContainer = text,
    background = base,
    onBackground = text,
    surface = base,
    onSurface = text,
    surfaceVariant = surface1,
    onSurfaceVariant = subtext0,
    surfaceTint = mauve,
    inverseSurface = text,
    inverseOnSurface = base,
    error = red,
    onError = crust,
    errorContainer = maroon,
    onErrorContainer = crust,
    outline = overlay1,
    outlineVariant = surface2,
    scrim = crust,
    surfaceBright = surface1,
    surfaceDim = mantle,
    surfaceContainer = base,
    surfaceContainerHigh = surface0,
    surfaceContainerHighest = surface1,
    surfaceContainerLow = mantle,
    surfaceContainerLowest = crust,
)

/**
 * Tema claro: paleta de GitHub Primer.
 */
private val GitHubLightColorScheme = lightColorScheme(
    primary = githubAccent,
    onPrimary = githubCanvas,
    primaryContainer = githubAccentSubtle,
    onPrimaryContainer = githubAccent,
    inversePrimary = githubAccent,
    secondary = githubDone,
    onSecondary = githubCanvas,
    secondaryContainer = githubDoneSubtle,
    onSecondaryContainer = githubDone,
    tertiary = githubSuccess,
    onTertiary = githubCanvas,
    tertiaryContainer = githubSuccessSubtle,
    onTertiaryContainer = githubSuccess,
    background = githubCanvas,
    onBackground = githubFg,
    surface = githubCanvas,
    onSurface = githubFg,
    surfaceVariant = githubCanvasSubtle,
    onSurfaceVariant = githubFgMuted,
    surfaceTint = githubAccent,
    inverseSurface = githubFg,
    inverseOnSurface = githubCanvas,
    error = githubDanger,
    onError = githubCanvas,
    errorContainer = githubDangerSubtle,
    onErrorContainer = githubDanger,
    outline = githubBorder,
    outlineVariant = githubBorderMuted,
    scrim = githubFg,
    surfaceBright = githubCanvas,
    surfaceDim = githubSurfaceDim,
    surfaceContainer = githubCanvasSubtle,
    surfaceContainerHigh = githubSurfaceHigh,
    surfaceContainerHighest = githubSurfaceHighest,
    surfaceContainerLow = githubCanvasSubtle,
    surfaceContainerLowest = githubCanvas,
)

@Composable
fun AceiterosReadyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) MochaColorScheme else GitHubLightColorScheme,
        typography = Typography,
        content = content,
    )
}
