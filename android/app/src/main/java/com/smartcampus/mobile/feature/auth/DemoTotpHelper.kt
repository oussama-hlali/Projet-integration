package com.smartcampus.mobile.feature.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.components.AtelierButton
import com.smartcampus.mobile.core.util.Totp
import kotlinx.coroutines.delay

/**
 * Helper de démo : calque le code TOTP courant depuis le secret renvoyé par
 * `/auth/mfa/setup`. Aucun secret n'est écrit sur l'appareil et aucune
 * application d'authentification n'est nécessaire pour la démo.
 */
@Composable
fun DemoTotpHelper(
    secret: String,
    modifier: Modifier = Modifier,
    onUseCode: ((String) -> Unit)? = null,
) {
    var code by remember { mutableStateOf("") }

    LaunchedEffect(secret) {
        if (secret.isBlank()) {
            code = ""
        } else {
            while (true) {
                code = Totp.currentCode(secret)
                delay(1_000L)
            }
        }
    }

    if (secret.isBlank()) return

    Text(
        text = stringResource(R.string.demo_code, code),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
    Text(
        text = stringResource(R.string.demo_renewed),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = stringResource(
            R.string.demo_accounts,
            DemoAccounts.STUDENT_EMAIL,
            DemoAccounts.ADMIN_EMAIL,
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (onUseCode != null) {
        AtelierButton(
            onClick = { onUseCode(code) },
            enabled = code.length == 6,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.demo_use_code))
        }
    }
}
