package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.RatingItemResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.SubmitRatingRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface RatingApiService {

    @POST("api/v1/ratings")
    suspend fun submitRating(
        @Header("Authorization") authorization: String,
        @Body request: SubmitRatingRequestDto
    ): Response<ApiResponseDto<RatingItemResponseDto>>

    @GET("api/v1/ratings/my")
    suspend fun getMyRatings(
        @Header("Authorization") authorization: String
    ): Response<ApiResponseDto<List<RatingItemResponseDto>>>
}
