package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HenzhiLightColorScheme = lightColorScheme(
    primary = FarmGreen,
    onPrimary = Color.White,
    primaryContainer = FarmLightGreen,
    onPrimaryContainer = FarmDarkGreen,
    secondary = RoosterOrange,
    onSecondary = Color.White,
    secondaryContainer = RoosterSoftOrange,
    onSecondaryContainer = RoosterDarkOrange,
    tertiary = LoadBlue,
    onTertiary = Color.White,
    tertiaryContainer = LoadSoftBlue,
    onTertiaryContainer = LoadBlue,
    background = CanvasBg,
    onBackground = Slate900,
    surface = SurfaceWhite,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = CardBorder,
    outlineVariant = CardBorder,
    error = ErrorRed,
    onError = Color.White
)

private val HenzhiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun HenzhiTheme(
    isTamil: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HenzhiLightColorScheme,
        typography = henzhiTypography(isTamil = isTamil),
        shapes = HenzhiShapes,
        content = content
    )
}
