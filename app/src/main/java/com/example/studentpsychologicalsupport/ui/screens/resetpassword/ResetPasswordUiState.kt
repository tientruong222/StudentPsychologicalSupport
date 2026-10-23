package com.example.studentpsychologicalsupport.ui.screens.resetpassword

/**
 * Trạng thái giao diện màn hình Đặt lại mật khẩu mới (1.6).
 */
data class ResetPasswordUiState(
    val email: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isNewPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val logoutAllDevices: Boolean = true,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val isSubmitEnabled: Boolean
        get() = newPassword.length >= 8 && confirmPassword.isNotBlank() && !isLoading
}
