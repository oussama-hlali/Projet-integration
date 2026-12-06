package com.smartcampus.mobile.feature.announcements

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
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.MaterialTheme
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
import com.smartcampus.mobile.core.ui.components.AddAction
import com.smartcampus.mobile.core.ui.components.AtelierListCard
import com.smartcampus.mobile.core.ui.components.BadgeRow
import com.smartcampus.mobile.core.ui.components.CardMeta
import com.smartcampus.mobile.core.ui.components.CardTitle
import com.smartcampus.mobile.core.ui.components.ConfirmDialog
import com.smartcampus.mobile.core.ui.components.CountLabel
import com.smartcampus.mobile.core.ui.components.EmptyBox
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.GestureHint
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.RefreshAction
import com.smartcampus.mobile.core.ui.components.ScreenHeader
import com.smartcampus.mobile.core.ui.components.SwipeToDeleteItem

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
            .padding(horizontal = 20.dp),
    ) {
        ScreenHeader(
            eyebrow = stringResource(R.string.atelier_eyebrow_announcements),
            title = stringResource(R.string.announcement_title),
            subtitle = stringResource(R.string.atelier_announcements_subtitle),
            actions = {
                RefreshAction(
                    loading = state.loading,
                    contentDescription = stringResource(
                        if (state.loading) R.string.announcement_refreshing else R.string.refresh,
                    ),
                    onClick = viewModel::retry,
                )
                if (state.isAdmin) {
                    AddAction(
                        contentDescription = stringResource(R.string.announcement_new),
                        onClick = viewModel::openCreate,
                    )
                }
            },
        )

        Spacer(Modifier.height(18.dp))

        when {
            state.loading -> LoadingBox(stringResource(R.string.announcement_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.items.isEmpty() -> EmptyBox(stringResource(R.string.announcement_empty))

            else -> {
                CountLabel(pluralStringResource(R.plurals.atelier_results, state.items.size, state.items.size))
                if (state.isAdmin) {
                    Spacer(Modifier.height(6.dp))
                    GestureHint(stringResource(R.string.announcement_swipe_hint))
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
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
    val colors = MaterialTheme.colorScheme
    AtelierListCard(
        onClick = onClick,
        // Pinned announcements wear the champagne trim.
        accent = if (announcement.pinned) colors.secondary else colors.primary,
        leadingIcon = if (announcement.pinned) Icons.Outlined.PushPin else Icons.Outlined.Campaign,
    ) {
        CardTitle(announcement.title)
        CardMeta(
            stringResource(
                R.string.announcement_subtitle,
                announcement.category,
                announcement.createdAt,
            ),
        )
        BadgeRow {
            if (announcement.pinned) {
                PremiumBadge(text = stringResource(R.string.announcement_pinned_badge))
            }
            PremiumBadge(text = announcement.category)
        }
    }
}
