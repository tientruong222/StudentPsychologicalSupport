package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.StudentNotification
import com.example.studentpsychologicalsupport.domain.model.StudentNotificationsInbox

interface NotificationRepository {
    suspend fun getMyNotifications(): Result<StudentNotificationsInbox>
    suspend fun markAsRead(notificationId: Int): Result<StudentNotification>
    suspend fun markAllAsRead(): Result<Unit>
}
