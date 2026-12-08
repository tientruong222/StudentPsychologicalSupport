package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET

data class PublicHotlineDto(
    @SerializedName("unitName")
    val unitName: String? = null,

    @SerializedName("emergencyPhone")
    val emergencyPhone: String? = null,

    @SerializedName("fallbackEmergencyPhone")
    val fallbackEmergencyPhone: String? = null,

    @SerializedName("serviceHoursDisplay")
    val serviceHoursDisplay: String? = null
)

interface PublicConfigApiService {
    @GET("api/v1/public/emergency-hotline")
    suspend fun getEmergencyHotline(): Response<ApiResponseDto<PublicHotlineDto>>
}
