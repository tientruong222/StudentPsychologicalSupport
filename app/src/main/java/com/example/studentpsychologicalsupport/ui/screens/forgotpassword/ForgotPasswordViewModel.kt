package com.example.studentpsychologicalsupport.ui.screens.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.local.PasswordRecoveryDraft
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
 * ViewModel quản lý logic và trạng thái màn hình Quên mật khẩu (1.4).
 */
class ForgotPasswordViewModel(
    private val repository: AuthRepository = RemoteAuthRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onStudentIdChange(newId: String) {
        _uiState.update { it.copy(studentId = newId, errorMessage = null) }
    }

    fun onUniversityEmailChange(newEmail: String) {
        _uiState.update { it.copy(universityEmail = newEmail, errorMessage = null) }
    }

    fun sendRecoveryOtp(onSuccess: (email: String) -> Unit = {}) {
        val current = _uiState.value
        val studentId = current.studentId.trim().substringBefore("@")
        val email = current.universityEmail.trim().lowercase()

        if (studentId.isBlank() || email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập đầy đủ mã sinh viên và email trường.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.sendPasswordRecoveryOtp(studentId, email)
            result.fold(
                onSuccess = { dispatch ->
                    val targetEmail = dispatch.email.ifBlank { email }
                    PasswordRecoveryDraft.start(studentId, targetEmail)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isOtpSent = true,
                            successMessage = dispatch.message.ifBlank {
                                "Mã xác thực đã được gửi! Vui lòng kiểm tra hộp thư."
                            }
                        )
                    }
                    onSuccess(targetEmail)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gửi mã thất bại. Vui lòng thử lại."
                        )
                    }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
