package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.LoginResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.RefreshTokenRequestDto
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/** Tách khỏi [AuthApiService] vì được gọi đồng bộ từ trong OkHttp, trên client không gắn authenticator. */
interface TokenRefreshApiService {

    @POST("api/v1/auth/refresh")
    fun refresh(@Body request: RefreshTokenRequestDto): Call<ApiResponseDto<LoginResponseDto>>
}
