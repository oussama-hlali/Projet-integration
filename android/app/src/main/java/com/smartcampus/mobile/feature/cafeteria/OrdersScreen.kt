package com.smartcampus.mobile.feature.cafeteria

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.core.ui.components.ConfirmDialog
import com.smartcampus.mobile.core.ui.components.EmptyBox
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.InfoDialog
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.PremiumHeader
import com.smartcampus.mobile.core.ui.components.SectionTitle
import com.smartcampus.mobile.core.ui.components.WebButton as Button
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
            eyebrow = "Cafétéria",
            title = "Mes commandes",
            subtitle = "Suivez vos réservations actives et leur code QR.",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SectionTitle("Réservations actives", modifier = Modifier.weight(1f))
            OutlinedButton(onClick = viewModel::retry, enabled = !state.loading) {
                Text(if (state.loading) "…" else "Rafraîchir")
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when {
                state.loading -> LoadingBox("Chargement des commandes…")

                state.error != null -> ErrorBox(
                    message = state.error ?: "Erreur",
                    onRetry = viewModel::retry,
                )

                state.items.isEmpty() -> EmptyBox("Aucune commande active.")

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { order ->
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
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = order.itemName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.weight(1f),
                                    )
                                    PremiumBadge(text = order.status)
                                }
                                Text("Référence : ${order.reference}")
                                Text("Menu : ${order.menuLabel.ifBlank { "Non précisé" }}")
                                Text("Prix : ${String.format("%.2f €", order.price)}")
                                if (order.pickupTime.isNotBlank()) {
                                    Text("Retrait : ${order.pickupTime}")
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "QR : ${order.qrPayload}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedButton(onClick = { pendingCancelId = order.id }) {
                                        Text("Annuler")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingCancelId?.let { id ->
        val order = state.items.firstOrNull { it.id == id }
        ConfirmDialog(
            title = "Annuler la commande ?",
            message = "La réservation « ${order?.itemName ?: id} » sera annulée. Cette action est définitive.",
            confirmLabel = "Annuler la commande",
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
            title = "Commande",
            message = message,
            onDismiss = viewModel::consumeMessage,
        )
    }
}
