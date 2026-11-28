package com.smartcampus.mobile.core.ui.components

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Menu simple de l'écran d'accueil.
 * Le Composable affiche le menu et transmet uniquement les clics au ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onLogout: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text("Smart Campus") },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
        actions = {
            TextButton(onClick = { expanded = true }) {
                Text("Menu")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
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
                DropdownMenuItem(
                    text = { Text("Se déconnecter") },
                    onClick = {
                        expanded = false
                        onLogout()
                    },
                )
            }
        },
    )
}
