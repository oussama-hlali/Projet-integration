package com.smartcampus.mobile.feature.reservations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.AtelierListCard
import com.smartcampus.mobile.core.ui.components.BadgeRow
import com.smartcampus.mobile.core.ui.components.CardMeta
import com.smartcampus.mobile.core.ui.components.CardTitle
import com.smartcampus.mobile.core.ui.components.ConfirmDialog
import com.smartcampus.mobile.core.ui.components.CountLabel
import com.smartcampus.mobile.core.ui.components.EmptyBox
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.GestureHint
import com.smartcampus.mobile.core.ui.components.InlineNote
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.RefreshAction
import com.smartcampus.mobile.core.ui.components.ScreenHeader
import com.smartcampus.mobile.core.ui.components.SwipeToDeleteItem
import com.smartcampus.mobile.core.ui.components.statusAccent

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
            .padding(horizontal = 20.dp),
    ) {
        ScreenHeader(
            eyebrow = stringResource(R.string.atelier_eyebrow_reservations),
            title = stringResource(R.string.reservation_title),
            subtitle = stringResource(R.string.atelier_reservations_subtitle),
            actions = {
                RefreshAction(
                    loading = state.loading,
                    contentDescription = stringResource(
                        if (state.loading) R.string.reservation_refreshing else R.string.refresh,
                    ),
                    onClick = viewModel::retry,
                )
            },
        )

        if (state.message != null) {
            Spacer(Modifier.height(12.dp))
            InlineNote(state.message ?: "")
        }

        Spacer(Modifier.height(18.dp))

        when {
            state.loading -> LoadingBox(stringResource(R.string.reservation_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.items.isEmpty() -> EmptyBox(stringResource(R.string.reservation_empty))

            else -> {
                CountLabel(pluralStringResource(R.plurals.atelier_results, state.items.size, state.items.size))
                Spacer(Modifier.height(6.dp))
                GestureHint(stringResource(R.string.reservation_swipe_hint))
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { reservation ->
                        SwipeToDeleteItem(
                            onDelete = { pendingCancel = reservation.id },
                            deleteLabel = stringResource(R.string.cancel),
                        ) {
                            AtelierListCard(
                                onClick = { viewModel.openDetail(reservation.id) },
                                accent = statusAccent(reservation.status),
                                leadingIcon = Icons.Outlined.EventAvailable,
                            ) {
                                CardTitle(reservation.roomName)
                                CardMeta(
                                    stringResource(
                                        R.string.reservation_period,
                                        reservation.startTime,
                                        reservation.endTime,
                                    ),
                                )
                                if (reservation.purpose.isNotBlank()) {
                                    CardMeta(
                                        stringResource(R.string.reservation_purpose, reservation.purpose),
                                        maxLines = 2,
                                    )
                                }
                                BadgeRow { PremiumBadge(text = reservation.status) }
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
