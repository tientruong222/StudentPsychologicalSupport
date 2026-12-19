package com.example.studentpsychologicalsupport.domain.model

/**
 * Model chuyên viên tham vấn dùng cho màn hình Đặt lịch tham vấn (Screen 3.2).
 */
data class Counselor(
    val id: String,
    val name: String,
    val avatarInitials: String, // Ví dụ: "C1", "C2"
    val specialty: String, // Ví dụ: "Học tập · Thích nghi môi trường"
    val avatarUrl: String? = null,
    val assignedToCurrentStudent: Boolean = false,
    val averageRating: Double? = null,
    val ratingCount: Long = 0L
)
