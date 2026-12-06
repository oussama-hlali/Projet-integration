package com.smartcampus.mobile.feature.rooms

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
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.AtelierListCard
import com.smartcampus.mobile.core.ui.components.AtelierSearchBar
import com.smartcampus.mobile.core.ui.components.BadgeRow
import com.smartcampus.mobile.core.ui.components.CardMeta
import com.smartcampus.mobile.core.ui.components.CardTitle
import com.smartcampus.mobile.core.ui.components.CountLabel
import com.smartcampus.mobile.core.ui.components.EmptyBox
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.ScreenHeader
import com.smartcampus.mobile.core.ui.components.statusAccent

@Composable
fun RoomsScreen(
    viewModel: RoomsViewModel,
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
            .padding(horizontal = 20.dp),
    ) {
        ScreenHeader(
            eyebrow = stringResource(R.string.atelier_eyebrow_rooms),
            title = stringResource(R.string.rooms_title),
            subtitle = stringResource(R.string.atelier_rooms_subtitle),
        )

        Spacer(Modifier.height(16.dp))

        AtelierSearchBar(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            placeholder = stringResource(R.string.rooms_search_hint),
            onSearch = viewModel::search,
            enabled = !state.loading,
            searchContentDescription = stringResource(R.string.search),
        )

        Spacer(Modifier.height(18.dp))

        when {
            state.loading -> LoadingBox(stringResource(R.string.rooms_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.items.isEmpty() -> EmptyBox(stringResource(R.string.rooms_empty))

            else -> {
                CountLabel(pluralStringResource(R.plurals.atelier_results, state.items.size, state.items.size))
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.items, key = { it.id }) { room ->
                        AtelierListCard(
                            onClick = { viewModel.openRoom(room.id) },
                            accent = statusAccent(room.status),
                            leadingIcon = Icons.Outlined.MeetingRoom,
                        ) {
                            CardTitle(room.name)
                            CardMeta(stringResource(R.string.rooms_building, room.buildingId))
                            BadgeRow {
                                PremiumBadge(text = room.status)
                                PremiumBadge(text = stringResource(R.string.rooms_capacity, room.capacity))
                                if (room.type.isNotBlank()) {
                                    PremiumBadge(text = stringResource(R.string.rooms_type, room.type))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
