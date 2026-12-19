package com.example.studentpsychologicalsupport.domain.model

/**
 * Dữ liệu chi tiết hồ sơ cá nhân sinh viên (Màn 7.1 personalinfo).
 */
data class StudentPersonalDetails(
    val studentId: String,
    val fullName: String,
    val schoolEmail: String,
    val birthDate: String,
    val gender: String,
    val phone: String,
    val department: String,
    val className: String,
    val personalEmail: String = "nguyen.van.an2003@gmail.com",
    val address: String = "Phòng 402, Nhà B3, Ký túc xá Khu B, ĐHQG-HCM, TP. Dĩ An, Bình Dương",
    val isSsoSynced: Boolean = true,
    val avatarUrl: String? = null
)

/**
 * Cài đặt quyền hạn chi tiết cho người liên hệ an toàn (Màn 7.3 contactsettings).
 */
data class ContactPermissionSettings(
    val id: String,
    val priority: Int = 1,
    val contactName: String,
    val relationship: String,
    val maskedPhone: String,
    val isVerified: Boolean = true,
    val allowSosAlert: Boolean = true,
    val grantedAt: String = "08:30 15/10/2026",
    val allowCounselorCall: Boolean = true,
    val allowEmergencyLocation: Boolean = true
)

/**
 * Chế độ riêng tư chia sẻ vị trí (Màn 7.4 locationsettings).
 */
enum class LocationPrivacyMode {
    SOS_ONLY,               // Chỉ chia sẻ khi kích hoạt nút SOS (Khuyên dùng)
    APPOINTMENT_CHECKIN,    // Chia sẻ khi có phiên tham vấn trực tiếp
    NEVER                   // Không bao giờ chia sẻ vị trí
}

/**
 * Cài đặt quyền chia sẻ vị trí khẩn cấp (Màn 7.4 locationsettings).
 */
data class LocationPrivacySettings(
    val isGpsMasterEnabled: Boolean = true,
    val privacyMode: LocationPrivacyMode = LocationPrivacyMode.SOS_ONLY
)

/**
 * Loại trạng thái dịch vụ (Màn 7.5 networkerror).
 */
enum class ServiceStatusType {
    NORMAL,       // Bình thường (Xanh)
    REFRESHING,   // Đang tải lại (Vàng)
    WARNING       // Chậm phản hồi / Lỗi (Đỏ cam)
}

/**
 * Chi tiết trạng thái từng dịch vụ trong hệ thống (Màn 7.5 networkerror).
 */
data class SystemServiceItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val statusText: String,
    val statusType: ServiceStatusType
)

/**
 * Báo cáo tổng quan trạng thái hệ thống và lỗi kết nối (Màn 7.5 networkerror).
 */
data class SystemStatusReport(
    val latencyMs: Int = 340,
    val retryAfterSeconds: Int = 8,
    val progressPercent: Int = 78,
    val isConnected: Boolean = false,
    val services: List<SystemServiceItem> = emptyList()
)
