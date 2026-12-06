package com.smartcampus.mobile.feature.cafeteria

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.smartcampus.mobile.core.ui.components.InfoDialog
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.PremiumHeader
import com.smartcampus.mobile.core.ui.components.SectionTitle
import com.smartcampus.mobile.core.ui.components.SwipeToDeleteItem
import com.smartcampus.mobile.core.ui.components.WebOutlinedButton as OutlinedButton

@Composable
fun OrdersScreen(viewModel: OrdersViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pendingCancelId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        PremiumHeader(
            eyebrow = stringResource(R.string.uimain_cafeteria),
            title = stringResource(R.string.orders_title),
            subtitle = stringResource(R.string.orders_subtitle),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SectionTitle(stringResource(R.string.orders_active_section), modifier = Modifier.weight(1f))
            OutlinedButton(onClick = viewModel::retry, enabled = !state.loading) {
                Text(
                    if (state.loading) {
                        stringResource(R.string.uimain_ellipsis)
                    } else {
                        stringResource(R.string.refresh)
                    },
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when {
                state.loading -> LoadingBox(stringResource(R.string.orders_loading))

                state.error != null -> ErrorBox(
                    message = state.error ?: stringResource(R.string.error),
                    onRetry = viewModel::retry,
                )

                state.items.isEmpty() -> EmptyBox(stringResource(R.string.orders_empty))

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { order ->
                        SwipeToDeleteItem(
                            onDelete = { pendingCancelId = order.id },
                            deleteLabel = stringResource(R.string.cancel),
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = order.itemName,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            modifier = Modifier.weight(1f),
                                        )
                                        PremiumBadge(text = order.status)
                                    }
                                    PremiumBadge(text = stringResource(R.string.orders_price, order.price))
                                    Text(
                                        stringResource(R.string.orders_reference, order.reference),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Text(
                                        stringResource(
                                            R.string.orders_menu,
                                            order.menuLabel.ifBlank { stringResource(R.string.uimain_not_specified) },
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (order.pickupTime.isNotBlank()) {
                                        Text(
                                            stringResource(R.string.orders_pickup, order.pickupTime),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        stringResource(R.string.orders_qr, order.qrPayload),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        stringResource(R.string.orders_swipe_hint),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }

    pendingCancelId?.let { id ->
        val order = state.items.firstOrNull { it.id == id }
        ConfirmDialog(
            title = stringResource(R.string.orders_cancel_title),
            message = stringResource(R.string.orders_cancel_message, order?.itemName ?: id),
            confirmLabel = stringResource(R.string.orders_cancel_confirm),
            destructive = true,
            onConfirm = {
                viewModel.cancel(id)
                pendingCancelId = null
            },
            onDismiss = { pendingCancelId = null },
        )
    }

    state.message?.let { message ->
        InfoDialog(
            title = stringResource(R.string.orders_info_title),
            message = message,
            onDismiss = viewModel::consumeMessage,
        )
    }
}
