package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.ContactApiService
import com.example.studentpsychologicalsupport.data.remote.api.StudentProfileApiService
import com.example.studentpsychologicalsupport.domain.model.CounselorGuidance
import com.example.studentpsychologicalsupport.domain.model.StudentProfile
import com.example.studentpsychologicalsupport.domain.repository.StudentProfileRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Triển khai Remote kết nối API thật cho [StudentProfileRepository] (Task SE1-29).
 * Gọi đồng thời API thông tin sinh viên (/api/v1/students/me) và hồ sơ hỗ trợ (/api/v1/students/support-profile).
 */
class RemoteStudentProfileRepository(
    private val apiService: StudentProfileApiService = NetworkModule.studentProfileApiService,
    sessionManager: SessionManager? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    /** Dùng để đếm người liên hệ đã xác minh / chờ xác minh; null thì bỏ qua (giữ 0) */
    private val contactApiService: ContactApiService? = NetworkModule.contactApiService
) : StudentProfileRepository {

    private val explicitSessionManager: SessionManager? = sessionManager
    private val currentSessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    override suspend fun getStudentProfile(): Result<StudentProfile> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val studentMeResponse = apiService.getProfile(authHeader)
            val supportProfileResponse = apiService.getSupportProfile(authHeader)

            val studentDto = if (studentMeResponse.isSuccessful) {
                studentMeResponse.body()?.data
            } else null

            val supportDto = if (supportProfileResponse.isSuccessful) {
                supportProfileResponse.body()?.data
            } else null

            val contactCounts = countContacts(authHeader)

            val fullName = studentDto?.fullName ?: currentSessionManager?.getSession()?.fullName ?: "Sinh viên"
            val studentCode = studentDto?.studentCode ?: currentSessionManager?.getSession()?.studentCode ?: ""
            val faculty = studentDto?.faculty ?: "Chưa cập nhật khoa"
            val email = studentDto?.email ?: ""
            val phone = studentDto?.phoneNumber ?: ""

            val profile = StudentProfile(
                id = studentDto?.studentId?.toString() ?: "me",
                fullName = fullName,
                studentCode = studentCode,
                faculty = faculty,
                className = studentDto?.major ?: "",
                email = email,
                phoneNumber = phone,
                counselorName = supportDto?.counselorName,
                assignedDate = supportDto?.assignedDate,
                status = mapSupportStatusLabel(supportDto?.status),
                // Trước đây lấy nhầm "SĐT sinh viên đã xác minh" nên luôn 0/1; giờ đếm từ danh sách người liên hệ thật
                verifiedContactsCount = contactCounts.first,
                pendingContactsCount = contactCounts.second,
                psychologicalHistoryNotes = supportDto?.summary
            )

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Đếm người liên hệ của sinh viên: (đã xác minh, chờ xác minh). Lời mời hết hạn không tính.
     * Lỗi mạng / API không chặn màn Cá nhân: trả (0, 0).
     */
    private suspend fun countContacts(authHeader: String): Pair<Int, Int> {
        val api = contactApiService ?: return 0 to 0
        return try {
            val response = api.getContacts(authHeader)
            val contacts = if (response.isSuccessful) response.body()?.data.orEmpty() else emptyList()
            val verified = contacts.count { it.status == "ACCEPTED" }
            val pending = contacts.count { it.status == "PENDING" }
            verified to pending
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            0 to 0
        }
    }

    override suspend fun getCounselorGuidances(): Result<List<CounselorGuidance>> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val response = apiService.getSupportProfile(authHeader)
            if (response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!
                val guidances = (dto.guidances ?: emptyList()).map { g ->
                    CounselorGuidance(
                        id = g.id,
                        sessionTitle = g.sessionTitle,
                        isShared = g.isShared,
                        adviceText = g.adviceText,
                        nextAppointmentInfo = g.nextAppointmentInfo
                    )
                }
                Result.success(guidances)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> = withContext(ioDispatcher) {
        try {
            currentSessionManager?.clearSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapSupportStatusLabel(rawStatus: String?): String {
        val normalized = rawStatus?.trim().orEmpty()
        return when {
            normalized.equals("Đang hỗ trợ", ignoreCase = true) ||
                normalized.equals("IN_PROGRESS", ignoreCase = true) -> "Đang hỗ trợ"
            normalized.equals("Đã hoàn thành", ignoreCase = true) ||
                normalized.equals("CLOSED", ignoreCase = true) -> "Đã hoàn thành"
            else -> "Chưa có hồ sơ"
        }
    }
}
