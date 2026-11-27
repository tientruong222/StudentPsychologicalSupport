package com.example.studentpsychologicalsupport.data.remote.dto

data class AvailableSlotDto(
    val availabilityId: Int?,
    val counselorId: Int?,
    val counselorName: String?,
    val specialization: String?,
    val startTime: String?,
    val endTime: String?,
    val location: String?
)

data class BookAppointmentRequestDto(
    val availabilityId: Int,
    val reason: String?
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
    val createdAt: String?
)
