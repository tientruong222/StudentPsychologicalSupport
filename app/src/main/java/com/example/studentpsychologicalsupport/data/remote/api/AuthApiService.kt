package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactLoginRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactRegisterRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ForgotPasswordRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ForgotPasswordResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.LoginResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.LogoutRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.ResetPasswordRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.VerifyPasswordResetOtpRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.VerifyPasswordResetOtpResponseDto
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

    @POST("api/v1/auth/forgot-password")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequestDto
    ): Response<ApiResponseDto<ForgotPasswordResponseDto>>

    @POST("api/v1/auth/forgot-password/verify")
    suspend fun verifyPasswordResetOtp(
        @Body request: VerifyPasswordResetOtpRequestDto
    ): Response<ApiResponseDto<VerifyPasswordResetOtpResponseDto>>

    @POST("api/v1/auth/reset-password")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequestDto
    ): Response<ApiResponseDto<Void?>>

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

