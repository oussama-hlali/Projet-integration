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
import androidx.compose.material3.TextButton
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

        LazyColumn(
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
        }
    }
}

@Composable
private fun Identity(state: HomeUiState, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = "Bonjour",
            style = MaterialTheme.typography.titleLarge,
        )
        when {
            state.loading -> Text(
                text = "Chargement du profil…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            state.error != null -> {
                Text(
                    text = state.error.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                TextButton(
                    onClick = onRetry,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text("Réessayer")
                }
            }

            else -> {
                if (state.email.isNotBlank()) {
                    Text(
                        text = state.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                val role = when (state.role.uppercase()) {
                    "ADMINISTRATOR" -> "Administrateur"
                    "STUDENT" -> "Étudiant"
                    else -> null
                }
                if (role != null) {
                    Text(
                        text = role,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** List-style shortcut: medallion, title + hint, trailing arrow. */
@Composable
private fun CampusRow(
    icon: ImageVector,
    title: String,
    hint: String,
    tone: Color,
    onClick: () -> Unit,
    markedAsToday: Boolean = false,
) {
    val background = if (markedAsToday) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }
    val contentColor = if (markedAsToday) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val supportColor = if (markedAsToday) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (markedAsToday) {
                    // Le ◆ du splash : signature de la marque, masqué aux lecteurs d'écran.
                    Text(
                        text = "◆",
                        style = MaterialTheme.typography.labelSmall,
                        color = supportColor,
                        modifier = Modifier.clearAndSetSemantics { },
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = supportColor,
                )
            }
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
