package com.smartcampus.mobile.core.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Menu de l'écran d'accueil : icône discrète, pas de "Menu" texte.
 * Salles, Mes réservations et Mes commandes vivent ici, pas dans la bottom nav.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    onRooms: () -> Unit,
    onReservations: () -> Unit,
    onOrders: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onLogout: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text("Smart Campus") },
        // Le Scaffold du NavHost gère déjà la barre d'état ; sans ce zéro,
        // l'inset serait appliqué deux fois et l'écran perdrait ~24 dp.
        windowInsets = WindowInsets(0, 0, 0, 0),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
        actions = {
            IconButton(onClick = { expanded = true }) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "Ouvrir le menu",
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("Salles") },
                    onClick = {
                        expanded = false
                        onRooms()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Mes réservations") },
                    onClick = {
                        expanded = false
                        onReservations()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Mes commandes") },
                    onClick = {
                        expanded = false
                        onOrders()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Profil") },
                    onClick = {
                        expanded = false
                        onProfile()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Notifications") },
                    onClick = {
                        expanded = false
                        onNotifications()
                    },
                )
                HorizontalDivider()
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Se déconnecter",
                            color = MaterialTheme.colorScheme.error,
                        )
                    },
                    onClick = {
                        expanded = false
                        onLogout()
                    },
                )
            }
        },
    )
}
