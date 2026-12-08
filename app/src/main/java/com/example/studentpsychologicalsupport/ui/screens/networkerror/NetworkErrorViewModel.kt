package com.example.studentpsychologicalsupport.ui.screens.networkerror

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSettingsRepository
import com.example.studentpsychologicalsupport.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel kiểm tra trạng thái hệ thống và lỗi kết nối mạng (Màn 7.5 networkerror).
 * Dùng chung cho toàn hệ thống (Common).
 */
class NetworkErrorViewModel(
    private val repository: SettingsRepository = RemoteSettingsRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(NetworkErrorUiState(isChecking = true))
    val uiState: StateFlow<NetworkErrorUiState> = _uiState.asStateFlow()

    init {
        checkStatus()
    }

    fun checkStatus() {
        _uiState.update { it.copy(isChecking = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.checkSystemStatus()
            if (result.isSuccess) {
                val data = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isChecking = false,
                        report = data,
                        countdownSeconds = data?.retryAfterSeconds ?: 8,
                        isConnected = data?.isConnected ?: false,
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isChecking = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể kết nối đến máy chủ chẩn đoán."
                    )
                }
            }
        }
    }

    fun retryConnection() {
        checkStatus()
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
