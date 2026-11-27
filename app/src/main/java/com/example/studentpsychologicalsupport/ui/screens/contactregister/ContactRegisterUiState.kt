package com.example.studentpsychologicalsupport.ui.screens.contactregister

/**
 * Trạng thái màn hình Đăng ký người liên hệ bằng mã lời mời (SE1-23).
 */
data class ContactRegisterUiState(
    val phoneNumber: String = "",
    val invitationCode: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val isRegisterSuccess: Boolean = false,
    val errorMessage: String? = null
) {
    val isSubmitEnabled: Boolean
        get() = !isLoading &&
                phoneNumber.isNotBlank() &&
                invitationCode.length == 6 &&
                password.isNotEmpty() &&
                confirmPassword.isNotEmpty()
}
