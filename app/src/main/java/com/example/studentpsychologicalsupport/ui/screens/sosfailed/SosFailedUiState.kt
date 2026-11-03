package com.example.studentpsychologicalsupport.ui.screens.sosfailed

import com.example.studentpsychologicalsupport.domain.model.SosEvent

/**
 * Trạng thái giao diện màn hình 6.2 sosfailed (SOS - Chưa gửi được).
 */
data class SosFailedUiState(
    val isRetrying: Boolean = false,
    val isSuccess: Boolean = false,
    val isUnauthorized: Boolean = false,
    val event: SosEvent? = null,
    val errorMessage: String? = null,
    val userMessage: String? = null
)
