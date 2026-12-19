package com.example.studentpsychologicalsupport.domain.model

/**
 * Trạng thái yêu cầu hỗ trợ phi khẩn cấp (Screen 3.4).
 * Có đủ 3 trạng thái theo thiết kế Stitch:
 * 1. [PENDING]: Chờ tiếp nhận (Warning - Vàng hổ phách)
 * 2. [ACCEPTED]: Đã tiếp nhận (Success - Xanh ngọc)
 * 3. [CONVERTED_TO_APPOINTMENT]: BE trả CLOSED; hiển thị "Đã kết thúc" vì yêu cầu/SOS đóng không nhất thiết có lịch hẹn
 */
enum class SupportRequestStatus {
    PENDING,
    ACCEPTED,
    CONVERTED_TO_APPOINTMENT
}

/**
 * Model đại diện cho một yêu cầu hỗ trợ tâm lý sinh viên đã gửi.
 */
data class SupportRequest(
    val id: String,
    val code: String, // Ví dụ: "[YC-mã 3]"
    val category: String, // "Học tập", "Quan hệ", "Tài chính", "Khó khăn khác"
    val description: String,
    val status: SupportRequestStatus,
    val submittedAt: String, // "Gửi 18/10/2026 09:30"
    val statusNote: String, // "Chưa có chuyên viên phân loại", "Chuyên viên sẽ liên hệ sớm", "Xem tại mục Lịch hẹn"
    val source: String = "NORMAL",
    val assignedCounselorName: String? = null,
    val resolutionNote: String? = null,
    val closedAt: String? = null,
    val isFalseSos: Boolean = false,
    val canRate: Boolean = false,
    val myRatingStars: Int? = null,
    val myRatingComment: String? = null
)
