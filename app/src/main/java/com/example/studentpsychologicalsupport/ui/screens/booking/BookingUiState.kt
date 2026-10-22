package com.example.studentpsychologicalsupport.ui.screens.booking

import com.example.studentpsychologicalsupport.domain.model.BookingDateOption
import com.example.studentpsychologicalsupport.domain.model.Counselor
import com.example.studentpsychologicalsupport.domain.model.TimeSlot

/**
 * Trạng thái giao diện của màn hình Đặt lịch tham vấn (Screen 3.2).
 */
data class BookingUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val counselors: List<Counselor> = emptyList(),
    val selectedCounselorId: String? = null,
    val days: List<BookingDateOption> = emptyList(),
    val selectedDate: String? = null,
    val slots: List<TimeSlot> = emptyList(),
    val selectedSlot: String? = null,
    val reason: String = "",
    val isBookingSuccess: Boolean = false
)
