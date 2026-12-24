package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO gửi yêu cầu đăng nhập sinh viên lên Backend.
 */
data class StudentLoginRequestDto(
    @SerializedName("identifier")
    val identifier: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("fcmToken")
    val fcmToken: String? = null,

    @SerializedName("platform")
    val platform: String? = "ANDROID"
)

/**
 * DTO gửi yêu cầu đăng nhập người liên hệ lên Backend.
 */
data class ContactLoginRequestDto(
    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("fcmToken")
    val fcmToken: String? = null,

    @SerializedName("platform")
    val platform: String? = "ANDROID"
)

/**
 * DTO đăng ký tài khoản người liên hệ bằng mã lời mời 6 số do sinh viên tạo (SE1-21/SE1-23).
 * Backend: POST /api/v1/auth/contact/register
 */
data class ContactRegisterRequestDto(
    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("invitationCode")
    val invitationCode: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("confirmPassword")
    val confirmPassword: String,

    @SerializedName("fcmToken")
    val fcmToken: String? = null,

    @SerializedName("platform")
    val platform: String? = "ANDROID"
)

/** Backend: POST /api/v1/auth/refresh */
data class RefreshTokenRequestDto(
    @SerializedName("refreshToken")
    val refreshToken: String
)

/**
 * DTO gửi yêu cầu đăng xuất để thu hồi refresh token.
 */
data class LogoutRequestDto(
    @SerializedName("refreshToken")
    val refreshToken: String,

    @SerializedName("fcmToken")
    val fcmToken: String? = null
)

/**
 * DTO phản hồi kết quả đăng nhập từ Backend Spring Boot.
 */
data class LoginResponseDto(
    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("tokenType")
    val tokenType: String? = "Bearer",

    @SerializedName("expiresIn")
    val expiresIn: Long? = null,

    @SerializedName("refreshToken")
    val refreshToken: String,

    @SerializedName("userId")
    val userId: Int,

    @SerializedName("username")
    val username: String,

    @SerializedName("fullName")
    val fullName: String?,

    @SerializedName("studentCode")
    val studentCode: String?,

    @SerializedName("role")
    val role: String?,

    @SerializedName("emailVerified")
    val emailVerified: Boolean? = null,

    @SerializedName("avatarUrl")
    val avatarUrl: String? = null
)
