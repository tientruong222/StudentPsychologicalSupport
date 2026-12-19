package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.OtpDispatchResult

/**
 * Interface Repository quản lý luồng xác thực, đăng ký và khôi phục mật khẩu.
 * Tuân thủ quy tắc một chiều (domain không import Android/Compose/Retrofit).
 */
interface AuthRepository {

    /**
     * Đăng ký sinh viên - bước 1 (FR-01): đối chiếu MSSV + email với danh sách trường và gửi OTP về email trường.
     * Gọi lại với cùng MSSV + email để gửi lại mã. Mật khẩu chỉ gửi ở bước [verifyRegistration].
     */
    suspend fun register(
        studentCode: String,
        email: String,
        fullName: String? = null,
        phoneNumber: String? = null
    ): Result<com.example.studentpsychologicalsupport.domain.model.RegistrationChallenge>

    /**
     * Đăng ký sinh viên - bước 2: nhập OTP, đặt mật khẩu, đồng ý đủ 4 phạm vi dữ liệu (FR-03).
     * Thành công thì tài khoản được kích hoạt và phiên đăng nhập được lưu.
     */
    suspend fun verifyRegistration(
        email: String,
        otp: String,
        password: String,
        consentScopes: Set<String>
    ): Result<com.example.studentpsychologicalsupport.domain.model.UserSession>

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
     * Đăng ký tài khoản người liên hệ bằng số điện thoại được mời + mã lời mời 6 số (SE1-23).
     * Thành công thì phiên đăng nhập vai trò CONTACT được lưu.
     */
    suspend fun contactRegister(
        phoneNumber: String,
        invitationCode: String,
        password: String,
        confirmPassword: String
    ): Result<com.example.studentpsychologicalsupport.domain.model.UserSession> =
        Result.failure(UnsupportedOperationException("Chưa hỗ trợ đăng ký người liên hệ."))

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

    suspend fun uploadAvatar(
        bytes: ByteArray,
        mimeType: String,
        fileName: String = "avatar.jpg"
    ): Result<String?> = Result.failure(UnsupportedOperationException("Chưa hỗ trợ tải lên ảnh đại diện."))

    suspend fun deleteAvatar(): Result<Unit> =
        Result.failure(UnsupportedOperationException("Chưa hỗ trợ xóa ảnh đại diện."))
}
