package com.example.studentpsychologicalsupport.ui.screens.requestsent

import com.example.studentpsychologicalsupport.domain.model.SupportRequest

/**
 * Trạng thái giao diện của màn hình Danh sách yêu cầu đã gửi (Screen 3.4).
 */
data class RequestSentUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val requests: List<SupportRequest> = emptyList(),
    val requestToRate: SupportRequest? = null,
    val isSubmittingRating: Boolean = false,
    val ratingError: String? = null,
    val ratingSuccessMessage: String? = null
)
