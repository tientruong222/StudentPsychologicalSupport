package com.example.studentpsychologicalsupport.domain.model

data class StudentNotification(
    val id: Int,
    val appointmentId: Int?,
    val title: String,
    val body: String,
    val isRead: Boolean,
    val createdAtText: String
)

data class StudentNotificationsInbox(
    val unreadCount: Int,
    val items: List<StudentNotification>
)
