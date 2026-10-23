package com.example.studentpsychologicalsupport.ui.screens.emergencyalert

import com.example.studentpsychologicalsupport.domain.model.AlertResponseChoice
import com.example.studentpsychologicalsupport.domain.model.StudentAlert

/**
 * Trạng thái giao diện màn hình Yêu cầu liên hệ khẩn (Screen 5.5).
 * Vai trò: [UserRole.CONTACT].
 */
data class EmergencyAlertUiState(
    val alertId: String = "",
    val alert: StudentAlert? = null,
    val selectedChoice: AlertResponseChoice? = null,
    val isConfirmedReceived: Boolean = false,
    val isLoading: Boolean = false,
    val isAccessDenied: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
)
