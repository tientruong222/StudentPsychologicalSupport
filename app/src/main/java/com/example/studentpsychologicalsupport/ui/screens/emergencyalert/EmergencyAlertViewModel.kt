package com.example.studentpsychologicalsupport.ui.screens.emergencyalert

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSafeContactRepository
import com.example.studentpsychologicalsupport.domain.model.AlertResponseChoice
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SafeContactRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel xử lý phản hồi yêu cầu liên hệ khẩn cấp (Screen 5.5).
 * Vai trò bắt buộc: [UserRole.CONTACT].
 */
class EmergencyAlertViewModel(
    private val alertId: String = "al-01",
    private val repository: SafeContactRepository = RemoteSafeContactRepository(),
    private val userRole: UserRole = UserRole.CONTACT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmergencyAlertUiState(alertId = alertId, isLoading = true))
    val uiState: StateFlow<EmergencyAlertUiState> = _uiState.asStateFlow()

    init {
        loadAlert()
    }

    fun loadAlert() = loadAlert(silent = false)

    fun refreshAlert(silent: Boolean = true) = loadAlert(silent = silent)

    fun loadAlert(silent: Boolean) {
        if (userRole != UserRole.CONTACT) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isAccessDenied = true,
                    errorMessage = "Bạn không có quyền truy cập chức năng này theo vai trò hiện tại."
                )
            }
            return
        }

        if (!silent) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        }
        viewModelScope.launch(dispatcher) {
            val result = repository.getEmergencyAlert(alertId, userRole)
            if (result.isSuccess) {
                val loaded = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        alert = loaded,
                        // Tô sẵn câu trả lời và trạng thái xác nhận từ server
                        selectedChoice = it.selectedChoice ?: loaded?.canHelp?.let { help ->
                            if (help) AlertResponseChoice.CAN_SUPPORT else AlertResponseChoice.CANNOT_SUPPORT
                        },
                        isConfirmedReceived = it.isConfirmedReceived || loaded?.isAcknowledged == true || loaded?.canHelp != null,
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update { state ->
                    if (silent && state.alert != null) {
                        state.copy(isLoading = false)
                    } else {
                        state.copy(
                            isLoading = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Không thể tải chi tiết yêu cầu liên hệ khẩn."
                        )
                    }
                }
            }
        }
    }

    fun selectChoice(choice: AlertResponseChoice) {
        _uiState.update { it.copy(selectedChoice = choice, userMessage = null, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.respondToAlert(alertId, choice, userRole)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isConfirmedReceived = true,
                        userMessage = "Đã ghi nhận phản hồi của bạn."
                    )
                }
                refreshAlert(silent = true)
            } else {
                _uiState.update {
                    it.copy(
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể gửi phản hồi cảnh báo."
                    )
                }
            }
        }
    }

    fun confirmReceived() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.acknowledgeAlert(alertId, userRole)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isConfirmedReceived = true,
                        userMessage = "Đã xác nhận tiếp nhận thông tin cảnh báo."
                    )
                }
                refreshAlert(silent = true)
            } else {
                _uiState.update {
                    it.copy(
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể xác nhận tiếp nhận cảnh báo."
                    )
                }
            }
        }
    }

    fun onDialerUnavailable(phone: String) {
        _uiState.update {
            it.copy(
                errorMessage = "Thiết bị không có ứng dụng gọi điện. Vui lòng gọi trực tiếp số: $phone"
            )
        }
    }

    fun dismissUserMessage() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
