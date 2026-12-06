package com.smartcampus.mobile.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.LoginUiState
import com.smartcampus.mobile.core.util.AppStrings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel simple : il garde l’état de l’écran et appelle le repository.
 */
class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onFullNameChange(value: String) {
        _state.value = _state.value.copy(fullName = value, error = null)
    }

    fun onEmailChange(value: String) {
        _state.value = _state.value.copy(email = value, error = null)
    }

    fun onPasswordChange(value: String) {
        _state.value = _state.value.copy(password = value, error = null)
    }

    /** Inscription réelle via POST /auth/register, puis retour au login. */
    fun register() {
        val current = _state.value
        if (current.fullName.isBlank() || current.email.isBlank() || current.password.isBlank()) {
            _state.value = current.copy(
                error = AppStrings.get(R.string.signup_fields_required)
            )
            return
        }

        viewModelScope.launch {
            _state.value = current.copy(loading = true, error = null, infoMessage = null)
            try {
                repository.register(current.fullName, current.email, current.password)
                _state.value = _state.value.copy(
                    loading = false,
                    password = "",
                    infoMessage = AppStrings.get(R.string.signup_created),
                    navigateTo = "login",
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: AppStrings.get(R.string.auth_error_register),
                )
            }
        }
    }

    fun consumeInfo() {
        _state.value = _state.value.copy(infoMessage = null)
    }

    fun login() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)

            try {
                val challenge = repository.login(
                    _state.value.email,
                    _state.value.password
                )

                _state.value = _state.value.copy(
                    loading = false,
                    challengeId = challenge.challengeId,
                    setupRequired = challenge.setupRequired,
                    navigateTo = if (challenge.setupRequired) "mfa_setup" else "mfa_verify"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: AppStrings.get(R.string.auth_error_login)
                )
            }
        }
    }

    fun loadSetup() {
        val challengeId = _state.value.challengeId ?: return

        viewModelScope.launch {
            try {
                val setup = repository.mfaSetup(challengeId)
                _state.value = _state.value.copy(
                    setupSecret = setup.secret,
                    setupUri = setup.otpauthUri
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: AppStrings.get(R.string.auth_error_setup)
                )
            }
        }
    }

    /**
     * Helper démo : désinscrit le compte puis recharge un nouveau secret QR.
     * Le backend refuse les comptes non démo, on filtre aussi côté UI.
     */
    fun resetDemoMfa() {
        val current = _state.value
        val challengeId = current.challengeId ?: return
        if (!DemoAccounts.isDemo(current.email)) return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                repository.resetDemoMfa(challengeId)
                val setup = repository.mfaSetup(challengeId)
                _state.value = _state.value.copy(
                    loading = false,
                    setupRequired = true,
                    setupSecret = setup.secret,
                    setupUri = setup.otpauthUri,
                    navigateTo = "mfa_setup"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: AppStrings.get(R.string.auth_error_reset)
                )
            }
        }
    }

    fun goToVerify() {
        _state.value = _state.value.copy(navigateTo = "mfa_verify")
    }

    fun verify(code: String) {
        val challengeId = _state.value.challengeId ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)

            try {
                repository.verifyMfa(challengeId, code.trim())
                _state.value = _state.value.copy(
                    loading = false,
                    navigateTo = "home"
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: AppStrings.get(R.string.auth_error_invalid_code)
                )
            }
        }
    }

    fun consumeNavigation() {
        _state.value = _state.value.copy(navigateTo = null)
    }
}
