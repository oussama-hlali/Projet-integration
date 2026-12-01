package com.smartcampus.mobile.feature.home

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.HomeTopBar
import com.smartcampus.mobile.core.ui.components.IconMedallion
import com.smartcampus.mobile.core.ui.components.PremiumHeader
import com.smartcampus.mobile.core.ui.components.SectionTitle
import com.smartcampus.mobile.core.ui.components.pressScale
import com.smartcampus.mobile.core.ui.theme.ChampagneLight
import com.smartcampus.mobile.core.ui.theme.HeroNight
import com.smartcampus.mobile.core.util.AppStrings
import com.smartcampus.mobile.feature.camera.CameraCaptureActivity
import com.smartcampus.mobile.feature.camera.CameraIntents
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val cameraSource = stringResource(R.string.uimain_home)

    // Intent implicite interne : la caméra s'ouvre dans notre propre Activity.
    val inAppCamera = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.getStringExtra(CameraCaptureActivity.EXTRA_PHOTO_URI)
            val requestId = result.data?.getStringExtra(CameraCaptureActivity.EXTRA_REQUEST_ID)
            if (uri != null) {
                Toast.makeText(
                    context,
                    AppStrings.get(R.string.home_photo_saved, requestId.orEmpty()),
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }
    val openCamera = { inAppCamera.launch(CameraIntents.implicit(cameraSource, "home-camera")) }

    val displayName = remember(state.email) { displayNameFrom(state.email) }
    val today = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.getDefault()))
    }
    val tones = rememberTileTones()

    Column(modifier = Modifier.fillMaxSize()) {
        HomeTopBar(
            onHome = viewModel::openHome,
            onReservations = viewModel::openReservations,
            onOrders = viewModel::openOrders,
            onProfile = viewModel::openProfile,
            onNotifications = viewModel::openNotifications,
            onLogout = viewModel::logout,
            displayName = displayName,
            overline = today,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Reveal(order = 0) {
                PremiumHeader(
                    eyebrow = if (state.role.equals("ADMINISTRATOR", ignoreCase = true)) {
                        stringResource(R.string.home_admin_area)
                    } else {
                        stringResource(R.string.home_student_area)
                    },
                    title = stringResource(R.string.atelier_hero_title),
                    subtitle = if (state.loading) {
                        stringResource(R.string.uimain_loading_profile)
                    } else {
                        state.email.ifBlank { stringResource(R.string.home_welcome) }
                    },
                    trailing = { HeroCameraButton(onClick = openCamera) },
                )
            }

            if (state.error != null) {
                ErrorBanner(state.error.orEmpty())
            }

            Reveal(order = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SectionHeader(
                        title = stringResource(R.string.atelier_explore),
                        hint = stringResource(R.string.atelier_explore_hint),
                    )

                    // Bento row 1 — one tall feature tile + two stacked tiles.
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AtelierTile(
                            modifier = Modifier.weight(1.05f),
                            height = 228.dp,
                            icon = Icons.Outlined.MeetingRoom,
                            title = stringResource(R.string.home_rooms_title),
                            subtitle = stringResource(R.string.home_rooms_subtitle),
                            tone = tones.jade,
                            featured = true,
                            onClick = viewModel::openRooms,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AtelierTile(
                                height = 108.dp,
                                icon = Icons.Outlined.Event,
                                title = stringResource(R.string.home_events_title),
                                subtitle = stringResource(R.string.home_events_subtitle),
                                tone = tones.aubergine,
                                compact = true,
                                onClick = viewModel::openEvents,
                            )
                            AtelierTile(
                                height = 108.dp,
                                icon = Icons.Outlined.Campaign,
                                title = stringResource(R.string.home_announcements_title),
                                subtitle = stringResource(R.string.home_announcements_subtitle),
                                tone = tones.champagne,
                                compact = true,
                                onClick = viewModel::openAnnouncements,
                            )
                        }
                    }

                    // Bento row 2 — wide cafeteria banner.
                    WideTile(
                        icon = Icons.Outlined.Restaurant,
                        title = stringResource(R.string.home_cafeteria_title),
                        subtitle = stringResource(R.string.home_cafeteria_subtitle),
                        tone = tones.terracotta,
                        onClick = viewModel::openCafeteria,
                    )

                    // Bento row 3 — two compact tiles.
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AtelierTile(
                            modifier = Modifier.weight(1f),
                            height = 132.dp,
                            icon = Icons.Outlined.TravelExplore,
                            title = stringResource(R.string.home_lostfound_title),
                            subtitle = stringResource(R.string.home_lostfound_subtitle),
                            tone = tones.sage,
                            onClick = viewModel::openLostFound,
                        )
                        AtelierTile(
                            modifier = Modifier.weight(1f),
                            height = 132.dp,
                            icon = Icons.Outlined.Person,
                            title = stringResource(R.string.home_profile_title),
                            subtitle = stringResource(R.string.home_profile_subtitle),
                            tone = tones.ink,
                            onClick = viewModel::openProfile,
                        )
                    }
                }
            }

            Reveal(order = 2) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle(stringResource(R.string.atelier_my_space))
                    Spacer(Modifier.height(2.dp))
                    ShortcutRow(
                        icon = Icons.Outlined.EventAvailable,
                        title = stringResource(R.string.uimain_my_reservations),
                        hint = stringResource(R.string.atelier_reservations_hint),
                        tone = tones.jade,
                        onClick = viewModel::openReservations,
                    )
                    ShortcutRow(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = stringResource(R.string.uimain_my_orders),
                        hint = stringResource(R.string.atelier_orders_hint),
                        tone = tones.champagne,
                        onClick = viewModel::openOrders,
                    )
                    ShortcutRow(
                        icon = Icons.Outlined.PhotoCamera,
                        title = stringResource(R.string.home_camera_title),
                        hint = stringResource(R.string.home_camera_subtitle),
                        tone = tones.aubergine,
                        onClick = openCamera,
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  Building blocks                                                     */
/* ------------------------------------------------------------------ */

private data class TileTones(
    val jade: Color,
    val aubergine: Color,
    val champagne: Color,
    val terracotta: Color,
    val sage: Color,
    val ink: Color,
)

@Composable
private fun rememberTileTones(): TileTones {
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < 0.5f
    return remember(dark, colors.primary) {
        TileTones(
            jade = colors.primary,
            aubergine = colors.tertiary,
            champagne = colors.secondary,
            terracotta = if (dark) Color(0xFFF2A28F) else Color(0xFFB4442F),
            sage = if (dark) Color(0xFF9FD3A9) else Color(0xFF3F7A4E),
            ink = colors.onSurface,
        )
    }
}

/** Staggered "rise and settle" entrance for each home section. */
@Composable
private fun Reveal(order: Int, content: @Composable () -> Unit) {
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        visibleState = visible,
        enter = fadeIn(tween(480, delayMillis = 70 * order)) +
            slideInVertically(tween(560, delayMillis = 70 * order, easing = EaseOutCubic)) { it / 6 },
    ) {
        content()
    }
}

@Composable
private fun SectionHeader(title: String, hint: String) {
    Column {
        SectionTitle(title)
        Spacer(Modifier.height(8.dp))
        Text(
            text = hint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HeroCameraButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier
            .size(58.dp)
            .pressScale(interaction, 0.9f),
        shape = CircleShape,
        color = ChampagneLight,
        contentColor = HeroNight,
        shadowElevation = 8.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = stringResource(R.string.atelier_hero_camera),
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

/**
 * Bento tile: paper card washed with a soft tone gradient, a tinted icon
 * medallion, an arrow chip and the label anchored bottom-left.
 * `featured` adds fine concentric arcs — the atelier signature.
 */
@Composable
private fun AtelierTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tone: Color,
    height: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    compact: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pressScale(interaction),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        Brush.linearGradient(
                            colors = listOf(tone.copy(alpha = if (featured) 0.20f else 0.12f), Color.Transparent),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        ),
                    )
                    if (featured) {
                        val c = Offset(size.width * 1.02f, size.height * 1.02f)
                        for (i in 0 until 5) {
                            drawCircle(
                                color = tone.copy(alpha = 0.16f - i * 0.025f),
                                radius = size.minDimension * 0.30f + i * 16.dp.toPx(),
                                center = c,
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        }
                    }
                }
                .padding(if (compact) 14.dp else 18.dp),
        ) {
            if (compact) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconMedallion(icon = icon, tint = tone, size = 44)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                IconMedallion(
                    icon = icon,
                    tint = tone,
                    size = if (featured) 58 else 46,
                    modifier = Modifier.align(Alignment.TopStart),
                )
                ArrowChip(tone = tone, modifier = Modifier.align(Alignment.TopEnd))
                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                    Text(
                        text = title,
                        style = if (featured) {
                            MaterialTheme.typography.headlineSmall
                        } else {
                            MaterialTheme.typography.titleMedium
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ArrowChip(tone: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(tone.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.NorthEast,
            contentDescription = null,
            tint = tone,
            modifier = Modifier.size(16.dp),
        )
    }
}

/** Full-width banner tile with a pill CTA — the "today's special" feel. */
@Composable
private fun WideTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tone: Color,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .pressScale(interaction),
        shape = RoundedCornerShape(26.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        Brush.horizontalGradient(listOf(tone.copy(alpha = 0.14f), Color.Transparent)),
                    )
                }
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconMedallion(icon = icon, tint = tone, size = 52)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(tone)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.atelier_open),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.surface,
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = colors.surface,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

/** List-style shortcut: medallion, title + hint, trailing arrow. */
@Composable
private fun ShortcutRow(
    icon: ImageVector,
    title: String,
    hint: String,
    tone: Color,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interaction, 0.98f),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconMedallion(icon = icon, tint = tone, size = 44)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.errorContainer)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = colors.onErrorContainer,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(message, style = MaterialTheme.typography.bodySmall, color = colors.onErrorContainer)
    }
}

/** "ahmed.wardi@campus.tn" → "Ahmed". Falls back to an empty string. */
private fun displayNameFrom(email: String): String {
    if (email.isBlank()) return ""
    val local = email.substringBefore('@')
    val first = local.split('.', '_', '-', '+').firstOrNull { it.isNotBlank() } ?: return ""
    if (first.all { it.isDigit() }) return ""
    return first.lowercase().replaceFirstChar { it.titlecase(Locale.getDefault()) }
}
