package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.fake.FakeSettingsRepository
import com.example.studentpsychologicalsupport.data.local.LocationPrivacyStore
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.AuthApiService
import com.example.studentpsychologicalsupport.data.remote.api.ContactApiService
import com.example.studentpsychologicalsupport.data.remote.api.PublicConfigApiService
import com.example.studentpsychologicalsupport.data.remote.api.StudentProfileApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ChangePasswordRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactInvitationResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.UpdateAlertPermissionRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.StudentLoginRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.StudentProfileResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.UpdateStudentProfileRequestDto
import com.example.studentpsychologicalsupport.domain.model.*
import com.example.studentpsychologicalsupport.domain.repository.SettingsRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Triển khai Remote của [SettingsRepository] kết nối với Backend Spring Boot (Task SE1-18).
 * Các phương thức quản lý hồ sơ sinh viên gọi trực tiếp API Backend qua [StudentProfileApiService].
 * Các phương thức cài đặt phụ khác chưa có API được ủy quyền an toàn cho [fallbackRepository].
 */
class RemoteSettingsRepository(
    private val profileApiService: StudentProfileApiService = NetworkModule.studentProfileApiService,
    sessionManager: SessionManager? = null,
    private val fallbackRepository: SettingsRepository = FakeSettingsRepository(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val gson: Gson = Gson(),
    private val contactApiService: ContactApiService = NetworkModule.contactApiService,
    private val authApiService: AuthApiService = NetworkModule.authApiService,
    private val publicConfigApiService: PublicConfigApiService = NetworkModule.publicConfigApiService
) : SettingsRepository {

    private val explicitSessionManager: SessionManager? = sessionManager
    private val currentSessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    override suspend fun getPersonalDetails(role: UserRole): Result<StudentPersonalDetails> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền xem thông tin cá nhân."))
        }

        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val response = profileApiService.getProfile(authHeader)
            if (response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!
                Result.success(mapDtoToPersonalDetails(dto))
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Không thể tải thông tin cá nhân từ máy chủ."), e))
        }
    }

    override suspend fun updatePhoneNumber(newPhone: String, role: UserRole): Result<Unit> {
        return updatePersonalDetails(
            phone = newPhone,
            personalEmail = "",
            address = "",
            role = role
        )
    }

    override suspend fun updatePersonalDetails(
        phone: String,
        personalEmail: String,
        address: String,
        role: UserRole
    ): Result<Unit> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền cập nhật thông tin cá nhân."))
        }

        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val request = UpdateStudentProfileRequestDto(
                phoneNumber = phone.trim().ifEmpty { null },
                personalEmail = personalEmail.trim().ifEmpty { null },
                currentAddress = address.trim().ifEmpty { null }
            )

            val response = profileApiService.updateProfile(authHeader, request)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Không thể cập nhật thông tin cá nhân."), e))
        }
    }

    override suspend fun changePassword(
        currentPass: String,
        newPass: String,
        confirmPass: String,
        role: UserRole
    ): Result<Unit> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền đổi mật khẩu."))
        }
        val token = currentSessionManager?.getAccessToken()
        if (token.isNullOrBlank()) {
            return@withContext Result.failure(Exception("Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."))
        }
        try {
            val response = authApiService.changePassword(
                authorization = authHeader(),
                request = ChangePasswordRequestDto(
                    currentPassword = currentPass,
                    newPassword = newPass,
                    confirmNewPassword = confirmPass
                )
            )
            if (response.isSuccessful) {
                renewSession(newPass)
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Không thể đổi mật khẩu lúc này."), e))
        }
    }

    /**
     * Đổi mật khẩu làm mọi token cũ mất hiệu lực, kể cả máy này: đăng nhập lại ngay bằng mật khẩu mới.
     * Lỗi ở đây không làm việc đổi mật khẩu thất bại; lần gọi API kế tiếp sẽ đưa về màn hình đăng nhập.
     */
    private suspend fun renewSession(newPassword: String) {
        val sessionManager = currentSessionManager ?: return
        val username = sessionManager.getSession()?.username ?: return
        try {
            val login = authApiService.studentLogin(StudentLoginRequestDto(identifier = username, password = newPassword))
            login.body()?.data?.let { sessionManager.updateTokens(it.accessToken, it.refreshToken) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    // ------------------------------------------------------------------
    // Màn 7.3 Cài đặt người liên hệ: dữ liệu thật từ /students/me/contacts (SE1-20, SE1-22)
    // ------------------------------------------------------------------

    override suspend fun getContactSettings(
        contactId: String,
        role: UserRole
    ): Result<ContactPermissionSettings> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền cài đặt người liên hệ."))
        }
        val id = contactId.toIntOrNull()
            ?: return@withContext Result.failure(IllegalArgumentException("Không tìm thấy người liên hệ."))
        try {
            val response = contactApiService.getContacts(authHeader())
            if (!response.isSuccessful) {
                return@withContext Result.failure(
                    Exception(parseErrorMessage(response.errorBody()?.string(), response.code()))
                )
            }
            val dto = response.body()?.data?.firstOrNull { it.contactId == id }
                ?: return@withContext Result.failure(Exception("Người liên hệ không còn tồn tại hoặc đã bị xóa."))
            Result.success(dto.toContactSettings(latestGrantedAt(id, dto)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Lỗi khi tải cài đặt người liên hệ."), e))
        }
    }

    override suspend fun saveContactSettings(
        settings: ContactPermissionSettings,
        role: UserRole
    ): Result<Unit> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền lưu cài đặt."))
        }
        val id = settings.id.toIntOrNull()
            ?: return@withContext Result.failure(IllegalArgumentException("Không tìm thấy người liên hệ."))
        try {
            // Backend chỉ lưu quyền nhận cảnh báo SOS; bấm lại trạng thái cũ thì server bỏ qua, không ghi lịch sử
            val response = contactApiService.updateAlertPermission(
                authHeader(), id, UpdateAlertPermissionRequestDto(enabled = settings.allowSosAlert)
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Không thể lưu cài đặt."), e))
        }
    }

    override suspend fun unlinkContact(
        contactId: String,
        role: UserRole
    ): Result<Unit> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền hủy liên kết."))
        }
        val id = contactId.toIntOrNull()
            ?: return@withContext Result.failure(IllegalArgumentException("Không tìm thấy người liên hệ."))
        try {
            val response = contactApiService.removeContact(authHeader(), id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(networkErrorMessage(e, "Không thể hủy liên kết lúc này."), e))
        }
    }

    private fun authHeader(): String {
        val token = currentSessionManager?.getAccessToken()
        return if (token.isNullOrBlank()) "" else "Bearer $token"
    }

    /** Thời điểm cấp quyền gần nhất (dòng GRANTED mới nhất); không lấy được thì để trống, không chặn màn hình */
    private suspend fun latestGrantedAt(contactId: Int, dto: ContactInvitationResponseDto): String? {
        if (dto.alertPermission != true) return null
        return try {
            val response = contactApiService.getConsentHistory(authHeader(), contactId)
            response.body()?.data
                ?.firstOrNull { it.action == "GRANTED" }
                ?.createdAt
                ?.let { formatIsoDateTimeToDisplay(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun ContactInvitationResponseDto.toContactSettings(grantedAt: String?) = ContactPermissionSettings(
        id = contactId.toString(),
        priority = priority,
        contactName = fullName,
        relationship = relationship ?: "Người thân",
        maskedPhone = maskPhone(phoneNumber),
        isVerified = isVerified == true,
        allowSosAlert = alertPermission == true,
        grantedAt = grantedAt ?: "",
        // Backend chưa có cột lưu riêng 2 quyền này; UI chỉ hiển thị công tắc điều khiển quyền cảnh báo SOS thật
        allowCounselorCall = true,
        allowEmergencyLocation = true
    )

    private fun maskPhone(phone: String?): String {
        val digits = phone.orEmpty().filter { it.isDigit() }
        if (digits.length <= 4) return phone.orEmpty()
        return "${digits.take(2)}••••• ${digits.takeLast(3)}"
    }

    /** "2026-12-03T08:30:15" -> "08:30 03/12/2026" */
    private fun formatIsoDateTimeToDisplay(iso: String): String {
        val match = Regex("""^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})""").find(iso) ?: return iso
        val (y, mo, d, h, mi) = match.destructured
        return "$h:$mi $d/$mo/$y"
    }

    override suspend fun getLocationPrivacySettings(
        role: UserRole
    ): Result<LocationPrivacySettings> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền cài đặt chia sẻ vị trí."))
        }
        Result.success(LocationPrivacyStore.load())
    }

    override suspend fun saveLocationPrivacySettings(
        settings: LocationPrivacySettings,
        role: UserRole
    ): Result<Unit> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền lưu cài đặt vị trí."))
        }
        LocationPrivacyStore.save(settings)
        Result.success(Unit)
    }

    override suspend fun checkSystemStatus(): Result<SystemStatusReport> = withContext(ioDispatcher) {
        val startNs = System.nanoTime()
        var pingOk = false
        var pingStatusText = "Không phản hồi"
        try {
            val pingResp = authApiService.ping()
            pingOk = pingResp.isSuccessful
            pingStatusText = if (pingOk) "Hoạt động bình thường" else "Lỗi HTTP ${pingResp.code()}"
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            pingStatusText = "Không thể kết nối"
        }

        var hotlineOk = false
        var hotlineStatusText = "Không kiểm tra được"
        try {
            val hotlineResp = publicConfigApiService.getEmergencyHotline()
            hotlineOk = hotlineResp.isSuccessful && hotlineResp.body()?.data != null
            hotlineStatusText = if (hotlineOk) "Đồng bộ ổn định" else "Chậm phản hồi"
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            hotlineStatusText = "Ngoại tuyến (dùng số dự phòng)"
        }

        val latencyMs = ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceAtLeast(1)
        val services = listOf(
            SystemServiceItem(
                id = "backend_api",
                title = "Máy chủ nghiệp vụ & SOS",
                subtitle = "/api/v1/auth/ping",
                statusText = pingStatusText,
                statusType = if (pingOk) ServiceStatusType.NORMAL else ServiceStatusType.WARNING
            ),
            SystemServiceItem(
                id = "public_hotline",
                title = "Cấu hình đường dây nóng",
                subtitle = "/api/v1/public/emergency-hotline",
                statusText = hotlineStatusText,
                statusType = if (hotlineOk) ServiceStatusType.NORMAL else ServiceStatusType.WARNING
            )
        )
        Result.success(
            SystemStatusReport(
                latencyMs = latencyMs,
                retryAfterSeconds = if (pingOk) 0 else 8,
                progressPercent = if (pingOk && hotlineOk) 100 else if (pingOk || hotlineOk) 65 else 20,
                isConnected = pingOk,
                services = services
            )
        )
    }

    private fun mapDtoToPersonalDetails(dto: StudentProfileResponseDto): StudentPersonalDetails {
        return StudentPersonalDetails(
            studentId = dto.studentCode,
            fullName = dto.fullName,
            schoolEmail = dto.email,
            birthDate = formatIsoDateToDisplay(dto.dateOfBirth),
            gender = dto.gender?.ifBlank { null } ?: "Nam",
            phone = dto.phoneNumber.orEmpty(),
            department = dto.faculty ?: (dto.university ?: "Trường ĐH Công nghệ Thông tin"),
            className = dto.major ?: "",
            personalEmail = dto.personalEmail ?: dto.email,
            address = dto.currentAddress.orEmpty(),
            isSsoSynced = true,
            avatarUrl = dto.avatarUrl
        )
    }

    private fun formatIsoDateToDisplay(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return ""
        return try {
            val parts = isoDate.split("-")
            if (parts.size == 3) {
                "${parts[2]}/${parts[1]}/${parts[0]}"
            } else {
                isoDate
            }
        } catch (_: Exception) {
            isoDate
        }
    }

    private fun networkErrorMessage(e: Exception, fallback: String): String = when (e) {
        is java.net.SocketTimeoutException -> "Quá thời gian kết nối đến máy chủ. Vui lòng thử lại sau."
        is java.io.IOException -> "Không thể kết nối đến máy chủ Backend. Vui lòng kiểm tra địa chỉ mạng."
        else -> e.localizedMessage ?: fallback
    }

    private fun parseErrorMessage(errorJson: String?, httpCode: Int): String {
        if (errorJson.isNullOrBlank()) {
            return "Lỗi máy chủ ($httpCode). Vui lòng thử lại sau."
        }
        return try {
            val type = object : TypeToken<ApiResponseDto<Any>>() {}.type
            val apiError = gson.fromJson<ApiResponseDto<Any>>(errorJson, type)

            val dataObj = apiError.data
            if (dataObj is Map<*, *> && dataObj.isNotEmpty()) {
                val firstDetail = dataObj.values.firstOrNull()?.toString()
                if (!firstDetail.isNullOrBlank()) {
                    return firstDetail
                }
            }

            apiError.message.ifBlank { "Yêu cầu không hợp lệ ($httpCode)." }
        } catch (_: Exception) {
            "Lỗi máy chủ ($httpCode): $errorJson"
        }
    }
}
