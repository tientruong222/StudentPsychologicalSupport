package com.example.studentpsychologicalsupport.ui.screens.sosoffhours

import com.example.studentpsychologicalsupport.domain.model.SosEvent

/**
 * Trạng thái giao diện màn hình 6.3 sosoffhours (SOS - Ngoài giờ phục vụ).
 */
data class SosOffHoursUiState(
    val isLoading: Boolean = false,
    val event: SosEvent? = null,
    val noteInput: String = "",
    val isNoteSubmitting: Boolean = false,
    val isNoteSaved: Boolean = false,
    val errorMessage: String? = null,
    val userMessage: String? = null
)
