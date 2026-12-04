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

    // Chỉ người liên hệ đã đăng nhập mới nhận thêm lời mời; BE vẫn kiểm tra lại vai trò
    private val _uiState = MutableStateFlow(
        if (userRole == UserRole.CONTACT) VerifyContactUiState()
        else VerifyContactUiState(
            isAccessDenied = true,
            errorMessage = "Bạn không có quyền truy cập chức năng này theo vai trò hiện tại."
        )
    )
    val uiState: StateFlow<VerifyContactUiState> = _uiState.asStateFlow()

    fun onOtpChange(newOtp: String) {
        if (newOtp.length <= 6 && newOtp.all { it.isDigit() }) {
            _uiState.update { it.copy(otp = newOtp, errorMessage = null) }
        }
    }

    fun confirmVerify() {
        val state = _uiState.value
        if (state.isAccessDenied || state.isLoading) return

        if (!state.isOtpComplete) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập đủ 6 chữ số mã lời mời.") }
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
                        errorMessage = result.exceptionOrNull()?.message ?: "Mã lời mời không đúng hoặc đã hết hạn."
                    )
                }
            }
        }
    }
}
