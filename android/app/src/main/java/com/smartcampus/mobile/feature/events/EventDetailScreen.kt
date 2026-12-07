package com.smartcampus.mobile.feature.events

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import com.smartcampus.mobile.core.ui.components.AtelierButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.AtelierCard
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.MapLink
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.CardTitle
import com.smartcampus.mobile.core.ui.components.AtelierOutlinedButton
import com.smartcampus.mobile.core.ui.components.WebOutlinedTextField as OutlinedTextField

@Composable
fun EventDetailScreen(
    viewModel: EventDetailViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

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
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AtelierOutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.back))
        }

        when {
            state.loading -> LoadingBox(stringResource(R.string.event_detail_loading))

            state.error != null && state.item == null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.item != null -> state.item?.let { event ->
                AtelierCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CardTitle(text = event.title)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PremiumBadge(text = event.category)
                            PremiumBadge(
                                text = stringResource(R.string.event_capacity, event.capacity),
                            )
                        }
                        Text(
                            text = stringResource(R.string.event_subtitle, event.category, event.date),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(
                                R.string.event_location,
                                event.location.ifBlank { stringResource(R.string.event_not_specified) },
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        MapLink(event.location, modifier = Modifier.fillMaxWidth())
                        if (event.description.isNotBlank()) {
                            Text(
                                text = event.description,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }

                AtelierOutlinedButton(
                    onClick = viewModel::toggleInterest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (state.interested) {
                            stringResource(R.string.event_remove_interest)
                        } else {
                            stringResource(R.string.event_add_interest)
                        },
                    )
                }

                if (state.registered) {
                    AtelierOutlinedButton(
                        onClick = viewModel::unregister,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.event_unregister))
                    }
                    if (state.qrCode != null) {
                        Text(stringResource(R.string.event_qr, state.qrCode ?: ""))
                    }
                } else {
                    AtelierButton(
                        onClick = viewModel::register,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.event_register))
                    }
                }

                if (state.isAdmin) {
                    AtelierOutlinedButton(
                        onClick = viewModel::edit,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.event_edit_title))
                    }

                    OutlinedTextField(
                        value = state.confirmText,
                        onValueChange = viewModel::onConfirmChange,
                        label = {
                            Text(stringResource(R.string.event_delete_confirm_hint, event.title))
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    AtelierButton(
                        onClick = viewModel::delete,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.event_delete_action))
                    }
                }

                if (state.error != null) {
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                }
                if (state.message != null) {
                    Text(state.message ?: "")
                }

                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
