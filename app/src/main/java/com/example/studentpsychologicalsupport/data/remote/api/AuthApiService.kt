package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactLoginRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactRegisterRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.LoginResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.LogoutRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.VerifyRegistrationRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.StudentLoginRequestDto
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
    ): Response<ApiResponseDto<RegisterResponseDto>>

    @POST("api/v1/auth/register/verify")
    suspend fun verifyRegistration(
        @Body request: VerifyRegistrationRequestDto
    ): Response<ApiResponseDto<LoginResponseDto>>

    @POST("api/v1/auth/student/login")
    suspend fun studentLogin(
        @Body request: StudentLoginRequestDto
    ): Response<ApiResponseDto<LoginResponseDto>>

    @POST("api/v1/auth/contact/login")
    suspend fun contactLogin(
        @Body request: ContactLoginRequestDto
    ): Response<ApiResponseDto<LoginResponseDto>>

    @POST("api/v1/auth/contact/register")
    suspend fun contactRegister(
        @Body request: ContactRegisterRequestDto
    ): Response<ApiResponseDto<LoginResponseDto>>

    @POST("api/v1/auth/logout")
    suspend fun logout(
        @Body request: LogoutRequestDto
    ): Response<ApiResponseDto<Void?>>
}

