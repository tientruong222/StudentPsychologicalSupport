package com.example.studentpsychologicalsupport.ui.screens.changepassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSettingsRepository
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel xử lý đổi mật khẩu tài khoản sinh viên (Màn 7.2 changepassword).
 * Vai trò bắt buộc: [UserRole.STUDENT].
 */
class ChangePasswordViewModel(
    private val repository: SettingsRepository = RemoteSettingsRepository(),
    private val userRole: UserRole = UserRole.STUDENT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

    fun onCurrentPasswordChange(value: String) {
        _uiState.update { it.copy(currentPassword = value, currentPasswordError = null) }
    }

    fun onNewPasswordChange(value: String) {
        val score = calculatePasswordStrength(value)
        _uiState.update {
            it.copy(
                newPassword = value,
                passwordStrengthScore = score,
                newPasswordError = null
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
    }

    fun toggleCurrentPasswordVisibility() {
        _uiState.update { it.copy(currentPasswordVisible = !it.currentPasswordVisible) }
    }

    fun toggleNewPasswordVisibility() {
        _uiState.update { it.copy(newPasswordVisible = !it.newPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
    }

    private fun calculatePasswordStrength(password: String): Int {
        var score = 0
        if (password.length >= 8) score++
        if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() } || password.any { !it.isLetterOrDigit() }) score++
        return score
    }

    fun submitChangePassword() {
        if (userRole != UserRole.STUDENT) {
            _uiState.update {
                it.copy(
                    isAccessDenied = true,
                    errorMessage = "Chỉ sinh viên mới có quyền đổi mật khẩu."
                )
            }
            return
        }

        val state = _uiState.value
        val current = state.currentPassword
        val newPass = state.newPassword
        val confirm = state.confirmPassword

        var hasError = false
        var currentErr: String? = null
        var newErr: String? = null
        var confirmErr: String? = null

        if (current.isBlank()) {
            currentErr = "Vui lòng nhập mật khẩu hiện tại."
            hasError = true
        }

        if (newPass.length < 8 || newPass.length > 72) {
            newErr = "Mật khẩu mới phải từ 8 đến 72 ký tự."
            hasError = true
        } else if (!newPass.any { it.isUpperCase() } || !newPass.any { it.isLowerCase() } || !newPass.any { it.isDigit() }) {
            newErr = "Mật khẩu mới phải có ít nhất 1 chữ hoa, 1 chữ thường và 1 chữ số."
            hasError = true
        } else if (newPass == current) {
            newErr = "Mật khẩu mới phải khác mật khẩu hiện tại."
            hasError = true
        }

        if (confirm != newPass) {
            confirmErr = "Mật khẩu xác nhận không khớp."
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    currentPasswordError = currentErr,
                    newPasswordError = newErr,
                    confirmPasswordError = confirmErr
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null,
                currentPasswordError = null,
                newPasswordError = null,
                confirmPasswordError = null
            )
        }

        viewModelScope.launch(dispatcher) {
            val result = repository.changePassword(
                currentPass = current,
                newPass = newPass,
                confirmPass = confirm,
                role = userRole
            )

            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = true,
                        successMessage = "Đổi mật khẩu thành công!",
                        currentPassword = "",
                        newPassword = "",
                        confirmPassword = "",
                        passwordStrengthScore = 0
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Lỗi khi đổi mật khẩu."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
