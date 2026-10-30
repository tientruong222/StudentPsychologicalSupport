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

/**
 * Thông tin token xác thực JWT (Task SE1-60 / SE1-61).
 */
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long? = null
)

/**
 * Thông tin phiên người dùng đăng nhập hiện tại.
 */
data class UserSession(
    val userId: Int,
    val username: String,
    val fullName: String?,
    val studentCode: String?,
    val role: String,
    val tokens: AuthTokens
)

