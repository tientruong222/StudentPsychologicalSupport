package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.ContactApiService
import com.example.studentpsychologicalsupport.data.remote.api.StudentProfileApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ContactInvitationResponseDto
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
    private val contactApiService: ContactApiService = NetworkModule.contactApiService
) : StudentProfileRepository {

    private val explicitSessionManager: SessionManager? = sessionManager
    private val currentSessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    private fun isVerifiedContact(dto: ContactInvitationResponseDto): Boolean =
        dto.isVerified == true || dto.status.equals("ACCEPTED", ignoreCase = true)

    private fun isPendingContact(dto: ContactInvitationResponseDto): Boolean =
        !isVerifiedContact(dto) && dto.status.equals("PENDING", ignoreCase = true)

    override suspend fun getStudentProfile(): Result<StudentProfile> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val studentMeResponse = apiService.getProfile(authHeader)
            val supportProfileResponse = apiService.getSupportProfile(authHeader)
            val contactsList: List<ContactInvitationResponseDto> = if (authHeader.isNotBlank()) {
                runCatching {
                    val contactsRes = contactApiService.getContacts(authHeader)
                    if (contactsRes.isSuccessful) contactsRes.body()?.data.orEmpty() else emptyList()
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }

            val studentDto = if (studentMeResponse.isSuccessful) {
                studentMeResponse.body()?.data
            } else null

            val supportDto = if (supportProfileResponse.isSuccessful) {
                supportProfileResponse.body()?.data
            } else null

            if (studentDto != null) {
                currentSessionManager?.updateAvatarUrl(studentDto.avatarUrl)
            }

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
                verifiedContactsCount = contactsList.count { isVerifiedContact(it) },
                pendingContactsCount = contactsList.count { isPendingContact(it) },
                psychologicalHistoryNotes = supportDto?.summary,
                avatarUrl = studentDto?.avatarUrl,
                counselorAvatarUrl = supportDto?.counselorAvatarUrl
            )

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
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
