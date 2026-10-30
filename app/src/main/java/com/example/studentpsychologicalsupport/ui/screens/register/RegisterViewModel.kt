package com.example.studentpsychologicalsupport.ui.screens.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteAuthRepository
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý logic và trạng thái của màn hình Đăng ký tài khoản.
 * Hỗ trợ tiêm [authRepository] (mặc định [RemoteAuthRepository]) phục vụ cả Production và Unit Test.
 */
class RegisterViewModel(
    private val authRepository: AuthRepository = RemoteAuthRepository()
) : ViewModel() {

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

    fun onRegisterClick(onSuccess: () -> Unit = {}) {
        val currentState = _uiState.value
        if (!currentState.isRegisterEnabled) return

        // 1. Chuẩn hóa mã sinh viên: Nếu người dùng lỡ nhập cả email vào ô MSSV, tự động cắt lấy phần MSSV
        val sanitizedStudentId = currentState.studentId.trim().substringBefore("@")

        // 2. Kiểm tra định dạng cơ bản tại Client
        if (!currentState.schoolEmail.contains("@") || !currentState.schoolEmail.endsWith(".edu.vn")) {
            _uiState.update {
                it.copy(errorMessage = "Email trường phải có định dạng @...edu.vn (ví dụ: 2152xxxx@gm.uit.edu.vn)")
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = authRepository.register(
                studentCode = sanitizedStudentId,
                email = currentState.schoolEmail.trim().lowercase(),
                password = currentState.password
            )

            result.fold(
                onSuccess = { message ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            successMessage = message,
                            errorMessage = null
                        )
                    }
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = false,
                            errorMessage = error.localizedMessage ?: "Đăng ký không thành công. Vui lòng thử lại."
                        )
                    }
                }
            )
        }
    }
}
