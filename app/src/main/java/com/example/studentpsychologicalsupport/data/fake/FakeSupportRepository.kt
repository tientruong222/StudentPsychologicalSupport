package com.example.studentpsychologicalsupport.data.fake

import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import com.example.studentpsychologicalsupport.domain.model.BookingDateOption
import com.example.studentpsychologicalsupport.domain.model.Counselor
import com.example.studentpsychologicalsupport.domain.model.SupportRequest
import com.example.studentpsychologicalsupport.domain.model.SupportRequestStatus
import com.example.studentpsychologicalsupport.domain.model.TimeSlot
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository

/**
 * Triển khai Fake Repository cho toàn bộ Module 3 (Tham vấn & Hỗ trợ sinh viên).
 * Mô phỏng:
 * - Đầy đủ 3 trạng thái của lịch hẹn: CONFIRMED (Đã xác nhận), PENDING (Chờ xác nhận), COMPLETED (Hoàn thành).
 * - Đầy đủ 3 trạng thái của yêu cầu hỗ trợ: PENDING (Chờ tiếp nhận), ACCEPTED (Đã tiếp nhận), CONVERTED_TO_APPOINTMENT (Đã chuyển lịch hẹn).
 * - Trường hợp danh sách rỗng qua cờ [returnEmptyList].
 * - Trường hợp lỗi hệ thống qua cờ [shouldReturnError].
 */
class FakeSupportRepository(
    var shouldReturnError: Boolean = false,
    var returnEmptyList: Boolean = false
) : SupportRepository {

    private val upcomingAppointments = mutableListOf(
        Appointment(
            id = "apt-01",
            dayOfWeek = "TH 5",
            dayOfMonth = "08",
            title = "09:00 · Trực tiếp",
            time = "09:00",
            locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
            status = AppointmentStatus.CONFIRMED
        ),
        Appointment(
            id = "apt-02",
            dayOfWeek = "TH 3",
            dayOfMonth = "13",
            title = "14:30 · Trực tiếp",
            time = "14:30",
            locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
            status = AppointmentStatus.PENDING
        )
    )

    private val pastAppointments = mutableListOf(
        Appointment(
            id = "apt-03",
            dayOfWeek = "TH 2",
            dayOfMonth = "28",
            title = "09:00 · Hoàn thành",
            time = "09:00",
            locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
            status = AppointmentStatus.COMPLETED,
            hasGuidanceNote = true,
            guidanceNoteText = "Có hướng dẫn mới từ chuyên viên"
        )
    )

    private val counselors = listOf(
        Counselor(
            id = "c1",
            name = "[Tên chuyên viên 1]",
            avatarInitials = "C1",
            specialty = "Học tập · Thích nghi môi trường"
        ),
        Counselor(
            id = "c2",
            name = "[Tên chuyên viên 2]",
            avatarInitials = "C2",
            specialty = "Quan hệ · Cảm xúc"
        )
    )

    private val bookingDays = listOf(
        BookingDateOption("T2", "05", "2026-10-05"),
        BookingDateOption("T3", "06", "2026-10-06"),
        BookingDateOption("T4", "07", "2026-10-07"),
        BookingDateOption("T5", "08", "2026-10-08"),
        BookingDateOption("T6", "09", "2026-10-09")
    )

    private val timeSlots = listOf(
        TimeSlot("08:00", isAvailable = true, availabilityId = "slot-08:00"),
        TimeSlot("09:00", isAvailable = false, availabilityId = "slot-09:00"), // Đã có người đặt (gạch ngang)
        TimeSlot("10:00", isAvailable = true, availabilityId = "slot-10:00"),
        TimeSlot("13:30", isAvailable = true, availabilityId = "slot-13:30"),
        TimeSlot("14:30", isAvailable = false, availabilityId = "slot-14:30"), // Đã có người đặt (gạch ngang)
        TimeSlot("15:30", isAvailable = true, availabilityId = "slot-15:30")
    )

    private val supportRequests = mutableListOf(
        SupportRequest(
            id = "req-03",
            code = "[YC-mã 3]",
            category = "Học tập",
            description = "Áp lực thi cử và chưa tìm được phương pháp ôn tập hiệu quả.",
            status = SupportRequestStatus.PENDING,
            submittedAt = "Gửi hôm nay 09:30",
            statusNote = "Chưa có chuyên viên phân loại"
        ),
        SupportRequest(
            id = "req-02",
            code = "[YC-mã 2]",
            category = "Quan hệ",
            description = "Bất đồng quan điểm với gia đình về định hướng tương lai.",
            status = SupportRequestStatus.ACCEPTED,
            submittedAt = "Gửi hôm qua 14:00",
            statusNote = "Chuyên viên sẽ liên hệ sớm"
        ),
        SupportRequest(
            id = "req-01",
            code = "[YC-mã 1]",
            category = "Tài chính",
            description = "Cần tư vấn hỗ trợ chi phí sinh hoạt kỳ tới.",
            status = SupportRequestStatus.CONVERTED_TO_APPOINTMENT,
            submittedAt = "Gửi 10/10/2026",
            statusNote = "Xem tại mục Lịch hẹn"
        )
    )

    override suspend fun getUpcomingAppointments(): Result<List<Appointment>> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải danh sách lịch hẹn sắp tới."))
        } else if (returnEmptyList) {
            Result.success(emptyList())
        } else {
            Result.success(upcomingAppointments.toList())
        }
    }

    override suspend fun getPastAppointments(): Result<List<Appointment>> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải danh sách lịch hẹn đã qua."))
        } else if (returnEmptyList) {
            Result.success(emptyList())
        } else {
            Result.success(pastAppointments.toList())
        }
    }

    override suspend fun cancelAppointment(appointmentId: String, reason: String): Result<Unit> {
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Hủy lịch hẹn thất bại."))
        }
        val trimmed = reason.trim()
        if (trimmed.isBlank()) {
            return Result.failure(Exception("Lý do hủy lịch không được để trống."))
        }
        val index = upcomingAppointments.indexOfFirst { it.id == appointmentId }
        if (index >= 0) {
            val removed = upcomingAppointments.removeAt(index)
            pastAppointments.add(
                0,
                removed.copy(
                    status = AppointmentStatus.CANCELLED,
                    cancelledReason = trimmed
                )
            )
        }
        return Result.success(Unit)
    }

    override suspend fun requestRescheduleAppointment(
        appointmentId: String,
        rescheduleNote: String
    ): Result<Unit> {
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Gửi đề nghị đổi lịch thất bại."))
        }
        val trimmed = rescheduleNote.trim()
        if (trimmed.isBlank()) {
            return Result.failure(Exception("Ghi chú đề nghị đổi lịch không được để trống."))
        }
        val index = upcomingAppointments.indexOfFirst { it.id == appointmentId }
        if (index >= 0) {
            upcomingAppointments[index] = upcomingAppointments[index].copy(
                status = AppointmentStatus.RESCHEDULE_REQUESTED,
                rescheduleNote = trimmed
            )
        }
        return Result.success(Unit)
    }

    override suspend fun getAvailableCounselors(): Result<List<Counselor>> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải danh sách chuyên viên."))
        } else {
            Result.success(counselors)
        }
    }

    override suspend fun getAvailableDays(counselorId: String?): Result<List<BookingDateOption>> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải danh sách ngày."))
        } else {
            Result.success(bookingDays)
        }
    }

    override suspend fun getTimeSlots(counselorId: String, date: String): Result<List<TimeSlot>> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải các suất giờ còn trống."))
        } else {
            Result.success(timeSlots)
        }
    }

    override suspend fun bookAppointment(availabilityId: String, reason: String): Result<Appointment> {
        val timeSlot = timeSlots.firstOrNull { it.availabilityId == availabilityId }?.time ?: availabilityId
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Đặt lịch không thành công."))
        } else {
            val newApt = Appointment(
                id = "apt-${System.currentTimeMillis()}",
                dayOfWeek = "T3",
                dayOfMonth = "06",
                title = "$timeSlot · Trực tiếp",
                time = timeSlot,
                locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
                status = AppointmentStatus.PENDING
            )
            upcomingAppointments.add(newApt)
            Result.success(newApt)
        }
    }

    override suspend fun submitSupportRequest(
        category: String,
        description: String
    ): Result<SupportRequest> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Gửi yêu cầu hỗ trợ thất bại."))
        } else {
            val newReq = SupportRequest(
                id = "req-${System.currentTimeMillis()}",
                code = "[YC-mã mới]",
                category = category,
                description = description,
                status = SupportRequestStatus.PENDING,
                submittedAt = "Gửi vừa xong",
                statusNote = "Chưa có chuyên viên phân loại"
            )
            supportRequests.add(0, newReq)
            Result.success(newReq)
        }
    }

    override suspend fun getSupportRequests(): Result<List<SupportRequest>> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải danh sách yêu cầu hỗ trợ."))
        } else if (returnEmptyList) {
            Result.success(emptyList())
        } else {
            Result.success(supportRequests.toList())
        }
    }
}
