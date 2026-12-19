package com.example.studentpsychologicalsupport.ui.screens.sossent

import com.example.studentpsychologicalsupport.domain.model.SosEvent

/**
 * Trạng thái giao diện màn hình 6.1 sossent (Yêu cầu khẩn cấp - Đã gửi).
 */
data class SosSentUiState(
    val isLoading: Boolean = false,
    val event: SosEvent? = null,
    val supplementaryNoteInput: String = "",
    val isNoteSubmitting: Boolean = false,
    val isNoteSaved: Boolean = false,
    val isCancelled: Boolean = false,
    val isClosedByCounselor: Boolean = false,
    val showCancelDialog: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null,
    val canRate: Boolean = false,
    val myRatingStars: Int? = null,
    val isFalseSos: Boolean = false,
    val showRatingDialog: Boolean = false,
    val isSubmittingRating: Boolean = false,
    val ratingError: String? = null
)
