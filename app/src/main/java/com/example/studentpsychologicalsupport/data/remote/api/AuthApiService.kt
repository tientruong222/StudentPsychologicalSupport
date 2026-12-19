package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.AvatarUploadResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.ChangePasswordRequestDto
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
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part

/**
 * Interface Retrofit định nghĩa các API Xác thực với Backend Spring Boot.
 */
interface AuthApiService {

    @GET("api/v1/auth/ping")
    suspend fun ping(): Response<ApiResponseDto<String>>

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

    @PUT("api/v1/auth/me/password")
    suspend fun changePassword(
        @Header("Authorization") authorization: String,
        @Body request: ChangePasswordRequestDto
    ): Response<ApiResponseDto<Void?>>

    @Multipart
    @POST("api/v1/auth/me/avatar")
    suspend fun uploadAvatar(
        @Header("Authorization") authorization: String,
        @Part file: MultipartBody.Part
    ): Response<ApiResponseDto<AvatarUploadResponseDto>>

    @DELETE("api/v1/auth/me/avatar")
    suspend fun deleteAvatar(
        @Header("Authorization") authorization: String
    ): Response<ApiResponseDto<Void?>>
}

