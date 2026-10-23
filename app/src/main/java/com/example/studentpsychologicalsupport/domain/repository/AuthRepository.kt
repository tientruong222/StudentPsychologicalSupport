package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.OtpDispatchResult

/**
 * Interface Repository quản lý luồng xác thực và khôi phục mật khẩu.
 * Tuân thủ quy tắc một chiều (domain không import Android/Compose/Retrofit).
 */
interface AuthRepository {
    /**
     * Gửi mã xác thực OTP về email trường của sinh viên để khôi phục mật khẩu.
     */
    suspend fun sendPasswordRecoveryOtp(studentId: String, email: String): Result<OtpDispatchResult>

    /**
     * Xác thực mã OTP gồm 6 chữ số.
     */
    suspend fun verifyOtp(email: String, otp: String): Result<Boolean>

    /**
     * Đặt lại mật khẩu mới sau khi xác thực OTP thành công.
     */
    suspend fun resetPassword(email: String, newPassword: String, logoutAllDevices: Boolean): Result<Unit>
}
