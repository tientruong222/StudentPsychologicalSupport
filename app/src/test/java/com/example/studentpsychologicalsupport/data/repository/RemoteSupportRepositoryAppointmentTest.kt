package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.remote.api.AppointmentApiService
import com.example.studentpsychologicalsupport.data.remote.api.SupportApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.AppointmentResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.AvailableSlotDto
import com.example.studentpsychologicalsupport.data.remote.dto.BookAppointmentRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.CancelAppointmentRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.CreateSupportRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.RescheduleAppointmentRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.SupportRequestResponseDto
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import com.example.studentpsychologicalsupport.domain.model.SlotTakenException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RemoteSupportRepositoryAppointmentTest {

    private val unusedSupportApi = object : SupportApiService {
        override suspend fun createSupportRequest(authorization: String, request: CreateSupportRequestDto):
            Response<ApiResponseDto<SupportRequestResponseDto>> = error("not used")
        override suspend fun getMySupportRequests(authorization: String):
            Response<ApiResponseDto<List<SupportRequestResponseDto>>> = error("not used")
    }

    private class FakeAppointmentApi : AppointmentApiService {
        var bookErrorBody: String? = null
        var cancelError: Pair<Int, String>? = null
        var rescheduleError: Pair<Int, String>? = null
        var lastSlotQuery: Triple<Int?, String?, String?>? = null
        var lastBookRequest: BookAppointmentRequestDto? = null
        var lastCancelCall: Pair<Int, CancelAppointmentRequestDto>? = null
        var lastRescheduleCall: Pair<Int, RescheduleAppointmentRequestDto>? = null
        var lastScope: String? = null

        val slots = listOf(
            AvailableSlotDto(11, 1, "Nguyễn Văn An", "Học tập", "2026-12-01T08:00:00", "2026-12-01T08:50:00", "Phòng 1"),
            AvailableSlotDto(12, 1, "Nguyễn Văn An", "Học tập", "2026-12-01T09:00:00", "2026-12-01T09:50:00", "Phòng 1"),
            AvailableSlotDto(21, 2, "Trần Thị Bình", "Cảm xúc", "2026-12-02T13:30:00", "2026-12-02T14:20:00", null)
        )

        override suspend fun getAvailableSlots(authorization: String, counselorId: Int?, from: String?, to: String?):
            Response<ApiResponseDto<List<AvailableSlotDto>>> {
            lastSlotQuery = Triple(counselorId, from, to)
            val data = if (counselorId == null) slots else slots.filter { it.counselorId == counselorId }
            return Response.success(ApiResponseDto(200, "OK", data))
        }

        override suspend fun bookAppointment(authorization: String, request: BookAppointmentRequestDto):
            Response<ApiResponseDto<AppointmentResponseDto>> {
            lastBookRequest = request
            bookErrorBody?.let {
                return Response.error(409, it.toResponseBody("application/json".toMediaTypeOrNull()))
            }
            return Response.success(ApiResponseDto(201, "OK", appointment(1, "PENDING")))
        }

        var fakeUpcomingData: List<AppointmentResponseDto> = listOf(
            appointment(5, "RESCHEDULE_REQUESTED", rescheduleNote = "Xin đổi sang thứ 5"),
            appointment(6, "NO_SHOW"),
            appointment(7, "CONFIRMED")
        )
        var fakePastData: List<AppointmentResponseDto> = fakeUpcomingData

        override suspend fun getMyAppointments(authorization: String, scope: String):
            Response<ApiResponseDto<List<AppointmentResponseDto>>> {
            lastScope = scope
            val data = if (scope == "PAST") fakePastData else fakeUpcomingData
            return Response.success(ApiResponseDto(200, "OK", data))
        }

        override suspend fun cancelAppointment(
            authorization: String,
            appointmentId: Int,
            request: CancelAppointmentRequestDto
        ): Response<ApiResponseDto<AppointmentResponseDto>> {
            lastCancelCall = appointmentId to request
            cancelError?.let { (code, body) ->
                return Response.error(code, body.toResponseBody("application/json".toMediaTypeOrNull()))
            }
            return Response.success(
                ApiResponseDto(
                    200,
                    "Đã hủy lịch hẹn thành công",
                    appointment(appointmentId, "CANCELLED", cancelledReason = request.reason)
                )
            )
        }

        override suspend fun requestReschedule(
            authorization: String,
            appointmentId: Int,
            request: RescheduleAppointmentRequestDto
        ): Response<ApiResponseDto<AppointmentResponseDto>> {
            lastRescheduleCall = appointmentId to request
            rescheduleError?.let { (code, body) ->
                return Response.error(code, body.toResponseBody("application/json".toMediaTypeOrNull()))
            }
            return Response.success(
                ApiResponseDto(
                    200,
                    "Đã gửi đề nghị đổi lịch hẹn tới chuyên viên",
                    appointment(appointmentId, "RESCHEDULE_REQUESTED", rescheduleNote = request.rescheduleNote)
                )
            )
        }

        fun appointment(
            id: Int,
            status: String,
            rescheduleNote: String? = null,
            cancelledReason: String? = null
        ) = AppointmentResponseDto(
            appointmentId = id,
            status = status,
            counselorId = 1,
            counselorName = "Nguyễn Văn An",
            startTime = "2026-12-01T08:00:00",
            endTime = "2026-12-01T08:50:00",
            location = "Phòng 1",
            reason = "Lý do",
            createdAt = "2026-11-27T10:00:00",
            rescheduleNote = rescheduleNote,
            cancelledReason = cancelledReason
        )
    }

    private val api = FakeAppointmentApi()
    private val repository = RemoteSupportRepository(
        supportApiService = unusedSupportApi,
        appointmentApiService = api,
        ioDispatcher = Dispatchers.Unconfined
    )

    @Test
    fun getAvailableCounselors_distinctFromOpenSlots() = runBlocking {
        val counselors = repository.getAvailableCounselors().getOrThrow()
        assertEquals(listOf("1", "2"), counselors.map { it.id })
        assertEquals("A", counselors[0].avatarInitials)
        assertEquals("Học tập", counselors[0].specialty)
    }

    @Test
    fun getAvailableDays_sortedDistinctDatesWithVietnameseWeekday() = runBlocking {
        val days = repository.getAvailableDays().getOrThrow()
        // 2026-12-01 là thứ Ba, 2026-12-02 là thứ Tư
        assertEquals(listOf("2026-12-01", "2026-12-02"), days.map { it.fullDateString })
        assertEquals(listOf("T3", "T4"), days.map { it.dayOfWeek })
        assertEquals("01", days[0].dayOfMonth)
    }

    @Test
    fun getAvailableDays_withCounselorId_filtersSlotsByCounselor() = runBlocking {
        val days = repository.getAvailableDays("2").getOrThrow()
        assertEquals(2, api.lastSlotQuery?.first)
        assertEquals(listOf("2026-12-02"), days.map { it.fullDateString })
        assertEquals(listOf("T4"), days.map { it.dayOfWeek })
    }

    @Test
    fun getTimeSlots_queriesOneDayAndCarriesAvailabilityId() = runBlocking {
        val slots = repository.getTimeSlots("1", "2026-12-01").getOrThrow()
        assertEquals(Triple(1, "2026-12-01T00:00:00", "2026-12-02T00:00:00"), api.lastSlotQuery)
        assertEquals(listOf("08:00", "09:00"), slots.map { it.time })
        assertEquals(listOf("11", "12"), slots.map { it.availabilityId })
        assertTrue(slots.all { it.isAvailable })
    }

    @Test
    fun bookAppointment_sendsIdAndTrimmedReason_mapsPending() = runBlocking {
        val apt = repository.bookAppointment("11", "  căng thẳng  ").getOrThrow()
        assertEquals(BookAppointmentRequestDto(11, "căng thẳng"), api.lastBookRequest)
        assertEquals(AppointmentStatus.PENDING, apt.status)
        assertEquals("TH 3", apt.dayOfWeek)
        assertEquals("08:00 - 08:50", apt.title)
        assertEquals("Phòng 1 · Nguyễn Văn An", apt.locationOrCounselor)
    }

    @Test
    fun bookAppointment_blankReason_sendsNull() = runBlocking {
        repository.bookAppointment("11", "   ")
        assertEquals(null, api.lastBookRequest?.reason)
    }

    @Test
    fun bookAppointment_code4001_returnsSlotTakenException() = runBlocking {
        api.bookErrorBody = "{\"code\":4001,\"message\":\"Suất này đã có người đặt\"}"
        val error = repository.bookAppointment("11", "").exceptionOrNull()
        assertTrue(error is SlotTakenException)
        assertEquals("Suất này đã có người đặt", error?.message)
    }

    @Test
    fun bookAppointment_otherConflict_isPlainException() = runBlocking {
        api.bookErrorBody = "{\"code\":4007,\"message\":\"Bạn đã có lịch hẹn khác trùng giờ này\"}"
        val error = repository.bookAppointment("11", "").exceptionOrNull()
        assertFalse(error is SlotTakenException)
        assertEquals("Bạn đã có lịch hẹn khác trùng giờ này", error?.message)
    }

    @Test
    fun appointments_mapScopesAndStatuses() = runBlocking {
        val upcoming = repository.getUpcomingAppointments().getOrThrow()
        assertEquals("UPCOMING", api.lastScope)
        assertEquals(
            listOf(
                AppointmentStatus.RESCHEDULE_REQUESTED,
                AppointmentStatus.NO_SHOW,
                AppointmentStatus.CONFIRMED
            ),
            upcoming.map { it.status }
        )
        assertEquals("Xin đổi sang thứ 5", upcoming[0].rescheduleNote)
        assertFalse(upcoming[2].hasGuidanceNote)

        api.fakePastData = listOf(
            api.appointment(8, "COMPLETED"),
            api.appointment(9, "CANCELLED", cancelledReason = "Bận đột xuất"),
            api.appointment(10, "EXPIRED")
        )
        val past = repository.getPastAppointments().getOrThrow()
        assertEquals("PAST", api.lastScope)
        assertEquals(
            listOf(AppointmentStatus.COMPLETED, AppointmentStatus.CANCELLED, AppointmentStatus.EXPIRED),
            past.map { it.status }
        )
        assertTrue(past[0].hasGuidanceNote)
        assertEquals("Bận đột xuất", past[1].cancelledReason)
    }

    @Test
    fun cancelAppointment_success_sendsIdAndTrimmedReason() = runBlocking {
        val result = repository.cancelAppointment("5", "  Trùng lịch thi cuối kỳ  ")
        assertTrue(result.isSuccess)
        assertEquals(5 to CancelAppointmentRequestDto("Trùng lịch thi cuối kỳ"), api.lastCancelCall)
    }

    @Test
    fun cancelAppointment_blankReason_failsWithoutApiCall() = runBlocking {
        val result = repository.cancelAppointment("5", "   ")
        assertTrue(result.isFailure)
        assertNull(api.lastCancelCall)
    }

    @Test
    fun cancelAppointment_tooLongReason_failsWithoutApiCall() = runBlocking {
        val result = repository.cancelAppointment("5", "a".repeat(1001))
        assertTrue(result.isFailure)
        assertNull(api.lastCancelCall)
    }

    @Test
    fun cancelAppointment_invalidId_failsWithoutApiCall() = runBlocking {
        val result = repository.cancelAppointment("abc", "Lý do hợp lệ")
        assertTrue(result.isFailure)
        assertNull(api.lastCancelCall)
    }

    @Test
    fun cancelAppointment_serverError_propagatesBackendMessage() = runBlocking {
        api.cancelError = 400 to "{\"code\":4004,\"message\":\"Không thể hủy lịch hẹn đã qua giờ\"}"
        val result = repository.cancelAppointment("5", "Trùng lịch")
        assertTrue(result.isFailure)
        assertEquals("Không thể hủy lịch hẹn đã qua giờ", result.exceptionOrNull()?.message)
    }

    @Test
    fun requestReschedule_success_sendsIdAndTrimmedNote() = runBlocking {
        val result = repository.requestRescheduleAppointment("7", "  Đổi sang sáng thứ 6 lúc 09:00  ")
        assertTrue(result.isSuccess)
        assertEquals(7 to RescheduleAppointmentRequestDto("Đổi sang sáng thứ 6 lúc 09:00"), api.lastRescheduleCall)
    }

    @Test
    fun requestReschedule_blankNote_failsWithoutApiCall() = runBlocking {
        val result = repository.requestRescheduleAppointment("7", "   ")
        assertTrue(result.isFailure)
        assertNull(api.lastRescheduleCall)
    }

    @Test
    fun requestReschedule_tooLongNote_failsWithoutApiCall() = runBlocking {
        val result = repository.requestRescheduleAppointment("7", "b".repeat(1001))
        assertTrue(result.isFailure)
        assertNull(api.lastRescheduleCall)
    }

    @Test
    fun requestReschedule_serverError_propagatesBackendMessage() = runBlocking {
        api.rescheduleError = 400 to "{\"code\":4008,\"message\":\"Chỉ có thể đề nghị đổi lịch cho cuộc hẹn đang chờ hoặc đã xác nhận\"}"
        val result = repository.requestRescheduleAppointment("7", "Đổi sang thứ 6")
        assertTrue(result.isFailure)
        assertEquals("Chỉ có thể đề nghị đổi lịch cho cuộc hẹn đang chờ hoặc đã xác nhận", result.exceptionOrNull()?.message)
    }

    @Test
    fun cancelAppointment_realRetrofitWireFormat_hitsPutEndpointWithReasonJson() = runBlocking {
        val server = MockWebServer()
        server.start()
        try {
            val retrofitApi = Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AppointmentApiService::class.java)
            val realRepo = RemoteSupportRepository(
                supportApiService = unusedSupportApi,
                appointmentApiService = retrofitApi,
                ioDispatcher = Dispatchers.Unconfined
            )

            server.enqueue(
                MockResponse().setResponseCode(200).setBody(
                    """{"code":200,"message":"Đã hủy lịch hẹn thành công","data":{"appointmentId":42,"status":"CANCELLED","counselorId":3,"counselorName":"Lê Thị Cúc","startTime":"2026-12-03T09:00:00","endTime":"2026-12-03T09:50:00","location":"Phòng 7","reason":"Tư vấn","rescheduleNote":null,"cancelledReason":"Trùng lịch thi","confirmedAt":null,"cancelledAt":"2026-12-01T18:10:00","createdAt":"2026-11-30T10:00:00"}}"""
                )
            )

            val result = realRepo.cancelAppointment("42", "  Trùng lịch thi  ")
            assertTrue(result.isSuccess)

            val recorded = server.takeRequest()
            assertEquals("PUT", recorded.method)
            assertEquals("/api/v1/students/me/appointments/42/cancel", recorded.path)
            assertEquals("""{"reason":"Trùng lịch thi"}""", recorded.body.readUtf8())
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun requestReschedule_realRetrofitWireFormat_hitsPutEndpointAndParsesResponseFields() = runBlocking {
        val server = MockWebServer()
        server.start()
        try {
            val retrofitApi = Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AppointmentApiService::class.java)
            val realRepo = RemoteSupportRepository(
                supportApiService = unusedSupportApi,
                appointmentApiService = retrofitApi,
                ioDispatcher = Dispatchers.Unconfined
            )

            server.enqueue(
                MockResponse().setResponseCode(200).setBody(
                    """{"code":200,"message":"Đã gửi đề nghị đổi lịch hẹn tới chuyên viên","data":{"appointmentId":42,"status":"RESCHEDULE_REQUESTED","counselorId":3,"counselorName":"Lê Thị Cúc","startTime":"2026-12-03T09:00:00","endTime":"2026-12-03T09:50:00","location":"Phòng 7","reason":"Tư vấn","rescheduleNote":"Xin chuyển sang 14:00 thứ 6","cancelledReason":null,"confirmedAt":"2026-11-30T11:00:00","cancelledAt":null,"createdAt":"2026-11-30T10:00:00"}}"""
                )
            )
            server.enqueue(
                MockResponse().setResponseCode(200).setBody(
                    """{"code":200,"message":"Thành công","data":[{"appointmentId":42,"status":"RESCHEDULE_REQUESTED","counselorId":3,"counselorName":"Lê Thị Cúc","startTime":"2026-12-03T09:00:00","endTime":"2026-12-03T09:50:00","location":"Phòng 7","reason":"Tư vấn","rescheduleNote":"Xin chuyển sang 14:00 thứ 6","cancelledReason":null,"confirmedAt":"2026-11-30T11:00:00","cancelledAt":null,"createdAt":"2026-11-30T10:00:00"}]}"""
                )
            )

            val res = realRepo.requestRescheduleAppointment("42", "  Xin chuyển sang 14:00 thứ 6  ")
            assertTrue(res.isSuccess)

            val putRequest = server.takeRequest()
            assertEquals("PUT", putRequest.method)
            assertEquals("/api/v1/students/me/appointments/42/reschedule", putRequest.path)
            assertEquals("""{"rescheduleNote":"Xin chuyển sang 14:00 thứ 6"}""", putRequest.body.readUtf8())

            val list = realRepo.getUpcomingAppointments().getOrThrow()
            assertEquals(1, list.size)
            assertEquals(AppointmentStatus.RESCHEDULE_REQUESTED, list[0].status)
            assertEquals("Xin chuyển sang 14:00 thứ 6", list[0].rescheduleNote)
            assertEquals("Phòng 7 · Lê Thị Cúc", list[0].locationOrCounselor)
        } finally {
            server.shutdown()
        }
    }
}
