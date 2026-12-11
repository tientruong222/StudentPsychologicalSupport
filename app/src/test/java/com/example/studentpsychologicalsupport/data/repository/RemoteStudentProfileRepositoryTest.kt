package com.example.studentpsychologicalsupport.data.repository

import org.junit.Assert.assertEquals
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.api.ContactApiService
import com.example.studentpsychologicalsupport.data.remote.dto.AcceptInvitationRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactInvitationResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.CreateContactInvitationRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.UpdateAlertPermissionRequestDto
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.UserSession
import com.example.studentpsychologicalsupport.data.remote.api.StudentProfileApiService
import com.example.studentpsychologicalsupport.data.remote.dto.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class RemoteStudentProfileRepositoryTest {

    private lateinit var testSessionManager: SessionManager

    @Before
    fun setUp() {
        testSessionManager = SessionManager(mutableMapOf())
        testSessionManager.saveSession(
            UserSession(
                userId = 6,
                username = "21522648",
                fullName = "Nguyen Huu Tinh",
                studentCode = "21522648",
                role = "STUDENT",
                tokens = AuthTokens(
                    accessToken = "mock_student_token",
                    refreshToken = "mock_refresh_token",
                    tokenType = "Bearer"
                )
            )
        )
    }

    private class FakeApiService(
        var shouldFail: Boolean = false,
        var errorMessage: String = "Lỗi máy chủ",
        var hasActiveProfile: Boolean = true,
        var supportStatus: String? = if (hasActiveProfile) "IN_PROGRESS" else null,
        var keepGuidancesWhenInactive: Boolean = false
    ) : StudentProfileApiService {

        override suspend fun getProfile(bearerToken: String): Response<ApiResponseDto<StudentProfileResponseDto>> {
            if (shouldFail) {
                return Response.error(
                    500,
                    "{\"code\":5000,\"message\":\"$errorMessage\"}".toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            val dto = StudentProfileResponseDto(
                studentId = 6,
                studentCode = "21522648",
                fullName = "Nguyen Huu Tinh",
                email = "21522648@gm.uit.edu.vn",
                personalEmail = null,
                phoneNumber = "+84912345678",
                isPhoneVerified = true,
                isEmailVerified = true,
                dateOfBirth = "2003-05-20",
                gender = "Nam",
                university = "UIT",
                faculty = "KTPM",
                major = "Kỹ thuật Phần mềm",
                admissionYear = 2021,
                currentAddress = "TP. Thủ Đức"
            )
            return Response.success(ApiResponseDto(code = 200, message = "Thành công", data = dto))
        }

        override suspend fun getSupportProfile(bearerToken: String): Response<ApiResponseDto<StudentActiveSupportProfileResponseDto>> {
            if (shouldFail) {
                return Response.error(
                    500,
                    "{\"code\":5000,\"message\":\"$errorMessage\"}".toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            val showProfileDetails = hasActiveProfile || keepGuidancesWhenInactive
            val dto = StudentActiveSupportProfileResponseDto(
                hasActiveProfile = hasActiveProfile,
                profileId = if (showProfileDetails) 10 else null,
                counselorName = if (showProfileDetails) "ThS. Tran Minh Tam" else null,
                assignedDate = if (showProfileDetails) "2026-10-20" else null,
                status = supportStatus,
                summary = if (showProfileDetails) "Đang can thiệp giảm căng thẳng học tập" else null,
                guidances = if (showProfileDetails) listOf(
                    CounselorGuidanceDto(
                        id = "gd-1",
                        sessionTitle = "Buổi 1 - 20/10/2026",
                        isShared = true,
                        adviceText = "Thực hiện bài tập hít thở 4-7-8.",
                        nextAppointmentInfo = "2026-10-27 09:00"
                    )
                ) else emptyList()
            )
            return Response.success(ApiResponseDto(code = 200, message = "Thành công", data = dto))
        }

        override suspend fun updateProfile(
            bearerToken: String,
            request: UpdateStudentProfileRequestDto
        ): Response<ApiResponseDto<StudentProfileResponseDto>> {
            return getProfile(bearerToken)
        }
    }

    @Test
    fun getStudentProfile_success_combinesDataCorrectly() = runBlocking {
        val apiService = FakeApiService()
        val repo = RemoteStudentProfileRepository(
            apiService = apiService,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            contactApiService = null
        )

        val result = repo.getStudentProfile()
        assertTrue(result.isSuccess)
        val profile = result.getOrNull()
        assertNotNull(profile)
        assertEquals("Nguyen Huu Tinh", profile?.fullName)
        assertEquals("21522648", profile?.studentCode)
        assertEquals("ThS. Tran Minh Tam", profile?.counselorName)
        assertEquals("Đang hỗ trợ", profile?.status)
    }

    @Test
    fun getCounselorGuidances_success_returnsGuidancesList() = runBlocking {
        val apiService = FakeApiService(hasActiveProfile = true)
        val repo = RemoteStudentProfileRepository(
            apiService = apiService,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            contactApiService = null
        )

        val result = repo.getCounselorGuidances()
        assertTrue(result.isSuccess)
        val list = result.getOrNull()
        assertNotNull(list)
        assertEquals(1, list?.size)
        assertEquals("Buổi 1 - 20/10/2026", list?.firstOrNull()?.sessionTitle)
        assertEquals("Thực hiện bài tập hít thở 4-7-8.", list?.firstOrNull()?.adviceText)
    }

    @Test
    fun logout_clearsSessionSuccessfully() = runBlocking {
        val apiService = FakeApiService()
        val repo = RemoteStudentProfileRepository(
            apiService = apiService,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            contactApiService = null
        )

        val result = repo.logout()
        assertTrue(result.isSuccess)
        assertFalse(testSessionManager.isLoggedIn())
    }

    @Test
    fun getStudentProfile_mapsVietnameseAndEnumStatusesAndClosedGuidances() = runBlocking {
        val completedApi = FakeApiService(
            hasActiveProfile = false,
            supportStatus = "Đã hoàn thành",
            keepGuidancesWhenInactive = true
        )
        val completedRepo = RemoteStudentProfileRepository(
            apiService = completedApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            contactApiService = null
        )
        assertEquals("Đã hoàn thành", completedRepo.getStudentProfile().getOrNull()?.status)
        assertEquals(1, completedRepo.getCounselorGuidances().getOrNull()?.size)

        val closedEnumApi = FakeApiService(
            hasActiveProfile = false,
            supportStatus = "CLOSED",
            keepGuidancesWhenInactive = true
        )
        val closedEnumRepo = RemoteStudentProfileRepository(
            apiService = closedEnumApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            contactApiService = null
        )
        assertEquals("Đã hoàn thành", closedEnumRepo.getStudentProfile().getOrNull()?.status)

        val activeVnApi = FakeApiService(hasActiveProfile = true, supportStatus = "Đang hỗ trợ")
        val activeVnRepo = RemoteStudentProfileRepository(
            apiService = activeVnApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            contactApiService = null
        )
        assertEquals("Đang hỗ trợ", activeVnRepo.getStudentProfile().getOrNull()?.status)

        val noProfileApi = FakeApiService(hasActiveProfile = false, supportStatus = null)
        val noProfileRepo = RemoteStudentProfileRepository(
            apiService = noProfileApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            contactApiService = null
        )
        assertEquals("Chưa có hồ sơ", noProfileRepo.getStudentProfile().getOrNull()?.status)
    }

    // ---------- Đếm người liên hệ trên màn Cá nhân (lỗi "0 đã xác minh · 0 chờ xác minh") ----------

    private class FakeContactCountApi(
        private val contacts: List<ContactInvitationResponseDto>,
        private val fail: Boolean = false
    ) : ContactApiService {
        override suspend fun getContacts(authorization: String): Response<ApiResponseDto<List<ContactInvitationResponseDto>>> {
            if (fail) throw java.io.IOException("offline")
            return Response.success(ApiResponseDto(200, "OK", contacts))
        }
        override suspend fun createInvitation(authorization: String, request: CreateContactInvitationRequestDto) = error("không dùng")
        override suspend fun regenerateInvitationCode(authorization: String, contactId: Int) = error("không dùng")
        override suspend fun removeContact(authorization: String, contactId: Int) = error("không dùng")
        override suspend fun getConsentHistory(authorization: String, contactId: Int) = error("không dùng")
        override suspend fun revokeInvitation(authorization: String, contactId: Int) = error("không dùng")
        override suspend fun updateAlertPermission(authorization: String, contactId: Int, request: UpdateAlertPermissionRequestDto) = error("không dùng")
        override suspend fun getLinkedStudents(authorization: String) = error("không dùng")
        override suspend fun acceptInvitation(authorization: String, request: AcceptInvitationRequestDto) = error("không dùng")
    }

    private fun contact(id: Int, status: String) = ContactInvitationResponseDto(
        contactId = id, fullName = "Người $id", phoneNumber = "091234567$id", priority = id, status = status
    )

    @Test
    fun getStudentProfile_countsVerifiedAndPendingContacts() = runBlocking {
        val repo = RemoteStudentProfileRepository(
            apiService = FakeApiService(),
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            contactApiService = FakeContactCountApi(listOf(contact(1, "ACCEPTED"), contact(2, "PENDING"), contact(3, "EXPIRED")))
        )

        val profile = repo.getStudentProfile().getOrThrow()

        assertEquals(1, profile.verifiedContactsCount)
        assertEquals(1, profile.pendingContactsCount)
    }

    @Test
    fun getStudentProfile_contactsApiFails_stillLoadsProfileWithZeroCounts() = runBlocking {
        val repo = RemoteStudentProfileRepository(
            apiService = FakeApiService(),
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            contactApiService = FakeContactCountApi(emptyList(), fail = true)
        )

        val profile = repo.getStudentProfile().getOrThrow()

        assertEquals("Nguyen Huu Tinh", profile.fullName)
        assertEquals(0, profile.verifiedContactsCount)
        assertEquals(0, profile.pendingContactsCount)
    }
}
