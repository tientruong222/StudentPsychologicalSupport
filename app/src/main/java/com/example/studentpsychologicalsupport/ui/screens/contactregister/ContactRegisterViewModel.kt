package com.example.studentpsychologicalsupport.ui.screens.contactregister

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
 * ViewModel đăng ký tài khoản người liên hệ (SE1-23).
 * Gọi POST /api/v1/auth/contact/register, thành công thì phiên CONTACT đã được lưu.
 */
class ContactRegisterViewModel(
    private val authRepository: AuthRepository = RemoteAuthRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactRegisterUiState())
    val uiState: StateFlow<ContactRegisterUiState> = _uiState.asStateFlow()

    fun onPhoneChange(value: String) {
        _uiState.update { it.copy(phoneNumber = value, errorMessage = null) }
    }

    fun onCodeChange(value: String) {
        if (value.length <= 6 && value.all { it.isDigit() }) {
            _uiState.update { it.copy(invitationCode = value, errorMessage = null) }
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        validate(state)?.let { message ->
            _uiState.update { it.copy(errorMessage = message) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = authRepository.contactRegister(
                phoneNumber = state.phoneNumber.trim(),
                invitationCode = state.invitationCode,
                password = state.password,
                confirmPassword = state.confirmPassword
            )
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isRegisterSuccess = true) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Đăng ký không thành công. Vui lòng thử lại."
                        )
                    }
                }
            )
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /** Kiểm tra phía client giống ràng buộc của backend (PasswordPolicy, mã 6 số) để báo lỗi sớm. */
    private fun validate(state: ContactRegisterUiState): String? {
        val digits = state.phoneNumber.filter { it.isDigit() }
        return when {
            digits.length !in 9..15 -> "Số điện thoại không hợp lệ."
            state.invitationCode.length != 6 -> "Mã lời mời gồm 6 chữ số."
            state.password.length !in 8..72 -> "Mật khẩu phải từ 8 đến 72 ký tự."
            !PASSWORD_REGEX.matches(state.password) ->
                "Mật khẩu phải có ít nhất 1 chữ hoa, 1 chữ thường và 1 chữ số."
            state.password != state.confirmPassword -> "Mật khẩu nhập lại không khớp."
            else -> null
        }
    }

    private companion object {
        val PASSWORD_REGEX = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$")
    }
}
