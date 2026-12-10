package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val RobloxMeColorScheme = darkColorScheme(
    primary = MeElectricBlue,
    onPrimary = Color.White,
    primaryContainer = MeRoyalBlue,
    onPrimaryContainer = Color.White,
    secondary = OnlineGreen,
    onSecondary = Color(0xFF052E16),
    secondaryContainer = ElevatedCard,
    onSecondaryContainer = TextPrimary,
    tertiary = MeGold,
    onTertiary = Color.Black,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    outline = CardOutline,
    error = AlertRed,
    onError = Color.White,
)

private val RobloxMeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun RobloxMeTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RobloxMeColorScheme,
        typography = AppTypography,
        shapes = RobloxMeShapes,
        content = content,
    )
}
