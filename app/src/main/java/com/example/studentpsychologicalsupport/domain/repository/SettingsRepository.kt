package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.ContactPermissionSettings
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacySettings
import com.example.studentpsychologicalsupport.domain.model.StudentPersonalDetails
import com.example.studentpsychologicalsupport.domain.model.SystemStatusReport
import com.example.studentpsychologicalsupport.domain.model.UserRole

/**
 * Interface Repository quản lý các nghiệp vụ cài đặt, hồ sơ bổ sung và trạng thái kết nối hệ thống (Module 7).
 */
interface SettingsRepository {
    /**
     * Lấy thông tin cá nhân chi tiết của sinh viên (Màn 7.1 personalinfo).
     */
    suspend fun getPersonalDetails(role: UserRole = UserRole.STUDENT): Result<StudentPersonalDetails>

    /**
     * Cập nhật số điện thoại cá nhân (Màn 7.1 personalinfo).
     */
    suspend fun updatePhoneNumber(newPhone: String, role: UserRole = UserRole.STUDENT): Result<Unit>

    /**
     * Cập nhật toàn bộ thông tin liên lạc cá nhân (Màn 7.1 personalinfo).
     */
    suspend fun updatePersonalDetails(
        phone: String,
        personalEmail: String,
        address: String,
        role: UserRole = UserRole.STUDENT
    ): Result<Unit>

    /**
     * Đổi mật khẩu tài khoản sinh viên (Màn 7.2 changepassword).
     */
    suspend fun changePassword(
        currentPass: String,
        newPass: String,
        confirmPass: String,
        role: UserRole = UserRole.STUDENT
    ): Result<Unit>

    /**
     * Lấy cài đặt quyền hạn của một người liên hệ an toàn (Màn 7.3 contactsettings).
     */
    suspend fun getContactSettings(
        contactId: String = "sc-01",
        role: UserRole = UserRole.STUDENT
    ): Result<ContactPermissionSettings>

    /**
     * Lưu thay đổi cài đặt người liên hệ an toàn (Màn 7.3 contactsettings).
     */
    suspend fun saveContactSettings(
        settings: ContactPermissionSettings,
        role: UserRole = UserRole.STUDENT
    ): Result<Unit>

    /**
     * Hủy liên kết vai trò Người liên hệ (Màn 7.3 contactsettings).
     */
    suspend fun unlinkContact(
        contactId: String,
        role: UserRole = UserRole.STUDENT
    ): Result<Unit>

    /**
     * Lấy cài đặt quyền chia sẻ vị trí khẩn cấp (Màn 7.4 locationsettings).
     */
    suspend fun getLocationPrivacySettings(
        role: UserRole = UserRole.STUDENT
    ): Result<LocationPrivacySettings>

    /**
     * Lưu cài đặt quyền chia sẻ vị trí khẩn cấp (Màn 7.4 locationsettings).
     */
    suspend fun saveLocationPrivacySettings(
        settings: LocationPrivacySettings,
        role: UserRole = UserRole.STUDENT
    ): Result<Unit>

    /**
     * Kiểm tra trạng thái hệ thống và chẩn đoán kết nối mạng (Màn 7.5 networkerror).
     */
    suspend fun checkSystemStatus(): Result<SystemStatusReport>
}
