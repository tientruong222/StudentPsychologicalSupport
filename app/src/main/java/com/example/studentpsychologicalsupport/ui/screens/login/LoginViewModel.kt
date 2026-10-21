package com.example.studentpsychologicalsupport.ui.screens.login

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel quản lý logic và trạng thái của màn hình Đăng nhập.
 * Tuân thủ AGENTS.md mục 3: Không chứa Compose, Context, hoặc View.
 */
class LoginViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onStudentIdChange(newId: String) {
        _uiState.update { it.copy(studentId = newId, errorMessage = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun onLoginClick() {
        // Giai đoạn hiện tại: phục vụ phát triển giao diện
        if (_uiState.value.isLoginEnabled) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            // Mô phỏng hoàn tất
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
