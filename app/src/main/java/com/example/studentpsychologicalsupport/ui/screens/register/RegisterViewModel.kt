package com.example.studentpsychologicalsupport.ui.screens.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.local.RegistrationDraft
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
 * ViewModel quản lý logic và trạng thái của màn hình Đăng ký tài khoản.
 * Hỗ trợ tiêm [authRepository] (mặc định [RemoteAuthRepository]) phục vụ cả Production và Unit Test.
 */
class RegisterViewModel(
    private val authRepository: AuthRepository = RemoteAuthRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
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

        // BƯỚC 1: Chính sách mật khẩu giống Backend (PasswordPolicy): 8-72 ký tự, có chữ hoa, chữ thường, chữ số
        val password = currentState.password
        if (password.length !in 8..72) {
            _uiState.update { it.copy(errorMessage = "Mật khẩu phải từ 8 đến 72 ký tự.") }
            return
        }
        if (!password.any { it.isUpperCase() } || !password.any { it.isLowerCase() } || !password.any { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "Mật khẩu phải có ít nhất 1 chữ hoa, 1 chữ thường và 1 chữ số.") }
            return
        }

        // BƯỚC 2: Kiểm tra mật khẩu xác nhận phải trùng khớp
        if (currentState.password != currentState.confirmPassword) {
            _uiState.update {
                it.copy(errorMessage = "Mật khẩu xác nhận không khớp.")
            }
            return
        }

        // BƯỚC 3: Kiểm tra định dạng email trường hợp lệ
        val email = currentState.schoolEmail.trim().lowercase()
        if (!email.contains("@") || !email.endsWith(".edu.vn")) {
            _uiState.update {
                it.copy(errorMessage = "Email trường phải có định dạng @...edu.vn (ví dụ: 2152xxxx@gm.uit.edu.vn)")
            }
            return
        }

        // BƯỚC 4: Chuẩn hóa mã sinh viên (tự động cắt đuôi @... nếu người dùng gõ nhầm email vào ô MSSV)
        val sanitizedStudentId = currentState.studentId.trim().substringBefore("@")

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        // BƯỚC 5: Backend đối soát Student_Roster và gửi mã OTP về email trường.
        // Mật khẩu chưa gửi đi: chỉ giữ trong bộ nhớ, gửi ở bước nhập OTP để chỉ chủ email mới đặt được mật khẩu
        viewModelScope.launch(dispatcher) {
            val result = authRepository.register(
                studentCode = sanitizedStudentId,
                email = email
            )

            result.fold(
                onSuccess = { challenge ->
                    RegistrationDraft.start(sanitizedStudentId, challenge.email, password)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            successMessage = "Đã gửi mã xác minh tới ${challenge.email}",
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
