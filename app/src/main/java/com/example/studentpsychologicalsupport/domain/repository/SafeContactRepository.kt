package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.AlertResponseChoice
import com.example.studentpsychologicalsupport.domain.model.AlertsData
import com.example.studentpsychologicalsupport.domain.model.ContactInviteDetails
import com.example.studentpsychologicalsupport.domain.model.ContactInviteRequest
import com.example.studentpsychologicalsupport.domain.model.InvitationCode
import com.example.studentpsychologicalsupport.domain.model.SafeContact
import com.example.studentpsychologicalsupport.domain.model.StudentAlert
import com.example.studentpsychologicalsupport.domain.model.UserRole

/**
 * Interface Repository quản lý mạng lưới an toàn và người liên hệ (Module 5).
 * Kiểm soát nghiêm ngặt theo vai trò [UserRole]:
 * - Các hàm của Sinh viên ([UserRole.STUDENT]): Screen 5.1 & 5.2.
 * - Các hàm của Người liên hệ ([UserRole.CONTACT]): Screen 5.3, 5.4, 5.5.
 */
interface SafeContactRepository {
    // === VAI TRÒ SINH VIÊN (STUDENT) ===
    suspend fun getSafeContacts(role: UserRole = UserRole.STUDENT): Result<List<SafeContact>>
    suspend fun toggleSosPermission(contactId: String, allow: Boolean, role: UserRole = UserRole.STUDENT): Result<SafeContact>
    suspend fun resendInvite(contactId: String, role: UserRole = UserRole.STUDENT): Result<Unit>

    /**
     * Tạo mã lời mời mới cho lời mời đang chờ và trả mã để hiện cho sinh viên (SE1-21).
     * Mặc định (repo giả lập) không có mã thật: trả null để màn hình chỉ báo đã gửi lại.
     */
    suspend fun issueInvitationCode(contactId: String, role: UserRole = UserRole.STUDENT): Result<InvitationCode?> =
        resendInvite(contactId, role).map { null }
    suspend fun addContact(request: ContactInviteRequest, role: UserRole = UserRole.STUDENT): Result<SafeContact>

    // === VAI TRÒ NGƯỜI LIÊN HỆ (CONTACT) ===
    suspend fun getInvitationDetails(role: UserRole = UserRole.CONTACT): Result<ContactInviteDetails>
    suspend fun verifyContactOtp(otp: String, role: UserRole = UserRole.CONTACT): Result<Unit>
    suspend fun rejectInvitation(role: UserRole = UserRole.CONTACT): Result<Unit>
    suspend fun getAlerts(role: UserRole = UserRole.CONTACT): Result<AlertsData>
    suspend fun getEmergencyAlert(alertId: String, role: UserRole = UserRole.CONTACT): Result<StudentAlert>
    suspend fun respondToAlert(alertId: String, choice: AlertResponseChoice, role: UserRole = UserRole.CONTACT): Result<Unit>
    suspend fun acknowledgeAlert(alertId: String, role: UserRole = UserRole.CONTACT): Result<Unit> = Result.success(Unit)
}
