package com.example.studentpsychologicalsupport.ui.screens.register

/**
 * Trạng thái giao diện của màn hình Đăng ký tài khoản (tuân thủ UDF theo ARCHITECTURE.md).
 */
data class RegisterUiState(
    val studentId: String = "",
    val schoolEmail: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val successMessage: String? = null
) {
    val isRegisterEnabled: Boolean
        get() = studentId.isNotBlank() &&
                schoolEmail.isNotBlank() &&
                password.length >= 8 &&
                confirmPassword.isNotBlank() &&
                password == confirmPassword &&
                !isLoading
}
