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
    val message: String,
    val ttlSeconds: Int? = null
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
    val tokens: AuthTokens,
    val avatarUrl: String? = null
)

/**
 * Kết quả bước 1 đăng ký: máy chủ đã đối chiếu danh sách trường và gửi mã OTP về [email].
 */
data class RegistrationChallenge(
    val email: String
)

/**
 * 4 phạm vi chấp thuận dữ liệu (FR-03). Backend chỉ kích hoạt tài khoản khi sinh viên đồng ý đủ cả 4.
 */
object ConsentScopes {
    const val DATA_PURPOSE = "DATA_PURPOSE"
    const val WORKING_HOURS = "WORKING_HOURS"
    const val PROFILE_VIEWERS = "PROFILE_VIEWERS"
    const val ALERT_CONDITIONS = "ALERT_CONDITIONS"
    val ALL: Set<String> = setOf(DATA_PURPOSE, WORKING_HOURS, PROFILE_VIEWERS, ALERT_CONDITIONS)
}
