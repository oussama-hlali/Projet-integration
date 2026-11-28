package com.smartcampus.mobile.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.core.ui.components.GlassCard
import com.smartcampus.mobile.core.ui.components.HomeTopBar
import com.smartcampus.mobile.core.ui.components.WebButton as Button
import com.smartcampus.mobile.core.ui.components.WebOutlinedButton as OutlinedButton

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        HomeTopBar(
            onProfile = viewModel::openProfile,
            onNotifications = viewModel::openNotifications,
            onLogout = viewModel::logout,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Accueil Smart Campus",
                        style = MaterialTheme.typography.titleLarge,
                    )

                    if (state.loading) {
                        Text("Chargement du profil…", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        Text("Identifiant utilisateur : ${state.email}")
                        Text("Rôle : ${state.role}")
                    }

                    OutlinedButton(
                        onClick = viewModel::openRooms,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Voir les salles")
                    }

                    OutlinedButton(
                        onClick = viewModel::openReservations,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mes réservations")
                    }

                    OutlinedButton(
                        onClick = viewModel::openEvents,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Événements")
                    }

                    OutlinedButton(
                        onClick = viewModel::openAnnouncements,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Annonces")
                    }

                    OutlinedButton(
                        onClick = viewModel::openNotifications,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Notifications")
                    }

                    OutlinedButton(
                        onClick = viewModel::openCafeteria,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cafétéria")
                    }

                    OutlinedButton(
                        onClick = viewModel::openOrders,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mes commandes")
                    }

                    OutlinedButton(
                        onClick = viewModel::openLostFound,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Objets perdus / trouvés")
                    }

                    OutlinedButton(
                        onClick = viewModel::openProfile,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Profil et préférences")
                    }

                    Button(
                        onClick = viewModel::logout,
                        enabled = !state.loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.loading) "Déconnexion…" else "Se déconnecter")
                    }
                }
            }
        }
    }
}
