package com.example.studentpsychologicalsupport.ui.screens.register

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel quản lý logic và trạng thái của màn hình Đăng ký tài khoản.
 * Tuân thủ AGENTS.md mục 3: Không chứa Compose, Context, hoặc View.
 */
class RegisterViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onStudentIdChange(newId: String) {
        _uiState.update { it.copy(studentId = newId, errorMessage = null) }
    }

    fun onSchoolEmailChange(newEmail: String) {
        _uiState.update { it.copy(schoolEmail = newEmail, errorMessage = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun onConfirmPasswordChange(newConfirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = newConfirmPassword, errorMessage = null) }
    }

    fun onRegisterClick() {
        if (_uiState.value.isRegisterEnabled) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            // Giai đoạn hiện tại: phục vụ phát triển giao diện với fake/dummy state
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
