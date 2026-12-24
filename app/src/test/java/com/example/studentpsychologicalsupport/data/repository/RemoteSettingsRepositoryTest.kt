package com.example.studentpsychologicalsupport.data.repository



import com.example.studentpsychologicalsupport.data.local.LocationPrivacyStore
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.AuthApiService
import com.example.studentpsychologicalsupport.data.remote.api.PublicConfigApiService
import com.example.studentpsychologicalsupport.data.remote.api.PublicHotlineDto
import com.example.studentpsychologicalsupport.data.remote.api.StudentProfileApiService
import com.example.studentpsychologicalsupport.data.remote.dto.*
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacyMode
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacySettings
import com.example.studentpsychologicalsupport.domain.model.ServiceStatusType
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.model.UserSession

import kotlinx.coroutines.Dispatchers

import kotlinx.coroutines.runBlocking

import okhttp3.MediaType.Companion.toMediaTypeOrNull

import okhttp3.ResponseBody.Companion.toResponseBody

import org.junit.After

import org.junit.Assert.*

import org.junit.Before

import org.junit.Test

import retrofit2.Response



class RemoteSettingsRepositoryTest {



    private lateinit var testSessionManager: SessionManager



    @Before

    fun setUp() {

        testSessionManager = SessionManager(mutableMapOf())

        SessionManager.setInstanceForTesting(testSessionManager)

    }



    @After

    fun tearDown() {

        SessionManager.setInstanceForTesting(null)

    }



    private class FakeStudentProfileApiService(

        var shouldFail: Boolean = false,

        var errorMessage: String = "Lỗi máy chủ",

        var lastUpdatedPhone: String? = null,

        var lastUpdatedPersonalEmail: String? = null,

        var lastUpdatedAddress: String? = null

    ) : StudentProfileApiService {



        override suspend fun getProfile(

            bearerToken: String

        ): Response<ApiResponseDto<StudentProfileResponseDto>> {

            if (shouldFail) {

                return Response.error(

                    400,

                    "{\"code\":1004,\"message\":\"$errorMessage\"}"

                        .toResponseBody("application/json".toMediaTypeOrNull())

                )

            }

            val dto = StudentProfileResponseDto(

                studentId = 1,

                studentCode = "21520001",

                fullName = "Nguyễn Văn A",

                email = "21520001@gm.uit.edu.vn",

                phoneNumber = "+84912345678",

                isPhoneVerified = true,

                isEmailVerified = true,

                dateOfBirth = "2003-05-20",

                gender = "Nam",

                university = "Trường ĐH Công nghệ Thông tin",

                faculty = "Khoa Mạng máy tính & Truyền thông",

                major = "An toàn thông tin",

                admissionYear = 2021,

                currentAddress = "KTX Khu B, ĐHQG-HCM"

            )

            return Response.success(ApiResponseDto(code = 200, message = "Thành công", data = dto))

        }



        override suspend fun updateProfile(

            bearerToken: String,

            request: UpdateStudentProfileRequestDto

        ): Response<ApiResponseDto<StudentProfileResponseDto>> {

            if (shouldFail) {

                return Response.error(

                    400,

                    "{\"code\":3011,\"message\":\"$errorMessage\"}"

                        .toResponseBody("application/json".toMediaTypeOrNull())

                )

            }

            lastUpdatedPhone = request.phoneNumber

            lastUpdatedPersonalEmail = request.personalEmail

            lastUpdatedAddress = request.currentAddress

            val dto = StudentProfileResponseDto(

                studentId = 1,

                studentCode = "21520001",

                fullName = "Nguyễn Văn A",

                email = "21520001@gm.uit.edu.vn",

                phoneNumber = request.phoneNumber,

                isPhoneVerified = false,

                isEmailVerified = true,

                dateOfBirth = "2003-05-20",

                gender = "Nam",

                university = "Trường ĐH Công nghệ Thông tin",

                faculty = "Khoa Mạng máy tính & Truyền thông",

                major = "An toàn thông tin",

                admissionYear = 2021,

                currentAddress = request.currentAddress

            )

            return Response.success(ApiResponseDto(code = 200, message = "Thành công", data = dto))

        }


        override suspend fun getSupportProfile(
            bearerToken: String
        ): retrofit2.Response<com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto<com.example.studentpsychologicalsupport.data.remote.dto.StudentActiveSupportProfileResponseDto>> {
            val dto = com.example.studentpsychologicalsupport.data.remote.dto.StudentActiveSupportProfileResponseDto(
                hasActiveProfile = true,
                profileId = 1,
                counselorName = "ThS. Trần Thị Mai",
                assignedDate = "2026-10-15",
                status = "IN_PROGRESS",
                summary = "Đang hỗ trợ",
                guidances = emptyList()
            )
            return retrofit2.Response.success(com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto(code = 200, message = "Thành công", data = dto))
        }
    }



    @Test

    fun getPersonalDetails_asNonStudent_returnsSecurityException() = runBlocking {

        val apiService = FakeStudentProfileApiService()

        val repository = RemoteSettingsRepository(

            profileApiService = apiService,

            sessionManager = testSessionManager,

            ioDispatcher = Dispatchers.Unconfined

        )



        val result = repository.getPersonalDetails(UserRole.CONTACT)

        assertTrue(result.isFailure)

        assertTrue(result.exceptionOrNull() is SecurityException)

    }



    @Test

    fun getPersonalDetails_success_mapsDataCorrectly() = runBlocking {

        val apiService = FakeStudentProfileApiService()

        val repository = RemoteSettingsRepository(

            profileApiService = apiService,

            sessionManager = testSessionManager,

            ioDispatcher = Dispatchers.Unconfined

        )



        val result = repository.getPersonalDetails(UserRole.STUDENT)

        assertTrue(result.isSuccess)

        val details = result.getOrNull()

        assertNotNull(details)

        assertEquals("21520001", details?.studentId)

        assertEquals("Nguyễn Văn A", details?.fullName)

        assertEquals("21520001@gm.uit.edu.vn", details?.schoolEmail)

        assertEquals("+84912345678", details?.phone)

        assertEquals("20/05/2003", details?.birthDate)

        assertEquals("Nam", details?.gender)

        assertEquals("Khoa Mạng máy tính & Truyền thông", details?.department)

        assertEquals("An toàn thông tin", details?.className)

        assertEquals("KTX Khu B, ĐHQG-HCM", details?.address)

    }



    @Test

    fun getPersonalDetails_apiError_returnsFailure() = runBlocking {

        val apiService = FakeStudentProfileApiService(shouldFail = true, errorMessage = "Hồ sơ không tồn tại")

        val repository = RemoteSettingsRepository(

            profileApiService = apiService,

            sessionManager = testSessionManager,

            ioDispatcher = Dispatchers.Unconfined

        )



        val result = repository.getPersonalDetails(UserRole.STUDENT)

        assertTrue(result.isFailure)

        assertEquals("Hồ sơ không tồn tại", result.exceptionOrNull()?.message)

    }



    @Test

    fun updatePersonalDetails_success_callsApiAndReturnsSuccess() = runBlocking {

        val apiService = FakeStudentProfileApiService()

        val repository = RemoteSettingsRepository(

            profileApiService = apiService,

            sessionManager = testSessionManager,

            ioDispatcher = Dispatchers.Unconfined

        )



        val result = repository.updatePersonalDetails(

            phone = "0988776655",

            personalEmail = "test.email@gmail.com",

            address = "KTX Khu A, Phòng 101",

            role = UserRole.STUDENT

        )



        assertTrue(result.isSuccess)

        assertEquals("0988776655", apiService.lastUpdatedPhone)

        assertEquals("test.email@gmail.com", apiService.lastUpdatedPersonalEmail)

        assertEquals("KTX Khu A, Phòng 101", apiService.lastUpdatedAddress)

    }



    @Test

    fun updatePersonalDetails_apiError_returnsFailure() = runBlocking {

        val apiService = FakeStudentProfileApiService(shouldFail = true, errorMessage = "Số điện thoại không hợp lệ")

        val repository = RemoteSettingsRepository(

            profileApiService = apiService,

            sessionManager = testSessionManager,

            ioDispatcher = Dispatchers.Unconfined

        )



        val result = repository.updatePersonalDetails(

            phone = "123",

            personalEmail = "",

            address = "KTX Khu A",

            role = UserRole.STUDENT

        )



        assertTrue(result.isFailure)

        assertEquals("Số điện thoại không hợp lệ", result.exceptionOrNull()?.message)

    }

    @Test
    fun changePassword_callsPutPasswordEndpoint_andMapsError() = runBlocking {
        testSessionManager.saveSession(
            UserSession(
                userId = 1,
                username = "21520001",
                fullName = "Nguyễn Văn A",
                studentCode = "21520001",
                role = "STUDENT",
                tokens = AuthTokens("acc-pw", "ref-pw")
            )
        )
        var capturedAuth: String? = null
        var capturedBody: ChangePasswordRequestDto? = null
        var shouldFail = false
        val fakeAuthApi = object : AuthApiService {
            override suspend fun ping(): Response<ApiResponseDto<String>> = throw NotImplementedError()
            override suspend fun register(request: RegisterRequestDto): Response<ApiResponseDto<RegisterResponseDto>> = throw NotImplementedError()
            override suspend fun verifyRegistration(request: VerifyRegistrationRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
            override suspend fun forgotPassword(request: ForgotPasswordRequestDto): Response<ApiResponseDto<ForgotPasswordResponseDto>> = throw NotImplementedError()
            override suspend fun verifyPasswordResetOtp(request: VerifyPasswordResetOtpRequestDto): Response<ApiResponseDto<VerifyPasswordResetOtpResponseDto>> = throw NotImplementedError()
            override suspend fun resetPassword(request: ResetPasswordRequestDto): Response<ApiResponseDto<Void?>> = throw NotImplementedError()
            override suspend fun studentLogin(request: StudentLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> {
                assertEquals("21520001", request.identifier)
                assertEquals("NewPass123", request.password)
                return Response.success(
                    ApiResponseDto(
                        code = 200,
                        message = "OK",
                        data = LoginResponseDto(accessToken = "acc-new", refreshToken = "ref-new", userId = 1, username = "21520001", fullName = null, studentCode = null, role = "STUDENT")
                    )
                )
            }
            override suspend fun contactLogin(request: ContactLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
            override suspend fun contactRegister(request: ContactRegisterRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
            override suspend fun logout(request: LogoutRequestDto): Response<ApiResponseDto<Void?>> = throw NotImplementedError()
            override suspend fun changePassword(authorization: String, request: ChangePasswordRequestDto): Response<ApiResponseDto<Void?>> {
                capturedAuth = authorization
                capturedBody = request
                return if (shouldFail) {
                    Response.error(
                        400,
                        "{\"code\":2008,\"message\":\"Mật khẩu hiện tại không chính xác\"}"
                            .toResponseBody("application/json".toMediaTypeOrNull())
                    )
                } else {
                    Response.success(ApiResponseDto(code = 200, message = "OK", data = null))
                }
            }
            override suspend fun uploadAvatar(authorization: String, file: okhttp3.MultipartBody.Part): Response<ApiResponseDto<AvatarUploadResponseDto>> = throw NotImplementedError()
            override suspend fun deleteAvatar(authorization: String): Response<ApiResponseDto<Void?>> = throw NotImplementedError()
        }
        val repo = RemoteSettingsRepository(
            profileApiService = FakeStudentProfileApiService(),
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            authApiService = fakeAuthApi
        )

        val ok = repo.changePassword("OldPass123", "NewPass123", "NewPass123", UserRole.STUDENT)
        assertTrue(ok.isSuccess)
        assertEquals("Bearer acc-pw", capturedAuth)
        assertEquals("OldPass123", capturedBody?.currentPassword)
        assertEquals("NewPass123", capturedBody?.newPassword)
        assertEquals("acc-new", testSessionManager.getAccessToken())
        assertEquals("ref-new", testSessionManager.getRefreshToken())

        shouldFail = true
        val err = repo.changePassword("WrongPass", "NewPass123", "NewPass123", UserRole.STUDENT)
        assertTrue(err.isFailure)
        assertEquals("Mật khẩu hiện tại không chính xác", err.exceptionOrNull()?.message)
    }

    @Test
    fun locationPrivacySettings_persistsInStoreAndControlsSosFlag() = runBlocking {
        LocationPrivacyStore.resetForTesting()
        try {
            val repo = RemoteSettingsRepository(
                profileApiService = FakeStudentProfileApiService(),
                sessionManager = testSessionManager,
                ioDispatcher = Dispatchers.Unconfined
            )

            assertTrue(LocationPrivacyStore.shouldAttachLocationOnSos())
            val initial = repo.getLocationPrivacySettings(UserRole.STUDENT).getOrThrow()
            assertTrue(initial.isGpsMasterEnabled)
            assertEquals(LocationPrivacyMode.SOS_ONLY, initial.privacyMode)

            val updated = LocationPrivacySettings(isGpsMasterEnabled = false, privacyMode = LocationPrivacyMode.NEVER)
            assertTrue(repo.saveLocationPrivacySettings(updated, UserRole.STUDENT).isSuccess)
            assertFalse(LocationPrivacyStore.shouldAttachLocationOnSos())

            val reloaded = repo.getLocationPrivacySettings(UserRole.STUDENT).getOrThrow()
            assertFalse(reloaded.isGpsMasterEnabled)
            assertEquals(LocationPrivacyMode.NEVER, reloaded.privacyMode)
        } finally {
            LocationPrivacyStore.resetForTesting()
        }
    }

    @Test
    fun checkSystemStatus_hitsRealPingAndHotlineEndpoints() = runBlocking {
        val fakeAuth = object : AuthApiService {
            override suspend fun ping(): Response<ApiResponseDto<String>> =
                Response.success(ApiResponseDto(200, "OK", "pong"))
            override suspend fun register(request: RegisterRequestDto): Response<ApiResponseDto<RegisterResponseDto>> = throw NotImplementedError()
            override suspend fun verifyRegistration(request: VerifyRegistrationRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
            override suspend fun forgotPassword(request: ForgotPasswordRequestDto): Response<ApiResponseDto<ForgotPasswordResponseDto>> = throw NotImplementedError()
            override suspend fun verifyPasswordResetOtp(request: VerifyPasswordResetOtpRequestDto): Response<ApiResponseDto<VerifyPasswordResetOtpResponseDto>> = throw NotImplementedError()
            override suspend fun resetPassword(request: ResetPasswordRequestDto): Response<ApiResponseDto<Void?>> = throw NotImplementedError()
            override suspend fun studentLogin(request: StudentLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
            override suspend fun contactLogin(request: ContactLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
            override suspend fun contactRegister(request: ContactRegisterRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
            override suspend fun logout(request: LogoutRequestDto): Response<ApiResponseDto<Void?>> = throw NotImplementedError()
            override suspend fun changePassword(authorization: String, request: ChangePasswordRequestDto): Response<ApiResponseDto<Void?>> = throw NotImplementedError()
            override suspend fun uploadAvatar(authorization: String, file: okhttp3.MultipartBody.Part): Response<ApiResponseDto<AvatarUploadResponseDto>> = throw NotImplementedError()
            override suspend fun deleteAvatar(authorization: String): Response<ApiResponseDto<Void?>> = throw NotImplementedError()
        }
        val fakePublic = object : PublicConfigApiService {
            override suspend fun getEmergencyHotline(): Response<ApiResponseDto<PublicHotlineDto>> =
                Response.success(ApiResponseDto(200, "OK", PublicHotlineDto("Unit", "0900000115", "115")))
        }
        val repo = RemoteSettingsRepository(
            profileApiService = FakeStudentProfileApiService(),
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined,
            authApiService = fakeAuth,
            publicConfigApiService = fakePublic
        )

        val report = repo.checkSystemStatus().getOrThrow()
        assertTrue(report.isConnected)
        assertEquals(100, report.progressPercent)
        assertEquals(2, report.services.size)
        assertEquals(ServiceStatusType.NORMAL, report.services[0].statusType)
        assertEquals(ServiceStatusType.NORMAL, report.services[1].statusType)
    }
}

