package com.example.studentpsychologicalsupport.ui.screens.alerts

import com.example.studentpsychologicalsupport.domain.model.StudentAlert

/**
 * Trạng thái giao diện màn hình Danh sách cảnh báo (Screen 5.4).
 * Vai trò: [UserRole.CONTACT].
 */
data class AlertsUiState(
    val isLoading: Boolean = false,
    val isAccessDenied: Boolean = false,
    val studentName: String = "",
    val roleTitle: String = "",
    val permissionStatus: String = "",
    val activeAlerts: List<StudentAlert> = emptyList(),
    val pastAlerts: List<StudentAlert> = emptyList(),
    val errorMessage: String? = null,
    val contactFullName: String = "Người liên hệ",
    val avatarUrl: String? = null,
    val isUploadingAvatar: Boolean = false,
    val avatarMessage: String? = null
)
