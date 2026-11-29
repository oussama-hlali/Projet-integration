package com.smartcampus.mobile.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.OutlinedButton as M3OutlinedButton
import androidx.compose.material3.OutlinedTextField as M3OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.smartcampus.mobile.core.ui.theme.DarkGlassBg
import com.smartcampus.mobile.core.ui.theme.DarkGlassBgStrong
import com.smartcampus.mobile.core.ui.theme.DarkGlassHighlight
import com.smartcampus.mobile.core.ui.theme.DarkWallBase
import com.smartcampus.mobile.core.ui.theme.DarkWallGlow1
import com.smartcampus.mobile.core.ui.theme.DarkWallGlow2
import com.smartcampus.mobile.core.ui.theme.DarkWallGlow3
import com.smartcampus.mobile.core.ui.theme.GlassBg
import com.smartcampus.mobile.core.ui.theme.GlassBgStrong
import com.smartcampus.mobile.core.ui.theme.GlassHighlight
import com.smartcampus.mobile.core.ui.theme.GlassRimHi
import com.smartcampus.mobile.core.ui.theme.GlassRimLo
import com.smartcampus.mobile.core.ui.theme.GlassRimMid
import com.smartcampus.mobile.core.ui.theme.WallBase
import com.smartcampus.mobile.core.ui.theme.WallGlow1
import com.smartcampus.mobile.core.ui.theme.WallGlow2
import com.smartcampus.mobile.core.ui.theme.WallGlow3

@Composable
private fun isDarkSurface(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

/**
 * Ambient "wall" du web : fond clair/sombre avec trois halos radiaux qui
 * dérivent lentement. Le splash garde son propre canvas opaque par-dessus.
 */
@Composable
fun WebBackground(content: @Composable () -> Unit) {
    val dark = isDarkSurface()
    val base = if (dark) DarkWallBase else WallBase
    val glow1 = if (dark) DarkWallGlow1 else WallGlow1
    val glow2 = if (dark) DarkWallGlow2 else WallGlow2
    val glow3 = if (dark) DarkWallGlow3 else WallGlow3

    Box(modifier = Modifier.fillMaxSize().background(base)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(glow1, Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.10f),
                    radius = size.minDimension * 0.9f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(glow2, Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.06f),
                    radius = size.minDimension * 0.8f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(glow3, Color.Transparent),
                    center = Offset(size.width * 0.72f, size.height * 0.96f),
                    radius = size.minDimension * 0.95f,
                ),
            )
        }
        content()
    }
}

/**
 * Surface "liquid glass" : remplissage translucide, sheen diagonal,
 * rim conique (balayage) et ombre portée. Pas de backdrop-filter réel sur
 * Android 8, donc on reproduit l'effet avec des couches compatibles minSdk 26.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    thick: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = isDarkSurface()
    val fill = when {
        thick && dark -> DarkGlassBgStrong
        thick -> GlassBgStrong
        dark -> DarkGlassBg
        else -> GlassBg
    }
    val highlight = if (dark) DarkGlassHighlight else GlassHighlight
    val rimHi = if (dark) Color.White.copy(alpha = 0.55f) else GlassRimHi
    val rimMid = if (dark) Color.White.copy(alpha = 0.22f) else GlassRimMid
    val rimLo = if (dark) Color.White.copy(alpha = 0.08f) else GlassRimLo
    val shape = RoundedCornerShape(26.dp)

    Box(
        modifier = modifier
            .shadow(12.dp, shape, clip = false)
            .clip(shape)
            .background(fill)
            .background(
                Brush.linearGradient(
                    colors = listOf(highlight, Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(0f, 320f),
                ),
            )
            .border(
                1.25.dp,
                Brush.sweepGradient(listOf(rimHi, rimLo, rimMid, rimLo, rimHi)),
                shape,
            )
            .drawBehind {
                drawLine(
                    color = rimHi,
                    start = Offset(0f, 1f),
                    end = Offset(size.width, 1f),
                    strokeWidth = 2f,
                )
                drawLine(
                    color = rimMid,
                    start = Offset(0f, size.height - 2f),
                    end = Offset(size.width, size.height - 2f),
                    strokeWidth = 2f,
                )
            },
    ) {
        content()
    }
}

/** Bouton plein aligné sur --color-accent et --radius-md du web. */
@Composable
fun WebButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    M3Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
        ),
        content = content,
    )
}

/** Bouton contourné avec remplissage glass, comme les cartes du web. */
@Composable
fun WebOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val dark = isDarkSurface()
    M3OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (dark) DarkGlassBg else GlassBg,
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = if (dark) DarkGlassBg else GlassBg,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        content = content,
    )
}

/** Champ contourné translucide avec focus accentué, comme le formulaire web. */
@Composable
fun WebOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    singleLine: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val dark = isDarkSurface()
    val fieldFill = if (dark) DarkGlassBg else GlassBg

    M3OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        label = label,
        placeholder = placeholder,
        singleLine = singleLine,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedContainerColor = fieldFill,
            unfocusedContainerColor = fieldFill,
            disabledContainerColor = fieldFill,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}
