package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StudentNotificationItemResponseDto(
    @SerializedName("notificationId") val notificationId: Int? = null,
    @SerializedName("appointmentId") val appointmentId: Int? = null,
    @SerializedName("requestId") val requestId: Int? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("body") val body: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("isRead") val isRead: Boolean? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("readAt") val readAt: String? = null
)

data class StudentNotificationsResponseDto(
    @SerializedName("unreadCount") val unreadCount: Long? = null,
    @SerializedName("items") val items: List<StudentNotificationItemResponseDto>? = null
)
