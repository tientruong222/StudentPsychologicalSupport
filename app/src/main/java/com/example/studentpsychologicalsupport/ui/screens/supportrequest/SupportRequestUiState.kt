package com.example.studentpsychologicalsupport.ui.screens.supportrequest

/**
 * Trạng thái giao diện của màn hình Gửi yêu cầu hỗ trợ (Screen 3.3).
 */
data class SupportRequestUiState(
    val selectedCategory: String = "Học tập",
    val description: String = "",
    val maxDescriptionLength: Int = 1000,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSubmitSuccess: Boolean = false
)
