package com.example.studentpsychologicalsupport.ui.screens.verifycontact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSafeContactRepository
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
 * ViewModel quản lý xác minh người liên hệ an toàn bằng OTP (Screen 5.3).
 * Vai trò bắt buộc: [UserRole.CONTACT].
 */
class VerifyContactViewModel(
    private val repository: SafeContactRepository = RemoteSafeContactRepository(),
    private val userRole: UserRole = UserRole.CONTACT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerifyContactUiState(isLoading = true))
    val uiState: StateFlow<VerifyContactUiState> = _uiState.asStateFlow()

    init {
        loadDetails()
    }

    fun loadDetails() {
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

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.getInvitationDetails(userRole)
            if (result.isSuccess) {
                val details = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        studentName = details?.studentName ?: "Sinh viên",
                        maskedPhone = details?.maskedPhone ?: "09••••• [3 số cuối]",
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể tải thông tin lời mời."
                    )
                }
            }
        }
    }

    fun onOtpChange(newOtp: String) {
        if (newOtp.length <= 6 && newOtp.all { it.isDigit() }) {
            _uiState.update { it.copy(otp = newOtp, errorMessage = null) }
        }
    }

    fun resendOtp() {
        _uiState.update { it.copy(userMessage = "Mã OTP mới đã được gửi lại.") }
    }

    fun confirmVerify() {
        val state = _uiState.value
        if (state.isAccessDenied) return

        if (!state.isOtpComplete) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập đủ 6 chữ số mã OTP.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.verifyContactOtp(state.otp, userRole)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isVerifiedSuccess = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Xác minh mã OTP thất bại."
                    )
                }
            }
        }
    }

    fun rejectInvitation() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.rejectInvitation(userRole)
            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isRejectedSuccess = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Từ chối lời mời thất bại."
                    )
                }
            }
        }
    }

    fun dismissUserMessage() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
