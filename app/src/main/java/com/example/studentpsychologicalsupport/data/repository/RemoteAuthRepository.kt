package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.PasswordRecoveryDraft
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.AuthApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactRegisterRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ForgotPasswordRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.LoginResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ResetPasswordRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.VerifyPasswordResetOtpRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.VerifyRegistrationRequestDto
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.OtpDispatchResult
import com.example.studentpsychologicalsupport.domain.model.RegistrationChallenge
import com.example.studentpsychologicalsupport.domain.model.UserSession
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
import com.example.studentpsychologicalsupport.push.FcmTokenSyncManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Triển khai Remote của [AuthRepository] kết nối trực tiếp với Backend Spring Boot.
 */
class RemoteAuthRepository(
    private val apiService: AuthApiService = NetworkModule.authApiService,
    sessionManager: SessionManager? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val gson: Gson = Gson(),
    private val fcmTokenProvider: suspend () -> String? = { FcmTokenSyncManager().fetchCurrentTokenOrNull() }
) : AuthRepository {

    private val explicitSessionManager: SessionManager? = sessionManager

    /**
     * Resolve SessionManager lười mỗi lần dùng, không gán một lần lúc tạo.
     */
    private val sessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    override suspend fun register(
        studentCode: String,
        email: String,
        fullName: String?,
        phoneNumber: String?
    ): Result<RegistrationChallenge> = withContext(ioDispatcher) {
        try {
            val requestDto = RegisterRequestDto(
                studentCode = studentCode.trim(),
                email = email.trim().lowercase(),
                fullName = fullName?.trim(),
                phoneNumber = phoneNumber?.trim()
            )

            val response = apiService.register(requestDto)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(RegistrationChallenge(email = data.email))
            } else {
                // Đọc thông điệp lỗi JSON trả về từ GlobalExceptionHandler của Backend
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Đã xảy ra lỗi khi kết nối máy chủ."), e))
        }
    }

    override suspend fun verifyRegistration(
        email: String,
        otp: String,
        password: String,
        consentScopes: Set<String>
    ): Result<UserSession> = withContext(ioDispatcher) {
        try {
            val response = apiService.verifyRegistration(
                VerifyRegistrationRequestDto(
                    email = email.trim(),
                    otp = otp,
                    password = password,
                    confirmPassword = password,
                    consentScopes = consentScopes.sorted(),
                    platform = "ANDROID"
                )
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(saveSession(data))
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Đã xảy ra lỗi khi xác minh tài khoản."), e))
        }
    }

    override suspend fun sendPasswordRecoveryOtp(
        studentId: String,
        email: String
    ): Result<OtpDispatchResult> = withContext(ioDispatcher) {
        try {
            val sanitizedStudentCode = studentId.trim().substringBefore("@")
            val normalizedEmail = email.trim().lowercase()
            val response = apiService.forgotPassword(
                ForgotPasswordRequestDto(
                    studentCode = sanitizedStudentCode,
                    email = normalizedEmail
                )
            )
            val body = response.body()
            val data = body?.data
            if (response.isSuccessful && data != null) {
                Result.success(
                    OtpDispatchResult(
                        isSuccess = true,
                        email = data.email,
                        message = body.message.ifBlank { "Mã xác thực đã được gửi đến email trường của bạn." },
                        ttlSeconds = data.ttlSeconds?.toInt()
                    )
                )
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Không thể gửi mã xác thực. Vui lòng thử lại sau."), e))
        }
    }

    override suspend fun verifyOtp(email: String, otp: String): Result<Boolean> = withContext(ioDispatcher) {
        try {
            val response = apiService.verifyPasswordResetOtp(
                VerifyPasswordResetOtpRequestDto(
                    email = email.trim(),
                    otp = otp.trim()
                )
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null && data.resetToken.isNotBlank()) {
                PasswordRecoveryDraft.markOtpVerified(data.email, data.resetToken)
                Result.success(true)
            } else if (response.isSuccessful) {
                Result.failure(Exception("Phản hồi xác thực OTP không hợp lệ từ máy chủ."))
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Đã xảy ra lỗi khi xác thực mã OTP."), e))
        }
    }

    override suspend fun studentLogin(
        identifier: String,
        password: String
    ): Result<com.example.studentpsychologicalsupport.domain.model.UserSession> = withContext(ioDispatcher) {
        try {
            val trimmed = identifier.trim()
            val isPhoneNumber = trimmed.startsWith("+") ||
                    (trimmed.startsWith("0") && trimmed.length in 9..15 && trimmed.all { it.isDigit() })

            val response = if (isPhoneNumber) {
                apiService.contactLogin(
                    com.example.studentpsychologicalsupport.data.remote.dto.ContactLoginRequestDto(
                        phoneNumber = trimmed,
                        password = password
                    )
                )
            } else {
                apiService.studentLogin(
                    com.example.studentpsychologicalsupport.data.remote.dto.StudentLoginRequestDto(
                        identifier = trimmed,
                        password = password
                    )
                )
            }

            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(saveSession(response.body()!!.data!!))
            } else {
                val errorBodyString = response.errorBody()?.string()
                val message = parseErrorMessage(errorBodyString, response.code())
                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            val friendlyMessage = when {
                e is java.net.ConnectException -> "Không thể kết nối đến máy chủ Backend. Vui lòng kiểm tra địa chỉ mạng."
                e is java.net.SocketTimeoutException -> "Quá thời gian kết nối đến máy chủ. Vui lòng thử lại sau."
                else -> e.localizedMessage ?: "Đã xảy ra lỗi khi đăng nhập."
            }
            Result.failure(Exception(friendlyMessage, e))
        }
    }

    override suspend fun contactRegister(
        phoneNumber: String,
        invitationCode: String,
        password: String,
        confirmPassword: String
    ): Result<UserSession> = withContext(ioDispatcher) {
        try {
            val response = apiService.contactRegister(
                ContactRegisterRequestDto(
                    phoneNumber = phoneNumber.trim(),
                    invitationCode = invitationCode.trim(),
                    password = password,
                    confirmPassword = confirmPassword
                )
            )
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                // FCM token được đồng bộ ở màn hình Alerts qua FcmTokenSyncManager sau khi vào Contact graph
                Result.success(saveSession(data))
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Đã xảy ra lỗi khi đăng ký người liên hệ."), e))
        }
    }

    override suspend fun logout(): Result<Unit> = withContext(ioDispatcher) {
        try {
            val refreshToken = sessionManager?.getRefreshToken()
            if (!refreshToken.isNullOrBlank()) {
                val fcmToken = try {
                    fcmTokenProvider()?.takeIf { it.isNotBlank() }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    null
                }
                val logoutRequest = com.example.studentpsychologicalsupport.data.remote.dto.LogoutRequestDto(
                    refreshToken = refreshToken,
                    fcmToken = fcmToken
                )
                // Gửi request thu hồi refresh token và gỡ FCM token trên backend
                apiService.logout(logoutRequest)
            }
        } catch (_: Exception) {
            // Ngay cả khi backend lỗi kết nối, vẫn tiếp tục xóa session ở máy khách để đảm bảo an toàn
        } finally {
            // Xóa toàn bộ token và phiên lưu ở máy khách (Task SE1-61)
            sessionManager?.clearSession()
        }
        Result.success(Unit)
    }

    override suspend fun getActiveSession(): com.example.studentpsychologicalsupport.domain.model.UserSession? {
        return sessionManager?.getSession()
    }

    override suspend fun resetPassword(
        email: String,
        newPassword: String,
        logoutAllDevices: Boolean
    ): Result<Unit> = withContext(ioDispatcher) {
        try {
            val token = PasswordRecoveryDraft.resetToken
            if (token.isNullOrBlank()) {
                return@withContext Result.failure(
                    Exception("Phiên đặt lại mật khẩu đã hết hạn. Vui lòng xác thực lại mã OTP.")
                )
            }
            val response = apiService.resetPassword(
                ResetPasswordRequestDto(
                    email = email.trim(),
                    resetToken = token,
                    newPassword = newPassword,
                    confirmNewPassword = newPassword,
                    logoutAllDevices = logoutAllDevices
                )
            )
            if (response.isSuccessful) {
                PasswordRecoveryDraft.clear()
                if (logoutAllDevices) {
                    sessionManager?.clearSession()
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Không thể đặt lại mật khẩu. Vui lòng thử lại sau."), e))
        }
    }

    /** Lưu token và thông tin phiên làm việc vào máy khách (Task SE1-61) */
    private fun saveSession(data: LoginResponseDto): UserSession {
        val session = UserSession(
            userId = data.userId,
            username = data.username,
            fullName = data.fullName,
            studentCode = data.studentCode,
            role = data.role ?: "STUDENT",
            tokens = AuthTokens(
                accessToken = data.accessToken,
                refreshToken = data.refreshToken,
                tokenType = data.tokenType ?: "Bearer",
                expiresIn = data.expiresIn
            ),
            avatarUrl = data.avatarUrl
        )
        sessionManager?.saveSession(session)
        return session
    }

    override suspend fun uploadAvatar(
        bytes: ByteArray,
        mimeType: String,
        fileName: String
    ): Result<String?> = withContext(ioDispatcher) {
        try {
            val token = sessionManager?.getAccessToken()
            if (token.isNullOrBlank()) {
                return@withContext Result.failure(Exception("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."))
            }
            val safeMime = mimeType.ifBlank { "image/jpeg" }.toMediaTypeOrNull()
            val body = bytes.toRequestBody(safeMime)
            val part = MultipartBody.Part.createFormData("file", fileName, body)
            val response = apiService.uploadAvatar("Bearer $token", part)
            if (response.isSuccessful) {
                val newUrl = response.body()?.data?.avatarUrl
                sessionManager?.updateAvatarUrl(newUrl)
                Result.success(newUrl)
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Không thể tải lên ảnh đại diện."), e))
        }
    }

    override suspend fun deleteAvatar(): Result<Unit> = withContext(ioDispatcher) {
        try {
            val token = sessionManager?.getAccessToken()
            if (token.isNullOrBlank()) {
                return@withContext Result.failure(Exception("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."))
            }
            val response = apiService.deleteAvatar("Bearer $token")
            if (response.isSuccessful) {
                sessionManager?.updateAvatarUrl(null)
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Không thể xóa ảnh đại diện."), e))
        }
    }

    private fun networkErrorMessage(e: Exception, fallback: String): String = when (e) {
        is java.net.SocketTimeoutException -> "Quá thời gian kết nối đến máy chủ. Vui lòng thử lại sau."
        is java.io.IOException -> "Không thể kết nối đến máy chủ Backend. Vui lòng kiểm tra địa chỉ mạng."
        else -> e.localizedMessage ?: fallback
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
