package com.example.studentpsychologicalsupport.ui.screens.changepassword

/**
 * Trạng thái UI cho màn hình Đổi mật khẩu (Màn 7.2 changepassword).
 */
data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val currentPasswordVisible: Boolean = false,
    val newPasswordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val passwordStrengthScore: Int = 0,
    val currentPasswordError: String? = null,
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isSuccess: Boolean = false,
    val isAccessDenied: Boolean = false
)
