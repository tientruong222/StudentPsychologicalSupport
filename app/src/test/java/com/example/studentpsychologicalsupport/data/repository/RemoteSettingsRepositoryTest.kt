package com.example.studentpsychologicalsupport.data.repository



import com.example.studentpsychologicalsupport.data.local.SessionManager

import com.example.studentpsychologicalsupport.data.remote.api.StudentProfileApiService

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto

import com.example.studentpsychologicalsupport.data.remote.dto.StudentProfileResponseDto

import com.example.studentpsychologicalsupport.data.remote.dto.UpdateStudentProfileRequestDto

import com.example.studentpsychologicalsupport.domain.model.UserRole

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

}

