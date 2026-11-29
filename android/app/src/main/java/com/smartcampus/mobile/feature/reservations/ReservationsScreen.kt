package com.smartcampus.mobile.feature.reservations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.smartcampus.mobile.core.ui.components.WebButton as Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.ConfirmDialog
import com.smartcampus.mobile.core.ui.components.EmptyBox
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.SwipeToDeleteItem
import com.smartcampus.mobile.core.ui.components.WebOutlinedButton as OutlinedButton

@Composable
fun ReservationsScreen(
    viewModel: ReservationsViewModel,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pendingCancel by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(state.navigateTo) {
        state.navigateTo?.let { destination ->
            onNavigate(destination)
            viewModel.consumeNavigation()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.reservation_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = viewModel::retry,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (state.loading) {
                    stringResource(R.string.reservation_refreshing)
                } else {
                    stringResource(R.string.refresh)
                },
            )
        }

        if (state.message != null) {
            Spacer(Modifier.height(8.dp))
            Text(state.message ?: "")
        }

        Spacer(Modifier.height(16.dp))

        when {
            state.loading -> LoadingBox(stringResource(R.string.reservation_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.items.isEmpty() -> EmptyBox(stringResource(R.string.reservation_empty))

            else -> {
                Text(
                    text = stringResource(R.string.reservation_swipe_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { reservation ->
                        SwipeToDeleteItem(
                            onDelete = { pendingCancel = reservation.id },
                            deleteLabel = stringResource(R.string.cancel),
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.openDetail(reservation.id) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.Start,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = reservation.roomName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.reservation_period,
                                            reservation.startTime,
                                            reservation.endTime,
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        PremiumBadge(text = reservation.status)
                                    }
                                    Text(
                                        text = stringResource(R.string.reservation_purpose, reservation.purpose),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = stringResource(R.string.reservation_detail_action),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.align(Alignment.End),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingCancel?.let { id ->
        ConfirmDialog(
            title = stringResource(R.string.reservation_cancel_title),
            message = stringResource(R.string.reservation_cancel_message),
            confirmLabel = stringResource(R.string.reservation_cancel_confirm),
            dismissLabel = stringResource(R.string.cancel),
            destructive = true,
            onConfirm = {
                pendingCancel = null
                viewModel.cancel(id)
            },
            onDismiss = { pendingCancel = null },
        )
    }
}
