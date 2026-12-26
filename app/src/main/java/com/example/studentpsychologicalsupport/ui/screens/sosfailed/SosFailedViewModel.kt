package com.example.studentpsychologicalsupport.ui.screens.sosfailed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSosRepository
import com.example.studentpsychologicalsupport.domain.model.SosEvent
import com.example.studentpsychologicalsupport.domain.model.UnauthorizedSosException
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SosRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý màn hình 6.2 sosfailed (SOS - Chưa gửi được).
 */
class SosFailedViewModel(
    private val repository: SosRepository,
    private val currentUserRole: UserRole = UserRole.STUDENT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main,
    initialIsUnauthorized: Boolean = false
) : ViewModel() {

    private val _uiState = MutableStateFlow(SosFailedUiState(isUnauthorized = initialIsUnauthorized))
    val uiState: StateFlow<SosFailedUiState> = _uiState.asStateFlow()

    /** Chờ lượt gửi lại chạy nền thành công để màn hình tự chuyển; dừng khi màn hình đóng. */
    suspend fun awaitAutoResend(intervalMillis: Long = 2_000L) {
        val remoteRepo = repository as? RemoteSosRepository ?: return
        while (!_uiState.value.isSuccess) {
            delay(intervalMillis)
            remoteRepo.findAutoResentSos()?.let(::markSent)
        }
    }

    private fun markSent(event: SosEvent) {
        _uiState.update {
            it.copy(
                isRetrying = false,
                isSuccess = true,
                isUnauthorized = false,
                event = event,
                userMessage = "Gửi lại SOS thành công!"
            )
        }
    }

    fun retrySos(onSuccess: (SosEvent) -> Unit = {}) {
        viewModelScope.launch(dispatcher) {
            _uiState.update { it.copy(isRetrying = true, errorMessage = null) }
            val result = repository.retrySos(role = currentUserRole)
            result.onSuccess { event ->
                markSent(event)
                onSuccess(event)
            }.onFailure { throwable ->
                val isAuthError = throwable is UnauthorizedSosException
                _uiState.update {
                    it.copy(
                        isRetrying = false,
                        isUnauthorized = isAuthError,
                        errorMessage = throwable.message ?: "Vẫn chưa thể kết nối mạng. Vui lòng bấm gọi khẩn cấp bên dưới."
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
