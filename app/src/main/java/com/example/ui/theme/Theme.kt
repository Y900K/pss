package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorErrorInkLight = androidx.compose.ui.graphics.Color(0xFF7F1D1D)

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimaryLight,
    onPrimary = IndigoOnPrimaryLight,
    primaryContainer = IndigoContainerLight,
    onPrimaryContainer = IndigoOnContainerLight,
    secondary = TealSecondaryLight,
    onSecondary = SurfaceWhite,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = TealOnContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = SurfaceWhite,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = AmberOnContainerLight,
    error = CrimsonErrorLight,
    onError = SurfaceWhite,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = ColorErrorInkLight,
    background = SlateCanvasLight,
    onBackground = InkPrimaryLight,
    surface = SurfaceWhite,
    onSurface = InkPrimaryLight,
    surfaceVariant = SurfaceTonalLight,
    onSurfaceVariant = InkSecondaryLight,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = SlateCanvasLight,
    surfaceContainer = SurfaceTonalLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = IndigoPrimaryDark,
    onPrimary = IndigoOnPrimaryDark,
    primaryContainer = IndigoContainerDark,
    onPrimaryContainer = IndigoOnContainerDark,
    secondary = TealSecondaryDark,
    onSecondary = ObsidianCanvasDark,
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = TealOnContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = ObsidianCanvasDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = AmberOnContainerDark,
    error = CrimsonErrorDark,
    onError = ObsidianCanvasDark,
    errorContainer = CrimsonContainerDark,
    onErrorContainer = InkPrimaryDark,
    background = ObsidianCanvasDark,
    onBackground = InkPrimaryDark,
    surface = SlateCardDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = SlateTonalDark,
    onSurfaceVariant = InkSecondaryDark,
    surfaceContainerLowest = ObsidianCanvasDark,
    surfaceContainerLow = SlateCardDark,
    surfaceContainer = SlateTonalDark,
    surfaceContainerHigh = SlateContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

val PsuPulseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PsuPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PsuPulseShapes,
        content = content
    )
}
