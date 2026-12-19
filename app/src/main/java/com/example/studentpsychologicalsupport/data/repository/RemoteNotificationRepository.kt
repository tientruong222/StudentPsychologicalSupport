package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.NotificationApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.StudentNotificationItemResponseDto
import com.example.studentpsychologicalsupport.domain.model.StudentNotification
import com.example.studentpsychologicalsupport.domain.model.StudentNotificationsInbox
import com.example.studentpsychologicalsupport.domain.repository.NotificationRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class RemoteNotificationRepository(
    private val notificationApiService: NotificationApiService = NetworkModule.notificationApiService,
    sessionManager: SessionManager? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val gson: Gson = Gson()
) : NotificationRepository {

    private val explicitSessionManager: SessionManager? = sessionManager
    private val currentSessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    override suspend fun getMyNotifications(): Result<StudentNotificationsInbox> = withContext(ioDispatcher) {
        try {
            val response = notificationApiService.getMyNotifications(authHeader())
            val body = response.body()?.data
            if (response.isSuccessful && body != null) {
                val mappedItems = (body.items ?: emptyList()).mapNotNull(::mapItem)
                val unread = body.unreadCount?.toInt() ?: mappedItems.count { !it.isRead }
                Result.success(StudentNotificationsInbox(unreadCount = unread, items = mappedItems))
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyNetworkError(e, "Không thể tải thông báo."), e))
        }
    }

    override suspend fun markAsRead(notificationId: Int): Result<StudentNotification> = withContext(ioDispatcher) {
        try {
            val response = notificationApiService.markAsRead(authHeader(), notificationId)
            val data = response.body()?.data?.let(::mapItem)
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyNetworkError(e, "Không thể đánh dấu đã đọc."), e))
        }
    }

    override suspend fun markAllAsRead(): Result<Unit> = withContext(ioDispatcher) {
        try {
            val response = notificationApiService.markAllAsRead(authHeader())
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(friendlyNetworkError(e, "Không thể đánh dấu tất cả đã đọc."), e))
        }
    }

    private fun authHeader(): String {
        val token = currentSessionManager?.getAccessToken()
        return if (token.isNullOrBlank()) "" else "Bearer $token"
    }

    private fun mapItem(dto: StudentNotificationItemResponseDto): StudentNotification? {
        val id = dto.notificationId ?: return null
        val isSupportRequest = dto.type.equals("SUPPORT_REQUEST", ignoreCase = true) || dto.requestId != null
        return StudentNotification(
            id = id,
            appointmentId = dto.appointmentId,
            title = dto.title?.takeIf { it.isNotBlank() }
                ?: if (isSupportRequest) "Cập nhật yêu cầu hỗ trợ" else "Cập nhật lịch hẹn tham vấn",
            body = dto.body?.takeIf { it.isNotBlank() }
                ?: if (isSupportRequest) "Yêu cầu hỗ trợ của bạn vừa được cập nhật." else "Lịch hẹn tham vấn của bạn vừa được cập nhật.",
            isRead = dto.isRead == true || !dto.readAt.isNullOrBlank(),
            createdAtText = formatDateTime(dto.createdAt),
            type = dto.type,
            requestId = dto.requestId
        )
    }

    private fun formatDateTime(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val parsed = runCatching { LocalDateTime.parse(raw) }.getOrNull()
        return if (parsed != null) parsed.format(DISPLAY_FMT) else raw
    }

    private fun friendlyNetworkError(e: Exception, defaultMsg: String): String = when (e) {
        is java.net.SocketTimeoutException -> "Quá thời gian kết nối máy chủ. Vui lòng thử lại."
        is java.io.IOException -> "Không thể kết nối đến máy chủ. Vui lòng kiểm tra mạng."
        else -> e.localizedMessage ?: defaultMsg
    }

    private fun parseErrorMessage(errorBody: String?, httpCode: Int): String {
        if (!errorBody.isNullOrBlank()) {
            try {
                val type = object : TypeToken<ApiResponseDto<Any?>>() {}.type
                val parsed: ApiResponseDto<Any?> = gson.fromJson(errorBody, type)
                if (!parsed.message.isNullOrBlank()) return parsed.message
            } catch (_: Exception) {
            }
        }
        return when (httpCode) {
            401 -> "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."
            403 -> "Bạn không có quyền truy cập thông báo."
            404 -> "Không tìm thấy thông báo."
            else -> "Không thể xử lý yêu cầu (Mã lỗi: $httpCode)"
        }
    }

    private companion object {
        val DISPLAY_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")
    }
}
