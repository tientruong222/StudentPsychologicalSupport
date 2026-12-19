package com.example.studentpsychologicalsupport.domain.model

/**
 * Model thuần Kotlin đại diện cho thông tin hồ sơ sinh viên (ARCHITECTURE.md mục 4, 11).
 * Tuân thủ quy định bảo mật:
 * - [psychologicalHistoryNotes] là dữ liệu tiền sử chăm sóc tâm lý nhạy cảm cao.
 * - TUYỆT ĐỐI không ghi log, không in ra Logcat/Console, không lưu trữ thô unencrypted.
 */
data class StudentProfile(
    val id: String,
    val fullName: String,
    val studentCode: String,
    val faculty: String,
    val className: String,
    val email: String,
    val phoneNumber: String,
    val counselorName: String? = null,
    val assignedDate: String? = null,
    val status: String = "Đang hỗ trợ",
    val verifiedContactsCount: Int = 0,
    val pendingContactsCount: Int = 0,
    val psychologicalHistoryNotes: String? = null,
    val avatarUrl: String? = null,
    val counselorAvatarUrl: String? = null
)
