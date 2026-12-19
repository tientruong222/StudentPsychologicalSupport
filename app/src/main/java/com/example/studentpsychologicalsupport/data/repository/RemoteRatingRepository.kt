package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.RatingApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.RatingItemResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.SubmitRatingRequestDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RemoteRatingRepository(
    private val ratingApiService: RatingApiService = NetworkModule.ratingApiService,
    sessionManager: SessionManager? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val gson: Gson = Gson()
) {
    private val explicitSessionManager: SessionManager? = sessionManager
    private val currentSessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    suspend fun submitRating(
        targetType: String,
        targetId: Int,
        stars: Int,
        comment: String?
    ): Result<RatingItemResponseDto> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"
            val request = SubmitRatingRequestDto(
                targetType = targetType,
                targetId = targetId,
                stars = stars,
                comment = comment?.trim()?.takeIf { it.isNotEmpty() }
            )
            val response = ratingApiService.submitRating(authHeader, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(Exception(msg))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendly = when (e) {
                is java.net.SocketTimeoutException -> "Quá thời gian kết nối máy chủ. Vui lòng thử lại."
                is java.io.IOException -> "Không thể kết nối đến máy chủ. Vui lòng kiểm tra mạng."
                else -> e.localizedMessage ?: "Không thể gửi đánh giá."
            }
            Result.failure(Exception(friendly, e))
        }
    }

    suspend fun getMyRatings(): Result<List<RatingItemResponseDto>> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"
            val response = ratingApiService.getMyRatings(authHeader)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(Exception(msg))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendly = when (e) {
                is java.net.SocketTimeoutException -> "Quá thời gian kết nối máy chủ. Vui lòng thử lại."
                is java.io.IOException -> "Không thể kết nối đến máy chủ. Vui lòng kiểm tra mạng."
                else -> e.localizedMessage ?: "Không thể tải danh sách đánh giá."
            }
            Result.failure(Exception(friendly, e))
        }
    }

    private fun parseErrorMessage(errorBody: String?, httpCode: Int): String {
        if (!errorBody.isNullOrBlank()) {
            try {
                val type = object : TypeToken<ApiResponseDto<Any?>>() {}.type
                val parsed: ApiResponseDto<Any?> = gson.fromJson(errorBody, type)
                if (!parsed.message.isNullOrBlank()) {
                    return parsed.message
                }
            } catch (_: Exception) {
            }
        }
        return when (httpCode) {
            400 -> "Thông tin đánh giá không hợp lệ."
            401 -> "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."
            403 -> "Bạn không có quyền thực hiện đánh giá này."
            404 -> "Không tìm thấy mục cần đánh giá."
            409 -> "Bạn đã gửi đánh giá cho mục này rồi."
            else -> "Không thể gửi đánh giá (Mã lỗi: $httpCode)."
        }
    }
}
