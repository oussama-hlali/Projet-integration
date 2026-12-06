package com.smartcampus.mobile.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.core.ui.components.GlassCard
import com.smartcampus.mobile.core.ui.components.HomeTopBar

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        HomeTopBar(
            onRooms = viewModel::openRooms,
            onReservations = viewModel::openReservations,
            onOrders = viewModel::openOrders,
            onProfile = viewModel::openProfile,
            onNotifications = viewModel::openNotifications,
            onLogout = viewModel::logout,
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Identity(state = state, onRetry = viewModel::refresh)
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        CampusRow(
                            icon = Icons.Filled.Restaurant,
                            title = "Cafétéria",
                            subtitle = "Aujourd'hui",
                            markedAsToday = true,
                            onClick = viewModel::openCafeteria,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        CampusRow(
                            icon = Icons.Filled.Event,
                            title = "Événements",
                            subtitle = "Agenda du campus",
                            onClick = viewModel::openEvents,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        CampusRow(
                            icon = Icons.Filled.Campaign,
                            title = "Annonces",
                            subtitle = "Actualités",
                            onClick = viewModel::openAnnouncements,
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

@Composable
private fun CampusRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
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
