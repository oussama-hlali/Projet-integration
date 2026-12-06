package com.smartcampus.mobile.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.theme.ChampagneLight
import com.smartcampus.mobile.core.ui.theme.EditorialSerif
import com.smartcampus.mobile.core.ui.theme.HeroJade
import com.smartcampus.mobile.core.ui.theme.HeroNight
import com.smartcampus.mobile.core.ui.theme.HeroTeal
import com.smartcampus.mobile.core.util.AppStrings

private val HeroText = Color(0xFFF7F2E8)
private val HeroTextMuted = Color(0xCCF7F2E8)

/**
 * "Evening couture" hero: night → jade gradient, fine pinstripes and
 * champagne concentric arcs like an atelier seal. Serif masthead title.
 * Identical look in light & dark mode — it's the brand's signature piece.
 */
@Composable
fun PremiumHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 176.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(HeroNight, HeroJade, HeroTeal),
                    start = Offset(0f, Float.POSITIVE_INFINITY),
                    end = Offset(Float.POSITIVE_INFINITY, 0f),
                ),
            ),
    ) {
        HeroOrnament(Modifier.matchParentSize())

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (eyebrow != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(width = 22.dp, height = 1.5.dp)
                                .background(ChampagneLight),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = eyebrow.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneLight,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = HeroText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HeroTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(12.dp))
                trailing()
            }
        }
    }
}

/** Pinstripes + champagne arcs. Pure vector drawing, cheap to render. */
@Composable
fun HeroOrnament(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        // Diagonal pinstripes, like suiting fabric.
        val step = 14.dp.toPx()
        val stripe = Color.White.copy(alpha = 0.035f)
        var x = -size.height
        while (x < size.width) {
            drawLine(
                color = stripe,
                start = Offset(x, size.height),
                end = Offset(x + size.height, 0f),
                strokeWidth = 1f,
            )
            x += step
        }
        // Concentric champagne arcs anchored top-right.
        val center = Offset(size.width * 0.96f, size.height * 0.08f)
        val base = size.minDimension * 0.32f
        for (i in 0 until 4) {
            drawCircle(
                color = ChampagneLight.copy(alpha = 0.22f - i * 0.045f),
                radius = base + i * 18.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
        // Soft glow bottom-left.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x3326D0B8), Color.Transparent),
                center = Offset(0f, size.height),
                radius = size.minDimension * 0.9f,
            ),
            radius = size.minDimension * 0.9f,
            center = Offset(0f, size.height),
        )
    }
}

private enum class BadgeTone { Neutral, Positive, Pending, Danger, Info }

private val positiveWords = listOf(
    "CONFIRM", "APPROV", "ACCEPT", "AVAILABLE", "DISPONIBLE", "READY", "PRÊT", "PRET",
    "DONE", "DELIVER", "LIVR", "FOUND", "RETROUV", "COMPLET", "TERMIN", "ACTIVE", "OPEN", "LIBRE",
)
private val pendingWords = listOf(
    "PENDING", "ATTENTE", "PREPAR", "PRÉPAR", "PROGRESS", "COURS", "WAIT", "PROCESS",
)
private val dangerWords = listOf(
    "CANCEL", "ANNUL", "REJECT", "REFUS", "LOST", "PERDU", "CLOSED", "FERM", "OCCUP",
    "UNAVAILABLE", "INDISPONIBLE", "EXPIRED", "EXPIR", "FAIL", "ÉCHEC",
)

private fun toneFor(text: String): BadgeTone {
    val t = text.uppercase()
    return when {
        dangerWords.any { t.contains(it) } -> BadgeTone.Danger
        positiveWords.any { t.contains(it) } -> BadgeTone.Positive
        pendingWords.any { t.contains(it) } -> BadgeTone.Pending
        else -> BadgeTone.Neutral
    }
}

/**
 * Accent colour for a status string (same rules as [PremiumBadge]):
 * confirmed → jade, pending → champagne, cancelled → terracotta.
 */
@Composable
fun statusAccent(text: String, fallback: Color = MaterialTheme.colorScheme.primary): Color {
    val colors = MaterialTheme.colorScheme
    return when (toneFor(text)) {
        BadgeTone.Positive -> colors.primary
        BadgeTone.Pending -> colors.secondary
        BadgeTone.Danger -> colors.error
        BadgeTone.Info -> colors.tertiary
        BadgeTone.Neutral -> fallback
    }
}

/**
 * Status / price / category chip. Statuses are colour-coded automatically
 * (confirmed = jade, pending = champagne, cancelled = terracotta) so users
 * can scan lists at a glance.
 */
@Composable
fun PremiumBadge(
    text: String,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val tone = if (danger) BadgeTone.Danger else toneFor(text)
    val (container, content) = when (tone) {
        BadgeTone.Positive -> colors.primaryContainer to colors.onPrimaryContainer
        BadgeTone.Pending -> colors.secondaryContainer to colors.onSecondaryContainer
        BadgeTone.Danger -> colors.errorContainer to colors.onErrorContainer
        BadgeTone.Info -> colors.tertiaryContainer to colors.onTertiaryContainer
        BadgeTone.Neutral -> colors.surfaceVariant to colors.onSurface.copy(alpha = 0.78f)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(container)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (tone != BadgeTone.Neutral) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(content),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Round tinted medallion holding an icon — used by dialogs and states. */
@Composable
fun IconMedallion(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Int = 56,
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size((size * 0.46f).dp),
        )
    }
}

/** Confirmation dialog, with a terracotta "destructive" variant. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = AppStrings.get(R.string.confirm),
    dismissLabel: String = AppStrings.get(R.string.cancel),
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(30.dp),
        containerColor = colors.surface,
        tonalElevation = 0.dp,
        icon = {
            IconMedallion(
                icon = if (destructive) Icons.Default.Warning else Icons.Default.Info,
                tint = if (destructive) colors.error else colors.primary,
            )
        },
        title = { Text(text = title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        },
        confirmButton = {
            if (destructive) {
                androidx.compose.material3.Button(
                    onClick = onConfirm,
                    shape = RoundedCornerShape(percent = 50),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError,
                    ),
                ) { Text(confirmLabel) }
            } else {
                WebButton(onClick = onConfirm) { Text(confirmLabel) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel, color = colors.onSurfaceVariant)
            }
        },
    )
}

/** Success / info dialog (order confirmed, test notification…). */
@Composable
fun InfoDialog(
    title: String,
    message: String,
    confirmLabel: String = AppStrings.get(R.string.ok),
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(30.dp),
        containerColor = colors.surface,
        tonalElevation = 0.dp,
        icon = { IconMedallion(icon = Icons.Default.CheckCircle, tint = colors.primary) },
        title = { Text(text = title, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        },
        confirmButton = { WebButton(onClick = onDismiss) { Text(confirmLabel) } },
    )
}

/** Editorial section heading: serif title over a short champagne rule. */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Text(
                text = text,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = EditorialSerif,
                    fontSize = 21.sp,
                    lineHeight = 26.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .size(width = 28.dp, height = 2.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.secondary),
            )
        }
        action?.invoke()
    }
}

/** Kept for compatibility. */
@Composable
fun AccentGlow(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
    )
}
