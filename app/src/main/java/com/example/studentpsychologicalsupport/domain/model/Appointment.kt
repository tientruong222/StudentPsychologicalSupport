package com.example.studentpsychologicalsupport.domain.model

/**
 * Trạng thái của lịch hẹn tham vấn.
 */
enum class AppointmentStatus {
    CONFIRMED,
    PENDING,
    RESCHEDULE_REQUESTED,
    COMPLETED,
    CANCELLED,
    NO_SHOW,
    EXPIRED
}

/**
 * Model thuần Kotlin đại diện cho một lịch hẹn tham vấn.
 * Tuân thủ ARCHITECTURE.md: Không phụ thuộc vào Android hay framework.
 */
data class Appointment(
    val id: String,
    val dayOfWeek: String,
    val dayOfMonth: String,
    val title: String,
    val time: String,
    val locationOrCounselor: String,
    val status: AppointmentStatus = AppointmentStatus.CONFIRMED,
    val hasGuidanceNote: Boolean = false,
    val guidanceNoteText: String? = null,
    val rescheduleNote: String? = null,
    val cancelledReason: String? = null,
    val counselorName: String? = null,
    val counselorAvatarUrl: String? = null,
    val canRate: Boolean = false,
    val myRatingStars: Int? = null,
    val myRatingComment: String? = null
)
