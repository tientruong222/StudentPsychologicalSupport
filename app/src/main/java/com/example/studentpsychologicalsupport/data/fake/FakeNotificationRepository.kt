package com.example.studentpsychologicalsupport.data.fake

import com.example.studentpsychologicalsupport.domain.model.StudentNotification
import com.example.studentpsychologicalsupport.domain.model.StudentNotificationsInbox
import com.example.studentpsychologicalsupport.domain.repository.NotificationRepository

class FakeNotificationRepository(
    var shouldReturnError: Boolean = false,
    initialItems: List<StudentNotification> = listOf(
        StudentNotification(
            id = 1,
            appointmentId = 101,
            title = "Lịch hẹn tham vấn đã được xác nhận",
            body = "Lịch hẹn lúc 09:00 ngày 10/12/2026 đã được chuyên viên xác nhận. Mở mục Lịch hẹn để xem chi tiết.",
            isRead = false,
            createdAtText = "15:30 04/12/2026"
        ),
        StudentNotification(
            id = 2,
            appointmentId = 100,
            title = "Chuyên viên giữ nguyên lịch hẹn",
            body = "Lịch hẹn lúc 14:00 ngày 08/12/2026 được giữ nguyên khung giờ cũ.",
            isRead = true,
            createdAtText = "10:15 03/12/2026"
        )
    )
) : NotificationRepository {

    private val items = initialItems.toMutableList()

    override suspend fun getMyNotifications(): Result<StudentNotificationsInbox> {
        if (shouldReturnError) {
            return Result.failure(Exception("Không thể tải danh sách thông báo."))
        }
        return Result.success(
            StudentNotificationsInbox(
                unreadCount = items.count { !it.isRead },
                items = items.toList()
            )
        )
    }

    override suspend fun markAsRead(notificationId: Int): Result<StudentNotification> {
        if (shouldReturnError) {
            return Result.failure(Exception("Không thể cập nhật trạng thái đã đọc."))
        }
        val idx = items.indexOfFirst { it.id == notificationId }
        if (idx < 0) return Result.failure(Exception("Không tìm thấy thông báo."))
        val updated = items[idx].copy(isRead = true)
        items[idx] = updated
        return Result.success(updated)
    }

    override suspend fun markAllAsRead(): Result<Unit> {
        if (shouldReturnError) {
            return Result.failure(Exception("Không thể đánh dấu tất cả là đã đọc."))
        }
        items.replaceAll { it.copy(isRead = true) }
        return Result.success(Unit)
    }
}
