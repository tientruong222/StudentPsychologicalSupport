package com.example.studentpsychologicalsupport.ui.screens.studentdetail

import com.example.studentpsychologicalsupport.domain.model.StudentProfile

/**
 * Trạng thái giao diện của màn hình Cá nhân / Hồ sơ sinh viên (Screen 2.3).
 * Lưu ý: [profile] có chứa ghi chú tiền sử tâm lý nhạy cảm; TUYỆT ĐỐI không ghi log hay lưu thô.
 */
data class StudentDetailUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val profile: StudentProfile? = null,
    val showLogoutDialog: Boolean = false,
    val isLoggedOut: Boolean = false
)
