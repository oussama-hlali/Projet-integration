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
import com.smartcampus.mobile.core.ui.components.AtelierButton
import com.smartcampus.mobile.core.ui.components.AtelierCard
import com.smartcampus.mobile.core.ui.components.AtelierListCard
import com.smartcampus.mobile.core.ui.components.AtelierOutlinedButton
import com.smartcampus.mobile.core.ui.components.CardTitle
import com.smartcampus.mobile.core.ui.components.ConfirmDialog
import com.smartcampus.mobile.core.ui.components.EmptyBox
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.InfoDialog
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.PremiumHeader
import com.smartcampus.mobile.core.ui.components.SectionTitle

@Composable
fun CafeteriaScreen(
    viewModel: CafeteriaViewModel,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pendingItemId by remember { mutableStateOf<String?>(null) }

    // On attend la fermeture du dialogue de succès avant de changer d'écran.
    LaunchedEffect(state.navigateTo, state.message) {
        if (state.navigateTo != null && state.message == null) {
            onNavigate(state.navigateTo!!)
            viewModel.consumeNavigation()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        PremiumHeader(
            eyebrow = stringResource(R.string.app_name),
            title = stringResource(R.string.uimain_cafeteria),
            subtitle = stringResource(R.string.cafeteria_subtitle),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SectionTitle(stringResource(R.string.cafeteria_available_menu), modifier = Modifier.weight(1f))
            AtelierOutlinedButton(onClick = viewModel::retry, enabled = !state.loading) {
                Text(
                    if (state.loading) {
                        stringResource(R.string.uimain_ellipsis)
                    } else {
                        stringResource(R.string.refresh)
                    },
                )
            }
        }

        state.menu?.let { menu ->
            AtelierCard(modifier = Modifier.fillMaxWidth(), thick = true) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = menu.meal.ifBlank { stringResource(R.string.cafeteria_default_meal) },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f),
                        )
                        PremiumBadge(text = stringResource(R.string.cafeteria_available))
                    }
                    Text(
                        stringResource(
                            R.string.cafeteria_building,
                            menu.building.ifBlank { stringResource(R.string.uimain_not_specified) },
                        ),
                    )
                    Text(
                        stringResource(
                            R.string.cafeteria_hours,
                            menu.openingHours.ifBlank { stringResource(R.string.uimain_not_specified_plural) },
                        ),
                    )
                    if (menu.date.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.cafeteria_date, menu.date),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when {
                state.loading -> LoadingBox(stringResource(R.string.cafeteria_loading_menu))

                state.error != null -> ErrorBox(
                    message = state.error ?: stringResource(R.string.error),
                    onRetry = viewModel::retry,
                )

                state.items.isEmpty() -> EmptyBox(stringResource(R.string.cafeteria_empty))

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { item ->
                        AtelierListCard(
                            onClick = { pendingItemId = item.id },
                            modifier = Modifier.fillMaxWidth(),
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
                                    Box(modifier = Modifier.weight(1f)) {
                                        CardTitle(text = item.name)
                                    }
                                    PremiumBadge(text = stringResource(R.string.cafeteria_price, item.price))
                                }
                                if (item.description.isNotBlank()) {
                                    Text(
                                        text = item.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (item.dietaryLabelsCsv.isNotBlank()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        item.dietaryLabelsCsv
                                            .split(",")
                                            .map { it.trim() }
                                            .filter { it.isNotBlank() }
                                            .forEach { PremiumBadge(text = it) }
                                    }
                                }
                                AtelierButton(
                                    onClick = { pendingItemId = item.id },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(stringResource(R.string.cafeteria_order))
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }

    pendingItemId?.let { id ->
        val dish = state.items.firstOrNull { it.id == id }
        ConfirmDialog(
            title = stringResource(R.string.cafeteria_confirm_order_title),
            message = stringResource(
                R.string.cafeteria_confirm_order_message,
                dish?.name ?: id,
                dish?.price ?: 0.0,
            ),
            confirmLabel = stringResource(R.string.cafeteria_reserve),
            onConfirm = {
                viewModel.reserve(id)
                pendingItemId = null
            },
            onDismiss = { pendingItemId = null },
        )
    }

    state.message?.let { message ->
        InfoDialog(
            title = stringResource(
                if (state.alreadyReserved) {
                    R.string.cafeteria_already_reserved_title
                } else {
                    R.string.cafeteria_order_confirmed
                }
            ),
            message = message,
            onDismiss = viewModel::consumeMessage,
        )
    }
}
