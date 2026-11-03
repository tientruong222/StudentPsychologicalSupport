package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.remote.api.SupportApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.CreateSupportRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.SupportRequestResponseDto
import com.example.studentpsychologicalsupport.domain.model.SupportRequestStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class RemoteSupportRepositoryTest {

    private class FakeSupportApiService(
        var shouldFail: Boolean = false,
        var returnStatus: String = "PENDING"
    ) : SupportApiService {
        override suspend fun createSupportRequest(
            authorization: String,
            request: CreateSupportRequestDto
        ): Response<ApiResponseDto<SupportRequestResponseDto>> {
            if (shouldFail) {
                return Response.error(
                    400,
                    "{\"code\":1004,\"message\":\"Dữ liệu yêu cầu không hợp lệ\"}"
                        .toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            val dto = SupportRequestResponseDto(
                requestId = 1,
                requestCode = "YC-20261102-TEST01",
                issueGroup = request.issueGroup,
                description = request.description,
                status = returnStatus,
                statusNote = "Chưa có chuyên viên tiếp nhận",
                createdAt = "2026-11-02T10:00:00"
            )
            return Response.success(ApiResponseDto(code = 201, message = "Thành công", data = dto))
        }

        override suspend fun getMySupportRequests(
            authorization: String
        ): Response<ApiResponseDto<List<SupportRequestResponseDto>>> {
            if (shouldFail) {
                return Response.error(
                    401,
                    "{\"code\":1002,\"message\":\"Chưa xác thực\"}"
                        .toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            val list = listOf(
                SupportRequestResponseDto(
                    requestId = 1,
                    requestCode = "YC-20261102-TEST01",
                    issueGroup = "ACADEMIC",
                    description = "Mô tả kiểm thử",
                    status = "ACKNOWLEDGED",
                    statusNote = "Chuyên viên đã tiếp nhận",
                    createdAt = "2026-11-02T10:00:00"
                )
            )
            return Response.success(ApiResponseDto(code = 200, message = "Thành công", data = list))
        }
    }

    @Test
    fun submitSupportRequest_success_mapsDataCorrectly() = runBlocking {
        val fakeApi = FakeSupportApiService(returnStatus = "PENDING")
        val repository = RemoteSupportRepository(
            supportApiService = fakeApi,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.submitSupportRequest(
            category = "Học tập",
            description = "Em đang gặp áp lực học tập và thi cử nặng nề."
        )

        assertTrue(result.isSuccess)
        val data = result.getOrNull()
        assertNotNull(data)
        assertEquals("YC-20261102-TEST01", data!!.code)
        assertEquals(SupportRequestStatus.PENDING, data.status)
        assertEquals("Học tập", data.category)
    }

    @Test
    fun submitSupportRequest_unknownStatus_fallbacksSafelyWithoutCrashing() = runBlocking {
        // Kiểm thử khi server trả trạng thái lạ (vd: NEED_RECONTACT, OVERDUE...)
        val fakeApi = FakeSupportApiService(returnStatus = "UNKNOWN_STATUS_FROM_SERVER")
        val repository = RemoteSupportRepository(
            supportApiService = fakeApi,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.submitSupportRequest(
            category = "Khó khăn khác",
            description = "Em cần trao đổi với chuyên viên tâm lý."
        )

        assertTrue(result.isSuccess)
        val data = result.getOrNull()
        assertNotNull(data)
        // Trạng thái lạ tự động rơi vào fallback PENDING, app an toàn không crash
        assertEquals(SupportRequestStatus.PENDING, data!!.status)
    }

    @Test
    fun submitSupportRequest_failure_returnsFriendlyErrorMessage() = runBlocking {
        val fakeApi = FakeSupportApiService(shouldFail = true)
        val repository = RemoteSupportRepository(
            supportApiService = fakeApi,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.submitSupportRequest(
            category = "Tài chính",
            description = "Áp lực học phí đầu năm học."
        )

        assertTrue(result.isFailure)
        assertEquals("Dữ liệu yêu cầu không hợp lệ", result.exceptionOrNull()?.message)
    }

    @Test
    fun getSupportRequests_success_mapsStatusAndList() = runBlocking {
        val fakeApi = FakeSupportApiService()
        val repository = RemoteSupportRepository(
            supportApiService = fakeApi,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.getSupportRequests()

        assertTrue(result.isSuccess)
        val list = result.getOrNull()
        assertNotNull(list)
        assertEquals(1, list!!.size)
        assertEquals("YC-20261102-TEST01", list[0].code)
        // ACKNOWLEDGED -> ACCEPTED
        assertEquals(SupportRequestStatus.ACCEPTED, list[0].status)
    }

    @Test
    fun getSupportRequests_withNullIssueGroupAndSosCode_mapsToEmergencySosCategorySuccessfully() = runBlocking {
        val fakeApi = object : SupportApiService {
            override suspend fun createSupportRequest(
                authorization: String,
                request: CreateSupportRequestDto
            ): Response<ApiResponseDto<SupportRequestResponseDto>> = throw UnsupportedOperationException()

            override suspend fun getMySupportRequests(
                authorization: String
            ): Response<ApiResponseDto<List<SupportRequestResponseDto>>> {
                val list = listOf(
                    SupportRequestResponseDto(
                        requestId = 99,
                        requestCode = "SOS-20261103-XYZ123",
                        issueGroup = null, // Backend SOS trả về null
                        description = "Tín hiệu khẩn cấp SOS từ ứng dụng sinh viên",
                        status = "PENDING",
                        statusNote = null,
                        createdAt = "2026-11-03T19:00:00"
                    )
                )
                return Response.success(ApiResponseDto(code = 200, message = "OK", data = list))
            }
        }

        val repository = RemoteSupportRepository(
            supportApiService = fakeApi,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.getSupportRequests()

        assertTrue(result.isSuccess)
        val requests = result.getOrNull()
        assertNotNull(requests)
        assertEquals(1, requests!!.size)
        assertEquals("Khẩn cấp (SOS)", requests[0].category)
        assertEquals("SOS-20261103-XYZ123", requests[0].code)
        assertEquals(SupportRequestStatus.PENDING, requests[0].status)
    }
}

