package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.CreateSupportRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.SupportRequestResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface SupportApiService {

    @POST("api/v1/support-requests")
    suspend fun createSupportRequest(
        @Header("Authorization") authorization: String,
        @Body request: CreateSupportRequestDto
    ): Response<ApiResponseDto<SupportRequestResponseDto>>

    @GET("api/v1/support-requests")
    suspend fun getMySupportRequests(
        @Header("Authorization") authorization: String
    ): Response<ApiResponseDto<List<SupportRequestResponseDto>>>
}

