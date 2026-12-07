package com.smartcampus.mobile.feature.notifications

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
import com.smartcampus.mobile.core.ui.components.AtelierButton
import androidx.compose.material3.MaterialTheme
import com.smartcampus.mobile.core.ui.components.AtelierOutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.EmptyBox
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.AtelierCard
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.PremiumHeader
import com.smartcampus.mobile.core.ui.components.SwipeToDeleteItem

@Composable
fun NotificationsScreen(viewModel: NotificationsViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PremiumHeader(
            title = stringResource(R.string.notif_title),
            subtitle = stringResource(R.string.notif_unread_count, state.unreadCount),
            eyebrow = stringResource(R.string.app_name),
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            AtelierButton(
                onClick = viewModel::retry,
                enabled = !state.loading,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    if (state.loading) {
                        stringResource(R.string.notif_refreshing)
                    } else {
                        stringResource(R.string.refresh)
                    }
                )
            }

            AtelierOutlinedButton(
                onClick = viewModel::markAllRead,
                enabled = !state.loading && state.unreadCount > 0,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.notif_mark_all_read))
            }
        }

        state.message?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        when {
            state.loading -> LoadingBox(stringResource(R.string.notif_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.items.isEmpty() -> EmptyBox(stringResource(R.string.notif_empty))

            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                items(state.items, key = { it.id }) { notification ->
                    SwipeToDeleteItem(
                        onDelete = { viewModel.delete(notification.id) },
                        deleteLabel = stringResource(R.string.delete),
                    ) {
                        AtelierCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                            ) {
                                Text(
                                    text = notification.message,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = stringResource(
                                        R.string.notif_meta,
                                        notification.type,
                                        notification.createdAt,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    PremiumBadge(
                                        text = stringResource(
                                            if (notification.read) R.string.notif_read else R.string.notif_unread
                                        ),
                                        danger = !notification.read,
                                    )
                                    if (!notification.read) {
                                        AtelierOutlinedButton(
                                            onClick = { viewModel.markRead(notification.id) },
                                        ) {
                                            Text(stringResource(R.string.notif_mark_read))
                                        }
                                    }
                                }

                                Text(
                                    text = stringResource(R.string.notif_swipe_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
    }
}
