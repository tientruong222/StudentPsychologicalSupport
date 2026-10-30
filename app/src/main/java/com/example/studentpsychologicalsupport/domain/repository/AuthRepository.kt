package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.OtpDispatchResult

/**
 * Interface Repository quản lý luồng xác thực, đăng ký và khôi phục mật khẩu.
 * Tuân thủ quy tắc một chiều (domain không import Android/Compose/Retrofit).
 */
interface AuthRepository {

    /**
     * Đăng ký tài khoản sinh viên mới (FR-01 / Task SE1-58).
     * @return Result chứa câu thông báo từ máy chủ hoặc lỗi nghiệp vụ.
     */
    suspend fun register(
        studentCode: String,
        email: String,
        password: String,
        fullName: String? = null,
        phoneNumber: String? = null
    ): Result<String>

    /**
     * Gửi mã xác thực OTP về email trường của sinh viên để khôi phục mật khẩu.
     */
    suspend fun sendPasswordRecoveryOtp(studentId: String, email: String): Result<OtpDispatchResult>

    /**
     * Xác thực mã OTP gồm 6 chữ số.
     */
    suspend fun verifyOtp(email: String, otp: String): Result<Boolean>

    /**
     * Đăng nhập sinh viên bằng MSSV hoặc email trường (Task SE1-60 / SE1-61).
     */
    suspend fun studentLogin(identifier: String, password: String): Result<com.example.studentpsychologicalsupport.domain.model.UserSession>

    /**
     * Đăng xuất khỏi hệ thống: thu hồi token trên backend và xoá session máy khách (Task SE1-61).
     */
    suspend fun logout(): Result<Unit>

    /**
     * Kiểm tra phiên đăng nhập hiện tại trên máy khách.
     */
    suspend fun getActiveSession(): com.example.studentpsychologicalsupport.domain.model.UserSession?

    /**
     * Đặt lại mật khẩu mới sau khi xác thực OTP thành công.
     */
    suspend fun resetPassword(email: String, newPassword: String, logoutAllDevices: Boolean): Result<Unit>
}
