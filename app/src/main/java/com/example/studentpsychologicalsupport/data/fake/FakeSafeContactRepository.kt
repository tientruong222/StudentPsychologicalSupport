package com.example.studentpsychologicalsupport.data.fake

import com.example.studentpsychologicalsupport.domain.model.AlertResponseChoice
import com.example.studentpsychologicalsupport.domain.model.AlertsData
import com.example.studentpsychologicalsupport.domain.model.ContactInviteDetails
import com.example.studentpsychologicalsupport.domain.model.ContactInviteRequest
import com.example.studentpsychologicalsupport.domain.model.SafeContact
import com.example.studentpsychologicalsupport.domain.model.StudentAlert
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SafeContactRepository

/**
 * Fake Repository cho Module 5 (Mạng lưới an toàn & Người liên hệ).
 * - Mô phỏng cả thành công, thất bại và danh sách rỗng.
 * - Kiểm soát phân quyền nghiêm ngặt theo vai trò [UserRole].
 * - Tuân thủ an toàn: Số điện thoại luôn che, không bịa thông tin nhạy cảm.
 */
class FakeSafeContactRepository(
    var shouldReturnError: Boolean = false,
    var returnEmptyContacts: Boolean = false
) : SafeContactRepository {

    private val contactsList = if (returnEmptyContacts) {
        mutableListOf<SafeContact>()
    } else {
        mutableListOf(
            SafeContact(
                id = "sc-01",
                name = "Nguyễn Thị Mai",
                relationship = "Mẹ",
                maskedPhone = "09••••• 888",
                isPrimary = true,
                isVerified = true,
                allowSosAlert = true,
                grantedAt = "14:30 20/10/2026"
            ),
            SafeContact(
                id = "sc-02",
                name = "Nguyễn Văn Hùng",
                relationship = "Anh trai",
                maskedPhone = "03••••• 999",
                isPrimary = false,
                isVerified = false,
                allowSosAlert = false,
                grantedAt = null
            )
        )
    }

    private val activeAlertsList = mutableListOf(
        StudentAlert(
            id = "al-01",
            eventCode = "SK-8921",
            studentName = "Nguyễn Văn A",
            timestamp = "14:30, 23/10/2026",
            isClosed = false,
            statusText = "Chưa phản hồi",
            counselorInCharge = "Chuyên viên trực",
            location = null
        )
    )

    private val pastAlertsList = mutableListOf(
        StudentAlert(
            id = "al-02",
            eventCode = "SK-7712",
            studentName = "Nguyễn Văn A",
            timestamp = "20/10/2026",
            isClosed = true,
            statusText = "Đã kết thúc",
            counselorInCharge = "Chuyên viên trực"
        ),
        StudentAlert(
            id = "al-03",
            eventCode = "SK-6540",
            studentName = "Nguyễn Văn A",
            timestamp = "15/10/2026",
            isClosed = true,
            statusText = "Đính chính: bấm nhầm",
            counselorInCharge = "Chuyên viên trực"
        )
    )

    // === VAI TRÒ SINH VIÊN (STUDENT) ===

    override suspend fun getSafeContacts(role: UserRole): Result<List<SafeContact>> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ sinh viên mới có quyền xem danh bạ người liên hệ."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Không thể tải danh sách người liên hệ."))
        }
        return Result.success(contactsList.toList())
    }

    override suspend fun toggleSosPermission(
        contactId: String,
        allow: Boolean,
        role: UserRole
    ): Result<SafeContact> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ sinh viên mới có quyền đổi quyền cảnh báo SOS."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Không thể cập nhật quyền nhận cảnh báo SOS."))
        }
        val index = contactsList.indexOfFirst { it.id == contactId }
        if (index == -1) {
            return Result.failure(Exception("Không tìm thấy người liên hệ."))
        }
        val updated = contactsList[index].copy(
            allowSosAlert = allow,
            grantedAt = if (allow) "Vừa xong" else null
        )
        contactsList[index] = updated
        return Result.success(updated)
    }

    override suspend fun resendInvite(contactId: String, role: UserRole): Result<Unit> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ sinh viên mới có quyền gửi lại lời mời."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Không thể gửi lại lời mời."))
        }
        return Result.success(Unit)
    }

    override suspend fun addContact(request: ContactInviteRequest, role: UserRole): Result<SafeContact> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ sinh viên mới có quyền thêm người liên hệ."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Thêm người liên hệ thất bại."))
        }
        if (contactsList.size >= 2) {
            return Result.failure(IllegalStateException("Đã đạt giới hạn tối đa 2 người liên hệ an toàn."))
        }
        val masked = if (request.phoneNumber.length >= 3) {
            "09••••• " + request.phoneNumber.takeLast(3)
        } else {
            "09••••• [mẫu]"
        }
        val newContact = SafeContact(
            id = "sc-${System.currentTimeMillis()}",
            name = request.name,
            relationship = request.relationship,
            maskedPhone = masked,
            isPrimary = request.isPrimary,
            isVerified = false,
            allowSosAlert = request.allowSosAlert
        )
        contactsList.add(newContact)
        return Result.success(newContact)
    }

    // === VAI TRÒ NGƯỜI LIÊN HỆ (CONTACT) ===

    override suspend fun getInvitationDetails(role: UserRole): Result<ContactInviteDetails> {
        if (role != UserRole.CONTACT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ người liên hệ mới có quyền xem thông tin xác minh."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Không thể tải thông tin lời mời."))
        }
        return Result.success(
            ContactInviteDetails(
                studentName = "Nguyễn Văn A",
                maskedPhone = "09••••• 888"
            )
        )
    }

    override suspend fun verifyContactOtp(otp: String, role: UserRole): Result<Unit> {
        if (role != UserRole.CONTACT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ người liên hệ mới có quyền xác minh mã OTP."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Xác minh mã OTP thất bại."))
        }
        if (otp.length != 6) {
            return Result.failure(IllegalArgumentException("Mã OTP phải gồm 6 chữ số."))
        }
        return Result.success(Unit)
    }

    override suspend fun rejectInvitation(role: UserRole): Result<Unit> {
        if (role != UserRole.CONTACT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ người liên hệ mới có quyền từ chối lời mời."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Thao tác từ chối thất bại."))
        }
        return Result.success(Unit)
    }

    override suspend fun getAlerts(role: UserRole): Result<AlertsData> {
        if (role != UserRole.CONTACT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ người liên hệ mới có quyền xem danh sách cảnh báo."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Không thể tải danh sách cảnh báo."))
        }
        return Result.success(
            AlertsData(
                studentName = "Nguyễn Văn A",
                roleTitle = "Liên hệ chính",
                permissionStatus = "Đang hiệu lực",
                activeAlerts = activeAlertsList.toList(),
                pastAlerts = pastAlertsList.toList()
            )
        )
    }

    override suspend fun getEmergencyAlert(alertId: String, role: UserRole): Result<StudentAlert> {
        if (role != UserRole.CONTACT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ người liên hệ mới có quyền xem chi tiết cảnh báo khẩn."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Không thể tải chi tiết yêu cầu liên hệ khẩn."))
        }
        val alert = activeAlertsList.find { it.id == alertId || it.eventCode == alertId }
            ?: pastAlertsList.find { it.id == alertId || it.eventCode == alertId }
            ?: activeAlertsList.firstOrNull()
        return if (alert != null) {
            Result.success(alert)
        } else {
            Result.failure(Exception("Không tìm thấy cảnh báo yêu cầu."))
        }
    }

    override suspend fun respondToAlert(
        alertId: String,
        choice: AlertResponseChoice,
        role: UserRole
    ): Result<Unit> {
        if (role != UserRole.CONTACT) {
            return Result.failure(SecurityException("Truy cập bị từ chối: Chỉ người liên hệ mới có quyền phản hồi cảnh báo."))
        }
        if (shouldReturnError) {
            return Result.failure(Exception("Lỗi mô phỏng: Không thể gửi phản hồi cảnh báo."))
        }
        return Result.success(Unit)
    }
}
