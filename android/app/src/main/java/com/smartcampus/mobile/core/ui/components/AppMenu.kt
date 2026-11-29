package com.smartcampus.mobile.core.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.smartcampus.mobile.R

/**
 * Menu de l'écran d'accueil : plus de "Menu" texte, juste une icône discreète.
 * L'accueil, "Mes réservations" et "Mes commandes" sont ici, pas dans la bottom nav.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    onHome: () -> Unit,
    onReservations: () -> Unit,
    onOrders: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onLogout: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
        actions = {
            IconButton(onClick = { expanded = true }) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = stringResource(R.string.uimain_open_menu),
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.nav_home)) },
                    leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    onClick = {
                        expanded = false
                        onHome()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.uimain_my_reservations)) },
                    onClick = {
                        expanded = false
                        onReservations()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.uimain_my_orders)) },
                    onClick = {
                        expanded = false
                        onOrders()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.uimain_profile)) },
                    onClick = {
                        expanded = false
                        onProfile()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.uimain_notifications)) },
                    onClick = {
                        expanded = false
                        onNotifications()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.uimain_sign_out)) },
                    onClick = {
                        expanded = false
                        onLogout()
                    },
                )
            }
        },
    )
}
