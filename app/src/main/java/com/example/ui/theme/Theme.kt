package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BastionColorScheme = lightColorScheme(
    primary = BrassGold,
    onPrimary = InkEspresso,
    primaryContainer = ParchmentDark,
    onPrimaryContainer = InkEspresso,
    secondary = MossEmerald,
    onSecondary = PureWhite,
    secondaryContainer = ParchmentMid,
    onSecondaryContainer = InkEspresso,
    tertiary = ArcaneCobalt,
    onTertiary = PureWhite,
    background = ForestWoodDark,
    onBackground = ParchmentLight,
    surface = ParchmentLight,
    onSurface = InkEspresso,
    surfaceVariant = ParchmentMid,
    onSurfaceVariant = InkUmber,
    outline = BrassDark,
    error = CrimsonBanner,
    onError = PureWhite
)

private val BastionShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun BastionValeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BastionColorScheme,
        typography = BastionTypography,
        shapes = BastionShapes,
        content = content
    )
}
