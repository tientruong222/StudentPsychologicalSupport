package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.StudentProfileResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.UpdateStudentProfileRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT

/**
 * Retrofit API Service cho phân hệ thông tin hồ sơ sinh viên (Task SE1-18).
 */
interface StudentProfileApiService {

    @GET("api/v1/students/me")
    suspend fun getProfile(
        @Header("Authorization") bearerToken: String
    ): Response<ApiResponseDto<StudentProfileResponseDto>>

    @PUT("api/v1/students/me")
    suspend fun updateProfile(
        @Header("Authorization") bearerToken: String,
        @Body request: UpdateStudentProfileRequestDto
    ): Response<ApiResponseDto<StudentProfileResponseDto>>
}
