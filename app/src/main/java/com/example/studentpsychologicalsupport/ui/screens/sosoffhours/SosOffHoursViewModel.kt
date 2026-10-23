package com.example.studentpsychologicalsupport.ui.screens.sosoffhours

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.domain.model.SosStatus
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SosRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý màn hình 6.3 sosoffhours (SOS - Ngoài giờ phục vụ).
 */
class SosOffHoursViewModel(
    private val repository: SosRepository,
    private val currentUserRole: UserRole = UserRole.STUDENT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(SosOffHoursUiState())
    val uiState: StateFlow<SosOffHoursUiState> = _uiState.asStateFlow()

    init {
        loadSosEvent()
    }

    fun loadSosEvent(eventId: String = "CURRENT_SOS") {
        viewModelScope.launch(dispatcher) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getSosEvent(eventId = eventId, role = currentUserRole)
            result.onSuccess { event ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        event = event,
                        noteInput = event.supplementaryNote ?: ""
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Không thể tải thông tin ca trực."
                    )
                }
            }
        }
    }

    fun onNoteChanged(note: String) {
        _uiState.update { it.copy(noteInput = note) }
    }

    fun submitNote() {
        val eventId = _uiState.value.event?.id ?: return
        val note = _uiState.value.noteInput.trim()
        if (note.isEmpty()) return

        viewModelScope.launch(dispatcher) {
            _uiState.update { it.copy(isNoteSubmitting = true, errorMessage = null) }
            val result = repository.sendSupplementaryNote(
                eventId = eventId,
                note = note,
                role = currentUserRole
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isNoteSubmitting = false,
                        isNoteSaved = true,
                        userMessage = "Đã lưu lời nhắn cho ca trực tiếp theo."
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isNoteSubmitting = false,
                        errorMessage = throwable.message ?: "Không thể gửi lời nhắn."
                    )
                }
            }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
