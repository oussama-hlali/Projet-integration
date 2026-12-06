package com.smartcampus.mobile.feature.rooms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import com.smartcampus.mobile.core.ui.components.WebButton as Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.GlassCard
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.WebOutlinedButton as OutlinedButton

@Composable
fun RoomDetailScreen(
    viewModel: RoomDetailViewModel,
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
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.back))
        }

        when {
            state.loading -> LoadingBox(stringResource(R.string.rooms_detail_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.room != null -> state.room?.let { room ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = room.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PremiumBadge(text = stringResource(R.string.rooms_status, room.status))
                            PremiumBadge(text = stringResource(R.string.rooms_capacity, room.capacity))
                        }
                        Text(
                            text = stringResource(R.string.rooms_building, room.buildingId),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(
                                R.string.rooms_type,
                                room.type.ifBlank { stringResource(R.string.rooms_not_specified) },
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                val availabilityText = when (state.available) {
                    true -> stringResource(R.string.rooms_available)
                    false -> stringResource(R.string.rooms_unavailable)
                    null -> stringResource(R.string.rooms_availability_unknown)
                }
                PremiumBadge(
                    text = availabilityText,
                    danger = state.available != true,
                )

                Button(
                    onClick = viewModel::reserve,
                    enabled = state.available == true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.rooms_reserve))
                }

                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
