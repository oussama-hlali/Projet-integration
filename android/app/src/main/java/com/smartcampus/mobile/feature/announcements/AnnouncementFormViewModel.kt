package com.smartcampus.mobile.feature.announcements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.repository.SmartCampusRepository
import com.smartcampus.mobile.core.util.AppStrings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AnnouncementFormViewModel(
    private val repository: SmartCampusRepository,
    private val announcementId: String,
) : ViewModel() {

    private val _state = MutableStateFlow(AnnouncementFormUiState())
    val state: StateFlow<AnnouncementFormUiState> = _state.asStateFlow()

    init {
        val editing = announcementId != "new"
        _state.value = _state.value.copy(
            announcementId = announcementId,
            isEdit = editing,
        )
        if (editing) {
            load()
        }
    }

    fun onTitleChange(value: String) = update { copy(title = value, error = null) }

    fun onBodyChange(value: String) = update { copy(body = value, error = null) }

    fun onCategoryChange(value: String) = update { copy(category = value, error = null) }

    fun togglePinned() = update { copy(pinned = !pinned, error = null) }

    fun save() {
        val current = _state.value
        if (current.title.isBlank()) {
            _state.value = current.copy(error = AppStrings.get(R.string.announcement_error_title_required))
            return
        }
        if (current.body.isBlank()) {
            _state.value = current.copy(error = AppStrings.get(R.string.announcement_error_body_required))
            return
        }

        val body = mapOf<String, Any>(
            "title" to current.title.trim(),
            "body" to current.body.trim(),
            "category" to current.category.trim(),
            "pinned" to current.pinned,
        )

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                if (current.isEdit) {
                    repository.updateAnnouncement(current.announcementId, body)
                } else {
                    repository.createAnnouncement(body)
                }
                _state.value = _state.value.copy(
                    loading = false,
                    message = AppStrings.get(
                        if (current.isEdit) R.string.announcement_updated else R.string.announcement_created,
                    ),
                    navigateTo = "announcements",
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: AppStrings.get(R.string.announcement_error_save),
                )
            }
        }
    }

    fun consumeNavigation() {
        _state.value = _state.value.copy(navigateTo = null)
    }

    private fun update(block: AnnouncementFormUiState.() -> AnnouncementFormUiState) {
        _state.value = _state.value.block()
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val announcement = repository.announcement(announcementId)
                _state.value = _state.value.copy(
                    loading = false,
                    title = announcement.title,
                    body = announcement.body,
                    category = announcement.category,
                    pinned = announcement.pinned,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: AppStrings.get(R.string.announcement_error_load_one),
                )
            }
        }
    }
}
