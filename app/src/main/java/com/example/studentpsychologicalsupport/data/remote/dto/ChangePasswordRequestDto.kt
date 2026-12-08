package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO gửi yêu cầu đổi mật khẩu tới PUT /api/v1/auth/me/password.
 */
data class ChangePasswordRequestDto(
    @SerializedName("currentPassword")
    val currentPassword: String,

    @SerializedName("newPassword")
    val newPassword: String,

    @SerializedName("confirmNewPassword")
    val confirmNewPassword: String
)
