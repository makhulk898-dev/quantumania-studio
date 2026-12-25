package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val QuantumDarkColorScheme = darkColorScheme(
    primary = QuantumCyan,
    onPrimary = VoidBlack,
    primaryContainer = QuantumCyanSoft,
    onPrimaryContainer = QuantumCyan,
    secondary = QuantumAmber,
    onSecondary = VoidBlack,
    secondaryContainer = QuantumAmberSoft,
    onSecondaryContainer = QuantumAmber,
    tertiary = QuantumMagenta,
    onTertiary = TextPrimary,
    tertiaryContainer = QuantumMagentaSoft,
    onTertiaryContainer = QuantumMagenta,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = DeepSlate,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = DeepSlate,
    surfaceContainer = StudioSurface,
    surfaceContainerHigh = StudioCard,
    surfaceContainerHighest = StudioElevated,
    outline = StudioBorder,
    outlineVariant = StudioBorderStrong,
    error = QuantumMagenta,
    onError = TextPrimary,
)

private val QuantumShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun QuantumaniaTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = QuantumDarkColorScheme,
        typography = Typography,
        shapes = QuantumShapes,
        content = content,
    )
}
