package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.ContactApiService
import com.example.studentpsychologicalsupport.data.remote.dto.*
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.ContactInviteRequest
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.model.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class RemoteSafeContactRepositoryTest {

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

    private class FakeContactApiService(
        var shouldFail: Boolean = false,
        var errorMessage: String = "Lỗi máy chủ"
    ) : ContactApiService {

        var lastInviteRequest: CreateContactInvitationRequestDto? = null

        val contactsList = mutableListOf(
            ContactInvitationResponseDto(
                contactId = 1,
                fullName = "Nguyen Van Me",
                phoneNumber = "0901234567",
                relationship = "Mẹ",
                priority = 1,
                status = "ACCEPTED",
                invitedAt = "2026-11-20T10:00:00",
                expiresAt = "2026-11-23T10:00:00",
                isVerified = true,
                alertPermission = true
            ),
            ContactInvitationResponseDto(
                contactId = 2,
                fullName = "Tran Van Ba",
                phoneNumber = "0912345678",
                relationship = "Bố",
                priority = 2,
                status = "PENDING",
                invitedAt = "2026-11-26T08:00:00",
                expiresAt = "2026-11-29T08:00:00",
                isVerified = false,
                alertPermission = false
            )
        )

        override suspend fun getContacts(authorization: String): Response<ApiResponseDto<List<ContactInvitationResponseDto>>> {
            if (shouldFail) {
                return Response.error(
                    500,
                    "{\"code\":5000,\"message\":\"$errorMessage\"}".toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            return Response.success(ApiResponseDto(200, "Thành công", contactsList))
        }

        override suspend fun createInvitation(
            authorization: String,
            request: CreateContactInvitationRequestDto
        ): Response<ApiResponseDto<InvitationCodeResponseDto>> {
            lastInviteRequest = request
            if (shouldFail) {
                return Response.error(
                    400,
                    "{\"code\":4000,\"message\":\"$errorMessage\"}".toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            val newDto = ContactInvitationResponseDto(
                contactId = 3,
                fullName = request.fullName,
                phoneNumber = request.phoneNumber,
                relationship = request.relationship,
                priority = request.priority,
                status = "PENDING",
                invitedAt = "2026-11-26T19:00:00",
                expiresAt = "2026-11-29T19:00:00",
                isVerified = false,
                // Backend: lời mời mới luôn chưa có quyền nhận cảnh báo (chỉ bật được sau khi người liên hệ xác minh)
                alertPermission = false
            )
            contactsList.add(newDto)
            return Response.success(
                ApiResponseDto(
                    201,
                    "Đã tạo lời mời",
                    InvitationCodeResponseDto(invitation = newDto, code = "123456")
                )
            )
        }

        override suspend fun regenerateInvitationCode(
            authorization: String,
            contactId: Int
        ): Response<ApiResponseDto<InvitationCodeResponseDto>> {
            if (shouldFail) {
                return Response.error(
                    400,
                    "{\"code\":4000,\"message\":\"$errorMessage\"}".toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            val c = contactsList.first { it.contactId == contactId }
            return Response.success(
                ApiResponseDto(
                    200,
                    "Đã tạo mã mới",
                    InvitationCodeResponseDto(invitation = c, code = "654321")
                )
            )
        }

        override suspend fun revokeInvitation(
            authorization: String,
            contactId: Int
        ): Response<ApiResponseDto<Void?>> {
            contactsList.removeAll { it.contactId == contactId }
            return Response.success(ApiResponseDto(200, "Đã thu hồi lời mời", null))
        }

        override suspend fun removeContact(
            authorization: String,
            contactId: Int
        ): Response<ApiResponseDto<Void?>> {
            contactsList.removeAll { it.contactId == contactId }
            return Response.success(ApiResponseDto(200, "Đã xóa người liên hệ", null))
        }

        override suspend fun getConsentHistory(
            authorization: String,
            contactId: Int
        ): Response<ApiResponseDto<List<ConsentHistoryResponseDto>>> {
            return Response.success(ApiResponseDto(200, "Thành công", emptyList()))
        }

        override suspend fun updateAlertPermission(
            authorization: String,
            contactId: Int,
            request: UpdateAlertPermissionRequestDto
        ): Response<ApiResponseDto<ContactInvitationResponseDto>> {
            if (shouldFail) {
                return Response.error(
                    400,
                    "{\"code\":4000,\"message\":\"$errorMessage\"}".toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            val idx = contactsList.indexOfFirst { it.contactId == contactId }
            val updated = contactsList[idx].copy(alertPermission = request.enabled)
            contactsList[idx] = updated
            return Response.success(ApiResponseDto(200, "Thành công", updated))
        }

        override suspend fun getLinkedStudents(authorization: String): Response<ApiResponseDto<List<LinkedStudentResponseDto>>> {
            if (shouldFail) {
                return Response.error(
                    500,
                    "{\"code\":5000,\"message\":\"$errorMessage\"}".toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            return Response.success(
                ApiResponseDto(
                    200,
                    "Thành công",
                    listOf(
                        LinkedStudentResponseDto(
                            contactId = 1,
                            studentFullName = "Nguyen Huu Tinh",
                            relationship = "Con",
                            priority = 1,
                            isVerified = true,
                            alertPermission = true
                        )
                    )
                )
            )
        }

        override suspend fun acceptInvitation(
            authorization: String,
            request: AcceptInvitationRequestDto
        ): Response<ApiResponseDto<List<LinkedStudentResponseDto>>> {
            if (shouldFail || request.invitationCode != "123456") {
                return Response.error(
                    400,
                    "{\"code\":4000,\"message\":\"Mã xác minh không hợp lệ hoặc đã hết hạn.\"}".toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            return Response.success(
                ApiResponseDto(
                    200,
                    "Đã chấp nhận lời mời",
                    listOf(
                        LinkedStudentResponseDto(
                            contactId = 1,
                            studentFullName = "Nguyen Huu Tinh",
                            relationship = "Con",
                            priority = 1,
                            isVerified = true,
                            alertPermission = true
                        )
                    )
                )
            )
        }
    }

    @Test
    fun getSafeContacts_student_returnsMappedContacts() = runBlocking {
        val fakeApi = FakeContactApiService()
        val repo = RemoteSafeContactRepository(fakeApi, testSessionManager, Dispatchers.Unconfined)

        val result = repo.getSafeContacts(UserRole.STUDENT)
        assertTrue(result.isSuccess)
        val list = result.getOrNull()!!
        assertEquals(2, list.size)

        val primary = list[0]
        assertEquals("1", primary.id)
        assertEquals("Nguyen Van Me", primary.name)
        assertTrue(primary.isPrimary)
        assertTrue(primary.isVerified)
        assertTrue(primary.allowSosAlert)
        assertTrue(primary.maskedPhone.contains("567"))

        val backup = list[1]
        assertEquals("2", backup.id)
        assertEquals("Tran Van Ba", backup.name)
        assertFalse(backup.isPrimary)
        assertFalse(backup.isVerified)
        assertFalse(backup.allowSosAlert)
    }

    @Test
    fun getSafeContacts_contactRole_returnsLinkedStudents() = runBlocking {
        val fakeApi = FakeContactApiService()
        val repo = RemoteSafeContactRepository(fakeApi, testSessionManager, Dispatchers.Unconfined)

        val result = repo.getSafeContacts(UserRole.CONTACT)
        assertTrue(result.isSuccess)
        val list = result.getOrNull()!!
        assertEquals(1, list.size)
        assertEquals("Nguyen Huu Tinh", list[0].name)
    }

    @Test
    fun toggleSosPermission_updatesPermissionSuccessfully() = runBlocking {
        val fakeApi = FakeContactApiService()
        val repo = RemoteSafeContactRepository(fakeApi, testSessionManager, Dispatchers.Unconfined)

        val result = repo.toggleSosPermission("2", true, UserRole.STUDENT)
        assertTrue(result.isSuccess)
        val updated = result.getOrNull()!!
        assertTrue(updated.allowSosAlert)
    }

    @Test
    fun resendInvite_success() = runBlocking {
        val fakeApi = FakeContactApiService()
        val repo = RemoteSafeContactRepository(fakeApi, testSessionManager, Dispatchers.Unconfined)

        val result = repo.resendInvite("2", UserRole.STUDENT)
        assertTrue(result.isSuccess)
    }

    @Test
    fun addContact_createsInvitationSuccessfully() = runBlocking {
        val fakeApi = FakeContactApiService()
        val repo = RemoteSafeContactRepository(fakeApi, testSessionManager, Dispatchers.Unconfined)

        val req = ContactInviteRequest(
            name = "Nguyen Van Anh",
            relationship = "Anh trai",
            phoneNumber = "0934567890",
            isPrimary = false,
            allowSosAlert = true
        )

        val result = repo.addContact(req, UserRole.STUDENT)
        assertTrue(result.isSuccess)
        val contact = result.getOrNull()!!
        assertEquals("3", contact.id)
        assertEquals("Nguyen Van Anh", contact.name)
        assertFalse(contact.isPrimary)
        // Hiện đúng trạng thái server: lời mời chưa chấp nhận thì chưa nhận cảnh báo
        assertFalse(contact.allowSosAlert)
        // Lựa chọn SOS gửi kèm lời mời để backend tự bật khi người liên hệ xác minh (lỗi #1)
        assertTrue(fakeApi.lastInviteRequest!!.allowSosAlert)
        // Mã 6 số được trả kèm để màn hình hiện cho sinh viên (SE1-21)
        assertEquals("123456", contact.invitationCode?.code)
        assertEquals("Nguyen Van Anh", contact.invitationCode?.contactName)
    }

    @Test
    fun issueInvitationCode_returnsNewCodeForPendingInvitation() = runBlocking {
        val fakeApi = FakeContactApiService()
        val repo = RemoteSafeContactRepository(fakeApi, testSessionManager, Dispatchers.Unconfined)

        val code = repo.issueInvitationCode("2", UserRole.STUDENT).getOrThrow()

        assertEquals("654321", code?.code)
    }

    @Test
    fun verifyContactOtp_validOtp_succeeds() = runBlocking {
        val fakeApi = FakeContactApiService()
        val repo = RemoteSafeContactRepository(fakeApi, testSessionManager, Dispatchers.Unconfined)

        val result = repo.verifyContactOtp("123456", UserRole.CONTACT)
        assertTrue(result.isSuccess)
    }

    @Test
    fun verifyContactOtp_invalidOtp_returnsFailure() = runBlocking {
        val fakeApi = FakeContactApiService()
        val repo = RemoteSafeContactRepository(fakeApi, testSessionManager, Dispatchers.Unconfined)

        val result = repo.verifyContactOtp("000000", UserRole.CONTACT)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Mã xác minh không hợp lệ") == true)
    }
}
