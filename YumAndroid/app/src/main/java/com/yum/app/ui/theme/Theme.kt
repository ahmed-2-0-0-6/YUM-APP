package com.yum.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// §4: global --radius: 0.25rem (4dp). Nothing looks like a pill.
val YumShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(4.dp),
)

private val YumColorScheme = lightColorScheme(
    primary = YumPrimary,
    onPrimary = YumPrimaryForeground,
    secondary = YumSecondary,
    onSecondary = YumForeground,
    background = YumBackground,
    onBackground = YumForeground,
    surface = YumBackground,
    onSurface = YumForeground,
    surfaceVariant = YumMuted,
    onSurfaceVariant = YumMutedForeground,
    error = YumDestructive,
    onError = YumAccentForeground,
    outline = YumBorder,
)

@Composable
fun YumTheme(content: @Composable () -> Unit) {
    // Dark mode intentionally disabled — YUM is light-only by design (anti-pattern §9).
    MaterialTheme(
        colorScheme = YumColorScheme,
        typography = YumTypography,
        shapes = YumShapes,
        content = content,
    )
}
