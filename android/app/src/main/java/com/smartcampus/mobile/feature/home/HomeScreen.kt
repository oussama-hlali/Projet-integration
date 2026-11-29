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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.core.ui.components.HomeTopBar
import com.smartcampus.mobile.core.ui.components.PremiumHeader
import com.smartcampus.mobile.core.ui.components.WebButton as Button
import com.smartcampus.mobile.feature.camera.CameraCaptureActivity
import com.smartcampus.mobile.feature.camera.CameraIntents

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Intent implicite interne : la caméra s'ouvre dans notre propre Activity.
    val inAppCamera = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.getStringExtra(CameraCaptureActivity.EXTRA_PHOTO_URI)
            val requestId = result.data?.getStringExtra(CameraCaptureActivity.EXTRA_REQUEST_ID)
            if (uri != null) {
                Toast.makeText(context, "Photo enregistrée ($requestId)", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HomeTopBar(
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
                    "Espace administrateur"
                } else {
                    "Espace étudiant"
                },
                title = "Bonjour 👋",
                subtitle = if (state.loading) {
                    "Chargement du profil…"
                } else {
                    state.email.ifBlank { "Bienvenue sur Smart Campus." }
                },
            )

            Text(
                text = "Accès rapides",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    HomeActionCard(
                        icon = Icons.Filled.MeetingRoom,
                        title = "Salles",
                        subtitle = "Trouver un espace",
                        onClick = viewModel::openRooms,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Event,
                        title = "Événements",
                        subtitle = "Agenda du campus",
                        onClick = viewModel::openEvents,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Campaign,
                        title = "Annonces",
                        subtitle = "Actualités",
                        onClick = viewModel::openAnnouncements,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Restaurant,
                        title = "Cafétéria",
                        subtitle = "Menu du jour",
                        onClick = viewModel::openCafeteria,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Search,
                        title = "Objets perdus",
                        subtitle = "Déclarer / retrouver",
                        onClick = viewModel::openLostFound,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.Person,
                        title = "Profil",
                        subtitle = "Préférences",
                        onClick = viewModel::openProfile,
                    )
                }
                item {
                    HomeActionCard(
                        icon = Icons.Filled.PhotoCamera,
                        title = "Caméra",
                        subtitle = "Photo dans l'app",
                        onClick = {
                            inAppCamera.launch(CameraIntents.implicit("Accueil", "home-camera"))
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
                Text(if (state.loading) "Déconnexion…" else "Se déconnecter")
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
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
