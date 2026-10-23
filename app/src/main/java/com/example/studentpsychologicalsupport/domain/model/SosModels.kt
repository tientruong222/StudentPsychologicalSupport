package com.example.studentpsychologicalsupport.domain.model

/**
 * Trạng thái của sự kiện khẩn cấp SOS trong Module 6.
 */
enum class SosStatus {
    SENT,        // 6.1 sossent: Đã gửi yêu cầu thành công
    FAILED,      // 6.2 sosfailed: Mạng gián đoạn hoặc chưa gửi được
    OFF_HOURS,   // 6.3 sosoffhours: Ngoài giờ phục vụ
    CANCELLED    // Người dùng đã bấm nhầm / hủy yêu cầu
}

/**
 * Một bước trong tiến trình xử lý SOS trên giao diện sossent.
 */
data class SosTimelineStep(
    val title: String,
    val subtitle: String,
    val isCompleted: Boolean,
    val isCurrent: Boolean
)

/**
 * Thực thể biểu diễn sự kiện SOS khẩn cấp trong toàn bộ Module 6.
 */
data class SosEvent(
    val id: String,
    val eventCode: String,
    val timestamp: String,
    val status: SosStatus,
    val nextShiftTime: String? = null,
    val primaryContactName: String? = null,
    val primaryContactPhone: String? = null,
    val timelineSteps: List<SosTimelineStep> = emptyList(),
    val supplementaryNote: String? = null,
    val isCancelled: Boolean = false
)
