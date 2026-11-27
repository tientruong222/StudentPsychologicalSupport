package com.example.studentpsychologicalsupport.domain.model

/**
 * Tùy chọn ngày trong tuần cho việc đặt lịch tham vấn (T2 - T6).
 */
data class BookingDateOption(
    val dayOfWeek: String, // "T2", "T3", "T4", "T5", "T6"
    val dayOfMonth: String, // "05", "06", ...
    val fullDateString: String // "2026-10-06"
)

/**
 * Suất giờ tham vấn (có thể còn trống hoặc đã có người đặt).
 */
data class TimeSlot(
    val time: String, // "08:00", "09:00", "10:00", "13:30", "14:30", "15:30"
    val isAvailable: Boolean = true,
    val availabilityId: String? = null // ID suất trên backend, dùng khi đặt lịch
)

/** Suất vừa bị người khác đặt trước (backend mã 4001): UI cần tải lại danh sách suất. */
class SlotTakenException(message: String) : Exception(message)
