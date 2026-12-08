package com.example.studentpsychologicalsupport.ui.screens.resetpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteAuthRepository
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý logic và trạng thái màn hình Đặt lại mật khẩu mới (1.6).
 */
class ResetPasswordViewModel(
    private val email: String = "",
    private val repository: AuthRepository = RemoteAuthRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResetPasswordUiState(email = email))
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    fun onNewPasswordChange(newPassword: String) {
        _uiState.update { it.copy(newPassword = newPassword, errorMessage = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, errorMessage = null) }
    }

    fun toggleNewPasswordVisibility() {
        _uiState.update { it.copy(isNewPasswordVisible = !it.isNewPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun onLogoutAllDevicesChange(checked: Boolean) {
        _uiState.update { it.copy(logoutAllDevices = checked) }
    }

    fun resetPassword(onSuccess: () -> Unit = {}) {
        val current = _uiState.value
        val pass = current.newPassword
        val confirm = current.confirmPassword

        if (pass.length !in 8..72) {
            _uiState.update { it.copy(errorMessage = "Mật khẩu phải từ 8 đến 72 ký tự.") }
            return
        }
        if (!pass.any { it.isUpperCase() } || !pass.any { it.isLowerCase() } || !pass.any { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "Mật khẩu phải có ít nhất 1 chữ hoa, 1 chữ thường và 1 chữ số.") }
            return
        }

        if (pass != confirm) {
            _uiState.update { it.copy(errorMessage = "Mật khẩu xác nhận chưa khớp, bạn vui lòng kiểm tra lại nhé.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.resetPassword(
                email = current.email,
                newPassword = pass,
                logoutAllDevices = current.logoutAllDevices
            )
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = true,
                        successMessage = "Đổi mật khẩu thành công! Bạn có thể đăng nhập lại an toàn."
                    )
                }
                onSuccess()
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message
                            ?: "Đặt lại mật khẩu thất bại. Vui lòng thử lại."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
