package com.smartcampus.mobile.feature.home

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.HomeTopBar
import com.smartcampus.mobile.core.util.AppStrings
import com.smartcampus.mobile.core.ui.components.PremiumHeader
import com.smartcampus.mobile.core.ui.components.WebButton as Button
import com.smartcampus.mobile.feature.camera.CameraCaptureActivity
import com.smartcampus.mobile.feature.camera.CameraIntents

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

    Column(modifier = Modifier.fillMaxSize()) {
        HomeTopBar(
            onHome = viewModel::openHome,
            onReservations = viewModel::openReservations,
            onOrders = viewModel::openOrders,
            onProfile = viewModel::openProfile,
            onNotifications = viewModel::openNotifications,
            onLogout = viewModel::logout,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PremiumHeader(
                eyebrow = if (state.role.equals("ADMINISTRATOR", ignoreCase = true)) {
                    stringResource(R.string.home_admin_area)
                } else {
                    stringResource(R.string.home_student_area)
                },
                title = stringResource(R.string.home_greeting),
                subtitle = if (state.loading) {
                    stringResource(R.string.uimain_loading_profile)
                } else {
                    state.email.ifBlank { stringResource(R.string.home_welcome) }
                },
            )

            Text(
                text = stringResource(R.string.home_quick_access),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 150.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    HomeActionCard(
                        icon = Icons.Filled.MeetingRoom,
                        title = stringResource(R.string.home_rooms_title),
                        subtitle = stringResource(R.string.home_rooms_subtitle),
                        onClick = viewModel::openRooms,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Event,
                        title = stringResource(R.string.home_events_title),
                        subtitle = stringResource(R.string.home_events_subtitle),
                        onClick = viewModel::openEvents,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Campaign,
                        title = stringResource(R.string.home_announcements_title),
                        subtitle = stringResource(R.string.home_announcements_subtitle),
                        onClick = viewModel::openAnnouncements,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Restaurant,
                        title = stringResource(R.string.home_cafeteria_title),
                        subtitle = stringResource(R.string.home_cafeteria_subtitle),
                        onClick = viewModel::openCafeteria,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Search,
                        title = stringResource(R.string.home_lostfound_title),
                        subtitle = stringResource(R.string.home_lostfound_subtitle),
                        onClick = viewModel::openLostFound,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Person,
                        title = stringResource(R.string.home_profile_title),
                        subtitle = stringResource(R.string.home_profile_subtitle),
                        onClick = viewModel::openProfile,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.PhotoCamera,
                        title = stringResource(R.string.home_camera_title),
                        subtitle = stringResource(R.string.home_camera_subtitle),
                        onClick = {
                            inAppCamera.launch(
                                CameraIntents.implicit(cameraSource, "home-camera"),
                            )
                        },
                    )
                }
            }

            if (state.error != null) {
                Text(
                    text = state.error ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = viewModel::logout,
                enabled = !state.loading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(if (state.loading) R.string.uimain_signing_out else R.string.uimain_sign_out),
                )
            }
        }
    }
}

@Composable
private fun HomeActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
