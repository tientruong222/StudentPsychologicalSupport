package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.AuthApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterRequestDto
import com.example.studentpsychologicalsupport.domain.model.OtpDispatchResult
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Triển khai Remote của [AuthRepository] kết nối trực tiếp với Backend Spring Boot.
 */
class RemoteAuthRepository(
    private val apiService: AuthApiService = NetworkModule.authApiService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val gson: Gson = Gson()
) : AuthRepository {

    override suspend fun register(
        studentCode: String,
        email: String,
        password: String,
        fullName: String?,
        phoneNumber: String?
    ): Result<String> = withContext(ioDispatcher) {
        try {
            val requestDto = RegisterRequestDto(
                username = studentCode.trim(),
                password = password,
                studentCode = studentCode.trim(),
                email = email.trim().lowercase(),
                fullName = fullName?.trim(),
                phoneNumber = phoneNumber?.trim()
            )

            val response = apiService.register(requestDto)
            if (response.isSuccessful) {
                val body = response.body()
                Result.success(body?.message ?: "Đăng ký tài khoản sinh viên thành công!")
            } else {
                // Đọc thông điệp lỗi JSON trả về từ GlobalExceptionHandler của Backend
                val errorBodyString = response.errorBody()?.string()
                val message = parseErrorMessage(errorBodyString, response.code())
                Result.failure(Exception(message))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendlyMessage = when {
                e is java.net.SocketTimeoutException -> "Quá thời gian kết nối đến máy chủ. Vui lòng thử lại sau."
                e is java.io.IOException -> "Không thể kết nối đến máy chủ Backend. Vui lòng kiểm tra địa chỉ mạng."
                else -> e.localizedMessage ?: "Đã xảy ra lỗi khi kết nối máy chủ."
            }
            Result.failure(Exception(friendlyMessage, e))
        }
    }

    override suspend fun sendPasswordRecoveryOtp(
        studentId: String,
        email: String
    ): Result<OtpDispatchResult> {
        // Tạm thời trả về giả lập cho tới khi tích hợp API OTP
        return Result.success(
            OtpDispatchResult(
                isSuccess = true,
                email = email.trim(),
                message = "Mã xác thực đã được gửi đến email trường của bạn."
            )
        )
    }

    override suspend fun verifyOtp(email: String, otp: String): Result<Boolean> {
        return Result.success(true)
    }

    override suspend fun resetPassword(
        email: String,
        newPassword: String,
        logoutAllDevices: Boolean
    ): Result<Unit> {
        return Result.success(Unit)
    }

    private fun parseErrorMessage(errorJson: String?, httpCode: Int): String {
        if (errorJson.isNullOrBlank()) {
            return "Lỗi máy chủ ($httpCode). Vui lòng thử lại sau."
        }
        return try {
            val type = object : TypeToken<ApiResponseDto<Any>>() {}.type
            val apiError = gson.fromJson<ApiResponseDto<Any>>(errorJson, type)

            // Nếu data là Map chứa lỗi validation chi tiết từng field (ví dụ: {"email": "..."})
            val dataObj = apiError.data
            if (dataObj is Map<*, *> && dataObj.isNotEmpty()) {
                val firstDetail = dataObj.values.firstOrNull()?.toString()
                if (!firstDetail.isNullOrBlank()) {
                    return firstDetail
                }
            }

            apiError.message.ifBlank { "Yêu cầu không hợp lệ ($httpCode)." }
        } catch (_: Exception) {
            "Lỗi máy chủ ($httpCode): $errorJson"
        }
    }
}
