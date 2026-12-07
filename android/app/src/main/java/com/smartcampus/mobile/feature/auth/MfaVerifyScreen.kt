package com.smartcampus.mobile.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.AtelierCard
import com.smartcampus.mobile.core.ui.components.AtelierButton
import com.smartcampus.mobile.core.ui.components.WebOutlinedTextField as OutlinedTextField

@Composable
fun MfaVerifyScreen(viewModel: AuthViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var code by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        AtelierCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.mfa_verify_title), style = MaterialTheme.typography.titleLarge)

                DemoTotpHelper(secret = state.setupSecret) { generated ->
                    code = generated
                }

                if (state.setupSecret.isBlank() && DemoAccounts.isDemo(state.email)) {
                    AtelierButton(
                        onClick = viewModel::resetDemoMfa,
                        enabled = !state.loading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            stringResource(
                                if (state.loading) R.string.mfa_resetting else R.string.mfa_reset_demo_qr,
                            ),
                        )
                    }
                }

                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text(stringResource(R.string.mfa_code_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.error != null) {
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
                }

                AtelierButton(
                    onClick = { viewModel.verify(code) },
                    enabled = !state.loading && code.length >= 6,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        stringResource(
                            if (state.loading) R.string.mfa_verifying else R.string.mfa_verify,
                        ),
                    )
                }
            }
        }
    }
}
