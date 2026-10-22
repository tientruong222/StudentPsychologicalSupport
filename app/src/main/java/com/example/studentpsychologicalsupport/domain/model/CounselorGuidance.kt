package com.example.studentpsychologicalsupport.domain.model

/**
 * Model thuần Kotlin đại diện cho nội dung hướng dẫn sau các buổi tham vấn từ chuyên viên.
 * Thiết kế bám sát Stitch màn hình Hồ sơ (Session Cards).
 */
data class CounselorGuidance(
    val id: String,
    val sessionTitle: String, // Ví dụ: "BUỔI 18/10/2026"
    val isShared: Boolean = true, // Stitch: "Được chia sẻ"
    val adviceText: String, // Lời khuyên, bài tập chuyên viên chia sẻ sau buổi tham vấn
    val nextAppointmentInfo: String? = null // Ví dụ: "25/10/2026 09:30" hoặc null
)
