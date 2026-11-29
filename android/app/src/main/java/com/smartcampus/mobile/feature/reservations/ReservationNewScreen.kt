package com.smartcampus.mobile.feature.reservations

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.GlassCard
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.SectionTitle
import com.smartcampus.mobile.core.ui.components.WebOutlinedButton as OutlinedButton
import com.smartcampus.mobile.core.ui.components.WebOutlinedTextField as OutlinedTextField

@Composable
fun ReservationNewScreen(
    viewModel: ReservationNewViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val placeholder = stringResource(R.string.reservation_placeholder)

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

        Text(
            text = stringResource(R.string.reservation_new_title),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        )
        Text(
            text = stringResource(
                R.string.reservation_room,
                state.roomName.ifBlank { placeholder },
            ),
            style = MaterialTheme.typography.bodyMedium,
        )

        SectionTitle(text = stringResource(R.string.reservation_slot_section))

        ReservationSlot.entries.forEach { slot ->
            val slotLabel = when (slot) {
                ReservationSlot.SOON -> stringResource(R.string.reservation_slot_soon)
                ReservationSlot.TOMORROW -> stringResource(R.string.reservation_slot_tomorrow)
            }
            OutlinedButton(
                onClick = { viewModel.selectSlot(slot) },
                enabled = !state.loading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = slotLabel,
                    color = if (slot == state.slot) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.reservation_start, state.startTime.ifBlank { placeholder }),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(R.string.reservation_end, state.endTime.ifBlank { placeholder }),
                    style = MaterialTheme.typography.bodyMedium,
                )
                val availabilityText = when (state.available) {
                    true -> stringResource(R.string.reservation_slot_available)
                    false -> stringResource(R.string.reservation_slot_unavailable)
                    null -> stringResource(R.string.reservation_slot_checking)
                }
                PremiumBadge(
                    text = availabilityText,
                    danger = state.available == false,
                )
            }
        }

        OutlinedTextField(
            value = state.purpose,
            onValueChange = viewModel::onPurposeChange,
            label = { Text(stringResource(R.string.reservation_purpose_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        if (state.error != null) {
            Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
        }

        if (state.message != null) {
            Text(state.message ?: "")
        }

        Button(
            onClick = viewModel::submit,
            enabled = !state.loading && state.available == true,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (state.loading) {
                    stringResource(R.string.reservation_submitting)
                } else {
                    stringResource(R.string.reservation_submit)
                },
            )
        }

        Spacer(Modifier.height(4.dp))
    }
}
