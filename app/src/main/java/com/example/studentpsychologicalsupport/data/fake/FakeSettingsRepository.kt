package com.example.studentpsychologicalsupport.data.fake

import com.example.studentpsychologicalsupport.domain.model.ContactPermissionSettings
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacyMode
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacySettings
import com.example.studentpsychologicalsupport.domain.model.ServiceStatusType
import com.example.studentpsychologicalsupport.domain.model.StudentPersonalDetails
import com.example.studentpsychologicalsupport.domain.model.SystemServiceItem
import com.example.studentpsychologicalsupport.domain.model.SystemStatusReport
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SettingsRepository

/**
 * Fake Repository cho Module 7 (Màn hình bổ sung & Cài đặt hệ thống).
 * Mô phỏng đầy đủ thành công, thất bại và kiểm tra phân quyền chặt chẽ.
 */
class FakeSettingsRepository(
    var shouldReturnError: Boolean = false
) : SettingsRepository {

    private var personalDetails = StudentPersonalDetails(
        studentId = "21120485",
        fullName = "Nguyễn Văn An",
        schoolEmail = "21120485@hcmus.edu.vn",
        birthDate = "18/10/2003",
        gender = "Nam",
        phone = "0912 345 678",
        department = "CNTT & TT",
        className = "K66-CLC",
        isSsoSynced = true
    )

    private var contactSettings = ContactPermissionSettings(
        id = SAMPLE_CONTACT_ID,
        contactName = "Bà Lê Thị Thu Dung",
        relationship = "Mẹ",
        maskedPhone = "09••••• [456]",
        isVerified = true,
        allowSosAlert = true,
        grantedAt = "08:30 15/10/2026",
        allowCounselorCall = true,
        allowEmergencyLocation = true
    )

    private var locationSettings = LocationPrivacySettings(
        isGpsMasterEnabled = true,
        privacyMode = LocationPrivacyMode.SOS_ONLY
    )

    override suspend fun getPersonalDetails(role: UserRole): Result<StudentPersonalDetails> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền xem thông tin cá nhân."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Lỗi hệ thống khi tải thông tin cá nhân."))
        }
        return Result.success(personalDetails)
    }

    override suspend fun updatePhoneNumber(newPhone: String, role: UserRole): Result<Unit> {
        return updatePersonalDetails(
            phone = newPhone,
            personalEmail = personalDetails.personalEmail,
            address = personalDetails.address,
            role = role
        )
    }

    override suspend fun updatePersonalDetails(
        phone: String,
        personalEmail: String,
        address: String,
        role: UserRole
    ): Result<Unit> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền cập nhật thông tin cá nhân."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Không thể cập nhật thông tin cá nhân vào lúc này."))
        }
        if (phone.isBlank() || phone.length < 9) {
            return Result.failure(IllegalArgumentException("Số điện thoại không hợp lệ."))
        }
        personalDetails = personalDetails.copy(
            phone = phone,
            personalEmail = personalEmail,
            address = address
        )
        return Result.success(Unit)
    }

    override suspend fun changePassword(
        currentPass: String,
        newPass: String,
        confirmPass: String,
        role: UserRole
    ): Result<Unit> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền đổi mật khẩu."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Lỗi máy chủ khi đổi mật khẩu."))
        }
        if (currentPass.isBlank()) {
            return Result.failure(IllegalArgumentException("Vui lòng nhập mật khẩu hiện tại."))
        }
        if (newPass.length < 8) {
            return Result.failure(IllegalArgumentException("Mật khẩu mới cần tối thiểu 8 ký tự."))
        }
        if (newPass != confirmPass) {
            return Result.failure(IllegalArgumentException("Mật khẩu xác nhận không khớp."))
        }
        return Result.success(Unit)
    }

    override suspend fun getContactSettings(
        contactId: String,
        role: UserRole
    ): Result<ContactPermissionSettings> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền cài đặt người liên hệ."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Lỗi khi tải cài đặt người liên hệ."))
        }
        return Result.success(contactSettings)
    }

    override suspend fun saveContactSettings(
        settings: ContactPermissionSettings,
        role: UserRole
    ): Result<Unit> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền lưu cài đặt người liên hệ."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Không thể lưu cài đặt người liên hệ."))
        }
        contactSettings = settings
        return Result.success(Unit)
    }

    override suspend fun unlinkContact(contactId: String, role: UserRole): Result<Unit> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền hủy liên kết người liên hệ."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Không thể hủy liên kết lúc này."))
        }
        return Result.success(Unit)
    }

    override suspend fun getLocationPrivacySettings(role: UserRole): Result<LocationPrivacySettings> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền truy cập cài đặt vị trí."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Không thể tải cài đặt chia sẻ vị trí."))
        }
        return Result.success(locationSettings)
    }

    override suspend fun saveLocationPrivacySettings(
        settings: LocationPrivacySettings,
        role: UserRole
    ): Result<Unit> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền lưu cài đặt vị trí."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Không thể lưu cài đặt vị trí."))
        }
        locationSettings = settings
        return Result.success(Unit)
    }

    override suspend fun checkSystemStatus(): Result<SystemStatusReport> {
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Không thể kết nối đến máy chủ chẩn đoán."))
        }
        val report = SystemStatusReport(
            latencyMs = 340,
            retryAfterSeconds = 8,
            progressPercent = 78,
            isConnected = false,
            services = listOf(
                SystemServiceItem(
                    id = "srv-01",
                    title = "Cổng định danh sinh viên (SSO)",
                    subtitle = "Xác thực tài khoản ĐH",
                    statusText = "Bình thường",
                    statusType = ServiceStatusType.NORMAL
                ),
                SystemServiceItem(
                    id = "srv-02",
                    title = "Thông báo khẩn cấp (FCM)",
                    subtitle = "Đang làm mới token thiết bị",
                    statusText = "Đang tải lại",
                    statusType = ServiceStatusType.REFRESHING
                ),
                SystemServiceItem(
                    id = "srv-03",
                    title = "Dữ liệu tư vấn trực tuyến",
                    subtitle = "Mã lỗi: #ERR_503_GATEWAY",
                    statusText = "Chậm phản hồi",
                    statusType = ServiceStatusType.WARNING
                )
            )
        )
        return Result.success(report)
    }

    companion object {
        /** ID người liên hệ mẫu, chỉ dùng cho Preview và unit test */
        const val SAMPLE_CONTACT_ID = "CT-89420"
    }
}
