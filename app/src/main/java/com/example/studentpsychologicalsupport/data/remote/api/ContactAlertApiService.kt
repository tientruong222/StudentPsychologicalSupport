package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactAlertDetailDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactAlertsListResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.RespondAlertRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ContactAlertApiService {

    @GET("api/v1/contacts/alerts")
    suspend fun getAlerts(
        @Header("Authorization") authorization: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20
    ): Response<ApiResponseDto<ContactAlertsListResponseDto>>

    @GET("api/v1/contacts/alerts/{alertId}")
    suspend fun getAlertDetail(
        @Header("Authorization") authorization: String,
        @Path("alertId") alertId: Int
    ): Response<ApiResponseDto<ContactAlertDetailDto>>

    @POST("api/v1/contacts/alerts/{alertId}/respond")
    suspend fun respondToAlert(
        @Header("Authorization") authorization: String,
        @Path("alertId") alertId: Int,
        @Body request: RespondAlertRequestDto
    ): Response<ApiResponseDto<ContactAlertDetailDto>>
}
