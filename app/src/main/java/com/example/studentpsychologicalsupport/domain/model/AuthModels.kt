package com.example.studentpsychologicalsupport.domain.model

/**
 * Model yêu cầu khôi phục mật khẩu.
 */
data class PasswordRecoveryRequest(
    val studentId: String,
    val universityEmail: String
)

/**
 * Model kết quả gửi mã OTP khôi phục mật khẩu.
 */
data class OtpDispatchResult(
    val isSuccess: Boolean,
    val email: String,
    val message: String
)

/**
 * Model kết quả đặt lại mật khẩu mới.
 */
data class ResetPasswordData(
    val email: String,
    val newPassword: String,
    val logoutAllDevices: Boolean
)
