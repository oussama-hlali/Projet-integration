package com.smartcampus.mobile.feature.lostfound

import android.app.Activity
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.AtelierButton
import com.smartcampus.mobile.core.ui.components.AtelierCard
import com.smartcampus.mobile.core.ui.components.AtelierOutlinedButton
import com.smartcampus.mobile.core.ui.components.EmptyBox
import com.smartcampus.mobile.core.ui.components.ErrorBox
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.MapLink
import com.smartcampus.mobile.core.ui.components.PremiumBadge
import com.smartcampus.mobile.core.ui.components.SectionTitle
import com.smartcampus.mobile.core.ui.components.WebOutlinedTextField as OutlinedTextField
import com.smartcampus.mobile.feature.camera.CameraCaptureActivity
import com.smartcampus.mobile.feature.camera.CameraIntents

@Composable
fun LostFoundScreen(
    viewModel: LostFoundViewModel,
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
        SectionTitle(text = stringResource(R.string.lostfound_title))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            AtelierOutlinedButton(onClick = { viewModel.setStatus(null) }) {
                Text(stringResource(R.string.lostfound_filter_all))
            }
            AtelierOutlinedButton(onClick = { viewModel.setStatus("LOST") }) {
                Text(stringResource(R.string.lostfound_filter_lost))
            }
            AtelierOutlinedButton(onClick = { viewModel.setStatus("FOUND") }) {
                Text(stringResource(R.string.lostfound_filter_found))
            }
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            label = { Text(stringResource(R.string.lostfound_search_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        AtelierOutlinedButton(onClick = viewModel::applyFilters, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.lostfound_apply_filter))
        }

        AtelierButton(onClick = viewModel::openForm, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.lostfound_publish_announcement))
        }

        state.error?.let { error ->
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        when {
            state.loading -> LoadingBox(stringResource(R.string.lostfound_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.items.isEmpty() -> EmptyBox(stringResource(R.string.lostfound_empty))

            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                items(state.items, key = { it.id }) { item ->
                    val location = item.location.ifBlank {
                        stringResource(R.string.lostfound_location_unknown)
                    }
                    AtelierCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                PremiumBadge(text = item.status)
                            }
                            Text(
                                text = stringResource(R.string.lostfound_meta, location, item.createdAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (item.photoData != null) {
                                PremiumBadge(text = stringResource(R.string.lostfound_photo_attached))
                            }
                            AtelierOutlinedButton(
                                onClick = { viewModel.openDetail(item.id) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.lostfound_view_detail))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LostFoundFormScreen(
    viewModel: LostFoundFormViewModel,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val cameraSource = stringResource(R.string.lostfound_camera_source)

    // Caméra intégrée : Intent explicite ou implicite, tous deux internes à l'app.
    val inAppCamera = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.onInAppCameraResult(
                result.data?.getStringExtra(CameraCaptureActivity.EXTRA_PHOTO_URI),
                result.data?.getStringExtra(CameraCaptureActivity.EXTRA_REQUEST_ID),
            )
        }
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        viewModel.onPhotoPicked(uri)
    }

    LaunchedEffect(state.navigateTo) {
        state.navigateTo?.let { destination ->
            onNavigate(destination)
            viewModel.consumeNavigation()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle(text = stringResource(R.string.lostfound_publish_announcement))

        OutlinedTextField(
            value = state.title,
            onValueChange = viewModel::onTitleChange,
            label = { Text(stringResource(R.string.lostfound_item_title_label)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AtelierOutlinedButton(
                onClick = { viewModel.onStatusChange("LOST") },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.lostfound_status_lost))
            }
            AtelierOutlinedButton(
                onClick = { viewModel.onStatusChange("FOUND") },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.lostfound_status_found))
            }
        }
        Text(
            text = stringResource(R.string.lostfound_selected_status, state.status),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        OutlinedTextField(
            value = state.description,
            onValueChange = viewModel::onDescriptionChange,
            label = { Text(stringResource(R.string.lostfound_description)) },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.location,
            onValueChange = viewModel::onLocationChange,
            label = { Text(stringResource(R.string.lostfound_location)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.category,
            onValueChange = viewModel::onCategoryChange,
            label = { Text(stringResource(R.string.lostfound_category)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.contactPhone,
            onValueChange = viewModel::onContactChange,
            label = { Text(stringResource(R.string.lostfound_contact_phone)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        SectionTitle(text = stringResource(R.string.lostfound_photo_section))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AtelierButton(
                onClick = {
                    inAppCamera.launch(
                        CameraIntents.explicit(context, cameraSource, state.title.trim())
                    )
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.lostfound_camera_in_app))
            }
            AtelierOutlinedButton(
                onClick = {
                    inAppCamera.launch(
                        CameraIntents.implicit(cameraSource, state.title.trim())
                    )
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.lostfound_camera_implicit))
            }
        }
        AtelierOutlinedButton(
            onClick = { pickImage.launch("image/*") },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.lostfound_gallery))
        }

        state.photoData?.let { photo ->
            PhotoPreview(photo)
            AtelierOutlinedButton(
                onClick = viewModel::removePhoto,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.lostfound_remove_photo))
            }
        }

        state.message?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.primary)
        }
        state.error?.let { error ->
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        AtelierButton(
            onClick = viewModel::publish,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (state.loading) {
                    stringResource(R.string.lostfound_publishing)
                } else {
                    stringResource(R.string.lostfound_publish_action)
                }
            )
        }

        AtelierOutlinedButton(
            onClick = {
                viewModel.consumeCameraUri()
                onBack()
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.back))
        }
    }
}

@Composable
fun LostFoundDetailScreen(
    viewModel: LostFoundDetailViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle(text = stringResource(R.string.lostfound_detail_title))

        when {
            state.loading -> LoadingBox(stringResource(R.string.lostfound_detail_loading))

            state.error != null -> ErrorBox(
                message = state.error ?: stringResource(R.string.error),
                onRetry = viewModel::retry,
            )

            state.item == null -> EmptyBox(stringResource(R.string.lostfound_detail_empty))

            else -> state.item?.let { item ->
                // Seul le contenu chargé défile : photo, actions et message restent accessibles.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AtelierCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        ) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium)
                            PremiumBadge(
                                text = stringResource(R.string.lostfound_status_label, item.status),
                            )
                            if (item.description.isNotBlank()) Text(item.description)
                            if (item.location.isNotBlank()) {
                                Text(stringResource(R.string.lostfound_location_label, item.location))
                            }
                            MapLink(item.location, modifier = Modifier.fillMaxWidth())
                            if (item.category.isNotBlank()) {
                                Text(stringResource(R.string.lostfound_category_label, item.category))
                            }
                            if (item.contactPhone.isNotBlank()) {
                                Text(stringResource(R.string.lostfound_contact_label, item.contactPhone))
                            }
                            Text(stringResource(R.string.lostfound_reactions, item.reactions))
                        }
                    }
                    item.photoData?.let { PhotoPreview(it) }
                    state.message?.let { message ->
                        Text(message, color = MaterialTheme.colorScheme.primary)
                    }

                    if (item.status != "CLAIMED") {
                        AtelierButton(onClick = viewModel::claim, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.lostfound_claim))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        AtelierOutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.back))
        }
    }
}

/** Décode la photo base64 renvoyée par le backend pour l’afficher. */
@Composable
private fun PhotoPreview(base64: String) {
    val bitmap = remember(base64) {
        try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: IllegalArgumentException) {
            null
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = stringResource(R.string.lostfound_photo_section),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
        )
    }
}
