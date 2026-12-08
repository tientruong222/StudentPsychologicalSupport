package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO gửi lên POST /api/v1/auth/forgot-password (bước 1: gửi OTP khôi phục mật khẩu).
 */
data class ForgotPasswordRequestDto(
    @SerializedName("studentCode")
    val studentCode: String,

    @SerializedName("email")
    val email: String
)

/**
 * Phản hồi bước 1 quên mật khẩu từ Backend.
 */
data class ForgotPasswordResponseDto(
    @SerializedName("email")
    val email: String,

    @SerializedName("codeExpiresAt")
    val codeExpiresAt: String? = null,

    @SerializedName("resendAvailableAt")
    val resendAvailableAt: String? = null,

    @SerializedName("ttlSeconds")
    val ttlSeconds: Long? = null
)

/**
 * DTO gửi lên POST /api/v1/auth/forgot-password/verify (bước 2: xác minh OTP 6 số).
 */
data class VerifyPasswordResetOtpRequestDto(
    @SerializedName("email")
    val email: String,

    @SerializedName("otp")
    val otp: String
)

/**
 * Phản hồi bước 2 quên mật khẩu: trả resetToken dùng một lần để đổi mật khẩu.
 */
data class VerifyPasswordResetOtpResponseDto(
    @SerializedName("email")
    val email: String,

    @SerializedName("resetToken")
    val resetToken: String,

    @SerializedName("resetTokenExpiresAt")
    val resetTokenExpiresAt: String? = null
)

/**
 * DTO gửi lên POST /api/v1/auth/reset-password (bước 3: đặt lại mật khẩu mới).
 */
data class ResetPasswordRequestDto(
    @SerializedName("email")
    val email: String,

    @SerializedName("resetToken")
    val resetToken: String,

    @SerializedName("newPassword")
    val newPassword: String,

    @SerializedName("confirmNewPassword")
    val confirmNewPassword: String,

    @SerializedName("logoutAllDevices")
    val logoutAllDevices: Boolean
)
