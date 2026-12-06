package com.smartcampus.mobile.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Ivory paper, espresso ink, jade signature, champagne trims. */
private val LightColors = lightColorScheme(
    primary = Jade,
    onPrimary = AtelierPaper,
    primaryContainer = JadeMist,
    onPrimaryContainer = JadeDeep,
    inversePrimary = JadeGlow,
    secondary = Champagne,
    onSecondary = Color.White,
    secondaryContainer = ChampagneSoft,
    onSecondaryContainer = ChampagneInk,
    tertiary = Aubergine,
    onTertiary = Color.White,
    tertiaryContainer = AubergineSoft,
    onTertiaryContainer = Color(0xFF3D1A35),
    background = AtelierIvory,
    onBackground = AtelierEspresso,
    surface = AtelierPaper,
    onSurface = AtelierEspresso,
    surfaceVariant = AtelierLinen,
    onSurfaceVariant = AtelierStone,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = AtelierPaper,
    surfaceContainer = Color(0xFFF8F4ED),
    surfaceContainerHigh = AtelierLinen,
    surfaceContainerHighest = Color(0xFFE8E0D2),
    surfaceTint = Color.Transparent,
    error = Terracotta,
    onError = Color.White,
    errorContainer = TerracottaSoft,
    onErrorContainer = Color(0xFF5E1A0E),
    outline = AtelierSeam,
    outlineVariant = AtelierHairline,
    scrim = Color(0x991C1915),
    inverseSurface = AtelierInk,
    inverseOnSurface = AtelierIvory,
)

/** Onyx velvet with jade glow and champagne light. */
private val DarkColors = darkColorScheme(
    primary = JadeGlow,
    onPrimary = Color(0xFF00201C),
    primaryContainer = Color(0xFF12443F),
    onPrimaryContainer = Color(0xFFBFF1E6),
    inversePrimary = Jade,
    secondary = ChampagneLight,
    onSecondary = Color(0xFF2E2208),
    secondaryContainer = Color(0xFF3A2E15),
    onSecondaryContainer = ChampagneLight,
    tertiary = AubergineLight,
    onTertiary = Color(0xFF3D1A35),
    tertiaryContainer = Color(0xFF4A2742),
    onTertiaryContainer = Color(0xFFF6D8EC),
    background = Onyx,
    onBackground = OnyxText,
    surface = OnyxSurface,
    onSurface = OnyxText,
    surfaceVariant = OnyxRaised,
    onSurfaceVariant = OnyxMuted,
    surfaceContainerLowest = Color(0xFF0B0B0D),
    surfaceContainerLow = OnyxSurface,
    surfaceContainer = Color(0xFF1C1C20),
    surfaceContainerHigh = OnyxRaised,
    surfaceContainerHighest = Color(0xFF2A2A2F),
    surfaceTint = Color.Transparent,
    error = Color(0xFFF2A28F),
    onError = Color(0xFF4A1206),
    errorContainer = Color(0xFF4A1E15),
    onErrorContainer = Color(0xFFFFDAD1),
    outline = OnyxSeam,
    outlineVariant = OnyxHairline,
    scrim = Color(0xB3000000),
    inverseSurface = OnyxText,
    inverseOnSurface = Onyx,
)

/** Soft, tailored radii — generous on large surfaces, crisp on chips. */
private val AtelierShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SmartCampusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        shapes = AtelierShapes,
        content = content
    )
}
