package com.smartcampus.mobile.feature.cafeteria

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.datastore.UserPreferences
import com.smartcampus.mobile.core.repository.SmartCampusRepository
import com.smartcampus.mobile.core.util.AppStrings
import com.smartcampus.mobile.core.util.LocalNotifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class CafeteriaViewModel(
    private val repository: SmartCampusRepository,
    private val prefs: UserPreferences,
    private val localNotifier: LocalNotifier,
) : ViewModel() {

    private val _state = MutableStateFlow(CafeteriaUiState(loading = true))
    val state: StateFlow<CafeteriaUiState> = _state.asStateFlow()

    private var userId: String = ""

    init {
        viewModelScope.launch {
            userId = prefs.userId().orEmpty()
            if (userId.isBlank()) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = AppStrings.get(R.string.cafeteria_error_session),
                )
            } else {
                load()
            }
        }
    }

    fun retry() {
        if (userId.isBlank()) return
        load()
    }

    fun reserve(itemId: String) {
        val menu = _state.value.menu
        if (menu == null || userId.isBlank()) {
            _state.value = _state.value.copy(error = AppStrings.get(R.string.cafeteria_error_session_menu))
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                // Le backend refuse un doublon (ALREADY_RESERVED). On le détecte
                // avant l'envoi pour afficher un message clair au lieu du code brut.
                if (repository.hasReserved(menu.id, itemId, userId)) {
                    showAlreadyReserved(itemId, menu.id)
                    return@launch
                }

                val key = UUID.randomUUID().toString()
                val order = repository.reserveOrder(
                    key,
                    mapOf(
                        "menuId" to menu.id,
                        "itemId" to itemId,
                        "userId" to userId,
                    )
                )
                if (prefs.notificationsEnabled()) {
                    localNotifier.notify(
                        AppStrings.get(R.string.cafeteria_order_confirmed),
                        AppStrings.get(
                            R.string.cafeteria_notification_message,
                            order.reference,
                            order.itemName,
                        ),
                        "orders",
                    )
                }
                _state.value = _state.value.copy(
                    loading = false,
                    message = AppStrings.get(R.string.cafeteria_message_confirmed, order.reference),
                    navigateTo = "orders",
                )
            } catch (e: Exception) {
                // Course entre deux réservations : le backend peut quand même
                // répondre 409 ALREADY_RESERVED malgré la vérification above.
                if (e.message?.contains("ALREADY_RESERVED", ignoreCase = true) == true) {
                    showAlreadyReserved(itemId, menu.id)
                } else {
                    _state.value = _state.value.copy(
                        loading = false,
                        error = e.message ?: AppStrings.get(R.string.cafeteria_error_reserve),
                    )
                }
            }
        }
    }

    private suspend fun showAlreadyReserved(itemId: String, menuId: String) {
        val existing = repository.orders(userId)
            .filterNot { it.status.equals("CANCELLED", ignoreCase = true) }
            .firstOrNull { it.menuId == menuId && it.itemId == itemId }
        val dishName = _state.value.items.firstOrNull { it.id == itemId }?.name.orEmpty()
        val message = if (existing != null && existing.reference.isNotBlank()) {
            AppStrings.get(
                R.string.cafeteria_already_reserved_message,
                dishName,
                existing.reference,
            )
        } else {
            AppStrings.get(R.string.cafeteria_already_reserved_no_ref)
        }
        _state.value = _state.value.copy(
            loading = false,
            error = null,
            message = message,
            alreadyReserved = true,
            navigateTo = "orders",
        )
    }

    fun consumeNavigation() {
        _state.value = _state.value.copy(navigateTo = null)
    }

    fun consumeMessage() {
        _state.value = _state.value.copy(message = null, alreadyReserved = false)
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val menuDto = repository.latestMenu()
                if (menuDto == null) {
                    _state.value = _state.value.copy(
                        loading = false,
                        menu = null,
                        items = emptyList(),
                        error = null,
                    )
                    return@launch
                }
                val menu = menuDto.toUi()
                val items = repository.menuItems(menu.id).map { it.toUi() }
                _state.value = _state.value.copy(
                    loading = false,
                    menu = menu,
                    items = items,
                    error = null,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: AppStrings.get(R.string.cafeteria_error_load),
                )
            }
        }
    }
}
