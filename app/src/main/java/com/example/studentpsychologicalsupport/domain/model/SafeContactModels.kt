package com.example.studentpsychologicalsupport.domain.model

/**
 * Vai trò người dùng trong hệ thống (ARCHITECTURE.md mục 6 và 11).
 * - [STUDENT]: Sinh viên (sở hữu Module 1, 2, 3, 4, 5.1, 5.2, 6).
 * - [CONTACT]: Người liên hệ an toàn (sở hữu Module 5.3, 5.4, 5.5).
 */
enum class UserRole {
    STUDENT,
    CONTACT
}

/**
 * Mô hình người liên hệ an toàn của sinh viên (Screen 5.1 & 5.2).
 * Tối đa 2 người: 1 liên hệ chính, 1 dự phòng.
 * Số điện thoại luôn được che (masked) để đảm bảo an toàn riêng tư, không lưu thô.
 */
/**
 * Mã lời mời 6 số sinh viên đọc cho người liên hệ (SE1-21). Chỉ có ngay lúc tạo; server chỉ lưu dạng băm.
 */
data class InvitationCode(
    val contactName: String,
    val code: String,
    val expiresAt: String? = null // Định dạng hiển thị "HH:mm dd/MM/yyyy"
)

data class SafeContact(
    val id: String,
    val name: String,
    val relationship: String, // Ví dụ: "Mẹ", "Anh trai"
    val maskedPhone: String, // Ví dụ: "09••••• 888"
    val isPrimary: Boolean, // true = Liên hệ chính, false = Dự phòng
    val isVerified: Boolean,
    val allowSosAlert: Boolean,
    val grantedAt: String? = null, // Thời điểm cấp quyền ví dụ: "14:30 20/10/2026"
    val invitationCode: InvitationCode? = null // Có khi vừa gửi lời mời (để hiện mã cho sinh viên)
)

/**
 * Dữ liệu yêu cầu thêm người liên hệ mới (Screen 5.2).
 */
data class ContactInviteRequest(
    val name: String,
    val relationship: String,
    val phoneNumber: String,
    val isPrimary: Boolean,
    val allowSosAlert: Boolean = true
)

/**
 * Thông tin cảnh báo gửi tới người liên hệ (Screen 5.4 & 5.5).
 */
data class StudentAlert(
    val id: String,
    val eventCode: String, // Ví dụ: "SK-8921"
    val studentName: String,
    val timestamp: String, // Ví dụ: "14:30, 23/10/2026"
    val isClosed: Boolean, // false: cảnh báo đang mở, true: đã kết thúc
    val statusText: String, // "Chưa phản hồi", "Đã kết thúc", "Đính chính: bấm nhầm"
    val counselorInCharge: String = "Chuyên viên trực",
    val counselorPhone: String? = null,
    val phoneSource: String? = null,
    val isCounselorAssigned: Boolean = false,
    val isFalseSos: Boolean = false,
    val location: String? = null, // Vị trí chỉ hiển thị nếu sinh viên đã cho phép
    val canHelp: Boolean? = null, // Câu trả lời đã lưu trên server; null = chưa trả lời
    val isAcknowledged: Boolean = false // Đã xác nhận tiếp nhận (recipientAck != null)
)

/**
 * Tổng hợp dữ liệu hiển thị màn hình Cảnh báo của người liên hệ (Screen 5.4).
 */
data class AlertsData(
    val studentName: String,
    val roleTitle: String, // "Liên hệ chính" hoặc "Dự phòng"
    val permissionStatus: String, // "Đang hiệu lực"
    val activeAlerts: List<StudentAlert>,
    val pastAlerts: List<StudentAlert>
)

/**
 * Lựa chọn phản hồi của người liên hệ đối với cảnh báo khẩn (Screen 5.5).
 */
enum class AlertResponseChoice {
    CAN_SUPPORT,
    CANNOT_SUPPORT
}
