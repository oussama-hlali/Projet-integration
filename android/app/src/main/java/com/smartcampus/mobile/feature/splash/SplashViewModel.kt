package com.smartcampus.mobile.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcampus.mobile.core.datastore.UserPreferences
import com.smartcampus.mobile.feature.auth.AuthRepository
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Same timing as the web splash: automatic hand-over after 8 seconds. */
private const val AUTO_ENTER_MS = 8000L
private const val SESSION_GRACE_MS = 300L

data class SplashUiState(
    val ready: Boolean = false,
    val authenticated: Boolean = false,
    val leaving: Boolean = false,
)

/**
 * Strict MVVM: the screen only renders this state and forwards the ENTER click.
 * The repository and DataStore stay outside the Composable.
 */
class SplashViewModel(
    private val repository: AuthRepository,
    private val prefs: UserPreferences,
) : ViewModel() {

    private val _state = MutableStateFlow(SplashUiState())
    val state: StateFlow<SplashUiState> = _state.asStateFlow()

    private var sessionCheck: Deferred<Boolean>? = null

    init {
        viewModelScope.launch {
            // La vérification de session se fait en parallèle : si le serveur est
            // lent, elle ne doit jamais bloquer le splash ni le bouton ENTER.
            sessionCheck = async {
                if (prefs.sessionHint()) {
                    repository.refreshIfNeeded() != null
                } else {
                    false
                }
            }

            delay(AUTO_ENTER_MS)
            // On ne attend la session qu'un court instant : au-delà, on part
            // sur le login plutôt que de rester sur l'animation qui tourne.
            val authenticated = withTimeoutOrNull(SESSION_GRACE_MS) {
                sessionCheck?.await() ?: false
            } ?: false
            finish(authenticated)
        }
    }

    /** ENTER mène toujours à l'écran de connexion, sans attendre le réseau. */
    fun enter() {
        sessionCheck?.cancel()
        finish(authenticated = false)
    }

    private fun finish(authenticated: Boolean) {
        if (_state.value.ready) {
            return
        }
        _state.value = SplashUiState(
            ready = true,
            authenticated = authenticated,
            leaving = true,
        )
    }
}
