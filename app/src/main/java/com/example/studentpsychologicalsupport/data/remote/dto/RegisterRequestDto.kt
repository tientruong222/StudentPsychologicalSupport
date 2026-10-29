package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO gửi lên Backend Spring Boot tại POST /api/v1/auth/register
 */
data class RegisterRequestDto(
    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String,

    @SerializedName("studentCode")
    val studentCode: String,

    @SerializedName("email")
    val email: String,

    @SerializedName("fullName")
    val fullName: String? = null,

    @SerializedName("phoneNumber")
    val phoneNumber: String? = null
)
