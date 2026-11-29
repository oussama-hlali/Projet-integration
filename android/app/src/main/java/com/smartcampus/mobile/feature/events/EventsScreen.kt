package com.smartcampus.mobile.feature.events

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
import com.smartcampus.mobile.core.ui.components.WebOutlinedTextField as OutlinedTextField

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
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.event_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = state.category,
                onValueChange = viewModel::onCategoryChange,
                label = { Text(stringResource(R.string.event_category_hint)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(onClick = viewModel::search, enabled = !state.loading) {
                Text(stringResource(R.string.search))
            }
        }

        if (state.isAdmin) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = viewModel::openCreate,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.event_new))
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            state.loading -> LoadingBox(stringResource(R.string.event_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.items.isEmpty() -> EmptyBox(stringResource(R.string.event_empty))

            else -> {
                if (state.isAdmin) {
                    Text(
                        text = stringResource(R.string.event_swipe_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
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
                text = event.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = stringResource(R.string.event_subtitle, event.category, event.date),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PremiumBadge(
                    text = event.location.ifBlank { stringResource(R.string.event_location_unspecified) },
                )
            }
            Text(
                text = stringResource(R.string.event_detail_action),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}
