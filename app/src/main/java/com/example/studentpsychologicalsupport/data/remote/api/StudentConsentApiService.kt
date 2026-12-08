package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

data class ConsentStatusResponseDto(
    @SerializedName("scope")
    val scope: String,

    @SerializedName("granted")
    val granted: Boolean,

    @SerializedName("decidedAt")
    val decidedAt: String? = null
)

data class GrantConsentRequestDto(
    @SerializedName("scopes")
    val scopes: List<String>,

    @SerializedName("policyVersion")
    val policyVersion: String = "v1.0"
)

interface StudentConsentApiService {
    @GET("api/v1/students/me/consents")
    suspend fun getConsents(
        @Header("Authorization") authorization: String
    ): Response<ApiResponseDto<List<ConsentStatusResponseDto>>>

    @POST("api/v1/students/me/consents")
    suspend fun grantConsents(
        @Header("Authorization") authorization: String,
        @Body request: GrantConsentRequestDto
    ): Response<ApiResponseDto<List<ConsentStatusResponseDto>>>
}
