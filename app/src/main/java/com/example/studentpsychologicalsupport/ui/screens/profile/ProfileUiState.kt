package com.example.studentpsychologicalsupport.ui.screens.profile

import com.example.studentpsychologicalsupport.domain.model.CounselorGuidance

/**
 * Trạng thái giao diện của màn hình Hồ sơ (Screen 2.2).
 */
data class ProfileUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val counselorName: String? = null,
    val counselorAvatarUrl: String? = null,
    val assignedDate: String? = null,
    val status: String = "Đang hỗ trợ",
    val guidances: List<CounselorGuidance> = emptyList()
)
