package com.smartcampus.mobile.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.theme.ChampagneLight
import com.smartcampus.mobile.core.ui.theme.HeroJade
import com.smartcampus.mobile.core.ui.theme.HeroNight

/**
 * Home masthead: monogram avatar, date overline + serif greeting,
 * a notification bell and a tidy overflow menu with icons.
 */
@Composable
fun HomeTopBar(
    onHome: () -> Unit,
    onReservations: () -> Unit,
    onOrders: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onLogout: () -> Unit,
    displayName: String = "",
    overline: String = "",
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Monogram(
            name = displayName.ifBlank { stringResource(R.string.app_name) },
            label = stringResource(R.string.open_profile),
            onClick = onProfile,
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            if (overline.isNotBlank()) {
                Text(
                    text = overline.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondary,
                    maxLines = 1,
                )
            }
            Text(
                text = if (displayName.isBlank()) {
                    stringResource(R.string.app_name)
                } else {
                    stringResource(R.string.atelier_hello) + " " + displayName
                },
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        RoundIconButton(
            icon = Icons.Outlined.Notifications,
            contentDescription = stringResource(R.string.uimain_notifications),
            onClick = onNotifications,
        )
        Spacer(Modifier.width(8.dp))
        Box {
            RoundIconButton(
                icon = Icons.Rounded.MoreHoriz,
                contentDescription = stringResource(R.string.uimain_open_menu),
                onClick = { expanded = true },
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = RoundedCornerShape(20.dp),
                containerColor = colors.surface,
                tonalElevation = 0.dp,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                MenuRow(Icons.Outlined.Home, stringResource(R.string.nav_home)) { expanded = false; onHome() }
                MenuRow(Icons.Outlined.EventAvailable, stringResource(R.string.uimain_my_reservations)) {
                    expanded = false; onReservations()
                }
                MenuRow(Icons.AutoMirrored.Outlined.ReceiptLong, stringResource(R.string.uimain_my_orders)) {
                    expanded = false; onOrders()
                }
                MenuRow(Icons.Outlined.Person, stringResource(R.string.uimain_profile)) { expanded = false; onProfile() }
                MenuRow(Icons.Outlined.Notifications, stringResource(R.string.uimain_notifications)) {
                    expanded = false; onNotifications()
                }
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 12.dp),
                    color = colors.outlineVariant,
                )
                MenuRow(
                    Icons.AutoMirrored.Outlined.Logout,
                    stringResource(R.string.uimain_sign_out),
                    tint = colors.error,
                ) { expanded = false; onLogout() }
            }
        }
    }
}

@Composable
private fun MenuRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(label, style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
        onClick = onClick,
        colors = MenuDefaults.itemColors(
            textColor = tint,
            leadingIconColor = if (tint == MaterialTheme.colorScheme.onSurface) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                tint
            },
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 2.dp),
    )
}

/** 44dp round hairline button used in mastheads. */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        color = colors.surface,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 1.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(21.dp))
        }
    }
}

/** Monogram avatar: night-jade disc with a champagne ring and initial. */
@Composable
fun Monogram(
    name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = name,
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "•"
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(HeroNight, HeroJade)))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = label }
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial,
                style = MaterialTheme.typography.headlineSmall,
                color = ChampagneLight,
            )
        }
    }
}
