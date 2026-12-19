package com.example.studentpsychologicalsupport.data.remote.dto

data class AvailableSlotDto(
    val availabilityId: Int?,
    val counselorId: Int?,
    val counselorName: String?,
    val specialization: String?,
    val startTime: String?,
    val endTime: String?,
    val location: String?,
    val counselorAvatarUrl: String? = null,
    val assignedToCurrentStudent: Boolean? = null,
    val averageRating: Double? = null,
    val ratingCount: Long? = null
)

data class BookAppointmentRequestDto(
    val availabilityId: Int,
    val reason: String?
)

data class CancelAppointmentRequestDto(
    val reason: String
)

data class RescheduleAppointmentRequestDto(
    val rescheduleNote: String
)

data class AppointmentResponseDto(
    val appointmentId: Int?,
    val status: String?,
    val counselorId: Int?,
    val counselorName: String?,
    val startTime: String?,
    val endTime: String?,
    val location: String?,
    val reason: String?,
    val createdAt: String?,
    val rescheduleNote: String? = null,
    val cancelledReason: String? = null,
    val confirmedAt: String? = null,
    val cancelledAt: String? = null,
    val counselorAvatarUrl: String? = null,
    val canRate: Boolean? = null,
    val myRatingStars: Int? = null,
    val myRatingComment: String? = null
)
