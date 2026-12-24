package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampingLightWoodScheme = lightColorScheme(
    primary = BoxSkyBlue,
    onPrimary = InkCharcoal,
    primaryContainer = GearFogataBorder,
    onPrimaryContainer = CreamCard,
    secondary = GearCarpaBorder,
    onSecondary = CreamCard,
    secondaryContainer = WoodTrayBg,
    onSecondaryContainer = InkCharcoal,
    tertiary = AmberEmber,
    onTertiary = InkCharcoal,
    background = WoodMid,
    onBackground = InkCharcoal,
    surface = WoodTrayBg,
    onSurface = InkCharcoal,
    surfaceVariant = CreamWarm,
    onSurfaceVariant = WoodInkSoft,
    outline = WoodTrayBorder,
    error = DangerRed,
    onError = CreamCard,
)

val CampingShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CampingTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CampingLightWoodScheme,
        typography = CampingTypography,
        shapes = CampingShapes,
        content = content,
    )
}
