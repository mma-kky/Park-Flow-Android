package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ParkFlowLightColorScheme = lightColorScheme(
    primary = PrimaryDarkBlue,
    onPrimary = SurfaceWhite,
    primaryContainer = LightBlueSurface,
    onPrimaryContainer = DeepNavy,
    secondary = PrimaryDarkBlue,
    onSecondary = SurfaceWhite,
    secondaryContainer = LightBlueSurface,
    onSecondaryContainer = PrimaryDarkBlue,
    tertiary = DeepNavy,
    onTertiary = SurfaceWhite,
    background = MainBackground,
    onBackground = PrimaryText,
    surface = SurfaceWhite,
    onSurface = PrimaryText,
    surfaceVariant = UnavailableGraySoft,
    onSurfaceVariant = SecondaryText,
    outline = BorderColor,
    outlineVariant = BorderColor,
    error = ErrorRed,
    onError = SurfaceWhite,
    errorContainer = ErrorRedSoft,
    onErrorContainer = ErrorRedDark
)

val ParkFlowShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ParkFlowTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ParkFlowLightColorScheme,
        typography = ParkFlowTypography,
        shapes = ParkFlowShapes,
        content = content
    )
}
