package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO gửi lên Backend Spring Boot tại POST /api/v1/auth/register (bước 1: gửi mã OTP).
 */
data class RegisterRequestDto(
    @SerializedName("studentCode")
    val studentCode: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("fullName")
    val fullName: String? = null,

    @SerializedName("phoneNumber")
    val phoneNumber: String? = null
)

/**
 * Phản hồi bước 1: email đã nhận mã và các mốc thời gian (chuỗi ISO-8601 từ Backend).
 */
data class RegisterResponseDto(
    @SerializedName("email")
    val email: String,

    @SerializedName("codeExpiresAt")
    val codeExpiresAt: String? = null,

    @SerializedName("resendAvailableAt")
    val resendAvailableAt: String? = null
)

/**
 * DTO gửi lên POST /api/v1/auth/register/verify (bước 2: xác minh OTP và kích hoạt).
 */
data class VerifyRegistrationRequestDto(
    @SerializedName("email")
    val email: String,

    @SerializedName("otp")
    val otp: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("confirmPassword")
    val confirmPassword: String,

    @SerializedName("consentScopes")
    val consentScopes: List<String>,

    @SerializedName("platform")
    val platform: String? = null
)
