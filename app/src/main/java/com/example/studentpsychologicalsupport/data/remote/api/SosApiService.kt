package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.SosResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.TriggerSosRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Interface Retrofit cho API SOS khẩn cấp (khớp với SE1-69 SosController).
 */
interface SosApiService {

    @POST("api/v1/sos/trigger")
    suspend fun triggerSos(
        @Header("Authorization") authHeader: String,
        @Body request: TriggerSosRequestDto
    ): Response<ApiResponseDto<SosResponseDto>>

    @GET("api/v1/sos/active")
    suspend fun getActiveSos(
        @Header("Authorization") authHeader: String
    ): Response<ApiResponseDto<SosResponseDto?>>

    @POST("api/v1/sos/cancel")
    suspend fun cancelActiveSos(
        @Header("Authorization") authHeader: String
    ): Response<ApiResponseDto<SosResponseDto?>>

    @POST("api/v1/sos/note")
    suspend fun addSosNote(
        @Header("Authorization") authHeader: String,
        @Body request: com.example.studentpsychologicalsupport.data.remote.dto.AddSosNoteRequestDto
    ): Response<ApiResponseDto<SosResponseDto?>>
}
