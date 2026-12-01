package com.smartcampus.mobile.feature.events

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
import androidx.compose.material.icons.outlined.Event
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
import com.smartcampus.mobile.core.ui.components.AtelierSearchBar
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
import com.smartcampus.mobile.core.ui.components.ScreenHeader
import com.smartcampus.mobile.core.ui.components.SwipeToDeleteItem

@Composable
fun EventsScreen(
    viewModel: EventsViewModel,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<EventUiItem?>(null) }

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
            eyebrow = stringResource(R.string.atelier_eyebrow_events),
            title = stringResource(R.string.event_title),
            subtitle = stringResource(R.string.atelier_events_subtitle),
            actions = if (state.isAdmin) {
                {
                    AddAction(
                        contentDescription = stringResource(R.string.event_new),
                        onClick = viewModel::openCreate,
                    )
                }
            } else {
                null
            },
        )

        Spacer(Modifier.height(16.dp))

        AtelierSearchBar(
            value = state.category,
            onValueChange = viewModel::onCategoryChange,
            placeholder = stringResource(R.string.event_category_hint),
            onSearch = viewModel::search,
            enabled = !state.loading,
            searchContentDescription = stringResource(R.string.search),
        )

        Spacer(Modifier.height(18.dp))

        when {
            state.loading -> LoadingBox(stringResource(R.string.event_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.items.isEmpty() -> EmptyBox(stringResource(R.string.event_empty))

            else -> {
                CountLabel(pluralStringResource(R.plurals.atelier_results, state.items.size, state.items.size))
                if (state.isAdmin) {
                    Spacer(Modifier.height(6.dp))
                    GestureHint(stringResource(R.string.event_swipe_hint))
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { event ->
                        if (state.isAdmin) {
                            SwipeToDeleteItem(
                                onDelete = { pendingDelete = event },
                                deleteLabel = stringResource(R.string.delete),
                            ) {
                                EventCard(
                                    event = event,
                                    onClick = { viewModel.openDetail(event.id) },
                                )
                            }
                        } else {
                            EventCard(
                                event = event,
                                onClick = { viewModel.openDetail(event.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { event ->
        ConfirmDialog(
            title = stringResource(R.string.event_delete_title),
            message = stringResource(R.string.event_delete_message),
            confirmLabel = stringResource(R.string.delete),
            dismissLabel = stringResource(R.string.cancel),
            destructive = true,
            onConfirm = {
                pendingDelete = null
                viewModel.delete(event.id)
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun EventCard(
    event: EventUiItem,
    onClick: () -> Unit,
) {
    AtelierListCard(
        onClick = onClick,
        accent = MaterialTheme.colorScheme.tertiary,
        leadingIcon = Icons.Outlined.Event,
    ) {
        CardTitle(event.title)
        CardMeta(stringResource(R.string.event_subtitle, event.category, event.date))
        BadgeRow {
            PremiumBadge(
                text = event.location.ifBlank { stringResource(R.string.event_location_unspecified) },
            )
        }
    }
}
