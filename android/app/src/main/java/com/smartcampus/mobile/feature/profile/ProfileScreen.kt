package com.smartcampus.mobile.feature.profile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.InfoDialog
import com.smartcampus.mobile.core.ui.components.LoadingBox
import com.smartcampus.mobile.core.ui.components.SectionTitle
import com.smartcampus.mobile.core.ui.components.AtelierButton
import com.smartcampus.mobile.core.ui.components.AtelierOutlinedButton
import com.smartcampus.mobile.core.ui.components.CardTitle

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val requestNotifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> viewModel.setNotificationsEnabled(granted) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CardTitle(text = stringResource(R.string.profile_title))

        if (state.loading) {
            LoadingBox(stringResource(R.string.uimain_loading_profile))
        } else {
            Text(
                state.name.ifBlank { stringResource(R.string.profile_default_user) },
                style = MaterialTheme.typography.titleMedium,
            )
            Text(state.email)
            Text(stringResource(R.string.profile_role, state.role))

            Spacer(Modifier.height(4.dp))

            SectionTitle(stringResource(R.string.profile_theme))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AtelierOutlinedButton(onClick = { viewModel.setTheme("SYSTEM") }) {
                    Text(stringResource(R.string.profile_theme_system))
                }
                AtelierOutlinedButton(onClick = { viewModel.setTheme("LIGHT") }) {
                    Text(stringResource(R.string.profile_theme_light))
                }
                AtelierOutlinedButton(onClick = { viewModel.setTheme("DARK") }) {
                    Text(stringResource(R.string.profile_theme_dark))
                }
            }
            Text(
                stringResource(R.string.profile_theme_selected, state.theme),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(4.dp))

            SectionTitle(stringResource(R.string.profile_language))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AtelierOutlinedButton(onClick = { viewModel.setLanguage("FR") }) {
                    Text(stringResource(R.string.profile_language_fr))
                }
                AtelierOutlinedButton(onClick = { viewModel.setLanguage("EN") }) {
                    Text(stringResource(R.string.profile_language_en))
                }
            }
            Text(
                stringResource(R.string.profile_language_saved, state.language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(4.dp))

            SectionTitle(stringResource(R.string.uimain_notifications))
            AtelierOutlinedButton(
                onClick = {
                    if (state.notificationsEnabled) {
                        viewModel.setNotificationsEnabled(false)
                    } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        viewModel.setNotificationsEnabled(true)
                    } else {
                        requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(
                        if (state.notificationsEnabled) {
                            R.string.profile_notifications_on
                        } else {
                            R.string.profile_notifications_off
                        },
                    ),
                )
            }

            Spacer(Modifier.height(4.dp))

            AtelierButton(
                onClick = viewModel::sendTestNotification,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.profile_send_test))
            }

            AtelierOutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.back))
            }
        }
    }

    state.infoMessage?.let { message ->
        InfoDialog(
            title = stringResource(R.string.profile_dialog_title),
            message = message,
            onDismiss = viewModel::consumeInfo,
        )
    }
}
