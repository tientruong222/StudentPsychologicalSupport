package com.example.studentpsychologicalsupport.ui.screens.verifycontact

/**
 * Trạng thái giao diện màn hình Người liên hệ – Xác minh (Screen 5.3).
 * Vai trò: [UserRole.CONTACT].
 */
data class VerifyContactUiState(
    val studentName: String = "",
    val maskedPhone: String = "",
    val otp: String = "",
    val isLoading: Boolean = false,
    val isVerifiedSuccess: Boolean = false,
    val isRejectedSuccess: Boolean = false,
    val isAccessDenied: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
) {
    val isOtpComplete: Boolean get() = otp.length == 6
}
