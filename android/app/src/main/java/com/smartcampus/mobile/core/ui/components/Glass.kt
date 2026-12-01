package com.smartcampus.mobile.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.OutlinedButton as M3OutlinedButton
import androidx.compose.material3.OutlinedTextField as M3OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

private val PillShape = RoundedCornerShape(percent = 50)
private val FieldShape = RoundedCornerShape(16.dp)
private val CardShape = RoundedCornerShape(24.dp)

/**
 * Atelier canvas: ivory (or onyx) paper with two very soft ambient light
 * pools — jade top-left, champagne bottom-right — like studio lighting.
 * Drawn once behind content; no blur, no overdraw-heavy effects.
 */
@Composable
fun WebBackground(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.5f
    val jade = colors.primary.copy(alpha = if (dark) 0.10f else 0.08f)
    val gold = colors.secondary.copy(alpha = if (dark) 0.08f else 0.10f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(jade, jade.copy(alpha = 0f)),
                        center = Offset(size.width * 0.05f, size.height * 0.02f),
                        radius = size.maxDimension * 0.55f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(gold, gold.copy(alpha = 0f)),
                        center = Offset(size.width * 1.0f, size.height * 0.92f),
                        radius = size.maxDimension * 0.5f,
                    ),
                )
            },
    ) {
        content()
    }
}

/**
 * Tailored card: paper surface, hairline seam, very low soft shadow.
 * Name kept for compatibility with every screen.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    thick: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = CardShape,
        color = if (thick) colors.surfaceContainer else colors.surface,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = if (thick) 3.dp else 1.dp,
        tonalElevation = 0.dp,
    ) {
        content()
    }
}

/** Subtle press-to-shrink feedback shared by buttons and tappable cards. */
@Composable
fun Modifier.pressScale(interaction: MutableInteractionSource, pressed: Float = 0.97f): Modifier {
    val isPressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressed else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "pressScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Primary pill — confident jade, 52dp touch height, tactile press. */
@Composable
fun WebButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    M3Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 52.dp)
            .pressScale(interaction),
        enabled = enabled,
        shape = PillShape,
        interactionSource = interaction,
        contentPadding = PaddingValues(horizontal = 26.dp, vertical = 14.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.onSurface.copy(alpha = 0.08f),
            disabledContentColor = colors.onSurface.copy(alpha = 0.38f),
        ),
        content = content,
    )
}

/** Secondary pill — hairline seam on paper, ink text. */
@Composable
fun WebOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    M3OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 52.dp)
            .pressScale(interaction),
        enabled = enabled,
        shape = PillShape,
        interactionSource = interaction,
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
        border = BorderStroke(
            1.dp,
            if (enabled) colors.outline else colors.outlineVariant,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface,
            disabledContainerColor = colors.surface.copy(alpha = 0.6f),
            disabledContentColor = colors.onSurface.copy(alpha = 0.38f),
        ),
        content = content,
    )
}

/** Soft-filled field: linen fill at rest, paper + jade seam on focus. */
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
    val colors = MaterialTheme.colorScheme
    val restFill = colors.surfaceVariant.copy(alpha = 0.55f)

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
        shape = FieldShape,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = restFill,
            disabledContainerColor = colors.surfaceVariant.copy(alpha = 0.3f),
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outlineVariant,
            disabledBorderColor = colors.outlineVariant,
            cursorColor = colors.primary,
            focusedLabelColor = colors.primary,
            unfocusedLabelColor = colors.onSurfaceVariant,
            focusedPlaceholderColor = colors.onSurfaceVariant.copy(alpha = 0.7f),
            unfocusedPlaceholderColor = colors.onSurfaceVariant.copy(alpha = 0.7f),
        ),
    )
}
