package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterDeviceTokenRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.UnregisterDeviceTokenRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT

interface DeviceTokenApiService {

    @PUT("api/v1/devices/token")
    suspend fun registerToken(
        @Header("Authorization") authorization: String,
        @Body request: RegisterDeviceTokenRequestDto
    ): Response<ApiResponseDto<Void?>>

    @POST("api/v1/devices/token/unregister")
    suspend fun unregisterToken(
        @Header("Authorization") authorization: String,
        @Body request: UnregisterDeviceTokenRequestDto
    ): Response<ApiResponseDto<Void?>>
}
