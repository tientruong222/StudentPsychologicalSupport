package com.example.studentpsychologicalsupport.ui.screens.login

/**
 * Trạng thái giao diện của màn hình Đăng nhập (tuân thủ UDF theo ARCHITECTURE.md).
 */
data class LoginUiState(
    val studentId: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isLoginEnabled: Boolean
        get() = studentId.isNotBlank() && password.isNotBlank() && !isLoading
}
