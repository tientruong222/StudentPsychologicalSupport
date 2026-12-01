package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.BookingDateOption
import com.example.studentpsychologicalsupport.domain.model.Counselor
import com.example.studentpsychologicalsupport.domain.model.SupportRequest
import com.example.studentpsychologicalsupport.domain.model.TimeSlot

/**
 * Interface Repository quản lý toàn bộ nghiệp vụ Module 3: Tham vấn & Hỗ trợ sinh viên.
 * (ARCHITECTURE.md mục 4 & 11, Fake-first, Remote-ready).
 */
interface SupportRepository {
    // 3.1 Màn hình Lịch hẹn (Appointments)
    suspend fun getUpcomingAppointments(): Result<List<Appointment>>
    suspend fun getPastAppointments(): Result<List<Appointment>>
    suspend fun cancelAppointment(appointmentId: String, reason: String): Result<Unit>
    suspend fun requestRescheduleAppointment(appointmentId: String, rescheduleNote: String): Result<Unit>

    // 3.2 Màn hình Đặt lịch tham vấn (Booking)
    suspend fun getAvailableCounselors(): Result<List<Counselor>>
    suspend fun getAvailableDays(counselorId: String? = null): Result<List<BookingDateOption>>
    suspend fun getTimeSlots(counselorId: String, date: String): Result<List<TimeSlot>>
    /** Thất bại với [com.example.studentpsychologicalsupport.domain.model.SlotTakenException] khi suất đã có người đặt. */
    suspend fun bookAppointment(availabilityId: String, reason: String): Result<Appointment>

    // 3.3 & 3.4 Yêu cầu hỗ trợ (Support Requests)
    suspend fun submitSupportRequest(
        category: String,
        description: String
    ): Result<SupportRequest>
    suspend fun getSupportRequests(): Result<List<SupportRequest>>
}
