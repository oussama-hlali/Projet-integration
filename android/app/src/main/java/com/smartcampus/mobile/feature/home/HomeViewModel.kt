package com.smartcampus.mobile.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcampus.mobile.core.datastore.UserPreferences
import com.smartcampus.mobile.feature.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

data class HomeUiState(
    val userId: String = "",
    val email: String = "",
    val role: String = "",
    val loading: Boolean = true,
    val error: String? = null,
    val navigateTo: String? = null,
)

/** L’écran d’accueil ne touche ni au repository ni à DataStore : tout passe ici. */
class HomeViewModel(
    private val repository: AuthRepository,
    private val prefs: UserPreferences,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    /** Relit les préférences à chaque retour sur l’accueil. */
    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                _state.value = _state.value.copy(
                    userId = prefs.userId().orEmpty(),
                    email = prefs.userEmail().orEmpty(),
                    role = prefs.role(),
                    loading = false,
                )
            } catch (_: IOException) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = "Impossible de lire votre profil. Réessayez.",
                )
            }
        }
    }

    fun openHome() {
        _state.value = _state.value.copy(navigateTo = "home")
    }

    fun openRooms() {
        _state.value = _state.value.copy(navigateTo = "rooms")
    }

    fun openReservations() {
        _state.value = _state.value.copy(navigateTo = "reservations")
    }

    fun openEvents() {
        _state.value = _state.value.copy(navigateTo = "events")
    }

    fun openAnnouncements() {
        _state.value = _state.value.copy(navigateTo = "announcements")
    }

    fun openNotifications() {
        _state.value = _state.value.copy(navigateTo = "notifications")
    }

    fun openCafeteria() {
        _state.value = _state.value.copy(navigateTo = "cafeteria")
    }

    fun openOrders() {
        _state.value = _state.value.copy(navigateTo = "orders")
    }

    fun openLostFound() {
        _state.value = _state.value.copy(navigateTo = "lost_found")
    }

    fun openProfile() {
        _state.value = _state.value.copy(navigateTo = "profile")
    }

    fun logout() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            repository.logout()
            _state.value = _state.value.copy(loading = false, navigateTo = "login")
        }
    }

    fun consumeNavigation() {
        _state.value = _state.value.copy(navigateTo = null)
    }
}
