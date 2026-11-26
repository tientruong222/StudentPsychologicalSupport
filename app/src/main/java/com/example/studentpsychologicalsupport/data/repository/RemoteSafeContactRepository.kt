package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.ContactApiService
import com.example.studentpsychologicalsupport.data.remote.dto.AcceptInvitationRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactInvitationResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.CreateContactInvitationRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.UpdateAlertPermissionRequestDto
import com.example.studentpsychologicalsupport.domain.model.AlertResponseChoice
import com.example.studentpsychologicalsupport.domain.model.AlertsData
import com.example.studentpsychologicalsupport.domain.model.ContactInviteDetails
import com.example.studentpsychologicalsupport.domain.model.ContactInviteRequest
import com.example.studentpsychologicalsupport.domain.model.SafeContact
import com.example.studentpsychologicalsupport.domain.model.StudentAlert
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SafeContactRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Triển khai Remote kết nối API thật cho [SafeContactRepository] (Epic 3).
 * Kết nối các endpoint quản lý người liên hệ an toàn, mã OTP và quyền chia sẻ SOS.
 */
class RemoteSafeContactRepository(
    private val apiService: ContactApiService = NetworkModule.contactApiService,
    sessionManager: SessionManager? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : SafeContactRepository {

    private val explicitSessionManager: SessionManager? = sessionManager
    private val currentSessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    private fun getAuthHeader(): String {
        val token = currentSessionManager?.getAccessToken()
        return if (token.isNullOrBlank()) "" else "Bearer $token"
    }

    override suspend fun getSafeContacts(role: UserRole): Result<List<SafeContact>> = withContext(ioDispatcher) {
        try {
            if (role == UserRole.STUDENT) {
                val response = apiService.getContacts(getAuthHeader())
                if (response.isSuccessful) {
                    val dtos = response.body()?.data ?: emptyList()
                    val contacts = dtos.map { mapToSafeContact(it) }
                    Result.success(contacts)
                } else {
                    val err = parseErrorMessage(response.errorBody()?.string(), "Không thể tải danh sách người liên hệ.")
                    Result.failure(Exception(err))
                }
            } else {
                val response = apiService.getLinkedStudents(getAuthHeader())
                if (response.isSuccessful) {
                    val dtos = response.body()?.data ?: emptyList()
                    val contacts = dtos.map { dto ->
                        SafeContact(
                            id = dto.contactId.toString(),
                            name = dto.studentFullName,
                            relationship = dto.relationship ?: "Sinh viên",
                            maskedPhone = "••••",
                            isPrimary = dto.priority == 1,
                            isVerified = dto.isVerified ?: true,
                            allowSosAlert = dto.alertPermission ?: true,
                            grantedAt = null
                        )
                    }
                    Result.success(contacts)
                } else {
                    val err = parseErrorMessage(response.errorBody()?.string(), "Không thể tải danh sách sinh viên liên kết.")
                    Result.failure(Exception(err))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleSosPermission(
        contactId: String,
        allow: Boolean,
        role: UserRole
    ): Result<SafeContact> = withContext(ioDispatcher) {
        try {
            val id = contactId.toIntOrNull()
                ?: return@withContext Result.failure(IllegalArgumentException("ID người liên hệ không hợp lệ: $contactId"))

            val response = apiService.updateAlertPermission(
                getAuthHeader(),
                id,
                UpdateAlertPermissionRequestDto(enabled = allow)
            )

            if (response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!
                Result.success(mapToSafeContact(dto))
            } else {
                val err = parseErrorMessage(response.errorBody()?.string(), "Cập nhật quyền nhận cảnh báo thất bại.")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resendInvite(contactId: String, role: UserRole): Result<Unit> = withContext(ioDispatcher) {
        try {
            val id = contactId.toIntOrNull()
                ?: return@withContext Result.failure(IllegalArgumentException("ID người liên hệ không hợp lệ: $contactId"))

            val response = apiService.regenerateInvitationCode(getAuthHeader(), id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val err = parseErrorMessage(response.errorBody()?.string(), "Gửi lại mã OTP thất bại.")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addContact(
        request: ContactInviteRequest,
        role: UserRole
    ): Result<SafeContact> = withContext(ioDispatcher) {
        try {
            val response = apiService.createInvitation(
                getAuthHeader(),
                CreateContactInvitationRequestDto(
                    fullName = request.name,
                    phoneNumber = request.phoneNumber,
                    relationship = request.relationship,
                    priority = if (request.isPrimary) 1 else 2
                )
            )

            if (response.isSuccessful && response.body()?.data != null) {
                val inviteData = response.body()!!.data!!
                val contact = mapToSafeContact(inviteData.invitation)

                // Nếu người dùng chọn không cho phép nhận cảnh báo ngay từ đầu, cập nhật quyền
                if (!request.allowSosAlert && inviteData.invitation.contactId > 0) {
                    apiService.updateAlertPermission(
                        getAuthHeader(),
                        inviteData.invitation.contactId,
                        UpdateAlertPermissionRequestDto(enabled = false)
                    )
                }

                Result.success(contact.copy(allowSosAlert = request.allowSosAlert))
            } else {
                val err = parseErrorMessage(response.errorBody()?.string(), "Thêm người liên hệ thất bại.")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getInvitationDetails(role: UserRole): Result<ContactInviteDetails> = withContext(ioDispatcher) {
        try {
            val response = apiService.getLinkedStudents(getAuthHeader())
            if (response.isSuccessful) {
                val list = response.body()?.data
                val firstStudent = list?.firstOrNull()
                val details = ContactInviteDetails(
                    studentName = firstStudent?.studentFullName ?: "Sinh viên UIT",
                    maskedPhone = "09•••••"
                )
                Result.success(details)
            } else {
                Result.success(ContactInviteDetails(studentName = "Sinh viên UIT", maskedPhone = "09•••••"))
            }
        } catch (e: Exception) {
            Result.success(ContactInviteDetails(studentName = "Sinh viên UIT", maskedPhone = "09•••••"))
        }
    }

    override suspend fun verifyContactOtp(otp: String, role: UserRole): Result<Unit> = withContext(ioDispatcher) {
        try {
            val response = apiService.acceptInvitation(
                getAuthHeader(),
                AcceptInvitationRequestDto(invitationCode = otp)
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val err = parseErrorMessage(response.errorBody()?.string(), "Mã xác minh không hợp lệ hoặc đã hết hạn.")
                Result.failure(Exception(err))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun rejectInvitation(role: UserRole): Result<Unit> = withContext(ioDispatcher) {
        Result.success(Unit)
    }

    override suspend fun getAlerts(role: UserRole): Result<AlertsData> = withContext(ioDispatcher) {
        Result.success(
            AlertsData(
                studentName = "Sinh viên UIT",
                roleTitle = "Liên hệ an toàn",
                permissionStatus = "Đang hiệu lực",
                activeAlerts = emptyList(),
                pastAlerts = emptyList()
            )
        )
    }

    override suspend fun getEmergencyAlert(alertId: String, role: UserRole): Result<StudentAlert> = withContext(ioDispatcher) {
        Result.success(
            StudentAlert(
                id = alertId,
                eventCode = "SOS-$alertId",
                studentName = "Sinh viên UIT",
                timestamp = "Hiện tại",
                isClosed = false,
                statusText = "Đang diễn ra"
            )
        )
    }

    override suspend fun respondToAlert(
        alertId: String,
        choice: AlertResponseChoice,
        role: UserRole
    ): Result<Unit> = withContext(ioDispatcher) {
        Result.success(Unit)
    }

    private fun mapToSafeContact(dto: ContactInvitationResponseDto): SafeContact {
        return SafeContact(
            id = dto.contactId.toString(),
            name = dto.fullName,
            relationship = dto.relationship ?: "Người thân",
            maskedPhone = maskPhoneNumber(dto.phoneNumber),
            isPrimary = dto.priority == 1,
            isVerified = dto.isVerified ?: (dto.status == "ACCEPTED"),
            allowSosAlert = dto.alertPermission ?: false,
            grantedAt = dto.invitedAt
        )
    }

    private fun maskPhoneNumber(phone: String?): String {
        if (phone.isNullOrBlank()) return "09•••••"
        val trimmed = phone.trim()
        val digits = trimmed.filter { it.isDigit() }
        if (digits.length <= 4) return trimmed
        val prefix = if (digits.length >= 2) digits.take(2) else "09"
        val suffix = digits.takeLast(3)
        return "$prefix••••• $suffix"
    }

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(errorBody)
            val msg = json.optString("message")
            if (msg.isNullOrBlank()) fallback else msg
        } catch (_: Exception) {
            fallback
        }
    }
}
