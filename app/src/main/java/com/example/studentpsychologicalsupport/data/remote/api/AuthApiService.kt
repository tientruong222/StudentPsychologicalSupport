package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Interface Retrofit định nghĩa các API Xác thực với Backend Spring Boot.
 */
interface AuthApiService {

    @POST("api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterRequestDto
    ): Response<ApiResponseDto<String?>>
}
