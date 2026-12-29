package com.voidfullstack.thairadio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = JadePrimary,
    onPrimary = CrispWhite,
    primaryContainer = MintContainer,
    onPrimaryContainer = DeepBroadcastTeal,
    secondary = DeepBroadcastTeal,
    onSecondary = CrispWhite,
    secondaryContainer = ActiveCardMint,
    onSecondaryContainer = SlateTealInk,
    tertiary = OnAirCoral,
    onTertiary = CrispWhite,
    tertiaryContainer = OnAirCoralContainer,
    onTertiaryContainer = DeepBroadcastTeal,
    background = PorcelainMist,
    onBackground = SlateTealInk,
    surface = CrispWhite,
    onSurface = SlateTealInk,
    surfaceVariant = ActiveCardMint,
    onSurfaceVariant = MutedSlate,
    outline = MistBorder,
    outlineVariant = MistBorder,
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousMint,
    onPrimary = MidnightTeal,
    primaryContainer = JadePrimaryDark,
    onPrimaryContainer = MintContainer,
    secondary = SoftSeafoam,
    onSecondary = MidnightTeal,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkOnAirCoral,
    onTertiary = MidnightTeal,
    tertiaryContainer = DeepBroadcastTeal,
    onTertiaryContainer = DarkTextPrimary,
    background = MidnightTeal,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
)

val ThaiRadioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun ThaiRadioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ThaiRadioTypography,
        shapes = ThaiRadioShapes,
        content = content,
    )
}
