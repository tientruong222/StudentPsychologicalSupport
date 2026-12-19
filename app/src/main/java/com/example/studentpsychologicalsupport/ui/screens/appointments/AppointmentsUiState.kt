package com.example.studentpsychologicalsupport.ui.screens.appointments

import com.example.studentpsychologicalsupport.domain.model.Appointment

enum class AppointmentsTab {
    UPCOMING, // Sắp tới
    PAST      // Đã qua
}

/**
 * Trạng thái giao diện của màn hình Lịch hẹn (Screen 3.1).
 */
data class AppointmentsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedTab: AppointmentsTab = AppointmentsTab.UPCOMING,
    val upcomingAppointments: List<Appointment> = emptyList(),
    val pastAppointments: List<Appointment> = emptyList(),
    val appointmentToCancel: Appointment? = null,
    val appointmentToReschedule: Appointment? = null,
    val cancelReasonInput: String = "",
    val rescheduleNoteInput: String = "",
    val dialogInputError: String? = null,
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val appointmentToRate: Appointment? = null,
    val isSubmittingRating: Boolean = false,
    val ratingError: String? = null
)
