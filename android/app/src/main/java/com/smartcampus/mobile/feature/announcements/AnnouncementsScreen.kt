package com.smartcampus.mobile.feature.announcements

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
fun AnnouncementsScreen(
    viewModel: AnnouncementsViewModel,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<AnnouncementUiItem?>(null) }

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
            text = stringResource(R.string.announcement_title),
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
                    stringResource(R.string.announcement_refreshing)
                } else {
                    stringResource(R.string.refresh)
                },
            )
        }

        if (state.isAdmin) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = viewModel::openCreate,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.announcement_new))
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            state.loading -> LoadingBox(stringResource(R.string.announcement_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.items.isEmpty() -> EmptyBox(stringResource(R.string.announcement_empty))

            else -> {
                if (state.isAdmin) {
                    Text(
                        text = stringResource(R.string.announcement_swipe_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { announcement ->
                        if (state.isAdmin) {
                            SwipeToDeleteItem(
                                onDelete = { pendingDelete = announcement },
                                deleteLabel = stringResource(R.string.delete),
                            ) {
                                AnnouncementCard(
                                    announcement = announcement,
                                    onClick = { viewModel.openDetail(announcement.id) },
                                )
                            }
                        } else {
                            AnnouncementCard(
                                announcement = announcement,
                                onClick = { viewModel.openDetail(announcement.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { announcement ->
        ConfirmDialog(
            title = stringResource(R.string.announcement_delete_title),
            message = stringResource(R.string.announcement_delete_message),
            confirmLabel = stringResource(R.string.delete),
            dismissLabel = stringResource(R.string.cancel),
            destructive = true,
            onConfirm = {
                pendingDelete = null
                viewModel.delete(announcement.id)
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun AnnouncementCard(
    announcement: AnnouncementUiItem,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (announcement.pinned) {
                    stringResource(R.string.announcement_pinned_title, announcement.title)
                } else {
                    announcement.title
                },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = stringResource(
                    R.string.announcement_subtitle,
                    announcement.category,
                    announcement.createdAt,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (announcement.pinned) {
                    PremiumBadge(text = stringResource(R.string.announcement_pinned_badge))
                }
                PremiumBadge(text = announcement.category)
            }
            Text(
                text = stringResource(R.string.announcement_detail_action),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}
