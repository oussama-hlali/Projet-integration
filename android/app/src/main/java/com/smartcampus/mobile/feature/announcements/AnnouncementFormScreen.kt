package com.smartcampus.mobile.feature.announcements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.AtelierOutlinedButton
import com.smartcampus.mobile.core.ui.components.WebOutlinedTextField as OutlinedTextField
import com.smartcampus.mobile.core.ui.components.CardTitle

@Composable
fun AnnouncementFormScreen(
    viewModel: AnnouncementFormViewModel,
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
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AtelierOutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.back))
        }

        CardTitle(
            text = stringResource(
                if (state.isEdit) R.string.announcement_edit_title else R.string.announcement_new,
            ),
        )

        OutlinedTextField(
            value = state.title,
            onValueChange = viewModel::onTitleChange,
            label = { Text(stringResource(R.string.announcement_field_title)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.body,
            onValueChange = viewModel::onBodyChange,
            label = { Text(stringResource(R.string.announcement_field_body)) },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.category,
            onValueChange = viewModel::onCategoryChange,
            label = { Text(stringResource(R.string.announcement_field_category)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        val pinnedLabel = stringResource(
            if (state.pinned) R.string.announcement_yes else R.string.announcement_no,
        )
        AtelierOutlinedButton(
            onClick = viewModel::togglePinned,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.announcement_pinned_label, pinnedLabel))
        }

        if (state.error != null) {
            Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
        }
        if (state.message != null) {
            Text(state.message ?: "")
        }

        AtelierButton(
            onClick = viewModel::save,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (state.loading) {
                    stringResource(R.string.announcement_saving)
                } else {
                    stringResource(R.string.save)
                },
            )
        }

        Spacer(Modifier.height(4.dp))
    }
}
