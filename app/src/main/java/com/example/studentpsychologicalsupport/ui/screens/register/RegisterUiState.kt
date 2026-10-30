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
    /**
     * Nút "Tạo tài khoản" sáng lên khi người dùng đã nhập đầy đủ cả 4 ô (không ô nào để trống).
     * Các bước kiểm tra định dạng cụ thể (độ dài, trùng khớp, đuôi email) sẽ được thực thi khi bấm nút.
     */
    val isRegisterEnabled: Boolean
        get() = studentId.isNotBlank() &&
                schoolEmail.isNotBlank() &&
                password.isNotBlank() &&
                confirmPassword.isNotBlank() &&
                !isLoading
}
