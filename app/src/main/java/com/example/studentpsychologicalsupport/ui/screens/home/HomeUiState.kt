package com.example.studentpsychologicalsupport.ui.screens.home

import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.SosEvent
import com.example.studentpsychologicalsupport.domain.model.StudentNotification
import com.example.studentpsychologicalsupport.ui.components.NavTab

/**
 * Trạng thái giao diện của màn hình Trang chủ (UDF theo ARCHITECTURE.md).
 */
data class HomeUiState(
    val studentName: String = "bạn",
    val avatarUrl: String? = null,
    val upcomingAppointment: Appointment? = null,
    val selectedTab: NavTab = NavTab.HOME,
    val isSosActive: Boolean = false,
    val activeSosEvent: SosEvent? = null,
    val isSosSending: Boolean = false,
    val hasUnreadNotifications: Boolean = false,
    val unreadNotificationCount: Int = 0,
    val notifications: List<StudentNotification> = emptyList(),
    val isLoadingNotifications: Boolean = false,
    val notificationsError: String? = null,
    val showNotificationsSheet: Boolean = false
)
