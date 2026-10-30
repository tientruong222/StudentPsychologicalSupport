package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO bọc cấu trúc phản hồi chuẩn từ Backend Spring Boot:
 * {
 *   "code": 200,
 *   "message": "...",
 *   "data": ...
 * }
 */
data class ApiResponseDto<T>(
    @SerializedName("code")
    val code: Int,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: T? = null
)
