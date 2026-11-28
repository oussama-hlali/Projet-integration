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

private val LightColors = lightColorScheme(
    primary = WebAccent,
    onPrimary = Color.White,
    primaryContainer = WebAccentFill,
    onPrimaryContainer = WebTextStrong,
    secondary = WebAccentText,
    onSecondary = Color.White,
    tertiary = WebInfo,
    onTertiary = Color.White,
    background = WebBg,
    onBackground = WebText,
    surface = WebSurface,
    onSurface = WebText,
    surfaceVariant = WebSurfaceMuted,
    onSurfaceVariant = WebTextMuted,
    surfaceTint = WebAccent,
    error = WebDanger,
    onError = Color.White,
    errorContainer = WebDangerSoft,
    onErrorContainer = WebDanger,
    outline = WebBorderStrong,
    outlineVariant = WebBorder,
    scrim = WebOverlay,
    inverseSurface = WebText,
    inverseOnSurface = WebSurface,
)

private val DarkColors = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkCanvas,
    primaryContainer = WebAccent,
    onPrimaryContainer = Color.White,
    secondary = DarkAccent,
    onSecondary = DarkCanvas,
    tertiary = Color(0xFFA9CDFC),
    onTertiary = DarkCanvas,
    background = DarkCanvas,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceMuted,
    onSurfaceVariant = DarkTextMuted,
    surfaceTint = DarkAccent,
    error = Color(0xFFF6A59C),
    onError = DarkCanvas,
    errorContainer = Color(0x1FF6A59C),
    onErrorContainer = Color(0xFFF6A59C),
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    scrim = Color(0xA604060A),
    inverseSurface = DarkText,
    inverseOnSurface = DarkCanvas,
)

/** Rayons alignés sur --radius-xs / sm / md / lg / xl du web. */
private val WebShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(26.dp),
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
        shapes = WebShapes,
        content = content
    )
}
