package com.example.studentpsychologicalsupport.ui.screens.forgotpassword

/**
 * Trạng thái giao diện màn hình Quên mật khẩu (1.4).
 */
data class ForgotPasswordUiState(
    val studentId: String = "",
    val universityEmail: String = "",
    val isLoading: Boolean = false,
    val isOtpSent: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val isSubmitEnabled: Boolean
        get() = studentId.isNotBlank() && universityEmail.isNotBlank() && !isLoading
}
