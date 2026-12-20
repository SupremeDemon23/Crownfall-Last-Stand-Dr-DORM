package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DoomComicColorScheme = darkColorScheme(
    primary = ActionGold,
    onPrimary = InkBlack,
    primaryContainer = ActionGoldDark,
    onPrimaryContainer = InkWhite,
    secondary = DoomEmerald,
    onSecondary = InkBlack,
    secondaryContainer = DoomCloak,
    onSecondaryContainer = InkWhite,
    tertiary = ActionCrimson,
    onTertiary = InkWhite,
    background = InkVoid,
    onBackground = InkWhite,
    surface = PanelDark,
    onSurface = InkWhite,
    surfaceVariant = PanelElevated,
    onSurfaceVariant = InkMuted,
    outline = InkBlack,
    outlineVariant = PanelElevated,
    error = HpRed,
    onError = InkWhite
)

private val ComicShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun DoomShowdownTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DoomComicColorScheme,
        typography = ComicTypography,
        shapes = ComicShapes,
        content = content
    )
}
