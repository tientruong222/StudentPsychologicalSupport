package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.remote.api.AppointmentApiService
import com.example.studentpsychologicalsupport.data.remote.api.SupportApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.AppointmentResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.AvailableSlotDto
import com.example.studentpsychologicalsupport.data.remote.dto.BookAppointmentRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.CreateSupportRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.SupportRequestResponseDto
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import com.example.studentpsychologicalsupport.domain.model.SlotTakenException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class RemoteSupportRepositoryAppointmentTest {

    private val unusedSupportApi = object : SupportApiService {
        override suspend fun createSupportRequest(authorization: String, request: CreateSupportRequestDto):
            Response<ApiResponseDto<SupportRequestResponseDto>> = error("not used")
        override suspend fun getMySupportRequests(authorization: String):
            Response<ApiResponseDto<List<SupportRequestResponseDto>>> = error("not used")
    }

    private class FakeAppointmentApi : AppointmentApiService {
        var bookErrorBody: String? = null
        var lastSlotQuery: Triple<Int?, String?, String?>? = null
        var lastBookRequest: BookAppointmentRequestDto? = null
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
            appointment(5, "RESCHEDULE_REQUESTED"),
            appointment(6, "NO_SHOW")
        )
        var fakePastData: List<AppointmentResponseDto> = fakeUpcomingData

        override suspend fun getMyAppointments(authorization: String, scope: String):
            Response<ApiResponseDto<List<AppointmentResponseDto>>> {
            lastScope = scope
            val data = if (scope == "PAST") fakePastData else fakeUpcomingData
            return Response.success(ApiResponseDto(200, "OK", data))
        }

        fun appointment(id: Int, status: String) = AppointmentResponseDto(
            id, status, 1, "Nguyễn Văn An", "2026-12-01T08:00:00", "2026-12-01T08:50:00", "Phòng 1", "Lý do", "2026-11-27T10:00:00"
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
        assertEquals(listOf(AppointmentStatus.PENDING, AppointmentStatus.CANCELLED), upcoming.map { it.status })
        repository.getPastAppointments()
        assertEquals("PAST", api.lastScope)
    }

    @Test
    fun pastAppointments_mapsExpiredStatus() = runBlocking {
        api.fakePastData = listOf(api.appointment(9, "EXPIRED"))
        val past = repository.getPastAppointments().getOrThrow()
        assertEquals("PAST", api.lastScope)
        assertEquals(listOf(AppointmentStatus.EXPIRED), past.map { it.status })
    }

    @Test
    fun cancelAppointment_notSupportedYet_fails() = runBlocking {
        assertTrue(repository.cancelAppointment("5").isFailure)
    }
}
