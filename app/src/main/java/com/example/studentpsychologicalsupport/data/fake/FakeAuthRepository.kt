package com.example.studentpsychologicalsupport.data.fake

import com.example.studentpsychologicalsupport.domain.model.OtpDispatchResult
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
import kotlinx.coroutines.delay

/**
 * Fake implementation của [AuthRepository] phục vụ giao diện và Unit Test.
 * Hỗ trợ cờ [shouldReturnError] để mô phỏng lỗi máy chủ.
 */
class FakeAuthRepository(
    var shouldReturnError: Boolean = false,
    var mockValidOtp: String = "123456"
) : AuthRepository {

    override suspend fun register(
        studentCode: String,
        email: String,
        fullName: String?,
        phoneNumber: String?
    ): Result<com.example.studentpsychologicalsupport.domain.model.RegistrationChallenge> {
        if (shouldReturnError) {
            return Result.failure(Exception("Không thể kết nối đến máy chủ. Vui lòng thử lại sau."))
        }
        if (studentCode.isBlank() || email.isBlank()) {
            return Result.failure(IllegalArgumentException("Vui lòng điền đầy đủ các thông tin bắt buộc."))
        }
        if (!email.contains("@") || !email.endsWith(".edu.vn")) {
            return Result.failure(IllegalArgumentException("Email trường phải có định dạng @...edu.vn"))
        }
        return Result.success(com.example.studentpsychologicalsupport.domain.model.RegistrationChallenge(email = email))
    }

    override suspend fun verifyRegistration(
        email: String,
        otp: String,
        password: String,
        consentScopes: Set<String>
    ): Result<com.example.studentpsychologicalsupport.domain.model.UserSession> {
        if (shouldReturnError || otp != mockValidOtp) {
            return Result.failure(Exception("Mã OTP không chính xác hoặc đã hết hạn"))
        }
        return Result.success(
            com.example.studentpsychologicalsupport.domain.model.UserSession(
                userId = 1,
                username = email.substringBefore("@"),
                fullName = null,
                studentCode = email.substringBefore("@"),
                role = "STUDENT",
                tokens = com.example.studentpsychologicalsupport.domain.model.AuthTokens("fake-access", "fake-refresh")
            )
        )
    }

    override suspend fun sendPasswordRecoveryOtp(
        studentId: String,
        email: String
    ): Result<OtpDispatchResult> {
        if (shouldReturnError) {
            return Result.failure(Exception("Không thể gửi mã xác thực. Vui lòng kiểm tra kết nối mạng và thử lại."))
        }
        if (studentId.isBlank() || email.isBlank()) {
            return Result.failure(IllegalArgumentException("Vui lòng nhập đầy đủ mã sinh viên và email trường."))
        }
        if (!email.contains("@") || !email.endsWith(".edu.vn")) {
            return Result.failure(IllegalArgumentException("Vui lòng nhập email trường hợp lệ có đuôi .edu.vn"))
        }

        return Result.success(
            OtpDispatchResult(
                isSuccess = true,
                email = email.trim(),
                message = "Mã xác thực đã được gửi đến email trường của bạn."
            )
        )
    }

    override suspend fun verifyOtp(email: String, otp: String): Result<Boolean> {
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi máy chủ khi xác thực mã OTP."))
        }
        if (otp.length != 6) {
            return Result.failure(IllegalArgumentException("Mã OTP phải gồm đúng 6 chữ số."))
        }
        // Cho phép mockValidOtp hoặc bất kỳ 6 số hợp lệ khác trừ "000000" (mô phỏng mã sai)
        if (otp == "000000") {
            return Result.failure(IllegalArgumentException("Mã xác thực không chính xác hoặc đã hết hạn."))
        }
        return Result.success(true)
    }

    override suspend fun resetPassword(
        email: String,
        newPassword: String,
        logoutAllDevices: Boolean
    ): Result<Unit> {
        if (shouldReturnError) {
            return Result.failure(Exception("Không thể đặt lại mật khẩu. Vui lòng thử lại sau."))
        }
        if (newPassword.length < 8) {
            return Result.failure(IllegalArgumentException("Mật khẩu mới phải có tối thiểu 8 ký tự."))
        }
        return Result.success(Unit)
    }

    override suspend fun contactRegister(
        phoneNumber: String,
        invitationCode: String,
        password: String,
        confirmPassword: String
    ): Result<com.example.studentpsychologicalsupport.domain.model.UserSession> {
        if (shouldReturnError) {
            return Result.failure(Exception("Mã lời mời không đúng hoặc đã hết hạn."))
        }
        if (invitationCode != mockValidOtp) {
            return Result.failure(IllegalArgumentException("Mã lời mời không đúng hoặc đã hết hạn."))
        }
        return Result.success(
            com.example.studentpsychologicalsupport.domain.model.UserSession(
                userId = 2,
                username = phoneNumber.trim(),
                fullName = "Người liên hệ",
                studentCode = null,
                role = "CONTACT",
                tokens = com.example.studentpsychologicalsupport.domain.model.AuthTokens(
                    accessToken = "mock_jwt_access_token",
                    refreshToken = "mock_jwt_refresh_token"
                )
            )
        )
    }

    override suspend fun studentLogin(
        identifier: String,
        password: String
    ): Result<com.example.studentpsychologicalsupport.domain.model.UserSession> {
        if (shouldReturnError) {
            return Result.failure(Exception("Tài khoản hoặc mật khẩu không chính xác."))
        }
        if (identifier.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Vui lòng điền đầy đủ MSSV/Email và mật khẩu."))
        }
        return Result.success(
            com.example.studentpsychologicalsupport.domain.model.UserSession(
                userId = 1,
                username = identifier.trim(),
                fullName = "Sinh viên UIT",
                studentCode = identifier.substringBefore("@"),
                role = "STUDENT",
                tokens = com.example.studentpsychologicalsupport.domain.model.AuthTokens(
                    accessToken = "mock_jwt_access_token",
                    refreshToken = "mock_jwt_refresh_token"
                )
            )
        )
    }

    override suspend fun logout(): Result<Unit> {
        if (shouldReturnError) {
            return Result.failure(Exception("Đăng xuất không thành công."))
        }
        return Result.success(Unit)
    }

    override suspend fun getActiveSession(): com.example.studentpsychologicalsupport.domain.model.UserSession? {
        return null
    }
}
