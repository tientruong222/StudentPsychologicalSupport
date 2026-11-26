package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface SurveyApiService {

    @GET("api/v1/surveys/active/primary")
    suspend fun getActivePrimarySurvey(
        @Header("Authorization") bearerToken: String
    ): Response<ApiResponseDto<SurveyResponseDto>>

    @POST("api/v1/surveys/submit")
    suspend fun submitSurvey(
        @Header("Authorization") bearerToken: String,
        @Body request: SubmitSurveyRequestDto
    ): Response<ApiResponseDto<SurveyResultResponseDto>>

    @GET("api/v1/surveys/results/my-latest")
    suspend fun getMyLatestResult(
        @Header("Authorization") bearerToken: String
    ): Response<ApiResponseDto<SurveyResultResponseDto>>

    @GET("api/v1/surveys/results/my-history")
    suspend fun getMyResultsHistory(
        @Header("Authorization") bearerToken: String
    ): Response<ApiResponseDto<List<SurveyResultResponseDto>>>
}
